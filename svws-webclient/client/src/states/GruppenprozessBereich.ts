import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { ArrayList } from "@core/java/util/ArrayList";
import { HashMap } from "@core/java/util/HashMap";
import type { JavaMap } from "@core/java/util/JavaMap";
import type { List } from "@core/java/util/List";
import type { MultiModelProxy, MultiModelProxyConfiguration } from "@ui/model/MultiModelProxy";
import { StateManager } from "@ui/ui/StateManager";

import type { GenericAuswahlGruppenprozessHost } from "./GenericAuswahlState";
import type { GruppenprozessListe } from "./GruppenprozessListe";

/** Der reaktive State eines Bereiches der Gruppenprozesse */
export interface GruppenprozessBereichReactiveState<TDaten> {
	mapDaten: JavaMap<number, TDaten>;
}

/**
 * Der typsichere Schlüssel, unter dem ein Bereich bei den Gruppenprozessen angemeldet ist und abgefragt wird. Die
 * Identität bestimmt das Schlüsselobjekt, jeder Bereich legt dazu genau einen Schlüssel an (static readonly).
 *
 * @typeParam TBereich   der Typ des Bereiches
 */
export class GruppenprozessBereichSchluessel<TBereich extends GruppenprozessBereich<any, any>> {

	/** Dient nur der Typinferenz, der Wert wird nicht gesetzt */
	public readonly bereichTyp?: TBereich;

	/**
	 * der sprechende Name des Bereiches, z.B. "Gruppenprozesse der Schüler: Stammdaten". Er dient nur der
	 * Diagnose, z.B. in Fehlermeldungen, und nicht der Unterscheidung der Schlüssel
	 * */
	public readonly name: string;

	/**
	 * Erzeugt einen neuen Schlüssel.
	 *
	 * @param name   der name des Schlüssels
	 */
	public constructor(name: string) {
		this.name = name;
	}

}

/**
 * Die abstrakte Basisklasse für einen Bereich der Gruppenprozesse zu einer Auswahlliste, z.B. die Stammdaten oder die
 * Personaldaten. Ein Bereich wird dynamisch bei den Gruppenprozessen angemeldet (z.B. beim Betreten des Tabs, der ihn
 * nutzt). Er hält dann die zugehörigen Daten der ausgewählten Einträge, lädt diese nach, wenn der Orchestrator ihn über
 * eine geänderte Mehrfachauswahl informiert, und hält in seinem {@link MultiModelProxy} die ausstehenden Änderungen,
 * die auf mehreren Datensätzen gepatcht werden.
 *
 * @typeParam TEintrag   der Typ der Einträge der Auswahlliste
 * @typeParam TDaten     der Typ der Daten des Bereiches
 * @typeParam TModel     der Typ des Proxies oder null, wenn die Daten nicht über einen Proxy geändert werden
 */
