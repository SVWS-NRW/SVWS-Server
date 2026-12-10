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
public final class ValidatorAzi16SchuleZusatzerhebungenInternate extends Validator {

	private final @NotNull Supplier<@AllowNull InternatArt> internatArt;

	private final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeJungenMoeglich;
	private final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeJungenBelegt;
	private final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeMaedchenMoeglich;
	private final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeMaedchenBelegt;
	private final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeNeutralMoeglich;
	private final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeNeutralBelegt;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param internatArt                              die InternatArt
	 * @param anzahlInternatplaetzeJungenMoeglich      die Anzahl der Internatplätze der Jungen möglich
	 * @param anzahlInternatplaetzeJungenBelegt        die Anzahl der Internatplätze der Jungen belegt
	 * @param anzahlInternatplaetzeMaedchenMoeglich    die Anzahl der Internatplätze der Mädchen möglich
	 * @param anzahlInternatplaetzeMaedchenBelegt      die Anzahl der Internatplätze der Mädchen belegt
	 * @param anzahlInternatplaetzeNeutralMoeglich     die Anzahl der Internatplätze Neutral möglich
	 * @param anzahlInternatplaetzeNeutralBelegt       die Anzahl der Internatplätze Neutral belegt
	 * @param kontext
	 */
	public ValidatorAzi16SchuleZusatzerhebungenInternate(final @NotNull Supplier<@AllowNull InternatArt> internatArt, final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeJungenMoeglich, final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeJungenBelegt, final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeMaedchenMoeglich, final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeMaedchenBelegt, final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeNeutralMoeglich, final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeNeutralBelegt, final @NotNull ValidatorKontext kontext) {

		super(kontext);

		this.internatArt = internatArt;
		this.anzahlInternatplaetzeJungenMoeglich = anzahlInternatplaetzeJungenMoeglich;
		this.anzahlInternatplaetzeJungenBelegt = anzahlInternatplaetzeJungenBelegt;
		this.anzahlInternatplaetzeMaedchenMoeglich = anzahlInternatplaetzeMaedchenMoeglich;
		this.anzahlInternatplaetzeMaedchenBelegt = anzahlInternatplaetzeMaedchenBelegt;
		this.anzahlInternatplaetzeNeutralMoeglich = anzahlInternatplaetzeNeutralMoeglich;
		this.anzahlInternatplaetzeNeutralBelegt = anzahlInternatplaetzeNeutralBelegt;
	}

	@Override
	protected boolean pruefe() {

		Integer jungenMoeglich = this.anzahlInternatplaetzeJungenMoeglich.get();
		Integer jungenBelegt = this.anzahlInternatplaetzeJungenBelegt.get();
		Integer maedchenMoeglich = this.anzahlInternatplaetzeMaedchenMoeglich.get();
		Integer maedchenBelegt = this.anzahlInternatplaetzeMaedchenBelegt.get();
		Integer neutralMoeglich = this.anzahlInternatplaetzeNeutralMoeglich.get();
		Integer neutralBelegt = this.anzahlInternatplaetzeNeutralBelegt.get();

		if (InternatArt.INTERNAT_NEUTRAL.equals(internatArt.get())
				&& ((jungenMoeglich != null && jungenMoeglich.intValue() < 1) || (maedchenMoeglich != null && maedchenMoeglich.intValue() < 1))
				&& ((neutralMoeglich != null && neutralMoeglich < 0) || (jungenBelegt != null && jungenBelegt < 0) || (maedchenBelegt != null && maedchenBelegt < 0) || (neutralBelegt != null && neutralBelegt < 0))
			) {

			addFehler(0, "Zusatzerhebung Internate: Bei der Art des Internats 'Für Jungen und Mädchen' wurde entweder ausschließlich die Anzahl der Plätze nur für Jungen oder ausschließlich die Anzahl der Plätze nur für Mädchen angegeben. Bitte vervollständigen Sie Ihre Angaben.");
			return false;
		}

		return true;
	}

}
