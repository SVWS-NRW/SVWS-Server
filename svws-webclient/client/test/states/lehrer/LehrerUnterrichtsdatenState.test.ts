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
import { SchuelerStatus } from "@core/asd/types/schueler/SchuelerStatus";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";
import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { LehrerUnterrichtCreateRequest } from "@core/core/data/lehrer/LehrerUnterrichtCreateRequest";
import { LehrerUnterrichtCreateResponse } from "@core/core/data/lehrer/LehrerUnterrichtCreateResponse";
import { LehrerUnterrichtDeleteRequest } from "@core/core/data/lehrer/LehrerUnterrichtDeleteRequest";
import { LehrerUnterrichtDeleteResponse } from "@core/core/data/lehrer/LehrerUnterrichtDeleteResponse";
import { LehrerUnterrichtLehrerRequest } from "@core/core/data/lehrer/LehrerUnterrichtLehrerRequest";
import { LehrerUnterrichtsdaten } from "@core/core/data/lehrer/LehrerUnterrichtsdaten";
import { LehrerUnterrichtsfach } from "@core/core/data/lehrer/LehrerUnterrichtsfach";
import { SchuelerLernabschnittListeEintrag } from "@core/core/data/schueler/SchuelerLernabschnittListeEintrag";
import { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { Abteilung } from "@core/core/data/schule/Abteilung";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ArrayList } from "@core/java/util/ArrayList";
import { Arrays } from "@core/java/util/Arrays";

import type { LehrerUnterrichtKursRow } from "~/states/lehrer/LehrerUnterrichtsdatenState";
import { LehrerUnterrichtsdatenState } from "~/states/lehrer/LehrerUnterrichtsdatenState";

const server = vi.hoisted(() => ({
	getLehrerUnterrichtsdaten: vi.fn(),
	getListKlassenDatenBySchuljahresabschnitt: vi.fn(),
	getKurseFuerAbschnitt: vi.fn(),
	getSchuelerFuerAbschnitt: vi.fn(),
	checkLehrerUnterricht: vi.fn(),
	addLehrerUnterricht: vi.fn(),
	addKurs: vi.fn(),
	getLehrer: vi.fn(),
	getLehrerUnterrichtsfaecherMultiple: vi.fn(),
	patchLehrerUnterrichtLehrer: vi.fn(),
	checkDeleteLehrerUnterricht: vi.fn(),
	deleteLehrerUnterricht: vi.fn(),
}));
const kontext = vi.hoisted(() => ({
	schulform: null as unknown,
	kompetenzen: null as Set<unknown> | null,
	kompetenzenKlasse: new Set<number>(),
	jahrgaenge: new Map<number, { id: number, sortierung: number }>(),
	faecher: [] as unknown[],
}));
const doRoute = vi.hoisted(() => vi.fn());

vi.mock("~/router/Api", () => ({ api: { server, schema: "test" } }));
const initKatalog = vi.hoisted(() => vi.fn());

