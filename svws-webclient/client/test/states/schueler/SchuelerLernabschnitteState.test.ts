import { describe, expect, test, vi } from "vitest";

import { SchuelerLernabschnittsdaten } from "@core/asd/data/schueler/SchuelerLernabschnittsdaten";
import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { SchuelerLernabschnittListeEintrag } from "@core/core/data/schueler/SchuelerLernabschnittListeEintrag";
import { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { ArrayList } from "@core/java/util/ArrayList";

import type { GenericAuswahlHost } from "~/states/GenericAuswahlState";
import { SchuelerLernabschnitteState } from "~/states/schueler/SchuelerLernabschnitteState";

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
	getKurseFuerAbschnitt: vi.fn(async () => new ArrayList()),
	getListKlassenDatenBySchuljahresabschnitt: vi.fn(async () => new ArrayList()),
	getLehrerFuerAbschnitt: vi.fn(async () => new ArrayList()),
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
vi.mock("~/states/AbschnittStateImpl", () => ({
	abschnittStateImpl: { auswahl: { id: 2 }, getOrNull: (id: number) => abschnitt(id) },
}));

vi.mock("~/states/SchuleStateImpl", () => ({
	schuleStateImpl: {},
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

describe("Tests für SchuelerLernabschnitteState", () => {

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

});
