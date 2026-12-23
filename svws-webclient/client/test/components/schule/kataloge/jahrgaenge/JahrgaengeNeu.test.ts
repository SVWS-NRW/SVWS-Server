import { flushPromises, mount } from "@vue/test-utils";
import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ArrayList } from "@core/java/util/ArrayList";

import JahrgaengeNeu from "~/components/schule/kataloge/jahrgaenge/JahrgaengeNeu.vue";
import { JahrgaengeAuswahlStateImpl } from "~/states/jahrgaenge/JahrgaengeAuswahlStateImpl";

const context = vi.hoisted(() => ({ kompetenzen: new Set<unknown>(), jahrgaenge: [] as unknown[], state: null as unknown }));

vi.mock("@ui/states/BenutzerState", () => ({ useBenutzerState: () => ({ benutzerHatKompetenz: (k: unknown) => context.kompetenzen.has(k) }) }));
vi.mock("~/router/Api", () => ({ api: { schema: "schema", server: { getJahrgaenge: () => Promise.resolve(ArrayList.of(...context.jahrgaenge)) } } }));
vi.mock("~/states/jahrgaenge/JahrgaengeAuswahlState", () => ({ useJahrgaengeAuswahlState: () => context.state }));
vi.mock("~/states/jahrgaenge/JahrgaengeAuswahlStateRoutingAdapter", () => ({
	jahrgaengeAuswahlStateRoutingAdapter: { hatGruppenprozesse: true, hatHinzufuegen: true, setViewHinzufuegen: () => {}, setDefaultView: () => {}, isViewRouted: () => true },
}));
vi.mock("@ui/states/SchuleState", async () => {
	const { Schulform } = await import("@core/asd/types/schule/Schulform");
	return {
		useSchuleState: () => ({
			schuljahr: 2025,
			schulform: Schulform.GY,
			get validatorKontext() {
				const abschnitt = Object.assign(new Schuljahresabschnitt(), { id: 1, schuljahr: 2025, abschnitt: 1 });
				return new ValidatorKontext(1, Schulform.GY, ArrayList.of(abschnitt), 1, false);
			},
		}),
	};
});
vi.mock("~/composables/useNavigationGuard", async () => {
	const { ref } = await import("vue");
	return {
		useNavigationGuard: () => ({ isDirty: ref(false), query: { isOpen: false }, withoutGuard: async (fn: () => Promise<void>) => await fn() }),
	};
});

const TextInputStub = {
	name: "TextInputStub",
	props: { modelValue: { type: null, default: null }, placeholder: { type: String, default: "" }, disabled: { type: Boolean, default: false } },
	emits: ["update:modelValue", "change"],
	template: "<input />",
};
const SelectStub = {
	name: "SelectStub",
	props: { modelValue: { type: null, default: null }, label: { type: String, default: "" }, manager: { type: null, default: null } },
	emits: ["update:modelValue"],
	template: "<div />",
};
const ButtonStub = { name: "ButtonStub", props: { disabled: { type: Boolean, default: false } }, emits: ["click"], template: "<button :disabled='disabled' @click=\"$emit('click')\"><slot /></button>" };

/**
 * Erzeugt den Auswahl-State mit den vorhandenen Jahrgängen und hängt die Komponente ein. Das Anlegen und das Routing werden durch Spies ersetzt.
 *
 * @param jahrgaenge   die vorhandenen Jahrgänge des Katalogs
 */
async function mountComponent(jahrgaenge: JahrgangsDaten[]) {
	context.jahrgaenge = jahrgaenge;
	const state = new JahrgaengeAuswahlStateImpl();
	context.state = state;
	await state.init(1, true);
	await state.navigator.gotoHinzufuegen(false);
	const add = vi.spyOn(state, "add").mockResolvedValue();
	const select = vi.spyOn(state.navigator, "select").mockResolvedValue();
	const wrapper = mount(JahrgaengeNeu, {
		global: { stubs: { SvwsUiTextInput: TextInputStub, SvwsUiInputNumber: TextInputStub, UiSelect: SelectStub, SvwsUiButton: ButtonStub, SvwsUiNavigationGuardModal: true } },
	});
	return { wrapper, add, select };
}