vi.mock("~/states/kataloge/FaecherStateImpl", () => ({ faecherStateImpl: { init: initKatalog } }));
vi.mock("~/states/kataloge/JahrgaengeStateImpl", () => ({ jahrgaengeStateImpl: { init: initKatalog } }));
vi.mock("@ui/states/BenutzerState", () => ({
	useBenutzerState: () => ({ benutzerHatKompetenz: (k: unknown) => (kontext.kompetenzen === null) || kontext.kompetenzen.has(k),
		kompetenzenKlasse: kontext.kompetenzenKlasse }),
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
vi.mock("~/router/apps/schueler/lernabschnitte/RouteSchuelerLernabschnitte", () => ({
	routeSchuelerLernabschnitte: { getRoute: (params: object) => ({ name: "lernabschnitte", params }) },
}));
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

	test("Klassenunterricht: Hinweis, wenn Klassenschüler keine Leistungsdaten im Fach oder das Fach bei einer anderen Lehrkraft haben", () => {
		const [fach100, fach600] = state.klassenunterricht;
		expect(fach100.validation.fehlerart).toBe(ValidatorFehlerart.HINWEIS);
		expect([...fach100.validation.fehler].map(f => f.getFehlermeldung())).toEqual([
			"Bei 1 Schüler(n) der Klasse ist das Fach bei einer anderen Lehrkraft oder mit einer anderen Kursart eingetragen."]);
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

	test("Klassenunterricht: Eine fehlende Kursart bleibt leer und ist kein Hinweis", () => {
		const daten = szenario();
		[...daten.leistungsdaten].forEach(ld => ld.kursart = null);
		for (const schulform of [Schulform.WB, Schulform.GY]) {
			kontext.schulform = schulform;
			state.setDaten(Object.assign(new LehrerUnterrichtsdaten(), daten));
			const [fach100] = state.klassenunterricht;
			expect(fach100.kursart).toBe("");
			expect([...fach100.validation.fehler].map(f => f.getFehlermeldung()).join()).not.toContain("Kursart '");
		}
	});

	test("Klassenunterricht: Die Kursart ist nur an Schulformen erforderlich, die den Unterricht im Klassenverband (PUK) kennen", () => {
		const ohneKlassenverband = [Schulform.FW, Schulform.HI, Schulform.WB, Schulform.WF];
		for (const schulform of [...ohneKlassenverband, Schulform.GY, Schulform.GE, Schulform.BK, Schulform.G]) {
			kontext.schulform = schulform;
			expect(state.istKursartErforderlich).toBe(!ohneKlassenverband.includes(schulform));
		}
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
			kontext.jahrgaenge.set(1, { id: 1, sortierung: 1 });
			kontext.jahrgaenge.set(2, { id: 2, sortierung: 2 });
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

		/** Benennt die Schüler, damit die Reihenfolge der IDs nicht der Reihenfolge nach Namen entspricht */
		function benenne(liste: Iterable<Schueler>): void {
			const namen = new Map<number, [string, string]>([[1, ["Zander", "Anna"]], [2, ["Özdemir", "Ali"]], [3, ["Becker", "Paul"]],
				[4, ["Becker", "Anna"]], [5, ["Becker", "Anna"]]]);
			for (const s of liste) {
				[s.nachname, s.vorname] = namen.get(s.id) ?? [s.nachname, s.vorname];
			}
		}

		test("Klassenunterricht: Schüler je Gruppe nach Nachname, Vorname und ID, Umlaute nach deutscher Sortierung", () => {
			const daten = new LehrerUnterrichtsdaten();
			daten.idSchuljahresabschnitt = ID_ABSCHNITT;
			daten.idsLehrer.add(ID_LEHRER);
			const k = klasse(40, [5, 1, 2, 3, 4]);
			benenne(k.schueler);
			daten.klassen.add(k);
			[1, 2, 3, 4, 5].forEach(id => daten.lernabschnitte.add(lernabschnitt(1000 + id, id, 40)));
			[5, 1, 2, 3, 4].forEach(id => daten.leistungsdaten.add(leistung(id, 1000 + id, 100, ID_LEHRER, 1)));
			daten.leistungsdaten.add(leistung(6, 1003, 600, ID_LEHRER, 1));
			state.setDaten(daten);
			const [fach100, fach600] = state.klassenunterricht;
			expect(fach100.schuelerMitLeistungsdaten.map(s => s.schueler.id)).toEqual([4, 5, 3, 2, 1]);
			expect(fach600.schuelerOhneLeistungsdaten.map(s => s.schueler.id)).toEqual([4, 5, 2, 1]);
		});

		test("Kursunterricht: Schüler je Gruppe nach Nachname, Vorname und ID", () => {
			const daten = new LehrerUnterrichtsdaten();
			daten.idSchuljahresabschnitt = ID_ABSCHNITT;
			daten.idsLehrer.add(ID_LEHRER);
			const k = kurs(70, ID_LEHRER, 1, [5, 1, 2, 3, 4], [1]);
			benenne(k.schueler);
			daten.kurse.add(k);
			[1, 2, 3, 4, 5].forEach(id => daten.lernabschnitte.add(lernabschnitt(1000 + id, id, 40)));
			[5, 1, 3].forEach(id => daten.leistungsdaten.add(leistung(id, 1000 + id, 100, ID_ANDERE_LEHRKRAFT, 1, { kursID: 70 })));
			state.setDaten(daten);
			const [kurs70] = state.kursunterricht;
			expect(kurs70.schuelerMitLeistungsdaten.map(s => s.schueler.id)).toEqual([5, 3, 1]);
			expect(kurs70.schuelerAbweichenderFachlehrer.map(s => s.schueler.id)).toEqual([5, 3, 1]);
			expect(kurs70.schuelerOhneLeistungsdaten.map(s => s.schueler.id)).toEqual([4, 2]);
		});

		test("IDs von Schülern, z.B. aus der Prüfung beim Anlegen, nach Nachname, Vorname und ID, unbekannte nach ID am Ende", () => {
			const liste = [5, 1, 2, 3, 4].map(id => schueler(id));
			benenne(liste);
			expect(state.sortSchuelerIds([99, 1, 2, 98, 3, 4, 5], liste)).toEqual([4, 5, 3, 2, 1, 98, 99]);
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

	test("die Navigation zu den Lernabschnitten nutzt nur den Schüler, z.B. wenn er keinen Lernabschnitt im Schuljahresabschnitt hat", async () => {
		await state.gotoLernabschnitte(3);
		expect(doRoute).toHaveBeenCalledExactlyOnceWith({ name: "lernabschnitte", params: { id: 3 } });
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

		test("lädt mit funktionsbezogener Kompetenz nur die eigenen Klassen und deren Schüler", async () => {
			server.getListKlassenDatenBySchuljahresabschnitt.mockResolvedValue(liste([1, 2].map(id => Object.assign(new KlassenDaten(), { id }))));
			server.getSchuelerFuerAbschnitt.mockResolvedValue(liste([[11, 1], [12, 2], [13, -1]].map(([id, idKlasse]) => Object.assign(new SchuelerListeEintrag(), { id, idKlasse }))));
			expect((await state.loadSchueler()).map(s => s.id)).toEqual([11, 12, 13]);

			kontext.kompetenzen = new Set([BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN]);
			kontext.kompetenzenKlasse.add(2);
			try {
				expect((await state.loadKlassen()).map(k => k.id)).toEqual([2]);
				expect((await state.loadSchueler()).map(s => s.id)).toEqual([12]);
			} finally {
				kontext.kompetenzen = null;
				kontext.kompetenzenKlasse.clear();
			}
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

		test("erstellt die Prüfanfrage für einen noch nicht angelegten Kurs als Kursunterricht mit dessen allgemeiner Kursart", () => {
			const daten = state.createPruefungNeuerKurs([1, 2], 100, "AGGT");
			expect(daten.idLehrer).toBe(ID_LEHRER);
			expect([...daten.idsSchueler]).toEqual([1, 2]);
			expect([daten.idFach, daten.kursart, daten.idKurs, daten.istKursunterricht]).toEqual([100, "AGGT", null, true]);
			expect(state.createUnterricht([1], 100, "PUK", 3, null).istKursunterricht).toBe(false);
		});

		test("wählt beim Klassenunterricht nur aktive und externe Schüler vor, die das Fach noch nicht belegt haben", () => {
			const ergebnis = new LehrerUnterrichtCreateResponse();
			[1, 2, 3, 6].forEach(id => ergebnis.idsSchuelerAnzulegen.add(id));
			ergebnis.idsSchuelerFachBelegtHinweis.add(2);
			ergebnis.idsSchuelerVorhanden.add(4);
			ergebnis.idsSchuelerFachBelegt.add(5);
			const mitStatus = (id: number, status: SchuelerStatus) => Object.assign(schueler(id), { status: status.daten(2025)!.id });
			const alle = [mitStatus(1, SchuelerStatus.AKTIV), mitStatus(2, SchuelerStatus.AKTIV), mitStatus(3, SchuelerStatus.EXTERN), mitStatus(6, SchuelerStatus.ABGANG)];
			expect(state.getVorauswahlKlassenunterricht(ergebnis, alle)).toEqual([1, 3]);
			expect(alle.map(s => state.getHinweisStatus(s.status))).toEqual([null, null, null, SchuelerStatus.ABGANG.daten(2025)!.text]);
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
			initKatalog.mockClear();
			await state.reload();
			expect(server.getLehrerUnterrichtsdaten).toHaveBeenCalledExactlyOnceWith("test", ID_LEHRER, ID_ABSCHNITT);
			expect(initKatalog).not.toHaveBeenCalled();
		});

		test("Erneutes Laden: Ohne geladene Daten, z.B. nach dem Verlassen des Reiters, wird nichts geladen", async () => {
			state.reset();
			await state.reload();
			expect(server.getLehrerUnterrichtsdaten).not.toHaveBeenCalled();
			expect(state.hasDaten).toBe(false);
		});

		test("Erneutes Laden: Eine verspätete Antwort wird nach einem Wechsel oder dem Verlassen des Reiters verworfen", async () => {
			for (const aktuell of [Object.assign(szenario(), { idsLehrer: Arrays.asList([ID_ANDERE_LEHRKRAFT]) }), Object.assign(szenario(), { idSchuljahresabschnitt: ID_ABSCHNITT + 1 }), null]) {
				state.setDaten(szenario());
				const antwort = Promise.withResolvers<LehrerUnterrichtsdaten>();
				server.getLehrerUnterrichtsdaten.mockReturnValueOnce(antwort.promise);
				const reload = state.reload();
				state.setDaten(aktuell);
				const erwartet = state.daten;
				antwort.resolve(szenario());
				await reload;
				expect(state.daten).toBe(erwartet);
			}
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

	describe("Lehrkraft austragen oder ersetzen", () => {

		function lehrerEintrag(id: number, sortierung: number, istSichtbar = true): LehrerListeEintrag {
			return Object.assign(new LehrerListeEintrag(), { id, kuerzel: "L" + id, sortierung, istSichtbar });
		}

		function unterrichtsfach(idLehrer: number, idFach: number): LehrerUnterrichtsfach {
			return Object.assign(new LehrerUnterrichtsfach(), { idLehrer, idFach });
		}

		function kursRow(idKurs: number): LehrerUnterrichtKursRow {
			return state.kursunterricht.find(z => z.kurs.id === idKurs)!;
		}

		test("erstellt die Anfrage für Klassenunterricht als Fachlehrer bzw. Zusatzkraft mit Klasse, Fach und Kursart", () => {
			const [fachlehrer, zusatzkraft] = state.klassenunterricht;
			const daten = state.createLehrerPatchKlasse(fachlehrer, 9);
			expect(daten).toBeInstanceOf(LehrerUnterrichtLehrerRequest);
			expect([daten.idLehrer, daten.idLehrerNeu, daten.idKurs, daten.idKlasse, daten.idFach, daten.kursart, daten.istZusatzkraft])
				.toEqual([ID_LEHRER, 9, null, 20, 100, "PUK", false]);
			const austragen = state.createLehrerPatchKlasse(zusatzkraft, null);
			expect([austragen.idLehrerNeu, austragen.idFach, austragen.istZusatzkraft]).toEqual([null, 600, true]);
		});

		test("erstellt die Anfrage für Kursunterricht als Kursleitung, weitere Lehrkraft bzw. nur in den Leistungsdaten", () => {
			const werte = (d: LehrerUnterrichtLehrerRequest) => [d.idLehrer, d.idLehrerNeu, d.idKurs, d.idKlasse, d.istZusatzkraft];
			expect(werte(state.createLehrerPatchKurs(kursRow(30), 9))).toEqual([ID_LEHRER, 9, 30, null, false]);
			expect(werte(state.createLehrerPatchKurs(kursRow(31), null))).toEqual([ID_LEHRER, null, 31, null, true]);
			expect(werte(state.createLehrerPatchKurs(kursRow(32), 9))).toEqual([ID_LEHRER, 9, 32, null, false]);
		});

		test("schließt die Lehrkraft selbst und bei Änderung des Kurses dessen Kursleitung und weitere Lehrkräfte aus", () => {
			expect(state.getLehrerExcluded(state.klassenunterricht[0])).toEqual([ID_LEHRER]);
			expect(state.getLehrerExcluded(kursRow(30))).toEqual([ID_LEHRER]);
			expect(state.getLehrerExcluded(kursRow(31)).sort((a, b) => a - b)).toEqual([ID_LEHRER, ID_ANDERE_LEHRKRAFT]);
			// Nur in den Leistungsdaten bleibt der Kurs unverändert, die Kursleitung kann daher Fachlehrer werden
			expect(state.getLehrerExcluded(kursRow(32))).toEqual([ID_LEHRER]);
		});

		test("lädt die sichtbaren Lehrkräfte ohne die ausgeschlossenen, die mit dem Fach als Unterrichtsfach zuerst, sonst nach Sortierung", async () => {
			const lehrer = new ArrayList<LehrerListeEintrag>();
			[lehrerEintrag(ID_LEHRER, 1), lehrerEintrag(8, 4), lehrerEintrag(9, 3), lehrerEintrag(10, 2), lehrerEintrag(11, 1, false), lehrerEintrag(12, 5)]
				.forEach(l => lehrer.add(l));
			const faecher = new ArrayList<LehrerUnterrichtsfach>();
			[unterrichtsfach(8, 100), unterrichtsfach(12, 100), unterrichtsfach(10, 600)].forEach(f => faecher.add(f));
			server.getLehrer.mockResolvedValue(lehrer);
			server.getLehrerUnterrichtsfaecherMultiple.mockResolvedValue(faecher);
			const ersatz = await state.loadLehrerReplacements(100, [ID_LEHRER]);
			expect(ersatz.map(e => [e.lehrer.id, e.hasUnterrichtsfach])).toEqual([[8, true], [12, true], [10, false], [9, false]]);
			expect([...server.getLehrerUnterrichtsfaecherMultiple.mock.calls[0][0] as ArrayList<number>].sort((a, b) => a - b)).toEqual([8, 9, 10, 12]);
		});

		test("Kompetenz: Klassenunterricht und nur in den Leistungsdaten mit Leistungsdaten-Kompetenz, Kursänderung zusätzlich mit der UV-Kompetenz", () => {
			kontext.kompetenzen = new Set([BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN]);
			expect(state.hatKompetenzLehrerPatch(state.klassenunterricht[0])).toBe(true);
			expect(state.hatKompetenzLehrerPatch(kursRow(32))).toBe(true);
			expect(state.hatKompetenzLehrerPatch(kursRow(30))).toBe(false);
			kontext.kompetenzen.add(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN);
			expect(state.hatKompetenzLehrerPatch(kursRow(31))).toBe(true);
			kontext.kompetenzen = new Set([BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN]);
			expect(state.hatKompetenzLehrerPatch(kursRow(30))).toBe(false);
		});

		test("ändert die Lehrkraft und lädt anschließend die Unterrichtsdaten neu", async () => {
			const daten = state.createLehrerPatchKurs(kursRow(30), 9);
			server.patchLehrerUnterrichtLehrer.mockResolvedValue(undefined);
			server.getLehrerUnterrichtsdaten.mockResolvedValue(szenario());
			await state.patchLehrer(daten);
			expect(server.patchLehrerUnterrichtLehrer).toHaveBeenCalledExactlyOnceWith(daten, "test", ID_ABSCHNITT);
			expect(server.getLehrerUnterrichtsdaten).toHaveBeenCalledExactlyOnceWith("test", ID_LEHRER, ID_ABSCHNITT);
		});

	});

	describe("Unterricht komplett entfernen", () => {

		function kursRow(idKurs: number): LehrerUnterrichtKursRow {
			return state.kursunterricht.find(z => z.kurs.id === idKurs)!;
		}

		test("nur Klassenunterricht als Fachlehrer und Kursunterricht als Kursleitung können entfernt werden", () => {
			const [fachlehrer, zusatzkraft] = state.klassenunterricht;
			expect(state.canDeleteUnterricht(fachlehrer)).toBe(true);
			expect(state.canDeleteUnterricht(zusatzkraft)).toBe(false);
			expect(state.canDeleteUnterricht(kursRow(30))).toBe(true);
			expect(state.canDeleteUnterricht(kursRow(31))).toBe(false);
			expect(state.canDeleteUnterricht(kursRow(32))).toBe(false);
		});

		test("erstellt die Anfrage für Klassenunterricht mit Klasse, Fach und Kursart bzw. für Kursunterricht mit dem Kurs", () => {
			const klasse = state.createUnterrichtDelete(state.klassenunterricht[0]);
			expect(klasse).toBeInstanceOf(LehrerUnterrichtDeleteRequest);
			expect([klasse.idLehrer, klasse.idKurs, klasse.idKlasse, klasse.idFach, klasse.kursart]).toEqual([ID_LEHRER, null, 20, 100, "PUK"]);
			const kurs = state.createUnterrichtDelete(kursRow(30));
			expect([kurs.idLehrer, kurs.idKurs, kurs.idKlasse]).toEqual([ID_LEHRER, 30, null]);
		});

		test("prüft ohne Neuladen und entfernt mit anschließendem Neuladen der Unterrichtsdaten", async () => {
			const daten = state.createUnterrichtDelete(kursRow(30));
			const ergebnis = new LehrerUnterrichtDeleteResponse();
			server.checkDeleteLehrerUnterricht.mockResolvedValue(ergebnis);
			server.deleteLehrerUnterricht.mockResolvedValue(ergebnis);
			server.getLehrerUnterrichtsdaten.mockResolvedValue(szenario());
			expect(await state.checkDeleteUnterricht(daten)).toBe(ergebnis);
			expect(server.checkDeleteLehrerUnterricht).toHaveBeenCalledExactlyOnceWith(daten, "test", ID_ABSCHNITT);
			expect(server.getLehrerUnterrichtsdaten).not.toHaveBeenCalled();
			expect(await state.deleteUnterricht(daten)).toBe(ergebnis);
			expect(server.deleteLehrerUnterricht).toHaveBeenCalledExactlyOnceWith(daten, "test", ID_ABSCHNITT);
			expect(server.getLehrerUnterrichtsdaten).toHaveBeenCalledExactlyOnceWith("test", ID_LEHRER, ID_ABSCHNITT);
		});

		test("bestimmt die Namen der Schüler mit Noten aus den Schülern der Zeile, unbekannte mit ID", () => {
			expect(state.getSchuelerNames(state.klassenunterricht[0], [2, 1])).toEqual(["N1, V1", "N2, V2"]);
			expect(state.getSchuelerNames(kursRow(30), [4, 99])).toEqual(["#99", "N4, V4"]);
		});

	});

});
