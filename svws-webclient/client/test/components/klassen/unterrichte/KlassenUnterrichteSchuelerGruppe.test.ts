import { flushPromises, mount } from "@vue/test-utils";
import { beforeEach, describe, expect, test, vi } from "vitest";

import { Schueler } from "@core/asd/data/schueler/Schueler";

import KlassenUnterrichteSchuelerGruppe from "~/components/klassen/unterrichte/KlassenUnterrichteSchuelerGruppe.vue";
import type { KlassenUnterrichtSchuelerAktion } from "~/states/klassen/KlassenUnterrichtsdatenState";

vi.mock("~/states/klassen/KlassenAuswahlState", () => ({ useKlassenAuswahlState: () => ({ unterrichtsdaten: {} }) }));

const execute = vi.fn();

function mountGruppe(aktion?: Partial<KlassenUnterrichtSchuelerAktion>) {
	const schueler = [1, 2, 3].map(id => ({ schueler: Object.assign(new Schueler(), { id, nachname: `N${id}`, vorname: "V" }), leistungsdaten: null }));
	return mount(KlassenUnterrichteSchuelerGruppe, {
		props: { gruppe: { titel: "Gruppe", schueler, istHinweis: false, aktion: (aktion === undefined) ? undefined : { label: "Entfernen", gesperrt: new Map(), execute, ...aktion } } },
		global: {
			stubs: {
				SvwsUiCheckbox: { name: "SvwsUiCheckbox", props: ["modelValue", "disabled"], template: "<i />" },
				SvwsUiButton: { name: "SvwsUiButton", props: ["disabled"], template: "<button :disabled='disabled'><slot /></button>" },
			},
		},
	});
}

/**
 * Prüft die Auswahl von Schülern und die Aktion in der Schüleransicht eines Unterrichts.
 */
describe("KlassenUnterrichteSchuelerGruppe", () => {

	beforeEach(() => {
		vi.resetAllMocks();
	});

	const checkboxen = (wrapper: ReturnType<typeof mountGruppe>) => wrapper.findAllComponents({ name: "SvwsUiCheckbox" });
	const button = (wrapper: ReturnType<typeof mountGruppe>, text: string) => wrapper.findAllComponents({ name: "SvwsUiButton" }).find(b => b.text().startsWith(text));

	test("Ohne Aktion gibt es keine Auswahl", () => {
		const wrapper = mountGruppe();
		expect(checkboxen(wrapper)).toHaveLength(0);
		expect(wrapper.findAllComponents({ name: "SvwsUiButton" })).toHaveLength(0);
	});

	test("Zu Beginn ist niemand gewählt, gesperrte Schüler sind mit Begründung nicht wählbar", () => {
		const wrapper = mountGruppe({ gesperrt: new Map([[2, "gesperrt"]]) });
		expect(checkboxen(wrapper).map(c => [c.props("modelValue"), c.props("disabled")])).toEqual([[false, false], [false, true], [false, false]]);
		expect(wrapper.text()).toContain("gesperrt");
		expect(button(wrapper, "Entfernen")?.props("disabled")).toBe(true);
	});

	test("Solange die Prüfung läuft, ist niemand wählbar", () => {
		expect(checkboxen(mountGruppe({ gesperrt: null })).every(c => c.props("disabled") === true)).toBe(true);
	});

	test("Ohne Bestätigungstext wird die Aktion sofort für die gewählten Schüler ausgeführt, danach ist niemand mehr gewählt", async () => {
		const wrapper = mountGruppe({});
		checkboxen(wrapper)[2].vm.$emit("update:modelValue", true);
		await flushPromises();
		await button(wrapper, "Entfernen")!.trigger("click");
		await flushPromises();
		expect(execute).toHaveBeenCalledExactlyOnceWith([3]);
		expect(checkboxen(wrapper).some(c => c.props("modelValue") === true)).toBe(false);
	});

	test("Mit Bestätigungstext wird die Aktion erst nach der Rückfrage ausgeführt", async () => {
		const wrapper = mountGruppe({ bestaetigung: "Wirklich?" });
		checkboxen(wrapper)[0].vm.$emit("update:modelValue", true);
		await flushPromises();
		await button(wrapper, "Entfernen")!.trigger("click");
		expect(wrapper.text()).toContain("Wirklich?");
		expect(execute).not.toHaveBeenCalled();

		await button(wrapper, "Endgültig entfernen")!.trigger("click");
		await flushPromises();
		expect(execute).toHaveBeenCalledExactlyOnceWith([1]);
		expect(wrapper.text()).not.toContain("Wirklich?");
	});

	test("Alle auswählen lässt gesperrte Schüler aus", async () => {
		const wrapper = mountGruppe({ label: "Ergänzen", gesperrt: new Map([[1, "gesperrt"]]) });
		await button(wrapper, "Alle auswählen")!.trigger("click");
		await button(wrapper, "Ergänzen")!.trigger("click");
		await flushPromises();
		expect(execute).toHaveBeenCalledExactlyOnceWith([2, 3]);
	});

});
