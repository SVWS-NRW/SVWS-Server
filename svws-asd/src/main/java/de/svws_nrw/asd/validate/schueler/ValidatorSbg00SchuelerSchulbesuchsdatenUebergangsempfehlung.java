package de.svws_nrw.asd.validate.schueler;

import java.util.function.Supplier;

import de.svws_nrw.asd.types.jahrgang.Jahrgaenge;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Validator SBG00: Prüft, ob für den Schüler in der 5. oder 6. Jahrgangsstufe
 * eine Übergangsempfehlung angegeben wurde.
 */
public final class ValidatorSbg00SchuelerSchulbesuchsdatenUebergangsempfehlung extends Validator {

	/** Die Übergangsempfehlung-Grundschule-ID des Schülers */
	private final @NotNull Supplier<@AllowNull Long> _idUebergangsempfehlungGrundschule;

	/** Die ASD-Katalog-ID des Jahrgangs des Schülers */
	private final @NotNull Supplier<@AllowNull Long> _idJahrgang;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem Kontext.
	 *
	 * @param idUebergangsempfehlungGrundschule   die ID der Übergangsempfehlung Grundschule des Schülers
	 * @param idJahrgang                          die ASD-Katalog-ID des Jahrgangs des Schülers
	 * @param kontext                             der Kontext des Validators
	 */
	public ValidatorSbg00SchuelerSchulbesuchsdatenUebergangsempfehlung(
			final @NotNull Supplier<@AllowNull Long> idUebergangsempfehlungGrundschule,
			final @NotNull Supplier<@AllowNull Long> idJahrgang,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_idUebergangsempfehlungGrundschule = idUebergangsempfehlungGrundschule;
		_idJahrgang = idJahrgang;

		_validatoren.add(new ValidatorSbg01SchuelerSchulbesuchsdatenUebergangsempfehlung(
				idUebergangsempfehlungGrundschule, kontext));
	}

	@Override
	protected boolean pruefe() {
		final @AllowNull Long idUebergangsempfehlungGrundschule = _idUebergangsempfehlungGrundschule.get();
		final @AllowNull Long idJahrgang = _idJahrgang.get();

		if ((idUebergangsempfehlungGrundschule == null) && (idJahrgang != null)) {
			final @AllowNull Jahrgaenge jahrgang = Jahrgaenge.data().getWertByIDOrNull(idJahrgang);
			if ((jahrgang == Jahrgaenge.JAHRGANG_05) || (jahrgang == Jahrgaenge.JAHRGANG_06)) {
				addFehler(0, "Übergangsempfehlung des Schülers: Das Feld 'Übergangsempfehlung Jg. 5' darf nicht leer sein.");
				return false;
			}
		}

		return true;
	}

}
