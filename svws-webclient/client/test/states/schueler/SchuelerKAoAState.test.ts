import { describe, expect, test, vi } from "vitest";

import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { SchuelerKAoADaten } from "@core/core/data/schueler/SchuelerKAoADaten";
import { SchuelerLernabschnittListeEintrag } from "@core/core/data/schueler/SchuelerLernabschnittListeEintrag";
import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { ArrayList } from "@core/java/util/ArrayList";

import type { GenericAuswahlHost } from "~/states/GenericAuswahlState";
import { SchuelerKAoAState } from "~/states/schueler/SchuelerKAoAState";

function eintrag(id: number, idKategorie: number): SchuelerKAoADaten {
	return Object.assign(new SchuelerKAoADaten(), { id, idKategorie });
}

function lernabschnitt(id: number, schuljahr: number, schuljahresabschnitt: number, jahrgang: string): SchuelerLernabschnittListeEintrag {
	return Object.assign(new SchuelerLernabschnittListeEintrag(), { id, schuljahr, schuljahresabschnitt, jahrgang });
}

function abschnitt(id: number, schuljahr: number, nr: number): Schuljahresabschnitt {
	return Object.assign(new Schuljahresabschnitt(), { id, schuljahr, abschnitt: nr });
}

/** Die API-Aufrufe als eigene Mocks, damit die Prüfungen nicht auf ungebundene Methoden zugreifen */
const mocks = vi.hoisted(() => ({
	getKAoAdaten: vi.fn(),
	getSchuelerLernabschnittsliste: vi.fn(),
	addKAoAdaten: vi.fn(),
	patchKAoADaten: vi.fn(),
	deleteKAoAdaten: vi.fn(),
}));

vi.mock("~/router/Api", () => ({
	api: { server: mocks, schema: "test" },
}));

vi.mock("~/states/AbschnittStateImpl", () => ({
	abschnittStateImpl: { alle: [abschnitt(1, 2020, 1), abschnitt(2, 2020, 2), abschnitt(3, 2021, 1), abschnitt(4, 2021, 2)] },
}));

/** Eine KAoA-Kategorie für die Jahrgänge 08 und 09, damit die Filterung nicht vom Katalog abhängt */
vi.mock("@core/asd/types/kaoa/KAOAKategorie", () => ({
	KAOAKategorie: { data: () => ({ getWerteBySchuljahr: () => [{ daten: () => ({ jahrgaenge: ["08", "09"] }) }] }) },
}));

/** Jahrgang 08 ist nur ab 2021 im Katalog, damit die Prüfung das Schuljahr des gewählten Abschnitts erkennt */
vi.mock("@core/asd/types/jahrgang/Jahrgaenge", () => ({
	Jahrgaenge: { data: () => ({ getWertByKuerzel: (kuerzel: string) => (kuerzel !== "08") ? null
		: { daten: (schuljahr: number) => (schuljahr >= 2021) ? { id: 8000, kuerzel: "08" } : null } }) },
}));

const auswahl: GenericAuswahlHost<SchuelerListeEintrag> = {
	onSelect: () => () => { /* wird nicht benötigt */ },
	getEntry: () => null,
	updateEntry: () => { /* nichts zu tun */ },
};

async function aktiverState(): Promise<SchuelerKAoAState> {
	mocks.getKAoAdaten.mockResolvedValueOnce(ArrayList.of(eintrag(1, 14)));
	mocks.getSchuelerLernabschnittsliste.mockResolvedValueOnce(ArrayList.of(
		lernabschnitt(11, 2020, 1, "07"), lernabschnitt(12, 2020, 2, "07"), lernabschnitt(13, 2021, 3, "08"), lernabschnitt(14, 2021, 4, "08")));
	const state = new SchuelerKAoAState(auswahl);
	await state.activate(42);
	return state;
}

const ids = (state: SchuelerKAoAState) => [...state.daten.entries].map(e => e.id);

