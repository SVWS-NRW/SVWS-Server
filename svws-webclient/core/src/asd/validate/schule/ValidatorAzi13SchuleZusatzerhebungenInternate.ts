import { JavaObject } from '../../../java/lang/JavaObject';
import { InternatArt } from '../../../asd/types/schule/InternatArt';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAzi13SchuleZusatzerhebungenInternate extends Validator {

	private readonly internatArt: Supplier<InternatArt | null>;

	private readonly anzahlInternatplaetzeMaedchenMoeglich: Supplier<number | null>;

	private readonly anzahlInternatplaetzeMaedchenBelegt: Supplier<number | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param internatArt                              die InternatArt
	 * @param anzahlInternatplaetzeMaedchenMoeglich    die Anzahl der Internatplätze der Mädchen möglich
	 * @param anzahlInternatplaetzeMaedchenBelegt      die Anzahl der Internatplätze der Mädchen belegt
	 * @param kontext                                  der Kontext des Validators
	 */
	public constructor(internatArt: Supplier<InternatArt | null>, anzahlInternatplaetzeMaedchenMoeglich: Supplier<number | null>, anzahlInternatplaetzeMaedchenBelegt: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		this.internatArt = internatArt;
		this.anzahlInternatplaetzeMaedchenMoeglich = anzahlInternatplaetzeMaedchenMoeglich;
		this.anzahlInternatplaetzeMaedchenBelegt = anzahlInternatplaetzeMaedchenBelegt;
	}

	protected pruefe(): boolean {
		let maedchenMoeglich: number | null = this.anzahlInternatplaetzeMaedchenMoeglich.get();
		let maedchenBelegt: number | null = this.anzahlInternatplaetzeMaedchenBelegt.get();
		if (JavaObject.equalsTranspiler(InternatArt.INTERNAT_MAEDCHEN, (this.internatArt.get())) && maedchenMoeglich !== null && maedchenMoeglich < 1 && maedchenBelegt !== null && maedchenBelegt < 0) {
			this.addFehler(0, "Zusatzerhebung Internate: Bei dieser Art des Internats muss mindestens ein möglicher Platz für Mädchen eingetragen werden. Bitte korrigieren Sie Ihre Eingabe.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAzi13SchuleZusatzerhebungenInternate';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.schule.ValidatorAzi13SchuleZusatzerhebungenInternate', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAzi13SchuleZusatzerhebungenInternate>('de.svws_nrw.asd.validate.schule.ValidatorAzi13SchuleZusatzerhebungenInternate');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAzi13SchuleZusatzerhebungenInternate(obj: unknown): ValidatorAzi13SchuleZusatzerhebungenInternate {
	return obj as ValidatorAzi13SchuleZusatzerhebungenInternate;
}
