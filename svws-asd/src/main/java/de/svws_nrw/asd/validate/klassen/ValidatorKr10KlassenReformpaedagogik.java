package de.svws_nrw.asd.validate.klassen;

import java.util.function.Supplier;

import de.svws_nrw.asd.types.schule.Reformpaedagogik;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.asd.validate.schule.ValidatorAsr00SchuleStammdatenReformpaedagogik;
import de.svws_nrw.asd.validate.schule.ValidatorAsr01SchuleStammdatenReformpaedagogik;
import de.svws_nrw.asd.validate.schule.ValidatorAsr02SchuleStammdatenReformpaedagogik;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung auf das Feld Reformpädagogik
 */
public final class ValidatorKr10KlassenReformpaedagogik extends Validator {

	/** das Feld reformpädagogik */
	private final @NotNull Supplier<@AllowNull Long> _idReformpaedagogik;
	/** das Feld istReformpädagogik */
	private final @NotNull Supplier<@NotNull Boolean> _istReformpaedagogik;
	/** Schuljahr */
	private final @NotNull Supplier<@NotNull Integer> _schuljahr;


	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param idReformpaedagogik     das Feld Reformpädagogik
	 * @param istReformpaedagogik    istReformpädagogik
	 * @param schuljahr              das Schuljahr
	 * @param kontext                der Kontext des Validators
	 */
	public ValidatorKr10KlassenReformpaedagogik(final @NotNull Supplier<@AllowNull Long> idReformpaedagogik, final @NotNull Supplier<@NotNull Boolean> istReformpaedagogik, final @NotNull Supplier<@NotNull Integer> schuljahr,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		_idReformpaedagogik = idReformpaedagogik;
		_istReformpaedagogik = istReformpaedagogik;
		_schuljahr = schuljahr;
	}

	@Override
	protected boolean pruefe() {

		final ValidatorAsr00SchuleStammdatenReformpaedagogik asr00 = new ValidatorAsr00SchuleStammdatenReformpaedagogik(_schuljahr, _idReformpaedagogik, kontext());
		final ValidatorAsr01SchuleStammdatenReformpaedagogik asr01 = new ValidatorAsr01SchuleStammdatenReformpaedagogik(_schuljahr, getNotNullSupplierLong(_idReformpaedagogik), kontext());
		final ValidatorAsr02SchuleStammdatenReformpaedagogik asr02 = new ValidatorAsr02SchuleStammdatenReformpaedagogik(_schuljahr, getNotNullSupplierLong(_idReformpaedagogik), kontext());

		if (asr00.pruefe()
				&& asr01.pruefe()
				&& asr02.pruefe()) {
			if (_istReformpaedagogik.get() && Reformpaedagogik.data().getWertByID(_idReformpaedagogik.get()).name().equals("OE")) {
				addFehler(0, "Reformpädagogik der Klasse: Sie haben angegeben, dass in dieser Klasse nach reformpädagogischen Grundsätzen unterrichtet wird. In den Schuldaten ist jedoch keine Reformpädagogik vermerkt. Bitte prüfen Sie Ihre Angaben.");
				return false;
			}
		}

		return true;

	}
}
