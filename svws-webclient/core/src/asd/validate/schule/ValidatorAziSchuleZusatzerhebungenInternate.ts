import { ValidatorAzi01SchuleZusatzerhebungenInternate } from '../../../asd/validate/schule/ValidatorAzi01SchuleZusatzerhebungenInternate';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAziSchuleZusatzerhebungenInternate extends Validator {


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
		this._validatoren.add(new ValidatorAzi01SchuleZusatzerhebungenInternate(idInternatArt, anzahlInternatplaetzeJungenMoeglich, anzahlInternatplaetzeJungenBelegt, anzahlInternatplaetzeMaedchenMoeglich, anzahlInternatplaetzeMaedchenBelegt, anzahlInternatplaetzeNeutralMoeglich, anzahlInternatplaetzeNeutralBelegt, kontext));
	}

	protected pruefe(): boolean {
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAziSchuleZusatzerhebungenInternate';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.schule.ValidatorAziSchuleZusatzerhebungenInternate', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAziSchuleZusatzerhebungenInternate>('de.svws_nrw.asd.validate.schule.ValidatorAziSchuleZusatzerhebungenInternate');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAziSchuleZusatzerhebungenInternate(obj: unknown): ValidatorAziSchuleZusatzerhebungenInternate {
	return obj as ValidatorAziSchuleZusatzerhebungenInternate;
}
