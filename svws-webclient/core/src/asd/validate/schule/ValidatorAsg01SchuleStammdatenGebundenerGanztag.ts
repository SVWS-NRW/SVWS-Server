import { ValidatorAsg02SchuleStammdatenGebundenerGanztag } from '../../../asd/validate/schule/ValidatorAsg02SchuleStammdatenGebundenerGanztag';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { FormGebundenerGanztag } from '../../../asd/types/schule/FormGebundenerGanztag';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAsg01SchuleStammdatenGebundenerGanztag extends Validator {

	private readonly idGebundenerGanztag: Supplier<number>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idGebundenerGanztag    die idGebundenerGanztag
	 * @param kontext                der Kontext des Validators
	 */
	public constructor(idGebundenerGanztag: Supplier<number>, kontext: ValidatorKontext) {
		super(kontext);
		this.idGebundenerGanztag = idGebundenerGanztag;
		this._validatoren.add(new ValidatorAsg02SchuleStammdatenGebundenerGanztag(idGebundenerGanztag, kontext));
	}

	protected pruefe(): boolean {
		const formGebundenerGanztag: FormGebundenerGanztag | null = FormGebundenerGanztag.data().getWertByIDOrNull(this.idGebundenerGanztag.get());
		if (formGebundenerGanztag === null) {
			this.addFehler(0, "Gebundener Ganztag: Das Feld 'Form des gebundenen Ganztags' muss zulässig sein.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAsg01SchuleStammdatenGebundenerGanztag';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.schule.ValidatorAsg01SchuleStammdatenGebundenerGanztag', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAsg01SchuleStammdatenGebundenerGanztag>('de.svws_nrw.asd.validate.schule.ValidatorAsg01SchuleStammdatenGebundenerGanztag');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAsg01SchuleStammdatenGebundenerGanztag(obj: unknown): ValidatorAsg01SchuleStammdatenGebundenerGanztag {
	return obj as ValidatorAsg01SchuleStammdatenGebundenerGanztag;
}
