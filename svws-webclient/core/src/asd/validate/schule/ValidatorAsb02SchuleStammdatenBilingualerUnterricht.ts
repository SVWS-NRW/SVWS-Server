import { FormBilingualerUnterricht } from '../../../asd/types/schule/FormBilingualerUnterricht';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAsb02SchuleStammdatenBilingualerUnterricht extends Validator {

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
	}

	protected pruefe(): boolean {
		if (!FormBilingualerUnterricht.data().isGueltig(this.idBilingualerUnterricht.get(), this.kontext().getSchuljahr())) {
			this.addFehler(0, "Bilingualer Unterricht: Der eingetragene Wert für das Feld 'Form bilingualer Unterricht' ist für das ausgewählte Schuljahr nicht gültig. Bitte prüfen.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAsb02SchuleStammdatenBilingualerUnterricht';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schule.ValidatorAsb02SchuleStammdatenBilingualerUnterricht', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAsb02SchuleStammdatenBilingualerUnterricht>('de.svws_nrw.asd.validate.schule.ValidatorAsb02SchuleStammdatenBilingualerUnterricht');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAsb02SchuleStammdatenBilingualerUnterricht(obj: unknown): ValidatorAsb02SchuleStammdatenBilingualerUnterricht {
	return obj as ValidatorAsb02SchuleStammdatenBilingualerUnterricht;
}
