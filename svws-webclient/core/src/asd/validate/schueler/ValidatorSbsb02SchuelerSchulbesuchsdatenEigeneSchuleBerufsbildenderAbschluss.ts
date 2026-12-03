import type { Supplier } from '../../../java/util/function/Supplier';
import { SchulabschlussBerufsbildend } from '../../../asd/types/schule/SchulabschlussBerufsbildend';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorSbsb02SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss extends Validator {

	/**
	 * Das Schuljahr
	 */
	private readonly _schuljahr: Supplier<number>;

	/**
	 * Der Schlüssel des höchsten berufsbildenden Abschlusses an dieser Schule
	 */
	private readonly _schluesselAbschlussartBerufsbildendDieseSchule: Supplier<string>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param schuljahr                                        das Schuljahr
	 * @param schluesselAbschlussartBerufsbildendDieseSchule   der Schlüssel des höchsten berufsbildenden Abschlusses an dieser Schule
	 * @param kontext                                          der Kontext des Validators
	 */
	public constructor(schuljahr: Supplier<number>, schluesselAbschlussartBerufsbildendDieseSchule: Supplier<string>, kontext: ValidatorKontext) {
		super(kontext);
		this._schuljahr = schuljahr;
		this._schluesselAbschlussartBerufsbildendDieseSchule = schluesselAbschlussartBerufsbildendDieseSchule;
	}

	protected pruefe(): boolean {
		if (SchulabschlussBerufsbildend.data().getEintragBySchuljahrUndSchluessel(this._schuljahr.get(), this._schluesselAbschlussartBerufsbildendDieseSchule.get()) === null) {
			this.addFehler(0, "Höchster berufsbildender Abschluss des Schülers: Der eingetragene Wert für das Feld 'Höchster berufsbildender Abschluss des Schülers' ist für das ausgewählte Schuljahr nicht gültig. Bitte prüfen.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schueler.ValidatorSbsb02SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schueler.ValidatorSbsb02SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorSbsb02SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss>('de.svws_nrw.asd.validate.schueler.ValidatorSbsb02SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss');

}

export function cast_de_svws_nrw_asd_validate_schueler_ValidatorSbsb02SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss(obj: unknown): ValidatorSbsb02SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss {
	return obj as ValidatorSbsb02SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss;
}
