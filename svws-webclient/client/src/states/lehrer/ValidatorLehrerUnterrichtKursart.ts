import { ZulaessigeKursart } from "@core/asd/types/kurse/ZulaessigeKursart";
import type { Schulform } from "@core/asd/types/schule/Schulform";
import { BasicValidator } from "@core/asd/validate/BasicValidator";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";

/**
 * Ein Validator für die Kursart eines vorhandenen Unterrichts einer Lehrkraft. Er gibt einen Hinweis, wenn die Kursart
 * im Schuljahr an der Schulform nicht zulässig ist, z.B. bei Altdaten. Die Kursart wird trotzdem angezeigt.
 * Unterricht ohne Kursart ist zulässig.
 */
export class ValidatorLehrerUnterrichtKursart extends BasicValidator {

	/** Die Funktion, welche das Kürzel der Kursart liefert */
	private readonly kursart: () => string;

	/** Das Schuljahr */
	private readonly schuljahr: number;

	/** Die Schulform */
	private readonly schulform: Schulform;

	/**
	 * Erzeugt einen neuen Validator und führt ihn aus.
	 *
	 * @param kursart     die Funktion, welche das Kürzel der Kursart liefert
	 * @param schuljahr   das Schuljahr
	 * @param schulform   die Schulform
	 */
	public constructor(kursart: () => string, schuljahr: number, schulform: Schulform) {
		super(ValidatorFehlerart.HINWEIS);
		this.kursart = kursart;
		this.schuljahr = schuljahr;
		this.schulform = schulform;
		this.run();
	}

	/**
	 * Prüft, ob die Kursart im Schuljahr an der Schulform zulässig ist.
	 *
	 * @returns true, wenn die Kursart zulässig oder keine angegeben ist
	 */
	protected pruefe(): boolean {
		const kuerzel = this.kursart();
		if (kuerzel === "") {
			return true;
		}
		const kursart = ZulaessigeKursart.data().getWertByKuerzel(kuerzel);
		if ((kursart === null) || (kursart.daten(this.schuljahr) === null) || !kursart.hatSchulform(this.schuljahr, this.schulform)) {
			this.addFehler(0, `Die Kursart '${kuerzel}' ist im Schuljahr ${this.schuljahr}/${(this.schuljahr + 1) % 100} an dieser Schulform nicht zulässig.`);
			return false;
		}
		return true;
	}

}
