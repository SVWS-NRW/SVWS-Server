import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { KursLehrer } from "@core/asd/data/kurse/KursLehrer";
import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { ArrayList } from "@core/java/util/ArrayList";

import { KursLehrerModelProxy } from "~/components/kurse/modelproxy/KursLehrerModelProxy";

/** Gibt an, ob der ausgewählte Schuljahresabschnitt der aktuelle Abschnitt der Schule ist */
const abschnitt = vi.hoisted(() => ({ istAktuell: true }));

vi.mock("~/states/kurse/KurseAuswahlState", () => ({
	useKurseAuswahlState: () => ({
		lehrer: { get: () => null },
		getIdsStatistikrelevanteLehrer: () => ArrayList.of(5, 7),
	}),
}));
vi.mock("@ui/states/AbschnittState", () => ({
	useAbschnittState: () => ({
		istSchuljahresabschnittAktuell: () => abschnitt.istAktuell,
	}),
}));
vi.mock("@ui/states/SchuleState", () => ({
	useSchuleState: () => ({
		get validatorKontext() {
			const abschnitt = Object.assign(new Schuljahresabschnitt(), { id: 1, schuljahr: 2025, abschnitt: 1 });
			return new ValidatorKontext(123456, Schulform.GY, ArrayList.of(abschnitt), 1, false);
		},
	}),
}));

describe("KursLehrerModelProxy", () => {

	/** Die Lehrkraft des Kurses */
	const ID_LEHRER_KURS = 5;

	/** Erzeugt einen ModelProxy für eine zusätzliche Lehrkraft, nur die Lehrkräfte 5 und 7 sind für die Statistik relevant */
	function createModel(idLehrer: number, wochenstundenLehrer: number): KursLehrerModelProxy {
		const kursLehrer = Object.assign(new KursLehrer(), { idKurs: 1, idLehrer, wochenstundenLehrer });
		return new KursLehrerModelProxy(() => kursLehrer, () => ID_LEHRER_KURS);
	}

	/** Liefert die Fehlermeldungen aller Validatoren zu einem Attribut */
	function fehlermeldungen(model: KursLehrerModelProxy, prop: keyof KursLehrer): (string | null)[] {
		return [...model.getFehler(prop)].map(fehler => fehler.getFehlermeldung());
	}

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(() => {
		abschnitt.istAktuell = true;
	});

	test("eine statistikrelevante zusätzliche Lehrkraft mit Wochenstunden wird nicht beanstandet", () => {
		const model = createModel(7, 2);
		expect(model.getAlleFehler().isEmpty()).toBe(true);
	});

	test("ohne ausgewählte Lehrkraft gibt es nur den blockierenden Fehler, nicht den ASD-Validator UZL", () => {
		const model = createModel(0, 2);
		expect(model.getBlockierendeFehler("idLehrer").isEmpty()).toBe(false);
		expect(fehlermeldungen(model, "idLehrer")).toHaveLength(1);
	});

	test.each([
		{ idLehrer: 6, meldung: "Zusätzliche Lehrkraft: Ungültige ausgewählte Lehrkraft." },
		{ idLehrer: 5, meldung: "Zusätzliche Lehrkraft: Die ausgewählte zusätzliche Lehrkraft ist bereits oben im Feld 'Lehrkraft' angegeben. Bitte prüfen." },
	])("die zusätzliche Lehrkraft $idLehrer wird vom ASD-Validator gemeldet, blockiert aber nicht", ({ idLehrer, meldung }) => {
		const model = createModel(idLehrer, 2);
		expect(fehlermeldungen(model, "idLehrer")).toEqual([meldung]);
		expect(model.hatBlockierendeFehler()).toBe(false);
	});

	test.each([
		{ idLehrer: 6, meldungen: [] },
		{ idLehrer: 5, meldungen: ["Zusätzliche Lehrkraft: Die ausgewählte zusätzliche Lehrkraft ist bereits oben im Feld 'Lehrkraft' angegeben. Bitte prüfen."] },
	])("außerhalb des aktuellen Schuljahresabschnitts wird die zusätzliche Lehrkraft $idLehrer nur auf die Lehrkraft des Kurses geprüft", ({ idLehrer, meldungen }) => {
		abschnitt.istAktuell = false;
		const model = createModel(idLehrer, 2);
		expect(fehlermeldungen(model, "idLehrer")).toEqual(meldungen);
		expect(model.hatBlockierendeFehler()).toBe(false);
	});

	test.each([
		{ wochenstunden: null, message: "Wochenstunden der zusätzlichen Lehrkraft: Kein Wert vorhanden." },
		{ wochenstunden: -1, message: "Wochenstunden der zusätzlichen Lehrkraft: Der eingetragene Wert muss mindestens '0' betragen." },
	])("bei $wochenstunden Wochenstunden erscheint nur die ASD-Meldung, das Speichern bleibt blockiert", ({ wochenstunden, message }) => {
		const model = createModel(7, wochenstunden!);
		expect(fehlermeldungen(model, "wochenstundenLehrer")).toEqual([message]);
		expect(model.getBlockierendeFehler("wochenstundenLehrer").isEmpty()).toBe(false);
	});

});
