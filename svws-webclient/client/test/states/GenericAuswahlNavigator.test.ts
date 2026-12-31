import { describe, expect, test, vi } from "vitest";

import { ViewType } from "@ui/ui/nav/ViewType";

import { RoutingStatus } from "~/router/RoutingStatus";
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

describe("GenericAuswahlNavigator.select ohne ID", () => {

	/** Erzeugt einen Navigator in der angegebenen Ansicht */
	async function createNavigator(viewType: ViewType, idFirstFiltered: number | null, status: RoutingStatus = RoutingStatus.SUCCESS) {
		const host = {
			hasEntry: () => true,
			getFirstFilteredId: () => idFirstFiltered,
			setEntry: vi.fn(async (_id: number) => {}),
			clearSelection: vi.fn(),
			loadMultiple: async () => {},
			commit: vi.fn(),
		} satisfies GenericAuswahlNavigatorHost;
		const adapter = {
			hatHinzufuegen: true,
			hatGruppenprozesse: true,
			setViewHinzufuegen: vi.fn(),
			goto: vi.fn(async () => status),
			gotoWithoutSelection: vi.fn(async () => status),
		};
		const navigator = new GenericAuswahlNavigator(adapter as unknown as GenericAuswahlStateRoutingAdapter, host);
		if (viewType === ViewType.HINZUFUEGEN) {
			await navigator.gotoHinzufuegen(false);
		} else if (viewType === ViewType.GRUPPENPROZESSE) {
			await navigator.gotoGruppenprozesse(false);
		}
		vi.clearAllMocks();
		return { navigator, host, adapter };
	}

	const andereAnsichten = [["Hinzufügen", ViewType.HINZUFUEGEN], ["Gruppenprozesse", ViewType.GRUPPENPROZESSE]] as const;

	test.each(andereAnsichten)("%s | wählt den ersten Eintrag der gefilterten Liste", async (_, viewType) => {
		const { navigator, host, adapter } = await createNavigator(viewType, 3);
		await navigator.select(null);

		expect(adapter.goto).toHaveBeenCalledExactlyOnceWith(3, true);
		expect(host.setEntry).toHaveBeenCalledExactlyOnceWith(3);
		expect(navigator.activeViewType).toBe(ViewType.DEFAULT);
	});

	test.each([RoutingStatus.SUCCESS, RoutingStatus.STOPPED_ROUTING_IS_ACTIVE])("ohne Einträge wird die Default-Ansicht ohne Auswahl angezeigt (Status %s)", async status => {
		const { navigator, host, adapter } = await createNavigator(ViewType.HINZUFUEGEN, null, status);
		await navigator.select(null);

		expect(adapter.gotoWithoutSelection).toHaveBeenCalledOnce();
		expect(adapter.goto).not.toHaveBeenCalled();
		expect(host.setEntry).not.toHaveBeenCalled();
		expect(host.clearSelection).toHaveBeenCalledOnce();
		expect(navigator.activeViewType).toBe(ViewType.DEFAULT);
	});

	test("wird das Routing abgelehnt, z.B. durch einen Guard, so bleibt die Ansicht bestehen", async () => {
		const { navigator, host } = await createNavigator(ViewType.HINZUFUEGEN, null, RoutingStatus.ERROR);
		await navigator.select(null);

		expect(navigator.activeViewType).toBe(ViewType.HINZUFUEGEN);
		expect(host.clearSelection).not.toHaveBeenCalled();
	});

	test("in der Default-Ansicht geschieht bei leerer gefilterter Liste weiterhin nichts", async () => {
		const { navigator, host, adapter } = await createNavigator(ViewType.DEFAULT, null);
		await navigator.select(null);

		expect(adapter.goto).not.toHaveBeenCalled();
		expect(adapter.gotoWithoutSelection).not.toHaveBeenCalled();
		expect(host.setEntry).not.toHaveBeenCalled();
	});

});

