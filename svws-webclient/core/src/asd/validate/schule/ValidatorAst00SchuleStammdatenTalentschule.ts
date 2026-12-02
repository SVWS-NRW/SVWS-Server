import { ValidatorAst01SchuleStammdatenTalentschule } from '../../../asd/validate/schule/ValidatorAst01SchuleStammdatenTalentschule';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAst00SchuleStammdatenTalentschule extends Validator {

	private readonly idTalentschule: Supplier<number | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idTalentschule    die idTalentschule
	 * @param kontext           der Kontext des Validators
	 */
	public constructor(idTalentschule: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		this.idTalentschule = idTalentschule;
		this._validatoren.add(new ValidatorAst01SchuleStammdatenTalentschule(this.getNotNullSupplierLong(idTalentschule), kontext));
	}

	protected pruefe(): boolean {
		const idTalentschuleLong: number | null = this.idTalentschule.get();
		if (idTalentschuleLong === null) {
			this.addFehler(0, "Talentschule: Kein Wert vorhanden.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAst00SchuleStammdatenTalentschule';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schule.ValidatorAst00SchuleStammdatenTalentschule', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAst00SchuleStammdatenTalentschule>('de.svws_nrw.asd.validate.schule.ValidatorAst00SchuleStammdatenTalentschule');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAst00SchuleStammdatenTalentschule(obj: unknown): ValidatorAst00SchuleStammdatenTalentschule {
	return obj as ValidatorAst00SchuleStammdatenTalentschule;
}
