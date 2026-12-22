import type { ComputedRef, ShallowRef, WritableComputedRef } from "vue";
import { computed, shallowRef } from "vue";

import type { ValidatorFehler } from "@core/asd/validate/ValidatorFehler";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";

import { MultiModelProxyRecord } from "./MultiModelProxyRecord";
import type { MultiModelProxyValidationFehlerDetail } from "./MultiModelProxyValidation";
import { MultiModelProxyValidation } from "./MultiModelProxyValidation";


/**
 * Die Konfiguration für einen Multi-Model-Proxy für Daten des Typs T.
 */
export interface MultiModelProxyConfiguration<T extends object> {

	/** Der Lambda-Ausdruck für den Zugriff auf die aktuellen Daten der Mehrfachauswahl, welche i.A. vom SVWS-Server stammen */
	data: () => Iterable<T>;

	/** Bestimmt die ID eines Datensatzes */
	getId: (daten: T) => number;

	/** Führt den Patch für die übergebenen Teilobjekte (je Datensatz eines) aus und wirft eine Exception, wenn dies fehlschlägt */
	patchMultiple: (partials: List<Partial<T>>) => Promise<void>;

	/** Der Name des ID-Attributes, welches in den Teilobjekten gesetzt wird (Default: "id") */
	idField?: keyof T;

	/** Mapper für Attribute, die für die Anzeige in der UI aufbereitet werden müssen */
	displayMappers?: Map<keyof T, (value: any) => any>;

	/** Die Anzeigetexte für Attribute, bei denen ein fehlender Wert eine eigene Bedeutung hat (Standard: "Keine Daten") */
	nullTexts?: Map<keyof T, string>;

	/** Die Bezeichnungen der Attribute für die Anzeige, z.B. in Hinweisen zu Validatorfehlern */
	attributBezeichnungen?: Map<keyof T, string>;

	/** Bestimmt die Bezeichnung eines Datensatzes zu seiner ID für die Anzeige, z.B. bei den von einem Validatorfehler betroffenen Datensätzen (null: Standard verwenden) */
	bezeichnung?: (id: number) => string | null;

}


/**
 * Die Konfiguration eines Attributes für die Bindung in der UI, siehe {@link MultiModelProxy.attribute}.
 *
 * @typeParam T      der Typ der Datensätze
 * @typeParam K      das Attribut der Datensätze
 * @typeParam Type   der Typ des Wertes in der UI
 */
export interface MultiModelProxyAttributeConfiguration<T extends object, K extends keyof T, Type> {

	/** Das Attribut der Datensätze */
	attr: K;

	/** Der Wert in der UI, solange keine ausstehende Änderung für das Attribut vorliegt */
	defaultValue: NoInfer<Type>;

	/** Bereitet den ausstehenden Wert für die UI auf (ohne Angabe wird er unverändert verwendet) */
	fromPending?: (value: T[K]) => Type;

	/** Wandelt den Wert der UI in den ausstehenden Wert um (ohne Angabe wird er unverändert verwendet) */
	toPending?: (value: NoInfer<Type>) => T[K] | null | undefined;

	/**
	 * Gibt an, dass ein leerer Wert (null oder "") die ausstehende Änderung zurücknimmt, statt den Wert bei allen Datensätzen
	 * zu leeren. Das wird für Eingabefelder benötigt, da diese auch von außen gesetzte Werte zurückmelden. Ein bewusst mit
	 * null ausstehender Wert (Wert leeren) bleibt dabei erhalten. (Default: false)
	 */
	emptyRemovesPending?: boolean;

}


