import { flushPromises, mount } from "@vue/test-utils";
import { describe, expect, test, vi } from "vitest";

import { KlassenDatenMinimal } from "@core/asd/data/klassen/KlassenDatenMinimal";
import { SchuelerLeistungsdaten } from "@core/asd/data/schueler/SchuelerLeistungsdaten";
import { StundentafelTransferResponse } from "@core/core/data/jahrgang/StundentafelTransferResponse";
import SvwsUiButton from "@ui/ui/controls/SvwsUiButton.vue";

import JahrgaengeStundentafelTransferModal from "~/components/schule/kataloge/jahrgaenge/stundentafel/JahrgaengeStundentafelTransferModal.vue";

const state = vi.hoisted(() => ({
	stundentafel: { bezeichnung: "Tafel A" },
	klassen: [] as unknown[],
	transfer: vi.fn(),
	hatKompetenzKlasse: (idKlasse: number) => idKlasse !== 8,
}));

vi.mock("~/states/jahrgaenge/JahrgaengeAuswahlState", () => ({ useJahrgaengeAuswahlState: () => ({ stundentafel: state }) }));
vi.mock("@ui/states/AbschnittState", () => ({ useAbschnittState: () => ({ auswahl: { schuljahr: 2026, abschnitt: 1 } }) }));

function mountModal() {
	return mount(JahrgaengeStundentafelTransferModal, {
		slots: { default: `<template #default="{ openModal }"><button class="oeffnen" @click="openModal()">Übernehmen</button></template>` },
		global: {
			stubs: {
				SvwsUiModal: { props: ["show"], template: "<div v-if='show'><slot name='modalDescription' /><slot name='modalContent' /><div class='aktionen'><slot name='modalActions' /></div></div>" },
				SvwsUiCheckbox: { props: ["modelValue", "disabled"], emits: ["update:modelValue"], template: "<label class='checkbox' :data-disabled='disabled' @click=\"$emit('update:modelValue', true)\"><slot /></label>" },
			},
		},
	});
}

/**
 * Prüft das Modal zum Übernehmen der Fächer einer Stundentafel in die Leistungsdaten der Klassen des Jahrgangs.
 */
describe("JahrgaengeStundentafelTransferModal", () => {

	test("Die Rückmeldung nach dem Übernehmen steht in getrennten Zeilen", async () => {
		state.klassen = [Object.assign(new KlassenDatenMinimal(), { id: 7, kuerzel: "5a" })];
		const response = new StundentafelTransferResponse();
		response.idsSchueler.add(501);
		response.leistungsdaten.add(new SchuelerLeistungsdaten());
		response.idsSchuelerFachVorhanden.add(501);
		state.transfer.mockResolvedValueOnce(response);
		const wrapper = mountModal();
		await wrapper.find(".oeffnen").trigger("click");
		await wrapper.findAll(".checkbox").find(c => c.text() === "5a")!.trigger("click");
		await wrapper.findAllComponents(SvwsUiButton).find(b => b.text().trim() === "Übernehmen")!.trigger("click");
		await flushPromises();

		expect(state.transfer).toHaveBeenCalledWith([7]);
		const lines = wrapper.findAll("div").map(d => d.text());
		expect(lines).toContain("Für 1 Schüler wurden insgesamt 1 Leistungsdaten angelegt.");
		expect(lines).toContain("Bei 1 Schülern war mindestens ein Fach bereits vorhanden und wurde übersprungen.");
	});

	test("Klassen ohne Kompetenz sind nicht wählbar und werden mit „Alle Klassen“ nicht ausgewählt", async () => {
		state.klassen = [Object.assign(new KlassenDatenMinimal(), { id: 7, kuerzel: "5a" }), Object.assign(new KlassenDatenMinimal(), { id: 8, kuerzel: "5b" })];
		state.transfer.mockResolvedValueOnce(new StundentafelTransferResponse());
		const wrapper = mountModal();
		await wrapper.find(".oeffnen").trigger("click");

		expect(wrapper.findAll(".checkbox").find(c => c.text() === "5b")!.attributes("data-disabled")).toBe("true");
		expect(wrapper.findAll(".checkbox").find(c => c.text() === "5a")!.attributes("data-disabled")).toBe("false");
		await wrapper.findAll(".checkbox").find(c => c.text() === "Alle Klassen")!.trigger("click");
		await wrapper.findAllComponents(SvwsUiButton).find(b => b.text().trim() === "Übernehmen")!.trigger("click");
		await flushPromises();

		expect(state.transfer).toHaveBeenCalledWith([7]);
	});

});
