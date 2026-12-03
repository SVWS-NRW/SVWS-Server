package de.svws_nrw.asd.validate.schueler;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Obervalidator führt eine Statistikprüfung auf den höchsten berufsbildenden Abschluss
 * der Schulbesuchsdaten eines Schülers an der eigenen Schule aus.
 */
public final class ValidatorSbsbSchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss extends Validator {

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param schluesselAbschlussartBerufsbildendDieseSchule   der Schlüssel des höchsten berufsbildenden Abschlusses an dieser Schule
	 * @param kontext                                          der Kontext des Validators
	 */
	public ValidatorSbsbSchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss(
			final @NotNull Supplier<@AllowNull String> schluesselAbschlussartBerufsbildendDieseSchule,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_validatoren
				.add(new ValidatorSbsb00SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss(schluesselAbschlussartBerufsbildendDieseSchule, kontext));
	}

	@Override
	protected boolean pruefe() {
		return true;
	}

}
