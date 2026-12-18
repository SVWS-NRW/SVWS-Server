package de.svws_nrw.asd.validate.schule;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die Stammdaten einer Schule aus.
 */
public final class ValidatorAss00SchuleStammdatenSchulform extends Validator {

	private final @NotNull Supplier<@AllowNull String> _schulform;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param schulform  die Schulform
	 * @param kontext    der Kontext des Validators
	 */
	public ValidatorAss00SchuleStammdatenSchulform(final @NotNull Supplier<@AllowNull String> schulform, final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_schulform = schulform;
		_validatoren.add(new ValidatorAss01SchuleStammdatenSchulform(getNotNullSupplier(schulform), kontext));
	}

	@Override
	protected boolean pruefe() {
		// Prüfe, ob die Schulform überhaupt gesetzt ist oder nicht
		final String schulformKrz = _schulform.get();

		if ((schulformKrz == null)
				|| schulformKrz.isBlank()) {
			addFehler(0, "Die Schulform muss gesetzt sein.");
			return false;
		}

		return true;
	}

}
