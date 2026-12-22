import { shallowRef } from "vue";

import type { BasicValidator } from "@core/asd/validate/BasicValidator";
import type { Validator } from "@core/asd/validate/Validator";
import { ValidatorFehler } from "@core/asd/validate/ValidatorFehler";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";


/** Die Klasse eines ASD-Subvalidators, dessen Fehler die Meldungen eines blockierenden Validators ersetzen können */
export type AsdSubvalidatorClass = new (...args: never[]) => Validator;


/** Prüfschritte unterhalb dieses Wertes kennzeichnen unerwartete Fehler, z. B. Exceptions bei der Validierung */
const MIN_REGULAR_PRUEFSCHRITT = 0;


/**
 * Die Konfiguration eines Validators für einen Datensatz, siehe {@link MultiModelProxyValidation["addValidator"]}.
 */
export interface MultiModelProxyValidatorConfiguration<T extends object, K extends keyof T> {

	/** Gibt an, ob Fehler des Validators das Speichern blockieren */
	isBlocking: boolean;

	/** Die Attribute, bei deren Änderung der Validator ausgeführt wird. Seine Fehler werden dem ersten Attribut zugeordnet. */
	props: [K, ...Array<K>];

	/** Eine optionale Prüfung, die den Validator auch ohne ausstehendes eigenes Attribut aktiv macht (z.B. bei einer Abhängigkeit zu anderen Daten) */
	isActive?: () => boolean;

	/**
	 * Die optionalen Klassen der ASD-Subvalidatoren, deren reguläre Fehler beim selben Datensatz und Attribut die Meldungen
	 * dieses blockierenden Validators in der Anzeige ersetzen, siehe {@link ModelProxyValidation["addBlockingValidatorAsd"]}.
	 * Die ersetzenden ASD-Fehler sind dann für diesen Datensatz blockierend. Ob blockiert wird, entscheidet weiterhin
	 * ausschließlich dieser Validator.
	 */
	asdSubvalidators?: ReadonlyArray<AsdSubvalidatorClass>;

}


/**
 * Ein zusammengefasster Fehler mit den IDs der Datensätze, bei denen er aufgetreten ist.
 */
export interface MultiModelProxyValidationFehlerDetail {

	/** Der zusammengefasste Fehler, ggf. mit dem Zusatz der Anzahl der betroffenen Datensätze in der Meldung */
	fehler: ValidatorFehler;

	/** Die IDs der betroffenen Datensätze in der Reihenfolge ihres Auftretens */
	ids: number[];

}


/** Ein für einen Datensatz angemeldeter Validator */
interface Registration<T extends object> {
	validator: BasicValidator;
	config: MultiModelProxyValidatorConfiguration<T, keyof T>;
	props: ReadonlySet<keyof T>;
}


/** Das Ergebnis einer Validierung, wird bei jeder Validierung neu erzeugt */
class MultiModelProxyValidationResult<T extends object> {

	/** Die zusammengefassten Fehler je Attribut */
	public readonly props = new Map<keyof T, MultiModelProxyValidationFehlerDetail[]>();

	/** Die zusammengefassten Fehler aller Attribute */
	public readonly all = new ArrayList<ValidatorFehler>();

	/** Die zusammengefassten blockierenden Fehler aller Attribute */
	public readonly allBlocking = new ArrayList<ValidatorFehler>();

}


/**
 * Die Validierung für einen {@link MultiModelProxy}: Für jeden Datensatz der Mehrfachauswahl werden eigene Validatoren
 * angemeldet. Ein Validator ist nur aktiv, wenn für mindestens eines seiner Attribute eine ausstehende Änderung vorliegt
 * (oder seine optionale Aktivitätsprüfung dies ergibt). Gleiche Fehler mehrerer Datensätze werden zu einem Fehler
 * zusammengefasst, der die Anzahl der betroffenen Datensätze nennt, sofern nicht alle betroffen sind.
 *
 * @typeParam T   der Typ der Datensätze
 */
export class MultiModelProxyValidation<T extends object> {

	/** Gibt an, ob für ein Attribut eine ausstehende Änderung vorliegt */
	private readonly _isPending: (prop: keyof T) => boolean;

