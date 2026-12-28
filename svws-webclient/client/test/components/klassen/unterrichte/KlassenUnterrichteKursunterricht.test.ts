import { flushPromises, shallowMount } from "@vue/test-utils";
import { beforeEach, describe, expect, test, vi } from "vitest";
import { shallowRef } from "vue";

import { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { Schueler } from "@core/asd/data/schueler/Schueler";
import { KlassenUnterrichtLeistungsdaten } from "@core/core/data/klassen/KlassenUnterrichtLeistungsdaten";
import { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { LehrerUnterrichtCreateResponse } from "@core/core/data/lehrer/LehrerUnterrichtCreateResponse";
import { ArrayList } from "@core/java/util/ArrayList";
import type { SelectManager } from "@ui/ui/controls/select/manager/SelectManager";
import type { TableAction } from "@ui/ui/controls/tablegrid/UiTableActions.vue";
import { ValidationResult } from "@ui/validation/ValidationResult";

import KlassenUnterrichteKursunterricht from "~/components/klassen/unterrichte/KlassenUnterrichteKursunterricht.vue";
import type { KlassenKursunterrichtRow, KlassenUnterrichtSchuelerGruppe } from "~/states/klassen/KlassenUnterrichtsdatenState";

const unterrichtsdaten = vi.hoisted(() => ({
	get daten(): unknown {
		return null;
	},
	kursunterricht: [] as unknown[],
	lehrkraefte: [] as unknown[],
	getTextLehrkraft: (l: { kuerzel: string }) => l.kuerzel,
	hatKompetenzUnterricht: true,
	hatKompetenzKurse: true,
	getLehrkraft: () => null,
	getKuerzelFach: () => "KR",
	getKuerzelLehrer: () => "",
	getJahrgangKurs: () => "05",
	patchKursleitung: vi.fn(),
	canChangeKursart: false,
	kursartenKurs: new Map(),
	patchKursartKurs: vi.fn(),
	findKursunterricht: vi.fn(),
	getSchuelerNichtImKurs: vi.fn(),
	loadGesperrteSchuelerKurs: vi.fn(),
	createKursunterricht: vi.fn(),
	checkUnterricht: vi.fn(),
	removeSchuelerFromKurs: vi.fn(),
	addSchuelerToKurs: vi.fn(),
}));

vi.mock("~/states/klassen/KlassenAuswahlState", () => ({ useKlassenAuswahlState: () => ({ unterrichtsdaten }) }));

const LEHRER = Object.assign(new LehrerListeEintrag(), { id: 51, kuerzel: "AAA" });

function mountTabelle(anzahlAndereKlassen: number, kursartAllg = "", kursartenSchueler: string[] = []) {
	const row: KlassenKursunterrichtRow = {
		kurs: Object.assign(new KursDaten(), { id: 30, kuerzel: "KR-05", kursartAllg }),
		schueler: kursartenSchueler.map(kursart => ({ schueler: new Schueler(), leistungsdaten: Object.assign(new KlassenUnterrichtLeistungsdaten(), { kursart }) })),
		schuelerAbweichend: [], schuelerAbweichendeAngaben: [],
		schuelerAndereKlassen: Array.from({ length: anzahlAndereKlassen }, () => new Schueler()), validation: new ValidationResult(new ArrayList()),
	};
	unterrichtsdaten.kursunterricht = [row];
	const slot = { template: "<div><slot name='default' :row='row' /></div>", data: () => ({ row }) };
	const wrapper = shallowMount(KlassenUnterrichteKursunterricht, {
		global: { stubs: { UiTableGrid: slot, SvwsUiModal: { name: "SvwsUiModal", template: "<div><slot name='modalDescription' /><slot name='modalActions' /></div>" }, SvwsUiButton: { name: "SvwsUiButton", template: "<button><slot /></button>" } } },
	});
	return { row, wrapper };
}

/**
 * Prüft die Bearbeitung der Kurse in der Tabelle des Kursunterrichts einer Klasse.
 */
describe("KlassenUnterrichteKursunterricht", () => {

	beforeEach(() => {
		vi.clearAllMocks();
		unterrichtsdaten.hatKompetenzKurse = true;
		unterrichtsdaten.canChangeKursart = false;
	});

	test("Kursleitung: Ohne Schüler anderer Klassen wird sie sofort geändert", async () => {
		const { row, wrapper } = mountTabelle(0);
		wrapper.findComponent({ name: "UiSelect" }).vm.$emit("update:modelValue", LEHRER);
		await flushPromises();
		expect(unterrichtsdaten.patchKursleitung).toHaveBeenCalledExactlyOnceWith(row, 51);
	});

	test("Kursleitung: Mit Schülern anderer Klassen erst nach der Bestätigung", async () => {
		const { row, wrapper } = mountTabelle(2);
		wrapper.findComponent({ name: "UiSelect" }).vm.$emit("update:modelValue", undefined);
		await flushPromises();
		expect(unterrichtsdaten.patchKursleitung).not.toHaveBeenCalled();

		await wrapper.findAll("button").find(b => b.text() === "Kursleitung ändern")!.trigger("click");
		await flushPromises();
		expect(unterrichtsdaten.patchKursleitung).toHaveBeenCalledExactlyOnceWith(row, null);
	});

	test("Kursleitung: Die Auswahl ist nach dem Kürzel sortiert, unabhängig von der Sortierung der Lehrkräfte", () => {
		unterrichtsdaten.lehrkraefte = [["CCC", 1], ["ÄBB", 3], ["BBB", 2]].map(([kuerzel, sortierung], id) => Object.assign(new LehrerListeEintrag(), { id, kuerzel, sortierung }));
		const { wrapper } = mountTabelle(0);
		const manager = wrapper.findComponent({ name: "UiSelect" }).props("manager") as SelectManager<LehrerListeEintrag>;
		expect([...manager.filteredOptions].map(l => l.kuerzel)).toEqual(["ÄBB", "BBB", "CCC"]);
	});

	test("Kursart: Ohne Schüler anderer Klassen wird sie sofort geändert", async () => {
		unterrichtsdaten.canChangeKursart = true;
		const { row, wrapper } = mountTabelle(0);
		wrapper.find("[title^='Kursart im Kurs']").findComponent({ name: "UiSelect" }).vm.$emit("update:modelValue", "PUT");
		await flushPromises();
		expect(unterrichtsdaten.patchKursartKurs).toHaveBeenCalledExactlyOnceWith(row, "PUT");
	});

	test.each([[2, "PUT"], [0, "DK"]])("Kursart: Bei %i Schülern anderer Klassen und der Kursart %s erst nach der Bestätigung", async (anzahl, kursart) => {
		unterrichtsdaten.canChangeKursart = true;
		const { row, wrapper } = mountTabelle(anzahl);
		wrapper.find("[title^='Kursart im Kurs']").findComponent({ name: "UiSelect" }).vm.$emit("update:modelValue", kursart);
		await flushPromises();
		expect(unterrichtsdaten.patchKursartKurs).not.toHaveBeenCalled();

		await wrapper.findAll("button").find(b => b.text() === "Kursart ändern")!.trigger("click");
		await flushPromises();
		expect(unterrichtsdaten.patchKursartKurs).toHaveBeenCalledExactlyOnceWith(row, kursart);
	});

	test.each([
		["DK", ["E", "G", "G"], 0, "G", true], ["DK", ["E", "G", "G"], 0, "PUT", true], ["DK", ["G"], 1, "G", true],
		["DK", ["E", "E"], 0, "G", false], ["DK", ["G", "G"], 0, "G", false], ["E", ["E", "G"], 0, "G", false],
	])("Kursart: Von %s mit den Kursarten %j und %i Schülern anderer Klassen zu %s mit Hinweis auf den Verlust von E und G: %s",
		async (kursartAllg, kursarten, anzahl, kursart, hatHinweis) => {
			unterrichtsdaten.canChangeKursart = true;
			const { wrapper } = mountTabelle(anzahl, kursartAllg, kursarten);
			wrapper.find("[title^='Kursart im Kurs']").findComponent({ name: "UiSelect" }).vm.$emit("update:modelValue", kursart);
			await flushPromises();
			expect(unterrichtsdaten.patchKursartKurs).toHaveBeenCalledTimes(hatHinweis ? 0 : 1);
			expect(wrapper.text().includes("Diese Einstufung geht")).toBe(hatHinweis);
			if (hatHinweis) {
				expect(wrapper.text()).toContain(`${kursarten.filter(k => k === "E").length}-mal E, ${kursarten.filter(k => k === "G").length}-mal G`);
			}
		});

	test.each([[true, false], [false, true]])("Kursart: Kompetenz für Kurse %s, Kursart änderbar %s: nur Anzeige", (hatKompetenzKurse, canChangeKursart) => {
		Object.assign(unterrichtsdaten, { hatKompetenzKurse, canChangeKursart });
		expect(mountTabelle(0).wrapper.find("[title^='Kursart im Kurs']").exists()).toBe(false);
	});

	test.each([[0, false], [1, true]])("Kurs entfernen: Bei %i Schülern anderer Klassen gesperrt: %s", (anzahl, istGesperrt) => {
		const { wrapper } = mountTabelle(anzahl);
		const actions = wrapper.findAllComponents({ name: "UiTableActions" })[0].props("actions") as TableAction[];
		expect(actions.find(a => a.trash === true)?.disabled).toBe(istGesperrt);
	});

	describe("Schüleransicht", () => {

		async function openGruppen(hatKompetenzKurse: boolean, rowAktuell = shallowRef<KlassenKursunterrichtRow | null>(null)) {
			unterrichtsdaten.hatKompetenzKurse = hatKompetenzKurse;
			const { row, wrapper } = mountTabelle(0);
			const ergebnis = new LehrerUnterrichtCreateResponse();
			ergebnis.idsSchuelerFachBelegt.add(5);
			ergebnis.idsSchuelerFachBelegtHinweis.add(6);
			rowAktuell.value = row;
			unterrichtsdaten.findKursunterricht.mockImplementation(() => rowAktuell.value);
			unterrichtsdaten.getSchuelerNichtImKurs.mockReturnValue([5, 6].map(id => Object.assign(new Schueler(), { id })));
			unterrichtsdaten.loadGesperrteSchuelerKurs.mockResolvedValue(new Map([[4, "erfasst"]]));
			unterrichtsdaten.checkUnterricht.mockResolvedValue(ergebnis);
			await wrapper.find("button[title^='Schüler des Kurses']").trigger("click");
			await flushPromises();
			const gruppen = wrapper.findComponent({ name: "KlassenUnterrichteSchuelerModal" }).props("gruppen") as KlassenUnterrichtSchuelerGruppe[];
			return { row, entfernen: gruppen.find(g => g.aktion?.label === "Entfernen")?.aktion, ergaenzen: gruppen.find(g => g.aktion?.label === "Ergänzen")?.aktion };
		}

		test("Entfernen und Ergänzen betreffen den Kurs der Zeile, gesperrte Schüler und Hinweise kommen aus der Prüfung", async () => {
			const { row, entfernen, ergaenzen } = await openGruppen(true);
			expect([...entfernen!.gesperrt!.keys()]).toEqual([4]);
			expect(entfernen!.bestaetigung).toBeDefined();
			expect([[...ergaenzen!.gesperrt!.keys()], [...ergaenzen!.hinweise!.keys()]]).toEqual([[5], [6]]);

			await entfernen!.execute([1]);
			await ergaenzen!.execute([6]);
			expect(unterrichtsdaten.removeSchuelerFromKurs).toHaveBeenCalledExactlyOnceWith(row.kurs, [1]);
			expect(unterrichtsdaten.addSchuelerToKurs).toHaveBeenCalledExactlyOnceWith(row.kurs, [6]);
		});

		test("Die Prüfung läuft nur bei neu geladenen Daten erneut, nicht bei jeder neuen Berechnung der Zeile", async () => {
			const daten = shallowRef({});
			const rowAktuell = shallowRef<KlassenKursunterrichtRow | null>(null);
			vi.spyOn(unterrichtsdaten, "daten", "get").mockImplementation(() => daten.value);
			const { row } = await openGruppen(true, rowAktuell);
			expect(unterrichtsdaten.checkUnterricht).toHaveBeenCalledTimes(1);

			rowAktuell.value = { ...row };
			await flushPromises();
			expect(unterrichtsdaten.checkUnterricht).toHaveBeenCalledTimes(1);

			daten.value = {};
			await flushPromises();
			expect(unterrichtsdaten.checkUnterricht).toHaveBeenCalledTimes(2);
		});

		test("Ohne Kompetenz für Kurse können Schüler nur ergänzt werden", async () => {
			const { entfernen, ergaenzen } = await openGruppen(false);
			expect(entfernen).toBeUndefined();
			expect(ergaenzen).toBeDefined();
			expect(unterrichtsdaten.loadGesperrteSchuelerKurs).not.toHaveBeenCalled();
		});

	});

});
