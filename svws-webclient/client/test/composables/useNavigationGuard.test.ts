import { mount } from "@vue/test-utils";
import { afterEach, beforeEach, describe, expect, test, vi } from "vitest";
import { defineComponent } from "vue";

import type { NavigationGuard } from "~/router/NavigationGuard";
import type { RouteNode } from "~/router/RouteNode";

const mocks = vi.hoisted(() => ({
	guards: new Set<NavigationGuard>(),
}));

vi.mock("~/router/RouteManager", () => ({
	RouteManager: {
		registerGuard: (guard: NavigationGuard) => {
			mocks.guards.add(guard);
			return () => mocks.guards.delete(guard);
		},
	},
}));

import { useNavigationGuard } from "~/composables/useNavigationGuard";

/** Die Knoten einer Navigation, für den Guard ohne Bedeutung */
const knoten = {} as RouteNode<any, any>;
const anderer = {} as RouteNode<any, any>;

describe("useNavigationGuard", () => {

	let handle: ReturnType<typeof useNavigationGuard>;
	let wrapper: ReturnType<typeof mount> | null = null;

	beforeEach(() => {
		mocks.guards.clear();
		wrapper = mount(defineComponent({
			setup() {
				handle = useNavigationGuard();
				return () => null;
			},
		}));
	});

	afterEach(() => {
		wrapper?.unmount();
	});

	/** Der angemeldete Guard */
	function guard(): NavigationGuard {
		expect(mocks.guards.size).toBe(1);
		return [...mocks.guards][0];
	}

	test("ohne Eingaben blockiert der Guard keine Navigation", () => {
		expect(guard().isBlocked(anderer, knoten)).toBe(false);
	});

	test("mit Eingaben blockiert der Guard jede Navigation, auch auf denselben Knoten", () => {
		handle.isDirty.value = true;
		expect(guard().isBlocked(anderer, knoten)).toBe(true);
		expect(guard().isBlocked(knoten, knoten)).toBe(true);
	});

	test("Abbrechen im Dialog hält die Navigation an, die Eingaben bleiben", async () => {
		handle.isDirty.value = true;
		const bestaetigt = guard().queryConfirmation(anderer);
		expect(handle.query.isOpen).toBe(true);
		handle.query.reply("cancel");
		await expect(bestaetigt).resolves.toBe(false);
		expect(handle.isDirty.value).toBe(true);
		expect(guard().isBlocked(anderer, knoten)).toBe(true);
	});

	test("Verwerfen im Dialog lässt die Navigation zu", async () => {
		handle.isDirty.value = true;
		const bestaetigt = guard().queryConfirmation(anderer);
		handle.query.reply("discard");
		await expect(bestaetigt).resolves.toBe(true);
		expect(guard().isBlocked(anderer, knoten)).toBe(false);
	});

	test("Speichern oder Abbrechen im Formular navigiert ohne Rückfrage", async () => {
		handle.isDirty.value = true;
		const blockiert = await handle.withoutGuard(async () => guard().isBlocked(anderer, knoten));
		expect(blockiert).toBe(false);
		expect(handle.isDirty.value).toBe(false);
	});

	test("schlägt das Speichern fehl, so gelten die Eingaben wieder als ungespeichert", async () => {
		handle.isDirty.value = true;
		const fehler = new Error("Speichern fehlgeschlagen");
		await expect(handle.withoutGuard(async () => {
			throw fehler;
		})).rejects.toBe(fehler);
		expect(handle.isDirty.value).toBe(true);
		expect(guard().isBlocked(anderer, knoten)).toBe(true);
	});

	test("der Guard ist nur angemeldet, solange die Komponente eingehängt ist", () => {
		handle.isDirty.value = true;
		expect(mocks.guards.size).toBe(1);
		wrapper?.unmount();
		wrapper = null;
		expect(mocks.guards.size).toBe(0);
	});

});
