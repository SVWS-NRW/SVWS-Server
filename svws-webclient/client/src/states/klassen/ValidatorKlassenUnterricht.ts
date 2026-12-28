import { BasicValidator } from "@core/asd/validate/BasicValidator";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";

/**
 * Ein Validator für eine Zeile des Klassenunterrichts einer Klasse. Er gibt einen Hinweis, wenn Schüler der Klasse das Fach nicht
 * haben oder wenn sie es bei einer anderen Lehrkraft oder mit einer anderen Kursart belegt haben, da dies oft auf eine
 * Fehleintragung hindeutet.
 */
export class ValidatorKlassenUnterricht extends BasicValidator {

	/** Die Funktion, welche die Anzahl der Schüler ohne das Fach liefert */
	private readonly anzahlOhneFach: () => number;

	/** Die Funktion, welche die Anzahl der Schüler mit dem Fach bei einer anderen Lehrkraft oder mit einer anderen Kursart liefert */
	private readonly anzahlAbweichend: () => number;

	/**
	 * Erzeugt einen neuen Validator und führt ihn aus.
	 *
	 * @param anzahlOhneFach     die Funktion, welche die Anzahl der Schüler ohne das Fach liefert
	 * @param anzahlAbweichend   die Funktion, welche die Anzahl der Schüler mit dem Fach bei einer anderen Lehrkraft oder mit einer
	 *                           anderen Kursart liefert
	 */
	public constructor(anzahlOhneFach: () => number, anzahlAbweichend: () => number) {
		super(ValidatorFehlerart.HINWEIS);
		this.anzahlOhneFach = anzahlOhneFach;
		this.anzahlAbweichend = anzahlAbweichend;
		this.run();
	}

	/**
	 * Prüft, ob alle Schüler der Klasse den Unterricht haben.
	 *
	 * @returns true, wenn keine Abweichungen vorliegen
	 */
	protected pruefe(): boolean {
		let ok = true;
		const ohneFach = this.anzahlOhneFach();
		if (ohneFach > 0) {
			this.addFehler(0, (ohneFach === 1) ? "Ein Schüler der Klasse hat keine Leistungsdaten in diesem Fach."
				: `${ohneFach} Schüler der Klasse haben keine Leistungsdaten in diesem Fach.`);
			ok = false;
		}
		const abweichend = this.anzahlAbweichend();
		if (abweichend > 0) {
			this.addFehler(1, (abweichend === 1) ? "Bei einem Schüler der Klasse ist das Fach bei einer anderen Lehrkraft oder mit einer anderen Kursart eingetragen."
				: `Bei ${abweichend} Schülern der Klasse ist das Fach bei einer anderen Lehrkraft oder mit einer anderen Kursart eingetragen.`);
			ok = false;
		}
		return ok;
	}

}