export abstract class GruppenprozessBereich<TEintrag extends { id: number }, TDaten extends object, TModel extends MultiModelProxy<TDaten> | null = MultiModelProxy<TDaten> | null>
	extends StateManager<GruppenprozessBereichReactiveState<TDaten>> {

	/** Die Funktion, welche die ID zu Daten liefert */
	private readonly _getId: (daten: TDaten) => number;

	/** Der Name des ID-Attributes der Daten */
	private readonly _idField: keyof TDaten;

	/** Der Auswahl-State, an dem der Bereich angemeldet ist, oder null */
	private _auswahl: GenericAuswahlGruppenprozessHost<TEintrag> | null = null;

	/** Der Proxy mit den ausstehenden Änderungen, wird bei Bedarf erzeugt */
	private _model: TModel | null = null;


	/**
	 * Erzeugt einen neuen Bereich.
	 *
	 * @param getId   die Funktion, welche die ID zu Daten liefert
	 * @param idField       der Name des ID-Attributes der Daten (Default: "id")
	 */
	protected constructor(getId: (daten: TDaten) => number, idField: keyof TDaten = "id" as keyof TDaten) {
		super(() => ({ mapDaten: new HashMap<number, TDaten>() }));
		this._getId = getId;
		this._idField = idField;
	}


	/**
	 * Gibt den Schlüssel des Bereiches zurück.
	 *
	 * @returns der Schlüssel
	 */
	public abstract get schluessel(): GruppenprozessBereichSchluessel<any>;

	/**
	 * Gibt die Bezeichnung des Bereiches für die Anzeige zurück, z.B. im Hinweis auf ungespeicherte Änderungen.
	 *
	 * @returns die Bezeichnung
	 */
	public abstract readonly bezeichnung: string;

	/**
	 * Gibt alle Modelle des Bereiches zurück. Diese Methode kann überschrieben werden, wenn ein Bereich neben {@link model}
	 * weitere Modelle hat. Sie werden in der angegebenen Reihenfolge nacheinander gespeichert.
	 *
	 * @returns die Modelle (Default: nur {@link model})
	 */
	protected get models(): (MultiModelProxy<any> | GruppenprozessListe<any, any>)[] {
		return (this.model === null) ? [] : [this.model];
	}

	/**
	 * Gibt zurück, ob der aktuelle Benutzer den Bereich nutzen darf. Die Route des Tabs prüft dies, bevor sie den Bereich
	 * anmeldet. Ein Bereich ohne Berechtigung wird nicht angemeldet.
	 *
	 * @returns true, wenn der Bereich genutzt werden darf
	 */
	public istBerechtigt(): boolean {
		return true;
	}

	/**
	 * Diese Methode muss überschrieben werden und lädt die Daten zu mehreren Einträgen der Auswahlliste.
	 *
	 * @param ids   die IDs der Einträge, zu denen die Daten geladen werden sollen
	 *
	 * @returns die geladenen Daten oder null
	 */
	protected abstract ladeDatenMultiple(ids: List<number>): Promise<Iterable<TDaten> | null>;

	/**
	 * Diese Methode kann überschrieben werden und sendet die Teilobjekte zum Patchen mehrerer Datensätze an den Server.
	 * Ohne Überschreiben wird das Patchen nicht unterstützt.
	 *
	 * @param partials   die Teilobjekte, je Datensatz eines
	 */
	protected async doPatch(partials: List<Partial<TDaten>>): Promise<void> {
		throw new DeveloperNotificationException("Das Patchen mehrerer Datensätze wird nicht unterstützt.");
	}

	/**
	 * Diese Methode muss überschrieben werden und erzeugt den Proxy mit den ausstehenden Änderungen der Daten (z.B. mit
	 * Anzeige-Mappern und Bindungen für die UI).
	 *
	 * @param config   die Konfiguration des Proxies
	 *
	 * @returns der Proxy oder null, wenn die Daten nicht über einen Proxy geändert werden
	 */
	protected abstract createModel(config: MultiModelProxyConfiguration<TDaten>): TModel;

	/**
	 * Diese Methode kann überschrieben werden und übernimmt gespeicherte Änderungen in den Eintrag der Auswahlliste, damit
	 * diese (samt Filter) den neuen Stand zeigt. Die Mehrfachauswahl bleibt davon unberührt.
	 *
	 * @param eintrag   der Eintrag in der Auswahlliste
	 * @param daten     die neuen Daten zu dem Eintrag
	 */
	protected uebernehmeInEintrag(eintrag: TEintrag, daten: TDaten): void {
		// Ohne Überschreiben ist nichts zu tun
	}

	/**
	 * Diese Methode kann überschrieben werden und liefert die Bezeichnung des Datensatzes zu der ID für die Anzeige,
	 * z.B. bei den von einem Fehler der Validierung betroffenen Datensätzen. Ohne Überschreiben wird die Bezeichnung des
	 * Proxies verwendet.
	 *
	 * @param id   die ID des Datensatzes
	 *
	 * @returns die Bezeichnung oder null
	 */
	protected bezeichnungDatensatz(id: number): string | null {
		return null;
	}

	/**
	 * Gibt den Eintrag der Auswahlliste zu der ID zurück.
	 *
	 * @param id   die ID des Eintrags
	 *
	 * @returns der Eintrag
	 *
	 * @throws DeveloperNotificationException   wenn der Bereich nicht angemeldet oder der Eintrag nicht in der Auswahlliste enthalten ist
	 */
	protected getEintragOrException(id: number): TEintrag {
		const eintrag = this.auswahlOrException.getEntry(id);
		if (eintrag === null) {
			throw new DeveloperNotificationException(`Der Eintrag mit der ID ${id.toString()} ist nicht in der Auswahlliste enthalten.`);
		}
		return eintrag;
	}

	/**
	 * Gibt den Auswahl-State zurück, an dem der Bereich angemeldet ist.
	 *
	 * @throws DeveloperNotificationException   wenn der Bereich nicht angemeldet ist
	 */
	protected get auswahlOrException(): GenericAuswahlGruppenprozessHost<TEintrag> {
		if (this._auswahl === null) {
			throw new DeveloperNotificationException(`Der Bereich '${this.schluessel.name}' ist nicht angemeldet.`);
		}
		return this._auswahl;
	}


	/**
	 * Gibt den Proxy mit den ausstehenden Änderungen zurück.
	 *
	 * @returns der Proxy oder null, wenn der Bereich keinen hat
	 */
	public get model(): TModel {
		this._model ??= this.createModel({
			data: () => this.mapDaten.values(),
			getId: this._getId,
			idField: this._idField,
			patchMultiple: async partials => await this.patchAndMerge(partials),
			bezeichnung: id => this.bezeichnungDatensatz(id),
		});
		return this._model;
	}

	/**
	 * Gibt die Daten der Mehrfachauswahl zugeordnet zu deren ID zurück.
	 *
	 * @returns die Daten
	 */
	public get mapDaten(): JavaMap<number, TDaten> {
		return this._state.value.mapDaten;
	}

	/**
	 * Gibt zurück, ob die ausstehenden Änderungen des Bereiches gespeichert werden dürfen, d.h. ob die Validierung keine
	 * blockierenden Fehler meldet.
	 *
	 * @returns true, wenn das Speichern möglich ist
	 */
	public get isPatchAllowed(): boolean {
		return !this.models.some(model => model.hatBlockierendeFehler());
	}

	/**
	 * Gibt die Hinweise zu den blockierenden Fehlern der Validierung zurück, um dem Benutzer zu zeigen, warum das Speichern
	 * nicht möglich ist. Jeder Hinweis nennt die Bezeichnung des betroffenen Attributes.
	 *
	 * @returns die Hinweise, leer wenn das Speichern möglich ist
	 */
	public get patchHinweise(): string[] {
		return this.models.flatMap(model => model.patchHinweise);
	}

	/**
	 * Gibt zurück, ob im Bereich ausstehende Änderungen vorliegen.
	 *
	 * @returns true, wenn es ausstehende Änderungen gibt
	 */
	public get hasPending(): boolean {
		return this.models.some(model => model.hasPending);
	}

	/**
	 * Beschreibt die ausstehenden Änderungen aller Modelle des Bereiches für die Anzeige.
	 *
	 * @returns die Beschreibungen in der Reihenfolge der Modelle, leer wenn es keine ausstehenden Änderungen gibt
	 */
	public get pendingSummary(): string[] {
		return this.models.flatMap(model => model.pendingSummary);
	}

	/**
	 * Diese Methode kann überschrieben werden, wenn der Benutzer ausstehende Änderungen vor dem Speichern bestätigen soll,
	 * z.B. wegen Folgeänderungen an anderen Daten.
	 *
	 * @returns true, wenn gespeichert werden soll (Default)
	 */
	public async confirmPatch(): Promise<boolean> {
		return true;
	}

	/**
	 * Patcht die ausstehenden Änderungen des Bereiches für alle Datensätze der Mehrfachauswahl. Bei Erfolg werden sie
	 * verworfen, bei einem Fehler bleiben sie erhalten und der Fehler wird weitergegeben. Hat der Bereich mehrere Modelle,
	 * so werden diese nacheinander gespeichert und nach einem Fehler die folgenden nicht mehr.
	 */
	public async patchMultiple(): Promise<void> {
		for (const model of this.models) {
			await model.patchMultiple();
		}
	}

	/**
	 * Verwirft die ausstehenden Änderungen des Bereiches und damit auch die Fehler der Validierung.
	 */
	public clearPending(): void {
		for (const model of this.models) {
			model.clearPending();
		}
	}

	/**
	 * Erzeugt die Validierung für die aktuellen Daten der Mehrfachauswahl neu. Diese Methode muss ergänzt werden, wenn ein
	 * weiterer {@link MultiModelProxy} in {@link models} Validatoren hat.
	 */
	protected createValidators(): void {
		this.model?.createValidators();
	}

	/**
	 * Gibt zurück, ob der Bereich an einem Auswahl-State angemeldet ist.
	 *
	 * @returns true, wenn er angemeldet ist
	 */
	public get istAngemeldet(): boolean {
		return this._auswahl !== null;
	}

	/**
	 * Meldet den Bereich am Auswahl-State an: Die Daten der aktuellen Mehrfachauswahl werden geladen. Ab dann informiert
	 * der Orchestrator den Bereich über Änderungen der Mehrfachauswahl.
	 *
	 * @param auswahl       der Auswahl-State, aus dem der Bereich Einträge der Auswahlliste liest
	 * @param idsAuswahl    die IDs der aktuellen Mehrfachauswahl
	 */
	public async anmelden(auswahl: GenericAuswahlGruppenprozessHost<TEintrag>, idsAuswahl: List<number>): Promise<void> {
		this._auswahl = auswahl;
		const apply = await this.loadForMultiSelection(idsAuswahl);
		apply();
	}

	/**
	 * Meldet den Bereich vom Auswahl-State ab und verwirft die Daten, die ausstehenden Änderungen und die Validierung.
	 */
	public abmelden(): void {
		this._auswahl = null;
		this.clearPending();
		this.setPatchedDefaultState({ mapDaten: new HashMap<number, TDaten>() });
		this.createValidators();
	}

	/**
	 * Lädt die Daten der übergebenen Mehrfachauswahl, ohne sie zu übernehmen. Es werden nur die Daten nachgeladen, die
	 * noch nicht vorliegen. Daten von Einträgen, die nicht mehr ausgewählt sind, werden bei der Übernahme entfernt. Ändert
	 * sich dadurch die Menge der ausgewählten Einträge, so werden die ausstehenden Änderungen verworfen. Nach der Übernahme
	 * steht die Mehrfachauswahl fest und die Validierung wird für deren Datensätze erzeugt.
	 *
	 * @param idsAuswahl   die IDs der Einträge der Mehrfachauswahl
	 *
	 * @returns eine Promise mit der Funktion, welche die geladenen Daten übernimmt
	 */
	public async loadForMultiSelection(idsAuswahl: List<number>): Promise<() => void> {
		const currentSelection = this._state.value.mapDaten;
		const newSelection = new HashMap<number, TDaten>();
		const delta = new ArrayList<number>();
		for (const id of idsAuswahl) {
			const daten = currentSelection.get(id);
			if (daten === null) {
				delta.add(id);
			} else {
				newSelection.put(id, daten);
			}
		}

		let deltaDaten: Iterable<TDaten> = [];
		if (!delta.isEmpty()) {
			const geladen = await this.ladeDatenMultiple(delta);
			if (geladen === null) {
				throw new DeveloperNotificationException("Fehler beim Laden der Daten. Es konnten keine Daten zu den ausgewählten Einträgen geladen werden.");
			}
			deltaDaten = geladen;
		}

		return () => {
			for (const daten of deltaDaten) {
				newSelection.put(this._getId(daten), daten);
			}
			// Die ausstehenden Änderungen gelten nur für die Auswahl, für die sie gesetzt wurden
			if (!GruppenprozessBereich.hasSameKeys(this._state.value.mapDaten, newSelection)) {
				this.clearPending();
			}
			this.setPatchedState({ mapDaten: newSelection });
			this.createValidators();
		};
	}

	/**
	 * Vergleicht, ob zwei Maps dieselben Schlüssel haben.
	 *
	 * @param a   die erste Map
	 * @param b   die zweite Map
	 *
	 * @returns true, wenn beide Maps dieselben Schlüssel haben
	 */
	private static hasSameKeys(a: JavaMap<number, unknown>, b: JavaMap<number, unknown>): boolean {
		if (a.size() !== b.size()) {
			return false;
		}
		for (const id of a.keySet()) {
			if (!b.containsKey(id)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Sendet die Teilobjekte an den Server und übernimmt die geänderten Werte in die Daten der Mehrfachauswahl, damit
	 * nicht alle Daten neu geladen werden müssen.
	 *
	 * @param partials   die Teilobjekte, je Datensatz eines
	 */
	protected async patchAndMerge(partials: List<Partial<TDaten>>): Promise<void> {
		await this.doPatch(partials);
		for (const partial of partials) {
			const id = partial[this._idField] as number;
			const aktuell = this.mapDaten.get(id);
			if (aktuell !== null) {
				const daten = { ...aktuell, ...partial };
				this.mapDaten.put(id, daten);
				const eintrag = this._auswahl?.getEntry(id) ?? null;
				if (eintrag !== null) {
					this.uebernehmeInEintrag(eintrag, daten);
				}
			}
		}
		this.commit();
		this._auswahl?.commit();
	}

}
