package de.svws_nrw.asd.validate.schule;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die Stammdaten einer Schule aus.
 */
public final class ValidatorAziSchuleZusatzerhebungenInternate extends Validator {

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idInternatArt                            die idInternatArt
	 * @param anzahlInternatplaetzeJungenMoeglich      die Anzahl der Internatplätze der Jungen möglich
	 * @param anzahlInternatplaetzeJungenBelegt        die Anzahl der Internatplätze der Jungen belegt
	 * @param anzahlInternatplaetzeMaedchenMoeglich    die Anzahl der Internatplätze der Mädchen möglich
	 * @param anzahlInternatplaetzeMaedchenBelegt      die Anzahl der Internatplätze der Mädchen belegt
	 * @param anzahlInternatplaetzeNeutralMoeglich     die Anzahl der Internatplätze Neutral möglich
	 * @param anzahlInternatplaetzeNeutralBelegt       die Anzahl der Internatplätze Neutral belegt
	 * @param kontext                                  der Kontext des Validators
	 */
	public ValidatorAziSchuleZusatzerhebungenInternate(
			final @NotNull Supplier<@AllowNull Long> idInternatArt,
			final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeJungenMoeglich,
			final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeJungenBelegt,
			final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeMaedchenMoeglich,
			final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeMaedchenBelegt,
			final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeNeutralMoeglich,
			final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeNeutralBelegt,
			final @NotNull ValidatorKontext kontext) {

		super(kontext);

		_validatoren.add(new ValidatorAzi01SchuleZusatzerhebungenInternate(
				idInternatArt,
				anzahlInternatplaetzeJungenMoeglich,
				anzahlInternatplaetzeJungenBelegt,
				anzahlInternatplaetzeMaedchenMoeglich,
				anzahlInternatplaetzeMaedchenBelegt,
				anzahlInternatplaetzeNeutralMoeglich,
				anzahlInternatplaetzeNeutralBelegt,
				kontext));
	}

	@Override
	protected boolean pruefe() {

		return true;
	}

}
