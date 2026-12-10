import { ValidatorAzi17SchuleZusatzerhebungenInternate } from '../../../asd/validate/schule/ValidatorAzi17SchuleZusatzerhebungenInternate';
import { ValidatorAzi15SchuleZusatzerhebungenInternate } from '../../../asd/validate/schule/ValidatorAzi15SchuleZusatzerhebungenInternate';
import { ValidatorAzi11SchuleZusatzerhebungenInternate } from '../../../asd/validate/schule/ValidatorAzi11SchuleZusatzerhebungenInternate';
import { ValidatorAzi13SchuleZusatzerhebungenInternate } from '../../../asd/validate/schule/ValidatorAzi13SchuleZusatzerhebungenInternate';
import { ValidatorAzi16SchuleZusatzerhebungenInternate } from '../../../asd/validate/schule/ValidatorAzi16SchuleZusatzerhebungenInternate';
import { ValidatorAzi14SchuleZusatzerhebungenInternate } from '../../../asd/validate/schule/ValidatorAzi14SchuleZusatzerhebungenInternate';
import { FormBilingualerUnterricht } from '../../../asd/types/schule/FormBilingualerUnterricht';
import { InternatArt } from '../../../asd/types/schule/InternatArt';
import { ValidatorAzi10SchuleZusatzerhebungenInternate } from '../../../asd/validate/schule/ValidatorAzi10SchuleZusatzerhebungenInternate';
import type { Supplier } from '../../../java/util/function/Supplier';
import { ValidatorAzi12SchuleZusatzerhebungenInternate } from '../../../asd/validate/schule/ValidatorAzi12SchuleZusatzerhebungenInternate';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAzi02SchuleZusatzerhebungenInternate extends Validator {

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
		const internatArt: InternatArt | null = InternatArt.data().getWertByIDOrNull(this.idInternatArt.get());
		this._validatoren.add(new ValidatorAzi10SchuleZusatzerhebungenInternate({ get: () => internatArt }, anzahlInternatplaetzeJungenMoeglich, anzahlInternatplaetzeJungenBelegt, kontext));
		this._validatoren.add(new ValidatorAzi11SchuleZusatzerhebungenInternate({ get: () => internatArt }, anzahlInternatplaetzeJungenMoeglich, anzahlInternatplaetzeJungenBelegt, kontext));
		this._validatoren.add(new ValidatorAzi12SchuleZusatzerhebungenInternate({ get: () => internatArt }, anzahlInternatplaetzeMaedchenMoeglich, anzahlInternatplaetzeMaedchenBelegt, anzahlInternatplaetzeNeutralMoeglich, anzahlInternatplaetzeNeutralBelegt, kontext));
		this._validatoren.add(new ValidatorAzi13SchuleZusatzerhebungenInternate({ get: () => internatArt }, anzahlInternatplaetzeMaedchenMoeglich, anzahlInternatplaetzeMaedchenBelegt, kontext));
		this._validatoren.add(new ValidatorAzi14SchuleZusatzerhebungenInternate({ get: () => internatArt }, anzahlInternatplaetzeMaedchenMoeglich, anzahlInternatplaetzeMaedchenBelegt, kontext));
		this._validatoren.add(new ValidatorAzi15SchuleZusatzerhebungenInternate({ get: () => internatArt }, anzahlInternatplaetzeJungenMoeglich, anzahlInternatplaetzeJungenBelegt, anzahlInternatplaetzeNeutralMoeglich, anzahlInternatplaetzeNeutralBelegt, kontext));
		this._validatoren.add(new ValidatorAzi16SchuleZusatzerhebungenInternate({ get: () => internatArt }, anzahlInternatplaetzeJungenMoeglich, anzahlInternatplaetzeJungenBelegt, anzahlInternatplaetzeMaedchenMoeglich, anzahlInternatplaetzeMaedchenBelegt, anzahlInternatplaetzeNeutralMoeglich, anzahlInternatplaetzeNeutralBelegt, kontext));
		this._validatoren.add(new ValidatorAzi17SchuleZusatzerhebungenInternate({ get: () => internatArt }, anzahlInternatplaetzeJungenMoeglich, anzahlInternatplaetzeJungenBelegt, anzahlInternatplaetzeMaedchenMoeglich, anzahlInternatplaetzeMaedchenBelegt, anzahlInternatplaetzeNeutralMoeglich, anzahlInternatplaetzeNeutralBelegt, kontext));
	}

	protected pruefe(): boolean {
		if (!FormBilingualerUnterricht.data().isGueltig(this.idInternatArt.get(), this.kontext().getSchuljahr())) {
			this.addFehler(0, "Zusatzerhebung Internate: Der eingetragene Wert für das Feld 'Art des Internats' ist für das ausgewählte Schuljahr nicht gültig. Bitte prüfen.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAzi02SchuleZusatzerhebungenInternate';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schule.ValidatorAzi02SchuleZusatzerhebungenInternate', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAzi02SchuleZusatzerhebungenInternate>('de.svws_nrw.asd.validate.schule.ValidatorAzi02SchuleZusatzerhebungenInternate');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAzi02SchuleZusatzerhebungenInternate(obj: unknown): ValidatorAzi02SchuleZusatzerhebungenInternate {
	return obj as ValidatorAzi02SchuleZusatzerhebungenInternate;
}
