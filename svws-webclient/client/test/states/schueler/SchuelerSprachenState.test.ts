import { beforeAll, describe, expect, test, vi } from "vitest";

import { Sprachbelegung } from "@core/asd/data/schueler/Sprachbelegung";
import { Sprachpruefung } from "@core/asd/data/schueler/Sprachpruefung";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { LongIdOperationResponse } from "@core/core/data/LongIdOperationResponse";
import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { ArrayList } from "@core/java/util/ArrayList";

import type { GenericAuswahlHost } from "~/states/GenericAuswahlState";
import { SchuelerSprachenState } from "~/states/schueler/SchuelerSprachenState";

function belegung(sprache: string, reihenfolge: number | null, id = 0): Sprachbelegung {
	return Object.assign(new Sprachbelegung(), { id, sprache, reihenfolge, belegungVonAbschnitt: 1 });
}

function response(id: number, success: boolean): LongIdOperationResponse {
	return Object.assign(new LongIdOperationResponse(), { id, success });
}

function pruefung(id: number, sprache: string): Sprachpruefung {
	return Object.assign(new Sprachpruefung(), { id, sprache });
}

/** Die API-Aufrufe als eigene Mocks, damit die Prüfungen nicht auf ungebundene Methoden zugreifen */
const mocks = vi.hoisted(() => ({
	getSchuelerSprachbelegungen: vi.fn(),
	getSchuelerSprachpruefungen: vi.fn(),
	patchSchuelerSprachbelegung: vi.fn(async (data: Partial<Sprachbelegung>) => Object.assign(belegung("E", 1), data)),
	addSchuelerSprachbelegung: vi.fn(),
	deleteSchuelerSprachbelegungen: vi.fn(),
	patchSchuelerSprachpruefung: vi.fn(async (data: Partial<Sprachpruefung>) => Object.assign(pruefung(8, "AR"), data)),
	addSchuelerSprachpruefung: vi.fn(),
	deleteSchuelerSprachpruefungen: vi.fn(),
	call: vi.fn(async (func: () => Promise<unknown>) => await func()),
}));

vi.mock("~/router/Api", () => ({
	api: { server: mocks, schema: "test" },
}));

vi.mock("@ui/states/ApiStatusState", () => ({
	useApiStatusState: () => ({ call: mocks.call }),
}));

/** Die Jahrgänge des schuleigenen Katalogs nach ihrer ID */
const jahrgaengeById = vi.hoisted(() => new Map<number, unknown>());

vi.mock("@ui/states/kataloge/JahrgaengeState", () => ({
	useJahrgaengeState: () => ({ jahrgaenge: { byId: jahrgaengeById } }),
}));

const auswahl: GenericAuswahlHost<SchuelerListeEintrag> = {
	onSelect: () => () => { /* wird nicht benötigt */ },
	getEntry: () => null,
	updateEntry: () => { /* nichts zu tun */ },
};

async function aktiverState(): Promise<SchuelerSprachenState> {
	mocks.getSchuelerSprachbelegungen.mockResolvedValueOnce(ArrayList.of(belegung("L", 2, 11), belegung("E", 1, 10)));
	mocks.getSchuelerSprachpruefungen.mockResolvedValueOnce(ArrayList.of(pruefung(7, "AM")));
	const state = new SchuelerSprachenState(auswahl);
	await state.activate(42);
	return state;
}

const sprachen = (state: SchuelerSprachenState) => [...state.belegungen.entries].map(b => b.sprache);

