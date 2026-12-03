import type { ApiFile } from "@core/api/BaseApi";
import { AbiturdatenManager } from "@core/core/abschluss/gost/AbiturdatenManager";
import { GostBelegpruefungErgebnis } from "@core/core/abschluss/gost/GostBelegpruefungErgebnis";
import { GostBelegpruefungsArt } from "@core/core/abschluss/gost/GostBelegpruefungsArt";
import { HashMap2D } from "@core/core/adt/map/HashMap2D";
import type { Abiturdaten } from "@core/core/data/gost/Abiturdaten";
import type { GostBeratungslehrer } from "@core/core/data/gost/GostBeratungslehrer";
import type { GostBlockungListeneintrag } from "@core/core/data/gost/GostBlockungListeneintrag";
import type { GostBlockungsergebnis } from "@core/core/data/gost/GostBlockungsergebnis";
import { GostJahrgang } from "@core/core/data/gost/GostJahrgang";
import { GostJahrgangsdaten } from "@core/core/data/gost/GostJahrgangsdaten";
import { GostLaufbahnplanungBeratungsdaten } from "@core/core/data/gost/GostLaufbahnplanungBeratungsdaten";
import type { GostSchuelerFachwahl } from "@core/core/data/gost/GostSchuelerFachwahl";
import { GostSchuelerGKLWahl } from "@core/core/data/gost/GostSchuelerGKLWahl";
import { GostSchuelerWiederholung } from "@core/core/data/gost/GostSchuelerWiederholung";
import type { GostZulassungSimulation } from "@core/core/data/gost/GostZulassungSimulation";
import type { GostLaufbahnplanungExportV2 } from "@core/core/data/gost/laufbahnplanung/v2/GostLaufbahnplanungExportV2";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { UserNotificationException } from "@core/core/exceptions/UserNotificationException";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { BenutzerTyp } from "@core/core/types/benutzer/BenutzerTyp";
import { GostHalbjahr } from "@core/core/types/gost/GostHalbjahr";
import { GostFaecherManager } from "@core/core/utils/gost/GostFaecherManager";
import { GostLaufbahnplanungGKLKlausurvorgabe } from "@core/core/utils/gost/GostLaufbahnplanungGKLKlausurvorgabe";
import { ArrayList } from "@core/java/util/ArrayList";
import { HashMap } from "@core/java/util/HashMap";
import type { JavaMap } from "@core/java/util/JavaMap";
import type { List } from "@core/java/util/List";
import { useApiStatusState } from "@ui/states/ApiStatusState";
import type { GostBelegpruefungsModus, GostLaufbahnplanungState } from "@ui/states/GostLaufbahnplanungState";
import { StateManager } from "@ui/ui/StateManager";

import { api } from "~/router/Api";
import { RouteManager } from "~/router/RouteManager";
import { RouteNode } from "~/router/RouteNode";

import { benutzerStateImpl } from "./BenutzerStateImpl";
import { configStateImpl } from "./ConfigStateImpl";
import { serverStateImpl } from "./ServerStateImpl";


interface GostLaufbahnplanungReactiveState {
	mode: 'schueler' | 'abiturjahrgang' | undefined;
	auswahlSchueler: SchuelerListeEintrag | undefined;
	auswahlAbiturjahrgang: number | undefined;
	abiturdaten: Abiturdaten | undefined;
	abiturdatenManager: AbiturdatenManager | undefined;
	faecherManager: GostFaecherManager;
	gostBelegpruefungErgebnis: GostBelegpruefungErgebnis;
	gostJahrgang: GostJahrgang;
	gostJahrgangsdaten: GostJahrgangsdaten;
	gostLaufbahnBeratungsdaten: GostLaufbahnplanungBeratungsdaten;
	mapKlausurvorgaben: JavaMap<number, GostLaufbahnplanungGKLKlausurvorgabe>;
	gklMoeglich: HashMap2D<number, GostHalbjahr, List<GostLaufbahnplanungGKLKlausurvorgabe>>,
	gklWahlen: GostSchuelerGKLWahl,
	wiederholung: GostSchuelerWiederholung;
	aktuellePlanung: boolean;
	listeLehrer: List<LehrerListeEintrag>;
	mapLehrer: Map<number, LehrerListeEintrag>;
	zwischenspeicher: GostLaufbahnplanungExportV2 | undefined;
}

/**
 * Der Zustand der Laufbahnplanung der Gymnasialen Oberstufe
 */
export class GostLaufbahnplanungStateImpl extends StateManager<GostLaufbahnplanungReactiveState> implements GostLaufbahnplanungState {

	public constructor() {
		super({
			mode: undefined,
			auswahlSchueler: undefined,
			auswahlAbiturjahrgang: undefined,
			abiturdaten: undefined,
			abiturdatenManager: undefined,
			faecherManager: new GostFaecherManager(-1),
			gostBelegpruefungErgebnis: new GostBelegpruefungErgebnis(),
			gostJahrgang: new GostJahrgang(),
			gostJahrgangsdaten: new GostJahrgangsdaten(),
			gostLaufbahnBeratungsdaten: new GostLaufbahnplanungBeratungsdaten(),
			mapKlausurvorgaben: new HashMap<number, GostLaufbahnplanungGKLKlausurvorgabe>(),
			gklMoeglich: new HashMap2D<number, GostHalbjahr, List<GostLaufbahnplanungGKLKlausurvorgabe>>(),
			gklWahlen: new GostSchuelerGKLWahl(),
			wiederholung: new GostSchuelerWiederholung(),
			aktuellePlanung: false,
			listeLehrer: new ArrayList<LehrerListeEintrag>(),
			mapLehrer: new Map<number, LehrerListeEintrag>(),
			zwischenspeicher: undefined,
		});
	}


