import { flushPromises, mount } from "@vue/test-utils";
import { describe, expect, test, vi } from "vitest";

import { SchuelerLeistungsdaten } from "@core/asd/data/schueler/SchuelerLeistungsdaten";
import { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import { StundentafelFach } from "@core/core/data/jahrgang/StundentafelFach";
import { StundentafelTransferResponse } from "@core/core/data/jahrgang/StundentafelTransferResponse";
import { ArrayList } from "@core/java/util/ArrayList";
import SvwsUiButton from "@ui/ui/controls/SvwsUiButton.vue";

import StundentafelZuweisenModal from "~/components/stundentafel/StundentafelZuweisenModal.vue";

const liste = {
	getFachText: (f: StundentafelFach) => `Fach ${f.idFach}`,
	getLehrerKuerzel: () => "",
};

function createStundentafel(id: number, ...idsFaecher: number[]): Stundentafel {
	const faecher = new ArrayList<StundentafelFach>();
	idsFaecher.forEach(idFach => faecher.add(Object.assign(new StundentafelFach(), { id: idFach, idFach })));
	return Object.assign(new Stundentafel(), { id, bezeichnung: `Stundentafel ${id}`, faecher });
}

function mountModal(stundentafeln: Stundentafel[]) {
	const assign = vi.fn((_: number) => Promise.resolve(new StundentafelTransferResponse()));
	const wrapper = mount(StundentafelZuweisenModal, {
		props: { stundentafeln, liste, target: "der Schüler der Klasse 5a", assign },
		slots: { default: `<template #default="{ openModal }"><button class="oeffnen" @click="openModal()">Zuweisen</button></template>` },
		global: { stubs: { SvwsUiModal: { props: ["show"], template: "<div v-if='show'><slot name='modalDescription' /><slot name='modalContent' /><div class='aktionen'><slot name='modalActions' /></div></div>" } } },
	});
	return { wrapper, assign };
}

function findButton(wrapper: ReturnType<typeof mountModal>["wrapper"], text: string) {
	const result = wrapper.findAllComponents(SvwsUiButton).find(b => b.text().trim() === text);
	if (result === undefined) {
		throw new Error("Knopf nicht gefunden: " + text);
	}
	return result;
}

/**
 * Prüft das Modal zum Zuweisen einer Stundentafel: Liste links, Vorschau der Fächer rechts, Übernahme der Auswahl.
 */
describe("StundentafelZuweisenModal", () => {

	test("Beim Öffnen ist die erste Stundentafel ausgewählt und ihre Fächer werden in der Vorschau angezeigt", async () => {
		const { wrapper } = mountModal([createStundentafel(1, 11, 12), createStundentafel(2, 21)]);
		await wrapper.find(".oeffnen").trigger("click");

		const options = wrapper.findAll("[role='option']");
		expect(options.map(o => o.attributes("aria-selected"))).toEqual(["true", "false"]);
		expect(wrapper.text()).toContain("Fach 11");
		expect(wrapper.text()).toContain("Fach 12");
		expect(wrapper.text()).not.toContain("Fach 21");
	});

	test("Die Auswahl einer anderen Stundentafel wechselt die Vorschau, Übernehmen nutzt die ausgewählte Stundentafel", async () => {
		const { wrapper, assign } = mountModal([createStundentafel(1, 11), createStundentafel(2, 21)]);
		await wrapper.find(".oeffnen").trigger("click");
		await wrapper.findAll("[role='option']")[1].trigger("click");

		expect(wrapper.text()).toContain("Fach 21");
		expect(wrapper.text()).not.toContain("Fach 11");

		await findButton(wrapper, "Übernehmen").trigger("click");
		await flushPromises();

		expect(assign).toHaveBeenCalledWith(2);
		expect(wrapper.text()).toContain("Es wurden 0 Leistungsdaten angelegt.");
	});

	test("Die Rückmeldung nach dem Übernehmen steht in getrennten Zeilen", async () => {
		const { wrapper, assign } = mountModal([createStundentafel(1, 11)]);
		const response = new StundentafelTransferResponse();
		response.leistungsdaten.add(new SchuelerLeistungsdaten());
		response.idsSchuelerFachVorhanden.add(501);
		response.idsSchuelerFachVorhanden.add(502);
		assign.mockResolvedValueOnce(response);
		await wrapper.find(".oeffnen").trigger("click");
		await findButton(wrapper, "Übernehmen").trigger("click");
		await flushPromises();

		const lines = wrapper.findAll("div").map(d => d.text());
		expect(lines).toContain("Es wurden 1 Leistungsdaten angelegt.");
		expect(lines).toContain("Bei 2 Schülern war mindestens ein Fach bereits vorhanden und wurde übersprungen.");
	});

});