describe("Tests für SchuelerSprachenState", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	test("Statistik-Jahrgang | Liefert zum schuleigenen Jahrgang den Schlüssel des Statistik-Jahrgangs, bei der Berufspraxisstufe 85", () => {
		const schuljahr = 2025;
		const jahrgang = (id: number, statistik: Jahrgaenge | null) => Object.assign(new JahrgangsDaten(), {
			id, kuerzel: "S" + id, idJahrgangStatistik: (statistik === null) ? null : statistik.daten(schuljahr)!.id,
		});
		jahrgaengeById.clear();
		jahrgaengeById.set(7, jahrgang(7, Jahrgaenge.BERUFSPRAXISSTUFE_VOLLZEIT));
		jahrgaengeById.set(8, jahrgang(8, Jahrgaenge.JAHRGANG_05));
		jahrgaengeById.set(9, jahrgang(9, null));
		const state = new SchuelerSprachenState(auswahl);

		expect(state.getSchluesselStatistikJahrgang(7)).toBe("85");
		expect(state.getSchluesselStatistikJahrgang(8)).toBe("05");
		expect(state.getSchluesselStatistikJahrgang(9)).toBeNull();
		expect(state.getSchluesselStatistikJahrgang(99)).toBeNull();
	});

	test("Aktivierung | Lädt Belegungen nach Reihenfolge sortiert und Prüfungen des Schülers", async () => {
		const state = await aktiverState();
		expect(mocks.getSchuelerSprachbelegungen).toHaveBeenCalledWith("test", 42);
		expect(mocks.getSchuelerSprachpruefungen).toHaveBeenCalledWith("test", 42);
		expect(sprachen(state)).toEqual(["E", "L"]);
		expect(state.pruefungen.entries.size()).toBe(1);
	});

	test("Belegung ändern | Ändert die Belegung der Sprache und zeigt den API-Status an", async () => {
		const state = await aktiverState();
		mocks.call.mockClear();
		await state.belegungen.patch({ belegungVonAbschnitt: 2 }, "E");
		expect(mocks.patchSchuelerSprachbelegung).toHaveBeenCalledWith({ belegungVonAbschnitt: 2 }, "test", 42, "E");
		expect(state.belegungen.entries.get(0).belegungVonAbschnitt).toBe(2);
		expect(mocks.call).toHaveBeenCalledOnce();
	});

	test("Belegung ändern | Bei nicht belegter Sprache geschieht nichts", async () => {
		const state = await aktiverState();
		mocks.patchSchuelerSprachbelegung.mockClear();
		await state.belegungen.patch({ belegungVonAbschnitt: 2 }, "F");
		expect(mocks.patchSchuelerSprachbelegung).not.toHaveBeenCalled();
	});

	test("Belegung hinzufügen | Fügt eine neue Sprache an, eine bereits belegte nicht", async () => {
		const state = await aktiverState();
		mocks.addSchuelerSprachbelegung.mockResolvedValueOnce(belegung("C", 3));
		expect((await state.belegungen.add({ sprache: "C", reihenfolge: 3 }))?.sprache).toBe("C");
		expect(mocks.addSchuelerSprachbelegung).toHaveBeenCalledWith({ sprache: "C", reihenfolge: 3 }, "test", 42);
		expect(sprachen(state)).toEqual(["E", "L", "C"]);
		mocks.addSchuelerSprachbelegung.mockClear();
		expect(await state.belegungen.add({ sprache: "E" })).toBeNull();
		expect(mocks.addSchuelerSprachbelegung).not.toHaveBeenCalled();
	});

	test("Belegungen löschen | Löscht mit einem Aufruf und entfernt nur die vom Server gelöschten Sprachen", async () => {
		const state = await aktiverState();
		mocks.deleteSchuelerSprachbelegungen.mockResolvedValueOnce(ArrayList.of(response(10, false), response(11, true)));
		await state.belegungen.remove([...state.belegungen.entries]);
		expect(mocks.deleteSchuelerSprachbelegungen).toHaveBeenCalledOnce();
		expect([...mocks.deleteSchuelerSprachbelegungen.mock.calls[0][0]]).toEqual([10, 11]);
		expect(sprachen(state)).toEqual(["E"]);
	});

	test("Belegungen löschen | Ohne Belegungen wird der Server nicht aufgerufen", async () => {
		const state = await aktiverState();
		mocks.deleteSchuelerSprachbelegungen.mockClear();
		await state.belegungen.remove([]);
		expect(mocks.deleteSchuelerSprachbelegungen).not.toHaveBeenCalled();
	});

	test("Prüfungen | Hinzufügen, Ändern und Löschen beim ausgewählten Schüler", async () => {
		const state = await aktiverState();
		mocks.addSchuelerSprachpruefung.mockResolvedValueOnce(pruefung(8, "AR"));
		await state.pruefungen.add({ sprache: "AR" });
		expect(mocks.addSchuelerSprachpruefung).toHaveBeenCalledWith({ sprache: "AR" }, "test", 42);
		await state.pruefungen.patch({ zeugnisbezeichnung: "Arabisch" }, 8);
		expect(mocks.patchSchuelerSprachpruefung).toHaveBeenCalledWith({ zeugnisbezeichnung: "Arabisch" }, "test", 42, 8);
		expect(state.pruefungen.entries.get(1).zeugnisbezeichnung).toBe("Arabisch");
		mocks.deleteSchuelerSprachpruefungen.mockResolvedValueOnce(ArrayList.of(response(7, true), response(8, false)));
		await state.pruefungen.remove([...state.pruefungen.entries]);
		expect([...mocks.deleteSchuelerSprachpruefungen.mock.calls[0][0]]).toEqual([7, 8]);
		expect([...state.pruefungen.entries].map(p => p.id)).toEqual([8]);
	});

	test("Deaktivierung | Beide Listen sind danach leer", async () => {
		const state = await aktiverState();
		state.deactivate();
		expect(state.belegungen.entries.isEmpty()).toBe(true);
		expect(state.pruefungen.entries.isEmpty()).toBe(true);
	});

});
