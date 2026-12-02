import { Talentschule } from '../../../asd/types/schule/Talentschule';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAst02SchuleStammdatenTalentschule extends Validator {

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
	}

	protected pruefe(): boolean {
		if (!Talentschule.data().isGueltig(this.idTalentschule.get(), this.kontext().getSchuljahr())) {
			this.addFehler(0, "Talentschule: Der eingetragene Wert für das Feld 'Talentschule' ist für das ausgewählte Schuljahr nicht gültig. Bitte prüfen.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAst02SchuleStammdatenTalentschule';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schule.ValidatorAst02SchuleStammdatenTalentschule', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAst02SchuleStammdatenTalentschule>('de.svws_nrw.asd.validate.schule.ValidatorAst02SchuleStammdatenTalentschule');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAst02SchuleStammdatenTalentschule(obj: unknown): ValidatorAst02SchuleStammdatenTalentschule {
	return obj as ValidatorAst02SchuleStammdatenTalentschule;
}
