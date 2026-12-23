import { flushPromises, mount } from "@vue/test-utils";
import { describe, expect, test, vi } from "vitest";

import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { ArrayList } from "@core/java/util/ArrayList";
import type { TabManager } from "@ui/ui/nav/TabManager";
import { ViewType } from "@ui/ui/nav/ViewType";

import JahrgaengeApp from "~/components/schule/kataloge/jahrgaenge/JahrgaengeApp.vue";
import { JahrgaengeAuswahlStateImpl } from "~/states/jahrgaenge/JahrgaengeAuswahlStateImpl";

const context = vi.hoisted(() => ({ jahrgaenge: [] as unknown[], state: null as unknown }));

vi.mock("~/router/Api", () => ({ api: { schema: "schema", server: { getJahrgaenge: () => Promise.resolve(ArrayList.of(...context.jahrgaenge)) } } }));
vi.mock("~/states/jahrgaenge/JahrgaengeAuswahlState", () => ({ useJahrgaengeAuswahlState: () => context.state }));
vi.mock("~/states/jahrgaenge/JahrgaengeAuswahlStateRoutingAdapter", () => ({
	jahrgaengeAuswahlStateRoutingAdapter: { hatGruppenprozesse: true, hatHinzufuegen: true, setViewHinzufuegen: () => {}, setDefaultView: () => {}, isViewRouted: () => true },
}));

const ButtonStub = { name: "ButtonStub", emits: ["click"], template: "<button @click=\"$emit('click')\"><slot /></button>" };
const AktionenStub = { name: "AktionenStub", props: { gruppenprozesse: { type: null, default: null } }, template: "<div />" };

function createJahrgang(id: number, kuerzel: string): JahrgangsDaten {
	return Object.assign(new JahrgangsDaten(), { id, kuerzel, bezeichnung: `Jahrgang ${kuerzel}`, sortierung: id, istSichtbar: true });
}

/**
 * Erzeugt den Auswahl-State, wählt erst einen Jahrgang und dann eine Mehrfachauswahl und hängt die Komponente ein.
 *
 * @param idVorherige   die ID des vorher einzeln gewählten Jahrgangs
 * @param idsAuswahl    die IDs der Jahrgänge der Mehrfachauswahl
 */
async function mountGruppenprozesse(idVorherige: number, idsAuswahl: number[]) {
	context.jahrgaenge = [createJahrgang(1, "05"), createJahrgang(2, "06"), createJahrgang(3, "07")];
	const state = new JahrgaengeAuswahlStateImpl();
	context.state = state;
	await state.init(1, true);
	state.stammdaten.setDaten(state.liste.getOrException(idVorherige));
	state.stammdaten.setDaten(null);
	await state.setMultiSelection(idsAuswahl.map(id => state.liste.getOrException(id)));
	await state.navigator.gotoGruppenprozesse(false);
	const select = vi.spyOn(state.navigator, "select").mockResolvedValue();
	const wrapper = mount(JahrgaengeApp, {
		props: { tabManager: () => ({}) as TabManager, activeViewType: ViewType.GRUPPENPROZESSE },
		global: { stubs: { SvwsUiButton: ButtonStub, GruppenprozesseAktionen: AktionenStub, SvwsUiTabBar: true, RouterView: true } },
	});
	return { wrapper, state, select };
}

/**
 * Prüft den Kopf der Gruppenprozesse der Jahrgänge, der wie bei Lehrern, Klassen und Kursen aufgebaut ist.
 */
describe("JahrgaengeApp: Kopf der Gruppenprozesse", () => {

	test("der Kopf zeigt die Mehrfachauswahl mit den Kürzeln der ausgewählten Jahrgänge und die Aktionen der Gruppenprozesse", async () => {
		const { wrapper, state } = await mountGruppenprozesse(2, [1, 3]);

		expect(wrapper.find("h2").text()).toBe("Mehrfachauswahl");
		expect(wrapper.find(".svws-subline").text()).toBe("05, 07");
		expect(wrapper.findComponent(AktionenStub).props("gruppenprozesse")).toBe(state.gruppenprozesse);
	});

	test("Auswahl aufheben wählt wieder den vorher einzeln gewählten Jahrgang", async () => {
		const { wrapper, select } = await mountGruppenprozesse(2, [1, 3]);
		const button = wrapper.findAllComponents(ButtonStub).find(b => b.text() === "Auswahl aufheben")!;
		await button.trigger("click");
		await flushPromises();

		expect(select).toHaveBeenCalledExactlyOnceWith(2);
	});

});
