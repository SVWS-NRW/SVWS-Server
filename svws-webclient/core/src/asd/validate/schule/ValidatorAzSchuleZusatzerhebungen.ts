import { ValidatorAziSchuleZusatzerhebungenInternate } from '../../../asd/validate/schule/ValidatorAziSchuleZusatzerhebungenInternate';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAzSchuleZusatzerhebungen extends Validator {


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idInternatArt                            die idInternatArt
	 * @param anzahlInternatplaetzeJungenMoeglich      die Anzahl der Internatplätze der Jungen möglich
	 * @param anzahlInternatplaetzeJungenBelegt        die Anzahl der Internatplätze der Jungen belegt
	 * @param anzahlInternatplaetzeMaedchenMoeglich    die Anzahl der Internatplätze der Mädchen möglich
	 * @param anzahlInternatplaetzeMaedchenBelegt      die Anzahl der Internatplätze der Mädchen belegt
	 * @param anzahlInternatplaetzeNeutralMoeglich     die Anzahl der Internatplätze Neutral möglich
	 * @param anzahlInternatplaetzeNeutralBelegt       die Anzahl der Internatplätze Neutral belegt
	 * @param kontext                                  der Kontext des Validators
	 */
	public constructor(idInternatArt: Supplier<number | null>, anzahlInternatplaetzeJungenMoeglich: Supplier<number | null>, anzahlInternatplaetzeJungenBelegt: Supplier<number | null>, anzahlInternatplaetzeMaedchenMoeglich: Supplier<number | null>, anzahlInternatplaetzeMaedchenBelegt: Supplier<number | null>, anzahlInternatplaetzeNeutralMoeglich: Supplier<number | null>, anzahlInternatplaetzeNeutralBelegt: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._validatoren.add(new ValidatorAziSchuleZusatzerhebungenInternate(idInternatArt, anzahlInternatplaetzeJungenMoeglich, anzahlInternatplaetzeJungenBelegt, anzahlInternatplaetzeMaedchenMoeglich, anzahlInternatplaetzeMaedchenBelegt, anzahlInternatplaetzeNeutralMoeglich, anzahlInternatplaetzeNeutralBelegt, kontext));
	}

	protected pruefe(): boolean {
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAzSchuleZusatzerhebungen';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schule.ValidatorAzSchuleZusatzerhebungen', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAzSchuleZusatzerhebungen>('de.svws_nrw.asd.validate.schule.ValidatorAzSchuleZusatzerhebungen');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAzSchuleZusatzerhebungen(obj: unknown): ValidatorAzSchuleZusatzerhebungen {
	return obj as ValidatorAzSchuleZusatzerhebungen;
}
