import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import { KlassenListeEintrag } from "@core/asd/data/klassen/KlassenListeEintrag";
import { Schueler } from "@core/asd/data/schueler/Schueler";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { PruefungsordnungUtils } from "@core/core/utils/schule/PruefungsordnungUtils";
import { ArrayList } from "@core/java/util/ArrayList";

import { GenericGruppenprozessState } from "~/states/GenericGruppenprozessState";
import { KlassenDatenBereich } from "~/states/klassen/KlassenDatenBereich";
import { KlassenFolgeaenderungenQuery } from "~/states/klassen/KlassenFolgeaenderungenQuery";

const server = vi.hoisted(() => ({ getKlassenMultiple: vi.fn(), patchKlassen: vi.fn() }));

vi.mock("~/router/Api", () => ({ api: { server, schema: "test" } }));
vi.mock("@ui/states/SchuleState", () => ({ useSchuleState: () => ({ schulform: Schulform.BK }) }));
vi.mock("@ui/states/AbschnittState", () => ({ useAbschnittState: () => ({ auswahl: { schuljahr: 2025 } }) }));
vi.mock("@ui/states/ApiStatusState", () => ({ useApiStatusState: () => ({ call: async <T>(f: () => Promise<T>) => await f() }) }));
vi.mock("~/states/klassen/KlassenAuswahlState", () => {
	const katalog = { get: (id: number) => ({ id, kuerzel: "K" + id, bezeichnung: "B" + id, vorname: "V", nachname: "N" }) };
	return { useKlassenAuswahlState: () => ({ jahrgaenge: katalog, lehrer: katalog, fachklassen: { ...katalog, list: () => FACHKLASSEN }, stammdaten: { query } }) };
});

/** Die Abfrage aus dem State der Stammdaten */
const query = new KlassenFolgeaenderungenQuery();

/** Zwei Schulgliederungen, die erste mit zwei Historieneinträgen desselben Kürzels */
const ID_GLIEDERUNG_1 = 1012002;
const ID_GLIEDERUNG_1_ALT = 1012001;
const ID_GLIEDERUNG_2 = 1001000;

const FACHKLASSEN = [
	{ id: 1, idSchulgliederung: ID_GLIEDERUNG_1, istSichtbar: true },
	{ id: 2, idSchulgliederung: ID_GLIEDERUNG_1, istSichtbar: false },
	{ id: 3, idSchulgliederung: ID_GLIEDERUNG_2, istSichtbar: true },
	{ id: 4, idSchulgliederung: null, istSichtbar: true },
];

