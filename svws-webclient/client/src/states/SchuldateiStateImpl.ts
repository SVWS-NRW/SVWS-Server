import { OpenApiError } from "@core/api/OpenApiError";
import { SchuldateiInfo } from "@core/core/data/schule/SchuldateiInfo";
import { SchuldateiUploadMetadata } from "@core/core/data/schule/SchuldateiUploadMetadata";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { IllegalArgumentException } from "@core/java/lang/IllegalArgumentException";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import { Schuldatei } from "@core/schulen/v1/data/Schuldatei";
import type { SchuldateiIssue } from "@core/schulen/v1/data/SchuldateiIssue";
import type { SchuldateiKatalogManager } from "@core/schulen/v1/utils/SchuldateiKatalogManager";
import { SchuldateiManager } from "@core/schulen/v1/utils/SchuldateiManager";
import type { SchuldateiOrganisationseinheitAdressManager } from "@core/schulen/v1/utils/SchuldateiOrganisationseinheitAdressManager";
import type { SchuldateiOrganisationseinheitManager } from "@core/schulen/v1/utils/SchuldateiOrganisationseinheitManager";
import { useSchuleState } from "@ui/states/SchuleState";
import { StateManager } from "@ui/ui/StateManager";

import { api } from "~/router/Api";

import { notificationStateImpl } from "./NotificationsStateImpl";
import type { SchuldateiState } from "./SchuldateiState";

interface SchuldateiReactiveState {
	info: SchuldateiInfo;
	isBusy: boolean;
	issues: List<SchuldateiIssue> | null;
	isChecking: boolean;
	schuldateiManager: SchuldateiManager | null;
}

/**
 * Die Implementierung des States für die Schuldatei, welche für die Schule gilt.
 * Fehler beim Laden des Datenstandes werden nicht abgefangen, sodass sie in der globalen Fehleranzeige erscheinen.
 * Der Abruf, der Upload und das Zurücksetzen fangen die Fehler ab und melden sie mit der Meldung des SVWS-Servers als Notification,
 * da z.B. ein zu früher Abruf oder ein fehlerhaftes Format der Datei keine Störung der Ansicht sind.
 */
export class SchuldateiStateImpl extends StateManager<SchuldateiReactiveState> implements SchuldateiState {

	public constructor() {
		super(() => ({
			info: new SchuldateiInfo(),
			isBusy: false,
			issues: null,
			isChecking: false,
			schuldateiManager: null,
		}));
	}

	public get info(): SchuldateiInfo {
		return this.state.info;
	}

	public get isBusy(): boolean {
		return this.state.isBusy;
	}

	public get issues(): List<SchuldateiIssue> | null {
		return this.state.issues;
	}

	public get isChecking(): boolean {
		return this.state.isChecking;
	}

	public get schuldateiManager(): SchuldateiManager {
		if (this.state.schuldateiManager === null) {
			throw new DeveloperNotificationException("Der SchuldateiManager für die Schule muss erfolgreich geladen sein.");
		}
		return this.state.schuldateiManager;
	}

	public get organisationseinheitManager(): SchuldateiOrganisationseinheitManager {
		const manager = this.schuldateiManager.getOrganisationsheinheitManager(useSchuleState().stammdaten.schulNr.toString());
		if (manager === null) {
			throw new DeveloperNotificationException("Der Manager für die Organisationseinheit der Schule konnte nicht geladen werden.");
		}
		return manager;
	}

	public async loadSchuldateiManager(): Promise<void> {
		const [organisationseinheit, kataloge] = await Promise.all([
			api.server.getSchuldateiSchule(api.schema, useSchuleState().stammdaten.schulNr.toString()),
			api.server.getSchuldateiKataloge(api.schema),
		]);
		const schuldatei = new Schuldatei();
		schuldatei.organisationseinheit.add(organisationseinheit);
		this.setPatchedState({ schuldateiManager: new SchuldateiManager(schuldatei, kataloge) });
	}

	public unloadSchuldateiManager(): void {
		this.setPatchedState({ schuldateiManager: null });
	}

	public getKatalogBezeichnung(katalog: SchuldateiKatalogManager, schuljahr: number, wert: string, optional = false): string {
		if (optional && !katalog.hasEintrag(wert)) {
			return "–";
		}
		return katalog.getEintragBySchuljahrAndWert(schuljahr, wert)?.bezeichnung ?? `Fehlerhafter Eintrag: ${wert} für das Schuljahr ${schuljahr}`;
	}

	public getAdressen(schuljahr: number): List<SchuldateiOrganisationseinheitAdressManager> {
		try {
			return this.organisationseinheitManager.getAdressManager(schuljahr);
		} catch (e) {
			// Der Manager wirft, wenn es im Schuljahr keine gültige Adresse gibt
			if (e instanceof IllegalArgumentException) {
				return new ArrayList();
			}
			throw e;
		}
	}

