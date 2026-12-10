package de.svws_nrw.asd.validate.schule;

import java.util.function.Supplier;

import de.svws_nrw.asd.types.schule.InternatArt;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die Stammdaten einer Schule aus.
 */
public final class ValidatorAzi14SchuleZusatzerhebungenInternate extends Validator {

	private final @NotNull Supplier<@AllowNull InternatArt> internatArt;

	private final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeMaedchenMoeglich;
	private final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeMaedchenBelegt;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param internatArt                            die InternatArt
	 * @param anzahlInternatplaetzeMaedchenMoeglich    die Anzahl der Internatplätze der Mädchen möglich
	 * @param anzahlInternatplaetzeMaedchenBelegt      die Anzahl der Internatplätze der Mädchen belegt
	 * @param kontext                                der Kontext des Validators
	 */
	public ValidatorAzi14SchuleZusatzerhebungenInternate(final @NotNull Supplier<@AllowNull InternatArt> internatArt, final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeMaedchenMoeglich, final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeMaedchenBelegt, final @NotNull ValidatorKontext kontext) {

		super(kontext);

		this.internatArt = internatArt;
		this.anzahlInternatplaetzeMaedchenMoeglich = anzahlInternatplaetzeMaedchenMoeglich;
		this.anzahlInternatplaetzeMaedchenBelegt = anzahlInternatplaetzeMaedchenBelegt;
	}

	@Override
	protected boolean pruefe() {


		Integer maedchenMoeglich = this.anzahlInternatplaetzeMaedchenMoeglich.get();
		Integer maedchenBelegt = this.anzahlInternatplaetzeMaedchenBelegt.get();

		if (InternatArt.INTERNAT_MAEDCHEN.equals(internatArt.get()) && maedchenMoeglich != null && maedchenBelegt != null && maedchenMoeglich.intValue() < maedchenBelegt.intValue()) {

			addFehler(0, "Zusatzerhebung Internate: Bei dieser Art des Internats sind mehr belegte Plätze eingetragen als mögliche Plätze. Bitte korrigieren Sie Ihre Eingabe.");
			return false;
		}

		return true;
	}

}
