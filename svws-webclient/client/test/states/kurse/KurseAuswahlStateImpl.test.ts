import { describe, expect, test, vi } from "vitest";

import { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";

import { KurseAuswahlStateImpl } from "~/states/kurse/KurseAuswahlStateImpl";

vi.mock("@ui/states/ApiStatusState", async () => {
	const { ApiStatusStateImpl } = await import("@ui/states/ApiStatusStateImpl");
	const status = new ApiStatusStateImpl();
	return { useApiStatusState: () => status };
});
vi.mock("~/router/Api", () => ({ api: { server: {}, schema: "test" } }));
vi.mock("~/router/RouteManager", () => ({ RouteManager: { doRoute: vi.fn() } }));
vi.mock("~/states/SchuleStateImpl", () => ({ schuleStateImpl: { schuljahr: 2025 } }));

describe("KurseAuswahlStateImpl", () => {

	test("es werden nur die IDs der statistikrelevanten Lehrkräfte geliefert", () => {
		const state = new KurseAuswahlStateImpl();
		state.lehrer.set([5, 6, 7].map(id => Object.assign(new LehrerListeEintrag(), { id, istRelevantFuerStatistik: id !== 6 })));

		expect([...state.getIdsStatistikrelevanteLehrer()]).toEqual([5, 7]);
	});

	test("ohne Lehrkräfte ist die Liste der IDs leer", () => {
		const state = new KurseAuswahlStateImpl();

		expect(state.getIdsStatistikrelevanteLehrer().isEmpty()).toBe(true);
	});

});
