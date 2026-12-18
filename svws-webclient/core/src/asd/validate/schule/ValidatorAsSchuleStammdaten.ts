import { ValidatorAsoSchuleStammdatenOffenerGanztag } from '../../../asd/validate/schule/ValidatorAsoSchuleStammdatenOffenerGanztag';
import { ValidatorAsrSchuleStammdatenReformpaedagogik } from '../../../asd/validate/schule/ValidatorAsrSchuleStammdatenReformpaedagogik';
import type { Supplier } from '../../../java/util/function/Supplier';
import { ValidatorAstSchuleStammdatenTalentschule } from '../../../asd/validate/schule/ValidatorAstSchuleStammdatenTalentschule';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { ValidatorAsgSchuleStammdatenGebundenerGanztag } from '../../../asd/validate/schule/ValidatorAsgSchuleStammdatenGebundenerGanztag';
import { Validator } from '../../../asd/validate/Validator';
import { ValidatorAsbSchuleStammdatenBilingualerUnterricht } from '../../../asd/validate/schule/ValidatorAsbSchuleStammdatenBilingualerUnterricht';
import { ValidatorAssSchuleStammdatenSchulform } from '../../../asd/validate/schule/ValidatorAssSchuleStammdatenSchulform';

export class ValidatorAsSchuleStammdaten extends Validator {


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param schulform                 die Schulform
	 * @param idFormOffenerGanztag      die Form des offenen Ganztags
	 * @param idBilingualerUnterricht   die Form des bilingualen Unterrichts
	 * @param idTalentschule            Talentschule
	 * @param idGebundenerGanztag       gebundener Ganztag
	 * @param idReformpaedagogik        Reformpädagogik
	 * @param kontext                   der Kontext des Validators
	 */
	public constructor(schulform: Supplier<string | null>, idFormOffenerGanztag: Supplier<number | null>, idBilingualerUnterricht: Supplier<number | null>, idTalentschule: Supplier<number | null>, idGebundenerGanztag: Supplier<number | null>, idReformpaedagogik: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._validatoren.add(new ValidatorAsbSchuleStammdatenBilingualerUnterricht(idBilingualerUnterricht, kontext));
		this._validatoren.add(new ValidatorAsgSchuleStammdatenGebundenerGanztag(idGebundenerGanztag, kontext));
		this._validatoren.add(new ValidatorAsoSchuleStammdatenOffenerGanztag(idFormOffenerGanztag, kontext));
		this._validatoren.add(new ValidatorAsrSchuleStammdatenReformpaedagogik(idReformpaedagogik, kontext));
		this._validatoren.add(new ValidatorAssSchuleStammdatenSchulform(schulform, kontext));
		this._validatoren.add(new ValidatorAstSchuleStammdatenTalentschule(idTalentschule, kontext));
	}

	protected pruefe(): boolean {
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAsSchuleStammdaten';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.schule.ValidatorAsSchuleStammdaten', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAsSchuleStammdaten>('de.svws_nrw.asd.validate.schule.ValidatorAsSchuleStammdaten');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAsSchuleStammdaten(obj: unknown): ValidatorAsSchuleStammdaten {
	return obj as ValidatorAsSchuleStammdaten;
}
