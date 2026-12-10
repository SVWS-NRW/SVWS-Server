import { BasicValidator } from "@core/asd/validate/BasicValidator";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";

/**
 * Ein Validator für den Kursunterricht einer Lehrkraft. Er gleicht die Zuordnung der Lehrkraft im Kurs mit den
 * Leistungsdaten der Schüler ab und gibt Hinweise auf Abweichungen.
 */
export class ValidatorLehrerUnterrichtKurs extends BasicValidator {

	/** Die Funktion, welche angibt, ob die Lehrkraft nur in den Leistungsdaten, aber nicht im Kurs eingetragen ist */
	private readonly istNurInLeistungsdaten: () => boolean;

	/** Die Funktion, welche die Anzahl der Leistungsdaten zu dem Kurs mit einem von der Kursleitung abweichenden Fachlehrer liefert */
	private readonly anzahlAbweichenderFachlehrer: () => number;

	/** Die Funktion, welche die Anzahl der Schüler des Kurses ohne Leistungsdaten zu dem Kurs liefert */
	private readonly anzahlOhneLeistungsdaten: () => number;

	/**
	 * Erzeugt einen neuen Validator und führt ihn aus.
	 *
	 * @param istNurInLeistungsdaten         die Funktion, welche angibt, ob die Lehrkraft nur in den Leistungsdaten eingetragen ist
	 * @param anzahlAbweichenderFachlehrer   die Funktion, welche die Anzahl der Leistungsdaten mit abweichendem Fachlehrer liefert
	 * @param anzahlOhneLeistungsdaten       die Funktion, welche die Anzahl der Schüler des Kurses ohne Leistungsdaten liefert
	 */
	public constructor(istNurInLeistungsdaten: () => boolean, anzahlAbweichenderFachlehrer: () => number, anzahlOhneLeistungsdaten: () => number) {
		super(ValidatorFehlerart.HINWEIS);
		this.istNurInLeistungsdaten = istNurInLeistungsdaten;
		this.anzahlAbweichenderFachlehrer = anzahlAbweichenderFachlehrer;
		this.anzahlOhneLeistungsdaten = anzahlOhneLeistungsdaten;
		this.run();
	}

	/**
	 * Prüft die Zuordnung der Lehrkraft im Kurs gegen die Leistungsdaten der Schüler.
	 *
	 * @returns true, wenn keine Abweichungen vorliegen
	 */
	protected pruefe(): boolean {
		let ok = true;
		if (this.istNurInLeistungsdaten()) {
			this.addFehler(0, "Die Lehrkraft ist in Leistungsdaten zu diesem Kurs eingetragen, aber nicht dem Kurs zugeordnet.");
			ok = false;
		}
		const abweichend = this.anzahlAbweichenderFachlehrer();
		if (abweichend > 0) {
			this.addFehler(1, `Bei ${abweichend} Schüler(n) ist in den Leistungsdaten ein anderer Fachlehrer als die Kursleitung eingetragen.`);
			ok = false;
		}
		const ohne = this.anzahlOhneLeistungsdaten();
		if (ohne > 0) {
			this.addFehler(2, `${ohne} Schüler des Kurses haben keine Leistungsdaten zu diesem Kurs.`);
			ok = false;
		}
		return ok;
	}

}
