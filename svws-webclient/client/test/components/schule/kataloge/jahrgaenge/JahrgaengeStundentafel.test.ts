import { flushPromises, mount } from "@vue/test-utils";
import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";
import { reactive } from "vue";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";

import JahrgaengeStundentafel from "~/components/schule/kataloge/jahrgaenge/stundentafel/JahrgaengeStundentafel.vue";

const context = vi.hoisted(() => ({ state: null as unknown }));

vi.mock("~/states/jahrgaenge/JahrgaengeAuswahlState", () => ({ useJahrgaengeAuswahlState: () => ({ stundentafel: context.state }) }));
vi.mock("@ui/states/SchuleState", () => ({ useSchuleState: () => ({ schuljahr: 2026, schulform: Schulform.GE }) }));

const UiSelectStub = {
	name: "UiSelectStub",
	props: { modelValue: { type: null, default: null }, label: { type: String, default: "" } },
	emits: ["update:modelValue"],
	template: "<div class='select' :data-label='label' />",
};

const TextInputStub = {
	name: "TextInputStub",
	props: { modelValue: { type: null, default: null }, placeholder: { type: String, default: "" } },
	emits: ["update:modelValue", "change"],
	template: "<input class='input' :data-placeholder='placeholder' />",
};

const CheckboxStub = {
	name: "CheckboxStub",
	props: { modelValue: { type: null, default: null } },
	emits: ["update:modelValue"],
	template: "<span class='checkbox'><slot /></span>",
};

const RadioOptionStub = {
	name: "RadioOptionStub",
	props: { modelValue: { type: null, default: null }, value: { type: null, default: null }, label: { type: String, default: "" } },
	emits: ["update:modelValue"],
	template: "<span class='radio'>{{ label }}</span>",
};

const ButtonStub = {
	name: "ButtonStub",
	props: { disabled: { type: Boolean, default: false } },
	emits: ["click"],
	template: "<button :disabled='disabled' @click=\"$emit('click')\"><slot /></button>",
};

type State = {
	stundentafel: Stundentafel | null;
	stundentafeln: Stundentafel[];
	fachklassen: FachklasseEintrag[];
	hasGewichtungAndFachklasse: boolean;
	patchStundentafel: ReturnType<typeof vi.fn>;
	add: ReturnType<typeof vi.fn>;
};

function createState(stundentafel: Stundentafel, hasGewichtungAndFachklasse: boolean): State {
	return reactive({
		stundentafel,
		stundentafeln: [stundentafel],
		fachklassen: [Object.assign(new FachklasseEintrag(), { id: 7, kuerzel: "FK", bezeichnung: "Fachklasse" })],
		hasTransferKompetenz: false,
		hasUpdateKompetenz: true,
		hasDeleteKompetenz: true,
		hasGewichtungAndFachklasse,
		getStundentafelText: (s: Stundentafel) => s.bezeichnung,
		select: vi.fn(),
		patchStundentafel: vi.fn(() => Promise.resolve()),
		add: vi.fn(() => Promise.resolve()),
		remove: vi.fn(() => Promise.resolve()),
	}) as unknown as State;
}

function createStundentafel(idJahrgang: number | null): Stundentafel {
	return Object.assign(new Stundentafel(), { id: 1, idJahrgang, bezeichnung: "Tafel", sortierung: 10, istSichtbar: true });
}

function mountComponent(state: State) {
	context.state = state;
	return mount(JahrgaengeStundentafel, {
		global: {
			stubs: {
				teleport: true,
				JahrgaengeStundentafelFaecher: true,
				JahrgaengeStundentafelTransferModal: true,
				UiSelect: UiSelectStub,
				SvwsUiTextInput: TextInputStub,
				SvwsUiInputNumber: TextInputStub,
				SvwsUiCheckbox: CheckboxStub,
				SvwsUiRadioOption: RadioOptionStub,
				SvwsUiButton: ButtonStub,
				SvwsUiModal: { props: ["show"], template: "<div v-if='show' class='modal'><slot name='modalContent' /><slot name='modalActions' /></div>" },
			},
		},
	});
}

type Wrapper = ReturnType<typeof mountComponent>;

function findInputs(wrapper: Wrapper, placeholder: string) {
	return wrapper.findAllComponents(TextInputStub).filter(c => c.props("placeholder") === placeholder);
}

function findSelects(wrapper: Wrapper, label: string) {
	return wrapper.findAllComponents(UiSelectStub).filter(c => c.props("label") === label);
}

function findButton(wrapper: Wrapper, text: string) {
	const button = wrapper.findAllComponents(ButtonStub).find(b => b.text().includes(text));
	if (button === undefined) {
		throw new Error("Knopf nicht gefunden: " + text);
	}
	return button;
}

async function enter(input: ReturnType<typeof findInputs>[number], value: unknown) {
	input.vm.$emit("update:modelValue", value);
	input.vm.$emit("change", value);
	await flushPromises();
}

/**
 * Prüft das Bearbeiten und Anlegen von Stundentafeln im Reiter Stundentafel der Jahrgänge.
 */
