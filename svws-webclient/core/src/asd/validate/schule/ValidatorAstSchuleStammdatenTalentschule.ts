import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';
import { ValidatorAsb00SchuleStammdatenBilingualerUnterricht } from '../../../asd/validate/schule/ValidatorAsb00SchuleStammdatenBilingualerUnterricht';

export class ValidatorAstSchuleStammdatenTalentschule extends Validator {


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idTalentschule    die idTalentschule
	 * @param kontext                    der Kontext des Validators
	 */
	public constructor(idTalentschule: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._validatoren.add(new ValidatorAsb00SchuleStammdatenBilingualerUnterricht(idTalentschule, kontext));
	}

	protected pruefe(): boolean {
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAstSchuleStammdatenTalentschule';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.schule.ValidatorAstSchuleStammdatenTalentschule', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAstSchuleStammdatenTalentschule>('de.svws_nrw.asd.validate.schule.ValidatorAstSchuleStammdatenTalentschule');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAstSchuleStammdatenTalentschule(obj: unknown): ValidatorAstSchuleStammdatenTalentschule {
	return obj as ValidatorAstSchuleStammdatenTalentschule;
}
