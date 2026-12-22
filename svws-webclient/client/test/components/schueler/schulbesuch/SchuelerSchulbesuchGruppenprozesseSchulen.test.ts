import { mount } from "@vue/test-utils";
import { describe, expect, test, vi } from "vitest";

import { SchuelerSchulbesuchSchule } from "@core/asd/data/schueler/SchuelerSchulbesuchSchule";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import type { TableAction } from "@ui/ui/controls/tablegrid/UiTableActions.vue";
import UiTableActions from "@ui/ui/controls/tablegrid/UiTableActions.vue";

import SchuelerSchulbesuchGruppenprozesseSchulen from "~/components/schueler/schulbesuch/SchuelerSchulbesuchGruppenprozesseSchulen.vue";
import { GruppenprozessListe } from "~/states/GruppenprozessListe";
import type { BisherigeSchulenListe } from "~/states/schueler/SchuelerSchulbesuchBereich";

vi.mock("@ui/states/kataloge/HerkunftschulenState", () => ({ useHerkunftschulenState: () => ({ herkunftschulen: { list: [] } }) }));

/** Die ID der bisher besuchten Schule */
const ID_SCHULE = 3;

/** Erzeugt die Liste für zwei Schüler, die beide die Schule besucht haben */
function createListe(): BisherigeSchulenListe {
	const eintrag = (id: number, idSchueler: number) => Object.assign(new SchuelerSchulbesuchSchule(), { id, idSchueler, idSchule: ID_SCHULE });
	const data = new Map<number, List<SchuelerSchulbesuchSchule>>([[1, ArrayList.of(eintrag(50, 1))], [2, ArrayList.of(eintrag(51, 2))]]);
	return new GruppenprozessListe({
		bezeichnung: "Bisher besuchte Schulen",
		data: () => data,
		commit: () => {},
		getIdDatensatz: eintrag => eintrag.idSchueler ?? undefined,
		getIdKatalog: eintrag => eintrag.idSchule,
		getText: id => `Schule ${id}`,
		defaultValues: { datumVon: null, datumBis: null, jahrgangVon: null, jahrgangBis: null, schluesselSchulgliederung: null },
		bezeichnungDatensatz: id => `Schüler ${id}`,
		remove: vi.fn(),
		create: vi.fn(),
	});
}

describe("SchuelerSchulbesuchGruppenprozesseSchulen", () => {

	test("eine vorhandene Schule kann bei allen entfernt werden, die Änderung wird angezeigt", async () => {
		const liste = createListe();
		const wrapper = mount(SchuelerSchulbesuchGruppenprozesseSchulen, { props: { liste }, global: { stubs: { UiSelect: true, SvwsUiTooltip: true } } });
		const getActions = () => wrapper.findComponent(UiTableActions).props("actions") as TableAction[];

		const entfernen = getActions().find(action => action.label === "Bei allen entfernen");
		expect(entfernen).toBeDefined();
		entfernen!.action();
		await wrapper.vm.$nextTick();

		expect(liste.getPendingType(ID_SCHULE)).toBe("remove");
		expect(wrapper.text()).toContain("Wird entfernt (2)");
		expect(getActions().map(action => action.label)).toEqual(["Änderung zurücknehmen"]);
	});

});
