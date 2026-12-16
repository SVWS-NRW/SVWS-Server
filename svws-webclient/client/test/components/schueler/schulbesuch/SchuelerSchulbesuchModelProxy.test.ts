import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { SchuelerSchulbesuchsdaten } from "@core/asd/data/schueler/SchuelerSchulbesuchsdaten";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { HerkunftBildungsgang } from "@core/asd/types/schueler/HerkunftBildungsgang";
import { HerkunftSchulform } from "@core/asd/types/schueler/HerkunftSchulform";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { SchulEintrag } from "@core/core/data/kataloge/SchulEintrag";

import { SchuelerSchulbesuchModelProxy } from "~/components/schueler/schulbesuch/modelProxy/SchuelerSchulbesuchModelProxy";

const schulen = vi.hoisted(() => new Map<number, unknown>());
vi.mock("@ui/states/kataloge/HerkunftschulenState", () => ({ useHerkunftschulenState: () => ({ herkunftschulen: { byId: schulen } }) }));
vi.mock("@ui/states/kataloge/EntlassgruendeState", () => ({ useEntlassgruendeState: () => ({}) }));
vi.mock("@ui/states/kataloge/JahrgaengeState", () => ({ useJahrgaengeState: () => ({}) }));
vi.mock("@ui/states/kataloge/KindergaertenState", () => ({ useKindergaertenState: () => ({}) }));

