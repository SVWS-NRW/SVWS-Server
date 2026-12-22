import { beforeEach, describe, expect, test, vi } from "vitest";

import { ViewType } from "@ui/ui/nav/ViewType";

import type { RouteData } from "~/router/RouteData";
import { GenericAuswahlStateRoutingAdapter } from "~/states/GenericAuswahlStateRoutingAdapter";

const { isCurrentRouteOfType } = vi.hoisted(() => ({ isCurrentRouteOfType: vi.fn((_type: unknown) => false) }));
vi.mock("~/router/RouteManager", () => ({ RouteManager: { isCurrentRouteOfType } }));

describe("GenericAuswahlStateRoutingAdapter.isViewRouted", () => {

	const adapter = new GenericAuswahlStateRoutingAdapter({ route: {} as RouteData<any>, addID: () => {} });

	beforeEach(() => {
		isCurrentRouteOfType.mockClear();
	});

	test("die Default-Ansicht gilt immer als geroutet", () => {
		expect(adapter.isViewRouted(ViewType.DEFAULT)).toBe(true);
		expect(isCurrentRouteOfType).not.toHaveBeenCalled();
	});

	test("andere Ansichten gelten erst als geroutet, wenn die aktuelle Route diesen View-Typ hat", () => {
		expect(adapter.isViewRouted(ViewType.HINZUFUEGEN)).toBe(false);
		isCurrentRouteOfType.mockReturnValueOnce(true);
		expect(adapter.isViewRouted(ViewType.HINZUFUEGEN)).toBe(true);
		expect(isCurrentRouteOfType).toHaveBeenLastCalledWith(ViewType.HINZUFUEGEN);
	});

});
