
import { OpenApiError } from "@core/api/OpenApiError";
import type { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import type { KlassenDatenMinimal } from "@core/asd/data/klassen/KlassenDatenMinimal";
import type { KlassenListeEintrag } from "@core/asd/data/klassen/KlassenListeEintrag";
import type { Schueler } from "@core/asd/data/schueler/Schueler";
import type { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import type { KlassenStatistikGesamt } from "@core/asd/data/statistik/KlassenStatistikGesamt";
import { SchuelerStatus } from "@core/asd/types/schueler/SchuelerStatus";
import { Schulform } from "@core/asd/types/schule/Schulform";
import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { StundentafelTransferRequest } from "@core/core/data/jahrgang/StundentafelTransferRequest";
import type { StundentafelTransferResponse } from "@core/core/data/jahrgang/StundentafelTransferResponse";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import type { LongIdOperationResponse } from "@core/core/data/LongIdOperationResponse";
import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import type { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
import type { Teilstandort } from "@core/core/data/schule/Teilstandort";
import type { StundenplanListeEintrag } from "@core/core/data/stundenplan/StundenplanListeEintrag";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { JahrgaengeUtils } from "@core/core/utils/kataloge/jahrgaenge/JahrgaengeUtils";
import { LehrerUtils } from "@core/core/utils/lehrer/LehrerUtils";
import { SchuelerUtils } from "@core/core/utils/schueler/SchuelerUtils";
import { ArrayList } from "@core/java/util/ArrayList";
import { HashSet } from "@core/java/util/HashSet";
import type { JavaSet } from "@core/java/util/JavaSet";
import type { List } from "@core/java/util/List";
import { useAbschnittState } from "@ui/states/AbschnittState";
import { useSchuleState } from "@ui/states/SchuleState";
import { ListeMitAuswahl } from "@ui/ui/manager/ListeMitAuswahl";

import { AuswahlKatalog } from "../AuswahlKatalog";
import type { GenericAuswahlReactiveState } from "../GenericAuswahlStateImpl";
import { GenericAuswahlStateImpl } from "../GenericAuswahlStateImpl";
import { SchuelerStatusFilter } from "../SchuelerStatusFilter";
import { StundenplaeneListeState } from "../StundenplaeneListeState";
import { StundentafelnListeState } from "../StundentafelnListeState";
import { api } from "~/router/Api";
import { routeKlassen } from "~/router/apps/klassen/RouteKlassen";
import { routeLehrer } from "~/router/apps/lehrer/RouteLehrer";
import { routeSchueler } from "~/router/apps/schueler/RouteSchueler";
import { RouteManager } from "~/router/RouteManager";

import { comparatorKlassenListeEintrag, KlassenAuswahlFilter } from "./KlassenAuswahlFilter";
import type { KlassenAuswahlState, StundentafelKlasseAssignment } from "./KlassenAuswahlState";
import { klassenAuswahlStateRoutingAdapter } from "./KlassenAuswahlStateRoutingAdapter";
import { KlassenStammdatenState } from "./KlassenStammdatenState";
import { KlassenUnterrichtsdatenState } from "./KlassenUnterrichtsdatenState";

type KlassenAuswahlReactiveState = GenericAuswahlReactiveState<KlassenListeEintrag>;

/**
 * Der State für die Auswahlliste der Klassen
 */
export class KlassenAuswahlStateImpl extends GenericAuswahlStateImpl<KlassenListeEintrag, KlassenDaten, KlassenAuswahlReactiveState> implements KlassenAuswahlState {

	/** Der Katalog der Jahrgänge */
	private readonly _jahrgaenge = new AuswahlKatalog<JahrgangsDaten>(j => j.id, JahrgaengeUtils.comparator);

	/** Der Fachklassen-Katalog der Schule, sortiert nach der Sortierung und dem Kürzel */
	private readonly _fachklassen = new AuswahlKatalog<FachklasseEintrag>(f => f.id,
		{ compare: (a, b) => (a.sortierung !== b.sortierung) ? (a.sortierung - b.sortierung) : (a.kuerzel ?? "").localeCompare(b.kuerzel ?? "", "de-DE") });

	/** Der Katalog der Teilstandorte der Schule mit dem Adressmerkmal als ID */
	private readonly _teilstandorte = new AuswahlKatalog<Teilstandort, string>(t => t.adrMerkmal ?? "",
		{ compare: (a, b) => (a.adrMerkmal ?? "").localeCompare(b.adrMerkmal ?? "", "de-DE") });

	/** Der Katalog der Schüler des Schuljahresabschnittes */
	private readonly _schueler = new AuswahlKatalog<SchuelerListeEintrag>(s => s.id, SchuelerUtils.comparator);

	/** Der Katalog der Klassen des vorigen Schuljahresabschnittes in der Reihenfolge der Server-Antwort */
	private readonly _klassenByIdVorabschnitt = new AuswahlKatalog<KlassenDatenMinimal>(k => k.id, { compare: () => 0 });

	/** Der Katalog der Klassen des folgenden Schuljahresabschnittes in der Reihenfolge der Server-Antwort */
	private readonly _klassenByIdFolgeAbschnitt = new AuswahlKatalog<KlassenDatenMinimal>(k => k.id, { compare: () => 0 });

	/** Der Teil-State für die Stundenpläne des Schuljahresabschnittes */
	private readonly _stundenplaene = new StundenplaeneListeState();

	/** Der Teil-State für die Stundentafeln, welche den Klassen zugewiesen werden können */
	private readonly _stundentafeln = new StundentafelnListeState();

	/** Der Filter nach dem Schüler-Status für die Schülerliste in den Daten */
	private readonly _schuelerstatus = new SchuelerStatusFilter([SchuelerStatus.AKTIV, SchuelerStatus.EXTERN, SchuelerStatus.NEUAUFNAHME, SchuelerStatus.WARTELISTE]);

	/** Der State für die Lehrer des Schuljahresabschnittes */
	private readonly _lehrer = new AuswahlKatalog<LehrerListeEintrag>(l => l.id, LehrerUtils.comparator);

	/** Der State für die Stammdaten */
	private readonly _stammdaten = new KlassenStammdatenState(this);

	/** Der State für den Unterricht der ausgewählten Klasse */
	private readonly _unterrichtsdaten = new KlassenUnterrichtsdatenState(this, this._lehrer, () => this._stammdaten.datenOrException());

	/** Der Filter der Auswahlliste */
	private readonly _filter = new KlassenAuswahlFilter(
		() => this._state.value.liste?.list() ?? new ArrayList<KlassenListeEintrag>(),
		() => this.idSelected,
		{
			// Der State der Schule wird erst beim Zugriff bestimmt, da er beim Erzeugen dieses States noch nicht registriert ist
			get schule() {
				return useSchuleState();
			},
			jahrgaenge: this._jahrgaenge,
			lehrer: this._lehrer,
		}
	);

	public constructor() {
		super(() => ({
			idSchuljahresabschnitt: -1,
			liste: undefined,
			idSelected: null,
		}), klassenAuswahlStateRoutingAdapter);
		this._filter.onChanged = () => void this.setFilter();
	}

	/**
	 * Gibt den Filter der Auswahlliste zurück.
	 *
	 * @returns der Filter
	 */
	public get filter(): KlassenAuswahlFilter {
		return this._filter;
	}

	public get schuljahresabschnitt(): Schuljahresabschnitt {
		return useAbschnittState().get(this.selected.idSchuljahresabschnitt);
	}

	public get jahrgaenge(): AuswahlKatalog<JahrgangsDaten> {
		return this._jahrgaenge;
	}

	public get fachklassen(): AuswahlKatalog<FachklasseEintrag> {
		return this._fachklassen;
	}

	public get mitFachklassen(): boolean {
		return [Schulform.BK, Schulform.SB, Schulform.HI].includes(useSchuleState().schulform);
	}

	public get mitParallelitaet(): boolean {
		return ![Schulform.BK, Schulform.SB].includes(useSchuleState().schulform);
	}

	public get teilstandorte(): AuswahlKatalog<Teilstandort, string> {
		return this._teilstandorte;
	}

	public getTeilstandortText(adrMerkmal: string): string {
		const teilstandort = this._teilstandorte.get(adrMerkmal);
		const strasse = [teilstandort?.strassenname, teilstandort?.hausNr].filter(text => (text ?? "") !== "").join(" ") + (teilstandort?.hausNrZusatz ?? "");
		const anschrift = [strasse, teilstandort?.ort].filter(text => (text ?? "") !== "").join(", ");
		return (anschrift === "") ? adrMerkmal : `${adrMerkmal} - ${anschrift}`;
	}

	public get klassenByIdVorabschnitt(): AuswahlKatalog<KlassenDatenMinimal> {
		return this._klassenByIdVorabschnitt;
	}

	public get klassenByIdFolgeAbschnitt(): AuswahlKatalog<KlassenDatenMinimal> {
		return this._klassenByIdFolgeAbschnitt;
	}

	public getKlassenIDsMitSchuelern(): JavaSet<number> {
		const result = new HashSet<number>();
		for (const klasse of this.liste.auswahl()) {
			if (klasse.anzahlZugeordneteSchueler !== 0) {
				result.add(klasse.id);
			}
		}
		return result;
	}

	public getSchuelerIDsDerAuswahl(): List<number> {
		const result = new ArrayList<number>();
		for (const s of this._schueler.list()) {
			if (this.liste.has(s.idKlasse) && this.liste.auswahlHasKey(s.idKlasse)) {
				result.add(s.id);
			}
		}
		return result;
	}

	public get stammdaten(): KlassenStammdatenState {
		return this._stammdaten;
	}


	public get schuelerstatus(): SchuelerStatusFilter {
		return this._schuelerstatus;
	}

	public get lehrer(): AuswahlKatalog<LehrerListeEintrag> {
		return this._lehrer;
	}

	public get stundentafeln(): StundentafelnListeState {
		return this._stundentafeln;
	}

	public get unterrichtsdaten(): KlassenUnterrichtsdatenState {
		return this._unterrichtsdaten;
	}

	public async loadUnterrichtsdaten(): Promise<void> {
		if (this._stammdaten.hasDaten) {
			await this._unterrichtsdaten.activate(this.selected.id);
		}
	}

	public unloadUnterrichtsdaten(): void {
		this._unterrichtsdaten.deactivate();
	}

	// Als Property definiert, da die Methode an das Modal zum Zuweisen übergeben wird
	public assignStundentafel = async (idStundentafel: number): Promise<StundentafelTransferResponse> => {
		const klasse = this._stammdaten.datenOrException();
		const result = await KlassenAuswahlStateImpl.transferStundentafel(idStundentafel, [klasse.id], klasse.idSchuljahresabschnitt);
		if (this._unterrichtsdaten.hasDaten) {
			await this._unterrichtsdaten.reload();
		}
		return result;
	};

	public async assignStundentafeln(assignments: StundentafelKlasseAssignment[], idSchuljahresabschnitt: number): Promise<[boolean, List<string>]> {
		// Die Klassen werden je Stundentafel zusammengefasst, damit je Stundentafel nur ein Aufruf erfolgt
		const groups = new Map<number, StundentafelKlasseAssignment[]>();
		for (const assignment of assignments) {
			groups.set(assignment.idStundentafel, [...(groups.get(assignment.idStundentafel) ?? []), assignment]);
		}
		const logs = new ArrayList<string>();
		let success = true;
		for (const [idStundentafel, group] of groups) {
			const klassen = group.map(a => a.kuerzel).join(", ");
			const prefix = `${(group.length === 1) ? "Klasse" : "Klassen"} ${klassen} (${group[0].bezeichnung}): `;
			try {
				const result = await KlassenAuswahlStateImpl.transferStundentafel(idStundentafel, group.map(a => a.idKlasse), idSchuljahresabschnitt);
				let text = `${result.leistungsdaten.size()} Leistungsdaten angelegt`;
				if (!result.idsSchuelerFachVorhanden.isEmpty()) {
					text += `, bei ${result.idsSchuelerFachVorhanden.size()} Schülern waren Fächer bereits vorhanden`;
				}
				logs.add(`${prefix}${text}.`);
			} catch (e) {
				success = false;
				logs.add(`${prefix}Fehler bei der Übernahme: ${await KlassenAuswahlStateImpl.getErrorText(e)}`);
			}
		}
		return [success, logs];
	}

	/**
	 * Bestimmt den Text zu einem Fehler beim Zuweisen einer Stundentafel. Bei einem Fehler der API ist das die Meldung
	 * des Servers aus der Antwort, ohne Meldung der Status-Code.
	 *
	 * @param e   der Fehler
	 *
	 * @returns der Text zu dem Fehler
	 */
	private static async getErrorText(e: unknown): Promise<string> {
		if ((e instanceof OpenApiError) && (e.response !== null)) {
			const text = (await e.response.text()).trim();
			return (text.length > 0) ? text : `Status-Code ${e.response.status}`;
		}
		return (e instanceof Error) ? e.message : String(e);
	}

	/**
	 * Übernimmt die Fächer der Stundentafel in die Leistungsdaten der Schüler der Klassen (Lernabschnitt mit Wechselnummer 0).
	 *
	 * @param idStundentafel           die ID der Stundentafel
	 * @param idsKlassen               die IDs der Klassen
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts der Klassen
	 *
	 * @returns das Ergebnis der Übernahme
	 */
	private static async transferStundentafel(idStundentafel: number, idsKlassen: number[], idSchuljahresabschnitt: number): Promise<StundentafelTransferResponse> {
		const request = new StundentafelTransferRequest();
		request.idStundentafel = idStundentafel;
		for (const id of idsKlassen) {
			request.idsKlassen.add(id);
		}
		return await api.server.transferStundentafel(request, api.schema, idSchuljahresabschnitt);
	}

	public commit(): void {
		super.commit();
		this._filter.refresh();
	}

	protected getListFiltered(): List<KlassenListeEintrag> {
		return this._filter.filtered;
	}

	/**
	 * Setzt den State und den Teil-State für die Stundenpläne in den Default-State zurück.
	 */
	public reset(): void {
		super.reset();
		this._stundenplaene.reset();
		this._stundentafeln.reset();
		this._stammdaten.reset();
		this._unterrichtsdaten.reset();
		this._lehrer.reset();
		this._jahrgaenge.reset();
		this._fachklassen.reset();
		this._teilstandorte.reset();
		this._schueler.reset();
		this._klassenByIdVorabschnitt.reset();
		this._klassenByIdFolgeAbschnitt.reset();
		this._schuelerstatus.reset();
		this._filter.reset();
	}

	/**
	 * Gibt eine Map mit den Stundenplänen des Schuljahresabschnittes zugeordnet zu deren ID zurück.
	 *
	 * @returns die Map mit den Stundenplänen
	 */
	public get mapStundenplaene(): Map<number, StundenplanListeEintrag> {
		return this._stundenplaene.mapStundenplaene;
	}

	/**
	 * Erstellt die Auswahlliste für den angegebenen Schuljahresabschnitt. Die Daten dafür werden
	 * über die API abgefragt.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnittes
	 *
	 * @returns Eine Promise mit den Anpassungen für die Auswahlliste und deren Daten im KlassenState
	 */
	protected async createListe(idSchuljahresabschnitt: number): Promise<Partial<KlassenAuswahlReactiveState>> {
		const schuljahresabschnitt = useAbschnittState().getOrNull(idSchuljahresabschnitt);
		if (schuljahresabschnitt === null) {
			throw new DeveloperNotificationException('Es ist kein gültiger Schuljahresabschnitt ausgewählt');
		}
		// Lade die Kataloge und erstelle die Auswahlliste

		const [klassen, klassenVorabschnitt, klassenFolgeabschnitt, schueler, lehrer, jahrgaenge, fachklassen, teilstandorte] = await Promise.all([
			api.server.getListKlassenListeEintragBySchuljahresabschnitt(api.schema, idSchuljahresabschnitt),
			this.getKlassenVorabschnitt(schuljahresabschnitt),
			this.getKlassenFolgeabschnitt(schuljahresabschnitt),
			api.server.getSchuelerFuerAbschnitt(api.schema, idSchuljahresabschnitt),
			api.server.getLehrerFuerAbschnitt(api.schema, idSchuljahresabschnitt),
			api.server.getJahrgaenge(api.schema),
			this.mitFachklassen ? api.server.getFachklassen(api.schema) : new ArrayList<FachklasseEintrag>(),
			api.server.getTeilstandorte(api.schema),
		])
		;
		const liste = new ListeMitAuswahl(klassen, e => e.id, comparatorKlassenListeEintrag, null);
		this._lehrer.set(lehrer);
		this._jahrgaenge.set(jahrgaenge);
		this._fachklassen.set(fachklassen);
		this._teilstandorte.set(teilstandorte);
		this._schueler.set(schueler);
		this._klassenByIdVorabschnitt.set(klassenVorabschnitt);
		this._klassenByIdFolgeAbschnitt.set(klassenFolgeabschnitt);
		this._filter.pruneValues();
		// Die Stundenpläne gehören zum Schuljahresabschnitt und werden bei dessen Wechsel verworfen
		this._stundenplaene.reset();
		return { liste };
	}

	/**
	 * Ermittelt die Klassen für den vorigen Schuljahresabschnitt
	 *
	 * @param schuljahresabschnitt   der aktuelle Schuljahresabschnitt, von dem ausgegangen wird
	 *
	 * @returns eine Promise mit der Liste der Klassen
	 */
	private getKlassenVorabschnitt(schuljahresabschnitt: Schuljahresabschnitt) {
		return (schuljahresabschnitt.idVorigerAbschnitt === null)
			? Promise.resolve(new ArrayList<KlassenDatenMinimal>())
			: api.server.getKlassenDatenMinimalBySchuljahresabschnitt(api.schema, schuljahresabschnitt.idVorigerAbschnitt);
	}

	/**
	 * Ermittelt die Klassen für den folgenden Schuljahresabschnitt
	 *
	 * @param schuljahresabschnitt   der folgende Schuljahresabschnitt, von dem ausgegangen wird
	 *
	 * @returns eine Promise mit der Liste der Klassen
	 */
	private getKlassenFolgeabschnitt(schuljahresabschnitt: Schuljahresabschnitt) {
		return (schuljahresabschnitt.idFolgeAbschnitt === null)
			? Promise.resolve(new ArrayList<KlassenDatenMinimal>())
			: api.server.getKlassenDatenMinimalBySchuljahresabschnitt(api.schema, schuljahresabschnitt.idFolgeAbschnitt);
	}

	/**
	 * Führt eine LöscheOperation auf dem Server für die Klassen mit den übergebenen IDs aus.
	 *
	 * @param ids   die IDs der Klassen
	 *
	 * @returns eine Promise mit dem Ergebis der Lösch-Operation
	 */
	protected async doDelete(ids: List<number>): Promise<List<LongIdOperationResponse>> {
		return await api.server.deleteKlassen(ids, api.schema);
	}

	protected filterOnDelete(ids: List<number>): List<number> {
		const neueIDs = new ArrayList<number>();
		const set = this.getKlassenIDsMitSchuelern();
		for (const id of ids) {
			if (!set.contains(id)) {
				neueIDs.add(id);
			}
		}
		return neueIDs;
	}

	protected deleteMessage(id: number, klasse: KlassenListeEintrag | null): string {
		return `Klasse ${klasse?.kuerzel ?? '???'} (ID: ${id}) wurde erfolgreich gelöscht.`;
	}

	public async updateMapStundenplaene(): Promise<void> {
		await this._stundenplaene.update(this.idSchuljahresabschnitt);
	}

	public async setzeDefaultSortierung(): Promise<void> {
		const idSchuljahresabschnitt = this._state.value.idSchuljahresabschnitt;
		const auswahl_id = this.selected.id;
		await api.server.setKlassenSortierungFuerAbschnitt(api.schema, idSchuljahresabschnitt);
		await this.setSchuljahresabschnitt(idSchuljahresabschnitt, true);
		await this.setDaten(this.liste.get(auswahl_id));
	};

	public async add(partialKlasse: Partial<KlassenDaten>): Promise<void> {
		const neueKlasse = await api.server.addKlasse({ ...partialKlasse, idSchuljahresabschnitt: useAbschnittState().auswahl.id }, api.schema);
		await this.setSchuljahresabschnitt(this._state.value.idSchuljahresabschnitt, true);
		await this.navigator.select(neueKlasse.id);
	};

	public async gotoSchueler(eintrag: Schueler): Promise<void> {
		await RouteManager.doRoute(routeSchueler.getRoute({ id: eintrag.id }));
	};

	public async gotoLehrer(eintrag: LehrerListeEintrag): Promise<void> {
		await RouteManager.doRoute(routeLehrer.getRoute({ id: eintrag.id }));
	};

	gotoKlasse = async (eintrag: KlassenStatistikGesamt | KlassenListeEintrag) => {
		await RouteManager.doRoute(routeKlassen.getRoute({ id: eintrag.id }));
	};
}

export const klassenAuswahlStateImpl = new KlassenAuswahlStateImpl();
