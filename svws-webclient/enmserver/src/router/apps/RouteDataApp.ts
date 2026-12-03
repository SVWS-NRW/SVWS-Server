import { routeLeistungen } from "@wenom/router/apps/RouteLeistungen";
import { RouteData, type RouteStateInterface } from "@wenom/router/RouteData";
import { authStateImpl } from "@wenom/states/AuthStateImpl";
import { shallowRef } from "vue";

import { Schulform } from "@core/asd/types/schule/Schulform";
import { ENMLehrerFunktion } from "@core/core/data/enm/ENMLehrerFunktion";
import type { ENMv2Daten } from "@core/core/data/enm/v2/ENMv2Daten";
import type { ENMv2Klasse } from "@core/core/data/enm/v2/ENMv2Klasse";
import type { ENMv2Leistung } from "@core/core/data/enm/v2/ENMv2Leistung";
import type { ENMv2LeistungBemerkungen } from "@core/core/data/enm/v2/ENMv2LeistungBemerkungen";
import type { ENMv2Lernabschnitt } from "@core/core/data/enm/v2/ENMv2Lernabschnitt";
import type { ENMv2SchuelerAnkreuzkompetenz } from "@core/core/data/enm/v2/ENMv2SchuelerAnkreuzkompetenz";
import type { ENMv2Teilleistung } from "@core/core/data/enm/v2/ENMv2Teilleistung";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { EnmManager } from "@ui/components/enm/EnmManager";
import { type EnmLerngruppenAuswahlEintrag } from "@ui/components/enm/EnmManager";
import { EnmSpaltenManager } from "@ui/components/enm/EnmSpaltenManager";
import { EnmSperrManager } from "@ui/components/enm/EnmSperrManager";
import { Config, ConfigElement } from "@ui/utils/Config";


/**
 * Ein Interface, welches den allgemeinen reaktiven State der Anwendung beschreibt.
 */
interface RouteStateApp extends RouteStateInterface {

	// Die ENM-Daten, welche für den angemeldeten Lehrer-Benutzer über die API geladen werden
	daten: ENMv2Daten | null;

	// Der Manager für die ENM-Daten, welche für den angemeldeten Lehrer-Benutzer über die API geladen werden
	manager: EnmManager | null;

	// Die aktuelle Konfiguration aus der ENM-Server-Datenbank
	config: Config | null;

	// Die temporäre, nicht in der DB festgehaltene Konfiguration
	nonPersistentConfig: Config | null;

	// Die aktuell ausgewählte Ansicht, unterschieden nach Funktion
	auswahlAnsicht: ENMLehrerFunktion;

	// Die Optionen für das Select zur Ansichtsauswahl
	optionsAuswahlAnsicht: Set<ENMLehrerFunktion>;
}



/**
 * Diese Klasse enthält den Zustand der Applikation in Bezug auf das Routing
 * und den Daten, die in diesem Zusammenhang ggf. mithilfe der API und der
 * Konfiguration verwaltet werden.
 */
export class RouteDataApp extends RouteData<RouteStateApp> {
	private _ladeDatenInArbeit: { funktion: ENMLehrerFunktion; promise: Promise<void> } | null = null;
	private _ladeVersion = 0;

	// Die aktuell ausgewählten Lerngruppen bei den Ansichten für Leistungen und Teilleistungen (bei Mehrfachauswahl)
	protected _auswahlLerngruppen = shallowRef<Array<EnmLerngruppenAuswahlEintrag>>([]);

	// Die aktuell ausgewählte Lerngruppe bei den Ansichten für Leistungen und Teilleistungen (bei Einzelauswahl)
	protected _auswahlLerngruppe = shallowRef<EnmLerngruppenAuswahlEintrag | null>(null);

	// Die aktuell ausgewählten Klassen bei der Ansicht für die Klassenleitung (bei Mehrfachauswahl)
	protected _auswahlKlassen = shallowRef<Array<ENMv2Klasse>>([]);

	// Die aktuell ausgewählte Klasse bei der Ansicht für die Klassenleitung (bei Einzelauswahl)
	protected _auswahlKlasse = shallowRef<ENMv2Klasse | null>(null);

