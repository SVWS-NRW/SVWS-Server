import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { KursLehrer } from "@core/asd/data/kurse/KursLehrer";
import { Schueler } from "@core/asd/data/schueler/Schueler";
import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { ArrayList } from "@core/java/util/ArrayList";

import { GenericGruppenprozessState } from "~/states/GenericGruppenprozessState";
import { KurseDatenBereich } from "~/states/kurse/KurseDatenBereich";
import { KursFolgeaenderungenQuery } from "~/states/kurse/KursFolgeaenderungenQuery";

const server = vi.hoisted(() => ({
	getKurseSchuelerMitDoppeltemFach: vi.fn(),
	patchKurse: vi.fn(),
	addKurseLehrer: vi.fn(),
	patchKurseLehrer: vi.fn(),
	deleteKurseLehrer: vi.fn(),
}));

vi.mock("~/router/Api", () => ({ api: { server, schema: "test" } }));
vi.mock("@ui/states/ApiStatusState", () => ({ useApiStatusState: () => ({ call: async <T>(f: () => Promise<T>) => await f() }) }));
vi.mock("@ui/states/SchuleState", () => ({
	useSchuleState: () => ({ schuljahr: 2025, validatorKontext: new ValidatorKontext(123456, Schulform.GY, ArrayList.of(schuljahresabschnitt), 1, false) }),
}));
vi.mock("@ui/states/AbschnittState", () => ({
	useAbschnittState: () => ({ get: () => schuljahresabschnitt, istSchuljahresabschnittAktuell: () => abschnitt.istAktuell }),
}));
vi.mock("~/states/kurse/KurseAuswahlState", () => {
	const katalog = { get: (id: number) => ({ id, kuerzel: "K" + id, vorname: "V", nachname: "N" }) };
	const faecher = { get: (id: number) => (id === 0) ? null : { id, kuerzel: "K" + id, kuerzelStatistik: KUERZEL_STATISTIK.get(id) ?? "D" } };
	return { useKurseAuswahlState: () => ({
		jahrgaenge: katalog, lehrer: katalog, faecher, stammdaten: { query }, liste: { list: () => kursliste },
		getIdsStatistikrelevanteLehrer: () => ArrayList.of(5, 7),
	}) };
});

/** Fach 12 hat ein unbekanntes Statistik-Kürzel, Fach 13 ist seit 2023 nicht mehr gültig, alle anderen Fächer sind Deutsch */
const KUERZEL_STATISTIK = new Map([[12, "XYZ"], [13, "BH"]]);

/** Der Schuljahresabschnitt der Kurse */
const schuljahresabschnitt = Object.assign(new Schuljahresabschnitt(), { id: 1, schuljahr: 2025, abschnitt: 1 });

/** Gibt an, ob der ausgewählte Schuljahresabschnitt der aktuelle Abschnitt der Schule ist */
const abschnitt = { istAktuell: true };

/** Die Abfrage aus dem State der Stammdaten */
const query = new KursFolgeaenderungenQuery();

/** Die Auswahlliste mit allen Kursen des Schuljahresabschnitts */
let kursliste: KursDaten[] = [];

/** Erzeugt eine Zusatzkraft */
function kursLehrer(idKurs: number, idLehrer: number, wochenstundenLehrer: number): KursLehrer {
	return Object.assign(new KursLehrer(), { idKurs, idLehrer, wochenstundenLehrer });
}

