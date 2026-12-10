import { ValidatorAzi02SchuleZusatzerhebungenInternate } from '../../../asd/validate/schule/ValidatorAzi02SchuleZusatzerhebungenInternate';
import { InternatArt } from '../../../asd/types/schule/InternatArt';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAzi01SchuleZusatzerhebungenInternate extends Validator {

	private readonly idInternatArt: Supplier<number | null>;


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
		this.idInternatArt = idInternatArt;
		this._validatoren.add(new ValidatorAzi02SchuleZusatzerhebungenInternate(idInternatArt, anzahlInternatplaetzeJungenMoeglich, anzahlInternatplaetzeJungenBelegt, anzahlInternatplaetzeMaedchenMoeglich, anzahlInternatplaetzeMaedchenBelegt, anzahlInternatplaetzeNeutralMoeglich, anzahlInternatplaetzeNeutralBelegt, kontext));
	}

	protected pruefe(): boolean {
		const internatArt: InternatArt | null = InternatArt.data().getWertByIDOrNull(this.idInternatArt.get());
		if (internatArt === null) {
			this.addFehler(0, "Zusatzerhebung Internate: Das Feld 'Art des Internats' muss zulässig sein.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAzi01SchuleZusatzerhebungenInternate';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schule.ValidatorAzi01SchuleZusatzerhebungenInternate', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAzi01SchuleZusatzerhebungenInternate>('de.svws_nrw.asd.validate.schule.ValidatorAzi01SchuleZusatzerhebungenInternate');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAzi01SchuleZusatzerhebungenInternate(obj: unknown): ValidatorAzi01SchuleZusatzerhebungenInternate {
	return obj as ValidatorAzi01SchuleZusatzerhebungenInternate;
}
