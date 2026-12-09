import type { Supplier } from '../../../java/util/function/Supplier';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';
import { LehrerFachrichtungEintrag } from '../../../asd/data/lehrer/LehrerFachrichtungEintrag';

export class ValidatorLplf12LehrerPersonaldatenLehramtFachrichtung extends Validator {

	/**
	 * Das aktuelle Schuljahr des Lehrers
	 */
	private readonly _schuljahr: Supplier<number>;

	/**
	 * Die Katalog-ID der Fachrichtung.
	 */
	private readonly _idFachrichtungen: Supplier<List<LehrerFachrichtungEintrag>>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param schuljahr          Schuljahr
	 * @param idFachrichtungen   die Liste der Katalog-IDs der Fachrichtungen
	 * @param kontext            der Kontext des Validators
	 */
	public constructor(schuljahr: Supplier<number>, idFachrichtungen: Supplier<List<LehrerFachrichtungEintrag>>, kontext: ValidatorKontext) {
		super(kontext);
		this._schuljahr = schuljahr;
		this._idFachrichtungen = idFachrichtungen;
	}

	protected pruefe(): boolean {
		const fachrichtungen: List<LehrerFachrichtungEintrag> = this._idFachrichtungen.get();
		if (fachrichtungen.isEmpty()) {
			this.addFehler(0, "Fachrichtung des Lehrers: Bei allen Lehrkräften muss das Feld 'Fachrichtung' besetzt sein.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.lehrer.ValidatorLplf12LehrerPersonaldatenLehramtFachrichtung';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.lehrer.ValidatorLplf12LehrerPersonaldatenLehramtFachrichtung', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorLplf12LehrerPersonaldatenLehramtFachrichtung>('de.svws_nrw.asd.validate.lehrer.ValidatorLplf12LehrerPersonaldatenLehramtFachrichtung');

}

export function cast_de_svws_nrw_asd_validate_lehrer_ValidatorLplf12LehrerPersonaldatenLehramtFachrichtung(obj: unknown): ValidatorLplf12LehrerPersonaldatenLehramtFachrichtung {
	return obj as ValidatorLplf12LehrerPersonaldatenLehramtFachrichtung;
}
