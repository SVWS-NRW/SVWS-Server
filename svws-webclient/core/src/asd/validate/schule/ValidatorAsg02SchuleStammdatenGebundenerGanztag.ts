import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { FormGebundenerGanztag } from '../../../asd/types/schule/FormGebundenerGanztag';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAsg02SchuleStammdatenGebundenerGanztag extends Validator {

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
	}

	protected pruefe(): boolean {
		if (!FormGebundenerGanztag.data().isGueltig(this.idGebundenerGanztag.get(), this.kontext().getSchuljahr())) {
			this.addFehler(0, "Gebundener Ganztag: Der eingetragene Wert für das Feld 'Form des gebundenen Ganztags' ist für das ausgewählte Schuljahr nicht gültig. Bitte prüfen.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAsg02SchuleStammdatenGebundenerGanztag';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.schule.ValidatorAsg02SchuleStammdatenGebundenerGanztag', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAsg02SchuleStammdatenGebundenerGanztag>('de.svws_nrw.asd.validate.schule.ValidatorAsg02SchuleStammdatenGebundenerGanztag');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAsg02SchuleStammdatenGebundenerGanztag(obj: unknown): ValidatorAsg02SchuleStammdatenGebundenerGanztag {
	return obj as ValidatorAsg02SchuleStammdatenGebundenerGanztag;
}
