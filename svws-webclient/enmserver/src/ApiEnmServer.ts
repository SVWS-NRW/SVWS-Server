import { Schulform } from "@core/asd/types/schule/Schulform";
import { BenutzerConfig } from "@core/core/data/benutzer/BenutzerConfig";
import type { ENMLehrerFunktion } from "@core/core/data/enm/ENMLehrerFunktion";
import { ENMv2Daten } from "@core/core/data/enm/v2/ENMv2Daten";
import { ENMv2Leistung } from "@core/core/data/enm/v2/ENMv2Leistung";
import { ENMv2LeistungBemerkungen } from "@core/core/data/enm/v2/ENMv2LeistungBemerkungen";
import { ENMv2Lernabschnitt } from "@core/core/data/enm/v2/ENMv2Lernabschnitt";
import { ENMv2SchuelerAnkreuzkompetenz } from "@core/core/data/enm/v2/ENMv2SchuelerAnkreuzkompetenz";
import { ENMv2Teilleistung } from "@core/core/data/enm/v2/ENMv2Teilleistung";
import { UserNotificationException } from "@core/core/exceptions/UserNotificationException";
import { ServerMode } from "@core/core/types/ServerMode";

import { BaseApi } from "./BaseApi";

export interface ApiLoginData {
	idLehrer: number;
	token: string;
	isTotp: boolean;
	isChangePassword: boolean;
	setup: {
		secret: string, issuer: string, account: string
	} | null;
}

export interface ApiOidcConfig {
	enabled: boolean;
	buttonLabel: string | null;
	passwordLogin: boolean;
}

export class ApiEnmServer extends BaseApi {

	/**
	 * Erstellt eine neue API ohne Zugangsdaten.
	 *
	 */
	public constructor();

	/**
	 * Erstellt eine neue API mit der übergebenen Konfiguration.
	 *
	 * @param {string} username - der Benutzername für den API-Zugriff
	 * @param {string} password - das Kennwort des Benutzers für den API-Zugriff
	 */
	public constructor(username: string, password: string);

	public constructor(username?: string, password?: string) {
		super(username, password);
	}

	/**
	 * Führt den Server-Login durch. Hierzu wird zunächst ein Basic-Auth bei der Connection verwendet.
	 * War der Aufruf erfolgreich, so wird der Json-Web-Token zurückgegeben und für die weiteren API-Zugriffe
	 * verwendet.
	 *
	 * @returns ein Objekt mit der ID des angemeldeten Lehrers und ggf. weiteren Informationen für die Erstanmeldung eines Benutzers
	 */
	public async login(): Promise<ApiLoginData> {
		const response = await super.postTextBased("/api/login", 'application/json', 'application/json', null);
		const data = JSON.parse(response.data);

		const isChangePassword = ((response.status === 202) && (data.changePassword !== undefined) && (data.changePassword === true));
		const isTotp = (response.status === 202) && (!isChangePassword);

		const setup = data.setup ?? null;
		const jwt = (setup === null) && (!isChangePassword) ? data : data.token;
		this.setBearerToken(jwt.token);

		return { idLehrer: jwt.id, token: jwt.token, isTotp, isChangePassword, setup };
	}


	/**
	 * Liest über die URL https://{hostname}/api/oidc_config aus, ob die Anmeldung über OpenID Connect (SSO)
	 * eingerichtet ist und ob die Anmeldung mit Kennwort weiterhin angeboten wird.
	 *
	 * @returns die Einstellungen zur Anmeldung über OpenID Connect
	 */
	public async getOidcConfig(): Promise<ApiOidcConfig> {
		const response = await super.getTextBased("/api/oidc_config", 'application/json');
		return JSON.parse(response.data) as ApiOidcConfig;
	}


