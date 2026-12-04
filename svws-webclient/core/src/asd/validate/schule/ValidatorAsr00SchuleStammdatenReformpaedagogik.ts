import { ValidatorAsr01SchuleStammdatenReformpaedagogik } from '../../../asd/validate/schule/ValidatorAsr01SchuleStammdatenReformpaedagogik';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAsr00SchuleStammdatenReformpaedagogik extends Validator {

	/**
	 * Die ID der Reformpädagogik der Schule
	 */
	private readonly _idReformpaedagogik: Supplier<number | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param schuljahr            das zu prüfende Schuljahr
	 * @param idReformpaedagogik   die ID der Reformpädagogik der Schule
	 * @param kontext              der Kontext des Validators
	 */
	public constructor(schuljahr: Supplier<number>, idReformpaedagogik: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._idReformpaedagogik = idReformpaedagogik;
		this._validatoren.add(new ValidatorAsr01SchuleStammdatenReformpaedagogik(schuljahr, this.getNotNullSupplierLong(idReformpaedagogik), kontext));
	}

	protected pruefe(): boolean {
		const idReformpaedagogik: number | null = this._idReformpaedagogik.get();
		if ((idReformpaedagogik === null) || (idReformpaedagogik < 0)) {
			this.addFehler(0, "Reformpädagogik der Schule: Kein Wert vorhanden.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAsr00SchuleStammdatenReformpaedagogik';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schule.ValidatorAsr00SchuleStammdatenReformpaedagogik', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAsr00SchuleStammdatenReformpaedagogik>('de.svws_nrw.asd.validate.schule.ValidatorAsr00SchuleStammdatenReformpaedagogik');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAsr00SchuleStammdatenReformpaedagogik(obj: unknown): ValidatorAsr00SchuleStammdatenReformpaedagogik {
	return obj as ValidatorAsr00SchuleStammdatenReformpaedagogik;
}
