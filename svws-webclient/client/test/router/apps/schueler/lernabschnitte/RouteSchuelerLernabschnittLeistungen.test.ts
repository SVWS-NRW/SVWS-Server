import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

const lernabschnitte = vi.hoisted(() => ({ stundentafeln: { update: vi.fn() } }));

vi.mock("~/states/schueler/SchuelerAuswahlState", () => ({ useSchuelerAuswahlState: () => ({ lernabschnitte }) }));
vi.mock("~/router/apps/schueler/RouteSchueler", () => ({ routeSchueler: {} }));

/** Die geschützte Methode update der Route mit dem Parameter isEntering */
type Update = { update: (to: unknown, to_params: object, from: unknown, from_params: object, isEntering: boolean) => Promise<unknown> };

/**
 * Prüft, dass die Ansicht der Leistungsdaten die Stundentafeln für das Zuweisen beim Betreten neu lädt,
 * nicht aber beim Wechsel des Lernabschnitts innerhalb der Ansicht.
 */
describe("RouteSchuelerLernabschnittLeistungen", () => {

	let route: Update;

	beforeAll(async () => {
		// Der Router hat einen Importzyklus (RouteNode und RouteError), daher muss RouteError vor der Route geladen werden
		await import("~/router/error/RouteError");
		route = (await import("~/router/apps/schueler/lernabschnitte/RouteSchuelerLernabschnittLeistungen")).routeSchuelerLernabschnittLeistungen as unknown as Update;
	}, 120_000);

	beforeEach(() => {
		vi.clearAllMocks();
	});

	test("Lädt die Stundentafeln nur beim Betreten der Ansicht", async () => {
		await route.update(undefined, {}, undefined, {}, true);
		expect(lernabschnitte.stundentafeln.update).toHaveBeenCalledTimes(1);

		await route.update(undefined, {}, undefined, {}, false);
		expect(lernabschnitte.stundentafeln.update).toHaveBeenCalledTimes(1);
	});

});