	/**
	 * Schließt die Anmeldung über OpenID Connect ab. Der Server hat nach der Rückleitung vom Identity Provider ein
	 * einmalig verwendbares Cookie gesetzt, gegen welches hier das Json-Web-Token für die weiteren API-Zugriffe
	 * abgeholt wird.
	 *
	 * @returns die ID des angemeldeten Lehrers, das JWT und die dienstliche E-Mail-Adresse als Benutzername
	 */
	public async loginOidc(): Promise<{ idLehrer: number, token: string, user: string }> {
		const response = await super.postTextBased("/api/login_oidc", 'application/json', 'application/json', null);
		const jwt = JSON.parse(response.data);
		this.setBearerToken(jwt.token);
		return { idLehrer: jwt.id, token: jwt.token, user: jwt.user };
	}


	/**
	 * Führt das Setzen eines Kennwortes durch. Dafür muss die API in einer entsprechenden Session sein, welche
	 * das neue Kennwort des Servers beinhaltet.
	 *
	 * @returns ein Objekt mit der ID des angemeldeten Lehrers und ggf. weiteren Informationen für die Erstanmeldung eines Benutzers
	 */
	public async changePassword(): Promise<ApiLoginData> {
		const response = await super.postTextBased("/api/change_password", 'application/json', 'application/json', null);

		const isTotp = (response.status === 202);
		const data = JSON.parse(response.data);

		const setup = data.setup ?? null;
		const jwt = (setup === null) ? data : data.token;

		this.setBearerToken(jwt.token);

		return { idLehrer: jwt.id, token: jwt.token, isTotp, isChangePassword: false, setup };
	}

	/**
	 * Schließt den Login-Vorgang durch Überprüfung des TOTP-Codes ab.
	 *
	 * @param {string} code - der 6-stellige TOTP-Code
	 *
	 * @returns die ID des angemeldeten Lehrers
	 */
	public async loginTotp(code: string): Promise<{ idLehrer: number, token: string }> {
		const body = JSON.stringify({ code: code });
		const response = await super.postTextBased("/api/login_totp", 'application/json', 'application/json', body);

		const jwt = JSON.parse(response.data);

		this.setBearerToken(jwt.token);
		return { idLehrer: jwt.id, token: jwt.token };
	}


	/**
	 * Aktualisiert das aktuell gesetzte Access-Token über die URL https://{hostname}/api/refresh_token
	 *
	 * @returns die ID des angemeldeten Lehrers und das neue JWT
	 */
	public async refreshToken(): Promise<{ idLehrer: number, token: string }> {
		const body = '';
		const response = await super.postTextBased("/api/refresh_token", 'application/json', 'application/json', body);
		if (response.status !== 200) {
			throw new UserNotificationException("Fehler beim aktualisieren des Access-Tokens. Sie werden automatisch abgemeldet.");
		}

		const jwt = JSON.parse(response.data);

		this.setBearerToken(jwt.token);
		return { idLehrer: jwt.id, token: jwt.token };
	}


	/**
	 * Ruft die Logout-Methode beim Server über die URL https://{hostname}/api/logout auf, so das dieser das Access-verwirft.
	 */
	public async logout(): Promise<void> {
		const body = '';
		const response = await super.postTextBased("/api/logout", 'application/json', 'application/json', body);
		if (response.status !== 204) {
			throw new UserNotificationException("Fehler beim aktualisieren des Access-Tokens. Sie werden automatisch abgemeldet.");
		}
	}


	/**
	 * Implementierung der GET-Methode getServerMode für den Zugriff auf die URL https://{hostname}/api/mode
	 *
	 * Liest den Modus aus, in dem der Server betrieben wird.
	 *
	 * Mögliche HTTP-Antworten:
	 *   Code 200: Ein String, mit dem Server-Mode. Dieser wird direkt in das zugehörige Objekt umgewandelt.
	 *     - Mime-Type: text/plain
	 *     - Rückgabe-Typ: ServerMode
	 *   Code 401: Die Authentifzierung des Benutzers ist fehlgeschlagen
	 *   Code 500: Ein interner Fehler im ENM-Server ist aufgetreten.
	 *
	 * @returns der Server-Mode
	 */
	public async getServerMode(): Promise<ServerMode> {
		const response = await super.getTextBased("/api/mode", "*/*");
		return ServerMode.getByText(response.data);
	}

