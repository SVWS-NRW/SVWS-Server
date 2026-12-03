import type { Supplier } from '../../../java/util/function/Supplier';
import { ValidatorKv10KlassenJva } from '../../../asd/validate/klassen/ValidatorKv10KlassenJva';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';
import { ValidatorKv11KlassenJva } from '../../../asd/validate/klassen/ValidatorKv11KlassenJva';

export class ValidatorKvKlassenJva extends Validator {


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem Kontext.
	 *
	 * @param istJvaKlassenDaten        das Feld istJva in KlassenDaten
	 * @param istJvaSchuleStammdaten    das Feld istJva in SchuleStammdaten
	 * @param kontext                   der Kontext des Validators
	 */
	public constructor(istJvaKlassenDaten: Supplier<boolean | null>, istJvaSchuleStammdaten: Supplier<boolean | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._validatoren.add(new ValidatorKv10KlassenJva(istJvaKlassenDaten, istJvaSchuleStammdaten, kontext));
		this._validatoren.add(new ValidatorKv11KlassenJva(istJvaKlassenDaten, istJvaSchuleStammdaten, kontext));
	}

	protected pruefe(): boolean {
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.klassen.ValidatorKvKlassenJva';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.klassen.ValidatorKvKlassenJva', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorKvKlassenJva>('de.svws_nrw.asd.validate.klassen.ValidatorKvKlassenJva');

}

export function cast_de_svws_nrw_asd_validate_klassen_ValidatorKvKlassenJva(obj: unknown): ValidatorKvKlassenJva {
	return obj as ValidatorKvKlassenJva;
}
