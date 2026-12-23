import { beforeAll, describe, expect, test, vi } from "vitest";

import { ServerMode } from "@core/core/types/ServerMode";

import type { RouteJahrgaengeStundentafel } from "~/router/apps/schule/kataloge/jahrgaenge/RouteJahrgaengeStundentafel";

vi.mock("~/router/apps/schule/kataloge/jahrgaenge/RouteJahrgaenge", () => ({ routeJahrgaenge: {} }));
vi.mock("~/states/jahrgaenge/JahrgaengeAuswahlState", () => ({ useJahrgaengeAuswahlState: () => ({}) }));

describe("RouteJahrgaengeStundentafel", () => {

	let route: RouteJahrgaengeStundentafel;

	beforeAll(async () => {
		// Der Router hat einen Importzyklus (RouteNode und RouteError), daher muss RouteError vor der Route geladen werden
		await import("~/router/error/RouteError");
		route = (await import("~/router/apps/schule/kataloge/jahrgaenge/RouteJahrgaengeStundentafel")).routeJahrgaengeStundentafel;
	}, 120_000);

	test("Der Reiter Stundentafel steht nur im ServerMode DEV bereit, auch wenn die Endpunkte des Servers STABLE sind", () => {
		expect(route.mode).toBe(ServerMode.DEV);
	});

});