describe("KlassenDatenBereich", () => {

	/** Klasse 1 mit einem Schüler und den Klassenleitungen 21 und 20, Klasse 2 ohne Schüler mit der Klassenleitung 20 */
	let klassen: KlassenDaten[];
	let eintraege: Map<number, KlassenListeEintrag>;
	let state: GenericGruppenprozessState<KlassenListeEintrag>;
	let bereich: KlassenDatenBereich;

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(async () => {
		vi.resetAllMocks();
		klassen = [
			Object.assign(new KlassenDaten(), { id: 1, kuerzel: "05a", idJahrgang: 5, idSchulgliederung: ID_GLIEDERUNG_1, klassenLeitungen: ArrayList.of(21, 20),
				schueler: ArrayList.of(Object.assign(new Schueler(), { id: 100 })) }),
			Object.assign(new KlassenDaten(), { id: 2, kuerzel: "05b", idJahrgang: 5, idSchulgliederung: ID_GLIEDERUNG_2, klassenLeitungen: ArrayList.of(20) }),
		];
		server.getKlassenMultiple.mockResolvedValue(klassen);
		await register();
	});

	/** Meldet den Bereich mit den aktuellen Klassen an */
	async function register(): Promise<void> {
		eintraege = new Map([1, 2].map(id => [id, Object.assign(new KlassenListeEintrag(), { id })]));
		state = new GenericGruppenprozessState<KlassenListeEintrag>({ getEntry: id => eintraege.get(id) ?? null, getMultiSelection: () => ArrayList.of(1, 2), commit: vi.fn() });
		bereich = await state.register(KlassenDatenBereich.SCHLUESSEL, () => new KlassenDatenBereich());
	}

	/** Die Änderungen, die mit dem einzigen Aufruf an den Server gesendet wurden, mit Arrays statt Listen */
	function getPatches(): unknown[] {
		expect(server.patchKlassen).toHaveBeenCalledOnce();
		return [...server.patchKlassen.mock.calls[0][0]].map(patch => Object.fromEntries(Object.entries(patch).map(([key, value]) => [key, (value instanceof ArrayList) ? [...value] : value])));
	}

	test("Daten und Klassenleitungen werden mit einem Aufruf gespeichert und in die Auswahlliste übernommen", async () => {
		bereich.model.sortierung.value = 4;
		bereich.model.beschreibung.value = "Neu";
		bereich.model.parallelitaet.value = "C";
		bereich.klassenleitungen.add(10);
		await expect(state.patchMultiple()).resolves.toBe(true);
		const basis = { sortierung: 4, beschreibung: "Neu", parallelitaet: "C" };
		expect(getPatches()).toEqual([{ id: 1, ...basis, klassenLeitungen: [21, 20, 10] }, { id: 2, ...basis, klassenLeitungen: [20, 10] }]);
		expect(eintraege.get(1)).toMatchObject({ ...basis, idJahrgang: 5 });
		expect([...eintraege.get(1)!.idsKlassenleitungen]).toEqual([21, 20, 10]);
		expect(state.hasPending).toBe(false);
	});

	test("nur Klassen mit geänderter Klassenleitung werden gesendet, die übrige Reihenfolge bleibt", async () => {
		bereich.klassenleitungen.remove(21);
		await state.patchMultiple();
		expect(getPatches()).toEqual([{ id: 1, klassenLeitungen: [20] }]);
	});

	test("Jahrgang und Parallelität können geleert werden, ohne dass Lernabschnitte betroffen sind", async () => {
		bereich.model.setPending("idJahrgang", null);
		bereich.model.setPending("parallelitaet", null);
		await expect(state.patchMultiple()).resolves.toBe(true);
		expect(getPatches()).toEqual([{ id: 1, idJahrgang: null, parallelitaet: null }, { id: 2, idJahrgang: null, parallelitaet: null }]);
	});

	test.each([true, false])("vor der Übernahme in die Lernabschnitte wird einmal nachgefragt, Antwort: %s", async isConfirmed => {
		bereich.model.setPending("idJahrgang", 6);
		bereich.klassenleitungen.remove(20);
		const result = state.patchMultiple();
		await vi.waitFor(() => expect(query.info).toEqual({ attribute: ["Jahrgang"], countKlassen: 1, countSchueler: 1 }));
		expect(server.patchKlassen).not.toHaveBeenCalled();
		query.reply(isConfirmed);
		await expect(result).resolves.toBe(isConfirmed);
		expect(server.patchKlassen).toHaveBeenCalledTimes(isConfirmed ? 1 : 0);
		expect(state.hasPending).toBe(!isConfirmed);
	});

	test("werden die Änderungen verworfen, so wird auch die offene Abfrage geschlossen", async () => {
		bereich.model.setPending("idJahrgang", 6);
		const result = state.patchMultiple();
		await vi.waitFor(() => expect(query.info).not.toBeNull());
		state.clearPending();
		await expect(result).resolves.toBe(false);
		expect(query.info).toBeNull();
	});

	test("bei einem Fehler bleiben alle Änderungen vorgemerkt", async () => {
		server.patchKlassen.mockRejectedValue(new Error("Fehler"));
		bereich.model.sortierung.value = 4;
		bereich.klassenleitungen.remove(20);
		await expect(state.patchMultiple()).rejects.toThrow("Fehler");
		expect(bereich.model.pending).toEqual({ sortierung: 4 });
		expect(bereich.klassenleitungen.getPendingType(20)).toBe("remove");
	});

	test.each<[string, () => void]>([
		["negative Sortierung", () => bereich.model.sortierung.value = -1],
		["zu lange Beschreibung", () => bereich.model.beschreibung.value = "x".repeat(151)],
	])("ungültige Werte sperren das Speichern: %s", async (_, change) => {
		change();
		expect(state.isPatchAllowed).toBe(false);
		await expect(state.patchMultiple()).rejects.toThrow();
		expect(server.patchKlassen).not.toHaveBeenCalled();
	});

	test("eine Fachklasse kann nur bei gemeinsamer Schulgliederung gewählt werden", () => {
		expect(bereich.model.hasCommonSchulgliederung).toBe(false);
		expect(bereich.model.fachklassen.value).toEqual([]);
		bereich.model.setPending("idSchulgliederung", ID_GLIEDERUNG_1);
		expect(bereich.model.hasCommonSchulgliederung).toBe(true);
		expect(bereich.model.fachklassen.value.map(f => f.id)).toEqual([1]);
	});

	test("Schulgliederungen mit gleichem Kürzel gelten als gemeinsame Schulgliederung", async () => {
		klassen[1].idSchulgliederung = ID_GLIEDERUNG_1_ALT;
		await register();
		expect(bereich.model.fachklassen.value.map(f => f.id)).toEqual([1]);
	});

	test("passt die gewählte Fachklasse nicht mehr zur Schulgliederung, so ist das Speichern gesperrt", () => {
		bereich.model.setPending("idSchulgliederung", ID_GLIEDERUNG_1);
		bereich.model.setPending("idFachklasse", 1);
		expect(state.isPatchAllowed).toBe(true);
		bereich.model.setPending("idSchulgliederung", ID_GLIEDERUNG_2);
		expect(state.isPatchAllowed).toBe(false);
		expect(state.patchHinweise).toEqual(["Fachklasse: Die Fachklasse passt nicht zur Schulgliederung der Klassen."]);
		bereich.model.setPending("idFachklasse", null);
		expect(state.isPatchAllowed).toBe(true);
	});

	describe("Prüfungsordnung", () => {

		/** Die Auswahl zu einer Schulgliederung am Berufskolleg ohne Einschränkung nach Jahrgang, Klassenart und Fachklasse */
		function getAuswahl(kuerzelGliederung: string): string[] {
			return [...PruefungsordnungUtils.getAuswahl(2025, Schulform.BK, Schulgliederung.data().getWertByKuerzel(kuerzelGliederung), null, null, null)];
		}

		test("zur Auswahl stehen nur die Prüfungsordnungen, die für alle Klassen zulässig sind", () => {
			// A12 und A01 haben keine gemeinsame Prüfungsordnung (A-AV bzw. A-FK der APO-BK)
			expect(getAuswahl("A12").filter(kuerzel => getAuswahl("A01").includes(kuerzel))).toEqual([]);
			expect(bereich.model.pruefungsordnungen.value).toEqual([]);
			bereich.model.setPending("idSchulgliederung", ID_GLIEDERUNG_2);
			expect(bereich.model.pruefungsordnungen.value).toEqual(getAuswahl("A01"));
			expect(bereich.model.pruefungsordnungen.value).not.toEqual([]);
		});

		test("eine für eine der Klassen unzulässige Prüfungsordnung sperrt das Speichern", () => {
			bereich.model.setPending("pruefungsordnung", getAuswahl("A01")[0]);
			expect(state.isPatchAllowed).toBe(false);
			expect(bereich.model.getFehlerDetails("pruefungsordnung").length).toBe(1);
			bereich.model.setPending("idSchulgliederung", ID_GLIEDERUNG_2);
			expect(state.isPatchAllowed).toBe(true);
		});

		test("eine abweichende Schulgliederung macht eine unveränderte Prüfungsordnung nicht ungültig", () => {
			klassen[0].pruefungsordnung = "XYZ";
			bereich.model.setPending("idSchulgliederung", ID_GLIEDERUNG_2);
			expect(state.isPatchAllowed).toBe(true);
		});

		test("die Anzeige ergänzt das Kürzel um den Text des Core-Types", () => {
			const kuerzel = getAuswahl("A01")[0];
			const text: string = bereich.model.displayText("pruefungsordnung", kuerzel);
			expect(text.startsWith(`${kuerzel} (`) && text.endsWith(")")).toBe(true);
			expect(bereich.model.attributBezeichnung("pruefungsordnung")).toBe("Prüfungsordnung");
		});

	});

	test("die Anzeigetexte entsprechen der Einzelansicht", () => {
		expect(bereich.model.displayText("idJahrgang", 5)).toBe("K5 - B5");
		expect(bereich.model.nullText("idJahrgang")).toBe("JU - Jahrgangsübergreifend");
		expect(bereich.model.nullText("idFachklasse")).toBe("Keine Daten");
		expect(bereich.model.displayText("idFachklasse", 1)).toBe("K1 - B1");
		expect(bereich.model.displayText("idSchulgliederung", -1)).toBe("Keine Daten");
		expect(bereich.model.displayText("istJva", true)).toBe("Ja");
	});

});
