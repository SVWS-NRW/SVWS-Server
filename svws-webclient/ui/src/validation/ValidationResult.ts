import type { ValidatorFehler } from "@core/asd/validate/ValidatorFehler";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";

/**
 * Diese Klasse repräsentiert das Ergebnis einer Validierung, welche in Form einer Liste von Validator-Fehler-Objekten
 * vorliegt.
 */
export class ValidationResult {

	/** Die Liste der Fehler bei der Validierug durch einen oder mehrerere Validatoren */
	private readonly _fehler: List<ValidatorFehler>;

	/** Die Fehler, welche das Speichern blockieren */
	private readonly _blockierendeFehler: List<ValidatorFehler>;

	/** Die "schlimmste" Fehlerart, welche bei den Validierungsfehlern auftaucht. */
	private readonly _fehlerart: ValidatorFehlerart;


	/**
	 * Erzeugt ein neues Validierungs-Ergebnis anhand der übergebenen Fehlerliste.
	 *
	 * @param fehler   die Fehlerliste
	 */
	public constructor(fehler: List<ValidatorFehler>) {
		this._fehler = fehler;
		this._blockierendeFehler = ValidationResult.filterBlockierendeFehler(this._fehler);
		this._fehlerart = ValidationResult.determineFehlerart(this._fehler);
	}

	/**
	 * Gibt die Fehler aus der Liste zurück, welche das Speichern blockieren.
	 *
	 * @param fehlerListe   die Liste von Validierungs-Fehlern
	 *
	 * @returns die blockierenden Fehler
	 */
	private static filterBlockierendeFehler(fehlerListe: List<ValidatorFehler>): List<ValidatorFehler> {
		const blockierendeFehler = new ArrayList<ValidatorFehler>();
		[...fehlerListe]
			.filter(fehler => fehler.isBlocking())
			.forEach(fehler => blockierendeFehler.add(fehler));
		return blockierendeFehler;
	}

	/**
	 * Diese Methode bestimmt anhand der übergebenen Liste von Fehler die "schlimmste" vorkommende Fehlerart
	 * und gibt diese zurück.
	 *
	 * @param fehlerListe   die Liste von Validierungs-Fehlern
	 *
	 * @returns die "schlimmste" in der Liste vorkommende Fehlerart
	 */
	private static determineFehlerart(fehlerListe: List<ValidatorFehler>): ValidatorFehlerart {
		let highestFehlerart = ValidatorFehlerart.UNGENUTZT;
		for (const fehler of fehlerListe) {
			const fehlerart = fehler.getFehlerart();
			if (fehlerart.ordinal() < highestFehlerart.ordinal()) {
				highestFehlerart = fehlerart;
			}
		}
		return highestFehlerart;
	}


	/**
	 * Gibt die Liste der Fehler zurück.
	 *
	 * @returns die Liste der Fehler
	 */
	get fehler(): List<ValidatorFehler> {
		return this._fehler;
	}

	/**
	 * Gibt die "schlimmste" in der Fehlerliste vorkommende Fehlerart zurück.
	 *
	 * @returns die "schlimmste" in der Liste vorkommende Fehlerart
	 */
	get fehlerart(): ValidatorFehlerart {
		return this._fehlerart;
	}


	/**
	 * Gibt zurück, ob überhaupt ein Fehler in dem Ergebnis der Validierung vorkommt oder nicht.
	 *
	 * @returns true, wenn ein Fehler in dem Ergebnis vorhanden ist und ansonsten false
	 */
	get hasFehler(): boolean {
		return !this._fehler.isEmpty();
	}

	/**
	 * Gibt die Fehler zurück, welche das Speichern blockieren.
	 *
	 * @returns die Liste der blockierenden Fehler
	 */
	get blockierendeFehler(): List<ValidatorFehler> {
		return this._blockierendeFehler;
	}

	/**
	 * Gibt zurück, ob ein Fehler in dem Ergebnis das Speichern blockiert.
	 *
	 * @returns true, wenn ein blockierender Fehler vorhanden ist, und ansonsten false
	 */
	get hasBlockierendeFehler(): boolean {
		return !this._blockierendeFehler.isEmpty();
	}

}
