import { flushPromises, mount } from "@vue/test-utils";
import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ArrayList } from "@core/java/util/ArrayList";

import JahrgaengeDaten from "~/components/schule/kataloge/jahrgaenge/daten/JahrgaengeDaten.vue";
import { JahrgaengeAuswahlStateImpl } from "~/states/jahrgaenge/JahrgaengeAuswahlStateImpl";

const context = vi.hoisted(() => ({ kompetenzen: new Set<unknown>(), jahrgaenge: [] as unknown[], state: null as unknown }));

vi.mock("@ui/states/BenutzerState", () => ({ useBenutzerState: () => ({ benutzerHatKompetenz: (k: unknown) => context.kompetenzen.has(k) }) }));
vi.mock("~/router/Api", () => ({
	api: { schema: "schema", server: { getJahrgaenge: () => Promise.resolve(ArrayList.of(...context.jahrgaenge)), patchJahrgang: () => Promise.resolve() } },
}));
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

const TextInputStub = {
	name: "TextInputStub",
	props: { modelValue: { type: null, default: null }, placeholder: { type: String, default: "" }, readonly: { type: Boolean, default: false } },
	emits: ["update:modelValue", "change"],
	template: "<input />",
};
const SelectStub = {
	name: "SelectStub",
	props: { modelValue: { type: null, default: null }, label: { type: String, default: "" }, manager: { type: null, default: null }, readonly: { type: Boolean, default: false } },
	emits: ["update:modelValue"],
	template: "<div />",
};
const CheckboxStub = { name: "CheckboxStub", props: { modelValue: { type: null, default: null }, readonly: { type: Boolean, default: false } }, emits: ["update:modelValue"], template: "<span><slot /></span>" };

function createJahrgang(id: number, kuerzel: string): JahrgangsDaten {
	return Object.assign(new JahrgangsDaten(), {
		id, kuerzel, kurzbezeichnung: kuerzel, bezeichnung: `Jahrgang ${kuerzel}`, sortierung: id, istSichtbar: true, anzahlRestabschnitte: 0,
		idJahrgangStatistik: Jahrgaenge.data().getWertByKuerzel(kuerzel)?.daten(2025)?.id ?? null,
	});
}

/**
 * Erzeugt den Auswahl-State mit den Jahrgängen und dem gewählten Jahrgang und hängt die Komponente ein.
 *
 * @param jahrgaenge   die Jahrgänge des Katalogs
 * @param idSelected   die ID des gewählten Jahrgangs
 */
async function mountComponent(jahrgaenge: JahrgangsDaten[], idSelected: number) {
	context.jahrgaenge = jahrgaenge;
	const state = new JahrgaengeAuswahlStateImpl();
	context.state = state;
	await state.init(1, true);
	await state.setDaten(state.liste.getOrException(idSelected));
	const patch = vi.spyOn(state.stammdaten, "patch");
	const wrapper = mount(JahrgaengeDaten, {
		global: { stubs: { SvwsUiTextInput: TextInputStub, SvwsUiInputNumber: TextInputStub, UiSelect: SelectStub, SvwsUiCheckbox: CheckboxStub } },
	});
	return { wrapper, patch };
}

type Wrapper = Awaited<ReturnType<typeof mountComponent>>["wrapper"];

function findInput(wrapper: Wrapper, placeholder: string) {
	return wrapper.findAllComponents(TextInputStub).find(i => i.props("placeholder") === placeholder)!;
}

function findSelect(wrapper: Wrapper, label: string) {
	return wrapper.findAllComponents(SelectStub).find(s => s.props("label") === label)!;
}

/**
 * Charakterisiert die Detailansicht eines Jahrgangs: Anzeige, Patchen und Schreibschutz.
 */
describe("JahrgaengeDaten", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(() => {
		context.kompetenzen = new Set([BenutzerKompetenz.KATALOG_EINTRAEGE_ANSEHEN, BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN]);
	});

	test("die Ansicht zeigt die Daten des gewählten Jahrgangs", async () => {
		const { wrapper } = await mountComponent([createJahrgang(1, "05"), createJahrgang(2, "06")], 2);

		expect(findInput(wrapper, "Kürzel").props("modelValue")).toBe("06");
		expect(findInput(wrapper, "Bezeichnung").props("modelValue")).toBe("Jahrgang 06");
		expect(findSelect(wrapper, "Jahrgang ASD-Kürzel").props("modelValue")?.kuerzel).toBe("06");
	});

	test("eine geänderte Bezeichnung wird beim Verlassen des Feldes gepatcht", async () => {
		const { wrapper, patch } = await mountComponent([createJahrgang(1, "05")], 1);
		const input = findInput(wrapper, "Bezeichnung");
		input.vm.$emit("update:modelValue", "Klasse 5");
		input.vm.$emit("change");
		await flushPromises();

		expect(patch).toHaveBeenCalledExactlyOnceWith({ bezeichnung: "Klasse 5" });
	});

	test("ein bereits vergebenes Kürzel wird nicht gepatcht", async () => {
		const { wrapper, patch } = await mountComponent([createJahrgang(1, "05"), createJahrgang(2, "06")], 1);
		const input = findInput(wrapper, "Kürzel");
		input.vm.$emit("update:modelValue", "06");
		input.vm.$emit("change");
		await flushPromises();

		expect(patch).not.toHaveBeenCalled();
	});

	test("der Folgejahrgang wird sofort gepatcht, der Jahrgang selbst steht nicht zur Auswahl", async () => {
		const jahrgaenge = [createJahrgang(1, "05"), createJahrgang(2, "06"), createJahrgang(3, "07")];
		const { wrapper, patch } = await mountComponent(jahrgaenge, 1);
		const select = findSelect(wrapper, "Folgejahrgang");
		const options = (select.props("manager") as { filteredOptions: Iterable<JahrgangsDaten> }).filteredOptions;
		expect([...options].map(j => j.id)).toEqual([2, 3]);

		select.vm.$emit("update:modelValue", jahrgaenge[1]);
		await flushPromises();
		expect(patch).toHaveBeenCalledExactlyOnceWith({ idFolgejahrgang: 2 });
	});

	test("ohne Kompetenz zum Ändern sind alle Felder schreibgeschützt", async () => {
		context.kompetenzen.delete(BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
		const { wrapper } = await mountComponent([createJahrgang(1, "05")], 1);

		expect(wrapper.findAllComponents(TextInputStub).every(i => i.props("readonly") === true)).toBe(true);
		expect(wrapper.findAllComponents(SelectStub).every(s => s.props("readonly") === true)).toBe(true);
		expect(wrapper.findComponent(CheckboxStub).props("readonly")).toBe(true);
	});

});
