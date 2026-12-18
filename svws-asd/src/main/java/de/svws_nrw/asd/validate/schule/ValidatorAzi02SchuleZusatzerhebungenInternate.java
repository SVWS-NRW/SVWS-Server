package de.svws_nrw.asd.validate.schule;

import java.util.function.Supplier;

import de.svws_nrw.asd.types.schule.FormBilingualerUnterricht;
import de.svws_nrw.asd.types.schule.InternatArt;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die Stammdaten einer Schule aus.
 */
public final class ValidatorAzi02SchuleZusatzerhebungenInternate extends Validator {

	private final @NotNull Supplier<@AllowNull Long> idInternatArt;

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
	public ValidatorAzi02SchuleZusatzerhebungenInternate(
			final @NotNull Supplier<@AllowNull Long> idInternatArt,
			final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeJungenMoeglich,
			final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeJungenBelegt,
			final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeMaedchenMoeglich,
			final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeMaedchenBelegt,
			final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeNeutralMoeglich,
			final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeNeutralBelegt,
			final @NotNull ValidatorKontext kontext) {

		super(kontext);

		this.idInternatArt = idInternatArt;

		final InternatArt internatArt = InternatArt.data().getWertByIDOrNull(this.idInternatArt.get());

		_validatoren.add(new ValidatorAzi10SchuleZusatzerhebungenInternate(() -> internatArt, anzahlInternatplaetzeJungenMoeglich, anzahlInternatplaetzeJungenBelegt, kontext));
		_validatoren.add(new ValidatorAzi11SchuleZusatzerhebungenInternate(() -> internatArt, anzahlInternatplaetzeJungenMoeglich, anzahlInternatplaetzeJungenBelegt, kontext));
		_validatoren.add(new ValidatorAzi12SchuleZusatzerhebungenInternate(() -> internatArt, anzahlInternatplaetzeMaedchenMoeglich, anzahlInternatplaetzeMaedchenBelegt, anzahlInternatplaetzeNeutralMoeglich, anzahlInternatplaetzeNeutralBelegt, kontext));

		_validatoren.add(new ValidatorAzi13SchuleZusatzerhebungenInternate(() -> internatArt, anzahlInternatplaetzeMaedchenMoeglich, anzahlInternatplaetzeMaedchenBelegt, kontext));
		_validatoren.add(new ValidatorAzi14SchuleZusatzerhebungenInternate(() -> internatArt, anzahlInternatplaetzeMaedchenMoeglich, anzahlInternatplaetzeMaedchenBelegt, kontext));
		_validatoren.add(new ValidatorAzi15SchuleZusatzerhebungenInternate(() -> internatArt, anzahlInternatplaetzeJungenMoeglich, anzahlInternatplaetzeJungenBelegt, anzahlInternatplaetzeNeutralMoeglich, anzahlInternatplaetzeNeutralBelegt, kontext));

		_validatoren.add(new ValidatorAzi16SchuleZusatzerhebungenInternate(() -> internatArt,  anzahlInternatplaetzeJungenMoeglich, anzahlInternatplaetzeJungenBelegt, anzahlInternatplaetzeMaedchenMoeglich, anzahlInternatplaetzeMaedchenBelegt, anzahlInternatplaetzeNeutralMoeglich, anzahlInternatplaetzeNeutralBelegt, kontext));
		_validatoren.add(new ValidatorAzi17SchuleZusatzerhebungenInternate(() -> internatArt,  anzahlInternatplaetzeJungenMoeglich, anzahlInternatplaetzeJungenBelegt, anzahlInternatplaetzeMaedchenMoeglich, anzahlInternatplaetzeMaedchenBelegt, anzahlInternatplaetzeNeutralMoeglich, anzahlInternatplaetzeNeutralBelegt, kontext));

	}

	@Override
	protected boolean pruefe() {

		if (!FormBilingualerUnterricht.data().isGueltig(this.idInternatArt.get(), kontext().getSchuljahr())) {

			addFehler(0, "Zusatzerhebung Internate: Der eingetragene Wert für das Feld 'Art des Internats' ist für das ausgewählte Schuljahr nicht gültig. Bitte prüfen.");
			return false;
		}

		return true;
	}

}