/**
 * Ein Proxy, der den Pending-State für mehrere Datensätze (Mehrfachauswahl) verwaltet: Für jedes Attribut gibt es
 * höchstens einen ausstehenden Wert, der für alle Datensätze der Mehrfachauswahl gilt. Er hält die Häufigkeit der
 * aktuellen Werte für die Anzeige und erzeugt die Teilobjekte für das Patchen. Ändert sich die Auswahl, so muss der
 * Aufrufer das Pending mit {@link clearPending} verwerfen. Er ist das Pendant zum {@link ModelProxy} für eine Liste von
 * Datensätzen.
 *
 * Validatoren werden je Datensatz in der überschreibbaren Methode {@link addValidatoren} angemeldet. Der Aufrufer erzeugt
 * die Validierung mit {@link createValidators}, sobald die Daten der Mehrfachauswahl feststehen. Ein Validator ist nur
 * aktiv, wenn für eines seiner Attribute eine ausstehende Änderung vorliegt. Gleiche Fehler mehrerer Datensätze werden
 * zusammengefasst.
 *
 * @typeParam T   der Typ der Datensätze
 */
export class MultiModelProxy<T extends object> {

	/** Bereitet einen Wahrheitswert für die Anzeige in der UI auf */
	public static readonly booleanDisplayMapper = (value: boolean): string => value ? "Ja" : "Nein";

	/** Formatiert ein Datum (ISO-String) als String für die Anzeige in der UI */
	public static readonly dateDisplayMapper = (value: string): string => new Date(value).toLocaleDateString("de-DE", {
		day: "2-digit",
		month: "2-digit",
		year: "numeric",
	});

	/** Die Konfiguration des Proxies */
	private readonly _config: MultiModelProxyConfiguration<T>;

	/** Der Name des ID-Attributes in den Teilobjekten */
	private readonly _idField: keyof T;

	/** Die ausstehenden Werte; das Objekt wird bei Änderungen ersetzt, damit die Reaktivität erhalten bleibt */
	private readonly _pending: ShallowRef<Partial<T>> = shallowRef({});

	/** Die aktuellen Daten zugeordnet zu ihrer ID */
	private readonly _datenById: ComputedRef<Map<number, T>>;

	/** Die Validierung der Datensätze */
	private readonly _validation: MultiModelProxyValidation<T>;


	/**
	 * Erzeugt einen neuen Proxy ohne ausstehende Änderungen.
	 *
	 * @param config   die Konfiguration
	 */
	public constructor(config: MultiModelProxyConfiguration<T>) {
		this._config = config;
		this._idField = config.idField ?? ("id" as keyof T);
		this._datenById = computed(() => {
			const map = new Map<number, T>();
			for (const daten of this._config.data()) {
				map.set(this._config.getId(daten), daten);
			}
			return map;
		});
		this._validation = new MultiModelProxyValidation<T>(attr => this.isPending(attr));
	}

	/**
	 * Gibt die ausstehenden Werte zurück.
	 *
	 * @returns die ausstehenden Werte
	 */
	public get pending(): Partial<T> {
		return this._pending.value;
	}

	/**
	 * Gibt zurück, ob mindestens eine ausstehende Änderung vorliegt.
	 *
	 * @returns true, wenn es ausstehende Änderungen gibt
	 */
	public get hasPending(): boolean {
		return Object.keys(this._pending.value).length > 0;
	}

	/**
	 * Gibt die Anzahl der Datensätze der Mehrfachauswahl zurück.
	 *
	 * @returns die Anzahl der Datensätze
	 */
	public get count(): number {
		return this._datenById.value.size;
	}

	/**
	 * Gibt zurück, ob für das Attribut eine ausstehende Änderung vorliegt (auch mit dem Wert null).
	 *
	 * @param attr   das Attribut
	 *
	 * @returns true, wenn eine Änderung vorliegt
	 */
	public isPending(attr: keyof T): boolean {
		return attr in this._pending.value;
	}

	/**
	 * Setzt den ausstehenden Wert für das Attribut. Er gilt für alle Datensätze der Mehrfachauswahl.
	 *
	 * @param attr    das Attribut
	 * @param value   der neue Wert
	 */
	public setPending<K extends keyof T>(attr: K, value: T[K] | null): void {
		this._pending.value = { ...this._pending.value, [attr]: value };
		this._validation.validate(attr);
	}

