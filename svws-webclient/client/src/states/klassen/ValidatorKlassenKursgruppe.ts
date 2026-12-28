import { BasicValidator } from "@core/asd/validate/BasicValidator";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";

/**
 * Ein Validator für eine Gruppe von Kursen, die parallel liegen oder zwischen denen die Schüler wählen. Er gibt einen Hinweis, wenn
 * Schüler der Klasse in keinem der Kurse sind.
 */
export class ValidatorKlassenKursgruppe extends BasicValidator {

	/** Die Funktion, welche die Anzahl der Schüler ohne einen Kurs der Gruppe liefert */
	private readonly anzahlOhneKurs: () => number;

	/**
	 * Erzeugt einen neuen Validator und führt ihn aus.
	 *
	 * @param anzahlOhneKurs   die Funktion, welche die Anzahl der Schüler ohne einen Kurs der Gruppe liefert
	 */
	public constructor(anzahlOhneKurs: () => number) {
		super(ValidatorFehlerart.HINWEIS);
		this.anzahlOhneKurs = anzahlOhneKurs;
		this.run();
	}

	/**
	 * Prüft, ob alle Schüler der Klasse einen Kurs der Gruppe haben.
	 *
	 * @returns true, wenn keine Abweichungen vorliegen
	 */
	protected pruefe(): boolean {
		const ohneKurs = this.anzahlOhneKurs();
		if (ohneKurs > 0) {
			this.addFehler(0, (ohneKurs === 1) ? "Ein Schüler der Klasse hat keinen Kurs dieser Gruppe." : `${ohneKurs} Schüler der Klasse haben keinen Kurs dieser Gruppe.`);
			return false;
		}
		return true;
	}

}
