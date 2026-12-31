import { beforeAll, describe, expect, test, vi } from "vitest";
import { createMemoryHistory, createRouter } from "vue-router";

import type { NavigationGuard } from "~/router/NavigationGuard";
import { RouteManager } from "~/router/RouteManager";
import type { RouteNode } from "~/router/RouteNode";
import { RouteNode as RouteNodeClass } from "~/router/RouteNode";
import { RoutingStatus } from "~/router/RoutingStatus";

const target = { name: "ziel" } as RouteNode<any, any>;
const current = { name: "aktuell" } as RouteNode<any, any>;

function createGuard(isBlocked: boolean, isConfirmed: boolean) {
	return { isBlocked: vi.fn(() => isBlocked), queryConfirmation: vi.fn(() => Promise.resolve(isConfirmed)) } satisfies NavigationGuard;
}

/**
 * Prüft die Rückfrage bei den angemeldeten Guards vor einem Wechsel der Ansicht.
 */
describe("RouteManager.confirmLeave", () => {

	beforeAll(() => {
		RouteManager.create(createRouter({ history: createMemoryHistory(), routes: [] }));
		vi.spyOn(RouteNodeClass, "getNodeByName").mockReturnValue(current);
	});

	test("ohne blockierenden Guard wird nicht nachgefragt", async () => {
		const guard = createGuard(false, false);
		const unregister = RouteManager.registerGuard(guard);
		expect(await RouteManager.confirmLeave(target)).toBe(true);
		unregister();

		expect(guard.isBlocked).toHaveBeenCalledExactlyOnceWith(target, current);
		expect(guard.queryConfirmation).not.toHaveBeenCalled();
	});

	test.each([true, false])("die Antwort des blockierenden Guards ist maßgeblich (%s)", async isConfirmed => {
		const unregister = RouteManager.registerGuard(createGuard(true, isConfirmed));
		expect(await RouteManager.confirmLeave(target)).toBe(isConfirmed);
		unregister();
	});

	test("während der Rückfrage ist kein anderes Routing möglich, danach wieder", async () => {
		const guard = createGuard(true, false);
		guard.queryConfirmation.mockImplementationOnce(async () => {
			expect(await RouteManager.doRoute("/")).toBe(RoutingStatus.STOPPED_ROUTING_IS_ACTIVE);
			return false;
		});
		const unregister = RouteManager.registerGuard(guard);
		await RouteManager.confirmLeave(target);
		await RouteManager.confirmLeave(target);
		unregister();

		expect(guard.queryConfirmation).toHaveBeenCalledTimes(2);
	});

});
