import type { Mock } from "vitest";
import { beforeAll, beforeEach, describe, expect, test, vi } from "vitest";
import { reactive } from "vue";

import { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { Schueler } from "@core/asd/data/schueler/Schueler";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { SchuelerStatus } from "@core/asd/types/schueler/SchuelerStatus";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { KursSchuelerZuordnung } from "@core/core/data/kurse/KursSchuelerZuordnung";
import { KursSchuelerZuordnungEintrag } from "@core/core/data/kurse/KursSchuelerZuordnungEintrag";
import type { KursSchuelerZuordnungRequest } from "@core/core/data/kurse/KursSchuelerZuordnungRequest";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";

import { GenericGruppenprozessState } from "~/states/GenericGruppenprozessState";
import type { KurseSchuelerZuordnungColumn, KurseSchuelerZuordnungMatrix } from "~/states/kurse/KurseSchuelerZuordnungBereich";
import { KurseSchuelerZuordnungBereich } from "~/states/kurse/KurseSchuelerZuordnungBereich";
import type { KursSchuelerZuordnungSetting } from "~/states/kurse/KursSchuelerZuordnungState";

const server = vi.hoisted(() => ({
	getKurseSchuelerZuordnung: vi.fn(),
	assignKurseSchueler: vi.fn(),
	removeKurseSchueler: vi.fn(),
	setKurseSchuelerKursart: vi.fn(),
	getKurs: vi.fn(),
}));
const settings = vi.hoisted(() => ({ value: new Map<string, boolean>() }));
const jahrgaenge = vi.hoisted(() => ({ value: [] as unknown[] }));
const doRoute = vi.hoisted(() => vi.fn());
/** Der Auswahl-State mit der Kursliste, der Mehrfachauswahl und dem Orchestrator, der in beforeEach gesetzt wird */
const auswahl = vi.hoisted(() => ({ state: {} as object }));

vi.mock("@ui/states/ApiStatusState", async () => {
	const { ApiStatusStateImpl } = await import("@ui/states/ApiStatusStateImpl");
	const status = new ApiStatusStateImpl();
	return { useApiStatusState: () => status };
});

vi.mock("~/router/Api", () => ({ api: { server, schema: "test" } }));
vi.mock("~/states/SchuleStateImpl", () => ({ schuleStateImpl: { schuljahr: 2025 } }));
vi.mock("~/router/RouteManager", () => ({ RouteManager: { doRoute } }));
vi.mock("~/router/apps/schueler/lernabschnitte/RouteSchuelerLernabschnittLeistungen", () => ({
	routeSchuelerLernabschnittLeistungen: { getRoute: (params: object) => ({ name: "leistungen", params }) },
}));
vi.mock("~/states/kurse/KurseAuswahlState", () => ({
	useKurseAuswahlState: () => Object.assign(auswahl.state, {
		jahrgaenge: {
			list: () => jahrgaenge.value,
			get: (id: number) => (jahrgaenge.value as { id: number }[]).find(j => j.id === id) ?? null,
		},
		schuljahresabschnitt: { id: 7, schuljahr: 2025 },
		schuelerzuordnung: {
			getSetting: (setting: string) => settings.value.get(setting) ?? (setting !== "gruppierungKlassen"),
			setSetting: (setting: string, value: boolean) => settings.value.set(setting, value),
			hatKompetenzUpdate: true,
		},
	}),
}));

/** Die IDs der Jahrgänge 9 und 10 und der EF; die EF steht im Katalog vor der 9, um die Sortierung nach dem Katalog zu prüfen */
const ID_JG_9 = 9;
const ID_JG_10 = 10;
const ID_JG_EF = 11;

/** Erzeugt einen Eintrag der Schülerzuordnung */
function entry(idSchueler: number, nachname: string, idJahrgang: number | null, values: Partial<KursSchuelerZuordnungEintrag> = {}): KursSchuelerZuordnungEintrag {
	return Object.assign(new KursSchuelerZuordnungEintrag(), { idSchueler, nachname, vorname: "Vorname", status: SchuelerStatus.AKTIV.daten(2025)!.id,
		klasse: (idJahrgang === ID_JG_10) ? "10a" : "9a", idJahrgang, ...values });
}

/** Erzeugt die Schülerzuordnung eines Kurses */
function zuordnung(idKurs: number, schueler: KursSchuelerZuordnungEintrag[], kandidaten: KursSchuelerZuordnungEintrag[], kursarten: string[] = [],
	istGost = false): KursSchuelerZuordnung {
	return Object.assign(new KursSchuelerZuordnung(), { idKurs, istGost, kursarten: ArrayList.of(...kursarten), schueler: ArrayList.of(...schueler),
		kandidaten: ArrayList.of(...kandidaten) });
}

/** Die Werte der Anfragen des ersten Aufrufs, mit Arrays statt Listen */
function getRequests(mock: ReturnType<typeof vi.fn>): unknown[] {
	expect(mock).toHaveBeenCalledOnce();
	return [...(mock.mock.calls[0][0] as List<KursSchuelerZuordnungRequest>)].map(r => ({ idKurs: r.idKurs, idsSchueler: [...r.idsSchueler], kursart: r.kursart,
		kurswechsel: r.kurswechsel, nurMitFachwahl: r.nurMitFachwahl, sperreBeiErfasstenDaten: r.sperreBeiErfasstenDaten }));
}

describe("KurseSchuelerZuordnungBereich", () => {

	/** Die Kurse der Auswahl: E-WP1 (DK, Jahrgang 9 und 10), F7 (Jahrgang 9, Sortierung vor E-WP1) und D-GK1 (EF, GOSt-GK) */
	let kurse: Map<number, KursDaten>;
	let daten: Map<number, KursSchuelerZuordnung>;
	let commit: ReturnType<typeof vi.fn<() => void>>;
	let idsSelected: number[];
	let gruppenprozesse: GenericGruppenprozessState<KursDaten>;
	let bereich: KurseSchuelerZuordnungBereich;

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
	});

	beforeEach(async () => {
		vi.resetAllMocks();
		// Wie die Konfiguration der Sitzung reaktiv, damit die Matrizen bei geänderten Einstellungen neu berechnet werden
		settings.value = reactive(new Map<string, boolean>());
		jahrgaenge.value = [
			Object.assign(new JahrgangsDaten(), { id: ID_JG_EF, kuerzel: "EF", bezeichnung: "Einführungsphase", idJahrgangStatistik: Jahrgaenge.EF.daten(2025)!.id }),
			Object.assign(new JahrgangsDaten(), { id: ID_JG_9, kuerzel: "09", bezeichnung: "Jahrgang 9", idJahrgangStatistik: Jahrgaenge.JAHRGANG_09.daten(2025)!.id }),
			Object.assign(new JahrgangsDaten(), { id: ID_JG_10, kuerzel: "10", bezeichnung: "", idJahrgangStatistik: Jahrgaenge.JAHRGANG_10.daten(2025)!.id }),
		];
		kurse = new Map([
			[1, Object.assign(new KursDaten(), { id: 1, kuerzel: "E-WP1", sortierung: 2, idFach: 1, schienen: ArrayList.of(1) })],
			[2, Object.assign(new KursDaten(), { id: 2, kuerzel: "F7", sortierung: 1, idFach: 2, schienen: ArrayList.of(1) })],
			[3, Object.assign(new KursDaten(), { id: 3, kuerzel: "D-GK1", sortierung: 3, idFach: 3, schienen: ArrayList.of(2) })],
		]);
		daten = new Map([
			[1, zuordnung(1, [entry(100, "Zander", ID_JG_9, { kursart: "E" })], [entry(101, "Albers", ID_JG_9), entry(200, "Mertens", ID_JG_10)], ["E", "G"])],
			[2, zuordnung(2, [], [entry(101, "Albers", ID_JG_9), entry(100, "Zander", ID_JG_9),
				entry(102, "Albers", ID_JG_9, { vorname: "Anna", status: SchuelerStatus.ABGANG.daten(2025)!.id })])],
			[3, zuordnung(3, [], [entry(300, "Ernst", ID_JG_EF, { klasse: "EF", hatFachwahl: true, kursartFachwahl: "GKS" })], ["GKM", "GKS"], true)],
		]);
		server.getKurseSchuelerZuordnung.mockImplementation((ids: List<number>) => Promise.resolve(ArrayList.of(...[...ids].map(id => daten.get(id)!))));
		commit = vi.fn<() => void>();
		idsSelected = [1, 2, 3];
		const host = { getEntry: (id: number) => kurse.get(id) ?? null, getMultiSelection: () => ArrayList.of(...idsSelected), commit };
		gruppenprozesse = new GenericGruppenprozessState<KursDaten>(host);
		auswahl.state = { ...host, gruppenprozesse, isAvailable: true };
		bereich = await gruppenprozesse.register(KurseSchuelerZuordnungBereich.SCHLUESSEL, () => new KurseSchuelerZuordnungBereich());
	});

	/** Ändert die Mehrfachauswahl wie der Auswahl-State: zuerst die Auswahl der Liste, dann das Laden und Übernehmen der Daten */
	async function select(...ids: number[]): Promise<void> {
		idsSelected = ids;
		(await gruppenprozesse.loadForMultiSelection(ArrayList.of(...ids)))();
	}

	/** Lässt den nächsten Aufruf des Mocks offen, bis die zurückgegebene Funktion aufgerufen wird. Die Antwort steht bereits beim Aufruf fest */
	function holdNext(mock: ReturnType<typeof vi.fn>): () => void {
		const held = mock as unknown as Mock<(...args: unknown[]) => Promise<unknown>>;
		const implementation = held.getMockImplementation();
		let release = (): void => undefined;
		const released = new Promise<void>(resolve => {
			release = resolve;
		});
		held.mockImplementationOnce(async (...args) => {
			const result = await implementation?.(...args);
			await released;
			return result;
		});
		return () => release();
	}

	function matrix(label: string): KurseSchuelerZuordnungMatrix {
		const result = bereich.matrices.find(m => m.label === label);
		expect(result).toBeDefined();
		return result!;
	}

	function column(m: KurseSchuelerZuordnungMatrix, key: string): KurseSchuelerZuordnungColumn {
		const result = m.columns.find(s => s.key === key);
		expect(result).toBeDefined();
		return result!;
	}

	describe("Matrizen und Spalten", () => {

		test("Je Jahrgang eine Matrix in der Reihenfolge des Jahrgangskatalogs, jahrgangsübergreifende Kurse in jeder passenden Matrix", () => {
			expect(server.getKurseSchuelerZuordnung).toHaveBeenCalledOnce();
			expect(bereich.matrices.map(m => [m.label, m.isGost, m.columns.map(s => s.key)])).toEqual([
				["Einführungsphase", true, ["3-GKM", "3-GKS"]],
				["Jahrgang 9", false, ["2-", "1-E", "1-G"]],
				["Jahrgang 10", false, ["1-E", "1-G"]],
			]);
		});

		test("Spalten eines Kurses: erste Spalte und Anzahl für die Kopfzeile des Kurses", () => {
			expect(matrix("Jahrgang 9").columns.map(s => [s.kurs.kuerzel, s.kursart, s.isFirst, s.count])).toEqual([
				["F7", null, true, 1], ["E-WP1", "E", true, 2], ["E-WP1", "G", false, 2],
			]);
		});

		test("Schüler sortiert wie die Schülerauswahl nach Nachname, Vorname und ID; Schüler im Kurs zählen unabhängig vom Status", () => {
			expect(matrix("Jahrgang 9").rows.map(z => z.idSchueler)).toEqual([101, 100]);
			bereich.statusFilter.setValues([SchuelerStatus.AKTIV, SchuelerStatus.ABGANG]);
			expect(matrix("Jahrgang 9").rows.map(z => z.idSchueler)).toEqual([102, 101, 100]);
			bereich.statusFilter.setValues([SchuelerStatus.EXTERN]);
			expect(matrix("Jahrgang 9").rows.map(z => z.idSchueler)).toEqual([100]);
		});

		test("Der Filter gilt für alle Matrizen, Matrizen ohne Treffer werden ausgeblendet", () => {
			bereich.setFilter({ search: "mert" });
			expect(bereich.matrices.map(m => m.label)).toEqual(["Jahrgang 10"]);
			bereich.setFilter({ search: "", klassen: ["9a"] });
			expect(bereich.matrices.map(m => m.label)).toEqual(["Jahrgang 9"]);
			bereich.setFilter({ klassen: [], onlyWithoutKurs: true });
			expect(bereich.matrices.map(m => [m.label, m.rows.map(z => z.idSchueler)])).toEqual([
				["Einführungsphase", [300]], ["Jahrgang 9", [101]], ["Jahrgang 10", [200]],
			]);
			expect(bereich.klassen).toEqual(["9a", "10a", "EF"]);
		});

		test("Beim Abmelden werden die Filter zurückgesetzt", () => {
			bereich.setFilter({ search: "x", onlyWithoutKurs: true });
			bereich.statusFilter.setValues([SchuelerStatus.EXTERN]);
			bereich.abmelden();
			expect(bereich.filter).toEqual({ search: "", klassen: [], onlyWithoutKurs: false, onlyFreeSchieneOrSchienenkonflikt: false });
			expect([...bereich.statusFilter.values]).toEqual([SchuelerStatus.AKTIV, SchuelerStatus.EXTERN]);
		});

	});

	describe("Zellen", () => {

		test("Im Kurs: Haken in der Spalte der Kursart mit Entfernen, in der anderen Spalte Kursart setzen; Kandidat: Zuordnen; sonst keine Aktion", () => {
			const m = matrix("Jahrgang 9");
			const [albers, zander] = m.rows;
			expect(bereich.getCell(zander, column(m, "1-E"))).toMatchObject({ isChecked: true, action: "remove", lockReason: null });
			expect(bereich.getCell(zander, column(m, "1-G"))).toMatchObject({ isChecked: false, action: "kursart", lockReason: null });
			expect(bereich.getCell(albers, column(m, "1-G"))).toMatchObject({ isChecked: false, action: "assign", title: "Dem Kurs E-WP1 zuordnen (Kursart G)" });
			expect(bereich.getCell({ ...albers, idSchueler: 999 }, column(m, "2-"))).toMatchObject({ action: null });
		});

		test("Differenzierungskurs: Passt die Kursart zu keiner Spalte, gibt es keinen Haken, sondern eine Warnung; der Schüler zählt weiter zum Kurs", async () => {
			for (const [kursart, text] of [["PUK", "E-WP1: Kursart PUK"], [null, "E-WP1: ohne Kursart"]] as const) {
				daten.set(1, zuordnung(1, [entry(100, "Zander", ID_JG_9, { kursart })], [], ["E", "G"]));
				await select(2, 3);
				await select(1, 2, 3);
				const m = matrix("Jahrgang 9");
				const zander = m.rows.find(r => r.idSchueler === 100)!;
				expect(bereich.getCell(zander, column(m, "1-E"))).toMatchObject({ isChecked: false, action: "kursart", lockReason: null });
				expect(bereich.getCell(zander, column(m, "1-G"))).toMatchObject({ isChecked: false, action: "kursart", lockReason: null });
				expect(bereich.getHinweise(zander, m)).toEqual([expect.objectContaining({ text, isWarning: true })]);
				bereich.setFilter({ onlyWithoutKurs: true });
				expect(matrix("Jahrgang 9").rows.map(r => r.idSchueler)).not.toContain(100);
				bereich.setFilter({ onlyWithoutKurs: false });
			}
		});

		test("Kurs mit Schülern der Q1 und Q2: AB3 und AB4 nur in der Matrix der Q2, ein Schüler der Q1 mit AB3 hat eine Warnung statt eines Hakens", async () => {
			const idQ1 = 12;
			const idQ2 = 13;
			jahrgaenge.value.push(
				Object.assign(new JahrgangsDaten(), { id: idQ1, kuerzel: "Q1", bezeichnung: "Q1", idJahrgangStatistik: Jahrgaenge.Q1.daten(2025)!.id }),
				Object.assign(new JahrgangsDaten(), { id: idQ2, kuerzel: "Q2", bezeichnung: "Q2", idJahrgangStatistik: Jahrgaenge.Q2.daten(2025)!.id }));
			daten.set(3, zuordnung(3, [entry(401, "Berg", idQ1, { kursart: "AB3", hatFachwahl: true, kursartFachwahl: "GKS" }),
				entry(402, "Thal", idQ2, { kursart: "AB3", hatFachwahl: true, kursartFachwahl: "AB3" })], [], ["GKM", "GKS", "AB3", "AB4"], true));
			await select(1, 2);
			await select(1, 2, 3);
			const q1 = matrix("Q1");
			const q2 = matrix("Q2");
			expect(q1.columns.map(c => [c.key, c.count])).toEqual([["3-GKM", 2], ["3-GKS", 2]]);
			expect(q2.columns.map(c => c.key)).toEqual(["3-GKM", "3-GKS", "3-AB3", "3-AB4"]);
			expect(q1.columns.map(c => bereich.getCell(q1.rows[0], c).isChecked)).toEqual([false, false]);
			expect(q2.columns.map(c => bereich.getCell(q2.rows[0], c).isChecked)).toEqual([false, false, true, false]);
			const getWarnings = (m: KurseSchuelerZuordnungMatrix) => bereich.getHinweise(m.rows[0], m).filter(h => h.isWarning).map(h => h.text);
			expect(getWarnings(q1)).toEqual(["D-GK1: Kursart AB3"]);
			expect(getWarnings(q2)).toEqual([]);
			await bereich.executeCellAction(q1.rows[0], column(q1, "3-GKS"));
			expect(getRequests(server.setKurseSchuelerKursart)).toMatchObject([{ idKurs: 3, idsSchueler: [401], kursart: "GKS" }]);
		});

		test("Sperren: Entfernen bei erfassten Daten, Kurswechsel bei erfassten Daten, abweichende Kursart der Fachwahl in der Oberstufe", async () => {
			daten.get(1)!.schueler.get(0).hatErfassteDaten = true;
			Object.assign(daten.get(2)!.kandidaten.get(1), { idAndererKurs: 1, andererKurs: "E-WP1", hatErfassteDaten: true });
			let m = matrix("Jahrgang 9");
			const zander = m.rows[1];
			expect(bereich.getCell(zander, column(m, "1-E")).lockReason).toContain("Entfernen gesperrt");
			expect(bereich.getCell(zander, column(m, "2-")).lockReason).toContain("Kurswechsel gesperrt");
			expect(bereich.getCell(zander, column(m, "2-")).title).toBe("Dem Kurs F7 zuordnen – Kurswechsel aus E-WP1");
			m = matrix("Einführungsphase");
			const ernst = m.rows[0];
			expect(bereich.getCell(ernst, column(m, "3-GKM")).lockReason).toContain("Kursart GKS");
			expect(bereich.getCell(ernst, column(m, "3-GKS")).lockReason).toBeNull();
			await bereich.setSetting("sperreBeiErfasstenDaten", false);
			await bereich.setSetting("nurMitFachwahl", false);
			m = matrix("Jahrgang 9");
			expect(bereich.getCell(zander, column(m, "1-E")).lockReason).toBeNull();
			expect(bereich.getCell(zander, column(m, "2-")).lockReason).toBeNull();
			m = matrix("Einführungsphase");
			expect(bereich.getCell(ernst, column(m, "3-GKM")).lockReason).toBeNull();
		});

		test("Sperre beim Umstellen der Kursart im Kurs: nur die Kursart der Fachwahl ist möglich, ohne Prüfung der Fachwahl jede", async () => {
			daten.set(3, zuordnung(3, [entry(300, "Ernst", ID_JG_EF, { klasse: "EF", kursart: "GKM", hatFachwahl: true, kursartFachwahl: "GKS" })], [], ["GKM", "GKS"], true));
			await select(1, 2);
			await select(1, 2, 3);
			const m = matrix("Einführungsphase");
			const getCell = (key: string) => bereich.getCell(m.rows[0], column(m, key));
			expect(getCell("3-GKS")).toMatchObject({ action: "kursart", lockReason: null });
			daten.get(3)!.schueler.get(0).kursartFachwahl = "GKM";
			expect(getCell("3-GKS")).toMatchObject({ action: "kursart", lockReason: "Gesperrt: Laut Fachwahl in der Laufbahnplanung ist die Kursart GKM." });
			await bereich.setSetting("nurMitFachwahl", false);
			expect(getCell("3-GKS")).toMatchObject({ action: "kursart", lockReason: null });
		});

		test("Sperre ohne passende Fachwahl, bei einem Grundkurs und bei einem Zusatzkurs ohne Kursarten", async () => {
			const ernst = entry(300, "Ernst", ID_JG_EF, { klasse: "EF", hatFachwahl: false });
			daten.set(2, zuordnung(2, [], [ernst], [], true));
			daten.set(3, zuordnung(3, [], [ernst], ["GKM", "GKS"], true));
			await select(1);
			await select(1, 2, 3);
			const m = matrix("Einführungsphase");
			for (const key of ["2-", "3-GKM", "3-GKS"]) {
				expect(bereich.getCell(m.rows[0], column(m, key)).lockReason).toBe("Gesperrt: Keine passende Fachwahl in der Laufbahnplanung.");
			}
		});

		test("Hinweis, wenn ein Schüler mehreren Kursen desselben Fachs zugeordnet ist", async () => {
			// Beide Kurse liegen in Schiene 1, der Schienenkonflikt wird in einem eigenen Test geprüft
			await bereich.setSetting("schienenkonflikte", false);
			kurse.get(2)!.idFach = 1;
			daten.set(2, zuordnung(2, [entry(100, "Zander", ID_JG_9)], [entry(101, "Albers", ID_JG_9)]));
			// Kurs 2 wird aus der Mehrfachauswahl entfernt und wieder ergänzt, damit er neu geladen wird
			await select(1, 3);
			await select(1, 2, 3);
			const m = matrix("Jahrgang 9");
			expect(bereich.getHinweise(m.rows[1], m)).toEqual([expect.objectContaining({ text: "Fach mehrfach: F7, E-WP1", isWarning: true })]);
			expect(bereich.getHinweise(m.rows[0], m)).toEqual([]);
		});

	});

	describe("Aktionen", () => {

		const kurseWithSchueler = (kursIds: number[]) => kursIds.map(id => Object.assign(new KursDaten(), { id, schueler: ArrayList.of(Object.assign(new Schueler(), { id: 999 })) }));

		test("Zuordnen mit der Kursart der Spalte und den Einstellungen, danach Neuladen und Übernahme der Schüler in die geänderten Kurse der Auswahl", async () => {
			await bereich.setSetting("kurswechsel", false);
			const m = matrix("Jahrgang 9");
			server.assignKurseSchueler.mockImplementation(() => {
				daten.set(1, zuordnung(1, [entry(100, "Zander", ID_JG_9, { kursart: "E" }), entry(101, "Albers", ID_JG_9, { kursart: "G" })],
					[entry(200, "Mertens", ID_JG_10)], ["E", "G"]));
				return Promise.resolve(new ArrayList());
			});
			server.getKurs.mockImplementation((_schema: string, id: number) => Promise.resolve(kurseWithSchueler([id])[0]));
			await bereich.executeCellAction(m.rows[0], column(m, "1-G"));
			expect(getRequests(server.assignKurseSchueler)).toEqual([
				{ idKurs: 1, idsSchueler: [101], kursart: "G", kurswechsel: false, nurMitFachwahl: true, sperreBeiErfasstenDaten: true },
			]);
			expect(server.getKurseSchuelerZuordnung).toHaveBeenCalledTimes(2);
			expect(server.getKurs).toHaveBeenCalledOnce();
			expect([...kurse.get(1)!.schueler].map(s => s.id)).toEqual([999]);
			expect(commit).toHaveBeenCalled();
			expect(bereich.getCell(matrix("Jahrgang 9").rows[0], column(matrix("Jahrgang 9"), "1-G")).isChecked).toBe(true);
		});

		test("Gruppenaktion Zuordnen: neue Schüler werden zugeordnet, Schüler im Kurs erhalten die Kursart der Spalte", async () => {
			const s = column(matrix("Jahrgang 9"), "1-G");
			expect(bereich.getGroupActionAssign(s, [100, 101, 999])).toEqual({ idsSchueler: [100, 101], isLocked: false });
			await bereich.assign(s, [100, 101]);
			expect(getRequests(server.assignKurseSchueler)).toMatchObject([{ idKurs: 1, idsSchueler: [101], kursart: "G" }]);
			expect(getRequests(server.setKurseSchuelerKursart)).toMatchObject([{ idKurs: 1, idsSchueler: [100], kursart: "G" }]);
		});

		test("Gruppenaktion Entfernen: nur Schüler mit der Kursart der Spalte, gesperrt bei erfassten Daten", async () => {
			daten.get(1)!.schueler.get(0).hatErfassteDaten = true;
			const m = matrix("Jahrgang 9");
			expect(bereich.getGroupActionRemove(column(m, "1-G"), [100, 101])).toEqual({ idsSchueler: [], isLocked: false });
			expect(bereich.getGroupActionRemove(column(m, "1-E"), [100, 101])).toEqual({ idsSchueler: [100], isLocked: true });
			await bereich.executeCellAction(m.rows[1], column(m, "1-E"));
			expect(server.removeKurseSchueler).not.toHaveBeenCalled();
			await bereich.setSetting("sperreBeiErfasstenDaten", false);
			await bereich.executeCellAction(m.rows[1], column(m, "1-E"));
			expect(getRequests(server.removeKurseSchueler)).toMatchObject([{ idKurs: 1, idsSchueler: [100], kursart: "E" }]);
		});

		test("Die Navigation zu den Leistungsdaten nutzt den Schüler, den Schuljahresabschnitt der Kurse und den Lernabschnitt mit der Wechselnummer 0", async () => {
			await bereich.gotoLeistungsdaten(matrix("Jahrgang 9").rows[1]);
			expect(doRoute).toHaveBeenCalledExactlyOnceWith({ name: "leistungen", params: { id: 100, abschnitt: 7, wechselNr: 0 } });
		});

		test("Auch bei einem Fehler des Servers werden die Daten neu geladen", async () => {
			server.assignKurseSchueler.mockRejectedValue(new Error("409"));
			const m = matrix("Jahrgang 9");
			await expect(bereich.executeCellAction(m.rows[0], column(m, "2-"))).rejects.toThrow("409");
			expect(server.getKurseSchuelerZuordnung).toHaveBeenCalledTimes(2);
			expect(server.getKurs).not.toHaveBeenCalled();
		});

		describe("Änderung der Kursauswahl während einer Aktion", () => {

			const idsKurse = () => [...bereich.mapDaten.keySet()].sort((a, b) => a - b);

			/** Ordnet Albers (101) dem Kurs 1 zu, sobald der Server die Anfrage beantwortet */
			beforeEach(() => {
				server.assignKurseSchueler.mockImplementation(() => {
					daten.set(1, zuordnung(1, [entry(100, "Zander", ID_JG_9, { kursart: "E" }), entry(101, "Albers", ID_JG_9, { kursart: "G" })],
						[entry(200, "Mertens", ID_JG_10)], ["E", "G"]));
					return Promise.resolve(new ArrayList());
				});
				server.getKurs.mockImplementation((_schema: string, id: number) => Promise.resolve(kurseWithSchueler([id])[0]));
			});

			async function assignAlbers(): Promise<void> {
				await bereich.assign(column(matrix("Jahrgang 9"), "1-G"), [101]);
			}

			const isAlbersInKurs = () => [...bereich.mapDaten.get(1)!.schueler].some(e => e.idSchueler === 101);

			test("Ein während der Aktion gewählter Kurs bleibt nach dem Neuladen enthalten", async () => {
				await select(1, 2);
				const release = holdNext(server.assignKurseSchueler);
				const action = assignAlbers();
				await select(1, 2, 3);
				release();
				await action;
				expect(idsKurse()).toEqual([1, 2, 3]);
				expect(isAlbersInKurs()).toBe(true);
			});

			test("Ein während des Neuladens gewählter Kurs bleibt enthalten", async () => {
				await select(1, 2);
				const release = holdNext(server.getKurseSchuelerZuordnung);
				const action = assignAlbers();
				await vi.waitFor(() => expect(server.getKurseSchuelerZuordnung).toHaveBeenCalledTimes(2));
				await select(1, 2, 3);
				release();
				await action;
				expect(idsKurse()).toEqual([1, 2, 3]);
				expect(isAlbersInKurs()).toBe(true);
				expect([...kurse.get(1)!.schueler].map(s => s.id)).toEqual([999]);
			});

			test("Lädt die neue Kursauswahl länger als das Neuladen, so werden die Schüler in der Kursliste trotzdem aktualisiert", async () => {
				await select(1, 2);
				const releaseReload = holdNext(server.getKurseSchuelerZuordnung);
				const action = assignAlbers();
				await vi.waitFor(() => expect(server.getKurseSchuelerZuordnung).toHaveBeenCalledTimes(2));
				const releaseSelection = holdNext(server.getKurseSchuelerZuordnung);
				const selection = select(1, 2, 3);
				releaseReload();
				await action;
				expect([...kurse.get(1)!.schueler].map(s => s.id)).toEqual([999]);
				releaseSelection();
				await selection;
				expect(idsKurse()).toEqual([1, 2, 3]);
				expect(isAlbersInKurs()).toBe(true);
			});

			test("Daten, die vor der Aktion angefordert wurden und danach eintreffen, überschreiben den neuen Stand nicht", async () => {
				await select(1, 2);
				const release = holdNext(server.getKurseSchuelerZuordnung);
				const selection = select(1, 2, 3);
				await assignAlbers();
				release();
				await selection;
				expect(idsKurse()).toEqual([1, 2, 3]);
				expect(isAlbersInKurs()).toBe(true);
			});

			test("Ein während der Aktion abgewählter Kurs wird nicht wieder angezeigt, seine Schüler in der Kursliste werden aktualisiert", async () => {
				const release = holdNext(server.assignKurseSchueler);
				const action = assignAlbers();
				await select(2, 3);
				release();
				await action;
				expect(idsKurse()).toEqual([2, 3]);
				expect(server.getKurs).toHaveBeenCalledOnce();
				expect([...kurse.get(1)!.schueler].map(s => s.id)).toEqual([999]);
			});

			test("Wechselt während der Aktion der Schuljahresabschnitt, so endet sie ohne Fehler und ohne Daten des bisherigen Abschnitts", async () => {
				const release = holdNext(server.assignKurseSchueler);
				const action = assignAlbers();
				kurse.clear();
				await select();
				release();
				await expect(action).resolves.toBeUndefined();
				expect(idsKurse()).toEqual([]);
				expect(server.getKurs).not.toHaveBeenCalled();
			});

			test("Solange eine Aktion läuft, ist sie im API-Status vermerkt und es beginnt keine weitere", async () => {
				const release = holdNext(server.assignKurseSchueler);
				const action = assignAlbers();
				expect(bereich.hasPendingChange).toBe(true);
				await assignAlbers();
				expect(server.assignKurseSchueler).toHaveBeenCalledOnce();
				release();
				await action;
				expect(bereich.hasPendingChange).toBe(false);
			});

			test("Schlägt die Aktion fehl, so ist danach wieder eine Aktion möglich", async () => {
				server.assignKurseSchueler.mockRejectedValueOnce(new Error("409"));
				await expect(assignAlbers()).rejects.toThrow("409");
				expect(bereich.hasPendingChange).toBe(false);
				await assignAlbers();
				expect(isAlbersInKurs()).toBe(true);
			});

		});

	});

	describe("Schienen", () => {

		/** Ergänzt PL ohne Schiene und KR in den Schienen 1 und 2; Albers ist in KR, Zander in E-WP1 */
		beforeEach(async () => {
			kurse.set(4, Object.assign(new KursDaten(), { id: 4, kuerzel: "PL", sortierung: 0, idFach: 4, schienen: new ArrayList() }));
			kurse.set(5, Object.assign(new KursDaten(), { id: 5, kuerzel: "KR", sortierung: 5, idFach: 5, schienen: ArrayList.of(1, 2) }));
			daten.set(4, zuordnung(4, [], [entry(101, "Albers", ID_JG_9), entry(100, "Zander", ID_JG_9)]));
			daten.set(5, zuordnung(5, [entry(101, "Albers", ID_JG_9)], [entry(100, "Zander", ID_JG_9)]));
			await select(1, 2, 3, 4, 5);
		});

		test("Kurse nach der kleinsten Schiene sortiert, Kurse ohne Schiene zuletzt, darüber die Schienen; ohne Schienenmodus wie die Kursauswahl", async () => {
			const m = matrix("Jahrgang 9");
			expect(m.columns.map(s => s.key)).toEqual(["2-", "1-E", "1-G", "5-", "4-"]);
			expect(bereich.getSchienenGroups(m)).toEqual([{ key: "1", label: "S1", count: 3 }, { key: "1,2", label: "S1+2", count: 1 }, { key: "", label: "—", count: 1 }]);
			await bereich.setSetting("schienenkonflikte", false);
			const without = matrix("Jahrgang 9");
			expect(without.columns.map(s => s.key)).toEqual(["4-", "2-", "1-E", "1-G", "5-"]);
			expect(bereich.getSchienenGroups(without)).toEqual([]);
		});

		test("Die letzte Spalte jeder Schienengruppe ist gekennzeichnet, bei mehreren Kursarten nur die letzte des Kurses; ohne Schienenmodus keine", async () => {
			const getLast = () => matrix("Jahrgang 9").columns.filter(s => s.isLastInSchienenGroup).map(s => s.key);
			expect(getLast()).toEqual(["1-G", "5-", "4-"]);
			await bereich.setSetting("schienenkonflikte", false);
			expect(getLast()).toEqual([]);
		});

		test("Die letzte Spalte jedes Kurses ist gekennzeichnet, bei mehreren Kursarten nur die letzte; mit und ohne Schienenmodus", async () => {
			const getLast = () => matrix("Jahrgang 9").columns.filter(s => s.isLastInKursGroup).map(s => s.key);
			expect(getLast()).toEqual(["2-", "1-G", "5-", "4-"]);
			await bereich.setSetting("schienenkonflikte", false);
			expect(getLast()).toEqual(["4-", "2-", "1-G", "5-"]);
		});

		test("Zuordnen löst Schienenkonflikte mit den gewählten Kursen auf, in denen der Schüler ist; ohne Schienenmodus nicht", async () => {
			const m = matrix("Jahrgang 9");
			const [albers, zander] = m.rows;
			expect(bereich.getCell(zander, column(m, "2-")).title).toBe("Dem Kurs F7 zuordnen – verlässt E-WP1");
			expect(bereich.getCell(zander, column(m, "4-")).title).toBe("Dem Kurs PL zuordnen");
			await bereich.executeCellAction(zander, column(m, "5-"));
			await bereich.executeCellAction(albers, column(m, "2-"));
			await bereich.executeCellAction(albers, column(m, "4-"));
			const schienenkonflikte = server.assignKurseSchueler.mock.calls.map(call => [...(call[0] as List<KursSchuelerZuordnungRequest>)]
				.map(r => [r.idKurs, [...r.idsSchueler], [...r.idsKurseSchienenkonflikt]]));
			expect(schienenkonflikte).toEqual([[[5, [100], [1]]], [[2, [101], [5]]], [[4, [101], []]]]);
			server.assignKurseSchueler.mockClear();
			await bereich.setSetting("schienenkonflikte", false);
			await bereich.assign(column(matrix("Jahrgang 9"), "2-"), [100]);
			expect([...(server.assignKurseSchueler.mock.calls[0][0] as List<KursSchuelerZuordnungRequest>).get(0).idsKurseSchienenkonflikt]).toEqual([]);
		});

		test("Sind im Konfliktkurs Daten erfasst, ist das Zuordnen gesperrt, solange das Entfernen bei erfassten Daten gesperrt ist", async () => {
			daten.get(1)!.schueler.get(0).hatErfassteDaten = true;
			let m = matrix("Jahrgang 9");
			expect(bereich.getCell(m.rows[1], column(m, "2-")).lockReason).toBe("Schienenkonflikt gesperrt: Im Kurs E-WP1 sind bereits Noten, Teilleistungen, Mahnungen, "
				+ "Bemerkungen oder Fehlstunden erfasst.");
			expect(bereich.getGroupActionAssign(column(m, "2-"), [100, 101])).toEqual({ idsSchueler: [100, 101], isLocked: true });
			await bereich.setSetting("sperreBeiErfasstenDaten", false);
			m = matrix("Jahrgang 9");
			expect(bereich.getCell(m.rows[1], column(m, "2-")).lockReason).toBeNull();
		});

		test("Hinweise auf Schienenkonflikte und freie Schienen, nur im Schienenmodus", async () => {
			daten.set(2, zuordnung(2, [entry(101, "Albers", ID_JG_9)], [entry(100, "Zander", ID_JG_9)]));
			await select(1, 3, 4, 5);
			await select(1, 2, 3, 4, 5);
			const m = matrix("Jahrgang 9");
			const [albers, zander] = m.rows;
			expect(bereich.getHinweise(albers, m)).toEqual([expect.objectContaining({ text: "Schienenkonflikt: F7 und KR", isWarning: true })]);
			expect(bereich.getHinweise(zander, m)).toEqual([expect.objectContaining({ text: "Schiene 2 frei", isWarning: false })]);
			await bereich.setSetting("schienenkonflikte", false);
			expect(bereich.getHinweise(albers, matrix("Jahrgang 9"))).toEqual([]);
			expect(bereich.getHinweise(zander, matrix("Jahrgang 9"))).toEqual([]);
		});

		test("Filter: nur Schüler mit freier Schiene oder Schienenkonflikt", () => {
			bereich.setFilter({ onlyFreeSchieneOrSchienenkonflikt: true });
			expect(matrix("Jahrgang 9").rows.map(z => z.idSchueler)).toEqual([100]);
			expect(matrix("Jahrgang 10").rows.map(z => z.idSchueler)).toEqual([200]);
		});

	});

	describe("Gruppierung nach Klassen", () => {

		test("Mit Gruppierung steht vor den Schülern jeder Klasse eine Zeile der Klasse, Schüler ohne Klasse folgen am Ende", async () => {
			daten.get(1)!.schueler.get(0).klasse = "9b";
			daten.get(2)!.kandidaten.get(1).klasse = "9b";
			daten.get(1)!.kandidaten.get(0).klasse = null;
			daten.get(2)!.kandidaten.get(0).klasse = null;
			daten.get(2)!.kandidaten.get(2).status = SchuelerStatus.AKTIV.daten(2025)!.id;
			let m = matrix("Jahrgang 9");
			expect(bereich.getGroupedRows(m).map(z => (z.type === "klasse") ? [z.klasse, z.idsSchueler] : z.row.idSchueler)).toEqual([102, 101, 100]);
			await bereich.setSetting("gruppierungKlassen", true);
			m = matrix("Jahrgang 9");
			expect(bereich.getGroupedRows(m).map(z => (z.type === "klasse") ? [z.klasse, z.idsSchueler] : z.row.idSchueler)).toEqual([
				["9a", [102]], 102, ["9b", [100]], 100, [null, [101]], 101,
			]);
		});

	});

});
