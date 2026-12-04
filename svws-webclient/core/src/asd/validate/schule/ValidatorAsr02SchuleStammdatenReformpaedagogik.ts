import { Reformpaedagogik } from '../../../asd/types/schule/Reformpaedagogik';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAsr02SchuleStammdatenReformpaedagogik extends Validator {

	/**
	 * Das zu prüfende Schuljahr
	 */
	private readonly _schuljahr: Supplier<number>;

	/**
	 * Die ID der Reformpädagogik der Schule
	 */
	private readonly _idReformpaedagogik: Supplier<number>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param schuljahr            das zu prüfende Schuljahr
	 * @param idReformpaedagogik   die ID der Reformpädagogik der Schule
	 * @param kontext              der Kontext des Validators
	 */
	public constructor(schuljahr: Supplier<number>, idReformpaedagogik: Supplier<number>, kontext: ValidatorKontext) {
		super(kontext);
		this._schuljahr = schuljahr;
		this._idReformpaedagogik = idReformpaedagogik;
	}

	protected pruefe(): boolean {
		const idReformpaedagogik: number = this._idReformpaedagogik.get().valueOf();
		if (!Reformpaedagogik.data().isGueltig(idReformpaedagogik, this._schuljahr.get())) {
			this.addFehler(0, "Reformpädagogik der Schule: Der eingetragene Wert für das Feld 'Reformpädagogik' ist für das ausgewählte Schuljahr nicht gültig. Bitte prüfen.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAsr02SchuleStammdatenReformpaedagogik';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schule.ValidatorAsr02SchuleStammdatenReformpaedagogik', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAsr02SchuleStammdatenReformpaedagogik>('de.svws_nrw.asd.validate.schule.ValidatorAsr02SchuleStammdatenReformpaedagogik');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAsr02SchuleStammdatenReformpaedagogik(obj: unknown): ValidatorAsr02SchuleStammdatenReformpaedagogik {
	return obj as ValidatorAsr02SchuleStammdatenReformpaedagogik;
}
