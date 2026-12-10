import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { KursLehrer } from "@core/asd/data/kurse/KursLehrer";
import { LehrerPersonalabschnittsdaten } from "@core/asd/data/lehrer/LehrerPersonalabschnittsdaten";
import { LehrerPersonalabschnittsdatenAnrechnungsstunden } from "@core/asd/data/lehrer/LehrerPersonalabschnittsdatenAnrechnungsstunden";
import { Schueler } from "@core/asd/data/schueler/Schueler";
import { SchuelerLeistungsdaten } from "@core/asd/data/schueler/SchuelerLeistungsdaten";
import { Schulleitung } from "@core/asd/data/schule/Schulleitung";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { ZulaessigeKursart } from "@core/asd/types/kurse/ZulaessigeKursart";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";
import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { LehrerUnterrichtCreateRequest } from "@core/core/data/lehrer/LehrerUnterrichtCreateRequest";
import { LehrerUnterrichtCreateResponse } from "@core/core/data/lehrer/LehrerUnterrichtCreateResponse";
import { LehrerUnterrichtsdaten } from "@core/core/data/lehrer/LehrerUnterrichtsdaten";
import { SchuelerLernabschnittListeEintrag } from "@core/core/data/schueler/SchuelerLernabschnittListeEintrag";
import { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { Abteilung } from "@core/core/data/schule/Abteilung";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ArrayList } from "@core/java/util/ArrayList";

import { LehrerUnterrichtsdatenState } from "~/states/lehrer/LehrerUnterrichtsdatenState";

const server = vi.hoisted(() => ({
	getLehrerUnterrichtsdaten: vi.fn(),
	getListKlassenDatenBySchuljahresabschnitt: vi.fn(),
	getKurseFuerAbschnitt: vi.fn(),
	getSchuelerFuerAbschnitt: vi.fn(),
	checkLehrerUnterricht: vi.fn(),
	addLehrerUnterricht: vi.fn(),
	addKurs: vi.fn(),
}));
const kontext = vi.hoisted(() => ({
	schulform: null as unknown,
	kompetenzen: null as Set<unknown> | null,
	jahrgaenge: new Map<number, { sortierung: number }>(),
	faecher: [] as unknown[],
}));
const doRoute = vi.hoisted(() => vi.fn());

vi.mock("~/router/Api", () => ({ api: { server, schema: "test" } }));
vi.mock("~/states/kataloge/FaecherStateImpl", () => ({ faecherStateImpl: { init: vi.fn() } }));
vi.mock("~/states/kataloge/JahrgaengeStateImpl", () => ({ jahrgaengeStateImpl: { init: vi.fn() } }));
vi.mock("@ui/states/BenutzerState", () => ({
	useBenutzerState: () => ({ benutzerHatKompetenz: (k: unknown) => (kontext.kompetenzen === null) || kontext.kompetenzen.has(k) }),
}));
vi.mock("@ui/states/SchuleState", () => ({ useSchuleState: () => ({ schulform: kontext.schulform }) }));
vi.mock("@ui/states/AbschnittState", () => ({ useAbschnittState: () => ({ get: () => ({ schuljahr: 2025 }) }) }));
vi.mock("@ui/states/kataloge/JahrgaengeState", () => ({
	useJahrgaengeState: () => ({ jahrgaenge: { byId: kontext.jahrgaenge, list: [...kontext.jahrgaenge.values()] } }),
}));
vi.mock("@ui/states/kataloge/FaecherState", () => ({
	useFaecherState: () => ({ faecher: { list: kontext.faecher, byId: new Map((kontext.faecher as { id: number }[]).map(f => [f.id, f])) } }),
}));
vi.mock("~/router/RouteManager", () => ({ RouteManager: { doRoute } }));
vi.mock("~/router/apps/klassen/RouteKlassen", () => ({ routeKlassen: { getRoute: (params: object) => ({ name: "klassen", params }) } }));
vi.mock("~/router/apps/kurse/RouteKurse", () => ({ routeKurse: { getRoute: (params: object) => ({ name: "kurse", params }) } }));
vi.mock("~/router/apps/schueler/lernabschnitte/RouteSchuelerLernabschnittLeistungen", () => ({
	routeSchuelerLernabschnittLeistungen: { getRoute: (params: object) => ({ name: "leistungen", params }) },
}));

