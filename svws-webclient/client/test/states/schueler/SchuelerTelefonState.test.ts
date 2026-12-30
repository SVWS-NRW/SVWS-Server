import { describe, expect, test, vi } from "vitest";

import { LongIdOperationResponse } from "@core/core/data/LongIdOperationResponse";
import { SchuelerTelefon } from "@core/core/data/schueler/SchuelerTelefon";
import { ArrayList } from "@core/java/util/ArrayList";

import { SchuelerTelefonState } from "~/states/schueler/SchuelerTelefonState";

function telefon(id: number, telefonnummer: string): SchuelerTelefon {
	return Object.assign(new SchuelerTelefon(), { id, idSchueler: 42, telefonnummer });
}

function response(id: number, success: boolean): LongIdOperationResponse {
	return Object.assign(new LongIdOperationResponse(), { id, success });
}

/** Die API-Aufrufe als eigene Mocks, damit die Prüfungen nicht auf ungebundene Methoden zugreifen */
const mocks = vi.hoisted(() => ({
	getSchuelerTelefone: vi.fn(),
	addSchuelerTelefon: vi.fn(),
	patchSchuelerTelefon: vi.fn(),
	deleteSchuelerTelefone: vi.fn(),
	benutzerHatKompetenz: vi.fn(() => true),
}));

vi.mock("~/router/Api", () => ({
	api: { server: mocks, schema: "test" },
}));

vi.mock("@ui/states/BenutzerState", () => ({
	useBenutzerState: () => ({ benutzerHatKompetenz: mocks.benutzerHatKompetenz }),
}));

async function geladenerState(): Promise<SchuelerTelefonState> {
	mocks.getSchuelerTelefone.mockResolvedValueOnce(ArrayList.of(telefon(1, "0211-1"), telefon(2, "0211-2"), telefon(3, "0211-3")));
	const state = new SchuelerTelefonState();
	await state.load(42);
	return state;
}

const ids = (state: SchuelerTelefonState) => [...state.entries].map(t => t.id);

describe("Tests für SchuelerTelefonState", () => {

	test("Laden | Lädt die Telefoneinträge des Schülers", async () => {
		const state = await geladenerState();
		expect(mocks.getSchuelerTelefone).toHaveBeenCalledWith("test", 42);
		expect(ids(state)).toEqual([1, 2, 3]);
	});

	test("Laden | Ohne Kompetenz wird der Server nicht aufgerufen", async () => {
		mocks.getSchuelerTelefone.mockClear();
		mocks.benutzerHatKompetenz.mockReturnValueOnce(false);
		const state = new SchuelerTelefonState();
		await state.load(42);
		expect(mocks.getSchuelerTelefone).not.toHaveBeenCalled();
		expect(state.entries.size()).toBe(0);
	});

	test("Hinzufügen | Übernimmt den vom Server angelegten Telefoneintrag", async () => {
		const state = await geladenerState();
		mocks.addSchuelerTelefon.mockResolvedValueOnce(telefon(4, "0211-4"));
		const neu = await state.add({ telefonnummer: "0211-4" }, 42);
		expect(neu.id).toBe(4);
		expect(mocks.addSchuelerTelefon).toHaveBeenCalledWith({ telefonnummer: "0211-4" }, "test", 42);
		expect(ids(state)).toEqual([1, 2, 3, 4]);
	});

	test("Ändern | Übernimmt den vom Server gelieferten Telefoneintrag", async () => {
		const state = await geladenerState();
		mocks.patchSchuelerTelefon.mockResolvedValueOnce(Object.assign(telefon(2, "0228-9"), { sortierung: 7 }));
		const result = await state.patch({ telefonnummer: "0228-9" }, 2);
		expect(result).toBe(true);
		expect(mocks.patchSchuelerTelefon).toHaveBeenCalledWith({ telefonnummer: "0228-9" }, "test", 2);
		expect(state.entries.get(1).telefonnummer).toBe("0228-9");
		expect(state.entries.get(1).sortierung).toBe(7);
	});

	test("Löschen | Entfernt nur die vom Server erfolgreich gelöschten Einträge", async () => {
		const state = await geladenerState();
		mocks.deleteSchuelerTelefone.mockResolvedValueOnce(ArrayList.of(response(1, true), response(3, false)));
		const zuLoeschen = ArrayList.of(3, 1);
		await state.remove(zuLoeschen);
		expect(mocks.deleteSchuelerTelefone).toHaveBeenCalledWith(zuLoeschen, "test");
		expect(ids(state)).toEqual([2, 3]);
	});

});
