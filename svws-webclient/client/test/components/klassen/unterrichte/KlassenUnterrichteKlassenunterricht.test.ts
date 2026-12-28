import { flushPromises, shallowMount } from "@vue/test-utils";
import { beforeEach, describe, expect, test, vi } from "vitest";

import { LehrerUnterrichtKursartResponse } from "@core/core/data/lehrer/LehrerUnterrichtKursartResponse";
import { ArrayList } from "@core/java/util/ArrayList";
import { ValidationResult } from "@ui/validation/ValidationResult";

import KlassenUnterrichteKlassenunterricht from "~/components/klassen/unterrichte/KlassenUnterrichteKlassenunterricht.vue";
import type { KlassenUnterrichtRow, KlassenUnterrichtSchuelerGruppe } from "~/states/klassen/KlassenUnterrichtsdatenState";

const unterrichtsdaten = vi.hoisted(() => ({
	daten: null,
	klassenunterricht: [] as unknown[],
	lehrkraefte: [],
	kursartenKlassenunterricht: [],
	schuljahr: 2025,
	hatKompetenzUnterricht: true,
	canChangeKursart: true,
	getLehrkraft: () => null,
	getKuerzelFach: () => "M",
	getKuerzelLehrer: () => "",
	getSchuelerNames: (ids: Iterable<number>) => [...ids].map(id => ({ id, name: `N${id}` })),
	findKlassenunterricht: vi.fn(),
	checkKursartKlassenunterricht: vi.fn(),
	patchKursartKlassenunterricht: vi.fn(),
	addSchuelerToKlassenunterricht: vi.fn(),
	loadGesperrteSchuelerKlassenunterricht: vi.fn(),
}));

vi.mock("~/states/klassen/KlassenAuswahlState", () => ({ useKlassenAuswahlState: () => ({ unterrichtsdaten }) }));

function mountTabelle(kursart: string | null = "E") {
	const row: KlassenUnterrichtRow = {
		idFach: 2, kursart, idLehrer: 51, idsZusatzkraefte: [], wochenstunden: 4, schueler: [], schuelerAbweichend: [], schuelerOhneFach: [],
		validation: new ValidationResult(new ArrayList()),
	};
	const slot = { template: "<div><slot name='default' :row='row' /></div>", data: () => ({ row }) };
	const wrapper = shallowMount(KlassenUnterrichteKlassenunterricht, {
		global: { stubs: {
			UiTableGrid: slot, SvwsUiButton: { name: "SvwsUiButton", props: ["disabled"], template: "<button :disabled='disabled'><slot /></button>" },
			SvwsUiModal: { name: "SvwsUiModal", template: "<div class='modal'><slot name='modalContent' /><slot name='modalActions' /></div>" },
		} },
	});
	return { row, wrapper };
}

function mockPruefung(geaendert: number[], fachBelegt: number[]) {
	const ergebnis = new LehrerUnterrichtKursartResponse();
	geaendert.forEach(id => ergebnis.idsSchuelerGeaendert.add(id));
	fachBelegt.forEach(id => ergebnis.idsSchuelerFachBelegt.add(id));
	unterrichtsdaten.checkKursartKlassenunterricht.mockResolvedValue(ergebnis);
}

/**
 * Prüft das Ändern der Kursart und das Ergänzen von Schülern in der Tabelle des Klassenunterrichts einer Klasse.
 */
