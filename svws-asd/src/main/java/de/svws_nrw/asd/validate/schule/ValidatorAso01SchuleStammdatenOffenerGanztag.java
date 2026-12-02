package de.svws_nrw.asd.validate.schule;

import java.util.function.Supplier;

import de.svws_nrw.asd.types.schule.FormOffenerGanztag;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die Stammdaten einer Schule aus.
 */
public final class ValidatorAso01SchuleStammdatenOffenerGanztag extends Validator {

	private final @NotNull Supplier<@NotNull Long> idFormOffenerGanztag;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idFormOffenerGanztag    die ID des Feldes 'Form des offenen Ganztags'
	 * @param kontext                 der Kontext des Validators
	 */
	public ValidatorAso01SchuleStammdatenOffenerGanztag(final @NotNull Supplier<@NotNull Long> idFormOffenerGanztag, final @NotNull ValidatorKontext kontext) {
		super(kontext);
		this.idFormOffenerGanztag = idFormOffenerGanztag;
		_validatoren.add(new ValidatorAso02SchuleStammdatenOffenerGanztag(idFormOffenerGanztag, kontext));
	}

	@Override
	protected boolean pruefe() {

		final FormOffenerGanztag formOffenerGanztag = FormOffenerGanztag.data().getWertByIDOrNull(this.idFormOffenerGanztag.get());

		if (formOffenerGanztag == null) {
			this.addFehler(0, "Offener Ganztag: Das Feld 'Form des offenen Ganztags' muss zulässig sein.");
			return false;
		}

		return true;
	}

}
