import { ValidatorAsr00SchuleStammdatenReformpaedagogik } from '../../../asd/validate/schule/ValidatorAsr00SchuleStammdatenReformpaedagogik';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAsrSchuleStammdatenReformpaedagogik extends Validator {


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param idReformpaedagogik   die ID der Reformpädagogik der Schule
	 * @param kontext              der Kontext des Validators
	 */
	public constructor(idReformpaedagogik: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		const schuljahr: Supplier<number> = { get: () => kontext.getSchuljahr() };
		this._validatoren.add(new ValidatorAsr00SchuleStammdatenReformpaedagogik(schuljahr, idReformpaedagogik, kontext));
	}

	protected pruefe(): boolean {
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAsrSchuleStammdatenReformpaedagogik';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schule.ValidatorAsrSchuleStammdatenReformpaedagogik', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAsrSchuleStammdatenReformpaedagogik>('de.svws_nrw.asd.validate.schule.ValidatorAsrSchuleStammdatenReformpaedagogik');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAsrSchuleStammdatenReformpaedagogik(obj: unknown): ValidatorAsrSchuleStammdatenReformpaedagogik {
	return obj as ValidatorAsrSchuleStammdatenReformpaedagogik;
}
