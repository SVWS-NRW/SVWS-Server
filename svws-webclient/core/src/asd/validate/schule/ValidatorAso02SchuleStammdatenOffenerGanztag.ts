import { FormOffenerGanztag } from '../../../asd/types/schule/FormOffenerGanztag';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAso02SchuleStammdatenOffenerGanztag extends Validator {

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
	}

	protected pruefe(): boolean {
		if (!FormOffenerGanztag.data().isGueltig(this.idFormOffenerGanztag.get(), this.kontext().getSchuljahr())) {
			this.addFehler(0, "Offener Ganztag: Der eingetragene Wert für das Feld 'Form des offenen Ganztags' ist für das ausgewählte Schuljahr nicht gültig. Bitte prüfen.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAso02SchuleStammdatenOffenerGanztag';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.schule.ValidatorAso02SchuleStammdatenOffenerGanztag', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAso02SchuleStammdatenOffenerGanztag>('de.svws_nrw.asd.validate.schule.ValidatorAso02SchuleStammdatenOffenerGanztag');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAso02SchuleStammdatenOffenerGanztag(obj: unknown): ValidatorAso02SchuleStammdatenOffenerGanztag {
	return obj as ValidatorAso02SchuleStammdatenOffenerGanztag;
}
