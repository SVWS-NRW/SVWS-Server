import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { KlassenDatenMinimal } from "@core/asd/data/klassen/KlassenDatenMinimal";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import { StundentafelFach } from "@core/core/data/jahrgang/StundentafelFach";
import { StundentafelTransferResponse } from "@core/core/data/jahrgang/StundentafelTransferResponse";
import { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { LongIdOperationResponse } from "@core/core/data/LongIdOperationResponse";
import { ArrayList } from "@core/java/util/ArrayList";

import type { GenericAuswahlHost } from "~/states/GenericAuswahlState";
import { JahrgaengeStundentafelStateImpl } from "~/states/jahrgaenge/JahrgaengeStundentafelStateImpl";

const ID_JAHRGANG = 5;
const ID_SCHULGLIEDERUNG = 31;
const ID_ABSCHNITT = 17;

const server = vi.hoisted(() => ({
	getStundentafeln: vi.fn(),
	getLehrer: vi.fn(),
	getFachklassen: vi.fn(),
	getKlassenDatenMinimalBySchuljahresabschnitt: vi.fn(),
	addStundentafel: vi.fn(),
	addStundentafelFach: vi.fn(),
	patchStundentafel: vi.fn(),
	deleteStundentafeln: vi.fn(),
	deleteStundentafelFaecher: vi.fn(),
	transferStundentafel: vi.fn(),
}));

const context = vi.hoisted(() => ({ schulform: null as unknown }));

vi.mock("~/router/Api", () => ({ api: { schema: "test", server } }));
vi.mock("@ui/states/AbschnittState", () => ({ useAbschnittState: () => ({ auswahl: { id: 17, schuljahr: 2026, abschnitt: 1 } }) }));
vi.mock("@ui/states/SchuleState", () => ({ useSchuleState: () => ({ schulform: context.schulform, schuljahr: 2026 }) }));
vi.mock("@ui/states/BenutzerState", () => ({ useBenutzerState: () => ({ benutzerHatKompetenz: () => true }) }));
vi.mock("@ui/states/kataloge/FaecherState", () => ({ useFaecherState: () => ({ init: async () => { /* Der Fächerkatalog wird nicht gebraucht. */ }, faecher: { list: new ArrayList(), byId: new Map() } }) }));

function toList<T>(...entries: T[]): ArrayList<T> {
	const result = new ArrayList<T>();
	entries.forEach(e => result.add(e));
	return result;
}

function createStundentafel(id: number, sortierung: number, ...faecher: StundentafelFach[]): Stundentafel {
	return Object.assign(new Stundentafel(), { id, idJahrgang: ID_JAHRGANG, bezeichnung: `Stundentafel ${id}`, sortierung, faecher: toList(...faecher) });
}

function createAllgemeineStundentafel(id: number, sortierung: number, idSchulgliederung: number | null): Stundentafel {
	return Object.assign(new Stundentafel(), { id, idJahrgang: null, idSchulgliederung, bezeichnung: `Allgemein ${id}`, sortierung });
}

function createFach(id: number, sortierung: number): StundentafelFach {
	return Object.assign(new StundentafelFach(), { id, idFach: 100 + id, sortierung });
}

function createKlasse(id: number, kuerzel: string, idJahrgang: number | null): KlassenDatenMinimal {
	return Object.assign(new KlassenDatenMinimal(), { id, kuerzel, idJahrgang, idSchuljahresabschnitt: ID_ABSCHNITT });
}

function createResponse(id: number, success: boolean): LongIdOperationResponse {
	return Object.assign(new LongIdOperationResponse(), { id, success });
}

/** Der Auswahl-State der Jahrgänge, an den sich der State hängt, mit dem Jahrgang und dessen Schulgliederung */
function createAuswahl(): GenericAuswahlHost<JahrgangsDaten> {
	const jahrgang = Object.assign(new JahrgangsDaten(), { id: ID_JAHRGANG, idSchulgliederung: ID_SCHULGLIEDERUNG });
	return {
		onSelect: () => () => { /* Ein Wechsel des Jahrgangs wird hier nicht geprüft. */ },
		getEntry: id => (id === ID_JAHRGANG) ? jahrgang : null,
		updateEntry: (id, update) => update(jahrgang),
	};
}

async function createLoadedState(...stundentafeln: Stundentafel[]): Promise<JahrgaengeStundentafelStateImpl> {
	server.getStundentafeln.mockResolvedValue(toList(...stundentafeln));
	const state = new JahrgaengeStundentafelStateImpl(createAuswahl());
	await state.activate(ID_JAHRGANG);
	return state;
}

/**
 * Prüft das Laden und Bearbeiten der Stundentafeln eines Jahrgangs sowie die Übernahme in die Leistungsdaten.
 */
describe("JahrgaengeStundentafelStateImpl", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(() => {
		vi.clearAllMocks();
		context.schulform = Schulform.GY;
		server.getLehrer.mockResolvedValue(new ArrayList());
		server.getFachklassen.mockResolvedValue(new ArrayList());
		server.getKlassenDatenMinimalBySchuljahresabschnitt.mockResolvedValue(new ArrayList());
	});

	test("load: Sortiert die Stundentafeln und wählt die erste aus, die Fächer sind nach Sortierung geordnet", async () => {
		const state = await createLoadedState(createStundentafel(1, 20), createStundentafel(2, 10, createFach(3, 2), createFach(4, 1)));

		expect(server.getStundentafeln).toHaveBeenCalledWith("test");
		expect(state.stundentafeln.map(s => s.id)).toEqual([2, 1]);
		expect(state.stundentafel?.id).toBe(2);
		expect(state.faecher.map(f => f.id)).toEqual([4, 3]);
	});

	test("load: Liefert die Stundentafeln des Jahrgangs und danach alle allgemeinen, auch die einer anderen Schulgliederung", async () => {
		const state = await createLoadedState(
			createAllgemeineStundentafel(1, 1, null),
			createAllgemeineStundentafel(2, 2, ID_SCHULGLIEDERUNG),
			createAllgemeineStundentafel(3, 3, 32),
			Object.assign(createStundentafel(4, 4), { idJahrgang: 6 }),
			createStundentafel(5, 5));

		expect(state.stundentafeln.map(s => s.id)).toEqual([5, 1, 2, 3]);
		expect(state.getStundentafelText(state.stundentafeln[0])).toBe("Stundentafel 5");
		expect(state.getStundentafelText(state.stundentafeln[1])).toBe("Allgemein 1 (allgemein)");
	});

	test("load: Liefert nur die Klassen des Jahrgangs im ausgewählten Abschnitt, sortiert nach Kürzel", async () => {
		server.getKlassenDatenMinimalBySchuljahresabschnitt.mockResolvedValue(toList(
			createKlasse(1, "5b", ID_JAHRGANG), createKlasse(2, "6a", 6), createKlasse(3, "5a", ID_JAHRGANG), createKlasse(4, "X", null)));

		const state = await createLoadedState();

		expect(server.getKlassenDatenMinimalBySchuljahresabschnitt).toHaveBeenCalledWith("test", ID_ABSCHNITT);
		expect(state.klassen.map(k => k.kuerzel)).toEqual(["5a", "5b"]);
		expect(state.stundentafel).toBeNull();
	});

	test("klassen: Gilt die ausgewählte Stundentafel für eine Fachklasse, so werden nur die Klassen dieser Fachklasse angeboten", async () => {
		server.getKlassenDatenMinimalBySchuljahresabschnitt.mockResolvedValue(toList(
			Object.assign(createKlasse(1, "5a", ID_JAHRGANG), { idFachklasse: 7 }),
			Object.assign(createKlasse(2, "5b", ID_JAHRGANG), { idFachklasse: 8 }),
			createKlasse(3, "5c", ID_JAHRGANG)));

		const state = await createLoadedState(createStundentafel(1, 1), Object.assign(createStundentafel(2, 2), { idFachklasse: 7 }));

		expect(state.klassen.map(k => k.kuerzel)).toEqual(["5a", "5b", "5c"]);
		state.select(2);
		expect(state.klassen.map(k => k.kuerzel)).toEqual(["5a"]);
	});

	test("transferBlockReason: Übernommen werden können nur sichtbare Stundentafeln, die Schulgliederung wird bei den Klassen geprüft", async () => {
		const state = await createLoadedState(
			Object.assign(createStundentafel(1, 1), { istSichtbar: true }),
			Object.assign(createStundentafel(2, 2), { istSichtbar: false }),
			Object.assign(createAllgemeineStundentafel(3, 3, null), { istSichtbar: true }),
			Object.assign(createAllgemeineStundentafel(4, 4, ID_SCHULGLIEDERUNG), { istSichtbar: true }),
			Object.assign(createAllgemeineStundentafel(5, 5, 32), { istSichtbar: true }));

		const reasons = [1, 2, 3, 4, 5].map(id => {
			state.select(id);
			return state.transferBlockReason;
		});

		expect(reasons).toEqual([null, "Die Stundentafel ist nicht sichtbar.", null, null, null]);
	});

	test("klassen: Gilt eine allgemeine Stundentafel für eine Schulgliederung, so werden nur die Klassen dieser Schulgliederung angeboten", async () => {
		server.getKlassenDatenMinimalBySchuljahresabschnitt.mockResolvedValue(toList(
			Object.assign(createKlasse(1, "5a", ID_JAHRGANG), { idSchulgliederung: ID_SCHULGLIEDERUNG }),
			Object.assign(createKlasse(2, "5b", ID_JAHRGANG), { idSchulgliederung: 32 }),
			Object.assign(createKlasse(3, "5c", ID_JAHRGANG), { idSchulgliederung: -1 })));
		const state = await createLoadedState(createStundentafel(1, 1), createAllgemeineStundentafel(2, 2, 32), createAllgemeineStundentafel(3, 3, null));

		expect(state.klassen.map(k => k.kuerzel)).toEqual(["5a", "5b", "5c"]);
		state.select(2);
		expect(state.klassen.map(k => k.kuerzel)).toEqual(["5b"]);
		state.select(3);
		expect(state.klassen.map(k => k.kuerzel)).toEqual(["5a", "5b", "5c"]);
	});

	test("klassen: Eine allgemeine Stundentafel mit unbekannter Schulgliederung (-1) wird keiner Klasse ohne eindeutige Schulgliederung angeboten", async () => {
		server.getKlassenDatenMinimalBySchuljahresabschnitt.mockResolvedValue(toList(
			Object.assign(createKlasse(1, "5a", ID_JAHRGANG), { idSchulgliederung: -1 })));
		const state = await createLoadedState(createAllgemeineStundentafel(1, 1, -1));

		state.select(1);
		expect(state.klassen).toEqual([]);
	});

	test("klassen: Bei der Stundentafel eines Jahrgangs spielt die Schulgliederung der Klassen keine Rolle", async () => {
		server.getKlassenDatenMinimalBySchuljahresabschnitt.mockResolvedValue(toList(
			Object.assign(createKlasse(1, "5a", ID_JAHRGANG), { idSchulgliederung: 32 })));
		const state = await createLoadedState(Object.assign(createStundentafel(1, 1), { idSchulgliederung: ID_SCHULGLIEDERUNG }));

		state.select(1);
		expect(state.klassen.map(k => k.kuerzel)).toEqual(["5a"]);
	});

	test("lehrer: Zur Auswahl stehen nur sichtbare Lehrkräfte, zugeordnete unsichtbare sind aber über die ID erreichbar", async () => {
		server.getLehrer.mockResolvedValue(toList(
			Object.assign(new LehrerListeEintrag(), { id: 1, kuerzel: "B", istSichtbar: true }),
			Object.assign(new LehrerListeEintrag(), { id: 2, kuerzel: "A", istSichtbar: false })));

		const state = await createLoadedState();

		expect(state.lehrer.map(l => l.kuerzel)).toEqual(["B"]);
		expect(state.getLehrer(2)?.kuerzel).toBe("A");
		expect(state.getLehrer(null)).toBeNull();
		expect(state.getLehrer(3)).toBeNull();
	});

	test("patchStundentafel: Die Fächer der Stundentafel bleiben erhalten, obwohl der Server sie beim Patch nicht liefert", async () => {
		const state = await createLoadedState(createStundentafel(1, 1, createFach(3, 1), createFach(4, 2)));
		server.patchStundentafel.mockResolvedValue(Object.assign(createStundentafel(1, 1), { bezeichnung: "Neu" }));

		await state.patchStundentafel({ bezeichnung: "Neu" });

		expect(state.stundentafel?.bezeichnung).toBe("Neu");
		expect(state.faecher.map(f => f.id)).toEqual([3, 4]);
	});

	test("laden: Beim erneuten Laden bleibt die gewählte Stundentafel ausgewählt, eine gelöschte wird durch die erste ersetzt", async () => {
		const state = await createLoadedState(createStundentafel(1, 1), createStundentafel(2, 2));
		state.select(2);

		await state.laden(ID_JAHRGANG);
		expect(state.stundentafel?.id).toBe(2);

		server.getStundentafeln.mockResolvedValue(toList(createStundentafel(1, 1)));
		await state.laden(ID_JAHRGANG);
		expect(state.stundentafel?.id).toBe(1);
	});

	test("load: Fachklassen und Gewichtung nur bei BK, SB und HI", async () => {
		const stateGy = await createLoadedState();
		expect(stateGy.hasGewichtungAndFachklasse).toBe(false);
		expect(server.getFachklassen).not.toHaveBeenCalled();

		for (const schulform of [Schulform.BK, Schulform.SB, Schulform.HI]) {
			context.schulform = schulform;
			const state = await createLoadedState();
			expect(state.hasGewichtungAndFachklasse).toBe(true);
		}
		expect(server.getFachklassen).toHaveBeenCalledTimes(3);
	});

	test("add: Legt die Stundentafel für den geladenen Jahrgang an und wählt sie aus", async () => {
		const state = await createLoadedState(createStundentafel(1, 10));
		server.addStundentafel.mockResolvedValue(createStundentafel(9, 32000));

		await state.add({ bezeichnung: "Neu", idSchulgliederung: 32 }, false);

		expect(server.addStundentafel).toHaveBeenCalledWith({ bezeichnung: "Neu", idJahrgang: ID_JAHRGANG }, "test");
		expect(state.stundentafeln.map(s => s.id)).toEqual([1, 9]);
		expect(state.stundentafel?.id).toBe(9);
	});

	test("add: Legt eine allgemeine Stundentafel ohne Jahrgang mit Schulgliederung und Fachklasse an", async () => {
		const state = await createLoadedState(createStundentafel(1, 10));
		server.addStundentafel.mockResolvedValue(createAllgemeineStundentafel(9, 32000, null));

		await state.add({ bezeichnung: "Neu", idSchulgliederung: null, idFachklasse: 70 }, true);

		expect(server.addStundentafel).toHaveBeenCalledWith({ bezeichnung: "Neu", idSchulgliederung: null, idFachklasse: 70, idJahrgang: null }, "test");
		expect(state.stundentafeln.map(s => s.id)).toEqual([1, 9]);
		expect(state.stundentafel?.id).toBe(9);
	});

	test("remove: Löscht die ausgewählte Stundentafel und wählt die nächste aus", async () => {
		const state = await createLoadedState(createStundentafel(1, 10), createStundentafel(2, 20));
		server.deleteStundentafeln.mockResolvedValue(toList(createResponse(1, true)));

		await state.remove();

		expect([...server.deleteStundentafeln.mock.calls[0][0] as ArrayList<number>]).toEqual([1]);
		expect(state.stundentafeln.map(s => s.id)).toEqual([2]);
		expect(state.stundentafel?.id).toBe(2);
	});

	test("addFach: Fügt das Fach der ausgewählten Stundentafel hinzu", async () => {
		const state = await createLoadedState(createStundentafel(1, 10, createFach(3, 1)));
		server.addStundentafelFach.mockResolvedValue(createFach(4, 2));

		await state.addFach({ idFach: 104, sortierung: 2 });

		expect(server.addStundentafelFach).toHaveBeenCalledExactlyOnceWith({ idFach: 104, sortierung: 2 }, "test", 1);
		expect(state.faecher.map(f => f.id)).toEqual([3, 4]);
	});

	test("removeFaecher: Entfernt nur die erfolgreich gelöschten Fächer und meldet den Rest als Fehler", async () => {
		const state = await createLoadedState(createStundentafel(1, 10, createFach(3, 1), createFach(4, 2)));
		server.deleteStundentafelFaecher.mockResolvedValue(toList(createResponse(3, true), createResponse(4, false)));

		await expect(state.removeFaecher([3, 4])).rejects.toThrow();

		expect(state.faecher.map(f => f.id)).toEqual([4]);
	});

	test("transfer: Überträgt die ausgewählte Stundentafel für die Klassen im ausgewählten Abschnitt", async () => {
		const state = await createLoadedState(createStundentafel(1, 10));
		const response = new StundentafelTransferResponse();
		server.transferStundentafel.mockResolvedValue(response);

		const result = await state.transfer([7, 8]);

		expect(result).toBe(response);
		const [request, schema, idAbschnitt] = server.transferStundentafel.mock.calls[0] as [{ idStundentafel: number, idsKlassen: ArrayList<number> }, string, number];
		expect(request.idStundentafel).toBe(1);
		expect([...request.idsKlassen]).toEqual([7, 8]);
		expect(schema).toBe("test");
		expect(idAbschnitt).toBe(ID_ABSCHNITT);
	});

	test("kursarten: Liefert die allgemeinen Kursarten der Schulform einschließlich PUK sowie E und G, aber keine speziellen Kursarten", () => {
		context.schulform = Schulform.GE;
		const state = new JahrgaengeStundentafelStateImpl(createAuswahl());

		const kuerzel = [...state.kursarten.keys()];

		expect(kuerzel).toEqual(expect.arrayContaining(["DK", "E", "G", "GK", "LK", "PJK", "PUK", "VTF"]));
		expect(kuerzel.some(k => ["GKM", "GKS", "AB3", "LK1", "LK2", "EFSP", "AGKWB"].includes(k))).toBe(false);
		expect(kuerzel).toEqual([...kuerzel].sort());
		expect(state.kursarten.get("GK")).toBe("Grundkurs");
	});

	test("kursarten: Bietet an der Grundschule weder Oberstufen- noch Differenzierungskurse an", () => {
		context.schulform = Schulform.G;
		const kuerzel = [...new JahrgaengeStundentafelStateImpl(createAuswahl()).kursarten.keys()];

		expect(kuerzel).toContain("PUK");
		expect(kuerzel.some(k => ["GK", "LK", "DK", "E", "G"].includes(k))).toBe(false);
	});

	test("defaultKursart: Neue Fächer werden mit PUK vorbelegt, sofern PUK an der Schulform zulässig ist", () => {
		context.schulform = Schulform.GY;
		expect(new JahrgaengeStundentafelStateImpl(createAuswahl()).defaultKursart).toBe("PUK");
		context.schulform = Schulform.WB;
		expect(new JahrgaengeStundentafelStateImpl(createAuswahl()).defaultKursart).toBeNull();
	});

});
