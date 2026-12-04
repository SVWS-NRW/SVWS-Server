package de.svws_nrw.asd.validate.schueler;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf das Vorhandensein des höchsten allgemeinen
 * Abschlusses der Schulbesuchsdaten eines Schülers an der eigenen Schule aus.
 */
public final class ValidatorSbsa00SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss extends Validator {

	/** Der Schlüssel des höchsten allgemeinen Abschlusses an dieser Schule */
	private final @NotNull Supplier<@AllowNull String> _schluesselAbschlussartAllgemeinbildendDieseSchule;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param schuljahr                                           Schuljahr
	 * @param schluesselAbschlussartAllgemeinbildendDieseSchule   der Schlüssel des höchsten allgemeinen Abschlusses an dieser Schule
	 * @param kontext                                             der Kontext des Validators
	 */
	public ValidatorSbsa00SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss(
			final @NotNull Supplier<@NotNull Integer> schuljahr,
			final @NotNull Supplier<@AllowNull String> schluesselAbschlussartAllgemeinbildendDieseSchule,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_schluesselAbschlussartAllgemeinbildendDieseSchule = schluesselAbschlussartAllgemeinbildendDieseSchule;
		_validatoren
				.add(new ValidatorSbsa01SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss(schuljahr, getNotNullSupplier(schluesselAbschlussartAllgemeinbildendDieseSchule), kontext));
	}

	@Override
	protected boolean pruefe() {
		final @AllowNull String schluessel = _schluesselAbschlussartAllgemeinbildendDieseSchule.get();
		if ((schluessel == null) || schluessel.isBlank()) {
			addFehler(0, "Höchster allgemeinbildender Abschluss des Schülers: Kein Wert vorhanden");
			return false;
		}
		return true;
	}

}