describe("GenericAuswahlNavigator Wechsel der Ansicht bei ungespeicherten Eingaben", () => {

	/** Erzeugt einen Navigator in der angegebenen Ansicht, bei dem die Rückfrage mit der angegebenen Antwort beantwortet wird */
	async function createNavigator(viewType: ViewType, isConfirmed: boolean) {
		const host = {
			hasEntry: () => true,
			getFirstFilteredId: () => 1,
			setEntry: async () => {},
			clearSelection: vi.fn(),
			loadMultiple: vi.fn(async () => {}),
			commit: vi.fn(),
		} satisfies GenericAuswahlNavigatorHost;
		const adapter = {
			hatHinzufuegen: true,
			hatGruppenprozesse: true,
			hatSchnelleingabe: true,
			setViewHinzufuegen: vi.fn(),
			confirmLeave: vi.fn(async (_type: ViewType) => isConfirmed),
			gotoGruppenprozesse: vi.fn(async () => RoutingStatus.SUCCESS),
			gotoHinzufuegen: vi.fn(async () => RoutingStatus.SUCCESS),
			gotoSchnelleingabe: vi.fn(async () => RoutingStatus.SUCCESS),
		};
		const navigator = new GenericAuswahlNavigator(adapter as unknown as GenericAuswahlStateRoutingAdapter, host);
		if (viewType === ViewType.HINZUFUEGEN) {
			await navigator.gotoHinzufuegen(false);
		} else if (viewType === ViewType.GRUPPENPROZESSE) {
			await navigator.gotoGruppenprozesse(false);
		}
		vi.clearAllMocks();
		return { navigator, host, adapter };
	}

	test("Gruppenprozesse | die bisherige Ansicht bleibt bis zur Antwort auf die Rückfrage aktiv", async () => {
		const { navigator, adapter } = await createNavigator(ViewType.HINZUFUEGEN, true);
		adapter.confirmLeave.mockImplementationOnce(async () => {
			expect(navigator.activeViewType).toBe(ViewType.HINZUFUEGEN);
			return true;
		});
		await navigator.gotoGruppenprozesse(true);

		expect(adapter.confirmLeave).toHaveBeenCalledExactlyOnceWith(ViewType.GRUPPENPROZESSE);
		expect(adapter.gotoGruppenprozesse).toHaveBeenCalledOnce();
		expect(navigator.activeViewType).toBe(ViewType.GRUPPENPROZESSE);
	});

	test("Gruppenprozesse | bei Ablehnung bleibt die Ansicht bestehen und die Mehrfachauswahl wird aufgehoben", async () => {
		const { navigator, host, adapter } = await createNavigator(ViewType.HINZUFUEGEN, false);
		await navigator.gotoGruppenprozesse(true);

		expect(navigator.activeViewType).toBe(ViewType.HINZUFUEGEN);
		expect(adapter.gotoGruppenprozesse).not.toHaveBeenCalled();
		expect(host.clearSelection).toHaveBeenCalledOnce();
		expect(host.commit).toHaveBeenCalledOnce();
	});

	test("Hinzufügen | bei Ablehnung bleiben die Gruppenprozesse mit der Mehrfachauswahl bestehen", async () => {
		const { navigator, host, adapter } = await createNavigator(ViewType.GRUPPENPROZESSE, false);
		await navigator.gotoHinzufuegen(true);

		expect(adapter.confirmLeave).toHaveBeenCalledExactlyOnceWith(ViewType.HINZUFUEGEN);
		expect(navigator.activeViewType).toBe(ViewType.GRUPPENPROZESSE);
		expect(adapter.gotoHinzufuegen).not.toHaveBeenCalled();
		expect(host.clearSelection).not.toHaveBeenCalled();
	});

	test("Schnelleingabe | bei Ablehnung bleibt die Ansicht bestehen", async () => {
		const { navigator, adapter } = await createNavigator(ViewType.HINZUFUEGEN, false);
		await navigator.gotoSchnelleingabe(true, 1);

		expect(navigator.activeViewType).toBe(ViewType.HINZUFUEGEN);
		expect(adapter.gotoSchnelleingabe).not.toHaveBeenCalled();
	});

	test("ohne Routing, d.h. beim Aufruf aus dem Routing heraus, wird nicht nachgefragt", async () => {
		const { navigator, adapter } = await createNavigator(ViewType.HINZUFUEGEN, false);
		await navigator.gotoGruppenprozesse(false);

		expect(adapter.confirmLeave).not.toHaveBeenCalled();
		expect(navigator.activeViewType).toBe(ViewType.GRUPPENPROZESSE);
	});

});