	/** Die angemeldeten Validatoren je ID eines Datensatzes */
	private _registrations = new Map<number, Registration<T>[]>();

	/** Die Menge aller angemeldeten Validatoren, um doppelte Anmeldungen zu erkennen */
	private _validatoren = new Set<BasicValidator>();

	/** Das Ergebnis der letzten Validierung */
	private readonly _result = shallowRef(new MultiModelProxyValidationResult<T>());


	/**
	 * Erzeugt eine Validierung ohne Datensätze.
	 *
	 * @param isPending   gibt an, ob für ein Attribut eine ausstehende Änderung vorliegt
	 */
	public constructor(isPending: (prop: keyof T) => boolean) {
		this._isPending = isPending;
	}

	/**
	 * Gibt die Anzahl der Datensätze zurück, für welche Validatoren angemeldet werden können.
	 *
	 * @returns die Anzahl der Datensätze
	 */
	public get count(): number {
		return this._registrations.size;
	}

	/**
	 * Verwirft alle Validatoren und Ergebnisse und legt die Datensätze fest, für welche Validatoren angemeldet werden können.
	 *
	 * @param ids   die IDs der Datensätze
	 */
	public reset(ids: Iterable<number>): void {
		this._registrations = new Map<number, Registration<T>[]>();
		for (const id of ids) {
			this._registrations.set(id, []);
		}
		this._validatoren = new Set<BasicValidator>();
		this._result.value = new MultiModelProxyValidationResult<T>();
	}

	/**
	 * Meldet einen Validator für einen Datensatz an.
	 *
	 * @param id          die ID des Datensatzes
	 * @param validator   der Validator
	 * @param config      die Konfiguration des Validators
	 *
	 * @throws DeveloperNotificationException   wenn der Datensatz unbekannt ist oder der Validator bereits angemeldet wurde
	 */
	public addValidator(id: number, validator: BasicValidator, config: MultiModelProxyValidatorConfiguration<T, keyof T>): void {
		const registrations = this._registrations.get(id);
		if (registrations === undefined) {
			throw new DeveloperNotificationException(`Für den Datensatz mit der ID ${id} kann kein Validator angemeldet werden, da er nicht zur Mehrfachauswahl gehört.`);
		}
		if (config.asdSubvalidators !== undefined) {
			if (!config.isBlocking) {
				throw new DeveloperNotificationException("Nur die Meldungen eines blockierenden Validators können durch ASD-Fehler ersetzt werden.");
			}
			if (config.asdSubvalidators.length === 0) {
				throw new DeveloperNotificationException("Es muss mindestens ein ASD-Subvalidator angegeben werden, welcher die Meldungen des Validators ersetzt.");
			}
		}
		if (this._validatoren.has(validator)) {
			throw new DeveloperNotificationException("Ein Validator sollte nur einmalig zu der Konfiguration hinzugefügt werden. Bitte fassen sie die Aufrufe zusammen.");
		}
		this._validatoren.add(validator);
		registrations.push({ validator, config, props: new Set(config.props) });
	}

	/**
	 * Prüft, ob ein Validator aktiv ist, d.h. ob für eines seiner Attribute eine ausstehende Änderung vorliegt oder seine
	 * Aktivitätsprüfung dies ergibt.
	 *
	 * @param registration   die Anmeldung des Validators
	 *
	 * @returns true, wenn der Validator aktiv ist
	 */
	private isActive(registration: Registration<T>): boolean {
		for (const prop of registration.props) {
			if (this._isPending(prop)) {
				return true;
			}
		}
		return registration.config.isActive?.() ?? false;
	}