describe("JahrgaengeStundentafel", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(() => {
		vi.clearAllMocks();
	});

	test("Bezeichnung: eine gültige Änderung wird gespeichert, eine Bezeichnung mit Leerzeichen am Rand oder eine leere nicht", async () => {
		const state = createState(createStundentafel(5), false);
		const wrapper = mountComponent(state);
		const input = findInputs(wrapper, "Bezeichnung")[0];

		await enter(input, " Neu");
		await enter(input, "");
		expect(state.patchStundentafel).not.toHaveBeenCalled();

		await enter(input, "Neu");
		expect(state.patchStundentafel).toHaveBeenCalledWith({ bezeichnung: "Neu" });
	});

	test("Sortierung: eine Änderung wird gespeichert, eine negative nicht", async () => {
		const state = createState(createStundentafel(5), false);
		const wrapper = mountComponent(state);
		const input = findInputs(wrapper, "Sortierung")[0];

		await enter(input, -1);
		expect(state.patchStundentafel).not.toHaveBeenCalled();

		await enter(input, 5);
		expect(state.patchStundentafel).toHaveBeenCalledWith({ sortierung: 5 });
	});

	test("Sichtbar: eine Änderung wird sofort gespeichert", async () => {
		const state = createState(createStundentafel(5), false);
		const wrapper = mountComponent(state);

		wrapper.findAllComponents(CheckboxStub)[0].vm.$emit("update:modelValue", false);
		await flushPromises();

		expect(state.patchStundentafel).toHaveBeenCalledWith({ istSichtbar: false });
	});

	test("Schulgliederung: nur bei einer allgemeinen Stundentafel wählbar, die Auswahl wird sofort gespeichert", async () => {
		expect(findSelects(mountComponent(createState(createStundentafel(5), false)), "Schulgliederung")).toHaveLength(0);

		const state = createState(createStundentafel(null), false);
		const wrapper = mountComponent(state);
		const gliederung = Schulgliederung.data().getWertByKuerzel("***")!.daten(2026)!;
		findSelects(wrapper, "Schulgliederung")[0].vm.$emit("update:modelValue", gliederung);
		await flushPromises();

		expect(state.patchStundentafel).toHaveBeenCalledWith({ idSchulgliederung: gliederung.id });
	});

	test("Fachklasse: nur bei BK, SB und HI wählbar, die Auswahl wird sofort gespeichert", async () => {
		expect(findSelects(mountComponent(createState(createStundentafel(5), false)), "Fachklasse")).toHaveLength(0);

		const state = createState(createStundentafel(5), true);
		const wrapper = mountComponent(state);
		findSelects(wrapper, "Fachklasse")[0].vm.$emit("update:modelValue", state.fachklassen[0]);
		await flushPromises();

		expect(state.patchStundentafel).toHaveBeenCalledWith({ idFachklasse: 7 });
	});

	test("Neue Stundentafel: Anlegen ist erst mit gültiger Bezeichnung möglich und legt eine Stundentafel des Jahrgangs an", async () => {
		const state = createState(createStundentafel(5), true);
		const wrapper = mountComponent(state);
		await findButton(wrapper, "Neue Stundentafel").trigger("click");

		expect(findButton(wrapper, "Anlegen").props("disabled")).toBe(true);
		await enter(findInputs(wrapper, "Bezeichnung").at(-1)!, "Tafel 6");
		expect(findButton(wrapper, "Anlegen").props("disabled")).toBe(false);
		await findButton(wrapper, "Anlegen").trigger("click");
		await flushPromises();

		expect(state.add).toHaveBeenCalledWith({ bezeichnung: "Tafel 6" }, false);
	});

	test("Neue Stundentafel: eine allgemeine Stundentafel wird mit Schulgliederung und Fachklasse angelegt", async () => {
		const state = createState(createStundentafel(5), true);
		const wrapper = mountComponent(state);
		await findButton(wrapper, "Neue Stundentafel").trigger("click");

		await enter(findInputs(wrapper, "Bezeichnung").at(-1)!, "Allgemein");
		wrapper.findAllComponents(RadioOptionStub).find(r => r.props("value") === true)!.vm.$emit("update:modelValue", true);
		await flushPromises();
		const gliederung = Schulgliederung.data().getWertByKuerzel("***")!.daten(2026)!;
		findSelects(wrapper, "Schulgliederung").at(-1)!.vm.$emit("update:modelValue", gliederung);
		findSelects(wrapper, "Fachklasse").at(-1)!.vm.$emit("update:modelValue", state.fachklassen[0]);
		await flushPromises();
		await findButton(wrapper, "Anlegen").trigger("click");
		await flushPromises();

		expect(state.add).toHaveBeenCalledWith({ bezeichnung: "Allgemein", idSchulgliederung: gliederung.id, idFachklasse: 7 }, true);
	});

	test("Übernehmen: Kann die Stundentafel nicht übernommen werden, so ist der Knopf deaktiviert und der Grund wird angezeigt", async () => {
		const state = createState(createStundentafel(5), false);
		Object.assign(state, { hasTransferKompetenz: true, transferBlockReason: "Die Stundentafel ist nicht sichtbar." });
		context.state = state;
		const wrapper = mount(JahrgaengeStundentafel, { global: { stubs: { teleport: true, JahrgaengeStundentafelFaecher: true, SvwsUiButton: ButtonStub,
			JahrgaengeStundentafelTransferModal: { template: "<div><slot :open-modal='() => {}' /></div>" } } } });
		await flushPromises();

		expect(findButton(wrapper, "Fächer aus der Stundentafel übernehmen").props("disabled")).toBe(true);
		expect(wrapper.text()).toContain("Die Stundentafel ist nicht sichtbar.");
	});

});
