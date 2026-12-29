import { beforeAll, describe, expect, test, vi } from "vitest";

import { Schulform } from "@core/asd/types/schule/Schulform";

import type { KlassenAuswahlStateImpl } from "~/states/klassen/KlassenAuswahlStateImpl";

const schule = vi.hoisted(() => ({ schulform: null as unknown }));

vi.mock("~/router/Api", () => ({ api: { server: {}, schema: "test" } }));
vi.mock("~/router/RouteManager", () => ({ RouteManager: { doRoute: vi.fn() } }));
vi.mock("@ui/states/SchuleState", () => ({ useSchuleState: () => schule }));

describe("KlassenAuswahlStateImpl: Fachklassen und Parallelität je Schulform", () => {

	let state: KlassenAuswahlStateImpl;

	beforeAll(async () => {
		// Der Router hat einen Importzyklus (RouteNode und RouteError), daher muss RouteError vor dem State geladen werden
		await import("~/router/error/RouteError");
		state = (await import("~/states/klassen/KlassenAuswahlStateImpl")).klassenAuswahlStateImpl;
	}, 120_000);

	test.each([Schulform.BK, Schulform.SB, Schulform.HI])("Bei der Schulform %s werden Fachklassen gepflegt", (schulform) => {
		schule.schulform = schulform;
		expect(state.mitFachklassen).toBe(true);
	});

	test.each([Schulform.GY, Schulform.WB, Schulform.G])("Bei der Schulform %s werden keine Fachklassen gepflegt", (schulform) => {
		schule.schulform = schulform;
		expect(state.mitFachklassen).toBe(false);
	});

	test.each([Schulform.BK, Schulform.SB])("Bei der Schulform %s wird die Parallelität nicht gepflegt", (schulform) => {
		schule.schulform = schulform;
		expect(state.mitParallelitaet).toBe(false);
	});

	test.each([Schulform.HI, Schulform.GY, Schulform.WB, Schulform.G])("Bei der Schulform %s wird die Parallelität gepflegt", (schulform) => {
		schule.schulform = schulform;
		expect(state.mitParallelitaet).toBe(true);
	});

});
