import { BasicValidator } from "@core/asd/validate/BasicValidator";
import { DateManager } from "@core/asd/validate/DateManager";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";

/**
 * Ein Validator, welcher anhand eines Geburtsdatums prüft, ob das heutige Alter im vorgegebenen Bereich liegt.
 * Bei einem leeren oder ungültigen Geburtsdatum wird kein Alter geprüft, dies ist die Aufgabe eigener Validatoren.
 */
export class ValidatorAgeRange extends BasicValidator {

	/** Eine Funktion, um auf das Geburtsdatum zugreifen zu können. */
	private readonly geburtsdatum: () => string | null;

	/** Das minimale Alter in Jahren */
	private readonly minAge: number | null;

	/** Das maximale Alter in Jahren */
	private readonly maxAge: number | null;

	/**
	 * Erzeugt einen neuen Validator mit der Funktion zum Zugriff auf das Geburtsdatum
	 *
	 * @param geburtsdatum   die Funktion zum Zugriff auf das Geburtsdatum
	 * @param minAge         das minimale Alter in Jahren oder null, wenn es keine Untergrenze gibt
	 * @param maxAge         das maximale Alter in Jahren oder null, wenn es keine Obergrenze gibt
	 */
	constructor(geburtsdatum: () => string | null | undefined, minAge: number | null, maxAge: number | null) {
		super(ValidatorFehlerart.MUSS);
		this.geburtsdatum = () => geburtsdatum() ?? null;
		this.minAge = minAge;
		this.maxAge = maxAge;
	}

	/**
	 * Die Prüfroutine, welche das heutige Alter anhand des Geburtsdatums prüft.
	 *
	 * @returns true, wenn das Alter im vorgegebenen Bereich liegt oder kein gültiges Geburtsdatum gesetzt ist
	 */
	protected pruefe(): boolean {
		const geburtsdatum = this.parseGeburtsdatum();
		if (geburtsdatum === null) {
			return true;
		}

		const now = new Date();
		const today = DateManager.fromValues(now.getFullYear(), now.getMonth() + 1, now.getDate());
		if (geburtsdatum.compareTo(today) > 0) {
			this.addFehler(0, "Das Datum liegt in der Zukunft.");
			return false;
		}

		const age = geburtsdatum.getAlter(today);
		if ((this.minAge !== null) && (age < this.minAge)) {
			this.addFehler(0, `Das Mindestalter ist ${this.minAge} Jahre.`);
			return false;
		}
		if ((this.maxAge !== null) && (age > this.maxAge)) {
			this.addFehler(0, `Das Höchstalter ist ${this.maxAge} Jahre.`);
			return false;
		}
		return true;
	}

	private parseGeburtsdatum(): DateManager | null {
		const geburtsdatum = this.geburtsdatum();
		if ((geburtsdatum === null) || (geburtsdatum === "")) {
			return null;
		}
		try {
			return DateManager.from(geburtsdatum);
		} catch {
			return null;
		}
	}

}
