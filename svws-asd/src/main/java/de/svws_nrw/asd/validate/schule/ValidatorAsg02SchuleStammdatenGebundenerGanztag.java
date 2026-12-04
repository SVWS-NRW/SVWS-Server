package de.svws_nrw.asd.validate.schule;

import java.util.function.Supplier;

import de.svws_nrw.asd.types.schule.FormGebundenerGanztag;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die Stammdaten einer Schule aus.
 */
public final class ValidatorAsg02SchuleStammdatenGebundenerGanztag extends Validator {

	private final @NotNull Supplier<@NotNull Long> idGebundenerGanztag;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idGebundenerGanztag    die idGebundenerGanztag
	 * @param kontext                der Kontext des Validators
	 */
	public ValidatorAsg02SchuleStammdatenGebundenerGanztag(final @NotNull Supplier<@NotNull Long> idGebundenerGanztag, final @NotNull ValidatorKontext kontext) {
		super(kontext);
		this.idGebundenerGanztag = idGebundenerGanztag;
	}

	@Override
	protected boolean pruefe() {

		if (!FormGebundenerGanztag.data().isGueltig(this.idGebundenerGanztag.get(), kontext().getSchuljahr())) {
			addFehler(0, "Gebundener Ganztag: Der eingetragene Wert für das Feld 'Form des gebundenen Ganztags' ist für das ausgewählte Schuljahr nicht gültig. Bitte prüfen.");
			return false;
		}

		return true;
	}

}
