package de.svws_nrw.asd.validate.lehrer;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Prüft, ob die Anrechnungsstunden besetzt sind.
 */
public final class ValidatorLppaa00LehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden extends Validator {

	/** Die Liste der Anrechnungsstunden. */
	private final @NotNull Supplier<@AllowNull Double> _anrechnungsstunden;

	/**
	 * Erstellt einen neuen Validator für die Anrechnungsstunden des Lehrers.
	 *
	 * @param anrechnungsstunden   die Anrechnungsstunden
	 * @param kontext              der Kontext des Validators
	 */
	public ValidatorLppaa00LehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden(
			final @NotNull Supplier<@AllowNull Double> anrechnungsstunden,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_anrechnungsstunden = anrechnungsstunden;
	}

	@Override
	protected boolean pruefe() {
		final Double anrechnungsstunden = _anrechnungsstunden.get();

		if (anrechnungsstunden == null) {
			addFehler(0, "Das Feld 'Stunden' muss besetzt sein.");
			return false;
		}

		return true;
	}

}
