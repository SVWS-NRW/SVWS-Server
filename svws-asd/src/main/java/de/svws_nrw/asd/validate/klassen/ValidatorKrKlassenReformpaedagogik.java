package de.svws_nrw.asd.validate.klassen;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf das Feld Reformpädagogik
 */
public final class ValidatorKrKlassenReformpaedagogik extends Validator {


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idReformpaedagogik       das Feld Reformpädagogik
	 * @param istReformpaedagogik      istReformpädagogik
	 * @param idSchuljahresabschnitt   das Schuljahr
	 * @param kontext                  der Kontext des Validators
	 */
	public ValidatorKrKlassenReformpaedagogik(
			final @NotNull Supplier<@AllowNull Long> idReformpaedagogik,
			final @NotNull Supplier<@NotNull Boolean> istReformpaedagogik,
			final @NotNull Supplier<@NotNull Long> idSchuljahresabschnitt,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);

		final @NotNull Supplier<@NotNull Integer> schuljahr = () -> kontext.getSchuljahrBySchuljahresabschnitt(getNotNullSupplierLong(idSchuljahresabschnitt));

		_validatoren.add(new ValidatorKr10KlassenReformpaedagogik(idReformpaedagogik, istReformpaedagogik, schuljahr, kontext));
	}

	@Override
	protected boolean pruefe() {


		return true;

	}
}
