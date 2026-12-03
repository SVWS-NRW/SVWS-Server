import { ValidatorSbsb00SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss } from '../../../asd/validate/schueler/ValidatorSbsb00SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Schuljahresabschnitt } from '../../../asd/data/schule/Schuljahresabschnitt';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorSbsbSchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss extends Validator {

	/**
	 * Die ID des Schuljahresabschnitts
	 */
	private readonly _idSchuljahresabschnitt: Supplier<number | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param idSchuljahresabschnitt                            die ID des Schuljahresabschnitts
	 * @param schluesselAbschlussartBerufsbildendDieseSchule    der Schlüssel des höchsten berufsbildenden Abschlusses an dieser Schule
	 * @param kontext                                           der Kontext des Validators
	 */
	public constructor(idSchuljahresabschnitt: Supplier<number | null>, schluesselAbschlussartBerufsbildendDieseSchule: Supplier<string | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._idSchuljahresabschnitt = idSchuljahresabschnitt;
		const schuljahr: Supplier<number> = { get: () => kontext.getSchuljahrBySchuljahresabschnitt(this.getNotNullSupplierLong(idSchuljahresabschnitt)) };
		this._validatoren.add(new ValidatorSbsb00SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss(schuljahr, schluesselAbschlussartBerufsbildendDieseSchule, kontext));
	}

	protected pruefe(): boolean {
		const sja: Schuljahresabschnitt | null = this.kontext().getSchuljahresabschnittByID(this.getNotNullSupplierLong(this._idSchuljahresabschnitt).get());
		if (sja === null) {
			this.addFehler(0, "Dem Schüler ist kein Schuljahresabschnitt zugeordnet");
			return false;
		}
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