	/**
	 * Implementierung der GET-Methode getSchulform für den Zugriff auf die URL https://{hostname}/api/schulform
	 *
	 * Liest die Schulform aus, für welche die Daten auf dem Server vorliegen.
	 *
	 * Mögliche HTTP-Antworten:
	 *   Code 200: Ein String, mit der Schulform. Diese wird direkt in das zugehörige Objekt umgewandelt.
	 *     - Mime-Type: text/plain
	 *     - Rückgabe-Typ: Schulform
	 *   Code 401: Die Authentifzierung des Benutzers ist fehlgeschlagen
	 *   Code 500: Ein interner Fehler im ENM-Server ist aufgetreten.
	 *
	 * @returns die Schulform oder null, falls der Server ein ungültiges Schulform-Kürzel geliefert hat
	 */
	public async getSchulform(): Promise<Schulform | null> {
		const response = await super.getTextBased("/api/schulform", "*/*");
		return Schulform.data().getWertByKuerzel(response.data);
	}

	/**
	 * Implementierung der GET-Methode getLehrerENMDaten für den Zugriff auf die URL https://{hostname}/api/daten
	 *
	 * Liest die Daten des Externen Notenmoduls (ENM) für den aktuell angemeldeten Lehrer-Benutzer aus der Datenbank
	 * und liefert diese GZip-komprimiert zurück.
	 *
	 * Mögliche HTTP-Antworten:
	 *   Code 200: Die GZip-komprimierten ENM-Daten
	 *     - Mime-Type: application/json
	 *     - Rückgabe-Typ: ENMv2Daten
	 *   Code 401: Die Authentifzierung des Benutzers ist fehlgeschlagen
	 *   Code 404: Es wurden nicht alle benötigten ENM-Daten gefunden.
	 *   Code 500: Ein interner Fehler im ENM-Server ist aufgetreten.
	 *
	 * @param lehrerFunktion   die Lehrer-Funktion des angemeldeten Lehrr, für welche die ENM-Daten vom Server
	 *                         zurückgegeben werden sollen. Ist keine gesetzt, so wird der Default des Servers genommen: Fachlehrer
	 *
	 * @returns die GZip-komprimierte ENM-JSON-Datei
	 */
	public async getLehrerENMDaten(lehrerFunktion?: ENMLehrerFunktion): Promise<ENMv2Daten> {
		let path = '/api/daten';
		if (lehrerFunktion !== undefined) {
			path += '?funktion=' + lehrerFunktion.id;
		}
		const response = await super.getTextBased(path, 'application/json');
		return ENMv2Daten.transpilerFromJSON(response.data);
	}

	/**
	 * Implementierung der GET-Methode isAlive für den Zugriff auf die URL https://{hostname}/api/alive
	 *
	 * Eine Test-Methode zum Prüfen, ob der ENM-Server erreichbar ist.
	 *
	 * Mögliche HTTP-Antworten:
	 *   Code 204: Der Server wurde gefunden
	 */
	public async isAlive(): Promise<void> {
		await super.getTextBased("/api/alive", '*/*');
	}

	/**
	 * Implementierung der GET-Methode getVersion für den Zugriff auf die URL https://{hostname}/api/version
	 *
	 * Eine Methode zur Abfrage der Version und des Git-Hashes des PHP-Servers.
	 *
	 * @returns die Version und der Git-Hash des Servers
	 */
	public async getVersion(): Promise<{ version: string, githash: string | null }> {
		const response = await super.getTextBased("/api/version", 'application/json');
		const { version, githash } = JSON.parse(response.data);
		return { version, githash };
	}