const ID_LEHRER = 5;
const ID_ANDERE_LEHRKRAFT = 7;
const ID_ABSCHNITT = 3;

function schueler(id: number): Schueler {
	return Object.assign(new Schueler(), { id, nachname: "N" + id, vorname: "V" + id });
}

function lernabschnitt(id: number, idSchueler: number, idKlasse: number): SchuelerLernabschnittListeEintrag {
	return Object.assign(new SchuelerLernabschnittListeEintrag(), { id, schuelerID: idSchueler, klassenID: idKlasse, wechselNr: 0, schuljahresabschnitt: ID_ABSCHNITT });
}

function leistung(id: number, idLernabschnitt: number, idFach: number, idLehrer: number, wochenstunden: number,
	weitere: Partial<SchuelerLeistungsdaten> = {}): SchuelerLeistungsdaten {
	return Object.assign(new SchuelerLeistungsdaten(), { id, lernabschnittID: idLernabschnitt, fachID: idFach, lehrerID: idLehrer, wochenstunden, kursart: "PUK", ...weitere });
}

function klasse(id: number, idsSchueler: number[], klassenleitungen: number[] = []): KlassenDaten {
	const k = Object.assign(new KlassenDaten(), { id, kuerzel: "K" + id, idSchuljahresabschnitt: ID_ABSCHNITT });
	idsSchueler.forEach(idSchueler => k.schueler.add(schueler(idSchueler)));
	klassenleitungen.forEach(idLehrer => k.klassenLeitungen.add(idLehrer));
	return k;
}

function kurs(id: number, idLehrer: number, wochenstundenLehrer: number, idsSchueler: number[], idsJahrgaenge: number[],
	weitere: { idLehrer: number, wochenstunden: number }[] = []): KursDaten {
	const k = Object.assign(new KursDaten(), { id, kuerzel: "Kurs" + id, idLehrer, wochenstunden: 3, wochenstundenLehrer, kursartAllg: "GK", idFach: 100 });
	idsSchueler.forEach(idSchueler => k.schueler.add(schueler(idSchueler)));
	idsJahrgaenge.forEach(idJahrgang => k.idJahrgaenge.add(idJahrgang));
	weitere.forEach(w => k.weitereLehrer.add(Object.assign(new KursLehrer(), { idKurs: id, idLehrer: w.idLehrer, wochenstundenLehrer: w.wochenstunden })));
	return k;
}

/**
 * Das Szenario aus Sicht der Lehrkraft 5:
 * - Klasse 20 (Schüler 1 bis 3): Fach 100 bei der Lehrkraft für Schüler 1 und 2 (3 bzw. 4 Stunden), Schüler 3 bei
 *   einer anderen Lehrkraft; Fach 600 als Zusatzkraft (2 Stunden) nur für Schüler 3.
 * - Klasse 21 mit Klassenleitung der Lehrkraft, ohne Unterricht.
 * - Kurs 30 mit Kursleitung (3 Stunden), Schüler 4 hat dort aber Leistungsdaten bei einer anderen Lehrkraft.
 * - Kurs 31 als weitere Lehrkraft (1 Stunde), Kurs 32 nur über Leistungsdaten der Lehrkraft (ohne Zuordnung im Kurs).
 */
function szenario(): LehrerUnterrichtsdaten {
	const daten = new LehrerUnterrichtsdaten();
	daten.idSchuljahresabschnitt = ID_ABSCHNITT;
	daten.idsLehrer.add(ID_LEHRER);
	daten.klassen.add(klasse(20, [1, 2, 3]));
	daten.klassen.add(klasse(21, [], [ID_LEHRER]));
	daten.kurse.add(kurs(30, ID_LEHRER, 3, [4], [1, 2]));
	daten.kurse.add(kurs(31, ID_ANDERE_LEHRKRAFT, 3, [2], [1], [{ idLehrer: ID_LEHRER, wochenstunden: 1 }]));
	daten.kurse.add(kurs(32, ID_ANDERE_LEHRKRAFT, 3, [1], [1]));
	[lernabschnitt(1001, 1, 20), lernabschnitt(1002, 2, 20), lernabschnitt(1003, 3, 20), lernabschnitt(1004, 4, 22)]
		.forEach(la => daten.lernabschnitte.add(la));
	[
		leistung(1, 1001, 100, ID_LEHRER, 3),
		leistung(2, 1002, 100, ID_LEHRER, 4),
		leistung(3, 1003, 100, ID_ANDERE_LEHRKRAFT, 4),
		leistung(4, 1003, 600, ID_ANDERE_LEHRKRAFT, 2, { zusatzkraftID: ID_LEHRER, zusatzkraftWochenstunden: 2 }),
		leistung(5, 1004, 100, ID_ANDERE_LEHRKRAFT, 3, { kursID: 30, kursart: "GK" }),
		leistung(6, 1002, 100, ID_ANDERE_LEHRKRAFT, 3, { kursID: 31, kursart: "GK" }),
		leistung(7, 1001, 100, ID_LEHRER, 3, { kursID: 32, kursart: "GK" }),
	].forEach(ld => daten.leistungsdaten.add(ld));
	daten.abteilungen.add(Object.assign(new Abteilung(), { id: 50, bezeichnung: "Unterstufe", idAbteilungsleiter: ID_LEHRER }));
	daten.schulleitung.add(Object.assign(new Schulleitung(), { id: 60, idLeitungsfunktion: 1, bezeichnung: "Schulleiter", idLehrer: ID_LEHRER }));
	return daten;
}

