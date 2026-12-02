import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Foerderschwerpunkt } from '../../../asd/types/schule/Foerderschwerpunkt';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorSlfe13SchuelerLernabschnittsdatenFoerderschwerpunktEins extends Validator {

	private readonly _idFoerderschwerpunkt1: Supplier<number | null>;

	private readonly _idFoerderschwerpunkt2: Supplier<number | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param idFoerderschwerpunkt1   die Katalog-ID des ersten Förderschwerpunkts
	 * @param idFoerderschwerpunkt2   die Katalog-ID des zweiten Förderschwerpunkts
	 * @param kontext                 der Kontext des Validators
	 */
	public constructor(idFoerderschwerpunkt1: Supplier<number | null>, idFoerderschwerpunkt2: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._idFoerderschwerpunkt1 = idFoerderschwerpunkt1;
		this._idFoerderschwerpunkt2 = idFoerderschwerpunkt2;
	}

	protected pruefe(): boolean {
		const idFoerderschwerpunkt1: number | null = this._idFoerderschwerpunkt1.get();
		const idFoerderschwerpunkt2: number | null = this._idFoerderschwerpunkt2.get();
		if ((idFoerderschwerpunkt1 === null) && (idFoerderschwerpunkt2 === null)) {
			return true;
		}
		const fs1: Foerderschwerpunkt | null = (idFoerderschwerpunkt1 === null) ? null : Foerderschwerpunkt.data().getWertByIDOrNull(idFoerderschwerpunkt1);
		const fs2: Foerderschwerpunkt | null = (idFoerderschwerpunkt2 === null) ? null : Foerderschwerpunkt.data().getWertByIDOrNull(idFoerderschwerpunkt2);
		if (ValidatorSlfe13SchuelerLernabschnittsdatenFoerderschwerpunktEins.istUnzulaessigerFoerderschwerpunkt(fs1) || ValidatorSlfe13SchuelerLernabschnittsdatenFoerderschwerpunktEins.istUnzulaessigerFoerderschwerpunkt(fs2)) {
			this.addFehler(0, "Förderschwerpunkt des Schülers: Die Förderschwerpunkte 'BL', 'EZ', 'GB', 'GH', 'KB' und 'KR' sind hier nicht zulässig.");
			return false;
		}
		return true;
	}

	/**
	 * Prüft, ob der übergebene Förderschwerpunkt zu den unzulässigen Werten gehört.
	 *
	 * @param fs   der zu prüfende Förderschwerpunkt
	 *
	 * @return true, wenn der Förderschwerpunkt unzulässig ist, ansonsten false
	 */
	private static istUnzulaessigerFoerderschwerpunkt(fs: Foerderschwerpunkt | null): boolean {
		return (fs as unknown === Foerderschwerpunkt.BL as unknown) || (fs as unknown === Foerderschwerpunkt.EZ as unknown) || (fs as unknown === Foerderschwerpunkt.GB as unknown) || (fs as unknown === Foerderschwerpunkt.GH as unknown) || (fs as unknown === Foerderschwerpunkt.KB as unknown) || (fs as unknown === Foerderschwerpunkt.KR as unknown);
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schueler.ValidatorSlfe13SchuelerLernabschnittsdatenFoerderschwerpunktEins';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.schueler.ValidatorSlfe13SchuelerLernabschnittsdatenFoerderschwerpunktEins', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorSlfe13SchuelerLernabschnittsdatenFoerderschwerpunktEins>('de.svws_nrw.asd.validate.schueler.ValidatorSlfe13SchuelerLernabschnittsdatenFoerderschwerpunktEins');

}

export function cast_de_svws_nrw_asd_validate_schueler_ValidatorSlfe13SchuelerLernabschnittsdatenFoerderschwerpunktEins(obj: unknown): ValidatorSlfe13SchuelerLernabschnittsdatenFoerderschwerpunktEins {
	return obj as ValidatorSlfe13SchuelerLernabschnittsdatenFoerderschwerpunktEins;
}
