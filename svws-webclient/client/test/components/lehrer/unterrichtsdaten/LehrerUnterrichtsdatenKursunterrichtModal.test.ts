import { flushPromises, shallowMount } from "@vue/test-utils";
import { beforeEach, describe, expect, test, vi } from "vitest";

import { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { LehrerUnterrichtCreateResponse } from "@core/core/data/lehrer/LehrerUnterrichtCreateResponse";
import { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";

import LehrerUnterrichtsdatenKursunterrichtModal from "~/components/lehrer/unterrichtsdaten/LehrerUnterrichtsdatenKursunterrichtModal.vue";

const unterrichtsdaten = vi.hoisted(() => ({
	schuljahr: 2025,
	faecher: [],
	jahrgaenge: [],
	hatKompetenzKursCreate: true,
	istOberstufe: () => false,
	getKuerzelFach: () => "KR",
	getKuerzelLehrer: () => "",
	getKursartenKurs: () => new Map(),
	getHinweisStatus: () => null,
	getSchuelerFuerJahrgaenge: (schueler: { idJahrgang: number }[], ids: number[]) => schueler.filter(s => ids.includes(s.idJahrgang)),
	sortSchuelerIds: (ids: Iterable<number>) => [...ids],
	loadKurse: vi.fn(),
	loadKlassen: vi.fn(),
	loadSchueler: vi.fn(),
	createUnterricht: vi.fn(),
	checkUnterricht: vi.fn(),
}));

vi.mock("~/states/lehrer/LehrerAuswahlState", () => ({ useLehrerAuswahlState: () => ({ unterrichtsdaten }) }));
vi.mock("@ui/states/kataloge/FaecherState", () => ({ useFaecherState: () => ({ faecher: { byId: new Map() } }) }));
vi.mock("@ui/states/kataloge/JahrgaengeState", () => ({ useJahrgaengeState: () => ({ jahrgaenge: { byId: new Map() } }) }));

/**
 * Prüft das Modal zum Anlegen von Kursunterricht einer Lehrkraft.
 */
describe("LehrerUnterrichtsdatenKursunterrichtModal", () => {

	function createKurs(id: number, idJahrgang: number): KursDaten {
		const kurs = Object.assign(new KursDaten(), { id, idFach: 100 });
		kurs.idJahrgaenge.add(idJahrgang);
		return kurs;
	}

	const [kurs1, kurs2, kursOhneSchueler] = [createKurs(30, 1), createKurs(31, 1), createKurs(32, 2)];
	let pruefungen: ((ergebnis: LehrerUnterrichtCreateResponse) => void)[];

	beforeEach(() => {
		vi.clearAllMocks();
		pruefungen = [];
		unterrichtsdaten.loadKurse.mockResolvedValue([kurs1, kurs2, kursOhneSchueler]);
		unterrichtsdaten.loadKlassen.mockResolvedValue([]);
		unterrichtsdaten.loadSchueler.mockResolvedValue([1, 2].map(id => Object.assign(new SchuelerListeEintrag(), { id, nachname: `N${id}`, vorname: `V${id}`, idJahrgang: 1 })));
		unterrichtsdaten.checkUnterricht.mockImplementation(() => new Promise(resolve => pruefungen.push(resolve)));
	});

	async function mountModal() {
		const slot = { template: "<div><slot /></div>" };
		const wrapper = shallowMount(LehrerUnterrichtsdatenKursunterrichtModal, {
			props: { show: true },
			global: { stubs: {
				SvwsUiModal: { template: "<div><slot name='modalContent' /><slot name='modalActions' /></div>" }, SvwsUiInputWrapper: slot,
				SvwsUiCheckbox: slot,
			} },
		});
		await flushPromises();
		const selectKurs = async (kurs: KursDaten) => {
			wrapper.findAllComponents({ name: "UiSelect" }).find(s => s.props("label") === "Kurs")!.vm.$emit("update:modelValue", kurs);
			await flushPromises();
		};
		return { wrapper, selectKurs };
	}

	async function resolve(nummer: number, idFachBelegt: number, idOhneLernabschnitt: number) {
		const ergebnis = new LehrerUnterrichtCreateResponse();
		ergebnis.idsSchuelerFachBelegt.add(idFachBelegt);
		ergebnis.idsSchuelerOhneLernabschnitt.add(idOhneLernabschnitt);
		pruefungen[nummer](ergebnis);
		await flushPromises();
	}

	test("Antwortet eine frühere Prüfung verspätet, so bleibt das Ergebnis der letzten Prüfung bestehen", async () => {
		const { wrapper, selectKurs } = await mountModal();
		await selectKurs(kurs1);
		await selectKurs(kurs2);
		expect(pruefungen).toHaveLength(2);
		await resolve(1, 2, 98);
		await resolve(0, 1, 99);
		expect(wrapper.text()).toContain("N2, V2 – Fach bereits belegt");
		expect(wrapper.text()).not.toContain("N1, V1 – Fach bereits belegt");
	});

	test("Das Ergebnis einer Prüfung wird nicht mehr übernommen, wenn danach ein Kurs ohne mögliche Schüler gewählt wurde", async () => {
		const { wrapper, selectKurs } = await mountModal();
		await selectKurs(kurs1);
		await selectKurs(kursOhneSchueler);
		expect(pruefungen).toHaveLength(1);
		await resolve(0, 1, 99);
		expect(wrapper.text()).not.toContain("#99");
	});

});
