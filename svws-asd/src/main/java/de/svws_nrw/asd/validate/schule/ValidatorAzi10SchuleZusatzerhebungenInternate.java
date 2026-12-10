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
public final class ValidatorAzi10SchuleZusatzerhebungenInternate extends Validator {

	private final @NotNull Supplier<@AllowNull InternatArt> internatArt;

	private final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeJungenMoeglich;
	private final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeJungenBelegt;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param internatArt                            die InternatArt
	 * @param anzahlInternatplaetzeJungenMoeglich    die Anzahl der Internatplätze der Jungen möglich
	 * @param anzahlInternatplaetzeJungenBelegt      die Anzahl der Internatplätze der Jungen belegt
	 * @param kontext                                der Kontext des Validators
	 */
	public ValidatorAzi10SchuleZusatzerhebungenInternate(final @NotNull Supplier<@AllowNull InternatArt> internatArt, final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeJungenMoeglich, final @NotNull Supplier<@AllowNull Integer> anzahlInternatplaetzeJungenBelegt, final @NotNull ValidatorKontext kontext) {

		super(kontext);

		this.internatArt = internatArt;
		this.anzahlInternatplaetzeJungenMoeglich = anzahlInternatplaetzeJungenMoeglich;
		this.anzahlInternatplaetzeJungenBelegt = anzahlInternatplaetzeJungenBelegt;
	}

	@Override
	protected boolean pruefe() {

		Integer jungenMoeglich = this.anzahlInternatplaetzeJungenMoeglich.get();
		Integer jungenBelegt = this.anzahlInternatplaetzeJungenBelegt.get();

		if (InternatArt.INTERNAT_JUNGEN.equals(internatArt.get()) && jungenMoeglich != null && jungenMoeglich.intValue() < 1 && jungenBelegt != null && jungenBelegt.intValue() < 0) {

			addFehler(0, "Zusatzerhebung Internate: Bei dieser Art des Internats muss mindestens ein möglicher Platz für Jungen eingetragen werden. Bitte korrigieren Sie Ihre Eingabe.");
			return false;
		}

		return true;
	}

}
