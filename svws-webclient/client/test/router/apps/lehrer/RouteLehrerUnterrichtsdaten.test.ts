import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ServerMode } from "@core/core/types/ServerMode";

import type { RouteLehrerUnterrichtsdaten } from "~/router/apps/lehrer/RouteLehrerUnterrichtsdaten";

const kompetenzen = vi.hoisted(() => new Set<unknown>());

vi.mock("@ui/states/BenutzerState", () => ({ useBenutzerState: () => ({ benutzerHatKompetenz: (k: unknown) => kompetenzen.has(k) }) }));
vi.mock("~/router/apps/lehrer/RouteLehrer", () => ({
	routeLehrer: { getRouteDefaultChild: (params: object) => ({ name: "lehrer", params }), getRoute: () => ({ name: "lehrer" }) },
}));

describe("RouteLehrerUnterrichtsdaten", () => {

	let route: RouteLehrerUnterrichtsdaten;

	beforeAll(async () => {
		// Der Router hat einen Importzyklus (RouteNode und RouteError), daher muss RouteError vor der Route geladen werden
		await import("~/router/error/RouteError");
		route = (await import("~/router/apps/lehrer/RouteLehrerUnterrichtsdaten")).routeLehrerUnterrichtsdaten;
	}, 120_000);

	beforeEach(() => {
		kompetenzen.clear();
	});

	test("Die Ansicht steht im ServerMode STABLE bereit, wie die Endpunkte des Servers", () => {
		expect(route.mode).toBe(ServerMode.STABLE);
	});

	test("Mit beiden Kompetenzen ist die Ansicht sichtbar", () => {
		kompetenzen.add(BenutzerKompetenz.LEHRER_PERSONALDATEN_ANSEHEN);
		kompetenzen.add(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN);
		expect(route.hidden({ id: "5" })).toBe(false);
	});

	test.each([
		["nur Personaldaten", BenutzerKompetenz.LEHRER_PERSONALDATEN_ANSEHEN],
		["nur Unterrichtsverteilung", BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN],
	])("Mit nur einer Kompetenz (%s) wird zur Standardansicht des Lehrers umgeleitet", (_, kompetenz) => {
		kompetenzen.add(kompetenz);
		expect(route.hidden({ id: "5" })).toEqual({ name: "lehrer", params: { id: 5 } });
	});

});
