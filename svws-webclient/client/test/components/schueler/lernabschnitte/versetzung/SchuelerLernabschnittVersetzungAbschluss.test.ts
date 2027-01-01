import { flushPromises, shallowMount } from "@vue/test-utils";
import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";
import { nextTick, reactive } from "vue";

import { SchuelerLernabschnittsdaten } from "@core/asd/data/schueler/SchuelerLernabschnittsdaten";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { Abschlussberechnung } from "@core/core/data/abschluss/Abschlussberechnung";
import { Abschlussdaten } from "@core/core/data/abschluss/Abschlussdaten";
import { AbschlussFach } from "@core/core/data/abschluss/AbschlussFach";
import { AbschlussFaecher } from "@core/core/data/abschluss/AbschlussFaecher";
import { ArrayList } from "@core/java/util/ArrayList";

import SchuelerAbschlussProtokoll from "~/components/schueler/lernabschnitte/versetzung/SchuelerAbschlussProtokoll.vue";
import SchuelerAbschlussSek1Berechnung from "~/components/schueler/lernabschnitte/versetzung/SchuelerAbschlussSek1Berechnung.vue";
import SchuelerAbschlussSek1Ergebnis from "~/components/schueler/lernabschnitte/versetzung/SchuelerAbschlussSek1Ergebnis.vue";
import SchuelerLernabschnittVersetzungAbschluss from "~/components/schueler/lernabschnitte/versetzung/SchuelerLernabschnittVersetzungAbschluss.vue";

const context = vi.hoisted(() => ({ lernabschnitte: null as any }));

vi.mock("@ui/states/SchuleState", () => ({ useSchuleState: () => ({ schulform: Schulform.R }) }));
vi.mock("~/states/schueler/SchuelerAuswahlState", () => ({ useSchuelerAuswahlState: () => ({ get lernabschnitte() {
	return context.lernabschnitte;
} }) }));

const slot = { template: "<div><slot name='actions' /><slot /></div>" };
const stubs = {
	SvwsUiContentCard: slot,
	SvwsUiInputWrapper: slot,
	SvwsUiButton: { name: "SvwsUiButton", props: ["disabled"], template: "<button :disabled='disabled'><slot /></button>" },
	SvwsUiModal: { name: "SvwsUiModal", props: ["show"], template: "<div v-if='show' class='modal'><slot name='modalDescription' /><slot name='modalActions' /></div>" },
};

function mountComponent(component: any) {
	return shallowMount(component, { global: { stubs } });
}

function findButton(wrapper: ReturnType<typeof mountComponent>, text: string) {
	return wrapper.findAll("button").find(b => b.text() === text)!;
}

function createBerechnung(istBerechnet: boolean, ...log: string[]): Abschlussberechnung {
	return Object.assign(new Abschlussberechnung(), { istBerechnet, log: ArrayList.of(...log) });
}

