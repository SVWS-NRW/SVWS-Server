import { flushPromises, shallowMount } from "@vue/test-utils";
import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { ZulaessigeKursart } from "@core/asd/types/kurse/ZulaessigeKursart";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { FachDaten } from "@core/core/data/fach/FachDaten";
import { LehrerUnterrichtCreateRequest } from "@core/core/data/lehrer/LehrerUnterrichtCreateRequest";
import { LehrerUnterrichtCreateResponse } from "@core/core/data/lehrer/LehrerUnterrichtCreateResponse";

import KlassenUnterrichteKlassenunterrichtModal from "~/components/klassen/unterrichte/KlassenUnterrichteKlassenunterrichtModal.vue";

const fach = vi.hoisted(() => ({ id: 100, kuerzel: "D", bezeichnung: "Deutsch" }));
const unterrichtsdaten = vi.hoisted(() => ({
	klasse: { kuerzel: "05A" },
	schueler: [{ id: 1 }, { id: 2 }, { id: 3 }, { id: 4 }],
	schuljahr: 2025,
	kursartStandard: null as unknown,
	istKursartErforderlich: true,
	hinweisOberstufeKlassenunterricht: undefined,
	getLehrkraft: () => null,
	getSchuelerNames: (ids: Iterable<number>) => [...ids].map(id => ({ id, name: `N${id}` })),
	getHinweisStatus: (id: number) => (id === 4) ? "Abgang" : null,
	getVorauswahlKlassenunterricht: vi.fn(),
	createKlassenunterricht: vi.fn(),
	checkUnterricht: vi.fn(),
	addUnterricht: vi.fn(),
}));

vi.mock("~/states/klassen/KlassenAuswahlState", () => ({ useKlassenAuswahlState: () => ({ unterrichtsdaten }) }));
vi.mock("@ui/states/kataloge/FaecherState", () => ({ useFaecherState: () => ({ faecher: { byId: new Map([[fach.id, fach]]) } }) }));

/**
 * Prüft das Modal zum Anlegen von Klassenunterricht.
 */
