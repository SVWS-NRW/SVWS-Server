import { flushPromises, mount } from "@vue/test-utils";
import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ArrayList } from "@core/java/util/ArrayList";

import StundentafelnDaten from "~/components/schule/kataloge/stundentafeln/daten/StundentafelnDaten.vue";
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

const UiSelectStub = {
	name: "UiSelectStub",
	props: { modelValue: { type: null, default: null }, label: { type: String, default: "" }, readonly: { type: Boolean, default: false } },
	emits: ["update:modelValue"],
	template: "<div class='select' />",
};
const TextInputStub = {
	name: "TextInputStub",
	props: { modelValue: { type: null, default: null }, placeholder: { type: String, default: "" }, readonly: { type: Boolean, default: false } },
	emits: ["update:modelValue", "change"],
	template: "<input class='input' />",
};
const CheckboxStub = { name: "CheckboxStub", props: { modelValue: { type: null, default: null }, readonly: { type: Boolean, default: false } }, emits: ["update:modelValue"], template: "<span><slot /></span>" };
const ButtonStub = { name: "ButtonStub", props: { disabled: { type: Boolean, default: false } }, emits: ["click"], template: "<button :disabled='disabled' @click=\"$emit('click')\"><slot /></button>" };

function createStundentafel(id: number, bezeichnung: string, idJahrgang: number | null, data: Partial<Stundentafel> = {}): Stundentafel {
	return Object.assign(new Stundentafel(), { id, bezeichnung, idJahrgang, sortierung: 10, ...data });
}

/**
 * Erzeugt den Auswahl-State, wählt die Stundentafel und hängt die Komponente ein. Das Speichern wird durch einen Spy ersetzt.
 *
 * @param stundentafel   die Stundentafel
 */
async function mountComponent(stundentafel: Stundentafel) {
	context.stundentafeln = [stundentafel];
	const state = new StundentafelnAuswahlStateImpl();
	context.state = state;
	await state.init(1, true);
	await state.setDaten(stundentafel);
	const patch = vi.spyOn(state.stammdaten, "patch").mockResolvedValue(true);
	const wrapper = mount(StundentafelnDaten, {
		global: {
			stubs: {
				teleport: true, StundentafelnFaecher: true, StundentafelnTransferModal: { template: "<div><slot :open-modal='() => {}' /></div>" },
				UiSelect: UiSelectStub, SvwsUiTextInput: TextInputStub, SvwsUiInputNumber: TextInputStub, SvwsUiCheckbox: CheckboxStub, SvwsUiButton: ButtonStub,
			},
		},
	});
	return { wrapper, patch };
}

type Wrapper = Awaited<ReturnType<typeof mountComponent>>["wrapper"];

function findInput(wrapper: Wrapper, placeholder: string) {
	return wrapper.findAllComponents(TextInputStub).find(c => c.props("placeholder") === placeholder)!;
}

function findSelect(wrapper: Wrapper, label: string) {
	return wrapper.findAllComponents(UiSelectStub).find(c => c.props("label") === label);
}

async function enter(input: ReturnType<typeof findInput>, value: unknown) {
	input.vm.$emit("update:modelValue", value);
	input.vm.$emit("change", value);
	await flushPromises();
}

/**
 * Prüft das Bearbeiten der gewählten Stundentafel.
 */
