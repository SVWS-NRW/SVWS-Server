package de.svws_nrw.asd.validate.klassen;

import java.util.List;
import java.util.function.Supplier;

import de.svws_nrw.asd.data.statistik.KlassenStatistikGesamt;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Obervalidator führt eine Statistikprüfung auf allen Klassen aus.
 */
public final class ValidatorKckpKlassenKombinationKlassenjahrgangParallelitaet extends Validator {

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem übergebenen Kontext
	 *
	 * @param listKlassenDaten   ein Supplier für die Klassendaten, die geprüft werden sollen
	 * @param idKlasse           ein Supplier für die ID der Klasse, deren Kombination aus Jahrgang und Parallelität geprüft
	 *                           wird, oder für null, wenn alle Klassen gegeneinander geprüft werden
	 * @param kontext            der Kontext des Validators
	 */
	public ValidatorKckpKlassenKombinationKlassenjahrgangParallelitaet(
			final @NotNull Supplier<List<KlassenStatistikGesamt>> listKlassenDaten,
			final @NotNull Supplier<@AllowNull Long> idKlasse,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);

		_validatoren.add(new ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet(listKlassenDaten, idKlasse, kontext));
	}

	@Override
	protected boolean pruefe() {
		return true;
	}

}
