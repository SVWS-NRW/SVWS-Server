import { flushPromises, mount } from "@vue/test-utils";
import { beforeEach, describe, expect, test, vi } from "vitest";
import { reactive } from "vue";

import { SchuldateiInfo } from "@core/core/data/schule/SchuldateiInfo";
import SvwsUiButton from "@ui/ui/controls/SvwsUiButton.vue";
import SvwsUiContentCard from "@ui/ui/layout/SvwsUiContentCard.vue";
import SvwsUiInputWrapper from "@ui/ui/layout/SvwsUiInputWrapper.vue";
import SvwsUiSpinner from "@ui/ui/SvwsUiSpinner.vue";

import SchuldateiVerwaltung from "~/components/einstellungen/schuldatei/SchuldateiVerwaltung.vue";

const fake = vi.hoisted(() => ({
	state: null as unknown as {
		info: SchuldateiInfo; isBusy: boolean; isChecking: boolean; issues: null;
		fetch: ReturnType<typeof vi.fn>; upload: ReturnType<typeof vi.fn>; resetToResources: ReturnType<typeof vi.fn>; checkIssues: ReturnType<typeof vi.fn>;
	},
}));

vi.mock("~/states/SchuldateiState", () => ({ useSchuldateiState: () => fake.state }));

function anInfo(istSchulspezifisch: boolean, istAbrufMoeglich: boolean): SchuldateiInfo {
	const info = new SchuldateiInfo();
	info.timestamp = "2026-11-27 21:35:54.530";
	info.timestampResources = "2026-11-27 21:35:54.530";
	info.istSchulspezifisch = istSchulspezifisch;
	info.istAbrufMoeglich = istAbrufMoeglich;
	return info;
}

function mounten(istSchulspezifisch: boolean, istAbrufMoeglich: boolean) {
	fake.state = reactive({
		info: anInfo(istSchulspezifisch, istAbrufMoeglich), isBusy: false, isChecking: false, issues: null,
		fetch: vi.fn(async () => true), upload: vi.fn(async () => true), resetToResources: vi.fn(async () => true), checkIssues: vi.fn(async () => true),
	});
	const modalStub = { props: ["show"], template: "<div v-if='show' class='modal'><slot name='modalTitle' /><slot name='modalDescription' /><div class='aktionen'><slot name='modalActions' /></div></div>" };
	return mount(SchuldateiVerwaltung, {
		global: { components: { SvwsUiButton, SvwsUiContentCard, SvwsUiInputWrapper, SvwsUiSpinner }, stubs: { SvwsUiModal: modalStub, SvwsUiTable: true } },
	});
}

type Wrapper = ReturnType<typeof mounten>;

function knopf(wrapper: Wrapper, text: string) {
	const result = wrapper.findAllComponents(SvwsUiButton).find(b => b.text().trim() === text);
	if (result === undefined) {
		throw new Error("Knopf nicht gefunden: " + text);
	}
	return result;
}

function hatKnopf(wrapper: Wrapper, text: string): boolean {
	return wrapper.findAllComponents(SvwsUiButton).some(b => b.text().trim() === text);
}

