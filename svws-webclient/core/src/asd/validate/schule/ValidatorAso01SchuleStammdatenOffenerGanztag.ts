import { FormOffenerGanztag } from '../../../asd/types/schule/FormOffenerGanztag';
import { ValidatorAso02SchuleStammdatenOffenerGanztag } from '../../../asd/validate/schule/ValidatorAso02SchuleStammdatenOffenerGanztag';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAso01SchuleStammdatenOffenerGanztag extends Validator {

	private readonly idFormOffenerGanztag: Supplier<number>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idFormOffenerGanztag    die ID des Feldes 'Form des offenen Ganztags'
	 * @param kontext                 der Kontext des Validators
	 */
	public constructor(idFormOffenerGanztag: Supplier<number>, kontext: ValidatorKontext) {
		super(kontext);
		this.idFormOffenerGanztag = idFormOffenerGanztag;
		this._validatoren.add(new ValidatorAso02SchuleStammdatenOffenerGanztag(idFormOffenerGanztag, kontext));
	}

	protected pruefe(): boolean {
		const formOffenerGanztag: FormOffenerGanztag | null = FormOffenerGanztag.data().getWertByIDOrNull(this.idFormOffenerGanztag.get());
		if (formOffenerGanztag === null) {
			this.addFehler(0, "Offener Ganztag: Das Feld 'Form des offenen Ganztags' muss zulässig sein.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAso01SchuleStammdatenOffenerGanztag';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schule.ValidatorAso01SchuleStammdatenOffenerGanztag', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAso01SchuleStammdatenOffenerGanztag>('de.svws_nrw.asd.validate.schule.ValidatorAso01SchuleStammdatenOffenerGanztag');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAso01SchuleStammdatenOffenerGanztag(obj: unknown): ValidatorAso01SchuleStammdatenOffenerGanztag {
	return obj as ValidatorAso01SchuleStammdatenOffenerGanztag;
}
