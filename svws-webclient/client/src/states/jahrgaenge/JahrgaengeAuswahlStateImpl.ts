import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import type { LongIdOperationResponse } from "@core/core/data/LongIdOperationResponse";
import { BenutzerKompetenz } from "@core/core/types/benutzer/BenutzerKompetenz";
import { JahrgaengeUtils } from "@core/core/utils/kataloge/jahrgaenge/JahrgaengeUtils";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import { useBenutzerState } from "@ui/states/BenutzerState";
import { ListeMitAuswahl } from "@ui/ui/manager/ListeMitAuswahl";

import type { GenericAuswahlReactiveState } from "../GenericAuswahlStateImpl";
import { GenericAuswahlStateImpl } from "../GenericAuswahlStateImpl";
import { api } from "~/router/Api";

import { JahrgaengeAuswahlFilter } from "./JahrgaengeAuswahlFilter";
import type { JahrgaengeAuswahlState } from "./JahrgaengeAuswahlState";
import { jahrgaengeAuswahlStateRoutingAdapter } from "./JahrgaengeAuswahlStateRoutingAdapter";
import { JahrgaengeStammdatenState } from "./JahrgaengeStammdatenState";
import type { JahrgaengeStundentafelState } from "./JahrgaengeStundentafelState";
import { JahrgaengeStundentafelStateImpl } from "./JahrgaengeStundentafelStateImpl";

interface JahrgaengeAuswahlReactiveState extends GenericAuswahlReactiveState<JahrgangsDaten> {
	/** Die Anzahl der Stundentafeln je Jahrgang für den Hinweis beim Löschen, null, wenn sie nicht geladen ist */
	anzahlStundentafeln: Map<number, number> | null;
}

/**
 * Der State für die Auswahlliste der Jahrgänge
 */
export class JahrgaengeAuswahlStateImpl extends GenericAuswahlStateImpl<JahrgangsDaten, JahrgangsDaten, JahrgaengeAuswahlReactiveState> implements JahrgaengeAuswahlState {

	/** Der State für die Daten des gewählten Jahrgangs */
	private readonly _stammdaten = new JahrgaengeStammdatenState(this);

	/** Der State für die Stundentafeln des gewählten Jahrgangs, er wird erst durch den Reiter Stundentafel aktiviert */
	private readonly _stundentafel = new JahrgaengeStundentafelStateImpl(this);

	/** Der Filter der Auswahlliste */
	private readonly _filter = new JahrgaengeAuswahlFilter(
		() => this._state.value.liste?.list() ?? new ArrayList<JahrgangsDaten>(),
		() => this.idSelected
	);

	public constructor() {
		super(() => ({
			idSchuljahresabschnitt: -1,
			liste: undefined,
			idSelected: null,
			anzahlStundentafeln: null,
		}), jahrgaengeAuswahlStateRoutingAdapter);
		this._filter.onChanged = () => void this.setFilter();
	}

	public get filter(): JahrgaengeAuswahlFilter {
		return this._filter;
	}

	public get stammdaten(): JahrgaengeStammdatenState {
		return this._stammdaten;
	}

	public get stundentafel(): JahrgaengeStundentafelState {
		return this._stundentafel;
	}

	public async loadStundentafel(): Promise<void> {
		if (!this.stammdaten.hasDaten) {
			return;
		}
		await this._stundentafel.activate(this.selected.id);
	}

	public unloadStundentafel(): void {
		this._stundentafel.deactivate();
		this.commit();
	}

	public commit(): void {
		super.commit();
		this._filter.refresh();
	}

	protected getListFiltered(): List<JahrgangsDaten> {
		return this._filter.filtered;
	}

	/**
	 * Setzt den State, die Daten und den Filter in den Default-State zurück.
	 */
	public reset(): void {
		super.reset();
		this._stammdaten.reset();
		this._stundentafel.reset();
		this._filter.reset();
	}

