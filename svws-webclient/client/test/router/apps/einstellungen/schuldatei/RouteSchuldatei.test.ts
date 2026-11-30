import { beforeAll, describe, expect, test, vi } from "vitest";

import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";

import type { RouteSchuldatei } from "~/router/apps/einstellungen/schuldatei/RouteSchuldatei";

vi.mock("~/states/SchuldateiStateImpl", () => ({ schuldateiStateImpl: { updateInfo: vi.fn() } }));

describe("RouteSchuldatei", () => {

	let route: RouteSchuldatei;

	beforeAll(async () => {
		// Der Router hat einen Importzyklus (RouteNode und RouteError), daher muss RouteError vor der Route geladen werden
		await import("~/router/error/RouteError");
		route = (await import("~/router/apps/einstellungen/schuldatei/RouteSchuldatei")).routeSchuldatei;
	}, 120_000);

	test("Die Ansicht steht im ServerMode STABLE bereit, wie die Endpunkte des Servers", () => {
		expect(route.mode).toBe(ServerMode.STABLE);
		for (const serverMode of [ServerMode.STABLE, ServerMode.BETA, ServerMode.ALPHA, ServerMode.DEV]) {
			expect(route.mode.checkServerMode(serverMode), `Server im Modus ${serverMode.name()}`).toBe(true);
		}
	});

	test("Die Ansicht ist nur für Administratoren erreichbar", () => {
		// Die benötigten Kompetenzen sind geschützt, daher der Zugriff über eine Typumwandlung
		expect(Array.from((route as unknown as { _kompetenzenBenoetigt: Set<BenutzerKompetenz> })._kompetenzenBenoetigt)).toEqual([BenutzerKompetenz.ADMIN]);
	});

});
