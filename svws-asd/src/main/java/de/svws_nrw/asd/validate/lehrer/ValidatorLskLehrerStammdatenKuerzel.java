package de.svws_nrw.asd.validate.lehrer;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Obervalidator führt eine Statistikprüfung auf das Feld 'Kürzel Statistik'
 * der Stammdaten eines Lehrers einer Schule aus.
 */
public final class ValidatorLskLehrerStammdatenKuerzel extends Validator {

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param kuerzelStatistik   das Kürzel Statistik des Lehrers
	 * @param kontext            der Kontext des Validators
	 */
	public ValidatorLskLehrerStammdatenKuerzel(
			final @NotNull Supplier<@AllowNull String> kuerzelStatistik,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_validatoren.add(new ValidatorLsk00LehrerStammdatenKuerzel(kuerzelStatistik, kontext));
	}

	@Override
	protected boolean pruefe() {
		return true;
	}

}
