import { ValidatorSbgSchuelerSchulbesuchsdatenUebergangsempfehlung } from '../../../asd/validate/schueler/ValidatorSbgSchuelerSchulbesuchsdatenUebergangsempfehlung';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';
import { ValidatorSbsSchuelerSchulbesuchsdatenEigeneSchule } from '../../../asd/validate/schueler/ValidatorSbsSchuelerSchulbesuchsdatenEigeneSchule';

export class ValidatorSbSchuelerSchulbesuchsdaten extends Validator {


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param idKuerzelGrundschuleUebergangsempfehlung            GrundschuleUebergangsempfehlung ID
	 * @param idJahrgang                                          die ASD-Katalog-ID des Jahrgangs des Schülers
	 * @param idSchuljahresabschnitt                              die ID des Schuljahresabschnitts
	 * @param schluesselAbschlussartAllgemeinbildendDieseSchule   der Schlüssel des höchsten berufsbildenden Abschlusses an dieser Schule
	 * @param schluesselAbschlussartBerufsbildendDieseSchule      der Schlüssel des höchsten berufsbildenden Abschlusses an dieser Schule
	 * @param kontext                                             der Kontext des Validators
	 */
	public constructor(idKuerzelGrundschuleUebergangsempfehlung: Supplier<number | null>, idJahrgang: Supplier<number | null>, idSchuljahresabschnitt: Supplier<number | null>, schluesselAbschlussartAllgemeinbildendDieseSchule: Supplier<string | null>, schluesselAbschlussartBerufsbildendDieseSchule: Supplier<string | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._validatoren.add(new ValidatorSbgSchuelerSchulbesuchsdatenUebergangsempfehlung(idKuerzelGrundschuleUebergangsempfehlung, idJahrgang, kontext));
		this._validatoren.add(new ValidatorSbsSchuelerSchulbesuchsdatenEigeneSchule(idSchuljahresabschnitt, schluesselAbschlussartAllgemeinbildendDieseSchule, schluesselAbschlussartBerufsbildendDieseSchule, kontext));
	}

	protected pruefe(): boolean {
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schueler.ValidatorSbSchuelerSchulbesuchsdaten';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schueler.ValidatorSbSchuelerSchulbesuchsdaten', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorSbSchuelerSchulbesuchsdaten>('de.svws_nrw.asd.validate.schueler.ValidatorSbSchuelerSchulbesuchsdaten');

}

export function cast_de_svws_nrw_asd_validate_schueler_ValidatorSbSchuelerSchulbesuchsdaten(obj: unknown): ValidatorSbSchuelerSchulbesuchsdaten {
	return obj as ValidatorSbSchuelerSchulbesuchsdaten;
}
