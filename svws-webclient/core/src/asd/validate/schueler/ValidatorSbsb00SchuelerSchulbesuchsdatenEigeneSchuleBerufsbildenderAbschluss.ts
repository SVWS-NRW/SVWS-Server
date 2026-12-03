import { ValidatorSbsb01SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss } from '../../../asd/validate/schueler/ValidatorSbsb01SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { JavaString } from '../../../java/lang/JavaString';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorSbsb00SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss extends Validator {

	/**
	 * Der Schlüssel des höchsten berufsbildenden Abschlusses an dieser Schule
	 */
	private readonly _schluesselAbschlussartBerufsbildendDieseSchule: Supplier<string | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param schuljahr                                        das Schuljahr
	 * @param schluesselAbschlussartBerufsbildendDieseSchule   der Schlüssel des höchsten berufsbildenden Abschlusses an dieser Schule
	 * @param kontext                                          der Kontext des Validators
	 */
	public constructor(schuljahr: Supplier<number>, schluesselAbschlussartBerufsbildendDieseSchule: Supplier<string | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._schluesselAbschlussartBerufsbildendDieseSchule = schluesselAbschlussartBerufsbildendDieseSchule;
		this._validatoren.add(new ValidatorSbsb01SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss(schuljahr, this.getNotNullSupplier(schluesselAbschlussartBerufsbildendDieseSchule), kontext));
	}

	protected pruefe(): boolean {
		const schluessel: string | null = this._schluesselAbschlussartBerufsbildendDieseSchule.get();
		if ((schluessel === null) || JavaString.isBlank(schluessel)) {
			this.addFehler(0, "Höchster berufsbildender Abschluss des Schülers: Kein Wert vorhanden");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schueler.ValidatorSbsb00SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.schueler.ValidatorSbsb00SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorSbsb00SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss>('de.svws_nrw.asd.validate.schueler.ValidatorSbsb00SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss');

}

export function cast_de_svws_nrw_asd_validate_schueler_ValidatorSbsb00SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss(obj: unknown): ValidatorSbsb00SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss {
	return obj as ValidatorSbsb00SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss;
}
