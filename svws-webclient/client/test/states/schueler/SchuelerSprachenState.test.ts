import { describe, expect, test, vi } from "vitest";

import { Sprachbelegung } from "@core/asd/data/schueler/Sprachbelegung";
import { Sprachpruefung } from "@core/asd/data/schueler/Sprachpruefung";
import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { ArrayList } from "@core/java/util/ArrayList";

import type { GenericAuswahlHost } from "~/states/GenericAuswahlState";
import { SchuelerSprachenState } from "~/states/schueler/SchuelerSprachenState";

function belegung(sprache: string, reihenfolge: number | null): Sprachbelegung {
	return Object.assign(new Sprachbelegung(), { sprache, reihenfolge, belegungVonAbschnitt: 1 });
}

function pruefung(id: number, sprache: string): Sprachpruefung {
	return Object.assign(new Sprachpruefung(), { id, sprache });
}

/** Die API-Aufrufe als eigene Mocks, damit die Prüfungen nicht auf ungebundene Methoden zugreifen */
const mocks = vi.hoisted(() => ({
	getSchuelerSprachbelegungen: vi.fn(),
	getSchuelerSprachpruefungen: vi.fn(),
	patchSchuelerSprachbelegung: vi.fn(async () => { /* erfolgreich */ }),
	addSchuelerSprachbelegung: vi.fn(),
	deleteSchuelerSprachbelegung: vi.fn(),
	patchSchuelerSprachpruefung: vi.fn(async () => { /* erfolgreich */ }),
	addSchuelerSprachpruefung: vi.fn(),
	deleteSchuelerSprachpruefung: vi.fn(),
	call: vi.fn(async (func: () => Promise<unknown>) => await func()),
}));

vi.mock("~/router/Api", () => ({
	api: { server: mocks, schema: "test" },
}));

vi.mock("@ui/states/ApiStatusState", () => ({
	useApiStatusState: () => ({ call: mocks.call }),
}));

const auswahl: GenericAuswahlHost<SchuelerListeEintrag> = {
	onSelect: () => () => { /* wird nicht benötigt */ },
	getEntry: () => null,
	updateEntry: () => { /* nichts zu tun */ },
};

async function aktiverState(): Promise<SchuelerSprachenState> {
	mocks.getSchuelerSprachbelegungen.mockResolvedValueOnce(ArrayList.of(belegung("L", 2), belegung("E", 1)));
	mocks.getSchuelerSprachpruefungen.mockResolvedValueOnce(ArrayList.of(pruefung(7, "AM")));
	const state = new SchuelerSprachenState(auswahl);
	await state.activate(42);
	return state;
}

const sprachen = (state: SchuelerSprachenState) => [...state.belegungen.entries].map(b => b.sprache);

describe("Tests für SchuelerSprachenState", () => {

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

	test("Belegung löschen | Entfernt die Sprache, eine nicht belegte führt zu einer Exception", async () => {
		const state = await aktiverState();
		const geloescht = belegung("L", 2);
		mocks.deleteSchuelerSprachbelegung.mockResolvedValueOnce(geloescht);
		expect(await state.belegungen.remove(state.belegungen.entries.get(1))).toBe(geloescht);
		expect(mocks.deleteSchuelerSprachbelegung).toHaveBeenCalledWith("test", 42, "L");
		expect(sprachen(state)).toEqual(["E"]);
		await expect(state.belegungen.remove(belegung("F", null))).rejects.toThrow();
	});

	test("Prüfungen | Hinzufügen, Ändern und Löschen beim ausgewählten Schüler", async () => {
		const state = await aktiverState();
		mocks.addSchuelerSprachpruefung.mockResolvedValueOnce(pruefung(8, "AR"));
		await state.pruefungen.add({ sprache: "AR" });
		expect(mocks.addSchuelerSprachpruefung).toHaveBeenCalledWith({ sprache: "AR" }, "test", 42);
		await state.pruefungen.patch({ zeugnisbezeichnung: "Arabisch" }, 8);
		expect(mocks.patchSchuelerSprachpruefung).toHaveBeenCalledWith({ zeugnisbezeichnung: "Arabisch" }, "test", 42, 8);
		expect(state.pruefungen.entries.get(1).zeugnisbezeichnung).toBe("Arabisch");
		mocks.deleteSchuelerSprachpruefung.mockResolvedValueOnce(pruefung(7, "AM"));
		await state.pruefungen.remove(state.pruefungen.entries.get(0));
		expect(mocks.deleteSchuelerSprachpruefung).toHaveBeenCalledWith("test", 42, 7);
		expect([...state.pruefungen.entries].map(p => p.id)).toEqual([8]);
	});

	test("Deaktivierung | Beide Listen sind danach leer", async () => {
		const state = await aktiverState();
		state.deactivate();
		expect(state.belegungen.entries.isEmpty()).toBe(true);
		expect(state.pruefungen.entries.isEmpty()).toBe(true);
	});

});
