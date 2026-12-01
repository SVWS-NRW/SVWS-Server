package de.svws_nrw.asd.validate.schule;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die Stammdaten einer Schule aus.
 */
public final class ValidatorAsb00SchuleStammdatenBilingualerUnterricht extends Validator {

	private final @NotNull Supplier<@AllowNull Long> idBilingualerUnterricht;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idBilingualerUnterricht    die idBilingualerUnterricht
	 * @param kontext                    der Kontext des Validators
	 */
	public ValidatorAsb00SchuleStammdatenBilingualerUnterricht(final @NotNull Supplier<@AllowNull Long> idBilingualerUnterricht, final @NotNull ValidatorKontext kontext) {
		super(kontext);
		this.idBilingualerUnterricht = idBilingualerUnterricht;
		_validatoren.add(new ValidatorAsb01SchuleStammdatenBilingualerUnterricht(getNotNullSupplierLong(idBilingualerUnterricht), kontext));
	}

	@Override
	protected boolean pruefe() {

		final Long idBilingualerUnterrichtLong = this.idBilingualerUnterricht.get();

		if (idBilingualerUnterrichtLong == null) {
			addFehler(0, "Bilingualer Unterricht: Kein Wert vorhanden.");
			return false;
		}

		return true;
	}

}
