package de.svws_nrw.asd.validate.lehrer;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Prüft die Anrechnungsstunden des Lehrers.
 */
public final class ValidatorLppaaLehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden extends Validator {

	/**
	 * Erstellt einen neuen Validator für die Anrechnungsstunden des Lehrers.
	 *
	 * @param anrechnungsstunden   die Anrechnungsstunden
	 * @param kontext              der Kontext des Validators
	 */
	public ValidatorLppaaLehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden(
			final @NotNull Supplier<@AllowNull Double> anrechnungsstunden,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);

		_validatoren.add(new ValidatorLppaa00LehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden(
				anrechnungsstunden, kontext));

	}

	@Override
	protected boolean pruefe() {

		return true;
	}

}
