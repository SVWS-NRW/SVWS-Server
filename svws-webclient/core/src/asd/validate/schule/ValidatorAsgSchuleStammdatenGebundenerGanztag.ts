import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';
import { ValidatorAsg00SchuleStammdatenGebundenerGanztag } from '../../../asd/validate/schule/ValidatorAsg00SchuleStammdatenGebundenerGanztag';

export class ValidatorAsgSchuleStammdatenGebundenerGanztag extends Validator {


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idGebundenerGanztag    die idGebundenerGanztag
	 * @param kontext                der Kontext des Validators
	 */
	public constructor(idGebundenerGanztag: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._validatoren.add(new ValidatorAsg00SchuleStammdatenGebundenerGanztag(idGebundenerGanztag, kontext));
	}

	protected pruefe(): boolean {
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAsgSchuleStammdatenGebundenerGanztag';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.schule.ValidatorAsgSchuleStammdatenGebundenerGanztag', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAsgSchuleStammdatenGebundenerGanztag>('de.svws_nrw.asd.validate.schule.ValidatorAsgSchuleStammdatenGebundenerGanztag');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAsgSchuleStammdatenGebundenerGanztag(obj: unknown): ValidatorAsgSchuleStammdatenGebundenerGanztag {
	return obj as ValidatorAsgSchuleStammdatenGebundenerGanztag;
}
