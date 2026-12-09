package de.svws_nrw.asd.validate.lehrer;

import java.util.List;
import java.util.function.Supplier;

import de.svws_nrw.asd.data.lehrer.LehrerFachrichtungEintrag;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung für die Fachrichtung eines Lehrers aus.
 * Es wird überprüft, ob ein Wert eingetragen ist.
 */
public final class ValidatorLplf12LehrerPersonaldatenLehramtFachrichtung extends Validator {

	/** Das aktuelle Schuljahr des Lehrers */
	private final @NotNull Supplier<@NotNull Integer> _schuljahr;

	/** Die Katalog-ID der Fachrichtung. */
	private final @NotNull Supplier<@NotNull List<LehrerFachrichtungEintrag>> _idFachrichtungen;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param schuljahr          Schuljahr
	 * @param idFachrichtungen   die Liste der Katalog-IDs der Fachrichtungen
	 * @param kontext            der Kontext des Validators
	 */
	public ValidatorLplf12LehrerPersonaldatenLehramtFachrichtung(
			final @NotNull Supplier<@NotNull Integer> schuljahr,
			final @NotNull Supplier<@NotNull List<LehrerFachrichtungEintrag>> idFachrichtungen,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_schuljahr = schuljahr;
		_idFachrichtungen = idFachrichtungen;
	}

	@Override
	protected boolean pruefe() {

		final @NotNull List<LehrerFachrichtungEintrag> fachrichtungen = _idFachrichtungen.get();

		if (fachrichtungen.isEmpty()) {
			addFehler(0,
					"Fachrichtung des Lehrers: Bei allen Lehrkräften muss das Feld 'Fachrichtung' besetzt sein.");
			return false;
		}

		return true;
	}

}