	/**
	 * Entfernt die ausstehende Änderung für das Attribut.
	 *
	 * @param attr   das Attribut
	 */
	public removePending(attr: keyof T): void {
		if (!this.isPending(attr)) {
			return;
		}
		const { [attr]: _, ...rest } = this._pending.value;
		this._pending.value = rest as Partial<T>;
		this._validation.validate(attr);
	}

	/**
	 * Verwirft alle ausstehenden Änderungen.
	 */
	public clearPending(): void {
		if (this.hasPending) {
			this._pending.value = {};
			this._validation.validate();
		}
	}

	/**
	 * Bestimmt, wie viele Datensätze der Mehrfachauswahl welchen aktuellen Wert für das Attribut haben. Fehlende
	 * Werte werden unter null gezählt. Die Reihenfolge ist die des ersten Auftretens.
	 *
	 * @param attr   das Attribut
	 *
	 * @returns die Anzahl der Datensätze je aktuellem Wert
	 */
	public valueCounts<K extends keyof T>(attr: K): Map<T[K] | null, number> {
		const result = new Map<T[K] | null, number>();
		for (const daten of this._config.data()) {
			const value = daten[attr] ?? null;
			result.set(value, (result.get(value) ?? 0) + 1);
		}
		return result;
	}

	/**
	 * Erzeugt für jeden Datensatz der Mehrfachauswahl ein Teilobjekt mit der ID und den ausstehenden Werten.
	 *
	 * @returns die Liste der Teilobjekte, leer wenn es keine ausstehenden Änderungen gibt
	 */
	public partials(): List<Partial<T>> {
		const result = new ArrayList<Partial<T>>();
		if (!this.hasPending) {
			return result;
		}
		for (const id of this._datenById.value.keys()) {
			result.add({ [this._idField]: id, ...this._pending.value } as Partial<T>);
		}
		return result;
	}

	/**
	 * Führt den Patch mit den ausstehenden Änderungen aus. Bei Erfolg werden diese verworfen, bei einem Fehler bleiben
	 * sie erhalten und der Fehler wird weitergegeben. Liegen blockierende Fehler der Validierung vor, so wird nicht gepatcht.
	 *
	 * @throws DeveloperNotificationException, wenn blockierende Fehler vorliegen
	 * @throws Error, wenn das Patchen fehlschlägt
	 */
	public async patchMultiple(): Promise<void> {
		if (!this.hasPending) {
			return;
		}
		if (this.hatBlockierendeFehler()) {
			throw new DeveloperNotificationException("Die ausstehenden Änderungen dürfen wegen blockierender Fehler der Validierung nicht gespeichert werden.");
		}
		await this._config.patchMultiple(this.partials());
		this.clearPending();
	}

	/**
	 * Bereitet einen Wert des Attributes für die Anzeige auf. Ohne Mapper wird der Wert unverändert zurückgegeben.
	 *
	 * @param attr    das Attribut
	 * @param value   der Wert
	 *
	 * @returns der aufbereitete Wert
	 */
	public displayText(attr: keyof T, value: any): any {
		const mapper = this._config.displayMappers?.get(attr);
		return (mapper === undefined) ? value : mapper(value);
	}

	/**
	 * Gibt den Text zurück, der für einen fehlenden Wert (null) des Attributes angezeigt wird.
	 *
	 * @param attr   das Attribut
	 *
	 * @returns der Anzeigetext
	 */
	public nullText(attr: keyof T): string {
		return this._config.nullTexts?.get(attr) ?? "Keine Daten";
	}

	/**
	 * Beschreibt die ausstehenden Änderungen für die Anzeige, je Attribut in der Form "Bezeichnung: Wert", z.B. in einem Tooltip.
	 *
	 * @returns die Beschreibungen in der Reihenfolge der Änderungen, leer wenn es keine ausstehenden Änderungen gibt
	 */
	public get pendingSummary(): string[] {
		return (Object.keys(this._pending.value) as Array<keyof T>).map(attr => {
			const value = this._pending.value[attr] ?? null;
			const text = (value === null) ? this.nullText(attr) : String(this.displayText(attr, value));
			return `${this.attributBezeichnung(attr)}: ${text}`;
		});
	}

