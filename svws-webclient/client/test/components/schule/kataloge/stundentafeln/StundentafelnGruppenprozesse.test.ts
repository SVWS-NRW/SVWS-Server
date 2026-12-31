import { flushPromises, mount } from "@vue/test-utils";
import type { Mock } from "vitest";
import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import { LongIdOperationResponse } from "@core/core/data/LongIdOperationResponse";
import { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import type { TabManager } from "@ui/ui/nav/TabManager";
import { ViewType } from "@ui/ui/nav/ViewType";

import StundentafelnGruppenprozesse from "~/components/schule/kataloge/stundentafeln/gruppenprozesse/StundentafelnGruppenprozesse.vue";
import StundentafelnApp from "~/components/schule/kataloge/stundentafeln/StundentafelnApp.vue";
import { StundentafelnAuswahlStateImpl } from "~/states/stundentafeln/StundentafelnAuswahlStateImpl";

const deleteStundentafeln = vi.hoisted(() => ({ fn: null as unknown as Mock<(ids: List<number>) => Promise<List<LongIdOperationResponse>>> }));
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
			deleteStundentafeln: (ids: List<number>) => deleteStundentafeln.fn(ids),
		},
	},
}));

const ButtonStub = { name: "ButtonStub", props: { disabled: { type: Boolean, default: false } }, emits: ["click"], template: "<button :disabled='disabled' @click=\"$emit('click')\"><slot /></button>" };

function createStundentafel(id: number, bezeichnung: string, idJahrgang: number | null, data: Partial<Stundentafel> = {}): Stundentafel {
	return Object.assign(new Stundentafel(), { id, bezeichnung, idJahrgang, sortierung: 10, ...data });
}

/** Erzeugt den Auswahl-State mit drei Stundentafeln, von denen zuerst die dritte und dann die zweite einzeln gewählt war und die erste und dritte in der Mehrfachauswahl sind */
async function createState(): Promise<StundentafelnAuswahlStateImpl> {
	context.stundentafeln = [createStundentafel(1, "A", 5), createStundentafel(2, "B", 5), createStundentafel(3, "C", null)];
	const state = new StundentafelnAuswahlStateImpl();
	context.state = state;
	await state.init(1, true);
	await state.setDaten(state.liste.getOrException(3));
	await state.setDaten(state.liste.getOrException(2));
	await state.setMultiSelection([state.liste.getOrException(1), state.liste.getOrException(3)]);
	await state.navigator.gotoGruppenprozesse(false);
	return state;
}

async function mountGruppenprozesse() {
	await createState();
	return mount(StundentafelnGruppenprozesse, {
		global: { config: { errorHandler: () => {} }, stubs: { SvwsUiButton: ButtonStub, SvwsUiSpinner: true, LogBox: { props: ["logs", "status"], template: "<div class='log'><span v-for='l in logs'>{{ l }}</span><slot name='button' /></div>" } } },
	});
}

/**
 * Prüft das Löschen der Mehrfachauswahl und den Kopf der Gruppenprozesse der Stundentafeln.
 */
describe("StundentafelnGruppenprozesse", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(() => {
		context.schulform = Schulform.GE;
		context.kompetenzen = new Set([BenutzerKompetenz.KATALOG_EINTRAEGE_LOESCHEN]);
		deleteStundentafeln.fn = vi.fn((ids: List<number>) => Promise.resolve(ArrayList.of(...[...ids].map(id => Object.assign(new LongIdOperationResponse(), { id, success: true })))));
	});

	test("Löschen löscht die Stundentafeln der Mehrfachauswahl und protokolliert jede gelöschte", async () => {
		const wrapper = await mountGruppenprozesse();
		expect(wrapper.text()).toContain("Alle ausgewählten Stundentafeln sind bereit zum Löschen.");
		await wrapper.findAllComponents(ButtonStub).find(b => b.text().includes("Löschen"))!.trigger("click");
		await flushPromises();

		expect(deleteStundentafeln.fn).toHaveBeenCalledOnce();
		expect([...deleteStundentafeln.fn.mock.calls[0][0]]).toEqual([1, 3]);
		expect(wrapper.find(".log").text()).toContain("Stundentafel A (ID: 1) wurde erfolgreich gelöscht.");
		expect(wrapper.find(".log").text()).toContain("Stundentafel C (ID: 3) wurde erfolgreich gelöscht.");
	});

	test("ohne Kompetenz zum Löschen fehlt die Karte und es wird ein Hinweis angezeigt", async () => {
		context.kompetenzen = new Set([BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN]);
		const wrapper = await mountGruppenprozesse();

		expect(wrapper.text()).toContain("Für die Nutzung der Gruppenprozesse fehlen Benutzerkompetenzen.");
		expect(wrapper.findAllComponents(ButtonStub)).toHaveLength(0);
	});

	test("der Kopf zeigt die Bezeichnungen der Mehrfachauswahl, Auswahl aufheben wählt wieder die zuletzt einzeln gewählte Stundentafel", async () => {
		const state = await createState();
		const select = vi.spyOn(state.navigator, "select").mockResolvedValue();
		const wrapper = mount(StundentafelnApp, {
			props: { tabManager: () => ({}) as TabManager, activeViewType: ViewType.GRUPPENPROZESSE },
			global: { stubs: { SvwsUiButton: ButtonStub, GruppenprozesseAktionen: true, SvwsUiTabBar: true, RouterView: true } },
		});
		expect(wrapper.find("h2").text()).toBe("Mehrfachauswahl");
		expect(wrapper.find(".svws-subline").text()).toBe("A, C");

		await wrapper.findComponent(ButtonStub).trigger("click");
		await flushPromises();
		expect(select).toHaveBeenCalledExactlyOnceWith(2);
	});

	test("während des Löschens ist der Knopf gesperrt, nach einem Fehler ist er wieder freigegeben", async () => {
		const wrapper = await mountGruppenprozesse();
		let fail: (reason: Error) => void = () => {};
		vi.spyOn(context.state as StundentafelnAuswahlStateImpl, "delete").mockReturnValueOnce(new Promise((_, reject) => fail = reject));
		const button = wrapper.findAllComponents(ButtonStub).find(b => b.text().includes("Löschen"))!;
		expect(button.props("disabled")).toBe(false);

		await button.trigger("click");
		expect(button.props("disabled")).toBe(true);

		fail(new Error("Keine Verbindung"));
		await flushPromises();
		expect(button.props("disabled")).toBe(false);
	});

	test("„Log verwerfen“ gibt den Knopf während des Löschens nicht wieder frei", async () => {
		const wrapper = await mountGruppenprozesse();
		const state = context.state as StundentafelnAuswahlStateImpl;
		const button = wrapper.findAllComponents(ButtonStub).find(b => b.text().includes("Löschen"))!;
		await button.trigger("click");
		await flushPromises();

		await state.setMultiSelection([state.liste.getOrException(2)]);
		let finish: (result: [boolean, List<string | null>]) => void = () => {};
		vi.spyOn(state, "delete").mockReturnValueOnce(new Promise(resolve => finish = resolve));
		await button.trigger("click");
		expect(button.props("disabled")).toBe(true);

		await wrapper.findAllComponents(ButtonStub).find(b => b.text().includes("Log verwerfen"))!.trigger("click");
		expect(wrapper.findAllComponents(ButtonStub).some(b => b.text().includes("Log verwerfen"))).toBe(false);
		expect(button.props("disabled")).toBe(true);

		finish([true, new ArrayList<string | null>()]);
		await flushPromises();
		expect(button.props("disabled")).toBe(false);
	});

});
