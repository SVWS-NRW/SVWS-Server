import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorLppaa00LehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden extends Validator {

	/**
	 * Die Liste der Anrechnungsstunden.
	 */
	private readonly _anrechnungsstunden: Supplier<number | null>;


	/**
	 * Erstellt einen neuen Validator für die Anrechnungsstunden des Lehrers.
	 *
	 * @param anrechnungsstunden   die Anrechnungsstunden
	 * @param kontext              der Kontext des Validators
	 */
	public constructor(anrechnungsstunden: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._anrechnungsstunden = anrechnungsstunden;
	}

	protected pruefe(): boolean {
		const anrechnungsstunden: number | null = this._anrechnungsstunden.get();
		if (anrechnungsstunden === null) {
			this.addFehler(0, "Das Feld 'Stunden' muss besetzt sein.");
			return false;
		}
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.lehrer.ValidatorLppaa00LehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.lehrer.ValidatorLppaa00LehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorLppaa00LehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden>('de.svws_nrw.asd.validate.lehrer.ValidatorLppaa00LehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden');

}

export function cast_de_svws_nrw_asd_validate_lehrer_ValidatorLppaa00LehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden(obj: unknown): ValidatorLppaa00LehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden {
	return obj as ValidatorLppaa00LehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden;
}
