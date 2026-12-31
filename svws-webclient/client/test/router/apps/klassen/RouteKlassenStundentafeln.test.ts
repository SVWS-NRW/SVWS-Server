import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { ServerMode } from "@core/core/types/ServerMode";

const klassenState = vi.hoisted(() => ({
	stundentafeln: { update: vi.fn() },
	gruppenprozesse: { register: vi.fn() },
	stammdaten: { hasDaten: true },
	unterrichtsdaten: { hasDaten: true, id: 7 },
	loadUnterrichtsdaten: vi.fn(),
	unloadUnterrichtsdaten: vi.fn(),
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

	let routeUnterrichte: Update & { mode: ServerMode, leave: () => Promise<void> };
	let routeGruppenprozesse: Update;

	beforeAll(async () => {
		// Der Router hat einen Importzyklus (RouteNode und RouteError), daher muss RouteError vor den Routen geladen werden
		await import("~/router/error/RouteError");
		routeUnterrichte = (await import("~/router/apps/klassen/RouteKlassenUnterrichte")).routeKlassenUnterrichte as unknown as typeof routeUnterrichte;
		routeGruppenprozesse = (await import("~/router/apps/klassen/RouteKlassenAllgemeinesGruppenprozesse")).routeKlassenAllgemeinesGruppenprozesse as unknown as Update;
	}, 120_000);

	beforeEach(() => {
		vi.clearAllMocks();
	});

	test("Unterrichte: Lädt die Stundentafeln nur beim Betreten der Ansicht", async () => {
		await routeUnterrichte.update(undefined, {}, undefined, {}, true);
		expect(klassenState.stundentafeln.update).toHaveBeenCalledTimes(1);

		await routeUnterrichte.update(undefined, {}, undefined, {}, false);
		expect(klassenState.stundentafeln.update).toHaveBeenCalledTimes(1);
	});

	test.each([true, false])("Gruppenprozesse: Lädt die Stundentafeln bei jedem Routing, nach der Umleitung des Routers gilt die Route nicht mehr als neu betreten (isEntering: %s)", async (isEntering) => {
		await routeGruppenprozesse.update(undefined, {}, undefined, {}, isEntering);
		expect(klassenState.stundentafeln.update).toHaveBeenCalledTimes(1);
	});

	test("Unterrichte: Lädt den Unterricht bei einer anderen Klasse und verwirft ihn beim Verlassen, nur im DEV-Modus", async () => {
		expect(routeUnterrichte.mode).toBe(ServerMode.DEV);

		await routeUnterrichte.update(undefined, { id: "7" }, undefined, {}, false);
		expect(klassenState.loadUnterrichtsdaten).not.toHaveBeenCalled();

		await routeUnterrichte.update(undefined, { id: "8" }, undefined, {}, false);
		expect(klassenState.loadUnterrichtsdaten).toHaveBeenCalledTimes(1);

		await routeUnterrichte.leave();
		expect(klassenState.unloadUnterrichtsdaten).toHaveBeenCalledTimes(1);
	});

});
