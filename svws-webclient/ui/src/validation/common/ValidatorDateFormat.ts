import { BasicValidator } from "@core/asd/validate/BasicValidator";
import { DateManager } from "@core/asd/validate/DateManager";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";

/**
 * Ein Validator, welcher prüft, ob ein Datum im ISO-Format angegeben ist und tatsächlich existiert.
 * Ein leerer Wert ist zulässig.
 */
export class ValidatorDateFormat extends BasicValidator {

	/** Eine Funktion, um auf die zu validierenden Daten zugreifen zu können. */
	private readonly data: () => string | null;

	/**
	 * Erzeugt einen neuen Validator mit der Funktion zum Zugriff auf das Datum
	 *
	 * @param data   die Funktion zum Zugriff auf die Daten
	 */
	constructor(data: () => string | null | undefined) {
		super(ValidatorFehlerart.MUSS);
		this.data = () => data() ?? null;
	}

	/**
	 * Die Prüfroutine, welche über die Funktion aus dem Konstruktor auf ein gültiges Datum prüft.
	 *
	 * @returns true, wenn das Datum gültig oder leer ist
	 */
	protected pruefe(): boolean {
		const data = this.data();
		if ((data === null) || (data === "")) {
			return true;
		}
		try {
			DateManager.from(data);
			return true;
		} catch {
			this.addFehler(0, "Das Datum ist ungültig.");
			return false;
		}
	}

}
