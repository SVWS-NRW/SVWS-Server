import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { Schueler } from "@core/asd/data/schueler/Schueler";
import { SchuelerStatus } from "@core/asd/types/schueler/SchuelerStatus";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { KursSchuelerZuordnung } from "@core/core/data/kurse/KursSchuelerZuordnung";
import { KursSchuelerZuordnungEintrag } from "@core/core/data/kurse/KursSchuelerZuordnungEintrag";
import type { KursSchuelerZuordnungRequest } from "@core/core/data/kurse/KursSchuelerZuordnungRequest";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ArrayList } from "@core/java/util/ArrayList";

import { configStateImpl } from "~/states/ConfigStateImpl";
import { KursSchuelerZuordnungState } from "~/states/kurse/KursSchuelerZuordnungState";

const server = vi.hoisted(() => ({
	getKursSchuelerZuordnung: vi.fn(),
	assignKursSchueler: vi.fn(),
	removeKursSchueler: vi.fn(),
	setKursSchuelerKursart: vi.fn(),
	getKurs: vi.fn(),
}));
const kompetenzen = vi.hoisted(() => ({ value: new Set<unknown>() }));

vi.mock("~/router/Api", () => ({ api: { server, schema: "test" } }));
vi.mock("~/states/SchuleStateImpl", () => ({ schuleStateImpl: { schuljahr: 2025 } }));
vi.mock("@ui/states/BenutzerState", () => ({
	useBenutzerState: () => ({ benutzerHatKompetenz: (k: unknown) => kompetenzen.value.has(k) }),
}));

/** Erzeugt einen Eintrag der Schülerzuordnung */
function createEintrag(idSchueler: number, nachname: string, status: SchuelerStatus, klasse: string, jahrgang: string): KursSchuelerZuordnungEintrag {
	return Object.assign(new KursSchuelerZuordnungEintrag(), { idSchueler, nachname, vorname: "Vorname", status: status.daten(2025)!.id, klasse, jahrgang });
}

/** Erzeugt die Schülerzuordnung zu Kurs 1 */
function createZuordnung(schueler: KursSchuelerZuordnungEintrag[], kandidaten: KursSchuelerZuordnungEintrag[]): KursSchuelerZuordnung {
	return Object.assign(new KursSchuelerZuordnung(), { idKurs: 1, schueler: ArrayList.of(...schueler), kandidaten: ArrayList.of(...kandidaten) });
}

