import { flushPromises, mount } from "@vue/test-utils";
import type { Mock } from "vitest";
import { beforeEach, describe, expect, test, vi } from "vitest";

import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ArrayList } from "@core/java/util/ArrayList";
import { ViewType } from "@ui/ui/nav/ViewType";

import JahrgaengeAuswahl from "~/components/schule/kataloge/jahrgaenge/JahrgaengeAuswahl.vue";
import { JahrgaengeAuswahlStateImpl } from "~/states/jahrgaenge/JahrgaengeAuswahlStateImpl";

const context = vi.hoisted(() => ({ kompetenzen: new Set<unknown>(), jahrgaenge: [] as unknown[], state: null as unknown }));

vi.mock("@ui/states/BenutzerState", () => ({ useBenutzerState: () => ({ benutzerHatKompetenz: (k: unknown) => context.kompetenzen.has(k) }) }));
vi.mock("~/router/Api", () => ({ api: { schema: "schema", server: { getJahrgaenge: () => Promise.resolve(ArrayList.of(...context.jahrgaenge)) } } }));
vi.mock("~/states/jahrgaenge/JahrgaengeAuswahlState", () => ({ useJahrgaengeAuswahlState: () => context.state }));
vi.mock("~/states/jahrgaenge/JahrgaengeAuswahlStateRoutingAdapter", () => ({
	jahrgaengeAuswahlStateRoutingAdapter: { hatGruppenprozesse: true, hatHinzufuegen: true, setViewHinzufuegen: () => {}, setDefaultView: () => {}, isViewRouted: () => true },
}));

const TableStub = {
	name: "TableStub",
	props: { items: { type: null, default: null }, modelValue: { type: null, default: null }, clicked: { type: null, default: null }, selectable: { type: Boolean, default: false } },
	emits: ["update:modelValue", "update:clicked"],
	template: "<div><slot name='search' /><slot name='filterAdvanced' /><div v-for='item in items' :key='item.id' class='row'>{{ item.kuerzel }}</div><slot name='actions' /></div>",
};

const TextInputStub = { name: "TextInputStub", props: { modelValue: { type: null, default: null } }, emits: ["update:modelValue"], template: "<input />" };
const CheckboxStub = { name: "CheckboxStub", props: { modelValue: { type: null, default: null } }, emits: ["update:modelValue"], template: "<span><slot /></span>" };
const ButtonStub = { name: "ButtonStub", props: { disabled: { type: Boolean, default: false } }, emits: ["click"], template: "<button :disabled='disabled' @click=\"$emit('click')\"><slot /></button>" };

function createJahrgang(id: number, kuerzel: string, istSichtbar: boolean = true): JahrgangsDaten {
	return Object.assign(new JahrgangsDaten(), { id, kuerzel, bezeichnung: `Jahrgang ${kuerzel}`, sortierung: id, istSichtbar });
}

/** Die Aufrufe der Umgebung, welche die Komponente auslöst */
interface Env {
	select: Mock<(id?: number | null) => Promise<void>>;
	gotoGruppenprozesse: Mock<(navigate?: boolean) => Promise<void>>;
	gotoHinzufuegen: Mock<(navigate: boolean) => Promise<void>>;
	multiSelection: () => number[];
}

/**
 * Erzeugt den Auswahl-State mit den Jahrgängen und hängt die Komponente ein. Das Routing des Navigators wird durch Spies ersetzt.
 *
 * @param jahrgaenge     die Jahrgänge des Katalogs
 * @param idSelected     die ID des gewählten Jahrgangs oder null
 * @param idVorherige    die ID der vorherigen Einzelauswahl, die beim Aufheben der Mehrfachauswahl wieder gewählt wird
 * @param viewType       die aktive Ansicht
 */
async function mountComponent(jahrgaenge: JahrgangsDaten[], idSelected: number | null = null, idVorherige: number | null = null, viewType: ViewType = ViewType.DEFAULT) {
	context.jahrgaenge = jahrgaenge;
	const state = new JahrgaengeAuswahlStateImpl();
	context.state = state;
	await state.init(1, true);
	if (idVorherige !== null) {
		state.stammdaten.setDaten(state.liste.getOrException(idVorherige));
		state.stammdaten.setDaten(null);
	}
	if (idSelected !== null) {
		await state.setDaten(state.liste.getOrException(idSelected));
	}
	if (viewType === ViewType.GRUPPENPROZESSE) {
		await state.navigator.gotoGruppenprozesse(false);
	} else if (viewType === ViewType.HINZUFUEGEN) {
		await state.navigator.gotoHinzufuegen(false);
	}
	const env: Env = {
		select: vi.spyOn(state.navigator, "select").mockResolvedValue(),
		gotoGruppenprozesse: vi.spyOn(state.navigator, "gotoGruppenprozesse").mockResolvedValue(),
		gotoHinzufuegen: vi.spyOn(state.navigator, "gotoHinzufuegen").mockResolvedValue(),
		multiSelection: () => [...state.liste.auswahl()].map(j => j.id),
	};
	const wrapper = mount(JahrgaengeAuswahl, {
		global: { stubs: { SvwsUiTable: TableStub, SvwsUiTextInput: TextInputStub, SvwsUiCheckbox: CheckboxStub, SvwsUiButton: ButtonStub, SvwsUiTooltip: { template: "<span><slot /></span>" } } },
	});
	return { wrapper, env };
}