describe("StundentafelnDaten", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(() => {
		context.schulform = Schulform.GE;
		context.kompetenzen = new Set([BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN]);
	});

	test("Bezeichnung: eine gültige Änderung wird gespeichert, eine Bezeichnung mit Leerzeichen am Rand oder eine leere nicht", async () => {
		const { wrapper, patch } = await mountComponent(createStundentafel(1, "Tafel", 5));
		const input = findInput(wrapper, "Bezeichnung");

		await enter(input, " Neu");
		await enter(input, "");
		expect(patch).not.toHaveBeenCalled();

		await enter(input, "Neu");
		expect(patch).toHaveBeenCalledWith({ bezeichnung: "Neu" });
	});

	test("Sortierung: eine Änderung wird gespeichert, eine negative nicht", async () => {
		const { wrapper, patch } = await mountComponent(createStundentafel(1, "Tafel", 5));
		const input = findInput(wrapper, "Sortierung");

		await enter(input, -1);
		expect(patch).not.toHaveBeenCalled();

		await enter(input, 5);
		expect(patch).toHaveBeenCalledWith({ sortierung: 5 });
	});

	test("Sichtbar: eine Änderung wird sofort gespeichert", async () => {
		const { wrapper, patch } = await mountComponent(createStundentafel(1, "Tafel", 5));
		wrapper.findComponent(CheckboxStub).vm.$emit("update:modelValue", false);
		await flushPromises();

		expect(patch).toHaveBeenCalledWith({ istSichtbar: false });
	});

	test("Jahrgang: wird nur angezeigt, ohne Jahrgang als JU mit einer Erläuterung", async () => {
		const { wrapper } = await mountComponent(createStundentafel(1, "Tafel", 5));
		expect(findInput(wrapper, "Jahrgang").props()).toMatchObject({ modelValue: "05 - Jahrgang 5", readonly: true });
		expect(wrapper.text()).not.toContain("jahrgangsübergreifende");

		const { wrapper: wrapperJU } = await mountComponent(createStundentafel(1, "Tafel", null));
		expect(findInput(wrapperJU, "Jahrgang").props()).toMatchObject({ modelValue: "JU - Jahrgangsübergreifend", readonly: true });
		expect(wrapperJU.text()).toContain("Eine jahrgangsübergreifende Stundentafel wird allen Klassen und Lernabschnitten angeboten");
	});

	test("Schulgliederung: nur bei einer jahrgangsübergreifenden Stundentafel wählbar, die Auswahl wird sofort gespeichert", async () => {
		expect(findSelect((await mountComponent(createStundentafel(1, "Tafel", 5))).wrapper, "Schulgliederung")).toBeUndefined();

		const { wrapper, patch } = await mountComponent(createStundentafel(1, "Tafel", null));
		const gliederung = Schulgliederung.data().getWertByKuerzel("***")!.daten(2026)!;
		findSelect(wrapper, "Schulgliederung")!.vm.$emit("update:modelValue", gliederung);
		await flushPromises();

		expect(patch).toHaveBeenCalledWith({ idSchulgliederung: gliederung.id });
	});

	test("Fachklasse: nur bei BK, SB und HI wählbar, die Auswahl wird sofort gespeichert", async () => {
		expect(findSelect((await mountComponent(createStundentafel(1, "Tafel", 5))).wrapper, "Fachklasse")).toBeUndefined();

		context.schulform = Schulform.BK;
		const { wrapper, patch } = await mountComponent(createStundentafel(1, "Tafel", 5));
		findSelect(wrapper, "Fachklasse")!.vm.$emit("update:modelValue", (context.state as StundentafelnAuswahlStateImpl).fachklassen.get(7));
		await flushPromises();

		expect(patch).toHaveBeenCalledWith({ idFachklasse: 7 });
	});

	test("Ohne Kompetenz zum Ändern sind alle Felder schreibgeschützt", async () => {
		context.kompetenzen = new Set();
		context.schulform = Schulform.BK;
		const { wrapper } = await mountComponent(createStundentafel(1, "Tafel", null));
		const fields = [...wrapper.findAllComponents(TextInputStub), ...wrapper.findAllComponents(UiSelectStub), ...wrapper.findAllComponents(CheckboxStub)];

		expect(fields).toHaveLength(6);
		expect(fields.map(f => f.props("readonly") as boolean)).not.toContain(false);
	});

	test("Übernehmen: nur mit der Kompetenz für Leistungsdaten, bei einer nicht sichtbaren Stundentafel ist der Knopf mit Angabe des Grunds deaktiviert", async () => {
		expect((await mountComponent(createStundentafel(1, "Tafel", 5))).wrapper.findComponent(ButtonStub).exists()).toBe(false);

		context.kompetenzen.add(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN);
		const { wrapper } = await mountComponent(createStundentafel(1, "Tafel", 5));
		expect(wrapper.findComponent(ButtonStub).text()).toBe("Fächer aus der Stundentafel übernehmen");
		expect(wrapper.findComponent(ButtonStub).props("disabled")).toBe(false);

		const { wrapper: wrapperUnsichtbar } = await mountComponent(createStundentafel(1, "Tafel", 5, { istSichtbar: false }));
		expect(wrapperUnsichtbar.findComponent(ButtonStub).props("disabled")).toBe(true);
		expect(wrapperUnsichtbar.text()).toContain("Die Stundentafel ist nicht sichtbar.");
	});

	test("Schulgliederung: eine unbekannte wird mit einem Hinweis angezeigt, ohne Angabe oder bei einer bekannten fehlt er", async () => {
		const hinweis = "Die gespeicherte Schulgliederung ist unbekannt";
		const { wrapper } = await mountComponent(createStundentafel(1, "Tafel", null, { idSchulgliederung: -1 }));
		expect(wrapper.text()).toContain(hinweis);

		const gliederung = Schulgliederung.data().getWertByKuerzel("***")!.daten(2026)!;
		for (const idSchulgliederung of [null, gliederung.id]) {
			expect((await mountComponent(createStundentafel(1, "Tafel", null, { idSchulgliederung }))).wrapper.text()).not.toContain(hinweis);
		}
	});

});
