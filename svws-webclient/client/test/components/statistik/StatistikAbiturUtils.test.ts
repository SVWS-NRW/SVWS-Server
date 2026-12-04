import { beforeAll, describe, expect, test } from "vitest";

import { AbiturStatistikGesamt } from "@core/asd/data/statistik/AbiturStatistikGesamt";
import { SchuelerStatistikGesamt } from "@core/asd/data/statistik/SchuelerStatistikGesamt";
import { StatistikGesamt } from "@core/asd/data/statistik/StatistikGesamt";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";

import { getAbiturFaecherMatrix, getAbiturienten, getAbiturNote, getAbiturNotenHaeufigkeit, getAbiturSummen, sortAbiturienten } from "~/components/statistik/StatistikAbiturUtils";

/** Ein Schüler der Statistik mit den angegebenen Abiturdaten (abitur = null, wenn keine Fächer angegeben sind) */
function schueler(id: number, faecher: string[] | null, daten: Partial<AbiturStatistikGesamt> = {}): SchuelerStatistikGesamt {
	const s = Object.assign(new SchuelerStatistikGesamt(), { id });
	if (faecher !== null) {
		const abitur = Object.assign(new AbiturStatistikGesamt(), daten);
		for (const fach of faecher) {
			abitur.abifach.add(fach);
		}
		s.abitur = abitur;
	}
	return s;
}

function statistik(...liste: SchuelerStatistikGesamt[]): StatistikGesamt {
	const s = new StatistikGesamt();
	for (const eintrag of liste) {
		s.schueler.add(eintrag);
	}
	return s;
}

beforeAll(() => {
	new JsonCoreTypeReaderStatic().readAll();
});

describe("getAbiturienten", () => {

	test("liefert nur Schüler mit einer nicht leeren Liste von Abiturfächern", () => {
		const ergebnis = getAbiturienten(statistik(
			schueler(1, null),
			schueler(2, []),
			schueler(3, ["D", "M", "E", "GE"])
		));
		expect(ergebnis.map(s => s.id)).toEqual([3]);
	});

	test("liefert eine leere Liste, wenn keine Abiturdaten vorliegen", () => {
		expect(getAbiturienten(statistik(schueler(1, null)))).toEqual([]);
	});

});

describe("getAbiturSummen", () => {

	test("zählt zugelassen, bestanden und zurückgetreten unabhängig voneinander", () => {
		const summen = getAbiturSummen([
			schueler(1, ["D", "M", "E", "GE"], { istZugelassen: true, hatBestanden: true }),
			schueler(2, ["D", "M", "E", "GE"], { istZugelassen: true, hatBestanden: false }),
			schueler(3, ["D", "M", "E", "GE"], { istZurueckgetreten: true }),
			schueler(4, ["D", "M", "E", "GE"]),
		]);
		expect(summen).toEqual({ zugelassen: 2, bestanden: 1, zurueckgetreten: 1 });
	});

});

