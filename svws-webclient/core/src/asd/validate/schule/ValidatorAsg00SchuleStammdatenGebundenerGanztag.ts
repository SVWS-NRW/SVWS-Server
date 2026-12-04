import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { ValidatorAsg01SchuleStammdatenGebundenerGanztag } from '../../../asd/validate/schule/ValidatorAsg01SchuleStammdatenGebundenerGanztag';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAsg00SchuleStammdatenGebundenerGanztag extends Validator {

	private readonly idGebundenerGanztag: Supplier<number | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idGebundenerGanztag    die idGebundenerGanztag
	 * @param kontext                der Kontext des Validators
	 */
	public constructor(idGebundenerGanztag: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		this.idGebundenerGanztag = idGebundenerGanztag;
		this._validatoren.add(new ValidatorAsg01SchuleStammdatenGebundenerGanztag(this.getNotNullSupplierLong(idGebundenerGanztag), kontext));
	}

	protected pruefe(): boolean {
		const idGebundenerGanztagLong: number | null = this.idGebundenerGanztag.get();
		if (idGebundenerGanztagLong === null) {
			this.addFehler(0, "Gebundener Ganztag: Kein Wert vorhanden.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAsg00SchuleStammdatenGebundenerGanztag';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schule.ValidatorAsg00SchuleStammdatenGebundenerGanztag', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAsg00SchuleStammdatenGebundenerGanztag>('de.svws_nrw.asd.validate.schule.ValidatorAsg00SchuleStammdatenGebundenerGanztag');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAsg00SchuleStammdatenGebundenerGanztag(obj: unknown): ValidatorAsg00SchuleStammdatenGebundenerGanztag {
	return obj as ValidatorAsg00SchuleStammdatenGebundenerGanztag;
}
