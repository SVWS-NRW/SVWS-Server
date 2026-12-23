import { beforeAll, describe, expect, test, vi } from "vitest";

import { LehrerPersonalabschnittsdaten } from "@core/asd/data/lehrer/LehrerPersonalabschnittsdaten";
import { LehrerStammdaten } from "@core/asd/data/lehrer/LehrerStammdaten";
import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { LehrerBeschaeftigungsart } from "@core/asd/types/lehrer/LehrerBeschaeftigungsart";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { ArrayList } from "@core/java/util/ArrayList";

import { LehrerPersonalabschnittsdatenModelProxy } from "~/components/lehrer/personaldaten/modelproxy/LehrerPersonalabschnittsdatenModelProxy";

vi.mock("~/states/AbschnittStateImpl", () => ({ abschnittStateImpl: { auswahl: { id: 1, schuljahr: 2020 } } }));
vi.mock("~/states/SchuleStateImpl", () => ({ schuleStateImpl: { schuljahr: 2020 } }));

describe("LehrerPersonalabschnittsdatenModelProxy", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	function createModel(daten: Partial<LehrerPersonalabschnittsdaten>): LehrerPersonalabschnittsdatenModelProxy {
		const abschnitt = Object.assign(new Schuljahresabschnitt(), { id: 1, schuljahr: 2020, abschnitt: 1 });
		const kontext = new ValidatorKontext(1, Schulform.GY, ArrayList.of(abschnitt), 1, false);
		const abschnittsdaten = Object.assign(new LehrerPersonalabschnittsdaten(), { id: 1, idLehrer: 1, idSchuljahresabschnitt: 1 }, daten);
		const stammdaten = Object.assign(new LehrerStammdaten(), { id: 1, nachname: "Mustermann", vorname: "Max" });
		return new LehrerPersonalabschnittsdatenModelProxy(() => abschnittsdaten, () => kontext, () => stammdaten);
	}

	/** Der Abschnitt 1 liegt im Schuljahr 2022, der Abschnitt 2 ist der aktuelle Abschnitt der Schule im Schuljahr 2026 */
	function createKontext(): ValidatorKontext {
		const abschnitte = [{ id: 1, schuljahr: 2022, abschnitt: 1 }, { id: 2, schuljahr: 2026, abschnitt: 1 }].map(a => Object.assign(new Schuljahresabschnitt(), a));
		return new ValidatorKontext(1, Schulform.GY, ArrayList.of(...abschnitte), 2, false);
	}

	test.each([
		{ idSchuljahresabschnitt: 1, codes: [] },
		{ idSchuljahresabschnitt: 2, codes: ["LPPB02"] },
	])("die bis 2023 gültige Beschäftigungsart ST ergibt im Abschnitt $idSchuljahresabschnitt die Fehler $codes", ({ idSchuljahresabschnitt, codes }) => {
		const idBeschaeftigungsart = LehrerBeschaeftigungsart.data().getLastEintragBySchluesselOrNull("ST")!.id;
		const daten = Object.assign(new LehrerPersonalabschnittsdaten(), { id: 1, idSchuljahresabschnitt, idBeschaeftigungsart, pflichtstundensoll: 10 });
		const model = new LehrerPersonalabschnittsdatenModelProxy(() => daten, createKontext, () => new LehrerStammdaten());
		expect([...model.getFehler("idBeschaeftigungsart")].map(f => f.getFehlercode())).toEqual(codes);
	});

	describe("Kombinierte Validatoren", () => {

		test("ohne Rechtsverhältnis erscheint nur die ASD-Meldung LPPR00, das Speichern bleibt blockiert", () => {
			const model = createModel({ idRechtsverhaeltnis: null });
			expect(getErrorMessages(model, "idRechtsverhaeltnis")).toEqual(["Lehrer Rechtsverhältnis: Das Feld darf nicht leer sein."]);
			expect(model.getBlockierendeFehler("idRechtsverhaeltnis").isEmpty()).toBe(false);
		});

		test("ohne Beschäftigungsart erscheint nur die ASD-Meldung LPPB00, das Speichern bleibt blockiert", () => {
			const model = createModel({ idBeschaeftigungsart: null });
			expect(getErrorMessages(model, "idBeschaeftigungsart")).toEqual(["Kein Wert im Feld 'beschaeftigungsart'."]);
			expect(model.getBlockierendeFehler("idBeschaeftigungsart").isEmpty()).toBe(false);
		});

		test("bei negativem Pflichtstundensoll erscheint nur die ASD-Meldung, das Speichern bleibt blockiert", () => {
			const model = createModel({ pflichtstundensoll: -1 });
			expect(getErrorMessages(model, "pflichtstundensoll")).toEqual(["Unzulässiger Wert im Feld 'pflichtstundensoll'. Zulässig sind im Stundenmodell Werte im Bereich von 0,00 bis 41,00 Wochenstunden. Im Minutenmodell zwischen 0,00 und 1845,00 Minuten."]);
			expect(model.getBlockierendeFehler("pflichtstundensoll").isEmpty()).toBe(false);
		});

	});

	/** Liefert die angezeigten Fehlermeldungen zu einem Attribut */
	function getErrorMessages(model: LehrerPersonalabschnittsdatenModelProxy, prop: keyof LehrerPersonalabschnittsdaten): (string | null)[] {
		return [...model.getFehler(prop)].map(error => error.getFehlermeldung());
	}

});
