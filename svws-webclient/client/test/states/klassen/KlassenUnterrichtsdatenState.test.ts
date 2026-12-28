import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { OpenApiError } from "@core/api/OpenApiError";
import { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import type { KlassenListeEintrag } from "@core/asd/data/klassen/KlassenListeEintrag";
import { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { Schueler } from "@core/asd/data/schueler/Schueler";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { SchuelerStatus } from "@core/asd/types/schueler/SchuelerStatus";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import type { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import { KlassenUnterrichtLeistungsdaten } from "@core/core/data/klassen/KlassenUnterrichtLeistungsdaten";
import { KlassenUnterrichtsdaten } from "@core/core/data/klassen/KlassenUnterrichtsdaten";
import { KursSchuelerZuordnung } from "@core/core/data/kurse/KursSchuelerZuordnung";
import { KursSchuelerZuordnungEintrag } from "@core/core/data/kurse/KursSchuelerZuordnungEintrag";
import type { KursSchuelerZuordnungRequest } from "@core/core/data/kurse/KursSchuelerZuordnungRequest";
import { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import type { LehrerUnterrichtCreateRequest } from "@core/core/data/lehrer/LehrerUnterrichtCreateRequest";
import { LehrerUnterrichtCreateResponse } from "@core/core/data/lehrer/LehrerUnterrichtCreateResponse";
import type { LehrerUnterrichtDeleteRequest } from "@core/core/data/lehrer/LehrerUnterrichtDeleteRequest";
import { LehrerUnterrichtDeleteResponse } from "@core/core/data/lehrer/LehrerUnterrichtDeleteResponse";
import { UserNotificationException } from "@core/core/exceptions/UserNotificationException";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import type { List } from "@core/java/util/List";
import type { ValidationResult } from "@ui/validation/ValidationResult";

import { AuswahlKatalog } from "~/states/AuswahlKatalog";
import type { GenericAuswahlHost } from "~/states/GenericAuswahlState";
import { KlassenUnterrichtsdatenState } from "~/states/klassen/KlassenUnterrichtsdatenState";

const server = vi.hoisted(() => ({
	getKlassenUnterrichtsdaten: vi.fn(),
	checkLehrerUnterricht: vi.fn(),
	addLehrerUnterricht: vi.fn(),
	patchLehrerUnterrichtLehrer: vi.fn(),
	checkLehrerUnterrichtKursart: vi.fn(),
	patchLehrerUnterrichtKursart: vi.fn(),
	checkDeleteLehrerUnterricht: vi.fn(),
	deleteLehrerUnterricht: vi.fn(),
	getKurseFuerAbschnitt: vi.fn(),
	addKurs: vi.fn(),
	getKursSchuelerZuordnung: vi.fn(),
	removeKursSchueler: vi.fn(),
	patchKurse: vi.fn(),
	addStundentafel: vi.fn(),
}));
const kontext = vi.hoisted(() => ({
	schulform: null as unknown,
	kompetenzen: null as Set<unknown> | null,
	jahrgaenge: new Map<number, object>(),
	faecher: new Map<number, object>(),
}));
const doRoute = vi.hoisted(() => vi.fn());
const initKatalog = vi.hoisted(() => vi.fn());

vi.mock("~/router/Api", () => ({ api: { server, schema: "test" } }));
vi.mock("~/states/kataloge/FaecherStateImpl", () => ({ faecherStateImpl: { init: initKatalog } }));
vi.mock("~/states/kataloge/JahrgaengeStateImpl", () => ({ jahrgaengeStateImpl: { init: initKatalog } }));
vi.mock("@ui/states/BenutzerState", () => ({
	useBenutzerState: () => ({
		benutzerHatKompetenz: (k: unknown) => (kontext.kompetenzen === null) || kontext.kompetenzen.has(k), kompetenzenKlasse: new Set([20]),
	}),
}));
vi.mock("@ui/states/SchuleState", () => ({ useSchuleState: () => ({ schulform: kontext.schulform }) }));
vi.mock("@ui/states/AbschnittState", () => ({ useAbschnittState: () => ({ get: () => ({ schuljahr: 2025 }) }) }));
vi.mock("@ui/states/kataloge/JahrgaengeState", () => ({ useJahrgaengeState: () => ({ jahrgaenge: { byId: kontext.jahrgaenge, list: [...kontext.jahrgaenge.values()] } }) }));
vi.mock("@ui/states/kataloge/FaecherState", () => ({ useFaecherState: () => ({ faecher: { byId: kontext.faecher, list: [...kontext.faecher.values()] } }) }));
vi.mock("~/router/RouteManager", () => ({ RouteManager: { doRoute } }));
vi.mock("~/router/apps/kurse/RouteKurse", () => ({ routeKurse: { getRoute: (params: object) => ({ name: "kurse", params }) } }));
vi.mock("~/router/apps/schueler/lernabschnitte/RouteSchuelerLernabschnittLeistungen", () => ({
	routeSchuelerLernabschnittLeistungen: { getRoute: (params: object) => ({ name: "leistungen", params }) },
}));

const ID_KLASSE = 20;
const ID_ABSCHNITT = 3;
const [DEUTSCH, MATHE, ENGLISCH, RELIGION, PHILOSOPHIE, FRANZOESISCH, LATEIN, INFORMATIK, PRAKT_PHILOSOPHIE] = [1, 2, 3, 4, 5, 6, 7, 8, 9];
const [LEHRER_A, LEHRER_B] = [51, 52];

function schueler(id: number, status: SchuelerStatus = SchuelerStatus.AKTIV): Schueler {
	return Object.assign(new Schueler(), { id, nachname: `N${id}`, vorname: `V${id}`, status: status.daten(2025)!.id });
}

let idLeistung = 0;

function leistung(idSchueler: number, idFach: number, idLehrer: number | null, weitere: Partial<KlassenUnterrichtLeistungsdaten> = {}): KlassenUnterrichtLeistungsdaten {
	return Object.assign(new KlassenUnterrichtLeistungsdaten(), {
		id: ++idLeistung, idSchueler, idFach, idLehrer, kursart: "PUK", kursartAllg: "PUK", wochenstunden: 3, ...weitere,
	});
}

function kurs(id: number, idFach: number, idLehrer: number | null, idsSchueler: number[], weitere: Partial<KursDaten> = {}): KursDaten {
	const k = Object.assign(new KursDaten(), { id, kuerzel: `Kurs${id}`, idFach, idLehrer, kursartAllg: "PUT", wochenstunden: 2, ...weitere });
	k.idJahrgaenge.add(1);
	idsSchueler.forEach(idSchueler => k.schueler.add(schueler(idSchueler)));
	return k;
}

function daten(alleSchueler: Schueler[], leistungen: KlassenUnterrichtLeistungsdaten[], kurse: KursDaten[] = []): KlassenUnterrichtsdaten {
	const result = Object.assign(new KlassenUnterrichtsdaten(), { idKlasse: ID_KLASSE, idSchuljahresabschnitt: ID_ABSCHNITT });
	alleSchueler.forEach(s => result.schueler.add(s));
	leistungen.forEach(ld => result.leistungsdaten.add(ld));
	kurse.forEach(k => result.kurse.add(k));
	return result;
}

function ids(eintraege: { schueler: Schueler }[]): number[] {
	return eintraege.map(e => e.schueler.id);
}

function texte(validation: ValidationResult): (string | null)[] {
	return [...validation.fehler].map(f => f.getFehlermeldung());
}

/**
 * Prüft den State für den Unterricht einer Klasse.
 */
describe("KlassenUnterrichtsdatenState", () => {

	let state: KlassenUnterrichtsdatenState;

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
		kontext.schulform = Schulform.GY;
		kontext.jahrgaenge.set(1, { id: 1, kuerzel: "05", sortierung: 1, idJahrgangStatistik: null });
		kontext.faecher.set(DEUTSCH, { id: DEUTSCH, kuerzel: "D", kuerzelStatistik: "D", sortierung: 1 });
		kontext.faecher.set(MATHE, { id: MATHE, kuerzel: "M", kuerzelStatistik: "M", sortierung: 3 });
		kontext.faecher.set(ENGLISCH, { id: ENGLISCH, kuerzel: "E", kuerzelStatistik: "E", sortierung: 2 });
		kontext.faecher.set(RELIGION, { id: RELIGION, kuerzel: "KR", kuerzelStatistik: "KR", sortierung: 4 });
		// Die Kürzel der Schule sind frei gewählt, maßgeblich ist das Fach der Statistik
		kontext.faecher.set(PHILOSOPHIE, { id: PHILOSOPHIE, kuerzel: "PL", kuerzelStatistik: "PL", sortierung: 5 });
		kontext.faecher.set(FRANZOESISCH, { id: FRANZOESISCH, kuerzel: "F6", kuerzelStatistik: "F6", sortierung: 6 });
		kontext.faecher.set(LATEIN, { id: LATEIN, kuerzel: "L6", kuerzelStatistik: "L6", sortierung: 7 });
		kontext.faecher.set(INFORMATIK, { id: INFORMATIK, kuerzel: "IF", kuerzelStatistik: "IF", sortierung: 8 });
		kontext.faecher.set(PRAKT_PHILOSOPHIE, { id: PRAKT_PHILOSOPHIE, kuerzel: "PHIL", kuerzelStatistik: "PP", sortierung: 9 });
	});

	beforeEach(() => {
		vi.clearAllMocks();
		kontext.kompetenzen = null;
		const lehrer = new AuswahlKatalog<LehrerListeEintrag>(l => l.id, { compare: (a, b) => a.kuerzel.localeCompare(b.kuerzel) });
		lehrer.set([Object.assign(new LehrerListeEintrag(), { id: LEHRER_B, kuerzel: "BBB", istSichtbar: true }),
			Object.assign(new LehrerListeEintrag(), { id: LEHRER_A, kuerzel: "AAA", istSichtbar: true })]);
		const host = { onSelect: () => () => undefined, updateEntry: vi.fn(), getEntry: () => null } as unknown as GenericAuswahlHost<KlassenListeEintrag>;
		state = new KlassenUnterrichtsdatenState(host, lehrer, () => Object.assign(new KlassenDaten(),
			{ id: ID_KLASSE, kuerzel: "5a", idJahrgang: 1, idSchuljahresabschnitt: ID_ABSCHNITT }));
	});

	describe("Klassenunterricht", () => {

		test("Eine Zeile je Fach, Kursart und Lehrkraft, sortiert nach Fach, Kursart und Lehrkraft", () => {
			state.setDaten(daten([schueler(1), schueler(2), schueler(3)], [
				leistung(1, MATHE, LEHRER_B), leistung(2, MATHE, LEHRER_A), leistung(3, MATHE, null), leistung(1, MATHE, LEHRER_B, { kursart: "AGG" }),
				leistung(1, ENGLISCH, LEHRER_B), leistung(2, DEUTSCH, null, { kursart: null }),
			]));

			expect(state.klassenunterricht.map(r => [state.getKuerzelFach(r.idFach), r.kursart, state.getKuerzelLehrer(r.idLehrer)])).toEqual([
				["D", null, ""], ["E", "PUK", "BBB"], ["M", "AGG", "BBB"], ["M", "PUK", "AAA"], ["M", "PUK", "BBB"], ["M", "PUK", ""],
			]);
		});

		test("Wochenstunden sind der größte Wert, die Zusatzkräfte werden gesammelt", () => {
			state.setDaten(daten([schueler(1), schueler(2)], [
				leistung(1, MATHE, LEHRER_A, { wochenstunden: 4, idZusatzkraft: LEHRER_B }), leistung(2, MATHE, LEHRER_A, { wochenstunden: 3, idZusatzkraft: LEHRER_B }),
			]));

			expect(state.klassenunterricht).toHaveLength(1);
			expect(state.klassenunterricht[0]).toMatchObject({ wochenstunden: 4, idsZusatzkraefte: [LEHRER_B] });
			expect(state.klassenunterricht[0].validation.hasFehler).toBe(false);
		});

		test("Hinweis, wenn Schülern das Fach fehlt oder es bei einer anderen Lehrkraft eingetragen ist", () => {
			state.setDaten(daten([schueler(3), schueler(2), schueler(1), schueler(4)], [
				leistung(1, MATHE, LEHRER_A), leistung(2, MATHE, LEHRER_A), leistung(3, MATHE, LEHRER_B),
			]));

			const [row] = state.klassenunterricht;
			expect([ids(row.schueler), ids(row.schuelerAbweichend), ids(row.schuelerOhneFach)]).toEqual([[1, 2], [3], [4]]);
			expect(texte(row.validation)).toEqual(["Ein Schüler der Klasse hat keine Leistungsdaten in diesem Fach.",
				"Bei einem Schüler der Klasse ist das Fach bei einer anderen Lehrkraft oder mit einer anderen Kursart eingetragen."]);
		});

		test("Hinweise nur für Schüler mit dem Status aktiv oder extern", () => {
			state.setDaten(daten([schueler(1), schueler(2, SchuelerStatus.EXTERN), schueler(3, SchuelerStatus.ABGANG), schueler(4, SchuelerStatus.BEURLAUBT)],
				[leistung(1, MATHE, LEHRER_A)]));

			expect(ids(state.klassenunterricht[0].schuelerOhneFach)).toEqual([2]);
		});

		test("Ein Fach im Kurs gilt nicht als fehlend", () => {
			state.setDaten(daten([schueler(1), schueler(2)], [leistung(1, RELIGION, LEHRER_A), leistung(2, RELIGION, LEHRER_B, { idKurs: 30, kursart: "PUT" })],
				[kurs(30, RELIGION, LEHRER_B, [2])]));

			expect(state.klassenunterricht).toHaveLength(1);
			expect(state.klassenunterricht[0].validation.hasFehler).toBe(false);
		});

		test("E und G im selben Fach: Hinweis nur bei verschiedenen Lehrkräften", () => {
			const e = { kursart: "E", kursartAllg: "DK" };
			const g = { kursart: "G", kursartAllg: "DK" };
			state.setDaten(daten([schueler(1), schueler(2)], [
				leistung(1, MATHE, LEHRER_A, e), leistung(2, MATHE, LEHRER_A, g), leistung(1, ENGLISCH, LEHRER_A, e), leistung(2, ENGLISCH, LEHRER_B, g),
			]));

			expect(state.klassenunterricht.map(r => [state.getKuerzelFach(r.idFach), r.kursart, r.validation.hasFehler]))
				.toEqual([["E", "E", true], ["E", "G", true], ["M", "E", false], ["M", "G", false]]);
		});

	});

	describe("Kursunterricht", () => {

		const imKurs = { idKurs: 30, kursart: "PUT", kursartAllg: "PUT", wochenstunden: 2 };

		test("Kurse mit Schülern der Klasse und getrennt davon die Schüler anderer Klassen", () => {
			state.setDaten(daten([schueler(2), schueler(1)], [leistung(1, RELIGION, LEHRER_A, imKurs), leistung(2, RELIGION, LEHRER_A, imKurs)],
				[kurs(30, RELIGION, LEHRER_A, [9, 2, 1, 8])]));

			const [row] = state.kursunterricht;
			expect([ids(row.schueler), row.schuelerAndereKlassen.map(s => s.id)]).toEqual([[1, 2], [8, 9]]);
			expect(row.validation.hasFehler).toBe(false);
			expect(state.klassenunterricht).toEqual([]);
		});

		test("Hinweis, wenn in den Leistungsdaten eine andere Lehrkraft als die Kursleitung eingetragen ist", () => {
			state.setDaten(daten([schueler(1), schueler(2)], [leistung(1, RELIGION, LEHRER_A, imKurs), leistung(2, RELIGION, null, imKurs)],
				[kurs(30, RELIGION, LEHRER_A, [1, 2])]));

			expect(ids(state.kursunterricht[0].schuelerAbweichend)).toEqual([2]);
			expect(texte(state.kursunterricht[0].validation)).toEqual(["Bei einem Schüler der Klasse ist in den Leistungsdaten eine andere Lehrkraft als die Kursleitung eingetragen."]);
		});

		test("Hinweis, wenn Kursart oder Wochenstunden in den Leistungsdaten vom Kurs abweichen", () => {
			state.setDaten(daten([schueler(1), schueler(2), schueler(3), schueler(4)], [
				leistung(1, RELIGION, LEHRER_A, imKurs), leistung(2, RELIGION, LEHRER_A, { ...imKurs, kursart: "PUK", kursartAllg: "PUK" }),
				leistung(3, RELIGION, LEHRER_A, { ...imKurs, wochenstunden: 3 }), leistung(4, RELIGION, LEHRER_A, { ...imKurs, kursart: null, kursartAllg: null, wochenstunden: 0 }),
			], [kurs(30, RELIGION, LEHRER_A, [1, 2, 3, 4])]));

			const [row] = state.kursunterricht;
			expect(row.schuelerAbweichend).toEqual([]);
			expect(row.schuelerAbweichendeAngaben.map(s => [s.schueler.id, s.abweichung])).toEqual([
				[2, "PUK statt PUT"], [3, "3 statt 2 Std."], [4, "— statt PUT, 0 statt 2 Std."],
			]);
			expect(texte(row.validation)).toEqual(["Bei 3 Schülern der Klasse weichen Kursart oder Wochenstunden in den Leistungsdaten vom Kurs ab."]);
		});

		test.each([
			// Kursart des Kurses, spezielle und allgemeine Kursart der Leistungsdaten, Abweichung
			["DK", "E", "E", undefined], ["DK", "G", "G", undefined], ["DK", "E", "DK", undefined], ["E", "E", "DK", undefined],
			["E", "G", "DK", "G statt E"], ["E", "G", "G", "G statt E"], ["DK", "PUK", "PUK", "PUK statt DK"], ["GK", "GKM", "GK", undefined],
			["", "PUK", "PUK", undefined],
		])("Kursart: Kurs %s, Leistungsdaten %s (%s) ergibt %s", (kursartKurs, kursart, kursartAllg, abweichung) => {
			state.setDaten(daten([schueler(1)], [leistung(1, MATHE, LEHRER_A, { ...imKurs, kursart, kursartAllg })],
				[kurs(30, MATHE, LEHRER_A, [1], { kursartAllg: kursartKurs })]));

			expect(state.kursunterricht[0].schuelerAbweichendeAngaben.map(s => s.abweichung)).toEqual((abweichung === undefined) ? [] : [abweichung]);
			expect(state.kursunterricht[0].validation.hasFehler).toBe(abweichung !== undefined);
		});

	});

	describe("Klassenunterricht bearbeiten", () => {

		beforeEach(() => {
			const geladen = daten([schueler(2), schueler(1), schueler(3)], [leistung(1, MATHE, LEHRER_A), leistung(2, MATHE, null)]);
			server.getKlassenUnterrichtsdaten.mockResolvedValue(geladen);
			state.setDaten(geladen);
		});

		test.each([
			["setzen", 1, null, LEHRER_B], ["ersetzen", 0, LEHRER_A, LEHRER_B], ["austragen", 0, LEHRER_A, null],
		])("Lehrkraft %s: Nur für die Schüler dieser Zeile, danach wird neu geladen", async (_, index, idLehrer, idLehrerNeu) => {
			await state.patchLehrerKlassenunterricht(state.klassenunterricht[index], idLehrerNeu);

			expect(server.patchLehrerUnterrichtLehrer).toHaveBeenCalledExactlyOnceWith(expect.objectContaining(
				{ idLehrer, idLehrerNeu, idKlasse: ID_KLASSE, idFach: MATHE, kursart: "PUK", idKurs: null, istZusatzkraft: false }), "test", ID_ABSCHNITT);
			expect(server.getKlassenUnterrichtsdaten).toHaveBeenCalledTimes(1);
		});

		test("Lehrkraft: Ohne Änderung erfolgt keine Anfrage", async () => {
			await state.patchLehrerKlassenunterricht(state.klassenunterricht[0], LEHRER_A);
			expect(server.patchLehrerUnterrichtLehrer).not.toHaveBeenCalled();
		});

		test("Kursart: Prüfung und Änderung betreffen nur Fach, Kursart und Lehrkraft der Zeile, danach wird neu geladen", async () => {
			const request = { idLehrer: null, idKlasse: ID_KLASSE, idFach: MATHE, kursart: "PUK", kursartNeu: "AGG" };

			await state.checkKursartKlassenunterricht(state.klassenunterricht[1], "AGG");
			expect(server.checkLehrerUnterrichtKursart).toHaveBeenCalledExactlyOnceWith(expect.objectContaining(request), "test", ID_ABSCHNITT);
			expect(server.getKlassenUnterrichtsdaten).not.toHaveBeenCalled();

			await state.patchKursartKlassenunterricht(state.klassenunterricht[1], "AGG");
			expect(server.patchLehrerUnterrichtKursart).toHaveBeenCalledExactlyOnceWith(expect.objectContaining(request), "test", ID_ABSCHNITT);
			expect(server.getKlassenUnterrichtsdaten).toHaveBeenCalledTimes(1);
		});

		test("Kursart: Änderbar mit Kompetenz, in der gymnasialen Oberstufe nicht", () => {
			expect(state.canChangeKursart).toBe(true);
			kontext.kompetenzen = new Set();
			expect(state.canChangeKursart).toBe(false);
			kontext.kompetenzen = null;
			const jahrgang = kontext.jahrgaenge.get(1)!;
			kontext.jahrgaenge.set(1, { ...jahrgang, idJahrgangStatistik: Jahrgaenge.EF.daten(2025)!.id, kuerzelStatistik: "EF" });
			expect(state.canChangeKursart).toBe(false);
			kontext.jahrgaenge.set(1, jahrgang);
		});

		test.each([[LEHRER_A], [null]])("Anlegen mit Lehrkraft %s", async (idLehrer) => {
			const request = state.createKlassenunterricht([1, 3], ENGLISCH, "PUK", idLehrer, 4);
			expect([...request.idsSchueler]).toEqual([1, 3]);
			expect(request).toMatchObject({ idFach: ENGLISCH, kursart: "PUK", idLehrer, wochenstunden: 4, idKurs: null });

			await state.addUnterricht(request);
			expect(server.addLehrerUnterricht).toHaveBeenCalledExactlyOnceWith(request, "test", ID_ABSCHNITT);
			expect(server.getKlassenUnterrichtsdaten).toHaveBeenCalledTimes(1);
		});

		test("Entfernen: Die Anfrage betrifft nur Fach, Kursart und Lehrkraft der Zeile", async () => {
			const request = state.createUnterrichtDelete(state.klassenunterricht[1]);
			expect(request).toMatchObject({ idLehrer: null, idKlasse: ID_KLASSE, idFach: MATHE, kursart: "PUK", idKurs: null });

			await state.checkDeleteUnterricht(request);
			expect(server.checkDeleteLehrerUnterricht).toHaveBeenCalledWith(request, "test", ID_ABSCHNITT);
			await state.deleteUnterricht(request);
			expect(server.deleteLehrerUnterricht).toHaveBeenCalledWith(request, "test", ID_ABSCHNITT);
			expect(server.getKlassenUnterrichtsdaten).toHaveBeenCalledTimes(1);
		});

		test("Prüfung: Ein Konflikt wird mit der Begründung des Servers gemeldet, andere Fehler unverändert", async () => {
			const request = state.createUnterrichtDelete(state.klassenunterricht[0]);
			server.checkDeleteLehrerUnterricht.mockRejectedValueOnce(new OpenApiError(new Response("Begründung", { status: 409 })));
			await expect(state.checkDeleteUnterricht(request)).rejects.toEqual(new UserNotificationException("Begründung"));

			const fehler = new OpenApiError(new Response("Fehler", { status: 500 }));
			server.checkDeleteLehrerUnterricht.mockRejectedValueOnce(fehler);
			await expect(state.checkDeleteUnterricht(request)).rejects.toBe(fehler);
		});

		test("Einzelne Schüler: Entfernen nur bei den angegebenen, gesperrt sind Schüler mit erfassten Daten", async () => {
			const [row] = state.klassenunterricht;
			const ergebnis = new LehrerUnterrichtDeleteResponse();
			ergebnis.idsSchuelerMitNoten.add(1);
			server.checkDeleteLehrerUnterricht.mockResolvedValue(ergebnis);
			expect([...(await state.loadGesperrteSchuelerKlassenunterricht(row)).keys()]).toEqual([1]);

			await state.removeSchuelerFromKlassenunterricht(row, [1]);
			const [request] = server.deleteLehrerUnterricht.mock.calls[0] as [LehrerUnterrichtDeleteRequest];
			expect(request).toMatchObject({ idLehrer: LEHRER_A, idKlasse: ID_KLASSE, idFach: MATHE, kursart: "PUK", idKurs: null });
			expect([...request.idsSchueler!]).toEqual([1]);
			expect(server.getKlassenUnterrichtsdaten).toHaveBeenCalledTimes(1);
		});

		test("Einzelne Schüler: Ergänzt wird mit Kursart, Lehrkraft und Wochenstunden der Zeile", async () => {
			const [row] = state.klassenunterricht;
			await state.addSchuelerToKlassenunterricht(row, [3]);
			const [request] = server.addLehrerUnterricht.mock.calls[0] as [LehrerUnterrichtCreateRequest];
			expect(request).toMatchObject({ idFach: MATHE, kursart: "PUK", idLehrer: LEHRER_A, wochenstunden: row.wochenstunden, idKurs: null });
			expect([...request.idsSchueler]).toEqual([3]);
		});

		test("Einzelne Schüler: Ohne Kursart in der Zeile wird auch ohne Kursart ergänzt", async () => {
			state.setDaten(daten([schueler(1), schueler(3)], [leistung(1, MATHE, LEHRER_A, { kursart: null, kursartAllg: null })]));
			await state.addSchuelerToKlassenunterricht(state.klassenunterricht[0], [3]);
			const [request] = server.addLehrerUnterricht.mock.calls[0] as [LehrerUnterrichtCreateRequest];
			expect(request.kursart).toBeNull();
		});

		test("Anlegen: Die Kursart ist nur an Schulformen erforderlich, die den Unterricht im Klassenverband (PUK) kennen", () => {
			try {
				const ohneKlassenverband = [Schulform.FW, Schulform.HI, Schulform.WB, Schulform.WF];
				for (const schulform of [...ohneKlassenverband, Schulform.GY, Schulform.GE, Schulform.BK, Schulform.G]) {
					kontext.schulform = schulform;
					expect(state.istKursartErforderlich).toBe(!ohneKlassenverband.includes(schulform));
				}
			} finally {
				kontext.schulform = Schulform.GY;
			}
		});

		test("Einzelne Schüler: Die aktuelle Zeile wird nach dem Laden wiedergefunden, ohne Schüler gibt es sie nicht mehr", () => {
			const [row] = state.klassenunterricht;
			state.setDaten(daten([schueler(1), schueler(3)], [leistung(1, MATHE, LEHRER_A), leistung(3, MATHE, LEHRER_A)]));
			expect(state.findKlassenunterricht(row)?.schueler.map(s => s.schueler.id)).toEqual([1, 3]);
			state.setDaten(daten([schueler(1)], [leistung(1, MATHE, null)]));
			expect(state.findKlassenunterricht(row)).toBeNull();
		});

		test("Die Namen der Schüler sind sortiert", () => {
			expect(state.getSchuelerNames([3, 1])).toEqual([{ id: 1, name: "N1, V1" }, { id: 3, name: "N3, V3" }]);
		});

		test("Vorausgewählt werden nur aktive und externe Schüler, die das Fach noch nicht belegt haben", () => {
			state.setDaten(daten([schueler(1), schueler(2, SchuelerStatus.EXTERN), schueler(3, SchuelerStatus.ABGANG), schueler(4)], []));
			const ergebnis = new LehrerUnterrichtCreateResponse();
			[1, 2, 3, 4].forEach(id => ergebnis.idsSchuelerAnzulegen.add(id));
			ergebnis.idsSchuelerFachBelegtHinweis.add(4);
			expect(state.getVorauswahlKlassenunterricht(ergebnis)).toEqual([1, 2]);
			expect([1, 2, 3, 99].map(id => state.getHinweisStatus(id))).toEqual([null, null, SchuelerStatus.ABGANG.daten(2025)!.text, null]);
		});

		test("Auswahl der Lehrkräfte: Bereits eingetragene bleiben auch dann wählbar, wenn sie nicht zum Schuljahresabschnitt gehören", () => {
			state.setDaten(daten([schueler(1)], [leistung(1, MATHE, 99)]));
			expect(state.lehrkraefte.map(l => state.getTextLehrkraft(l)).sort()).toEqual(["#99", "AAA", "BBB"]);
		});

		test("Kompetenz: Alle Leistungsdaten oder funktionsbezogen für diese Klasse", () => {
			kontext.kompetenzen = new Set();
			expect(state.hatKompetenzUnterricht).toBe(false);
			kontext.kompetenzen = new Set([BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN]);
			expect(state.hatKompetenzUnterricht).toBe(true);
		});

	});

	describe("Kursunterricht bearbeiten", () => {

		beforeEach(() => {
			const geladen = daten([schueler(2), schueler(1)], [leistung(1, RELIGION, LEHRER_A, { idKurs: 30 }), leistung(2, RELIGION, LEHRER_A, { idKurs: 30 })],
				[kurs(30, RELIGION, LEHRER_A, [1, 2, 9])]);
			server.getKlassenUnterrichtsdaten.mockResolvedValue(geladen);
			state.setDaten(geladen);
		});

		test.each([[LEHRER_B], [null]])("Kursleitung ändern in %s: Die Anfrage betrifft den Kurs, danach wird neu geladen", async (idLehrerNeu) => {
			await state.patchKursleitung(state.kursunterricht[0], idLehrerNeu);
			expect(server.patchLehrerUnterrichtLehrer).toHaveBeenCalledExactlyOnceWith(
				expect.objectContaining({ idLehrer: LEHRER_A, idLehrerNeu, idKurs: 30, idKlasse: null }), "test", ID_ABSCHNITT);
			expect(server.getKlassenUnterrichtsdaten).toHaveBeenCalledTimes(1);
		});

		test("Kursart ändern: Geändert wird nur die Kursart des Kurses, danach wird neu geladen, ohne Änderung erfolgt keine Anfrage", async () => {
			await state.patchKursartKurs(state.kursunterricht[0], "PUT");
			expect(server.patchKurse).not.toHaveBeenCalled();

			await state.patchKursartKurs(state.kursunterricht[0], "WPII");
			expect(server.patchKurse).toHaveBeenCalledTimes(1);
			expect([...server.patchKurse.mock.calls[0][0] as List<object>]).toEqual([{ id: 30, kursartAllg: "WPII" }]);
			expect(server.getKlassenUnterrichtsdaten).toHaveBeenCalledTimes(1);
		});

		test("Anlegen: Fach, Kursart und Lehrkraft bestimmt der Kurs, bei einem noch nicht angelegten Kurs wird Kursunterricht geprüft", () => {
			expect(state.createKursunterricht([1], state.kursunterricht[0].kurs)).toMatchObject({ idKurs: 30, idFach: RELIGION, idLehrer: null, kursart: null });
			expect(state.createPruefungNeuerKurs([1], MATHE, "E")).toMatchObject({ idKurs: null, idFach: MATHE, kursart: "E", istKursunterricht: true });
		});

		test("Neuer Kurs: Er ist sichtbar im Abschnitt der Klasse, die Kursleitung ist optional", async () => {
			await state.addKurs({ kuerzel: "KR-05", wochenstunden: 2, idLehrer: LEHRER_A });
			await state.addKurs({ kuerzel: "ER-05", wochenstunden: 2 });
			expect(server.addKurs).toHaveBeenNthCalledWith(1, { kuerzel: "KR-05", wochenstunden: 2, idLehrer: LEHRER_A, wochenstundenLehrer: 2,
				idSchuljahresabschnitt: ID_ABSCHNITT, istSichtbar: true }, "test");
			expect(server.addKurs).toHaveBeenNthCalledWith(2, expect.objectContaining({ kuerzel: "ER-05", idLehrer: null, wochenstundenLehrer: 0 }), "test");
		});

		test("Kurse zur Auswahl: Nur Kurse des Jahrgangs der Klasse und jahrgangsübergreifende Kurse", () => {
			const andererJahrgang = kurs(31, RELIGION, null, []);
			andererJahrgang.idJahrgaenge.clear();
			andererJahrgang.idJahrgaenge.add(2);
			const uebergreifend = kurs(32, RELIGION, null, []);
			uebergreifend.idJahrgaenge.add(2);
			const ohneJahrgang = kurs(33, RELIGION, null, []);
			ohneJahrgang.idJahrgaenge.clear();
			expect([kurs(30, RELIGION, null, []), andererJahrgang, uebergreifend, ohneJahrgang].map(k => state.isKursForKlasse(k))).toEqual([true, false, true, true]);
		});

		test("Herausnehmen: Gesperrt sind Schüler mit erfassten Daten; die Leistungsdaten werden gelöscht", async () => {
			const zuordnung = new KursSchuelerZuordnung();
			for (const id of [9, 2, 1]) {
				zuordnung.schueler.add(Object.assign(new KursSchuelerZuordnungEintrag(), { idSchueler: id, hatErfassteDaten: id === 1 }));
			}
			server.getKursSchuelerZuordnung.mockResolvedValue(zuordnung);
			const [row] = state.kursunterricht;
			expect([...(await state.loadGesperrteSchuelerKurs(row.kurs)).keys()]).toEqual([1]);

			await state.removeSchuelerFromKurs(row.kurs, [2]);
			const [request, schema, idKurs] = server.removeKursSchueler.mock.calls[0] as [KursSchuelerZuordnungRequest, string, number];
			expect([[...request.idsSchueler], request.leistungsdatenLoeschen, request.sperreBeiErfasstenDaten, schema, idKurs]).toEqual([[2], true, true, "test", 30]);
			expect(server.getKlassenUnterrichtsdaten).toHaveBeenCalledTimes(1);
		});

		test("Ergänzen: Angeboten werden die Schüler der Klasse außerhalb des Kurses, zugeordnet wird dem Kurs der Zeile", async () => {
			state.setDaten(daten([schueler(3), schueler(2), schueler(1)], [leistung(1, RELIGION, LEHRER_A, { idKurs: 30 })], [kurs(30, RELIGION, LEHRER_A, [1, 9])]));
			const row = state.findKursunterricht(30)!;
			expect(state.getSchuelerNichtImKurs(row).map(s => s.id)).toEqual([2, 3]);
			expect(state.findKursunterricht(31)).toBeNull();

			await state.addSchuelerToKurs(row.kurs, [3]);
			const [request] = server.addLehrerUnterricht.mock.calls[0] as [LehrerUnterrichtCreateRequest];
			expect([request.idKurs, [...request.idsSchueler]]).toEqual([30, [3]]);
			expect(server.getKlassenUnterrichtsdaten).toHaveBeenCalledTimes(1);
		});

		test("Kurs entfernen: Die Klasse wird angegeben, damit der Server Schüler anderer Klassen erkennt", () => {
			expect(state.createUnterrichtDelete(state.kursunterricht[0])).toMatchObject({ idLehrer: LEHRER_A, idKurs: 30, idKlasse: ID_KLASSE });
		});

		test("Kompetenz: Zusätzlich zu den Leistungsdaten ist die Unterrichtsverteilung nötig", () => {
			kontext.kompetenzen = new Set([BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN]);
			expect(state.hatKompetenzKurse).toBe(false);
			kontext.kompetenzen.add(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN);
			expect(state.hatKompetenzKurse).toBe(true);
		});

	});

	describe("Kursgruppen", () => {

		/** Setzt eine Klasse mit den Schülern 1 bis 4 und gibt zu den Gruppen die Bezeichnung und die Schüler ohne Kurs zurück */
		function getGruppen(leistungen: KlassenUnterrichtLeistungsdaten[], kurse: KursDaten[]): [string, number[]][] {
			state.setDaten(daten([schueler(3), schueler(1), schueler(2), schueler(4)], leistungen, kurse));
			return state.kursgruppen.map(g => [g.bezeichnung, g.schuelerOhneKurs.map(s => s.id)]);
		}

		/** Erstellt einen Kurs mit den Leistungsdaten seiner Schüler */
		function belege(id: number, idFach: number, kursartAllg: string, idsSchueler: number[], schienen: number[] = [], kursart: string = kursartAllg): { kurs: KursDaten, leistungen: KlassenUnterrichtLeistungsdaten[] } {
			const k = kurs(id, idFach, LEHRER_A, idsSchueler, { kursartAllg });
			schienen.forEach(schiene => k.schienen.add(schiene));
			return { kurs: k, leistungen: idsSchueler.map(idSchueler => leistung(idSchueler, idFach, LEHRER_A, { idKurs: id, kursart, kursartAllg })) };
		}

		function getGruppenZuKursen(belegungen: ReturnType<typeof belege>[], weitere: KlassenUnterrichtLeistungsdaten[] = []): [string, number[]][] {
			return getGruppen([...belegungen.flatMap(b => b.leistungen), ...weitere], belegungen.map(b => b.kurs));
		}

		test("Ohne Kurse gibt es keine Gruppen, auch wenn der Unterricht im Klassenverband unvollständig ist", () => {
			expect(getGruppen([leistung(1, RELIGION, LEHRER_A)], [])).toEqual([]);
		});

		test("In der gymnasialen Oberstufe gibt es keine Gruppen", () => {
			const jahrgang = kontext.jahrgaenge.get(1) as { idJahrgangStatistik: number | null };
			jahrgang.idJahrgangStatistik = Jahrgaenge.EF.daten(2025)!.id;
			try {
				expect(getGruppenZuKursen([belege(30, RELIGION, "GK", [1], [1])])).toEqual([]);
			} finally {
				jahrgang.idJahrgangStatistik = null;
			}
		});

		test("Religion und Praktische Philosophie über das Fach der Statistik, Philosophie gehört nicht dazu", () => {
			expect(getGruppenZuKursen([belege(30, RELIGION, "PUT", [1]), belege(31, PRAKT_PHILOSOPHIE, "PUT", [2])],
				[leistung(3, PHILOSOPHIE, LEHRER_A, { kursart: "PUT" })])).toEqual([["Religion / Praktische Philosophie", [3, 4]]]);
			expect(state.kursgruppen[0].kurse.map(k => k.id)).toEqual([30, 31]);
			expect(texte(state.kursgruppen[0].validation)).toEqual(["2 Schüler der Klasse haben keinen Kurs dieser Gruppe."]);
		});

		test("Unterricht im Klassenverband zählt wie ein Kurs", () => {
			expect(getGruppenZuKursen([belege(30, RELIGION, "PUT", [1])], [leistung(2, RELIGION, LEHRER_B), leistung(3, PRAKT_PHILOSOPHIE, LEHRER_B)]))
				.toEqual([["Religion / Praktische Philosophie", [4]]]);
		});

		test("Zweite Fremdsprache: Sprachen mit PUT oder WPIGY und EF2, andere Fächer mit PUT gehören nicht dazu", () => {
			expect(getGruppenZuKursen([belege(30, FRANZOESISCH, "PUT", [1]), belege(31, LATEIN, "WPIGY", [2]), belege(32, DEUTSCH, "EF2", [3]),
				belege(33, INFORMATIK, "PUT", [4])], [leistung(4, ENGLISCH, LEHRER_A)])).toEqual([["Zweite Fremdsprache", [4]]]);
		});

		test("Zweite Fremdsprache: Dieselbe Sprache im Klassenverband genügt", () => {
			expect(getGruppenZuKursen([belege(30, FRANZOESISCH, "PUT", [1, 2])], [leistung(3, FRANZOESISCH, LEHRER_A), leistung(4, ENGLISCH, LEHRER_A)]))
				.toEqual([["Zweite Fremdsprache", [4]]]);
		});

		test("Wahlpflichtbereiche: WP I, WP II und übriger Wahlpflichtunterricht werden getrennt betrachtet", () => {
			expect(getGruppenZuKursen([belege(30, INFORMATIK, "WPI", [1]), belege(31, FRANZOESISCH, "WP1FS", [2]), belege(32, INFORMATIK, "WPII", [1, 2]),
				belege(33, LATEIN, "FS3", [3]), belege(34, INFORMATIK, "WPU", [4])])).toEqual([
				["Wahlpflichtbereich I", [3, 4]], ["Wahlpflichtbereich II", [4]], ["Wahlpflichtunterricht", [1, 2, 3]],
			]);
		});

		test("Ein Kurs der Gruppe zählt auch, wenn die Kursart in den Leistungsdaten nicht zum Kurs passt", () => {
			const abweichend = belege(31, INFORMATIK, "WPII", [3]);
			Object.assign(abweichend.leistungen[0], { kursart: "PUK", kursartAllg: "PUK" });
			expect(getGruppenZuKursen([belege(30, INFORMATIK, "WPII", [1, 2]), abweichend])).toEqual([["Wahlpflichtbereich II", [4]]]);
		});

		test("E- und G-Kurse je Fach, auch wenn E und G als allgemeine Kursart eingetragen sind", () => {
			expect(getGruppenZuKursen([belege(30, MATHE, "E", [1]), belege(31, MATHE, "G", [2]), belege(32, ENGLISCH, "DK", [1, 2], [], "E")],
				[leistung(3, MATHE, LEHRER_A), leistung(4, MATHE, LEHRER_A, { kursart: "AGG" })])).toEqual([["E-/G-Kurse E", [3, 4]], ["E-/G-Kurse M", [4]]]);
		});

		test("Schienen haben Vorrang: Je Schiene die Schüler ohne Kurs in der Schiene", () => {
			expect(getGruppenZuKursen([belege(30, RELIGION, "PUT", [1, 2], [3]), belege(31, INFORMATIK, "AGG", [3], [3]), belege(32, FRANZOESISCH, "PUT", [1, 2, 3, 4], [1])]))
				.toEqual([["Schiene 1", []], ["Schiene 3", [4]]]);
			expect(state.kursgruppen.map(g => g.schiene)).toEqual([1, 3]);
			expect(state.kursgruppen[0].validation.hasFehler).toBe(false);
		});

		test("Nur teilweise eingetragene Schienen: Der Kurs mit Schiene zählt auch in der Gruppe der Kurse ohne Schiene", () => {
			expect(getGruppenZuKursen([belege(30, RELIGION, "PUT", [1, 2], [3]), belege(31, PRAKT_PHILOSOPHIE, "PUT", [3])]))
				.toEqual([["Religion / Praktische Philosophie", [4]], ["Schiene 3", [3, 4]]]);
		});

		test("Hinweise nur für Schüler mit dem Status aktiv oder extern", () => {
			const belegung = belege(30, RELIGION, "PUT", [1]);
			state.setDaten(daten([schueler(1), schueler(2, SchuelerStatus.ABGANG), schueler(3, SchuelerStatus.EXTERN)], belegung.leistungen, [belegung.kurs]));
			expect(state.kursgruppen[0].schuelerOhneKurs.map(s => s.id)).toEqual([3]);
		});

	});

	describe("Schienen nachtragen", () => {

		const ohneSchiene = (id: number, idFach: number) => kurs(id, idFach, LEHRER_A, id === 30 ? [1] : []);

		beforeEach(() => {
			const geladen = daten([schueler(1)], [leistung(1, RELIGION, LEHRER_A, { idKurs: 30, kursart: "PUT" })], [ohneSchiene(30, RELIGION)]);
			server.getKlassenUnterrichtsdaten.mockResolvedValue(geladen);
			state.setDaten(geladen);
		});

		test("Zur Auswahl stehen alle passenden Kurse des Jahrgangs ohne Schiene, auch ohne Schüler der Klasse", async () => {
			const mitSchiene = ohneSchiene(32, RELIGION);
			mitSchiene.schienen.add(4);
			const andererJahrgang = ohneSchiene(33, RELIGION);
			andererJahrgang.idJahrgaenge.clear();
			andererJahrgang.idJahrgaenge.add(2);
			server.getKurseFuerAbschnitt.mockResolvedValue([ohneSchiene(30, RELIGION), ohneSchiene(31, PRAKT_PHILOSOPHIE), mitSchiene, andererJahrgang, ohneSchiene(34, INFORMATIK)]);
			expect((await state.loadKurseWithoutSchiene(state.kursgruppen[0])).map(k => k.id)).toEqual([30, 31]);
		});

		test("Die Schienen werden in einer Anfrage eingetragen, vorhandene Schienen bleiben unverändert", async () => {
			const mitSchiene = ohneSchiene(32, RELIGION);
			mitSchiene.schienen.add(4);
			await state.addSchienen([ohneSchiene(30, RELIGION), ohneSchiene(31, PRAKT_PHILOSOPHIE), mitSchiene], [5, 2]);
			const [patches] = server.patchKurse.mock.calls[0] as [List<Partial<KursDaten>>];
			expect([...patches].map(p => [p.id, [...p.schienen ?? []]])).toEqual([[30, [2, 5]], [31, [2, 5]]]);
			expect(server.patchKurse).toHaveBeenCalledTimes(1);
			expect(server.getKlassenUnterrichtsdaten).toHaveBeenCalledTimes(1);
		});

		test("Ohne Kurse oder ohne Schienen erfolgt keine Anfrage", async () => {
			await state.addSchienen([], [1]);
			await state.addSchienen([ohneSchiene(30, RELIGION)], []);
			expect(server.patchKurse).not.toHaveBeenCalled();
		});

	});

	describe("Stundentafel aus dem Unterricht", () => {

		/** Gibt zu den Einträgen das Fach, die Kursart, die Lehrkraft und die Vorauswahl zurück */
		const getEintraege = () => state.stundentafelEintraege.map(e => [state.getKuerzelFach(e.idFach), e.kursartAllg, e.idLehrer, e.istVorausgewaehlt]);

		test("Vorausgewählt ist je Fach der Klassenunterricht mit den meisten Schülern, Kurse nicht", () => {
			state.setDaten(daten([schueler(1), schueler(2), schueler(3)], [
				leistung(1, MATHE, LEHRER_A), leistung(2, MATHE, LEHRER_B), leistung(3, MATHE, LEHRER_B), leistung(1, DEUTSCH, null, { kursart: null, kursartAllg: null }),
				leistung(1, RELIGION, LEHRER_A, { idKurs: 30 }), leistung(2, MATHE, LEHRER_A, { idKurs: 31 }),
			], [kurs(30, RELIGION, LEHRER_A, [1]), kurs(31, MATHE, LEHRER_A, [2])]));
			expect(getEintraege()).toEqual([["D", null, null, true], ["M", "PUK", LEHRER_A, false], ["M", "PUK", LEHRER_B, true], ["M", "PUT", LEHRER_A, false],
				["KR", "PUT", LEHRER_A, false]]);
		});

		test.each([["E", "DK", "E"], ["G", "G", "G"], ["GKS", "GK", "GK"], ["PUK", "PUK", "PUK"], ["PUK", "", null]])(
			"Kursart %s mit der allgemeinen Kursart %s wird als %s übernommen", (kursart, kursartAllg, erwartet) => {
				state.setDaten(daten([schueler(1)], [leistung(1, MATHE, LEHRER_A, { kursart, kursartAllg })]));
				expect(state.stundentafelEintraege.map(e => e.kursartAllg)).toEqual([erwartet]);
			});

		test("E und G im selben Fach ergeben einen Eintrag mit DK, die Lehrkraft nur, wenn sie eindeutig ist", () => {
			state.setDaten(daten([schueler(1), schueler(2)], [
				leistung(1, MATHE, LEHRER_A, { kursart: "E", kursartAllg: "DK", wochenstunden: 4 }), leistung(2, MATHE, LEHRER_B, { kursart: "G", kursartAllg: "DK", wochenstunden: 3 }),
				leistung(1, ENGLISCH, LEHRER_A, { idKurs: 30 }), leistung(2, ENGLISCH, LEHRER_A, { idKurs: 31 }),
			], [kurs(30, ENGLISCH, LEHRER_A, [1], { kursartAllg: "E" }), kurs(31, ENGLISCH, LEHRER_A, [2], { kursartAllg: "G" })]));
			expect(getEintraege()).toEqual([["E", "DK", LEHRER_A, false], ["M", "DK", null, true]]);
			expect(state.stundentafelEintraege.map(e => [e.wochenstunden, e.idsSchueler.size, e.kurse.map(k => k.id)])).toEqual([[2, 2, [30, 31]], [4, 2, []]]);
		});

		test.each([[false, null], [true, LEHRER_A]])("Anlegen in einer Anfrage für den Jahrgang der Klasse, Lehrkräfte übernehmen: %s", async (mitLehrkraeften, idLehrer) => {
			state.setDaten(daten([schueler(1)], [leistung(1, DEUTSCH, LEHRER_A, { istEpochal: true, gewichtungAllgemeinbildend: 2 }), leistung(1, MATHE, LEHRER_A)]));
			await state.addStundentafel("Tafel 5", state.stundentafelEintraege, mitLehrkraeften);
			const [request, schema] = server.addStundentafel.mock.calls[0] as [Partial<Stundentafel>, string];
			expect([request.bezeichnung, request.idJahrgang, request.idFachklasse, schema]).toEqual(["Tafel 5", 1, null, "test"]);
			expect([...request.faecher ?? []]).toMatchObject([
				{ idFach: DEUTSCH, kursartAllg: "PUK", wochenstunden: 3, istEpochal: true, gewichtungAllgemeinbildend: 2, idLehrer, sortierung: 1 },
				{ idFach: MATHE, istEpochal: false, idLehrer, sortierung: 2 },
			]);
			expect(server.addStundentafel).toHaveBeenCalledTimes(1);
		});

		test("Die Fachklasse der Klasse wird nur bei Schulformen mit Fachklassen übernommen", async () => {
			vi.spyOn(state, "klasse", "get").mockReturnValue(Object.assign(new KlassenDaten(), { id: ID_KLASSE, idJahrgang: 1, idFachklasse: 71 }));
			try {
				for (const schulform of [Schulform.BK, Schulform.SB, Schulform.HI, Schulform.GY]) {
					kontext.schulform = schulform;
					await state.addStundentafel("Tafel", [], false);
				}
			} finally {
				kontext.schulform = Schulform.GY;
			}
			expect(server.addStundentafel.mock.calls.map(([request]) => (request as Partial<Stundentafel>).idFachklasse)).toEqual([71, 71, 71, null]);
		});

		test("Kompetenz: Erforderlich ist das Ändern von Katalogen", () => {
			kontext.kompetenzen = new Set([BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN]);
			expect(state.hatKompetenzStundentafel).toBe(false);
			kontext.kompetenzen.add(BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
			expect(state.hatKompetenzStundentafel).toBe(true);
		});

	});

	test("Laden: Die Unterrichtsdaten der Klasse werden in einer Anfrage geladen, ohne Kompetenz gar nicht", async () => {
		server.getKlassenUnterrichtsdaten.mockResolvedValue(daten([schueler(1)], []));
		await state.activate(ID_KLASSE);
		expect(server.getKlassenUnterrichtsdaten).toHaveBeenCalledExactlyOnceWith("test", ID_KLASSE);
		expect(state.schueler.map(s => s.id)).toEqual([1]);

		state.deactivate();
		expect(state.hasDaten).toBe(false);
		kontext.kompetenzen = new Set();
		await state.activate(ID_KLASSE);
		expect(server.getKlassenUnterrichtsdaten).toHaveBeenCalledTimes(1);
	});

	test("Erneutes Laden: Nur der Unterricht wird geladen, die Kataloge nicht", async () => {
		state.setDaten(daten([schueler(1)], []));
		server.getKlassenUnterrichtsdaten.mockResolvedValue(daten([schueler(2), schueler(1)], []));
		initKatalog.mockClear();

		await state.reload();

		expect(state.schueler.map(s => s.id)).toEqual([1, 2]);
		expect(initKatalog).not.toHaveBeenCalled();
	});

	test("Erneutes Laden: Ohne geladene Daten, z.B. nach dem Verlassen des Reiters, wird nichts geladen", async () => {
		state.reset();
		await state.reload();
		expect(server.getKlassenUnterrichtsdaten).not.toHaveBeenCalled();
		expect(state.hasDaten).toBe(false);
	});

	test("Erneutes Laden: Eine verspätete Antwort wird nach einem Wechsel oder dem Verlassen des Reiters verworfen", async () => {
		for (const aktuell of [Object.assign(daten([schueler(2)], []), { idKlasse: ID_KLASSE + 1 }), null]) {
			state.setDaten(daten([schueler(1)], []));
			const antwort = Promise.withResolvers<KlassenUnterrichtsdaten>();
			server.getKlassenUnterrichtsdaten.mockReturnValueOnce(antwort.promise);
			const reload = state.reload();
			state.setDaten(aktuell);
			const erwartet = state.daten;
			antwort.resolve(daten([schueler(1)], []));
			await reload;
			expect(state.daten).toBe(erwartet);
		}
	});

	test("Die Schüler werden je geladenem Stand nur einmal sortiert", () => {
		state.setDaten(daten([schueler(2), schueler(1)], []));
		expect(state.schueler).toBe(state.schueler);
	});

	test("Navigation zu den Leistungsdaten im Schuljahresabschnitt der Klasse", async () => {
		state.setDaten(daten([schueler(1)], []));
		await state.gotoLeistungsdaten(1);
		expect(doRoute).toHaveBeenCalledWith({ name: "leistungen", params: { id: 1, abschnitt: ID_ABSCHNITT, wechselNr: 0 } });
	});

});
