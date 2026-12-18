import { beforeAll, describe, expect, test, vi } from "vitest";

import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Laender } from "@core/asd/types/schule/Laender";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { OrtKatalogEintrag } from "@core/core/data/kataloge/OrtKatalogEintrag";
import { ArrayList } from "@core/java/util/ArrayList";

import { OrtModelProxy } from "~/components/schule/kataloge/orte/modelproxy/OrtModelProxy";

vi.mock("@ui/states/SchuleState", () => ({
	useSchuleState: () => ({
		schuljahr: 2020,
		get validatorKontext() {
			const abschnitt = Object.assign(new Schuljahresabschnitt(), { id: 1, schuljahr: 2020, abschnitt: 1 });
			return new ValidatorKontext(1, Schulform.GY, ArrayList.of(abschnitt), 1, false);
		},
	}),
}));

describe("OrtModelProxy", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	function createModel(idBundesland: number | null): OrtModelProxy {
		const ort = Object.assign(new OrtKatalogEintrag(), { id: 1, plz: "48143", ortsname: "Münster", idBundesland, sortierung: 32000, istSichtbar: true });
		return new OrtModelProxy(() => ort, () => []);
	}

	test("ohne Land wird IOL00 als nicht blockierender Fehler am Land gemeldet", () => {
		const model = createModel(null);
		const fehler = [...model.getFehler("idBundesland")];
		expect(fehler.map(f => f.getFehlercode())).toEqual(["IOL00"]);
		expect(fehler.every(f => !f.isBlocking())).toBe(true);
	});

	test("ohne Land ist der Ort speicherbar, da kein blockierender Fehler vorliegt", () => {
		const model = createModel(null);
		expect(model.hatBlockierendeFehler()).toBe(false);
	});

	test("mit einem gültigen Land wird kein Fehler am Land gemeldet", () => {
		const model = createModel(Laender.NW.daten(2020)?.id ?? null);
		expect(model.getFehler("idBundesland").isEmpty()).toBe(true);
	});

});
