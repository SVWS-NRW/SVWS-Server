import type { Supplier } from '../../../java/util/function/Supplier';
import { Class } from '../../../java/lang/Class';
import { ValidatorKontext } from '../../../asd/validate/ValidatorKontext';
import { ValidatorLppaa00LehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden } from '../../../asd/validate/lehrer/ValidatorLppaa00LehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden';
import { Validator } from '../../../asd/validate/Validator';

export class ValidatorLppaaLehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden extends Validator {


	/**
	 * Erstellt einen neuen Validator für die Anrechnungsstunden des Lehrers.
	 *
	 * @param anrechnungsstunden   die Anrechnungsstunden
	 * @param kontext              der Kontext des Validators
	 */
	public constructor(anrechnungsstunden: Supplier<number | null>, kontext: ValidatorKontext) {
		super(kontext);
		this._validatoren.add(new ValidatorLppaa00LehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden(anrechnungsstunden, kontext));
	}

	protected pruefe(): boolean {
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.validate.lehrer.ValidatorLppaaLehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.validate.BasicValidator', 'de.svws_nrw.asd.validate.lehrer.ValidatorLppaaLehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden', 'de.svws_nrw.asd.validate.Validator'].includes(name);
	}

	public static readonly class = new Class<ValidatorLppaaLehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden>('de.svws_nrw.asd.validate.lehrer.ValidatorLppaaLehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden');

}

export function cast_de_svws_nrw_asd_validate_lehrer_ValidatorLppaaLehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden(obj: unknown): ValidatorLppaaLehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden {
	return obj as ValidatorLppaaLehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden;
}
