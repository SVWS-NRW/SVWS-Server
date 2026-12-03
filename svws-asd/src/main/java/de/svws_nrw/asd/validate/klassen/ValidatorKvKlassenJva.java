package de.svws_nrw.asd.validate.klassen;

import java.util.function.Supplier;

import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Validator Kv: Prüft das Feld 'JVA-Klasse'.
 */
public final class ValidatorKvKlassenJva extends Validator {

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem Kontext.
	 *
	 * @param istJvaKlassenDaten        das Feld istJva in KlassenDaten
	 * @param istJvaSchuleStammdaten    das Feld istJva in SchuleStammdaten
	 * @param kontext                   der Kontext des Validators
	 */
	public ValidatorKvKlassenJva(
			final @NotNull Supplier<@AllowNull Boolean> istJvaKlassenDaten,
			final @NotNull Supplier<@AllowNull Boolean> istJvaSchuleStammdaten,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);

		_validatoren.add(new ValidatorKv10KlassenJva(istJvaKlassenDaten, istJvaSchuleStammdaten, kontext));
		_validatoren.add(new ValidatorKv11KlassenJva(istJvaKlassenDaten, istJvaSchuleStammdaten, kontext));
	}

	@Override
	protected boolean pruefe() {

		return true;
	}

}
