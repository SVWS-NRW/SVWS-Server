import { beforeEach, describe, expect, test, vi } from "vitest";

import { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import { StundentafelFach } from "@core/core/data/jahrgang/StundentafelFach";
import { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ArrayList } from "@core/java/util/ArrayList";

import { StundentafelnListeState } from "~/states/StundentafelnListeState";

const server = vi.hoisted(() => ({
	getStundentafeln: vi.fn(),
	getLehrer: vi.fn(),
}));

const context = vi.hoisted(() => ({ hasDev: true, kompetenz: true, kompetenzen: null as Set<unknown> | null, kompetenzenKlasse: new Set<number>() }));

vi.mock("~/router/Api", () => ({ api: { schema: "test", server } }));
vi.mock("@ui/states/ServerState", () => ({ useServerState: () => ({ hasDev: context.hasDev }) }));
vi.mock("@ui/states/BenutzerState", () => ({
	useBenutzerState: () => ({
		benutzerHatKompetenz: (k: unknown) => (context.kompetenzen === null) ? context.kompetenz : context.kompetenzen.has(k),
		kompetenzenKlasse: context.kompetenzenKlasse,
	}),
}));
vi.mock("@ui/states/kataloge/FaecherState", () => ({ useFaecherState: () => ({ init: async () => { /* Der Fächerkatalog wird nicht gebraucht. */ }, faecher: { list: new ArrayList(), byId: new Map() } }) }));

function toList<T>(...entries: T[]): ArrayList<T> {
	const result = new ArrayList<T>();
	entries.forEach(e => result.add(e));
	return result;
}

function createStundentafel(id: number, sortierung: number, istSichtbar: boolean): Stundentafel {
	return Object.assign(new Stundentafel(), { id, idJahrgang: 5, bezeichnung: `Stundentafel ${id}`, sortierung, istSichtbar });
}

function createFach(id: number, idLehrer: number | null): StundentafelFach {
	return Object.assign(new StundentafelFach(), { id, idFach: 100 + id, idLehrer });
}

/**
 * Prüft das Laden der Stundentafeln für das Zuweisen und die Texte für die Vorschau der Fächer.
 */
describe("StundentafelnListeState", () => {

	beforeEach(() => {
		vi.clearAllMocks();
		context.hasDev = true;
		context.kompetenz = true;
		server.getLehrer.mockResolvedValue(toList(Object.assign(new LehrerListeEintrag(), { id: 7, kuerzel: "MEI" })));
	});

	test("update: Lädt die Stundentafeln bei jedem Aufruf neu, die Lehrkräfte nur einmal, und liefert nur die sichtbaren sortiert", async () => {
		server.getStundentafeln.mockResolvedValue(toList(createStundentafel(1, 20, true), createStundentafel(2, 10, true), createStundentafel(3, 5, false)));
		const state = new StundentafelnListeState();

		await state.update();
		await state.update();

		expect(server.getStundentafeln).toHaveBeenCalledTimes(2);
		expect(server.getLehrer).toHaveBeenCalledTimes(1);
		expect(state.getStundentafeln(5, null, null).map(s => s.id)).toEqual([2, 1]);
		expect(state.getStundentafeln(9, null, null)).toEqual([]);
	});

	test("update: Lädt nichts ohne DEV-Modus oder ohne Kompetenz zum Ändern von Leistungsdaten", async () => {
		const state = new StundentafelnListeState();
		context.hasDev = false;
		expect(state.isAvailable).toBe(false);
		await state.update();
		context.hasDev = true;
		context.kompetenz = false;
		expect(state.isAvailable).toBe(false);
		await state.update();

		expect(server.getStundentafeln).not.toHaveBeenCalled();
	});

	test("getLehrerKuerzel: Liefert das Kürzel der Lehrkraft eines Fachs, ohne Lehrkraft einen leeren Text", async () => {
		server.getStundentafeln.mockResolvedValue(new ArrayList());
		const state = new StundentafelnListeState();
		await state.update();

		expect(state.getLehrerKuerzel(createFach(1, 7))).toBe("MEI");
		expect(state.getLehrerKuerzel(createFach(2, null))).toBe("");
	});

	test("reset: Verwirft die geladenen Stundentafeln", async () => {
		server.getStundentafeln.mockResolvedValue(toList(createStundentafel(1, 1, true)));
		const state = new StundentafelnListeState();
		await state.update();

		state.reset();

		expect(state.getStundentafeln(5, null, null)).toEqual([]);
	});

	test("hatKompetenzKlasse: Mit der Kompetenz für alle Leistungsdaten gilt sie für jede Klasse, funktionsbezogen nur für die eigenen Klassen", () => {
		context.kompetenzenKlasse = new Set([7]);
		context.kompetenzen = new Set([BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN]);
		expect(StundentafelnListeState.hatKompetenzKlasse(8)).toBe(true);
		expect(StundentafelnListeState.hatKompetenzKlasse(null)).toBe(true);

		context.kompetenzen = new Set([BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN]);
		expect(StundentafelnListeState.hatKompetenzKlasse(7)).toBe(true);
		expect(StundentafelnListeState.hatKompetenzKlasse(8)).toBe(false);
		expect(StundentafelnListeState.hatKompetenzKlasse(null)).toBe(false);

		context.kompetenzen = new Set();
		expect(StundentafelnListeState.hatKompetenzKlasse(7)).toBe(false);
		context.kompetenzen = null;
	});

});
