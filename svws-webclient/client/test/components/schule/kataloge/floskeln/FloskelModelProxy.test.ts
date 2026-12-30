import { beforeAll, describe, expect, test, vi } from "vitest";

import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { FachDaten } from "@core/core/data/fach/FachDaten";
import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { Floskel } from "@core/core/data/schule/Floskel";

import { FloskelModelProxy } from "~/components/schule/kataloge/floskeln/modelproxy/FloskelModelProxy";

const katalog = vi.hoisted(() => ({
	faecher: new Map<number, unknown>(),
	jahrgaenge: new Map<number, unknown>(),
}));

vi.mock("@ui/states/kataloge/FaecherState", () => ({ useFaecherState: () => ({ faecher: { byId: katalog.faecher } }) }));
vi.mock("@ui/states/kataloge/FloskelgruppenState", () => ({ useFloskelgruppenState: () => ({ floskelgruppen: { byId: new Map() } }) }));
vi.mock("@ui/states/kataloge/JahrgaengeState", () => ({ useJahrgaengeState: () => ({ jahrgaenge: { byId: katalog.jahrgaenge } }) }));

/**
 * Prüft die Auflösung von Fach und Jahrgang einer Floskel über die Katalog-States.
 */
describe("FloskelModelProxy", () => {

	const fach = Object.assign(new FachDaten(), { id: 100, kuerzel: "D" });
	const jahrgang = Object.assign(new JahrgangsDaten(), { id: 5, kuerzel: "05" });

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
		katalog.faecher.set(fach.id, fach);
		katalog.jahrgaenge.set(jahrgang.id, jahrgang);
	});

	function createModel(data: Partial<Floskel> = {}): FloskelModelProxy {
		const floskel = Object.assign(new Floskel(), data);
		return new FloskelModelProxy(() => floskel, () => []);
	}

	test("Das Fach wird über den FaecherState aufgelöst", () => {
		expect(createModel({ idFach: 100 }).selectedFach.value).toEqual(fach);
		expect(createModel({ idFach: 999 }).selectedFach.value).toBeNull();
		expect(createModel({ idFach: null }).selectedFach.value).toBeNull();
	});

	test("Der Jahrgang wird über den JahrgaengeState aufgelöst", () => {
		const model = createModel();
		expect(model.selectedJahrgang.value).toBeNull();

		model.selectedJahrgang.value = jahrgang;
		expect([...model.proxy.idsJahrgaenge ?? []]).toEqual([5]);
		expect(model.selectedJahrgang.value).toEqual(jahrgang);

		model.selectedJahrgang.value = null;
		expect(model.proxy.idsJahrgaenge?.isEmpty()).toBe(true);
	});

});
