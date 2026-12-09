import { beforeAll, describe, expect, test, vi } from "vitest";

import { HerkunftSchulform } from "@core/asd/types/schueler/HerkunftSchulform";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { SchulEintrag } from "@core/core/data/kataloge/SchulEintrag";
import { ArrayList } from "@core/java/util/ArrayList";

import { HerkunftschulenStateImpl } from "~/states/kataloge/HerkunftschulenStateImpl";

const mocks = vi.hoisted(() => ({ getSchulen: vi.fn(), schule: { schulform: null as unknown } }));
vi.mock("~/router/Api", () => ({ api: { server: { getSchulen: mocks.getSchulen } } }));
vi.mock("@ui/states/SchuleState", () => ({ useSchuleState: () => mocks.schule }));

describe("HerkunftschulenStateImpl", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	function schule(schulnummerStatistik: string | null, idSchulform: number | null): SchulEintrag {
		return Object.assign(new SchulEintrag(), { id: 1, schulnummerStatistik, idSchulform });
	}

	test("bei einer Schule in NRW ist die ID die der Schulform", () => {
		expect(new HerkunftschulenStateImpl().getSchulform(schule("100001", Schulform.GY.daten(2025)!.id))).toBe(Schulform.GY);
	});

	test("bei einer sonstigen Schule ist die ID die der Herkunftsschulform, die Schulform ergibt sich aus deren Kürzel", () => {
		const idHerkunftGymnasium = HerkunftSchulform.data().getWertByKuerzel("GY")!.daten(2025)!.id;
		expect(new HerkunftschulenStateImpl().getSchulform(schule("900001", idHerkunftGymnasium))).toBe(Schulform.GY);
	});

	test.each([
		["ohne Schule", () => null],
		["ohne Schulform", () => schule("900001", null)],
		["ohne Schulnummer", () => schule(null, Schulform.GY.daten(2025)!.id)],
	])("ohne Zuordnung gibt es keine Schulform: %s", (_, eintrag) => {
		expect(new HerkunftschulenStateImpl().getSchulform(eintrag())).toBeNull();
	});

	test("mögliche Stammschulen sind nur Schulen in NRW mit der eigenen Schulform", async () => {
		mocks.schule.schulform = Schulform.GY;
		const idHerkunftGymnasium = (schuljahr: number) => HerkunftSchulform.data().getWertByKuerzel("GY")!.daten(schuljahr)!.id;
		mocks.getSchulen.mockResolvedValue(ArrayList.of(
			Object.assign(schule("100001", Schulform.GY.daten(2025)!.id), { id: 1 }),
			Object.assign(schule("100002", Schulform.G.daten(2025)!.id), { id: 2 }),
			// Bis 2022 stimmt die ID der Herkunftsschulform mit der Schulform-ID überein
			Object.assign(schule("900003", idHerkunftGymnasium(2020)), { id: 3 }),
			Object.assign(schule("900004", idHerkunftGymnasium(2025)), { id: 4 })
		));
		const state = new HerkunftschulenStateImpl();
		await state.init();
		expect([...state.herkunftschulen.bySchulnummerStatistikFilteredByEigeneSchulform.keys()]).toEqual(["100001"]);
	});

});
