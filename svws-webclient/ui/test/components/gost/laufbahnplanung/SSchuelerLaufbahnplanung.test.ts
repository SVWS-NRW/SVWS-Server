import { shallowMount } from "@vue/test-utils";
import { describe, expect, test, vi } from "vitest";

import { GostSchuelerWiederholung } from "@core/core/data/gost/GostSchuelerWiederholung";
import SLaufbahnplanungWiederholung from "@ui/components/gost/laufbahnplanung/SLaufbahnplanungWiederholung.vue";
import SSchuelerLaufbahnplanung from "@ui/components/gost/laufbahnplanung/SSchuelerLaufbahnplanung.vue";

const state = vi.hoisted(() => ({
	schuelerOrNull: { id: 1, abiturjahrgang: 2028 } as unknown,
	valid: true,
	hatZulassungSimulation: false,
	hatZwischenspeicher: false,
	lernabschnittImWiederholungsjahrgang: false,
	gostBelegpruefungErgebnis: null,
	abiturdatenManager: { getAbiturjahr: () => 2028 },
	wiederholung: null as unknown,
}));

vi.mock("@ui/states/GostLaufbahnplanungState", () => ({ useGostLaufbahnplanungState: () => state }));
vi.mock("@ui/states/ServerState", async () => {
	const { ServerMode } = await import("@core/core/types/ServerMode");
	return { useServerState: () => ({ mode: ServerMode.STABLE, hasDev: false }) };
});
vi.mock("@ui/states/BenutzerState", () => ({
	useBenutzerState: () => ({ benutzerHatKompetenz: () => true, kompetenzenAbiturjahrgaenge: new Set<number>() }),
}));
vi.mock("@ui/states/AbschnittState", () => ({ useAbschnittState: () => ({ auswahl: { id: 1 } }) }));
vi.mock("@ui/states/ReportingState", () => ({ useReportingState: () => ({}) }));
vi.mock("@ui/states/ConfigState", () => ({
	useConfigState: () => ({ config: { getValue: () => "", setValue: vi.fn() } }),
}));

describe("SSchuelerLaufbahnplanung: Wiederholung im Stable Mode", () => {

	test("Die Bedienung der Wiederholung wird auch im Stable Mode angeboten", () => {
		state.wiederholung = new GostSchuelerWiederholung();

		const wrapper = shallowMount(SSchuelerLaufbahnplanung, { global: { stubs: { teleport: true }, renderStubDefaultSlot: true } });

		expect(wrapper.findComponent(SLaufbahnplanungWiederholung).exists()).toBe(true);
	});

});
