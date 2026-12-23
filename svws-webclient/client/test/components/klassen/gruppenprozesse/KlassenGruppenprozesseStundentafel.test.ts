import { flushPromises, mount } from "@vue/test-utils";
import { beforeEach, describe, expect, test, vi } from "vitest";

import { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import { KlassenListeEintrag } from "@core/asd/data/klassen/KlassenListeEintrag";
import { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import { ArrayList } from "@core/java/util/ArrayList";
import SvwsUiButton from "@ui/ui/controls/SvwsUiButton.vue";

import KlassenGruppenprozesse from "~/components/klassen/gruppenprozesse/KlassenGruppenprozesse.vue";

const context = vi.hoisted(() => ({
	klassen: [] as unknown[],
	klassenDaten: new Map<number, unknown>(),
	stundentafeln: new Map<string, unknown[]>(),
	kompetenzKlassen: null as Set<number> | null,
	assignStundentafeln: vi.fn(),
}));

vi.mock("@ui/states/BenutzerState", () => ({ useBenutzerState: () => ({ benutzerHatKompetenz: () => false }) }));
vi.mock("~/states/klassen/KlassenAuswahlState", () => ({
	useKlassenAuswahlState: () => ({
		liste: { auswahlSorted: () => context.klassen, auswahlSize: () => context.klassen.length },
		schuljahresabschnitt: { id: 17 },
		getKlassenIDsMitSchuelern: () => new ArrayList(),
		gruppenprozesse: { bereich: () => ({ mapDaten: context.klassenDaten }) },
		stundentafeln: {
			isAvailable: true,
			hatKompetenzKlasse: (idKlasse: number) => (context.kompetenzKlassen === null) || context.kompetenzKlassen.has(idKlasse),
			getStundentafeln: (idJahrgang: number | null, idSchulgliederung: number | null, idFachklasse: number | null) =>
				context.stundentafeln.get(`${idJahrgang}/${idSchulgliederung}/${idFachklasse}`) ?? [],
		},
		assignStundentafeln: context.assignStundentafeln,
	}),
}));
vi.mock("~/states/klassen/KlassenDatenBereich", () => ({ KlassenDatenBereich: { SCHLUESSEL: "klassendaten" } }));

function createKlasse(id: number, kuerzel: string, idJahrgang: number | null): KlassenListeEintrag {
	return Object.assign(new KlassenListeEintrag(), { id, kuerzel, idJahrgang });
}

function createKlassenDaten(id: number, idSchulgliederung: number, idFachklasse: number | null): KlassenDaten {
	return Object.assign(new KlassenDaten(), { id, idSchulgliederung, idFachklasse });
}

function createStundentafel(id: number, bezeichnung: string): Stundentafel {
	return Object.assign(new Stundentafel(), { id, bezeichnung });
}

function mountComponent() {
	return mount(KlassenGruppenprozesse, {
		global: {
			stubs: {
				UiCard: { template: "<div class='card'><slot /><slot name='buttonFooterLeft' /></div>" },
				UiSelect: { props: ["modelValue", "title"], template: "<span class='select'>{{ title }}: {{ modelValue?.bezeichnung ?? '—' }}</span>" },
				LogBox: { template: "<div />" },
			},
		},
	});
}

/**
 * Prüft den Gruppenprozess „Stundentafel zuweisen“ der Klassen: Vorbelegung je Klasse und Zuweisung über einen Knopf für alle.
 */
describe("KlassenGruppenprozesse: Stundentafel zuweisen", () => {

	beforeEach(() => {
		vi.clearAllMocks();
		context.assignStundentafeln.mockResolvedValue([true, new ArrayList<string>()]);
		context.stundentafeln = new Map([["5/31/71", [createStundentafel(1, "Tafel A"), createStundentafel(2, "Tafel B")]]]);
		context.klassen = [createKlasse(7, "5a", 5), createKlasse(8, "6a", 6)];
		context.klassenDaten = new Map([[7, createKlassenDaten(7, 31, 71)], [8, createKlassenDaten(8, -1, null)]]);
		context.kompetenzKlassen = null;
	});

	test("Belegt je Klasse die erste zu Jahrgang, Schulgliederung und Fachklasse der Klasse passende Stundentafel vor", () => {
		const wrapper = mountComponent();

		expect(wrapper.text()).toContain("Stundentafel der Klasse 5a: Tafel A");
		expect(wrapper.text()).toContain("Keine passende Stundentafel vorhanden");
	});

	test("Zuweisen übergibt nur die Klassen mit einer Stundentafel im Schuljahresabschnitt der Auswahl", async () => {
		const wrapper = mountComponent();
		const button = wrapper.findAllComponents(SvwsUiButton).find(b => b.text().trim() === "Zuweisen");
		expect(button).toBeDefined();

		await button!.trigger("click");
		await flushPromises();

		expect(context.assignStundentafeln).toHaveBeenCalledWith([{ idKlasse: 7, kuerzel: "5a", idStundentafel: 1, bezeichnung: "Tafel A" }], 17);
	});

	test("Klassen ohne Kompetenz erhalten keine Auswahl und werden nicht zugewiesen, damit die übrigen Klassen nicht scheitern", async () => {
		context.stundentafeln.set("6/null/null", [createStundentafel(1, "Tafel A")]);
		context.kompetenzKlassen = new Set([8]);
		const wrapper = mountComponent();

		expect(wrapper.text()).not.toContain("Stundentafel der Klasse 5a");
		expect(wrapper.text()).toContain("Keine Berechtigung");
		await wrapper.findAllComponents(SvwsUiButton).find(b => b.text().trim() === "Zuweisen")!.trigger("click");
		await flushPromises();

		expect(context.assignStundentafeln).toHaveBeenCalledWith([{ idKlasse: 8, kuerzel: "6a", idStundentafel: 1, bezeichnung: "Tafel A" }], 17);
	});

	test("Ohne eindeutige Schulgliederung (-1) werden die Stundentafeln ohne Schulgliederung angeboten", () => {
		context.stundentafeln.set("6/null/null", [createStundentafel(3, "Tafel C")]);
		context.stundentafeln.set("6/-1/null", [createStundentafel(4, "Tafel D")]);
		const wrapper = mountComponent();

		expect(wrapper.text()).toContain("Stundentafel der Klasse 6a: Tafel C");
	});

});