	public async updateInfo(): Promise<void> {
		const info = await api.server.getSchuldateiInfo(api.schema);
		// Die Befunde gehören zu einem Stand der Schuldatei. Hat sich der Stand geändert (z.B. durch einen anderen Admin), werden sie verworfen.
		const current = this.state.info;
		const changed = (info.timestamp !== current.timestamp) || (info.hashSchuldatei !== current.hashSchuldatei)
			|| (info.hashSchuldateiKataloge !== current.hashSchuldateiKataloge);
		this.setPatchedState(changed ? { info, issues: null } : { info });
	}

	public async fetch(force: boolean): Promise<boolean> {
		return this.execute("Abruf", "Der Abruf der Schuldatei", "Die Schuldatei wurde abgerufen.", () => api.server.fetchSchuldatei(api.schema, force ? 1 : 0));
	}

	public async upload(timestamp: string, konten: Blob, katalog: Blob): Promise<boolean> {
		return this.execute("Upload", "Der Upload der Schuldatei", "Die Schuldatei wurde hochgeladen.", async () => {
			const metadata = new SchuldateiUploadMetadata();
			metadata.timestamp = timestamp;
			metadata.lengthKonten = konten.size;
			const data = await SchuldateiStateImpl.createGzipFramedPayload(metadata, [konten, katalog]);
			return api.server.uploadSchuldatei({ name: "Schuldatei", data, contentEncoding: "gzip" }, api.schema);
		});
	}

	public async resetToResources(): Promise<boolean> {
		return this.execute("Zurücksetzen", "Das Zurücksetzen der Schuldatei", "Es gilt wieder die mit dem Server ausgelieferte Schuldatei.", () => api.server.resetSchuldatei(api.schema));
	}

	public async checkIssues(): Promise<boolean> {
		// Während eines Abrufs, Uploads oder Zurücksetzens würden die Befunde zu einem anderen Stand der Schuldatei gehören
		if (this.state.isBusy || this.state.isChecking) {
			return false;
		}
		this.setPatchedState({ isChecking: true });
		try {
			const schuldatei = await api.server.getSchuldateiKonten(api.schema);
			const kataloge = await api.server.getSchuldateiKataloge(api.schema);
			// Die Validierung läuft im Hauptthread. Vorher wird dem Browser Zeit gegeben, die Anzeige der laufenden Prüfung darzustellen.
			await new Promise(resolve => setTimeout(resolve));
			this.setPatchedState({ issues: new SchuldateiManager(schuldatei, kataloge).getValidationIssues() });
			return true;
		} catch (e) {
			if (e instanceof IllegalArgumentException) {
				// Die Kataloge der Schuldatei sind in sich nicht schlüssig, sodass kein Manager erstellt werden kann
				notificationStateImpl.error("Prüfung fehlgeschlagen", e.message);
				return false;
			}
			if (!(e instanceof OpenApiError)) {
				throw e;
			}
			notificationStateImpl.error("Prüfung fehlgeschlagen", await SchuldateiStateImpl.getErrorMessage(e, "Das Laden der Schuldatei für die Prüfung"));
			return false;
		} finally {
			this.setPatchedState({ isChecking: false });
		}
	}

	/**
	 * Führt eine Operation des Servers aus, welche den Datenstand der Schuldatei zurückgibt, und übernimmt diesen.
	 * Währenddessen ist der State beschäftigt. Ein Fehler des Servers wird als Notification gemeldet.
	 *
	 * @param operation     der Name der Operation für den Titel der Meldungen (z.B. "Abruf")
	 * @param description   die Beschreibung der Operation für die Fehlermeldungen (z.B. "Der Abruf der Schuldatei")
	 * @param success       die Meldung bei Erfolg
	 * @param call          der Aufruf der API-Methode
	 *
	 * @returns true, wenn die Operation erfolgreich war
	 */
	private async execute(operation: string, description: string, success: string, call: () => Promise<SchuldateiInfo>): Promise<boolean> {
		// Während der Prüfung der Schuldatei oder einer anderen Operation wird keine weitere gestartet
		if (this.state.isBusy || this.state.isChecking) {
			return false;
		}
		this.setPatchedState({ isBusy: true });
		try {
			const info = await call();
			// Die Befunde gehören zum vorherigen Stand der Schuldatei
			this.setPatchedState({ info, issues: null });
			notificationStateImpl.success(`${operation} erfolgreich`, success);
			return true;
		} catch (e) {
			if (!(e instanceof OpenApiError)) {
				throw e;
			}
			notificationStateImpl.error(`${operation} fehlgeschlagen`, await SchuldateiStateImpl.getErrorMessage(e, description));
			// Bei einem zu frühen Abruf (429) zeigt die Anzeige einen anderen Stand der Wartezeit als der Server, daher wird der Datenstand neu geladen
			if (e.response?.status === 429) {
				try {
					await this.updateInfo();
				} catch {
					// Die Meldung zum Fehler wurde bereits angezeigt, ein Fehler beim Neuladen wird nicht zusätzlich gemeldet
				}
			}
			return false;
		} finally {
			this.setPatchedState({ isBusy: false });
		}
	}

