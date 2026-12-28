import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { ZulaessigeKursart } from "@core/asd/types/kurse/ZulaessigeKursart";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { FachDaten } from "@core/core/data/fach/FachDaten";
import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { LehrerUnterrichtCreateRequest } from "@core/core/data/lehrer/LehrerUnterrichtCreateRequest";
import { KursFortschreibungsart } from "@core/core/types/KursFortschreibungsart";
import { ArrayList } from "@core/java/util/ArrayList";

import { LehrerUnterrichtCreateModelProxy } from "~/components/lehrer/unterrichtsdaten/modelproxy/LehrerUnterrichtCreateModelProxy";
import { LehrerUnterrichtKursNeuModelProxy } from "~/components/lehrer/unterrichtsdaten/modelproxy/LehrerUnterrichtKursNeuModelProxy";

const katalog = vi.hoisted(() => ({ faecher: new Map<number, unknown>(), jahrgaenge: new Map<number, unknown>() }));

vi.mock("@ui/states/kataloge/FaecherState", () => ({ useFaecherState: () => ({ faecher: { byId: katalog.faecher } }) }));
vi.mock("@ui/states/kataloge/JahrgaengeState", () => ({ useJahrgaengeState: () => ({ jahrgaenge: { byId: katalog.jahrgaenge } }) }));

const SCHULJAHR = 2025;

beforeAll(() => {
	new JsonCoreTypeReaderStatic().readAll();
	katalog.faecher.set(100, Object.assign(new FachDaten(), { id: 100, kuerzel: "D" }));
	katalog.jahrgaenge.set(1, Object.assign(new JahrgangsDaten(), { id: 1, kuerzel: "07" }));
	katalog.jahrgaenge.set(2, Object.assign(new JahrgangsDaten(), { id: 2, kuerzel: "08" }));
});

describe("LehrerUnterrichtCreateModelProxy", () => {

	let model: LehrerUnterrichtCreateModelProxy;

	beforeEach(() => {
		model = new LehrerUnterrichtCreateModelProxy(() => Object.assign(new LehrerUnterrichtCreateRequest(), { idLehrer: 5 }), () => SCHULJAHR);
	});

	test("Klassenunterricht: Fach und Kursart sind erforderlich, die Wochenstunden liegen zwischen 0 und 40", () => {
		expect(model.getBlockierendeFehler("idFach").isEmpty()).toBe(false);
		expect(model.getBlockierendeFehler("kursart").isEmpty()).toBe(false);
		model.fach.value = katalog.faecher.get(100) as FachDaten;
		model.kursart.value = ZulaessigeKursart.PUK;
		model.proxy.wochenstunden = 41;
		expect(model.getBlockierendeFehler("wochenstunden").isEmpty()).toBe(false);
		model.proxy.wochenstunden = 3;
		expect(model.hatBlockierendeFehler()).toBe(false);
	});

	test("Klassenunterricht: Ist die Kursart nicht erforderlich, so kann sie leer bleiben", () => {
		model = new LehrerUnterrichtCreateModelProxy(() => Object.assign(new LehrerUnterrichtCreateRequest(), { idFach: 100, wochenstunden: 3 }), () => SCHULJAHR, false);
		expect(model.hatBlockierendeFehler()).toBe(false);
		model.kursart.value = ZulaessigeKursart.PUT;
		model.kursart.value = null;
		expect(model.proxy.kursart).toBeNull();
		expect(model.hatBlockierendeFehler()).toBe(false);
	});

	test("Fach und Kursart werden über die Kataloge gesetzt und gelesen, gespeichert werden ID und Kürzel", () => {
		model.fach.value = katalog.faecher.get(100) as FachDaten;
		model.kursart.value = ZulaessigeKursart.PUK;
		expect(model.proxy.idFach).toBe(100);
		expect(model.proxy.kursart).toBe("PUK");
		expect(model.fach.value).toHaveProperty("kuerzel", "D");
		expect(model.kursart.value).toBe(ZulaessigeKursart.PUK);
		model.fach.value = null;
		model.kursart.value = null;
		expect(model.proxy.idFach).toBe(-1);
		expect(model.proxy.kursart).toBeNull();
	});

	test("Kursunterricht: Fach und Kursart bestimmt der Kurs, sie werden daher nicht geprüft", () => {
		model.setKurs(Object.assign(new KursDaten(), { id: 30, idFach: 100, wochenstunden: 4 }));
		expect([model.proxy.idKurs, model.proxy.idFach, model.proxy.kursart, model.proxy.wochenstunden]).toEqual([30, 100, null, 4]);
		expect(model.hatBlockierendeFehler()).toBe(false);
		model.setKurs(null);
		expect([model.proxy.idKurs, model.proxy.idFach]).toEqual([null, -1]);
		expect(model.getBlockierendeFehler("idFach").isEmpty()).toBe(false);
	});

});

