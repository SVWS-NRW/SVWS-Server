import { BasicValidator } from "@core/asd/validate/BasicValidator";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";

/**
 * Ein Validator für den Klassenunterricht einer Lehrkraft. Er gibt einen Hinweis, wenn Schüler der Klasse in dem Fach
 * keine Leistungsdaten haben, d.h. wenn der Unterricht in der Klasse nicht alle Schüler der Klasse abdeckt.
 */
export class ValidatorLehrerUnterrichtKlasse extends BasicValidator {

	/** Die Funktion, welche die Anzahl der Schüler der Klasse ohne Leistungsdaten in dem Fach liefert */
	private readonly anzahlOhneLeistungsdaten: () => number;

	/**
	 * Erzeugt einen neuen Validator und führt ihn aus.
	 *
	 * @param anzahlOhneLeistungsdaten   die Funktion, welche die Anzahl der Schüler der Klasse ohne Leistungsdaten in dem Fach liefert
	 */
	public constructor(anzahlOhneLeistungsdaten: () => number) {
		super(ValidatorFehlerart.HINWEIS);
		this.anzahlOhneLeistungsdaten = anzahlOhneLeistungsdaten;
		this.run();
	}

	/**
	 * Prüft, ob alle Schüler der Klasse Leistungsdaten in dem Fach haben.
	 *
	 * @returns true, wenn alle Schüler der Klasse Leistungsdaten in dem Fach haben
	 */
	protected pruefe(): boolean {
		const anzahl = this.anzahlOhneLeistungsdaten();
		if (anzahl > 0) {
			this.addFehler(0, (anzahl === 1)
				? "Ein Schüler der Klasse hat keine Leistungsdaten in diesem Fach."
				: `${anzahl} Schüler der Klasse haben keine Leistungsdaten in diesem Fach.`);
			return false;
		}
		return true;
	}

}
