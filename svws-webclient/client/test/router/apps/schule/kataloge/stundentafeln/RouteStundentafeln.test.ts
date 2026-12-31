import { beforeAll, describe, expect, test } from "vitest";

import { ServerMode } from "@core/core/types/ServerMode";

import type { RouteStundentafeln } from "~/router/apps/schule/kataloge/stundentafeln/RouteStundentafeln";
import { RouteSchuleMenuGroup } from "~/router/apps/schule/RouteSchuleMenuGroup";

describe("RouteStundentafeln", () => {

	let route: RouteStundentafeln;

	beforeAll(async () => {
		// Der Router hat einen Importzyklus (RouteNode und RouteError), daher muss RouteError vor der Route geladen werden
		await import("~/router/error/RouteError");
		route = (await import("~/router/apps/schule/kataloge/stundentafeln/RouteStundentafeln")).routeStundentafeln;
	}, 120_000);

	test("Der Katalog steht mit allen Ansichten nur im ServerMode DEV bereit, auch wenn die Endpunkte des Servers STABLE sind", () => {
		expect([route, ...route.children].map(r => [r.name, r.mode])).toEqual([
			["schule.stundentafeln", ServerMode.DEV],
			["schule.stundentafeln.daten", ServerMode.DEV],
			["schule.stundentafeln.neu", ServerMode.DEV],
			["schule.stundentafeln.gruppenprozesse", ServerMode.DEV],
		]);
	});

	test("Der Katalog ist im Menü Schule unter den Katalogen eingeordnet", async () => {
		const { routeApp } = await import("~/router/apps/RouteApp");
		const kataloge = routeApp.menuSchule.filter(r => r.menugroup === (RouteSchuleMenuGroup.KATALOGE as string)).map(r => r.text);

		expect(kataloge).toContain("Stundentafeln");
		expect(kataloge.indexOf("Stundentafeln")).toBe(kataloge.indexOf("Teilleistungsarten") - 1);
	});

});
