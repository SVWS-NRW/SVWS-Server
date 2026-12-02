package de.svws_nrw.asd.validate.schule;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die Stammdaten einer Schule aus.
 */
public final class ValidatorAstSchuleStammdatenTalentschule extends Validator {

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idTalentschule    die idTalentschule
	 * @param kontext                    der Kontext des Validators
	 */
	public ValidatorAstSchuleStammdatenTalentschule(final @NotNull Supplier<@AllowNull Long> idTalentschule, final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_validatoren.add(new ValidatorAsb00SchuleStammdatenBilingualerUnterricht(idTalentschule, kontext));
	}

	@Override
	protected boolean pruefe() {

		return true;
	}

}
