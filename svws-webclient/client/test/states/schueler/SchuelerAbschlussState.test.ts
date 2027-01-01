import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";

import { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import { SchuelerLeistungsdaten } from "@core/asd/data/schueler/SchuelerLeistungsdaten";
import { SchuelerLernabschnittsdaten } from "@core/asd/data/schueler/SchuelerLernabschnittsdaten";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { Versetzungsvermerk } from "@core/asd/types/schueler/Versetzungsvermerk";
import { SchulabschlussAllgemeinbildend } from "@core/asd/types/schule/SchulabschlussAllgemeinbildend";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { Abschlussdaten } from "@core/core/data/abschluss/Abschlussdaten";
import { AbschlussFach } from "@core/core/data/abschluss/AbschlussFach";
import { AbschlussFaecher } from "@core/core/data/abschluss/AbschlussFaecher";
import { ArrayList } from "@core/java/util/ArrayList";

import { SchuelerAbschlussState } from "~/states/schueler/SchuelerAbschlussState";
import type { SchuelerLernabschnitteState } from "~/states/schueler/SchuelerLernabschnitteState";

const mocks = vi.hoisted(() => ({
	getSchuelerAbschlussinformationenByLernabschnittID: vi.fn(),
	getSchuelerAbschlussFaecher: vi.fn(),
	patchSchuelerAbschlussinformationen: vi.fn(),
	getListKlassenDatenBySchuljahresabschnitt: vi.fn(),
}));

const schule = vi.hoisted(() => ({ schulform: null as unknown, stammdaten: { schuleAbschnitte: { anzahlAbschnitte: 2 } } }));

vi.mock("~/router/Api", () => ({ api: { server: mocks, schema: "test" } }));
vi.mock("@ui/states/SchuleState", () => ({ useSchuleState: () => schule }));
vi.mock("@ui/states/kataloge/FaecherState", () => ({ useFaecherState: () => ({ faecher: { list: ["SP", "TC", "D", "BI", "E", "M"]
	.map((kuerzel, sortierung) => ({ id: sortierung, kuerzel, sortierung })) } }) }));
vi.mock("~/states/StundentafelnListeState", () => ({ StundentafelnListeState: { hatKompetenzKlasse: (id: number | null) => id === 7 } }));

const server = vi.hoisted(() => ({ hasDev: true }));
vi.mock("@ui/states/ServerState", () => ({ useServerState: () => server }));

const reloadLernabschnitt = vi.fn();

function createState(lernabschnitt: Partial<SchuelerLernabschnittsdaten> = {}) {
	const daten = Object.assign(new SchuelerLernabschnittsdaten(), { id: 12, schuelerID: 42, schuljahresabschnitt: 3, klassenID: 7 }, lernabschnitt);
	const lernabschnitte = { hatAuswahl: true, lernabschnitt: daten, schuljahr: 2025, schuljahresabschnitt: { id: 3, idFolgeAbschnitt: 4 as number | null }, reloadLernabschnitt,
		statistikJahrgang: Jahrgaenge.JAHRGANG_10 as Jahrgaenge | null, gliederung: null as Schulgliederung | null };
	return { lernabschnitte, state: new SchuelerAbschlussState(lernabschnitte as unknown as SchuelerLernabschnitteState) };
}

function createFaecher(jahrgang: string, noten: string, abschnitt: number = 2): AbschlussFaecher {
	const result = Object.assign(new AbschlussFaecher(), { idSchueler: 42, schuljahr: 2025, abschnitt, jahrgang });
	for (const eintrag of noten.split(" ")) {
		const [kuerzel, note] = eintrag.split(":");
		result.faecher.add(Object.assign(new AbschlussFach(), { kuerzel, kuerzelSchule: kuerzel, note: Number(note) }));
	}
	return result;
}

function givenDaten(faecher: AbschlussFaecher, daten: Partial<Abschlussdaten> = {}): void {
	mocks.getSchuelerAbschlussinformationenByLernabschnittID.mockResolvedValue(Object.assign(new Abschlussdaten(), { idLernabschnitt: 12 }, daten));
	mocks.getSchuelerAbschlussFaecher.mockResolvedValue(faecher);
}

function getIdAbschluss(abschluss: SchulabschlussAllgemeinbildend): number {
	return abschluss.daten(2025)!.id;
}

describe("SchuelerAbschlussState", () => {

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(() => {
		vi.clearAllMocks();
		schule.schulform = Schulform.R;
		server.hasDev = true;
		schule.stammdaten.schuleAbschnitte.anzahlAbschnitte = 2;
		mocks.patchSchuelerAbschlussinformationen.mockImplementation(async (patch: Partial<Abschlussdaten>) =>
			Object.assign(new Abschlussdaten(), { idLernabschnitt: 12 }, patch));
		mocks.getListKlassenDatenBySchuljahresabschnitt.mockResolvedValue(ArrayList.of(
			Object.assign(new KlassenDaten(), { id: 21, kuerzel: "10b", sortierung: 2 }), Object.assign(new KlassenDaten(), { id: 20, kuerzel: "10a", sortierung: 1 })));
		givenDaten(createFaecher("09", "D:3 M:3 E:3 WP1:3"));
	});

	test.each([["R"], ["BK"]] as const)("Folgeklassen | Schulform %s: sortierte Klassen des folgenden Schuljahresabschnittes, die nur einmal geladen werden", async (schulform) => {
		schule.schulform = Schulform[schulform];
		const { state, lernabschnitte } = createState({ folgeklassenID: 21 });
		expect(state.folgeklassen).toEqual([]);
		await state.load();
		await state.load();
		expect(mocks.getListKlassenDatenBySchuljahresabschnitt.mock.calls).toEqual([["test", 4]]);
		expect(state.folgeklassen.map(k => k.kuerzel)).toEqual(["10a", "10b"]);
		expect(state.folgeklasse?.kuerzel).toBe("10b");

		lernabschnitte.lernabschnitt.folgeklassenID = 99;
		expect(state.folgeklasse).toBeNull();

		// Ein Lernabschnitt aus einem anderen Schuljahresabschnitt ohne folgenden Abschnitt
		lernabschnitte.schuljahresabschnitt = { id: 4, idFolgeAbschnitt: null };
		expect(state.folgeklassen).toEqual([]);
		await state.load();
		expect(state.folgeklassen).toEqual([]);
		expect(mocks.getListKlassenDatenBySchuljahresabschnitt).toHaveBeenCalledTimes(1);
	});

	test("Laden | Abschlussdaten des Lernabschnitts und Fächer des Schuljahresabschnittes", async () => {
		const { state } = createState();
		await state.load();
		expect(mocks.getSchuelerAbschlussinformationenByLernabschnittID).toHaveBeenCalledWith("test", 12);
		expect(mocks.getSchuelerAbschlussFaecher).toHaveBeenCalledWith("test", 42, 3);
		expect(state.daten?.idLernabschnitt).toBe(12);
		expect(state.faecher?.faecher.size()).toBe(4);
	});

	test.each([["GE", "JAHRGANG_10"], ["GY", "EF"], ["GY", "Q2"]] as const)("Laden | Schulform %s, %s: keine Anfrage an den Server", async (schulform, jahrgang) => {
		schule.schulform = Schulform[schulform];
		const { state, lernabschnitte } = createState();
		lernabschnitte.statistikJahrgang = Jahrgaenge[jahrgang];
		await state.load();
		expect(state.bereich).toBeNull();
		expect(state.abschluesse).toEqual([]);
		expect(mocks.getSchuelerAbschlussinformationenByLernabschnittID).not.toHaveBeenCalled();
		expect(state.daten).toBeNull();
	});

	test("Hauptschule | Berechnung in der Klasse 9 mit dem ESA nach der Versetzung in die Klasse 10 Typ A", async () => {
		schule.schulform = Schulform.H;
		givenDaten(createFaecher("09", "D:4 M:4 E:4 SP:4"));
		const { state } = createState();
		await state.load();
		expect(state.bereich).toBe("Hauptschule");
		expect((await state.berechne(true))?.istBerechnet).toBe(true);
		expect(mocks.patchSchuelerAbschlussinformationen.mock.calls[0][0]).toMatchObject({ pruefungsordnung: "APO-SI05",
			idAbschluss: getIdAbschluss(SchulabschlussAllgemeinbildend.HA9A), idVersetzungsvermerk: Versetzungsvermerk.VERSETZT.daten(2025)!.id });
	});

	test.each([
		["JAHRGANG_08", null, false, []],
		["JAHRGANG_09", "H/APO-SI05/5-9", false, ["HA9A", "HA9"]],
		["JAHRGANG_10", "H/APO-SI05/10A", false, ["HA9A", "HA9", "HA10"]],
		["JAHRGANG_10", "H/APO-SI05/10B", false, ["HA9A", "HA9", "HA10", "MSA", "MSA_Q"]],
		["JAHRGANG_10", "H/APO-SI05/5-9", true, ["HA9A", "HA9", "HA10", "MSA", "MSA_Q"]],
		["JAHRGANG_10", null, true, ["HA9A", "HA9", "HA10", "MSA", "MSA_Q"]],
	] as const)("Hauptschule | %s, Prüfungsordnung %s: Typ der Klasse 10 fehlt %s", async (jahrgang, pruefungsOrdnung, fehltTyp, abschluesse) => {
		schule.schulform = Schulform.H;
		const { state, lernabschnitte } = createState({ pruefungsOrdnung });
		lernabschnitte.statistikJahrgang = Jahrgaenge[jahrgang];
		await state.load();
		expect(state.fehltTypKlasse10).toBe(fehltTyp);
		expect(state.abschluesse.map(a => a.id)).toEqual(abschluesse.map(a => getIdAbschluss(SchulabschlussAllgemeinbildend[a])));
	});

	test("Gymnasium | Berechnung in der Klasse 10 mit dem MSA ohne Versetzung und Fächergruppe 1 nach der Sprachenfolge", async () => {
		schule.schulform = Schulform.GY;
		const faecher = createFaecher("10", "BI:5 L5:3 E:5 M:2 D:3");
		Object.assign(faecher.faecher.get(1), { istFremdsprache: true, positionSprachenfolge: 1 });
		Object.assign(faecher.faecher.get(2), { istFremdsprache: true, positionSprachenfolge: 2 });
		givenDaten(faecher);
		const { state } = createState();
		await state.load();
		expect(state.bereich).toBe("Gymnasium");
		expect(state.faecherSortiert.map(f => f.kuerzel)).toEqual(["D", "M", "L5", "E", "BI"]);
		expect(state.istFaechergruppe1(faecher.faecher.get(0))).toBe(false);
		expect((await state.berechne(true))?.istBerechnet).toBe(true);
		expect(mocks.patchSchuelerAbschlussinformationen.mock.calls[0][0]).toMatchObject({ pruefungsordnung: "APO-SI05",
			idAbschluss: getIdAbschluss(SchulabschlussAllgemeinbildend.MSA), idVersetzungsvermerk: Versetzungsvermerk.NICHT_VERSETZT_NACHPRUEFUNG.daten(2025)!.id });
	});

	test.each([
		["JAHRGANG_08", []],
		["JAHRGANG_09", ["HA9A", "HA9"]],
		["JAHRGANG_10", ["HA9", "HA10", "MSA", "MSA_Q", "MSA_Q1"]],
	] as const)("Gymnasium | Abschlüsse in %s", async (jahrgang, erwartet) => {
		schule.schulform = Schulform.GY;
		const { state, lernabschnitte } = createState();
		lernabschnitte.statistikJahrgang = Jahrgaenge[jahrgang];
		await state.load();
		expect(state.abschluesse.map(a => a.id)).toEqual(erwartet.map(a => getIdAbschluss(SchulabschlussAllgemeinbildend[a])));
	});

	test("Hauptschulbildungsgang der Realschule | Fächergruppe 1 und Abschlüsse richten sich nach der Schulgliederung", async () => {
		givenDaten(Object.assign(createFaecher("10", "D:3 M:3 E:3 LBNW:3 LBAL:3"), { schulgliederung: "H" }));
		const { state, lernabschnitte } = createState();
		lernabschnitte.gliederung = Schulgliederung.H;
		await state.load();
		expect(state.faecherSortiert.map(f => f.kuerzel)).toEqual(["D", "M", "LBNW", "LBAL", "E"]);
		expect(state.abschluesse.map(a => a.id)).toEqual([SchulabschlussAllgemeinbildend.HA9, SchulabschlussAllgemeinbildend.HA10].map(getIdAbschluss));
		await state.berechne(true);
		expect(mocks.patchSchuelerAbschlussinformationen.mock.calls[0][0].idAbschluss).toBe(getIdAbschluss(SchulabschlussAllgemeinbildend.HA10));
	});

	test.each([
		["07", null, "D M E", "LBNW LBAL"],
		["09", null, "D M", "E LBNW LBAL"],
		["10", "A", "D M LBNW LBAL", "E"],
		["10", "B", "D M E", "LBNW LBAL"],
	])("Hauptschule | Fächergruppe 1 im Jahrgang %s, Typ %s", async (jahrgang, typKlasse10, faecherFG1, uebrige) => {
		schule.schulform = Schulform.H;
		givenDaten(Object.assign(createFaecher(jahrgang, "SP:3 LBNW:3 E:3 M:3 D:3"), { typKlasse10 }));
		const { state } = createState();
		await state.load();
		const istFG1 = (kuerzel: string) => state.istFaechergruppe1(Object.assign(new AbschlussFach(), { kuerzel }));
		expect(faecherFG1.split(" ").every(istFG1)).toBe(true);
		expect(uebrige.split(" ").some(istFG1)).toBe(false);
		expect(state.faecherSortiert.slice(0, 2).map(f => f.kuerzel)).toEqual(["D", "M"]);
	});

	test("Laden | Außerhalb des Entwicklungsmodus gibt es nur die Abschlussdaten, aber keine Berechnung", async () => {
		server.hasDev = false;
		const { state } = createState();
		await state.load();
		expect(state.hatBerechnung).toBe(false);
		expect(mocks.getSchuelerAbschlussFaecher).not.toHaveBeenCalled();
		expect(state.daten).not.toBeNull();
		expect(await state.berechne(true)).toBeNull();
		await state.patch({ idAbschlussart: 1 });
		expect(mocks.patchSchuelerAbschlussinformationen).toHaveBeenCalledTimes(1);
	});

	test.each([["R", true, true], ["R", false, false], ["H", true, true], ["H", false, false], ["GY", true, true], ["GY", false, false], ["GE", true, false]] as const)("Berechnung | Schulform %s, Entwicklungsmodus %s: verfügbar %s", (schulform, hasDev, erwartet) => {
		schule.schulform = Schulform[schulform];
		server.hasDev = hasDev;
		expect(createState().state.hatBerechnung).toBe(erwartet);
	});

	test("Laden | Vor einem Wechsel gibt es nur die Abschlussdaten, aber keine Berechnung", async () => {
		const { state } = createState({ wechselNr: 1 });
		await state.load();
		expect(mocks.getSchuelerAbschlussFaecher).not.toHaveBeenCalled();
		expect(state.daten).not.toBeNull();
		expect(await state.berechne(true)).toBeNull();
		expect(mocks.patchSchuelerAbschlussinformationen).not.toHaveBeenCalled();
	});

	test("Daten | Nach dem Wechsel des Lernabschnitts werden die bisherigen Daten nicht mehr angezeigt", async () => {
		const { state, lernabschnitte } = createState();
		await state.load();
		lernabschnitte.lernabschnitt.id = 13;
		expect(state.daten).toBeNull();
		expect(state.faecher).toBeNull();
	});

	test.each([
		["06", "D M E", "WP1 BI"],
		["09", "D M E WP1", "BI"],
	])("Fächergruppe 1 | Jahrgang %s", async (jahrgang, faecherFG1, uebrige) => {
		givenDaten(createFaecher(jahrgang, "D:3"));
		const { state } = createState();
		await state.load();
		const istFG1 = (kuerzel: string) => state.istFaechergruppe1(Object.assign(new AbschlussFach(), { kuerzel }));
		expect(faecherFG1.split(" ").every(istFG1)).toBe(true);
		expect(uebrige.split(" ").some(istFG1)).toBe(false);
	});

	test("Fächer | Zuerst die Fächergruppe 1, danach die übrigen nach der Sortierung der Fächer der Schule", async () => {
		const faecher = createFaecher("09", "LBNW:3 BI:3 WP1:3 E:3 SP:3 M:3 D:3");
		faecher.faecher.get(2).kuerzelSchule = "TC";
		givenDaten(faecher);
		const { state } = createState();
		await state.load();
		expect(state.faecherSortiert.map(f => f.kuerzelSchule)).toEqual(["D", "M", "E", "TC", "SP", "BI", "LBNW"]);
		// Die Reihenfolge für die Berechnung bleibt unverändert
		expect(state.faecher?.faecher.get(0).kuerzel).toBe("LBNW");
	});

	test.each([
		["JAHRGANG_08", null, []],
		["JAHRGANG_09", null, ["HA9"]],
		["JAHRGANG_10", null, ["HA9", "HA10", "MSA", "MSA_Q"]],
		["JAHRGANG_10", "MSA", ["HA9", "HA10", "MSA", "MSA_Q"]],
		// Ein bereits eingetragener Abschluss bleibt auswählbar
		["JAHRGANG_10", "MSA_Q1", ["HA9", "HA10", "MSA", "MSA_Q", "MSA_Q1"]],
		["JAHRGANG_08", "HA9", ["HA9"]],
	] as const)("Abschlüsse | %s, eingetragen: %s", async (jahrgang, eingetragen, erwartet) => {
		givenDaten(createFaecher("10", "D:3"), { idAbschluss: (eingetragen === null) ? null : getIdAbschluss(SchulabschlussAllgemeinbildend[eingetragen]) });
		const { state, lernabschnitte } = createState();
		lernabschnitte.statistikJahrgang = Jahrgaenge[jahrgang];
		await state.load();
		expect(state.abschluesse.map(a => a.id)).toEqual(erwartet.map(a => getIdAbschluss(SchulabschlussAllgemeinbildend[a])));
	});

	test.each([
		["GE", null, "JAHRGANG_08", false],
		["GE", null, "JAHRGANG_09", true],
		["GE", null, "JAHRGANG_10", true],
		["GE", null, "EF", false],
		["PS", null, "JAHRGANG_09", true],
		["SK", null, "JAHRGANG_10", true],
		["SK", "RH", "JAHRGANG_09", true],
		["SK", "GR", "JAHRGANG_09", true],
		["SK", "ER", "JAHRGANG_10", true],
		["SK", "H", "JAHRGANG_09", false],
		["SK", "R", "JAHRGANG_10", false],
		["SK", "GY", "JAHRGANG_10", false],
		["R", null, "JAHRGANG_10", false],
		["H", null, "JAHRGANG_10", false],
		["GY", null, "JAHRGANG_10", false],
	] as const)("Prognose | Schulform %s, Gliederung %s, %s: vorgesehen %s", (schulform, gliederung, jahrgang, erwartet) => {
		schule.schulform = Schulform[schulform];
		const { state, lernabschnitte } = createState();
		lernabschnitte.gliederung = (gliederung === null) ? null : Schulgliederung[gliederung];
		lernabschnitte.statistikJahrgang = Jahrgaenge[jahrgang];
		expect(state.hatPrognose).toBe(erwartet);
	});

	test("Nachprüfungsfächer | Fächer mit Leistungsdaten in der Sortierung der Schule und bereits eingetragene", async () => {
		givenDaten(createFaecher("09", "D:3"), { npFaecher: ArrayList.of("LBNW", "BI") });
		const leistungsdaten = ArrayList.of(...[3, 0, 3, 99].map(fachID => Object.assign(new SchuelerLeistungsdaten(), { fachID })));
		const { state } = createState({ leistungsdaten });
		await state.load();
		expect(state.nachpruefungsfaecher).toEqual(["SP", "BI", "LBNW"]);
	});

	test("Kompetenz | Maßgeblich ist die Klasse des Lernabschnitts", () => {
		expect(createState().state.hatKompetenzUpdate).toBe(true);
		expect(createState({ klassenID: 8 }).state.hatKompetenzUpdate).toBe(false);
	});

	test("Berechnung | Das Ergebnis wird gespeichert und der Lernabschnitt neu geladen", async () => {
		const { state } = createState();
		await state.load();
		const ergebnis = await state.berechne(true);
		expect(ergebnis?.istBerechnet).toBe(true);
		expect(mocks.patchSchuelerAbschlussinformationen).toHaveBeenCalledTimes(1);
		const [patch, schema, id] = mocks.patchSchuelerAbschlussinformationen.mock.calls[0];
		expect([schema, id]).toEqual(["test", 12]);
		expect(patch).toMatchObject({ pruefungsordnung: "APO-SI05", idAbschluss: getIdAbschluss(SchulabschlussAllgemeinbildend.HA9), idAbschlussart: 1,
			istAbschlussPrognose: false, idVersetzungsvermerk: Versetzungsvermerk.VERSETZT.daten(2025)!.id });
		expect(patch.textErgebnisPruefungsalgorithmus).not.toBe("");
		// Die IDs gehören zum Lernabschnitt und dürfen nicht Teil des Patches sein
		expect(patch).not.toHaveProperty("idLernabschnitt");
		expect(patch).not.toHaveProperty("idSchueler");
		expect(state.daten?.idAbschluss).toBe(getIdAbschluss(SchulabschlussAllgemeinbildend.HA9));
		expect(reloadLernabschnitt).toHaveBeenCalledTimes(1);
	});

	test("Berechnung | Im ersten Halbjahr bleibt der Versetzungsvermerk unverändert", async () => {
		givenDaten(createFaecher("09", "D:3 M:3 E:3 WP1:3", 1));
		const { state } = createState();
		await state.load();
		await state.berechne(true);
		const patch = mocks.patchSchuelerAbschlussinformationen.mock.calls[0][0];
		expect(patch).not.toHaveProperty("idVersetzungsvermerk");
		expect(patch.idAbschluss).toBeNull();
	});

	test("Berechnung | Ist keine Berechnung möglich, so wird nichts gespeichert und der Grund zurückgegeben", async () => {
		givenDaten(createFaecher("09", "D:3 E:3 WP1:3"));
		const { state } = createState();
		await state.load();
		const ergebnis = await state.berechne(true);
		expect(ergebnis?.istBerechnet).toBe(false);
		expect(ergebnis?.log.isEmpty()).toBe(false);
		expect(mocks.patchSchuelerAbschlussinformationen).not.toHaveBeenCalled();
	});

	test("Berechnung | Die Mahnungen werden nur auf Wunsch berücksichtigt", async () => {
		const faecher = createFaecher("08", "D:5 M:4 E:4 WP1:4");
		faecher.faecher.get(0).istGemahnt = false;
		givenDaten(faecher);
		const { state } = createState();
		await state.load();
		await state.berechne(true);
		await state.berechne(false);
		const vermerke = mocks.patchSchuelerAbschlussinformationen.mock.calls.map(([patch]) => patch.idVersetzungsvermerk);
		expect(vermerke).toEqual([Versetzungsvermerk.VERSETZT.daten(2025)!.id, Versetzungsvermerk.NICHT_VERSETZT_NACHPRUEFUNG.daten(2025)!.id]);
	});

	test.each([
		["ohne Prüfungsordnung", null, null, { pruefungsordnung: "APO-SI05", idAbschluss: 1 }],
		["mit Prüfungsordnung", "APO-SI05", "R/APO-SI05/5-10", { idAbschluss: 1 }],
		["mit einer anderen Prüfungsordnung", null, "AOSF-SI05", { idAbschluss: 1 }],
	])("Abschluss von Hand | %s", async (_, pruefungsordnung, pruefungsOrdnung, erwartet) => {
		givenDaten(createFaecher("09", "D:3"), { pruefungsordnung });
		const { state } = createState({ pruefungsOrdnung });
		await state.load();
		await state.patch({ idAbschluss: 1 });
		expect(mocks.patchSchuelerAbschlussinformationen).toHaveBeenCalledWith(erwartet, "test", 12);
	});

	test.each([
		["nichts eingetragen", {}, {}, false],
		["kein Versetzungsvermerk, vom Server als -1 angegeben", {}, { idVersetzungsvermerk: -1 }, false],
		["Abschluss", { idAbschluss: 1, pruefungsordnung: "APO-SI05" }, { pruefungsOrdnung: "R/APO-SI05/5-10" }, true],
		["nicht zugeordneter Abschluss", { kuerzelAbschlussNichtZugeordnet: "R/APO-SI05/AGZ_FSL" }, {}, true],
		["Versetzungsvermerk", {}, { idVersetzungsvermerk: 10 }, true],
		["andere Prüfungsordnung", {}, { pruefungsOrdnung: "AOSF-SI05" }, true],
		["Abschlussart", { idAbschlussart: 3 }, {}, true],
		["Abschlussart „Jahrgang ohne Abschluss“", { idAbschlussart: 0 }, {}, true],
		["Nachprüfungsfächer", { npFaecher: ArrayList.of("BI") }, {}, true],
		["keine Nachprüfungsfächer", { npFaecher: new ArrayList<string>() }, {}, false],
		["nur das Protokoll einer früheren Berechnung", { textErgebnisPruefungsalgorithmus: "Protokoll" }, {}, false],
		["nur die Prüfungsordnung der Realschule", { pruefungsordnung: "APO-SI05" }, { pruefungsOrdnung: "R/APO-SI05/5-10" }, false],
	])("Rückfrage vor der Berechnung | %s", async (_, daten, lernabschnitt, erwartet) => {
		givenDaten(createFaecher("09", "D:3"), daten);
		const { state } = createState(lernabschnitt);
		await state.load();
		expect(state.hatEintraege).toBe(erwartet);
	});

});
