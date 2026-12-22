import { shallowMount } from "@vue/test-utils";
import { describe, expect, test, vi } from "vitest";

import { GostBelegpruefungsArt } from "@core/core/abschluss/gost/GostBelegpruefungsArt";
import { GostJahrgangsdaten } from "@core/core/data/gost/GostJahrgangsdaten";
import { ArrayList } from "@core/java/util/ArrayList";

import SGostLaufbahnfehler from "~/components/gost/laufbahnfehler/SGostLaufbahnfehler.vue";

vi.mock("@ui/states/ServerState", () => ({ useServerState: () => ({ hasDev: false }) }));
vi.mock("@ui/states/BenutzerState", () => ({
	useBenutzerState: () => ({ benutzerHatKompetenz: () => true, kompetenzenAbiturjahrgaenge: new Set<number>() }),
}));
vi.mock("@ui/states/ReportingState", () => ({ useReportingState: () => ({ istEmailVersandErlaubt: () => true }) }));
vi.mock("@ui/states/ApiStatusState", () => ({ useApiStatusState: () => ({ pending: false }) }));
vi.mock("@ui/states/AbschnittState", () => ({ useAbschnittState: () => ({ auswahl: { id: 1 } }) }));

/** Erstellt die Props der Ansicht mit einem Abiturjahrgang ohne Schüler */
function getProps(): Record<string, unknown> {
	const jahrgangsdaten = new GostJahrgangsdaten();
	jahrgangsdaten.abiturjahr = 2028;
	return {
		listBelegpruefungsErgebnisse: () => new ArrayList(),
		mapWiederholungen: () => new Map(),
		gostBelegpruefungsArt: () => GostBelegpruefungsArt.GESAMT,
		jahrgangsdaten: () => jahrgangsdaten,
		filterFehler: () => false,
		filterExterne: () => false,
		filterNurMitFachwahlen: () => false,
		filterNeuaufnahmen: () => false,
	};
}

describe("SGostLaufbahnfehler: Versand der Laufbahnplanungen per E-Mail", () => {

	test("Der Versand per E-Mail wird auch im Stable Mode angeboten", () => {
		const wrapper = shallowMount(SGostLaufbahnfehler, { props: getProps() as never, global: { stubs: { teleport: true }, renderStubDefaultSlot: true } });

		expect(wrapper.find('[title="Laufbahnplanungs-Dateien per E-Mail an die Schüler versenden"]').exists()).toBe(true);
	});

});
