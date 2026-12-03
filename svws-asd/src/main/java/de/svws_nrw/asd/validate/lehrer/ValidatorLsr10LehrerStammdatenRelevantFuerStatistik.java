package de.svws_nrw.asd.validate.lehrer;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.DateManager;
import de.svws_nrw.asd.validate.InvalidDateException;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die Statistikrelevanz bei den Stammdaten
 * eines Lehrers einer Schule in Abhängigkeit vom Abgangsdatum aus.
 */
public final class ValidatorLsr10LehrerStammdatenRelevantFuerStatistik extends Validator {

	/** Das Abgangsdatum */
	private final @NotNull Supplier<@AllowNull String> _abgangsdatum;

	/** Relevant für Statistik */
	private final @NotNull Supplier<@AllowNull Boolean> _istRelevantFuerStatistik;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param istRelevantFuerStatistik   ist relevant für Statistik
	 * @param abgangsdatum               das Abgangsdatum des Lehrers
	 * @param kontext                    der Kontext des Validators
	 */
	public ValidatorLsr10LehrerStammdatenRelevantFuerStatistik(
			final @NotNull Supplier<@AllowNull Boolean> istRelevantFuerStatistik,
			final @NotNull Supplier<@AllowNull String> abgangsdatum,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_istRelevantFuerStatistik = istRelevantFuerStatistik;
		_abgangsdatum = abgangsdatum;
	}

	@Override
	protected boolean pruefe() {
		final @AllowNull Boolean istRelevantFuerStatistik = _istRelevantFuerStatistik.get();
		if ((istRelevantFuerStatistik == null) || !istRelevantFuerStatistik) {
			return true;
		}

		try {
			final @NotNull DateManager abgangsdatum = DateManager.from(_abgangsdatum.get());
			if ((abgangsdatum.getJahr() < kontext().getSchuljahr())
					|| ((abgangsdatum.getJahr() == kontext().getSchuljahr()) && (abgangsdatum.getMonat() < 8))) {
				addFehler(1,
						"Statistikrelevanz des Lehrers: Das Feld 'Ist relevant für Statistik' darf nicht ausgewählt sein, wenn die Lehrkraft im vorherigen Schuljahr abgegangen ist.");
				return false;
			}
		} catch (@SuppressWarnings("unused") final InvalidDateException e) {
			return true;
		}

		return true;
	}

}