	public async clear() {
		this.setPatchedDefaultState({});
	}

	public get valid(): boolean {
		return (this.mode !== undefined) && (this._state.value.abiturdatenManager !== undefined)
			&& (((this.mode === 'schueler') && (this._state.value.auswahlSchueler !== undefined))
				|| ((this.mode === 'abiturjahrgang') && (this._state.value.auswahlAbiturjahrgang !== undefined)));
	}

	public get mode(): 'schueler' | 'abiturjahrgang' | undefined {
		return this._state.value.mode;
	}

	public get schueler(): SchuelerListeEintrag {
		if (this.mode !== 'schueler') {
			throw new DeveloperNotificationException("Die Laufbahnplanung wurde für die Vorlagen bezüglich der Abiturjahrgänge initialisiert. Es stehen keine Schüler-spezifischen Informationen zur Verfügung.");
		}
		if (this._state.value.auswahlSchueler === undefined) {
			throw new DeveloperNotificationException("Unerwarteter Fehler: Schülerauswahl nicht festgelegt, es können keine Informationen zur Laufbahnplanung abgerufen oder eingegeben werden.");
		}
		return this._state.value.auswahlSchueler;
	}

	public get schuelerOrNull(): SchuelerListeEintrag | null {
		return this._state.value.auswahlSchueler ?? null;
	}

	private get auswahlAbiturjahrgang(): number {
		if (this._state.value.auswahlAbiturjahrgang === undefined) {
			throw new DeveloperNotificationException("Unerwarteter Fehler: Abiturjahrgang nicht initialisiert");
		}
		return this._state.value.auswahlAbiturjahrgang;
	}

	public get id(): number | undefined {
		const { typ, typID } = benutzerStateImpl.benutzerdaten;
		return BenutzerTyp.getByID(typ) === BenutzerTyp.LEHRER ? typID : undefined;
	}

	public get listeLehrer(): List<LehrerListeEintrag> {
		return this._state.value.listeLehrer;
	}

	public get mapLehrer(): Map<number, LehrerListeEintrag> {
		return this._state.value.mapLehrer;
	}

	public get gostJahrgangsdaten(): GostJahrgangsdaten {
		return this._state.value.gostJahrgangsdaten;
	}

	public get beratungslehrer(): List<GostBeratungslehrer> {
		return new ArrayList(this._state.value.gostJahrgangsdaten.beratungslehrer);
	}

	public get gostLaufbahnBeratungsdaten(): GostLaufbahnplanungBeratungsdaten {
		return this._state.value.gostLaufbahnBeratungsdaten;
	}

	public get gostBelegpruefungErgebnis(): GostBelegpruefungErgebnis {
		return this._state.value.gostBelegpruefungErgebnis;
	}

	public get abiturdatenManager(): AbiturdatenManager {
		if (this._state.value.abiturdatenManager === undefined) {
			throw new DeveloperNotificationException("Unerwarteter Fehler: Abiturdaten-Manager nicht initialisiert");
		}
		return this._state.value.abiturdatenManager;
	}

	public get gostBelegpruefungsArt(): GostBelegpruefungsModus {
		const s = configStateImpl.config.getValue("app.gost.belegpruefungsart");
		if ((s === 'ef1') || (s === 'gesamt') || (s === 'auto')) {
			return s;
		}
		void configStateImpl.config.setValue("app.gost.belegpruefungsart", 'auto');
		throw new DeveloperNotificationException("Es wurde eine fehlerhafte Belegpruefungsart als Standardauswahl hinterlegt");
	}

	public async setGostBelegpruefungsArt(gostBelegpruefungsArt: GostBelegpruefungsModus) {
		await configStateImpl.config.setValue("app.gost.belegpruefungsart", gostBelegpruefungsArt);
		await this.setGostBelegpruefungErgebnis();
	}

	public async exportLaufbahnplanung(): Promise<ApiFile> {
		if (this.mode !== 'schueler') {
			throw new DeveloperNotificationException("Der Export von Schüler-Laufbahnplanungen steht nur in der Schüleransicht zur Verfügung.");
		}
		if (this.aktuellePlanung) {
			return await api.server.exportGostSchuelerLaufbahnplanungAktuellePlanung(api.schema, this.schueler.id);
		}
		return await api.server.exportGostSchuelerLaufbahnplanung(api.schema, this.schueler.id);
	}


	public async importLaufbahnplanung(data: FormData): Promise<void> {
		await useApiStatusState().call(async () => {
			if (this.mode !== 'schueler') {
				throw new DeveloperNotificationException("Der Import von Schüler-Laufbahnplanungen steht nur in der Schüleransicht zur Verfügung.");
			}
			if (!(await this.pruefeWiederholungVorAenderung())) {
				return;
			}
			if (this.aktuellePlanung) {
				await api.server.importGostSchuelerLaufbahnplanungAktuellePlanung(data, api.schema, this.schueler.id);
			} else {
				await api.server.importGostSchuelerLaufbahnplanung(data, api.schema, this.schueler.id);
			}
			const abiturdaten = await this.getAbiturdatenSchueler(this.schueler.id, this.aktuellePlanung);
			const gklWahlen = await this.getGKLWahlenSchueler(this.schueler.id, this.aktuellePlanung);
			const abiturdatenManager = this.createAbiturdatenmanager(abiturdaten);
			if (abiturdatenManager === undefined) {
				return;
			}
			if (abiturdatenManager.istAbi2030()) {
				abiturdatenManager.pruefeGKL(gklWahlen, this._state.value.mapKlausurvorgaben);
			}
			const gostBelegpruefungErgebnis = abiturdatenManager.getBelegpruefungErgebnis();
			this.setPatchedState({ abiturdaten, gklWahlen, abiturdatenManager, gostBelegpruefungErgebnis });
		});
	}


