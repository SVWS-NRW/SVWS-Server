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
public final class ValidatorAzi15SchuleZusatzerhebungenInternate extends Validator {

	private final @NotNull Supplier<@AllowNull InternatArt> internatArt;

	private final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeJungenMoeglich;
	private final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeJungenBelegt;
	private final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeNeutralMoeglich;
	private final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeNeutralBelegt;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param internatArt                              die InternatArt
	 * @param anzahlInternatplaetzeJungenMoeglich      die Anzahl der Internatplätze der Jungen möglich
	 * @param anzahlInternatplaetzeJungenBelegt        die Anzahl der Internatplätze der Jungen belegt
	 * @param anzahlInternatplaetzeNeutralMoeglich     die Anzahl der Internatplätze Neutral möglich
	 * @param anzahlInternatplaetzeNeutralBelegt       die Anzahl der Internatplätze Neutral belegt
	 * @param kontext                                  der Kontext des Validators
	 */
	public ValidatorAzi15SchuleZusatzerhebungenInternate(
			final @NotNull Supplier<@AllowNull InternatArt> internatArt,
			final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeJungenMoeglich,
			final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeJungenBelegt,
			final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeNeutralMoeglich,
			final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeNeutralBelegt,
			final @NotNull ValidatorKontext kontext) {

		super(kontext);

		this.internatArt = internatArt;
		this.anzahlInternatplaetzeJungenMoeglich = anzahlInternatplaetzeJungenMoeglich;
		this.anzahlInternatplaetzeJungenBelegt = anzahlInternatplaetzeJungenBelegt;
		this.anzahlInternatplaetzeNeutralMoeglich = anzahlInternatplaetzeNeutralMoeglich;
		this.anzahlInternatplaetzeNeutralBelegt = anzahlInternatplaetzeNeutralBelegt;
	}

	@Override
	protected boolean pruefe() {

		Integer jungenMoeglich = this.anzahlInternatplaetzeJungenMoeglich.get();
		Integer jungenBelegt = this.anzahlInternatplaetzeJungenBelegt.get();
		Integer neutralMoeglich = this.anzahlInternatplaetzeNeutralMoeglich.get();
		Integer neutralBelegt = this.anzahlInternatplaetzeNeutralBelegt.get();

		if (InternatArt.INTERNAT_MAEDCHEN.equals(internatArt.get())
				&& (
					(jungenMoeglich != null && jungenMoeglich.intValue() != 0)
				|| (jungenBelegt != null && jungenBelegt.intValue() != 0)
				|| (neutralMoeglich != null && neutralMoeglich.intValue() != 0)
				|| (neutralBelegt != null && neutralBelegt.intValue() != 0)
				)
			) {

			addFehler(0, "Zusatzerhebung Internate: Bei der von Ihnen angegebenen Art des Internats handelt es sich um ein reines Mädcheninternat. Daher sind Angaben zu Plätzen für Jungen und geschlechtsneutralen Plätzen hier unzulässig.");
			return false;
		}

		return true;
	}

}
