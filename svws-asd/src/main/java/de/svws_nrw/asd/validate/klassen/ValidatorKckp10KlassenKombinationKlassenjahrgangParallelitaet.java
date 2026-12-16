package de.svws_nrw.asd.validate.klassen;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import de.svws_nrw.asd.data.statistik.KlassenStatistikGesamt;
import de.svws_nrw.asd.validate.Validator;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;
import jakarta.validation.constraints.NotNull;

/**
 * Validator KCKP10: Prüft, ob für alle Klassen eine Kombination aus Jahrgang und Parallelität mehrfach vorkommt.
 * Ist die ID einer Klasse angegeben, so wird nur geprüft, ob die Kombination dieser Klasse mehrfach vorkommt.
 */
public final class ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet extends Validator {

	private final @NotNull Supplier<List<KlassenStatistikGesamt>> listKlassenDaten;
	private final @NotNull Supplier<@AllowNull Long> idKlasse;

	/**
	 * Erstellt einen neuen Validator mit den übergebenen Daten und dem Kontext.
	 *
	 * @param listKlassenStatistikGesamt   die Liste aller Klassendaten
	 * @param idKlasse                     die ID der Klasse, deren Kombination geprüft wird, oder null, wenn alle Klassen
	 *                                     gegeneinander geprüft werden
	 * @param kontext                      der Kontext des Validators
	 */
	public ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet(
			final @NotNull Supplier<List<KlassenStatistikGesamt>> listKlassenStatistikGesamt,
			final @NotNull Supplier<@AllowNull Long> idKlasse,
			final @NotNull ValidatorKontext kontext) {
		super(kontext);
		this.listKlassenDaten = listKlassenStatistikGesamt;
		this.idKlasse = idKlasse;
	}

	@Override
	protected boolean pruefe() {
		final List<KlassenStatistikGesamt> klassen = listKlassenDaten.get();
		final Long idZuPruefendeKlasse = idKlasse.get();
		if (idZuPruefendeKlasse == null) {
			return pruefeAlleKlassen(klassen);
		}
		return pruefeKlasse(klassen, idZuPruefendeKlasse);
	}

	/**
	 * Prüft, ob in der Liste der Klassen eine Kombination aus Jahrgang und Parallelität mehrfach vorkommt.
	 *
	 * @param klassen   die Liste aller Klassendaten
	 *
	 * @return true, wenn keine Kombination mehrfach vorkommt, und ansonsten false
	 */
	private boolean pruefeAlleKlassen(final @NotNull List<KlassenStatistikGesamt> klassen) {
		if (hatDoppelteKombination(klassen)) {
			addFehler(0, "Es existieren mehrere Klassen mit derselben Kombination von Klassenjahrgang und Parallelitaet.");
			return false;
		}
		return true;
	}

	/**
	 * Prüft, ob die Kombination aus Jahrgang und Parallelität der Klasse mit der angegebenen ID mehrfach vorkommt.
	 *
	 * @param klassen   die Liste aller Klassendaten, inklusive der zu prüfenden Klasse
	 * @param idKlasse  die ID der zu prüfenden Klasse
	 *
	 * @return true, wenn die Kombination der Klasse nicht mehrfach vorkommt, und ansonsten false
	 */
	private boolean pruefeKlasse(final @NotNull List<KlassenStatistikGesamt> klassen, final long idKlasse) {
		final String kombinationKlasse = getKombinationKlasse(klassen, idKlasse);
		if (kombinationKlasse == null) {
			return true;
		}

		if (existiertKombination(klassen, idKlasse, kombinationKlasse)) {
			addFehler(0, "Die Kombination von Klassenjahrgang und Parallelitaet existiert bereits.");
			return false;
		}
		return true;
	}

	/**
	 * Prüft, ob eine Kombination aus Jahrgang und Parallelität in der Liste mehrfach vorkommt. Klassen ohne Jahrgang werden ausgelassen.
	 *
	 * @param klassen   die Liste aller Klassendaten
	 *
	 * @return true, wenn eine Kombination mehrfach vorkommt, und ansonsten false
	 */
	private static boolean hatDoppelteKombination(final @NotNull List<KlassenStatistikGesamt> klassen) {
		final @NotNull Set<String> kombinationen = new HashSet<>();
		for (final KlassenStatistikGesamt klasse : klassen) {
			final String kombination = getKombination(klasse);
			if ((kombination != null) && !kombinationen.add(kombination)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Prüft, ob die Kombination aus Jahrgang und Parallelität einer Klasse bereits bei einer der anderen Klassen enthalten ist.
	 *
	 * @param klassen        die Liste aller Klassendaten
	 * @param idKlasse       die ID der Klasse, die beim Vergleich ausgelassen wird
	 * @param kombination    die Kombination der Klasse
	 *
	 * @return true, wenn eine andere Klasse dieselbe Kombination hat, und ansonsten false
	 */
	private static boolean existiertKombination(final @NotNull List<KlassenStatistikGesamt> klassen, final long idKlasse,
			final @NotNull String kombination) {
		for (final KlassenStatistikGesamt klassendaten : klassen) {
			if ((klassendaten.id != idKlasse) && kombination.equals(getKombination(klassendaten))) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Gibt die Kombination aus Jahrgang und Parallelität der Klasse mit der angegebenen ID zurück.
	 *
	 * @param klassen   die Liste aller Klassendaten
	 * @param idKlasse  die ID der Klasse
	 *
	 * @return die Kombination oder null, wenn die Klasse nicht in der Liste enthalten ist oder keinen Jahrgang hat
	 */
	private static String getKombinationKlasse(final @NotNull List<KlassenStatistikGesamt> klassen, final long idKlasse) {
		for (final KlassenStatistikGesamt klassendaten : klassen) {
			if (klassendaten.id == idKlasse) {
				return getKombination(klassendaten);
			}
		}
		return null;
	}

	/**
	 * Gibt die Kombination aus Jahrgang und Parallelität einer Klasse zurück. Eine fehlende Parallelität wird als Leerstring verwendet.
	 *
	 * @param klasse   die Daten der Klasse
	 *
	 * @return die Kombination oder null, wenn die Klasse keinen Jahrgang hat
	 */
	private static String getKombination(final @NotNull KlassenStatistikGesamt klasse) {
		if (klasse.idJahrgang == null) {
			return null;
		}
		return klasse.idJahrgang + ((klasse.parallelitaet == null) ? "" : klasse.parallelitaet);
	}

}
