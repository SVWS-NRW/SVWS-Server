import { shallowRef } from "vue";

import type { BasicValidator } from "@core/asd/validate/BasicValidator";
import { ValidatorFehler } from "@core/asd/validate/ValidatorFehler";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";

/** Die Klasse eines ASD-Subvalidators, dessen Fehler die Meldungen eines blockierenden Validators ersetzen können */
export type AsdSubvalidatorClass = new (...args: never[]) => BasicValidator;

/** Prüfschritte unterhalb dieses Wertes kennzeichnen unerwartete Fehler, z. B. Exceptions bei der Validierung */
const MIN_REGULAR_PRUEFSCHRITT = 0;

/**
 * Das Ergebnis eines einzelnen Validators bei einem Validierungslauf
 */
interface ValidatorResult<T extends object> {

	/** Der Validator */
	validator: BasicValidator;

	/** Die Prop, welcher die Fehler des Validators zugeordnet werden */
	prop: keyof T;

	/** Die Fehler des Validators aus dem letzten Lauf */
	fehler: List<ValidatorFehler>;

}

/**
 * Eine interne Klasse für den Fehlerzustand der Validierung
 */
class ModelProxyValidationResult<T extends object> {

	/** Die Listen der Fehler bei den Validierungen für die einzelnen Props */
	props = new Map<keyof T, List<ValidatorFehler>>();

	/** Die Gesamtmenge der Fehler aller Props */
	all = new ArrayList<ValidatorFehler>();

	/** Die Listen der blockierenden Fehler für die einzelnen Props */
	propsBlocking = new Map<keyof T, List<ValidatorFehler>>();

	/** Die Gesamtmenge der blockierenden Fehler aller Props */
	allBlocking = new ArrayList<ValidatorFehler>();

}

/**
 * Diese Klasse handhabt die Validierung der einzelnen Attribute für einen ModelProxy.
 */
export class ModelProxyValidation<T extends object> {

	/** Gibt an, ob eine automatische Revalidierung ausgeführt wird, wenn ein neuer Validator hinzugefügt wird. */
	private readonly autoRevalidate: boolean;

	/** Ein Zuordnung einer Prop zu einem Validator, welcher die Validatorfehler zugewiesen werden. */
	private readonly mapPropByValidator = new Map<BasicValidator, keyof T>();

	/** Ein Zuordnung der Props, welche bei Ännderung das ausführen des Validator anstoßen. */
	private readonly mapPropsByValidator = new Map<BasicValidator, Set<keyof T>>();

	/** Die Menge an blockierenden Validatoren */
	private readonly setOfBlockingValidators = new Set<BasicValidator>();

	/** Die Klassen der ASD-Subvalidatoren, deren Fehler die Meldungen eines blockierenden Validators ersetzen */
	private readonly mapAsdSubvalidatorClassesByValidator = new Map<BasicValidator, ReadonlyArray<AsdSubvalidatorClass>>();

	/** Das Ergebnis der Validierieung mit den Fehlerlisten */
	private readonly result = shallowRef(new ModelProxyValidationResult<T>());

	/** Die Menge an props, bei denen die Validierung deaktiviert wurde */
	private readonly setOfDisabledPropValidations = new Set<keyof T>();


	/**
	 * Der Konstruktor zur Initialisierung der Validierung für das Model-Proxy
	 *
	 * @param autoRevalidate                  gibt an, ob eine automatische Revalidierung ausgeführt wird, wenn ein neuer
	 *                                        Validator hinzugefügt wird
	 * @param listOfDisabledPropValidations   eine Menge von Props, wo die Validierung ausgeschaltet wird
	 */
	public constructor(autoRevalidate: boolean, listOfDisabledPropValidations: Iterable<keyof T>) {
		this.autoRevalidate = autoRevalidate;
		for (const prop of listOfDisabledPropValidations) {
			this.setOfDisabledPropValidations.add(prop);
		}
	}

