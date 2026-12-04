package de.svws_nrw.asd.validate.schueler;

import java.util.function.Supplier;

import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die zeitliche Gültigkeit des Schlüssels für den
 * höchsten allgemeinbildenden Abschluss der Schulbesuchsdaten eines Schülers an der eigenen Schule aus.
 */
public final class ValidatorSbsa02SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss extends Validator {

	/** Das aktuelle Schuljahr */
	private final @NotNull Supplier<@NotNull Integer> _schuljahr;

	/** Der Schlüssel des höchsten allgemeinbildenden Abschlusses an dieser Schule */
	private final @NotNull Supplier<@NotNull String> _schluesselAbschlussartAllgemeinbildendDieseSchule;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param schuljahr                                           Schuljahr
	 * @param schluesselAbschlussartAllgemeinbildendDieseSchule   der Schlüssel des höchsten allgemeinbildenden Abschlusses an dieser Schule
	 * @param kontext                                             der Kontext des Validators
	 */
	public ValidatorSbsa02SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss(
			final @NotNull Supplier<@NotNull Integer> schuljahr,
			final @NotNull Supplier<@NotNull String> schluesselAbschlussartAllgemeinbildendDieseSchule,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_schluesselAbschlussartAllgemeinbildendDieseSchule = schluesselAbschlussartAllgemeinbildendDieseSchule;
		_schuljahr = schuljahr;
	}

	@Override
	protected boolean pruefe() {
		final @NotNull String schluessel = _schluesselAbschlussartAllgemeinbildendDieseSchule.get();
		if (SchulabschlussAllgemeinbildend.data().getEintragBySchuljahrUndSchluessel(_schuljahr.get(), schluessel) == null) {
			addFehler(0,
					"Höchster allgemeinbildender Abschluss des Schülers': Der eingetragene Wert für das Feld 'Höchster allgemeinbildender Abschluss des Schülers' ist für das ausgewählte Schuljahr nicht gültig. Bitte prüfen..");
			return false;
		}
		return true;
	}

}
