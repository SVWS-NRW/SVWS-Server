import { BasicValidator } from "@core/asd/validate/BasicValidator";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";

/**
 * Ein Validator, welcher prüft, ob eine Angabe zur vorherigen Schule zur Herkunft des Schülers passt. Welche Angaben es bei
 * einer Herkunft gibt und welche Werte zu deren Schulform passen, bestimmt der Aufrufer.
 */
export class ValidatorSchuelerSchulbesuchHerkunft extends BasicValidator {

	/** Die Prüfung, ob die Angabe zur Herkunft passt */
	private readonly passtZurHerkunft: () => boolean;

	/**
	 * Erzeugt einen neuen Validator.
	 *
	 * @param passtZurHerkunft   die Prüfung, ob die Angabe zur Herkunft passt
	 */
	public constructor(passtZurHerkunft: () => boolean) {
		super(ValidatorFehlerart.MUSS);
		this.passtZurHerkunft = passtZurHerkunft;
	}

	protected pruefe(): boolean {
		if (this.passtZurHerkunft()) {
			return true;
		}
		this.addFehler(0, "Die Angabe passt nicht zur Herkunft.");
		return false;
	}

}
