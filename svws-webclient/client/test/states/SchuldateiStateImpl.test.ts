import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { gunzipSync } from "node:zlib";
import { beforeEach, describe, expect, test, vi } from "vitest";

import { OpenApiError } from "@core/api/OpenApiError";
import { SchuldateiInfo } from "@core/core/data/schule/SchuldateiInfo";
import { Schuldatei } from "@core/schulen/v1/data/Schuldatei";
import { SchuldateiKataloge } from "@core/schulen/v1/data/SchuldateiKataloge";
import { SchuldateiOrganisationseinheit } from "@core/schulen/v1/data/SchuldateiOrganisationseinheit";

import { SchuldateiStateImpl } from "~/states/SchuldateiStateImpl";

const mocks = vi.hoisted(() => ({
	getSchuldateiInfo: vi.fn(),
	getSchuldateiKonten: vi.fn(),
	getSchuldateiKataloge: vi.fn(),
	getSchuldateiSchule: vi.fn(),
	fetchSchuldatei: vi.fn(),
	uploadSchuldatei: vi.fn(),
	resetSchuldatei: vi.fn(),
	success: vi.fn(),
	error: vi.fn(),
}));

vi.mock("~/router/Api", () => ({
	api: {
		server: {
			getSchuldateiInfo: mocks.getSchuldateiInfo,
			getSchuldateiKonten: mocks.getSchuldateiKonten,
			getSchuldateiKataloge: mocks.getSchuldateiKataloge,
			getSchuldateiSchule: mocks.getSchuldateiSchule,
			fetchSchuldatei: mocks.fetchSchuldatei,
			uploadSchuldatei: mocks.uploadSchuldatei,
			resetSchuldatei: mocks.resetSchuldatei,
		},
		schema: "test",
	},
}));

vi.mock("@ui/states/SchuleState", () => ({
	useSchuleState: () => ({ stammdaten: { schulNr: 123456 } }),
}));

vi.mock("~/states/NotificationsStateImpl", () => ({
	notificationStateImpl: { success: mocks.success, error: mocks.error },
}));

/** Lädt die mitgelieferten Kataloge der Schuldatei, die der Manager für die Validierung benötigt */
function resourceKataloge(): SchuldateiKataloge {
	const file = resolve(import.meta.dirname, "../../../../svws-schulen/src/main/resources/de/svws_nrw/schulen/v1/data/SchuldateiKataloge.json");
	return SchuldateiKataloge.transpilerFromJSON(readFileSync(file, "utf-8"));
}

/** Erzeugt eine Organisationseinheit mit der Schulnummer 123456, dem Rechtsstatus "1" und ohne Adressen */
function anOrganisationseinheit(): SchuldateiOrganisationseinheit {
	const oe = new SchuldateiOrganisationseinheit();
	oe.schulnummer = "123456";
	oe.grunddaten.schulnummer = "123456";
	oe.grunddaten.rechtsstatus = "1";
	return oe;
}

function anInfo(timestamp: string, istSchulspezifisch = false): SchuldateiInfo {
	const info = new SchuldateiInfo();
	info.timestamp = timestamp;
	info.istSchulspezifisch = istSchulspezifisch;
	return info;
}

function anError(status: number, body: string, contentType = "text/plain"): OpenApiError {
	return new OpenApiError(new Response(body, { status, headers: { "Content-Type": contentType } }), "Fetch failed");
}