	/**
	 * Fügt einen neuen Validator zur automatischen Validierung bei allen angegebenen Attributen hinzu.
	 * Die einzelnen Fehler werden dabei der ersten Prop in der Liste zugeordnet.
	 *
	 * @param validator    der hinzuzufügende Validator
	 * @param isBlocking   gibt an, dass Fehler von diesem Validator das automatische Patchen, der Daten blockieren soll.
	 * @param prop         das Attribut des Proxies, bei welchem der Validator ausgeführt werden soll und welchem die
	 *                     Validatorfehler zugeordnet werden.
	 * @param props        die zusätzlichen Attribute des Proxies, bei welchen der Validator ausgeführt werden soll.
	 */
	public addValidator(validator: BasicValidator, isBlocking: boolean, prop: keyof T, ...props: Array<keyof T>): void {
		this.requireNotRegistered(validator);
		this.mapPropByValidator.set(validator, prop);
		this.mapPropsByValidator.set(validator, new Set<keyof T>([prop, ...props]));

		if (isBlocking) {
			this.setOfBlockingValidators.add(validator);
		}

		if (this.autoRevalidate) {
			this.validate();
		}
	}

	/**
	 * Fügt einen neuen blockierenden Validator hinzu, dessen Meldungen in der Anzeige durch die Fehler der angegebenen
	 * ASD-Subvalidatoren ersetzt werden. Ob blockiert wird, entscheidet weiterhin ausschließlich dieser Validator.
	 * Melden die ASD-Subvalidatoren bei derselben Prop einen regulären Fehler, so wird anstelle der eigenen Meldung
	 * dieser ASD-Fehler als blockierender Fehler angezeigt. Melden sie keinen Fehler, so wird die eigene Meldung angezeigt.
	 *
	 * Die ASD-Subvalidatoren sollten zusammen genau das abdecken, was der Validator prüft. Sonst gilt:
	 * - ASD prüft weniger: Solange ASD einen Fehler meldet, ist die Meldung des Validators nicht sichtbar. Was nur der
	 *   Validator erkennt, wird erst angezeigt, wenn der ASD-Fehler behoben ist.
	 * - ASD prüft mehr: Fehler, die nur ASD erkennt, werden angezeigt, blockieren aber nicht.
	 *
	 * @param validator          der hinzuzufügende blockierende Validator
	 * @param asdSubvalidators   die Klassen der ASD-Subvalidatoren, welche dieselbe Regel prüfen
	 * @param prop               das Attribut des Proxies, bei welchem der Validator ausgeführt werden soll und welchem
	 *                           die Validatorfehler zugeordnet werden.
	 * @param props              die zusätzlichen Attribute des Proxies, bei welchen der Validator ausgeführt werden soll.
	 */
	public addBlockingValidatorAsd(validator: BasicValidator, asdSubvalidators: ReadonlyArray<AsdSubvalidatorClass>,
		prop: keyof T, ...props: Array<keyof T>): void {
		if (asdSubvalidators.length === 0) {
			throw new Error("Es muss mindestens ein ASD-Subvalidator angegeben werden, welcher die Meldungen des Validators ersetzt.");
		}
		this.requireNotRegistered(validator);
		this.mapAsdSubvalidatorClassesByValidator.set(validator, asdSubvalidators);
		this.addValidator(validator, true, prop, ...props);
	}

	/**
	 * Prüft, dass der Validator noch nicht zu der Konfiguration hinzugefügt wurde.
	 *
	 * @param validator   der zu prüfende Validator
	 */
	private requireNotRegistered(validator: BasicValidator): void {
		if (this.mapPropByValidator.has(validator)) {
			throw new Error("Ein Validator sollte nur einmalig zu der Konfiguration hinzugefügt werden. Bitte fassen sie die Aufrufe zusammen.");
		}
	}

	/**
	 * Gibt alle Validatoren in der Reihenfolge zurück, wie sie eingefügt wurden.
	 *
	 * @returns ein Iterator über die Validatoren
	 */
	private get validators(): MapIterator<BasicValidator> {
		return this.mapPropByValidator.keys();
	}

	/**
	 * Gibt zurück, ob der Validator bei dem übergebenen Attribut zur Validierung eingetragen ist
	 * oder nicht.
	 *
	 * @param prop        das Attribut
	 * @param validator   der Validator
	 *
	 * @returns true, wenn der Validator den Attributwert validiert, und ansonsten false
	 */
	private isValidatorForProp(prop: keyof T, validator: BasicValidator): boolean {
		const props = this.mapPropsByValidator.get(validator) ?? new Set<keyof T>();
		return props.has(prop);
	}