	/**
	 * Gibt die Bezeichnung des Attributes für die Anzeige zurück. Ohne konfigurierte Bezeichnung wird der Name des
	 * Attributes verwendet.
	 *
	 * @param attr   das Attribut
	 *
	 * @returns die Bezeichnung
	 */
	public attributBezeichnung(attr: keyof T): string {
		return this._config.attributBezeichnungen?.get(attr) ?? String(attr);
	}

	/**
	 * Gibt die Bezeichnung des Datensatzes zu der ID für die Anzeige zurück. Ohne konfigurierte Bezeichnung (oder wenn
	 * diese null liefert) wird die ID verwendet.
	 *
	 * @param id   die ID des Datensatzes
	 *
	 * @returns die Bezeichnung
	 */
	public bezeichnung(id: number): string {
		return this._config.bezeichnung?.(id) ?? `ID ${id}`;
	}

	/**
	 * Diese Methode kann überschrieben werden, um Validatoren für einen Datensatz der Mehrfachauswahl anzumelden. Sie wird
	 * von {@link createValidators} für jeden Datensatz aufgerufen. Die Validatoren lesen die Werte über die Sicht
	 * {@link MultiModelProxyRecord.proxy} des Datensatzes.
	 *
	 * @param record   der Datensatz
	 */
	protected addValidatoren(record: MultiModelProxyRecord<T>): void {
		// Ohne Überschreiben gibt es keine Validatoren
	}

	/**
	 * Erzeugt die Validierung für die aktuellen Daten neu: Die bisherigen Validatoren werden verworfen und für jeden
	 * Datensatz werden die Validatoren mit {@link addValidatoren} angemeldet. Danach wird validiert. Die Methode muss
	 * aufgerufen werden, sobald die Daten der Mehrfachauswahl feststehen.
	 */
	public createValidators(): void {
		const ids = [...this._datenById.value.keys()];
		this._validation.reset(ids);
		for (const id of ids) {
			this.addValidatoren(new MultiModelProxyRecord<T>(id, () => this.view(id), this._validation));
		}
		this._validation.validate();
	}

	/**
	 * Gibt die Sicht auf einen Datensatz zurück: seine Daten kombiniert mit den ausstehenden Änderungen.
	 *
	 * @param id   die ID des Datensatzes
	 *
	 * @returns die Sicht
	 *
	 * @throws DeveloperNotificationException, wenn der Datensatz nicht zu den aktuellen Daten gehört
	 */
	private view(id: number): T {
		const daten = this._datenById.value.get(id);
		if (daten === undefined) {
			throw new DeveloperNotificationException(`Der Datensatz mit der ID ${id} gehört nicht zu den aktuellen Daten. Die Validierung muss nach einer Änderung der Daten neu erzeugt werden.`);
		}
		return { ...daten, ...this._pending.value };
	}

	/**
	 * Führt die Validierung aller Datensätze aus und aktualisiert die Fehlerlisten.
	 */
	public validate(): void {
		this._validation.validate();
	}

	/**
	 * Gibt die zusammengefassten Fehler für ein Attribut zurück. Betrifft ein Fehler nicht alle Datensätze, so nennt die
	 * Meldung die Anzahl der betroffenen Datensätze.
	 *
	 * @param attr   das Attribut
	 *
	 * @returns die Fehlerliste für das Attribut
	 */
	public getFehler(attr: keyof T): List<ValidatorFehler> {
		return this._validation.getFehler(attr);
	}

	/**
	 * Gibt die zusammengefassten Fehler für ein Attribut mit den IDs der betroffenen Datensätze zurück.
	 *
	 * @param attr   das Attribut
	 *
	 * @returns die Fehler mit den IDs der betroffenen Datensätze
	 */
	public getFehlerDetails(attr: keyof T): MultiModelProxyValidationFehlerDetail[] {
		return this._validation.getFehlerDetails(attr);
	}

