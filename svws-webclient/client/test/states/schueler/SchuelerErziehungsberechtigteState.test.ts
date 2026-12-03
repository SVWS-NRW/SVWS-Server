import { describe, expect, test, vi } from "vitest";

import { ErzieherStammdaten } from "@core/core/data/erzieher/ErzieherStammdaten";
import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { ArrayList } from "@core/java/util/ArrayList";

import type { GenericAuswahlHost } from "~/states/GenericAuswahlState";
import { SchuelerErziehungsberechtigteState } from "~/states/schueler/SchuelerErziehungsberechtigteState";

function erzieher(id: number, nachname: string): ErzieherStammdaten {
	return Object.assign(new ErzieherStammdaten(), { id, idSchueler: 42, nachname });
}

/** Die API-Aufrufe als eigene Mocks, damit die Prüfungen nicht auf ungebundene Methoden zugreifen */
const mocks = vi.hoisted(() => ({
	getSchuelerErzieher: vi.fn(),
	patchErzieherStammdaten: vi.fn(async () => { /* erfolgreich */ }),
	patchErzieherStammdatenZweitePosition: vi.fn(async () => { /* erfolgreich */ }),
	addSchuelerErzieher: vi.fn(),
	deleteErzieherStammdaten: vi.fn(),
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

async function aktiverState(): Promise<SchuelerErziehungsberechtigteState> {
	mocks.getSchuelerErzieher.mockReset();
	mocks.getSchuelerErzieher.mockResolvedValueOnce(ArrayList.of(erzieher(1, "Alt")));
	const state = new SchuelerErziehungsberechtigteState(auswahl);
	await state.activate(42);
	return state;
}

const namen = (state: SchuelerErziehungsberechtigteState) => [...state.liste.entries].map(e => e.nachname);

describe("Tests für SchuelerErziehungsberechtigteState", () => {

	test("Aktivierung | Lädt die Erziehungsberechtigten des Schülers", async () => {
		const state = await aktiverState();
		expect(mocks.getSchuelerErzieher).toHaveBeenCalledWith("test", 42);
		expect(namen(state)).toEqual(["Alt"]);
	});

	test("Patch | Ändert den Erziehungsberechtigten und lädt die Liste vom Server neu", async () => {
		const state = await aktiverState();
		mocks.getSchuelerErzieher.mockResolvedValueOnce(ArrayList.of(erzieher(1, "Neu")));
		expect(await state.liste.patchErzieher({ nachname: "Neu" }, 1)).toBe(true);
		expect(mocks.patchErzieherStammdaten).toHaveBeenCalledWith({ nachname: "Neu" }, "test", 1);
		expect(mocks.getSchuelerErzieher).toHaveBeenLastCalledWith("test", 42);
		expect(namen(state)).toEqual(["Neu"]);
	});

	test("Patch an Position | Ändert die zweite Person und lädt die Liste vom Server neu", async () => {
		const state = await aktiverState();
		mocks.getSchuelerErzieher.mockResolvedValueOnce(ArrayList.of(erzieher(1, "Alt"), erzieher(2, "Zweite")));
		expect(await state.liste.patchErzieherAnPosition({ nachname: "Zweite" }, 1, 2)).toBe(true);
		expect(mocks.patchErzieherStammdatenZweitePosition).toHaveBeenCalledWith({ nachname: "Zweite" }, "test", 1, 2);
		expect(namen(state)).toEqual(["Alt", "Zweite"]);
	});

	test("Hinzufügen | Legt den Erziehungsberechtigten beim Schüler an, lädt neu und gibt ihn zurück", async () => {
		const state = await aktiverState();
		const neu = erzieher(3, "Hinzu");
		mocks.addSchuelerErzieher.mockResolvedValueOnce(neu);
		mocks.getSchuelerErzieher.mockResolvedValueOnce(ArrayList.of(erzieher(1, "Alt"), neu));
		expect(await state.liste.addErzieher({ nachname: "Hinzu" }, 1)).toBe(neu);
		expect(mocks.addSchuelerErzieher).toHaveBeenCalledWith({ nachname: "Hinzu" }, "test", 42, 1);
		expect(namen(state)).toEqual(["Alt", "Hinzu"]);
	});

	test("Löschen | Entfernt die Erziehungsberechtigten, lädt neu und zeigt den API-Status an", async () => {
		const state = await aktiverState();
		mocks.getSchuelerErzieher.mockResolvedValueOnce(new ArrayList());
		mocks.call.mockClear();
		const ids = ArrayList.of(1);
		expect(await state.liste.deleteErzieher(ids)).toBe(true);
		expect(mocks.deleteErzieherStammdaten).toHaveBeenCalledWith(ids, "test");
		expect(state.liste.entries.isEmpty()).toBe(true);
		expect(mocks.call).toHaveBeenCalledOnce();
	});

	test("Deaktivierung | Die Liste ist danach leer", async () => {
		const state = await aktiverState();
		state.deactivate();
		expect(state.liste.entries.isEmpty()).toBe(true);
	});

	test("Hinzufügen ohne Aktivierung | Ohne ausgewählten Schüler wird nichts angelegt", async () => {
		const state = new SchuelerErziehungsberechtigteState(auswahl);
		mocks.addSchuelerErzieher.mockClear();
		await expect(state.liste.addErzieher({ nachname: "Hinzu" }, 1)).rejects.toThrow();
		expect(mocks.addSchuelerErzieher).not.toHaveBeenCalled();
	});

});
