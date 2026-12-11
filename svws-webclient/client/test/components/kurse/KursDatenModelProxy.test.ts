import { beforeEach, describe, expect, test, vi } from "vitest";

import { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { SchulEintrag } from "@core/core/data/kataloge/SchulEintrag";
import { ArrayList } from "@core/java/util/ArrayList";

import { KursDatenModelProxy } from "~/components/kurse/modelproxy/KursDatenModelProxy";

/** Die Kurse der Auswahlliste */
const kurse: KursDaten[] = [];

vi.mock("~/states/kurse/KurseAuswahlState", () => ({
	useKurseAuswahlState: () => ({ liste: { list: () => kurse }, schulen: { get: (schulnummer: number) => ({ schulnummerIntern: `${schulnummer}` }) } }),
}));

describe("KursDatenModelProxy", () => {

	const patch = vi.fn();
	let model: KursDatenModelProxy;

	beforeEach(() => {
		vi.resetAllMocks();
		kurse.length = 0;
		const kurs = Object.assign(new KursDaten(), { id: 1, kuerzel: "D-GK1", kursartAllg: "GK", idFach: 10, idLehrer: 5, wochenstunden: 3, wochenstundenLehrer: 3 });
		model = new KursDatenModelProxy(() => kurs, patch);
	});

	test("eine abgelehnte Änderung an Fach, Kursart oder Schulnummer wird zurückgenommen, andere ausstehende Änderungen bleiben", async () => {
		patch.mockResolvedValue(false);
		model.proxy.bezeichnungZeugnis = "Deutsch";
		model.proxy.idFach = 11;
		await vi.waitFor(() => expect(model.proxy.idFach).toBe(10));
		model.kursartAllg.value = "LK";
		await vi.waitFor(() => expect(model.kursartAllg.value).toBe("GK"));
		model.proxy.schulnummer = 123456;
		await vi.waitFor(() => expect(model.proxy.schulnummer).toBeNull());
		expect(model.pending).toEqual({ bezeichnungZeugnis: "Deutsch" });
	});

	test("wird das Entfernen der Lehrkraft abgelehnt, so bleiben auch ihre Wochenstunden erhalten und werden weiter geprüft", async () => {
		patch.mockResolvedValue(false);
		model.lehrer.value = null;
		expect(patch).toHaveBeenCalledExactlyOnceWith({ idLehrer: null, wochenstundenLehrer: 0 });
		await vi.waitFor(() => expect(model.proxy.idLehrer).toBe(5));
		expect(model.proxy.wochenstundenLehrer).toBe(3);
		expect(model.pending).toEqual({});
		model.proxy.wochenstundenLehrer = -1;
		expect(model.getFehler("wochenstundenLehrer").isEmpty()).toBe(false);
	});

	test("Epochalunterricht und Schulnummer werden sofort gespeichert", () => {
		patch.mockResolvedValue(true);
		model.proxy.istEpochalunterricht = true;
		expect(patch).toHaveBeenLastCalledWith({ istEpochalunterricht: true });
		model.schule.value = Object.assign(new SchulEintrag(), { schulnummerIntern: "123456" });
		expect(patch).toHaveBeenLastCalledWith(expect.objectContaining({ schulnummer: 123456 }));
		expect(model.schule.value.schulnummerIntern).toBe("123456");
		model.schule.value = null;
		expect(patch).toHaveBeenLastCalledWith(expect.objectContaining({ schulnummer: null }));
	});

	test.each([
		{ jahrgaenge: [5], andere: [5], isUnique: false },
		{ jahrgaenge: [5, 6], andere: [6, 7], isUnique: false },
		{ jahrgaenge: [5], andere: [6], isUnique: true },
		{ jahrgaenge: [], andere: [5], isUnique: false },
		{ jahrgaenge: [5], andere: [], isUnique: false },
		{ jahrgaenge: [], andere: [], isUnique: false },
	])("gleiche Bezeichnung bei den Jahrgängen $jahrgaenge und $andere, zulässig: $isUnique", ({ jahrgaenge, andere, isUnique }) => {
		kurse.push(Object.assign(new KursDaten(), { id: 2, kuerzel: "M-GK1", idJahrgaenge: ArrayList.of(...andere) }));
		model.proxy.idJahrgaenge = ArrayList.of(...jahrgaenge);
		expect(model.getFehler("kuerzel").isEmpty()).toBe(true);
		model.proxy.kuerzel = "m-gk1";
		expect(model.getFehler("kuerzel").isEmpty()).toBe(isUnique);
	});

	test("die Bezeichnung wird auch beim Ändern der Jahrgänge geprüft", () => {
		patch.mockResolvedValue(true);
		kurse.push(Object.assign(new KursDaten(), { id: 2, kuerzel: "D-GK1", idJahrgaenge: ArrayList.of(5) }));
		model.proxy.idJahrgaenge = ArrayList.of(5);
		expect(model.getFehler("kuerzel").isEmpty()).toBe(false);
		model.proxy.idJahrgaenge = ArrayList.of(6);
		expect(model.getFehler("kuerzel").isEmpty()).toBe(true);
	});

});