	/**
	 * Gibt die zusammengefassten Fehler aller Attribute zurück.
	 *
	 * @returns die Fehlerliste
	 */
	public getAlleFehler(): List<ValidatorFehler> {
		return this._validation.getAlleFehler();
	}

	/**
	 * Gibt zurück, ob bei der Validierung mindestens ein Fehler aufgetreten ist.
	 *
	 * @returns true, wenn mindestens ein Fehler aufgetreten ist, und ansonsten false
	 */
	public hatFehler(): boolean {
		return this._validation.hatFehler();
	}

	/**
	 * Gibt die zusammengefassten blockierenden Fehler für ein Attribut zurück.
	 *
	 * @param attr   das Attribut
	 *
	 * @returns die Fehlerliste mit den blockierenden Fehlern für das Attribut
	 */
	public getBlockierendeFehler(attr: keyof T): List<ValidatorFehler> {
		return this._validation.getBlockierendeFehler(attr);
	}

	/**
	 * Gibt die zusammengefassten blockierenden Fehler aller Attribute zurück.
	 *
	 * @returns die Fehlerliste mit allen blockierenden Fehlern
	 */
	public getAlleBlockierendenFehler(): List<ValidatorFehler> {
		return this._validation.getAlleBlockierendenFehler();
	}

	/**
	 * Gibt zurück, ob bei der Validierung mindestens ein blockierender Fehler aufgetreten ist.
	 *
	 * @returns true, wenn mindestens ein blockierender Fehler aufgetreten ist, und ansonsten false
	 */
	public hatBlockierendeFehler(): boolean {
		return this._validation.hatBlockierendeFehler();
	}

	/**
	 * Gibt die zusammengefassten blockierenden Fehler je Attribut zurück. Attribute ohne blockierende Fehler sind nicht enthalten.
	 *
	 * @returns die blockierenden Fehler je Attribut
	 */
	public getBlockierendeFehlerByAttribute(): Map<keyof T, List<ValidatorFehler>> {
		return this._validation.getBlockierendeFehlerByAttribute();
	}

	/**
	 * Gibt die Hinweise zu den blockierenden Fehlern zurück, um dem Benutzer zu zeigen, warum das Speichern nicht möglich
	 * ist. Jeder Hinweis nennt die Bezeichnung des betroffenen Attributes.
	 *
	 * @returns die Hinweise, leer wenn das Speichern möglich ist
	 */
	public get patchHinweise(): string[] {
		const hinweise: string[] = [];
		for (const [attr, fehlerListe] of this.getBlockierendeFehlerByAttribute()) {
			for (const fehler of fehlerListe) {
				hinweise.push(`${this.attributBezeichnung(attr)}: ${fehler.getFehlermeldung() ?? ""}`);
			}
		}
		return hinweise;
	}

	/**
	 * Erzeugt ein computed für ein Attribut für die Bindung in der UI. Lesen liefert den Default ohne Pending, sonst
	 * den (aufbereiteten) ausstehenden Wert. Schreiben setzt den (umgewandelten) Wert als ausstehende Änderung. Der Typ
	 * des Wertes in der UI ist der Typ des Attributes, solange kein Mapper angegeben ist.
	 *
	 * @param config   die Konfiguration des Attributes
	 *
	 * @returns das computed
	 */
	public attribute<K extends keyof T, Type = T[K]>(config: MultiModelProxyAttributeConfiguration<T, K, Type>): WritableComputedRef<Type> {
		return computed<Type>({
			get: () => {
				const value = this._pending.value[config.attr];
				if (value === undefined) {
					return config.defaultValue;
				}
				return (config.fromPending === undefined) ? value as unknown as Type : config.fromPending(value as T[K]);
			},
			set: (value: Type) => {
				const pending = ((config.toPending === undefined) ? value : config.toPending(value)) as any;
				if ((config.emptyRemovesPending !== true) || ((pending ?? "") !== "")) {
					this.setPending(config.attr, pending);
				} else if (this._pending.value[config.attr] !== null) {
					this.removePending(config.attr);
				}
			},
		});
	}

}
