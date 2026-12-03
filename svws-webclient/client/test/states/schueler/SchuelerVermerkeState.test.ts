import { describe, expect, test, vi } from "vitest";

import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { SchuelerVermerke } from "@core/core/data/schueler/SchuelerVermerke";
import { ArrayList } from "@core/java/util/ArrayList";

import type { GenericAuswahlHost } from "~/states/GenericAuswahlState";
import { SchuelerVermerkeState } from "~/states/schueler/SchuelerVermerkeState";

function vermerk(id: number, datum: string | null): SchuelerVermerke {
	return Object.assign(new SchuelerVermerke(), { id, idSchueler: 42, datum, bemerkung: `Vermerk ${id}` });
}

/** Die API-Aufrufe als eigene Mocks, damit die Prüfungen nicht auf ungebundene Methoden zugreifen */
const mocks = vi.hoisted(() => ({
	getVermerkdaten: vi.fn(),
	patchSchuelerVermerke: vi.fn(async () => { /* erfolgreich */ }),
	addVermerk: vi.fn(),
	deleteSchuelerVermerk: vi.fn(async () => { /* erfolgreich */ }),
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

async function aktiverState(): Promise<SchuelerVermerkeState> {
	mocks.getVermerkdaten.mockResolvedValueOnce(ArrayList.of(vermerk(1, "2025-01-10"), vermerk(3, "2025-03-01"), vermerk(2, "2025-03-01")));
	const state = new SchuelerVermerkeState(auswahl);
	await state.activate(42);
	return state;
}

const ids = (state: SchuelerVermerkeState) => [...state.liste.entries].map(v => v.id);

describe("Tests für SchuelerVermerkeState", () => {

	test("Aktivierung | Lädt die Vermerke des Schülers absteigend nach Datum und bei gleichem Datum nach ID", async () => {
		const state = await aktiverState();
		expect(mocks.getVermerkdaten).toHaveBeenCalledWith("test", 42);
		expect(ids(state)).toEqual([3, 2, 1]);
	});

	test("Hinzufügen | Legt einen Vermerk für den Schüler an und sortiert ihn ein", async () => {
		const state = await aktiverState();
		mocks.addVermerk.mockResolvedValueOnce(vermerk(4, "2025-02-01"));
		await state.liste.add();
		expect(mocks.addVermerk).toHaveBeenCalledWith({ idSchueler: 42 }, "test");
		expect(ids(state)).toEqual([3, 2, 4, 1]);
	});

	test("Patch | Ändert den Vermerk ohne neu zu sortieren und zeigt den API-Status an", async () => {
		const state = await aktiverState();
		mocks.call.mockClear();
		expect(await state.liste.patch({ datum: "2026-01-01" }, 1)).toBe(true);
		expect(mocks.patchSchuelerVermerke).toHaveBeenCalledWith({ datum: "2026-01-01" }, "test", 1);
		expect(ids(state)).toEqual([3, 2, 1]);
		expect(state.liste.entries.get(2).datum).toBe("2026-01-01");
		expect(mocks.call).toHaveBeenCalledOnce();
	});

	test("Löschen | Entfernt den Vermerk des Schülers", async () => {
		const state = await aktiverState();
		await state.liste.remove(2);
		expect(mocks.deleteSchuelerVermerk).toHaveBeenCalledWith("test", 42, 2);
		expect(ids(state)).toEqual([3, 1]);
	});

	test("Deaktivierung | Die Liste ist danach leer", async () => {
		const state = await aktiverState();
		state.deactivate();
		expect(state.liste.entries.isEmpty()).toBe(true);
	});

	test("Hinzufügen ohne Aktivierung | Ohne ausgewählten Schüler wird nichts angelegt", async () => {
		const state = new SchuelerVermerkeState(auswahl);
		mocks.addVermerk.mockClear();
		await expect(state.liste.add()).rejects.toThrow();
		expect(mocks.addVermerk).not.toHaveBeenCalled();
	});

});
