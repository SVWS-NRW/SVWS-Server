import { Jahrgaenge } from '../../../asd/types/jahrgang/Jahrgaenge';
import { ValidatorSbg01SchuelerSchulbesuchsdatenUebergangsempfehlung } from '../../../asd/validate/schueler/ValidatorSbg01SchuelerSchulbesuchsdatenUebergangsempfehlung';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorSbg00SchuelerSchulbesuchsdatenUebergangsempfehlung extends Validator {

	/**
	 * Die Übergangsempfehlung-Grundschule-ID des Schülers
	 */
	private readonly _idUebergangsempfehlungGrundschule: Supplier<number | null>;

	/**
	 * Die ASD-Katalog-ID des Jahrgangs des Schülers
	 */
	private readonly _idJahrgang: Supplier<number | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem Kontext.
	 *
	 * @param idUebergangsempfehlungGrundschule   die ID der Übergangsempfehlung Grundschule des Schülers
	 * @param idJahrgang                          die ASD-Katalog-ID des Jahrgangs des Schülers
	 * @param kontext                             der Kontext des Validators
	 */
	public constructor(idUebergangsempfehlungGrundschule: Supplier<number | null>, idJahrgang: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._idUebergangsempfehlungGrundschule = idUebergangsempfehlungGrundschule;
		this._idJahrgang = idJahrgang;
		this._validatoren.add(new ValidatorSbg01SchuelerSchulbesuchsdatenUebergangsempfehlung(idUebergangsempfehlungGrundschule, kontext));
	}

	protected pruefe(): boolean {
		const idUebergangsempfehlungGrundschule: number | null = this._idUebergangsempfehlungGrundschule.get();
		const idJahrgang: number | null = this._idJahrgang.get();
		if ((idUebergangsempfehlungGrundschule === null) && (idJahrgang !== null)) {
			const jahrgang: Jahrgaenge | null = Jahrgaenge.data().getWertByIDOrNull(idJahrgang);
			if ((jahrgang as unknown === Jahrgaenge.JAHRGANG_05 as unknown) || (jahrgang as unknown === Jahrgaenge.JAHRGANG_06 as unknown)) {
				this.addFehler(0, "Übergangsempfehlung des Schülers: Das Feld 'Übergangsempfehlung Jg. 5' darf nicht leer sein.");
				return false;
			}
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schueler.ValidatorSbg00SchuelerSchulbesuchsdatenUebergangsempfehlung';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schueler.ValidatorSbg00SchuelerSchulbesuchsdatenUebergangsempfehlung', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorSbg00SchuelerSchulbesuchsdatenUebergangsempfehlung>('de.svws_nrw.asd.validate.schueler.ValidatorSbg00SchuelerSchulbesuchsdatenUebergangsempfehlung');

}

export function cast_de_svws_nrw_asd_validate_schueler_ValidatorSbg00SchuelerSchulbesuchsdatenUebergangsempfehlung(obj: unknown): ValidatorSbg00SchuelerSchulbesuchsdatenUebergangsempfehlung {
	return obj as ValidatorSbg00SchuelerSchulbesuchsdatenUebergangsempfehlung;
}
