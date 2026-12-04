import { SchulabschlussAllgemeinbildend } from '../../../asd/types/schule/SchulabschlussAllgemeinbildend';
import { ValidatorSbsa02SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss } from '../../../asd/validate/schueler/ValidatorSbsa02SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorSbsa01SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss extends Validator {

	/**
	 * Der Schlüssel des höchsten allgemeinbildenden Abschlusses an dieser Schule
	 */
	private readonly _schluesselAbschlussartAllgemeinbildendDieseSchule: Supplier<string>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param schuljahr                                           Schuljahr
	 * @param schluesselAbschlussartAllgemeinbildendDieseSchule   der Schlüssel des höchsten allgemeinbildenden Abschlusses an dieser Schule
	 * @param kontext                                             der Kontext des Validators
	 */
	public constructor(schuljahr: Supplier<number>, schluesselAbschlussartAllgemeinbildendDieseSchule: Supplier<string>, kontext: ValidatorKontext) {
		super(kontext);
		this._schluesselAbschlussartAllgemeinbildendDieseSchule = schluesselAbschlussartAllgemeinbildendDieseSchule;
		this._validatoren.add(new ValidatorSbsa02SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss(schuljahr, schluesselAbschlussartAllgemeinbildendDieseSchule, kontext));
	}

	protected pruefe(): boolean {
		const schluessel: string = this._schluesselAbschlussartAllgemeinbildendDieseSchule.get();
		if (SchulabschlussAllgemeinbildend.data().getWertBySchluessel(schluessel) === null) {
			this.addFehler(0, "Höchster allgemeinbildender Abschluss des Schülers: Das Feld 'Höchster allgemeinbildender Abschluss' muss zulässig sein.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schueler.ValidatorSbsa01SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schueler.ValidatorSbsa01SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorSbsa01SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss>('de.svws_nrw.asd.validate.schueler.ValidatorSbsa01SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss');

}

export function cast_de_svws_nrw_asd_validate_schueler_ValidatorSbsa01SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss(obj: unknown): ValidatorSbsa01SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss {
	return obj as ValidatorSbsa01SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss;
}