	/**
	 * Erstellt die Auswahlliste mit allen Jahrgängen der Schule. Die Jahrgänge haben keinen Bezug zu einem
	 * Schuljahresabschnitt, daher wird dieser hier nicht berücksichtigt.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnittes (wird nicht verwendet)
	 *
	 * @returns Eine Promise mit den Anpassungen für die Auswahlliste im reaktiven State
	 */
	protected async createListe(idSchuljahresabschnitt: number): Promise<Partial<JahrgaengeAuswahlReactiveState>> {
		const jahrgaenge = await api.server.getJahrgaenge(api.schema);
		const liste = new ListeMitAuswahl(jahrgaenge, e => e.id, JahrgaengeUtils.comparator, null);
		// Die Anzahl der Stundentafeln bleibt erhalten, da der State beim erneuten Laden der Liste zurückgesetzt wird
		return { liste, anzahlStundentafeln: this._state.value.anzahlStundentafeln };
	}

	protected async doDelete(ids: List<number>): Promise<List<LongIdOperationResponse>> {
		return await api.server.deleteJahrgaenge(ids, api.schema);
	}

	protected deleteMessage(id: number, jahrgang: JahrgangsDaten | null): string {
		return `Jahrgang ${jahrgang?.kuerzel ?? '???'} (ID: ${id}) wurde erfolgreich gelöscht.`;
	}

	public deleteCheck(): { success: boolean, logs: Iterable<string> } {
		const errorLog = new ArrayList<string>();
		if (!useBenutzerState().benutzerHatKompetenz(BenutzerKompetenz.KATALOG_EINTRAEGE_LOESCHEN)) {
			errorLog.add('Es liegt keine Berechtigung zum Löschen von Jahrgängen vor.');
		}
		const referenziert = [...this.liste.auswahlSorted()].filter(j => j.referenziertInAnderenTabellen === true);
		if (referenziert.length > 0) {
			let errorMessage = 'Die folgenden Jahrgänge sind an anderer Stelle referenziert und können daher nicht gelöscht werden:\n\n';
			for (const jahrgang of referenziert) {
				errorMessage += `- ${jahrgang.bezeichnung} \n`;
			}
			errorLog.add(errorMessage);
		}
		return { success: errorLog.isEmpty(), logs: errorLog };
	}

	public async loadGruppenprozesse(): Promise<void> {
		const anzahlStundentafeln = new Map<number, number>();
		for (const stundentafel of await api.server.getStundentafeln(api.schema)) {
			if (stundentafel.idJahrgang !== null) {
				anzahlStundentafeln.set(stundentafel.idJahrgang, (anzahlStundentafeln.get(stundentafel.idJahrgang) ?? 0) + 1);
			}
		}
		this.setPatchedState({ anzahlStundentafeln });
	}

	public get deleteHint(): string | null {
		const anzahlStundentafeln = this._state.value.anzahlStundentafeln;
		if (anzahlStundentafeln === null) {
			return null;
		}
		const jahrgaenge = [...this.liste.auswahlSorted()].filter(j => (anzahlStundentafeln.get(j.id) ?? 0) > 0);
		if (jahrgaenge.length === 0) {
			return null;
		}
		const anzahl = jahrgaenge.reduce((sum, j) => sum + anzahlStundentafeln.get(j.id)!, 0);
		const details = jahrgaenge.map(j => `${j.kuerzel ?? '???'} (${anzahlStundentafeln.get(j.id)})`).join(", ");
		return (anzahl === 1)
			? `Mit den ausgewählten Jahrgängen wird auch 1 Stundentafel gelöscht: ${details}.`
			: `Mit den ausgewählten Jahrgängen werden auch ${anzahl} Stundentafeln gelöscht: ${details}.`;
	}

	public async add(data: Partial<JahrgangsDaten>): Promise<void> {
		const result = await api.server.addJahrgang(data, api.schema);
		this.liste.add(result);
		this.commit();
		await this.navigator.select(result.id);
	}

}

export const jahrgaengeAuswahlStateImpl = new JahrgaengeAuswahlStateImpl();
