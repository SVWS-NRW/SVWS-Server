import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { SchulEintrag } from "@core/core/data/kataloge/SchulEintrag";
import { ArrayList } from "@core/java/util/ArrayList";

import { KursDatenModelProxy } from "~/components/kurse/modelproxy/KursDatenModelProxy";

/** Die Kurse der Auswahlliste */
const kurse: KursDaten[] = [];

/** Die Fächer der Schule: Fach 10 ist Deutsch, Fach 11 hat ein unbekanntes Statistik-Kürzel, Fach 13 ist seit 2023 nicht mehr gültig */
const faecher = vi.hoisted(() => [{ id: 10, kuerzelStatistik: "D" }, { id: 11, kuerzelStatistik: "XYZ" }, { id: 13, kuerzelStatistik: "BH" }]);

/** Die IDs der für die Statistik relevanten Lehrkräfte der Schule. Lehrkraft 6 ist nicht relevant. */
const ID_LEHRER_STATISTIKRELEVANT = [5, 7];

/** Gibt an, ob der ausgewählte Schuljahresabschnitt der aktuelle Abschnitt der Schule ist */
const abschnitt = vi.hoisted(() => ({ istAktuell: true }));

vi.mock("~/states/kurse/KurseAuswahlState", () => ({
	useKurseAuswahlState: () => ({
		liste: { list: () => kurse },
		schulen: { get: (schulnummer: number) => ({ schulnummerIntern: `${schulnummer}` }) },
		faecher: { get: (id: number) => faecher.find(fach => fach.id === id) ?? null },
		getIdsStatistikrelevanteLehrer: () => ArrayList.of(...ID_LEHRER_STATISTIKRELEVANT),
		schuljahresabschnitt: { id: 1, schuljahr: 2025 },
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
vi.mock("@ui/states/AbschnittState", () => ({
	useAbschnittState: () => ({
		istSchuljahresabschnittAktuell: () => abschnitt.istAktuell,
	}),
}));

describe("KursDatenModelProxy", () => {

	const patch = vi.fn();
	let model: KursDatenModelProxy;

	/** Liefert die Fehlermeldungen aller Validatoren zu einem Attribut, auch der nicht blockierenden ASD-Validatoren */
	function fehlermeldungen(prop: keyof KursDaten, kursModel: KursDatenModelProxy = model): (string | null)[] {
		return [...kursModel.getFehler(prop)].map(fehler => fehler.getFehlermeldung());
	}

	/** Erzeugt einen ModelProxy ohne Patch-Methode wie bei der Neuanlage eines Kurses */
	function createModelOhnePatch(daten: Partial<KursDaten>): KursDatenModelProxy {
		const kurs = Object.assign(new KursDaten(), { id: 1, kuerzel: "D-GK1", kursartAllg: "GK", idFach: 10, idLehrer: 5, wochenstunden: 3, wochenstundenLehrer: 3 },
			daten);
		return new KursDatenModelProxy(() => kurs);
	}

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(() => {
		vi.resetAllMocks();
		abschnitt.istAktuell = true;
		kurse.length = 0;
		const kurs = Object.assign(new KursDaten(), { id: 1, kuerzel: "D-GK1", kursartAllg: "GK", idFach: 10, idLehrer: 5, wochenstunden: 3, wochenstundenLehrer: 3 });
		model = new KursDatenModelProxy(() => kurs, patch);
	});

	test("eine abgelehnte Änderung an Fach, Kursart oder Schulnummer wird zurückgenommen, andere ausstehende Änderungen bleiben", async () => {
		patch.mockResolvedValue(false);
		model.proxy.bezeichnungZeugnis = "Deutsch";
		model.proxy.idFach = 11;
		await vi.waitFor(() => expect(model.proxy.idFach).toBe(10));
		model.kursartAllg.value = "LK";
		await vi.waitFor(() => expect(model.kursartAllg.value).toBe("GK"));
		model.proxy.schulnummer = 123456;
		await vi.waitFor(() => expect(model.proxy.schulnummer).toBeNull());
		expect(model.pending).toEqual({ bezeichnungZeugnis: "Deutsch" });
	});

	test("wird das Entfernen der Lehrkraft abgelehnt, so bleiben auch ihre Wochenstunden erhalten und werden weiter geprüft", async () => {
		patch.mockResolvedValue(false);
		model.lehrer.value = null;
		expect(patch).toHaveBeenCalledExactlyOnceWith({ idLehrer: null, wochenstundenLehrer: 0 });
		await vi.waitFor(() => expect(model.proxy.idLehrer).toBe(5));
		expect(model.proxy.wochenstundenLehrer).toBe(3);
		expect(model.pending).toEqual({});
		model.proxy.wochenstundenLehrer = -1;
		expect(model.getFehler("wochenstundenLehrer").isEmpty()).toBe(false);
	});

	test("Epochalunterricht und Schulnummer werden sofort gespeichert", () => {
		patch.mockResolvedValue(true);
		model.proxy.istEpochalunterricht = true;
		expect(patch).toHaveBeenLastCalledWith({ istEpochalunterricht: true });
		model.schule.value = Object.assign(new SchulEintrag(), { schulnummerIntern: "123456" });
		expect(patch).toHaveBeenLastCalledWith(expect.objectContaining({ schulnummer: 123456 }));
		expect(model.schule.value.schulnummerIntern).toBe("123456");
		model.schule.value = null;
		expect(patch).toHaveBeenLastCalledWith(expect.objectContaining({ schulnummer: null }));
	});

	test.each([
		{ jahrgaenge: [5], andere: [5], isUnique: false },
		{ jahrgaenge: [5, 6], andere: [6, 7], isUnique: false },
		{ jahrgaenge: [5], andere: [6], isUnique: true },
		{ jahrgaenge: [], andere: [5], isUnique: false },
		{ jahrgaenge: [5], andere: [], isUnique: false },
		{ jahrgaenge: [], andere: [], isUnique: false },
	])("gleiche Bezeichnung bei den Jahrgängen $jahrgaenge und $andere, zulässig: $isUnique", ({ jahrgaenge, andere, isUnique }) => {
		kurse.push(Object.assign(new KursDaten(), { id: 2, kuerzel: "M-GK1", idJahrgaenge: ArrayList.of(...andere) }));
		model.proxy.idJahrgaenge = ArrayList.of(...jahrgaenge);
		expect(model.getFehler("kuerzel").isEmpty()).toBe(true);
		model.proxy.kuerzel = "m-gk1";
		expect(model.getFehler("kuerzel").isEmpty()).toBe(isUnique);
	});

	test("die Bezeichnung wird auch beim Ändern der Jahrgänge geprüft", () => {
		patch.mockResolvedValue(true);
		kurse.push(Object.assign(new KursDaten(), { id: 2, kuerzel: "D-GK1", idJahrgaenge: ArrayList.of(5) }));
		model.proxy.idJahrgaenge = ArrayList.of(5);
		expect(model.getFehler("kuerzel").isEmpty()).toBe(false);
		model.proxy.idJahrgaenge = ArrayList.of(6);
		expect(model.getFehler("kuerzel").isEmpty()).toBe(true);
	});

	test("ein gültiger Kurs wird von den ASD-Validatoren nicht beanstandet", () => {
		expect(model.getAlleFehler().isEmpty()).toBe(true);
	});

	test.each([
		{ idFach: 11, meldung: "Fach des Kurses: Das Feld 'Fach' muss zulässig sein. " },
		{ idFach: 12, meldung: "Fach des Kurses: Kein Wert vorhanden." },
		{ idFach: 13, meldung: "Fach des Kurses: Der eingetragene Wert für das Feld 'Fach' ist für das ausgewählte Schuljahr nicht gültig. Bitte prüfen." },
	])("das Fach $idFach wird vom ASD-Validator gemeldet, blockiert aber nicht", ({ idFach, meldung }) => {
		const kursModel = createModelOhnePatch({ idFach });
		expect(fehlermeldungen("idFach", kursModel)).toContain(meldung);
		expect(kursModel.getBlockierendeFehler("idFach").isEmpty()).toBe(true);
	});

	test("eine unzulässige Kursart wird vom ASD-Validator gemeldet, blockiert aber nicht", () => {
		const kursModel = createModelOhnePatch({ kursartAllg: "XY" });
		expect(fehlermeldungen("kursartAllg", kursModel)).toContain("Kursart der Unterrichtsverteilungsdaten: Das Feld 'Kursart' muss zulässig sein.");
		expect(kursModel.getBlockierendeFehler("kursartAllg").isEmpty()).toBe(true);
	});

	test.each([
		{ idLehrer: null, meldung: "Lehrkraft: Kein Wert vorhanden." },
		{ idLehrer: 6, meldung: "Lehrkraft: Das Feld 'Lehrkraft' muss zulässig sein." },
	])("die Lehrkraft $idLehrer wird vom ASD-Validator gemeldet, blockiert aber nicht", ({ idLehrer, meldung }) => {
		const kursModel = createModelOhnePatch({ idLehrer });
		expect(fehlermeldungen("idLehrer", kursModel)).toContain(meldung);
		expect(kursModel.getBlockierendeFehler("idLehrer").isEmpty()).toBe(true);
	});

	test("ohne Lehrkraft werden ihre Wochenstunden auch vom ASD-Validator nicht geprüft", () => {
		const kursModel = createModelOhnePatch({ idLehrer: null, wochenstundenLehrer: -1 });
		expect(kursModel.getFehler("wochenstundenLehrer").isEmpty()).toBe(true);
	});

	test("außerhalb des aktuellen Schuljahresabschnitts wird die Statistikrelevanz der Lehrkraft nicht geprüft", () => {
		abschnitt.istAktuell = false;
		const kursModel = createModelOhnePatch({ idLehrer: 6 });
		expect(kursModel.getFehler("idLehrer").isEmpty()).toBe(true);
	});

	test("außerhalb des aktuellen Schuljahresabschnitts wird eine fehlende Lehrkraft weiterhin vom ASD-Validator gemeldet", () => {
		abschnitt.istAktuell = false;
		const kursModel = createModelOhnePatch({ idLehrer: null });
		expect(fehlermeldungen("idLehrer", kursModel)).toContain("Lehrkraft: Kein Wert vorhanden.");
	});

	test.each([
		{ idLehrer: 7, meldung: null },
		{ idLehrer: 6, meldung: "Zusätzliche Lehrkraft: Ungültige ausgewählte Lehrkraft." },
		{ idLehrer: 5, meldung: "Zusätzliche Lehrkraft: Die ausgewählte zusätzliche Lehrkraft ist bereits oben im Feld 'Lehrkraft' angegeben. Bitte prüfen." },
	])("die zusätzliche Lehrkraft $idLehrer wird mit UZL geprüft", ({ idLehrer, meldung }) => {
		const result = model.getWeitereLehrkraftValidation(idLehrer);
		const meldungen = [...result.fehler].map(fehler => fehler.getFehlermeldung());
		expect(meldungen).toEqual((meldung === null) ? [] : [meldung]);
	});

	test.each([
		{ idLehrer: 6, meldung: null },
		{ idLehrer: 5, meldung: "Zusätzliche Lehrkraft: Die ausgewählte zusätzliche Lehrkraft ist bereits oben im Feld 'Lehrkraft' angegeben. Bitte prüfen." },
	])("außerhalb des aktuellen Schuljahresabschnitts wird die zusätzliche Lehrkraft $idLehrer nur auf die Lehrkraft des Kurses geprüft", ({ idLehrer, meldung }) => {
		abschnitt.istAktuell = false;
		const result = model.getWeitereLehrkraftValidation(idLehrer);
		const meldungen = [...result.fehler].map(fehler => fehler.getFehlermeldung());
		expect(meldungen).toEqual((meldung === null) ? [] : [meldung]);
	});

	test("bei einem Kurs ohne Lehrkraft wird eine statistikrelevante zusätzliche Lehrkraft nicht beanstandet", () => {
		const kursModel = createModelOhnePatch({ idLehrer: null });
		expect(kursModel.getWeitereLehrkraftValidation(5).hasFehler).toBe(false);
	});

	test.each([
		{ wochenstunden: 2, hasFehler: false },
		{ wochenstunden: 0, hasFehler: false },
		{ wochenstunden: -1, hasFehler: true },
		{ wochenstunden: null, hasFehler: true },
	])("die Wochenstunden $wochenstunden einer zusätzlichen Lehrkraft werden mit UZW geprüft", ({ wochenstunden, hasFehler }) => {
		expect(model.getWochenstundenWeitereLehrkraftValidation(wochenstunden).hasFehler).toBe(hasFehler);
	});

	describe("Kombinierte Validatoren", () => {

		test.each<{ prop: keyof KursDaten, value: string | number | null, message: string }>([
			{ prop: "idFach", value: 0, message: "Fach des Kurses: Kein Wert vorhanden." },
			{ prop: "kursartAllg", value: "", message: "Kursart der Unterrichtsverteilungsdaten: Kein Wert vorhanden." },
			{ prop: "wochenstunden", value: null, message: "Wochenstunden des Kurses: Kein Wert vorhanden." },
			{ prop: "wochenstunden", value: -1, message: "Wochenstunden des Kurses: Der eingetragene Wert muss mindestens '0' betragen." },
			{ prop: "wochenstundenLehrer", value: null, message: "Wochenstunden der Lehrkraft: Kein Wert vorhanden." },
			{ prop: "wochenstundenLehrer", value: -1, message: "Wochenstunden der Lehrkraft: Es sind nur Werte >= 0 erlaubt" },
		])("bei $prop = '$value' erscheint nur die ASD-Meldung, das Speichern bleibt blockiert", ({ prop, value, message }) => {
			const kursModel = createModelOhnePatch({ [prop]: value });
			expect(fehlermeldungen(prop, kursModel)).toEqual([message]);
			expect(kursModel.getBlockierendeFehler(prop).isEmpty()).toBe(false);
		});

		test("bei mehr als 40 Wochenstunden bleibt die eigene Meldung stehen, das Speichern ist blockiert", () => {
			const kursModel = createModelOhnePatch({ wochenstunden: 41 });
			expect(fehlermeldungen("wochenstunden", kursModel)).toEqual(["Der Wert darf höchstens 40 sein."]);
			expect(kursModel.getBlockierendeFehler("wochenstunden").isEmpty()).toBe(false);
		});

	});

});
