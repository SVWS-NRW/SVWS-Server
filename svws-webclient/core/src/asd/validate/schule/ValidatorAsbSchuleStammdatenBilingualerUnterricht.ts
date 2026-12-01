import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';
import { ValidatorAsb00SchuleStammdatenBilingualerUnterricht } from '../../../asd/validate/schule/ValidatorAsb00SchuleStammdatenBilingualerUnterricht';

export class ValidatorAsbSchuleStammdatenBilingualerUnterricht extends Validator {


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idBilingualerUnterricht    die idBilingualerUnterricht
	 * @param kontext                    der Kontext des Validators
	 */
	public constructor(idBilingualerUnterricht: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._validatoren.add(new ValidatorAsb00SchuleStammdatenBilingualerUnterricht(idBilingualerUnterricht, kontext));
	}

	protected pruefe(): boolean {
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAsbSchuleStammdatenBilingualerUnterricht';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schule.ValidatorAsbSchuleStammdatenBilingualerUnterricht', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAsbSchuleStammdatenBilingualerUnterricht>('de.svws_nrw.asd.validate.schule.ValidatorAsbSchuleStammdatenBilingualerUnterricht');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAsbSchuleStammdatenBilingualerUnterricht(obj: unknown): ValidatorAsbSchuleStammdatenBilingualerUnterricht {
	return obj as ValidatorAsbSchuleStammdatenBilingualerUnterricht;
}
