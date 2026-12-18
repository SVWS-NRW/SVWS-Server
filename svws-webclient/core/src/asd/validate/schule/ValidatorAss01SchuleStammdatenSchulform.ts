import { Schulform } from '../../../asd/types/schule/Schulform';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAss01SchuleStammdatenSchulform extends Validator {

	private readonly _schulform: Supplier<string>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param schulform  die Schulform
	 * @param kontext    der Kontext des Validators
	 */
	public constructor(schulform: Supplier<string>, kontext: ValidatorKontext) {
		super(kontext);
		this._schulform = schulform;
	}

	protected pruefe(): boolean {
		const schulformKrz: string = this._schulform.get();
		try {
			return Schulform.data().getWertByKuerzel(schulformKrz) !== null;
		} catch (e: any) {
			this.addFehler(1, "Das Kürzel für die Schulform ist ungültig.");
			return false;
		}
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAss01SchuleStammdatenSchulform';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schule.ValidatorAss01SchuleStammdatenSchulform', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAss01SchuleStammdatenSchulform>('de.svws_nrw.asd.validate.schule.ValidatorAss01SchuleStammdatenSchulform');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAss01SchuleStammdatenSchulform(obj: unknown): ValidatorAss01SchuleStammdatenSchulform {
	return obj as ValidatorAss01SchuleStammdatenSchulform;
}
