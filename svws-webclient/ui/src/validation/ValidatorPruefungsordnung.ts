import type { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import type { Schulform } from "@core/asd/types/schule/Schulform";
import type { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import { BasicValidator } from "@core/asd/validate/BasicValidator";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";
import { PruefungsordnungUtils } from "@core/core/utils/schule/PruefungsordnungUtils";
import { JavaString } from "@core/java/lang/JavaString";

/**
 * Ein Validator, welcher prüft, ob das Kürzel einer Prüfungsordnung im Schuljahr bei der Schulform, der Schulgliederung und dem
 * Jahrgang zulässig ist (siehe PruefungsordnungUtils.istZulaessig). Ist keine Prüfungsordnung gesetzt (null oder leer), so wird
 * nichts geprüft.
 */
export class ValidatorPruefungsordnung extends BasicValidator {

	private readonly kuerzel: () => string | null;
	private readonly schuljahr: () => number;
	private readonly schulform: () => Schulform;
	private readonly gliederung: () => Schulgliederung | null;
	private readonly jahrgang: () => Jahrgaenge | null;

	/**
	 * Erzeugt einen neuen Validator.
	 *
	 * @param kuerzel      die Funktion zum Zugriff auf das Kürzel der Prüfungsordnung
	 * @param schuljahr    die Funktion zum Zugriff auf das Schuljahr
	 * @param schulform    die Funktion zum Zugriff auf die Schulform der Schule
	 * @param gliederung   die Funktion zum Zugriff auf die Schulgliederung oder null
	 * @param jahrgang     die Funktion zum Zugriff auf den Statistik-Jahrgang oder null, wenn nicht nach dem Jahrgang eingeschränkt wird
	 */
	public constructor(kuerzel: () => string | null, schuljahr: () => number, schulform: () => Schulform, gliederung: () => Schulgliederung | null,
		jahrgang: () => Jahrgaenge | null) {
		super(ValidatorFehlerart.MUSS);
		this.kuerzel = kuerzel;
		this.schuljahr = schuljahr;
		this.schulform = schulform;
		this.gliederung = gliederung;
		this.jahrgang = jahrgang;
	}

	/**
	 * Prüft das Kürzel der Prüfungsordnung.
	 *
	 * @returns true, wenn keine Prüfungsordnung gesetzt oder sie zulässig ist
	 */
	protected pruefe(): boolean {
		const kuerzel = this.kuerzel();
		if ((kuerzel === null) || JavaString.isBlank(kuerzel) || PruefungsordnungUtils.istZulaessig(kuerzel, this.schuljahr(), this.schulform(), this.gliederung(), this.jahrgang())) {
			return true;
		}
		this.addFehler(0, "Die Prüfungsordnung ist für die Schulform, die Schulgliederung und den Jahrgang nicht zulässig.");
		return false;
	}

}
