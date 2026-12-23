import { flushPromises, shallowMount } from "@vue/test-utils";
import { beforeAll, describe, expect, test, vi } from "vitest";

import { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import { StundentafelTransferResponse } from "@core/core/data/jahrgang/StundentafelTransferResponse";

import type { KlassenAuswahlStateImpl } from "~/states/klassen/KlassenAuswahlStateImpl";

const context = vi.hoisted(() => ({
	state: null as unknown,
	server: { transferStundentafel: vi.fn() },
}));

vi.mock("~/router/Api", () => ({ api: { server: context.server, schema: "test" } }));
vi.mock("~/router/RouteManager", () => ({ RouteManager: { doRoute: vi.fn() } }));
vi.mock("~/states/klassen/KlassenAuswahlState", () => ({ useKlassenAuswahlState: () => context.state }));
vi.mock("@ui/states/SchuleState", () => ({ useSchuleState: () => ({ schulform: Schulform.GY, schuljahr: 2026 }) }));
vi.mock("@ui/states/AbschnittState", () => ({ useAbschnittState: () => ({ auswahl: { id: 17, schuljahr: 2026, abschnitt: 1 } }) }));
// Der ModelProxy der Klassendaten ist für das Zuweisen der Stundentafel nicht relevant
vi.mock("~/components/klassen/modelproxy/KlassenDatenModelProxy", () => ({
	KlassenDatenModelProxy: class {
		public proxy = {};
		public jahrgang = { value: null };
		public pruefungsordnungen = [];
		public getFehler = () => [];
		public patch = vi.fn();
		public getPruefungsordnungText = () => "";
	},
}));
vi.mock("@ui/states/BenutzerState", () => ({ useBenutzerState: () => ({ benutzerHatKompetenz: () => true }) }));

/**
 * Prüft die Einzelansicht der Klassendaten.
 */
describe("KlassenDaten", () => {

	let state: KlassenAuswahlStateImpl;

	beforeAll(async () => {
		new JsonCoreTypeReaderStatic().readAll();
		// Der Router hat einen Importzyklus (RouteNode und RouteError), daher muss RouteError vor dem State geladen werden
		await import("~/router/error/RouteError");
		state = (await import("~/states/klassen/KlassenAuswahlStateImpl")).klassenAuswahlStateImpl;
		context.state = state;
	}, 120_000);

	test("Stundentafel zuweisen: Die an das Modal übergebene Funktion überträgt die Stundentafel für die Klasse", async () => {
		const response = new StundentafelTransferResponse();
		context.server.transferStundentafel.mockResolvedValue(response);
		vi.spyOn(state.stammdaten, "datenOrException").mockReturnValue(Object.assign(new KlassenDaten(), { id: 7, kuerzel: "5a", idSchuljahresabschnitt: 17 }));
		vi.spyOn(state.stundentafeln, "isAvailable", "get").mockReturnValue(true);
		vi.spyOn(state.stundentafeln, "getStundentafeln").mockReturnValue([]);
		const KlassenDatenView = (await import("~/components/klassen/daten/KlassenDaten.vue")).default;

		const wrapper = shallowMount(KlassenDatenView, { global: { stubs: { teleport: true, SvwsUiSubNav: { template: "<div><slot /></div>" } } } });
		const assign = wrapper.findComponent({ name: "StundentafelZuweisenModal" }).props("assign") as (id: number) => Promise<StundentafelTransferResponse>;
		await flushPromises();

		expect(await assign(1)).toBe(response);
		expect(context.server.transferStundentafel).toHaveBeenCalledWith(expect.objectContaining({ idStundentafel: 1 }), "test", 17);
	});

	test("Stundentafel zuweisen: Ohne Kompetenz für die Klasse ist der Knopf deaktiviert", async () => {
		vi.spyOn(state.stammdaten, "datenOrException").mockReturnValue(Object.assign(new KlassenDaten(), { id: 7, kuerzel: "5a", idSchuljahresabschnitt: 17 }));
		vi.spyOn(state.stundentafeln, "isAvailable", "get").mockReturnValue(true);
		vi.spyOn(state.stundentafeln, "getStundentafeln").mockReturnValue([new Stundentafel()]);
		const hatKompetenz = vi.spyOn(state.stundentafeln, "hatKompetenzKlasse").mockReturnValue(false);
		const KlassenDatenView = (await import("~/components/klassen/daten/KlassenDaten.vue")).default;

		const wrapper = shallowMount(KlassenDatenView, { global: { stubs: { teleport: true, SvwsUiSubNav: { template: "<div><slot /></div>" },
			StundentafelZuweisenModal: { template: "<div><slot :open-modal='() => {}' /></div>" } } } });
		const button = () => wrapper.findAllComponents({ name: "SvwsUiButton" }).find(b => b.attributes("title")?.startsWith("Übernimmt die Fächer") === true)!;

		expect(hatKompetenz).toHaveBeenCalledWith(7);
		expect(button().props("disabled")).toBe(true);
	});

	test("Stundentafel zuweisen: Ohne eindeutige Schulgliederung (-1) werden die Stundentafeln ohne Schulgliederung gesucht", async () => {
		vi.spyOn(state.stammdaten, "datenOrException").mockReturnValue(Object.assign(new KlassenDaten(), {
			id: 7, kuerzel: "5a", idSchuljahresabschnitt: 17, idJahrgang: 5, idSchulgliederung: -1, idFachklasse: 71 }));
		vi.spyOn(state.stundentafeln, "isAvailable", "get").mockReturnValue(true);
		const getStundentafeln = vi.spyOn(state.stundentafeln, "getStundentafeln").mockReturnValue([]);
		const KlassenDatenView = (await import("~/components/klassen/daten/KlassenDaten.vue")).default;

		shallowMount(KlassenDatenView, { global: { stubs: { teleport: true, SvwsUiSubNav: { template: "<div><slot /></div>" },
			StundentafelZuweisenModal: { template: "<div><slot :open-modal='() => {}' /></div>" } } } });

		expect(getStundentafeln).toHaveBeenCalledWith(5, null, 71);
	});

});
