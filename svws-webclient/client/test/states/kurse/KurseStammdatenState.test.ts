import { beforeEach, describe, expect, test, vi } from "vitest";

import { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { Schueler } from "@core/asd/data/schueler/Schueler";
import { ArrayList } from "@core/java/util/ArrayList";

import { KurseStammdatenState } from "~/states/kurse/KurseStammdatenState";

const server = vi.hoisted(() => ({ patchKurs: vi.fn() }));

vi.mock("~/router/Api", () => ({ api: { server, schema: "test" } }));

/** Erzeugt einen Grundkurs bei Lehrer 5 mit einem Schüler */
function kurs(id: number): KursDaten {
	return Object.assign(new KursDaten(), { id, kursartAllg: "GK", idLehrer: 5, schueler: ArrayList.of(Object.assign(new Schueler(), { id: 100 })) });
}

describe("KurseStammdatenState", () => {

	let state: KurseStammdatenState;

	beforeEach(() => {
		vi.resetAllMocks();
		state = new KurseStammdatenState({ onSelect: () => () => undefined, getEntry: () => null, updateEntry: () => undefined });
		state.setDaten(kurs(1));
	});

	/** Ändert die Lehrkraft und wartet auf die Abfrage */
	async function patchLehrkraft(): Promise<{ result: Promise<boolean> }> {
		const result = state.patch({ idLehrer: 6 });
		await vi.waitFor(() => expect(state.query.info?.attribute).toEqual(["Lehrkraft"]));
		expect(server.patchKurs).not.toHaveBeenCalled();
		return { result };
	}

	test("Änderungen ohne Folgen für die Leistungsdaten werden ohne Abfrage gespeichert", async () => {
		await expect(state.patch({ wochenstunden: 4 })).resolves.toBe(true);
		expect(server.patchKurs).toHaveBeenCalledExactlyOnceWith({ wochenstunden: 4 }, "test", 1);
		expect(state.daten?.wochenstunden).toBe(4);
	});

	test.each([true, false])("die Antwort auf die Abfrage entscheidet über das Speichern: %s", async isConfirmed => {
		const { result } = await patchLehrkraft();
		state.query.reply(isConfirmed);
		await expect(result).resolves.toBe(isConfirmed);
		expect(server.patchKurs).toHaveBeenCalledTimes(isConfirmed ? 1 : 0);
		expect(state.daten?.idLehrer).toBe(isConfirmed ? 6 : 5);
	});

	test.each([
		["ein anderer Kurs", () => state.setDaten(kurs(2))],
		["kein Kurs", () => state.setDaten(null)],
		["Zurücksetzen", () => state.reset()],
	])("ein Wechsel des Kurses bricht die offene Abfrage ab: %s", async (_, change) => {
		const { result } = await patchLehrkraft();
		change();
		await expect(result).resolves.toBe(false);
		expect(state.query.info).toBeNull();
		expect(server.patchKurs).not.toHaveBeenCalled();
	});

	test("werden die Daten desselben Kurses erneut gesetzt, so bleibt die Abfrage offen", async () => {
		const { result } = await patchLehrkraft();
		state.setDaten(state.daten);
		expect(state.query.info).not.toBeNull();
		state.query.reply(true);
		await expect(result).resolves.toBe(true);
	});

});