describe("SchuelerSchulbesuchModelProxy", () => {

	const patch = vi.fn();
	const idSchulform = (kuerzel: string) => HerkunftSchulform.data().getWertByKuerzel(kuerzel)!.daten(2025)!.id;
	const schule = (id: number, schulnummerStatistik: string, kuerzelSchulform: string) =>
		Object.assign(new SchulEintrag(), { id, schulnummerStatistik, name: `Schule ${id}`, idSchulform: idSchulform(kuerzelSchulform) });
	let model: SchuelerSchulbesuchModelProxy;

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
		schulen.set(1, schule(1, "900001", "GE"));
		schulen.set(2, schule(2, "900002", "R"));
	});

	beforeEach(() => {
		vi.resetAllMocks();
		patch.mockResolvedValue(true);
		const daten = Object.assign(new SchuelerSchulbesuchsdaten(), { id: 1, idVorherigeSchule: 1, idHerkunftSchulformVorherigeSchule: idSchulform("BK") });
		model = new SchuelerSchulbesuchModelProxy(() => daten, () => 2025, patch);
	});

	test("die erneute Wahl derselben sonstigen Schule behält die abweichend gewählte Schulform", () => {
		model.vorherigeSchule.value = schulen.get(1) as SchulEintrag;
		expect(patch).not.toHaveBeenCalled();
		expect(model.herkunftSchulformVorherigeSchule.value?.kuerzel).toBe("BK");
	});

	test("die Wahl einer anderen sonstigen Schule übernimmt deren Schulform aus dem Katalog der Schulen", () => {
		model.vorherigeSchule.value = schulen.get(2) as SchulEintrag;
		expect(patch).toHaveBeenLastCalledWith({ idVorherigeSchule: 2, idHerkunftSchulformVorherigeSchule: idSchulform("R") });
		expect(model.herkunftSchulformVorherigeSchule.value?.kuerzel).toBe("R");
	});

	test("bei einer SVWS-Testschule ergibt sich die Schulform wie bei einer Schule in NRW aus dem Schulform-Katalog", () => {
		schulen.set(3, Object.assign(new SchulEintrag(), { id: 3, schulnummerStatistik: "593001", name: "Testschule", idSchulform: Schulform.G.daten(2025)!.id }));
		try {
			const daten = Object.assign(new SchuelerSchulbesuchsdaten(), { id: 1, idVorherigeSchule: 3 });
			model = new SchuelerSchulbesuchModelProxy(() => daten, () => 2025, patch);
			expect(model.schulformVorherigeSchule.value).toBe(Schulform.G);
		} finally {
			schulen.delete(3);
		}
	});

	test("eine nicht sechsstellige Schulnummer mit 9 am Anfang ist keine sonstige Schule und hat keine Schulform", () => {
		schulen.set(4, schule(4, "90001", "GY"));
		try {
			const daten = Object.assign(new SchuelerSchulbesuchsdaten(), { id: 1, idVorherigeSchule: 4, idHerkunftSchulformVorherigeSchule: idSchulform("GY") });
			model = new SchuelerSchulbesuchModelProxy(() => daten, () => 2025, patch);
			expect(model.schulformVorherigeSchule.value).toBeNull();
		} finally {
			schulen.delete(4);
		}
	});

	test("ohne Schule entfernt das Leeren der Schule die vorherige Tätigkeit, etwa beim Wechsel der Art der Herkunft", () => {
		const daten = Object.assign(new SchuelerSchulbesuchsdaten(), { id: 1, idVorherigeSchule: null, idHerkunftSonstigeVorherigeSchule: 1 });
		model = new SchuelerSchulbesuchModelProxy(() => daten, () => 2025, patch);
		model.vorherigeSchule.value = null;
		expect(patch).toHaveBeenCalledExactlyOnceWith({ idHerkunftSonstigeVorherigeSchule: null });
	});

	test("die Kataloge der vorherigen Schule richten sich wie im Server nach dem Schuljahr der Entlassung, ohne Entlassdatum nach dem Abschnitt", () => {
		const daten: SchuelerSchulbesuchsdaten = Object.assign(new SchuelerSchulbesuchsdaten(), { id: 1, entlassdatumVorherigeSchule: "2023-07-31", kuerzelEntlassjahrgangVorherigeSchule: "10" });
		model = new SchuelerSchulbesuchModelProxy(() => daten, () => 2025, patch);
		expect(model.schuljahrEntlassung.value).toBe(2022);
		expect(model.kuerzelEntlassjahrgangVorherigeSchule.value).toBe(Jahrgaenge.data().getWertByKuerzel("10")!.daten(2022));
		daten.entlassdatumVorherigeSchule = null;
		model = new SchuelerSchulbesuchModelProxy(() => daten, () => 2025, patch);
		expect(model.schuljahrEntlassung.value).toBe(2025);
	});

	test("der Entlassjahrgang der vorherigen Schule wird über den ASD-Schlüssel gelesen und geschrieben, auch bei der Berufspraxisstufe", () => {
		const daten: SchuelerSchulbesuchsdaten = Object.assign(new SchuelerSchulbesuchsdaten(), { id: 1, entlassdatumVorherigeSchule: "2025-07-31", kuerzelEntlassjahrgangVorherigeSchule: "85" });
		model = new SchuelerSchulbesuchModelProxy(() => daten, () => 2025, patch);
		expect(model.kuerzelEntlassjahrgangVorherigeSchule.value).toBe(Jahrgaenge.data().getWertBySchluessel("85")!.daten(2024));
		model.kuerzelEntlassjahrgangVorherigeSchule.value = Jahrgaenge.data().getWertBySchluessel("86")!.daten(2024);
		expect(patch).toHaveBeenLastCalledWith({ kuerzelEntlassjahrgangVorherigeSchule: "86" });
	});

	test("ein neues Entlassdatum leert gespeicherte Angaben zur vorherigen Schule, die es in dessen Schuljahr nicht gibt", () => {
		// Die Schulgliederung A17 gibt es erst ab dem Schuljahr 2025/26
		const idA17 = HerkunftBildungsgang.data().getWertByKuerzel("A17")!.daten(2025)!.id;
		const daten: SchuelerSchulbesuchsdaten = Object.assign(new SchuelerSchulbesuchsdaten(), { id: 1, idSchulgliederungVorherigeSchule: idA17,
			kuerzelEntlassjahrgangVorherigeSchule: "10", entlassdatumVorherigeSchule: "2025-08-01" });
		model = new SchuelerSchulbesuchModelProxy(() => daten, () => 2025, patch);
		model.entlassdatumVorherigeSchule.value = "2025-08-15";
		expect(patch).toHaveBeenLastCalledWith({ entlassdatumVorherigeSchule: "2025-08-15" });
		model.entlassdatumVorherigeSchule.value = "2025-07-31";
		expect(patch).toHaveBeenLastCalledWith({ entlassdatumVorherigeSchule: "2025-07-31", idSchulgliederungVorherigeSchule: null });
		// Ohne Entlassdatum gilt im Server der neueste Katalogeintrag
		model = new SchuelerSchulbesuchModelProxy(() => daten, () => 2025, patch);
		model.entlassdatumVorherigeSchule.value = null;
		expect(patch).toHaveBeenLastCalledWith({ entlassdatumVorherigeSchule: null });
	});

});
