package de.svws_nrw.service.filter;

import java.util.Objects;
import java.util.Optional;

import de.svws_nrw.core.types.filter.FilterComparator;

/**
 * Die Regeln, wie viele Vergleichswerte eine Filterbedingung je {@link FilterComparator} haben muss.
 */
final class FilterValueCountRules {

	private FilterValueCountRules() {
	}

	/**
	 * Prüft, ob die Anzahl der Vergleichswerte zum Komparator passt.
	 *
	 * @param comparator der Vergleichsoperator
	 * @param count die Anzahl der angegebenen Vergleichswerte
	 *
	 * @return die Beschreibung der Regelverletzung oder {@link Optional#empty()}, wenn die Anzahl passt
	 *
	 * @throws NullPointerException wenn der Komparator {@code null} ist
	 */
	static Optional<String> findViolation(final FilterComparator comparator, final int count) {
		Objects.requireNonNull(comparator, "Der Komparator darf nicht null sein.");

		return switch (comparator) {
			case EQUALS, NOT_EQUALS, LESS_THAN, GREATER_THAN -> checkCount(comparator, count, count == 1, "genau einen Wert");
			case IN, NOT_IN -> checkCount(comparator, count, count >= 1, "mindestens einen Wert");
			case BETWEEN -> checkCount(comparator, count, count == 2, "genau zwei Werte");
			case IS_NULL, IS_NOT_NULL -> checkCount(comparator, count, count == 0, "keine Werte");
		};
	}

	private static Optional<String> checkCount(final FilterComparator comparator, final int count, final boolean valid, final String expectation) {
		if (valid) {
			return Optional.empty();
		}

		return Optional.of("Der Komparator %s erwartet %s, es wurden aber %d angegeben.".formatted(comparator.getKey(), expectation, count));
	}
}
