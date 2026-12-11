package de.svws_nrw.asd.validate.lehrer;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator prüft, ob das Feld 'Kürzel Statistik' in den Stammdaten
 * eines Lehrers den zulässigen Zeichen- und Längenregeln entspricht.
 */
public final class ValidatorLsk10LehrerStammdatenKuerzel extends Validator {

	/** Das Kürzel Statistik des Lehrers */
	private final @NotNull Supplier<@NotNull String> _kuerzelStatistik;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param kuerzelStatistik   das Kürzel Statistik des Lehrers
	 * @param kontext            der Kontext des Validators
	 */
	public ValidatorLsk10LehrerStammdatenKuerzel(
			final @NotNull Supplier<@NotNull String> kuerzelStatistik,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_kuerzelStatistik = kuerzelStatistik;
	}

	@Override
	protected boolean pruefe() {
		final @NotNull String kuerzelStatistik = _kuerzelStatistik.get();
		if (!kuerzelStatistik.matches("^[A-ZÄÖÜ][A-ZÄÖÜ0-9 -]{0,3}$")) {
			addFehler(0, "Der Eintrag '" + kuerzelStatistik
					+ "' ist als Lehrerkürzel unzulässig. Zulässig sind: 1. Stelle: A-Z, Ä, Ö, Ü; 2.-4. Stelle: A-Z, Ä, Ö, Ü, -, 'kein Eintrag'. Buchstaben müssen großgeschrieben werden.");
			return false;
		}
		return true;
	}

}