type Wrapper = Awaited<ReturnType<typeof mountComponent>>["wrapper"];

function items(wrapper: Wrapper): JahrgangsDaten[] {
	return [...wrapper.findComponent(TableStub).props("items") as Iterable<JahrgangsDaten>];
}

function rows(wrapper: Wrapper): string[] {
	return wrapper.findAll(".row").map(r => r.text());
}

/**
 * Charakterisiert die Auswahlliste der Jahrgänge: Filter, Einzel- und Mehrfachauswahl sowie das Anlegen.
 */
describe("JahrgaengeAuswahl", () => {

	beforeEach(() => {
		context.kompetenzen = new Set([BenutzerKompetenz.KATALOG_EINTRAEGE_ANSEHEN, BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN]);
	});

	test("die Liste zeigt nach der Sortierung nur sichtbare Jahrgänge, bis der Filter Nur Sichtbare ausgeschaltet wird", async () => {
		const { wrapper } = await mountComponent([createJahrgang(2, "06"), createJahrgang(1, "05"), createJahrgang(3, "07", false)]);
		expect(rows(wrapper)).toEqual(["05", "06"]);

		wrapper.findComponent(CheckboxStub).vm.$emit("update:modelValue", false);
		await flushPromises();
		expect(rows(wrapper)).toEqual(["05", "06", "07"]);
	});

	test("die Suche filtert nach Kürzel und Bezeichnung ohne Beachtung der Groß-/Kleinschreibung", async () => {
		const { wrapper } = await mountComponent([createJahrgang(1, "05"), createJahrgang(2, "EF"), createJahrgang(3, "Q1")]);
		wrapper.findComponent(TextInputStub).vm.$emit("update:modelValue", "ef");
		await flushPromises();
		expect(rows(wrapper)).toEqual(["EF"]);

		wrapper.findComponent(TextInputStub).vm.$emit("update:modelValue", "jahrgang q");
		await flushPromises();
		expect(rows(wrapper)).toEqual(["Q1"]);
	});

	test("der gewählte Jahrgang ist in der Standardansicht markiert, ein Klick wählt einen anderen Jahrgang", async () => {
		const { wrapper, env } = await mountComponent([createJahrgang(1, "05"), createJahrgang(2, "06")], 1);
		expect(wrapper.findComponent(TableStub).props("clicked")?.id).toBe(1);

		wrapper.findComponent(TableStub).vm.$emit("update:clicked", items(wrapper)[1]);
		await flushPromises();
		expect(env.select).toHaveBeenCalledWith(2);
	});

	test.each([ViewType.GRUPPENPROZESSE, ViewType.HINZUFUEGEN])("in der Ansicht %s ist kein Jahrgang markiert", async (viewType) => {
		const { wrapper } = await mountComponent([createJahrgang(1, "05")], 1, null, viewType);
		expect(wrapper.findComponent(TableStub).props("clicked")).toBeNull();
	});

	test("eine Mehrfachauswahl wechselt zu den Gruppenprozessen, deren Aufheben wählt wieder den vorherigen Jahrgang", async () => {
		const { wrapper, env } = await mountComponent([createJahrgang(1, "05"), createJahrgang(2, "06"), createJahrgang(3, "07")], null, 2);
		const eintraege = items(wrapper);

		wrapper.findComponent(TableStub).vm.$emit("update:modelValue", [eintraege[0], eintraege[2]]);
		await flushPromises();
		expect(env.multiSelection()).toEqual([1, 3]);
		expect(env.gotoGruppenprozesse).toHaveBeenCalledOnce();

		wrapper.findComponent(TableStub).vm.$emit("update:modelValue", []);
		await flushPromises();
		expect(env.multiSelection()).toEqual([]);
		expect(env.select).toHaveBeenCalledWith(2);
	});

	test("der Knopf zum Anlegen wechselt zur Ansicht Hinzufügen und ist dort deaktiviert", async () => {
		const { wrapper, env } = await mountComponent([createJahrgang(1, "05")], 1);
		await wrapper.findComponent(ButtonStub).trigger("click");
		expect(env.gotoHinzufuegen).toHaveBeenCalledOnce();

		const hinzufuegen = await mountComponent([createJahrgang(1, "05")], 1, null, ViewType.HINZUFUEGEN);
		expect(hinzufuegen.wrapper.findComponent(ButtonStub).props("disabled")).toBe(true);
	});

	test("ohne Kompetenz zum Ändern gibt es weder Mehrfachauswahl noch Anlegen", async () => {
		context.kompetenzen.delete(BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
		const { wrapper } = await mountComponent([createJahrgang(1, "05")], 1);

		expect(wrapper.findComponent(TableStub).props("selectable")).toBe(false);
		expect(wrapper.findComponent(ButtonStub).exists()).toBe(false);
	});

});
