import { BasicValidator } from "@core/asd/validate/BasicValidator";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";
import type { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import { StundentafelUtils } from "@core/core/utils/kataloge/jahrgaenge/StundentafelUtils";

/**
 * Gibt einen Hinweis, wenn eine andere Stundentafel die gleiche Bezeichnung hat, die zusammen mit ihr zur Auswahl stehen
 * kann. Das sind die Stundentafeln des gleichen Jahrgangs und die jahrgangsübergreifenden Stundentafeln, sofern sich nicht
 * die Fachklassen oder die Schulgliederungen ausschließen. Doppelte Bezeichnungen sind zulässig, machen die Auswahl der
 * Stundentafel an anderen Stellen aber uneindeutig.
 */
export class ValidatorStundentafelBezeichnungUnique extends BasicValidator {

	private readonly data: () => Stundentafel;

	private readonly stundentafeln: () => Iterable<Stundentafel>;

	/**
	 * Erstellt den Validator für die Eindeutigkeit der Bezeichnung einer Stundentafel.
	 *
	 * @param data            Lambda für den Zugriff auf die Stundentafel
	 * @param stundentafeln   Lambda für die Stundentafeln, mit denen verglichen wird
	 */
	public constructor(data: () => Stundentafel, stundentafeln: () => Iterable<Stundentafel>) {
		super(ValidatorFehlerart.HINWEIS);
		this.data = data;
		this.stundentafeln = stundentafeln;
	}

	protected pruefe(): boolean {
		const stundentafel = this.data();
		const bezeichnung = stundentafel.bezeichnung.trim().toLowerCase();
		for (const andere of this.stundentafeln()) {
			if ((andere.id !== stundentafel.id) && ValidatorStundentafelBezeichnungUnique.isSelectableTogether(andere, stundentafel)
				&& (andere.bezeichnung.trim().toLowerCase() === bezeichnung)) {
				this.addFehler(0, "Es existiert bereits eine Stundentafel mit der gleichen Bezeichnung. Dadurch ist die Auswahl der Stundentafel an anderen Stellen nicht eindeutig.");
				return false;
			}
		}
		return true;
	}

	private static isSelectableTogether(a: Stundentafel, b: Stundentafel): boolean {
		if (ValidatorStundentafelBezeichnungUnique.hasUnknownSchulgliederung(a) || ValidatorStundentafelBezeichnungUnique.hasUnknownSchulgliederung(b)) {
			return false;
		}
		// Die Schulgliederung ist nur bei jahrgangsübergreifenden Stundentafeln von Bedeutung
		const isMatchingSchulgliederung = (a.idJahrgang !== null) || (b.idJahrgang !== null)
			|| (b.idSchulgliederung === null) || StundentafelUtils.isMatchingSchulgliederung(a.idSchulgliederung, b.idSchulgliederung);
		return isMatchingSchulgliederung && ValidatorStundentafelBezeichnungUnique.isEmptyOrEqual(a.idJahrgang, b.idJahrgang)
			&& ValidatorStundentafelBezeichnungUnique.isEmptyOrEqual(a.idFachklasse, b.idFachklasse);
	}

	// Eine jahrgangsübergreifende Stundentafel mit unbekannter Schulgliederung (-1) passt zu keiner Klasse und steht daher nirgends zur Auswahl
	private static hasUnknownSchulgliederung(stundentafel: Stundentafel): boolean {
		return (stundentafel.idJahrgang === null) && (stundentafel.idSchulgliederung !== null) && (stundentafel.idSchulgliederung < 0);
	}

	private static isEmptyOrEqual(a: number | null, b: number | null): boolean {
		return (a === null) || (b === null) || (a === b);
	}

}
