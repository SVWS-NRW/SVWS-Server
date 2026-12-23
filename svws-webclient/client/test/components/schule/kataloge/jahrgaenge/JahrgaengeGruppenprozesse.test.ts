import { flushPromises, mount } from "@vue/test-utils";
import type { Mock } from "vitest";
import { beforeEach, describe, expect, test, vi } from "vitest";

import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import { LongIdOperationResponse } from "@core/core/data/LongIdOperationResponse";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";

import JahrgaengeGruppenprozesse from "~/components/schule/kataloge/jahrgaenge/gruppenprozesse/JahrgaengeGruppenprozesse.vue";
import { JahrgaengeAuswahlStateImpl } from "~/states/jahrgaenge/JahrgaengeAuswahlStateImpl";

const context = vi.hoisted(() => ({
	kompetenzen: new Set<unknown>(),
	jahrgaenge: [] as unknown[],
	stundentafeln: [] as unknown[],
	state: null as unknown,
	deleteJahrgaenge: null as unknown as Mock<(ids: List<number>, schema: string) => Promise<List<LongIdOperationResponse>>>,
}));

vi.mock("~/router/Api", () => ({
	api: {
		schema: "schema",
		server: {
			getJahrgaenge: () => Promise.resolve(ArrayList.of(...context.jahrgaenge)),
			getStundentafeln: () => Promise.resolve(ArrayList.of(...context.stundentafeln)),
			deleteJahrgaenge: (ids: List<number>, schema: string) => context.deleteJahrgaenge(ids, schema),
		},
	},
}));
vi.mock("@ui/states/BenutzerState", () => ({ useBenutzerState: () => ({ benutzerHatKompetenz: (k: unknown) => context.kompetenzen.has(k) }) }));
vi.mock("~/states/jahrgaenge/JahrgaengeAuswahlState", () => ({ useJahrgaengeAuswahlState: () => context.state }));
vi.mock("~/states/jahrgaenge/JahrgaengeAuswahlStateRoutingAdapter", () => ({
	jahrgaengeAuswahlStateRoutingAdapter: { hatGruppenprozesse: true, hatHinzufuegen: true, setViewHinzufuegen: () => {}, setDefaultView: () => {}, isViewRouted: () => true },
}));

const ButtonStub = { name: "ButtonStub", props: { disabled: { type: Boolean, default: false } }, emits: ["click"], template: "<button :disabled='disabled' @click=\"$emit('click')\"><slot /></button>" };

function createJahrgang(id: number, kuerzel: string, referenziert: boolean): JahrgangsDaten {
	return Object.assign(new JahrgangsDaten(), { id, kuerzel, bezeichnung: `Jahrgang ${kuerzel}`, sortierung: id, istSichtbar: true, referenziertInAnderenTabellen: referenziert });
}

function createStundentafel(id: number, idJahrgang: number | null): Stundentafel {
	return Object.assign(new Stundentafel(), { id, idJahrgang, bezeichnung: `Tafel ${id}` });
}

/**
 * Erzeugt den Auswahl-State mit den Jahrgängen und der Mehrfachauswahl und hängt die Komponente ein.
 *
 * @param jahrgaenge   die Jahrgänge des Katalogs
 * @param idsAuswahl   die IDs der Jahrgänge der Mehrfachauswahl
 */
async function mountComponent(jahrgaenge: JahrgangsDaten[], idsAuswahl: number[]) {
	context.jahrgaenge = jahrgaenge;
	const state = new JahrgaengeAuswahlStateImpl();
	context.state = state;
	await state.init(1, true);
	await state.setMultiSelection(idsAuswahl.map(id => state.liste.getOrException(id)));
	await state.navigator.gotoGruppenprozesse(false);
	await state.loadGruppenprozesse();
	const wrapper = mount(JahrgaengeGruppenprozesse, {
		global: { stubs: { SvwsUiButton: ButtonStub, SvwsUiSpinner: true, LogBox: { props: ["logs", "status"], template: "<div class='log'><span v-for='l in logs'>{{ l }}</span><slot name='button' /></div>" } } },
	});
	await flushPromises();
	return wrapper;
}

function findLoeschen(wrapper: Awaited<ReturnType<typeof mountComponent>>) {
	return wrapper.findAllComponents(ButtonStub).find(b => b.text().includes("Löschen"))!;
}

/**
 * Charakterisiert die Gruppenprozesse der Jahrgänge: Prüfung vor dem Löschen und Löschen der Mehrfachauswahl.
 */