	/**
	 * Gibt die Menge der Attribute zurück, welche dem übergebenen Validator zugeordnet sind.
	 *
	 * @param validator   der Validator
	 *
	 * @returns die Menge der zugeordneten Attribute
	 */
	private getPropsForValidator(validator: BasicValidator): ReadonlySet<keyof T> {
		return this.mapPropsByValidator.get(validator) ?? new Set<keyof T>;
	}

	/**
	 * Gibt die Prop zurück, welcher die Validator-Fehler zugeordnet werden
	 *
	 * @param validator   der Validator
	 *
	 * @returns das Attribut oder null bei einem internen Fehler
	 */
	private getPropForValidatorResults(validator: BasicValidator): keyof T | null {
		return this.mapPropByValidator.get(validator) ?? null;
	}

	/**
	 * Prüft, ob es mindestens ein Attribut bei dem Validator gibt, für welches die
	 * Validierung nicht deaktiviert wurde.
	 *
	 * @param validator   der zu prüfuende Validator
	 *
	 * @returns true, wenn der Validator irgendwo aktiv ist, und ansonsten false
	 */
	private checkValidatorEnabled(validator: BasicValidator): boolean {
		for (const prop of this.getPropsForValidator(validator)) {
			if (!this.setOfDisabledPropValidations.has(prop)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Führt die Validierung aus und aktualisiert die Fehlerlisten.
	 *
	 * @param propFilter   falls hier ein Attribut angegeben wird, so wird die Validierung eingeschränkt auf die Validatoren
	 *                     dieses Attributes augeführt
	 */
	public validate(propFilter?: keyof T): void {
		const validatorResults = this.runValidators(propFilter);
		// Setze die Fehlerlisten neu, um die Reaktivität bei Zugriff auf die Validierungsergebnisse zu gewährleisten
		this.result.value = this.createResult(validatorResults);
	}

	/**
	 * Führt die Validatoren aus und gibt deren Ergebnisse für alle Props zurück, bei denen die Validierung aktiv ist.
	 * Validatoren, welche aufgrund des Filters nicht ausgeführt werden, liefern die Fehler ihres letzten Laufs.
	 *
	 * @param propFilter   falls hier ein Attribut angegeben wird, so werden nur die Validatoren dieses Attributes ausgeführt
	 *
	 * @returns die Ergebnisse der Validatoren in der Reihenfolge, in der sie hinzugefügt wurden
	 */
	private runValidators(propFilter?: keyof T): Array<ValidatorResult<T>> {
		const validatorResults = new Array<ValidatorResult<T>>();
		for (const validator of this.validators) {
			// Prüfe, ob der Validator überhaupt eine Prop hat, wo die Prüfung nicht deaktiviert ist
			if (!this.checkValidatorEnabled(validator)) {
				continue;
			}

			// Prüfe, ob der Validator ausgeführt werden soll - ist nötig, falls gefiltert wird
			if ((propFilter === undefined) || this.isValidatorForProp(propFilter, validator)) {
				validator.run();
			}

			// Ignoriere alle props, bei denen die Validierung deaktiviert wurde - diese erhalten keine Fehlermeldung, selbst wenn die Validierung ausgeführt wurde
			const prop = this.getPropForValidatorResults(validator);
			if ((prop === null) || this.setOfDisabledPropValidations.has(prop)) {
				continue;
			}
			validatorResults.push({ validator, prop, fehler: validator.getFehler() });
		}
		return validatorResults;
	}

	/**
	 * Stellt die Fehlerlisten aus den Ergebnissen der Validatoren zusammen. Die blockierenden Fehlerlisten enthalten
	 * ausschließlich die Fehler der blockierenden Validatoren. In den angezeigten Fehlerlisten werden die Meldungen eines
	 * blockierenden Validators ggf. durch blockierende Kopien der zugehörigen ASD-Fehler ersetzt.
	 *
	 * @param validatorResults   die Ergebnisse der Validatoren
	 *
	 * @returns das Ergebnis der Validierung
	 */
	private createResult(validatorResults: Array<ValidatorResult<T>>): ModelProxyValidationResult<T> {
		const result = new ModelProxyValidationResult<T>();
		const blockingCopyByAsdFehler = new Map<ValidatorFehler, ValidatorFehler>();
		const hiddenResults = new Set<ValidatorResult<T>>();

		for (const validatorResult of validatorResults.filter(e => this.setOfBlockingValidators.has(e.validator))) {
			this.addBlockingFehler(result, validatorResult);
			const fehlerAsdSubvalidator = this.getFehlerFromAsdSubvalidators(validatorResult, validatorResults);
			if (fehlerAsdSubvalidator.length > 0) {
				hiddenResults.add(validatorResult);
				fehlerAsdSubvalidator.forEach(fehler => blockingCopyByAsdFehler.set(fehler, ModelProxyValidation.createBlockingFehlerCopy(fehler)));
			}
		}

		for (const validatorResult of validatorResults.filter(e => !hiddenResults.has(e))) {
			for (const fehler of validatorResult.fehler) {
				this.addDisplayedFehler(result, validatorResult.prop, blockingCopyByAsdFehler.get(fehler) ?? fehler);
			}
		}
		return result;
	}

	/**
	 * Markiert die Fehler eines blockierenden Validators als blockierend und trägt sie in die blockierenden
	 * Fehlerlisten ein.
	 *
	 * @param result            das Ergebnis der Validierung
	 * @param validatorResult   das Ergebnis des blockierenden Validators
	 */
	private addBlockingFehler(result: ModelProxyValidationResult<T>, validatorResult: ValidatorResult<T>): void {
		for (const fehler of validatorResult.fehler) {
			fehler.setBlocking();
		}
		ModelProxyValidation.getOrCreateFehlerList(result.propsBlocking, validatorResult.prop).addAll(validatorResult.fehler);
		result.allBlocking.addAll(validatorResult.fehler);
	}

	/**
	 * Trägt einen Fehler in die angezeigten Fehlerlisten ein.
	 *
	 * @param result   das Ergebnis der Validierung
	 * @param prop     die Prop, welcher der Fehler zugeordnet ist
	 * @param fehler   der Fehler
	 */
	private addDisplayedFehler(result: ModelProxyValidationResult<T>, prop: keyof T, fehler: ValidatorFehler): void {
		ModelProxyValidation.getOrCreateFehlerList(result.props, prop).add(fehler);
		result.all.add(fehler);
	}

	/**
	 * Ermittelt die ASD-Fehler, welche die Meldungen des blockierenden Validators in der Anzeige ersetzen. Dies sind
	 * die regulären Fehler der zugeordneten ASD-Subvalidatoren bei derselben Prop, sofern der blockierende Validator
	 * selbst Fehler gemeldet hat.
	 *
	 * @param validatorResult    das Ergebnis des blockierenden Validators
	 * @param validatorResults   die Ergebnisse aller Validatoren
	 *
	 * @returns die ASD-Fehler, welche die Meldungen ersetzen, ggf. leer
	 */
	private getFehlerFromAsdSubvalidators(validatorResult: ValidatorResult<T>, validatorResults: Array<ValidatorResult<T>>): Array<ValidatorFehler> {
		const asdSubvalidators = this.mapAsdSubvalidatorClassesByValidator.get(validatorResult.validator);
		if ((asdSubvalidators === undefined) || validatorResult.fehler.isEmpty()) {
			return [];
		}
		return validatorResults
			.filter(e => (e.prop === validatorResult.prop) && !this.setOfBlockingValidators.has(e.validator))
			.flatMap(e => [...e.fehler])
			.filter(fehler => ModelProxyValidation.isFehlerFromSomeAsdSubvalidator(fehler, asdSubvalidators));
	}

	/**
	 * Prüft, ob der Fehler ein regulärer Fehler eines der angegebenen ASD-Subvalidatoren ist. Unerwartete Fehler,
	 * z. B. aufgrund einer Exception im ASD-Validator, ersetzen keine Meldungen.
	 *
	 * @param fehler             der zu prüfende Fehler
	 * @param asdSubvalidators   die Klassen der ASD-Subvalidatoren
	 *
	 * @returns true, wenn der Fehler von einem der angegebenen ASD-Subvalidatoren stammt, und ansonsten false
	 */
	private static isFehlerFromSomeAsdSubvalidator(fehler: ValidatorFehler, asdSubvalidators: ReadonlyArray<AsdSubvalidatorClass>): boolean {
		if (fehler.getPruefschritt() < MIN_REGULAR_PRUEFSCHRITT) {
			return false;
		}
		const validator = fehler.getValidator();
		return asdSubvalidators.some(asdSubvalidatorClass => validator instanceof asdSubvalidatorClass);
	}

	/**
	 * Erzeugt eine blockierende Kopie des ASD-Fehlers für die Anzeige. Der ursprüngliche ASD-Fehler wird nicht
	 * verändert, damit die ASD-Validierung selbst nie als blockierend gekennzeichnet wird.
	 *
	 * @param fehler   der ASD-Fehler
	 *
	 * @returns die blockierende Kopie des Fehlers
	 */
	private static createBlockingFehlerCopy(fehler: ValidatorFehler): ValidatorFehler {
		const validator = fehler.getValidator();
		if (validator === null) {
			throw new Error("Ein ASD-Fehler ohne zugehörigen Validator kann nicht als blockierender Fehler angezeigt werden.");
		}
		const copy = new ValidatorFehler(validator, fehler.getPruefschritt(), fehler.getFehlermeldung() ?? "");
		copy.setBlocking();
		return copy;
	}

	/**
	 * Gibt die Fehlerliste der Prop aus der Map zurück und legt diese an, falls sie noch nicht existiert.
	 *
	 * @param map    die Map mit den Fehlerlisten
	 * @param prop   die Prop
	 *
	 * @returns die Fehlerliste der Prop
	 */
	private static getOrCreateFehlerList<T>(map: Map<keyof T, List<ValidatorFehler>>, prop: keyof T): List<ValidatorFehler> {
		let fehlerListe = map.get(prop);
		if (fehlerListe === undefined) {
			fehlerListe = new ArrayList<ValidatorFehler>();
			map.set(prop, fehlerListe);
		}
		return fehlerListe;
	}


	/**
	 * Gibt alle Fehler für ein bestimmtes Attribut zurück, welche bei der Validierung aufgetreten sind.
	 *
	 * @param prop   das Attribut, für welches die Fehlerliste erzeugt werden soll
	 *
	 * @returns die Fehlerliste für das Attribut
	 */
	public getFehler(prop: keyof T): List<ValidatorFehler> {
		const fehlerListe = this.result.value.props.get(prop);
		if (fehlerListe === undefined) {
			return new ArrayList<ValidatorFehler>();
		}
		return fehlerListe;
	}

	/**
	 * Gibt alle Fehler zurück, die bei den Validierungen aller Attribute aufgetreten sind.
	 *
	 * @returns die Fehlerliste mit allen Fehlern in Bezug auf das Proxy-DTO
	 */
	public getAlleFehler(): List<ValidatorFehler> {
		return this.result.value.all;
	}

	/**
	 * Gibt alle blockierenden Fehler für ein bestimmtes Attribut zurück, welche bei der Validierung aufgetreten sind.
	 *
	 * @param prop   das Attribut, für welches die Fehlerliste erzeugt werden soll
	 *
	 * @returns die Fehlerliste mit allen blockierenden Fehlern für das Attribut
	 */
	public getBlockierendeFehler(prop: keyof T): List<ValidatorFehler> {
		return this.result.value.propsBlocking.get(prop) ?? new ArrayList<ValidatorFehler>();
	}

	/**
	 * Gibt alle blockierenden Fehler des Proxies zurück, Welcher bei den Validierungen aller Attribute
	 * aufgetreten sind.
	 *
	 * @returns die Fehlerliste mit allen blockierenden Fehlern in Bezug auf das Proxy-DTO
	 */
	public getAlleBlockierendenFehler(): List<ValidatorFehler> {
		return this.result.value.allBlocking;
	}

	/**
	 * Aktiviert die Validierung für das übergebene Attribut.
	 *
	 * @param prop   das Attribut
	 */
	public enable(prop: keyof T): void {
		const removed = this.setOfDisabledPropValidations.delete(prop);
		if (removed) {
			this.validate(prop);
		}
	}

	/**
	 * Dektiviert die Validierung für das übergebene Attribut.
	 *
	 * @param prop   das Attribut
	 */
	public disable(prop: keyof T): void {
		if (!this.setOfDisabledPropValidations.has(prop)) {
			this.setOfDisabledPropValidations.add(prop);
			this.validate(prop);
		}
	}

	/**
	 * Wechselt den Status für das übergebene Attribut, ob eine Valididerung
	 * stattfindet oder nicht.
	 *
	 * @param prop   das Attribut
	 */
	public toggle(prop: keyof T): void {
		if (this.setOfDisabledPropValidations.has(prop)) {
			this.setOfDisabledPropValidations.delete(prop);
		} else {
			this.setOfDisabledPropValidations.add(prop);
		}
		this.validate(prop);
	}

}
