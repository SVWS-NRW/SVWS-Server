import { beforeAll, describe, expect, test, vi } from "vitest";

import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Religion } from "@core/asd/types/schule/Religion";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { ReligionEintrag } from "@core/core/data/schule/ReligionEintrag";
import { ArrayList } from "@core/java/util/ArrayList";

import { KonfessionModelProxy } from "~/components/schule/kataloge/konfessionen/modelproxy/KonfessionModelProxy";

vi.mock("@ui/states/SchuleState", () => ({
	useSchuleState: () => ({
		schuljahr: 2020,
		get validatorKontext() {
			const abschnitt = Object.assign(new Schuljahresabschnitt(), { id: 1, schuljahr: 2020, abschnitt: 1 });
			return new ValidatorKontext(1, Schulform.GY, ArrayList.of(abschnitt), 1, false);
		},
	}),
}));

describe("KonfessionModelProxy", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	function createModel(idReligion: number): KonfessionModelProxy {
		const eintrag = Object.assign(new ReligionEintrag(), { id: 1, bezeichnung: "Konfession", idReligion, sortierung: 32000, istSichtbar: true });
		return new KonfessionModelProxy(() => eintrag, () => []);
	}

	test("eine im Schuljahr gültige Religion erzeugt keinen Fehler", () => {
		const model = createModel(Religion.ER.daten(2020)?.id ?? -1);
		expect(model.getFehler("idReligion").isEmpty()).toBe(true);
	});

	test("eine unzulässige Religion wird mit IKA01 als nicht blockierender Fehler gemeldet", () => {
		const model = createModel(999);
		const fehler = [...model.getFehler("idReligion")];
		expect(fehler.map(f => f.getFehlercode())).toEqual(["IKA01"]);
		expect(fehler.every(f => !f.isBlocking())).toBe(true);
	});

});
