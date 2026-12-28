import { beforeAll, describe, expect, test, vi } from "vitest";

import { ZulaessigeKursart } from "@core/asd/types/kurse/ZulaessigeKursart";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { FachDaten } from "@core/core/data/fach/FachDaten";
import { LehrerUnterrichtCreateRequest } from "@core/core/data/lehrer/LehrerUnterrichtCreateRequest";

import { KlassenUnterrichtCreateModelProxy } from "~/components/klassen/unterrichte/modelproxy/KlassenUnterrichtCreateModelProxy";

const katalog = vi.hoisted(() => ({ faecher: new Map<number, unknown>() }));

vi.mock("@ui/states/kataloge/FaecherState", () => ({ useFaecherState: () => ({ faecher: { byId: katalog.faecher } }) }));

/**
 * Prüft die Eingaben beim Anlegen eines Klassenunterrichts.
 */
describe("KlassenUnterrichtCreateModelProxy", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
		katalog.faecher.set(100, Object.assign(new FachDaten(), { id: 100, kuerzel: "D" }));
	});

	test("Fach und Kursart sind erforderlich, die Lehrkraft nicht, die Wochenstunden liegen zwischen 0 und 40", () => {
		const model = new KlassenUnterrichtCreateModelProxy(() => Object.assign(new LehrerUnterrichtCreateRequest(), { idLehrer: null }), () => 2025, true);
		expect(model.getBlockierendeFehler("idFach").isEmpty()).toBe(false);
		expect(model.getBlockierendeFehler("kursart").isEmpty()).toBe(false);

		model.fach.value = katalog.faecher.get(100) as FachDaten;
		model.kursart.value = ZulaessigeKursart.PUK;
		expect([model.proxy.idFach, model.proxy.kursart]).toEqual([100, "PUK"]);
		expect(model.hatBlockierendeFehler()).toBe(false);

		model.proxy.wochenstunden = 41;
		expect(model.hatBlockierendeFehler()).toBe(true);
	});

	test("Ist die Kursart nicht erforderlich, so kann sie leer bleiben", () => {
		const model = new KlassenUnterrichtCreateModelProxy(() => Object.assign(new LehrerUnterrichtCreateRequest(), { idFach: 100, idLehrer: null }), () => 2025, false);
		expect(model.hatBlockierendeFehler()).toBe(false);

		model.kursart.value = ZulaessigeKursart.PUT;
		expect(model.proxy.kursart).toBe("PUT");
		model.kursart.value = null;
		expect(model.proxy.kursart).toBeNull();
		expect(model.hatBlockierendeFehler()).toBe(false);
	});

});