describe("getAbiturFaecherMatrix", () => {

	test("ordnet Fach 1 und 2 dem LK, Fach 3 bis 5 den Spalten AB3 bis AB5 zu und summiert gesamt", () => {
		const matrix = getAbiturFaecherMatrix([
			schueler(1, ["M", "D", "E", "GE"]),
			schueler(2, ["D", "E", "M", "BI", "GE"]),
		], 2025);
		expect(matrix.mitAB5).toBe(true);
		const zeile = (kuerzel: string) => matrix.zeilen.find(z => z.kuerzel === kuerzel);
		expect(zeile("D")).toMatchObject({ lk: 2, ab3: 0, ab4: 0, ab5: 0, gesamt: 2 });
		expect(zeile("M")).toMatchObject({ lk: 1, ab3: 1, ab4: 0, ab5: 0, gesamt: 2 });
		expect(zeile("E")).toMatchObject({ lk: 1, ab3: 1, ab4: 0, ab5: 0, gesamt: 2 });
		expect(zeile("GE")).toMatchObject({ lk: 0, ab3: 0, ab4: 1, ab5: 1, gesamt: 2 });
		expect(zeile("BI")).toMatchObject({ lk: 0, ab3: 0, ab4: 1, ab5: 0, gesamt: 1 });
	});

	test("ohne fünftes Abiturfach entfällt die Spalte AB5", () => {
		expect(getAbiturFaecherMatrix([schueler(1, ["D", "M", "E", "GE"])], 2025).mitAB5).toBe(false);
	});

	test("sortiert die Fächer nach dem Core-Type Fach und ergänzt die Bezeichnung", () => {
		const matrix = getAbiturFaecherMatrix([schueler(1, ["M", "GE", "D", "BI"])], 2025);
		expect(matrix.zeilen.map(z => z.kuerzel)).toEqual(["BI", "D", "GE", "M"]);
		expect(matrix.zeilen.find(z => z.kuerzel === "D")?.text).toBe("Deutsch");
	});

	test("verwendet die Fachbezeichnung des Schuljahres der Statistik", () => {
		const faecher = ["PA", "D", "M", "E"];
		expect(getAbiturFaecherMatrix([schueler(1, faecher)], 2022).zeilen.find(z => z.kuerzel === "PA")?.text).toBe("Pädagogik / Erziehungswissenschaft");
		expect(getAbiturFaecherMatrix([schueler(1, faecher)], 2023).zeilen.find(z => z.kuerzel === "PA")?.text).toBe("Pädagogik/ Erziehungswissenschaft");
	});

	test("Kürzel, die der Core-Type Fach nicht kennt, stehen am Ende", () => {
		const matrix = getAbiturFaecherMatrix([schueler(1, ["XYZ", "D", "M", "E"])], 2025);
		expect(matrix.zeilen.map(z => z.kuerzel)).toEqual(["D", "E", "M", "XYZ"]);
		expect(matrix.zeilen.at(-1)?.text).toBe("unbekanntes Fach");
	});

});

describe("getAbiturNotenHaeufigkeit", () => {

	test("zählt jede vorkommende Note, aufsteigend sortiert, Schüler ohne Note am Ende", () => {
		const liste = getAbiturNotenHaeufigkeit([
			schueler(1, ["D", "M", "E", "GE"], { note: "2.3" }),
			schueler(2, ["D", "M", "E", "GE"], { note: "1.0" }),
			schueler(3, ["D", "M", "E", "GE"], { note: "2.3" }),
			schueler(4, ["D", "M", "E", "GE"], { note: null }),
			schueler(5, ["D", "M", "E", "GE"], { note: "" }),
		]);
		expect(liste).toEqual([
			{ note: "1.0", anzahl: 1 },
			{ note: "2.3", anzahl: 2 },
			{ note: null, anzahl: 2 },
		]);
	});

	test("ohne Schüler ohne Note gibt es keine Zeile für fehlende Noten", () => {
		expect(getAbiturNotenHaeufigkeit([schueler(1, ["D", "M", "E", "GE"], { note: "3.1" })])).toEqual([{ note: "3.1", anzahl: 1 }]);
	});

});

describe("getAbiturNote", () => {

	test("liefert die Note und null, wenn keine Note vorliegt oder sie leer ist", () => {
		expect(getAbiturNote(schueler(1, ["D", "M", "E", "GE"], { note: "1.8" }))).toBe("1.8");
		expect(getAbiturNote(schueler(2, ["D", "M", "E", "GE"], { note: null }))).toBeNull();
		expect(getAbiturNote(schueler(3, ["D", "M", "E", "GE"], { note: "" }))).toBeNull();
		expect(getAbiturNote(schueler(4, ["D", "M", "E", "GE"], { note: "  " }))).toBeNull();
		expect(getAbiturNote(schueler(5, null))).toBeNull();
	});

});

describe("sortAbiturienten", () => {

	test("sortiert nach Nachname und Vorname, Schüler ohne Listeneintrag am Ende", () => {
		const map = new Map<number, SchuelerListeEintrag>();
		map.set(1, Object.assign(new SchuelerListeEintrag(), { id: 1, nachname: "Zander", vorname: "Anna" }));
		map.set(2, Object.assign(new SchuelerListeEintrag(), { id: 2, nachname: "Ähler", vorname: "Bert" }));
		map.set(3, Object.assign(new SchuelerListeEintrag(), { id: 3, nachname: "Ähler", vorname: "Anton" }));
		const liste = sortAbiturienten([schueler(4, ["D"]), schueler(1, ["D"]), schueler(2, ["D"]), schueler(3, ["D"])], map);
		expect(liste.map(s => s.id)).toEqual([3, 2, 1, 4]);
	});

});
