import { mount } from "@vue/test-utils";
import { beforeEach, describe, expect, test, vi } from "vitest";

import { ViewType } from "@ui/ui/nav/ViewType";

import KurseApp from "~/components/kurse/KurseApp.vue";

const kurseAuswahlState = vi.hoisted(() => ({
	navigator: { activeViewType: "" as unknown, isViewRouted: true },
	stammdaten: { hasDaten: false, vorherige: undefined },
	liste: {
		auswahlExists: () => true,
		auswahlSorted: () => Object.assign([] as unknown[], { size: () => 0 }),
	},
	lehrer: new Map(),
	gruppenprozesse: {
		query: undefined,
		hasPending: false,
		isPatchAllowed: true,
		patchHinweise: [] as string[],
		pendingSummary: [],
		clearPending: vi.fn(),
		patchMultiple: vi.fn(async () => { /* Der Server wird nicht gebraucht. */ }),
	},
}));

vi.mock("~/states/kurse/KurseAuswahlState", () => ({
	useKurseAuswahlState: () => kurseAuswahlState,
}));

function mountView(viewType: ViewType, hasPending: boolean) {
	kurseAuswahlState.navigator.activeViewType = viewType;
	kurseAuswahlState.gruppenprozesse.hasPending = hasPending;
	return mount(KurseApp, {
		props: { tabManager: vi.fn(), activeViewType: viewType },
		global: {
			stubs: {
				"svws-ui-tab-bar": true,
				"svws-ui-navigation-guard-modal": true,
				"kurs-folgeaenderungen-modal": true,
			},
		},
	});
}

function getHeaderButtons(wrapper: ReturnType<typeof mountView>): string[] {
	return wrapper.findAll(".svws-ui-header--actions button").map(b => b.text());
}

/**
 * Prüft die Aktionen der Gruppenprozesse im Header der Kurse-App: Speichern und Zurücksetzen erscheinen oberhalb der Tabbar,
 * aber nur in der Ansicht der Gruppenprozesse und nur, wenn ausstehende Änderungen vorliegen.
 */
describe("KurseApp", () => {

	beforeEach(() => {
		vi.clearAllMocks();
	});

	test("zeigt Speichern und Zurücksetzen im Header, wenn in den Gruppenprozessen Änderungen ausstehen", async () => {
		const wrapper = mountView(ViewType.GRUPPENPROZESSE, true);

		expect(getHeaderButtons(wrapper)).toEqual(["Speichern", "Zurücksetzen"]);
		await wrapper.findAll(".svws-ui-header--actions button")[1].trigger("click");
		expect(kurseAuswahlState.gruppenprozesse.clearPending).toHaveBeenCalledTimes(1);
	});

	test("blendet Speichern und Zurücksetzen aus, wenn keine Änderungen ausstehen", () => {
		const wrapper = mountView(ViewType.GRUPPENPROZESSE, false);

		expect(getHeaderButtons(wrapper)).toEqual([]);
	});

	test("zeigt Speichern und Zurücksetzen außerhalb der Gruppenprozesse nicht an", () => {
		const wrapper = mountView(ViewType.HINZUFUEGEN, true);

		expect(getHeaderButtons(wrapper)).toEqual([]);
	});

});
