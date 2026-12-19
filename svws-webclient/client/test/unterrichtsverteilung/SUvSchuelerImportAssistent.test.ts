import { flushPromises, mount } from "@vue/test-utils";
import { afterEach, expect, test, vi } from "vitest";

import { SchuelerStatusKatalogEintrag } from "@core/asd/data/schueler/SchuelerStatusKatalogEintrag";
import { SchuelerStatus } from "@core/asd/types/schueler/SchuelerStatus";
import { UvSchuelerPlanvergleich } from "@core/core/utils/uv/schueler/UvSchuelerPlanvergleich";
import { AppContext } from "@ui/AppContext";
import { AbschnittStateKey } from "@ui/states/AbschnittState";
import { SchuleStateKey } from "@ui/states/SchuleState";
import { UvStateKey } from "@ui/states/UvState";

import SUvSchuelerImportAssistent from "~/components/unterrichtsverteilung/schueler/SUvSchuelerImportAssistent.vue";

afterEach(() => {
	vi.restoreAllMocks();
});

test("Statusfilter, ungefilterte Tab-Anzahl und Bestätigung bei ausgeblendeter Auswahl", async () => {
	const quelle = { id: 1, schuljahr: 2026, abschnitt: 2, idFolgeAbschnitt: 2 };
	const ziel = { id: 2, schuljahr: 2027, abschnitt: 1, idVorigerAbschnitt: 1 };
	const zweiterAbschnitt = { id: 3, schuljahr: 2027, abschnitt: 2, idVorigerAbschnitt: 2 };
	const jahrgang = { id: 5, kuerzel: "05" };
	for (const [id, status] of SchuelerStatus.values().entries()) {
		vi.spyOn(status, "daten").mockReturnValue(Object.assign(new SchuelerStatusKatalogEintrag(), { id, text: status.name() }));
	}
	const planvergleiche = [SchuelerStatus.AKTIV, SchuelerStatus.WARTELISTE].map((status, index) => Object.assign(new UvSchuelerPlanvergleich(), {
		idSchueler: index + 1, inQuelle: true, vorname: "Test", nachname: status.name(), status: status.daten(2026)?.id,
		abschluss: false, klaerungsfall: index === 1, idQuelljahrgang: 5, idZieljahrgang: 5,
		idZielklasse: null, zielklasse: null, neueKlasse: false,
	}));
	const getSchuelerImportVorschau = vi.fn().mockResolvedValue({ idZielplan: 4, idZielabschnitt: 2, planvergleiche });
	const synchronisiereSchueler = vi.fn();
	const schliessen = vi.fn();
	const wrapper = mount(SUvSchuelerImportAssistent, {
		props: { schliessen },
		global: {
			plugins: [app => {
				AppContext.init(app);
			}],
			provide: {
				[SchuleStateKey]: { abschnitt: quelle },
				[AbschnittStateKey]: { alle: [quelle, ziel, zweiterAbschnitt], getBySchuljahrUndHalbjahr: () => ziel },
				[UvStateKey]: {
					planungsabschnitt: { id: 4, schuljahr: 2027, gueltigVon: "2027-08-01", beschreibung: "Testplan" },
					planung: { getSchuelerImportVorschau, synchronisiereSchueler },
					uvManager: { planungsabschnittGetByIdOrException: () => ({ id: 4 }), jahrgangsdatenGetMenge: () => [jahrgang], klasseGetMengeByPlanungsabschnitt: () => [],
						planungsabschnittSchuelerGetMengeByPlanungsabschnitt: () => [] },
				},
			},
			stubs: {
				SvwsUiNotification: true, UiSelect: { name: "Einzelauswahl", template: "<div />" }, SvwsUiTextInput: true, SvwsUiCheckbox: true,
				SvwsUiMultiSelect: { name: "StatusFilter", template: "<div />" },
				SvwsUiButton: { template: "<button><slot /></button>" },
				SvwsUiTabBar: { props: ["tabManager"], template: '<div><b v-for="tab in tabManager().tabs">{{ tab.text }}<slot name="badge" :tab="tab" /></b><slot /></div>' },
				SvwsUiModal: { props: ["show"], template: '<div v-if="show" role="dialog"><slot name="modalContent" /><slot name="modalActions" /></div>' },
			},
		},
	});
	const auswahl = wrapper.getComponent({ name: "Einzelauswahl" });
	auswahl.vm.$emit("update:modelValue", zweiterAbschnitt);
	await flushPromises();
	expect(wrapper.get("header").text()).toContain("2027/2028 - 2. Abschnitt");
	expect(wrapper.text()).not.toContain("Versetzungsvermerke berücksichtigen");
	auswahl.vm.$emit("update:modelValue", quelle);
	await flushPromises();
	expect(wrapper.get("header").text()).toContain("2027/2028 - 1. Abschnitt");
	await wrapper.get("footer button:last-child").trigger("click");
	await flushPromises();
	expect(getSchuelerImportVorschau).toHaveBeenCalledWith(quelle, expect.objectContaining({ folgejahrgang: true, idZielabschnitt: 2 }));
	expect(wrapper.findAll("table.ui-table-grid thead tr")).toHaveLength(2);
	expect(wrapper.get("tbody").text()).toContain("AKTIV");
	expect(wrapper.get("tbody").text()).not.toContain("WARTELISTE");
	const filter = wrapper.getComponent({ name: "StatusFilter" });
	filter.vm.$emit("update:modelValue", []);
	await flushPromises();
	expect(wrapper.findAll("tbody tr")).toHaveLength(2);
	filter.vm.$emit("update:modelValue", [SchuelerStatus.WARTELISTE]);
	await flushPromises();
	expect(wrapper.get("b").text()).toContain("(2)");
	expect(wrapper.get("tbody").text()).not.toContain("AKTIV");
	await wrapper.get("footer button:last-child").trigger("click");
	expect(wrapper.get('[role="dialog"]').text()).toContain("1 Schüler wird hinzugefügt");
	await wrapper.get('[role="dialog"] button').trigger("click");
	expect(synchronisiereSchueler).not.toHaveBeenCalled();
	await wrapper.get("footer button:last-child").trigger("click");
	await wrapper.get('[role="dialog"] button:last-child').trigger("click");
	await flushPromises();
	expect(synchronisiereSchueler).toHaveBeenCalledTimes(1);
	expect(schliessen).toHaveBeenCalledOnce();
	wrapper.unmount();
});
