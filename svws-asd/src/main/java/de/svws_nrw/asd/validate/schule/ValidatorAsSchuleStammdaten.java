package de.svws_nrw.asd.validate.schule;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die Stammdaten einer Schule aus.
 */
public final class ValidatorAsSchuleStammdaten extends Validator {

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param schulform                 die Schulform
	 * @param idFormOffenerGanztag      die Form des offenen Ganztags
	 * @param idBilingualerUnterricht   die Form des bilingualen Unterrichts
	 * @param idTalentschule            Talentschule
	 * @param idGebundenerGanztag       gebundener Ganztag
	 * @param idReformpaedagogik        Reformpädagogik
	 * @param kontext                   der Kontext des Validators
	 */
	public ValidatorAsSchuleStammdaten(
			final @NotNull Supplier<@AllowNull String> schulform,
			final @NotNull Supplier<@AllowNull Long> idFormOffenerGanztag,
			final @NotNull Supplier<@AllowNull Long> idBilingualerUnterricht,
			final @NotNull Supplier<@AllowNull Long> idTalentschule,
			final @NotNull Supplier<@AllowNull Long> idGebundenerGanztag,
			final @NotNull Supplier<@AllowNull Long> idReformpaedagogik,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);

		_validatoren.add(new ValidatorAsbSchuleStammdatenBilingualerUnterricht(idBilingualerUnterricht, kontext));
		_validatoren.add(new ValidatorAsgSchuleStammdatenGebundenerGanztag(idGebundenerGanztag, kontext));
		_validatoren.add(new ValidatorAsoSchuleStammdatenOffenerGanztag(idFormOffenerGanztag, kontext));
		_validatoren.add(new ValidatorAsrSchuleStammdatenReformpaedagogik(idReformpaedagogik, kontext));
		_validatoren.add(new ValidatorAssSchuleStammdatenSchulform(schulform, kontext));
		_validatoren.add(new ValidatorAstSchuleStammdatenTalentschule(idTalentschule, kontext));

	}


	@Override
	protected boolean pruefe() {

		return true;
	}

}
