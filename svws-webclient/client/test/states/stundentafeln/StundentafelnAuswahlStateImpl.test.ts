import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { KlassenDatenMinimal } from "@core/asd/data/klassen/KlassenDatenMinimal";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import { StundentafelFach } from "@core/core/data/jahrgang/StundentafelFach";
import { StundentafelTransferResponse } from "@core/core/data/jahrgang/StundentafelTransferResponse";
import { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import { LongIdOperationResponse } from "@core/core/data/LongIdOperationResponse";
import { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { ArrayList } from "@core/java/util/ArrayList";

import { StundentafelnAuswahlStateImpl } from "~/states/stundentafeln/StundentafelnAuswahlStateImpl";

const ID_JAHRGANG = 5;
const ID_JAHRGANG_6 = 6;
const ID_SCHULGLIEDERUNG = 31;
const ID_ABSCHNITT = 17;

const server = vi.hoisted(() => ({
	getStundentafeln: vi.fn(),
	getJahrgaenge: vi.fn(),
	getLehrer: vi.fn(),
	getFachklassen: vi.fn(),
	getKlassenDatenMinimalBySchuljahresabschnitt: vi.fn(),
	addStundentafel: vi.fn(),
	addStundentafelFach: vi.fn(),
	patchStundentafel: vi.fn(),
	patchStundentafelFach: vi.fn(),
	deleteStundentafeln: vi.fn(),
	deleteStundentafelFaecher: vi.fn(),
	transferStundentafel: vi.fn(),
}));

const context = vi.hoisted(() => ({ schulform: null as unknown, kompetenzen: null as Set<unknown> | null }));

vi.mock("~/router/Api", () => ({ api: { schema: "test", server } }));
vi.mock("@ui/states/SchuleState", () => ({ useSchuleState: () => ({ schulform: context.schulform, schuljahr: 2026 }) }));
vi.mock("@ui/states/BenutzerState", () => ({
	useBenutzerState: () => ({ benutzerHatKompetenz: (k: unknown) => (context.kompetenzen === null) || context.kompetenzen.has(k), kompetenzenKlasse: new Map([[7, new Set()]]) }),
}));
vi.mock("@ui/states/kataloge/FaecherState", () => ({ useFaecherState: () => ({ init: async () => { /* Der Fächerkatalog wird nicht gebraucht. */ }, faecher: { list: new ArrayList(), byId: new Map() } }) }));
vi.mock("~/states/stundentafeln/StundentafelnAuswahlStateRoutingAdapter", async () => {
	const { RoutingStatus } = await import("~/router/RoutingStatus");
	return {
		stundentafelnAuswahlStateRoutingAdapter: {
			hatGruppenprozesse: true, hatHinzufuegen: true, setViewHinzufuegen: () => {}, setDefaultView: () => {}, isViewRouted: () => true,
			goto: () => Promise.resolve(RoutingStatus.STOPPED_ROUTING_IS_ACTIVE),
		},
	};
});

function createStundentafel(id: number, sortierung: number, ...faecher: StundentafelFach[]): Stundentafel {
	return Object.assign(new Stundentafel(), { id, idJahrgang: ID_JAHRGANG, bezeichnung: `Stundentafel ${id}`, sortierung, faecher: ArrayList.of(...faecher) });
}

function createStundentafelJU(id: number, sortierung: number, idSchulgliederung: number | null): Stundentafel {
	return Object.assign(new Stundentafel(), { id, idJahrgang: null, idSchulgliederung, bezeichnung: `Übergreifend ${id}`, sortierung });
}

function createFach(id: number, sortierung: number): StundentafelFach {
	return Object.assign(new StundentafelFach(), { id, idFach: 100 + id, sortierung });
}

function createKlasse(id: number, kuerzel: string, idJahrgang: number | null, data: Partial<KlassenDatenMinimal> = {}): KlassenDatenMinimal {
	return Object.assign(new KlassenDatenMinimal(), { id, kuerzel, idJahrgang, idSchuljahresabschnitt: ID_ABSCHNITT, ...data });
}

function createResponse(id: number, success: boolean): LongIdOperationResponse {
	return Object.assign(new LongIdOperationResponse(), { id, success });
}

/**
 * Erzeugt den State und lädt die Stundentafeln.
 *
 * @param idSelected      die ID der gewählten Stundentafel oder null
 * @param stundentafeln   die Stundentafeln der Schule
 */
async function createLoadedState(idSelected: number | null, ...stundentafeln: Stundentafel[]): Promise<StundentafelnAuswahlStateImpl> {
	server.getStundentafeln.mockResolvedValue(ArrayList.of(...stundentafeln));
	const state = new StundentafelnAuswahlStateImpl();
	await state.init(ID_ABSCHNITT, true);
	if (idSelected !== null) {
		await state.navigator.select(idSelected);
	}
	return state;
}

function visible(state: StundentafelnAuswahlStateImpl): number[] {
	return [...state.filter.visible].map(s => s.id);
}

function klassen(state: StundentafelnAuswahlStateImpl): string[] {
	return state.klassen.map(g => `${g.jahrgang.kuerzel}: ${g.klassen.map(k => k.kuerzel).join(",")}`);
}

/**
 * Prüft die Auswahlliste der Stundentafeln, das Bearbeiten der gewählten Stundentafel mit ihren Fächern sowie die Übernahme in die Leistungsdaten.
 */
describe("StundentafelnAuswahlStateImpl", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(() => {
		vi.clearAllMocks();
		context.schulform = Schulform.GY;
		context.kompetenzen = null;
		server.getJahrgaenge.mockResolvedValue(ArrayList.of(
			Object.assign(new JahrgangsDaten(), { id: ID_JAHRGANG_6, kuerzel: "06", sortierung: 2 }),
			Object.assign(new JahrgangsDaten(), { id: ID_JAHRGANG, kuerzel: "05", sortierung: 1 })));
		server.getLehrer.mockResolvedValue(new ArrayList());
		server.getFachklassen.mockResolvedValue(new ArrayList());
		server.getKlassenDatenMinimalBySchuljahresabschnitt.mockResolvedValue(new ArrayList());
		server.patchStundentafel.mockResolvedValue(new Stundentafel());
	});

	describe("Auswahlliste und Filter", () => {

		test("Die Liste ist nach Jahrgang und Sortierung geordnet, die jahrgangsübergreifenden stehen am Ende", async () => {
			const state = await createLoadedState(null,
				createStundentafelJU(1, 1, null),
				Object.assign(createStundentafel(2, 1), { idJahrgang: ID_JAHRGANG_6 }),
				createStundentafel(3, 20),
				createStundentafel(4, 10));

			expect(visible(state)).toEqual([4, 3, 2, 1]);
			expect(state.getJahrgang(ID_JAHRGANG)?.kuerzel).toBe("05");
			expect(state.getJahrgang(null)?.kuerzel).toBe("JU");
			expect(state.getJahrgang(99)).toBeNull();
		});

		test("Der Filter Jahrgang bietet zuerst JU an und beschränkt die Liste auf die gewählten Jahrgänge", async () => {
			const state = await createLoadedState(null, createStundentafelJU(1, 1, null), createStundentafel(2, 1), Object.assign(createStundentafel(3, 1), { idJahrgang: ID_JAHRGANG_6 }));
			const optionen = state.filter.options.jahrgaenge;
			expect(optionen.map(j => j.kuerzel)).toEqual(["JU", "05", "06"]);
			expect(state.filter.isActive).toBe(false);

			state.filter.jahrgaengeModel = [optionen[0]];
			expect(visible(state)).toEqual([1]);
			expect(state.filter.isActive).toBe(true);
			state.filter.jahrgaengeModel = [optionen[0], optionen[1]];
			expect(visible(state)).toEqual([2, 1]);
			state.filter.setDefault();
			expect(visible(state)).toEqual([2, 3, 1]);
		});

		test("Die Filter Schulgliederung und Fachklasse zeigen nur Stundentafeln, bei denen der Wert gesetzt ist", async () => {
			context.schulform = Schulform.BK;
			server.getFachklassen.mockResolvedValue(ArrayList.of(Object.assign(new FachklasseEintrag(), { id: 70, kuerzel: "FK" })));
			const gliederung = Schulgliederung.data().getWertByKuerzel("A01")!;
			const state = await createLoadedState(null,
				createStundentafelJU(1, 1, gliederung.daten(2026)!.id),
				createStundentafelJU(2, 2, null),
				Object.assign(createStundentafel(3, 3), { idFachklasse: 70 }));

			state.filter.schulgliederungenModel = [gliederung];
			expect(visible(state)).toEqual([1]);
			state.filter.setDefault();
			state.filter.fachklassenModel = [state.fachklassen.get(70)!];
			expect(visible(state)).toEqual([3]);
		});

		test("Nicht sichtbare Stundentafeln werden erst ohne den Filter Nur Sichtbare angezeigt", async () => {
			const state = await createLoadedState(null, createStundentafel(1, 1), Object.assign(createStundentafel(2, 2), { istSichtbar: false }));

			expect(visible(state)).toEqual([1]);
			state.filter.nurSichtbarModel = false;
			expect(visible(state)).toEqual([1, 2]);
		});

		test("Die Suche findet die Bezeichnung ohne Beachtung der Groß-/Kleinschreibung", async () => {
			const state = await createLoadedState(null, createStundentafel(1, 1), createStundentafelJU(2, 2, null));
			state.filter.search = "übergreifend";
			expect(visible(state)).toEqual([2]);
		});

		test("Ein gefilterter Jahrgang, den es nach dem erneuten Laden nicht mehr gibt, wird aus dem Filter entfernt", async () => {
			const state = await createLoadedState(null, createStundentafel(1, 1), createStundentafelJU(2, 2, null));
			state.filter.jahrgaengeModel = [state.jahrgaenge.get(ID_JAHRGANG_6)!];
			server.getJahrgaenge.mockResolvedValue(ArrayList.of(Object.assign(new JahrgangsDaten(), { id: ID_JAHRGANG, kuerzel: "05", sortierung: 1 })));
			await state.init(18, false);

			expect(state.filter.isActive).toBe(false);
			expect(visible(state)).toEqual([1, 2]);
		});

		test("Fachklassen und Gewichtung nur bei BK, SB und HI", async () => {
			const stateGy = await createLoadedState(null);
			expect(stateGy.hasGewichtungAndFachklasse).toBe(false);
			expect(server.getFachklassen).not.toHaveBeenCalled();

			for (const schulform of [Schulform.BK, Schulform.SB, Schulform.HI]) {
				context.schulform = schulform;
				const state = await createLoadedState(null);
				expect(state.hasGewichtungAndFachklasse).toBe(true);
			}
			expect(server.getFachklassen).toHaveBeenCalledTimes(3);
		});

	});

	describe("Klassen für die Übernahme", () => {

		test("Bei der Stundentafel eines Jahrgangs sind es dessen Klassen, sortiert nach Kürzel und unabhängig von der Schulgliederung", async () => {
			server.getKlassenDatenMinimalBySchuljahresabschnitt.mockResolvedValue(ArrayList.of(
				createKlasse(1, "5b", ID_JAHRGANG, { idSchulgliederung: 32 }), createKlasse(2, "6a", ID_JAHRGANG_6), createKlasse(3, "5a", ID_JAHRGANG), createKlasse(4, "X", null)));
			const state = await createLoadedState(1, Object.assign(createStundentafel(1, 1), { idSchulgliederung: ID_SCHULGLIEDERUNG }));

			expect(server.getKlassenDatenMinimalBySchuljahresabschnitt).toHaveBeenCalledWith("test", ID_ABSCHNITT);
			expect(klassen(state)).toEqual(["05: 5a,5b"]);
		});

		test("Bei einer jahrgangsübergreifenden Stundentafel sind es die Klassen aller Jahrgänge und die jahrgangsübergreifenden Klassen", async () => {
			server.getKlassenDatenMinimalBySchuljahresabschnitt.mockResolvedValue(ArrayList.of(
				createKlasse(4, "X", null), createKlasse(2, "6a", ID_JAHRGANG_6), createKlasse(3, "5a", ID_JAHRGANG)));
			const state = await createLoadedState(1, createStundentafelJU(1, 1, null));

			expect(klassen(state)).toEqual(["05: 5a", "06: 6a", "JU: X"]);
		});

		test("Gilt eine jahrgangsübergreifende Stundentafel für eine Schulgliederung, so sind es nur die Klassen dieser Schulgliederung", async () => {
			server.getKlassenDatenMinimalBySchuljahresabschnitt.mockResolvedValue(ArrayList.of(
				createKlasse(1, "5a", ID_JAHRGANG, { idSchulgliederung: ID_SCHULGLIEDERUNG }),
				createKlasse(2, "5b", ID_JAHRGANG, { idSchulgliederung: 32 }),
				createKlasse(3, "5c", ID_JAHRGANG, { idSchulgliederung: -1 })));
			const state = await createLoadedState(1, createStundentafelJU(1, 1, 32), createStundentafelJU(2, 2, -1));

			expect(klassen(state)).toEqual(["05: 5b"]);
			// Eine unbekannte Schulgliederung (-1) passt auch nicht zu einer Klasse ohne eindeutige Schulgliederung
			await state.navigator.select(2);
			expect(klassen(state)).toEqual([]);
		});

		test("Die Schulgliederung passt auch, wenn sie im Schuljahr der Klassen eine andere ID hat", async () => {
			const idA12 = (schuljahr: number) => Schulgliederung.data().getWertByKuerzel("A12")!.daten(schuljahr)!.id;
			expect(idA12(2024)).not.toBe(idA12(2026));
			server.getKlassenDatenMinimalBySchuljahresabschnitt.mockResolvedValue(ArrayList.of(
				createKlasse(1, "5a", ID_JAHRGANG, { idSchulgliederung: idA12(2024) }),
				createKlasse(2, "5b", ID_JAHRGANG, { idSchulgliederung: Schulgliederung.data().getWertByKuerzel("A13")!.daten(2024)!.id })));
			const state = await createLoadedState(1, createStundentafelJU(1, 1, idA12(2026)));

			expect(klassen(state)).toEqual(["05: 5a"]);
		});

		test("Gilt die Stundentafel für eine Fachklasse, so sind es nur die Klassen dieser Fachklasse", async () => {
			server.getKlassenDatenMinimalBySchuljahresabschnitt.mockResolvedValue(ArrayList.of(
				createKlasse(1, "5a", ID_JAHRGANG, { idFachklasse: 7 }), createKlasse(2, "5b", ID_JAHRGANG, { idFachklasse: 8 }), createKlasse(3, "5c", ID_JAHRGANG)));
			const state = await createLoadedState(1, createStundentafel(1, 1), Object.assign(createStundentafel(2, 2), { idFachklasse: 7 }), Object.assign(createStundentafelJU(3, 3, null), { idFachklasse: 8 }));

			expect(klassen(state)).toEqual(["05: 5a,5b,5c"]);
			await state.navigator.select(2);
			expect(klassen(state)).toEqual(["05: 5a"]);
			await state.navigator.select(3);
			expect(klassen(state)).toEqual(["05: 5b"]);
		});

		test("Nach einem Wechsel des Schuljahresabschnitts sind es die Klassen des neuen Abschnitts, die Stundentafel bleibt gewählt", async () => {
			server.getKlassenDatenMinimalBySchuljahresabschnitt.mockImplementation((_: string, id: number) => Promise.resolve(ArrayList.of(createKlasse(id, `5-${id}`, ID_JAHRGANG))));
			const state = await createLoadedState(2, createStundentafel(1, 1), createStundentafel(2, 2));
			server.transferStundentafel.mockResolvedValue(new StundentafelTransferResponse());

			await state.init(18, false);

			expect(state.stammdaten.id).toBe(2);
			expect(klassen(state)).toEqual(["05: 5-18"]);
			await state.transfer([18]);
			expect(server.transferStundentafel.mock.calls[0][2]).toBe(18);
		});

		test("Nur eine sichtbare Stundentafel kann übernommen werden", async () => {
			const state = await createLoadedState(1, createStundentafel(1, 1), Object.assign(createStundentafel(2, 2), { istSichtbar: false }), createStundentafelJU(3, 3, 32));

			expect(state.transferBlockReason).toBeNull();
			await state.navigator.select(2);
			expect(state.transferBlockReason).toBe("Die Stundentafel ist nicht sichtbar.");
			await state.navigator.select(3);
			expect(state.transferBlockReason).toBeNull();
		});

		test("Mit der funktionsbezogenen Kompetenz ist die Übernahme nur bei den eigenen Klassen möglich", async () => {
			context.kompetenzen = new Set([BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN]);
			const state = await createLoadedState(null);

			expect(state.hasTransferKompetenz).toBe(true);
			expect([7, 8].map(id => state.hatKompetenzKlasse(id))).toEqual([true, false]);
			context.kompetenzen = new Set([BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN]);
			expect(state.hasTransferKompetenz).toBe(false);
		});

		test("transfer: Überträgt die gewählte Stundentafel für die Klassen im ausgewählten Abschnitt", async () => {
			const state = await createLoadedState(1, createStundentafel(1, 10));
			const response = new StundentafelTransferResponse();
			server.transferStundentafel.mockResolvedValue(response);

			expect(await state.transfer([7, 8])).toBe(response);

			const [request, schema, idAbschnitt] = server.transferStundentafel.mock.calls[0] as [{ idStundentafel: number, idsKlassen: ArrayList<number> }, string, number];
			expect(request.idStundentafel).toBe(1);
			expect([...request.idsKlassen]).toEqual([7, 8]);
			expect(schema).toBe("test");
			expect(idAbschnitt).toBe(ID_ABSCHNITT);
		});

	});

	describe("Anlegen und Löschen", () => {

		test("add: Legt die Stundentafel eines Jahrgangs ohne Schulgliederung an und wählt sie aus", async () => {
			const state = await createLoadedState(1, createStundentafel(1, 10));
			server.addStundentafel.mockResolvedValue(createStundentafel(9, 32000));

			await state.add({ bezeichnung: "Neu", idJahrgang: ID_JAHRGANG, idSchulgliederung: 32 });

			expect(server.addStundentafel).toHaveBeenCalledWith({ bezeichnung: "Neu", idJahrgang: ID_JAHRGANG }, "test");
			expect(visible(state)).toEqual([1, 9]);
			expect(state.stammdaten.id).toBe(9);
		});

		test("add: Legt eine jahrgangsübergreifende Stundentafel mit Schulgliederung und Fachklasse an", async () => {
			const state = await createLoadedState(1, createStundentafel(1, 10));
			server.addStundentafel.mockResolvedValue(createStundentafelJU(9, 1, 32));

			await state.add({ bezeichnung: "Neu", idJahrgang: null, idSchulgliederung: 32, idFachklasse: 70 });

			expect(server.addStundentafel).toHaveBeenCalledWith({ bezeichnung: "Neu", idJahrgang: null, idSchulgliederung: 32, idFachklasse: 70 }, "test");
			expect(visible(state)).toEqual([1, 9]);
			expect(state.stammdaten.id).toBe(9);
		});

		test("delete: Löscht die Stundentafeln der Mehrfachauswahl und protokolliert sie, abgelehnte bleiben erhalten", async () => {
			const tafeln = [createStundentafel(1, 10), createStundentafel(2, 20), createStundentafel(3, 30)];
			const state = await createLoadedState(null, ...tafeln);
			await state.setMultiSelection([tafeln[0], tafeln[2]]);
			server.deleteStundentafeln.mockResolvedValue(ArrayList.of(createResponse(1, true), Object.assign(createResponse(3, false), { log: ArrayList.of("Fehler") })));
			server.getStundentafeln.mockResolvedValue(ArrayList.of(tafeln[1], tafeln[2]));

			const [success, logs] = await state.delete();

			expect([...server.deleteStundentafeln.mock.calls[0][0] as ArrayList<number>]).toEqual([1, 3]);
			expect(success).toBe(false);
			expect([...logs]).toEqual(["Stundentafel Stundentafel 1 (ID: 1) wurde erfolgreich gelöscht.", "Fehler"]);
			expect(visible(state)).toEqual([2, 3]);
		});

		test("deleteCheck: Zum Löschen wird nur die Kompetenz zum Löschen benötigt", async () => {
			context.kompetenzen = new Set([BenutzerKompetenz.KATALOG_EINTRAEGE_LOESCHEN]);
			const state = await createLoadedState(null);
			expect(state.deleteCheck().success).toBe(true);

			context.kompetenzen = new Set([BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN]);
			expect(state.deleteCheck().success).toBe(false);
		});

	});

	describe("Daten und Fächer der gewählten Stundentafel", () => {

		test("Die Fächer sind nach der Sortierung geordnet, zum Wechsel der Auswahl ist keine weitere Anfrage nötig", async () => {
			const state = await createLoadedState(1, createStundentafel(1, 1), createStundentafel(2, 2, createFach(3, 2), createFach(4, 1)));
			expect(state.stammdaten.faecher).toEqual([]);
			await state.navigator.select(2);

			expect(state.stammdaten.faecher.map(f => f.id)).toEqual([4, 3]);
			expect(server.getStundentafeln).toHaveBeenCalledOnce();
			expect(server.getLehrer).toHaveBeenCalledOnce();
		});

		test("patch: Die Änderung erscheint in der Liste und ordnet sie neu, die Fächer bleiben erhalten", async () => {
			const state = await createLoadedState(1, createStundentafel(1, 1, createFach(3, 1), createFach(4, 2)), createStundentafel(2, 2));

			await state.stammdaten.patch({ bezeichnung: "Neu", sortierung: 5 });

			expect(server.patchStundentafel).toHaveBeenCalledExactlyOnceWith({ bezeichnung: "Neu", sortierung: 5 }, "test", 1);
			expect([...state.filter.visible].map(s => s.bezeichnung)).toEqual(["Stundentafel 2", "Neu"]);
			expect(state.stammdaten.faecher.map(f => f.id)).toEqual([3, 4]);
		});

		test("Nach einem erneuten Laden bleibt die Stundentafel mit den neuen Werten des Servers gewählt, statt einer gelöschten wird die erste gewählt", async () => {
			const state = await createLoadedState(2, createStundentafel(1, 1), createStundentafel(2, 2));
			server.getStundentafeln.mockResolvedValue(ArrayList.of(createStundentafel(1, 1), createStundentafel(2, 2, createFach(3, 1))));
			await state.init(18, false);
			expect(state.stammdaten.id).toBe(2);
			expect(state.stammdaten.faecher.map(f => f.id)).toEqual([3]);

			server.getStundentafeln.mockResolvedValue(ArrayList.of(createStundentafel(1, 1)));
			await state.init(19, false);
			expect(state.stammdaten.id).toBe(1);
		});

		test("lehrer: Zur Auswahl stehen nur sichtbare Lehrkräfte, zugeordnete unsichtbare sind aber über die ID erreichbar", async () => {
			server.getLehrer.mockResolvedValue(ArrayList.of(
				Object.assign(new LehrerListeEintrag(), { id: 1, kuerzel: "C", istSichtbar: true }),
				Object.assign(new LehrerListeEintrag(), { id: 2, kuerzel: "A", istSichtbar: false }),
				Object.assign(new LehrerListeEintrag(), { id: 3, kuerzel: "B", istSichtbar: true })));
			const { stammdaten } = await createLoadedState(null);

			expect(stammdaten.lehrer.map(l => l.kuerzel)).toEqual(["B", "C"]);
			expect(stammdaten.getLehrer(2)?.kuerzel).toBe("A");
			expect(stammdaten.getLehrer(null)).toBeNull();
			expect(stammdaten.getLehrer(4)).toBeNull();
		});

		test("addFach: Fügt das Fach der gewählten Stundentafel hinzu", async () => {
			const state = await createLoadedState(1, createStundentafel(1, 10, createFach(3, 1)));
			server.addStundentafelFach.mockResolvedValue(createFach(4, 2));

			await state.stammdaten.addFach({ idFach: 104, sortierung: 2 });

			expect(server.addStundentafelFach).toHaveBeenCalledExactlyOnceWith({ idFach: 104, sortierung: 2 }, "test", 1);
			expect(state.stammdaten.faecher.map(f => f.id)).toEqual([3, 4]);
		});

		test("patchFach: Ersetzt das Fach durch die Antwort des Servers", async () => {
			const state = await createLoadedState(1, createStundentafel(1, 10, createFach(3, 1), createFach(4, 2)));
			server.patchStundentafelFach.mockResolvedValue(createFach(3, 9));

			await state.stammdaten.patchFach(3, { sortierung: 9 });

			expect(server.patchStundentafelFach).toHaveBeenCalledExactlyOnceWith({ sortierung: 9 }, "test", 3);
			expect(state.stammdaten.faecher.map(f => f.id)).toEqual([4, 3]);
		});

		test("removeFaecher: Entfernt nur die erfolgreich gelöschten Fächer und meldet den Rest als Fehler", async () => {
			const state = await createLoadedState(1, createStundentafel(1, 10, createFach(3, 1), createFach(4, 2)));
			server.deleteStundentafelFaecher.mockResolvedValue(ArrayList.of(createResponse(3, true), createResponse(4, false)));

			await expect(state.stammdaten.removeFaecher([3, 4])).rejects.toThrow();

			expect(state.stammdaten.faecher.map(f => f.id)).toEqual([4]);
		});

		test.each([
			["patch", server.patchStundentafel, (state: StundentafelnAuswahlStateImpl) => state.stammdaten.patch({ sortierung: 5 })],
			["addFach", server.addStundentafelFach, (state: StundentafelnAuswahlStateImpl) => state.stammdaten.addFach({ idFach: 112 })],
			["patchFach", server.patchStundentafelFach, (state: StundentafelnAuswahlStateImpl) => state.stammdaten.patchFach(11, { sortierung: 5 })],
			["removeFaecher", server.deleteStundentafelFaecher, (state: StundentafelnAuswahlStateImpl) => state.stammdaten.removeFaecher([11])],
		])("isSaving: %s gilt bis zur letzten Antwort des Servers als Speichern, auch nach einem Fehler", async (_, request, save) => {
			const state = await createLoadedState(1, createStundentafel(1, 1, createFach(11, 1)));
			const rejects: ((reason: Error) => void)[] = [];
			request.mockImplementation(() => new Promise((_, reject) => rejects.push(reject)));
			expect(state.stammdaten.isSaving).toBe(false);

			const first = save(state);
			const second = save(state);
			expect(state.stammdaten.isSaving).toBe(true);
			rejects[0](new Error("Keine Verbindung"));
			await expect(first).rejects.toThrow("Keine Verbindung");
			expect(state.stammdaten.isSaving).toBe(true);
			rejects[1](new Error("Keine Verbindung"));
			await expect(second).rejects.toThrow("Keine Verbindung");
			expect(state.stammdaten.isSaving).toBe(false);
			request.mockReset();
		});

		test("Wird während des Speicherns eines Fachs eine andere Stundentafel gewählt, so bleibt diese gewählt", async () => {
			const state = await createLoadedState(1, createStundentafel(1, 1), createStundentafel(2, 2));
			server.addStundentafelFach.mockImplementation(async () => {
				await state.navigator.select(2);
				return createFach(4, 2);
			});

			await state.stammdaten.addFach({ idFach: 104 });

			expect(state.stammdaten.id).toBe(2);
			await state.navigator.select(1);
			expect(state.stammdaten.faecher.map(f => f.id)).toEqual([4]);
		});

		describe("Wird die Liste während des Speicherns eines Fachs neu geladen, so zeigt die Stundentafel die Änderung", () => {

			/** Beantwortet eine Anfrage erst, nachdem die Liste mit den übergebenen Fächern neu geladen wurde */
			function respondAfterReload<T>(state: StundentafelnAuswahlStateImpl, response: T, ...faecher: StundentafelFach[]): () => Promise<T> {
				return async () => {
					server.getStundentafeln.mockResolvedValue(ArrayList.of(createStundentafel(1, 1, ...faecher)));
					await state.init(ID_ABSCHNITT + 1, false);
					return response;
				};
			}

			function idsFaecher(state: StundentafelnAuswahlStateImpl): number[] {
				expect(state.liste.get(state.stammdaten.datenOrException().id)).toBe(state.stammdaten.daten);
				return state.stammdaten.faecher.map(f => f.id);
			}

			test("Hinzugefügt, die neue Liste enthält das Fach noch nicht", async () => {
				const state = await createLoadedState(1, createStundentafel(1, 1, createFach(3, 1)));
				server.addStundentafelFach.mockImplementation(respondAfterReload(state, createFach(4, 2), createFach(3, 1)));

				await state.stammdaten.addFach({ idFach: 104 });

				expect(idsFaecher(state)).toEqual([3, 4]);
			});

			test("Hinzugefügt, die neue Liste enthält das Fach bereits", async () => {
				const state = await createLoadedState(1, createStundentafel(1, 1, createFach(3, 1)));
				server.addStundentafelFach.mockImplementation(respondAfterReload(state, createFach(4, 2), createFach(3, 1), createFach(4, 2)));

				await state.stammdaten.addFach({ idFach: 104 });

				expect(idsFaecher(state)).toEqual([3, 4]);
			});

			test("Geändert", async () => {
				const state = await createLoadedState(1, createStundentafel(1, 1, createFach(3, 1), createFach(4, 2)));
				server.patchStundentafelFach.mockImplementation(respondAfterReload(state, createFach(3, 9), createFach(3, 1), createFach(4, 2)));

				await state.stammdaten.patchFach(3, { sortierung: 9 });

				expect(idsFaecher(state)).toEqual([4, 3]);
			});

			test("Entfernt", async () => {
				const state = await createLoadedState(1, createStundentafel(1, 1, createFach(3, 1), createFach(4, 2)));
				server.deleteStundentafelFaecher.mockImplementation(respondAfterReload(state, ArrayList.of(createResponse(3, true)), createFach(3, 1), createFach(4, 2)));

				await state.stammdaten.removeFaecher([3]);

				expect(idsFaecher(state)).toEqual([4]);
			});

			test("Hinzugefügt, danach wurde eine andere Stundentafel gewählt", async () => {
				const state = await createLoadedState(1, createStundentafel(1, 1), createStundentafel(2, 2));
				server.addStundentafelFach.mockImplementation(async () => {
					server.getStundentafeln.mockResolvedValue(ArrayList.of(createStundentafel(1, 1), createStundentafel(2, 2)));
					await state.init(ID_ABSCHNITT + 1, false);
					await state.navigator.select(2);
					return createFach(4, 2);
				});

				await state.stammdaten.addFach({ idFach: 104 });

				expect(state.stammdaten.id).toBe(2);
				expect(idsFaecher(state)).toEqual([]);
				await state.navigator.select(1);
				expect(idsFaecher(state)).toEqual([4]);
			});

			test("Hinzugefügt, die Stundentafel ist nicht mehr in der Liste", async () => {
				const state = await createLoadedState(1, createStundentafel(1, 1), createStundentafel(2, 2));
				server.addStundentafelFach.mockImplementation(async () => {
					server.getStundentafeln.mockResolvedValue(ArrayList.of(createStundentafel(2, 2)));
					await state.init(ID_ABSCHNITT + 1, false);
					return createFach(4, 2);
				});

				await expect(state.stammdaten.addFach({ idFach: 104 })).resolves.toBeUndefined();

				expect(state.stammdaten.id).toBe(2);
				expect(idsFaecher(state)).toEqual([]);
			});

		});

		test("kursarten: Liefert die allgemeinen Kursarten der Schulform einschließlich PUK sowie E und G, aber keine speziellen Kursarten", async () => {
			context.schulform = Schulform.GE;
			const { kursarten } = (await createLoadedState(null)).stammdaten;
			const kuerzel = [...kursarten.keys()];

			expect(kuerzel).toEqual(expect.arrayContaining(["DK", "E", "G", "GK", "LK", "PJK", "PUK", "VTF"]));
			expect(kuerzel.some(k => ["GKM", "GKS", "AB3", "LK1", "LK2", "EFSP", "AGKWB"].includes(k))).toBe(false);
			expect(kuerzel).toEqual([...kuerzel].sort());
			expect(kursarten.get("GK")).toBe("Grundkurs");
		});

		test("kursarten: Bietet an der Grundschule weder Oberstufen- noch Differenzierungskurse an", async () => {
			context.schulform = Schulform.G;
			const kuerzel = [...(await createLoadedState(null)).stammdaten.kursarten.keys()];

			expect(kuerzel).toContain("PUK");
			expect(kuerzel.some(k => ["GK", "LK", "DK", "E", "G"].includes(k))).toBe(false);
		});

		test("defaultKursart: Neue Fächer werden mit PUK vorbelegt, sofern PUK an der Schulform zulässig ist", async () => {
			const { stammdaten } = await createLoadedState(null);
			expect(stammdaten.defaultKursart).toBe("PUK");
			context.schulform = Schulform.WB;
			expect(stammdaten.defaultKursart).toBeNull();
		});

	});

});
