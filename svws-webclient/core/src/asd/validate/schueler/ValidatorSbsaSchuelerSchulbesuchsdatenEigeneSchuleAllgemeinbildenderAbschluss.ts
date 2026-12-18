import { ValidatorSbsa00SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss } from '../../../asd/validate/schueler/ValidatorSbsa00SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorSbsaSchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss extends Validator {


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idSchuljahresabschnitt                              die ID des Schuljahresabschnitts
	 * @param schluesselAbschlussartAllgemeinbildendDieseSchule   der Schlüssel des höchsten allgemeinen Abschlusses an dieser Schule
	 * @param kontext                                             der Kontext des Validators
	 */
	public constructor(idSchuljahresabschnitt: Supplier<number | null>, schluesselAbschlussartAllgemeinbildendDieseSchule: Supplier<string | null>, kontext: ValidatorKontext) {
		super(kontext);
		const schuljahr: Supplier<number> = { get: () => kontext.getSchuljahrBySchuljahresabschnitt(this.getNotNullSupplierLong(idSchuljahresabschnitt)) };
		this._validatoren.add(new ValidatorSbsa00SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss(schuljahr, schluesselAbschlussartAllgemeinbildendDieseSchule, kontext));
	}

	protected pruefe(): boolean {
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schueler.ValidatorSbsaSchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schueler.ValidatorSbsaSchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorSbsaSchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss>('de.svws_nrw.asd.validate.schueler.ValidatorSbsaSchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss');

}

export function cast_de_svws_nrw_asd_validate_schueler_ValidatorSbsaSchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss(obj: unknown): ValidatorSbsaSchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss {
	return obj as ValidatorSbsaSchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss;
}
