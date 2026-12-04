package de.svws_nrw.asd.validate.schule;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Obervalidator führt eine Statistikprüfung auf die Reformpädagogik
 * der Stammdaten einer Schule aus.
 */
public final class ValidatorAsrSchuleStammdatenReformpaedagogik extends Validator {

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param idReformpaedagogik   die ID der Reformpädagogik der Schule
	 * @param kontext              der Kontext des Validators
	 */
	public ValidatorAsrSchuleStammdatenReformpaedagogik(
			final @NotNull Supplier<@AllowNull Long> idReformpaedagogik,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		final @NotNull Supplier<@NotNull Integer> schuljahr = () -> kontext.getSchuljahr();
		_validatoren.add(new ValidatorAsr00SchuleStammdatenReformpaedagogik(schuljahr, idReformpaedagogik, kontext));
	}

	@Override
	protected boolean pruefe() {
		return true;
	}

}
