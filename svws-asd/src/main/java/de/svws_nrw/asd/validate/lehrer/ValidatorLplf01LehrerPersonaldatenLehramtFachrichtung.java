package de.svws_nrw.asd.validate.lehrer;

import java.util.List;
import java.util.function.Supplier;

import de.svws_nrw.asd.data.lehrer.LehrerFachrichtungEintrag;
import de.svws_nrw.asd.types.lehrer.LehrerFachrichtung;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Validator führt eine Statistikprüfung für die Fachrichtung eines Lehrers aus.
 * Es wird überprüft, ob die ID der Fachrichtung im Katalog existiert und somit zulässig ist.
 */
public final class ValidatorLplf01LehrerPersonaldatenLehramtFachrichtung extends Validator {

	/** Die Katalog-ID der Fachrichtung. */
	private final @NotNull Supplier<@NotNull List<LehrerFachrichtungEintrag>> _idFachrichtungen;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext.
	 *
	 * @param schuljahr          Schuljahr
	 * @param idLehramt          die Katalog-ID des Lehramtes
	 * @param idFachrichtungen   die Liste der Katalog-IDs der Fachrichtungen
	 * @param kontext            der Kontext des Validators
	 */
	public ValidatorLplf01LehrerPersonaldatenLehramtFachrichtung(
			final @NotNull Supplier<@NotNull Integer> schuljahr,
			final @NotNull Supplier<@AllowNull Long> idLehramt,
			final @NotNull Supplier<@NotNull List<LehrerFachrichtungEintrag>> idFachrichtungen,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		this._idFachrichtungen = idFachrichtungen;

		_validatoren.add(new ValidatorLplf02LehrerPersonaldatenLehramtFachrichtung(schuljahr, idLehramt, idFachrichtungen, kontext));
	}

	@Override
	protected boolean pruefe() {
		final @NotNull List<LehrerFachrichtungEintrag> fachrichtungen = _idFachrichtungen.get();

		for (LehrerFachrichtungEintrag fachrichtung : fachrichtungen) {
			if (LehrerFachrichtung.data().getSchluesselByIDOrNull(fachrichtung.idFachrichtung) == null) {
				addFehler(0, "Lehrer Fachrichtung: Das Feld 'Fachrichtung' muss zulässig sein.");
				return false;
			}
		}
		return true;

	}

}
