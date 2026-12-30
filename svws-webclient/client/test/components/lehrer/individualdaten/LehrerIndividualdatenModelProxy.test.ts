import { beforeAll, describe, expect, test, vi } from "vitest";
import { shallowRef } from "vue";

import { LehrerStammdaten } from "@core/asd/data/lehrer/LehrerStammdaten";
import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Laender } from "@core/asd/types/schule/Laender";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { OrtKatalogEintrag } from "@core/core/data/kataloge/OrtKatalogEintrag";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { ArrayList } from "@core/java/util/ArrayList";

import { LehrerIndividualdatenModelProxy } from "~/components/lehrer/individualdaten/modelproxy/LehrerIndividualdatenModelProxy";

const SCHULJAHR_SCHULE = 2000;
const ID_YUGOSLAWIEN_1992_BIS_2002 = 1089085071;
const ID_ORT_UNBEKANNTE_PLZ = 1;
const MESSAGE_WHITESPACE = "Der Wert darf keine führenden oder nachgestellten Leerzeichen enthalten.";

const orte = vi.hoisted(() => new Map<number, unknown>());

vi.mock("@ui/states/kataloge/OrteState", () => ({ useOrteState: () => ({ orte: { byId: orte }, ortsteile: { byId: new Map() } }) }));

vi.mock("@ui/states/SchuleState", () => ({
	useSchuleState: () => ({
		schuljahr: 2000,
		get validatorKontext() {
			const abschnitt = Object.assign(new Schuljahresabschnitt(), { id: 1, schuljahr: 2000, abschnitt: 1 });
			return new ValidatorKontext(1, Schulform.GY, ArrayList.of(abschnitt), 1, false);
		},
	}),
}));

