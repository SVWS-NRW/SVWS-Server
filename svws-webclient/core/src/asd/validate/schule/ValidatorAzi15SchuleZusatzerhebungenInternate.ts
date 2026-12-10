import { JavaObject } from '../../../java/lang/JavaObject';
import { InternatArt } from '../../../asd/types/schule/InternatArt';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAzi15SchuleZusatzerhebungenInternate extends Validator {

	private readonly internatArt: Supplier<InternatArt | null>;

	private readonly anzahlInternatplaetzeJungenMoeglich: Supplier<number | null>;

	private readonly anzahlInternatplaetzeJungenBelegt: Supplier<number | null>;

	private readonly anzahlInternatplaetzeNeutralMoeglich: Supplier<number | null>;

	private readonly anzahlInternatplaetzeNeutralBelegt: Supplier<number | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param internatArt                              die InternatArt
	 * @param anzahlInternatplaetzeJungenMoeglich      die Anzahl der Internatplätze der Jungen möglich
	 * @param anzahlInternatplaetzeJungenBelegt        die Anzahl der Internatplätze der Jungen belegt
	 * @param anzahlInternatplaetzeNeutralMoeglich     die Anzahl der Internatplätze Neutral möglich
	 * @param anzahlInternatplaetzeNeutralBelegt       die Anzahl der Internatplätze Neutral belegt
	 * @param kontext                                  der Kontext des Validators
	 */
	public constructor(internatArt: Supplier<InternatArt | null>, anzahlInternatplaetzeJungenMoeglich: Supplier<number | null>, anzahlInternatplaetzeJungenBelegt: Supplier<number | null>, anzahlInternatplaetzeNeutralMoeglich: Supplier<number | null>, anzahlInternatplaetzeNeutralBelegt: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		this.internatArt = internatArt;
		this.anzahlInternatplaetzeJungenMoeglich = anzahlInternatplaetzeJungenMoeglich;
		this.anzahlInternatplaetzeJungenBelegt = anzahlInternatplaetzeJungenBelegt;
		this.anzahlInternatplaetzeNeutralMoeglich = anzahlInternatplaetzeNeutralMoeglich;
		this.anzahlInternatplaetzeNeutralBelegt = anzahlInternatplaetzeNeutralBelegt;
	}

	protected pruefe(): boolean {
		let jungenMoeglich: number | null = this.anzahlInternatplaetzeJungenMoeglich.get();
		let jungenBelegt: number | null = this.anzahlInternatplaetzeJungenBelegt.get();
		let neutralMoeglich: number | null = this.anzahlInternatplaetzeNeutralMoeglich.get();
		let neutralBelegt: number | null = this.anzahlInternatplaetzeNeutralBelegt.get();
		if (JavaObject.equalsTranspiler(InternatArt.INTERNAT_MAEDCHEN, (this.internatArt.get())) && ((jungenMoeglich !== null && jungenMoeglich !== 0) || (jungenBelegt !== null && jungenBelegt !== 0) || (neutralMoeglich !== null && neutralMoeglich !== 0) || (neutralBelegt !== null && neutralBelegt !== 0))) {
			this.addFehler(0, "Zusatzerhebung Internate: Bei der von Ihnen angegebenen Art des Internats handelt es sich um ein reines Mädcheninternat. Daher sind Angaben zu Plätzen für Jungen und geschlechtsneutralen Plätzen hier unzulässig.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAzi15SchuleZusatzerhebungenInternate';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.schule.ValidatorAzi15SchuleZusatzerhebungenInternate', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAzi15SchuleZusatzerhebungenInternate>('de.svws_nrw.asd.validate.schule.ValidatorAzi15SchuleZusatzerhebungenInternate');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAzi15SchuleZusatzerhebungenInternate(obj: unknown): ValidatorAzi15SchuleZusatzerhebungenInternate {
	return obj as ValidatorAzi15SchuleZusatzerhebungenInternate;
}
