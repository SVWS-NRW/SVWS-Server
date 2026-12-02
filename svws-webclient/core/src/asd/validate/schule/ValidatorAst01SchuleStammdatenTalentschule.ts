import { ValidatorAst02SchuleStammdatenTalentschule } from '../../../asd/validate/schule/ValidatorAst02SchuleStammdatenTalentschule';
import { Talentschule } from '../../../asd/types/schule/Talentschule';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAst01SchuleStammdatenTalentschule extends Validator {

	private readonly idTalentschule: Supplier<number>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idTalentschule    die idTalentschule
	 * @param kontext           der Kontext des Validators
	 */
	public constructor(idTalentschule: Supplier<number>, kontext: ValidatorKontext) {
		super(kontext);
		this.idTalentschule = idTalentschule;
		this._validatoren.add(new ValidatorAst02SchuleStammdatenTalentschule(idTalentschule, kontext));
	}

	protected pruefe(): boolean {
		const talentschule: Talentschule | null = Talentschule.data().getWertByIDOrNull(this.idTalentschule.get());
		if (talentschule === null) {
			this.addFehler(0, "Talentschule: Das Feld 'Talentschule' muss zulässig sein.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAst01SchuleStammdatenTalentschule';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schule.ValidatorAst01SchuleStammdatenTalentschule', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAst01SchuleStammdatenTalentschule>('de.svws_nrw.asd.validate.schule.ValidatorAst01SchuleStammdatenTalentschule');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAst01SchuleStammdatenTalentschule(obj: unknown): ValidatorAst01SchuleStammdatenTalentschule {
	return obj as ValidatorAst01SchuleStammdatenTalentschule;
}
