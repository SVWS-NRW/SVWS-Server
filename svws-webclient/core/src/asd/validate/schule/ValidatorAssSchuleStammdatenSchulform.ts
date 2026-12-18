import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorAss00SchuleStammdatenSchulform } from '../../../asd/validate/schule/ValidatorAss00SchuleStammdatenSchulform';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAssSchuleStammdatenSchulform extends Validator {


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param schulform  die Schulform
	 * @param kontext    der Kontext des Validators
	 */
	public constructor(schulform: Supplier<string | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._validatoren.add(new ValidatorAss00SchuleStammdatenSchulform(schulform, kontext));
	}

	protected pruefe(): boolean {
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAssSchuleStammdatenSchulform';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schule.ValidatorAssSchuleStammdatenSchulform', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAssSchuleStammdatenSchulform>('de.svws_nrw.asd.validate.schule.ValidatorAssSchuleStammdatenSchulform');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAssSchuleStammdatenSchulform(obj: unknown): ValidatorAssSchuleStammdatenSchulform {
	return obj as ValidatorAssSchuleStammdatenSchulform;
}
