import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';
import { ValidatorAsb01SchuleStammdatenBilingualerUnterricht } from '../../../asd/validate/schule/ValidatorAsb01SchuleStammdatenBilingualerUnterricht';

export class ValidatorAsb00SchuleStammdatenBilingualerUnterricht extends Validator {

	private readonly idBilingualerUnterricht: Supplier<number | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idBilingualerUnterricht    die idBilingualerUnterricht
	 * @param kontext                    der Kontext des Validators
	 */
	public constructor(idBilingualerUnterricht: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		this.idBilingualerUnterricht = idBilingualerUnterricht;
		this._validatoren.add(new ValidatorAsb01SchuleStammdatenBilingualerUnterricht(this.getNotNullSupplierLong(idBilingualerUnterricht), kontext));
	}

	protected pruefe(): boolean {
		const idBilingualerUnterrichtLong: number | null = this.idBilingualerUnterricht.get();
		if (idBilingualerUnterrichtLong === null) {
			this.addFehler(0, "Bilingualer Unterricht: Kein Wert vorhanden.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAsb00SchuleStammdatenBilingualerUnterricht';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schule.ValidatorAsb00SchuleStammdatenBilingualerUnterricht', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAsb00SchuleStammdatenBilingualerUnterricht>('de.svws_nrw.asd.validate.schule.ValidatorAsb00SchuleStammdatenBilingualerUnterricht');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAsb00SchuleStammdatenBilingualerUnterricht(obj: unknown): ValidatorAsb00SchuleStammdatenBilingualerUnterricht {
	return obj as ValidatorAsb00SchuleStammdatenBilingualerUnterricht;
}