	public async setWahl(idFach: number, wahl: GostSchuelerFachwahl) {
		let abiturdaten;
		if (this.mode === 'schueler') {
			if (!(await this.pruefeWiederholungVorAenderung())) {
				return;
			}
			if (this.aktuellePlanung) {
				await api.server.patchGostSchuelerFachwahlAktuellePlanung(wahl, api.schema, this.schueler.id, idFach);
			} else {
				await api.server.patchGostSchuelerFachwahl(wahl, api.schema, this.schueler.id, idFach);
			}
			abiturdaten = await this.getAbiturdatenSchueler(this.schueler.id, this.aktuellePlanung);
		} else if (this.mode === 'abiturjahrgang') {
			await api.server.patchGostAbiturjahrgangFachwahl(wahl, api.schema, this.auswahlAbiturjahrgang, idFach);
			abiturdaten = await api.server.getGostAbiturjahrgangLaufbahnplanung(api.schema, this.auswahlAbiturjahrgang);
		}
		this._state.value.abiturdaten = abiturdaten;
		await this.setGostBelegpruefungErgebnis();
	}


	public getKlausurvorgabe(id: number | null): GostLaufbahnplanungGKLKlausurvorgabe | null {
		if (id === null) {
			return null;
		}
		return this._state.value.mapKlausurvorgaben.get(id);
	}


	public istGKLMoeglich(idFach: number, halbjahr: GostHalbjahr): List<GostLaufbahnplanungGKLKlausurvorgabe> {
		return this._state.value.gklMoeglich.getOrException(idFach, halbjahr);
	}


	private pruefeGKLWahl(idVorgabe: number | null, idFach: number, halbjahr: GostHalbjahr): boolean {
		if (idVorgabe === null) {
			return false;
		}
		const vorgabe = this.getKlausurvorgabe(idVorgabe);
		if ((vorgabe !== null) && (vorgabe.getFach().id === idFach) && (vorgabe.getHalbjahr() === halbjahr)) {
			return true;
		}
		return false;
	}


	public istGKLGewaehlt(idFach: number, halbjahr: GostHalbjahr): boolean {
		const result = ((halbjahr.istEinfuehrungsphase()
				&& (this.pruefeGKLWahl(this.gklWahlen.idKlausurvorgabeEF_Sprachen, idFach, halbjahr)
					|| this.pruefeGKLWahl(this.gklWahlen.idKlausurvorgabeEF_GW, idFach, halbjahr)
					|| this.pruefeGKLWahl(this.gklWahlen.idKlausurvorgabeEF_NW, idFach, halbjahr)))
			|| (halbjahr.istQualifikationsphase()
				&& (this.pruefeGKLWahl(this.gklWahlen.idKlausurvorgabeQ_Sprachen, idFach, halbjahr)
					|| this.pruefeGKLWahl(this.gklWahlen.idKlausurvorgabeQ_GW, idFach, halbjahr)
					|| this.pruefeGKLWahl(this.gklWahlen.idKlausurvorgabeQ_NW, idFach, halbjahr))));
		return result;
	}


	public get gklWahlen(): GostSchuelerGKLWahl {
		return this._state.value.gklWahlen;
	}


	public async patchGKLWahlen(patch: Partial<GostSchuelerGKLWahl>) {
		const gklWahlen = Object.assign(new GostSchuelerGKLWahl(), this._state.value.gklWahlen, patch);
		if (!(await this.pruefeWiederholungVorAenderung())) {
			return;
		}
		if (this.aktuellePlanung) {
			await api.server.putGostSchuelerGKLWahlAktuellePlanung(gklWahlen, api.schema);
		} else {
			await api.server.putGostSchuelerGKLWahl(gklWahlen, api.schema);
		}
		this._state.value.gklWahlen = gklWahlen;
		await this.setGostBelegpruefungErgebnis();
	}


	public async patchBeratungsdaten(data: Partial<GostLaufbahnplanungBeratungsdaten>) {
		if (this.mode !== 'schueler') {
			throw new DeveloperNotificationException("Anpassungen an Beratungsdaten sind nur in der Schüleransicht möglich.");
		}
		await api.server.patchGostSchuelerLaufbahnplanungBeratungsdaten(data, api.schema, this.schueler.id);
		const gostLaufbahnBeratungsdaten = this.gostLaufbahnBeratungsdaten;
		this.setPatchedState({ gostLaufbahnBeratungsdaten: Object.assign(gostLaufbahnBeratungsdaten, data) });
	}


	public get hatZulassungSimulation(): boolean {
		return serverStateImpl.hasDev;
	}


	public async getZulassungSimulation(): Promise<GostZulassungSimulation> {
		if (this.aktuellePlanung) {
			return await api.server.getGostSchuelerZulassungSimulationAktuellePlanung(api.schema, this.schueler.id);
		}
		return await api.server.getGostSchuelerZulassungSimulation(api.schema, this.schueler.id);
	}


