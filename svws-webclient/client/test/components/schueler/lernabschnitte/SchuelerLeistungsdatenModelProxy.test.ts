import { beforeAll, describe, expect, test, vi } from "vitest";

import { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { SchuelerLeistungsdaten } from "@core/asd/data/schueler/SchuelerLeistungsdaten";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { ZulaessigeKursart } from "@core/asd/types/kurse/ZulaessigeKursart";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";

import { SchuelerLeistungsdatenModelProxy } from "~/components/schueler/lernabschnitte/leistungen/modelproxy/SchuelerLeistungsdatenModelProxy";
import type { SchuelerLernabschnitteState } from "~/states/schueler/SchuelerLernabschnitteState";

/** Wartet, bis die asynchronen Patch-Aufrufe des ModelProxys abgeschlossen sind. */
async function warteAufPatch(): Promise<void> {
	await new Promise(resolve => setTimeout(resolve));
}

function erstelleLeistung(kursart: string, abifach: number | null): SchuelerLeistungsdaten {
	const leistung = new SchuelerLeistungsdaten();
	leistung.id = 1;
	leistung.kursart = kursart;
	leistung.abifach = abifach;
	return leistung;
}

describe("Tests für den SchuelerLeistungsdatenModelProxy", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	test.each([
		[ZulaessigeKursart.AB5, "GKS", null, 5],
		[ZulaessigeKursart.AB4, "AB5", 5, 4],
		[ZulaessigeKursart.AB3, "GKS", null, 3],
		[ZulaessigeKursart.GKS, "AB5", 5, null],
	])("Kursart %s setzt das passende Abiturfach", async (kursart, kursartVorher, abifachVorher, abifachErwartet) => {
		const patch = vi.fn(async () => true);
		const lernabschnitte = {} as SchuelerLernabschnitteState;
		const model = new SchuelerLeistungsdatenModelProxy(() => erstelleLeistung(kursartVorher, abifachVorher), () => lernabschnitte, () => 2029, patch);

		model.kursart.value = kursart;
		await warteAufPatch();

		expect(patch).toHaveBeenCalledWith(expect.objectContaining({ kursart: kursart.daten(2029)?.kuerzel, abifach: abifachErwartet }));
	});

	function erstelleKurs(id: number, kursart: ZulaessigeKursart, idLehrer: number, wochenstunden: number): KursDaten {
		const kurs = new KursDaten();
		kurs.id = id;
		kurs.kursartAllg = kursart.daten(2029)?.kuerzelAllg ?? "";
		kurs.idLehrer = idLehrer;
		kurs.wochenstunden = wochenstunden;
		return kurs;
	}

	function erstelleLeistungMitKurs(): SchuelerLeistungsdaten {
		const leistung = erstelleLeistung("GKM", null);
		leistung.kursID = 10;
		leistung.lehrerID = 1;
		leistung.wochenstunden = 3;
		return leistung;
	}

	test.each([
		["mit gleicher allgemeiner Kursart", ZulaessigeKursart.GKM, 3, { kursID: 11, lehrerID: 2 }],
		["mit anderer allgemeiner Kursart", ZulaessigeKursart.LK1, 5, { kursID: 11, lehrerID: 2, kursart: "LK1", abifach: 1, wochenstunden: 5 }],
	])("Ein Kurswechsel %s wird in einem einzigen Patch übertragen", async (_, kursart, wochenstunden, erwartet) => {
		const patch = vi.fn(async () => true);
		const leistung = erstelleLeistungMitKurs();
		const model = new SchuelerLeistungsdatenModelProxy(() => leistung, () => ({} as SchuelerLernabschnitteState), () => 2029, patch);

		await model.patchKurs(erstelleKurs(11, kursart, 2, wochenstunden), leistung);
		await warteAufPatch();

		expect(patch).toHaveBeenCalledTimes(1);
		expect(patch).toHaveBeenCalledWith(erwartet);
	});

	test.each([
		["GKM", null, "LK1", 1],
		["AB3", 3, "LK1", 1],
		["AB4", 4, "LK1", 1],
		["GKS", 1, "LK1", 1],
		["GKS", 2, "LK2", 2],
	])("Ein Wechsel von %s (Abiturfach %s) auf einen Leistungskurs setzt Kursart %s mit Abiturfach %s", async (kursartVorher, abifachVorher, kursartErwartet, abifachErwartet) => {
		const patch = vi.fn(async (_: Partial<SchuelerLeistungsdaten>) => true);
		const leistung = erstelleLeistungMitKurs();
		leistung.kursart = kursartVorher;
		leistung.abifach = abifachVorher;
		const model = new SchuelerLeistungsdatenModelProxy(() => leistung, () => ({} as SchuelerLernabschnitteState), () => 2029, patch);

		await model.patchKurs(erstelleKurs(11, ZulaessigeKursart.LK1, 2, 5), leistung);
		await warteAufPatch();

		expect(patch).toHaveBeenCalledTimes(1);
		const gepatcht = patch.mock.calls[0][0];
		expect(gepatcht.kursart ?? leistung.kursart).toBe(kursartErwartet);
		expect((gepatcht.abifach !== undefined) ? gepatcht.abifach : leistung.abifach).toBe(abifachErwartet);
	});

	test.each([
		[Jahrgaenge.EF, 2024, 3, "GKM", null],
		[Jahrgaenge.EF, 2024, 1, "GKM", null],
		[Jahrgaenge.Q1, 2024, 3, "GKS", 3],
		[Jahrgaenge.Q1, 2024, 4, "GKS", 4],
		[Jahrgaenge.Q1, 2029, 5, "GKS", 5],
		[Jahrgaenge.Q1, 2024, null, "GKM", null],
		[Jahrgaenge.Q1, 2024, 2, "GKM", null],
		[Jahrgaenge.Q2, 2024, 3, "AB3", 3],
		[Jahrgaenge.Q2, 2024, 4, "AB4", 4],
		[Jahrgaenge.Q2, 2024, 5, "GKS", 5],
		[Jahrgaenge.Q2, 2029, 5, "AB5", 5],
		[null, 2024, 3, "AB3", 3],
	])("Ein Wechsel auf einen Grundkurs im Jahrgang %s (Schuljahr %s, Abiturfach %s) setzt Kursart %s mit Abiturfach %s", async (statistikJahrgang, schuljahr, abifach, kursartErwartet, abifachErwartet) => {
		const patch = vi.fn(async (_: Partial<SchuelerLeistungsdaten>) => true);
		const leistung = erstelleLeistungMitKurs();
		leistung.kursart = "PUK";
		leistung.abifach = abifach;
		const model = new SchuelerLeistungsdatenModelProxy(() => leistung, () => ({ statistikJahrgang } as SchuelerLernabschnitteState), () => schuljahr, patch);

		await model.patchKurs(erstelleKurs(11, ZulaessigeKursart.GKM, 2, 3), leistung);
		await warteAufPatch();

		expect(patch).toHaveBeenCalledTimes(1);
		const gepatcht = patch.mock.calls[0][0];
		expect(gepatcht.kursart).toBe(kursartErwartet);
		expect((gepatcht.abifach !== undefined) ? gepatcht.abifach : leistung.abifach).toBe(abifachErwartet);
	});

});
