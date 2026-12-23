import { BasicValidator } from "@core/asd/validate/BasicValidator";
import { ValidatorFehlerart } from "@core/asd/validate/ValidatorFehlerart";
import type { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import { ValidatorInputRequired } from "@ui/validation/common/ValidatorInputRequired";
import { ValidatorStringLength } from "@ui/validation/common/ValidatorStringLength";
import { StringPattern, ValidatorStringMatchesPattern } from "@ui/validation/common/ValidatorStringMatchesPattern";

/**
 * Prüft die Bezeichnung einer Stundentafel: Sie muss gesetzt sein, darf keine Leerzeichen am Rand haben
 * und höchstens 50 Zeichen lang sein.
 */
export class ValidatorStundentafelBezeichnung extends BasicValidator {

	/**
	 * Erstellt den Validator für die Bezeichnung einer Stundentafel.
	 *
	 * @param data   Lambda für den Zugriff auf die Stundentafel
	 */
	public constructor(data: () => Stundentafel) {
		super(ValidatorFehlerart.MUSS);
		this._validatoren.add(new ValidatorInputRequired(() => data().bezeichnung));
		this._validatoren.add(new ValidatorStringMatchesPattern(() => data().bezeichnung, StringPattern.NO_LEADING_OR_TRAILING_WHITESPACES));
		this._validatoren.add(new ValidatorStringLength(() => data().bezeichnung, null, 50));
	}

	protected pruefe(): boolean {
		return true;
	}

}
