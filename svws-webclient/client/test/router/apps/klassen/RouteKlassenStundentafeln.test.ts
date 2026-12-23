import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

const klassenState = vi.hoisted(() => ({
	stundentafeln: { update: vi.fn() },
	gruppenprozesse: { register: vi.fn() },
}));

vi.mock("~/states/klassen/KlassenAuswahlState", () => ({ useKlassenAuswahlState: () => klassenState }));
vi.mock("~/states/klassen/KlassenDatenBereich", () => ({ KlassenDatenBereich: { SCHLUESSEL: "klassendaten" } }));

/** Die geschützte Methode update der Routen mit dem Parameter isEntering */
type Update = { update: (to: unknown, to_params: object, from: unknown, from_params: object, isEntering: boolean) => Promise<unknown> };

/**
 * Prüft, dass die Ansichten der Klassen mit der Zuweisung von Stundentafeln die Stundentafeln beim Betreten neu laden,
 * nicht aber beim Wechsel der Klasse innerhalb der Ansicht.
 */
describe("Klassen-Routen: Laden der Stundentafeln", () => {

	let routeDaten: Update;
	let routeGruppenprozesse: Update;

	beforeAll(async () => {
		// Der Router hat einen Importzyklus (RouteNode und RouteError), daher muss RouteError vor den Routen geladen werden
		await import("~/router/error/RouteError");
		routeDaten = (await import("~/router/apps/klassen/RouteKlassenDaten")).routeKlassenDaten as unknown as Update;
		routeGruppenprozesse = (await import("~/router/apps/klassen/RouteKlassenAllgemeinesGruppenprozesse")).routeKlassenAllgemeinesGruppenprozesse as unknown as Update;
	}, 120_000);

	beforeEach(() => {
		vi.clearAllMocks();
	});

	test.each([["Daten", () => routeDaten], ["Gruppenprozesse", () => routeGruppenprozesse]])("%s: Lädt die Stundentafeln nur beim Betreten der Ansicht", async (_, route) => {
		await route().update(undefined, {}, undefined, {}, true);
		expect(klassenState.stundentafeln.update).toHaveBeenCalledTimes(1);

		await route().update(undefined, {}, undefined, {}, false);
		expect(klassenState.stundentafeln.update).toHaveBeenCalledTimes(1);
	});

});
