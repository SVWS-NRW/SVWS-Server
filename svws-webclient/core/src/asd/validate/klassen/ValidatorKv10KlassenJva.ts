import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorKv10KlassenJva extends Validator {

	/**
	 * das Feld istJva in KlassenDaten
	 */
	private readonly istJvaKlassenDaten: Supplier<boolean | null>;

	/**
	 * das Feld istJva in SchuleStammdaten
	 */
	private readonly istJvaSchuleStammdaten: Supplier<boolean | null>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param istJvaKlassenDaten        das Feld istJva in KlassenDaten
	 * @param istJvaSchuleStammdaten    das Feld istJva in SchuleStammdaten
	 * @param kontext                   der Kontext des Validators
	 */
	public constructor(istJvaKlassenDaten: Supplier<boolean | null>, istJvaSchuleStammdaten: Supplier<boolean | null>, kontext: ValidatorKontext) {
		super(kontext);
		this.istJvaKlassenDaten = istJvaKlassenDaten;
		this.istJvaSchuleStammdaten = istJvaSchuleStammdaten;
	}

	protected pruefe(): boolean {
		let istJvaKlassenDaten: boolean | null = this.istJvaKlassenDaten.get();
		let istJvaSchuleStammdaten: boolean | null = this.istJvaSchuleStammdaten.get();
		if (istJvaKlassenDaten !== null && istJvaSchuleStammdaten !== null) {
			if (istJvaKlassenDaten && !istJvaSchuleStammdaten) {
				this.addFehler(0, "JVA-Klasse: Sie haben angegeben, dass diese Klasse eine JVA-Klasse ist. Laut Schuldaten ist Ihre Schule jedoch keine JVA-Schule. Bitte prüfen Sie Ihre Angaben.");
				return false;
			}
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.klassen.ValidatorKv10KlassenJva';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.klassen.ValidatorKv10KlassenJva', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorKv10KlassenJva>('de.svws_nrw.asd.validate.klassen.ValidatorKv10KlassenJva');

}

export function cast_de_svws_nrw_asd_validate_klassen_ValidatorKv10KlassenJva(obj: unknown): ValidatorKv10KlassenJva {
	return obj as ValidatorKv10KlassenJva;
}