describe("Tests für SchuelerKAoAState", () => {

	test("Aktivierung | Lädt die KAoA-Daten und die Lernabschnitte des Schülers", async () => {
		const state = await aktiverState();
		expect(mocks.getKAoAdaten).toHaveBeenCalledWith("test", 42);
		expect(mocks.getSchuelerLernabschnittsliste).toHaveBeenCalledWith("test", 42);
		expect(ids(state)).toEqual([1]);
		expect(state.lernabschnitte.entries.size()).toBe(4);
	});

	test("Ladefehler | Führt zu einer Exception mit dem Hinweis auf die KAoA-Daten", async () => {
		mocks.getKAoAdaten.mockRejectedValueOnce(new Error("Fehler"));
		mocks.getSchuelerLernabschnittsliste.mockResolvedValueOnce(new ArrayList());
		const state = new SchuelerKAoAState(auswahl);
		await expect(state.activate(42)).rejects.toThrow("Die KAoA-Daten konnten nicht eingeholt werden");
	});

	test("Lernabschnitte je Schuljahr | Bei mehreren Lernabschnitten im Schuljahr zählt der zuletzt geladene", async () => {
		const state = await aktiverState();
		expect([...state.lernabschnitteBySchuljahr.entries()].map(([schuljahr, l]) => [schuljahr, l.id])).toEqual([[2020, 12], [2021, 14]]);
	});

	test("Auswählbare Schuljahresabschnitte | Nur die der Lernabschnitte mit Jahrgang einer KAoA-Kategorie", async () => {
		const state = await aktiverState();
		expect([...state.schuljahresabschnitteFiltered].map(a => a.id)).toEqual([4]);
		expect(state.schuljahresabschnitteById.get(3)?.schuljahr).toBe(2021);
	});

	test("Jahrgang | Aus dem Lernabschnitt im gewählten Schuljahresabschnitt mit dem Schuljahr des Abschnitts", async () => {
		const state = await aktiverState();
		expect(state.getJahrgang(3)?.id).toBe(8000);
		expect(state.getJahrgang(4)?.id).toBe(8000);
	});

	test("Jahrgang | Ohne Lernabschnitt im Abschnitt, mit unbekanntem Abschnitt oder ungültigem Jahrgang keiner", async () => {
		const state = await aktiverState();
		expect(state.getJahrgang(1)).toBeNull();
		expect(state.getJahrgang(99)).toBeNull();
	});

	test("Jahrgang | Bei mehreren Lernabschnitten im Abschnitt zählt der mit WechselNr 0", async () => {
		mocks.getKAoAdaten.mockResolvedValueOnce(new ArrayList());
		mocks.getSchuelerLernabschnittsliste.mockResolvedValueOnce(ArrayList.of(
			Object.assign(lernabschnitt(15, 2021, 3, "08"), { wechselNr: 0 }), Object.assign(lernabschnitt(16, 2021, 3, "09"), { wechselNr: 1 })));
		const state = new SchuelerKAoAState(auswahl);
		await state.activate(42);
		expect(state.getJahrgang(3)?.id).toBe(8000);
	});

	test("Hinzufügen | Legt den Eintrag beim ausgewählten Schüler an und hängt ihn an", async () => {
		const state = await aktiverState();
		mocks.addKAoAdaten.mockResolvedValueOnce(eintrag(2, 15));
		await state.daten.add({ idKategorie: 15 });
		expect(mocks.addKAoAdaten).toHaveBeenCalledWith({ idKategorie: 15 }, "test", 42);
		expect(ids(state)).toEqual([1, 2]);
	});

	test("Ändern | Übernimmt den vom Server zurückgegebenen Eintrag", async () => {
		const state = await aktiverState();
		mocks.patchKAoADaten.mockResolvedValueOnce(Object.assign(eintrag(1, 16), { idMerkmal: 63 }));
		expect(await state.daten.patch({ idKategorie: 16 }, 1)).toBe(true);
		expect(mocks.patchKAoADaten).toHaveBeenCalledWith({ idKategorie: 16 }, "test", 42, 1);
		expect(state.daten.entries.get(0).idMerkmal).toBe(63);
	});

	test("Löschen | Entfernt den Eintrag beim ausgewählten Schüler", async () => {
		const state = await aktiverState();
		await state.daten.remove(1);
		expect(mocks.deleteKAoAdaten).toHaveBeenCalledWith("test", 42, 1);
		expect(state.daten.entries.isEmpty()).toBe(true);
	});

	test("Deaktivierung | KAoA-Daten und Lernabschnitte sind danach leer", async () => {
		const state = await aktiverState();
		state.deactivate();
		expect(state.daten.entries.isEmpty()).toBe(true);
		expect(state.lernabschnitte.entries.isEmpty()).toBe(true);
	});

});
