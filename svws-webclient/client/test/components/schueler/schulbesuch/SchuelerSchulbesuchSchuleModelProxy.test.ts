import { beforeAll, describe, expect, test, vi } from "vitest";

import { SchuelerSchulbesuchSchule } from "@core/asd/data/schueler/SchuelerSchulbesuchSchule";
import { HerkunftSchulform } from "@core/asd/types/schueler/HerkunftSchulform";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { SchulEintrag } from "@core/core/data/kataloge/SchulEintrag";

import { SchuelerSchulbesuchSchuleModelProxy } from "~/components/schueler/schulbesuch/modelProxy/SchuelerSchulbesuchSchuleModelProxy";
import { HerkunftschulenStateImpl } from "~/states/kataloge/HerkunftschulenStateImpl";

const schulen = vi.hoisted(() => new Map<number, unknown>());
vi.mock("~/router/Api", () => ({ api: {} }));
vi.mock("@ui/states/kataloge/HerkunftschulenState", () => ({
	useHerkunftschulenState: () => ({
		herkunftschulen: { byId: schulen },
		getSchulform: (schule: SchulEintrag | null) => new HerkunftschulenStateImpl().getSchulform(schule),
	}),
}));

describe("SchuelerSchulbesuchSchuleModelProxy", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
		const idGymnasium = HerkunftSchulform.data().getWertByKuerzel("GY")!.daten(2025)!.id;
		schulen.set(1, Object.assign(new SchulEintrag(), { id: 1, schulnummerStatistik: "900001", name: "Schule 1", idSchulform: idGymnasium }));
	});

	test("bei einer sonstigen Schule ergibt sich die Schulform aus der Herkunftsschulform", () => {
		const model = new SchuelerSchulbesuchSchuleModelProxy(() => Object.assign(new SchuelerSchulbesuchSchule(), { idSchule: 1 }), () => 2025);
		expect(model.schulform.value).toBe(Schulform.GY);
	});

	function createModel(daten: Partial<SchuelerSchulbesuchSchule>): SchuelerSchulbesuchSchuleModelProxy {
		return new SchuelerSchulbesuchSchuleModelProxy(() => Object.assign(new SchuelerSchulbesuchSchule(), { idSchule: 1, ...daten }), () => 2025);
	}

	test("ein geleertes Datum verwirft die davon abhängigen Angaben", () => {
		const model = createModel({ datumVon: "2015-08-01", datumBis: "2018-07-31", jahrgangVon: "01", jahrgangBis: "02", schluesselSchulgliederung: "A12" });
		model.datumVon.value = null;
		expect([model.proxy.jahrgangVon, model.proxy.jahrgangBis, model.proxy.schluesselSchulgliederung]).toEqual([null, "02", "A12"]);
		model.datumBis.value = null;
		expect([model.proxy.jahrgangBis, model.proxy.schluesselSchulgliederung]).toEqual([null, null]);
	});

	test("die vom Ende abhängigen Angaben bleiben nur, wenn es sie im Schuljahr des neuen Endes gibt", () => {
		// Die Schulgliederung A10 gilt in den Schuljahren 2016/17 bis 2019/20, das Schuljahr beginnt am 1.8.
		const model = createModel({ datumBis: "2018-07-31", jahrgangBis: "02", schluesselSchulgliederung: "A10" });
		model.datumBis.value = "2020-07-31";
		expect([model.proxy.datumBis, model.proxy.jahrgangBis, model.proxy.schluesselSchulgliederung]).toEqual(["2020-07-31", "02", "A10"]);
		model.datumBis.value = "2020-08-01";
		expect([model.proxy.datumBis, model.proxy.jahrgangBis, model.proxy.schluesselSchulgliederung]).toEqual(["2020-08-01", "02", null]);
	});

	test("die Schule ist ein Pflichtfeld", () => {
		const model = createModel({ idSchule: null });
		expect(model.getBlockierendeFehler("idSchule").size()).toBe(1);
		model.schule.value = schulen.get(1) as SchulEintrag;
		expect(model.hatBlockierendeFehler()).toBe(false);
	});

	test("ein Ende vor dem Start des Schulbesuchs ist ein blockierender Fehler", () => {
		const model = createModel({ datumVon: "2018-08-01", datumBis: "2018-07-31" });
		expect(model.getBlockierendeFehler("datumBis").size()).toBe(1);
		model.datumVon.value = "2018-07-30";
		expect(model.hatBlockierendeFehler()).toBe(false);
	});

	test("ein Ende am Tag des Starts und ein Ende ohne Start sind zulässig", () => {
		expect(createModel({ datumVon: "2018-08-01", datumBis: "2018-08-01" }).hatBlockierendeFehler()).toBe(false);
		expect(createModel({ datumVon: null, datumBis: "2018-07-31" }).hatBlockierendeFehler()).toBe(false);
	});

});
