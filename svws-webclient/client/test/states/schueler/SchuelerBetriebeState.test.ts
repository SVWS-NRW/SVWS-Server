import { describe, expect, test, vi } from "vitest";

import { SchuelerBetrieb } from "@core/asd/data/schueler/SchuelerBetrieb";
import { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { BetriebeAnsprechpartner } from "@core/core/data/schule/BetriebeAnsprechpartner";
import { LehrerUtils } from "@core/core/utils/lehrer/LehrerUtils";
import { ArrayList } from "@core/java/util/ArrayList";

import { AuswahlKatalog } from "~/states/AuswahlKatalog";
import type { GenericAuswahlHost } from "~/states/GenericAuswahlState";
import { SchuelerBetriebeState } from "~/states/schueler/SchuelerBetriebeState";

function betrieb(id: number, idBetrieb: number): SchuelerBetrieb {
	return Object.assign(new SchuelerBetrieb(), { id, idSchueler: 42, idBetrieb });
}

function ansprechpartner(id: number, name: string): BetriebeAnsprechpartner {
	return Object.assign(new BetriebeAnsprechpartner(), { id, name });
}

/** Die API-Aufrufe als eigene Mocks, damit die Prüfungen nicht auf ungebundene Methoden zugreifen */
const mocks = vi.hoisted(() => ({
	getSchuelerBetriebe: vi.fn(),
	getBetriebAnsprechpartner: vi.fn(),
	addSchuelerBetrieb: vi.fn(),
	patchSchuelerBetrieb: vi.fn(async () => { /* erfolgreich */ }),
	deleteSchuelerBetriebe: vi.fn(async () => new ArrayList()),
	doRoute: vi.fn(),
	getNodeByName: vi.fn((name: string) => ({ getRoute: (params: object) => ({ name, params }) })),
}));

vi.mock("~/router/Api", () => ({
	api: { server: mocks, schema: "test" },
}));

/** Das Routing wird gemockt, damit der Test nicht den gesamten Router (und darüber den Auswahl-State) lädt */
vi.mock("~/router/RouteManager", () => ({
	RouteManager: { doRoute: mocks.doRoute },
}));

vi.mock("~/router/RouteNode", () => ({
	RouteNode: { getNodeByName: mocks.getNodeByName },
}));

const auswahl: GenericAuswahlHost<SchuelerListeEintrag> = {
	onSelect: () => () => { /* wird nicht benötigt */ },
	getEntry: () => null,
	updateEntry: () => { /* nichts zu tun */ },
};

async function aktiverState(lehrer = new AuswahlKatalog<LehrerListeEintrag>(l => l.id, LehrerUtils.comparator)): Promise<SchuelerBetriebeState> {
	mocks.getSchuelerBetriebe.mockResolvedValueOnce(ArrayList.of(betrieb(1, 10)));
	mocks.getBetriebAnsprechpartner.mockResolvedValueOnce(ArrayList.of(ansprechpartner(5, "Müller"), ansprechpartner(6, "Meier")));
	const state = new SchuelerBetriebeState(auswahl, lehrer);
	await state.activate(42);
	return state;
}

const ids = (state: SchuelerBetriebeState) => [...state.liste.entries].map(b => b.id);

describe("Tests für SchuelerBetriebeState", () => {

	test("Aktivierung | Lädt die Betriebe des Schülers und die Ansprechpartner der Betriebe", async () => {
		const state = await aktiverState();
		expect(mocks.getSchuelerBetriebe).toHaveBeenCalledWith("test", 42);
		expect(mocks.getBetriebAnsprechpartner).toHaveBeenCalledWith("test");
		expect(ids(state)).toEqual([1]);
		expect(state.ansprechpartner.entries.size()).toBe(2);
	});

	test("Ansprechpartner | Liefert den Ansprechpartner zur ID oder null", async () => {
		const state = await aktiverState();
		expect(state.ansprechpartner.get(6)?.name).toBe("Meier");
		expect(state.ansprechpartner.get(7)).toBeNull();
	});

	test("Lehrer | Kommen aus dem übergebenen Katalog", async () => {
		const lehrer = new AuswahlKatalog<LehrerListeEintrag>(l => l.id, LehrerUtils.comparator);
		lehrer.set([Object.assign(new LehrerListeEintrag(), { id: 3, kuerzel: "AB", nachname: "Albers", vorname: "Mike" })]);
		const state = await aktiverState(lehrer);
		expect(state.lehrer.get(3)?.nachname).toBe("Albers");
	});

	test("Hinzufügen | Legt den Betrieb an, hängt ihn an und gibt ihn zurück", async () => {
		const state = await aktiverState();
		const neu = betrieb(2, 11);
		mocks.addSchuelerBetrieb.mockResolvedValueOnce(neu);
		expect(await state.liste.add({ idSchueler: 42, idBetrieb: 11 })).toBe(neu);
		expect(mocks.addSchuelerBetrieb).toHaveBeenCalledWith({ idSchueler: 42, idBetrieb: 11 }, "test");
		expect(ids(state)).toEqual([1, 2]);
	});

	test("Ändern | Ändert den Betrieb beim Schüler", async () => {
		const state = await aktiverState();
		expect(await state.liste.patch(1, { nameAusbilder: "Herr Test" })).toBe(true);
		expect(mocks.patchSchuelerBetrieb).toHaveBeenCalledWith({ nameAusbilder: "Herr Test" }, "test", 1);
		expect(state.liste.entries.get(0).nameAusbilder).toBe("Herr Test");
	});

	test("Löschen | Entfernt die Betriebe beim Schüler", async () => {
		const state = await aktiverState();
		const zuLoeschen = ArrayList.of(1);
		expect(await state.liste.remove(zuLoeschen)).toBe(true);
		expect(mocks.deleteSchuelerBetriebe).toHaveBeenCalledWith(zuLoeschen, "test");
		expect(state.liste.entries.isEmpty()).toBe(true);
	});

	test("Wechsel zum Betrieb | Wechselt zum Betrieb im Katalog der Betriebe", async () => {
		const state = await aktiverState();
		await state.goToBetrieb(10);
		expect(mocks.getNodeByName).toHaveBeenCalledWith("schule.betriebe");
		expect(mocks.doRoute).toHaveBeenCalledWith({ name: "schule.betriebe", params: { id: 10 } });
	});

	test("Deaktivierung | Betriebe und Ansprechpartner sind danach leer", async () => {
		const state = await aktiverState();
		state.deactivate();
		expect(state.liste.entries.isEmpty()).toBe(true);
		expect(state.ansprechpartner.entries.isEmpty()).toBe(true);
	});

});
