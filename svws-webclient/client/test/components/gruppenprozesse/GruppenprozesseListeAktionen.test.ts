import { beforeEach, describe, expect, test, vi } from "vitest";

import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";

import { getActions, getChangesText } from "~/components/gruppenprozesse/GruppenprozesseListeAktionen";
import { GruppenprozessListe } from "~/states/GruppenprozessListe";

vi.mock("@ui/states/ApiStatusState", () => ({ useApiStatusState: () => ({ call: async (f: () => Promise<void>) => await f() }) }));

interface Eintrag {
	idLehrer: number;
	idGrund: number;
}

describe("GruppenprozesseListeAktionen", () => {

	/** Lehrer 1 hat die Gründe 10 und 11, Lehrer 2 hat den Grund 10 */
	let liste: GruppenprozessListe<Eintrag>;

	const getRow = (idKatalog: number) => liste.rows.find(row => row.idKatalog === idKatalog)!;

	beforeEach(() => {
		const data = new Map<number, List<Eintrag>>([
			[1, ArrayList.of<Eintrag>({ idLehrer: 1, idGrund: 10 }, { idLehrer: 1, idGrund: 11 })],
			[2, ArrayList.of<Eintrag>({ idLehrer: 2, idGrund: 10 })],
		]);
		liste = new GruppenprozessListe<Eintrag>({
			bezeichnung: "Gründe",
			data: () => data,
			commit: () => {},
			getIdDatensatz: e => e.idLehrer,
			getIdKatalog: e => e.idGrund,
			getText: id => "Grund " + id,
			defaultValues: {},
			bezeichnungDatensatz: id => "Lehrer " + id,
			remove: vi.fn(),
			create: vi.fn(),
		});
	});

	test("ohne ausstehende Änderung ist der Text leer", () => {
		expect(getChangesText(liste, getRow(10))).toBe("");
	});

	test("der Text nennt die Anzahl der betroffenen Datensätze", () => {
		liste.add(11);
		liste.remove(10);
		expect(getChangesText(liste, getRow(11))).toBe("Wird ergänzt (1)");
		expect(getChangesText(liste, getRow(10))).toBe("Wird entfernt (2)");
	});

	test("ohne ausstehende Änderung kann ergänzt und entfernt werden, das Ergänzen nur bei fehlenden Datensätzen", () => {
		const actions10 = getActions(liste, getRow(10));
		const actions11 = getActions(liste, getRow(11));
		expect(actions10.map(a => [a.label, a.disabled])).toEqual([["Bei allen ergänzen", true], ["Bei allen entfernen", undefined]]);
		expect(actions11[0].disabled).toBe(false);
	});

	test("die Aktionen merken die Änderung vor und nehmen sie wieder zurück", () => {
		getActions(liste, getRow(11))[0].action();
		expect(liste.getPendingType(11)).toBe("add");
		const actions = getActions(liste, getRow(11));
		expect(actions.map(a => a.label)).toEqual(["Änderung zurücknehmen"]);
		actions[0].action();
		expect(liste.getPendingType(11)).toBeNull();
		getActions(liste, getRow(10))[1].action();
		expect(liste.getPendingType(10)).toBe("remove");
	});

});
