import type { KlassenDatenMinimal } from "@core/asd/data/klassen/KlassenDatenMinimal";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import type { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import { StundentafelTransferRequest } from "@core/core/data/jahrgang/StundentafelTransferRequest";
import type { StundentafelTransferResponse } from "@core/core/data/jahrgang/StundentafelTransferResponse";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import type { LongIdOperationResponse } from "@core/core/data/LongIdOperationResponse";
import type { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { JahrgaengeUtils } from "@core/core/utils/kataloge/jahrgaenge/JahrgaengeUtils";
import { StundentafelUtils } from "@core/core/utils/kataloge/jahrgaenge/StundentafelUtils";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import { useBenutzerState } from "@ui/states/BenutzerState";
import { useFaecherState } from "@ui/states/kataloge/FaecherState";
import { useSchuleState } from "@ui/states/SchuleState";
import { ListeMitAuswahl } from "@ui/ui/manager/ListeMitAuswahl";

import { AuswahlKatalog } from "../AuswahlKatalog";
import type { GenericAuswahlReactiveState } from "../GenericAuswahlStateImpl";
import { GenericAuswahlStateImpl } from "../GenericAuswahlStateImpl";
import { StundentafelnListeState } from "../StundentafelnListeState";
import { api } from "~/router/Api";

import { StundentafelnAuswahlFilter } from "./StundentafelnAuswahlFilter";
import type { StundentafelKlassenJahrgang, StundentafelnAuswahlState } from "./StundentafelnAuswahlState";
import { stundentafelnAuswahlStateRoutingAdapter } from "./StundentafelnAuswahlStateRoutingAdapter";
import { StundentafelnStammdatenState } from "./StundentafelnStammdatenState";

type StundentafelnAuswahlReactiveState = GenericAuswahlReactiveState<Stundentafel>;

/**
 * Der State für die Auswahlliste der Stundentafeln
 */
export class StundentafelnAuswahlStateImpl extends GenericAuswahlStateImpl<Stundentafel, Stundentafel, StundentafelnAuswahlReactiveState> implements StundentafelnAuswahlState {

	/** Der Eintrag für jahrgangsübergreifende Stundentafeln (JU), bei denen kein Jahrgang gesetzt ist */
	private static readonly JAHRGANGSUEBERGREIFEND: JahrgangsDaten
		= Object.assign(new JahrgangsDaten(), { id: -1, kuerzel: "JU", bezeichnung: "Jahrgangsübergreifend", sortierung: -1 });

	/** Der Katalog der Jahrgänge */
	private readonly _jahrgaenge = new AuswahlKatalog<JahrgangsDaten>(j => j.id, JahrgaengeUtils.comparator);

	/** Der Katalog der Fachklassen, sortiert nach der Sortierung und dem Kürzel */
	private readonly _fachklassen = new AuswahlKatalog<FachklasseEintrag>(f => f.id,
		{ compare: (a, b) => (a.sortierung !== b.sortierung) ? (a.sortierung - b.sortierung) : (a.kuerzel ?? "").localeCompare(b.kuerzel ?? "", "de-DE") });

	/** Der Katalog der Lehrkräfte, sortiert nach dem Kürzel */
	private readonly _lehrer = new AuswahlKatalog<LehrerListeEintrag>(l => l.id, { compare: (a, b) => a.kuerzel.localeCompare(b.kuerzel, "de-DE") });

	/** Der Katalog der Klassen des Schuljahresabschnitts, sortiert nach dem Kürzel */
	private readonly _klassen = new AuswahlKatalog<KlassenDatenMinimal>(k => k.id, { compare: (a, b) => (a.kuerzel ?? "").localeCompare(b.kuerzel ?? "", "de-DE") });

	/** Der State für die Daten der gewählten Stundentafel */
	private readonly _stammdaten = new StundentafelnStammdatenState(this, this._lehrer);

	/** Der Filter der Auswahlliste */
	private readonly _filter = new StundentafelnAuswahlFilter(
		() => this._state.value.liste?.list() ?? new ArrayList<Stundentafel>(),
		() => this.idSelected,
		{
			// Der State der Schule wird erst beim Zugriff bestimmt, da er beim Erzeugen dieses States noch nicht registriert ist
			get schule() {
				return useSchuleState();
			},
			jahrgangsuebergreifend: StundentafelnAuswahlStateImpl.JAHRGANGSUEBERGREIFEND,
			jahrgaenge: this._jahrgaenge,
			fachklassen: this._fachklassen,
		}
	);

	public constructor() {
		super(() => ({
			idSchuljahresabschnitt: -1,
			liste: undefined,
			idSelected: null,
		}), stundentafelnAuswahlStateRoutingAdapter);
		this._filter.onChanged = () => void this.setFilter();
	}

	public get filter(): StundentafelnAuswahlFilter {
		return this._filter;
	}

	public get stammdaten(): StundentafelnStammdatenState {
		return this._stammdaten;
	}

	public get jahrgangsuebergreifend(): JahrgangsDaten {
		return StundentafelnAuswahlStateImpl.JAHRGANGSUEBERGREIFEND;
	}

	public get jahrgaenge(): AuswahlKatalog<JahrgangsDaten> {
		return this._jahrgaenge;
	}

	public get fachklassen(): AuswahlKatalog<FachklasseEintrag> {
		return this._fachklassen;
	}

	public getJahrgang(idJahrgang: number | null): JahrgangsDaten | null {
		return (idJahrgang === null) ? this.jahrgangsuebergreifend : this._jahrgaenge.get(idJahrgang);
	}

	public get hasGewichtungAndFachklasse(): boolean {
		return [Schulform.BK, Schulform.SB, Schulform.HI].includes(useSchuleState().schulform);
	}

	public get hasUpdateKompetenz(): boolean {
		return useBenutzerState().benutzerHatKompetenz(BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}

	public get hasDeleteKompetenz(): boolean {
		return useBenutzerState().benutzerHatKompetenz(BenutzerKompetenz.KATALOG_EINTRAEGE_LOESCHEN);
	}

	public get hasTransferKompetenz(): boolean {
		const benutzerState = useBenutzerState();
		return benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN)
			|| benutzerState.benutzerHatKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN);
	}

	public hatKompetenzKlasse(idKlasse: number): boolean {
		return StundentafelnListeState.hatKompetenzKlasse(idKlasse);
	}

	public get transferBlockReason(): string | null {
		const stundentafel = this._stammdaten.daten;
		return ((stundentafel === null) || stundentafel.istSichtbar) ? null : "Die Stundentafel ist nicht sichtbar.";
	}

	public get klassen(): StundentafelKlassenJahrgang[] {
		const stundentafel = this._stammdaten.daten;
		if (stundentafel === null) {
			return [];
		}
		const result: StundentafelKlassenJahrgang[] = [];
		for (const jahrgang of [...this._jahrgaenge.list(), this.jahrgangsuebergreifend]) {
			const idJahrgang = (jahrgang === this.jahrgangsuebergreifend) ? null : jahrgang.id;
			const klassen = [...this._klassen.list()].filter(k => (k.idJahrgang === idJahrgang) && StundentafelnAuswahlStateImpl.isMatchingKlasse(stundentafel, k));
			if (klassen.length > 0) {
				result.push({ jahrgang, klassen });
			}
		}
		return result;
	}

	// Wie beim Zuweisen in Klassen und Lernabschnitten zählen Fachklasse und Schulgliederung der Klasse, die Schulgliederung nur bei
	// jahrgangsübergreifenden Stundentafeln. Eine unbekannte Schulgliederung (-1) passt dabei zu keiner Klasse.
	private static isMatchingKlasse(stundentafel: Stundentafel, klasse: KlassenDatenMinimal): boolean {
		if ((stundentafel.idFachklasse !== null) && (stundentafel.idFachklasse !== klasse.idFachklasse)) {
			return false;
		}
		if (stundentafel.idJahrgang !== null) {
			return stundentafel.idJahrgang === klasse.idJahrgang;
		}
		return StundentafelUtils.isMatchingSchulgliederung(stundentafel.idSchulgliederung, (klasse.idSchulgliederung < 0) ? null : klasse.idSchulgliederung);
	}

	public commit(): void {
		super.commit();
		this._filter.refresh();
	}

	protected getListFiltered(): List<Stundentafel> {
		return this._filter.filtered;
	}

	/**
	 * Setzt den State, die Daten, die Kataloge und den Filter in den Default-State zurück.
	 */
	public reset(): void {
		super.reset();
		this._stammdaten.reset();
		this._jahrgaenge.reset();
		this._fachklassen.reset();
		this._lehrer.reset();
		this._klassen.reset();
		this._filter.reset();
	}

	/**
	 * Erstellt die Auswahlliste mit allen Stundentafeln der Schule und lädt die Kataloge. Die Stundentafeln haben keinen Bezug zu
	 * einem Schuljahresabschnitt, dieser wird nur für die Klassen benötigt, in die eine Stundentafel übernommen werden kann.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnittes
	 *
	 * @returns Eine Promise mit den Anpassungen für die Auswahlliste im reaktiven State
	 */
	protected async createListe(idSchuljahresabschnitt: number): Promise<Partial<StundentafelnAuswahlReactiveState>> {
		const [stundentafeln, jahrgaenge, lehrer, fachklassen, klassen] = await Promise.all([
			api.server.getStundentafeln(api.schema),
			api.server.getJahrgaenge(api.schema),
			api.server.getLehrer(api.schema),
			this.hasGewichtungAndFachklasse ? api.server.getFachklassen(api.schema) : new ArrayList<FachklasseEintrag>(),
			api.server.getKlassenDatenMinimalBySchuljahresabschnitt(api.schema, idSchuljahresabschnitt),
			useFaecherState().init(),
		]);
		this._jahrgaenge.set(jahrgaenge);
		this._lehrer.set(lehrer);
		this._fachklassen.set(fachklassen);
		this._klassen.set(klassen);
		this._filter.pruneValues();
		return { liste: new ListeMitAuswahl(stundentafeln, e => e.id, StundentafelUtils.comparator, null) };
	}

	protected async doDelete(ids: List<number>): Promise<List<LongIdOperationResponse>> {
		return await api.server.deleteStundentafeln(ids, api.schema);
	}

	protected deleteMessage(id: number, stundentafel: Stundentafel | null): string {
		return `Stundentafel ${stundentafel?.bezeichnung ?? '???'} (ID: ${id}) wurde erfolgreich gelöscht.`;
	}

	public deleteCheck(): { success: boolean, logs: Iterable<string> } {
		const errorLog = new ArrayList<string>();
		if (!this.hasDeleteKompetenz) {
			errorLog.add('Es liegt keine Berechtigung zum Löschen von Stundentafeln vor.');
		}
		return { success: errorLog.isEmpty(), logs: errorLog };
	}

	public async add(data: Partial<Stundentafel>): Promise<void> {
		const { idSchulgliederung, idJahrgang, ...rest } = data;
		const request: Partial<Stundentafel> = ((idJahrgang ?? null) === null)
			? { ...rest, idJahrgang: null, idSchulgliederung: idSchulgliederung ?? null }
			: { ...rest, idJahrgang };
		const result = await api.server.addStundentafel(request, api.schema);
		this.liste.add(result);
		this.commit();
		await this.navigator.select(result.id);
	}

	public async transfer(idsKlassen: number[]): Promise<StundentafelTransferResponse> {
		const request = new StundentafelTransferRequest();
		request.idStundentafel = this._stammdaten.datenOrException().id;
		request.idsKlassen.addAll(ArrayList.of(...idsKlassen));
		return await api.server.transferStundentafel(request, api.schema, this.idSchuljahresabschnitt);
	}

}

export const stundentafelnAuswahlStateImpl = new StundentafelnAuswahlStateImpl();
