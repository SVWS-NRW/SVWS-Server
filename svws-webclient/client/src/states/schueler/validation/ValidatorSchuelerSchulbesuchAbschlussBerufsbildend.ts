import { BasicValidator } from "@core/asd/validate/BasicValidator";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";

/**
 * Ein Validator, welcher prüft, ob es zu einem berufsbildenden Abschluss der eigenen Schule auch einen allgemeinbildenden
 * Abschluss der eigenen Schule gibt.
 */
export class ValidatorSchuelerSchulbesuchAbschlussBerufsbildend extends BasicValidator {

	/** Eine Funktion, um auf den berufsbildenden Abschluss zugreifen zu können */
	private readonly berufsbildend: () => string | null | undefined;

	/** Eine Funktion, um auf den allgemeinbildenden Abschluss zugreifen zu können */
	private readonly allgemeinbildend: () => string | null | undefined;

	/**
	 * Erzeugt einen neuen Validator.
	 *
	 * @param berufsbildend      eine Funktion, um auf den berufsbildenden Abschluss zugreifen zu können
	 * @param allgemeinbildend   eine Funktion, um auf den allgemeinbildenden Abschluss zugreifen zu können
	 */
	public constructor(berufsbildend: () => string | null | undefined, allgemeinbildend: () => string | null | undefined) {
		super(ValidatorFehlerart.MUSS);
		this.berufsbildend = berufsbildend;
		this.allgemeinbildend = allgemeinbildend;
	}

	protected pruefe(): boolean {
		if (((this.berufsbildend() ?? null) === null) || ((this.allgemeinbildend() ?? null) !== null)) {
			return true;
		}
		this.addFehler(0, "Es fehlt ein allgemeinbildender Abschluss der eigenen Schule.");
		return false;
	}

}