	public async setZulassungSimulation(simulation: GostZulassungSimulation) {
		if (!(await this.pruefeWiederholungVorAenderung())) {
			return;
		}
		if (this.aktuellePlanung) {
			await api.server.putGostSchuelerZulassungSimulationAktuellePlanung(simulation, api.schema, this.schueler.id);
		} else {
			await api.server.putGostSchuelerZulassungSimulation(simulation, api.schema, this.schueler.id);
		}
	}


	public get wiederholung(): GostSchuelerWiederholung {
		return this._state.value.wiederholung;
	}


	public get lernabschnittImWiederholungsjahrgang(): boolean {
		return GostLaufbahnplanungStateImpl.istLernabschnittImWiederholungsjahrgang(this._state.value.wiederholung);
	}


	/**
	 * Prüft, ob eine Wiederholung besteht und der aktuelle Lernabschnitt schon zu ihrem Jahrgang gehört. Der Vergleich ohne
	 * Wiederholung ergäbe sonst bei zwei fehlenden Jahrgängen ebenfalls true.
	 *
	 * @param wiederholung   die Wiederholung
	 *
	 * @returns true, wenn der Lernabschnitt zum Jahrgang der Wiederholung gehört
	 */
	private static istLernabschnittImWiederholungsjahrgang(wiederholung: GostSchuelerWiederholung): boolean {
		return (wiederholung.abiturjahr !== null) && (wiederholung.abiturjahrLernabschnitt === wiederholung.abiturjahr);
	}


	/**
	 * Prüft vor einer Änderung an der Planung einer Wiederholung, ob sie noch gilt. Ist sie inzwischen verworfen, schreibt der Server
	 * die Änderung sonst in die Laufbahnplanung des bisherigen Jahrgangs. Ist die Wiederholung inzwischen übernommen, bleibt die Änderung
	 * erlaubt. Ihre Planung ist dann die normale Laufbahnplanung, und die Änderung landet dort, wo der Benutzer sie erwartet.
	 * Wechselt während der Abfrage die Auswahl, entfällt die Änderung, damit sie nicht beim neu gewählten Schüler landet.
	 *
	 * @returns false, wenn inzwischen ein anderer Schüler oder die andere Planung gewählt ist
	 */
	private async pruefeWiederholungVorAenderung(): Promise<boolean> {
		const abiturjahr = this._state.value.wiederholung.abiturjahr;
		if ((this.mode !== 'schueler') || this.aktuellePlanung || (abiturjahr === null)) {
			return true;
		}
		const idSchueler = this.schueler.id;
		const wiederholung = await api.server.getGostSchuelerWiederholung(api.schema, idSchueler);
		if ((this._state.value.auswahlSchueler?.id !== idSchueler) || this._state.value.aktuellePlanung) {
			return false;
		}
		const besteht = (wiederholung.abiturjahr === abiturjahr) && !wiederholung.wechselEntfaellt;
		const uebernommen = (wiederholung.abiturjahr === null) && (wiederholung.abiturjahrLernabschnitt === abiturjahr);
		if (!besteht && !uebernommen) {
			throw new UserNotificationException("Für den Schüler besteht keine Wiederholung mehr. Bitte die Laufbahnplanung neu laden.");
		}
		return true;
	}


	public get aktuellePlanung(): boolean {
		return this._state.value.aktuellePlanung;
	}


	public async setAktuellePlanung(aktuellePlanung: boolean) {
		await useApiStatusState().call(async (): Promise<void> => {
			if (this.mode !== 'schueler') {
				throw new DeveloperNotificationException("Die aktuelle Planung kann nur in der Schüleransicht gewählt werden.");
			}
			if (aktuellePlanung === this.aktuellePlanung) {
				return;
			}
			await this.ladeSchuelerDatenIntern(this.schueler, aktuellePlanung);
		});
	}


	private async getAbiturdatenSchueler(idSchueler: number, aktuellePlanung: boolean): Promise<Abiturdaten> {
		if (aktuellePlanung) {
			return await api.server.getGostSchuelerLaufbahnplanungAktuellePlanung(api.schema, idSchueler);
		}
		return await api.server.getGostSchuelerLaufbahnplanung(api.schema, idSchueler);
	}


	private async getGKLWahlenSchueler(idSchueler: number, aktuellePlanung: boolean): Promise<GostSchuelerGKLWahl> {
		if (aktuellePlanung) {
			return await api.server.getGostSchuelerGKLWahlAktuellePlanung(api.schema, idSchueler);
		}
		return await api.server.getGostSchuelerGKLWahl(api.schema, idSchueler);
	}


	public async erstelleWiederholung() {
		await useApiStatusState().call(async (): Promise<void> => {
			if (this.mode !== 'schueler') {
				throw new DeveloperNotificationException("Eine Wiederholung im folgenden Abiturjahrgang kann nur in der Schüleransicht angelegt werden.");
			}
			const schueler = this.schueler;
			await api.server.createGostSchuelerWiederholung(api.schema, schueler.id);
			await this.ladeSchuelerDatenIntern(schueler, false);
		});
	}


	public async entferneWiederholung() {
		await useApiStatusState().call(async (): Promise<void> => {
			if (this.mode !== 'schueler') {
				throw new DeveloperNotificationException("Eine Wiederholung im folgenden Abiturjahrgang kann nur in der Schüleransicht entfernt werden.");
			}
			const schueler = this.schueler;
			const wiederholung = await api.server.deleteGostSchuelerWiederholung(api.schema, schueler.id);
			await this.ladeNachWechsel(schueler, wiederholung);
		});
	}