describe("KursSchuelerZuordnungState", () => {

	const kurs = Object.assign(new KursDaten(), { id: 1 });
	const updateEntry = vi.fn((id: number, update: (entry: KursDaten) => void) => update(kurs));
	let state: KursSchuelerZuordnungState;

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(async () => {
		vi.clearAllMocks();
		kompetenzen.value = new Set();
		state = new KursSchuelerZuordnungState({ onSelect: () => () => undefined, getEntry: () => kurs, updateEntry });
		for (const setting of ["kurswechsel", "nurMitFachwahl", "sperreBeiErfasstenDaten"] as const) {
			await state.setSetting(setting, true);
		}
		state.setDaten(createZuordnung([createEintrag(100, "Im Kurs", SchuelerStatus.AKTIV, "9a", "09")], [
			createEintrag(101, "Albers", SchuelerStatus.AKTIV, "9a", "09"),
			createEintrag(102, "Bauer", SchuelerStatus.EXTERN, "9b", "09"),
			createEintrag(103, "Cramer", SchuelerStatus.ABGANG, "9a", "09"),
			createEintrag(104, "Albrecht", SchuelerStatus.AKTIV, "10a", "10"),
		]));
		updateEntry.mockClear();
	});

	test("die Schüler, die nicht im Kurs sind, werden standardmäßig auf aktive und externe Schüler gefiltert", () => {
		expect(state.kandidaten.map(e => e.idSchueler)).toEqual([101, 102, 104]);
		state.statusFilter.setValues([SchuelerStatus.ABGANG]);
		expect(state.kandidaten.map(e => e.idSchueler)).toEqual([103]);
	});

	test("die Schüler, die nicht im Kurs sind, lassen sich nach Name, Klassen und Jahrgängen filtern", () => {
		expect(state.klassen).toEqual(["9a", "9b", "10a"]);
		expect(state.jahrgaenge).toEqual(["09", "10"]);
		state.setFilter({ search: "alb" });
		expect(state.kandidaten.map(e => e.idSchueler)).toEqual([101, 104]);
		state.setFilter({ jahrgaenge: ["09"] });
		expect(state.kandidaten.map(e => e.idSchueler)).toEqual([101]);
		state.setFilter({ search: "", jahrgaenge: [], klassen: ["9b", "10a"] });
		expect(state.kandidaten.map(e => e.idSchueler)).toEqual([102, 104]);
		state.setFilter({ jahrgaenge: ["09", "10"] });
		expect(state.kandidaten.map(e => e.idSchueler)).toEqual([102, 104]);
	});

	test("der Filter „ohne Kurszuordnung“ zeigt nur Schüler, die im Fach keinem anderen Kurs zugeordnet sind", () => {
		state.setDaten(createZuordnung([], [
			Object.assign(createEintrag(101, "Albers", SchuelerStatus.AKTIV, "9a", "09"), { andererKurs: "M-G1" }),
			Object.assign(createEintrag(102, "Bauer", SchuelerStatus.AKTIV, "9a", "09"), { hatFachOhneKurs: true }),
			createEintrag(103, "Cramer", SchuelerStatus.AKTIV, "9a", "09"),
		]));
		expect(state.filter.onlyWithoutKurszuordnung).toBe(false);
		expect(state.kandidaten.map(e => e.idSchueler)).toEqual([101, 102, 103]);
		state.setFilter({ onlyWithoutKurszuordnung: true });
		expect(state.kandidaten.map(e => e.idSchueler)).toEqual([102, 103]);
	});

	test("der Filter „nur mit passender Fachwahl“ wirkt nur in der gymnasialen Oberstufe", () => {
		const entries = [
			Object.assign(createEintrag(101, "Albers", SchuelerStatus.AKTIV, "EF", "EF"), { hatFachwahl: true }),
			Object.assign(createEintrag(102, "Bauer", SchuelerStatus.AKTIV, "EF", "EF"), { hatFachwahl: false }),
		];
		state.setDaten(Object.assign(createZuordnung([], entries), { istGost: true }));
		expect(state.filter.onlyWithFachwahl).toBe(false);
		expect(state.kandidaten.map(e => e.idSchueler)).toEqual([101, 102]);
		state.setFilter({ onlyWithFachwahl: true });
		expect(state.kandidaten.map(e => e.idSchueler)).toEqual([101]);

		state.setDaten(createZuordnung([], [createEintrag(103, "Cramer", SchuelerStatus.AKTIV, "9a", "09")]));
		expect(state.kandidaten.map(e => e.idSchueler)).toEqual([103]);
	});

	test("die Hinweise zu einem Schüler, der nicht im Kurs ist, kommen in fester Reihenfolge, jeweils mit Erklärung, nur die fehlende Fachwahl ist eine Warnung", () => {
		const entry = Object.assign(createEintrag(101, "Albers", SchuelerStatus.AKTIV, "EF", "EF"), { andererKurs: "M-G1", kursartVorjahr: "E", hatFachwahl: false });
		expect(state.getHinweise(entry)).toEqual([
			{ text: "M-G1", description: "Im Fach bereits im Kurs M-G1.", isWarning: false },
			{ text: "Vorjahr E", description: "Die Kursart im Vorjahr war E.", isWarning: false },
			{ text: "Keine passende Fachwahl", description: "In der Laufbahnplanung ist das Fach im Halbjahr nicht oder nicht passend zur Kursart gewählt.",
				isWarning: true },
		]);
		expect(state.getHinweise(Object.assign(createEintrag(102, "Bauer", SchuelerStatus.AKTIV, "EF", "EF"), { hatFachOhneKurs: true })))
			.toEqual([{ text: "ohne Kurs", description: "Das Fach ist ohne Kurs in den Leistungsdaten eingetragen.", isWarning: false }]);
		expect(state.getHinweise(createEintrag(103, "Cramer", SchuelerStatus.AKTIV, "EF", "EF"))).toEqual([]);
	});

	test("beim Zurücksetzen werden die Filter zurückgesetzt", () => {
		state.setFilter({ search: "x", klassen: ["9b"], jahrgaenge: ["09"], onlyWithoutKurszuordnung: true, onlyWithFachwahl: true });
		state.statusFilter.setValues([SchuelerStatus.ABGANG]);
		state.reset();
		expect(state.filter).toEqual({ search: "", klassen: [], jahrgaenge: [], onlyWithoutKurszuordnung: false, onlyWithFachwahl: false });
		expect([...state.statusFilter.values]).toEqual([SchuelerStatus.AKTIV, SchuelerStatus.EXTERN]);
	});

	test("die Einstellungen der Sitzung werden mit der Anfrage gesendet", async () => {
		server.assignKursSchueler.mockResolvedValue(createZuordnung([], []));
		server.getKurs.mockResolvedValue(Object.assign(new KursDaten(), { id: 1 }));
		await state.setSetting("kurswechsel", false);
		await state.setSetting("sperreBeiErfasstenDaten", false);

		await state.assign([101, 102]);

		const request = server.assignKursSchueler.mock.calls[0][0] as KursSchuelerZuordnungRequest;
		expect([...request.idsSchueler]).toEqual([101, 102]);
		expect(request.kurswechsel).toBe(false);
		expect(request.nurMitFachwahl).toBe(true);
		expect(request.sperreBeiErfasstenDaten).toBe(false);
		expect(server.assignKursSchueler).toHaveBeenCalledWith(request, "test", 1);
		expect(configStateImpl.nonPersistentConfig.getValue("kurse.schuelerzuordnung.kurswechsel")).toBe("false");
	});

	test.each([
		["Zuordnen", () => state.assign([101]), server.assignKursSchueler],
		["Entfernen", () => state.remove([100]), server.removeKursSchueler],
	])("nach dem %s werden die neue Zuordnung und die Schüler im Eintrag der Kursliste übernommen", async (_, action, endpoint) => {
		const updated = createZuordnung([createEintrag(101, "Albers", SchuelerStatus.AKTIV, "9a", "09")], []);
		const schuelerKurs = ArrayList.of(Object.assign(new Schueler(), { id: 101 }));
		endpoint.mockResolvedValue(updated);
		server.getKurs.mockResolvedValue(Object.assign(new KursDaten(), { id: 1, schueler: schuelerKurs }));

		await action();

		expect(state.daten).toBe(updated);
		expect(updateEntry).toHaveBeenCalledWith(1, expect.any(Function));
		expect(kurs.schueler).toBe(schuelerKurs);
	});

	test("beim Setzen der Kursart wird die Kursart gesendet und die Zuordnung übernommen", async () => {
		const updated = createZuordnung([], []);
		server.setKursSchuelerKursart.mockResolvedValue(updated);

		await state.setKursart([100], "E");

		const request = server.setKursSchuelerKursart.mock.calls[0][0] as KursSchuelerZuordnungRequest;
		expect(request.kursart).toBe("E");
		expect([...request.idsSchueler]).toEqual([100]);
		expect(state.daten).toBe(updated);
		expect(server.getKurs).not.toHaveBeenCalled();
	});

	test.each([
		[true, true, true],
		[true, false, false],
		[false, true, false],
	])("Entfernen gesperrt bei erfassten Daten %s und Modus „Entfernen gesperrt“ %s → %s", async (hatErfassteDaten, sperre, expected) => {
		const entry = Object.assign(createEintrag(100, "Im Kurs", SchuelerStatus.AKTIV, "9a", "09"), { hatErfassteDaten });
		state.setDaten(createZuordnung([entry, createEintrag(105, "Frei", SchuelerStatus.AKTIV, "9a", "09")], []));
		await state.setSetting("sperreBeiErfasstenDaten", sperre);

		expect(state.isRemoveLocked(entry)).toBe(expected);
		expect(state.hasRemoveLocked([100, 105])).toBe(expected);
		expect(state.hasRemoveLocked([105])).toBe(false);
	});

	test.each([
		[true, false, true, true],
		[true, false, false, false],
		[true, true, true, false],
		[true, null, true, false],
		[false, false, true, false],
	])("Zuordnen gesperrt in der Oberstufe %s bei passender Fachwahl %s und Modus „Fachwahl: muss passen“ %s → %s",
		async (istGost, hatFachwahl, nurMitFachwahl, expected) => {
			const entry = Object.assign(createEintrag(101, "Albers", SchuelerStatus.AKTIV, "9a", "09"), { hatFachwahl });
			state.setDaten(Object.assign(createZuordnung([], [entry, createEintrag(105, "Frei", SchuelerStatus.AKTIV, "9a", "09")]), { istGost }));
			await state.setSetting("nurMitFachwahl", nurMitFachwahl);

			expect(state.isAssignLocked(entry)).toBe(expected);
			expect(state.hasAssignLocked([101, 105])).toBe(expected);
			expect(state.hasAssignLocked([105])).toBe(false);
		});

	test.each([
		[true, true, true, true],
		[true, false, true, false],
		[true, true, false, false],
		[false, true, true, false],
	])("Kurswechsel gesperrt bei erfassten Daten im anderen Kurs %s, Modus Kurswechsel %s und „Entfernen gesperrt“ %s → %s",
		async (hatErfassteDaten, kurswechsel, sperre, expected) => {
			const entry = Object.assign(createEintrag(101, "Albers", SchuelerStatus.AKTIV, "9a", "09"), { andererKurs: "M-G1", hatErfassteDaten });
			state.setDaten(createZuordnung([], [entry]));
			await state.setSetting("kurswechsel", kurswechsel);
			await state.setSetting("sperreBeiErfasstenDaten", sperre);

			expect(state.isKurswechselLocked(entry)).toBe(expected);
			expect(state.isAssignLocked(entry)).toBe(expected);
			expect(state.hasAssignLocked([101])).toBe(expected);
		});

	test("scheitert das Zuordnen, so bleibt die Zuordnung unverändert", async () => {
		const before = state.daten;
		server.assignKursSchueler.mockRejectedValue(new Error("409"));

		await expect(state.assign([101])).rejects.toThrow("409");

		expect(state.daten).toBe(before);
		expect(updateEntry).not.toHaveBeenCalled();
	});

	test.each([
		[[BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN, BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN], true],
		[[BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN, BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN], true],
		[[BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN], false],
		[[BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN], false],
	])("Ändern erfordert die Kompetenzen für Unterrichtsverteilung und Leistungsdaten: %s → %s", (list, expected) => {
		kompetenzen.value = new Set(list);
		expect(state.hatKompetenzUpdate).toBe(expected);
	});

});
