import { flushPromises, mount } from "@vue/test-utils";
import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ArrayList } from "@core/java/util/ArrayList";
import { ViewType } from "@ui/ui/nav/ViewType";

import StundentafelnAuswahl from "~/components/schule/kataloge/stundentafeln/StundentafelnAuswahl.vue";
import { StundentafelnAuswahlStateImpl } from "~/states/stundentafeln/StundentafelnAuswahlStateImpl";

const context = vi.hoisted(() => ({ kompetenzen: new Set<unknown>(), schulform: null as unknown, stundentafeln: [] as unknown[], state: null as unknown }));

vi.mock("@ui/states/BenutzerState", () => ({ useBenutzerState: () => ({ benutzerHatKompetenz: (k: unknown) => context.kompetenzen.has(k) }) }));
vi.mock("@ui/states/SchuleState", () => ({ useSchuleState: () => ({ schuljahr: 2026, schulform: context.schulform }) }));
vi.mock("@ui/states/kataloge/FaecherState", () => ({ useFaecherState: () => ({ init: () => Promise.resolve() }) }));
vi.mock("~/states/stundentafeln/StundentafelnAuswahlState", () => ({ useStundentafelnAuswahlState: () => context.state }));
vi.mock("~/states/stundentafeln/StundentafelnAuswahlStateRoutingAdapter", () => ({
	stundentafelnAuswahlStateRoutingAdapter: { hatGruppenprozesse: true, hatHinzufuegen: true, setViewHinzufuegen: () => {}, setDefaultView: () => {}, isViewRouted: () => true },
}));
vi.mock("~/router/Api", () => ({
	api: {
		schema: "schema",
		server: {
			getStundentafeln: () => Promise.resolve(ArrayList.of(...context.stundentafeln)),
			getJahrgaenge: () => Promise.resolve(ArrayList.of(
				Object.assign(new JahrgangsDaten(), { id: 5, kuerzel: "05", bezeichnung: "Jahrgang 5", sortierung: 1 }),
				Object.assign(new JahrgangsDaten(), { id: 6, kuerzel: "06", bezeichnung: "Jahrgang 6", sortierung: 2 }))),
			getLehrer: () => Promise.resolve(new ArrayList()),
			getFachklassen: () => Promise.resolve(ArrayList.of(Object.assign(new FachklasseEintrag(), { id: 7, kuerzel: "FK", bezeichnung: "Fachklasse" }))),
			getKlassenDatenMinimalBySchuljahresabschnitt: () => Promise.resolve(new ArrayList()),
		},
	},
}));

// Die Tabelle übergibt für den Wert null einen leeren Text
const TableStub = {
	name: "TableStub",
	props: { items: { type: null, default: null }, columns: { type: Array, default: () => [] }, modelValue: { type: null, default: null }, clicked: { type: null, default: null }, selectable: { type: Boolean, default: false } },
	emits: ["update:modelValue", "update:clicked"],
	template: `<div><slot name='search' /><slot name='filterAdvanced' />
		<div v-for='item in items' :key='item.id' class='row'>{{ item.bezeichnung }}|<slot name='cell(idJahrgang)' :value='item.idJahrgang ?? ""' :row-data='item' />|<slot name='cell(idFachklasse)' :value='item.idFachklasse ?? ""' :row-data='item' /></div>
		<slot name='actions' /></div>`,
};
const MultiSelectStub = { name: "MultiSelectStub", props: { modelValue: { type: null, default: null }, title: { type: String, default: "" }, items: { type: null, default: null }, itemText: { type: Function, required: true } }, emits: ["update:modelValue"], template: "<span />" };
const ButtonStub = { name: "ButtonStub", props: { disabled: { type: Boolean, default: false } }, emits: ["click"], template: "<button :disabled='disabled' @click=\"$emit('click')\"><slot /></button>" };

function createStundentafel(id: number, bezeichnung: string, idJahrgang: number | null, data: Partial<Stundentafel> = {}): Stundentafel {
	return Object.assign(new Stundentafel(), { id, bezeichnung, idJahrgang, sortierung: 10, ...data });
}