describe("Tests für den SchuldateiStateImpl", () => {

	let state: SchuldateiStateImpl;

	beforeEach(() => {
		vi.clearAllMocks();
		state = new SchuldateiStateImpl();
	});

	test("Der Anfangszustand hat einen leeren Datenstand und ist nicht beschäftigt", () => {
		expect(state.info.timestamp).toBe("");
		expect(state.isBusy).toBe(false);
	});

	test("updateInfo | übernimmt den Datenstand des Servers", async () => {
		const info = anInfo("2026-11-26 19:36:29.000");
		mocks.getSchuldateiInfo.mockResolvedValue(info);

		await state.updateInfo();

		expect(mocks.getSchuldateiInfo).toHaveBeenCalledWith("test");
		expect(state.info).toBe(info);
	});

	test("updateInfo | wirft Fehler weiter, sodass sie in der globalen Fehleranzeige erscheinen", async () => {
		mocks.getSchuldateiInfo.mockRejectedValue(anError(403, "Keine Berechtigung"));

		await expect(state.updateInfo()).rejects.toBeInstanceOf(OpenApiError);
	});

	test("fetch | ruft ohne force mit 0 ab, übernimmt den neuen Stand und meldet den Erfolg", async () => {
		const info = anInfo("2026-11-27 10:00:00.000", true);
		mocks.fetchSchuldatei.mockResolvedValue(info);

		await expect(state.fetch(false)).resolves.toBe(true);

		expect(mocks.fetchSchuldatei).toHaveBeenCalledWith("test", 0);
		expect(state.info).toBe(info);
		expect(mocks.success).toHaveBeenCalledOnce();
		expect(state.isBusy).toBe(false);
	});

	test("fetch | reicht force als 1 weiter", async () => {
		mocks.fetchSchuldatei.mockResolvedValue(anInfo("2026-11-27 10:00:00.000", true));

		await state.fetch(true);

		expect(mocks.fetchSchuldatei).toHaveBeenCalledWith("test", 1);
	});

	test("fetch | ist während des Abrufs beschäftigt", async () => {
		let resolve: (info: SchuldateiInfo) => void = () => { /* wird gesetzt */ };
		mocks.fetchSchuldatei.mockReturnValue(new Promise<SchuldateiInfo>((r) => {
			resolve = r;
		}));

		const promise = state.fetch(false);
		expect(state.isBusy).toBe(true);
		resolve(anInfo("2026-11-27 10:00:00.000", true));
		await promise;

		expect(state.isBusy).toBe(false);
	});

	test("fetch | meldet die Meldung des Servers als Fehler und lässt den Stand unverändert", async () => {
		const before = anInfo("2026-11-26 19:36:29.000");
		mocks.getSchuldateiInfo.mockResolvedValue(before);
		await state.updateInfo();
		mocks.fetchSchuldatei.mockRejectedValue(anError(429, "Der nächste Abruf ist ab 2026-11-27 19:36:29.000 (UTC) möglich."));

		await expect(state.fetch(false)).resolves.toBe(false);

		expect(mocks.error).toHaveBeenCalledWith("Abruf fehlgeschlagen", "Der nächste Abruf ist ab 2026-11-27 19:36:29.000 (UTC) möglich.");
		expect(mocks.success).not.toHaveBeenCalled();
		expect(state.info).toBe(before);
		expect(state.isBusy).toBe(false);
	});

	test("fetch | verwendet eine Standardmeldung, wenn die Antwort leer oder HTML ist", async () => {
		mocks.fetchSchuldatei.mockRejectedValue(anError(502, "<html>Bad Gateway</html>", "text/html"));

		await state.fetch(false);

		expect(mocks.error).toHaveBeenCalledWith("Abruf fehlgeschlagen", expect.stringContaining("502"));
	});

	test("fetch | meldet einen nicht erreichbaren Server", async () => {
		mocks.fetchSchuldatei.mockRejectedValue(new OpenApiError(new TypeError("Failed to fetch"), "Fetch failed"));

		await expect(state.fetch(false)).resolves.toBe(false);

		expect(mocks.error).toHaveBeenCalledWith("Abruf fehlgeschlagen", expect.stringContaining("nicht erreichbar"));
	});

	test("fetch | wirft Fehler, die kein OpenApiError sind", async () => {
		mocks.fetchSchuldatei.mockRejectedValue(new Error("Programmfehler"));

		await expect(state.fetch(false)).rejects.toThrow("Programmfehler");
		expect(state.isBusy).toBe(false);
	});

	test("upload | sendet Längenpräfix, Metadaten und beide Dateien gzip-komprimiert mit Content-Encoding", async () => {
		const info = anInfo("2026-11-26 19:36:29.000", true);
		mocks.uploadSchuldatei.mockResolvedValue(info);
		const konten = new Blob(["{\"konten\":\"Müller\"}"]);
		const katalog = new Blob(["{\"katalog\":1}"]);

		await expect(state.upload("2026-11-26 19:36:29.000", konten, katalog)).resolves.toBe(true);

		expect(mocks.uploadSchuldatei).toHaveBeenCalledOnce();
		const [file, schema] = mocks.uploadSchuldatei.mock.calls[0] as [{ name: string; data: Blob; contentEncoding?: string }, string];
		expect(schema).toBe("test");
		expect(file.contentEncoding).toBe("gzip");
		const frame = new Uint8Array(gunzipSync(Buffer.from(await file.data.arrayBuffer())));
		const metaLength = new DataView(frame.buffer, frame.byteOffset, 4).getInt32(0, false);
		const metadata = JSON.parse(new TextDecoder().decode(frame.slice(4, 4 + metaLength))) as { timestamp: string; lengthKonten: number };
		expect(metadata.timestamp).toBe("2026-11-26 19:36:29.000");
		expect(metadata.lengthKonten).toBe(konten.size);
		const payload = frame.slice(4 + metaLength);
		expect(new TextDecoder().decode(payload.slice(0, metadata.lengthKonten))).toBe("{\"konten\":\"Müller\"}");
		expect(new TextDecoder().decode(payload.slice(metadata.lengthKonten))).toBe("{\"katalog\":1}");
		expect(state.info).toBe(info);
		expect(mocks.success).toHaveBeenCalledOnce();
	});

	test("upload | meldet die Meldung des Servers als Fehler", async () => {
		mocks.uploadSchuldatei.mockRejectedValue(anError(409, "Der Abrufzeitpunkt ist nicht jünger als der Stand der mitgelieferten Schuldatei."));

		await expect(state.upload("2020-01-01 00:00:00.000", new Blob(["{}"]), new Blob(["{}"]))).resolves.toBe(false);

		expect(mocks.error).toHaveBeenCalledWith("Upload fehlgeschlagen", "Der Abrufzeitpunkt ist nicht jünger als der Stand der mitgelieferten Schuldatei.");
	});

	test("resetToResources | übernimmt den dann geltenden Stand und meldet den Erfolg", async () => {
		const info = anInfo("2026-11-01 00:00:00.000");
		mocks.resetSchuldatei.mockResolvedValue(info);

		await expect(state.resetToResources()).resolves.toBe(true);

		expect(mocks.resetSchuldatei).toHaveBeenCalledWith("test");
		expect(state.info).toBe(info);
		expect(mocks.success).toHaveBeenCalledOnce();
	});

	test("resetToResources | meldet Fehler", async () => {
		mocks.resetSchuldatei.mockRejectedValue(anError(500, "Der Stand der Schuldatei konnte nicht zurückgesetzt werden."));

		await expect(state.resetToResources()).resolves.toBe(false);

		expect(mocks.error).toHaveBeenCalledWith("Zurücksetzen fehlgeschlagen", "Der Stand der Schuldatei konnte nicht zurückgesetzt werden.");
	});

	test("reset | setzt den State beim Abmelden auf den Anfangszustand zurück", async () => {
		mocks.getSchuldateiInfo.mockResolvedValue(anInfo("2026-11-26 19:36:29.000"));
		await state.updateInfo();

		state.reset();

		expect(state.info.timestamp).toBe("");
	});

	test("Der Anfangszustand hat noch keine Befunde und prüft nicht", () => {
		expect(state.issues).toBeNull();
		expect(state.isChecking).toBe(false);
	});

	test("checkIssues | lädt Konten und Kataloge des Servers und liefert die Befunde der Validierung", async () => {
		const schuldatei = new Schuldatei();
		const oe = new SchuldateiOrganisationseinheit();
		oe.schulnummer = "123456";
		schuldatei.organisationseinheit.add(oe);
		mocks.getSchuldateiKonten.mockResolvedValue(schuldatei);
		mocks.getSchuldateiKataloge.mockResolvedValue(resourceKataloge());

		await expect(state.checkIssues()).resolves.toBe(true);

		expect(mocks.getSchuldateiKonten).toHaveBeenCalledWith("test");
		expect(mocks.getSchuldateiKataloge).toHaveBeenCalledWith("test");
		expect(state.issues).not.toBeNull();
		expect(state.issues!.size()).toBeGreaterThan(0);
		expect(Array.from(state.issues!).some(issue => issue.schulnummer === "123456")).toBe(true);
		expect(state.isChecking).toBe(false);
	});

	test("updateInfo | verwirft die Befunde, wenn sich der Stand der Schuldatei geändert hat, und behält sie bei gleichem Stand", async () => {
		const schuldatei = new Schuldatei();
		mocks.getSchuldateiKonten.mockResolvedValue(schuldatei);
		mocks.getSchuldateiKataloge.mockResolvedValue(resourceKataloge());
		mocks.getSchuldateiInfo.mockResolvedValue(anInfo("2026-11-26 19:36:29.000"));
		await state.updateInfo();
		await state.checkIssues();
		expect(state.issues).not.toBeNull();

		mocks.getSchuldateiInfo.mockResolvedValue(anInfo("2026-11-26 19:36:29.000"));
		await state.updateInfo();
		expect(state.issues).not.toBeNull();

		mocks.getSchuldateiInfo.mockResolvedValue(anInfo("2026-11-27 10:00:00.000", true));
		await state.updateInfo();
		expect(state.issues).toBeNull();
	});

	test("checkIssues | ist während der Prüfung beschäftigt", async () => {
		let resolve: (schuldatei: Schuldatei) => void = () => { /* wird gesetzt */ };
		mocks.getSchuldateiKonten.mockReturnValue(new Promise<Schuldatei>((r) => {
			resolve = r;
		}));
		mocks.getSchuldateiKataloge.mockResolvedValue(resourceKataloge());

		const promise = state.checkIssues();
		expect(state.isChecking).toBe(true);
		resolve(new Schuldatei());
		await promise;

		expect(state.isChecking).toBe(false);
	});

	test("checkIssues | meldet Kataloge, aus denen sich kein Manager erstellen lässt, als Notification", async () => {
		mocks.getSchuldateiKonten.mockResolvedValue(new Schuldatei());
		mocks.getSchuldateiKataloge.mockResolvedValue(new SchuldateiKataloge());

		await expect(state.checkIssues()).resolves.toBe(false);

		expect(mocks.error).toHaveBeenCalledWith("Prüfung fehlgeschlagen", expect.stringContaining("Kataloge"));
		expect(state.issues).toBeNull();
		expect(state.isChecking).toBe(false);
	});

	test("checkIssues | meldet Fehler des Servers als Notification und lässt die Befunde leer", async () => {
		mocks.getSchuldateiKonten.mockRejectedValue(anError(500, "Die mitgelieferte Schuldatei kann nicht gelesen werden."));
		mocks.getSchuldateiKataloge.mockResolvedValue(resourceKataloge());

		await expect(state.checkIssues()).resolves.toBe(false);

		expect(mocks.error).toHaveBeenCalledWith("Prüfung fehlgeschlagen", "Die mitgelieferte Schuldatei kann nicht gelesen werden.");
		expect(state.issues).toBeNull();
		expect(state.isChecking).toBe(false);
	});

	test("Befunde | werden nach einem neuen Stand der Schuldatei verworfen, da sie zum alten Stand gehören", async () => {
		mocks.getSchuldateiKonten.mockResolvedValue(new Schuldatei());
		mocks.getSchuldateiKataloge.mockResolvedValue(resourceKataloge());
		await state.checkIssues();
		expect(state.issues).not.toBeNull();
		mocks.fetchSchuldatei.mockResolvedValue(anInfo("2026-11-27 10:00:00.000", true));
		await state.fetch(false);
		expect(state.issues).toBeNull();

		await state.checkIssues();
		mocks.uploadSchuldatei.mockResolvedValue(anInfo("2026-11-28 10:00:00.000", true));
		await state.upload("2026-11-28 10:00:00.000", new Blob(["{}"]), new Blob(["{}"]));
		expect(state.issues).toBeNull();

		await state.checkIssues();
		mocks.resetSchuldatei.mockResolvedValue(anInfo("2026-11-01 00:00:00.000"));
		await state.resetToResources();
		expect(state.issues).toBeNull();
	});

	test("Prüfung und Abruf | blockieren sich gegenseitig, damit die Befunde nicht zu einem anderen Stand gehören", async () => {
		// Während der Prüfung wird kein Abruf, Upload oder Zurücksetzen ausgeführt
		let resolveKonten: (schuldatei: Schuldatei) => void = () => { /* wird unten gesetzt */ };
		mocks.getSchuldateiKonten.mockReturnValue(new Promise<Schuldatei>(resolve => {
			resolveKonten = resolve;
		}));
		mocks.getSchuldateiKataloge.mockResolvedValue(resourceKataloge());
		const check = state.checkIssues();
		expect(state.isChecking).toBe(true);

		await expect(state.fetch(false)).resolves.toBe(false);
		await expect(state.upload("2026-11-28 10:00:00.000", new Blob(["{}"]), new Blob(["{}"]))).resolves.toBe(false);
		await expect(state.resetToResources()).resolves.toBe(false);
		expect(mocks.fetchSchuldatei).not.toHaveBeenCalled();
		expect(mocks.uploadSchuldatei).not.toHaveBeenCalled();
		expect(mocks.resetSchuldatei).not.toHaveBeenCalled();

		resolveKonten(new Schuldatei());
		await expect(check).resolves.toBe(true);

		// Während eines Abrufs wird nicht geprüft
		let resolveFetch: (info: SchuldateiInfo) => void = () => { /* wird unten gesetzt */ };
		mocks.fetchSchuldatei.mockReturnValue(new Promise<SchuldateiInfo>(resolve => {
			resolveFetch = resolve;
		}));
		const fetching = state.fetch(false);
		expect(state.isBusy).toBe(true);
		mocks.getSchuldateiKonten.mockClear();

		await expect(state.checkIssues()).resolves.toBe(false);
		expect(mocks.getSchuldateiKonten).not.toHaveBeenCalled();

		resolveFetch(anInfo("2026-11-27 10:00:00.000", true));
		await expect(fetching).resolves.toBe(true);
	});

	test("fetch | lädt den Datenstand nach einem zu frühen Abruf (429) neu, damit die Anzeige zum Server passt", async () => {
		mocks.fetchSchuldatei.mockRejectedValue(anError(429, "Der letzte Abruf liegt weniger als 24 Stunden zurück."));
		mocks.getSchuldateiInfo.mockResolvedValue(anInfo("2026-11-29 10:00:00.000", true));

		await expect(state.fetch(false)).resolves.toBe(false);

		expect(mocks.error).toHaveBeenCalledWith("Abruf fehlgeschlagen", "Der letzte Abruf liegt weniger als 24 Stunden zurück.");
		expect(mocks.getSchuldateiInfo).toHaveBeenCalledTimes(1);
		expect(state.info.timestamp).toBe("2026-11-29 10:00:00.000");
		expect(state.isBusy).toBe(false);
	});

	test("fetch | meldet den Fehler auch, wenn das Neuladen des Datenstandes nach einem 429 fehlschlägt", async () => {
		mocks.fetchSchuldatei.mockRejectedValue(anError(429, "Zu früh."));
		mocks.getSchuldateiInfo.mockRejectedValue(anError(500, "Fehler"));

		await expect(state.fetch(false)).resolves.toBe(false);

		expect(mocks.error).toHaveBeenCalledWith("Abruf fehlgeschlagen", "Zu früh.");
		expect(state.isBusy).toBe(false);
	});

	test("upload | lädt den Datenstand nach einem Konflikt (409) nicht neu, nur ein 429 betrifft die Wartezeit", async () => {
		mocks.uploadSchuldatei.mockRejectedValue(anError(409, "Der Abrufzeitpunkt ist nicht jünger als der Stand."));

		await expect(state.upload("2026-11-01 00:00:00.000", new Blob(["{}"]), new Blob(["{}"]))).resolves.toBe(false);

		expect(mocks.getSchuldateiInfo).not.toHaveBeenCalled();
	});

	test("Fehlermeldungen | zeigt aus dem Protokoll des Servers (JSON mit log) die Fehlerzeilen statt des rohen JSON", async () => {
		const body = JSON.stringify({ success: false, log: ["Lese die Metadaten aus den übertragenenen Daten.", "  Fehler: Die hochgeladene Datei ist zu groß und überschreitet das Limit."] });
		mocks.uploadSchuldatei.mockRejectedValue(anError(413, body, "application/json"));

		await state.upload("2026-11-28 10:00:00.000", new Blob(["{}"]), new Blob(["{}"]));

		expect(mocks.error).toHaveBeenCalledWith("Upload fehlgeschlagen", "Die hochgeladene Datei ist zu groß und überschreitet das Limit.");
	});

	test("Fehlermeldungen | verwendet die Standardmeldung bei JSON ohne Fehlerzeile und bei technischen englischen Meldungen von RESTEasy", async () => {
		mocks.uploadSchuldatei.mockRejectedValueOnce(anError(400, JSON.stringify({ success: false, log: ["Lese die Metadaten aus den übertragenenen Daten."] }), "application/json"));
		await state.upload("2026-11-28 10:00:00.000", new Blob(["{}"]), new Blob(["{}"]));
		expect(mocks.error).toHaveBeenLastCalledWith("Upload fehlgeschlagen", "Der Upload der Schuldatei ist fehlgeschlagen (Status-Code: 400).");

		mocks.uploadSchuldatei.mockRejectedValueOnce(anError(415, "RESTEASY003065: Cannot consume content type", "text/plain"));
		await state.upload("2026-11-28 10:00:00.000", new Blob(["{}"]), new Blob(["{}"]));
		expect(mocks.error).toHaveBeenLastCalledWith("Upload fehlgeschlagen", "Der Upload der Schuldatei ist fehlgeschlagen (Status-Code: 415).");

		mocks.uploadSchuldatei.mockRejectedValueOnce(anError(400, "{ kein json", "application/json"));
		await state.upload("2026-11-28 10:00:00.000", new Blob(["{}"]), new Blob(["{}"]));
		expect(mocks.error).toHaveBeenLastCalledWith("Upload fehlgeschlagen", "Der Upload der Schuldatei ist fehlgeschlagen (Status-Code: 400).");
	});

	test("loadSchuldateiManager | lädt die Organisationseinheit der eigenen Schule und die Kataloge und erstellt daraus den Manager", async () => {
		mocks.getSchuldateiSchule.mockResolvedValue(anOrganisationseinheit());
		mocks.getSchuldateiKataloge.mockResolvedValue(resourceKataloge());

		await state.loadSchuldateiManager();

		expect(mocks.getSchuldateiSchule).toHaveBeenCalledWith("test", "123456");
		expect(mocks.getSchuldateiKataloge).toHaveBeenCalledWith("test");
		expect(mocks.getSchuldateiKonten).not.toHaveBeenCalled();
		expect(state.organisationseinheitManager.getGrunddaten().schulnummer).toBe("123456");
	});

	test("organisationseinheitManager | wirft, solange der Manager nicht geladen ist", () => {
		expect(() => state.organisationseinheitManager).toThrow();
	});

	test("unloadSchuldateiManager | verwirft den Manager wieder", async () => {
		mocks.getSchuldateiSchule.mockResolvedValue(anOrganisationseinheit());
		mocks.getSchuldateiKataloge.mockResolvedValue(resourceKataloge());
		await state.loadSchuldateiManager();

		state.unloadSchuldateiManager();

		expect(() => state.schuldateiManager).toThrow();
	});

	test("getKatalogBezeichnung | liefert die Bezeichnung oder einen Hinweis auf einen fehlerhaften Eintrag, bei optionalen Werten einen Strich", async () => {
		mocks.getSchuldateiSchule.mockResolvedValue(anOrganisationseinheit());
		mocks.getSchuldateiKataloge.mockResolvedValue(resourceKataloge());
		await state.loadSchuldateiManager();
		const katalog = state.schuldateiManager.katalogRechtsstatus;

		expect(state.getKatalogBezeichnung(katalog, 2026, "1")).toBe("öffentlich");
		expect(state.getKatalogBezeichnung(katalog, 2026, "9")).toBe("Fehlerhafter Eintrag: 9 für das Schuljahr 2026");
		expect(state.getKatalogBezeichnung(katalog, 2026, "9", true)).toBe("–");
		expect(state.getKatalogBezeichnung(katalog, 2026, "1", true)).toBe("öffentlich");
	});

	test("getAdressen | liefert eine leere Liste, wenn die Schule im Schuljahr keine Adresse hat", async () => {
		mocks.getSchuldateiSchule.mockResolvedValue(anOrganisationseinheit());
		mocks.getSchuldateiKataloge.mockResolvedValue(resourceKataloge());
		await state.loadSchuldateiManager();

		expect(state.getAdressen(2026).isEmpty()).toBe(true);
	});

});
