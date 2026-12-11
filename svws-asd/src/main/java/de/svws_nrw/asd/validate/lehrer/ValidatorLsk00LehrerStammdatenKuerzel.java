package de.svws_nrw.asd.validate.lehrer;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator prüft, ob das Feld 'Kürzel Statistik' in den Stammdaten
 * eines Lehrers besetzt ist.
 */
public final class ValidatorLsk00LehrerStammdatenKuerzel extends Validator {

	/** Das Kürzel Statistik des Lehrers */
	private final @NotNull Supplier<@AllowNull String> _kuerzelStatistik;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param kuerzelStatistik   das Kürzel Statistik des Lehrers
	 * @param kontext            der Kontext des Validators
	 */
	public ValidatorLsk00LehrerStammdatenKuerzel(
			final @NotNull Supplier<@AllowNull String> kuerzelStatistik,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_kuerzelStatistik = kuerzelStatistik;
		_validatoren.add(new ValidatorLsk10LehrerStammdatenKuerzel(getNotNullSupplier(kuerzelStatistik), kontext));
	}

	@Override
	protected boolean pruefe() {
		final @AllowNull String kuerzelStatistik = _kuerzelStatistik.get();
		if ((kuerzelStatistik == null) || kuerzelStatistik.isBlank()) {
			addFehler(0, "Das Feld 'Kürzel Statistik' muss besetzt sein.");
			return false;
		}
		return true;
	}

}