describe("KurseDatenBereich", () => {

	/** Kurs 1 mit Lehrkraft, einem Schüler, Jahrgang 5 und Schiene 2; Kurs 2 ohne Lehrkraft und Schüler mit den Jahrgängen 5 und 6 */
	let kurse: Map<number, KursDaten>;
	let state: GenericGruppenprozessState<KursDaten>;
	let bereich: KurseDatenBereich;

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(async () => {
		vi.resetAllMocks();
		abschnitt.istAktuell = true;
		server.getKurseSchuelerMitDoppeltemFach.mockResolvedValue([]);
		const basis = { idSchuljahresabschnitt: 1, idFach: 10, kursartAllg: "GK", wochenstunden: 3 };
		kurse = new Map<number, KursDaten>([
			[1, Object.assign(new KursDaten(), {
				...basis, id: 1, kuerzel: "D-GK1", idLehrer: 5, wochenstundenLehrer: 3, idJahrgaenge: ArrayList.of(5), schienen: ArrayList.of(2),
				schueler: ArrayList.of(Object.assign(new Schueler(), { id: 100 })), weitereLehrer: ArrayList.of(kursLehrer(1, 20, 1)),
			})],
			[2, Object.assign(new KursDaten(), { ...basis, id: 2, kuerzel: "D-GK2", idLehrer: null, wochenstundenLehrer: 0, idJahrgaenge: ArrayList.of(5, 6) })],
		]);
		kursliste = [...kurse.values()];
		state = new GenericGruppenprozessState<KursDaten>({ getEntry: id => kurse.get(id) ?? null, getMultiSelection: () => ArrayList.of(1, 2), commit: vi.fn() });
		bereich = await state.register(KurseDatenBereich.SCHLUESSEL, () => new KurseDatenBereich());
	});

	/** Die Änderungen, die mit dem einzigen Aufruf an den Server gesendet wurden, mit Arrays statt Listen */
	function getPatches(): unknown[] {
		expect(server.patchKurse).toHaveBeenCalledOnce();
		return [...server.patchKurse.mock.calls[0][0]].map(patch => Object.fromEntries(Object.entries(patch).map(([key, value]) => [key, (value instanceof ArrayList) ? [...value] : value])));
	}

	test("Daten, Jahrgänge und Schienen werden mit einem Aufruf gespeichert und in die Auswahlliste übernommen", async () => {
		bereich.model.wochenstunden.value = 4;
		bereich.jahrgaenge.remove(5);
		bereich.jahrgaenge.add(6);
		bereich.schienen.add(1);
		await expect(state.patchMultiple()).resolves.toBe(true);
		expect(getPatches()).toEqual([
			{ id: 1, wochenstunden: 4, idJahrgaenge: [6], schienen: [2, 1] },
			{ id: 2, wochenstunden: 4, idJahrgaenge: [6], schienen: [1] },
		]);
		expect(kurse.get(1)?.wochenstunden).toBe(4);
		expect([...kurse.get(2)!.idJahrgaenge]).toEqual([6]);
		expect(bereich.jahrgaenge.rows.map(row => [row.idKatalog, row.idsPresent])).toEqual([[6, [1, 2]]]);
		expect(state.hasPending).toBe(false);
	});

	test("Kurse, bei denen sich nichts ändert, werden nicht gesendet", async () => {
		bereich.jahrgaenge.add(6);
		await state.patchMultiple();
		expect(getPatches()).toEqual([{ id: 1, idJahrgaenge: [5, 6] }]);
	});

	test.each<[string, string, number[], () => void, string[]]>([
		["ergänzter Jahrgang, in dem es das Kürzel schon gibt", "d-gk1", [7], () => bereich.jahrgaenge.add(7), ["D-GK1"]],
		["ergänzter Jahrgang, in dem es das Kürzel nicht gibt", "D-GK1", [8], () => bereich.jahrgaenge.add(7), []],
		["anderer Kurs ohne Jahrgang", "D-GK1", [], () => bereich.jahrgaenge.add(7), ["D-GK1"]],
		["alle Jahrgänge entfernt, das Kürzel gibt es in einem anderen Jahrgang", "D-GK1", [8], () => bereich.jahrgaenge.remove(5), ["D-GK1"]],
		["Jahrgang durch einen freien ersetzt", "D-GK1", [5], () => {
			bereich.jahrgaenge.remove(5); bereich.jahrgaenge.add(7);
		}, []],
		["bereits doppeltes Kürzel, Jahrgänge des Kurses unverändert", "D-GK2", [5], () => bereich.jahrgaenge.add(6), []],
		["bereits doppeltes Kürzel, nur andere Daten geändert", "D-GK1", [5], () => bereich.model.wochenstunden.value = 4, []],
	])("Kürzel je Jahrgang eindeutig: %s", async (_, kuerzel, idJahrgaenge, change, betroffen) => {
		kursliste.push(Object.assign(new KursDaten(), { id: 3, kuerzel, idJahrgaenge: ArrayList.of(...idJahrgaenge) }));
		change();
		expect(state.isPatchAllowed).toBe(betroffen.length === 0);
		expect(state.patchHinweise).toEqual(betroffen.map(k => `Jahrgänge: Das Kürzel wäre in einem Jahrgang nicht mehr eindeutig (${k})`));
	});

	test("Kürzel je Jahrgang eindeutig: gleichnamige Kurse innerhalb der Mehrfachauswahl", async () => {
		kurse.get(1)!.kuerzel = "D1";
		Object.assign(kurse.get(2)!, { kuerzel: "D1", idJahrgaenge: ArrayList.of(6) });
		bereich.jahrgaenge.add(7);
		expect(state.patchHinweise).toEqual(["Jahrgänge: Das Kürzel wäre in einem Jahrgang nicht mehr eindeutig (D1; D1)"]);
		await expect(bereich.patchMultiple()).rejects.toThrow();
		expect(server.patchKurse).not.toHaveBeenCalled();
	});

	test("die Wochenstunden der Lehrkraft ändern sich nur bei Kursen mit Lehrkraft", async () => {
		expect(bereich.model.countMitLehrkraft).toBe(1);
		bereich.model.wochenstundenLehrer.value = 2;
		await state.patchMultiple();
		expect(getPatches()).toEqual([{ id: 1, wochenstundenLehrer: 2 }]);
	});

	test("beim Entfernen der Lehrkraft werden ihre Wochenstunden auf 0 gesetzt, zuvor wird nachgefragt", async () => {
		bereich.model.wochenstundenLehrer.value = 2;
		bereich.model.setPending("idLehrer", null);
		expect(bereich.model.countMitLehrkraft).toBe(0);
		const ergebnis = state.patchMultiple();
		await vi.waitFor(() => expect(query.info?.attribute).toEqual(["Lehrkraft"]));
		expect(server.patchKurse).not.toHaveBeenCalled();
		query.reply(true);
		await expect(ergebnis).resolves.toBe(true);
		expect(getPatches()).toEqual([{ id: 1, idLehrer: null, wochenstundenLehrer: 0 }, { id: 2, idLehrer: null, wochenstundenLehrer: 0 }]);
	});

	test("lehnt der Benutzer die Folgeänderungen ab, so wird nichts gespeichert und alles bleibt vorgemerkt", async () => {
		bereich.model.setPending("idFach", 11);
		bereich.weitereLehrer.remove(20);
		const ergebnis = state.patchMultiple();
		await vi.waitFor(() => expect(query.info).toMatchObject({ attribute: ["Fach"], countKurse: 1, countSchueler: 1 }));
		query.reply(false);
		await expect(ergebnis).resolves.toBe(false);
		expect(server.patchKurse).not.toHaveBeenCalled();
		expect(server.deleteKurseLehrer).not.toHaveBeenCalled();
		expect(bereich.model.pending).toEqual({ idFach: 11 });
		expect(bereich.weitereLehrer.hasPending).toBe(true);
	});

	test("werden die Änderungen verworfen, so wird auch die offene Abfrage geschlossen", async () => {
		bereich.model.setPending("kursartAllg", "LK");
		const ergebnis = state.patchMultiple();
		await vi.waitFor(() => expect(query.info).not.toBeNull());
		state.clearPending();
		await expect(ergebnis).resolves.toBe(false);
		expect(query.info).toBeNull();
	});

	test("zusätzliche Lehrkräfte werden ergänzt, geändert und entfernt", async () => {
		server.addKurseLehrer.mockResolvedValue([kursLehrer(1, 21, 2), kursLehrer(2, 21, 2)]);
		bereich.weitereLehrer.add(21);
		bereich.weitereLehrer.setValue(21, "wochenstundenLehrer", 2);
		bereich.weitereLehrer.setValue(20, "wochenstundenLehrer", 1.5);
		await state.patchMultiple();
		expect([...server.addKurseLehrer.mock.calls[0][0]]).toEqual([{ idKurs: 1, idLehrer: 21, wochenstundenLehrer: 2 }, { idKurs: 2, idLehrer: 21, wochenstundenLehrer: 2 }]);
		expect([...server.patchKurseLehrer.mock.calls[0][0]]).toEqual([{ idKurs: 1, idLehrer: 20, wochenstundenLehrer: 1.5 }]);
		expect([...kurse.get(1)!.weitereLehrer].map(l => [l.idLehrer, l.wochenstundenLehrer])).toEqual([[20, 1.5], [21, 2]]);
		bereich.weitereLehrer.remove(21);
		await state.patchMultiple();
		expect([...server.deleteKurseLehrer.mock.calls[0][0]].map((l: KursLehrer) => [l.idKurs, l.idLehrer])).toEqual([[1, 21], [2, 21]]);
		expect(kurse.get(2)!.weitereLehrer.isEmpty()).toBe(true);
		expect(server.patchKurse).not.toHaveBeenCalled();
	});

	test("bei einem Fehler bleiben alle Änderungen vorgemerkt", async () => {
		server.patchKurse.mockRejectedValue(new Error("Fehler"));
		bereich.model.wochenstunden.value = 4;
		bereich.schienen.remove(2);
		await expect(state.patchMultiple()).rejects.toThrow("Fehler");
		expect(bereich.model.pending).toEqual({ wochenstunden: 4 });
		expect(bereich.schienen.getPendingType(2)).toBe("remove");
		expect(kurse.get(1)?.wochenstunden).toBe(3);
	});

	test("ungültige Werte sperren das Speichern", async () => {
		bereich.model.wochenstunden.value = 41;
		expect(state.isPatchAllowed).toBe(false);
		await expect(state.patchMultiple()).rejects.toThrow();
		expect(server.patchKurse).not.toHaveBeenCalled();
	});

	describe("ASD-Validatoren", () => {

		/** Liefert die Fehlermeldungen zu einem Attribut, auch die der nicht blockierenden Validatoren */
		function getMeldungen(attr: keyof KursDaten): (string | null)[] {
			return [...bereich.model.getFehler(attr)].map(fehler => fehler.getFehlermeldung());
		}

		test("zulässige Werte werden nicht beanstandet", () => {
			bereich.model.setPending("idFach", 11);
			bereich.model.setPending("kursartAllg", "LK");
			bereich.model.setPending("wochenstunden", 5);
			bereich.model.setPending("idLehrer", 7);
			bereich.model.setPending("wochenstundenLehrer", 5);
			expect(bereich.model.getAlleFehler().isEmpty()).toBe(true);
		});

		test.each<{ attr: keyof KursDaten, value: string | number | null, meldung: string }>([
			{ attr: "idFach", value: 12, meldung: "Fach des Kurses: Das Feld 'Fach' muss zulässig sein. " },
			{ attr: "idFach", value: 13, meldung: "Fach des Kurses: Der eingetragene Wert für das Feld 'Fach' ist für das ausgewählte Schuljahr nicht gültig. Bitte prüfen." },
			{ attr: "kursartAllg", value: "XY", meldung: "Kursart der Unterrichtsverteilungsdaten: Das Feld 'Kursart' muss zulässig sein." },
			{ attr: "idLehrer", value: null, meldung: "Lehrkraft: Kein Wert vorhanden." },
			{ attr: "idLehrer", value: 6, meldung: "Lehrkraft: Das Feld 'Lehrkraft' muss zulässig sein." },
		])("$attr = '$value' wird gemeldet, blockiert aber nicht", ({ attr, value, meldung }) => {
			bereich.model.setPending(attr, value);
			expect(getMeldungen(attr)).toEqual([meldung]);
			expect(state.isPatchAllowed).toBe(true);
		});

		test.each<{ attr: keyof KursDaten, value: string | number | null, bezeichnung: string, meldung: string }>([
			{ attr: "idFach", value: 0, bezeichnung: "Fach", meldung: "Fach des Kurses: Kein Wert vorhanden." },
			{ attr: "kursartAllg", value: "", bezeichnung: "Kursart", meldung: "Kursart der Unterrichtsverteilungsdaten: Kein Wert vorhanden." },
			{ attr: "wochenstunden", value: null, bezeichnung: "Wochenstunden des Kurses", meldung: "Wochenstunden des Kurses: Kein Wert vorhanden." },
			{ attr: "wochenstunden", value: -1, bezeichnung: "Wochenstunden des Kurses", meldung: "Wochenstunden des Kurses: Der eingetragene Wert muss mindestens '0' betragen." },
			{ attr: "wochenstunden", value: 41, bezeichnung: "Wochenstunden des Kurses", meldung: "Der Wert darf höchstens 40 sein." },
			{ attr: "wochenstundenLehrer", value: null, bezeichnung: "Wochenstunden der Lehrkraft", meldung: "Wochenstunden der Lehrkraft: Kein Wert vorhanden. (1 von 2)" },
			{ attr: "wochenstundenLehrer", value: -1, bezeichnung: "Wochenstunden der Lehrkraft", meldung: "Wochenstunden der Lehrkraft: Es sind nur Werte >= 0 erlaubt (1 von 2)" },
		])("bei $attr = '$value' erscheint nur eine Meldung, das Speichern ist blockiert", ({ attr, value, bezeichnung, meldung }) => {
			bereich.model.setPending(attr, value);
			expect(getMeldungen(attr)).toEqual([meldung]);
			expect(state.isPatchAllowed).toBe(false);
			expect(state.patchHinweise).toEqual([`${bezeichnung}: ${meldung}`]);
		});

		test("die Wochenstunden der Lehrkraft werden nach dem Ändern der Lehrkraft neu geprüft", () => {
			bereich.model.setPending("wochenstundenLehrer", -1);
			bereich.model.setPending("idLehrer", 7);
			expect(getMeldungen("wochenstundenLehrer")).toEqual(["Wochenstunden der Lehrkraft: Es sind nur Werte >= 0 erlaubt"]);
			bereich.model.setPending("idLehrer", null);
			expect(getMeldungen("wochenstundenLehrer")).toEqual([]);
			expect(state.isPatchAllowed).toBe(true);
		});

		test("außerhalb des aktuellen Schuljahresabschnitts wird nur geprüft, ob eine Lehrkraft eingetragen ist", () => {
			abschnitt.istAktuell = false;
			bereich.model.setPending("idLehrer", 6);
			expect(getMeldungen("idLehrer")).toEqual([]);
			bereich.model.setPending("idLehrer", null);
			expect(getMeldungen("idLehrer")).toEqual(["Lehrkraft: Kein Wert vorhanden."]);
		});

	});

	test("Schienen werden nach ihrer Nummer sortiert", () => {
		bereich.schienen.add(10);
		bereich.schienen.add(1);
		expect(bereich.schienen.rows.map(row => row.text)).toEqual(["Schiene 1", "Schiene 2", "Schiene 10"]);
	});

});
