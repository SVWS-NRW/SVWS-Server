import { flushPromises, mount } from "@vue/test-utils";
import { beforeEach, describe, expect, test, vi } from "vitest";
import { shallowRef } from "vue";

import { ErzieherStammdaten } from "@core/core/data/erzieher/ErzieherStammdaten";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";

import SchuelerErziehungsberechtigteWrapper from "~/components/schueler/erziehungsberechtigte/SchuelerErziehungsberechtigteWrapper.vue";

const context = vi.hoisted(() => ({ scrollToRow: vi.fn() }));

vi.mock("@ui/states/BenutzerState", () => ({ useBenutzerState: () => ({ benutzerHatKompetenz: () => true }) }));
vi.mock("@ui/states/AbschnittState", () => ({ useAbschnittState: () => ({ auswahl: { schuljahr: 2025 } }) }));

vi.mock("~/components/schueler/erziehungsberechtigte/SchuelerErziehungsberechtigteTable.vue", () => ({
	default: {
		name: "TableStub",
		props: { erzieher: { type: Object, default: undefined } },
		methods: { scrollToRow: context.scrollToRow },
		template: "<div />",
	},
}));
vi.mock("~/components/schueler/erziehungsberechtigte/SchuelerErziehungsberechtigteCreateForm.vue", () => ({
	default: {
		name: "CreateFormStub",
		props: { addErzieher: { type: Function, required: true }, patchErzieherAnPosition: { type: Function, required: true } },
		template: "<div />",
	},
}));
vi.mock("~/components/schueler/erziehungsberechtigte/modelproxy/SchuelerErziehungsberechtigtePatchForm.vue", () => ({ default: { template: "<div />" } }));
vi.mock("~/components/schueler/erziehungsberechtigte/SchuelerErziehungsberechtigtePatchPos2Modal.vue", () => ({
	default: { name: "PatchPos2ModalStub", props: { patchErzieherAnPosition: { type: Function, required: true } }, template: "<div />" },
}));

function createErzieher(id: number): ErzieherStammdaten {
	return Object.assign(new ErzieherStammdaten(), { id });
}

function mountComponent(ids: number[], idNeu: number, istNeuInListe: boolean = true) {
	const liste = shallowRef<List<ErzieherStammdaten>>(ArrayList.of(...ids.map(createErzieher)));
	const addErzieher = vi.fn(async () => {
		const neu = createErzieher(idNeu);
		if (istNeuInListe) {
			liste.value = ArrayList.of(...liste.value, neu);
		}
		return Promise.resolve(neu);
	});
	const patchErzieherAnPosition = vi.fn(async () => {
		if (istNeuInListe) {
			liste.value = ArrayList.of(...liste.value, createErzieher(idNeu));
		}
		return Promise.resolve(true);
	});
	const wrapper = mount(SchuelerErziehungsberechtigteWrapper, {
		props: {
			data: () => liste.value,
			addErzieher,
			patchErzieher: async () => Promise.resolve(true),
			patchErzieherAnPosition,
			deleteErzieher: async () => Promise.resolve(true),
		},
		global: { stubs: { SvwsUiContentCard: { template: "<div><slot /></div>" } } },
	});
	const add = async () => {
		const result = await wrapper.findComponent({ name: "CreateFormStub" }).props("addErzieher")({}, 1);
		await flushPromises();
		return result;
	};
	const addZweitePerson = async (dialog: string, id: number) => {
		const result = await wrapper.findComponent({ name: dialog }).props("patchErzieherAnPosition")({}, id, 2);
		await flushPromises();
		return result;
	};
	const getIdSelected = () => wrapper.findComponent({ name: "TableStub" }).props("erzieher")?.id;
	return { add, addErzieher, addZweitePerson, patchErzieherAnPosition, getIdSelected };
}

describe("SchuelerErziehungsberechtigteWrapper", () => {

	beforeEach(() => {
		context.scrollToRow.mockReset();
	});

	test("wählt zu Beginn den ersten Eintrag aus, ohne zu scrollen", () => {
		const { getIdSelected } = mountComponent([11, 21], 31);
		expect(getIdSelected()).toBe(11);
		expect(context.scrollToRow).not.toHaveBeenCalled();
	});

	test("wählt den neu angelegten Eintrag aus und scrollt zu ihm", async () => {
		const { add, addErzieher, getIdSelected } = mountComponent([11, 21], 31);
		const neu = await add();
		expect(neu.id).toBe(31);
		expect(addErzieher).toHaveBeenCalledWith({}, 1);
		expect(getIdSelected()).toBe(31);
		expect(context.scrollToRow).toHaveBeenCalledExactlyOnceWith(31);
	});

	test("behält die Auswahl, wenn der neue Eintrag nicht in der Liste ist", async () => {
		const { add, getIdSelected } = mountComponent([11, 21], 31, false);
		await add();
		expect(getIdSelected()).toBe(11);
	});

	test.each(["CreateFormStub", "PatchPos2ModalStub"])("wählt die neu angelegte 2. Person aus und scrollt zu ihr (%s)", async (dialog) => {
		const { addZweitePerson, patchErzieherAnPosition, getIdSelected } = mountComponent([11, 21], 22);
		const result = await addZweitePerson(dialog, 21);
		expect(result).toBe(true);
		expect(patchErzieherAnPosition).toHaveBeenCalledExactlyOnceWith({}, 21, 2);
		expect(getIdSelected()).toBe(22);
		expect(context.scrollToRow).toHaveBeenCalledExactlyOnceWith(22);
	});

	test("behält die Auswahl, wenn die 2. Person nicht in der Liste ist", async () => {
		const { addZweitePerson, getIdSelected } = mountComponent([11, 21], 22, false);
		await addZweitePerson("PatchPos2ModalStub", 21);
		expect(getIdSelected()).toBe(11);
	});

});