	/**
	 * Prüft, ob der Benutzer die Laufbahnplanung des angegebenen Abiturjahrgangs bearbeiten darf.
	 *
	 * @param abiturjahr   der Abiturjahrgang oder null, wenn er nicht bestimmt werden kann
	 *
	 * @return true, wenn die Kompetenz vorliegt
	 */
	private hatKompetenzLaufbahnplanung(abiturjahr: number | null): boolean {
		return benutzerStateImpl.benutzerHatKompetenz(BenutzerKompetenz.OBERSTUFE_LAUFBAHNPLANUNG_ALLGEMEIN)
			|| (benutzerStateImpl.benutzerHatKompetenz(BenutzerKompetenz.OBERSTUFE_LAUFBAHNPLANUNG_FUNKTIONSBEZOGEN)
				&& (abiturjahr !== null) && benutzerStateImpl.kompetenzenAbiturjahrgaenge.has(abiturjahr));
	}


	/**
	 * Lädt die Laufbahnplanung nach dem Entfernen einer Wiederholung neu. Der Schüler gehört danach nur noch zum Jahrgang
	 * seines Lernabschnitts. Fehlt dafür die Kompetenz, wird die Laufbahnplanung verlassen, da der Server das Neuladen abweisen würde.
	 *
	 * @param schueler       der Schüler
	 * @param wiederholung   der Stand der Wiederholung nach dem Entfernen
	 */
	private async ladeNachWechsel(schueler: SchuelerListeEintrag, wiederholung: GostSchuelerWiederholung) {
		schueler.abiturjahrgangWiederholung = wiederholung.abiturjahr;
		if (this.hatKompetenzLaufbahnplanung(wiederholung.abiturjahrLernabschnitt)) {
			await this.ladeSchuelerDatenIntern(schueler, false);
			return;
		}
		this.setPatchedState({ wiederholung, aktuellePlanung: false });
		const route = RouteNode.getNodeByName("schueler")?.getRouteDefaultChild({ id: schueler.id });
		if (route !== undefined) {
			await RouteManager.doRoute(route);
		}
	}


	public get hatZwischenspeicher(): boolean {
		return (this.zwischenspeicher !== undefined);
	}


	public async saveLaufbahnplanung(): Promise<void> {
		if (this.mode !== 'schueler') {
			throw new DeveloperNotificationException("Das Zwischenspeichern der aktuellen Planungsdaten ist nur in der Schüleransicht möglich.");
		}
		const zwischenspeicher = this.aktuellePlanung
			? await api.server.exportGostSchuelerLaufbahnplanungsdatenAktuellePlanung(api.schema, this.schueler.id)
			: await api.server.exportGostSchuelerLaufbahnplanungsdaten(api.schema, this.schueler.id);
		this.setPatchedState({ zwischenspeicher });
	}

	public async restoreLaufbahnplanung(): Promise<void> {
		await useApiStatusState().call(async (): Promise<void> => {
			if (this.mode !== 'schueler') {
				throw new DeveloperNotificationException("Das Zwischenspeichern der aktuellen Planungsdaten ist nur in der Schüleransicht möglich.");
			}
			if (this._state.value.zwischenspeicher === undefined) {
				return;
			}
			if (!(await this.pruefeWiederholungVorAenderung())) {
				return;
			}
			if (this.aktuellePlanung) {
				await api.server.importGostSchuelerLaufbahnplanungsdatenV2AktuellePlanung(this._state.value.zwischenspeicher, api.schema, this.schueler.id);
			} else {
				await api.server.importGostSchuelerLaufbahnplanungsdatenV2(this._state.value.zwischenspeicher, api.schema, this.schueler.id);
			}
			const abiturdaten = await this.getAbiturdatenSchueler(this.schueler.id, this.aktuellePlanung);
			const abiturdatenManager = this.createAbiturdatenmanager(abiturdaten);
			if (abiturdatenManager === undefined) {
				return;
			}
			if (abiturdatenManager.istAbi2030()) {
				abiturdatenManager.pruefeGKL(this._state.value.gklWahlen, this._state.value.mapKlausurvorgaben);
			}
			const gostBelegpruefungErgebnis = abiturdatenManager.getBelegpruefungErgebnis();
			this.setPatchedState({ zwischenspeicher: undefined, abiturdaten, abiturdatenManager, gostBelegpruefungErgebnis });
		});
	}

	public async resetFachwahlen(forceDelete: boolean) {
		await useApiStatusState().call(async () => {
			if (this.mode === 'schueler') {
				if (!(await this.pruefeWiederholungVorAenderung())) {
					return;
				}
				if (forceDelete && this.aktuellePlanung) {
					await api.server.deleteGostSchuelerFachwahlenAktuellePlanung(api.schema, this.schueler.id);
				} else if (forceDelete) {
					await api.server.deleteGostSchuelerFachwahlen(api.schema, this.schueler.id);
				} else if (this.aktuellePlanung) {
					await api.server.resetGostSchuelerFachwahlenAktuellePlanung(api.schema, this.schueler.id);
				} else {
					await api.server.resetGostSchuelerFachwahlen(api.schema, this.schueler.id);
				}
				const abiturdaten = await this.getAbiturdatenSchueler(this.schueler.id, this.aktuellePlanung);
				this._state.value.abiturdaten = abiturdaten;
				const gklWahlen = await this.getGKLWahlenSchueler(this.schueler.id, this.aktuellePlanung);
				this._state.value.gklWahlen = gklWahlen;
				await this.setGostBelegpruefungErgebnis();
			} else if (this.mode === 'abiturjahrgang') {
				await api.server.resetGostAbiturjahrgangFachwahlen(api.schema, this.auswahlAbiturjahrgang);
				const abiturdaten = await api.server.getGostAbiturjahrgangLaufbahnplanung(api.schema, this.auswahlAbiturjahrgang);
				this._state.value.abiturdaten = abiturdaten;
				await this.setGostBelegpruefungErgebnis();
			}
		});
	}

