import { describe, expect, test, vi } from "vitest";

import { SchuelerEinwilligung } from "@core/core/data/schueler/SchuelerEinwilligung";
import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { ArrayList } from "@core/java/util/ArrayList";

import type { GenericAuswahlHost } from "~/states/GenericAuswahlState";
import { SchuelerEinwilligungenState } from "~/states/schueler/SchuelerEinwilligungenState";

/** Die API-Aufrufe als eigene Mocks, damit die Prüfungen nicht auf ungebundene Methoden zugreifen */
const mocks = vi.hoisted(() => ({
	getSchuelerEinwilligungen: vi.fn(async (_: string, idSchueler: number) => ArrayList.of(
		Object.assign(new SchuelerEinwilligung(), { idSchueler, idEinwilligungsart: 1, abgefragt: false, status: false }),
		Object.assign(new SchuelerEinwilligung(), { idSchueler, idEinwilligungsart: 2, abgefragt: true, status: false })
	)),
	patchSchuelerEinwilligung: vi.fn(async () => { /* erfolgreich */ }),
}));

vi.mock("~/router/Api", () => ({
	api: { server: mocks, schema: "test" },
}));

const auswahl: GenericAuswahlHost<SchuelerListeEintrag> = {
	onSelect: () => () => { /* wird nicht benötigt */ },
	getEntry: () => null,
	updateEntry: () => { /* nichts zu tun */ },
};

describe("Tests für SchuelerEinwilligungenState", () => {

	test("Aktivierung | Lädt die Einwilligungen des Schülers", async () => {
		const state = new SchuelerEinwilligungenState(auswahl);
		await state.activate(42);
		expect(state.id).toBe(42);
		expect(state.liste.entries.size()).toBe(2);
		expect(mocks.getSchuelerEinwilligungen).toHaveBeenCalledWith("test", 42);
	});

	test("Patch | Ändert die Einwilligung der Einwilligungsart beim ausgewählten Schüler", async () => {
		const state = new SchuelerEinwilligungenState(auswahl);
		await state.activate(42);
		const vorher = state.liste.entries;
		expect(await state.liste.patch({ status: true }, 2)).toBe(true);
		expect(mocks.patchSchuelerEinwilligung).toHaveBeenCalledWith({ status: true }, "test", 42, 2);
		expect(state.liste.entries.get(1).status).toBe(true);
		expect(state.liste.entries.get(0).status).toBe(false);
		// Die Liste wird ersetzt, damit die Ansicht reagiert
		expect(state.liste.entries).not.toBe(vorher);
	});

	test("Deaktivierung | Die Liste ist danach leer", async () => {
		const state = new SchuelerEinwilligungenState(auswahl);
		await state.activate(42);
		state.deactivate();
		expect(state.liste.entries.isEmpty()).toBe(true);
	});

	test("Patch ohne Aktivierung | Ohne ausgewählten Schüler wird nichts geändert", async () => {
		const state = new SchuelerEinwilligungenState(auswahl);
		mocks.patchSchuelerEinwilligung.mockClear();
		await expect(state.liste.patch({ status: true }, 2)).rejects.toThrow();
		expect(mocks.patchSchuelerEinwilligung).not.toHaveBeenCalled();
	});

});
