import { BasicValidator } from "@core/asd/validate/BasicValidator";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";

/**
 * Ein Validator für den Klassenunterricht einer Lehrkraft. Er gibt einen Hinweis, wenn Schüler der Klasse in dem Fach
 * keine Leistungsdaten haben, d.h. wenn der Unterricht in der Klasse nicht alle Schüler der Klasse abdeckt, oder wenn
 * Schüler der Klasse das Fach bei einer anderen Lehrkraft oder mit einer anderen Kursart belegt haben.
 */
export class ValidatorLehrerUnterrichtKlasse extends BasicValidator {

	/** Die Funktion, welche die Anzahl der Schüler der Klasse ohne Leistungsdaten in dem Fach liefert */
	private readonly anzahlOhneLeistungsdaten: () => number;

	/** Die Funktion, welche die Anzahl der Schüler der Klasse mit dem Fach bei einer anderen Lehrkraft oder mit anderer Kursart liefert */
	private readonly anzahlAndereLehrkraft: () => number;

	/**
	 * Erzeugt einen neuen Validator und führt ihn aus.
	 *
	 * @param anzahlOhneLeistungsdaten   die Funktion, welche die Anzahl der Schüler der Klasse ohne Leistungsdaten in dem Fach liefert
	 * @param anzahlAndereLehrkraft      die Funktion, welche die Anzahl der Schüler der Klasse mit dem Fach bei einer anderen Lehrkraft
	 *                                   oder mit anderer Kursart liefert
	 */
	public constructor(anzahlOhneLeistungsdaten: () => number, anzahlAndereLehrkraft: () => number) {
		super(ValidatorFehlerart.HINWEIS);
		this.anzahlOhneLeistungsdaten = anzahlOhneLeistungsdaten;
		this.anzahlAndereLehrkraft = anzahlAndereLehrkraft;
		this.run();
	}

	/**
	 * Prüft, ob alle Schüler der Klasse Leistungsdaten in dem Fach bei dieser Lehrkraft und mit dieser Kursart haben.
	 *
	 * @returns true, wenn keine Abweichungen vorliegen
	 */
	protected pruefe(): boolean {
		let ok = true;
		const anzahl = this.anzahlOhneLeistungsdaten();
		if (anzahl > 0) {
			this.addFehler(0, (anzahl === 1)
				? "Ein Schüler der Klasse hat keine Leistungsdaten in diesem Fach."
				: `${anzahl} Schüler der Klasse haben keine Leistungsdaten in diesem Fach.`);
			ok = false;
		}
		const andere = this.anzahlAndereLehrkraft();
		if (andere > 0) {
			this.addFehler(1, `Bei ${andere} Schüler(n) der Klasse ist das Fach bei einer anderen Lehrkraft oder mit einer anderen Kursart eingetragen.`);
			ok = false;
		}
		return ok;
	}

}