/**
 * Erzeugt den Auswahl-State mit den Stundentafeln und hängt die Komponente ein. Das Routing des Navigators wird durch Spies ersetzt.
 *
 * @param stundentafeln   die Stundentafeln der Schule
 * @param idSelected      die ID der gewählten Stundentafel oder null
 * @param viewType        die aktive Ansicht
 */
async function mountComponent(stundentafeln: Stundentafel[], idSelected: number | null = null, viewType: ViewType = ViewType.DEFAULT) {
	context.stundentafeln = stundentafeln;
	const state = new StundentafelnAuswahlStateImpl();
	context.state = state;
	await state.init(1, true);
	if (idSelected !== null) {
		await state.setDaten(state.liste.getOrException(idSelected));
	}
	if (viewType === ViewType.GRUPPENPROZESSE) {
		await state.navigator.gotoGruppenprozesse(false);
	} else if (viewType === ViewType.HINZUFUEGEN) {
		await state.navigator.gotoHinzufuegen(false);
	}
	const env = {
		state,
		select: vi.spyOn(state.navigator, "select").mockResolvedValue(),
		gotoGruppenprozesse: vi.spyOn(state.navigator, "gotoGruppenprozesse").mockResolvedValue(),
		gotoHinzufuegen: vi.spyOn(state.navigator, "gotoHinzufuegen").mockResolvedValue(),
	};
	const wrapper = mount(StundentafelnAuswahl, {
		global: { stubs: { SvwsUiTable: TableStub, SvwsUiMultiSelect: MultiSelectStub, SvwsUiTextInput: true, SvwsUiCheckbox: true, SvwsUiButton: ButtonStub, SvwsUiTooltip: { template: "<span><slot /></span>" } } },
	});
	return { wrapper, env };
}

type Wrapper = Awaited<ReturnType<typeof mountComponent>>["wrapper"];

function rows(wrapper: Wrapper): string[] {
	return wrapper.findAll(".row").map(r => r.text().replaceAll(/\s/g, ""));
}

function findFilter(wrapper: Wrapper, title: string) {
	return wrapper.findAllComponents(MultiSelectStub).find(f => f.props("title") === title);
}

/**
 * Prüft die Auswahlliste der Stundentafeln: Spalten, Filter, Einzel- und Mehrfachauswahl sowie das Anlegen.
 */
