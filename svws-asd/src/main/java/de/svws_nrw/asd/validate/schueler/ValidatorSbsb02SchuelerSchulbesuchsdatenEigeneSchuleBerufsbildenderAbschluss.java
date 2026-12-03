package de.svws_nrw.asd.validate.schueler;

import java.util.function.Supplier;

import de.svws_nrw.asd.types.schule.SchulabschlussBerufsbildend;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die zeitliche Gültigkeit des Schlüssels für den
 * höchsten berufsbildenden Abschluss der Schulbesuchsdaten eines Schülers an der eigenen Schule aus.
 */
public final class ValidatorSbsb02SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss extends Validator {

	/** Das Schuljahr */
	private final @NotNull Supplier<@NotNull Integer> _schuljahr;

	/** Der Schlüssel des höchsten berufsbildenden Abschlusses an dieser Schule */
	private final @NotNull Supplier<@NotNull String> _schluesselAbschlussartBerufsbildendDieseSchule;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param schuljahr                                        das Schuljahr
	 * @param schluesselAbschlussartBerufsbildendDieseSchule   der Schlüssel des höchsten berufsbildenden Abschlusses an dieser Schule
	 * @param kontext                                          der Kontext des Validators
	 */
	public ValidatorSbsb02SchuelerSchulbesuchsdatenEigeneSchuleBerufsbildenderAbschluss(
			final @NotNull Supplier<@NotNull Integer> schuljahr,
			final @NotNull Supplier<@NotNull String> schluesselAbschlussartBerufsbildendDieseSchule,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_schuljahr = schuljahr;
		_schluesselAbschlussartBerufsbildendDieseSchule = schluesselAbschlussartBerufsbildendDieseSchule;
	}

	@Override
	protected boolean pruefe() {
		if (SchulabschlussBerufsbildend.data().getEintragBySchuljahrUndSchluessel(
				_schuljahr.get(), _schluesselAbschlussartBerufsbildendDieseSchule.get()) == null) {
			addFehler(0,
					"Höchster berufsbildender Abschluss des Schülers: Der eingetragene Wert für das Feld 'Höchster berufsbildender Abschluss des Schülers' ist für das ausgewählte Schuljahr nicht gültig. Bitte prüfen.");
			return false;
		}
		return true;
	}

}
