import { Jahrgaenge } from '../../../asd/types/jahrgang/Jahrgaenge';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Foerderschwerpunkt } from '../../../asd/types/schule/Foerderschwerpunkt';
import { CoreTypeData } from '../../../asd/data/CoreTypeData';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorSlfe12SchuelerLernabschnittsdatenFoerderschwerpunktEinsKombination extends Validator {

	private readonly _idFoerderschwerpunkt1: Supplier<number | null>;

	private readonly _idJahrgang: Supplier<number | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param idFoerderschwerpunkt1   die Katalog-ID des ersten Förderschwerpunkts
	 * @param idJahrgang              die Katalog-ID des Jahrgangs
	 * @param kontext                 der Kontext des Validators
	 */
	public constructor(idFoerderschwerpunkt1: Supplier<number | null>, idJahrgang: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._idFoerderschwerpunkt1 = idFoerderschwerpunkt1;
		this._idJahrgang = idJahrgang;
	}

	protected pruefe(): boolean {
		const idJahrgang: number | null = this._idJahrgang.get();
		if (idJahrgang === null) {
			return true;
		}
		const jahrgang: Jahrgaenge | null = Jahrgaenge.data().getWertByIDOrNull(idJahrgang);
		if (jahrgang as unknown !== Jahrgaenge.HAUSFRUEHERZIEHUNG as unknown) {
			return true;
		}
		const idFoerderschwerpunkt1: number | null = this._idFoerderschwerpunkt1.get();
		const fs1: Foerderschwerpunkt | null = (idFoerderschwerpunkt1 === null) ? null : Foerderschwerpunkt.data().getWertByIDOrNull(idFoerderschwerpunkt1);
		if ((fs1 as unknown !== Foerderschwerpunkt.BL as unknown) && (fs1 as unknown !== Foerderschwerpunkt.GH as unknown) && (fs1 as unknown !== Foerderschwerpunkt.SG as unknown) && (fs1 as unknown !== Foerderschwerpunkt.SH as unknown)) {
			const jahrgangEintrag: CoreTypeData | null = Jahrgaenge.data().getEintragByID(idJahrgang);
			const jahrgangText: string = (jahrgangEintrag !== null) ? jahrgangEintrag.text : "Hausfrüherziehung für Hör- bzw. Sehgeschädigte";
			this.addFehler(0, "Förderschwerpunkt des Schülers: In Jahrgängen der " + jahrgangText + " muss der 1. Förderschwerpunkt 'BL', 'GH', 'SG' oder 'SH' lauten.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schueler.ValidatorSlfe12SchuelerLernabschnittsdatenFoerderschwerpunktEinsKombination';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schueler.ValidatorSlfe12SchuelerLernabschnittsdatenFoerderschwerpunktEinsKombination', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorSlfe12SchuelerLernabschnittsdatenFoerderschwerpunktEinsKombination>('de.svws_nrw.asd.validate.schueler.ValidatorSlfe12SchuelerLernabschnittsdatenFoerderschwerpunktEinsKombination');

}

export function cast_de_svws_nrw_asd_validate_schueler_ValidatorSlfe12SchuelerLernabschnittsdatenFoerderschwerpunktEinsKombination(obj: unknown): ValidatorSlfe12SchuelerLernabschnittsdatenFoerderschwerpunktEinsKombination {
	return obj as ValidatorSlfe12SchuelerLernabschnittsdatenFoerderschwerpunktEinsKombination;
}