type Wrapper = Awaited<ReturnType<typeof mountComponent>>["wrapper"];

function setInput(wrapper: Wrapper, placeholder: string, value: unknown) {
	wrapper.findAllComponents(TextInputStub).find(i => i.props("placeholder") === placeholder)!.vm.$emit("update:modelValue", value);
}

function setSelect(wrapper: Wrapper, label: string, value: unknown) {
	wrapper.findAllComponents(SelectStub).find(s => s.props("label") === label)!.vm.$emit("update:modelValue", value);
}

function findButton(wrapper: Wrapper, text: string) {
	return wrapper.findAllComponents(ButtonStub).find(b => b.text() === text)!;
}

function createJahrgang(id: number, kuerzel: string): JahrgangsDaten {
	return Object.assign(new JahrgangsDaten(), { id, kuerzel, bezeichnung: `Jahrgang ${kuerzel}`, sortierung: id, istSichtbar: true });
}

/**
 * Charakterisiert das Anlegen eines Jahrgangs: Pflichtfelder, übergebene Daten und Abbrechen.
 */
describe("JahrgaengeNeu", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(() => {
		context.kompetenzen = new Set([BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN, BenutzerKompetenz.SCHULBEZOGENE_DATEN_AENDERN]);
	});

	test("Speichern ist erst mit Kürzel, Bezeichnung und ASD-Jahrgang möglich und übergibt die Daten ohne ID", async () => {
		const { wrapper, add } = await mountComponent([createJahrgang(1, "05")]);
		expect(findButton(wrapper, "Speichern").props("disabled")).toBe(true);

		setInput(wrapper, "Kürzel", "06");
		setInput(wrapper, "Bezeichnung", "Jahrgang 6");
		setSelect(wrapper, "Jahrgang ASD-Kürzel", Jahrgaenge.JAHRGANG_06.daten(2025));
		await flushPromises();
		expect(findButton(wrapper, "Speichern").props("disabled")).toBe(false);

		await findButton(wrapper, "Speichern").trigger("click");
		await flushPromises();
		expect(add).toHaveBeenCalledOnce();
		const daten = add.mock.calls[0][0];
		expect(daten).not.toHaveProperty("id");
		expect(daten).not.toHaveProperty("referenziertInAnderenTabellen");
		expect(daten).toMatchObject({
			kuerzel: "06", bezeichnung: "Jahrgang 6", idJahrgangStatistik: Jahrgaenge.JAHRGANG_06.daten(2025)?.id,
			istSichtbar: true, sortierung: 32000, anzahlRestabschnitte: 0,
		});
	});

	test("ein bereits vergebenes Kürzel sperrt das Speichern", async () => {
		const { wrapper } = await mountComponent([createJahrgang(1, "05")]);
		setInput(wrapper, "Kürzel", "05");
		setInput(wrapper, "Bezeichnung", "Jahrgang 5");
		setSelect(wrapper, "Jahrgang ASD-Kürzel", Jahrgaenge.JAHRGANG_05.daten(2025));
		await flushPromises();

		expect(findButton(wrapper, "Speichern").props("disabled")).toBe(true);
	});

	test("Abbrechen wechselt ohne Auswahl zur Standardansicht", async () => {
		const { wrapper, add, select } = await mountComponent([]);
		await findButton(wrapper, "Abbrechen").trigger("click");
		await flushPromises();

		expect(select).toHaveBeenCalledExactlyOnceWith(null);
		expect(add).not.toHaveBeenCalled();
	});

	test("ohne Kompetenz für schulbezogene Daten ist die Sortierung gesperrt", async () => {
		context.kompetenzen.delete(BenutzerKompetenz.SCHULBEZOGENE_DATEN_AENDERN);
		const { wrapper } = await mountComponent([]);

		expect(wrapper.findAllComponents(TextInputStub).find(i => i.props("placeholder") === "Sortierung")!.props("disabled")).toBe(true);
	});

});
