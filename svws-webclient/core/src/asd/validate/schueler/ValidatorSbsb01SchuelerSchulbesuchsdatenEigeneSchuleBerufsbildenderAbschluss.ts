import type { Supplier } from '../../../java/util/function/Supplier';
import { SchulabschlussBerufsbildend } from '../../../asd/types/schule/SchulabschlussBerufsbildend';
import { Class } from '../../../java/lang/Class';
import { JavaString } from '../../../java/lang/JavaString';
import { ValidatorSbsb02SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss } from '../../../asd/validate/schueler/ValidatorSbsb02SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorSbsb01SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss extends Validator {

	/**
	 * Der Schlüssel des höchsten berufsbildenden Abschlusses an dieser Schule
	 */
	private readonly _schluesselAbschlussartBerufsbildendDieseSchule: Supplier<string | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param schluesselAbschlussartBerufsbildendDieseSchule   der Schlüssel des höchsten berufsbildenden Abschlusses an dieser Schule
	 * @param kontext                                          der Kontext des Validators
	 */
	public constructor(schluesselAbschlussartBerufsbildendDieseSchule: Supplier<string | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._schluesselAbschlussartBerufsbildendDieseSchule = schluesselAbschlussartBerufsbildendDieseSchule;
		this._validatoren.add(new ValidatorSbsb02SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss(schluesselAbschlussartBerufsbildendDieseSchule, kontext));
	}

	protected pruefe(): boolean {
		const schluessel: string | null = this._schluesselAbschlussartBerufsbildendDieseSchule.get();
		if ((schluessel === null) || JavaString.isBlank(schluessel)) {
			return true;
		}
		if (SchulabschlussBerufsbildend.data().getWertBySchluessel(schluessel) === null) {
			this.addFehler(0, "Höchster berufsbildender Abschluss des Schülers: Das Feld 'Höchster berufsbildender Abschluss' muss zulässig sein.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schueler.ValidatorSbsb01SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.schueler.ValidatorSbsb01SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorSbsb01SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss>('de.svws_nrw.asd.validate.schueler.ValidatorSbsb01SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss');

}

export function cast_de_svws_nrw_asd_validate_schueler_ValidatorSbsb01SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss(obj: unknown): ValidatorSbsb01SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss {
	return obj as ValidatorSbsb01SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss;
}
