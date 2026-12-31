import { beforeAll, describe, expect, test, vi } from "vitest";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ServerMode } from "@core/core/types/ServerMode";

import type { RouteSchuelerLernabschnittVersetzungAbschluss } from "~/router/apps/schueler/lernabschnitte/RouteSchuelerLernabschnittVersetzungAbschluss";

const states = vi.hoisted(() => ({ schule: { schulform: null as unknown }, server: { hasDev: false } }));

vi.mock("@ui/states/SchuleState", () => ({ useSchuleState: () => states.schule }));
vi.mock("@ui/states/ServerState", () => ({ useServerState: () => states.server }));
vi.mock("~/states/SchuleStateImpl", () => ({ schuleStateImpl: states.schule }));
vi.mock("~/states/schueler/SchuelerAuswahlState", () => ({ useSchuelerAuswahlState: vi.fn() }));
vi.mock("~/router/apps/schueler/RouteSchueler", () => ({ routeSchueler: {} }));
vi.mock("~/states/BenutzerStateImpl", () => ({ benutzerStateImpl: { authenticated: true } }));

describe("RouteSchuelerLernabschnittVersetzungAbschluss", () => {

	let route: RouteSchuelerLernabschnittVersetzungAbschluss;

	beforeAll(async () => {
		new JsonCoreTypeReaderStatic().readAll();
		// Der Router hat einen Importzyklus (RouteNode und RouteError), daher muss RouteError vor der Route geladen werden
		await import("~/router/error/RouteError");
		route = (await import("~/router/apps/schueler/lernabschnitte/RouteSchuelerLernabschnittVersetzungAbschluss")).routeSchuelerLernabschnittVersetzungAbschluss;
	}, 120_000);

	test.each([
		["R", false, true],
		["R", true, true],
		["GE", false, false],
		["GE", true, true],
	] as const)("Freigabe | Schulform %s, Entwicklungsmodus %s: verfügbar %s", (schulform, hasDev, erwartet) => {
		states.schule.schulform = Schulform[schulform];
		states.server.hasDev = hasDev;
		expect(route.mode).toBe(ServerMode.DEV);
		expect(route.hatSchulform()).toBe(erwartet);
	});

});