	/**
	 * Erstellt die neue Data Klasse für den Zustand der Applikation.
	 * Dabei wird die Default-Ansicht auf die Leistungsansicht gesetzt.
	 */
	public constructor() {
		super(<RouteStateApp>{
			view: routeLeistungen,
			daten: null,
			manager: null,
			managerSperrungen: null,
			config: null,
			nonPersistentConfig: null,
			auswahlAnsicht: ENMLehrerFunktion.FACHLEHRER,
			optionsAuswahlAnsicht: new Set<ENMLehrerFunktion>(),
		});
	}

	private initAuswahl(manager: EnmManager) {
		const lerngruppen = manager.mapLerngruppenAuswahl.values();
		this._auswahlLerngruppe.value = lerngruppen.isEmpty() ? null : lerngruppen.iterator().next();
		this._auswahlLerngruppen.value = [];
		const klassen = manager.listKlassenKlassenlehrer;
		this._auswahlKlasse.value = klassen.isEmpty() ? null : klassen.getFirst();
		this._auswahlKlassen.value = [];
	}

	private async ladeConfig(): Promise<Config> {
		// Laden der Konfiguration
		const cfg = await authStateImpl.api.getClientConfig();
		const mapUser = new Map<string, string>();
		for (const c of cfg.user) {
			mapUser.set(c.key, c.value);
		}
		const mapGlobal = new Map<string, string>();
		for (const c of cfg.global) {
			mapGlobal.set(c.key, c.value);
		}
		// Persistente Config mit den geladenen Daten anlegen
		const config = new Config(async (key: string, value: string): Promise<void> => {
			// Schreiben der globalen Konfiguration
			throw new DeveloperNotificationException("Die Anwendung unterstützt kein Schreiben der globalen Konfiguration.");
		}, async (key: string, value: string): Promise<void> => {
			// Schreiben der benutzerspezifischen Konfiguration
			await authStateImpl.api.setClientConfigUserKey(value, key);
		});
		config.mapGlobal = mapGlobal;
		config.mapUser = mapUser;
		config.addElements([
			new ConfigElement("noteneingabe.gesperrt", "global", "[]"),
			new ConfigElement("table.columns", "global", "[]"),
			new ConfigElement("leistungen.table.columns", "user", "null"),
			new ConfigElement("teilleistungen.table.columns", "user", "null"),
			new ConfigElement("klassenleitung.table.columns", "user", "null"),
		]);
		return config;
	}

	private initNonPersistenConfig(): Config {
		const config = new Config(async (_, __) => {}, async (_, __) => { });
		config.mapGlobal = new Map<string, string>();
		config.mapUser = new Map<string, string>();
		return config;
	}

	/**
	 * Lädt die ENM-Daten und erzeugt den zugehörigen ENM-Manager
	 */
	public ladeDaten(funktion: ENMLehrerFunktion = this.auswahlAnsicht): Promise<void> {
		if ((this._ladeDatenInArbeit !== null) && (this._ladeDatenInArbeit.funktion === funktion)) {
			return this._ladeDatenInArbeit.promise;
		}
		const promise = this.ladeDatenImpl(funktion, ++this._ladeVersion);
		const laufend = { funktion, promise };
		this._ladeDatenInArbeit = laufend;
		const clearPending = () => {
			if (this._ladeDatenInArbeit === laufend) {
				this._ladeDatenInArbeit = null;
			}
		};
		void promise.then(clearPending, clearPending);
		return promise;
	}

