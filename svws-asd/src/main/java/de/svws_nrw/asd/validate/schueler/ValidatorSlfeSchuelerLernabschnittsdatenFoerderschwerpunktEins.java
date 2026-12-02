package de.svws_nrw.asd.validate.schueler;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf den ersten Förderschwerpunkt
 * der Lernabschnittsdaten eines Schülers aus.
 */
public final class ValidatorSlfeSchuelerLernabschnittsdatenFoerderschwerpunktEins extends Validator {

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idFoerderschwerpunkt1           die ID des ersten Förderschwerpunkts
	 * @param idFoerderschwerpunkt2           die ID des zweiten Förderschwerpunkts
	 * @param hatSchwerbehinderungsNachweis   Schwerbehinderungsnachweis vorhanden
	 * @param idJahrgang                      die Katalog-ID des Jahrgangs
	 * @param kontext                         der Kontext des Validators
	 */
	public ValidatorSlfeSchuelerLernabschnittsdatenFoerderschwerpunktEins(
			final @NotNull Supplier<@AllowNull Long> idFoerderschwerpunkt1,
			final @NotNull Supplier<@AllowNull Long> idFoerderschwerpunkt2,
			final @NotNull Supplier<@AllowNull Boolean> hatSchwerbehinderungsNachweis,
			final @NotNull Supplier<@AllowNull Long> idJahrgang,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_validatoren.add(new ValidatorSlfe01SchuelerLernabschnittsdatenFoerderschwerpunktEins(idFoerderschwerpunkt1, idFoerderschwerpunkt2, kontext));
		_validatoren.add(new ValidatorSlfe11SchuelerLernabschnittsdatenFoerderschwerpunktSchwerstbehinderung(idFoerderschwerpunkt1,
				hatSchwerbehinderungsNachweis, kontext));
		_validatoren.add(new ValidatorSlfe12SchuelerLernabschnittsdatenFoerderschwerpunktEinsKombination(idFoerderschwerpunkt1, idJahrgang, kontext));
		_validatoren.add(new ValidatorSlfe13SchuelerLernabschnittsdatenFoerderschwerpunktEins(idFoerderschwerpunkt1, idFoerderschwerpunkt2, kontext));
	}

	@Override
	protected boolean pruefe() {
		return true;
	}

}
