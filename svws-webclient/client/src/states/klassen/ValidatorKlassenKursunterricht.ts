import { BasicValidator } from "@core/asd/validate/BasicValidator";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";

/**
 * Ein Validator für einen Kurs mit Schülern einer Klasse. Er gibt einen Hinweis, wenn bei Schülern der Klasse in den Leistungsdaten
 * eine andere Lehrkraft als die Kursleitung eingetragen ist oder wenn Kursart oder Wochenstunden vom Kurs abweichen.
 */
export class ValidatorKlassenKursunterricht extends BasicValidator {

	/** Die Funktion, welche die Anzahl der Schüler mit einer von der Kursleitung abweichenden Lehrkraft liefert */
	private readonly anzahlAbweichend: () => number;

	/** Die Funktion, welche die Anzahl der Schüler mit einer vom Kurs abweichenden Kursart oder abweichenden Wochenstunden liefert */
	private readonly anzahlAbweichendeAngaben: () => number;

	/**
	 * Erzeugt einen neuen Validator und führt ihn aus.
	 *
	 * @param anzahlAbweichend           die Funktion, welche die Anzahl der Schüler mit einer von der Kursleitung abweichenden Lehrkraft liefert
	 * @param anzahlAbweichendeAngaben   die Funktion, welche die Anzahl der Schüler mit einer vom Kurs abweichenden Kursart oder
	 *                                   abweichenden Wochenstunden liefert
	 */
	public constructor(anzahlAbweichend: () => number, anzahlAbweichendeAngaben: () => number) {
		super(ValidatorFehlerart.HINWEIS);
		this.anzahlAbweichend = anzahlAbweichend;
		this.anzahlAbweichendeAngaben = anzahlAbweichendeAngaben;
		this.run();
	}

	/**
	 * Prüft, ob bei allen Schülern der Klasse die Leistungsdaten zu dem Kurs passen.
	 *
	 * @returns true, wenn keine Abweichungen vorliegen
	 */
	protected pruefe(): boolean {
		let ok = true;
		const abweichend = this.anzahlAbweichend();
		if (abweichend > 0) {
			this.addFehler(0, (abweichend === 1) ? "Bei einem Schüler der Klasse ist in den Leistungsdaten eine andere Lehrkraft als die Kursleitung eingetragen."
				: `Bei ${abweichend} Schülern der Klasse ist in den Leistungsdaten eine andere Lehrkraft als die Kursleitung eingetragen.`);
			ok = false;
		}
		const abweichendeAngaben = this.anzahlAbweichendeAngaben();
		if (abweichendeAngaben > 0) {
			this.addFehler(1, (abweichendeAngaben === 1) ? "Bei einem Schüler der Klasse weichen Kursart oder Wochenstunden in den Leistungsdaten vom Kurs ab."
				: `Bei ${abweichendeAngaben} Schülern der Klasse weichen Kursart oder Wochenstunden in den Leistungsdaten vom Kurs ab.`);
			ok = false;
		}
		return ok;
	}

}