	private async ladeDatenImpl(funktion: ENMLehrerFunktion, version: number): Promise<void> {
		try {
			const newState = <Partial<RouteStateApp>>{};

			// Lade die ENM-Daten vom Server...
			newState.daten = await authStateImpl.api.getLehrerENMDaten(funktion);
			if (version !== this._ladeVersion) {
				return;
			}

			// Laden der persistenten Konfiguration
			newState.config = this._state.value.config ?? await this.ladeConfig();
			if (version !== this._ladeVersion) {
				return;
			}
			newState.manager = new EnmManager(newState.daten, funktion);
			newState.manager.sperrungen = new EnmSperrManager(newState.config.getValue("noteneingabe.gesperrt"), funktion);
			newState.manager.spalten = new EnmSpaltenManager(newState.config.getValue("table.columns"));

			// Nicht-persistente Config leer anlegen
			newState.nonPersistentConfig = this.initNonPersistenConfig();

			// Initialisiere die Optionen für die Rollenauswahl
			newState.auswahlAnsicht = funktion;
			const options = new Set<ENMLehrerFunktion>();
			options.add(ENMLehrerFunktion.FACHLEHRER);
			for (const kl of newState.daten.klassen) {
				for (const l of kl.klassenlehrer) {
					if (l === newState.daten.lehrerID) {
						options.add(ENMLehrerFunktion.KLASSENLEITUNG);
						break;
					}
				}
				if (options.has(ENMLehrerFunktion.KLASSENLEITUNG)) {
					break;
				}
			}
			for (const abt of newState.daten.abteilungen) {
				if (abt.idAbteilungsleiter === newState.daten.lehrerID) {
					options.add(ENMLehrerFunktion.ABTEILUNGSLEITUNG);
					break;
				}
			}
			if ((newState.daten.idSchulleitung === newState.daten.lehrerID) || (newState.daten.idSchulleitungStv === newState.daten.lehrerID)) {
				options.add(ENMLehrerFunktion.SCHULLEITUNG);
			}
			newState.optionsAuswahlAnsicht = options;

			// Die Ansicht bleibt erhalten, da ein Wechsel der Lehrerfunktion die Daten ohne Routing neu lädt
			newState.view = this._state.value.view;
			this.setPatchedDefaultState(newState);

			// Initialisiere die Auswahlen
			this.initAuswahl(newState.manager);
		} catch (e) {
			if (version === this._ladeVersion && this._state.value.manager === null) {
				this.entferneDaten();
			}
			throw e;
		}
	}

	/**
	 * Entfernt die ENM-Daten und den zugehörigen ENM-Manager
	 */
	public entferneDaten() {
		this._ladeVersion++;
		this._ladeDatenInArbeit = null;
		this._auswahlKlassen.value = [];
		this._auswahlLerngruppen.value = [];
		this._auswahlKlasse.value = null;
		this._auswahlLerngruppe.value = null;
		this.setPatchedState({
			daten: null,
			manager: null,
			config: null,
			nonPersistentConfig: null,
			auswahlAnsicht: ENMLehrerFunktion.FACHLEHRER,
			optionsAuswahlAnsicht: new Set<ENMLehrerFunktion>(),
		});
	}

	/**
	 * Gibt das ENM-Datenobjekt zurück.
	 *
	 * @returns die ENM-Daten
	 */
	get daten(): ENMv2Daten {
		if (this._state.value.daten === null) {
			throw new DeveloperNotificationException("Es wurden noch keine ENM-Daten geladen - Ein Zugriff auf diese Methode darf daher zu diesem Zeitpunkt nicht erfolgen");
		}
		return this._state.value.daten;
	}

	/**
	 * Gibt den ENM-Manager zurück.
	 *
	 * @returns der ENM-Manager
	 */
	get manager(): EnmManager {
		if (this._state.value.manager === null) {
			throw new DeveloperNotificationException("Es wurden noch keine ENM-Daten geladen - Ein Zugriff auf diese Methode darf daher zu diesem Zeitpunkt nicht erfolgen");
		}
		return this._state.value.manager;
	}

	/**
	 * Gibt die persistente Konfiguration für den angemeldeten Benutzer zurück
	 *
	 * @returns die persistente Konfiguration
	 */
	get config(): Config {
		if (this._state.value.config === null) {
			throw new DeveloperNotificationException("Die persistente Konfiguration wurde noch nicht geladen - Ein Zugriff auf diese Methode darf daher zu diesem Zeitpunkt nicht erfolgen");
		}
		return this._state.value.config;
	}

	/**
	 * Gibt die nicht persistente Konfiguration für den angemeldeten Benutzer zurück
	 *
	 * @returns die nicht persistente Konfiguration
	 */
	get nonPersistentConfig(): Config {
		if (this._state.value.nonPersistentConfig === null) {
			throw new DeveloperNotificationException("Die nicht persistente Konfiguration wurde noch nicht erzeugt - Ein Zugriff auf diese Methode darf daher zu diesem Zeitpunkt nicht erfolgen");
		}
		return this._state.value.nonPersistentConfig;
	}

