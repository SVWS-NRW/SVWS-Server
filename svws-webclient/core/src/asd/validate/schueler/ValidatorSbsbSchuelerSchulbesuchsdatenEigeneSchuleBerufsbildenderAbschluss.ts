import { ValidatorSbsb00SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss } from '../../../asd/validate/schueler/ValidatorSbsb00SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorSbsbSchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss extends Validator {


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param schluesselAbschlussartBerufsbildendDieseSchule   der Schlüssel des höchsten berufsbildenden Abschlusses an dieser Schule
	 * @param kontext                                          der Kontext des Validators
	 */
	public constructor(schluesselAbschlussartBerufsbildendDieseSchule: Supplier<string | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._validatoren.add(new ValidatorSbsb00SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss(schluesselAbschlussartBerufsbildendDieseSchule, kontext));
	}

	protected pruefe(): boolean {
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schueler.ValidatorSbsbSchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.schueler.ValidatorSbsbSchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorSbsbSchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss>('de.svws_nrw.asd.validate.schueler.ValidatorSbsbSchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss');

}

export function cast_de_svws_nrw_asd_validate_schueler_ValidatorSbsbSchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss(obj: unknown): ValidatorSbsbSchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss {
	return obj as ValidatorSbsbSchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss;
}
