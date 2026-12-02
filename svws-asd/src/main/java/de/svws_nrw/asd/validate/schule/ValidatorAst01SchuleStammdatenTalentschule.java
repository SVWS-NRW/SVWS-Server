package de.svws_nrw.asd.validate.schule;

import java.util.function.Supplier;

import de.svws_nrw.asd.types.schule.Talentschule;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die Stammdaten einer Schule aus.
 */
public final class ValidatorAst01SchuleStammdatenTalentschule extends Validator {

	private final @NotNull Supplier<@NotNull Long> idTalentschule;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idTalentschule    die idTalentschule
	 * @param kontext           der Kontext des Validators
	 */
	public ValidatorAst01SchuleStammdatenTalentschule(final @NotNull Supplier<@NotNull Long> idTalentschule, final @NotNull ValidatorKontext kontext) {
		super(kontext);
		this.idTalentschule = idTalentschule;
		_validatoren.add(new ValidatorAst02SchuleStammdatenTalentschule(idTalentschule, kontext));
	}

	@Override
	protected boolean pruefe() {

		final Talentschule talentschule = Talentschule.data().getWertByIDOrNull(this.idTalentschule.get());

		if (talentschule == null) {
			this.addFehler(0, "Talentschule: Das Feld 'Talentschule' muss zulässig sein.");
			return false;
		}

		return true;
	}

}
