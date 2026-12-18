import { ValidatorSbsaSchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss } from '../../../asd/validate/schueler/ValidatorSbsaSchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss';
import { ValidatorSbsbSchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss } from '../../../asd/validate/schueler/ValidatorSbsbSchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorSbsSchuelerSchulbesuchsdatenEigeneSchule extends Validator {


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param idSchuljahresabschnitt                              die ID des Schuljahresabschnitts
	 * @param schluesselAbschlussartAllgemeinbildendDieseSchule   der Schlüssel des höchsten berufsbildenden Abschlusses an dieser Schule
	 * @param schluesselAbschlussartBerufsbildendDieseSchule      der Schlüssel des höchsten berufsbildenden Abschlusses an dieser Schule
	 * @param kontext                                             der Kontext des Validators
	 */
	public constructor(idSchuljahresabschnitt: Supplier<number | null>, schluesselAbschlussartAllgemeinbildendDieseSchule: Supplier<string | null>, schluesselAbschlussartBerufsbildendDieseSchule: Supplier<string | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._validatoren.add(new ValidatorSbsaSchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss(idSchuljahresabschnitt, schluesselAbschlussartBerufsbildendDieseSchule, kontext));
		this._validatoren.add(new ValidatorSbsbSchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss(idSchuljahresabschnitt, schluesselAbschlussartBerufsbildendDieseSchule, kontext));
	}

	protected pruefe(): boolean {
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schueler.ValidatorSbsSchuelerSchulbesuchsdatenEigeneSchule';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schueler.ValidatorSbsSchuelerSchulbesuchsdatenEigeneSchule', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorSbsSchuelerSchulbesuchsdatenEigeneSchule>('de.svws_nrw.asd.validate.schueler.ValidatorSbsSchuelerSchulbesuchsdatenEigeneSchule');

}

export function cast_de_svws_nrw_asd_validate_schueler_ValidatorSbsSchuelerSchulbesuchsdatenEigeneSchule(obj: unknown): ValidatorSbsSchuelerSchulbesuchsdatenEigeneSchule {
	return obj as ValidatorSbsSchuelerSchulbesuchsdatenEigeneSchule;
}
