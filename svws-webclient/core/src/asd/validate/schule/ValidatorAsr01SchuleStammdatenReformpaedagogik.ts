import { Reformpaedagogik } from '../../../asd/types/schule/Reformpaedagogik';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';
import { ValidatorAsr02SchuleStammdatenReformpaedagogik } from '../../../asd/validate/schule/ValidatorAsr02SchuleStammdatenReformpaedagogik';

export class ValidatorAsr01SchuleStammdatenReformpaedagogik extends Validator {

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
		this._idReformpaedagogik = idReformpaedagogik;
		this._validatoren.add(new ValidatorAsr02SchuleStammdatenReformpaedagogik(schuljahr, idReformpaedagogik, kontext));
	}

	protected pruefe(): boolean {
		const idReformpaedagogik: number = this._idReformpaedagogik.get().valueOf();
		if (Reformpaedagogik.data().getWertByIDOrNull(idReformpaedagogik) === null) {
			this.addFehler(0, "Reformpädagogik der Schule: Das Feld 'Reformpädagogik' muss zulässig sein.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAsr01SchuleStammdatenReformpaedagogik';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schule.ValidatorAsr01SchuleStammdatenReformpaedagogik', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAsr01SchuleStammdatenReformpaedagogik>('de.svws_nrw.asd.validate.schule.ValidatorAsr01SchuleStammdatenReformpaedagogik');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAsr01SchuleStammdatenReformpaedagogik(obj: unknown): ValidatorAsr01SchuleStammdatenReformpaedagogik {
	return obj as ValidatorAsr01SchuleStammdatenReformpaedagogik;
}