	/**
	 * Gibt die Schulform der Schule zurück.
	 *
	 * @returns die Schulform
	 */
	public get schulform(): Schulform {
		if (this.daten.schulform === null) {
			throw new DeveloperNotificationException("In den ENM-Daten ist keine Schulform eingetragen.");
		}
		const schulform = Schulform.data().getWertByKuerzel(this.daten.schulform);
		if (schulform === null) {
			throw new DeveloperNotificationException("In den ENM-Daten ist eine ungültige Schulform eingetragen.");
		}
		return schulform;
	}


	/**
	 * Gibt die Map mit den sichtbaren Spalten in der Klassenleitungs-Ansicht
	 * aus der benutzerspezifischen Konfiguration zurück.
	 *
	 * @return eine Map, welche vom Spalten-Kürzel auf einen boolean-Wert oder null abbildet
	 */
	get klassenleitungColumnsVisible(): Map<string, boolean | null> {
		const config = JSON.parse(this.config.getValue("klassenleitung.table.columns"));
		if (config === null) {
			return this.manager.spalten.mapSpaltenKlassenleitung;
		}
		return new Map<string, boolean | null>(config);
	}

	/**
	 * Setzt in der benutzerspezifischen Konfiguration die Map mit den sichtbaren Spalten in der Klassenleitungs-Ansicht.
	 *
	 * @param value   die Map, welche vom Spalten-Kürzel auf einen boolean-Wert oder null abbildet
	 */
	setKlassenleitungColumnsVisible = async (value: Map<string, boolean | null>) => {
		await this.config.setValue('klassenleitung.table.columns', JSON.stringify([...value]));
		this.commit();
	};

	/**
	 * Gibt die Map mit den sichtbaren Spalten in der Leistungs-Ansicht
	 * aus der benutzerspezifischen Konfiguration zurück.
	 *
	 * @return eine Map, welche vom Spalten-Kürzel auf einen boolean-Wert oder null abbildet
	 */
	get leistungenColumnsVisible(): Map<string, boolean | null> {
		const config = JSON.parse(this.config.getValue("leistungen.table.columns"));
		if (config === null) {
			return this.manager.spalten.mapSpaltenLeistungen;
		}
		return new Map<string, boolean | null>(config);
	}

	/**
	 * Setzt in der benutzerspezifischen Konfiguration die Map mit den sichtbaren Spalten in der Leistungs-Ansicht.
	 *
	 * @param value   die Map, welche vom Spalten-Kürzel auf einen boolean-Wert oder null abbildet
	 */
	setLeistungenColumnsVisible = async (value: Map<string, boolean | null>) => {
		await this.config.setValue('leistungen.table.columns', JSON.stringify([...value]));
		this.commit();
	};

	/**
	 * Gibt die Map mit den sichtbaren Spalten in der Teilleistungs-Ansicht
	 * aus der benutzerspezifischen Konfiguration zurück.
	 *
	 * @return eine Map, welche vom Spalten-Kürzel auf einen boolean-Wert oder null abbildet
	 */
	get teilleistungenColumnsVisible(): Map<string, boolean | null> {
		const config = JSON.parse(this.config.getValue("teilleistungen.table.columns"));
		if (config === null) {
			return this.manager.spalten.mapSpaltenTeilleistungen;
		}
		return new Map<string, boolean | null>(config);
	}

	/**
	 * Setzt in der benutzerspezifischen Konfiguration die Map mit den sichtbaren Spalten in der Teilleistungs-Ansicht.
	 *
	 * @param value   die Map, welche vom Spalten-Kürzel auf einen boolean-Wert oder null abbildet
	 */
	setTeilleistungenColumnsVisible = async (value: Map<string, boolean | null>) => {
		await this.config.setValue('teilleistungen.table.columns', JSON.stringify([...value]));
		this.commit();
	};

