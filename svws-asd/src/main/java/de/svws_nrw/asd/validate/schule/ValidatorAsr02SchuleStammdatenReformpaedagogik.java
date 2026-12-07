package de.svws_nrw.asd.validate.schule;

import java.util.function.Supplier;

import de.svws_nrw.asd.types.schule.Reformpaedagogik;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf die zeitliche Gültigkeit der Reformpädagogik
 * in den Stammdaten einer Schule für das ausgewählte Schuljahr aus.
 */
public final class ValidatorAsr02SchuleStammdatenReformpaedagogik extends Validator {

	/** Das zu prüfende Schuljahr */
	private final @NotNull Supplier<@NotNull Integer> _schuljahr;

	/** Die ID der Reformpädagogik der Schule */
	private final @NotNull Supplier<@NotNull Long> _idReformpaedagogik;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param schuljahr            das zu prüfende Schuljahr
	 * @param idReformpaedagogik   die ID der Reformpädagogik der Schule
	 * @param kontext              der Kontext des Validators
	 */
	public ValidatorAsr02SchuleStammdatenReformpaedagogik(
			final @NotNull Supplier<@NotNull Integer> schuljahr,
			final @NotNull Supplier<@NotNull Long> idReformpaedagogik,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_schuljahr = schuljahr;
		_idReformpaedagogik = idReformpaedagogik;
	}

	@Override
	public boolean pruefe() {
		final long idReformpaedagogik = _idReformpaedagogik.get();
		if (!Reformpaedagogik.data().isGueltig(idReformpaedagogik, _schuljahr.get())) {
			addFehler(0,
					"Reformpädagogik der Schule: Der eingetragene Wert für das Feld 'Reformpädagogik' ist für das ausgewählte Schuljahr nicht gültig. Bitte prüfen.");
			return false;
		}
		return true;
	}

}
