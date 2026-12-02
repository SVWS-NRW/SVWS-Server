package de.svws_nrw.asd.validate.schule;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die Stammdaten einer Schule aus.
 */
public final class ValidatorAsoSchuleStammdatenOffenerGanztag extends Validator {

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idFormOffenerGanztag    die ID des Feldes 'Form des offenen Ganztags'
	 * @param kontext                 der Kontext des Validators
	 */
	public ValidatorAsoSchuleStammdatenOffenerGanztag(final @NotNull Supplier<@AllowNull Long> idFormOffenerGanztag, final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_validatoren.add(new ValidatorAso00SchuleStammdatenOffenerGanztag(idFormOffenerGanztag, kontext));
	}

	@Override
	protected boolean pruefe() {

		return true;
	}

}
