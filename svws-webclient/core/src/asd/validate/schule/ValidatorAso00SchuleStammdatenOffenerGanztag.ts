import { ValidatorAso01SchuleStammdatenOffenerGanztag } from '../../../asd/validate/schule/ValidatorAso01SchuleStammdatenOffenerGanztag';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAso00SchuleStammdatenOffenerGanztag extends Validator {

	private readonly idFormOffenerGanztag: Supplier<number | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idFormOffenerGanztag    die ID des Feldes 'Form des offenen Ganztags'
	 * @param kontext                 der Kontext des Validators
	 */
	public constructor(idFormOffenerGanztag: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		this.idFormOffenerGanztag = idFormOffenerGanztag;
		this._validatoren.add(new ValidatorAso01SchuleStammdatenOffenerGanztag(this.getNotNullSupplierLong(idFormOffenerGanztag), kontext));
	}

	protected pruefe(): boolean {
		const idFormOffenerGanztag: number | null = this.idFormOffenerGanztag.get();
		if (idFormOffenerGanztag === null) {
			this.addFehler(0, "Offener Ganztag: Kein Wert vorhanden.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAso00SchuleStammdatenOffenerGanztag';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.schule.ValidatorAso00SchuleStammdatenOffenerGanztag', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAso00SchuleStammdatenOffenerGanztag>('de.svws_nrw.asd.validate.schule.ValidatorAso00SchuleStammdatenOffenerGanztag');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAso00SchuleStammdatenOffenerGanztag(obj: unknown): ValidatorAso00SchuleStammdatenOffenerGanztag {
	return obj as ValidatorAso00SchuleStammdatenOffenerGanztag;
}
