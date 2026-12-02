package de.svws_nrw.asd.validate.schule;

import java.util.function.Supplier;

import de.svws_nrw.asd.types.schule.FormOffenerGanztag;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die Stammdaten einer Schule aus.
 */
public final class ValidatorAso02SchuleStammdatenOffenerGanztag extends Validator {

	private final @NotNull Supplier<@NotNull Long> idFormOffenerGanztag;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idFormOffenerGanztag    die ID des Feldes 'Form des offenen Ganztags'
	 * @param kontext                 der Kontext des Validators
	 */
	public ValidatorAso02SchuleStammdatenOffenerGanztag(final @NotNull Supplier<@NotNull Long> idFormOffenerGanztag, final @NotNull ValidatorKontext kontext) {
		super(kontext);
		this.idFormOffenerGanztag = idFormOffenerGanztag;
	}

	@Override
	protected boolean pruefe() {

		if (!FormOffenerGanztag.data().isGueltig(this.idFormOffenerGanztag.get(), kontext().getSchuljahr())) {
			addFehler(0, "Offener Ganztag: Der eingetragene Wert für das Feld 'Form des offenen Ganztags' ist für das ausgewählte Schuljahr nicht gültig. Bitte prüfen.");
			return false;
		}

		return true;
	}

}