describe("StundentafelnAuswahl", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(() => {
		context.schulform = Schulform.GE;
		context.kompetenzen = new Set([BenutzerKompetenz.KATALOG_EINTRAEGE_ANSEHEN, BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN]);
	});

	test("Die Liste zeigt Bezeichnung und Jahrgang, bei jahrgangsübergreifenden Stundentafeln JU", async () => {
		const { wrapper } = await mountComponent([createStundentafel(1, "A", null), createStundentafel(2, "B", 6), createStundentafel(3, "C", 5)]);

		expect(rows(wrapper)).toEqual(["C|05|", "B|06|", "A|JU|"]);
		expect((wrapper.findComponent(TableStub).props("columns") as { key: string }[]).map(c => c.key)).toEqual(["bezeichnung", "idJahrgang"]);
		expect(findFilter(wrapper, "Fachklasse")).toBeUndefined();
	});

	test("Bei BK, SB und HI gibt es zusätzlich die Fachklasse als Spalte und Filter", async () => {
		context.schulform = Schulform.BK;
		const { wrapper } = await mountComponent([createStundentafel(1, "A", 5, { idFachklasse: 7 }), createStundentafel(2, "B", 5)]);

		expect(rows(wrapper)).toEqual(["A|05|FK", "B|05|"]);
		expect((wrapper.findComponent(TableStub).props("columns") as { key: string }[]).map(c => c.key)).toEqual(["bezeichnung", "idJahrgang", "idFachklasse"]);
		expect(findFilter(wrapper, "Fachklasse")).toBeDefined();
	});

	test("Der Filter Jahrgang enthält JU und beschränkt die Liste", async () => {
		const { wrapper } = await mountComponent([createStundentafel(1, "A", null), createStundentafel(2, "B", 6)]);
		const filter = findFilter(wrapper, "Jahrgang")!;
		const items = [...filter.props("items") as JahrgangsDaten[]];
		expect(items.map(i => filter.props("itemText")(i))).toEqual(["JU", "05", "06"]);

		filter.vm.$emit("update:modelValue", [items[0]]);
		await flushPromises();
		expect(rows(wrapper)).toEqual(["A|JU|"]);
	});

	test("Die gewählte Stundentafel ist in der Standardansicht markiert, ein Klick wählt eine andere", async () => {
		const tafeln = [createStundentafel(1, "A", 5), createStundentafel(2, "B", 5)];
		const { wrapper, env } = await mountComponent(tafeln, 1);
		expect(wrapper.findComponent(TableStub).props("clicked")?.id).toBe(1);

		wrapper.findComponent(TableStub).vm.$emit("update:clicked", tafeln[1]);
		await flushPromises();
		expect(env.select).toHaveBeenCalledWith(2);
	});

	test.each([ViewType.GRUPPENPROZESSE, ViewType.HINZUFUEGEN])("In der Ansicht %s ist keine Stundentafel markiert", async (viewType) => {
		const { wrapper } = await mountComponent([createStundentafel(1, "A", 5)], 1, viewType);
		expect(wrapper.findComponent(TableStub).props("clicked")).toBeNull();
	});

	test("Eine Mehrfachauswahl wechselt zu den Gruppenprozessen, deren Aufheben wählt wieder die zuletzt gewählte Stundentafel", async () => {
		const tafeln = [createStundentafel(1, "A", 5), createStundentafel(2, "B", 5), createStundentafel(3, "C", 5)];
		const { wrapper, env } = await mountComponent(tafeln, 2);
		await env.state.setDaten(tafeln[2]);
		wrapper.findComponent(TableStub).vm.$emit("update:modelValue", [tafeln[0], tafeln[1]]);
		await flushPromises();
		expect([...env.state.liste.auswahl()].map(s => s.id)).toEqual([1, 2]);
		expect(env.gotoGruppenprozesse).toHaveBeenCalledOnce();

		wrapper.findComponent(TableStub).vm.$emit("update:modelValue", []);
		await flushPromises();
		expect(env.select).toHaveBeenCalledExactlyOnceWith(3);
	});

	test("Der Knopf zum Anlegen wechselt zur Ansicht Hinzufügen und ist dort deaktiviert", async () => {
		const { wrapper, env } = await mountComponent([]);
		await wrapper.findComponent(ButtonStub).trigger("click");
		expect(env.gotoHinzufuegen).toHaveBeenCalledOnce();

		const hinzufuegen = await mountComponent([], null, ViewType.HINZUFUEGEN);
		expect(hinzufuegen.wrapper.findComponent(ButtonStub).props("disabled")).toBe(true);
	});

	test("Zum Löschen genügt die Kompetenz zum Löschen: Es gibt die Mehrfachauswahl, aber kein Anlegen", async () => {
		context.kompetenzen = new Set([BenutzerKompetenz.KATALOG_EINTRAEGE_ANSEHEN, BenutzerKompetenz.KATALOG_EINTRAEGE_LOESCHEN]);
		const { wrapper } = await mountComponent([]);
		expect(wrapper.findComponent(TableStub).props("selectable")).toBe(true);
		expect(wrapper.findComponent(ButtonStub).exists()).toBe(false);

		context.kompetenzen = new Set([BenutzerKompetenz.KATALOG_EINTRAEGE_ANSEHEN]);
		const nurAnsehen = await mountComponent([]);
		expect(nurAnsehen.wrapper.findComponent(TableStub).props("selectable")).toBe(false);
	});

});
