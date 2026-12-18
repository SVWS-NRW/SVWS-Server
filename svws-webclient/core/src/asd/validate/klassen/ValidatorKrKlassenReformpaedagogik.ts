import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { ValidatorKr10KlassenReformpaedagogik } from '../../../asd/validate/klassen/ValidatorKr10KlassenReformpaedagogik';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorKrKlassenReformpaedagogik extends Validator {


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idReformpaedagogik       das Feld Reformpädagogik
	 * @param istReformpaedagogik      istReformpädagogik
	 * @param idSchuljahresabschnitt   das Schuljahr
	 * @param kontext                  der Kontext des Validators
	 */
	public constructor(idReformpaedagogik: Supplier<number | null>, istReformpaedagogik: Supplier<boolean>, idSchuljahresabschnitt: Supplier<number>, kontext: ValidatorKontext) {
		super(kontext);
		const schuljahr: Supplier<number> = { get: () => kontext.getSchuljahrBySchuljahresabschnitt(this.getNotNullSupplierLong(idSchuljahresabschnitt)) };
		this._validatoren.add(new ValidatorKr10KlassenReformpaedagogik(idReformpaedagogik, istReformpaedagogik, schuljahr, kontext));
	}

	protected pruefe(): boolean {
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.klassen.ValidatorKrKlassenReformpaedagogik';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.klassen.ValidatorKrKlassenReformpaedagogik', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorKrKlassenReformpaedagogik>('de.svws_nrw.asd.validate.klassen.ValidatorKrKlassenReformpaedagogik');

}

export function cast_de_svws_nrw_asd_validate_klassen_ValidatorKrKlassenReformpaedagogik(obj: unknown): ValidatorKrKlassenReformpaedagogik {
	return obj as ValidatorKrKlassenReformpaedagogik;
}
