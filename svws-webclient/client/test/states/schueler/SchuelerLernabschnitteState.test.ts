import { beforeAll, describe, expect, test, vi } from "vitest";

import { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { SchuelerLeistungsdaten } from "@core/asd/data/schueler/SchuelerLeistungsdaten";
import { SchuelerLernabschnittsdaten } from "@core/asd/data/schueler/SchuelerLernabschnittsdaten";
import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import { StundentafelTransferResponse } from "@core/core/data/jahrgang/StundentafelTransferResponse";
import { SchuelerLernabschnittListeEintrag } from "@core/core/data/schueler/SchuelerLernabschnittListeEintrag";
import { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";

import type { GenericAuswahlHost } from "~/states/GenericAuswahlState";
import { SchuelerLernabschnitteState } from "~/states/schueler/SchuelerLernabschnitteState";
import type { StundentafelnListeState } from "~/states/StundentafelnListeState";

function eintrag(id: number, schuljahresabschnitt: number, wechselNr: number = 0): SchuelerLernabschnittListeEintrag {
	return Object.assign(new SchuelerLernabschnittListeEintrag(), { id, schuljahresabschnitt, wechselNr, jahrgang: "06" });
}

function daten(id: number, schuljahresabschnitt: number): SchuelerLernabschnittsdaten {
	return Object.assign(new SchuelerLernabschnittsdaten(), { id, schuljahresabschnitt });
}

function abschnitt(id: number): Schuljahresabschnitt {
	return Object.assign(new Schuljahresabschnitt(), { id, schuljahr: 2025, abschnitt: id });
}

/** Die API-Aufrufe als eigene Mocks, damit die Prüfungen nicht auf ungebundene Methoden zugreifen */
const mocks = vi.hoisted(() => ({
	getSchuelerLernabschnittsliste: vi.fn(),
	getSchuelerLernabschnittsdatenByID: vi.fn(),
	patchSchuelerLernabschnittsdaten: vi.fn(async () => { /* nichts zu tun */ }),
	getKurseFuerAbschnitt: vi.fn(async () => new ArrayList()),
	getListKlassenDatenBySchuljahresabschnitt: vi.fn(async () => new ArrayList()),
	getLehrerFuerAbschnitt: vi.fn(async () => new ArrayList()),
	transferStundentafelToLernabschnitt: vi.fn(),
	getFachklassen: vi.fn(async () => new ArrayList<FachklasseEintrag>()),
}));

vi.mock("~/router/Api", () => ({
	api: { server: mocks, schema: "test" },
}));

/** Das Routing wird gemockt, damit der Test nicht den gesamten Router (und darüber den Auswahl-State) lädt */
vi.mock("~/router/RouteManager", () => ({
	RouteManager: { doRoute: vi.fn() },
}));

vi.mock("~/router/RouteNode", () => ({
	RouteNode: { getNodeByName: vi.fn() },
}));

/** Der aktuelle Schuljahresabschnitt der App ist 2, damit beim Laden zunächst der Lernabschnitt 12 ausgewählt wird */
vi.mock("@ui/states/AbschnittState", () => ({
	useAbschnittState: () => ({ auswahl: { id: 2 }, getOrNull: (id: number) => abschnitt(id) }),
}));

const schule = vi.hoisted(() => ({ schulform: null as unknown }));

vi.mock("@ui/states/SchuleState", () => ({
	useSchuleState: () => schule,
}));

vi.mock("@ui/states/BenutzerState", () => ({
	useBenutzerState: () => ({ benutzerHatKompetenz: () => true }),
}));

const schueler = Object.assign(new SchuelerListeEintrag(), { id: 42 });

const auswahl: GenericAuswahlHost<SchuelerListeEintrag> = {
	onSelect: () => () => { /* wird nicht benötigt */ },
	getEntry: () => schueler,
	updateEntry: () => { /* nichts zu tun */ },
};

/** Lernabschnitte 11 (Abschnitt 1), 12 (Abschnitt 2) und 13 (Abschnitt 2, Wechsel 1); ausgewählt ist danach 12 */
async function aktiverState(): Promise<SchuelerLernabschnitteState> {
	mocks.getSchuelerLernabschnittsliste.mockResolvedValueOnce(ArrayList.of(eintrag(11, 1), eintrag(12, 2), eintrag(13, 2, 1)));
	mocks.getSchuelerLernabschnittsdatenByID.mockResolvedValueOnce(daten(12, 2));
	const state = new SchuelerLernabschnitteState(auswahl);
	await state.activate(42);
	mocks.getSchuelerLernabschnittsdatenByID.mockClear();
	return state;
}

/** Belegt die geladenen Stundentafeln direkt, da für das Laden über update() weitere States nötig wären */
function setStundentafeln(liste: StundentafelnListeState, ...stundentafeln: Stundentafel[]): void {
	(liste as unknown as { setPatchedState: (patch: { stundentafeln: List<Stundentafel> }) => void }).setPatchedState({ stundentafeln: ArrayList.of(...stundentafeln) });
}

describe("Tests für SchuelerLernabschnitteState", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	test("Laden | Wählt den Lernabschnitt im aktuellen Schuljahresabschnitt der App aus", async () => {
		const state = await aktiverState();
		expect(state.lernabschnitt.id).toBe(12);
	});

	test("Auswahl per ID | Wählt den Lernabschnitt mit der ID aus und lädt dessen Daten", async () => {
		const state = await aktiverState();
		mocks.getSchuelerLernabschnittsdatenByID.mockResolvedValueOnce(daten(11, 1));
		await state.setLernabschnittByID(11);
		expect(mocks.getSchuelerLernabschnittsdatenByID).toHaveBeenCalledWith("test", 11);
		expect(state.eintrag.id).toBe(11);
		expect(state.lernabschnitt.id).toBe(11);
	});

	test("Auswahl per ID | Berücksichtigt die Wechselnummer im selben Schuljahresabschnitt", async () => {
		const state = await aktiverState();
		mocks.getSchuelerLernabschnittsdatenByID.mockResolvedValueOnce(daten(13, 2));
		await state.setLernabschnittByID(13);
		expect(state.eintrag.id).toBe(13);
	});

	test("Auswahl per ID | Ist der Lernabschnitt bereits ausgewählt, so wird nichts geladen", async () => {
		const state = await aktiverState();
		await state.setLernabschnittByID(12);
		expect(mocks.getSchuelerLernabschnittsdatenByID).not.toHaveBeenCalled();
		expect(state.eintrag.id).toBe(12);
	});

	test("Auswahl per ID | Bei einer unbekannten ID bleibt die bisherige Auswahl erhalten", async () => {
		const state = await aktiverState();
		await state.setLernabschnittByID(99);
		expect(mocks.getSchuelerLernabschnittsdatenByID).not.toHaveBeenCalled();
		expect(state.eintrag.id).toBe(12);
	});

	test("Auswahl per ID | Ohne geladene Lernabschnitte geschieht nichts", async () => {
		const state = new SchuelerLernabschnitteState(auswahl);
		await state.setLernabschnittByID(11);
		expect(mocks.getSchuelerLernabschnittsdatenByID).not.toHaveBeenCalled();
		expect(state.hasDaten).toBe(false);
	});

	/** Ein State mit den Leistungsdaten 1 im Fach 5, dem Grundkurs 10 und den Leistungskursen 20 und 21 */
	async function stateMitKursen(jahrgang: Jahrgaenge, idKurs: number, kursart: string): Promise<SchuelerLernabschnitteState> {
		const kurse = new ArrayList();
		for (const [id, kursartAllg] of [[10, "GK"], [20, "LK"], [21, "LK"]]) {
			kurse.add(Object.assign(new KursDaten(), { id, kursartAllg, idFach: 5 }));
		}
		mocks.getKurseFuerAbschnitt.mockResolvedValueOnce(kurse);
		const state = await aktiverState();
		state.lernabschnitt.leistungsdaten.add(Object.assign(new SchuelerLeistungsdaten(), { id: 1, fachID: 5, kursID: idKurs, kursart }));
		vi.spyOn(state, "statistikJahrgang", "get").mockReturnValue(jahrgang);
		return state;
	}

	test.each([
		["EF", Jahrgaenge.EF, 10, "GKM", ["GKM", "GKS"]],
		["EF mit gespeicherter Kursart AB3", Jahrgaenge.EF, 10, "AB3", ["AB3", "GKM", "GKS"]],
		["EF im Leistungskurs", Jahrgaenge.EF, 20, "LK1", ["LK1"]],
		["Q1", Jahrgaenge.Q1, 10, "GKS", ["AB3", "AB4", "GKM", "GKS"]],
		["Q2", Jahrgaenge.Q2, 20, "LK1", ["LK1", "LK2"]],
	])("Kursarten | %s", async (_, jahrgang, idKurs, kursart, erwartet) => {
		const state = await stateMitKursen(jahrgang, idKurs, kursart);
		const kursarten = [...state.getKursartenByLeistung(1)].map(k => k.daten(2025)?.kuerzel ?? "");
		expect(kursarten.sort((a, b) => a.localeCompare(b)).filter(k => k !== "EFSP")).toEqual(erwartet);
	});

	test.each([
		["EF ohne Leistungskurse", Jahrgaenge.EF, 10, [10]],
		["EF mit dem bereits zugeordneten Leistungskurs", Jahrgaenge.EF, 20, [10, 20]],
		["Q1 mit allen Kursen", Jahrgaenge.Q1, 10, [10, 20, 21]],
	])("Kurse | %s", async (_, jahrgang, idKurs, erwartet) => {
		const state = await stateMitKursen(jahrgang, idKurs, "GKM");
		expect([...state.getKurseByLeistung(1)].map(k => k.id).sort((a, b) => a - b)).toEqual(erwartet);
	});

	test("Stundentafel zuweisen | Überträgt die Stundentafel in den ausgewählten Lernabschnitt und ergänzt die angelegten Leistungsdaten", async () => {
		const state = await aktiverState();
		const leistung = Object.assign(new SchuelerLeistungsdaten(), { id: 900, lernabschnittID: 12, fachID: 100 });
		const response = new StundentafelTransferResponse();
		response.leistungsdaten.add(leistung);
		mocks.transferStundentafelToLernabschnitt.mockResolvedValueOnce(response);

		const result = await state.assignStundentafel(5);

		expect(mocks.transferStundentafelToLernabschnitt).toHaveBeenCalledWith("test", 5, 12);
		expect(result).toBe(response);
		expect([...state.lernabschnitt.leistungsdaten].map(l => l.id)).toContain(900);
	});

	test("Reset | Die geladenen Stundentafeln werden verworfen", async () => {
		const state = await aktiverState();
		const stundentafel = Object.assign(new Stundentafel(), { id: 1, idJahrgang: 5, bezeichnung: "Tafel A", istSichtbar: true });
		setStundentafeln(state.stundentafeln, stundentafel);
		expect(state.stundentafeln.getStundentafeln(5, null, null)).toEqual([stundentafel]);

		state.reset();

		expect(state.stundentafeln.getStundentafeln(5, null, null)).toEqual([]);
	});

	test("Fachklassen | Nach einer Änderung der Fachklasse wird die statistische Fachklasse neu geladen, sonst nicht", async () => {
		const state = await aktiverState();

		await state.patchLernabschnitt({ tutorID: 7 });
		expect(mocks.getSchuelerLernabschnittsdatenByID).not.toHaveBeenCalled();

		mocks.getSchuelerLernabschnittsdatenByID.mockResolvedValueOnce(Object.assign(daten(12, 2), { fachklasseID: 5, idFachklasseStatistik: 42000 }));
		await state.patchLernabschnitt({ fachklasseID: 5 });
		expect(mocks.patchSchuelerLernabschnittsdaten).toHaveBeenLastCalledWith({ fachklasseID: 5 }, "test", 12);
		expect(state.lernabschnitt.fachklasseID).toBe(5);
		expect(state.lernabschnitt.idFachklasseStatistik).toBe(42000);
	});

	test("Fachklassen | Werden nur an Schulformen mit Fachklassen geladen", async () => {
		schule.schulform = Schulform.GY;
		mocks.getFachklassen.mockClear();
		const ohne = await aktiverState();
		expect(ohne.mitFachklassen).toBe(false);
		expect(mocks.getFachklassen).not.toHaveBeenCalled();
		expect([...ohne.fachklassen]).toEqual([]);

		schule.schulform = Schulform.BK;
		const fachklasse = Object.assign(new FachklasseEintrag(), { id: 5, kuerzel: "FK", sortierung: 1 });
		const liste = new ArrayList<FachklasseEintrag>();
		liste.add(fachklasse);
		mocks.getFachklassen.mockResolvedValueOnce(liste);
		const mit = await aktiverState();
		expect(mit.mitFachklassen).toBe(true);
		expect([...mit.fachklassen]).toEqual([fachklasse]);
		schule.schulform = null;
	});

});
