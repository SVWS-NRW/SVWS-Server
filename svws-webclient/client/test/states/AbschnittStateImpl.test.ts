import { beforeEach, describe, expect, test, vi } from "vitest";

import { SchuleStammdaten } from "@core/asd/data/schule/SchuleStammdaten";
import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";

import { AbschnittStateImpl } from "~/states/AbschnittStateImpl";

const mocks = vi.hoisted(() => ({
	setAbschnitt: vi.fn(),
}));

vi.mock("~/router/RouteManager", () => ({
	RouteManager: { instance: { setAbschnitt: mocks.setAbschnitt } },
}));

vi.mock("~/states/SchuleStateImpl", () => ({
	schuleStateImpl: {},
}));

function abschnitt(id: number, schuljahr: number, nummer: number): Schuljahresabschnitt {
	const result = new Schuljahresabschnitt();
	result.id = id;
	result.schuljahr = schuljahr;
	result.abschnitt = nummer;
	return result;
}

function erzeugeState(): AbschnittStateImpl {
	const stammdaten = new SchuleStammdaten();
	stammdaten.abschnitte.add(abschnitt(1, 2025, 1));
	stammdaten.abschnitte.add(abschnitt(2, 2025, 2));
	stammdaten.idSchuljahresabschnitt = 1;
	const state = new AbschnittStateImpl();
	state.init(stammdaten);
	return state;
}

describe("AbschnittStateImpl", () => {

	beforeEach(() => {
		mocks.setAbschnitt.mockReset();
	});

	test("gotoAbschnitt stößt nur das Routing an und lässt die Auswahl unverändert", async () => {
		const state = erzeugeState();
		await state.gotoAbschnitt(2);
		expect(mocks.setAbschnitt).toHaveBeenCalledWith(2);
		expect(state.auswahl.id).toBe(1);
	});

	test("setAuswahlFromRoute übernimmt den Abschnitt der Route ohne Routing", () => {
		const state = erzeugeState();
		state.setAuswahlFromRoute(2);
		expect(state.auswahl.id).toBe(2);
		expect(mocks.setAbschnitt).not.toHaveBeenCalled();
	});

	test("setAuswahlFromRoute mit unbekannter ID wirft und lässt die Auswahl unverändert", () => {
		const state = erzeugeState();
		expect(() => state.setAuswahlFromRoute(99)).toThrow();
		expect(state.auswahl.id).toBe(1);
		expect(mocks.setAbschnitt).not.toHaveBeenCalled();
	});

});
