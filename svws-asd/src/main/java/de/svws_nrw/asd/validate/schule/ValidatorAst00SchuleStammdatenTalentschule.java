package de.svws_nrw.asd.validate.schule;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die Stammdaten einer Schule aus.
 */
public final class ValidatorAst00SchuleStammdatenTalentschule extends Validator {

	private final @NotNull Supplier<@AllowNull Long> idTalentschule;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idTalentschule    die idTalentschule
	 * @param kontext           der Kontext des Validators
	 */
	public ValidatorAst00SchuleStammdatenTalentschule(final @NotNull Supplier<@AllowNull Long> idTalentschule, final @NotNull ValidatorKontext kontext) {
		super(kontext);
		this.idTalentschule = idTalentschule;
		_validatoren.add(new ValidatorAst01SchuleStammdatenTalentschule(getNotNullSupplierLong(idTalentschule), kontext));
	}

	@Override
	protected boolean pruefe() {

		final Long idTalentschuleLong = this.idTalentschule.get();

		if (idTalentschuleLong == null) {
			addFehler(0, "Talentschule: Kein Wert vorhanden.");
			return false;
		}

		return true;
	}

}
