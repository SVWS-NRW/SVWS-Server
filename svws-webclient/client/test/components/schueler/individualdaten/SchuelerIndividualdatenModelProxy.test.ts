import { beforeAll, describe, expect, test, vi } from "vitest";

import { SchuelerStammdaten } from "@core/asd/data/schueler/SchuelerStammdaten";
import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { ArrayList } from "@core/java/util/ArrayList";

import { SchuelerIndividualdatenModelProxy } from "~/components/schueler/individualdaten/modelproxy/SchuelerIndividualdatenModelProxy";

const ID_ABSCHNITT_SCHULE = 1;
const ID_ABSCHNITT_SCHUELER = 2;
const ID_ABSCHNITT_UNBEKANNT = 99;
const SCHULJAHR_SCHULE = 2020;
const SCHULJAHR_SCHUELER = 2000;
const ID_YUGOSLAWIEN_1992_BIS_2002 = 1089085071;

const abschnitte = vi.hoisted(() => new Map<number, { id: number, schuljahr: number, abschnitt: number }>([
	[1, { id: 1, schuljahr: 2020, abschnitt: 1 }],
	[2, { id: 2, schuljahr: 2000, abschnitt: 1 }],
]));

vi.mock("@ui/states/AbschnittState", () => ({
	useAbschnittState: () => ({
		auswahl: abschnitte.get(1),
		getOrNull: (id: number) => abschnitte.get(id) ?? null,
	}),
}));

vi.mock("@ui/states/SchuleState", () => ({
	useSchuleState: () => ({
		schuljahr: 2020,
		get validatorKontext() {
			const liste = [...abschnitte.values()].map(a => Object.assign(new Schuljahresabschnitt(), a));
			return new ValidatorKontext(1, Schulform.GY, ArrayList.of(...liste), 1, false);
		},
	}),
}));

vi.mock("@ui/states/kataloge/OrteState", () => ({ useOrteState: () => ({ orte: { byId: new Map() }, ortsteile: { byId: new Map() } }) }));
vi.mock("@ui/states/kataloge/FahrschuelerartenState", () => ({ useFahrschuelerartenState: () => ({}) }));
vi.mock("@ui/states/kataloge/ReligionenState", () => ({ useReligionenState: () => ({}) }));
vi.mock("@ui/states/kataloge/HaltestellenState", () => ({ useHaltestellenState: () => ({}) }));
vi.mock("@ui/states/kataloge/HerkunftschulenState", () => ({ useHerkunftschulenState: () => ({}) }));

describe("SchuelerIndividualdatenModelProxy", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	function createModel(daten: Partial<SchuelerStammdaten>): SchuelerIndividualdatenModelProxy {
		const schueler = Object.assign(new SchuelerStammdaten(), { id: 1, nachname: "Mustermann", vorname: "Max" }, daten);
		return new SchuelerIndividualdatenModelProxy(() => schueler);
	}

	test("das Schuljahr ist das des Abschnitts, in dem der Schüler geführt wird, nicht das des gewählten Abschnitts", () => {
		const model = createModel({ idSchuljahresabschnitt: ID_ABSCHNITT_SCHUELER });
		expect(model.schuljahr.value).toBe(SCHULJAHR_SCHUELER);
	});

	test("ist der Abschnitt des Schülers unbekannt, so wird das Schuljahr der Schule verwendet", () => {
		const model = createModel({ idSchuljahresabschnitt: ID_ABSCHNITT_UNBEKANNT });
		expect(model.schuljahr.value).toBe(SCHULJAHR_SCHULE);
	});

	test("die Staatsangehörigkeit wird im Schuljahr des Schülers aufgelöst", () => {
		const model = createModel({ idSchuljahresabschnitt: ID_ABSCHNITT_SCHUELER, idStaatsangehoerigkeit: ID_YUGOSLAWIEN_1992_BIS_2002 });
		expect(model.staatsangehoerigkeit1.value?.id).toBe(ID_YUGOSLAWIEN_1992_BIS_2002);
	});

	test("im Abschnitt der Schule ist die Staatsangehörigkeit nicht gültig und wird nicht aufgelöst", () => {
		const model = createModel({ idSchuljahresabschnitt: ID_ABSCHNITT_SCHULE, idStaatsangehoerigkeit: ID_YUGOSLAWIEN_1992_BIS_2002 });
		expect(model.staatsangehoerigkeit1.value).toBeNull();
	});

});
