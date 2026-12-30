import { flushPromises, mount } from "@vue/test-utils";
import { beforeEach, describe, expect, test, vi } from "vitest";
import { shallowRef } from "vue";

import { SchuelerTelefon } from "@core/core/data/schueler/SchuelerTelefon";
import { Telefonart } from "@core/core/data/schule/Telefonart";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";

import SchuelerTelefonnummern from "~/components/schueler/individualdaten/telefonnummern/SchuelerTelefonnummern.vue";

const context = vi.hoisted(() => ({
	telefon: { entries: undefined as unknown, add: vi.fn() },
	telefonarten: { byId: new Map<number, unknown>() },
}));

vi.mock("~/states/schueler/SchuelerAuswahlState", () => ({
	useSchuelerAuswahlState: () => ({ stammdaten: { telefon: context.telefon } }),
}));
vi.mock("@ui/states/kataloge/TelefonartenState", () => ({
	useTelefonartenState: () => ({ telefonarten: context.telefonarten }),
}));
vi.mock("~/components/schueler/individualdaten/telefonnummern/SchuelerTelefonnummernModal.vue", () => ({
	default: { name: "ModalStub", emits: ["save", "closeModal"], template: "<div />" },
}));

function createTelefon(id: number): SchuelerTelefon {
	return Object.assign(new SchuelerTelefon(), { id, idTelefonArt: 1, telefonnummer: `0211-${id}` });
}

function createListe(...ids: number[]): List<SchuelerTelefon> {
	return ArrayList.of(...ids.map(createTelefon));
}

describe("SchuelerTelefonnummern", () => {

	const liste = shallowRef<List<SchuelerTelefon>>(new ArrayList<SchuelerTelefon>());
	const scrolledRows: string[] = [];

	beforeEach(() => {
		liste.value = createListe(1, 2);
		scrolledRows.length = 0;
		Object.defineProperty(context.telefon, "entries", { configurable: true, get: () => liste.value });
		context.telefon.add.mockReset();
		context.telefonarten.byId.set(1, Object.assign(new Telefonart(), { id: 1, bezeichnung: "Eltern" }));
		HTMLElement.prototype.scrollIntoView = function(this: HTMLElement) {
			scrolledRows.push(this.closest("tr")?.textContent ?? "");
		};
	});

	function mountComponent() {
		return mount(SchuelerTelefonnummern, {
			props: { readonly: false, idSchueler: 42 },
			global: {
				stubs: {
					SvwsUiContentCard: { template: "<div><slot /></div>" },
					SvwsUiCheckbox: true,
					UiTableActions: { name: "UiTableActions", props: ["actions"], template: "<div />" },
				},
			},
		});
	}

	test("scrollt nach dem Anlegen zum neuen Eintrag und schließt den Dialog", async () => {
		context.telefon.add.mockImplementation(async () => {
			liste.value = createListe(1, 2, 3);
			return Promise.resolve(createTelefon(3));
		});
		const wrapper = mountComponent();
		wrapper.findComponent({ name: "SchuelerTelefonnummernTable" }).vm.$emit("addModal");
		await flushPromises();
		wrapper.findComponent({ name: "ModalStub" }).vm.$emit("save");
		await flushPromises();
		expect(context.telefon.add).toHaveBeenCalledExactlyOnceWith(expect.objectContaining({ idTelefonArt: 1 }), 42);
		expect(scrolledRows).toHaveLength(1);
		expect(scrolledRows[0]).toContain("0211-3");
		expect(wrapper.findComponent({ name: "ModalStub" }).exists()).toBe(false);
	});

	test("scrollt nicht, wenn zu einem Schüler mit mehr Telefonnummern gewechselt wird", async () => {
		const wrapper = mountComponent();
		liste.value = createListe(11, 12, 13, 14);
		await flushPromises();
		expect(wrapper.text()).toContain("0211-14");
		expect(scrolledRows).toHaveLength(0);
	});

});
