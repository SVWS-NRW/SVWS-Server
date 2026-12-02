package de.svws_nrw.asd.validate.schueler;

import java.util.function.Supplier;

import de.svws_nrw.asd.data.CoreTypeData;
import de.svws_nrw.asd.types.jahrgang.Jahrgaenge;
import de.svws_nrw.asd.types.schule.Foerderschwerpunkt;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator prüft, ob in Jahrgängen der Hausfrüherziehung für Hör- bzw. Sehgeschädigte
 * als erster Förderschwerpunkt einer der Werte 'BL', 'GH', 'SG' oder 'SH' angegeben ist.
 */
public final class ValidatorSlfe12SchuelerLernabschnittsdatenFoerderschwerpunktEinsKombination extends Validator {

	private final @NotNull Supplier<@AllowNull Long> _idFoerderschwerpunkt1;
	private final @NotNull Supplier<@AllowNull Long> _idJahrgang;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param idFoerderschwerpunkt1   die Katalog-ID des ersten Förderschwerpunkts
	 * @param idJahrgang              die Katalog-ID des Jahrgangs
	 * @param kontext                 der Kontext des Validators
	 */
	public ValidatorSlfe12SchuelerLernabschnittsdatenFoerderschwerpunktEinsKombination(
			final @NotNull Supplier<@AllowNull Long> idFoerderschwerpunkt1,
			final @NotNull Supplier<@AllowNull Long> idJahrgang,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_idFoerderschwerpunkt1 = idFoerderschwerpunkt1;
		_idJahrgang = idJahrgang;
	}

	@Override
	protected boolean pruefe() {
		final @AllowNull Long idJahrgang = _idJahrgang.get();
		if (idJahrgang == null) {
			return true;
		}

		final @AllowNull Jahrgaenge jahrgang = Jahrgaenge.data().getWertByIDOrNull(idJahrgang);
		if (jahrgang != Jahrgaenge.HAUSFRUEHERZIEHUNG) {
			return true;
		}

		final @AllowNull Long idFoerderschwerpunkt1 = _idFoerderschwerpunkt1.get();
		final @AllowNull Foerderschwerpunkt fs1 =
				(idFoerderschwerpunkt1 == null) ? null : Foerderschwerpunkt.data().getWertByIDOrNull(idFoerderschwerpunkt1);

		if ((fs1 != Foerderschwerpunkt.BL) && (fs1 != Foerderschwerpunkt.GH)
				&& (fs1 != Foerderschwerpunkt.SG) && (fs1 != Foerderschwerpunkt.SH)) {
			final @AllowNull CoreTypeData jahrgangEintrag = Jahrgaenge.data().getEintragByID(idJahrgang);
			final @NotNull String jahrgangText =
					(jahrgangEintrag != null) ? jahrgangEintrag.text : "Hausfrüherziehung für Hör- bzw. Sehgeschädigte";
			addFehler(0, "Förderschwerpunkt des Schülers: In Jahrgängen der " + jahrgangText
					+ " muss der 1. Förderschwerpunkt 'BL', 'GH', 'SG' oder 'SH' lauten.");
			return false;
		}

		return true;
	}

}
