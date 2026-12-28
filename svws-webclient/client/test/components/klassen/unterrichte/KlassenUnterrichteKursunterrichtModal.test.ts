import { flushPromises, shallowMount } from "@vue/test-utils";
import { afterEach, beforeEach, describe, expect, test, vi } from "vitest";

import { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { FachDaten } from "@core/core/data/fach/FachDaten";
import { LehrerUnterrichtCreateResponse } from "@core/core/data/lehrer/LehrerUnterrichtCreateResponse";

import KlassenUnterrichteKursunterrichtModal from "~/components/klassen/unterrichte/KlassenUnterrichteKursunterrichtModal.vue";

const fach = vi.hoisted(() => ({ id: 100, kuerzel: "KR", bezeichnung: "Religion" }));
const unterrichtsdaten = vi.hoisted(() => ({
	klasse: { kuerzel: "05A", idJahrgang: 1 },
	schueler: [{ id: 1 }, { id: 2 }, { id: 3 }],
	hatKompetenzKurse: true,
	hinweisOberstufeKursunterricht: undefined,
	kursartenKurs: new Map([["PUT", "Pflichtunterricht für Teile von Klassen"]]),
	getKuerzelFach: () => "KR",
	getKuerzelLehrer: () => "",
	getLehrkraft: () => null,
	getTextKurs: (k: { kuerzel: string }) => k.kuerzel,
	isKursForKlasse: () => true,
	getSchuelerNames: (ids: Iterable<number>) => [...ids].map(id => ({ id, name: `N${id}` })),
	getHinweisStatus: (id: number) => (id === 2) ? "Abgang" : null,
	loadKurse: vi.fn(),
	createPruefungNeuerKurs: vi.fn(),
	createKursunterricht: vi.fn(),
	checkUnterricht: vi.fn(),
	addKurs: vi.fn(),
	addUnterricht: vi.fn(),
}));

vi.mock("~/states/klassen/KlassenAuswahlState", () => ({ useKlassenAuswahlState: () => ({ unterrichtsdaten }) }));
vi.mock("@ui/states/kataloge/FaecherState", () => ({ useFaecherState: () => ({ faecher: { byId: new Map([[fach.id, fach]]) } }) }));
vi.mock("@ui/states/kataloge/JahrgaengeState", () => ({ useJahrgaengeState: () => ({ jahrgaenge: { byId: new Map() } }) }));

/**
 * Prüft das Modal zum Anlegen von Kursunterricht.
 */
describe("KlassenUnterrichteKursunterrichtModal", () => {

	const errorHandler = vi.fn();
	const kurs = Object.assign(new KursDaten(), { id: 30, kuerzel: "KR-05", idFach: 100, kursartAllg: "PUT", wochenstunden: 2 });

	beforeEach(() => {
		vi.clearAllMocks();
		unterrichtsdaten.loadKurse.mockResolvedValue([kurs]);
		unterrichtsdaten.createKursunterricht.mockImplementation((idsSchueler: number[], k: KursDaten) => ({ idsSchueler, idKurs: k.id }));
		unterrichtsdaten.addKurs.mockResolvedValue(Object.assign(new KursDaten(), { id: 31, kuerzel: "KR-05-2", idFach: 100, kursartAllg: "PUT" }));
		unterrichtsdaten.addUnterricht.mockResolvedValue(undefined);
		// Schüler 3 hat das Fach bereits belegt
		const ergebnis = new LehrerUnterrichtCreateResponse();
		ergebnis.idsSchuelerAnzulegen.add(1);
		ergebnis.idsSchuelerAnzulegen.add(2);
		ergebnis.idsSchuelerFachBelegt.add(3);
		unterrichtsdaten.checkUnterricht.mockResolvedValue(ergebnis);
	});

	// Außer dem jeweils erwarteten Fehler darf keiner auftreten
	afterEach(() => {
		expect(errorHandler).not.toHaveBeenCalled();
	});

	async function mountModal() {
		const slot = { template: "<div><slot /></div>" };
		const wrapper = shallowMount(KlassenUnterrichteKursunterrichtModal, {
			props: { show: true },
			global: { config: { errorHandler }, stubs: {
				SvwsUiModal: { template: "<div><slot name='modalContent' /><slot name='modalActions' /></div>" }, SvwsUiInputWrapper: slot, SvwsUiRadioGroup: slot,
				SvwsUiRadioOption: { name: "SvwsUiRadioOption", props: ["value"], template: "<div />" },
				SvwsUiTextInput: { name: "SvwsUiTextInput", props: ["placeholder"], template: "<div />" },
				SvwsUiButton: { props: ["disabled"], template: "<button :disabled><slot /></button>" },
				SvwsUiCheckbox: { name: "SvwsUiCheckbox", props: ["modelValue"], template: "<label><slot /></label>" },
			} },
		});
		await flushPromises();
		const set = async (name: string, prop: string, text: string, value: unknown) => {
			wrapper.findAllComponents({ name }).find(c => c.props(prop) === text)!.vm.$emit("update:modelValue", value);
			await flushPromises();
		};
		const button = (text: string) => wrapper.findAll("button").find(b => b.text() === text)!;
		const click = async (text: string) => {
			await button(text).trigger("click");
			await flushPromises();
		};
		return { wrapper, set, button, click };
	}

	async function mountNeuerKurs() {
		const modal = await mountModal();
		await modal.set("SvwsUiRadioOption", "value", "neu", "neu");
		await modal.set("SvwsUiTextInput", "placeholder", "Kürzel", "KR-05-2");
		await modal.set("UiSelect", "label", "Fach", Object.assign(new FachDaten(), fach));
		await modal.set("UiSelect", "label", "Kursart", "PUT");
		return modal;
	}

	test("Bestehender Kurs: Zu Beginn ist niemand ausgewählt, Schüler mit belegtem Fach sind gesperrt", async () => {
		const { wrapper, set, button, click } = await mountModal();
		await set("UiSelect", "label", "Kurs", kurs);
		expect(wrapper.findAllComponents({ name: "SvwsUiCheckbox" }).map(c => [c.text(), c.props("modelValue") as boolean])).toEqual([["N1", false], ["N2", false]]);
		expect(wrapper.text()).toContain("N3 – Fach bereits belegt");
		expect(wrapper.text().match(/Status: [A-Z][a-z]+/g)).toEqual(["Status: Abgang"]);
		expect(button("Anlegen").attributes("disabled")).toBeDefined();

		await click("Alle auswählen");
		await click("Anlegen");
		expect(unterrichtsdaten.addUnterricht).toHaveBeenCalledExactlyOnceWith({ idsSchueler: [1, 2], idKurs: 30 });
		expect(unterrichtsdaten.addKurs).not.toHaveBeenCalled();
		expect(wrapper.emitted("update:show")).toEqual([[false]]);
	});

	test("Neuer Kurs: Erst wird der Kurs angelegt, dann werden ihm die Schüler zugeordnet", async () => {
		const { wrapper, click } = await mountNeuerKurs();
		await click("Alle auswählen");
		await click("Anlegen");
		expect(unterrichtsdaten.addKurs).toHaveBeenCalledOnce();
		expect(unterrichtsdaten.addKurs.mock.calls[0][0]).toMatchObject({ kuerzel: "KR-05-2", idFach: 100, kursartAllg: "PUT" });
		expect(unterrichtsdaten.addUnterricht).toHaveBeenCalledExactlyOnceWith({ idsSchueler: [1, 2], idKurs: 31 });
		expect(wrapper.emitted("update:show")).toEqual([[false]]);
	});

	test("Neuer Kurs: Ohne ausgewählte Schüler wird nur der Kurs angelegt", async () => {
		const { wrapper, click } = await mountNeuerKurs();
		await click("Anlegen");
		expect(unterrichtsdaten.addKurs).toHaveBeenCalledOnce();
		expect(unterrichtsdaten.addUnterricht).not.toHaveBeenCalled();
		expect(wrapper.emitted("update:show")).toEqual([[false]]);
	});

	test("Neuer Kurs: Schlägt die Zuordnung fehl, so wird sie für den angelegten Kurs wiederholt, ohne ihn erneut anzulegen", async () => {
		const fehler = new Error("Zuordnung");
		unterrichtsdaten.addUnterricht.mockRejectedValueOnce(fehler);
		const { wrapper, click } = await mountNeuerKurs();
		await click("Alle auswählen");
		await click("Anlegen");
		expect(errorHandler.mock.calls.map(([e]) => e as Error)).toEqual([fehler]);
		errorHandler.mockClear();
		expect(wrapper.emitted("update:show")).toBeUndefined();
		expect(wrapper.text()).toContain("Der Kurs KR-05-2 wurde angelegt, die Schüler konnten ihm aber nicht zugeordnet werden.");
		expect(wrapper.findAllComponents({ name: "SvwsUiCheckbox" }).map(c => c.props("modelValue") as boolean)).toEqual([true, true]);

		await click("Anlegen");
		expect(unterrichtsdaten.addKurs).toHaveBeenCalledOnce();
		expect(unterrichtsdaten.addUnterricht).toHaveBeenCalledTimes(2);
		expect(unterrichtsdaten.addUnterricht).toHaveBeenLastCalledWith({ idsSchueler: [1, 2], idKurs: 31 });
		expect(wrapper.emitted("update:show")).toEqual([[false]]);
	});

});
