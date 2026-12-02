package de.svws_nrw.asd.validate.schule;

import java.util.function.Supplier;

import de.svws_nrw.asd.types.schule.Talentschule;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die Stammdaten einer Schule aus.
 */
public final class ValidatorAst02SchuleStammdatenTalentschule extends Validator {

	private final @NotNull Supplier<@NotNull Long> idTalentschule;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idTalentschule    die idTalentschule
	 * @param kontext           der Kontext des Validators
	 */
	public ValidatorAst02SchuleStammdatenTalentschule(final @NotNull Supplier<@NotNull Long> idTalentschule, final @NotNull ValidatorKontext kontext) {
		super(kontext);
		this.idTalentschule = idTalentschule;
	}

	@Override
	protected boolean pruefe() {

		if (!Talentschule.data().isGueltig(this.idTalentschule.get(), kontext().getSchuljahr())) {
			addFehler(0, "Talentschule: Der eingetragene Wert für das Feld 'Talentschule' ist für das ausgewählte Schuljahr nicht gültig. Bitte prüfen.");
			return false;
		}

		return true;
	}

}
