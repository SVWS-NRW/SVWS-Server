import { BasicValidator } from "@core/asd/validate/BasicValidator";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";
import { DateUtils } from "@core/core/utils/DateUtils";

/**
 * Ein Validator, welcher prüft, ob es eine Angabe zur vorherigen Schule im Schuljahr der Entlassung gibt. Der Server löst
 * diese Angaben nach dem Schuljahr der Entlassung auf und würde eine dort nicht vorhandene Angabe zwar behalten, aber
 * nicht mehr liefern. Ohne Entlassdatum gilt der neueste Katalogeintrag, daher wird dann nicht geprüft.
 */
export class ValidatorSchuelerSchulbesuchSchuljahrEntlassung<T> extends BasicValidator {

	/** Eine Funktion, um auf die Angabe zugreifen zu können */
	private readonly wert: () => T | null | undefined;

	/** Eine Funktion, um auf das Entlassdatum der vorherigen Schule zugreifen zu können */
	private readonly entlassdatum: () => string | null | undefined;

	/** Die Prüfung, ob es die Angabe in einem Schuljahr gibt */
	private readonly gibtEs: (wert: T, schuljahr: number) => boolean;

	/**
	 * Erzeugt einen neuen Validator.
	 *
	 * @param wert           eine Funktion, um auf die Angabe zugreifen zu können
	 * @param entlassdatum   eine Funktion, um auf das Entlassdatum der vorherigen Schule zugreifen zu können
	 * @param gibtEs         die Prüfung, ob es die Angabe in einem Schuljahr gibt
	 */
	public constructor(wert: () => T | null | undefined, entlassdatum: () => string | null | undefined, gibtEs: (wert: T, schuljahr: number) => boolean) {
		super(ValidatorFehlerart.MUSS);
		this.wert = wert;
		this.entlassdatum = entlassdatum;
		this.gibtEs = gibtEs;
	}

	protected pruefe(): boolean {
		const wert = this.wert() ?? null;
		const entlassdatum = this.entlassdatum() ?? null;
		if ((wert === null) || (entlassdatum === null) || this.gibtEs(wert, DateUtils.getSchuljahrFromDateISO8601(entlassdatum))) {
			return true;
		}
		this.addFehler(0, "Die Angabe gibt es im Schuljahr der Entlassung nicht.");
		return false;
	}

}
