import { beforeEach, describe, expect, test, vi } from "vitest";

import { SchuelerLernabschnittsdaten } from "@core/asd/data/schueler/SchuelerLernabschnittsdaten";
import { SchuelerLernabschnittStatistikGesamt } from "@core/asd/data/statistik/SchuelerLernabschnittStatistikGesamt";
import { SchuelerStatistikGesamt } from "@core/asd/data/statistik/SchuelerStatistikGesamt";
import { StatistikGesamt } from "@core/asd/data/statistik/StatistikGesamt";
import { ArrayList } from "@core/java/util/ArrayList";

import { StatistikStateImpl } from "~/states/statistik/StatistikStateImpl";

function lernabschnitt(id: number): SchuelerLernabschnittStatistikGesamt {
	return Object.assign(new SchuelerLernabschnittStatistikGesamt(), { id });
}

/** Ein Schüler der Statistik mit den angegebenen Lernabschnitten (zuerst ggf. der vorige, dann der aktuelle) */
function schueler(id: number, ...idsLernabschnitte: number[]): SchuelerStatistikGesamt {
	const s = Object.assign(new SchuelerStatistikGesamt(), { id });
	for (const idLernabschnitt of idsLernabschnitte) {
		s.lernabschnitte.add(lernabschnitt(idLernabschnitt));
	}
	return s;
}

/** Die API-Aufrufe und die genutzten Methoden des Schüler-Auswahl-States als eigene Mocks */
const mocks = vi.hoisted(() => ({
	getStatistikGesamt: vi.fn(),
	getSchuelerAuswahllisteFuerAbschnitt: vi.fn(async () => ({ schueler: [] })),
	getLehrerFuerAbschnitt: vi.fn(async () => []),
	getSchuelerLernabschnittsdatenByID: vi.fn(),
	idSelected: { value: null as number | null },
	setDaten: vi.fn(async (eintrag: { id: number }) => {
		mocks.idSelected.value = eintrag.id;
	}),
	loadLernabschnitte: vi.fn(async () => { /* erfolgreich */ }),
	unloadLernabschnitte: vi.fn(async () => { /* erfolgreich */ }),
	setLernabschnittByID: vi.fn(async () => { /* erfolgreich */ }),
	auswahlImpl: { init: vi.fn(), getEntry: (id: number) => ({ id }), setDaten: vi.fn() },
}));
mocks.auswahlImpl.setDaten = mocks.setDaten;

vi.mock("~/router/Api", () => ({
	api: { server: mocks, schema: "test" },
}));

vi.mock("~/router/RouteManager", () => ({
	RouteManager: { doRoute: vi.fn() },
}));

vi.mock("~/states/SchuleStateImpl", () => ({
	schuleStateImpl: { abschnitt: { id: 2 } },
}));

vi.mock("~/states/klassen/KlassenAuswahlStateImpl", () => ({ klassenAuswahlStateImpl: mocks.auswahlImpl }));
vi.mock("~/states/kurse/KurseAuswahlStateImpl", () => ({ kurseAuswahlStateImpl: mocks.auswahlImpl }));
vi.mock("~/states/lehrer/LehrerAuswahlStateImpl", () => ({ lehrerAuswahlStateImpl: mocks.auswahlImpl }));
vi.mock("~/states/schueler/SchuelerAuswahlStateImpl", () => ({ schuelerAuswahlStateImpl: mocks.auswahlImpl }));

vi.mock("~/states/schueler/SchuelerAuswahlState", () => ({
	useSchuelerAuswahlState: () => ({
		get idSelected() {
			return mocks.idSelected.value;
		},
		lernabschnitte: { setLernabschnittByID: mocks.setLernabschnittByID },
		loadLernabschnitte: mocks.loadLernabschnitte,
		unloadLernabschnitte: mocks.unloadLernabschnitte,
	}),
}));

function daten(id: number): SchuelerLernabschnittsdaten {
	return Object.assign(new SchuelerLernabschnittsdaten(), { id });
}

/** Statistik mit Schüler 1 (Lernabschnitte 11 vorher, 12 aktuell) und Schüler 2 (nur Lernabschnitt 22); ausgewählt ist Schüler 1 */
async function state(): Promise<StatistikStateImpl> {
	const statistik = new StatistikGesamt();
	statistik.schueler = ArrayList.of(schueler(1, 11, 12), schueler(2, 22));
	mocks.getStatistikGesamt.mockResolvedValueOnce(statistik);
	const s = new StatistikStateImpl();
	await s.init();
	await s.setSchueler(1);
	return s;
}

describe("Tests für die Lernabschnitte der Schüler im StatistikStateImpl", () => {

	beforeEach(() => {
		vi.clearAllMocks();
		mocks.idSelected.value = null;
	});

	test("Laden | Lädt die Lernabschnitte, wählt den aktuellen der Statistik aus und lädt den vorigen", async () => {
		const s = await state();
		mocks.getSchuelerLernabschnittsdatenByID.mockResolvedValueOnce(daten(11));
		await s.loadSchuelerLernabschnitte();
		expect(mocks.loadLernabschnitte).toHaveBeenCalledOnce();
		expect(mocks.setLernabschnittByID).toHaveBeenCalledWith(12);
		expect(mocks.getSchuelerLernabschnittsdatenByID).toHaveBeenCalledWith("test", 11);
		expect(s.schuelerLernabschnittVorher?.id).toBe(11);
	});

	test("Laden | Ohne vorigen Lernabschnitt wird nur der aktuelle ausgewählt", async () => {
		const s = await state();
		await s.setSchueler(2);
		await s.loadSchuelerLernabschnitte();
		expect(mocks.setLernabschnittByID).toHaveBeenCalledWith(22);
		expect(mocks.getSchuelerLernabschnittsdatenByID).not.toHaveBeenCalled();
		expect(s.schuelerLernabschnittVorher).toBeNull();
	});

	test("Schülerwechsel | Bei geladenen Lernabschnitten werden sie zum neuen Schüler ausgewählt", async () => {
		const s = await state();
		mocks.getSchuelerLernabschnittsdatenByID.mockResolvedValueOnce(daten(11));
		await s.loadSchuelerLernabschnitte();
		mocks.setLernabschnittByID.mockClear();
		await s.setSchueler(2);
		expect(mocks.setLernabschnittByID).toHaveBeenCalledWith(22);
		expect(s.schuelerLernabschnittVorher).toBeNull();
	});

	test("Schülerwechsel | Ohne geladene Lernabschnitte wird nichts ausgewählt oder geladen", async () => {
		const s = await state();
		await s.setSchueler(2);
		expect(mocks.setLernabschnittByID).not.toHaveBeenCalled();
		expect(mocks.getSchuelerLernabschnittsdatenByID).not.toHaveBeenCalled();
	});

	test("Verwerfen | Verwirft die Lernabschnitte und den vorigen, danach lädt ein Schülerwechsel nichts mehr", async () => {
		const s = await state();
		mocks.getSchuelerLernabschnittsdatenByID.mockResolvedValueOnce(daten(11));
		await s.loadSchuelerLernabschnitte();
		await s.unloadSchuelerLernabschnitte();
		expect(mocks.unloadLernabschnitte).toHaveBeenCalledOnce();
		expect(s.schuelerLernabschnittVorher).toBeNull();
		mocks.setLernabschnittByID.mockClear();
		await s.setSchueler(2);
		expect(mocks.setLernabschnittByID).not.toHaveBeenCalled();
	});

});
