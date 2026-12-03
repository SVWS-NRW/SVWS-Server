package de.svws_nrw.asd.validate.schueler;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf das Vorhandensein des höchsten berufsbildenden
 * Abschlusses der Schulbesuchsdaten eines Schülers an der eigenen Schule aus.
 */
public final class ValidatorSbsb00SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss extends Validator {

	/** Der Schlüssel des höchsten berufsbildenden Abschlusses an dieser Schule */
	private final @NotNull Supplier<@AllowNull String> _schluesselAbschlussartBerufsbildendDieseSchule;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param schuljahr                                        das Schuljahr
	 * @param schluesselAbschlussartBerufsbildendDieseSchule   der Schlüssel des höchsten berufsbildenden Abschlusses an dieser Schule
	 * @param kontext                                          der Kontext des Validators
	 */
	public ValidatorSbsb00SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss(
			final @NotNull Supplier<@NotNull Integer> schuljahr,
			final @NotNull Supplier<@AllowNull String> schluesselAbschlussartBerufsbildendDieseSchule,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_schluesselAbschlussartBerufsbildendDieseSchule = schluesselAbschlussartBerufsbildendDieseSchule;
		_validatoren.add(new ValidatorSbsb01SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss(
				schuljahr, getNotNullSupplier(schluesselAbschlussartBerufsbildendDieseSchule), kontext));
	}

	@Override
	protected boolean pruefe() {
		final @AllowNull String schluessel = _schluesselAbschlussartBerufsbildendDieseSchule.get();
		if ((schluessel == null) || schluessel.isBlank()) {
			addFehler(0, "Höchster berufsbildender Abschluss des Schülers: Kein Wert vorhanden");
			return false;
		}
		return true;
	}

}