	/**
	 * Führt die Validierung für alle Datensätze aus und fasst die Fehler zusammen. Inaktive Validatoren werden nicht
	 * ausgeführt und liefern keine Fehler.
	 *
	 * @param propFilter   falls angegeben, werden nur die Validatoren dieses Attributes neu ausgeführt, die übrigen aktiven
	 *                     Validatoren behalten ihr letztes Ergebnis
	 */
	public validate(propFilter?: keyof T): void {
		// Sammle die Fehler je Attribut und gleichem Fehler mit den IDs der betroffenen Datensätze
		const gesammelt = new Map<keyof T, Map<string, { fehler: ValidatorFehler, isBlocking: boolean, ids: Set<number> }>>();
		for (const [id, registrations] of this._registrations) {
			const active = registrations.filter(registration => this.isActive(registration));
			for (const registration of active) {
				if ((propFilter === undefined) || registration.props.has(propFilter)) {
					registration.validator.run();
				}
			}
			const replacement = MultiModelProxyValidation.getAsdReplacement(active);
			for (const registration of active) {
				const prop = registration.config.props[0];
				let fehlerJeSchluessel = gesammelt.get(prop);
				if (fehlerJeSchluessel === undefined) {
					fehlerJeSchluessel = new Map();
					gesammelt.set(prop, fehlerJeSchluessel);
				}
				if (replacement.validators.has(registration.validator)) {
					continue;
				}
				for (const fehler of registration.validator.getFehler()) {
					const isBlocking = registration.config.isBlocking || replacement.fehler.has(fehler);
					const schluessel = `${fehler.getValidatorClassname()}|${fehler.getPruefschritt()}|${isBlocking}|${fehler.getFehlermeldung() ?? ""}`;
					const eintrag = fehlerJeSchluessel.get(schluessel);
					if (eintrag === undefined) {
						fehlerJeSchluessel.set(schluessel, { fehler, isBlocking, ids: new Set([id]) });
					} else {
						eintrag.ids.add(id);
					}
				}
			}
		}

		// Erzeuge die zusammengefassten Fehler
		const result = new MultiModelProxyValidationResult<T>();
		for (const [prop, fehlerJeSchluessel] of gesammelt) {
			const details: MultiModelProxyValidationFehlerDetail[] = [];
			for (const eintrag of fehlerJeSchluessel.values()) {
				const fehler = this.aggregate(eintrag.fehler, eintrag.isBlocking, eintrag.ids.size);
				details.push({ fehler, ids: [...eintrag.ids] });
				result.all.add(fehler);
				if (eintrag.isBlocking) {
					result.allBlocking.add(fehler);
				}
			}
			if (details.length > 0) {
				result.props.set(prop, details);
			}
		}
		this._result.value = result;
	}

