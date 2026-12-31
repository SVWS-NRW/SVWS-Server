import { beforeEach, describe, expect, test, vi } from "vitest";

import { ViewType } from "@ui/ui/nav/ViewType";

import type { RouteData } from "~/router/RouteData";
import { RoutingStatus } from "~/router/RoutingStatus";
import { GenericAuswahlStateRoutingAdapter } from "~/states/GenericAuswahlStateRoutingAdapter";

const { doRoute, confirmLeave, isCurrentRouteOfType } = vi.hoisted(() => ({ doRoute: vi.fn(), confirmLeave: vi.fn(), isCurrentRouteOfType: vi.fn((_type: unknown) => false) }));
vi.mock("~/router/RouteManager", () => ({ RouteManager: { doRoute, confirmLeave, isCurrentRouteOfType } }));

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

describe("GenericAuswahlStateRoutingAdapter.gotoWithoutSelection", () => {

	const getRoute = vi.fn((params: unknown) => ({ name: "liste", params }));
	const neu = { name: "liste.neu" };
	const parent: { getRoute: typeof getRoute, selectedChildRecord: unknown } = { getRoute, selectedChildRecord: neu };
	const defaultView = { name: "liste.daten", parent };
	const setView = vi.fn();
	const adapter = new GenericAuswahlStateRoutingAdapter({ route: { defaultView, setView } as unknown as RouteData<any>, addID: () => {} });

	beforeEach(() => {
		vi.clearAllMocks();
		parent.selectedChildRecord = neu;
	});

	test("die bisherige Ansicht ist schon beim Routing nicht mehr als Kind-Route gemerkt, damit nicht zu ihr umgeleitet wird", async () => {
		doRoute.mockImplementationOnce(async () => {
			expect(parent.selectedChildRecord).toBeUndefined();
			return RoutingStatus.SUCCESS;
		});
		await adapter.gotoWithoutSelection();

		expect(parent.selectedChildRecord).toBeUndefined();
	});

	test.each([RoutingStatus.SUCCESS, RoutingStatus.STOPPED_ROUTING_IS_ACTIVE])("wechselt ohne ID zur Route der Auswahlliste und setzt die Default-Ansicht (Status %s)", async status => {
		doRoute.mockResolvedValueOnce(status);

		expect(await adapter.gotoWithoutSelection()).toBe(status);
		expect(doRoute).toHaveBeenCalledExactlyOnceWith({ name: "liste", params: { id: "" } });
		expect(setView).toHaveBeenCalledExactlyOnceWith(defaultView, [defaultView]);
	});

	test("ein abgelehntes Routing ändert die Ansicht nicht", async () => {
		doRoute.mockResolvedValueOnce(RoutingStatus.ERROR);

		expect(await adapter.gotoWithoutSelection()).toBe(RoutingStatus.ERROR);
		expect(setView).not.toHaveBeenCalled();
		expect(parent.selectedChildRecord).toBe(neu);
	});

});

describe("GenericAuswahlStateRoutingAdapter.confirmLeave", () => {

	const gruppenprozesse = { name: "liste.gruppenprozesse" };
	const hinzufuegen = { name: "liste.neu" };
	const adapter = new GenericAuswahlStateRoutingAdapter({ route: {}, gruppenprozesse, hinzufuegen, addID: () => {} } as unknown as ConstructorParameters<typeof GenericAuswahlStateRoutingAdapter>[0]);

	beforeEach(() => {
		confirmLeave.mockReset();
	});

	test.each([[ViewType.GRUPPENPROZESSE, gruppenprozesse], [ViewType.HINZUFUEGEN, hinzufuegen]])("fragt für die Ansicht %s mit deren Route nach", async (type, route) => {
		confirmLeave.mockResolvedValueOnce(false);
		expect(await adapter.confirmLeave(type)).toBe(false);
		expect(confirmLeave).toHaveBeenCalledExactlyOnceWith(route);
	});

	test("ohne Route zu der Ansicht wird nicht nachgefragt", async () => {
		expect(await adapter.confirmLeave(ViewType.NEU)).toBe(true);
		expect(confirmLeave).not.toHaveBeenCalled();
	});

});
