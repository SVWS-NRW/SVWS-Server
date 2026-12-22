import { beforeAll, describe, expect, test, vi } from "vitest";

import { LehrerStammdaten } from "@core/asd/data/lehrer/LehrerStammdaten";
import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Laender } from "@core/asd/types/schule/Laender";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { OrtKatalogEintrag } from "@core/core/data/kataloge/OrtKatalogEintrag";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { ArrayList } from "@core/java/util/ArrayList";

import { LehrerIndividualdatenModelProxy } from "~/components/lehrer/individualdaten/modelproxy/LehrerIndividualdatenModelProxy";

const SCHULJAHR_SCHULE = 2000;
const ID_YUGOSLAWIEN_1992_BIS_2002 = 1089085071;
const ID_ORT_UNBEKANNTE_PLZ = 1;

const orte = vi.hoisted(() => new Map<number, unknown>());

vi.mock("@ui/states/kataloge/OrteState", () => ({ useOrteState: () => ({ orte: { byId: orte }, ortsteile: { byId: new Map() } }) }));

vi.mock("@ui/states/SchuleState", () => ({
	useSchuleState: () => ({
		schuljahr: 2000,
		get validatorKontext() {
			const abschnitt = Object.assign(new Schuljahresabschnitt(), { id: 1, schuljahr: 2000, abschnitt: 1 });
			return new ValidatorKontext(1, Schulform.GY, ArrayList.of(abschnitt), 1, false);
		},
	}),
}));

describe("LehrerIndividualdatenModelProxy", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
		orte.set(ID_ORT_UNBEKANNTE_PLZ, Object.assign(new OrtKatalogEintrag(), {
			id: ID_ORT_UNBEKANNTE_PLZ, plz: "00000", ortsname: "Nirgendwo", idBundesland: Laender.NW.daten(SCHULJAHR_SCHULE)?.id ?? null,
		}));
	});

	function createModel(daten: Partial<LehrerStammdaten>): LehrerIndividualdatenModelProxy {
		const lehrer = Object.assign(new LehrerStammdaten(), { id: 1, kuerzel: "ABC", nachname: "Mustermann", vorname: "Max" }, daten);
		return new LehrerIndividualdatenModelProxy(() => lehrer, () => new ArrayList<LehrerListeEintrag>());
	}

	test("die Staatsangehörigkeit wird im Schuljahr der Schule aufgelöst", () => {
		const model = createModel({ idStaatsangehoerigkeit: ID_YUGOSLAWIEN_1992_BIS_2002 });
		expect(model.staatsangehoerigkeit.value?.id).toBe(ID_YUGOSLAWIEN_1992_BIS_2002);
	});

	test("ohne Staatsangehörigkeit erscheint nur die ASD-Meldung LSS00, das Speichern bleibt blockiert", () => {
		const model = createModel({ idStaatsangehoerigkeit: null });
		expect([...model.getFehler("idStaatsangehoerigkeit")].map(f => f.getFehlermeldung())).toEqual(["Das Feld 'Staatsangehörigkeit' muss besetzt sein."]);
		expect(model.getBlockierendeFehler("idStaatsangehoerigkeit").isEmpty()).toBe(false);
	});

	test("ein Wohnort in NRW mit unzulässiger PLZ wird mit IOP01 als nicht blockierender Fehler am Wohnort gemeldet", () => {
		const model = createModel({ wohnortID: ID_ORT_UNBEKANNTE_PLZ });
		const fehler = [...model.getFehler("wohnortID")];
		expect(fehler.map(f => f.getFehlercode())).toContain("IOP01");
		expect(fehler.every(f => !f.isBlocking())).toBe(true);
	});

});
