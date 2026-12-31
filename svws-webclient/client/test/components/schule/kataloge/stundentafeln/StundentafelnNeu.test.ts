import { flushPromises, mount } from "@vue/test-utils";
import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";
import { ref } from "vue";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import type { ValidatorFehler } from "@core/asd/validate/ValidatorFehler";
import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";

import StundentafelnNeu from "~/components/schule/kataloge/stundentafeln/StundentafelnNeu.vue";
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

const isDirty = ref(false);
vi.mock("~/composables/useNavigationGuard", () => ({
	useNavigationGuard: () => ({ isDirty, query: { isOpen: false }, withoutGuard: async (fn: () => Promise<void>) => await fn() }),
}));

const TextInputStub = {
	name: "TextInputStub",
	props: { modelValue: { type: null, default: null }, placeholder: { type: String, default: "" }, validation: { type: Function, default: null } },
	emits: ["update:modelValue", "change"],
	template: "<input />",
};
const SelectStub = {
	name: "SelectStub",
	props: { modelValue: { type: null, default: null }, label: { type: String, default: "" }, manager: { type: null, default: null } },
	emits: ["update:modelValue"],
	template: "<div />",
};
const CheckboxStub = { name: "CheckboxStub", props: { modelValue: { type: null, default: null } }, emits: ["update:modelValue"], template: "<span><slot /></span>" };
const ButtonStub = { name: "ButtonStub", props: { disabled: { type: Boolean, default: false } }, emits: ["click"], template: "<button :disabled='disabled' @click=\"$emit('click')\"><slot /></button>" };

function createStundentafel(id: number, bezeichnung: string, idJahrgang: number | null, data: Partial<Stundentafel> = {}): Stundentafel {
	return Object.assign(new Stundentafel(), { id, bezeichnung, idJahrgang, sortierung: 10, ...data });
}

/** Erzeugt den Auswahl-State und hängt die Komponente ein. Das Anlegen und das Routing werden durch Spies ersetzt. */
async function mountComponent() {
	const state = new StundentafelnAuswahlStateImpl();
	context.state = state;
	await state.init(1, true);
	await state.navigator.gotoHinzufuegen(false);
	const add = vi.spyOn(state, "add").mockResolvedValue();
	const select = vi.spyOn(state.navigator, "select").mockResolvedValue();
	const wrapper = mount(StundentafelnNeu, {
		global: { stubs: { SvwsUiTextInput: TextInputStub, SvwsUiInputNumber: TextInputStub, UiSelect: SelectStub, SvwsUiCheckbox: CheckboxStub, SvwsUiButton: ButtonStub, SvwsUiNavigationGuardModal: true } },
	});
	return { wrapper, state, add, select };
}

type Wrapper = Awaited<ReturnType<typeof mountComponent>>["wrapper"];

function findInput(wrapper: Wrapper, placeholder: string) {
	return wrapper.findAllComponents(TextInputStub).find(i => i.props("placeholder") === placeholder)!;
}

function findSelect(wrapper: Wrapper, label: string) {
	return wrapper.findAllComponents(SelectStub).find(s => s.props("label") === label);
}

function findButton(wrapper: Wrapper, text: string) {
	return wrapper.findAllComponents(ButtonStub).find(b => b.text() === text)!;
}

async function setSelect(wrapper: Wrapper, label: string, value: unknown) {
	findSelect(wrapper, label)!.vm.$emit("update:modelValue", value);
	await flushPromises();
}

async function setBezeichnung(wrapper: Wrapper, value: string) {
	findInput(wrapper, "Bezeichnung").vm.$emit("update:modelValue", value);
	await flushPromises();
}

function getAnzahlHinweise(wrapper: Wrapper): number {
	return (findInput(wrapper, "Bezeichnung").props("validation") as () => List<ValidatorFehler>)().size();
}

/**
 * Prüft das Anlegen einer Stundentafel für einen Jahrgang und einer jahrgangsübergreifenden Stundentafel (JU).
 */
