package de.svws_nrw.asd.validate.schueler;

import java.util.function.Supplier;

import de.svws_nrw.asd.types.schueler.Uebergangsempfehlung;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Validator SBG01: Prüft, ob die angegebene Übergangsempfehlung ein gültiger
 * und zulässiger Eintrag im Katalog ist.
 */
public final class ValidatorSbg01SchuelerSchulbesuchsdatenUebergangsempfehlung extends Validator {

	/** Die Übergangsempfehlung-Grundschule-ID des Schülers */
	private final @NotNull Supplier<@AllowNull Long> _idUebergangsempfehlungGrundschule;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem Kontext.
	 *
	 * @param idUebergangsempfehlungGrundschule   die ID der Übergangsempfehlung Grundschule des Schülers
	 * @param kontext                             der Kontext des Validators
	 */
	public ValidatorSbg01SchuelerSchulbesuchsdatenUebergangsempfehlung(
			final @NotNull Supplier<@AllowNull Long> idUebergangsempfehlungGrundschule,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_idUebergangsempfehlungGrundschule = idUebergangsempfehlungGrundschule;

		_validatoren.add(new ValidatorSbg02SchuelerSchulbesuchsdatenUebergangsempfehlung(
				idUebergangsempfehlungGrundschule, kontext));
	}

	@Override
	protected boolean pruefe() {
		final @AllowNull Long idUebergangsempfehlungGrundschule = _idUebergangsempfehlungGrundschule.get();
		if (idUebergangsempfehlungGrundschule == null) {
			return true;
		}

		final Uebergangsempfehlung uge = Uebergangsempfehlung.data().getWertByIDOrNull(idUebergangsempfehlungGrundschule);
		if (uge == null) {
			addFehler(0, "Übergangsempfehlung des Schülers: Das Feld 'Übergangsempfehlung Jg. 5' muss zulässig sein.");
			return false;
		}

		return true;
	}

}
