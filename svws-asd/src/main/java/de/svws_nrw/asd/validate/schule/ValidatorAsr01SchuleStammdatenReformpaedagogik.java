package de.svws_nrw.asd.validate.schule;

import java.util.function.Supplier;

import de.svws_nrw.asd.types.schule.Reformpaedagogik;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die Zulässigkeit der Reformpädagogik
 * in den Stammdaten einer Schule aus.
 */
public final class ValidatorAsr01SchuleStammdatenReformpaedagogik extends Validator {

	/** Die ID der Reformpädagogik der Schule */
	private final @NotNull Supplier<@NotNull Long> _idReformpaedagogik;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param schuljahr            das zu prüfende Schuljahr
	 * @param idReformpaedagogik   die ID der Reformpädagogik der Schule
	 * @param kontext              der Kontext des Validators
	 */
	public ValidatorAsr01SchuleStammdatenReformpaedagogik(
			final @NotNull Supplier<@NotNull Integer> schuljahr,
			final @NotNull Supplier<@NotNull Long> idReformpaedagogik,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_idReformpaedagogik = idReformpaedagogik;
		_validatoren.add(new ValidatorAsr02SchuleStammdatenReformpaedagogik(schuljahr, idReformpaedagogik, kontext));
	}

	@Override
	public boolean pruefe() {
		final long idReformpaedagogik = _idReformpaedagogik.get();
		if (Reformpaedagogik.data().getWertByIDOrNull(idReformpaedagogik) == null) {
			addFehler(0, "Reformpädagogik der Schule: Das Feld 'Reformpädagogik' muss zulässig sein.");
			return false;
		}
		return true;
	}

}
