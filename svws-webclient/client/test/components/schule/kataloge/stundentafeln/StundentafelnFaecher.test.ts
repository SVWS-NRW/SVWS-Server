import { flushPromises, mount } from "@vue/test-utils";
import type { Mock } from "vitest";
import { beforeEach, describe, expect, test, vi } from "vitest";
import { reactive } from "vue";

import { FachDaten } from "@core/core/data/fach/FachDaten";
import { StundentafelFach } from "@core/core/data/jahrgang/StundentafelFach";
import { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";

import StundentafelnFaecher from "~/components/schule/kataloge/stundentafeln/daten/StundentafelnFaecher.vue";

const context = vi.hoisted(() => ({ state: null as unknown, faecher: new Map<number, unknown>() }));

vi.mock("~/states/stundentafeln/StundentafelnAuswahlState", () => ({
	useStundentafelnAuswahlState: () => ({ stammdaten: context.state, hasUpdateKompetenz: true, hasGewichtungAndFachklasse: true }),
}));
vi.mock("@ui/states/kataloge/FaecherState", () => ({ useFaecherState: () => ({ faecher: { byId: context.faecher } }) }));

const TableGridStub = {
	name: "TableGridStub",
	props: { manager: { type: Function, required: true } },
	template: "<div><slot name='header' /><div v-for='row in manager().daten' :key='row.id' class='row'><slot :row='row' /></div><slot name='footer' /></div>",
};

const TableActionsStub = {
	name: "TableActionsStub",
	props: { actions: { type: Array, required: true } },
	template: "<span><button v-for='a in actions' :key='a.label' class='action' @click='a.action()'>{{ a.label }}</button></span>",
};

const UiSelectStub = {
	name: "UiSelectStub",
	props: { modelValue: { type: null, default: null }, label: { type: String, default: "" } },
	emits: ["update:modelValue"],
	template: "<div class='select' />",
};

const InputNumberStub = {
	name: "InputNumberStub",
	props: { modelValue: { type: null, default: null }, placeholder: { type: String, default: "" } },
	emits: ["update:modelValue", "change"],
	template: "<input class='input' />",
};

const CheckboxStub = {
	name: "CheckboxStub",
	props: { modelValue: { type: null, default: null } },
	emits: ["update:modelValue"],
	template: "<span><slot /></span>",
};

const ButtonStub = {
	name: "ButtonStub",
	props: { disabled: { type: Boolean, default: false } },
	emits: ["click"],
	template: "<button :disabled='disabled' @click=\"$emit('click')\"><slot /></button>",
};

type State = {
	id: number;
	faecher: StundentafelFach[];
	selectableFaecher: FachDaten[];
	addFach: ReturnType<typeof vi.fn>;
	patchFach: ReturnType<typeof vi.fn>;
	removeFaecher: Mock<(ids: number[]) => Promise<void>>;
};

// Lehrkraft A ist nicht mehr sichtbar, aber einem Fach zugeordnet
const lehrerA = Object.assign(new LehrerListeEintrag(), { id: 30, kuerzel: "A", nachname: "Alt", vorname: "Anna", istSichtbar: false });
const lehrerB = Object.assign(new LehrerListeEintrag(), { id: 31, kuerzel: "B", nachname: "Bach", vorname: "Ben", istSichtbar: true });

const fachD = Object.assign(new FachDaten(), { id: 1, kuerzel: "D", bezeichnung: "Deutsch", sortierung: 10 });
const fachM = Object.assign(new FachDaten(), { id: 2, kuerzel: "M", bezeichnung: "Mathematik", sortierung: 20 });

function createState(): State {
	const fach = Object.assign(new StundentafelFach(), { id: 11, idStundentafel: 1, idFach: 1, kursartAllg: "GK", wochenstunden: 4, idLehrer: null,
		istEpochal: false, gewichtungAllgemeinbildend: 1, istSichtbar: true, sortierung: 32000 });
	return reactive({
		id: 1,
		faecher: [fach],
		selectableFaecher: [fachD, fachM],
		lehrer: [lehrerB],
		getLehrer: (id: number | null) => [lehrerA, lehrerB].find(l => l.id === id) ?? null,
		kursarten: new Map([["GK", "Grundkurs"], ["LK", "Leistungskurs"]]),
		defaultKursart: null,
		addFach: vi.fn(() => Promise.resolve()),
		patchFach: vi.fn(() => Promise.resolve()),
		removeFaecher: vi.fn(() => Promise.resolve()),
	}) as unknown as State;
}

function mountComponent(state: State) {
	context.state = state;
	context.faecher = new Map([[1, fachD], [2, fachM]]);
	return mount(StundentafelnFaecher, {
		global: {
			stubs: {
				teleport: true,
				UiTableGrid: TableGridStub,
				UiTableActions: TableActionsStub,
				UiSelect: UiSelectStub,
				SvwsUiInputNumber: InputNumberStub,
				SvwsUiCheckbox: CheckboxStub,
				SvwsUiButton: ButtonStub,
				SvwsUiModal: { props: ["show"], template: "<div v-if='show' class='modal'><slot name='modalContent' /></div>" },
			},
		},
	});
}

type Wrapper = ReturnType<typeof mountComponent>;

async function clickAction(wrapper: Wrapper, label: string) {
	await wrapper.findAll("button.action").find(b => b.text() === label)!.trigger("click");
	await flushPromises();
}

function findInput(wrapper: Wrapper, placeholder: string) {
	return wrapper.findAllComponents(InputNumberStub).find(c => c.props("placeholder") === placeholder)!;
}

function findSelect(wrapper: Wrapper, label: string) {
	return wrapper.findAllComponents(UiSelectStub).find(c => c.props("label") === label)!;
}

function findSpeichern(wrapper: Wrapper) {
	return wrapper.findAllComponents(ButtonStub).find(b => b.text() === "Speichern")!;
}

async function set(component: { vm: { $emit: (event: string, value: unknown) => void } }, value: unknown) {
	component.vm.$emit("update:modelValue", value);
	await flushPromises();
}

/**
 * Prüft das Modal zum Hinzufügen und Bearbeiten der Fächer einer Stundentafel.
 */
describe("StundentafelnFaecher", () => {

	beforeEach(() => {
		vi.clearAllMocks();
	});

	test("Hinzufügen: Speichern ist erst mit einem Fach möglich und legt das Fach mit den Vorgabewerten und der Sortierung des Fachs an", async () => {
		const state = createState();
		const wrapper = mountComponent(state);
		await clickAction(wrapper, "Fach hinzufügen");

		expect(findSpeichern(wrapper).props("disabled")).toBe(true);
		await set(findSelect(wrapper, "Fach"), fachM);
		expect(findSpeichern(wrapper).props("disabled")).toBe(false);
		await findSpeichern(wrapper).trigger("click");
		await flushPromises();

		expect(state.addFach).toHaveBeenCalledWith({ idFach: 2, kursartAllg: null, wochenstunden: 0, idLehrer: null, istEpochal: false,
			gewichtungAllgemeinbildend: 1, istSichtbar: true, sortierung: 20 });
		expect(wrapper.find(".modal").exists()).toBe(false);
	});

	test("Hinzufügen: Die Kursart ist mit der Vorgabe des States vorbelegt", async () => {
		const state = createState();
		Object.assign(state, { kursarten: new Map([["GK", "Grundkurs"], ["PUK", "Unterricht im Klassenverband"]]), defaultKursart: "PUK" });
		const wrapper = mountComponent(state);
		await clickAction(wrapper, "Fach hinzufügen");

		expect(findSelect(wrapper, "Kursart").props("modelValue")).toBe("PUK");
		await set(findSelect(wrapper, "Fach"), fachM);
		await findSpeichern(wrapper).trigger("click");
		await flushPromises();

		expect(state.addFach).toHaveBeenCalledWith(expect.objectContaining({ idFach: 2, kursartAllg: "PUK" }));
	});

	test("Hinzufügen: Die Sortierung folgt dem zuletzt gewählten Fach", async () => {
		const wrapper = mountComponent(createState());
		await clickAction(wrapper, "Fach hinzufügen");

		await set(findSelect(wrapper, "Fach"), fachM);
		expect(findInput(wrapper, "Sortierung").props("modelValue")).toBe(20);
		await set(findSelect(wrapper, "Fach"), fachD);
		expect(findInput(wrapper, "Sortierung").props("modelValue")).toBe(10);
	});

	test("Bearbeiten: Der Wechsel des Fachs lässt die Sortierung unverändert", async () => {
		const state = createState();
		const wrapper = mountComponent(state);
		await clickAction(wrapper, "Bearbeiten");

		await set(findSelect(wrapper, "Fach"), fachM);

		expect(findInput(wrapper, "Sortierung").props("modelValue")).toBe(32000);
	});

	test("Hinzufügen: negative Wochenstunden, Gewichtung oder Sortierung verhindern das Speichern", async () => {
		const wrapper = mountComponent(createState());
		await clickAction(wrapper, "Fach hinzufügen");
		await set(findSelect(wrapper, "Fach"), fachM);

		for (const placeholder of ["Wochenstunden", "Gewichtung allgemeinbildend", "Sortierung"]) {
			const input = findInput(wrapper, placeholder);
			const before = input.props("modelValue") as number;
			await set(input, -1);
			expect(findSpeichern(wrapper).props("disabled"), placeholder).toBe(true);
			await set(input, before);
			expect(findSpeichern(wrapper).props("disabled"), placeholder).toBe(false);
		}
	});

	test("Bearbeiten: das Modal zeigt die Werte des Fachs, Speichern sendet nur die geänderten Werte", async () => {
		const state = createState();
		const wrapper = mountComponent(state);
		await clickAction(wrapper, "Bearbeiten");

		expect(findSelect(wrapper, "Fach").props("modelValue")).toBe(fachD);
		expect(findSelect(wrapper, "Kursart").props("modelValue")).toBe("GK");
		expect(findInput(wrapper, "Wochenstunden").props("modelValue")).toBe(4);

		await set(findInput(wrapper, "Wochenstunden"), 3);
		await set(findSelect(wrapper, "Kursart"), "LK");
		await findSpeichern(wrapper).trigger("click");
		await flushPromises();

		expect(state.patchFach).toHaveBeenCalledWith(11, { wochenstunden: 3, kursartAllg: "LK" });
		expect(state.faecher[0].wochenstunden).toBe(4);
	});

	test("Bearbeiten: Abbrechen verwirft die Änderungen", async () => {
		const state = createState();
		const wrapper = mountComponent(state);
		await clickAction(wrapper, "Bearbeiten");
		await set(findInput(wrapper, "Wochenstunden"), 3);
		await wrapper.findAllComponents(ButtonStub).find(b => b.text() === "Abbrechen")!.trigger("click");
		await flushPromises();

		expect(state.patchFach).not.toHaveBeenCalled();
		expect(state.faecher[0].wochenstunden).toBe(4);
		await clickAction(wrapper, "Bearbeiten");
		expect(findInput(wrapper, "Wochenstunden").props("modelValue")).toBe(4);
	});

	test("Eine nicht mehr sichtbare Lehrkraft wird in der Tabelle und beim Bearbeiten angezeigt, neu wählbar sind nur sichtbare", async () => {
		const state = createState();
		state.faecher[0].idLehrer = 30;
		const wrapper = mountComponent(state);

		expect(wrapper.find(".row").text()).toContain("A");
		await clickAction(wrapper, "Bearbeiten");

		const select = findSelect(wrapper, "Lehrkraft");
		expect(select.props("modelValue")).toBe(lehrerA);
		const manager = (select.vm.$attrs as { manager: { filteredOptions: Iterable<LehrerListeEintrag> } }).manager;
		expect([...manager.filteredOptions].map(l => l.kuerzel)).toEqual(["B", "A"]);
	});

	test("Beim Wechsel der Stundentafel wird das Modal geschlossen, die Eingaben werden nicht bei der neuen Stundentafel gespeichert", async () => {
		const state = createState();
		const wrapper = mountComponent(state);
		await clickAction(wrapper, "Fach hinzufügen");
		await set(findSelect(wrapper, "Fach"), fachM);

		state.id = 2;
		await flushPromises();

		expect(wrapper.find(".modal").exists()).toBe(false);
		expect(state.addFach).not.toHaveBeenCalled();
	});

	test("Entfernen: schlägt es bei einem Teil der Fächer fehl, so bleiben nur die noch vorhandenen Fächer ausgewählt", async () => {
		const state = createState();
		state.faecher.push(Object.assign(new StundentafelFach(), { id: 12, idStundentafel: 1, idFach: 2, istSichtbar: true, sortierung: 32000 }));
		state.removeFaecher.mockImplementationOnce(() => {
			state.faecher = state.faecher.filter(f => f.id !== 11);
			return Promise.reject(new Error("Nicht alle Fächer konnten entfernt werden."));
		});
		const wrapper = mountComponent(state);
		await set(wrapper.findAllComponents(CheckboxStub)[0], true);
		// Der Fehler wird in der Anwendung global angezeigt, hier wird er nur abgefangen
		const listeners = process.listeners("unhandledRejection");
		const onRejection = vi.fn();
		process.removeAllListeners("unhandledRejection").on("unhandledRejection", onRejection);
		try {
			await clickAction(wrapper, "Ausgewählte Fächer entfernen");
			await vi.waitFor(() => expect(onRejection).toHaveBeenCalledOnce());
		} finally {
			process.removeAllListeners("unhandledRejection");
			listeners.forEach(l => process.on("unhandledRejection", l));
		}
		await clickAction(wrapper, "Ausgewählte Fächer entfernen");

		expect(state.removeFaecher.mock.calls).toEqual([[[11, 12]], [[12]]]);
	});

});
