import { beforeEach, describe, expect, test, vi } from "vitest";

import { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { LehrerUnterrichtsfach } from "@core/core/data/lehrer/LehrerUnterrichtsfach";
import { ArrayList } from "@core/java/util/ArrayList";

import { GenericGruppenprozessState } from "~/states/GenericGruppenprozessState";
import { LehrerUnterrichtsfaecherBereich } from "~/states/lehrer/LehrerUnterrichtsfaecherBereich";

const server = vi.hoisted(() => ({
	getLehrerUnterrichtsfaecherMultiple: vi.fn(),
	addLehrerUnterrichtsfaecher: vi.fn(),
	patchLehrerUnterrichtsfaecher: vi.fn(),
	deleteLehrerUnterrichtsfaecher: vi.fn(),
}));

vi.mock("~/router/Api", () => ({ api: { server, schema: "test" } }));
vi.mock("@ui/states/ApiStatusState", () => ({ useApiStatusState: () => ({ call: async (f: () => Promise<void>) => await f() }) }));
vi.mock("@ui/states/BenutzerState", () => ({ useBenutzerState: () => ({ benutzerHatKompetenz: () => true }) }));
vi.mock("@ui/states/kataloge/FaecherState", () => ({
	useFaecherState: () => ({ faecher: { byId: new Map([[10, { kuerzel: "D", bezeichnung: "Deutsch" }], [11, { kuerzel: "M", bezeichnung: "Mathematik" }]]) } }),
}));

/** Erzeugt ein Unterrichtsfach */
function fach(id: number, idLehrer: number, idFach: number, werte: Partial<LehrerUnterrichtsfach> = {}): LehrerUnterrichtsfach {
	return Object.assign(new LehrerUnterrichtsfach(), { id, idLehrer, idFach, ...werte });
}

describe("LehrerUnterrichtsfaecherBereich", () => {

	let state: GenericGruppenprozessState<LehrerListeEintrag>;

	beforeEach(() => {
		vi.resetAllMocks();
		// Deutsch haben die Lehrer 1 und 2 (verschiedene Werte bei Sek II), Mathematik nur Lehrer 1, Lehrer 3 hat kein Fach
		server.getLehrerUnterrichtsfaecherMultiple.mockImplementation(async () => [
			fach(100, 1, 10, { istSek1: true, istSek2: true, bemerkung: "individuell" }), fach(101, 1, 11), fach(200, 2, 10, { istSek1: true })]);
	});

	/** Meldet den Bereich für die Lehrer mit den IDs 1, 2 und 3 an */
	async function registered(): Promise<LehrerUnterrichtsfaecherBereich> {
		state = new GenericGruppenprozessState<LehrerListeEintrag>({
			getEntry: id => Object.assign(new LehrerListeEintrag(), { id, nachname: "Nachname" + id, vorname: "Vorname" + id }),
			getMultiSelection: () => ArrayList.of(1, 2, 3),
			commit: vi.fn(),
		});
		return await state.register(LehrerUnterrichtsfaecherBereich.SCHLUESSEL, () => new LehrerUnterrichtsfaecherBereich());
	}

	/** Die Liste, die beim ersten Aufruf an eine Server-Methode übergeben wurde */
	function gesendet(mock: typeof server.addLehrerUnterrichtsfaecher): unknown[] {
		return [...mock.mock.calls[0][0]];
	}

	test("die Fächer werden in einem Aufruf geladen, auch Lehrer ohne Fach zählen mit", async () => {
		const { faecher } = await registered();
		expect(server.getLehrerUnterrichtsfaecherMultiple).toHaveBeenCalledOnce();
		expect(faecher.count).toBe(3);
		expect(faecher.rows.map(row => [row.text, row.idsPresent, row.idsMissing])).toEqual([["D - Deutsch", [1, 2], [3]], ["M - Mathematik", [1], [2, 3]]]);
		expect(faecher.getBezeichnungen([3])).toBe("Nachname3, Vorname3");
		expect(faecher.getValue(10, "istSek1")).toBe(true);
		expect(faecher.getValue(10, "istSek2")).toBeNull();
	});

	test("Ergänzen legt das Fach nur bei Lehrern an, denen es fehlt", async () => {
		const { faecher } = await registered();
		server.addLehrerUnterrichtsfaecher.mockResolvedValue([fach(201, 2, 11, { istSek1: true }), fach(301, 3, 11, { istSek1: true })]);
		faecher.add(11);
		faecher.setValue(11, "istSek1", true);
		await state.patchMultiple();
		expect(gesendet(server.addLehrerUnterrichtsfaecher)).toEqual([
			{ idLehrer: 2, idFach: 11, istSek1: true, istSek2: false }, { idLehrer: 3, idFach: 11, istSek1: true, istSek2: false }]);
		expect(server.patchLehrerUnterrichtsfaecher).not.toHaveBeenCalled();
		expect(faecher.rows.find(row => row.idKatalog === 11)?.idsMissing).toEqual([]);
		expect(state.hasPending).toBe(false);
	});

	test("Ändern sendet nur den geänderten Wert, die Bemerkung bleibt individuell", async () => {
		const bereich = await registered();
		bereich.faecher.setValue(10, "istSek2", true);
		await state.patchMultiple();
		expect(gesendet(server.patchLehrerUnterrichtsfaecher)).toEqual([{ id: 100, istSek2: true }, { id: 200, istSek2: true }]);
		expect(bereich.faecher.getValue(10, "istSek2")).toBe(true);
		expect(bereich.mapDaten.get(1)?.faecher.get(0).bemerkung).toBe("individuell");
	});

	test("ein zurückgenommener Wert verändert die Daten nicht, wenn ein anderer Wert gespeichert wird", async () => {
		const bereich = await registered();
		bereich.faecher.setValue(10, "istSek1", false);
		bereich.faecher.setValue(10, "istSek2", true);
		bereich.faecher.setValue(10, "istSek2", null);
		await state.patchMultiple();
		expect([1, 2].map(id => bereich.mapDaten.get(id)!.faecher.get(0)).map(f => [f.istSek1, f.istSek2])).toEqual([[false, true], [false, false]]);
	});

	test("Entfernen löscht das Fach bei allen Lehrern, die es haben", async () => {
		const { faecher } = await registered();
		faecher.remove(10);
		await state.patchMultiple();
		expect(gesendet(server.deleteLehrerUnterrichtsfaecher)).toEqual([100, 200]);
		expect(faecher.rows.map(row => row.idKatalog)).toEqual([11]);
	});

	test("bei einem Fehler bleiben die ausstehenden Änderungen und die Daten erhalten", async () => {
		const { faecher } = await registered();
		server.deleteLehrerUnterrichtsfaecher.mockRejectedValue(new Error("Fehler"));
		faecher.remove(10);
		await expect(state.patchMultiple()).rejects.toThrow("Fehler");
		expect(faecher.getPendingType(10)).toBe("remove");
		expect(faecher.rows).toHaveLength(2);
	});

});
