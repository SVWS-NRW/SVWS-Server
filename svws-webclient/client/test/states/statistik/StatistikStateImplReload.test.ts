import { beforeEach, describe, expect, test, vi } from "vitest";

import { StatistikGesamt } from "@core/asd/data/statistik/StatistikGesamt";

import { StatistikStateImpl } from "~/states/statistik/StatistikStateImpl";

/** Die API-Aufrufe und die Auswahl-States als eigene Mocks */
const mocks = vi.hoisted(() => ({
	getStatistikGesamt: vi.fn(),
	getSchuelerAuswahllisteFuerAbschnitt: vi.fn(async () => ({ schueler: [] })),
	getLehrerFuerAbschnitt: vi.fn(async () => []),
	auswahlImpl: { init: vi.fn() },
}));

/** Statt der Registrierung im AppContext liefert useApiStatusState eine eigene Instanz des API-Status */
vi.mock("@ui/states/ApiStatusState", async () => {
	const { ApiStatusStateImpl } = await import("@ui/states/ApiStatusStateImpl");
	const status = new ApiStatusStateImpl();
	return { useApiStatusState: () => status };
});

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

/** Lässt den Abruf der Gesamtstatistik offen, bis die zurückgegebene Funktion aufgerufen wird */
function haltePendingStatistik(): (fehler?: Error) => void {
	let beende: (fehler?: Error) => void = () => { /* wird gesetzt */ };
	mocks.getStatistikGesamt.mockReturnValueOnce(new Promise<StatistikGesamt>((resolve, reject) => {
		beende = (fehler?: Error) => (fehler === undefined) ? resolve(new StatistikGesamt()) : reject(fehler);
	}));
	return (fehler?: Error) => beende(fehler);
}

describe("Tests für das Aktualisieren der Daten im StatistikStateImpl", () => {

	beforeEach(() => {
		vi.clearAllMocks();
	});

	test("Aktualisieren | Während des Ladens ist der Vorgang gesetzt, danach nicht mehr", async () => {
		const state = new StatistikStateImpl();
		const beende = haltePendingStatistik();
		const laden = state.reload();
		expect(state.hasPendingReload).toBe(true);
		beende();
		await laden;
		expect(state.hasPendingReload).toBe(false);
	});

	test("Aktualisieren | Ein zweites Aktualisieren während des Ladens lädt nicht erneut", async () => {
		const state = new StatistikStateImpl();
		const beende = haltePendingStatistik();
		const erstes = state.reload();
		await state.reload();
		expect(state.hasPendingReload).toBe(true);
		beende();
		await erstes;
		expect(mocks.getStatistikGesamt).toHaveBeenCalledOnce();
		expect(state.hasPendingReload).toBe(false);
	});

	test("Aktualisieren | Auch im Fehlerfall ist der Vorgang danach beendet", async () => {
		const state = new StatistikStateImpl();
		const beende = haltePendingStatistik();
		const laden = state.reload();
		beende(new Error("Fehler"));
		await expect(laden).rejects.toThrow("Fehler");
		expect(state.hasPendingReload).toBe(false);
	});

	test("Betreten | Das Initialisieren setzt den Vorgang nicht", async () => {
		const state = new StatistikStateImpl();
		const beende = haltePendingStatistik();
		const laden = state.init();
		expect(state.hasPendingReload).toBe(false);
		beende();
		await laden;
	});

});
