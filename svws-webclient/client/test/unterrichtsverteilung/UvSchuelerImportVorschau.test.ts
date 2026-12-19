import { afterEach, expect, test, vi } from "vitest";

import { OpenApiError } from "@core/api/OpenApiError";
import { SchuelerStatusKatalogEintrag } from "@core/asd/data/schueler/SchuelerStatusKatalogEintrag";
import { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { SchuelerStatus } from "@core/asd/types/schueler/SchuelerStatus";
import { Versetzungsvermerk } from "@core/asd/types/schueler/Versetzungsvermerk";
import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { UvSchuelerSyncAenderungen } from "@core/core/data/uv/schueler/UvSchuelerSyncAenderungen";
import { UvKlasse } from "@core/core/data/uv/UvKlasse";
import { UvPlanungsabschnitt } from "@core/core/data/uv/UvPlanungsabschnitt";
import { UvPlanungsabschnittsdatenBundle } from "@core/core/data/uv/UvPlanungsabschnittsdatenBundle";
import { UvPlanungsabschnittSchueler } from "@core/core/data/uv/UvPlanungsabschnittSchueler";
import { UvSchuelergruppe } from "@core/core/data/uv/UvSchuelergruppe";
import { UvSchuelerImportEingabe } from "@core/core/utils/uv/schueler/UvSchuelerImportEingabe";
import { UvManager } from "@core/core/utils/uv/UvManager";
import { ArrayList } from "@core/java/util/ArrayList";

import { erstelleVorschauManager } from "~/components/unterrichtsverteilung/schueler/UvSchuelerImportVorschauManager";
import { UvPlanungsStateAktionen } from "~/states/UvPlanungsStateAktionen";

const benutzerHatKompetenz = vi.hoisted(() => vi.fn(() => true));
vi.mock("@ui/states/BenutzerState", () => ({ useBenutzerState: () => ({ benutzerHatKompetenz }) }));

const server = vi.hoisted(() => ({
	syncUvPlanungsabschnittSchueler: vi.fn(),
	getSchuelerFuerAbschnitt: vi.fn(),
	getSchuelerLernabschnittsdatenMinimalFuerAbschnitt: vi.fn(),
	getListKlassenDatenBySchuljahresabschnitt: vi.fn(),
	getKlassenDatenMinimalBySchuljahresabschnitt: vi.fn(),
}));
vi.mock("~/router/Api", () => ({ api: { server } }));

afterEach(() => {
	vi.restoreAllMocks();
	vi.clearAllMocks();
});

interface Testdaten {
	gleicheQuelle?: boolean;
	uvManager?: UvManager;
	wechselNrQuelle?: number;
	wechselNrZiel?: number;
	folgeklassenID?: number | null;
	vermerk?: Versetzungsvermerk | null;
	plan?: {
		idJahrgang: number;
		idKlasse?: number;
		klassen?: string[];
	};
}

async function berechneVorschau(ziel: number | null, testdaten: Testdaten = {}) {
	const { gleicheQuelle = false, folgeklassenID = null, vermerk = null, plan } = testdaten;
	vi.spyOn(SchuelerStatus.AKTIV, "daten").mockReturnValue(Object.assign(new SchuelerStatusKatalogEintrag(), { id: 2 }));
	vi.spyOn(Versetzungsvermerk, "data").mockReturnValue({
		getWertByIDOrNull: () => vermerk,
	} as unknown as ReturnType<typeof Versetzungsvermerk.data>);
	server.getSchuelerFuerAbschnitt.mockResolvedValue([{ id: 1, status: 2, nachname: "Test", vorname: "Test" }]);
	server.getListKlassenDatenBySchuljahresabschnitt.mockResolvedValue([{ id: 7, kuerzel: "07a", kuerzelFolgeklasse: "08a" }]);
	server.getKlassenDatenMinimalBySchuljahresabschnitt.mockResolvedValue([
		{ id: 8, kuerzel: "08a", idJahrgang: 8 }, { id: 9, kuerzel: "09b", idJahrgang: 9 },
	]);
	server.getSchuelerLernabschnittsdatenMinimalFuerAbschnitt.mockImplementation((_schema, id) => {
		if (id === 1) {
			return [
				{ schuelerID: 1, wechselNr: testdaten.wechselNrQuelle ?? 0, jahrgangID: 7, klassenID: 7, folgeklassenID },
				{ schuelerID: 2, wechselNr: 0, jahrgangID: 7 },
			];
		}
		return ziel === null ? [] : [
			{ schuelerID: 1, wechselNr: testdaten.wechselNrZiel ?? 0, jahrgangID: ziel, klassenID: ziel },
			{ schuelerID: 1, wechselNr: 1, jahrgangID: 7, klassenID: 7 },
		];
	});
	const manager = testdaten.uvManager ?? {
		jahrgangsdatenGetMenge: () => [{ id: 7, idFolgejahrgang: 8 }, { id: 8 }, { id: 9 }],
		klasseGetMengeByPlanungsabschnitt: () => (plan?.klassen ?? []).map((kuerzel, index) => ({
			id: index + 1, kuerzel, idSchuljahresabschnitt: 2, idSchuelergruppe: index + 1,
		})),
		schuelergruppeGetByKlasse: () => ({ idsJahrgaengeErlaubt: ArrayList.of(9) }),
		planungsabschnittSchuelerGetByIdOrNull: () => null,
		planungsabschnittSchuelerGetMengeByPlanungsabschnitt: () => plan !== undefined
			? [1, 2, 3].map(idSchueler => ({ idSchueler, idJahrgang: plan.idJahrgang, idKlasse: plan.idKlasse ?? null,
				daten: { status: 2, nachname: "Test", vorname: "Test" } }))
			: [],
	};
	const aktionen = new UvPlanungsStateAktionen({
		requestKontext: () => ({ manager }), planungsabschnitt: () => ({ id: 1 }), istRequestKontextAktuell: () => true,
	} as unknown as ConstructorParameters<typeof UvPlanungsStateAktionen>[0]);
	const quelle = Object.assign(new Schuljahresabschnitt(), { id: 1, schuljahr: 2026 });
	const eingabe = Object.assign(new UvSchuelerImportEingabe(), {
		idZielabschnitt: gleicheQuelle ? 1 : 2, folgejahrgang: !gleicheQuelle, klassenzuweisungenUebernehmen: true,
		versetzungsvermerkeBeruecksichtigen: true, createMissingKlassen: true,
	});
	return aktionen.getSchuelerImportVorschau(quelle, eingabe);
}

async function vorschau(ziel: number | null, testdaten: Testdaten = {}) {
	const ergebnis = await berechneVorschau(ziel, testdaten);
	return ergebnis.planvergleiche[0];
}

test.each([null, 8])("Ziel-Lernabschnitt hat Vorrang und bleibt bei abweichender Folgeklasse (%s) Klärungsfall", async klasse => {
	const zeile = await vorschau(9, { folgeklassenID: klasse });
	expect(zeile).toMatchObject({ klaerungsfall: true, zielkonflikt: true, idZieljahrgang: 9, zielklasse: "09b", idVorlagenklasse: 9 });
	expect([...zeile.hinweise].join(" ")).toContain("09b");
	expect([...zeile.hinweise].join(" ")).toContain("08a");
});

test.each([8, null])("Passender oder fehlender Ziel-Lernabschnitt (%s) lässt den Vorschlag bestehen", async ziel => {
	expect(await vorschau(ziel)).toMatchObject({ klaerungsfall: false, idZieljahrgang: 8, zielklasse: "08a" });
});

test("Vorversetzung ohne Ziel schlägt keine reguläre Folgeklasse vor", async () => {
	expect(await vorschau(null, { vermerk: Versetzungsvermerk.VORVERSETZT })).toMatchObject({ klaerungsfall: true, idZieljahrgang: null, zielklasse: null });
});

test.each([[9, null], [null, 9]])("Vorversetzung mit Ziel-Lernabschnitt oder individueller Folgeklasse", async (ziel, klasse) => {
	const vergleich = await vorschau(ziel, { vermerk: Versetzungsvermerk.VORVERSETZT, folgeklassenID: klasse });
	expect(vergleich).toMatchObject({ klaerungsfall: false, idZieljahrgang: 9, zielklasse: "09b" });
});

test("Identische Abschnitte benötigen nur einen Sammelabruf", async () => {
	expect(await vorschau(null, { gleicheQuelle: true })).toMatchObject({ idZieljahrgang: 7, zielklasse: "07a" });
	expect(server.getSchuelerLernabschnittsdatenMinimalFuerAbschnitt).toHaveBeenCalledTimes(1);
});

test("Der Planvergleich unterscheidet Abweichungen, fehlende Listeneinträge und Schüler ohne Quelle", async () => {
	const { planvergleiche } = await berechneVorschau(null, { plan: { idJahrgang: 7 } });
	expect(planvergleiche).toMatchObject([
		{ idSchueler: 1, imPlan: true, inQuelle: true, abweichung: true, idUvJahrgang: 7, idZieljahrgang: 8 },
		{ idSchueler: 2, imPlan: true, inQuelle: true, abweichung: false },
		{ idSchueler: 3, imPlan: true, inQuelle: false, abweichung: false },
	]);
});

test("Schüler aus der Quelle ohne Planungsdaten fehlen im Plan", async () => {
	expect(await vorschau(null)).toMatchObject({ imPlan: false, inQuelle: true, abweichung: false });
});

test("Ohne Leserecht für Leistungsdaten wird vor dem Datenabruf eine Fehlermeldung angezeigt", async () => {
	benutzerHatKompetenz.mockReturnValueOnce(false);
	await expect(vorschau(null)).rejects.toThrow("Leistungsdaten");
	expect(server.getSchuelerFuerAbschnitt).not.toHaveBeenCalled();
	expect(server.getSchuelerLernabschnittsdatenMinimalFuerAbschnitt).not.toHaveBeenCalled();
});

test("Ein vom Server verweigerter Abruf erklärt die fehlenden Leserechte", async () => {
	server.getSchuelerFuerAbschnitt.mockRejectedValueOnce(new OpenApiError(new Response(null, { status: 403 })));
	await expect(vorschau(null)).rejects.toThrow("Leserechte");
});

test("Verbleib ohne Folgeklasse ist bei identischem Jahrgang und fehlender Klasse keine Abweichung", async () => {
	const { planvergleiche } = await berechneVorschau(null, { vermerk: Versetzungsvermerk.VERBLEIB_STUFE, plan: { idJahrgang: 7 } });
	expect(planvergleiche[0]).toMatchObject({
		idZieljahrgang: 7, idUvJahrgang: 7, idZielklasse: null, idUvKlasse: null, klaerungsfall: true, zielkonflikt: false, abweichung: false,
	});
});

test("Eine nicht auffindbare individuelle Folgeklasse ist ein Zielkonflikt", async () => {
	const vergleich = await vorschau(null, { folgeklassenID: 999 });
	expect(vergleich).toMatchObject({ klaerungsfall: true, zielkonflikt: true });
});

test("Die geplante Neuanlage allein ist nur eine Information", async () => {
	const vergleich = await vorschau(null);
	expect(vergleich).toMatchObject({ neueKlasse: true, klaerungsfall: false, zielkonflikt: false });
	expect([...vergleich.hinweise]).toHaveLength(1);
});

test("Ein mehrdeutiges Kürzel ist ein Zielkonflikt", async () => {
	const { planvergleiche } = await berechneVorschau(null, { plan: { idJahrgang: 8, klassen: ["08a", "08A"] } });
	expect(planvergleiche[0]).toMatchObject({ klaerungsfall: true, zielkonflikt: true, abweichung: true });
});

test("Eine unzulässige Kombination von Klasse und Jahrgang erscheint trotz gleicher Planwerte als Abweichung", async () => {
	const { planvergleiche } = await berechneVorschau(null, { plan: { idJahrgang: 8, idKlasse: 1, klassen: ["08a"] } });
	expect(planvergleiche[0]).toMatchObject({
		idZieljahrgang: 8, idUvJahrgang: 8, idZielklasse: 1, idUvKlasse: 1, klaerungsfall: true, zielkonflikt: true, abweichung: true,
	});
});

test("Eine positive Wechselnummer in der Quelle begründet keine aktuelle Zuordnung", async () => {
	const { planvergleiche } = await berechneVorschau(null, { wechselNrQuelle: 2, plan: { idJahrgang: 7 } });
	expect(planvergleiche[0]).toMatchObject({ idSchueler: 1, imPlan: true, inQuelle: false, abweichung: false });
});

test("Im Ziel zählen nur aktuelle Lernabschnitte mit Wechselnummer 0", async () => {
	const vergleich = await vorschau(9, { wechselNrZiel: 2 });
	expect(vergleich).toMatchObject({ idZieljahrgang: 8, zielklasse: "08a", klaerungsfall: false });
});

test("Eine eindeutige Folgeklasse kann ohne Klärungsfall vom Plan abweichen", async () => {
	const vergleich = await vorschau(null, { plan: { idJahrgang: 7 } });
	expect(vergleich).toMatchObject({ idZieljahrgang: 8, abweichung: true, klaerungsfall: false, zielkonflikt: false });
});

test("Erneute Synchronisierung erhält die manuelle Zuordnung trotz abweichendem Vorschlag", async () => {
	for (const [index, status] of SchuelerStatus.values().entries()) {
		vi.spyOn(status, "daten").mockReturnValue(Object.assign(new SchuelerStatusKatalogEintrag(), { id: index + 10, text: status.name() }));
	}
	const jahrgaenge = [7, 8, 9].map(id => Object.assign(new JahrgangsDaten(), { id, idFolgejahrgang: id + 1 }));
	const uvManager = new UvManager(ArrayList.of(...jahrgaenge), new ArrayList());
	uvManager.planungsabschnittAdd(Object.assign(new UvPlanungsabschnitt(), { id: 1, schuljahr: 2027 }));
	for (const [id, kuerzel] of [[8, "08a"], [9, "09b"]] as const) {
		uvManager.schuelergruppeAdd(Object.assign(new UvSchuelergruppe(), {
			id, idPlanungsabschnitt: 1, idsJahrgaengeErlaubt: ArrayList.of(id),
		}));
		uvManager.klasseAdd(Object.assign(new UvKlasse(), {
			id, kuerzel, idPlanungsabschnitt: 1, idSchuelergruppe: id, idSchuljahresabschnitt: 2,
		}));
	}

	const ersteVorschau = erstelleVorschauManager(uvManager, await berechneVorschau(null, { uvManager }), 2026);
	const eintrag = ersteVorschau.ausgewaehlteEintraege.value[0];
	expect(eintrag.klasse?.text).toBe("08a");
	ersteVorschau.setzeZieljahrgang(eintrag, jahrgaenge[2]);
	eintrag.klasse = ersteVorschau.klassenNachJahrgang.get(9)?.[0];
	const anlage = ersteVorschau.erstelleAuftrag().anlagen.get(0);
	expect(anlage).toMatchObject({ idSchueler: 1, idJahrgang: 9, idKlasse: 9 });

	// Den übernommenen Stand für den zweiten Abgleich im UV-Plan hinterlegen.
	uvManager.planungsabschnittSchuelerAdd(Object.assign(new UvPlanungsabschnittSchueler(), anlage));
	const zweiteVorschau = erstelleVorschauManager(uvManager, await berechneVorschau(null, { uvManager }), 2026);
	const abweichung = zweiteVorschau.zeilenNachTab.get("abweichungen")?.[0];
	expect(abweichung).toMatchObject({ idSchueler: 1, vorgeschlageneKlasse: "08a", jahrgang: { id: 9 }, klasse: { idKlasse: 9 } });
	expect(zweiteVorschau.kannUebernehmen.value).toBe(false);
	const auftrag = zweiteVorschau.erstelleAuftrag();
	expect(auftrag.aenderungen.isEmpty()).toBe(true);
	expect(auftrag.anlagen.isEmpty()).toBe(true);
	expect(auftrag.idsZuEntfernen.isEmpty()).toBe(true);
	expect(auftrag.neueKlassen.isEmpty()).toBe(true);
});

function erstelleSyncKontext() {
	const uvManager = new UvManager(ArrayList.of(Object.assign(new JahrgangsDaten(), { id: 5 })), new ArrayList());
	const plan = Object.assign(new UvPlanungsabschnitt(), { id: 1, schuljahr: 2027 });
	uvManager.planungsabschnittAdd(plan);
	const commit = vi.fn();
	const istRequestKontextAktuell = vi.fn(() => true);
	const aktionen = new UvPlanungsStateAktionen({
		requestKontext: () => ({ manager: uvManager, idPlanungsabschnitt: plan.id, schema: "Test" }),
		istRequestKontextAktuell, commit,
	} as unknown as ConstructorParameters<typeof UvPlanungsStateAktionen>[0]);
	const antwort = new UvPlanungsabschnittsdatenBundle();
	antwort.planungsabschnitt = plan;
	return { aktionen, uvManager, commit, istRequestKontextAktuell, antwort };
}

test.each([[403, "Schreibrechte"], [500, "Serverfehler"]] as const)("Sync meldet HTTP %i verständlich", async (status, meldung) => {
	const { aktionen, commit } = erstelleSyncKontext();
	server.syncUvPlanungsabschnittSchueler.mockRejectedValueOnce(new OpenApiError(new Response(null, { status })));
	await expect(aktionen.synchronisiereSchueler(1, new UvSchuelerSyncAenderungen())).rejects.toThrow(meldung);
	expect(commit).not.toHaveBeenCalled();
});

test("Die Sync-Aktion ersetzt geänderte Zuordnungen, entfernt gelöschte und ergänzt neue Schüler", async () => {
	const { aktionen, uvManager, commit, antwort } = erstelleSyncKontext();
	for (const idSchueler of [1, 2]) {
		uvManager.planungsabschnittSchuelerAdd(Object.assign(new UvPlanungsabschnittSchueler(), { idPlanungsabschnitt: 1, idSchueler, idJahrgang: 5 }));
	}
	const auftrag = new UvSchuelerSyncAenderungen();
	auftrag.idsZuEntfernen.add(1);
	for (const idSchueler of [2, 3]) {
		antwort.planungsabschnittschueler.add(Object.assign(new UvPlanungsabschnittSchueler(), { idPlanungsabschnitt: 1, idSchueler, idJahrgang: 5 }));
	}
	server.syncUvPlanungsabschnittSchueler.mockResolvedValueOnce(antwort);
	await aktionen.synchronisiereSchueler(1, auftrag);
	expect(server.syncUvPlanungsabschnittSchueler).toHaveBeenCalledWith(auftrag, "Test", 1);
	expect(uvManager.planungsabschnittSchuelerGetByIdOrNull(1, 1)).toBeNull();
	expect(uvManager.planungsabschnittSchuelerGetByIdOrNull(1, 2)).toBe(antwort.planungsabschnittschueler.get(0));
	expect(uvManager.planungsabschnittSchuelerGetByIdOrNull(1, 3)).toBe(antwort.planungsabschnittschueler.get(1));
	expect(commit).toHaveBeenCalledOnce();
});

test("Eine verspätete Sync-Antwort verändert nach einem Planwechsel keine Daten", async () => {
	const { aktionen, uvManager, commit, istRequestKontextAktuell, antwort } = erstelleSyncKontext();
	istRequestKontextAktuell.mockReturnValue(false);
	antwort.planungsabschnittschueler.add(Object.assign(new UvPlanungsabschnittSchueler(), { idPlanungsabschnitt: 1, idSchueler: 3, idJahrgang: 5 }));
	server.syncUvPlanungsabschnittSchueler.mockResolvedValueOnce(antwort);
	await aktionen.synchronisiereSchueler(1, new UvSchuelerSyncAenderungen());
	expect(uvManager.planungsabschnittSchuelerGetByIdOrNull(1, 3)).toBeNull();
	expect(commit).not.toHaveBeenCalled();
});