	/**
	 * Gibt die aktuelle Lerngruppen-Auswahl für die Ansicht der Leistungen und Teilleistungen zurück. (die Einzelauswahl)
	 *
	 * @returns die Lerngruppen-Auswahl
	 */
	get auswahlLerngruppe(): EnmLerngruppenAuswahlEintrag | null {
		return this._auswahlLerngruppe.value;
	}

	/**
	 * Gibt die aktuelle Lerngruppen-Auswahl für die Ansichten der Leistungen und Teilleistungen zurück.
	 * (die Einzelauswahl oder die Mehrfachauswahl)
	 *
	 * @returns die Lerngruppen-Auswahl
	 */
	get auswahlLerngruppen(): Array<EnmLerngruppenAuswahlEintrag> {
		if (this._auswahlLerngruppe.value === null) {
			return this._auswahlLerngruppen.value;
		}
		return [this._auswahlLerngruppe.value];
	}

	/**
	 * Gibt die aktuelle Lerngruppen-Auswahl für die Ansichten der Leistungen und Teilleistungen zurück. (nur die Mehrfachauswahl)
	 *
	 * @returns die Lerngruppen-Auswahl
	 */
	get auswahlLerngruppenNurMehrfachauswahl(): Array<EnmLerngruppenAuswahlEintrag> {
		return this._auswahlLerngruppen.value;
	}

	/**
	 * Setzt die Auswahl der Lerngruppe (bei Einzelauswahl)
	 *
	 * @param value   die neue Auswahl
	 */
	public setAuswahlLerngruppe = (value: EnmLerngruppenAuswahlEintrag | null) => {
		this._auswahlLerngruppe.value = value;
	};

	/**
	 * Setzt die Auswahl der Lerngruppen (bei Mehrfachauswahl)
	 *
	 * @param value   die neue Auswahl
	 */
	public setAuswahlLerngruppen = (value: Array<EnmLerngruppenAuswahlEintrag>) => {
		this._auswahlLerngruppen.value = value;
	};

	/**
	 * Gibt die aktuelle Klassen-Auswahl für die Ansicht der Klassenleitungen zurück. (die Einzelauswahl)
	 *
	 * @returns die Klassen-Auswahl
	 */
	get auswahlKlasse(): ENMv2Klasse | null {
		return this._auswahlKlasse.value;
	}

	/**
	 * Gibt die aktuelle Klassen-Auswahl für die Ansicht der Klassenleitungen zurück.
	 * (die Einzelauswahl oder die Mehrfachauswahl)
	 *
	 * @returns die Klassen-Auswahl
	 */
	get auswahlKlassen(): Array<ENMv2Klasse> {
		if (this._auswahlKlasse.value === null) {
			return this._auswahlKlassen.value;
		}
		return [this._auswahlKlasse.value];
	}

	/**
	 * Gibt die aktuelle Klassen-Auswahl für die Ansicht der Klassenleitungen zurück. (nur die Mehrfachauswahl)
	 *
	 * @returns die Klassen-Auswahl
	 */
	get auswahlKlassenNurMehrfachauswahl(): Array<ENMv2Klasse> {
		return this._auswahlKlassen.value;
	}

	/**
	 * Setzt die Auswahl der Klasse (bei Einzelauswahl)
	 *
	 * @param value   die neue Auswahl
	 */
	public setAuswahlKlasse = (value: ENMv2Klasse | null) => {
		this._auswahlKlasse.value = value;
	};

	/**
	 * Setzt die Auswahl der Klassen (bei Mehrfachauswahl)
	 *
	 * @param value   die neue Auswahl
	 */
	public setAuswahlKlassen = (value: Array<ENMv2Klasse>) => {
		this._auswahlKlassen.value = value;
	};


	/**
	 * Patch-Methode für ENM-Leistungsdaten.
	 *
	 * @param data    die ursprünglichen Daten
	 * @param patch   die Daten des Patches
	 */
	public patchLeistung = async (data: ENMv2Leistung, patch: Partial<ENMv2Leistung>): Promise<void> => {
		patch.id = data.id;
		await authStateImpl.api.patchENMLeistung(patch);
		Object.assign(data, patch);
		this.commit();
	};

