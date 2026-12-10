import { JavaObject } from '../../../java/lang/JavaObject';
import { InternatArt } from '../../../asd/types/schule/InternatArt';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAzi12SchuleZusatzerhebungenInternate extends Validator {

	private readonly internatArt: Supplier<InternatArt | null>;

	private readonly anzahlInternatplaetzeMaedchenMoeglich: Supplier<number | null>;

	private readonly anzahlInternatplaetzeMaedchenBelegt: Supplier<number | null>;

	private readonly anzahlInternatplaetzeNeutralMoeglich: Supplier<number | null>;

	private readonly anzahlInternatplaetzeNeutralBelegt: Supplier<number | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param internatArt                              die InternatArt
	 * @param anzahlInternatplaetzeMaedchenMoeglich    die Anzahl der Internatplätze der Mädchen möglich
	 * @param anzahlInternatplaetzeMaedchenBelegt      die Anzahl der Internatplätze der Mädchen belegt
	 * @param anzahlInternatplaetzeNeutralMoeglich     die Anzahl der Internatplätze Neutral möglich
	 * @param anzahlInternatplaetzeNeutralBelegt       die Anzahl der Internatplätze Neutral belegt
	 * @param kontext                                  der Kontext des Validators
	 */
	public constructor(internatArt: Supplier<InternatArt | null>, anzahlInternatplaetzeMaedchenMoeglich: Supplier<number | null>, anzahlInternatplaetzeMaedchenBelegt: Supplier<number | null>, anzahlInternatplaetzeNeutralMoeglich: Supplier<number | null>, anzahlInternatplaetzeNeutralBelegt: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		this.internatArt = internatArt;
		this.anzahlInternatplaetzeMaedchenMoeglich = anzahlInternatplaetzeMaedchenMoeglich;
		this.anzahlInternatplaetzeMaedchenBelegt = anzahlInternatplaetzeMaedchenBelegt;
		this.anzahlInternatplaetzeNeutralMoeglich = anzahlInternatplaetzeNeutralMoeglich;
		this.anzahlInternatplaetzeNeutralBelegt = anzahlInternatplaetzeNeutralBelegt;
	}

	protected pruefe(): boolean {
		let maedchenMoeglich: number | null = this.anzahlInternatplaetzeMaedchenMoeglich.get();
		let maedchenBelegt: number | null = this.anzahlInternatplaetzeMaedchenBelegt.get();
		let neutralMoeglich: number | null = this.anzahlInternatplaetzeNeutralMoeglich.get();
		let neutralBelegt: number | null = this.anzahlInternatplaetzeNeutralBelegt.get();
		if (JavaObject.equalsTranspiler(InternatArt.INTERNAT_JUNGEN, (this.internatArt.get())) && ((maedchenMoeglich !== null && maedchenMoeglich !== 0) || (maedchenBelegt !== null && maedchenBelegt !== 0) || (neutralMoeglich !== null && neutralMoeglich !== 0) || (neutralBelegt !== null && neutralBelegt !== 0))) {
			this.addFehler(0, "Zusatzerhebung Internate: Bei der von Ihnen angegebenen Art des Internats handelt es sich um ein reines Jungeninternat. Daher sind Angaben zu Plätzen für Mädchen und geschlechtsneutralen Plätzen hier unzulässig.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAzi12SchuleZusatzerhebungenInternate';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.schule.ValidatorAzi12SchuleZusatzerhebungenInternate', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAzi12SchuleZusatzerhebungenInternate>('de.svws_nrw.asd.validate.schule.ValidatorAzi12SchuleZusatzerhebungenInternate');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAzi12SchuleZusatzerhebungenInternate(obj: unknown): ValidatorAzi12SchuleZusatzerhebungenInternate {
	return obj as ValidatorAzi12SchuleZusatzerhebungenInternate;
}
