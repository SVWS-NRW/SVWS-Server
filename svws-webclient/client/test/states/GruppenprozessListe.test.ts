import { beforeEach, describe, expect, test, vi } from "vitest";
import { shallowRef } from "vue";

import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";

import { GruppenprozessListe } from "~/states/GruppenprozessListe";

vi.mock("@ui/states/ApiStatusState", () => ({ useApiStatusState: () => ({ call: async (f: () => Promise<void>) => await f() }) }));

interface Eintrag {
	id: number;
	idLehrer: number;
	idGrund: number | null;
	anzahl: number;
}

describe("GruppenprozessListe", () => {

	/** Lehrer 1 hat die Gründe 10 (2 Stunden) und 11, Lehrer 2 hat den Grund 10 (3 Stunden), Lehrer 3 hat nur einen Eintrag ohne Grund */
	const data = shallowRef(new Map<number, List<Eintrag>>());
	const remove = vi.fn();
	const patch = vi.fn();
	const create = vi.fn();
	let liste: GruppenprozessListe<Eintrag, "anzahl">;

	beforeEach(() => {
		vi.resetAllMocks();
		data.value = new Map([
			[1, ArrayList.of<Eintrag>({ id: 100, idLehrer: 1, idGrund: 10, anzahl: 2 }, { id: 101, idLehrer: 1, idGrund: 11, anzahl: 5 })],
			[2, ArrayList.of<Eintrag>({ id: 200, idLehrer: 2, idGrund: 10, anzahl: 3 })],
			[3, ArrayList.of<Eintrag>({ id: 300, idLehrer: 3, idGrund: null, anzahl: 1 })],
		]);
		liste = new GruppenprozessListe<Eintrag, "anzahl">({
			bezeichnung: "Gründe",
			data: () => data.value,
			commit: () => {
				data.value = new Map(data.value);
			},
			getIdDatensatz: e => e.idLehrer,
			getIdKatalog: e => e.idGrund,
			getText: id => "Grund " + id,
			defaultValues: { anzahl: 1 },
			bezeichnungDatensatz: id => "Lehrer " + id,
			validateValues: values => ((values.anzahl ?? 0) < 0) ? "negativ" : null,
			remove, patch, create,
		});
	});

	test("je vorkommendem Katalogwert gibt es eine Zeile mit den betroffenen Datensätzen", () => {
		expect(liste.count).toBe(3);
		expect(liste.rows.map(row => [row.text, row.idsPresent, row.idsMissing])).toEqual([["Grund 10", [1, 2], [3]], ["Grund 11", [1], [2, 3]]]);
		expect(liste.hasPending).toBe(false);
	});

	test("Ergänzen gilt nur für Datensätze ohne den Katalogwert, auch die geänderten Stunden", async () => {
		liste.add(10);
		expect(liste.getValue(10, "anzahl")).toBe(1);
		liste.setValue(10, "anzahl", 4);
		create.mockResolvedValue([{ id: 301, idLehrer: 3, idGrund: 10, anzahl: 4 }]);
		await liste.patchMultiple();
		expect(create).toHaveBeenCalledExactlyOnceWith([{ idDatensatz: 3, idKatalog: 10, values: { anzahl: 4 } }]);
		expect(patch).not.toHaveBeenCalled();
		expect(remove).not.toHaveBeenCalled();
		expect(liste.rows[0].idsPresent).toEqual([1, 2, 3]);
		expect(liste.hasPending).toBe(false);
	});

	test("ein neuer Katalogwert erscheint als Zeile und verschwindet beim Entfernen wieder, ohne dass etwas aussteht", () => {
		liste.add(12);
		expect(liste.rows.map(row => row.idKatalog)).toEqual([10, 11, 12]);
		expect(liste.getPendingType(12)).toBe("add");
		liste.remove(12);
		expect(liste.rows.map(row => row.idKatalog)).toEqual([10, 11]);
		expect(liste.hasPending).toBe(false);
	});

	test("ist der Katalogwert bei allen vorhanden, so merkt das Ergänzen nichts vor", () => {
		data.value = new Map([[1, ArrayList.of<Eintrag>({ id: 100, idLehrer: 1, idGrund: 10, anzahl: 2 })]]);
		liste.add(10);
		expect(liste.hasPending).toBe(false);
	});

	test("Entfernen löscht alle Einträge mit dem Katalogwert, Werte lassen sich dann nicht ändern", async () => {
		liste.remove(10);
		expect(() => liste.setValue(10, "anzahl", 1)).toThrow();
		await liste.patchMultiple();
		expect(remove.mock.calls[0][0].map((eintrag: Eintrag) => eintrag.id)).toEqual([100, 200]);
		expect(liste.rows.map(row => row.idKatalog)).toEqual([11]);
	});

	test("Stunden ändern gilt für alle, die den Katalogwert haben; verschiedene Werte werden als null geliefert", async () => {
		expect(liste.getValue(10, "anzahl")).toBeNull();
		expect(liste.getValue(11, "anzahl")).toBe(5);
		liste.setValue(10, "anzahl", 0);
		expect(liste.getValue(10, "anzahl")).toBe(0);
		await liste.patchMultiple();
		expect(patch.mock.calls[0][0].map(({ eintrag, values }: { eintrag: Eintrag, values: Partial<Eintrag> }) => [eintrag.id, values])).toEqual([[100, { anzahl: 0 }], [200, { anzahl: 0 }]]);
		expect(liste.getValue(10, "anzahl")).toBe(0);
		expect(create).not.toHaveBeenCalled();
	});

	test("eine geleerte Eingabe nimmt die Änderung zurück, wenn die Einträge verschiedene Werte haben, und fehlt ansonsten", () => {
		liste.setValue(10, "anzahl", 4);
		liste.setValue(10, "anzahl", null);
		expect(liste.hasPending).toBe(false);
		liste.setValue(11, "anzahl", null);
		expect(liste.getPendingType(11)).toBe("patch");
		expect(liste.getValue(11, "anzahl")).toBeNull();
	});

	test("unzulässige Werte sperren das Speichern mit einem Hinweis", async () => {
		liste.setValue(10, "anzahl", -1);
		expect(liste.hatBlockierendeFehler()).toBe(true);
		expect(liste.patchHinweise).toEqual(["Gründe - Grund 10: negativ"]);
		await expect(liste.patchMultiple()).rejects.toThrow();
		expect(patch).not.toHaveBeenCalled();
		liste.removePending(10);
		expect(liste.hatBlockierendeFehler()).toBe(false);
	});

	test("nach einem Fehler bleibt alles vorgemerkt, die Wiederholung sendet nur, was noch fehlt", async () => {
		liste.remove(11);
		liste.add(12);
		create.mockRejectedValueOnce(new Error("Fehler")).mockResolvedValue([]);
		await expect(liste.patchMultiple()).rejects.toThrow("Fehler");
		expect(liste.hasPending).toBe(true);
		await liste.patchMultiple();
		expect(remove).toHaveBeenCalledOnce();
		expect(create).toHaveBeenCalledTimes(2);
		expect(liste.hasPending).toBe(false);
	});

	test("die Zusammenfassung nennt ergänzte, entfernte und geänderte Katalogwerte je Art in der Reihenfolge der Katalogwerte", () => {
		expect(liste.pendingSummary).toEqual([]);
		liste.add(13);
		liste.add(12);
		liste.remove(11);
		liste.setValue(10, "anzahl", 4);
		expect(liste.pendingSummary).toEqual(["Gründe hinzufügen: Grund 12, Grund 13", "Gründe entfernen: Grund 11", "Gründe ändern: Grund 10"]);
	});

	test("es werden höchstens zehn Namen genannt", () => {
		expect(liste.getBezeichnungen([1, 2])).toBe("Lehrer 1; Lehrer 2");
		expect(liste.getBezeichnungen(Array.from({ length: 12 }, (_, i) => i))).toMatch(/Lehrer 9 und 2 weitere$/);
	});

});
