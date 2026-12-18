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
public final class ValidatorAzi12SchuleZusatzerhebungenInternate extends Validator {

	private final @NotNull Supplier<@AllowNull InternatArt> internatArt;

	private final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeMaedchenMoeglich;
	private final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeMaedchenBelegt;
	private final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeNeutralMoeglich;
	private final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeNeutralBelegt;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param internatArt                              die InternatArt
	 * @param anzahlInternatplaetzeMaedchenMoeglich    die Anzahl der Internatplätze der Mädchen möglich
	 * @param anzahlInternatplaetzeMaedchenBelegt      die Anzahl der Internatplätze der Mädchen belegt
	 * @param anzahlInternatplaetzeNeutralMoeglich     die Anzahl der Internatplätze Neutral möglich
	 * @param anzahlInternatplaetzeNeutralBelegt       die Anzahl der Internatplätze Neutral belegt
	 * @param kontext                                  der Kontext des Validators
	 */
	public ValidatorAzi12SchuleZusatzerhebungenInternate(
			final @NotNull Supplier<@AllowNull InternatArt> internatArt,
			final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeMaedchenMoeglich,
			final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeMaedchenBelegt,
			final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeNeutralMoeglich,
			final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeNeutralBelegt,
			final @NotNull ValidatorKontext kontext) {

		super(kontext);

		this.internatArt = internatArt;
		this.anzahlInternatplaetzeMaedchenMoeglich = anzahlInternatplaetzeMaedchenMoeglich;
		this.anzahlInternatplaetzeMaedchenBelegt = anzahlInternatplaetzeMaedchenBelegt;
		this.anzahlInternatplaetzeNeutralMoeglich = anzahlInternatplaetzeNeutralMoeglich;
		this.anzahlInternatplaetzeNeutralBelegt = anzahlInternatplaetzeNeutralBelegt;
	}

	@Override
	protected boolean pruefe() {

		Integer maedchenMoeglich = this.anzahlInternatplaetzeMaedchenMoeglich.get();
		Integer maedchenBelegt = this.anzahlInternatplaetzeMaedchenBelegt.get();
		Integer neutralMoeglich = this.anzahlInternatplaetzeNeutralMoeglich.get();
		Integer neutralBelegt = this.anzahlInternatplaetzeNeutralBelegt.get();

		if (InternatArt.INTERNAT_JUNGEN.equals(internatArt.get())
				&& (
				   (maedchenMoeglich != null && maedchenMoeglich.intValue() != 0)
				|| (maedchenBelegt != null && maedchenBelegt.intValue() != 0)
				|| (neutralMoeglich != null && neutralMoeglich.intValue() != 0)
				|| (neutralBelegt != null && neutralBelegt.intValue() != 0)
				)
			) {

			addFehler(0, "Zusatzerhebung Internate: Bei der von Ihnen angegebenen Art des Internats handelt es sich um ein reines Jungeninternat. Daher sind Angaben zu Plätzen für Mädchen und geschlechtsneutralen Plätzen hier unzulässig.");
			return false;
		}

		return true;
	}

}
