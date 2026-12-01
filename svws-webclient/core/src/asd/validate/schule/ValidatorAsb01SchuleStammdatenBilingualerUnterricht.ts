import { FormBilingualerUnterricht } from '../../../asd/types/schule/FormBilingualerUnterricht';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { ValidatorAsb02SchuleStammdatenBilingualerUnterricht } from '../../../asd/validate/schule/ValidatorAsb02SchuleStammdatenBilingualerUnterricht';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAsb01SchuleStammdatenBilingualerUnterricht extends Validator {

	private readonly idBilingualerUnterricht: Supplier<number>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idBilingualerUnterricht    die idBilingualerUnterricht
	 * @param kontext                    der Kontext des Validators
	 */
	public constructor(idBilingualerUnterricht: Supplier<number>, kontext: ValidatorKontext) {
		super(kontext);
		this.idBilingualerUnterricht = idBilingualerUnterricht;
		this._validatoren.add(new ValidatorAsb02SchuleStammdatenBilingualerUnterricht(idBilingualerUnterricht, kontext));
	}

	protected pruefe(): boolean {
		const bilingual: FormBilingualerUnterricht | null = FormBilingualerUnterricht.data().getWertByIDOrNull(this.idBilingualerUnterricht.get());
		if (bilingual === null) {
			this.addFehler(0, "Bilingualer Unterricht: Das Feld 'Form bilingualer Unterricht' muss zulässig sein.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAsb01SchuleStammdatenBilingualerUnterricht';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schule.ValidatorAsb01SchuleStammdatenBilingualerUnterricht', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAsb01SchuleStammdatenBilingualerUnterricht>('de.svws_nrw.asd.validate.schule.ValidatorAsb01SchuleStammdatenBilingualerUnterricht');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAsb01SchuleStammdatenBilingualerUnterricht(obj: unknown): ValidatorAsb01SchuleStammdatenBilingualerUnterricht {
	return obj as ValidatorAsb01SchuleStammdatenBilingualerUnterricht;
}
