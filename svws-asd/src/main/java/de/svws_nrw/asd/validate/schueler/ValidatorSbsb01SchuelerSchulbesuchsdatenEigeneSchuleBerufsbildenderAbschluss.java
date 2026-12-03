package de.svws_nrw.asd.validate.schueler;

import java.util.function.Supplier;

import de.svws_nrw.asd.types.schule.SchulabschlussBerufsbildend;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die Zulässigkeit des Schlüssels für den höchsten
 * berufsbildenden Abschluss der Schulbesuchsdaten eines Schülers an der eigenen Schule aus.
 */
public final class ValidatorSbsb01SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss extends Validator {

	/** Der Schlüssel des höchsten berufsbildenden Abschlusses an dieser Schule */
	private final @NotNull Supplier<@AllowNull String> _schluesselAbschlussartBerufsbildendDieseSchule;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param schluesselAbschlussartBerufsbildendDieseSchule   der Schlüssel des höchsten berufsbildenden Abschlusses an dieser Schule
	 * @param kontext                                          der Kontext des Validators
	 */
	public ValidatorSbsb01SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss(
			final @NotNull Supplier<@AllowNull String> schluesselAbschlussartBerufsbildendDieseSchule,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_schluesselAbschlussartBerufsbildendDieseSchule = schluesselAbschlussartBerufsbildendDieseSchule;
		_validatoren
				.add(new ValidatorSbsb02SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss(schluesselAbschlussartBerufsbildendDieseSchule, kontext));
	}

	@Override
	protected boolean pruefe() {
		final @AllowNull String schluessel = _schluesselAbschlussartBerufsbildendDieseSchule.get();
		if ((schluessel == null) || schluessel.isBlank()) {
			return true;
		}
		if (SchulabschlussBerufsbildend.data().getWertBySchluessel(schluessel) == null) {
			addFehler(0, "Höchster berufsbildender Abschluss des Schülers: Das Feld 'Höchster berufsbildender Abschluss' muss zulässig sein.");
			return false;
		}
		return true;
	}

}
