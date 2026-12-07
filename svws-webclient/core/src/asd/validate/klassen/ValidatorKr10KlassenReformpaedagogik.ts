import { JavaObject } from '../../../java/lang/JavaObject';
import { ValidatorAsr01SchuleStammdatenReformpaedagogik } from '../../../asd/validate/schule/ValidatorAsr01SchuleStammdatenReformpaedagogik';
import { ValidatorAsr00SchuleStammdatenReformpaedagogik } from '../../../asd/validate/schule/ValidatorAsr00SchuleStammdatenReformpaedagogik';
import { Reformpaedagogik } from '../../../asd/types/schule/Reformpaedagogik';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';
import { ValidatorAsr02SchuleStammdatenReformpaedagogik } from '../../../asd/validate/schule/ValidatorAsr02SchuleStammdatenReformpaedagogik';

export class ValidatorKr10KlassenReformpaedagogik extends Validator {

	/**
	 * das Feld reformpädagogik
	 */
	private readonly _idReformpaedagogik: Supplier<number | null>;

	/**
	 * das Feld istReformpädagogik
	 */
	private readonly _istReformpaedagogik: Supplier<boolean>;

	/**
	 * Schuljahr
	 */
	private readonly _schuljahr: Supplier<number>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idReformpaedagogik     das Feld Reformpädagogik
	 * @param istReformpaedagogik    istReformpädagogik
	 * @param schuljahr              das Schuljahr
	 * @param kontext                der Kontext des Validators
	 */
	public constructor(idReformpaedagogik: Supplier<number | null>, istReformpaedagogik: Supplier<boolean>, schuljahr: Supplier<number>, kontext: ValidatorKontext) {
		super(kontext);
		this._idReformpaedagogik = idReformpaedagogik;
		this._istReformpaedagogik = istReformpaedagogik;
		this._schuljahr = schuljahr;
	}

	protected pruefe(): boolean {
		const asr00: ValidatorAsr00SchuleStammdatenReformpaedagogik | null = new ValidatorAsr00SchuleStammdatenReformpaedagogik(this._schuljahr, this._idReformpaedagogik, this.kontext());
		const asr01: ValidatorAsr01SchuleStammdatenReformpaedagogik | null = new ValidatorAsr01SchuleStammdatenReformpaedagogik(this._schuljahr, this.getNotNullSupplierLong(this._idReformpaedagogik), this.kontext());
		const asr02: ValidatorAsr02SchuleStammdatenReformpaedagogik | null = new ValidatorAsr02SchuleStammdatenReformpaedagogik(this._schuljahr, this.getNotNullSupplierLong(this._idReformpaedagogik), this.kontext());
		if (asr00.pruefe() && asr01.pruefe() && asr02.pruefe()) {
			if (this._istReformpaedagogik.get() && JavaObject.equalsTranspiler(Reformpaedagogik.data().getWertByID(this._idReformpaedagogik.get()).name(), ("OE"))) {
				this.addFehler(0, "Reformpädagogik der Klasse: Sie haben angegeben, dass in dieser Klasse nach reformpädagogischen Grundsätzen unterrichtet wird. In den Schuldaten ist jedoch keine Reformpädagogik vermerkt. Bitte prüfen Sie Ihre Angaben.");
				return false;
			}
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.klassen.ValidatorKr10KlassenReformpaedagogik';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.klassen.ValidatorKr10KlassenReformpaedagogik', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorKr10KlassenReformpaedagogik>('de.svws_nrw.asd.validate.klassen.ValidatorKr10KlassenReformpaedagogik');

}

export function cast_de_svws_nrw_asd_validate_klassen_ValidatorKr10KlassenReformpaedagogik(obj: unknown): ValidatorKr10KlassenReformpaedagogik {
	return obj as ValidatorKr10KlassenReformpaedagogik;
}
