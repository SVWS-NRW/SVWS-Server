package de.svws_nrw.asd.validate.schule;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf das Vorhandensein der Reformpädagogik
 * in den Stammdaten einer Schule aus.
 */
public final class ValidatorAsr00SchuleStammdatenReformpaedagogik extends Validator {

	/** Die ID der Reformpädagogik der Schule */
	private final @NotNull Supplier<@AllowNull Long> _idReformpaedagogik;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param schuljahr            das zu prüfende Schuljahr
	 * @param idReformpaedagogik   die ID der Reformpädagogik der Schule
	 * @param kontext              der Kontext des Validators
	 */
	public ValidatorAsr00SchuleStammdatenReformpaedagogik(
			final @NotNull Supplier<@NotNull Integer> schuljahr,
			final @NotNull Supplier<@AllowNull Long> idReformpaedagogik,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_idReformpaedagogik = idReformpaedagogik;
		_validatoren.add(new ValidatorAsr01SchuleStammdatenReformpaedagogik(schuljahr, getNotNullSupplierLong(idReformpaedagogik), kontext));
	}

	@Override
	protected boolean pruefe() {
		final @AllowNull Long idReformpaedagogik = _idReformpaedagogik.get();
		if ((idReformpaedagogik == null) || (idReformpaedagogik < 0)) {
			addFehler(0, "Reformpädagogik der Schule: Kein Wert vorhanden.");
			return false;
		}
		return true;
	}

}