/** Prüft die Ansicht zur Versetzung und zum Abschluss mit ihren Teilkomponenten */
describe("Versetzung/Abschluss", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(() => {
		const faecher = new AbschlussFaecher();
		faecher.faecher.add(Object.assign(new AbschlussFach(), { kuerzel: "WP1", kuerzelSchule: "F", bezeichnung: "Französisch", note: 5 }));
		context.lernabschnitte = reactive({
			lernabschnitt: Object.assign(new SchuelerLernabschnittsdaten(), { id: 1, textErgebnisPruefungsalgorithmus: "Zeile 1\nZeile 2" }),
			schuljahr: 2025,
			patchLernabschnitt: vi.fn(),
			abschluss: {
				bereich: "Realschule",
				daten: Object.assign(new Abschlussdaten(), { idLernabschnitt: 1, npFaecher: ArrayList.of("KU") }),
				faecher,
				abschluesse: [],
				nachpruefungsfaecher: ["F", "KU"],
				hatBerechnung: true,
				hatPrognose: false,
				folgeklassen: [{ id: 20, kuerzel: "10a" }],
				folgeklasse: { id: 20, kuerzel: "10a" },
				hatKompetenzUpdate: true,
				hatAnderePruefungsordnung: false,
				hatEintraege: false,
				fehltTypKlasse10: false,
				faecherSortiert: [...faecher.faecher],
				istFaechergruppe1: () => true,
				patch: vi.fn(),
				berechne: vi.fn().mockResolvedValue(createBerechnung(true)),
			},
		});
	});

	test.each(["Hauptschule", "Realschule", "Gymnasium"])("Rahmen | Die Ansicht wird nur bei den unterstützten Bereichen angezeigt: %s", async (bereich) => {
		context.lernabschnitte.abschluss.bereich = bereich;
		const wrapper = mountComponent(SchuelerLernabschnittVersetzungAbschluss);
		expect(wrapper.findComponent({ name: "SchuelerAbschlussSek1Berechnung" }).exists()).toBe(true);
		expect(wrapper.findComponent({ name: "SchuelerAbschlussSek1Ergebnis" }).exists()).toBe(true);

		context.lernabschnitte.abschluss.bereich = null;
		context.lernabschnitte.abschluss.hatBerechnung = false;
		await nextTick();
		expect(wrapper.findComponent({ name: "SchuelerAbschlussSek1Berechnung" }).exists()).toBe(false);
		expect(wrapper.findComponent({ name: "SchuelerAbschlussSek1Ergebnis" }).exists()).toBe(false);
		expect(wrapper.findComponent({ name: "SchuelerAbschlussProtokoll" }).exists()).toBe(true);
		expect(wrapper.text()).toContain("noch nicht unterstützt");
	});

	test("Rahmen | Ist die Berechnung nicht freigegeben, so bleiben der Abschluss und das Protokoll", () => {
		context.lernabschnitte.abschluss.hatBerechnung = false;
		const wrapper = mountComponent(SchuelerLernabschnittVersetzungAbschluss);
		expect(wrapper.findComponent({ name: "SchuelerAbschlussSek1Berechnung" }).exists()).toBe(false);
		expect(wrapper.findComponent({ name: "SchuelerAbschlussSek1Ergebnis" }).exists()).toBe(true);
		expect(wrapper.findComponent({ name: "SchuelerAbschlussProtokoll" }).exists()).toBe(true);
	});

	test("Folgeklasse | Zur Auswahl stehen die Klassen des folgenden Schuljahresabschnittes", async () => {
		const wrapper = mountComponent(SchuelerLernabschnittVersetzungAbschluss);
		const select = wrapper.findComponent({ name: "SvwsUiSelect" });
		expect(select.props("items")).toEqual([{ id: 20, kuerzel: "10a" }]);
		expect(select.props("modelValue")).toEqual({ id: 20, kuerzel: "10a" });
		select.vm.$emit("update:modelValue", undefined);
		expect(context.lernabschnitte.patchLernabschnitt).toHaveBeenLastCalledWith({ folgeklassenID: null });
	});

	test("Berechnung | Ohne vorhandene Angaben erfolgt keine Rückfrage", async () => {
		const wrapper = mountComponent(SchuelerAbschlussSek1Berechnung);
		await findButton(wrapper, "Versetzung und Abschluss berechnen").trigger("click");
		expect(context.lernabschnitte.abschluss.berechne).toHaveBeenCalledWith(true);
		expect(wrapper.find(".modal").exists()).toBe(false);
	});

	test("Berechnung | Vorhandene Angaben werden erst nach der Rückfrage ersetzt", async () => {
		context.lernabschnitte.abschluss.hatEintraege = true;
		const wrapper = mountComponent(SchuelerAbschlussSek1Berechnung);
		await findButton(wrapper, "Versetzung und Abschluss berechnen").trigger("click");
		expect(context.lernabschnitte.abschluss.berechne).not.toHaveBeenCalled();

		await findButton(wrapper, "Abbrechen").trigger("click");
		expect(wrapper.find(".modal").exists()).toBe(false);
		expect(context.lernabschnitte.abschluss.berechne).not.toHaveBeenCalled();

		await findButton(wrapper, "Versetzung und Abschluss berechnen").trigger("click");
		await findButton(wrapper, "Berechnen").trigger("click");
		expect(context.lernabschnitte.abschluss.berechne).toHaveBeenCalledTimes(1);
	});

	test("Berechnung | Ist sie nicht möglich, so wird der Grund angezeigt", async () => {
		context.lernabschnitte.abschluss.berechne.mockResolvedValue(createBerechnung(false, "______", "Das Fach Mathematik fehlt."));
		const wrapper = mountComponent(SchuelerAbschlussSek1Berechnung);
		await findButton(wrapper, "Versetzung und Abschluss berechnen").trigger("click");
		await flushPromises();
		expect(wrapper.findAll("[role=alert] p").map(p => p.text()).slice(1)).toEqual(["Das Fach Mathematik fehlt."]);

		// Nach dem Wechsel des Lernabschnitts gilt der Hinweis nicht mehr
		context.lernabschnitte.abschluss.faecher = new AbschlussFaecher();
		await nextTick();
		expect(wrapper.find("[role=alert]").exists()).toBe(false);
	});

	test("Berechnung | Ohne Kompetenz und vor einem Wechsel nicht verfügbar", async () => {
		context.lernabschnitte.abschluss.hatKompetenzUpdate = false;
		const wrapper = mountComponent(SchuelerAbschlussSek1Berechnung);
		expect(wrapper.find("button").exists()).toBe(false);

		context.lernabschnitte.abschluss.hatKompetenzUpdate = true;
		context.lernabschnitte.abschluss.faecher = null;
		await nextTick();
		expect(wrapper.find("button").exists()).toBe(false);
		expect(wrapper.text()).toContain("nur für den aktuellen Lernabschnitt");
	});

	test("Protokoll | Wird angezeigt und erst nach der Rückfrage gelöscht", async () => {
		const wrapper = mountComponent(SchuelerAbschlussProtokoll);
		expect(wrapper.text()).toContain("Zeile 1\nZeile 2");
		await wrapper.find("button").trigger("click");
		expect(context.lernabschnitte.patchLernabschnitt).not.toHaveBeenCalled();
		await findButton(wrapper, "Löschen").trigger("click");
		expect(context.lernabschnitte.patchLernabschnitt).toHaveBeenCalledWith({ textErgebnisPruefungsalgorithmus: null });
	});

	test("Protokoll | Ohne Kompetenz ist das Löschen nicht möglich", () => {
		context.lernabschnitte.abschluss.hatKompetenzUpdate = false;
		expect(mountComponent(SchuelerAbschlussProtokoll).find("button").exists()).toBe(false);
	});

	test("Ergebnis | Nachprüfungsfächer sind auswählbar", () => {
		const select = mountComponent(SchuelerAbschlussSek1Ergebnis).findComponent({ name: "UiSelectMulti" });
		expect([...(select.props("manager") as any).filteredOptions]).toEqual(["F", "KU"]);
		select.vm.$emit("update:modelValue", ["F"]);
		const [patch] = context.lernabschnitte.abschluss.patch.mock.calls[0];
		expect([...patch.npFaecher]).toEqual(["F"]);
	});

	test("Ergebnis | Bei einer anderen Prüfungsordnung ist nur der Abschluss gesperrt", () => {
		context.lernabschnitte.abschluss.hatAnderePruefungsordnung = true;
		const [abschluss, abschlussart] = mountComponent(SchuelerAbschlussSek1Ergebnis).findAllComponents({ name: "UiSelect" });
		expect(abschluss.props("readonly")).toBe(true);
		expect(abschlussart.props("readonly")).toBe(false);
	});

	test("Ergebnis | Hauptschule: Ohne den Typ der Klasse 10 ist der Abschluss gesperrt und es wird darauf hingewiesen", async () => {
		const wrapper = mountComponent(SchuelerAbschlussSek1Ergebnis);
		expect(wrapper.text()).not.toContain("Typ A");
		context.lernabschnitte.abschluss.fehltTypKlasse10 = true;
		await nextTick();
		expect(wrapper.text()).toContain("Klasse 10 Typ A oder Typ B");
		expect(wrapper.findComponent({ name: "UiSelect" }).props("readonly")).toBe(true);
	});

	test("Berechnung | Titel und Erläuterung richten sich nach dem Bereich", async () => {
		const wrapper = mountComponent(SchuelerAbschlussSek1Berechnung);
		expect(wrapper.text()).toContain("§ 26 APO-S I");
		context.lernabschnitte.abschluss.bereich = "Hauptschule";
		await nextTick();
		expect(wrapper.text()).toContain("§ 25 APO-S I");
		expect(wrapper.html()).toContain("für die Hauptschule");
		context.lernabschnitte.abschluss.bereich = "Gymnasium";
		await nextTick();
		expect(wrapper.text()).toContain("§ 27 APO-S I");
		expect(wrapper.html()).toContain("für das Gymnasium");
	});

	test("Ergebnis | Eine Prognose wird nur angezeigt, wenn sie vorgesehen ist", async () => {
		context.lernabschnitte.abschluss.daten.istAbschlussPrognose = true;
		const wrapper = mountComponent(SchuelerAbschlussSek1Ergebnis);
		expect(wrapper.findComponent({ name: "SvwsUiCheckbox" }).exists()).toBe(false);
		context.lernabschnitte.abschluss.hatPrognose = true;
		await nextTick();
		wrapper.findComponent({ name: "SvwsUiCheckbox" }).vm.$emit("update:modelValue", false);
		expect(context.lernabschnitte.abschluss.patch).toHaveBeenCalledWith({ istAbschlussPrognose: false });
	});

	test("Ergebnis | Auf einen nicht zugeordneten Abschluss wird hingewiesen", async () => {
		const wrapper = mountComponent(SchuelerAbschlussSek1Ergebnis);
		expect(wrapper.text()).not.toContain("ersetzt");
		context.lernabschnitte.abschluss.daten.kuerzelAbschlussNichtZugeordnet = "R/APO-SI05/AGZ_FSL";
		await nextTick();
		expect(wrapper.text()).toContain("R/APO-SI05/AGZ_FSL");
	});

});
