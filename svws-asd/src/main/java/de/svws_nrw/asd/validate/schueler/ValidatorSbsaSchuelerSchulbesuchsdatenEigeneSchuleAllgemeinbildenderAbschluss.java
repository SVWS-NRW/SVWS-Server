package de.svws_nrw.asd.validate.schueler;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf den allgemeinen Abschluss
 * eines Schülers einer Schule aus.
 */
public final class ValidatorSbsaSchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss extends Validator {

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param schuljahr                                           Schuljahr
	 * @param schluesselAbschlussartAllgemeinbildendDieseSchule   der Schlüssel des höchsten allgemeinen Abschlusses an dieser Schule
	 * @param kontext                                             der Kontext des Validators
	 */
	public ValidatorSbsaSchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss(
			final @NotNull Supplier<@NotNull Integer> schuljahr,
			final @NotNull Supplier<@AllowNull String> schluesselAbschlussartAllgemeinbildendDieseSchule,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_validatoren.add(new ValidatorSbsa00SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss(schuljahr, schluesselAbschlussartAllgemeinbildendDieseSchule, kontext));
	}

	@Override
	protected boolean pruefe() {
		return true;
	}

}
