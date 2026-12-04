package de.svws_nrw.asd.validate.schule;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die Stammdaten einer Schule aus.
 */
public final class ValidatorAsg00SchuleStammdatenGebundenerGanztag extends Validator {

	private final @NotNull Supplier<@AllowNull Long> idGebundenerGanztag;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idGebundenerGanztag    die idGebundenerGanztag
	 * @param kontext                der Kontext des Validators
	 */
	public ValidatorAsg00SchuleStammdatenGebundenerGanztag(final @NotNull Supplier<@AllowNull Long> idGebundenerGanztag, final @NotNull ValidatorKontext kontext) {
		super(kontext);
		this.idGebundenerGanztag = idGebundenerGanztag;
		_validatoren.add(new ValidatorAsg01SchuleStammdatenGebundenerGanztag(getNotNullSupplierLong(idGebundenerGanztag), kontext));
	}

	@Override
	protected boolean pruefe() {

		final Long idGebundenerGanztagLong = this.idGebundenerGanztag.get();

		if (idGebundenerGanztagLong == null) {
			addFehler(0, "Gebundener Ganztag: Kein Wert vorhanden.");
			return false;
		}

		return true;
	}

}