describe("LehrerIndividualdatenModelProxy", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
		orte.set(ID_ORT_UNBEKANNTE_PLZ, Object.assign(new OrtKatalogEintrag(), {
			id: ID_ORT_UNBEKANNTE_PLZ, plz: "00000", ortsname: "Nirgendwo", idBundesland: Laender.NW.daten(SCHULJAHR_SCHULE)?.id ?? null,
		}));
	});

	function createModel(daten: Partial<LehrerStammdaten>): LehrerIndividualdatenModelProxy {
		const lehrer = Object.assign(new LehrerStammdaten(), { id: 1, kuerzel: "ABC", nachname: "Mustermann", vorname: "Max" }, daten);
		return new LehrerIndividualdatenModelProxy(() => lehrer, () => new ArrayList<LehrerListeEintrag>());
	}

	test("die Staatsangehörigkeit wird im Schuljahr der Schule aufgelöst", () => {
		const model = createModel({ idStaatsangehoerigkeit: ID_YUGOSLAWIEN_1992_BIS_2002 });
		expect(model.staatsangehoerigkeit.value?.id).toBe(ID_YUGOSLAWIEN_1992_BIS_2002);
	});

	test("ein Wohnort in NRW mit unzulässiger PLZ wird mit IOP01 als nicht blockierender Fehler am Wohnort gemeldet", () => {
		const model = createModel({ wohnortID: ID_ORT_UNBEKANNTE_PLZ });
		const fehler = [...model.getFehler("wohnortID")];
		expect(fehler.map(f => f.getFehlercode())).toContain("IOP01");
		expect(fehler.every(f => !f.isBlocking())).toBe(true);
	});

	test.each([
		{ geburtsdatum: null, code: "LSD00" },
		{ geburtsdatum: "1910-01-01", code: "LSD10" },
	])("das Geburtsdatum $geburtsdatum wird nur bei statistikrelevanten Lehrkräften mit $code gemeldet", ({ geburtsdatum, code }) => {
		const model = createModel({ geburtsdatum, istRelevantFuerStatistik: false });
		const codes = () => [...model.getFehler("geburtsdatum")].map(f => f.getFehlercode());
		expect(codes()).toEqual([]);
		model.proxy.istRelevantFuerStatistik = true;
		expect(codes()).toEqual([code]);
		model.proxy.istRelevantFuerStatistik = false;
		expect(codes()).toEqual([]);
	});

	test("beim Wechsel zu einer anderen Lehrkraft gilt deren Relevanz für die Statistik", () => {
		const lehrer = shallowRef(Object.assign(new LehrerStammdaten(), { id: 1, istRelevantFuerStatistik: true }));
		const model = new LehrerIndividualdatenModelProxy(() => lehrer.value, () => new ArrayList<LehrerListeEintrag>());
		expect(model.getFehler("geburtsdatum").isEmpty()).toBe(false);
		lehrer.value = Object.assign(new LehrerStammdaten(), { id: 2, istRelevantFuerStatistik: false });
		model.reset();
		expect(model.getFehler("geburtsdatum").isEmpty()).toBe(true);
	});

	describe("Blockierende Validatoren", () => {

		test.each<{ prop: "nachname" | "vorname", maxLength: number }>([
			{ prop: "nachname", maxLength: 120 },
			{ prop: "vorname", maxLength: 60 },
		])("$prop: mehr als $maxLength Zeichen blockieren mit der eigenen Meldung", ({ prop, maxLength }) => {
			const model = createModel({ [prop]: "M" + "a".repeat(maxLength - 1) });
			expect(model.getFehler(prop).isEmpty()).toBe(true);
			const modelTooLong = createModel({ [prop]: "M" + "a".repeat(maxLength) });
			expect(getErrorMessages(modelTooLong, prop)).toEqual([`Der Wert darf maximal ${maxLength} Zeichen lang sein.`]);
			expect(modelTooLong.getBlockierendeFehler(prop).isEmpty()).toBe(false);
		});

	});

	describe("Kombinierte Validatoren", () => {

		test.each<{ prop: keyof LehrerStammdaten, value: string | number | null, message: string }>([
			{ prop: "nachname", value: "", message: "Nachname der Lehrkraft: Kein Wert vorhanden." },
			{ prop: "vorname", value: "", message: "Vorname der Lehrkraft: Kein Wert vorhanden." },
			{ prop: "geschlecht", value: -1, message: "Das Feld 'Geschlecht' muss besetzt sein." },
			{ prop: "idStaatsangehoerigkeit", value: null, message: "Das Feld 'Staatsangehörigkeit' muss besetzt sein." },
		])("bei $prop = $value erscheint nur die ASD-Meldung, das Speichern bleibt blockiert", ({ prop, value, message }) => {
			const model = createModel({ [prop]: value });
			expect(getErrorMessages(model, prop)).toEqual([message]);
			expect(model.getBlockierendeFehler(prop).isEmpty()).toBe(false);
		});

		test.each<{ prop: "nachname" | "vorname", message: string }>([
			{ prop: "nachname", message: "Nachname der Lehrkraft: Der Nachname darf nicht nur aus Leerzeichen bestehen." },
			{ prop: "vorname", message: "Vorname der Lehrkraft: Der Vorname darf nicht nur aus Leerzeichen bestehen." },
		])("$prop: nur Leerzeichen blockieren, die Pflichtfeld-Meldung wird durch ASD ersetzt", ({ prop, message }) => {
			const model = createModel({ [prop]: "   " });
			expect(getErrorMessages(model, prop)).toContain(message);
			expect(getErrorMessages(model, prop)).not.toContain("Bitte geben Sie einen Wert an.");
			expect(model.getBlockierendeFehler(prop).isEmpty()).toBe(false);
		});

		test.each<{ prop: "nachname" | "vorname", value: string, message: string }>([
			{
				prop: "nachname",
				value: " Mustermann",
				message: "Nachname der Lehrkraft: Die Eintragung des Nachnamens muss linksbündig erfolgen (ohne vorangestellte Leerzeichen oder Tabs).",
			},
			{
				prop: "vorname",
				value: " Max",
				message: "Vorname der Lehrkraft: Die Eintragung des Vornamens muss linksbündig erfolgen (ohne vorangestellte Leerzeichen oder Tabs).",
			},
		])("$prop: bei Leerzeichen am Anfang erscheint die ASD-Meldung statt der eigenen, das Speichern bleibt blockiert", ({ prop, value, message }) => {
			const model = createModel({ [prop]: value });
			expect(getErrorMessages(model, prop)).toContain(message);
			expect(getErrorMessages(model, prop)).not.toContain(MESSAGE_WHITESPACE);
			expect(model.getBlockierendeFehler(prop).isEmpty()).toBe(false);
		});

		test.each<{ prop: "nachname" | "vorname", value: string }>([
			{ prop: "nachname", value: "Mustermann " },
			{ prop: "vorname", value: "Max " },
		])("$prop: bei Leerzeichen am Ende bleibt die eigene Meldung stehen, das Speichern ist blockiert", ({ prop, value }) => {
			const model = createModel({ [prop]: value });
			expect(getErrorMessages(model, prop)).toEqual([MESSAGE_WHITESPACE]);
			expect(model.getBlockierendeFehler(prop).isEmpty()).toBe(false);
		});

	});

	/** Liefert die angezeigten Fehlermeldungen zu einem Attribut */
	function getErrorMessages(model: LehrerIndividualdatenModelProxy, prop: keyof LehrerStammdaten): (string | null)[] {
		return [...model.getFehler(prop)].map(error => error.getFehlermeldung());
	}

});
