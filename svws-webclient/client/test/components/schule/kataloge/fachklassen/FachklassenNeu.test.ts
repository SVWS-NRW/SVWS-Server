import { mount } from "@vue/test-utils";
import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import type { SchulgliederungKatalogEintrag } from "@core/asd/data/schule/SchulgliederungKatalogEintrag";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import UiSelect from "@ui/ui/controls/select/UiSelect.vue";
import { FachklassenListeManager } from "@ui/ui/manager/kataloge/FachklassenListeManager";

import FachklassenNeu from "~/components/schule/kataloge/fachklassen/FachklassenNeu.vue";

const SCHULJAHR = 2025;

const context = vi.hoisted(() => ({ schulform: null as unknown }));

vi.mock("~/router/Api", () => ({ api: { server: {}, schema: "test" } }));
vi.mock("@ui/states/SchuleState", () => ({ useSchuleState: () => ({ schulform: context.schulform, abschnitt: { schuljahr: SCHULJAHR } }) }));
vi.mock("@ui/states/BenutzerState", () => ({ useBenutzerState: () => ({ benutzerHatKompetenz: () => true }) }));
vi.mock("~/composables/useNavigationGuard", async () => {
	const { ref } = await import("vue");
	return {
		useNavigationGuard: () => ({ isDirty: ref(false), query: { isOpen: false }, withoutGuard: async (fn: () => Promise<void>) => await fn() }),
	};
});

describe("FachklassenNeu: Auswahl der Schulgliederung", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(() => {
		context.schulform = null;
	});

	/** Gibt die Kürzel der Schulgliederungen zurück, die beim Anlegen einer Fachklasse zur Auswahl stehen */
	function getKuerzelSchulgliederungen(schulform: Schulform): string[] {
		context.schulform = schulform;
		const manager = new FachklassenListeManager(1, 1, new ArrayList(), schulform, new ArrayList());
		const wrapper = mount(FachklassenNeu, { props: { manager: () => manager, add: vi.fn(), gotoDefaultView: vi.fn() } });
		type SelectProps = { label: string, manager: { filteredOptions: List<SchulgliederungKatalogEintrag> } };
		const select = wrapper.findAllComponents(UiSelect).find(s => (s.props() as SelectProps).label === "Schulgliederung")!;
		return [...(select.props() as SelectProps).manager.filteredOptions].map(g => g.kuerzel);
	}

	test("Bei der Schulform HI werden die Gliederungen mit BK-Index angeboten", () => {
		const kuerzel = getKuerzelSchulgliederungen(Schulform.HI);
		expect(kuerzel).toEqual(expect.arrayContaining(["H01", "H02"]));
		expect(kuerzel).not.toContain("K02");
	});

	test("Bei der Schulform BK werden nur die Gliederungen des Berufskollegs angeboten", () => {
		const kuerzel = getKuerzelSchulgliederungen(Schulform.BK);
		expect(kuerzel).toContain("A01");
		expect(kuerzel).not.toContain("***");
	});

});
