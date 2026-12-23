import { BasicValidator } from "@core/asd/validate/BasicValidator";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";
import type { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";

/**
 * Gibt einen Hinweis, wenn eine andere Stundentafel der Auswahl die gleiche Bezeichnung hat. Doppelte
 * Bezeichnungen sind zulässig, machen die Auswahl der Stundentafel an anderen Stellen aber uneindeutig.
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
			if ((andere.id !== stundentafel.id) && (andere.bezeichnung.trim().toLowerCase() === bezeichnung)) {
				this.addFehler(0, "Es existiert bereits eine Stundentafel mit der gleichen Bezeichnung. Dadurch ist die Auswahl der Stundentafel an anderen Stellen nicht eindeutig.");
				return false;
			}
		}
		return true;
	}

}
