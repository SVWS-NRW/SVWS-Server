import { describe, expect, test, vi } from "vitest";

import { SchuelerLernplattform } from "@core/core/data/schueler/SchuelerLernplattform";
import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { ArrayList } from "@core/java/util/ArrayList";

import type { GenericAuswahlHost } from "~/states/GenericAuswahlState";
import { SchuelerLernplattformenState } from "~/states/schueler/SchuelerLernplattformenState";

/** Die API-Aufrufe als eigene Mocks, damit die Prüfungen nicht auf ungebundene Methoden zugreifen */
const mocks = vi.hoisted(() => ({
	getSchuelerLernplattformen: vi.fn(async (_: string, idSchueler: number) => ArrayList.of(
		Object.assign(new SchuelerLernplattform(), { idSchueler, idLernplattform: 1, einwilligungAbgefragt: false, einwilligungNutzung: true }),
		Object.assign(new SchuelerLernplattform(), { idSchueler, idLernplattform: 2, einwilligungAbgefragt: false, einwilligungNutzung: true })
	)),
	patchSchuelerLernplattform: vi.fn(async () => { /* erfolgreich */ }),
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

describe("Tests für SchuelerLernplattformenState", () => {

	test("Aktivierung | Lädt die Lernplattformen des Schülers", async () => {
		const state = new SchuelerLernplattformenState(auswahl);
		await state.activate(42);
		expect(state.id).toBe(42);
		expect(state.liste.entries.size()).toBe(2);
		expect(mocks.getSchuelerLernplattformen).toHaveBeenCalledWith("test", 42);
	});

	test("Patch | Ändert die Daten der Lernplattform beim ausgewählten Schüler und zeigt den API-Status an", async () => {
		const state = new SchuelerLernplattformenState(auswahl);
		await state.activate(42);
		const vorher = state.liste.entries;
		mocks.call.mockClear();
		expect(await state.liste.patch({ einwilligungNutzung: false }, 2)).toBe(true);
		expect(mocks.patchSchuelerLernplattform).toHaveBeenCalledWith({ einwilligungNutzung: false }, "test", 42, 2);
		expect(state.liste.entries.get(1).einwilligungNutzung).toBe(false);
		expect(state.liste.entries.get(0).einwilligungNutzung).toBe(true);
		expect(mocks.call).toHaveBeenCalledOnce();
		// Die Liste wird ersetzt, damit die Ansicht reagiert
		expect(state.liste.entries).not.toBe(vorher);
	});

	test("Deaktivierung | Die Liste ist danach leer", async () => {
		const state = new SchuelerLernplattformenState(auswahl);
		await state.activate(42);
		state.deactivate();
		expect(state.liste.entries.isEmpty()).toBe(true);
	});

	test("Patch ohne Aktivierung | Ohne ausgewählten Schüler wird nichts geändert", async () => {
		const state = new SchuelerLernplattformenState(auswahl);
		mocks.patchSchuelerLernplattform.mockClear();
		await expect(state.liste.patch({ einwilligungNutzung: false }, 2)).rejects.toThrow();
		expect(mocks.patchSchuelerLernplattform).not.toHaveBeenCalled();
	});

});
