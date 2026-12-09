import { ValidatorLplf02LehrerPersonaldatenLehramtFachrichtung } from '../../../asd/validate/lehrer/ValidatorLplf02LehrerPersonaldatenLehramtFachrichtung';
import { LehrerFachrichtung } from '../../../asd/types/lehrer/LehrerFachrichtung';
import type { Supplier } from '../../../java/util/function/Supplier';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';
import { LehrerFachrichtungEintrag } from '../../../asd/data/lehrer/LehrerFachrichtungEintrag';

export class ValidatorLplf01LehrerPersonaldatenLehramtFachrichtung extends Validator {

	/**
	 * Die Katalog-ID der Fachrichtung.
	 */
	private readonly _idFachrichtungen: Supplier<List<LehrerFachrichtungEintrag>>;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param schuljahr          Schuljahr
	 * @param idLehramt          die Katalog-ID des Lehramtes
	 * @param idFachrichtungen   die Liste der Katalog-IDs der Fachrichtungen
	 * @param kontext            der Kontext des Validators
	 */
	public constructor(schuljahr: Supplier<number>, idLehramt: Supplier<number | null>, idFachrichtungen: Supplier<List<LehrerFachrichtungEintrag>>, kontext: ValidatorKontext) {
		super(kontext);
		this._idFachrichtungen = idFachrichtungen;
		this._validatoren.add(new ValidatorLplf02LehrerPersonaldatenLehramtFachrichtung(schuljahr, idLehramt, idFachrichtungen, kontext));
	}

	protected pruefe(): boolean {
		const fachrichtungen: List<LehrerFachrichtungEintrag> = this._idFachrichtungen.get();
		for (let fachrichtung of fachrichtungen) {
			if (LehrerFachrichtung.data().getSchluesselByIDOrNull(fachrichtung.idFachrichtung) === null) {
				this.addFehler(0, "Lehrer Fachrichtung: Das Feld 'Fachrichtung' muss zulässig sein.");
				return false;
			}
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.lehrer.ValidatorLplf01LehrerPersonaldatenLehramtFachrichtung';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.lehrer.ValidatorLplf01LehrerPersonaldatenLehramtFachrichtung', 'de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorLplf01LehrerPersonaldatenLehramtFachrichtung>('de.svws_nrw.asd.validate.lehrer.ValidatorLplf01LehrerPersonaldatenLehramtFachrichtung');

}

export function cast_de_svws_nrw_asd_validate_lehrer_ValidatorLplf01LehrerPersonaldatenLehramtFachrichtung(obj: unknown): ValidatorLplf01LehrerPersonaldatenLehramtFachrichtung {
	return obj as ValidatorLplf01LehrerPersonaldatenLehramtFachrichtung;
}
