import { beforeAll, beforeEach, describe, expect, onTestFinished, test, vi } from "vitest";

import { SchuelerSchulbesuchSchule } from "@core/asd/data/schueler/SchuelerSchulbesuchSchule";
import { SchuelerSchulbesuchsdaten } from "@core/asd/data/schueler/SchuelerSchulbesuchsdaten";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { HerkunftBildungsgang } from "@core/asd/types/schueler/HerkunftBildungsgang";
import { HerkunftSchulform } from "@core/asd/types/schueler/HerkunftSchulform";
import { HerkunftSonstige } from "@core/asd/types/schueler/HerkunftSonstige";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JsonCoreTypeReaderStatic } from "@core/asd/utils/JsonCoreTypeReaderStatic";
import { SchulEintrag } from "@core/core/data/kataloge/SchulEintrag";
import { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { ArrayList } from "@core/java/util/ArrayList";

import { GenericGruppenprozessState } from "~/states/GenericGruppenprozessState";
import { SchuelerSchulbesuchBereich } from "~/states/schueler/SchuelerSchulbesuchBereich";

const server = vi.hoisted(() => ({ getSchuelerSchulbesuchMultiple: vi.fn(), patchSchuelerSchulbesuchMultiple: vi.fn(), addBisherigeSchulen: vi.fn(), deleteBisherigeSchulen: vi.fn() }));
const benutzer = vi.hoisted(() => ({ benutzerHatKompetenz: vi.fn() }));
const schule = vi.hoisted(() => ({ schulform: null as unknown }));
const schulen = new Map<number, SchulEintrag>();

vi.mock("~/router/Api", () => ({ api: { server, schema: "test" } }));
vi.mock("@ui/states/ApiStatusState", () => ({ useApiStatusState: () => ({ call: async <T>(f: () => Promise<T>) => await f() }) }));
vi.mock("@ui/states/BenutzerState", () => ({ useBenutzerState: () => benutzer }));
vi.mock("@ui/states/SchuleState", () => ({ useSchuleState: () => schule }));
vi.mock("@ui/states/AbschnittState", () => ({ useAbschnittState: () => ({ auswahl: { schuljahr: 2025 } }) }));
vi.mock("@ui/states/kataloge/HerkunftschulenState", () => ({ useHerkunftschulenState: () => ({ herkunftschulen: { byId: schulen, list: schulen.values() } }) }));

/** Die Schulen: zwei Gymnasien, eine Grundschule und ein Berufskolleg in NRW, dazu eine sonstige Schule */
const GY_1 = 1;
const GY_2 = 2;
const G = 3;
const BK = 4;
const FW = 5;
const SONSTIGE = 9;

describe("SchuelerSchulbesuchBereich", () => {

	let daten: SchuelerSchulbesuchsdaten[];
	let state: GenericGruppenprozessState<SchuelerListeEintrag>;
	let bereich: SchuelerSchulbesuchBereich;
	let idGymnasium: number;
	let idTaetigkeit: number;
	let idGliederungBK: number;

	beforeAll(() => {
		new JsonCoreTypeReaderStatic().readAll();
		const getIdSchulform = (schulform: Schulform) => schulform.daten(2025)!.id;
		const add = (id: number, schulnummerStatistik: string, idSchulform: number) =>
			schulen.set(id, Object.assign(new SchulEintrag(), { id, schulnummerStatistik, name: "Schule " + id, idSchulform }));
		idGymnasium = HerkunftSchulform.data().getWertByKuerzel("GY")!.daten(2025)!.id;
		idTaetigkeit = HerkunftSonstige.data().getWerte().getFirst().historie().getLast().id;
		idGliederungBK = HerkunftBildungsgang.data().getWerteBySchulform(Schulform.BK).getFirst().historie().getLast().id;
		add(GY_1, "100001", getIdSchulform(Schulform.GY));
		add(GY_2, "100002", getIdSchulform(Schulform.GY));
		add(G, "100003", getIdSchulform(Schulform.G));
		add(BK, "100004", getIdSchulform(Schulform.BK));
		add(SONSTIGE, "900001", idGymnasium);
	});

	beforeEach(async () => {
		vi.resetAllMocks();
		benutzer.benutzerHatKompetenz.mockReturnValue(true);
		schule.schulform = Schulform.BK;
		await register({ idVorherigeSchule: GY_1 }, { idVorherigeSchule: GY_2 });
	});

	/** Meldet den Bereich für Schüler mit den angegebenen Daten an, die IDs beginnen bei 1 */
	async function register(...partials: Partial<SchuelerSchulbesuchsdaten>[]): Promise<void> {
		daten = partials.map((partial, i) => Object.assign(new SchuelerSchulbesuchsdaten(), { id: i + 1, ...partial }));
		server.getSchuelerSchulbesuchMultiple.mockResolvedValue(daten);
		server.patchSchuelerSchulbesuchMultiple.mockImplementation(async (patches: Iterable<Partial<SchuelerSchulbesuchsdaten>>) =>
			[...patches].map(patch => Object.assign(new SchuelerSchulbesuchsdaten(), daten.find(d => d.id === patch.id), patch)));
		const getEntry = (id: number) => Object.assign(new SchuelerListeEintrag(), { id, nachname: "N" + id, vorname: "V" + id });
		state = new GenericGruppenprozessState<SchuelerListeEintrag>({ getEntry, getMultiSelection: () => ArrayList.of(...daten.map(d => d.id)), commit: vi.fn() });
		bereich = await state.register(SchuelerSchulbesuchBereich.SCHLUESSEL, () => new SchuelerSchulbesuchBereich());
	}

	/** Die Änderungen, die mit dem einzigen Aufruf an den Server gesendet wurden */
	function getPatches(): unknown[] {
		expect(server.patchSchuelerSchulbesuchMultiple).toHaveBeenCalledOnce();
		return [...server.patchSchuelerSchulbesuchMultiple.mock.calls[0][0]];
	}

	test("ohne die Kompetenz zum Ansehen wird der Bereich nicht angemeldet", async () => {
		benutzer.benutzerHatKompetenz.mockReturnValue(false);
		await expect(register({})).rejects.toThrow();
	});

	test("nach dem Speichern gelten die Daten aus der Antwort des Servers", async () => {
		server.patchSchuelerSchulbesuchMultiple.mockImplementation(async () => daten.map(d => Object.assign(new SchuelerSchulbesuchsdaten(), { id: d.id, idVorherigeSchule: SONSTIGE, idHerkunftSchulformVorherigeSchule: idGymnasium })));
		bereich.model.vorherigeSchule.value = schulen.get(SONSTIGE)!;
		await expect(state.patchMultiple()).resolves.toBe(true);
		expect(getPatches()).toEqual([{ id: 1, idVorherigeSchule: SONSTIGE }, { id: 2, idVorherigeSchule: SONSTIGE }]);
		expect(bereich.mapDaten.get(1)!.idHerkunftSchulformVorherigeSchule).toBe(idGymnasium);
		expect(state.hasPending).toBe(false);
	});

	test("bei einem Fehler bleiben die Änderungen vorgemerkt", async () => {
		server.patchSchuelerSchulbesuchMultiple.mockRejectedValue(new Error("Fehler"));
		bereich.model.wechseljahrSekI.value = 2020;
		await expect(state.patchMultiple()).rejects.toThrow("Fehler");
		expect(bereich.model.pending).toEqual({ wechseljahrSekI: 2020 });
	});

	test("Schüler, welche die Schule schon haben, behalten ihre Schulgliederung", async () => {
		await register({ idVorherigeSchule: BK, idSchulgliederungVorherigeSchule: idGliederungBK }, { idVorherigeSchule: GY_1 });
		bereich.model.vorherigeSchule.value = schulen.get(BK)!;
		await state.patchMultiple();
		expect(getPatches()).toEqual([{ id: 1 }, { id: 2, idVorherigeSchule: BK }]);
	});

	test("das Leeren der Schule sperrt das Speichern, solange die vorherige Tätigkeit fehlt", async () => {
		await register({ idHerkunftSonstigeVorherigeSchule: idTaetigkeit }, { idVorherigeSchule: GY_1 });
		bereich.model.setPending("idVorherigeSchule", null);
		expect(state.isPatchAllowed).toBe(false);
		expect(state.patchHinweise).toEqual(["Vorherige Tätigkeit / Herkunft: Bitte geben Sie einen Wert an. (1 von 2)"]);
	});

	test("eine sonstige Schule ohne Schulform sperrt das Speichern, bis die Schulform angegeben ist", () => {
		const SONSTIGE_WITHOUT_SCHULFORM = 8;
		schulen.set(SONSTIGE_WITHOUT_SCHULFORM, Object.assign(new SchulEintrag(), { id: SONSTIGE_WITHOUT_SCHULFORM, schulnummerStatistik: "900008", name: "Ohne Schulform", idSchulform: null }));
		onTestFinished(() => void schulen.delete(SONSTIGE_WITHOUT_SCHULFORM));
		const { model } = bereich;
		model.vorherigeSchule.value = schulen.get(SONSTIGE_WITHOUT_SCHULFORM)!;
		expect(state.isPatchAllowed).toBe(false);
		expect(model.getBlockierendeFehler("idHerkunftSchulformVorherigeSchule").size()).toBe(1);
		model.herkunftSchulform.value = HerkunftSchulform.data().getEintragByID(idGymnasium);
		expect(state.isPatchAllowed).toBe(true);
	});

	test("bei der Wahl von Kein Schulbesuch sperrt erst eine geleerte Tätigkeit das Speichern", async () => {
		await register({ idHerkunftSonstigeVorherigeSchule: idTaetigkeit }, { idVorherigeSchule: GY_1 });
		const { model } = bereich;
		model.herkunftsart.value = "KEIN_SCHULBESUCH";
		expect(state.hasPending).toBe(false);
		expect(state.isPatchAllowed).toBe(true);
		model.herkunftSonstige.value = null;
		expect(state.isPatchAllowed).toBe(false);
		expect(state.patchHinweise).toEqual(["Vorherige Tätigkeit / Herkunft: Bitte geben Sie einen Wert an. (1 von 2)"]);
		model.herkunftSonstige.value = HerkunftSonstige.data().getEintragByID(idTaetigkeit);
		expect(state.isPatchAllowed).toBe(true);
	});

	test("eine unvollständige gespeicherte Herkunft sperrt keine anderen Änderungen", async () => {
		await register({ idVorherigeSchule: SONSTIGE, idHerkunftSchulformVorherigeSchule: null }, {});
		bereich.model.setPending("bemerkungVorherigeSchule", "Bemerkung");
		expect(state.isPatchAllowed).toBe(true);
		await state.patchMultiple();
		expect(getPatches()).toEqual([{ id: 1, bemerkungVorherigeSchule: "Bemerkung" }, { id: 2, bemerkungVorherigeSchule: "Bemerkung" }]);
	});

	test("die Art der Herkunft bestimmt nur die Auswahl und ist selbst keine Änderung", () => {
		const { model } = bereich;
		expect(model.herkunftsart.value).toBe("SCHULE_IN_NRW");
		expect(model.schulen.value.map(s => s.id)).toEqual([GY_1, GY_2, G, BK]);
		model.vorherigeSchule.value = schulen.get(G)!;
		model.herkunftsart.value = "SONSTIGE_SCHULE";
		expect(model.schulen.value.map(s => s.id)).toEqual([SONSTIGE]);
		expect(state.hasPending).toBe(false);
		state.clearPending();
		expect(model.herkunftsart.value).toBe("SCHULE_IN_NRW");
	});

	test("eine SVWS-Testschule gehört zu den Schulen in NRW, eine Schulnummer ohne Schule in NRW zu keiner Art der Herkunft", async () => {
		const TESTSCHULE = 5;
		const KEINE = 6;
		const KEINE_SONSTIGE = 7;
		schulen.set(TESTSCHULE, Object.assign(new SchulEintrag(), { id: TESTSCHULE, schulnummerStatistik: "593001", name: "Testschule", idSchulform: Schulform.G.daten(2025)!.id }));
		schulen.set(KEINE, Object.assign(new SchulEintrag(), { id: KEINE, schulnummerStatistik: "593019", name: "Keine", idSchulform: Schulform.G.daten(2025)!.id }));
		schulen.set(KEINE_SONSTIGE, Object.assign(new SchulEintrag(), { id: KEINE_SONSTIGE, schulnummerStatistik: "90001", name: "Keine sonstige", idSchulform: idGymnasium }));
		try {
			await register({ idVorherigeSchule: TESTSCHULE }, { idVorherigeSchule: GY_1 });
			const { model } = bereich;
			expect(model.herkunftsart.value).toBe("SCHULE_IN_NRW");
			expect(model.schulen.value.map(s => s.id)).toEqual([GY_1, GY_2, G, BK, TESTSCHULE]);
			model.herkunftsart.value = "SONSTIGE_SCHULE";
			expect(model.schulen.value.map(s => s.id)).toEqual([SONSTIGE]);
		} finally {
			schulen.delete(TESTSCHULE);
			schulen.delete(KEINE);
			schulen.delete(KEINE_SONSTIGE);
		}
	});

	test("bei verschiedener Herkunft ist keine Art gewählt, Schule und Tätigkeit ersetzen einander", async () => {
		await register({ idVorherigeSchule: GY_1 }, { idHerkunftSonstigeVorherigeSchule: idTaetigkeit });
		const { model } = bereich;
		expect(model.herkunftsart.value).toBeNull();
		model.herkunftSonstige.value = HerkunftSonstige.data().getEintragByID(idTaetigkeit);
		expect(model.pending).toEqual({ idHerkunftSonstigeVorherigeSchule: idTaetigkeit });
		expect(model.herkunftsart.value).toBe("KEIN_SCHULBESUCH");
		model.vorherigeSchule.value = schulen.get(GY_1)!;
		expect(model.pending).toEqual({ idVorherigeSchule: GY_1 });
		expect(model.herkunftsart.value).toBe("SCHULE_IN_NRW");
	});

	test("der Entlassjahrgang setzt dieselbe Herkunftsart und Schulform voraus, das Entlassdatum nur eine Schule", async () => {
		expect(bereich.model.isHerkunftAttributAllowed("kuerzelEntlassjahrgangVorherigeSchule")).toBe(true);
		for (const idVorherigeSchule of [G, SONSTIGE]) {
			await register({ idVorherigeSchule: GY_1 }, { idVorherigeSchule, idHerkunftSchulformVorherigeSchule: (idVorherigeSchule === SONSTIGE) ? idGymnasium : null });
			expect(bereich.model.isHerkunftAttributAllowed("kuerzelEntlassjahrgangVorherigeSchule")).toBe(false);
			expect(bereich.model.isHerkunftAttributAllowed("entlassdatumVorherigeSchule")).toBe(true);
		}
		await register({ idVorherigeSchule: GY_1 }, {});
		expect(bereich.model.isHerkunftAttributVisible("entlassdatumVorherigeSchule")).toBe(true);
		expect(bereich.model.isHerkunftAttributAllowed("entlassdatumVorherigeSchule")).toBe(false);
		expect(bereich.model.hasLockedHerkunftAttribut).toBe(true);
		bereich.model.vorherigeSchule.value = schulen.get(GY_1)!;
		expect(bereich.model.isHerkunftAttributAllowed("kuerzelEntlassjahrgangVorherigeSchule")).toBe(true);
	});

	test("bei sonstigen Schulen zählt die eingetragene bzw. ausstehende Schulform", async () => {
		const idBerufskolleg = HerkunftSchulform.data().getWertByKuerzel("BK")!.daten(2025)!.id;
		await register({ idVorherigeSchule: SONSTIGE, idHerkunftSchulformVorherigeSchule: idGymnasium }, { idVorherigeSchule: SONSTIGE, idHerkunftSchulformVorherigeSchule: idBerufskolleg });
		const { model } = bereich;
		expect(model.schulformVorherigeSchule.value).toBeNull();
		expect(model.isHerkunftAttributAllowed("idHerkunftSchulformVorherigeSchule")).toBe(true);
		expect(model.isHerkunftAttributAllowed("idSchulgliederungVorherigeSchule")).toBe(false);
		model.herkunftSchulform.value = HerkunftSchulform.data().getEintragByID(idBerufskolleg);
		expect(model.schulformVorherigeSchule.value).toBe(Schulform.BK);
		expect(model.isHerkunftAttributAllowed("idSchulgliederungVorherigeSchule")).toBe(true);
		await state.patchMultiple();
		expect(getPatches()).toEqual([{ id: 1, idHerkunftSchulformVorherigeSchule: idBerufskolleg }, { id: 2 }]);
	});

	test("die Kataloge der vorherigen Schule richten sich nach dem gemeinsamen Schuljahr der Entlassung, sonst nach dem Abschnitt", async () => {
		await register({ entlassdatumVorherigeSchule: "2023-07-31" }, { entlassdatumVorherigeSchule: "2022-09-01" });
		expect(bereich.model.schuljahrEntlassung.value).toBe(2022);
		bereich.model.entlassdatumVorherigeSchule.value = "2020-03-01";
		expect(bereich.model.schuljahrEntlassung.value).toBe(2019);
		await register({ entlassdatumVorherigeSchule: "2023-07-31" }, { entlassdatumVorherigeSchule: "2023-08-01" });
		expect(bereich.model.schuljahrEntlassung.value).toBe(2025);
		await register({ entlassdatumVorherigeSchule: "2023-07-31" }, {});
		expect(bereich.model.schuljahrEntlassung.value).toBe(2025);
	});

	test("gibt es eine Angabe zur vorherigen Schule im Schuljahr der Entlassung eines Schülers nicht, so ist das Speichern gesperrt", async () => {
		// Die Schulgliederung A17 gibt es erst ab dem Schuljahr 2025/26
		const idA17 = HerkunftBildungsgang.data().getWertByKuerzel("A17")!.daten(2025)!.id;
		await register({ idVorherigeSchule: BK, entlassdatumVorherigeSchule: "2025-08-01" }, { idVorherigeSchule: BK, entlassdatumVorherigeSchule: "2025-07-31" });
		bereich.model.setPending("idSchulgliederungVorherigeSchule", idA17);
		expect(state.isPatchAllowed).toBe(false);
		expect(state.patchHinweise).toEqual(["Schulgliederung der vorherigen Schule: Die Angabe gibt es im Schuljahr der Entlassung nicht. (1 von 2)"]);
		expect(bereich.model.getFehler("idSchulgliederungVorherigeSchule").size()).toBe(1);
		bereich.model.entlassdatumVorherigeSchule.value = "2025-08-15";
		expect(state.isPatchAllowed).toBe(true);
	});

	test("gibt es eine gespeicherte Angabe zur vorherigen Schule im Schuljahr eines neuen Entlassdatums nicht, so ist das Speichern gesperrt", async () => {
		const idA17 = HerkunftBildungsgang.data().getWertByKuerzel("A17")!.daten(2025)!.id;
		await register({ idVorherigeSchule: BK, idSchulgliederungVorherigeSchule: idA17, entlassdatumVorherigeSchule: "2025-08-01" },
			{ idVorherigeSchule: BK, entlassdatumVorherigeSchule: "2025-08-01" });
		// Ohne neues Entlassdatum werden die gespeicherten Angaben nicht geprüft
		bereich.model.wechseljahrSekI.value = 2020;
		expect(state.isPatchAllowed).toBe(true);
		bereich.model.entlassdatumVorherigeSchule.value = "2025-07-31";
		expect(state.isPatchAllowed).toBe(false);
		expect(state.patchHinweise).toEqual(["Schulgliederung der vorherigen Schule: Die Angabe gibt es im Schuljahr der Entlassung nicht. (1 von 2)"]);
		// Das bewusste Leeren oder eine andere Schulgliederung hebt die Sperre auf
		bereich.model.setPending("idSchulgliederungVorherigeSchule", null);
		expect(state.isPatchAllowed).toBe(true);
	});

	test("ein neues Entlassdatum verwirft ausstehende Angaben zur vorherigen Schule, die es in dessen Schuljahr nicht gibt", async () => {
		const idA17 = HerkunftBildungsgang.data().getWertByKuerzel("A17")!.daten(2025)!.id;
		await register({ idVorherigeSchule: BK, entlassdatumVorherigeSchule: "2025-08-01" }, { idVorherigeSchule: BK, entlassdatumVorherigeSchule: "2025-08-01" });
		bereich.model.setPending("idSchulgliederungVorherigeSchule", idA17);
		bereich.model.setPending("kuerzelEntlassjahrgangVorherigeSchule", "11");
		bereich.model.entlassdatumVorherigeSchule.value = "2025-07-31";
		expect(bereich.model.pending).toEqual({ entlassdatumVorherigeSchule: "2025-07-31", kuerzelEntlassjahrgangVorherigeSchule: "11" });
	});

	test("passt eine Angabe nicht mehr zur Herkunft, so ist das Speichern gesperrt und sie bleibt sichtbar", () => {
		const { model } = bereich;
		model.vorherigeSchule.value = schulen.get(BK)!;
		model.setPending("idSchulgliederungVorherigeSchule", idGliederungBK);
		expect(state.isPatchAllowed).toBe(true);
		model.vorherigeSchule.value = schulen.get(GY_1)!;
		expect(state.isPatchAllowed).toBe(false);
		expect(state.patchHinweise).toEqual(["Schulgliederung der vorherigen Schule: Die Angabe passt nicht zur Herkunft."]);
		expect(model.getFehler("idSchulgliederungVorherigeSchule").size()).toBe(1);
		expect(model.isHerkunftAttributVisible("idSchulgliederungVorherigeSchule")).toBe(true);
		model.removePending("idSchulgliederungVorherigeSchule");
		expect(state.isPatchAllowed).toBe(true);
	});

	test("ein Entlassjahrgang, den es an der neuen Schulform nicht gibt, sperrt das Speichern", () => {
		bereich.model.setPending("kuerzelEntlassjahrgangVorherigeSchule", "10");
		expect(state.isPatchAllowed).toBe(true);
		bereich.model.vorherigeSchule.value = schulen.get(G)!;
		expect(state.isPatchAllowed).toBe(false);
		expect(state.patchHinweise).toEqual(["Entlassjahrgang der vorherigen Schule: Die Angabe passt nicht zur Herkunft."]);
	});

	test("der Entlassjahrgang der vorherigen Schule wird über den ASD-Schlüssel gelesen und geschrieben, auch bei der Berufspraxisstufe", async () => {
		schulen.set(FW, Object.assign(new SchulEintrag(), { id: FW, schulnummerStatistik: "100005", name: "Schule 5", idSchulform: Schulform.FW.daten(2025)!.id }));
		onTestFinished(() => {
			schulen.delete(FW);
		});
		await register({ idVorherigeSchule: FW, entlassdatumVorherigeSchule: "2025-07-31" }, { idVorherigeSchule: FW, entlassdatumVorherigeSchule: "2025-07-31" });
		const { model } = bereich;
		model.setPending("kuerzelEntlassjahrgangVorherigeSchule", "85");
		expect(model.entlassjahrgangVorherigeSchule.value).toBe(Jahrgaenge.data().getWertBySchluessel("85")!.daten(2024));
		expect(state.isPatchAllowed).toBe(true);
		model.entlassjahrgangVorherigeSchule.value = Jahrgaenge.data().getWertBySchluessel("86")!.daten(2024);
		expect(model.pending.kuerzelEntlassjahrgangVorherigeSchule).toBe("86");
		expect(model.displayText("kuerzelEntlassjahrgangVorherigeSchule", "85")).toContain("BV - ");
	});

	test("ein Entlassjahrgang, der zur Herkunft jedes Schülers passt, setzt dennoch dieselbe Herkunft aller Schüler voraus", async () => {
		await register({ idVorherigeSchule: GY_1 }, { idVorherigeSchule: SONSTIGE, idHerkunftSchulformVorherigeSchule: idGymnasium });
		bereich.model.setPending("kuerzelEntlassjahrgangVorherigeSchule", "10");
		expect(state.isPatchAllowed).toBe(false);
		expect(state.patchHinweise).toEqual(["Entlassjahrgang der vorherigen Schule: Die Angabe setzt dieselbe Herkunft bei allen Schülern voraus."]);
	});

	test("ein berufsbildender Abschluss setzt bei allen einen allgemeinbildenden voraus", async () => {
		await register({ schluesselAbschlussartAllgemeinbildendDieseSchule: "A" }, {});
		const { model } = bereich;
		expect(model.hasAbschlussAllgemeinbildendDieseSchule).toBe(false);
		model.setPending("schluesselAbschlussartAllgemeinbildendDieseSchule", "B");
		model.setPending("schluesselAbschlussartBerufsbildendDieseSchule", "1");
		expect(state.isPatchAllowed).toBe(true);
		model.removePending("schluesselAbschlussartAllgemeinbildendDieseSchule");
		expect(state.isPatchAllowed).toBe(false);
		expect(state.patchHinweise).toEqual(["Berufsbildender Abschluss der eigenen Schule: Es fehlt ein allgemeinbildender Abschluss der eigenen Schule. (1 von 2)"]);
		expect(model.getFehler("schluesselAbschlussartBerufsbildendDieseSchule").size()).toBe(1);
	});

	test.each<[string, () => void]>([
		["Jahr", () => bereich.model.einschulungsjahr.value = 1800],
		["Bemerkung", () => bereich.model.bemerkungVorherigeSchule.value = "x".repeat(256)],
	])("ungültige Werte sperren das Speichern: %s", (_, change) => {
		change();
		expect(state.isPatchAllowed).toBe(false);
	});

	test("eine bisher besuchte Schule wird nur bei den Schülern ergänzt, bei denen sie fehlt", async () => {
		const vorhanden = Object.assign(new SchuelerSchulbesuchSchule(), { id: 50, idSchueler: 1, idSchule: G, datumVon: "2010-08-01" });
		await register({ bisherBesuchteSchulen: ArrayList.of(vorhanden) }, {});
		server.addBisherigeSchulen.mockImplementation(async (dtos: Iterable<object>) => [...dtos].map(dto => Object.assign(new SchuelerSchulbesuchSchule(), { id: 51 }, dto)));
		bereich.bisherigeSchulen.add(G);
		bereich.bisherigeSchulen.setValue(G, "datumVon", "2015-08-01");
		await expect(state.patchMultiple()).resolves.toBe(true);
		expect(server.patchSchuelerSchulbesuchMultiple).not.toHaveBeenCalled();
		expect([...server.addBisherigeSchulen.mock.calls[0][0]]).toEqual([
			{ idSchueler: 2, idSchule: G, datumVon: "2015-08-01", datumBis: null, jahrgangVon: null, jahrgangBis: null, schluesselSchulgliederung: null }]);
		expect(vorhanden.datumVon).toBe("2010-08-01");
		expect(bereich.bisherigeSchulen.rows[0].idsPresent).toEqual([1, 2]);
	});

	test("eine bisher besuchte Schule wird bei allen Schülern entfernt, auch mehrere Einträge eines Schülers", async () => {
		const eintrag = (id: number, idSchueler: number, idSchule: number) => Object.assign(new SchuelerSchulbesuchSchule(), { id, idSchueler, idSchule });
		const andereSchule = eintrag(53, 2, BK);
		await register({ bisherBesuchteSchulen: ArrayList.of(eintrag(50, 1, G), eintrag(51, 1, G)) }, { bisherBesuchteSchulen: ArrayList.of(eintrag(52, 2, G), andereSchule) });
		server.deleteBisherigeSchulen.mockResolvedValue(new ArrayList());
		bereich.bisherigeSchulen.remove(G);
		expect(bereich.pendingSummary).toEqual(["Bisher besuchte Schulen entfernen: 100003: Schule 3"]);
		await expect(state.patchMultiple()).resolves.toBe(true);
		expect([...server.deleteBisherigeSchulen.mock.calls[0][0]]).toEqual([50, 51, 52]);
		expect(server.patchSchuelerSchulbesuchMultiple).not.toHaveBeenCalled();
		expect([...bereich.mapDaten.get(1)!.bisherBesuchteSchulen]).toEqual([]);
		expect([...bereich.mapDaten.get(2)!.bisherBesuchteSchulen]).toEqual([andereSchule]);
		expect(bereich.bisherigeSchulen.rows.map(row => row.idKatalog)).toEqual([BK]);
	});

	test.each([
		["Ende vor dem Start", "2015-08-01", "2015-07-31", false],
		["Ende am Tag des Starts", "2015-08-01", "2015-08-01", true],
		["nur Ende", null, "2015-07-31", true],
	])("bei einer ergänzten Schule sperrt nur ein Ende vor dem Start das Speichern: %s", (_, datumVon, datumBis, erlaubt) => {
		bereich.bisherigeSchulen.add(G);
		bereich.bisherigeSchulen.setValue(G, "datumVon", datumVon);
		bereich.bisherigeSchulen.setValue(G, "datumBis", datumBis);
		expect(state.isPatchAllowed).toBe(erlaubt);
		expect(state.patchHinweise).toEqual(erlaubt ? [] : [expect.stringMatching(/: Das Enddatum 31\.07\.2015 darf nicht vor dem Anfangsdatum 01\.08\.2015 liegen\.$/)]);
	});

	test("bei einer ergänzten Schule verwirft ein geleertes Datum die davon abhängigen Angaben", () => {
		const liste = bereich.bisherigeSchulen;
		liste.add(BK);
		bereich.setDatumBisherigeSchule(BK, "datumVon", "2015-08-01");
		bereich.setDatumBisherigeSchule(BK, "datumBis", "2018-07-31");
		liste.setValue(BK, "jahrgangVon", "01");
		liste.setValue(BK, "jahrgangBis", "02");
		liste.setValue(BK, "schluesselSchulgliederung", "A12");
		bereich.setDatumBisherigeSchule(BK, "datumVon", null);
		expect([liste.getValue(BK, "jahrgangVon"), liste.getValue(BK, "jahrgangBis"), liste.getValue(BK, "schluesselSchulgliederung")]).toEqual([null, "02", "A12"]);
		bereich.setDatumBisherigeSchule(BK, "datumBis", null);
		expect([liste.getValue(BK, "jahrgangBis"), liste.getValue(BK, "schluesselSchulgliederung")]).toEqual([null, null]);
	});

	test("bei einer ergänzten Schule bleiben die vom Ende abhängigen Angaben nur, wenn es sie im Schuljahr des neuen Endes gibt", () => {
		const liste = bereich.bisherigeSchulen;
		liste.add(BK);
		bereich.setDatumBisherigeSchule(BK, "datumBis", "2018-07-31");
		liste.setValue(BK, "jahrgangBis", "02");
		// Die Schulgliederung A10 gilt in den Schuljahren 2016/17 bis 2019/20, das Schuljahr beginnt am 1.8.
		liste.setValue(BK, "schluesselSchulgliederung", "A10");
		bereich.setDatumBisherigeSchule(BK, "datumBis", "2020-07-31");
		expect([liste.getValue(BK, "jahrgangBis"), liste.getValue(BK, "schluesselSchulgliederung")]).toEqual(["02", "A10"]);
		bereich.setDatumBisherigeSchule(BK, "datumBis", "2020-08-01");
		expect([liste.getValue(BK, "jahrgangBis"), liste.getValue(BK, "schluesselSchulgliederung")]).toEqual(["02", null]);
	});

	test("die Anzeigetexte nennen Schule, Schulform und Datum", () => {
		expect(bereich.model.displayText("idVorherigeSchule", GY_1)).toBe("100001: Schule 1");
		expect(bereich.model.displayText("idVorherigeSchule", -1)).toBe("Keine Daten");
		expect(bereich.model.displayText("idHerkunftSchulformVorherigeSchule", idGymnasium)).toContain("GY - ");
		expect(bereich.model.displayText("kuerzelEntlassjahrgangVorherigeSchule", "10")).toContain("10 - ");
		expect(bereich.model.displayText("entlassdatumDieseSchule", "2025-07-31")).toBe("31.07.2025");
	});

});
