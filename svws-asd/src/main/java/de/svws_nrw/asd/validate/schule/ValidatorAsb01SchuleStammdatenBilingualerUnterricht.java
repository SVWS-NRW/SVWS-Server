package de.svws_nrw.asd.validate.schule;

import java.util.function.Supplier;

import de.svws_nrw.asd.types.schule.FormBilingualerUnterricht;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die Stammdaten einer Schule aus.
 */
public final class ValidatorAsb01SchuleStammdatenBilingualerUnterricht extends Validator {

	private final @NotNull Supplier<@NotNull Long> idBilingualerUnterricht;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idBilingualerUnterricht    die idBilingualerUnterricht
	 * @param kontext                    der Kontext des Validators
	 */
	public ValidatorAsb01SchuleStammdatenBilingualerUnterricht(final @NotNull Supplier<@NotNull Long> idBilingualerUnterricht, final @NotNull ValidatorKontext kontext) {
		super(kontext);
		this.idBilingualerUnterricht = idBilingualerUnterricht;
		_validatoren.add(new ValidatorAsb02SchuleStammdatenBilingualerUnterricht(idBilingualerUnterricht, kontext));
	}

	@Override
	protected boolean pruefe() {

		final FormBilingualerUnterricht bilingual = FormBilingualerUnterricht.data().getWertByIDOrNull(this.idBilingualerUnterricht.get());

		if (bilingual == null) {
			this.addFehler(0, "Bilingualer Unterricht: Das Feld 'Form bilingualer Unterricht' muss zulässig sein.");
			return false;
		}

		return true;
	}

}
