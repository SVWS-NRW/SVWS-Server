import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { JavaString } from '../../../java/lang/JavaString';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorLsk10LehrerStammdatenKuerzel extends Validator {

	/**
	 * Das Kürzel Statistik des Lehrers
	 */
	private readonly _kuerzelStatistik: Supplier<string>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param kuerzelStatistik   das Kürzel Statistik des Lehrers
	 * @param kontext            der Kontext des Validators
	 */
	public constructor(kuerzelStatistik: Supplier<string>, kontext: ValidatorKontext) {
		super(kontext);
		this._kuerzelStatistik = kuerzelStatistik;
	}

	protected pruefe(): boolean {
		const kuerzelStatistik: string = this._kuerzelStatistik.get();
		if (!JavaString.matches(kuerzelStatistik, "^[A-ZÄÖÜ][A-ZÄÖÜ0-9 -]{0,3}$")) {
			this.addFehler(0, "Der Eintrag '" + kuerzelStatistik + "' ist als Lehrerkürzel unzulässig. Zulässig sind: 1. Stelle: A-Z, Ä, Ö, Ü; 2.-4. Stelle: A-Z, Ä, Ö, Ü, -, 'kein Eintrag'. Buchstaben müssen großgeschrieben werden.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.lehrer.ValidatorLsk10LehrerStammdatenKuerzel';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.lehrer.ValidatorLsk10LehrerStammdatenKuerzel', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorLsk10LehrerStammdatenKuerzel>('de.svws_nrw.asd.validate.lehrer.ValidatorLsk10LehrerStammdatenKuerzel');

}

export function cast_de_svws_nrw_asd_validate_lehrer_ValidatorLsk10LehrerStammdatenKuerzel(obj: unknown): ValidatorLsk10LehrerStammdatenKuerzel {
	return obj as ValidatorLsk10LehrerStammdatenKuerzel;
}