	/**
	 * Implementierung der GET-Methode getAuskunft für den Zugriff auf die URL https://{hostname}/api/auskunft
	 *
	 * Eine Methode zur Abfrage der Auskunftdaten des PHP-Servers.
	 *
	 * @returns die Auskunftdaten des Servers
	 */
	public async getAuskunft(): Promise<{ impressum: string | null, datenschutz: string | null }> {
		const response = await super.getTextBased("/api/auskunft", 'application/json');
		const { impressum, datenschutz } = JSON.parse(response.data);
		return { impressum, datenschutz };
	}

	/**
	 * Implementierung der POST-Methode patchENMLeistung für den Zugriff auf die URL https://{hostname}/api/leistung
	 *
	 * Die Methode erlaubt das Patchen von ENM-Leistungsdaten.
	 *
	 * Mögliche HTTP-Antworten:
	 *   Code 204: Der Patch wurde erfolgreich integriert
	 *   Code 403: Ein Patch der Leistungsdaten ist durch den aktuelle angemeldeten Lehrer nicht erlaubt
	 *   Code 404: Die Leistungsdaten zu der übergebenen ID wurden nicht gefunden.
	 *
	 * @param {Partial<ENMv2Leistung>} patch   die zu patchenden Attribut der Leistungsdaten
	 */
	public async patchENMLeistung(patch: Partial<ENMv2Leistung>): Promise<void> {
		await super.postTextBased("/api/leistung", 'application/json', '*/*', ENMv2Leistung.transpilerToJSONPatch(patch));
	}

	/**
	 * Implementierung der POST-Methode patchENMSchuelerLernabschnitt für den Zugriff auf die URL https://{hostname}/api/lernabschnitt
	 *
	 * Die Methode erlaubt das Patchen von ENM-Lernabschnittsdaten.
	 *
	 * Mögliche HTTP-Antworten:
	 *   Code 204: Der Patch wurde erfolgreich integriert
	 *   Code 403: Ein Patch der Lernabschnittsdaten ist durch den aktuelle angemeldeten Lehrer nicht erlaubt
	 *   Code 404: Die Lernabschnittsdaten zu der übergebenen ID wurden nicht gefunden.
	 *
	 * @param {Partial<ENMv2Lernabschnitt>} patch   die zu patchenden Attribut der Lernabschnittsdaten
	 */
	public async patchENMSchuelerLernabschnitt(patch: Partial<ENMv2Lernabschnitt>): Promise<void> {
		await super.postTextBased("/api/lernabschnitt", 'application/json', '*/*', ENMv2Lernabschnitt.transpilerToJSONPatch(patch));
	}

	/**
	 * Implementierung der POST-Methode patchENMSchuelerBemerkungen für den Zugriff auf die URL https://{hostname}/api/bemerkungen
	 *
	 * Die Methode erlaubt das Patchen von ENM-Leistungsbemerkungen
	 *
	 * Mögliche HTTP-Antworten:
	 *   Code 204: Der Patch wurde erfolgreich integriert
	 *   Code 403: Ein Patch der Leistungsbemerkungen ist durch den aktuelle angemeldeten Lehrer nicht erlaubt
	 *   Code 404: Die Leistungsbemerkungen zu der übergebenen ID wurden nicht gefunden.
	 *
	 * @param {number} idSchueler                       die IDs des Schülers, dessen Leistungsbemerkungen angepasst werden sollen
	 * @param {Partial<ENMv2LeistungBemerkungen>} patch   die zu patchenden Attribut der Leistungsbemerkungen
	 */
	public async patchENMSchuelerBemerkungen(idSchueler: number, patch: Partial<ENMv2LeistungBemerkungen>): Promise<void> {
		const body = `{ "id": ${idSchueler}, "patch": ${ENMv2LeistungBemerkungen.transpilerToJSONPatch(patch)}}`;
		await super.postTextBased("/api/bemerkungen", 'application/json', '*/*', body);
	}

