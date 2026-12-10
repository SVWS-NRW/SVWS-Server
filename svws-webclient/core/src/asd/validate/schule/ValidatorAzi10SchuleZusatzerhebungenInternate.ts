import { JavaObject } from '../../../java/lang/JavaObject';
import { InternatArt } from '../../../asd/types/schule/InternatArt';
import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorAzi10SchuleZusatzerhebungenInternate extends Validator {

	private readonly internatArt: Supplier<InternatArt | null>;

	private readonly anzahlInternatplaetzeJungenMoeglich: Supplier<number | null>;

	private readonly anzahlInternatplaetzeJungenBelegt: Supplier<number | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param internatArt                            die InternatArt
	 * @param anzahlInternatplaetzeJungenMoeglich    die Anzahl der Internatplätze der Jungen möglich
	 * @param anzahlInternatplaetzeJungenBelegt      die Anzahl der Internatplätze der Jungen belegt
	 * @param kontext                                der Kontext des Validators
	 */
	public constructor(internatArt: Supplier<InternatArt | null>, anzahlInternatplaetzeJungenMoeglich: Supplier<number | null>, anzahlInternatplaetzeJungenBelegt: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		this.internatArt = internatArt;
		this.anzahlInternatplaetzeJungenMoeglich = anzahlInternatplaetzeJungenMoeglich;
		this.anzahlInternatplaetzeJungenBelegt = anzahlInternatplaetzeJungenBelegt;
	}

	protected pruefe(): boolean {
		let jungenMoeglich: number | null = this.anzahlInternatplaetzeJungenMoeglich.get();
		let jungenBelegt: number | null = this.anzahlInternatplaetzeJungenBelegt.get();
		if (JavaObject.equalsTranspiler(InternatArt.INTERNAT_JUNGEN, (this.internatArt.get())) && jungenMoeglich !== null && jungenMoeglich < 1 && jungenBelegt !== null && jungenBelegt < 0) {
			this.addFehler(0, "Zusatzerhebung Internate: Bei dieser Art des Internats muss mindestens ein möglicher Platz für Jungen eingetragen werden. Bitte korrigieren Sie Ihre Eingabe.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.schule.ValidatorAzi10SchuleZusatzerhebungenInternate';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.schule.ValidatorAzi10SchuleZusatzerhebungenInternate', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorAzi10SchuleZusatzerhebungenInternate>('de.svws_nrw.asd.validate.schule.ValidatorAzi10SchuleZusatzerhebungenInternate');

}

export function cast_de_svws_nrw_asd_validate_schule_ValidatorAzi10SchuleZusatzerhebungenInternate(obj: unknown): ValidatorAzi10SchuleZusatzerhebungenInternate {
	return obj as ValidatorAzi10SchuleZusatzerhebungenInternate;
}
