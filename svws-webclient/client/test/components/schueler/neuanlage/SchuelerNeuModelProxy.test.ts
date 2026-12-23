import { afterEach, beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { SchuelerNeu } from "@core/asd/data/schueler/SchuelerNeu";
import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { ArrayList } from "@core/java/util/ArrayList";
import type { SchuelerNeuManager } from "@ui/ui/manager/schueler/SchuelerNeuManager";

import { SchuelerNeuModelProxy } from "~/components/schueler/neuanlage/modelproxy/SchuelerNeuModelProxy";

const MESSAGE_WHITESPACE = "Der Wert darf keine führenden oder nachgestellten Leerzeichen enthalten.";

/** Das Kürzel der Schulform der Schule */
const schule = vi.hoisted(() => ({ schulform: "GY" }));

vi.mock("@ui/states/SchuleState", () => ({
	useSchuleState: () => ({
		get schulform() {
			return Schulform.data().getWertByKuerzel(schule.schulform);
		},
	}),
}));
vi.mock("@ui/states/kataloge/JahrgaengeState", () => ({ useJahrgaengeState: () => ({ jahrgaenge: { byId: new Map() } }) }));
vi.mock("@ui/states/kataloge/ReligionenState", () => ({ useReligionenState: () => ({ religionen: { byId: new Map() } }) }));

describe("SchuelerNeuModelProxy", () => {

	const manager = { schuljahresabschnitteFilteredById: new Map(), klassenByIdAbschnitt: new Map() } as unknown as SchuelerNeuManager;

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

		test.each<{ prop: keyof SchuelerNeu, value: string | number | null, message: string }>([
			{ prop: "nachname", value: "", message: "Nachname des Schülers: Kein Wert vorhanden." },
			{ prop: "vorname", value: "", message: "Rufname des Schülers: Kein Wert vorhanden." },
			{ prop: "geschlecht", value: -1, message: "Das Feld 'Geschlecht' muss besetzt sein." },
			{ prop: "geburtsdatum", value: null, message: "Das Feld 'Geburtsdatum' muss besetzt sein." },
		])("bei $prop = $value erscheint nur die ASD-Meldung, das Speichern bleibt blockiert", ({ prop, value, message }) => {
			const model = createModel({ [prop]: value });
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

	function createModel(data: Partial<SchuelerNeu>): SchuelerNeuModelProxy {
		const abschnitt = Object.assign(new Schuljahresabschnitt(), { id: 1, schuljahr: 2025, abschnitt: 1 });
		const context = new ValidatorKontext(1, Schulform.GY, ArrayList.of(abschnitt), 1, false);
		const schueler = Object.assign(new SchuelerNeu(), { nachname: "Mustermann", vorname: "Max" }, data);
		return new SchuelerNeuModelProxy(() => schueler, () => context, () => manager);
	}

	/** Liefert die angezeigten Fehlermeldungen zu einem Attribut */
	function getErrorMessages(model: SchuelerNeuModelProxy, prop: keyof SchuelerNeu): (string | null)[] {
		return [...model.getFehler(prop)].map(error => error.getFehlermeldung());
	}

});