describe("Tests für die Ansicht der Schuldatei", () => {

	beforeEach(() => {
		vi.clearAllMocks();
	});

	test("Während der Prüfung sind Abruf, Upload und Zurücksetzen gesperrt, die Befunde würden sonst zu einem anderen Stand gehören", async () => {
		const wrapper = mounten(true, true);
		// Der Upload ist ohne gewählte Dateien ohnehin gesperrt, daher werden vorher Dateien und Abrufzeitpunkt angegeben
		const felder = wrapper.findAll("input[type='file']");
		Object.defineProperty(felder[0].element, "files", { value: [new File(["{}"], "konten.json")], configurable: true });
		Object.defineProperty(felder[1].element, "files", { value: [new File(["{}"], "katalog.json")], configurable: true });
		await felder[0].trigger("change");
		await felder[1].trigger("change");
		await wrapper.find("input[type='datetime-local']").setValue("2026-11-28T10:00:00");
		expect(knopf(wrapper, "Schuldatei abrufen").props("disabled")).toBeFalsy();
		expect(knopf(wrapper, "Schuldatei hochladen").props("disabled")).toBe(false);
		expect(knopf(wrapper, "Auf die ausgelieferte Schuldatei zurücksetzen").props("disabled")).toBeFalsy();
		fake.state.isChecking = true;
		await flushPromises();

		expect(knopf(wrapper, "Schuldatei abrufen").props("disabled")).toBe(true);
		expect(knopf(wrapper, "Schuldatei hochladen").props("disabled")).toBe(true);
		expect(knopf(wrapper, "Auf die ausgelieferte Schuldatei zurücksetzen").props("disabled")).toBe(true);
		expect(wrapper.findAll("input[type='file']").every(i => (i.element as HTMLInputElement).disabled)).toBe(true);
	});

	test("Auch der erzwungene Abruf ist während der Prüfung gesperrt", async () => {
		const wrapper = mounten(false, false);
		fake.state.isChecking = true;
		await flushPromises();

		expect(knopf(wrapper, "Abruf trotzdem erzwingen").props("disabled")).toBe(true);
	});

	test("Ist ein Abruf möglich, startet der Knopf ihn sofort ohne Rückfrage", async () => {
		const wrapper = mounten(false, true);

		await knopf(wrapper, "Schuldatei abrufen").trigger("click");

		expect(fake.state.fetch).toHaveBeenCalledExactlyOnceWith(false);
		expect(wrapper.find(".modal").exists()).toBe(false);
	});

	test("Der erzwungene Abruf fragt vorher nach und wird erst nach der Bestätigung ausgeführt", async () => {
		const wrapper = mounten(false, false);
		expect(hatKnopf(wrapper, "Schuldatei abrufen")).toBe(false);

		await knopf(wrapper, "Abruf trotzdem erzwingen").trigger("click");
		expect(wrapper.find(".modal").exists()).toBe(true);
		expect(fake.state.fetch).not.toHaveBeenCalled();

		await knopf(wrapper, "Abbrechen").trigger("click");
		expect(wrapper.find(".modal").exists()).toBe(false);
		expect(fake.state.fetch).not.toHaveBeenCalled();

		await knopf(wrapper, "Abruf trotzdem erzwingen").trigger("click");
		await knopf(wrapper, "Trotzdem abrufen").trigger("click");
		await flushPromises();

		expect(fake.state.fetch).toHaveBeenCalledExactlyOnceWith(true);
		expect(wrapper.find(".modal").exists()).toBe(false);
	});

	test("Das Zurücksetzen fragt vorher nach und wird erst nach der Bestätigung ausgeführt", async () => {
		const wrapper = mounten(true, true);

		await knopf(wrapper, "Auf die ausgelieferte Schuldatei zurücksetzen").trigger("click");
		expect(wrapper.find(".modal").exists()).toBe(true);
		expect(fake.state.resetToResources).not.toHaveBeenCalled();

		await knopf(wrapper, "Abbrechen").trigger("click");
		expect(fake.state.resetToResources).not.toHaveBeenCalled();

		await knopf(wrapper, "Auf die ausgelieferte Schuldatei zurücksetzen").trigger("click");
		await knopf(wrapper, "Zurücksetzen").trigger("click");
		await flushPromises();

		expect(fake.state.resetToResources).toHaveBeenCalledOnce();
		expect(wrapper.find(".modal").exists()).toBe(false);
	});

	test("Nach einem erfolgreichen Upload sind die Dateifelder leer, sodass dieselbe Datei erneut gewählt werden kann", async () => {
		const wrapper = mounten(false, true);
		const felder = wrapper.findAll("input[type='file']");
		expect(felder).toHaveLength(2);
		const konten = new File(["{}"], "konten.json");
		const katalog = new File(["{}"], "katalog.json");
		Object.defineProperty(felder[0].element, "files", { value: [konten], configurable: true });
		Object.defineProperty(felder[1].element, "files", { value: [katalog], configurable: true });
		await felder[0].trigger("change");
		await felder[1].trigger("change");
		await wrapper.find("input[type='datetime-local']").setValue("2026-11-28T10:00:00");

		await knopf(wrapper, "Schuldatei hochladen").trigger("click");
		await flushPromises();

		expect(fake.state.upload).toHaveBeenCalledExactlyOnceWith(expect.any(String), konten, katalog);
		const neu = wrapper.findAll("input[type='file']");
		expect(neu).toHaveLength(2);
		expect(neu[0].element).not.toBe(felder[0].element);
		expect(neu[1].element).not.toBe(felder[1].element);
		expect((neu[0].element as HTMLInputElement).files).toHaveLength(0);
		expect(knopf(wrapper, "Schuldatei hochladen").props("disabled")).toBe(true);
	});

	test("Nach einem fehlgeschlagenen Upload bleiben die gewählten Dateien erhalten", async () => {
		const wrapper = mounten(false, true);
		fake.state.upload.mockResolvedValue(false);
		const felder = wrapper.findAll("input[type='file']");
		Object.defineProperty(felder[0].element, "files", { value: [new File(["{}"], "konten.json")], configurable: true });
		Object.defineProperty(felder[1].element, "files", { value: [new File(["{}"], "katalog.json")], configurable: true });
		await felder[0].trigger("change");
		await felder[1].trigger("change");
		await wrapper.find("input[type='datetime-local']").setValue("2026-11-28T10:00:00");

		await knopf(wrapper, "Schuldatei hochladen").trigger("click");
		await flushPromises();

		expect(wrapper.findAll("input[type='file']")[0].element).toBe(felder[0].element);
		expect(knopf(wrapper, "Schuldatei hochladen").props("disabled")).toBe(false);
	});

});
