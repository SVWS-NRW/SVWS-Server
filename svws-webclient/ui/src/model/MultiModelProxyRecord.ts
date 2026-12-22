import type { BasicValidator } from "@core/asd/validate/BasicValidator";

import type { AsdSubvalidatorClass, MultiModelProxyValidation, MultiModelProxyValidatorConfiguration } from "./MultiModelProxyValidation";


/**
 * Ein Datensatz der Mehrfachauswahl eines {@link MultiModelProxy} für das Anmelden von Validatoren. Die Sicht
 * {@link proxy} kombiniert die Daten des Datensatzes mit den ausstehenden Änderungen und entspricht damit dem Proxy
 * des {@link ModelProxy}.
 *
 * @typeParam T   der Typ der Datensätze
 */
export class MultiModelProxyRecord<T extends object> {

	/** Die ID des Datensatzes */
	public readonly id: number;

	/** Liefert die Sicht aus den Daten und den ausstehenden Änderungen */
	private readonly _proxy: () => T;

	/** Die Validierung, bei der die Validatoren angemeldet werden */
	private readonly _validation: MultiModelProxyValidation<T>;


	/**
	 * Erzeugt einen Datensatz für das Anmelden von Validatoren.
	 *
	 * @param id           die ID des Datensatzes
	 * @param proxy        liefert die Sicht aus den Daten und den ausstehenden Änderungen
	 * @param validation   die Validierung, bei der die Validatoren angemeldet werden
	 */
	public constructor(id: number, proxy: () => T, validation: MultiModelProxyValidation<T>) {
		this.id = id;
		this._proxy = proxy;
		this._validation = validation;
	}

	/**
	 * Gibt die Sicht auf den Datensatz zurück: seine Daten kombiniert mit den ausstehenden Änderungen. Die Sicht ist nur
	 * für das Lesen gedacht.
	 *
	 * @returns die Sicht auf den Datensatz
	 */
	public get proxy(): Readonly<T> {
		return this._proxy();
	}

	/**
	 * Fügt einen neuen Validator zur Validierung bei allen angegebenen Attributen hinzu. Dieser Validator verhindert nicht
	 * das Speichern der Daten.
	 *
	 * @param validator   der hinzuzufügende Validator
	 * @param prop        das Attribut, bei welchem der Validator ausgeführt werden soll und welchem die Validatorfehler zugeordnet werden.
	 * @param props       die zusätzlichen Attribute, bei welchen der Validator ausgeführt werden soll.
	 */
	public addValidator(validator: BasicValidator, prop: keyof T, ...props: Array<keyof T>): void {
		this._validation.addValidator(this.id, validator, { isBlocking: false, props: [prop, ...props] });
	}

	/**
	 * Fügt einen neuen Validator zur Validierung bei allen angegebenen Attributen hinzu. Dieser Validator verhindert das
	 * Speichern der Daten.
	 *
	 * @param validator   der hinzuzufügende Validator
	 * @param prop        das Attribut, bei welchem der Validator ausgeführt werden soll und welchem die Validatorfehler zugeordnet werden.
	 * @param props       die zusätzlichen Attribute, bei welchen der Validator ausgeführt werden soll.
	 */
	public addBlockingValidator(validator: BasicValidator, prop: keyof T, ...props: Array<keyof T>): void {
		this._validation.addValidator(this.id, validator, { isBlocking: true, props: [prop, ...props] });
	}

	/**
	 * Fügt einen neuen blockierenden Validator hinzu, dessen Meldungen in der Anzeige durch die Fehler der angegebenen
	 * ASD-Subvalidatoren ersetzt werden, siehe {@link ModelProxy["addBlockingValidatorAsd"]}. Ob blockiert wird,
	 * entscheidet ausschließlich dieser Validator. Die ersetzenden ASD-Fehler werden für diesen Datensatz als blockierend
	 * angezeigt, damit die Hinweise zum Speichern dieselbe Meldung nennen wie das Attribut.
	 *
	 * @param validator          der hinzuzufügende blockierende Validator
	 * @param asdSubvalidators   die Klassen der ASD-Subvalidatoren, welche dieselbe Regel prüfen
	 * @param prop               das Attribut, bei welchem der Validator ausgeführt werden soll und welchem die Validatorfehler zugeordnet werden.
	 * @param props              die zusätzlichen Attribute, bei welchen der Validator ausgeführt werden soll.
	 */
	public addBlockingValidatorAsd(validator: BasicValidator, asdSubvalidators: ReadonlyArray<AsdSubvalidatorClass>, prop: keyof T, ...props: Array<keyof T>): void {
		this._validation.addValidator(this.id, validator, { isBlocking: true, props: [prop, ...props], asdSubvalidators });
	}

	/**
	 * Fügt einen neuen Validator mit einer eigenen Konfiguration hinzu. Damit kann er auch dann aktiv sein, wenn keines
	 * seiner Attribute aussteht, z.B. weil er zusätzlich Werte aus anderen Daten mit ausstehenden Änderungen liest.
	 *
	 * @param validator   der hinzuzufügende Validator
	 * @param config      die Konfiguration des Validators
	 */
	public addConfiguredValidator(validator: BasicValidator, config: MultiModelProxyValidatorConfiguration<T, keyof T>): void {
		this._validation.addValidator(this.id, validator, config);
	}

}
