import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import type { RouteJahrgaengeGruppenprozesse } from "~/router/apps/schule/kataloge/jahrgaenge/RouteJahrgaengeGruppenprozesse";

const state = vi.hoisted(() => ({ loadGruppenprozesse: vi.fn() }));

vi.mock("~/states/jahrgaenge/JahrgaengeAuswahlState", () => ({ useJahrgaengeAuswahlState: () => state }));

type Update = (to: unknown, toParams: unknown, from: unknown, fromParams: unknown, isEntering: boolean) => Promise<unknown>;

describe("RouteJahrgaengeGruppenprozesse", () => {

	let route: RouteJahrgaengeGruppenprozesse;

	beforeAll(async () => {
		// Der Router hat einen Importzyklus (RouteNode und RouteError), daher muss RouteError vor der Route geladen werden
		await import("~/router/error/RouteError");
		route = (await import("~/router/apps/schule/kataloge/jahrgaenge/RouteJahrgaengeGruppenprozesse")).routeJahrgaengeGruppenprozesse;
	}, 120_000);

	beforeEach(() => {
		state.loadGruppenprozesse.mockReset();
		state.loadGruppenprozesse.mockResolvedValue(undefined);
	});

	function update(isEntering: boolean): Promise<unknown> {
		return (route as unknown as { update: Update }).update.call(route, route, {}, undefined, {}, isEntering);
	}

	test.each([true, false])("Die Daten für die Gruppenprozesse werden bei jedem Routing geladen, nach der Umleitung des Routers gilt die Route nicht mehr als neu betreten (isEntering: %s)", async (isEntering) => {
		expect(await update(isEntering)).toBeUndefined();
		expect(state.loadGruppenprozesse).toHaveBeenCalledOnce();
	});

});
