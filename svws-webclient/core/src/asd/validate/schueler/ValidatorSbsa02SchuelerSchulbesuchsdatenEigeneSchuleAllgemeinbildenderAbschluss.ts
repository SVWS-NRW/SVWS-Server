import { SchulabschlussAllgemeinbildend } from '../../../asd/types/schule/SchulabschlussAllgemeinbildend';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorSbsa02SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss extends Validator {

	/**
	 * Das aktuelle Schuljahr
	 */
	private readonly _schuljahr: Supplier<number>;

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
		this._schuljahr = schuljahr;
	}

	protected pruefe(): boolean {
		const schluessel: string = this._schluesselAbschlussartAllgemeinbildendDieseSchule.get();
		if (SchulabschlussAllgemeinbildend.data().getEintragBySchuljahrUndSchluessel(this._schuljahr.get(), schluessel) === null) {
			this.addFehler(0, "Höchster allgemeinbildender Abschluss des Schülers': Der eingetragene Wert für das Feld 'Höchster allgemeinbildender Abschluss des Schülers' ist für das ausgewählte Schuljahr nicht gültig. Bitte prüfen..");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schueler.ValidatorSbsa02SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schueler.ValidatorSbsa02SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorSbsa02SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss>('de.svws_nrw.asd.validate.schueler.ValidatorSbsa02SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss');

}

export function cast_de_svws_nrw_asd_validate_schueler_ValidatorSbsa02SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss(obj: unknown): ValidatorSbsa02SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss {
	return obj as ValidatorSbsa02SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss;
}
