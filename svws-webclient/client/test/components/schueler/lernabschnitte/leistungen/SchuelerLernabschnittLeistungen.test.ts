import { shallowMount } from "@vue/test-utils";
import { beforeAll, describe, expect, test, vi } from "vitest";

import { SchuelerLernabschnittsdaten } from "@core/asd/data/schueler/SchuelerLernabschnittsdaten";
import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import { ArrayList } from "@core/java/util/ArrayList";

import SchuelerLernabschnittLeistungen from "~/components/schueler/lernabschnitte/leistungen/SchuelerLernabschnittLeistungen.vue";

const context = vi.hoisted(() => ({ hatKompetenzKlasse: vi.fn() }));

vi.mock("@ui/states/BenutzerState", () => ({ useBenutzerState: () => ({ benutzerHatKompetenz: () => true, kompetenzenKlasse: new Set<number>() }) }));
vi.mock("@ui/states/SchuleState", () => ({
	useSchuleState: () => ({
		schulform: Schulform.GY,
		abschnitt: { id: 1, schuljahr: 2025, abschnitt: 1 },
		get validatorKontext() {
			const abschnitt = Object.assign(new Schuljahresabschnitt(), { id: 1, schuljahr: 2025, abschnitt: 1 });
			return new ValidatorKontext(123456, Schulform.GY, ArrayList.of(abschnitt), 1, false);
		},
	}),
}));
vi.mock("@ui/states/AbschnittState", () => ({ useAbschnittState: () => ({ getOrNull: () => null }) }));
vi.mock("@ui/states/kataloge/FaecherState", () => ({ useFaecherState: () => ({ faecher: { list: new ArrayList(), byId: new Map() } }) }));
vi.mock("~/states/schueler/SchuelerAuswahlState", () => ({
	useSchuelerAuswahlState: () => ({
		selected: { idKlasse: 7 },
		lernabschnitte: {
			stundentafeln: { isAvailable: true, getStundentafeln: () => [new Stundentafel()], hatKompetenzKlasse: context.hatKompetenzKlasse },
			eintrag: { schuljahr: 2025, abschnitt: 1 },
			lernabschnitt: Object.assign(new SchuelerLernabschnittsdaten(), { id: 1, klassenID: 7, jahrgangID: 5 }),
			schuljahr: 2025,
			schuljahresabschnitt: { schuljahr: 2025, abschnitt: 1 },
			leistungenSortiertNachFach: new ArrayList(),
			statistikJahrgang: null,
			lernbereichsnote1Bezeichnung: null,
			lernbereichsnote2Bezeichnung: null,
			lehrer: new ArrayList(),
			lehrerAktiv: new ArrayList(),
			klassen: new ArrayList(),
			jahrgaenge: new ArrayList(),
			foerderschwerpunkte: new ArrayList(),
		},
	}),
}));

function mountComponent() {
	return shallowMount(SchuelerLernabschnittLeistungen, { global: { stubs: { teleport: true, SvwsUiSubNav: { template: "<div><slot /></div>" },
		StundentafelZuweisenModal: { template: "<div><slot :open-modal='() => {}' /></div>" } } } });
}

function findZuweisen(wrapper: ReturnType<typeof mountComponent>) {
	return wrapper.findAllComponents({ name: "SvwsUiButton" }).find(b => b.attributes("title")?.startsWith("Übernimmt die Fächer") === true)!;
}

/**
 * Prüft das Zuweisen einer Stundentafel in den Leistungsdaten eines Lernabschnitts.
 */
describe("SchuelerLernabschnittLeistungen: Stundentafel zuweisen", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	test("Ohne Kompetenz für die Klasse des Lernabschnitts ist der Knopf deaktiviert", () => {
		context.hatKompetenzKlasse.mockReturnValue(false);
		const wrapper = mountComponent();

		expect(context.hatKompetenzKlasse).toHaveBeenCalledWith(7);
		expect(findZuweisen(wrapper).props("disabled")).toBe(true);
	});

	test("Mit Kompetenz für die Klasse und passender Stundentafel ist der Knopf aktiv", () => {
		context.hatKompetenzKlasse.mockReturnValue(true);
		const wrapper = mountComponent();

		expect(findZuweisen(wrapper).props("disabled")).toBe(false);
	});

});