	/**
	 * Erstellt den Framed Octet-Stream für den Upload der Schuldatei und komprimiert ihn mit gzip. Zu Beginn steht eine 4-Byte
	 * Big-Endian Längenangabe gefolgt von dem serialisierten JSON-Metadaten-Objekt mit dieser Länge. Im Anschluss daran stehen die Binärdaten.
	 *
	 * @param metadata   die Metadaten (Abrufzeitpunkt und Länge der Konten in Bytes)
	 * @param parts      die Binärdaten (Konten und Kataloge)
	 *
	 * @returns der gzip-komprimierte Blob vom Typ 'application/octet-stream'
	 */
	private static async createGzipFramedPayload(metadata: SchuldateiUploadMetadata, parts: Blob[]): Promise<Blob> {
		const metaBytes = new TextEncoder().encode(SchuldateiUploadMetadata.transpilerToJSON(metadata));
		const lengthBuffer = new ArrayBuffer(4);
		new DataView(lengthBuffer).setInt32(0, metaBytes.length, false);
		const frame = new Blob([lengthBuffer, metaBytes, ...parts], { type: "application/octet-stream" });
		return new Response(frame.stream().pipeThrough(new CompressionStream("gzip"))).blob();
	}

	/**
	 * Ermittelt die Meldung für einen fehlgeschlagenen Aufruf. Ohne Antwort des Servers ist der SVWS-Server selbst nicht erreichbar,
	 * andernfalls liefert er die Meldung zum Fehler (Klartext). Liefert er das Protokoll einer Operation (JSON mit der Liste log), werden die
	 * Fehlerzeilen angezeigt. Ist die Antwort leer, HTML (z.B. die Fehlerseite eines Proxys), eine technische englische Meldung von RESTEasy oder
	 * ein JSON ohne Fehlerzeile, wird stattdessen eine Standardmeldung mit dem Status-Code angezeigt.
	 *
	 * @param e             der aufgetretene Fehler
	 * @param description   die Beschreibung der Operation für die Standardmeldungen
	 *
	 * @returns die Meldung für die Anzeige
	 */
	private static async getErrorMessage(e: OpenApiError, description: string): Promise<string> {
		if (e.response === null) {
			return `Der SVWS-Server ist nicht erreichbar. ${description} konnte nicht durchgeführt werden.`;
		}
		let text = "";
		try {
			text = await e.response.text();
		} catch {
			// Lässt sich der Inhalt nicht lesen (z.B. Abbruch der Verbindung), wird die Standardmeldung verwendet
		}
		const standard = `${description} ist fehlgeschlagen (Status-Code: ${e.response.status}).`;
		const contentType = e.response.headers.get("Content-Type") ?? "";
		const trimmed = text.trim();
		if ((trimmed.length === 0) || contentType.toLowerCase().includes("html") || trimmed.startsWith("<")) {
			return standard;
		}
		if (trimmed.startsWith("{")) {
			return SchuldateiStateImpl.getMessageFromLog(trimmed) ?? standard;
		}
		return trimmed.startsWith("RESTEASY") ? standard : text;
	}

	/**
	 * Ermittelt die Fehlermeldung aus dem Protokoll einer Operation des Servers (JSON mit der Liste log). Die Fehlerzeilen beginnen mit "Fehler:", das Protokoll des Servers rückt sie ein (z.B. "  Fehler: …").
	 *
	 * @param json   die Antwort des Servers
	 *
	 * @returns die Fehlerzeilen ohne das Präfix oder null, wenn es keine Fehlerzeile gibt oder die Antwort kein Protokoll ist
	 */
	private static getMessageFromLog(json: string): string | null {
		try {
			const log = (JSON.parse(json) as { log?: unknown }).log;
			if (Array.isArray(log)) {
				const errors = log.filter((line): line is string => (typeof line === "string") && line.trimStart().startsWith("Fehler:")).map(line => line.trim().substring("Fehler:".length).trim());
				return (errors.length > 0) ? errors.join(" ") : null;
			}
		} catch {
			// Kein gültiges JSON, daher gibt es kein Protokoll
		}
		return null;
	}

}

export const schuldateiStateImpl = new SchuldateiStateImpl();