	/**
	 * Patch-Methode für ENM-Teilleistungen.
	 *
	 * @param data    die ursprünglichen Daten
	 * @param patch   die Daten des Patches
	 */
	public patchTeilleistung = async (data: ENMv2Teilleistung, patch: Partial<ENMv2Teilleistung>): Promise<void> => {
		patch.id = data.id;
		await authStateImpl.api.patchENMTeilleistung(patch);
		Object.assign(data, patch);
		this.commit();
	};

	/**
	 * Patch-Methode für ENM-Bemerkungen.
	 *
	 * @param id      die gültige Schüler-ID
	 * @param data    die ursprünglichen Daten
	 * @param patch   die Daten des Patches
	 */
	public patchBemerkungen = async (id: number, data: ENMv2LeistungBemerkungen, patch: Partial<ENMv2LeistungBemerkungen>): Promise<void> => {
		await authStateImpl.api.patchENMSchuelerBemerkungen(id, patch);
		Object.assign(data, patch);
		this.commit();
	};

	/**
	 * Patch-Methode für ENM-Lernabschnitt.
	 *
	 * @param data    die ursprünglichen Daten
	 * @param patch   die Daten des Patches
	 */
	public patchLernabschnitt = async (data: ENMv2Lernabschnitt, patch: Partial<ENMv2Lernabschnitt>): Promise<void> => {
		patch.id = data.id;
		await authStateImpl.api.patchENMSchuelerLernabschnitt(patch);
		Object.assign(data, patch);
		this.commit();
	};

	/**
	 * Passt die übergebenen Ankreuzkompetenzen an.
	 *
	 * @param data    die ursprünglichen Daten
	 * @param patch   der Patch für die Ankreuzkompetenzen
	 */
	public patchAnkreuzkompetenz = async (data: ENMv2SchuelerAnkreuzkompetenz, patch: Partial<ENMv2SchuelerAnkreuzkompetenz>): Promise<void> => {
		patch.id = data.id;
		console.log(patch, 'für ID', data.id);
		await authStateImpl.api.patchENMSchuelerAnkreuzkompetenzen(patch);
		Object.assign(data, patch);
		this.commit();
	};


	public async setAnsicht(auswahlAnsicht: ENMLehrerFunktion): Promise<void> {
		if (this.auswahlAnsicht === auswahlAnsicht) {
			return;
		}
		await this.ladeDaten(auswahlAnsicht);
	}

	/** Lädt den Datenumfang der aktuellen Leitungsansicht für die schreibgeschützte Notenübersicht. */
	public async ladeManagerNotenuebersicht(): Promise<EnmManager> {
		let funktion = this.auswahlAnsicht;
		if (funktion === ENMLehrerFunktion.FACHLEHRER) {
			const ladeDatenInArbeit = this._ladeDatenInArbeit;
			if ((ladeDatenInArbeit !== null) && (ladeDatenInArbeit.funktion === funktion)) {
				await ladeDatenInArbeit.promise;
			}
			return this.manager;
		}
		if ((funktion !== ENMLehrerFunktion.KLASSENLEITUNG) && (funktion !== ENMLehrerFunktion.ABTEILUNGSLEITUNG)) {
			funktion = this.optionsAuswahlAnsicht.has(ENMLehrerFunktion.KLASSENLEITUNG)
				? ENMLehrerFunktion.KLASSENLEITUNG
				: ENMLehrerFunktion.ABTEILUNGSLEITUNG;
		}
		if (this.manager.lehrerFunktion === funktion) {
			return this.manager;
		}
		const ladeDatenInArbeit = this._ladeDatenInArbeit;
		if ((ladeDatenInArbeit !== null) && (ladeDatenInArbeit.funktion === funktion)) {
			await ladeDatenInArbeit.promise;
			if (this.manager.lehrerFunktion === funktion) {
				return this.manager;
			}
		}
		const daten = await authStateImpl.api.getLehrerENMDaten(funktion);
		return new EnmManager(daten, funktion);
	}

	public get optionsAuswahlAnsicht(): Set<ENMLehrerFunktion> {
		return this._state.value.optionsAuswahlAnsicht;
	}

	public get auswahlAnsicht(): ENMLehrerFunktion {
		return this._state.value.auswahlAnsicht;
	}

}