describe("JahrgaengeGruppenprozesse", () => {


	beforeEach(() => {
		context.kompetenzen = new Set([BenutzerKompetenz.KATALOG_EINTRAEGE_ANSEHEN, BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN, BenutzerKompetenz.KATALOG_EINTRAEGE_LOESCHEN]);
		context.stundentafeln = [];
		context.deleteJahrgaenge = vi.fn((ids: List<number>) => Promise.resolve(ArrayList.of(...[...ids].map(id => Object.assign(new LongIdOperationResponse(), { id, success: true })))));
	});

	test("nicht referenzierte Jahrgänge sind bereit zum Löschen", async () => {
		const wrapper = await mountComponent([createJahrgang(1, "05", false), createJahrgang(2, "06", false)], [1, 2]);

		expect(wrapper.text()).toContain("Alle ausgewählten Jahrgänge sind bereit zum Löschen.");
		expect(findLoeschen(wrapper).props("disabled")).toBe(false);
	});

	test("referenzierte Jahrgänge werden mit Bezeichnung gemeldet und verhindern das Löschen", async () => {
		const wrapper = await mountComponent([createJahrgang(1, "05", true), createJahrgang(2, "06", false)], [1, 2]);

		expect(wrapper.text()).toContain("Die folgenden Jahrgänge sind an anderer Stelle referenziert und können daher nicht gelöscht werden:");
		expect(wrapper.text()).toContain("- Jahrgang 05");
		expect(wrapper.text()).not.toContain("- Jahrgang 06");
		expect(findLoeschen(wrapper).props("disabled")).toBe(true);
	});

	test("ohne Kompetenz zum Löschen fehlt die Karte und es wird ein Hinweis angezeigt", async () => {
		context.kompetenzen.delete(BenutzerKompetenz.KATALOG_EINTRAEGE_LOESCHEN);
		const wrapper = await mountComponent([createJahrgang(1, "05", false)], [1]);

		expect(wrapper.text()).toContain("Für die Nutzung der Gruppenprozesse fehlen Benutzerkompetenzen.");
		expect(wrapper.findAllComponents(ButtonStub).some(b => b.text().includes("Löschen"))).toBe(false);
	});

	test("Löschen löscht die Jahrgänge der Mehrfachauswahl und protokolliert jeden gelöschten Jahrgang", async () => {
		const wrapper = await mountComponent([createJahrgang(1, "05", false), createJahrgang(2, "06", false), createJahrgang(3, "07", false)], [1, 2]);
		await findLoeschen(wrapper).trigger("click");
		await flushPromises();

		expect(context.deleteJahrgaenge).toHaveBeenCalledOnce();
		expect([...context.deleteJahrgaenge.mock.calls[0][0]]).toEqual([1, 2]);
		expect(wrapper.find(".log").text()).toContain("Jahrgang 05 (ID: 1) wurde erfolgreich gelöscht.");
		expect(wrapper.find(".log").text()).toContain("Jahrgang 06 (ID: 2) wurde erfolgreich gelöscht.");
	});

	test("ein vom Server abgelehntes Löschen wird mit dessen Meldung protokolliert", async () => {
		context.deleteJahrgaenge = vi.fn((_ids: List<number>) => Promise.resolve(ArrayList.of(Object.assign(new LongIdOperationResponse(), { id: 1, success: false, log: ArrayList.of("Fehler beim Löschen") }))));
		const wrapper = await mountComponent([createJahrgang(1, "05", false)], [1]);
		await findLoeschen(wrapper).trigger("click");
		await flushPromises();

		expect(wrapper.find(".log").text()).toContain("Fehler beim Löschen");
		expect(wrapper.find(".log").text()).not.toContain("erfolgreich gelöscht");
	});

	test("mitgelöschte Stundentafeln werden je Jahrgang gezählt, ohne das Löschen zu verhindern", async () => {
		context.stundentafeln = [createStundentafel(1, 1), createStundentafel(2, 1), createStundentafel(3, 2), createStundentafel(4, 3), createStundentafel(5, null)];
		const wrapper = await mountComponent([createJahrgang(1, "05", false), createJahrgang(2, "06", false), createJahrgang(3, "07", false)], [1, 2]);

		expect(wrapper.text()).toContain("Mit den ausgewählten Jahrgängen werden auch 3 Stundentafeln gelöscht: 05 (2), 06 (1).");
		expect(findLoeschen(wrapper).props("disabled")).toBe(false);
	});

	test("eine mitgelöschte Stundentafel wird in der Einzahl gemeldet, ohne Stundentafeln gibt es keinen Hinweis", async () => {
		context.stundentafeln = [createStundentafel(1, 1)];
		const wrapper = await mountComponent([createJahrgang(1, "05", false), createJahrgang(2, "06", false)], [1]);
		expect(wrapper.text()).toContain("Mit den ausgewählten Jahrgängen wird auch 1 Stundentafel gelöscht: 05 (1).");

		const wrapperOhne = await mountComponent([createJahrgang(1, "05", false), createJahrgang(2, "06", false)], [2]);
		expect(wrapperOhne.text()).not.toContain("Stundentafel");
	});

	test("der Hinweis auf mitgelöschte Stundentafeln bleibt nach einem Löschen und einem Abschnittswechsel erhalten", async () => {
		context.stundentafeln = [createStundentafel(1, 1), createStundentafel(2, 2), createStundentafel(3, 3)];
		const wrapper = await mountComponent([createJahrgang(1, "05", false), createJahrgang(2, "06", false), createJahrgang(3, "07", false)], [1]);
		await findLoeschen(wrapper).trigger("click");
		await flushPromises();
		context.jahrgaenge = [createJahrgang(2, "06", false), createJahrgang(3, "07", false)];

		const state = context.state as JahrgaengeAuswahlStateImpl;
		await state.setMultiSelection([state.liste.getOrException(2)]);
		await flushPromises();
		expect(wrapper.text()).toContain("Mit den ausgewählten Jahrgängen wird auch 1 Stundentafel gelöscht: 06 (1).");

		await state.init(7, false);
		await state.setMultiSelection([state.liste.getOrException(3)]);
		await flushPromises();
		expect(wrapper.text()).toContain("Mit den ausgewählten Jahrgängen wird auch 1 Stundentafel gelöscht: 07 (1).");
	});

});
