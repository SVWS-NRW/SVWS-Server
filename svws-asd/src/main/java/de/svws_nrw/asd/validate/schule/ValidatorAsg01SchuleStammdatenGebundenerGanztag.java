package de.svws_nrw.asd.validate.schule;

import java.util.function.Supplier;

import de.svws_nrw.asd.types.schule.FormGebundenerGanztag;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die Stammdaten einer Schule aus.
 */
public final class ValidatorAsg01SchuleStammdatenGebundenerGanztag extends Validator {

	private final @NotNull Supplier<@NotNull Long> idGebundenerGanztag;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idGebundenerGanztag    die idGebundenerGanztag
	 * @param kontext                der Kontext des Validators
	 */
	public ValidatorAsg01SchuleStammdatenGebundenerGanztag(final @NotNull Supplier<@NotNull Long> idGebundenerGanztag, final @NotNull ValidatorKontext kontext) {
		super(kontext);
		this.idGebundenerGanztag = idGebundenerGanztag;
		_validatoren.add(new ValidatorAsg02SchuleStammdatenGebundenerGanztag(idGebundenerGanztag, kontext));
	}

	@Override
	protected boolean pruefe() {

		final FormGebundenerGanztag formGebundenerGanztag = FormGebundenerGanztag.data().getWertByIDOrNull(this.idGebundenerGanztag.get());

		if (formGebundenerGanztag == null) {
			this.addFehler(0, "Gebundener Ganztag: Das Feld 'Form des gebundenen Ganztags' muss zulässig sein.");
			return false;
		}

		return true;
	}

}
