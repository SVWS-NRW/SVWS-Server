import { JavaObject } from '../../../java/lang/JavaObject';
import { InternatArt } from '../../../asd/types/schule/InternatArt';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAzi17SchuleZusatzerhebungenInternate extends Validator {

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
	 * @param kontext                                  der Kontext des Validators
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
		if (JavaObject.equalsTranspiler(InternatArt.INTERNAT_NEUTRAL, (this.internatArt.get())) && ((jungenMoeglich !== null && jungenBelegt !== null && jungenMoeglich < jungenBelegt) || (maedchenMoeglich !== null && maedchenBelegt !== null && maedchenMoeglich < maedchenBelegt) || (neutralMoeglich !== null && neutralBelegt !== null && neutralMoeglich < neutralBelegt))) {
			this.addFehler(0, "Zusatzerhebung Internate: Bei Internaten 'für Jungen und Mädchen' darf die Zahl der belegten Plätze für Mädchen, Jungen und geschlechtsneutrale Plätze jeweils die Zahl der möglichen Plätze nicht überschreiten.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAzi17SchuleZusatzerhebungenInternate';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schule.ValidatorAzi17SchuleZusatzerhebungenInternate', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAzi17SchuleZusatzerhebungenInternate>('de.svws_nrw.asd.validate.schule.ValidatorAzi17SchuleZusatzerhebungenInternate');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAzi17SchuleZusatzerhebungenInternate(obj: unknown): ValidatorAzi17SchuleZusatzerhebungenInternate {
	return obj as ValidatorAzi17SchuleZusatzerhebungenInternate;
}
