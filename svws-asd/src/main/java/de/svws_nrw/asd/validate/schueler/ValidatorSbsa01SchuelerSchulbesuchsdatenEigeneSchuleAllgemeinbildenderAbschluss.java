package de.svws_nrw.asd.validate.schueler;

import java.util.function.Supplier;

import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die Zulässigkeit des Schlüssels für den höchsten
 * allgemeinbildenden Abschluss der Schulbesuchsdaten eines Schülers an der eigenen Schule aus.
 */
public final class ValidatorSbsa01SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss extends Validator {

	/** Der Schlüssel des höchsten allgemeinbildenden Abschlusses an dieser Schule */
	private final @NotNull Supplier<@NotNull String> _schluesselAbschlussartAllgemeinbildendDieseSchule;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param schuljahr                                           Schuljahr
	 * @param schluesselAbschlussartAllgemeinbildendDieseSchule   der Schlüssel des höchsten allgemeinbildenden Abschlusses an dieser Schule
	 * @param kontext                                             der Kontext des Validators
	 */
	public ValidatorSbsa01SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss(
			final @NotNull Supplier<@NotNull Integer> schuljahr,
			final @NotNull Supplier<@NotNull String> schluesselAbschlussartAllgemeinbildendDieseSchule,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_schluesselAbschlussartAllgemeinbildendDieseSchule = schluesselAbschlussartAllgemeinbildendDieseSchule;
		_validatoren
				.add(new ValidatorSbsa02SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss(schuljahr, schluesselAbschlussartAllgemeinbildendDieseSchule, kontext));
	}

	@Override
	protected boolean pruefe() {
		final @NotNull String schluessel = _schluesselAbschlussartAllgemeinbildendDieseSchule.get();
		if (SchulabschlussAllgemeinbildend.data().getWertBySchluessel(schluessel) == null) {
			addFehler(0, "Höchster allgemeinbildender Abschluss des Schülers: Das Feld 'Höchster allgemeinbildender Abschluss' muss zulässig sein.");
			return false;
		}
		return true;
	}

}