	private async gotoKursplanungMode(halbjahr: GostHalbjahr, idschueler: number | null): Promise<void> {
		// Bestimme die Liste der Blockungen
		const blockungsliste = await api.server.getGostAbiturjahrgangBlockungsliste(api.schema, this.gostJahrgangsdaten.abiturjahr, halbjahr.id);
		if (blockungsliste.isEmpty()) {
			return;
		}
		// Bestimme die aktive Blockung, falls gesetzt, sonst nehme das erste in der Liste
		let blockungseintrag: GostBlockungListeneintrag | undefined = undefined;
		for (const e of blockungsliste) {
			if (e.istAktiv) {
				blockungseintrag = e;
				break;
			}
		}
		blockungseintrag ??= blockungsliste.get(0);
		// Bestimme die Daten der Blockung mit der Ergebnisliste
		const blockungsdaten = await api.server.getGostBlockung(api.schema, blockungseintrag.id);
		if (blockungsdaten.ergebnisse.isEmpty()) {
			return;
		}
		// Bestimme das aktive Ergebnis, falls gesetzt, sonst nehme das erste in der Liste
		let ergebnis: GostBlockungsergebnis | undefined = undefined;
		for (const e of blockungsdaten.ergebnisse) {
			if (e.istAktiv) {
				ergebnis = e;
				break;
			}
		}
		ergebnis ??= blockungsdaten.ergebnisse.get(0);
		let route;
		if (idschueler === null) {
			route = RouteNode.getNodeByName("gost.kursplanung")!.getRoute({
				abiturjahr: this.gostJahrgangsdaten.abiturjahr,
				halbjahr: halbjahr.id,
				idblockung: blockungsdaten.id,
				idergebnis: ergebnis.id,
			});
		} else {
			route = RouteNode.getNodeByName("gost.kursplanung.schueler")!.getRoute({
				abiturjahr: this.gostJahrgangsdaten.abiturjahr,
				halbjahr: halbjahr.id,
				idblockung: blockungsdaten.id,
				idergebnis: ergebnis.id,
				idschueler,
			});
		}
		await RouteManager.doRoute(route);
	}

	public async gotoKursplanung(halbjahr: GostHalbjahr): Promise<void> {
		await useApiStatusState().call(async (): Promise<void> => {
			if (this.mode === 'schueler') {
				await this.gotoKursplanungMode(halbjahr, this.schueler.id);
			} else if (this.mode === 'abiturjahrgang') {
				await this.gotoKursplanungMode(halbjahr, null);
			}
		});
	}


	private createAbiturdatenmanager(daten?: Abiturdaten): AbiturdatenManager | undefined {
		const abiturdaten = daten || this._state.value.abiturdaten;
		if (abiturdaten === undefined) {
			return;
		}
		const art = this.gostBelegpruefungsArt;
		if (art === 'ef1') {
			return new AbiturdatenManager(abiturdaten, this._state.value.gostJahrgangsdaten, this._state.value.faecherManager, GostBelegpruefungsArt.EF1);
		}
		if (art === 'gesamt') {
			return new AbiturdatenManager(abiturdaten, this._state.value.gostJahrgangsdaten, this._state.value.faecherManager, GostBelegpruefungsArt.GESAMT);
		}
		const abiturdatenManager = new AbiturdatenManager(abiturdaten, this._state.value.gostJahrgangsdaten, this._state.value.faecherManager, GostBelegpruefungsArt.GESAMT);
		if (abiturdatenManager.pruefeBelegungExistiert(abiturdatenManager.getFachbelegungen(), GostHalbjahr.EF2, GostHalbjahr.Q11, GostHalbjahr.Q12, GostHalbjahr.Q21, GostHalbjahr.Q22)) {
			return abiturdatenManager;
		}
		return new AbiturdatenManager(abiturdaten, this._state.value.gostJahrgangsdaten, this._state.value.faecherManager, GostBelegpruefungsArt.EF1);
	}

	private async setGostBelegpruefungErgebnis() {
		const abiturdatenManager = this.createAbiturdatenmanager();
		if (abiturdatenManager === undefined) {
			return;
		}
		if (abiturdatenManager.istAbi2030()) {
			abiturdatenManager.pruefeGKL(this._state.value.gklWahlen, this._state.value.mapKlausurvorgaben);
		}
		const gostBelegpruefungErgebnis = abiturdatenManager.getBelegpruefungErgebnis();
		this.setPatchedState({ abiturdatenManager, gostBelegpruefungErgebnis });
	}

	public get zwischenspeicher(): GostLaufbahnplanungExportV2 | undefined {
		return this._state.value.zwischenspeicher;
	}

	public get faechermanager(): GostFaecherManager {
		return this._state.value.faecherManager;
	}

	public set faecherManager(faecherManager: GostFaecherManager | undefined) {
		this.setPatchedState({ faecherManager });
	}

