import { ValidatorAss01SchuleStammdatenSchulform } from '../../../asd/validate/schule/ValidatorAss01SchuleStammdatenSchulform';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { JavaString } from '../../../java/lang/JavaString';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAss00SchuleStammdatenSchulform extends Validator {

	private readonly _schulform: Supplier<string | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param schulform  die Schulform
	 * @param kontext    der Kontext des Validators
	 */
	public constructor(schulform: Supplier<string | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._schulform = schulform;
		this._validatoren.add(new ValidatorAss01SchuleStammdatenSchulform(this.getNotNullSupplier(schulform), kontext));
	}

	protected pruefe(): boolean {
		const schulformKrz: string | null = this._schulform.get();
		if ((schulformKrz === null) || JavaString.isBlank(schulformKrz)) {
			this.addFehler(0, "Die Schulform muss gesetzt sein.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAss00SchuleStammdatenSchulform';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.schule.ValidatorAss00SchuleStammdatenSchulform', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAss00SchuleStammdatenSchulform>('de.svws_nrw.asd.validate.schule.ValidatorAss00SchuleStammdatenSchulform');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAss00SchuleStammdatenSchulform(obj: unknown): ValidatorAss00SchuleStammdatenSchulform {
	return obj as ValidatorAss00SchuleStammdatenSchulform;
}
