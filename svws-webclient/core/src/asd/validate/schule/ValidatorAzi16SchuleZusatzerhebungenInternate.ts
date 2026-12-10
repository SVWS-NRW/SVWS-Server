import { JavaObject } from '../../../java/lang/JavaObject';
import { InternatArt } from '../../../asd/types/schule/InternatArt';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAzi16SchuleZusatzerhebungenInternate extends Validator {

	private readonly internatArt: Supplier<InternatArt | null>;

	private readonly anzahlInternatplaetzeJungenMoeglich: Supplier<number | null>;

	private readonly anzahlInternatplaetzeJungenBelegt: Supplier<number | null>;

	private readonly anzahlInternatplaetzeMaedchenMoeglich: Supplier<number | null>;

	private readonly anzahlInternatplaetzeMaedchenBelegt: Supplier<number | null>;

	private readonly anzahlInternatplaetzeNeutralMoeglich: Supplier<number | null>;

	private readonly anzahlInternatplaetzeNeutralBelegt: Supplier<number | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param internatArt                              die InternatArt
	 * @param anzahlInternatplaetzeJungenMoeglich      die Anzahl der Internatplätze der Jungen möglich
	 * @param anzahlInternatplaetzeJungenBelegt        die Anzahl der Internatplätze der Jungen belegt
	 * @param anzahlInternatplaetzeMaedchenMoeglich    die Anzahl der Internatplätze der Mädchen möglich
	 * @param anzahlInternatplaetzeMaedchenBelegt      die Anzahl der Internatplätze der Mädchen belegt
	 * @param anzahlInternatplaetzeNeutralMoeglich     die Anzahl der Internatplätze Neutral möglich
	 * @param anzahlInternatplaetzeNeutralBelegt       die Anzahl der Internatplätze Neutral belegt
	 * @param kontext
	 */
	public constructor(internatArt: Supplier<InternatArt | null>, anzahlInternatplaetzeJungenMoeglich: Supplier<number | null>, anzahlInternatplaetzeJungenBelegt: Supplier<number | null>, anzahlInternatplaetzeMaedchenMoeglich: Supplier<number | null>, anzahlInternatplaetzeMaedchenBelegt: Supplier<number | null>, anzahlInternatplaetzeNeutralMoeglich: Supplier<number | null>, anzahlInternatplaetzeNeutralBelegt: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		this.internatArt = internatArt;
		this.anzahlInternatplaetzeJungenMoeglich = anzahlInternatplaetzeJungenMoeglich;
		this.anzahlInternatplaetzeJungenBelegt = anzahlInternatplaetzeJungenBelegt;
		this.anzahlInternatplaetzeMaedchenMoeglich = anzahlInternatplaetzeMaedchenMoeglich;
		this.anzahlInternatplaetzeMaedchenBelegt = anzahlInternatplaetzeMaedchenBelegt;
		this.anzahlInternatplaetzeNeutralMoeglich = anzahlInternatplaetzeNeutralMoeglich;
		this.anzahlInternatplaetzeNeutralBelegt = anzahlInternatplaetzeNeutralBelegt;
	}

	protected pruefe(): boolean {
		let jungenMoeglich: number | null = this.anzahlInternatplaetzeJungenMoeglich.get();
		let jungenBelegt: number | null = this.anzahlInternatplaetzeJungenBelegt.get();
		let maedchenMoeglich: number | null = this.anzahlInternatplaetzeMaedchenMoeglich.get();
		let maedchenBelegt: number | null = this.anzahlInternatplaetzeMaedchenBelegt.get();
		let neutralMoeglich: number | null = this.anzahlInternatplaetzeNeutralMoeglich.get();
		let neutralBelegt: number | null = this.anzahlInternatplaetzeNeutralBelegt.get();
		if (JavaObject.equalsTranspiler(InternatArt.INTERNAT_NEUTRAL, (this.internatArt.get())) && ((jungenMoeglich !== null && jungenMoeglich < 1) || (maedchenMoeglich !== null && maedchenMoeglich < 1)) && ((neutralMoeglich !== null && neutralMoeglich < 0) || (jungenBelegt !== null && jungenBelegt < 0) || (maedchenBelegt !== null && maedchenBelegt < 0) || (neutralBelegt !== null && neutralBelegt < 0))) {
			this.addFehler(0, "Zusatzerhebung Internate: Bei der Art des Internats 'Für Jungen und Mädchen' wurde entweder ausschließlich die Anzahl der Plätze nur für Jungen oder ausschließlich die Anzahl der Plätze nur für Mädchen angegeben. Bitte vervollständigen Sie Ihre Angaben.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAzi16SchuleZusatzerhebungenInternate';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schule.ValidatorAzi16SchuleZusatzerhebungenInternate', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAzi16SchuleZusatzerhebungenInternate>('de.svws_nrw.asd.validate.schule.ValidatorAzi16SchuleZusatzerhebungenInternate');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAzi16SchuleZusatzerhebungenInternate(obj: unknown): ValidatorAzi16SchuleZusatzerhebungenInternate {
	return obj as ValidatorAzi16SchuleZusatzerhebungenInternate;
}
