import { beforeEach, describe, expect, test, vi } from "vitest";

import { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { Schueler } from "@core/asd/data/schueler/Schueler";
import { ArrayList } from "@core/java/util/ArrayList";

import { KursFolgeaenderungenQuery } from "~/states/kurse/KursFolgeaenderungenQuery";

const server = vi.hoisted(() => ({ getKurseSchuelerMitDoppeltemFach: vi.fn() }));

vi.mock("~/router/Api", () => ({ api: { server, schema: "test" } }));
vi.mock("@ui/states/ApiStatusState", () => ({ useApiStatusState: () => ({ call: async <T>(f: () => Promise<T>) => await f() }) }));

/** Erzeugt einen Grundkurs im Fach 10 bei Lehrer 5 mit den angegebenen Schülern */
function kurs(id: number, idsSchueler: number[], werte: Partial<KursDaten> = {}): KursDaten {
	const schueler = ArrayList.of(...idsSchueler.map(idSchueler => Object.assign(new Schueler(), { id: idSchueler })));
	return Object.assign(new KursDaten(), { id, idFach: 10, kursartAllg: "GK", idLehrer: 5, schueler, ...werte });
}

describe("KursFolgeaenderungenQuery", () => {

	let query: KursFolgeaenderungenQuery;

	beforeEach(() => {
		vi.resetAllMocks();
		server.getKurseSchuelerMitDoppeltemFach.mockResolvedValue([]);
		query = new KursFolgeaenderungenQuery();
	});

	test.each([
		["ein Kurs ohne Schüler", kurs(1, []), { idFach: 11, kursartAllg: "LK", idLehrer: null, schulnummer: 123456 }],
		["unveränderte Werte", kurs(1, [100]), { idFach: 10, kursartAllg: "GK", idLehrer: 5, schulnummer: null }],
		["andere Attribute", kurs(1, [100]), { wochenstunden: 4 }],
	])("keine Abfrage: %s", async (_, daten, patch) => {
		await expect(query.confirm([daten], patch)).resolves.toBe(true);
		expect(query.info).toBeNull();
		expect(server.getKurseSchuelerMitDoppeltemFach).not.toHaveBeenCalled();
	});

	test("die Angaben enthalten nur Kurse mit Schülern und tatsächlicher Änderung, Schüler zählen einmal", async () => {
		const ergebnis = query.confirm([kurs(1, [100, 101]), kurs(2, [101, 102]), kurs(3, []), kurs(4, [103], { idLehrer: null })], { idLehrer: null });
		await vi.waitFor(() => expect(query.info).not.toBeNull());
		expect(query.info).toEqual({ attribute: ["Lehrkraft"], countKurse: 2, countSchueler: 3, isKursartChanged: false, schuelerDoppeltesFach: [] });
		query.reply(true);
		await expect(ergebnis).resolves.toBe(true);
		expect(query.info).toBeNull();
	});

	test("bei einem neuen Fach werden die Schüler genannt, die es doppelt haben; geprüft werden nur die geänderten Kurse", async () => {
		server.getKurseSchuelerMitDoppeltemFach.mockResolvedValue([Object.assign(new Schueler(), { nachname: "Muster", vorname: "Kim" })]);
		const ergebnis = query.confirm([kurs(1, [100]), kurs(2, [101], { idFach: 11 })], { idFach: 11, kursartAllg: "LK" });
		await vi.waitFor(() => expect(query.info).not.toBeNull());
		expect([...server.getKurseSchuelerMitDoppeltemFach.mock.calls[0][0]]).toEqual([1]);
		expect(server.getKurseSchuelerMitDoppeltemFach.mock.calls[0].slice(1)).toEqual(["test", 11]);
		expect(query.info).toEqual({ attribute: ["Fach", "Kursart"], countKurse: 2, countSchueler: 2, isKursartChanged: true, schuelerDoppeltesFach: ["Muster, Kim"] });
		query.reply(false);
		await expect(ergebnis).resolves.toBe(false);
	});

	test("auch eine geänderte Schulnummer wird in die Leistungsdaten übernommen", async () => {
		const ergebnis = query.confirm([kurs(1, [100]), kurs(2, [101], { schulnummer: 123456 })], { schulnummer: 123456 });
		await vi.waitFor(() => expect(query.info).toMatchObject({ attribute: ["Schulnummer"], countKurse: 1, countSchueler: 1 }));
		query.reply(true);
		await expect(ergebnis).resolves.toBe(true);
	});

	test("eine neue Abfrage bricht die offene ab", async () => {
		const erste = query.confirm([kurs(1, [100])], { idLehrer: 6 });
		await vi.waitFor(() => expect(query.info).not.toBeNull());
		await expect(query.confirm([], {})).resolves.toBe(true);
		await expect(erste).resolves.toBe(false);
	});

	test("wird sie während des Ladens abgebrochen, so öffnet sie sich nicht mehr", async () => {
		const ergebnis = query.confirm([kurs(1, [100])], { idFach: 11 });
		query.reply(false);
		await expect(ergebnis).resolves.toBe(false);
		expect(query.info).toBeNull();
	});

});
