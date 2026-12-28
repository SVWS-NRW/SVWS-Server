import { flushPromises, shallowMount } from "@vue/test-utils";
import { beforeEach, describe, expect, test, vi } from "vitest";

import { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";

import KlassenUnterrichteStundentafelModal from "~/components/klassen/unterrichte/KlassenUnterrichteStundentafelModal.vue";
import type { KlassenStundentafelEintrag } from "~/states/klassen/KlassenStundentafelBuilder";

const context = vi.hoisted(() => ({
	unterrichtsdaten: {
		klasse: null as unknown,
		stundentafelEintraege: [] as unknown[],
		getKuerzelFach: (id: number) => `F${id}`,
		getKuerzelLehrer: (id: number) => `L${id}`,
		addStundentafel: vi.fn(),
	},
	stundentafeln: { getStundentafeln: () => [], update: vi.fn() },
}));

vi.mock("~/states/klassen/KlassenAuswahlState", () => ({ useKlassenAuswahlState: () => context }));

function eintrag(key: string, idFach: number, istVorausgewaehlt: boolean): KlassenStundentafelEintrag {
	return { key, idFach, istVorausgewaehlt, kursartAllg: "PUK", wochenstunden: 3, idLehrer: null, istEpochal: false, gewichtungAllgemeinbildend: 1,
		kurse: [], idsSchueler: new Set([1]) };
}

/**
 * Prüft die Auswahl des Unterrichts beim Erstellen einer Stundentafel.
 */
describe("KlassenUnterrichteStundentafelModal", () => {

	beforeEach(() => {
		vi.clearAllMocks();
		context.unterrichtsdaten.klasse = Object.assign(new KlassenDaten(), { kuerzel: "5a", idJahrgang: 1 });
		context.unterrichtsdaten.stundentafelEintraege = [eintrag("A", 1, true), eintrag("B", 1, false), eintrag("C", 2, false)];
	});

	function mountModal() {
		const grid = {
			name: "UiTableGrid", props: ["manager"],
			template: "<table><tr v-for='row in context.unterrichtsdaten.stundentafelEintraege' :key='row.key' :data-key='row.key'><slot :row='row' /></tr></table>",
			setup: () => ({ context }),
		};
		const wrapper = shallowMount(KlassenUnterrichteStundentafelModal, {
			props: { show: true },
			global: { stubs: { UiTableGrid: grid, SvwsUiModal: { template: "<div><slot name='modalContent' /><slot name='modalActions' /></div>" },
				SvwsUiButton: { template: "<button><slot /></button>" } } },
		});
		return {
			wrapper,
			clickRow: (key: string) => wrapper.find(`tr[data-key=${key}] td:last-child`).trigger("click"),
			create: async () => {
				await wrapper.findAll("button")[1].trigger("click");
				await flushPromises();
			},
		};
	}

	test("Weitere Zeilen eines ausgewählten Faches sind mit Begründung gesperrt, andere lassen sich anklicken", async () => {
		const { wrapper, clickRow, create } = mountModal();
		expect(wrapper.find("tr[data-key=B]").text()).toContain("Fach bereits ausgewählt");
		await clickRow("B");
		await clickRow("C");
		await create();
		expect(context.unterrichtsdaten.addStundentafel).toHaveBeenCalledExactlyOnceWith("Stundentafel 5a",
			[expect.objectContaining({ key: "A" }), expect.objectContaining({ key: "C" })], false);
		expect(context.stundentafeln.update).toHaveBeenCalledTimes(1);
	});

	test("Nach dem Abwählen kann die andere Zeile des Faches gewählt werden", async () => {
		const { clickRow, create } = mountModal();
		await clickRow("A");
		await clickRow("B");
		await create();
		expect(context.unterrichtsdaten.addStundentafel).toHaveBeenCalledExactlyOnceWith("Stundentafel 5a", [expect.objectContaining({ key: "B" })], false);
	});

	test("Ohne Auswahl wird keine Stundentafel erstellt", async () => {
		const { clickRow, create } = mountModal();
		await clickRow("A");
		await create();
		expect(context.unterrichtsdaten.addStundentafel).not.toHaveBeenCalled();
	});

});