function anrechnung(anzahl: number): LehrerPersonalabschnittsdatenAnrechnungsstunden {
	return Object.assign(new LehrerPersonalabschnittsdatenAnrechnungsstunden(), { anzahl });
}

describe("LehrerUnterrichtsdatenState", () => {

	let state: LehrerUnterrichtsdatenState;

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(() => {
		vi.resetAllMocks();
		kontext.schulform = Schulform.GY;
		state = new LehrerUnterrichtsdatenState({ onSelect: () => () => undefined, getEntry: () => null, updateEntry: () => undefined }, () => ID_ABSCHNITT);
		state.setDaten(szenario());
	});

	test("lädt die Unterrichtsdaten der Lehrkraft im aktuellen Schuljahresabschnitt", async () => {
		server.getLehrerUnterrichtsdaten.mockResolvedValue(szenario());
		await state.ladeDaten(ID_LEHRER);
		expect(server.getLehrerUnterrichtsdaten).toHaveBeenCalledExactlyOnceWith("test", ID_LEHRER, ID_ABSCHNITT);
	});

	test("Klassenunterricht: eine Zeile je Klasse, Fach und Kursart, erst Fachlehrer, dann Zusatzkraft", () => {
		const rows = state.klassenunterricht;
		expect(rows.map(z => [z.klasse.id, z.idFach, z.kursart, z.istZusatzkraft])).toEqual([[20, 100, "PUK", false], [20, 600, "PUK", true]]);
	});

	test("Klassenunterricht: Wochenstunden sind das Maximum, bei der Zusatzkraft das der Zusatzkraft-Stunden", () => {
		expect(state.klassenunterricht.map(z => z.wochenstunden)).toEqual([4, 2]);
	});

	test("Klassenunterricht: Schüler mit Leistungsdaten, bei anderer Lehrkraft und ohne Leistungsdaten im Fach", () => {
		const [fach100, fach600] = state.klassenunterricht;
		expect(fach100.schuelerMitLeistungsdaten.map(s => s.schueler.id)).toEqual([1, 2]);
		expect(fach100.schuelerAndereLehrkraft.map(s => s.schueler.id)).toEqual([3]);
		expect(fach100.schuelerOhneLeistungsdaten).toEqual([]);
		expect(fach100.schuelerMitLeistungsdaten[0].lernabschnitt?.id).toBe(1001);
		expect(fach100.schuelerMitLeistungsdaten[0].leistungsdaten?.id).toBe(1);
		expect(fach600.schuelerMitLeistungsdaten.map(s => s.schueler.id)).toEqual([3]);
		expect(fach600.schuelerOhneLeistungsdaten.map(s => s.schueler.id)).toEqual([1, 2]);
	});

	test("Klassenunterricht: Hinweis nur, wenn Klassenschüler keine Leistungsdaten im Fach haben", () => {
		const [fach100, fach600] = state.klassenunterricht;
		expect(fach100.validation.hasFehler).toBe(false);
		expect(fach600.validation.hasFehler).toBe(true);
		expect(fach600.validation.fehlerart).toBe(ValidatorFehlerart.HINWEIS);
	});

	test("Klassenunterricht: Hinweis auf eine vorhandene Kursart, die im Schuljahr an der Schulform nicht zulässig ist", () => {
		kontext.schulform = Schulform.WB;
		state.setDaten(szenario());
		const [fach100] = state.klassenunterricht;
		expect(fach100.kursart).toBe("PUK");
		expect(fach100.validation.fehlerart).toBe(ValidatorFehlerart.HINWEIS);
		expect([...fach100.validation.fehler].map(f => f.getFehlermeldung()).join()).toContain("PUK");
	});

	test("Kursunterricht: Kursleitung, dann weitere Lehrkraft, Kurse nur aus Leistungsdaten bei den Kursleitungen", () => {
		const rows = state.kursunterricht;
		expect(rows.map(z => [z.kurs.id, z.istZusatzkraft, z.istNurInLeistungsdaten])).toEqual([[30, false, false], [32, false, true], [31, true, false]]);
		expect(rows.map(z => z.wochenstunden)).toEqual([3, 0, 1]);
	});

	test("Kursunterricht: Jahrgang ist bei mehreren Jahrgängen JU", () => {
		const [kurs30] = state.kursunterricht;
		expect(state.getJahrgangKurs(kurs30.kurs)).toBe("JU");
	});

	test("Kursunterricht: Hinweise bei abweichendem Fachlehrer und fehlender Zuordnung im Kurs", () => {
		const [kurs30, kurs32, kurs31] = state.kursunterricht;
		expect(kurs30.schuelerAbweichenderFachlehrer.map(s => s.schueler.id)).toEqual([4]);
		expect(kurs30.validation.fehlerart).toBe(ValidatorFehlerart.HINWEIS);
		expect(kurs32.validation.hasFehler).toBe(true);
		expect(kurs31.validation.hasFehler).toBe(false);
	});

	test("Bilanz: Zwischensumme, Anrechnungen +, Minderleistungen +, Mehrleistungen -, abzüglich Pflichtstundensoll", () => {
		const abschnitt = Object.assign(new LehrerPersonalabschnittsdaten(), { pflichtstundensoll: 25.5 });
		abschnitt.anrechnungen.add(anrechnung(2));
		abschnitt.minderleistung.add(anrechnung(1));
		abschnitt.mehrleistung.add(anrechnung(1.5));
		const bilanz = state.getBilanz(abschnitt);
		expect(bilanz).toEqual({
			klassenunterricht: 6, kursunterricht: 4, zwischensumme: 10, anrechnungen: 2, minderleistungen: 1, mehrleistungen: 1.5,
			gesamtsumme: 11.5, pflichtstundensoll: 25.5, bilanz: -14,
		});
	});

	test("Bilanz: ohne Personalabschnittsdaten bleibt die Bilanz offen", () => {
		const bilanz = state.getBilanz(null);
		expect(bilanz.gesamtsumme).toBe(10);
		expect(bilanz.pflichtstundensoll).toBeNull();
		expect(bilanz.bilanz).toBeNull();
	});

	test("Leitungsaufgaben: Schulleitung, Abteilungsleitung und Klassenleitung", () => {
		expect(state.leitungsaufgaben.map(s => s.text)).toEqual(["Schulleitung", "Abteilungsleitung (Unterstufe)", "Klassenleitung (K21)"]);
	});

	describe("Sortierung", () => {

		beforeEach(() => {
			kontext.jahrgaenge.clear();
			kontext.jahrgaenge.set(1, { sortierung: 1 });
			kontext.jahrgaenge.set(2, { sortierung: 2 });
			kontext.faecher.length = 0;
			kontext.faecher.push({ id: 100, sortierung: 5 }, { id: 200, sortierung: 3 }, { id: 300, sortierung: 1 });
		});

		test("Leitungsaufgaben: Schulleitung, Stellvertretung, Abteilungen und Klassen jeweils nach Sortierung", () => {
			const daten = szenario();
			daten.schulleitung.clear();
			daten.schulleitung.add(Object.assign(new Schulleitung(), { id: 61, idLeitungsfunktion: 2, bezeichnung: "Stellv.", idLehrer: ID_LEHRER }));
			daten.schulleitung.add(Object.assign(new Schulleitung(), { id: 60, idLeitungsfunktion: 1, bezeichnung: "Schulleiterin", idLehrer: ID_LEHRER }));
			daten.abteilungen.add(Object.assign(new Abteilung(), { id: 51, bezeichnung: "Erprobungsstufe", idAbteilungsleiter: ID_LEHRER, sortierung: -1 }));
			daten.klassen.add(Object.assign(klasse(19, [], [ID_LEHRER]), { kuerzel: "05d", sortierung: -1 }));
			state.setDaten(daten);
			expect(state.leitungsaufgaben.map(s => s.text)).toEqual(["Schulleitung", "Stellvertretende Schulleitung",
				"Abteilungsleitung (Erprobungsstufe)", "Abteilungsleitung (Unterstufe)", "Klassenleitung (05d)", "Klassenleitung (K21)"]);
		});

		test("Klassenunterricht: je Block nach Jahrgang und im Jahrgang nach Fachsortierung, Klassen ohne Jahrgang am Ende", () => {
			const daten = new LehrerUnterrichtsdaten();
			daten.idSchuljahresabschnitt = ID_ABSCHNITT;
			daten.idsLehrer.add(ID_LEHRER);
			daten.klassen.add(Object.assign(klasse(40, [1]), { idJahrgang: 2 }));
			daten.klassen.add(Object.assign(klasse(41, [2]), { idJahrgang: 1 }));
			daten.klassen.add(klasse(42, [3]));
			[lernabschnitt(1001, 1, 40), lernabschnitt(1002, 2, 41), lernabschnitt(1003, 3, 42)].forEach(la => daten.lernabschnitte.add(la));
			[
				leistung(1, 1001, 300, ID_LEHRER, 1),
				leistung(2, 1002, 100, ID_LEHRER, 1),
				leistung(3, 1002, 200, ID_LEHRER, 1),
				leistung(4, 1003, 300, ID_LEHRER, 1),
				leistung(5, 1002, 300, ID_ANDERE_LEHRKRAFT, 1, { zusatzkraftID: ID_LEHRER, zusatzkraftWochenstunden: 1 }),
			].forEach(ld => daten.leistungsdaten.add(ld));
			state.setDaten(daten);
			expect(state.klassenunterricht.map(z => [z.klasse.id, z.idFach, z.istZusatzkraft])).toEqual([
				[41, 200, false], [41, 100, false], [40, 300, false], [42, 300, false], [41, 300, true],
			]);
		});

		test("Kursunterricht: je Block nach Jahrgang und im Jahrgang wie in der Kursauswahl, ohne eindeutigen Jahrgang am Ende", () => {
			const daten = new LehrerUnterrichtsdaten();
			daten.idSchuljahresabschnitt = ID_ABSCHNITT;
			daten.idsLehrer.add(ID_LEHRER);
			daten.kurse.add(Object.assign(kurs(70, ID_LEHRER, 1, [], [2]), { sortierung: 1 }));
			daten.kurse.add(Object.assign(kurs(71, ID_LEHRER, 1, [], [1]), { sortierung: 5, kuerzel: "B" }));
			daten.kurse.add(Object.assign(kurs(72, ID_LEHRER, 1, [], [1]), { sortierung: 5, kuerzel: "A" }));
			daten.kurse.add(Object.assign(kurs(73, ID_LEHRER, 1, [], [1, 2]), { sortierung: 1 }));
			daten.kurse.add(Object.assign(kurs(74, ID_LEHRER, 1, [], []), { sortierung: 0 }));
			daten.kurse.add(Object.assign(kurs(75, ID_ANDERE_LEHRKRAFT, 1, [], [1], [{ idLehrer: ID_LEHRER, wochenstunden: 1 }]), { sortierung: 9 }));
			state.setDaten(daten);
			expect(state.kursunterricht.map(z => z.kurs.id)).toEqual([72, 71, 70, 74, 73, 75]);
		});

	});

	test("ohne Daten sind alle Listen leer", () => {
		state.setDaten(null);
		expect(state.klassenunterricht).toEqual([]);
		expect(state.kursunterricht).toEqual([]);
		expect(state.leitungsaufgaben).toEqual([]);
	});

	test("die Navigation zu den Leistungsdaten nutzt Schüler, Schuljahresabschnitt und Wechselnummer des Lernabschnitts", async () => {
		const [fach100] = state.klassenunterricht;
		const lernabschnitt = fach100.schuelerMitLeistungsdaten[0].lernabschnitt;
		expect(lernabschnitt).not.toBeNull();
		await state.gotoLeistungsdaten(lernabschnitt!);
		expect(doRoute).toHaveBeenCalledExactlyOnceWith({ name: "leistungen", params: { id: 1, abschnitt: ID_ABSCHNITT, wechselNr: 0 } });
	});

	test("die ID der Daten ist die ID der Lehrkraft", () => {
		expect(state.id).toBe(ID_LEHRER);
	});

	describe("Anlegen von Unterricht", () => {

		const ID_JG_07 = 1;
		const ID_JG_EF = 2;

		function klasseImJahrgang(idJahrgang: number | null): KlassenDaten {
			return Object.assign(new KlassenDaten(), { id: 40, kuerzel: "K", idJahrgang });
		}

		function kuerzel(kursarten: ZulaessigeKursart[]): (string | undefined)[] {
			return kursarten.map(k => k.daten(2025)?.kuerzel);
		}

		function liste<T>(eintraege: T[]): ArrayList<T> {
			const result = new ArrayList<T>();
			eintraege.forEach(e => result.add(e));
			return result;
		}

		function schuelerEintrag(id: number, nachname: string, idJahrgang: number): SchuelerListeEintrag {
			return Object.assign(new SchuelerListeEintrag(), { id, nachname, vorname: "V", idJahrgang });
		}

		beforeEach(() => {
			kontext.kompetenzen = null;
			kontext.jahrgaenge.clear();
			kontext.jahrgaenge.set(ID_JG_07, Object.assign(new JahrgangsDaten(), { id: ID_JG_07, idJahrgangStatistik: Jahrgaenge.JAHRGANG_07.daten(2025)!.id }));
			kontext.jahrgaenge.set(ID_JG_EF, Object.assign(new JahrgangsDaten(), { id: ID_JG_EF, idJahrgangStatistik: Jahrgaenge.EF.daten(2025)!.id }));
		});

		test("Kompetenz: Unterricht anlegen mit einer der Kompetenzen zum Ändern von Leistungsdaten, Kurs anlegen zusätzlich mit der UV-Kompetenz", () => {
			kontext.kompetenzen = new Set([BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN]);
			expect(state.hatKompetenzUnterrichtCreate).toBe(true);
			expect(state.hatKompetenzKursCreate).toBe(false);
			kontext.kompetenzen.add(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN);
			expect(state.hatKompetenzKursCreate).toBe(true);
			kontext.kompetenzen = new Set([BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN]);
			expect(state.hatKompetenzUnterrichtCreate).toBe(false);
			expect(state.hatKompetenzKursCreate).toBe(false);
		});

		test("Kursarten Klassenunterricht: Gymnasium Sek I mit PUK als Vorgabe, ohne E/G und ohne Kursarten der Oberstufe", () => {
			const klasse = klasseImJahrgang(ID_JG_07);
			const kursarten = kuerzel(state.getKursartenKlassenunterricht(klasse));
			expect(kursarten).toContain("PUK");
			expect(kursarten).not.toContain("E");
			expect(kursarten).not.toContain("GKM");
			expect(state.getKursartStandard(klasse)).toBe(ZulaessigeKursart.PUK);
			expect(state.istOberstufe(klasse.idJahrgang)).toBe(false);
		});

		test("Kursarten Klassenunterricht: Gesamtschule Sek I mit E- und G-Kursen und ZUV, ohne Kursarten der Oberstufe", () => {
			kontext.schulform = Schulform.GE;
			const kursarten = kuerzel(state.getKursartenKlassenunterricht(klasseImJahrgang(ID_JG_07)));
			expect(kursarten).toEqual(expect.arrayContaining(["PUK", "E", "G", "ZUV"]));
			expect(kursarten).not.toContain("GKM");
		});

		test("Kursarten Klassenunterricht: Weiterbildungskolleg ohne PUK und ohne Vorgabe, aber mit den Kursarten für das Abitur", () => {
			kontext.schulform = Schulform.WB;
			const klasse = klasseImJahrgang(null);
			expect(kuerzel(state.getKursartenKlassenunterricht(klasse))).not.toContain("PUK");
			expect(kuerzel(state.getKursartenKlassenunterricht(klasse))).toContain("GKM");
			expect(state.getKursartStandard(klasse)).toBeNull();
		});

		test("Kursarten Klassenunterricht: in der Oberstufe nur Kursarten der gymnasialen Oberstufe, ohne Vorgabe", () => {
			const klasse = klasseImJahrgang(ID_JG_EF);
			const kursarten = state.getKursartenKlassenunterricht(klasse);
			expect(kuerzel(kursarten)).toEqual(expect.arrayContaining(["GKM", "GKS", "LK1"]));
			expect(kuerzel(kursarten)).not.toContain("PUK");
			expect(state.getKursartStandard(klasse)).toBeNull();
			expect(state.istOberstufe(ID_JG_EF)).toBe(true);
		});

		test("Kursarten Kurs: allgemeine Kursarten der Schulform", () => {
			expect([...state.getKursartenKurs().keys()]).toEqual(expect.arrayContaining(["GK", "LK"]));
			expect(state.getKursartenKurs().has("DK")).toBe(false);
			kontext.schulform = Schulform.GE;
			expect(state.getKursartenKurs().has("DK")).toBe(true);
		});

		test("Schüler eines Kurses: nach den Jahrgängen des Kurses gefiltert und nach Namen sortiert, ohne Jahrgänge alle", () => {
			const liste = [schuelerEintrag(1, "B", ID_JG_07), schuelerEintrag(2, "A", ID_JG_EF), schuelerEintrag(3, "A", ID_JG_07)];
			expect(state.getSchuelerFuerJahrgaenge(liste, [ID_JG_07]).map(s => s.id)).toEqual([3, 1]);
			expect(state.getSchuelerFuerJahrgaenge(liste, []).map(s => s.id)).toEqual([2, 3, 1]);
		});

		test("Fächer: nur sichtbare Fächer, deren Statistik-Fach im Schuljahr an der Schulform zulässig ist, nach Sortierung", () => {
			kontext.faecher.length = 0;
			kontext.faecher.push({ id: 1, istSichtbar: true, sortierung: 2, kuerzelStatistik: "D" }, { id: 2, istSichtbar: false, sortierung: 1, kuerzelStatistik: "M" },
				{ id: 3, istSichtbar: true, sortierung: 1, kuerzelStatistik: "M" }, { id: 4, istSichtbar: true, sortierung: 0, kuerzelStatistik: "XYZ" },
				{ id: 5, istSichtbar: true, sortierung: 0, kuerzelStatistik: "SU" });
			expect(state.faecher.map(f => f.id)).toEqual([3, 1]);
		});

		test("Jahrgänge: nur sichtbare, im Schuljahr gültige Jahrgänge, nach Sortierung", () => {
			Object.assign(kontext.jahrgaenge.get(ID_JG_07)!, { sortierung: 2, istSichtbar: true });
			Object.assign(kontext.jahrgaenge.get(ID_JG_EF)!, { sortierung: 1, istSichtbar: true });
			kontext.jahrgaenge.set(3, Object.assign(new JahrgangsDaten(), { id: 3, sortierung: 0, istSichtbar: false }));
			kontext.jahrgaenge.set(4, Object.assign(new JahrgangsDaten(), { id: 4, sortierung: 0, istSichtbar: true, gueltigBis: 2024 }));
			kontext.jahrgaenge.set(5, Object.assign(new JahrgangsDaten(), { id: 5, sortierung: 0, istSichtbar: true, gueltigVon: 2026 }));
			kontext.jahrgaenge.set(6, Object.assign(new JahrgangsDaten(), { id: 6, sortierung: 3, istSichtbar: true, gueltigVon: 2025, gueltigBis: 2025 }));
			expect(state.jahrgaenge.map(j => j.id)).toEqual([ID_JG_EF, ID_JG_07, 6]);
		});

		test("lädt Klassen nach Sortierung und Kurse nach Jahrgang und Kurssortierung des Schuljahresabschnitts", async () => {
			const k1 = Object.assign(new KlassenDaten(), { id: 1, sortierung: 2 });
			const k2 = Object.assign(new KlassenDaten(), { id: 2, sortierung: 1 });
			server.getListKlassenDatenBySchuljahresabschnitt.mockResolvedValue(liste([k1, k2]));
			kontext.jahrgaenge.clear();
			kontext.jahrgaenge.set(1, Object.assign(new JahrgangsDaten(), { id: 1, sortierung: 2 }));
			kontext.jahrgaenge.set(2, Object.assign(new JahrgangsDaten(), { id: 2, sortierung: 1 }));
			const kurs = (id: number, kuerzel: string, sortierung: number, idsJahrgaenge: number[]) =>
				Object.assign(new KursDaten(), { id, kuerzel, sortierung, idJahrgaenge: liste(idsJahrgaenge) });
			server.getKurseFuerAbschnitt.mockResolvedValue(liste([kurs(1, "D-GK1", 1, [1]), kurs(2, "D-GK1", 1, [2]), kurs(3, "M-GK1", 1, [1, 2]),
				kurs(4, "M-GK1", 2, [1]), kurs(5, "E-GK1", 1, [1])]));
			expect((await state.loadKlassen()).map(k => k.id)).toEqual([2, 1]);
			expect((await state.loadKurse()).map(k => k.id)).toEqual([2, 1, 5, 4, 3]);
			expect(server.getListKlassenDatenBySchuljahresabschnitt).toHaveBeenCalledWith("test", ID_ABSCHNITT);
			expect(server.getKurseFuerAbschnitt).toHaveBeenCalledWith("test", ID_ABSCHNITT);
		});

		test("Text eines Kurses mit Jahrgang zur Unterscheidung gleichnamiger Kurse", () => {
			kontext.jahrgaenge.clear();
			kontext.jahrgaenge.set(1, Object.assign(new JahrgangsDaten(), { id: 1, kuerzel: "EF" }));
			const kurs = (ids: number[]) => Object.assign(new KursDaten(), { kuerzel: "D-GK1", idJahrgaenge: liste(ids) });
			expect(state.getTextKurs(kurs([1]))).toBe("D-GK1 (EF)");
			expect(state.getTextKurs(kurs([1, 2]))).toBe("D-GK1 (JU)");
			expect(state.getTextKurs(kurs([]))).toBe("D-GK1");
		});

		test("erstellt die Anfrage mit der Lehrkraft der Daten", () => {
			const daten = state.createUnterricht([1, 2], 100, "PUK", 3, null);
			expect(daten).toBeInstanceOf(LehrerUnterrichtCreateRequest);
			expect(daten.idLehrer).toBe(ID_LEHRER);
			expect([...daten.idsSchueler]).toEqual([1, 2]);
			expect([daten.idFach, daten.kursart, daten.wochenstunden, daten.idKurs]).toEqual([100, "PUK", 3, null]);
		});

		test("prüft ohne Neuladen und legt an mit anschließendem Neuladen der Unterrichtsdaten", async () => {
			const daten = state.createUnterricht([1], 100, "PUK", 3, null);
			const ergebnis = new LehrerUnterrichtCreateResponse();
			server.checkLehrerUnterricht.mockResolvedValue(ergebnis);
			server.addLehrerUnterricht.mockResolvedValue(ergebnis);
			server.getLehrerUnterrichtsdaten.mockResolvedValue(szenario());
			expect(await state.checkUnterricht(daten)).toBe(ergebnis);
			expect(server.checkLehrerUnterricht).toHaveBeenCalledExactlyOnceWith(daten, "test", ID_ABSCHNITT);
			expect(server.getLehrerUnterrichtsdaten).not.toHaveBeenCalled();
			expect(await state.addUnterricht(daten)).toBe(ergebnis);
			expect(server.addLehrerUnterricht).toHaveBeenCalledExactlyOnceWith(daten, "test", ID_ABSCHNITT);
			expect(server.getLehrerUnterrichtsdaten).toHaveBeenCalledExactlyOnceWith("test", ID_LEHRER, ID_ABSCHNITT);
		});

		test("lädt die Unterrichtsdaten der Lehrkraft neu", async () => {
			server.getLehrerUnterrichtsdaten.mockResolvedValue(szenario());
			await state.reload();
			expect(server.getLehrerUnterrichtsdaten).toHaveBeenCalledExactlyOnceWith("test", ID_LEHRER, ID_ABSCHNITT);
		});

		test("legt einen Kurs mit der Lehrkraft als Kursleitung im Schuljahresabschnitt an", async () => {
			const kurs = new KursDaten();
			server.addKurs.mockResolvedValue(kurs);
			expect(await state.addKurs({ kuerzel: "D-GK1", idFach: 100, kursartAllg: "GK", wochenstunden: 3, idJahrgaenge: liste([ID_JG_EF]) })).toBe(kurs);
			expect(server.addKurs).toHaveBeenCalledExactlyOnceWith(expect.objectContaining({
				kuerzel: "D-GK1", idFach: 100, kursartAllg: "GK", wochenstunden: 3, idSchuljahresabschnitt: ID_ABSCHNITT, idLehrer: ID_LEHRER,
				wochenstundenLehrer: 3, istSichtbar: true,
			}), "test");
		});

	});

});