describe("KlassenUnterrichteKlassenunterrichtModal", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(() => {
		vi.clearAllMocks();
		unterrichtsdaten.kursartStandard = ZulaessigeKursart.PUK;
		unterrichtsdaten.getVorauswahlKlassenunterricht.mockReturnValue([1]);
		unterrichtsdaten.istKursartErforderlich = true;
		unterrichtsdaten.createKlassenunterricht.mockImplementation((idsSchueler: number[], idFach: number, kursart: string | null, idLehrer: number | null, wochenstunden: number) =>
			Object.assign(new LehrerUnterrichtCreateRequest(), { ids: idsSchueler, idFach, kursart, idLehrer, wochenstunden }));
		// Schüler 1 ist ohne Weiteres anzulegen, Schüler 2 nur mit Hinweis, Schüler 3 hat den Unterricht schon, Schüler 4 ist abgegangen
		const ergebnis = new LehrerUnterrichtCreateResponse();
		ergebnis.idsSchuelerAnzulegen.add(1);
		ergebnis.idsSchuelerAnzulegen.add(2);
		ergebnis.idsSchuelerAnzulegen.add(4);
		ergebnis.idsSchuelerFachBelegtHinweis.add(2);
		ergebnis.idsSchuelerVorhanden.add(3);
		unterrichtsdaten.checkUnterricht.mockResolvedValue(ergebnis);
	});

	async function mountModal() {
		const slot = { template: "<div><slot /></div>" };
		const wrapper = shallowMount(KlassenUnterrichteKlassenunterrichtModal, {
			props: { show: true },
			global: { stubs: {
				SvwsUiModal: { template: "<div><slot name='modalContent' /><slot name='modalActions' /></div>" }, SvwsUiInputWrapper: slot,
				SvwsUiButton: { props: ["disabled"], template: "<button :disabled><slot /></button>" },
				SvwsUiCheckbox: { name: "SvwsUiCheckbox", props: ["modelValue"], template: "<label><slot /></label>" },
			} },
		});
		wrapper.findAllComponents({ name: "UiSelect" }).find(s => s.props("label") === "Fach")!.vm.$emit("update:modelValue", Object.assign(new FachDaten(), fach));
		await flushPromises();
		return { wrapper, anlegen: wrapper.findAll("button")[1] };
	}

	test("Vorausgewählt ist die Vorauswahl des States, bei Abgängern wird der Status angezeigt, angelegt wird für die Auswahl", async () => {
		const { wrapper, anlegen } = await mountModal();
		expect(wrapper.findAllComponents({ name: "SvwsUiCheckbox" }).map(c => [c.text(), c.props("modelValue") as boolean])).toEqual([["N1", true], ["N2", false], ["N4", false]]);
		expect(wrapper.text().match(/Status: [A-Z][a-z]+/g)).toEqual(["Status: Abgang"]);
		expect(wrapper.text()).toContain("N3");

		wrapper.findAllComponents({ name: "SvwsUiCheckbox" })[1].vm.$emit("update:modelValue", true);
		await flushPromises();
		await anlegen.trigger("click");
		await flushPromises();
		expect(unterrichtsdaten.createKlassenunterricht).toHaveBeenLastCalledWith([1, 2], 100, "PUK", null, 0);
		expect(unterrichtsdaten.addUnterricht).toHaveBeenCalledOnce();
		expect(wrapper.emitted("update:show")).toEqual([[false]]);
	});

	test.each([[true, true], [false, false]])("Ohne Kursart ist das Anlegen nur möglich, wenn sie nicht erforderlich ist (erforderlich: %s)", async (istErforderlich, istGesperrt) => {
		unterrichtsdaten.kursartStandard = null;
		unterrichtsdaten.istKursartErforderlich = istErforderlich;
		const { anlegen } = await mountModal();
		expect(anlegen.attributes("disabled") !== undefined).toBe(istGesperrt);

		await anlegen.trigger("click");
		await flushPromises();
		expect(unterrichtsdaten.addUnterricht).toHaveBeenCalledTimes(istGesperrt ? 0 : 1);
		if (!istGesperrt) {
			expect(unterrichtsdaten.createKlassenunterricht).toHaveBeenLastCalledWith([1], 100, null, null, 0);
		}
	});

	test("Antwortet eine frühere Prüfung verspätet, so bleibt das Ergebnis der letzten Prüfung bestehen", async () => {
		const { wrapper } = await mountModal();
		const pruefungen: ((ergebnis: LehrerUnterrichtCreateResponse) => void)[] = [];
		unterrichtsdaten.checkUnterricht.mockImplementation(() => new Promise(resolve => pruefungen.push(resolve)));
		const kursart = wrapper.findAllComponents({ name: "UiSelect" }).find(s => s.props("label") === "Kursart")!;
		for (const wert of [ZulaessigeKursart.E, ZulaessigeKursart.G]) {
			kursart.vm.$emit("update:modelValue", wert);
			await flushPromises();
		}
		expect(pruefungen).toHaveLength(2);
		for (const [nummer, idSchueler] of [[1, 2], [0, 1]]) {
			const ergebnis = new LehrerUnterrichtCreateResponse();
			ergebnis.idsSchuelerAnzulegen.add(idSchueler);
			pruefungen[nummer](ergebnis);
			await flushPromises();
		}
		expect(wrapper.findAllComponents({ name: "SvwsUiCheckbox" }).map(c => c.text())).toEqual(["N2"]);
	});

	test("Ohne ausgewählte Schüler ist das Anlegen gesperrt", async () => {
		const { wrapper, anlegen } = await mountModal();
		wrapper.findAllComponents({ name: "SvwsUiCheckbox" })[0].vm.$emit("update:modelValue", false);
		await flushPromises();
		expect(anlegen.attributes("disabled")).toBeDefined();
	});

});