describe("KlassenUnterrichteKlassenunterricht", () => {

	beforeEach(() => {
		vi.clearAllMocks();
		unterrichtsdaten.canChangeKursart = true;
		unterrichtsdaten.loadGesperrteSchuelerKlassenunterricht.mockResolvedValue(new Map());
		unterrichtsdaten.findKlassenunterricht.mockReturnValue(null);
	});

	async function selectKursart(kursart: string) {
		const { row, wrapper } = mountTabelle();
		wrapper.findComponent({ name: "UiSelect" }).vm.$emit("update:modelValue", kursart);
		await flushPromises();
		return { row, wrapper, button: wrapper.findAll("button").find(b => b.text() === "Kursart ändern") };
	}

	test("Sind alle Schüler betroffen, so wird die Kursart sofort geändert", async () => {
		mockPruefung([1, 2], []);
		const { row, wrapper } = await selectKursart("G");
		expect(unterrichtsdaten.patchKursartKlassenunterricht).toHaveBeenCalledExactlyOnceWith(row, "G");
		expect(wrapper.find(".modal").exists()).toBe(false);
	});

	test("Die unveränderte Kursart löst keine Anfrage aus", async () => {
		await selectKursart("E");
		expect(unterrichtsdaten.checkKursartKlassenunterricht).not.toHaveBeenCalled();
		expect(unterrichtsdaten.patchKursartKlassenunterricht).not.toHaveBeenCalled();
	});

	test("Übersprungene Schüler werden genannt, geändert wird erst nach der Bestätigung", async () => {
		mockPruefung([1], [2]);
		const { row, wrapper, button } = await selectKursart("G");
		expect(unterrichtsdaten.patchKursartKlassenunterricht).not.toHaveBeenCalled();
		expect(wrapper.find(".modal").text()).toContain("N2");
		expect(wrapper.find(".modal").text()).not.toContain("N1");

		await button!.trigger("click");
		await flushPromises();
		expect(unterrichtsdaten.patchKursartKlassenunterricht).toHaveBeenCalledExactlyOnceWith(row, "G");
	});

	test("Haben alle Schüler das Fach bereits mit der neuen Kursart, so ist keine Änderung möglich", async () => {
		mockPruefung([], [1, 2]);
		const { button } = await selectKursart("G");
		expect(button!.attributes("disabled")).toBeDefined();
	});

	test("Gibt es bereits eine Zeile mit der neuen Kursart, so ist das Zusammenfassen zu bestätigen", async () => {
		mockPruefung([1, 2], []);
		unterrichtsdaten.findKlassenunterricht.mockImplementation((r: KlassenUnterrichtRow) => (r.kursart === "G") ? r : null);
		const { button } = await selectKursart("G");
		expect(unterrichtsdaten.patchKursartKlassenunterricht).not.toHaveBeenCalled();
		expect(button).toBeDefined();
	});

	test.each(["E", null])("Schüler ohne das Fach können bei der Kursart %s mit dem Unterricht der Zeile ergänzt werden", async (kursart) => {
		const { row, wrapper } = mountTabelle(kursart);
		unterrichtsdaten.findKlassenunterricht.mockReturnValue(row);
		await wrapper.find("button[title^='Schüler der Klasse']").trigger("click");
		await flushPromises();
		const gruppen = wrapper.findComponent({ name: "KlassenUnterrichteSchuelerModal" }).props("gruppen") as KlassenUnterrichtSchuelerGruppe[];
		const aktion = gruppen.find(g => g.titel === "Ohne das Fach")?.aktion;
		expect(aktion?.label).toBe("Ergänzen");

		await aktion!.execute([3]);
		expect(unterrichtsdaten.addSchuelerToKlassenunterricht).toHaveBeenCalledExactlyOnceWith(row, [3]);
	});

	test("Antwortet eine frühere Prüfung der gesperrten Schüler verspätet, so bleibt das Ergebnis der letzten Prüfung bestehen", async () => {
		const pruefungen: ((gesperrt: Map<number, string>) => void)[] = [];
		unterrichtsdaten.loadGesperrteSchuelerKlassenunterricht.mockImplementation(() => new Promise(resolve => pruefungen.push(resolve)));
		const { row, wrapper } = mountTabelle();
		unterrichtsdaten.findKlassenunterricht.mockReturnValue(row);
		const modal = () => wrapper.findComponent({ name: "KlassenUnterrichteSchuelerModal" });
		const open = () => wrapper.find("button[title^='Schüler der Klasse']").trigger("click");
		await open();
		modal().vm.$emit("update:show", false);
		await flushPromises();
		await open();
		expect(pruefungen).toHaveLength(2);

		pruefungen[1](new Map([[2, "Noten"]]));
		await flushPromises();
		pruefungen[0](new Map([[1, "Noten"]]));
		await flushPromises();
		const gruppen = modal().props("gruppen") as KlassenUnterrichtSchuelerGruppe[];
		expect(gruppen.find(g => g.aktion?.label === "Entfernen")?.aktion?.gesperrt).toEqual(new Map([[2, "Noten"]]));
	});

	test("Ist die Kursart nicht änderbar, so wird sie nur angezeigt", () => {
		unterrichtsdaten.canChangeKursart = false;
		const { wrapper } = mountTabelle();
		expect(wrapper.findAllComponents({ name: "UiSelect" })).toHaveLength(1);
		expect(wrapper.text()).toContain("E");
	});

});
