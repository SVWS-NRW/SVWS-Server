import { flushPromises, mount } from "@vue/test-utils";
import { describe, expect, test, vi } from "vitest";
import { reactive } from "vue";

import { KlassenDatenMinimal } from "@core/asd/data/klassen/KlassenDatenMinimal";
import { SchuelerLeistungsdaten } from "@core/asd/data/schueler/SchuelerLeistungsdaten";
import { StundentafelTransferResponse } from "@core/core/data/jahrgang/StundentafelTransferResponse";
import SvwsUiButton from "@ui/ui/controls/SvwsUiButton.vue";

import StundentafelnTransferModal from "~/components/schule/kataloge/stundentafeln/daten/StundentafelnTransferModal.vue";

const state = vi.hoisted(() => ({
	stammdaten: { id: 1, isSaving: false, daten: { bezeichnung: "Tafel A", idJahrgang: 5 as number | null } },
	klassen: [] as unknown[],
	transferBlockReason: null as string | null,
	transfer: vi.fn(),
	hatKompetenzKlasse: (idKlasse: number) => idKlasse !== 8,
}));

vi.mock("~/states/stundentafeln/StundentafelnAuswahlState", () => ({ useStundentafelnAuswahlState: () => reactive(state) }));
vi.mock("@ui/states/AbschnittState", () => ({ useAbschnittState: () => ({ auswahl: { schuljahr: 2026, abschnitt: 1 } }) }));