describe("LehrerUnterrichtKursNeuModelProxy", () => {

	const kurse: KursDaten[] = [];
	let model: LehrerUnterrichtKursNeuModelProxy;

	beforeEach(() => {
		kurse.length = 0;
		model = new LehrerUnterrichtKursNeuModelProxy(() => Object.assign(new KursDaten(), { wochenstunden: 0 }), () => kurse);
	});

	test("Kürzel, Fach und Kursart sind erforderlich, die Wochenstunden liegen zwischen 0 und 40", () => {
		expect(model.getBlockierendeFehler("kuerzel").isEmpty()).toBe(false);
		expect(model.getBlockierendeFehler("idFach").isEmpty()).toBe(false);
		expect(model.getBlockierendeFehler("kursartAllg").isEmpty()).toBe(false);
		model.proxy.kuerzel = "D-GK1";
		model.fach.value = katalog.faecher.get(100) as FachDaten;
		model.kursartAllg.value = "GK";
		model.proxy.wochenstunden = -1;
		expect(model.getBlockierendeFehler("wochenstunden").isEmpty()).toBe(false);
		model.proxy.wochenstunden = 3;
		expect(model.hatBlockierendeFehler()).toBe(false);
	});

	test("das Kürzel ist ohne führende oder abschließende Leerzeichen und höchstens 20 Zeichen lang", () => {
		model.proxy.kuerzel = " D-GK1";
		expect(model.getBlockierendeFehler("kuerzel").isEmpty()).toBe(false);
		model.proxy.kuerzel = "D".repeat(21);
		expect(model.getBlockierendeFehler("kuerzel").isEmpty()).toBe(false);
	});

	test("das Kürzel ist unter den Kursen mit gemeinsamem Jahrgang eindeutig, ein Kurs ohne Jahrgang zählt zu allen Jahrgängen", () => {
		const kurs = Object.assign(new KursDaten(), { id: 1, kuerzel: "D-GK1" });
		kurs.idJahrgaenge.add(2);
		kurse.push(kurs);
		model.proxy.kuerzel = "D-GK1";
		model.jahrgaenge.value = [katalog.jahrgaenge.get(1) as JahrgangsDaten];
		expect(model.getBlockierendeFehler("kuerzel").isEmpty()).toBe(true);
		model.jahrgaenge.value = [katalog.jahrgaenge.get(2) as JahrgangsDaten];
		expect(model.getBlockierendeFehler("kuerzel").isEmpty()).toBe(false);
		model.jahrgaenge.value = [];
		expect(model.getBlockierendeFehler("kuerzel").isEmpty()).toBe(false);
	});

	test("die Zeugnisbezeichnung ist optional, ohne führende oder abschließende Leerzeichen und höchstens 130 Zeichen lang", () => {
		expect(model.getBlockierendeFehler("bezeichnungZeugnis").isEmpty()).toBe(true);
		model.proxy.bezeichnungZeugnis = "Deutsch ";
		expect(model.getBlockierendeFehler("bezeichnungZeugnis").isEmpty()).toBe(false);
		model.proxy.bezeichnungZeugnis = "D".repeat(131);
		expect(model.getBlockierendeFehler("bezeichnungZeugnis").isEmpty()).toBe(false);
	});

	test("Schienen werden sortiert übernommen, die Fortschreibungsart über den Core-Type gesetzt", () => {
		model.schienen.value = [3, 1];
		expect([...model.proxy.schienen]).toEqual([1, 3]);
		expect(model.schienen.value).toEqual([1, 3]);
		model.fortschreibungsart.value = KursFortschreibungsart.KOMPLETT;
		expect(model.proxy.idKursFortschreibungsart).toBe(KursFortschreibungsart.KOMPLETT.id);
		expect(model.fortschreibungsart.value).toBe(KursFortschreibungsart.KOMPLETT);
	});

	test("Jahrgänge und Fach werden über die Kataloge gesetzt und gelesen", () => {
		model.jahrgaenge.value = [katalog.jahrgaenge.get(1) as JahrgangsDaten, katalog.jahrgaenge.get(2) as JahrgangsDaten];
		expect([...model.proxy.idJahrgaenge]).toEqual([1, 2]);
		expect(model.jahrgaenge.value.map(j => j.id)).toEqual([1, 2]);
		model.fach.value = katalog.faecher.get(100) as FachDaten;
		expect(model.proxy.idFach).toBe(100);
		expect(model.proxy.idJahrgaenge).toBeInstanceOf(ArrayList);
	});

});
