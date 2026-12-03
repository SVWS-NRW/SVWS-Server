package de.svws_nrw.asd.validate.klassen;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator prüft das Feld 'JVA-Klasse'
 */
public final class ValidatorKv11KlassenJva extends Validator {

	/** das Feld istJva in KlassenDaten */
	private final @NotNull Supplier<@AllowNull Boolean> istJvaKlassenDaten;

	/** das Feld istJva in SchuleStammdaten */
	private final @NotNull Supplier<@AllowNull Boolean> istJvaSchuleStammdaten;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param istJvaKlassenDaten        das Feld istJva in KlassenDaten
	 * @param istJvaSchuleStammdaten    das Feld istJva in SchuleStammdaten
	 * @param kontext                   der Kontext des Validators
	 */
	public ValidatorKv11KlassenJva(final @NotNull Supplier<@AllowNull Boolean> istJvaKlassenDaten, final @NotNull Supplier<@AllowNull Boolean> istJvaSchuleStammdaten,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		this.istJvaKlassenDaten = istJvaKlassenDaten;
		this.istJvaSchuleStammdaten = istJvaSchuleStammdaten;
	}

	@Override
	protected boolean pruefe() {

		Boolean istJvaKlassenDaten = this.istJvaKlassenDaten.get();
		Boolean istJvaSchuleStammdaten = this.istJvaSchuleStammdaten.get();

		if (istJvaKlassenDaten != null && istJvaSchuleStammdaten != null) {

			if (!istJvaKlassenDaten && istJvaSchuleStammdaten) {
				addFehler(0, "JVA-Klasse: Laut Schuldaten ist Ihre Schule eine JVA-Schule. Allerdings haben Sie in der vorliegenden Klasse kein Häkchen beim Feld 'JVA-Klasse' gesetzt. Bitte prüfen Sie Ihre Angaben.");
				return false;
			}

		}

		return true;
	}

}
