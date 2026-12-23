import { afterEach, beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { SchuelerStammdaten } from "@core/asd/data/schueler/SchuelerStammdaten";
import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { ArrayList } from "@core/java/util/ArrayList";

import { SchuelerIndividualdatenModelProxy } from "~/components/schueler/individualdaten/modelproxy/SchuelerIndividualdatenModelProxy";

const ID_ABSCHNITT_SCHULE = 1;
const ID_ABSCHNITT_SCHUELER = 2;
const ID_ABSCHNITT_UNBEKANNT = 99;
const SCHULJAHR_SCHULE = 2020;
const SCHULJAHR_SCHUELER = 2000;
const ID_YUGOSLAWIEN_1992_BIS_2002 = 1089085071;
const MESSAGE_WHITESPACE = "Der Wert darf keine führenden oder nachgestellten Leerzeichen enthalten.";

/** Das Kürzel der Schulform der Schule */
const schule = vi.hoisted(() => ({ schulform: "GY" }));

const abschnitte = vi.hoisted(() => new Map<number, { id: number, schuljahr: number, abschnitt: number }>([
	[1, { id: 1, schuljahr: 2020, abschnitt: 1 }],
	[2, { id: 2, schuljahr: 2000, abschnitt: 1 }],
]));

vi.mock("@ui/states/AbschnittState", () => ({
	useAbschnittState: () => ({
		auswahl: abschnitte.get(1),
		getOrNull: (id: number) => abschnitte.get(id) ?? null,
	}),
}));

vi.mock("@ui/states/SchuleState", () => ({
	useSchuleState: () => ({
		schuljahr: 2020,
		get schulform() {
			return Schulform.data().getWertByKuerzel(schule.schulform);
		},
		get validatorKontext() {
			const liste = [...abschnitte.values()].map(a => Object.assign(new Schuljahresabschnitt(), a));
			return new ValidatorKontext(1, Schulform.GY, ArrayList.of(...liste), 1, false);
		},
	}),
}));

vi.mock("@ui/states/kataloge/OrteState", () => ({ useOrteState: () => ({ orte: { byId: new Map() }, ortsteile: { byId: new Map() } }) }));
vi.mock("@ui/states/kataloge/FahrschuelerartenState", () => ({ useFahrschuelerartenState: () => ({}) }));
vi.mock("@ui/states/kataloge/ReligionenState", () => ({ useReligionenState: () => ({}) }));
vi.mock("@ui/states/kataloge/HaltestellenState", () => ({ useHaltestellenState: () => ({}) }));
vi.mock("@ui/states/kataloge/HerkunftschulenState", () => ({ useHerkunftschulenState: () => ({}) }));

describe("SchuelerIndividualdatenModelProxy", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(() => {
		schule.schulform = "GY";
		vi.useFakeTimers({ toFake: ["Date"] });
		vi.setSystemTime(new Date(2026, 5, 15));
	});

	afterEach(() => {
		vi.useRealTimers();
	});

	test("das Schuljahr ist das des Abschnitts, in dem der Schüler geführt wird, nicht das des gewählten Abschnitts", () => {
		const model = createModel({ idSchuljahresabschnitt: ID_ABSCHNITT_SCHUELER });
		expect(model.schuljahr.value).toBe(SCHULJAHR_SCHUELER);
	});

	test("ist der Abschnitt des Schülers unbekannt, so wird das Schuljahr der Schule verwendet", () => {
		const model = createModel({ idSchuljahresabschnitt: ID_ABSCHNITT_UNBEKANNT });
		expect(model.schuljahr.value).toBe(SCHULJAHR_SCHULE);
	});

	test("die Staatsangehörigkeit wird im Schuljahr des Schülers aufgelöst", () => {
		const model = createModel({ idSchuljahresabschnitt: ID_ABSCHNITT_SCHUELER, idStaatsangehoerigkeit: ID_YUGOSLAWIEN_1992_BIS_2002 });
		expect(model.staatsangehoerigkeit1.value?.id).toBe(ID_YUGOSLAWIEN_1992_BIS_2002);
	});

	test("im Abschnitt der Schule ist die Staatsangehörigkeit nicht gültig und wird nicht aufgelöst", () => {
		const model = createModel({ idSchuljahresabschnitt: ID_ABSCHNITT_SCHULE, idStaatsangehoerigkeit: ID_YUGOSLAWIEN_1992_BIS_2002 });
		expect(model.staatsangehoerigkeit1.value).toBeNull();
	});

	describe("Blockierende Validatoren", () => {

		test.each([
			{ schulform: "GY", maxAge: 50 },
			{ schulform: "BK", maxAge: 100 },
			{ schulform: "SB", maxAge: 100 },
			{ schulform: "WB", maxAge: 100 },
		])("an der Schulform $schulform ist das Höchstalter $maxAge Jahre", ({ schulform, maxAge }) => {
			schule.schulform = schulform;
			const model = createModel({ geburtsdatum: "1900-01-01" });
			expect(getErrorMessages(model, "geburtsdatum")).toEqual([`Das Höchstalter ist ${maxAge} Jahre.`]);
			expect(model.getBlockierendeFehler("geburtsdatum").isEmpty()).toBe(false);
		});

		test.each<{ prop: "nachname" | "vorname", value: string }>([
			{ prop: "nachname", value: " Max" },
			{ prop: "nachname", value: "Max " },
			{ prop: "vorname", value: " Max" },
			{ prop: "vorname", value: "Max " },
		])("$prop = '$value': Leerzeichen am Rand blockieren mit der eigenen Meldung", ({ prop, value }) => {
			const model = createModel({ [prop]: value });
			expect(getErrorMessages(model, prop)).toContain(MESSAGE_WHITESPACE);
			expect(model.getBlockierendeFehler(prop).isEmpty()).toBe(false);
		});

		test.each<{ prop: "nachname" | "vorname", maxLength: number }>([
			{ prop: "nachname", maxLength: 120 },
			{ prop: "vorname", maxLength: 80 },
		])("$prop: mehr als $maxLength Zeichen blockieren mit der eigenen Meldung", ({ prop, maxLength }) => {
			const model = createModel({ [prop]: "a".repeat(maxLength) });
			expect(model.getFehler(prop).isEmpty()).toBe(true);
			const modelTooLong = createModel({ [prop]: "a".repeat(maxLength + 1) });
			expect(getErrorMessages(modelTooLong, prop)).toEqual([`Der Wert darf maximal ${maxLength} Zeichen lang sein.`]);
			expect(modelTooLong.getBlockierendeFehler(prop).isEmpty()).toBe(false);
		});

	});

	describe("Kombinierte Validatoren", () => {

		test.each<{ prop: keyof SchuelerStammdaten, value: string | number | null, message: string }>([
			{ prop: "nachname", value: "", message: "Nachname des Schülers: Kein Wert vorhanden." },
			{ prop: "vorname", value: "", message: "Rufname des Schülers: Kein Wert vorhanden." },
			{ prop: "geschlecht", value: -1, message: "Das Feld 'Geschlecht' muss besetzt sein." },
			{ prop: "geburtsdatum", value: null, message: "Das Feld 'Geburtsdatum' muss besetzt sein." },
			{ prop: "idStaatsangehoerigkeit", value: null, message: "1. Staatsangehörigkeit des Schülers: Kein Wert vorhanden." },
		])("bei $prop = $value erscheint nur die ASD-Meldung, das Speichern bleibt blockiert", ({ prop, value, message }) => {
			const model = createModel({ idSchuljahresabschnitt: ID_ABSCHNITT_SCHULE, [prop]: value });
			expect(getErrorMessages(model, prop)).toEqual([message]);
			expect(model.getBlockierendeFehler(prop).isEmpty()).toBe(false);
		});

		test("bei einem nicht existierenden Geburtsdatum erscheint nur die ASD-Meldung, das Speichern bleibt blockiert", () => {
			const model = createModel({ geburtsdatum: "2010-02-30" });
			expect(getErrorMessages(model, "geburtsdatum")).toEqual([expect.stringContaining("Das Geburtsdatum ist ungültig: ")]);
			expect(model.getBlockierendeFehler("geburtsdatum").isEmpty()).toBe(false);
		});

		test.each<{ prop: "nachname" | "vorname", message: string }>([
			{ prop: "nachname", message: "Nachname des Schülers: Der Nachname darf nicht nur aus Leerzeichen bestehen." },
			{ prop: "vorname", message: "Rufname des Schülers: Der Rufname darf nicht nur aus Leerzeichen bestehen." },
		])("$prop: nur Leerzeichen blockieren, die Pflichtfeld-Meldung wird durch ASD ersetzt", ({ prop, message }) => {
			const model = createModel({ [prop]: "   " });
			expect(getErrorMessages(model, prop)).toEqual([message, MESSAGE_WHITESPACE]);
			expect(model.getBlockierendeFehler(prop).isEmpty()).toBe(false);
		});

	});

	function createModel(daten: Partial<SchuelerStammdaten>): SchuelerIndividualdatenModelProxy {
		const schueler = Object.assign(new SchuelerStammdaten(), { id: 1, nachname: "Mustermann", vorname: "Max" }, daten);
		return new SchuelerIndividualdatenModelProxy(() => schueler);
	}

	/** Liefert die angezeigten Fehlermeldungen zu einem Attribut */
	function getErrorMessages(model: SchuelerIndividualdatenModelProxy, prop: keyof SchuelerStammdaten): (string | null)[] {
		return [...model.getFehler(prop)].map(error => error.getFehlermeldung());
	}

});
