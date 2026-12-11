import { ValidatorLsk10LehrerStammdatenKuerzel } from '../../../asd/validate/lehrer/ValidatorLsk10LehrerStammdatenKuerzel';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { JavaString } from '../../../java/lang/JavaString';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorLsk00LehrerStammdatenKuerzel extends Validator {

	/**
	 * Das Kürzel Statistik des Lehrers
	 */
	private readonly _kuerzelStatistik: Supplier<string | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param kuerzelStatistik   das Kürzel Statistik des Lehrers
	 * @param kontext            der Kontext des Validators
	 */
	public constructor(kuerzelStatistik: Supplier<string | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._kuerzelStatistik = kuerzelStatistik;
		this._validatoren.add(new ValidatorLsk10LehrerStammdatenKuerzel(this.getNotNullSupplier(kuerzelStatistik), kontext));
	}

	protected pruefe(): boolean {
		const kuerzelStatistik: string | null = this._kuerzelStatistik.get();
		if ((kuerzelStatistik === null) || JavaString.isBlank(kuerzelStatistik)) {
			this.addFehler(0, "Das Feld 'Kürzel Statistik' muss besetzt sein.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.lehrer.ValidatorLsk00LehrerStammdatenKuerzel';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.lehrer.ValidatorLsk00LehrerStammdatenKuerzel', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorLsk00LehrerStammdatenKuerzel>('de.svws_nrw.asd.validate.lehrer.ValidatorLsk00LehrerStammdatenKuerzel');

}

export function cast_de_svws_nrw_asd_validate_lehrer_ValidatorLsk00LehrerStammdatenKuerzel(obj: unknown): ValidatorLsk00LehrerStammdatenKuerzel {
	return obj as ValidatorLsk00LehrerStammdatenKuerzel;
}