	/**
	 * Implementierung der POST-Methode patchENMTeilleistung für den Zugriff auf die URL https://{hostname}/api/teilleistung
	 *
	 * Die Methode erlaubt das Patchen von ENM-Teilleistungen
	 *
	 * Mögliche HTTP-Antworten:
	 *   Code 204: Der Patch wurde erfolgreich integriert
	 *   Code 403: Ein Patch der Teilleistung ist durch den aktuelle angemeldeten Lehrer nicht erlaubt
	 *   Code 404: Die Teilleistung zu der übergebenen ID wurden nicht gefunden.
	 *
	 * @param {Partial<ENMv2Teilleistung>} patch   die zu patchenden Attribut der Teilleistung
	 */
	public async patchENMTeilleistung(patch: Partial<ENMv2Teilleistung>): Promise<void> {
		await super.postTextBased("/api/teilleistung", 'application/json', '*/*', ENMv2Teilleistung.transpilerToJSONPatch(patch));
	}

	/**
	 * Implementierung der POST-Methode patchENMSchuelerAnkreuzkompetenzen für den Zugriff auf die URL https://{hostname}/api/ankreuzkompetenz
	 *
	 * Die Methode erlaubt das Patchen von ENM-Schüler-Ankreuzkompetenzen
	 *
	 * Mögliche HTTP-Antworten:
	 *   Code 204: Der Patch wurde erfolgreich integriert
	 *   Code 403: Ein Patch der Ankreuzkompetenz ist durch den aktuelle angemeldeten Lehrer nicht erlaubt
	 *   Code 404: Die Ankreuzkompetenz zu der übergebenen ID wurden nicht gefunden.
	 *
	 * @param {Partial<ENMv2SchuelerAnkreuzkompetenz>} patch   die zu patchenden Attribut der Ankreuzkompetenz
	 */
	public async patchENMSchuelerAnkreuzkompetenzen(patch: Partial<ENMv2SchuelerAnkreuzkompetenz>): Promise<void> {
		await super.postTextBased("/api/ankreuzkompetenz", 'application/json', '*/*', ENMv2SchuelerAnkreuzkompetenz.transpilerToJSONPatch(patch));
	}


	/**
	 * Implementierung der GET-Methode getClientConfig für den Zugriff auf die URL https://{hostname}/api/clientconfig
	 *
	 * Liest die Konfigurationseinträge aus.
	 *
	 * Mögliche HTTP-Antworten:
	 *   Code 200: Die Key-Value-Paare der Konfigurationseinträge als Liste
	 *     - Mime-Type: application/json
	 *     - Rückgabe-Typ: BenutzerConfig
	 *
	 * @returns Die Key-Value-Paare der Konfigurationseinträge als Liste
	 */
	public async getClientConfig(): Promise<BenutzerConfig> {
		const response = await super.getTextBased("/api/clientconfig", "*/*");
		return BenutzerConfig.transpilerFromJSON(response.data);
	}

	/**
	 * Implementierung der PUT-Methode setClientConfigUserKey für den Zugriff auf die URL https://{hostname}/api/clientconfig
	 *
	 * Schreibt den Konfigurationseintrag für den angebenen Schlüsselwert in die benutzerspezifische Konfiguration.
	 *
	 * Mögliche HTTP-Antworten:
	 *   Code 204: Der Konfigurationseintrag wurde erfolgreich geschrieben
	 *
	 * @param {string | null} data - der Request-Body für die HTTP-Methode
	 * @param {string} key - der Pfad-Parameter key
	 */
	public async setClientConfigUserKey(data: string | null, key: string): Promise<void> {
		const body = `{ "key": ${JSON.stringify(key)}, "value": ${JSON.stringify(data)} }`;
		await super.putTextBased("/api/clientconfig", 'application/json', body);
	}

}
