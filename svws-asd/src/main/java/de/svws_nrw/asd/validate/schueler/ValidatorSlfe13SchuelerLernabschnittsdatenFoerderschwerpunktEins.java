package de.svws_nrw.asd.validate.schueler;

import java.util.function.Supplier;

import de.svws_nrw.asd.types.schule.Foerderschwerpunkt;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator prüft, ob weder der erste noch der zweite Förderschwerpunkt
 * einen der unzulässigen Werte 'BL', 'EZ', 'GB', 'GH', 'KB' oder 'KR' enthält.
 */
public final class ValidatorSlfe13SchuelerLernabschnittsdatenFoerderschwerpunktEins extends Validator {

	private final @NotNull Supplier<@AllowNull Long> _idFoerderschwerpunkt1;
	private final @NotNull Supplier<@AllowNull Long> _idFoerderschwerpunkt2;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param idFoerderschwerpunkt1   die Katalog-ID des ersten Förderschwerpunkts
	 * @param idFoerderschwerpunkt2   die Katalog-ID des zweiten Förderschwerpunkts
	 * @param kontext                 der Kontext des Validators
	 */
	public ValidatorSlfe13SchuelerLernabschnittsdatenFoerderschwerpunktEins(
			final @NotNull Supplier<@AllowNull Long> idFoerderschwerpunkt1,
			final @NotNull Supplier<@AllowNull Long> idFoerderschwerpunkt2,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_idFoerderschwerpunkt1 = idFoerderschwerpunkt1;
		_idFoerderschwerpunkt2 = idFoerderschwerpunkt2;
	}

	@Override
	protected boolean pruefe() {
		final @AllowNull Long idFoerderschwerpunkt1 = _idFoerderschwerpunkt1.get();
		final @AllowNull Long idFoerderschwerpunkt2 = _idFoerderschwerpunkt2.get();

		if ((idFoerderschwerpunkt1 == null) && (idFoerderschwerpunkt2 == null)) {
			return true;
		}

		final @AllowNull Foerderschwerpunkt fs1 =
				(idFoerderschwerpunkt1 == null) ? null : Foerderschwerpunkt.data().getWertByIDOrNull(idFoerderschwerpunkt1);
		final @AllowNull Foerderschwerpunkt fs2 =
				(idFoerderschwerpunkt2 == null) ? null : Foerderschwerpunkt.data().getWertByIDOrNull(idFoerderschwerpunkt2);

		if (istUnzulaessigerFoerderschwerpunkt(fs1) || istUnzulaessigerFoerderschwerpunkt(fs2)) {
			addFehler(0, "Förderschwerpunkt des Schülers: Die Förderschwerpunkte 'BL', 'EZ', 'GB', 'GH', 'KB' und 'KR' sind hier nicht zulässig.");
			return false;
		}

		return true;
	}

	/**
	 * Prüft, ob der übergebene Förderschwerpunkt zu den unzulässigen Werten gehört.
	 *
	 * @param fs   der zu prüfende Förderschwerpunkt
	 *
	 * @return true, wenn der Förderschwerpunkt unzulässig ist, ansonsten false
	 */
	private static boolean istUnzulaessigerFoerderschwerpunkt(final @AllowNull Foerderschwerpunkt fs) {
		return (fs == Foerderschwerpunkt.BL)
				|| (fs == Foerderschwerpunkt.EZ)
				|| (fs == Foerderschwerpunkt.GB)
				|| (fs == Foerderschwerpunkt.GH)
				|| (fs == Foerderschwerpunkt.KB)
				|| (fs == Foerderschwerpunkt.KR);
	}

}
