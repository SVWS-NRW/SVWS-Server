
import type { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import type { KursDaten } from "@core/asd/data/kurse/KursDaten";
import type { Schueler } from "@core/asd/data/schueler/Schueler";
import type { SchuelerNeu } from "@core/asd/data/schueler/SchuelerNeu";
import type { SchuelerStammdaten } from "@core/asd/data/schueler/SchuelerStammdaten";
import type { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import type { GostJahrgang } from "@core/core/data/gost/GostJahrgang";
import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import type { LongIdOperationResponse } from "@core/core/data/LongIdOperationResponse";
import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import type { StundenplanListeEintrag } from "@core/core/data/stundenplan/StundenplanListeEintrag";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { GostAbiturjahrUtils } from "@core/core/utils/gost/GostAbiturjahrUtils";
import { KlassenUtils } from "@core/core/utils/klassen/KlassenUtils";
import { KursUtils } from "@core/core/utils/kurse/KursUtils";
import { LehrerUtils } from "@core/core/utils/lehrer/LehrerUtils";
import { SchuelerUtils } from "@core/core/utils/schueler/SchuelerUtils";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import { useAbschnittState } from "@ui/states/AbschnittState";
import { useBenutzerState } from "@ui/states/BenutzerState";
import { JahrgaengeListeManager } from "@ui/ui/manager/kataloge/JahrgaengeListeManager";
import { ListeMitAuswahl } from "@ui/ui/manager/ListeMitAuswahl";

import { abschnittStateImpl } from "../AbschnittStateImpl";
import { AuswahlKatalog } from "../AuswahlKatalog";
import type { GenericAuswahlReactiveState } from "../GenericAuswahlStateImpl";
import { GenericAuswahlStateImpl } from "../GenericAuswahlStateImpl";
import type { GenericDetailHostStateImpl } from "../GenericDetailHostStateImpl";
import { StundenplaeneListeState } from "../StundenplaeneListeState";
import { api } from "~/router/Api";
import { routeSchuelerLernabschnittAllgemein } from "~/router/apps/schueler/lernabschnitte/RouteSchuelerLernabschnittAllgemein";
import { routeSchueler } from "~/router/apps/schueler/RouteSchueler";
import { RouteManager } from "~/router/RouteManager";
import { schuleStateImpl } from "~/states/SchuleStateImpl";

import { SchuelerAuswahlFilter } from "./SchuelerAuswahlFilter";
import type { SchuelerAuswahlState } from "./SchuelerAuswahlState";
import { schuelerAuswahlStateRoutingAdapter } from "./SchuelerAuswahlStateRoutingAdapter";
import { SchuelerBetriebeState } from "./SchuelerBetriebeState";
import { SchuelerEinwilligungenState } from "./SchuelerEinwilligungenState";
import { SchuelerErziehungsberechtigteState } from "./SchuelerErziehungsberechtigteState";
import { SchuelerKAoAState } from "./SchuelerKAoAState";
import { SchuelerLernabschnitteState } from "./SchuelerLernabschnitteState";
import { SchuelerLernplattformenState } from "./SchuelerLernplattformenState";
import { SchuelerSchulbesuchState } from "./SchuelerSchulbesuchState";
import { SchuelerSprachenState } from "./SchuelerSprachenState";
import { SchuelerStammdatenState } from "./SchuelerStammdatenState";
import { SchuelerVermerkeState } from "./SchuelerVermerkeState";

type SchuelerAuswahlReactiveState = GenericAuswahlReactiveState<SchuelerListeEintrag>;

/**
 * Der State für die Auswahlliste der Schüler
 */
export class SchuelerAuswahlStateImpl extends GenericAuswahlStateImpl<SchuelerListeEintrag, SchuelerStammdaten, SchuelerAuswahlReactiveState> implements SchuelerAuswahlState {

	/** Der Katalog der Jahrgänge */
	private readonly _jahrgaenge = new AuswahlKatalog<JahrgangsDaten>(j => j.id, JahrgaengeListeManager.comparator);

	/** Der Katalog der Klassen des Schuljahresabschnittes */
	private readonly _klassen = new AuswahlKatalog<KlassenDaten>(k => k.id, KlassenUtils.comparator);

	/** Der Katalog aller Klassen der Schülerliste, auch der Klassen anderer Schuljahresabschnitte, in der Reihenfolge der Server-Antwort */
	private readonly _klassenAlle = new AuswahlKatalog<KlassenDaten>(k => k.id, { compare: () => 0 });

	/** Der Katalog der Kurse */
	private readonly _kurse = new AuswahlKatalog<KursDaten>(k => k.id, KursUtils.comparator);

	/** Der Katalog der Abiturjahrgänge des Schuljahresabschnittes */
	private readonly _abiturjahrgaenge = new AuswahlKatalog<GostJahrgang>(a => a.abiturjahr, GostAbiturjahrUtils.comparator);

	/** Der Teil-State für die Stundenpläne des Schuljahresabschnittes */
	private readonly _stundenplaene = new StundenplaeneListeState();

	/** Der State für die Lehrer */
	private readonly _lehrer = new AuswahlKatalog<LehrerListeEintrag>(l => l.id, LehrerUtils.comparator);

	/** Der State für die Stammdaten */
	private readonly _stammdaten = new SchuelerStammdatenState(this);

	/** Der State für die Schulbesuchsdaten */
	private readonly _schulbesuchsdaten = new SchuelerSchulbesuchState(this);

	/** Der State für die Lernabschnitte */
	private readonly _lernabschnitte = new SchuelerLernabschnitteState(this);

	/** Der State für die Einwilligungen */
	private readonly _einwilligungen = new SchuelerEinwilligungenState(this);

	/** Der State für die Lernplattformen */
	private readonly _lernplattformen = new SchuelerLernplattformenState(this);

	/** Der State für die Vermerke */
	private readonly _vermerke = new SchuelerVermerkeState(this);

	/** Der State für die Erziehungsberechtigten */
	private readonly _erziehungsberechtigte = new SchuelerErziehungsberechtigteState(this);

	/** Der State für die Sprachen */
	private readonly _sprachen = new SchuelerSprachenState(this);

	/** Der State für die Betriebe */
	private readonly _betriebe = new SchuelerBetriebeState(this, this._lehrer);

	/** Der State für die KAoA-Daten */
	private readonly _kaoa = new SchuelerKAoAState(this);


	/** Der Filter der Auswahlliste */
	private readonly _filter = new SchuelerAuswahlFilter(
		() => this._state.value.liste?.list() ?? new ArrayList<SchuelerListeEintrag>(),
		() => this.idSelected,
		{ schule: schuleStateImpl, klassen: this._klassen, klassenAlle: this._klassenAlle, jahrgaenge: this._jahrgaenge, kurse: this._kurse, idSchuljahresabschnitt: () => this.idSchuljahresabschnitt }
	);

	public constructor() {
		super(() => ({
			idSchuljahresabschnitt: -1,
			liste: undefined,
			idSelected: null,
		}), schuelerAuswahlStateRoutingAdapter);
		this._filter.onChanged = () => void this.setFilter();
	}

	/**
	 * Gibt den Filter der Auswahlliste zurück.
	 *
	 * @returns der Filter
	 */
	public get filter(): SchuelerAuswahlFilter {
		return this._filter;
	}

	public get schuljahresabschnitt(): Schuljahresabschnitt {
		return useAbschnittState().get(this.selected.idSchuljahresabschnitt);
	}

	public get schuljahresabschnittSchueler(): Schuljahresabschnitt {
		return useAbschnittState().get(this.selected.idSchuljahresabschnittSchueler);
	}

	public get stammdaten(): SchuelerStammdatenState {
		return this._stammdaten;
	}

	public get schulbesuchsdaten(): SchuelerSchulbesuchState {
		return this._schulbesuchsdaten;
	}

	public get lernabschnitte(): SchuelerLernabschnitteState {
		return this._lernabschnitte;
	}

	public get einwilligungen(): SchuelerEinwilligungenState {
		return this._einwilligungen;
	}

	public get lernplattformen(): SchuelerLernplattformenState {
		return this._lernplattformen;
	}

	public get vermerke(): SchuelerVermerkeState {
		return this._vermerke;
	}

	public get erziehungsberechtigte(): SchuelerErziehungsberechtigteState {
		return this._erziehungsberechtigte;
	}

	public get sprachen(): SchuelerSprachenState {
		return this._sprachen;
	}

	public get betriebe(): SchuelerBetriebeState {
		return this._betriebe;
	}

	public get kaoa(): SchuelerKAoAState {
		return this._kaoa;
	}


	public schuelerIstImSchuljahresabschnitt(idSchueler: number): boolean {
		const schueler = this.liste.get(idSchueler);
		return (schueler !== null) && (schueler.idSchuljahresabschnittSchueler === this.idSchuljahresabschnitt);
	}

	public schuelerSchuljahresabschnittAsString(idSchueler: number): string {
		const schueler = this.liste.get(idSchueler);
		const schuljahresabschnitt = (schueler === null) ? null : useAbschnittState().getOrNull(schueler.idSchuljahresabschnittSchueler);
		return (schuljahresabschnitt === null) ? "----.-" : schuljahresabschnitt.schuljahr + "." + schuljahresabschnitt.abschnitt;
	}

	public get jahrgaenge(): AuswahlKatalog<JahrgangsDaten> {
		return this._jahrgaenge;
	}

	public get klassen(): AuswahlKatalog<KlassenDaten> {
		return this._klassen;
	}

	public get abiturjahrgaenge(): AuswahlKatalog<GostJahrgang> {
		return this._abiturjahrgaenge;
	}

	public klasseGetOrNull(idKlasse: number): KlassenDaten | null {
		return this._klassenAlle.get(idKlasse);
	}

	public get lehrer(): AuswahlKatalog<LehrerListeEintrag> {
		return this._lehrer;
	}

	public commit(): void {
		super.commit();
		this._filter.refresh();
	}

	protected getListFiltered(): List<SchuelerListeEintrag> {
		return this._filter.filtered;
	}

	/**
	 * Setzt den State und den Teil-State für die Stundenpläne in den Default-State zurück.
	 */
	public reset(): void {
		super.reset();
		this._stundenplaene.reset();
		this._stammdaten.reset();
		this._schulbesuchsdaten.reset();
		this._lernabschnitte.reset();
		this._einwilligungen.reset();
		this._lernplattformen.reset();
		this._vermerke.reset();
		this._erziehungsberechtigte.reset();
		this._sprachen.reset();
		this._betriebe.reset();
		this._kaoa.reset();
		this._lehrer.reset();
		this._jahrgaenge.reset();
		this._klassen.reset();
		this._klassenAlle.reset();
		this._kurse.reset();
		this._abiturjahrgaenge.reset();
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
	 * @returns Eine Promise mit den Anpassungen für die Auswahlliste und deren Daten im reaktiven State
	 */
	protected async createListe(idSchuljahresabschnitt: number): Promise<Partial<SchuelerAuswahlReactiveState>> {
		const schuljahresabschnitt = abschnittStateImpl.getOrNull(idSchuljahresabschnitt);
		if (schuljahresabschnitt === null) {
			throw new DeveloperNotificationException('Es ist kein gültiger Schuljahresabschnitt ausgewählt');
		}

		// Lade die Daten von der API
		const [schuelerListe, lehrer] = await Promise.all([
			api.server.getSchuelerAuswahllisteFuerAbschnitt(api.schema, idSchuljahresabschnitt),
			api.server.getLehrer(api.schema),
		]);

		this._lehrer.set(lehrer);
		this._jahrgaenge.set(schuelerListe.jahrgaenge);
		this._klassenAlle.set(schuelerListe.klassen);
		this._klassen.set([...schuelerListe.klassen].filter(klasse => klasse.idSchuljahresabschnitt === schuelerListe.idSchuljahresabschnitt));
		this._kurse.set(schuelerListe.kurse);
		this._abiturjahrgaenge.set(schuelerListe.jahrgaengeGost);

		// Erstelle die Auswahlliste
		const liste = new ListeMitAuswahl(schuelerListe.schueler, e => e.id, SchuelerUtils.comparator, null);

		// Der Filter bleibt beim Wechsel des Schuljahresabschnittes erhalten, beim ersten Laden werden aktive und externe Schüler gefiltert
		this._filter.pruneValues();
		if (this._state.value.liste === undefined) {
			this._filter.setValueSilent("schuelerstatus", this._filter.defaultStatus);
		}
		this._filter.setValueSilent("nurMitLernabschnitt", true);

		// Die Stundenpläne gehören zum Schuljahresabschnitt und werden bei dessen Wechsel verworfen
		this._stundenplaene.reset();
		return { liste };
	}

	/**
	 * Führt eine LöscheOperation auf dem Server für die Schüler mit den übergebenen IDs aus.
	 *
	 * @param ids   die IDs der Schüler
	 *
	 * @returns eine Promise mit dem Ergebis der Lösch-Operation
	 */
	protected async doDelete(ids: List<number>): Promise<List<LongIdOperationResponse>> {
		return await api.server.softDeleteSchuelerStammdatenMultiple(ids, api.schema);
	}

	protected deleteMessage(id: number, schueler: SchuelerListeEintrag | null): string {
		return `Der Löschvermerk des Schülers ${(schueler?.vorname ?? '???') + ' ' + (schueler?.nachname ?? '???')} (ID: ${id.toString()}) wurde erfolgreich gesetzt.`;
	}

	public deleteCheck(): [boolean, List<string>] {
		const errorLog = new ArrayList<string>();
		const benutzerState = useBenutzerState();
		if (!benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_LOESCHEN)) {
			errorLog.add('Es liegt keine Berechtigung zum Löschen von Schülern vor.');
		}
		return [errorLog.isEmpty(), errorLog];
	};



	public async updateMapStundenplaene(): Promise<void> {
		await this._stundenplaene.update(this.idSchuljahresabschnitt);
	}

	public async add(data: Partial<SchuelerNeu>): Promise<SchuelerStammdaten> {
		const result = await api.server.addSchueler(data, api.schema);
		await this.setSchuljahresabschnitt(data.idSchuljahresabschnitt ?? this.idSchuljahresabschnitt, true);
		await this.setDaten(this.liste.get(result.id));
		this.commit();
		return result;
	};

	gotoSchueler = async (eintrag: SchuelerListeEintrag | Schueler) => {
		await RouteManager.doRoute(routeSchueler.getRoute({ id: eintrag.id }));
	};

	gotoLernabschnitt = async (idSchueler: number, idSchuljahresabschnitt: number, wechselNr: number) => {
		await RouteManager.doRoute(routeSchuelerLernabschnittAllgemein.getRoute({ id: idSchueler, abschnitt: idSchuljahresabschnitt, wechselNr }));
	};

	public async loadSchulbesuchsdaten(): Promise<void> {
		if (!this.stammdaten.hasDaten) {
			return;
		}
		const id = this.selected.id;
		await this._schulbesuchsdaten.activate(id);
	}

	public async unloadSchulbesuchsdaten(): Promise<void> {
		this._schulbesuchsdaten.deactivate();
		this.commit();
	}

	public async loadLernabschnitte(): Promise<void> {
		if (!this.stammdaten.hasDaten) {
			return;
		}
		await this._lernabschnitte.activate(this.selected.id);
	}

	public async unloadLernabschnitte(): Promise<void> {
		this._lernabschnitte.deactivate();
		this.commit();
	}

	public async loadEinwilligungen(): Promise<void> {
		await this.loadDetails(this._einwilligungen);
	}

	public async unloadEinwilligungen(): Promise<void> {
		this._einwilligungen.deactivate();
	}

	public async loadLernplattformen(): Promise<void> {
		await this.loadDetails(this._lernplattformen);
	}

	public async unloadLernplattformen(): Promise<void> {
		this._lernplattformen.deactivate();
	}

	public async loadVermerke(): Promise<void> {
		await this.loadDetails(this._vermerke);
	}

	public async unloadVermerke(): Promise<void> {
		this._vermerke.deactivate();
	}

	public async loadErziehungsberechtigte(): Promise<void> {
		await this.loadDetails(this._erziehungsberechtigte);
	}

	public async unloadErziehungsberechtigte(): Promise<void> {
		this._erziehungsberechtigte.deactivate();
	}

	public async loadSprachen(): Promise<void> {
		await this.loadDetails(this._sprachen);
	}

	public async unloadSprachen(): Promise<void> {
		this._sprachen.deactivate();
	}

	public async loadBetriebe(): Promise<void> {
		await this.loadDetails(this._betriebe);
	}

	public async unloadBetriebe(): Promise<void> {
		this._betriebe.deactivate();
	}

	public async loadKAoA(): Promise<void> {
		await this.loadDetails(this._kaoa);
	}

	public async unloadKAoA(): Promise<void> {
		this._kaoa.deactivate();
	}

	/**
	 * Lädt die Detail-States des Rahmens zu dem ausgewählten Schüler und lädt sie bei einem Wechsel der Auswahl mit,
	 * bis der Rahmen deaktiviert wird. Ohne geladene Stammdaten geschieht nichts.
	 *
	 * @param details   der Rahmen der Detail-States
	 */
	private async loadDetails(details: GenericDetailHostStateImpl<SchuelerListeEintrag>): Promise<void> {
		if (!this.stammdaten.hasDaten) {
			return;
		}
		await details.activate(this.selected.id);
	}
}

export const schuelerAuswahlStateImpl = new SchuelerAuswahlStateImpl();