	public async addBeratungslehrer(id: number) {
		if (this.mode !== 'abiturjahrgang') {
			throw new DeveloperNotificationException("Das Hinzufügen eines Beratungslehrers ist nur in der Ansicht der Laufbahnplanung für den Abiturjahrgang möglich.");
		}
		await useApiStatusState().call(async () => {
			const lehrer = await api.server.addGostAbiturjahrgangBeratungslehrer(id, api.schema, this.gostJahrgangsdaten.abiturjahr);
			this._state.value.gostJahrgangsdaten.beratungslehrer.add(lehrer);
			this.setPatchedState({ gostJahrgangsdaten: this._state.value.gostJahrgangsdaten });
		});
	}

	public async removeBeratungslehrer(eintraege: GostBeratungslehrer[]) {
		if (this.mode !== 'abiturjahrgang') {
			throw new DeveloperNotificationException("Das Entfernen eines Beratungslehrers ist nur in der Ansicht der Laufbahnplanung für den Abiturjahrgang möglich.");
		}
		await useApiStatusState().call(async () => {
			for (const eintrag of eintraege) {
				await api.server.removeGostAbiturjahrgangBeratungslehrer(eintrag.id, api.schema, this.gostJahrgangsdaten.abiturjahr);
				for (let i = 0; i < this.gostJahrgangsdaten.beratungslehrer.size() ; i++) {
					const b = this.gostJahrgangsdaten.beratungslehrer.get(i);
					if (b.id === eintrag.id) {
						this.gostJahrgangsdaten.beratungslehrer.removeElementAt(i);
					}
				}
			}
			this.setPatchedState({ gostJahrgangsdaten: this._state.value.gostJahrgangsdaten });
		});
	}


	private async ladeGKL(abiturjahr: number, faecherManager: GostFaecherManager): Promise<{
		gklMoeglich: HashMap2D<number, GostHalbjahr, List<GostLaufbahnplanungGKLKlausurvorgabe>>,
		mapKlausurvorgaben: JavaMap<number, GostLaufbahnplanungGKLKlausurvorgabe>
	}> {
		const vorgaben = await api.server.getGostKlausurenVorgabenJahrgang(api.schema, abiturjahr);

		const gklMoeglich = new HashMap2D<number, GostHalbjahr, List<GostLaufbahnplanungGKLKlausurvorgabe>>();
		for (const fach of faecherManager.faecher()) {
			for (const halbjahr of GostHalbjahr.values()) {
				gklMoeglich.put(fach.id, halbjahr, new ArrayList<GostLaufbahnplanungGKLKlausurvorgabe>());
			}
		}

		const mapKlausurvorgaben = new HashMap<number, GostLaufbahnplanungGKLKlausurvorgabe>();
		for (const vorgabe of vorgaben) {
			const halbjahr = GostHalbjahr.fromIDorException(vorgabe.halbjahr);
			const fach = faecherManager.get(vorgabe.idFach);
			if (fach === null) {
				continue;
			}
			const eintrag = new GostLaufbahnplanungGKLKlausurvorgabe(fach, halbjahr, vorgabe);
			mapKlausurvorgaben.put(vorgabe.id, eintrag);
			if ((!vorgabe.istGklMoeglich) || !gklMoeglich.containsKey1(vorgabe.idFach)) {
				continue;
			}
			gklMoeglich.getOrException(vorgabe.idFach, halbjahr).add(eintrag);
		}
		return { gklMoeglich, mapKlausurvorgaben };
	}


	public async ladeSchuelerDaten(auswahlSchueler: SchuelerListeEintrag | null) {
		if ((this._state.value.mode === 'schueler') && (auswahlSchueler === this._state.value.auswahlSchueler)) {
			return;
		}
		if (auswahlSchueler === null) {
			this.setPatchedDefaultState({});
		} else {
			await this.ladeSchuelerDatenIntern(auswahlSchueler, false);
		}
	}