	/**
	 * Ermittelt für die aktiven Validatoren eines Datensatzes, welche blockierenden Validatoren ihre Meldungen durch
	 * ASD-Fehler ersetzen lassen und welche ASD-Fehler sie ersetzen. Ersetzt wird nur, wenn der blockierende Validator
	 * selbst Fehler meldet und ein nicht blockierender Validator desselben Attributes einen regulären Fehler eines der
	 * angegebenen ASD-Subvalidatoren meldet.
	 *
	 * @param registrations   die Anmeldungen der aktiven Validatoren eines Datensatzes
	 *
	 * @returns die Validatoren, deren Meldungen entfallen, und die ersetzenden ASD-Fehler
	 */
	private static getAsdReplacement<T extends object>(registrations: Registration<T>[]): { validators: Set<BasicValidator>, fehler: Set<ValidatorFehler> } {
		const result = { validators: new Set<BasicValidator>(), fehler: new Set<ValidatorFehler>() };
		for (const registration of registrations) {
			const asdSubvalidators = registration.config.asdSubvalidators;
			if ((asdSubvalidators === undefined) || registration.validator.getFehler().isEmpty()) {
				continue;
			}
			const prop = registration.config.props[0];
			const asdFehler = registrations
				.filter(r => !r.config.isBlocking && (r.config.props[0] === prop))
				.flatMap(r => [...r.validator.getFehler()])
				.filter(fehler => MultiModelProxyValidation.isFehlerFromSomeAsdSubvalidator(fehler, asdSubvalidators));
			if (asdFehler.length > 0) {
				result.validators.add(registration.validator);
				for (const fehler of asdFehler) {
					result.fehler.add(fehler);
				}
			}
		}
		return result;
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
	 * Erzeugt den zusammengefassten Fehler. Sind nicht alle Datensätze betroffen, so wird die Anzahl in der Meldung ergänzt.
	 *
	 * @param fehler       der Fehler eines Datensatzes
	 * @param isBlocking   gibt an, ob der Fehler blockierend ist
	 * @param anzahl       die Anzahl der betroffenen Datensätze
	 *
	 * @returns der zusammengefasste Fehler
	 */
	private aggregate(fehler: ValidatorFehler, isBlocking: boolean, anzahl: number): ValidatorFehler {
		const validator = fehler.getValidator();
		if (validator === null) {
			throw new DeveloperNotificationException("Ein Validatorfehler ohne Validator kann nicht zusammengefasst werden.");
		}
		let meldung = fehler.getFehlermeldung() ?? "";
		if (anzahl < this.count) {
			meldung += ` (${anzahl} von ${this.count})`;
		}
		const result = new ValidatorFehler(validator, fehler.getPruefschritt(), meldung);
		if (isBlocking) {
			result.setBlocking();
		}
		return result;
	}

	/**
	 * Gibt die zusammengefassten Fehler für ein Attribut zurück.
	 *
	 * @param prop   das Attribut
	 *
	 * @returns die Fehlerliste für das Attribut
	 */
	public getFehler(prop: keyof T): List<ValidatorFehler> {
		const result = new ArrayList<ValidatorFehler>();
		for (const detail of this.getFehlerDetails(prop)) {
			result.add(detail.fehler);
		}
		return result;
	}

	/**
	 * Gibt die zusammengefassten Fehler für ein Attribut mit den IDs der betroffenen Datensätze zurück.
	 *
	 * @param prop   das Attribut
	 *
	 * @returns die Fehler mit den IDs der betroffenen Datensätze
	 */
	public getFehlerDetails(prop: keyof T): MultiModelProxyValidationFehlerDetail[] {
		return this._result.value.props.get(prop) ?? [];
	}

	/**
	 * Gibt die zusammengefassten Fehler aller Attribute zurück.
	 *
	 * @returns die Fehlerliste
	 */
	public getAlleFehler(): List<ValidatorFehler> {
		return this._result.value.all;
	}

	/**
	 * Gibt zurück, ob mindestens ein Fehler vorliegt.
	 *
	 * @returns true, wenn mindestens ein Fehler vorliegt
	 */
	public hatFehler(): boolean {
		return !this._result.value.all.isEmpty();
	}

	/**
	 * Gibt die zusammengefassten blockierenden Fehler für ein Attribut zurück.
	 *
	 * @param prop   das Attribut
	 *
	 * @returns die Liste der blockierenden Fehler für das Attribut
	 */
	public getBlockierendeFehler(prop: keyof T): List<ValidatorFehler> {
		const result = new ArrayList<ValidatorFehler>();
		for (const detail of this.getFehlerDetails(prop)) {
			if (detail.fehler.isBlocking()) {
				result.add(detail.fehler);
			}
		}
		return result;
	}

	/**
	 * Gibt die zusammengefassten blockierenden Fehler aller Attribute zurück.
	 *
	 * @returns die Liste der blockierenden Fehler
	 */
	public getAlleBlockierendenFehler(): List<ValidatorFehler> {
		return this._result.value.allBlocking;
	}

	/**
	 * Gibt zurück, ob mindestens ein blockierender Fehler vorliegt.
	 *
	 * @returns true, wenn mindestens ein blockierender Fehler vorliegt
	 */
	public hatBlockierendeFehler(): boolean {
		return !this._result.value.allBlocking.isEmpty();
	}

	/**
	 * Gibt die zusammengefassten blockierenden Fehler je Attribut zurück. Attribute ohne blockierende Fehler sind nicht enthalten.
	 *
	 * @returns die blockierenden Fehler je Attribut
	 */
	public getBlockierendeFehlerByAttribute(): Map<keyof T, List<ValidatorFehler>> {
		const result = new Map<keyof T, List<ValidatorFehler>>();
		for (const prop of this._result.value.props.keys()) {
			const fehler = this.getBlockierendeFehler(prop);
			if (!fehler.isEmpty()) {
				result.set(prop, fehler);
			}
		}
		return result;
	}

}
