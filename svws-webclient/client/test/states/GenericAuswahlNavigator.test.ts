import { describe, expect, test, vi } from "vitest";

import { ViewType } from "@ui/ui/nav/ViewType";

import type { GenericAuswahlNavigatorHost } from "~/states/GenericAuswahlNavigator";
import { GenericAuswahlNavigator } from "~/states/GenericAuswahlNavigator";
import type { GenericAuswahlStateRoutingAdapter } from "~/states/GenericAuswahlStateRoutingAdapter";

function createHost(): GenericAuswahlNavigatorHost {
	return {
		hasEntry: () => false,
		getFirstFilteredId: () => null,
		setEntry: async () => {},
		clearSelection: vi.fn(),
		loadMultiple: async () => {},
		commit: vi.fn(),
	};
}

function createAdapter(routedTypes: ViewType[]) {
	const isViewRouted = vi.fn((type: ViewType) => routedTypes.includes(type));
	const adapter = {
		hatHinzufuegen: true,
		setViewHinzufuegen: vi.fn(),
		isViewRouted,
	} as unknown as GenericAuswahlStateRoutingAdapter;
	return { adapter, isViewRouted };
}

describe("GenericAuswahlNavigator.isViewRouted", () => {

	test("fragt den Routing-Adapter mit dem aktiven View-Typ", async () => {
		const { adapter, isViewRouted } = createAdapter([ViewType.DEFAULT]);
		const navigator = new GenericAuswahlNavigator(adapter, createHost());
		await navigator.gotoHinzufuegen(false);

		expect(navigator.isViewRouted).toBe(false);
		expect(isViewRouted).toHaveBeenLastCalledWith(ViewType.HINZUFUEGEN);
	});

	test("ist true, sobald die Route zum aktiven View-Typ passt", async () => {
		const { adapter } = createAdapter([ViewType.DEFAULT, ViewType.HINZUFUEGEN]);
		const navigator = new GenericAuswahlNavigator(adapter, createHost());
		await navigator.gotoHinzufuegen(false);

		expect(navigator.isViewRouted).toBe(true);
	});

});