	/**
	 * Lädt die Laufbahnplanung des Schülers. Die aktuelle Planung ist nur wählbar, solange eine Wiederholung besteht und der
	 * Wechsel nicht vollzogen ist, da der Server dessen Daten danach nicht mehr ändert.
	 *
	 * @param auswahlSchueler      der Schüler
	 * @param aktuellePlanung      true, wenn die aktuelle Laufbahnplanung statt der Planung der Wiederholung geladen wird
	 */
	private async ladeSchuelerDatenIntern(auswahlSchueler: SchuelerListeEintrag, aktuellePlanung: boolean) {
		const gostJahrgang = new GostJahrgang();
		gostJahrgang.jahrgang = auswahlSchueler.jahrgang;
		try {
			// Wiederholungen gibt es zunächst nur im Servermode DEV, sonst lehnt der Server die Abfrage ab
			let wiederholung = serverStateImpl.hasDev ? await api.server.getGostSchuelerWiederholung(api.schema, auswahlSchueler.id)
				: new GostSchuelerWiederholung();
			// Steht der Ausgang fest, wird die Wiederholung beim Öffnen abgeschlossen: bei vollzogenem Wechsel übernommen, bei entfallenem
			// verworfen. Der Benutzer braucht die Kompetenz für den Jahrgang, zu dem der Schüler danach gehört.
			const abschliessen = (wiederholung.wechselVollzogen && this.hatKompetenzLaufbahnplanung(wiederholung.abiturjahr))
				|| (wiederholung.wechselEntfaellt && this.hatKompetenzLaufbahnplanung(wiederholung.abiturjahrLernabschnitt));
			if (abschliessen) {
				wiederholung = await api.server.uebernehmeGostSchuelerWiederholung(api.schema, auswahlSchueler.id);
				auswahlSchueler.abiturjahrgangWiederholung = wiederholung.abiturjahr;
			}
			// Eine entfallene Wiederholung gilt für die Anzeige als nicht vorhanden, auch wenn der Benutzer sie mangels Kompetenz nicht verwerfen kann
			if (wiederholung.wechselEntfaellt) {
				const keineWiederholung = new GostSchuelerWiederholung();
				keineWiederholung.idSchueler = wiederholung.idSchueler;
				keineWiederholung.abiturjahrLernabschnitt = wiederholung.abiturjahrLernabschnitt;
				wiederholung = keineWiederholung;
				auswahlSchueler.abiturjahrgangWiederholung = null;
			}
			const aktuell = aktuellePlanung && (wiederholung.abiturjahr !== null) && !wiederholung.wechselVollzogen
				&& !GostLaufbahnplanungStateImpl.istLernabschnittImWiederholungsjahrgang(wiederholung);
			// Der Server liefert das Abiturjahr der Planung. Bei einer Wiederholung ist das außerhalb der aktuellen Planung der Jahrgang
			// der Wiederholung, nicht der aus der Schülerliste.
			const abiturdaten = await this.getAbiturdatenSchueler(auswahlSchueler.id, aktuell);
			gostJahrgang.abiturjahr = abiturdaten.abiturjahr;
			const gostJahrgangsdaten = await api.server.getGostAbiturjahrgang(api.schema, gostJahrgang.abiturjahr);
			const gostLaufbahnBeratungsdaten = await api.server.getGostSchuelerLaufbahnplanungBeratungsdaten(api.schema, auswahlSchueler.id);
			const listGostFaecher = await api.server.getGostAbiturjahrgangFaecher(api.schema, gostJahrgang.abiturjahr);
			const faecherManager = new GostFaecherManager(abiturdaten.schuljahrAbitur, listGostFaecher);
			const listFachkombinationen	= await api.server.getGostAbiturjahrgangFachkombinationen(api.schema, gostJahrgang.abiturjahr);
			faecherManager.addFachkombinationenAll(listFachkombinationen);
			const { gklMoeglich, mapKlausurvorgaben } = await this.ladeGKL(gostJahrgang.abiturjahr, faecherManager);
			const gklWahlen = await this.getGKLWahlenSchueler(auswahlSchueler.id, aktuell);
			const listeLehrer = await api.server.getLehrer(api.schema);
			const mapLehrer = new Map<number, LehrerListeEintrag>();
			for (const l of listeLehrer) {
				mapLehrer.set(l.id, l);
			}
			const mode = 'schueler';
			this.setPatchedState({ mode, auswahlSchueler, abiturdaten, gostJahrgang, gostJahrgangsdaten, gostLaufbahnBeratungsdaten, faecherManager,
				mapKlausurvorgaben, gklMoeglich, gklWahlen, wiederholung, aktuellePlanung: aktuell, listeLehrer, mapLehrer, zwischenspeicher: undefined });
			await this.setGostBelegpruefungErgebnis();
		} catch {
			throw new DeveloperNotificationException("Die Laufbahndaten konnten nicht eingeholt werden, sind für diesen Schüler Laufbahndaten möglich?");
		}
	}

	public async ladeAbijahrgangsDaten(auswahlAbiturjahrgang: number) {
		if ((this._state.value.mode === 'abiturjahrgang') && (auswahlAbiturjahrgang === this._state.value.auswahlAbiturjahrgang)) {
			return;
		} else {
			const gostJahrgang = new GostJahrgang();
			gostJahrgang.abiturjahr = auswahlAbiturjahrgang;
			gostJahrgang.jahrgang = GostHalbjahr.EF1.jahrgang; // Gehe bei der Vorlage von einer Planung ab EF.1 ohne vorhandene/vergangene Daten aus
			try {
				const abiturdaten = await api.server.getGostAbiturjahrgangLaufbahnplanung(api.schema, auswahlAbiturjahrgang);
				const gostJahrgangsdaten = await api.server.getGostAbiturjahrgang(api.schema, gostJahrgang.abiturjahr);
				const listGostFaecher = await api.server.getGostAbiturjahrgangFaecher(api.schema, gostJahrgang.abiturjahr);
				const faecherManager = new GostFaecherManager(gostJahrgang.abiturjahr - 1, listGostFaecher);
				const listFachkombinationen	= await api.server.getGostAbiturjahrgangFachkombinationen(api.schema, gostJahrgang.abiturjahr);
				faecherManager.addFachkombinationenAll(listFachkombinationen);
				const { gklMoeglich, mapKlausurvorgaben } = await this.ladeGKL(gostJahrgang.abiturjahr, faecherManager);
				const listeLehrer = await api.server.getLehrer(api.schema);
				const mapLehrer = new Map<number, LehrerListeEintrag>();
				for (const l of listeLehrer) {
					mapLehrer.set(l.id, l);
				}
				const mode = 'abiturjahrgang';
				this.setPatchedState({ mode, auswahlAbiturjahrgang, abiturdaten, gostJahrgang, gostJahrgangsdaten, faecherManager,
					mapKlausurvorgaben, gklMoeglich, listeLehrer, mapLehrer });
				await this.setGostBelegpruefungErgebnis();
			} catch {
				throw new DeveloperNotificationException("Die Laufbahndaten konnten nicht eingeholt werden, sind für diesen Abiturjahrgang Laufbahndaten möglich?");
			}
		}
	}

}

export const gostLaufbahnplanungStateImpl = new GostLaufbahnplanungStateImpl();