function mountModal() {
	return mount(StundentafelnTransferModal, {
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
 * Prüft das Modal zum Übernehmen der Fächer einer Stundentafel in die Leistungsdaten ausgewählter Klassen.
 */
describe("StundentafelnTransferModal", () => {

	test("Die Rückmeldung nach dem Übernehmen steht in getrennten Zeilen", async () => {
		state.klassen = [{ jahrgang: { id: 5, kuerzel: "05" }, klassen: [Object.assign(new KlassenDatenMinimal(), { id: 7, kuerzel: "5a" })] }];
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
		expect(lines).toContain("Bei 1 Schülern geprüft, 1 Leistungsdaten angelegt.");
		expect(lines).toContain("Bei 1 Schülern war mindestens ein Fach bereits vorhanden und wurde übersprungen.");
	});

	test("Klassen ohne Kompetenz sind nicht wählbar und werden mit „Alle Klassen“ nicht ausgewählt", async () => {
		state.klassen = [{ jahrgang: { id: 5, kuerzel: "05" }, klassen: [Object.assign(new KlassenDatenMinimal(), { id: 7, kuerzel: "5a" }), Object.assign(new KlassenDatenMinimal(), { id: 8, kuerzel: "5b" })] }];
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

	test("Die Klassen werden nur bei einer jahrgangsübergreifenden Stundentafel nach Jahrgang gruppiert, vorausgewählt ist keine", async () => {
		state.klassen = [
			{ jahrgang: { id: 5, kuerzel: "05" }, klassen: [Object.assign(new KlassenDatenMinimal(), { id: 7, kuerzel: "5a" })] },
			{ jahrgang: { id: 6, kuerzel: "06" }, klassen: [Object.assign(new KlassenDatenMinimal(), { id: 9, kuerzel: "6a" })] },
		];
		const wrapper = mountModal();
		await wrapper.find(".oeffnen").trigger("click");
		expect(wrapper.text()).not.toContain("Jahrgang 05");

		state.stammdaten.daten.idJahrgang = null;
		const wrapperJU = mountModal();
		await wrapperJU.find(".oeffnen").trigger("click");
		state.stammdaten.daten.idJahrgang = 5;
		expect(wrapperJU.text()).toMatch(/Jahrgang 05\s*5a\s*Jahrgang 06\s*6a/);
		expect(wrapperJU.findAllComponents(SvwsUiButton).find(b => b.text().trim() === "Übernehmen")!.props("disabled")).toBe(true);
	});

	test("Ohne passende Klassen steht ein Hinweis statt der Auswahl", async () => {
		state.klassen = [];
		const wrapper = mountModal();
		await wrapper.find(".oeffnen").trigger("click");

		expect(wrapper.text()).toContain("Im Schuljahresabschnitt gibt es keine zur Stundentafel passenden Klassen.");
		expect(wrapper.findAll(".checkbox")).toHaveLength(0);
	});

	test("Beim Wechsel der Stundentafel wird das Modal geschlossen und beim erneuten Öffnen ist keine Klasse ausgewählt", async () => {
		state.klassen = [{ jahrgang: { id: 5, kuerzel: "05" }, klassen: [Object.assign(new KlassenDatenMinimal(), { id: 7, kuerzel: "5a" })] }];
		const wrapper = mountModal();
		await wrapper.find(".oeffnen").trigger("click");
		await wrapper.findAll(".checkbox").find(c => c.text() === "5a")!.trigger("click");
		expect(wrapper.findAllComponents(SvwsUiButton).find(b => b.text().trim() === "Übernehmen")!.props("disabled")).toBe(false);

		reactive(state).stammdaten.id = 2;
		await flushPromises();
		expect(wrapper.findAll(".checkbox")).toHaveLength(0);

		await wrapper.find(".oeffnen").trigger("click");
		expect(wrapper.findAllComponents(SvwsUiButton).find(b => b.text().trim() === "Übernehmen")!.props("disabled")).toBe(true);
	});

	test("Das Ergebnis einer Übernahme erscheint nicht bei einer inzwischen gewählten anderen Stundentafel", async () => {
		state.klassen = [{ jahrgang: { id: 5, kuerzel: "05" }, klassen: [Object.assign(new KlassenDatenMinimal(), { id: 7, kuerzel: "5a" })] }];
		let finish: (response: StundentafelTransferResponse) => void = () => {};
		state.transfer.mockReturnValueOnce(new Promise<StundentafelTransferResponse>(resolve => finish = resolve));
		const wrapper = mountModal();
		await wrapper.find(".oeffnen").trigger("click");
		await wrapper.findAll(".checkbox").find(c => c.text() === "5a")!.trigger("click");
		await wrapper.findAllComponents(SvwsUiButton).find(b => b.text().trim() === "Übernehmen")!.trigger("click");

		reactive(state).stammdaten.id = 3;
		await flushPromises();
		await wrapper.find(".oeffnen").trigger("click");
		finish(new StundentafelTransferResponse());
		await flushPromises();

		expect(wrapper.text()).not.toContain("Leistungsdaten angelegt");
		expect(wrapper.findAll(".checkbox").map(c => c.text())).toContain("5a");
	});

	test("Ausgewählte Klassen, die nicht mehr zur Stundentafel passen, werden nicht übernommen", async () => {
		const klasse5a = Object.assign(new KlassenDatenMinimal(), { id: 7, kuerzel: "5a" });
		const klasse5c = Object.assign(new KlassenDatenMinimal(), { id: 9, kuerzel: "5c" });
		state.klassen = [{ jahrgang: { id: 5, kuerzel: "05" }, klassen: [klasse5a, klasse5c] }];
		state.transfer.mockClear();
		state.transfer.mockResolvedValueOnce(new StundentafelTransferResponse());
		const wrapper = mountModal();
		const button = () => wrapper.findAllComponents(SvwsUiButton).find(b => b.text().trim() === "Übernehmen")!;
		await wrapper.find(".oeffnen").trigger("click");
		await wrapper.findAll(".checkbox").find(c => c.text() === "Alle Klassen")!.trigger("click");

		reactive(state).klassen = [];
		await flushPromises();
		expect(button().props("disabled")).toBe(true);

		reactive(state).klassen = [{ jahrgang: { id: 5, kuerzel: "05" }, klassen: [klasse5c] }];
		await flushPromises();
		await button().trigger("click");
		await flushPromises();
		expect(state.transfer).toHaveBeenCalledExactlyOnceWith([9]);
	});

	test("Das Ergebnis einer Übernahme erscheint nicht, wenn das Modal inzwischen für dieselbe Stundentafel neu geöffnet wurde", async () => {
		state.klassen = [{ jahrgang: { id: 5, kuerzel: "05" }, klassen: [Object.assign(new KlassenDatenMinimal(), { id: 7, kuerzel: "5a" })] }];
		let finish: (response: StundentafelTransferResponse) => void = () => {};
		state.transfer.mockReturnValueOnce(new Promise<StundentafelTransferResponse>(resolve => finish = resolve));
		const wrapper = mountModal();
		const button = (text: string) => wrapper.findAllComponents(SvwsUiButton).find(b => b.text().trim() === text)!;
		await wrapper.find(".oeffnen").trigger("click");
		await wrapper.findAll(".checkbox").find(c => c.text() === "5a")!.trigger("click");
		await button("Übernehmen").trigger("click");
		await button("Abbrechen").trigger("click");

		await wrapper.find(".oeffnen").trigger("click");
		await wrapper.findAll(".checkbox").find(c => c.text() === "5a")!.trigger("click");
		expect(button("Übernehmen").props("disabled")).toBe(true);
		finish(new StundentafelTransferResponse());
		await flushPromises();

		expect(wrapper.text()).not.toContain("Leistungsdaten angelegt");
		expect(button("Übernehmen").props("disabled")).toBe(false);
	});

	test("Während die Stundentafel gespeichert wird, ist das Übernehmen gesperrt", async () => {
		state.klassen = [{ jahrgang: { id: 5, kuerzel: "05" }, klassen: [Object.assign(new KlassenDatenMinimal(), { id: 7, kuerzel: "5a" })] }];
		state.stammdaten.isSaving = true;
		const wrapper = mountModal();
		const button = () => wrapper.findAllComponents(SvwsUiButton).find(b => b.text().trim() === "Übernehmen")!;
		await wrapper.find(".oeffnen").trigger("click");
		await wrapper.findAll(".checkbox").find(c => c.text() === "5a")!.trigger("click");
		expect(button().props("disabled")).toBe(true);

		reactive(state).stammdaten.isSaving = false;
		await flushPromises();
		expect(button().props("disabled")).toBe(false);
	});

	test("Wird die Stundentafel bei geöffnetem Modal unsichtbar, so ist das Übernehmen gesperrt und der Grund wird angezeigt", async () => {
		state.klassen = [{ jahrgang: { id: 5, kuerzel: "05" }, klassen: [Object.assign(new KlassenDatenMinimal(), { id: 7, kuerzel: "5a" })] }];
		const wrapper = mountModal();
		const button = () => wrapper.findAllComponents(SvwsUiButton).find(b => b.text().trim() === "Übernehmen")!;
		await wrapper.find(".oeffnen").trigger("click");
		await wrapper.findAll(".checkbox").find(c => c.text() === "5a")!.trigger("click");
		expect(button().props("disabled")).toBe(false);

		reactive(state).transferBlockReason = "Die Stundentafel ist nicht sichtbar.";
		await flushPromises();
		expect(button().props("disabled")).toBe(true);
		expect(wrapper.text()).toContain("Die Stundentafel ist nicht sichtbar.");
		state.transferBlockReason = null;
	});

});
