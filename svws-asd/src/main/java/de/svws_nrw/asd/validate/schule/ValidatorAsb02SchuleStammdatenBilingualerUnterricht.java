package de.svws_nrw.asd.validate.schule;

import java.util.function.Supplier;

import de.svws_nrw.asd.types.schule.FormBilingualerUnterricht;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die Stammdaten einer Schule aus.
 */
public final class ValidatorAsb02SchuleStammdatenBilingualerUnterricht extends Validator {

	private final @NotNull Supplier<@NotNull Long> idBilingualerUnterricht;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idBilingualerUnterricht    die idBilingualerUnterricht
	 * @param kontext                    der Kontext des Validators
	 */
	public ValidatorAsb02SchuleStammdatenBilingualerUnterricht(final @NotNull Supplier<@NotNull Long> idBilingualerUnterricht, final @NotNull ValidatorKontext kontext) {
		super(kontext);
		this.idBilingualerUnterricht = idBilingualerUnterricht;
	}

	@Override
	protected boolean pruefe() {

		if (!FormBilingualerUnterricht.data().isGueltig(this.idBilingualerUnterricht.get(), kontext().getSchuljahr())) {
			addFehler(0, "Bilingualer Unterricht: Der eingetragene Wert für das Feld 'Form bilingualer Unterricht' ist für das ausgewählte Schuljahr nicht gültig. Bitte prüfen.");
			return false;
		}

		return true;
	}

}
