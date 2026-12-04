import { ValidatorSbsa01SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss } from '../../../asd/validate/schueler/ValidatorSbsa01SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { JavaString } from '../../../java/lang/JavaString';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorSbsa00SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss extends Validator {

	/**
	 * Der Schlüssel des höchsten allgemeinen Abschlusses an dieser Schule
	 */
	private readonly _schluesselAbschlussartAllgemeinbildendDieseSchule: Supplier<string | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param schuljahr                                           Schuljahr
	 * @param schluesselAbschlussartAllgemeinbildendDieseSchule   der Schlüssel des höchsten allgemeinen Abschlusses an dieser Schule
	 * @param kontext                                             der Kontext des Validators
	 */
	public constructor(schuljahr: Supplier<number>, schluesselAbschlussartAllgemeinbildendDieseSchule: Supplier<string | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._schluesselAbschlussartAllgemeinbildendDieseSchule = schluesselAbschlussartAllgemeinbildendDieseSchule;
		this._validatoren.add(new ValidatorSbsa01SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss(schuljahr, this.getNotNullSupplier(schluesselAbschlussartAllgemeinbildendDieseSchule), kontext));
	}

	protected pruefe(): boolean {
		const schluessel: string | null = this._schluesselAbschlussartAllgemeinbildendDieseSchule.get();
		if ((schluessel === null) || JavaString.isBlank(schluessel)) {
			this.addFehler(0, "Höchster allgemeinbildender Abschluss des Schülers: Kein Wert vorhanden");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schueler.ValidatorSbsa00SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schueler.ValidatorSbsa00SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorSbsa00SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss>('de.svws_nrw.asd.validate.schueler.ValidatorSbsa00SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss');

}

export function cast_de_svws_nrw_asd_validate_schueler_ValidatorSbsa00SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss(obj: unknown): ValidatorSbsa00SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss {
	return obj as ValidatorSbsa00SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss;
}