describe("StundentafelnNeu", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(() => {
		context.schulform = Schulform.GE;
		context.kompetenzen = new Set([BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN]);
		context.stundentafeln = [];
		isDirty.value = false;
	});

	test("Jahrgang: zur Auswahl stehen zuerst JU und dann die Jahrgänge, vorausgewählt ist keiner", async () => {
		const { wrapper } = await mountComponent();
		const select = findSelect(wrapper, "Jahrgang")!;

		expect(select.props("modelValue")).toBeNull();
		const manager = select.props("manager");
		expect([...manager.filteredOptions].map(o => manager.getOptionText(o))).toEqual(["JU - Jahrgangsübergreifend", "05 - Jahrgang 5", "06 - Jahrgang 6"]);
	});

	test("Speichern ist erst mit Bezeichnung und Jahrgang möglich und legt die Stundentafel des Jahrgangs mit den Vorgabewerten an", async () => {
		const { wrapper, state, add } = await mountComponent();
		await setBezeichnung(wrapper, "Tafel 5");
		expect(findButton(wrapper, "Speichern").props("disabled")).toBe(true);
		await setSelect(wrapper, "Jahrgang", state.jahrgaenge.get(5));
		expect(findButton(wrapper, "Speichern").props("disabled")).toBe(false);
		expect(findSelect(wrapper, "Schulgliederung")).toBeUndefined();
		expect(findSelect(wrapper, "Fachklasse")).toBeUndefined();

		await setBezeichnung(wrapper, " Tafel 5");
		expect(findButton(wrapper, "Speichern").props("disabled")).toBe(true);
		await setBezeichnung(wrapper, "Tafel 5");
		await findButton(wrapper, "Speichern").trigger("click");
		await flushPromises();

		expect(add).toHaveBeenCalledExactlyOnceWith({ bezeichnung: "Tafel 5", idJahrgang: 5, idSchulgliederung: null, idFachklasse: null, istSichtbar: true, sortierung: 32000 });
	});

	test("JU: eine jahrgangsübergreifende Stundentafel wird mit Schulgliederung und Fachklasse angelegt", async () => {
		context.schulform = Schulform.BK;
		const { wrapper, state, add } = await mountComponent();
		const gliederung = Schulgliederung.data().getWertByKuerzel("A01")!.daten(2026)!;
		await setBezeichnung(wrapper, "Übergreifend");
		await setSelect(wrapper, "Jahrgang", state.jahrgangsuebergreifend);
		await setSelect(wrapper, "Schulgliederung", gliederung);
		await setSelect(wrapper, "Fachklasse", state.fachklassen.get(7));
		expect(wrapper.text()).toContain("Eine jahrgangsübergreifende Stundentafel wird allen Klassen und Lernabschnitten angeboten");
		await findButton(wrapper, "Speichern").trigger("click");
		await flushPromises();

		expect(add).toHaveBeenCalledExactlyOnceWith(expect.objectContaining({ bezeichnung: "Übergreifend", idJahrgang: null, idSchulgliederung: gliederung.id, idFachklasse: 7 }));
	});

	test("Der Wechsel von JU zu einem Jahrgang verwirft die Schulgliederung und behält die Fachklasse", async () => {
		context.schulform = Schulform.BK;
		const { wrapper, state, add } = await mountComponent();
		await setBezeichnung(wrapper, "Tafel");
		await setSelect(wrapper, "Jahrgang", state.jahrgangsuebergreifend);
		await setSelect(wrapper, "Schulgliederung", Schulgliederung.data().getWertByKuerzel("A01")!.daten(2026)!);
		await setSelect(wrapper, "Fachklasse", state.fachklassen.get(7));
		await setSelect(wrapper, "Jahrgang", state.jahrgaenge.get(6));
		await findButton(wrapper, "Speichern").trigger("click");
		await flushPromises();

		expect(add).toHaveBeenCalledExactlyOnceWith(expect.objectContaining({ idJahrgang: 6, idSchulgliederung: null, idFachklasse: 7 }));
	});

	test("Der Hinweis auf eine doppelte Bezeichnung richtet sich nach dem gewählten Jahrgang und sperrt das Speichern nicht", async () => {
		context.stundentafeln = [createStundentafel(1, "Tafel", 5)];
		const { wrapper, state } = await mountComponent();
		await setBezeichnung(wrapper, "Tafel");
		expect(getAnzahlHinweise(wrapper)).toBe(0);
		await setSelect(wrapper, "Jahrgang", state.jahrgaenge.get(5));
		expect(getAnzahlHinweise(wrapper)).toBe(1);
		expect(findButton(wrapper, "Speichern").props("disabled")).toBe(false);
		await setSelect(wrapper, "Jahrgang", state.jahrgaenge.get(6));
		expect(getAnzahlHinweise(wrapper)).toBe(0);
		await setSelect(wrapper, "Jahrgang", state.jahrgangsuebergreifend);
		expect(getAnzahlHinweise(wrapper)).toBe(1);
	});

	test("Eingaben werden beim Verlassen der Ansicht abgesichert, Abbrechen wechselt ohne Auswahl zur Standardansicht", async () => {
		const { wrapper, state, add, select } = await mountComponent();
		expect(isDirty.value).toBe(false);
		await setSelect(wrapper, "Jahrgang", state.jahrgangsuebergreifend);
		expect(isDirty.value).toBe(true);

		await findButton(wrapper, "Abbrechen").trigger("click");
		await flushPromises();
		expect(select).toHaveBeenCalledExactlyOnceWith(null);
		expect(add).not.toHaveBeenCalled();
	});

});
