import type { Supplier } from '../../../java/util/function/Supplier';
import { ValidatorAso00SchuleStammdatenOffenerGanztag } from '../../../asd/validate/schule/ValidatorAso00SchuleStammdatenOffenerGanztag';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAsoSchuleStammdatenOffenerGanztag extends Validator {


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idFormOffenerGanztag    die ID des Feldes 'Form des offenen Ganztags'
	 * @param kontext                 der Kontext des Validators
	 */
	public constructor(idFormOffenerGanztag: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._validatoren.add(new ValidatorAso00SchuleStammdatenOffenerGanztag(idFormOffenerGanztag, kontext));
	}

	protected pruefe(): boolean {
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAsoSchuleStammdatenOffenerGanztag';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schule.ValidatorAsoSchuleStammdatenOffenerGanztag', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAsoSchuleStammdatenOffenerGanztag>('de.svws_nrw.asd.validate.schule.ValidatorAsoSchuleStammdatenOffenerGanztag');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAsoSchuleStammdatenOffenerGanztag(obj: unknown): ValidatorAsoSchuleStammdatenOffenerGanztag {
	return obj as ValidatorAsoSchuleStammdatenOffenerGanztag;
}
