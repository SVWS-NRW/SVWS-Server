package de.svws_nrw.core.types.filter;

import jakarta.validation.constraints.NotNull;

/**
 * Die logischen Verknüpfungen, mit denen eine Filtergruppe ihre Bedingungen und Untergruppen zusammenfasst.
 */
public enum FilterLogicalOperator {
	/** Alle Bedingungen und Untergruppen müssen erfüllt sein */
	AND("and"),
	/** Mindestens eine Bedingung oder Untergruppe muss erfüllt sein */
	OR("or");


	private final @NotNull String key;

	/**
	 * Erzeugt eine neue Verknüpfung für die Aufzählung.
	 *
	 * @param key Ein eindeutiger Schlüssel zur Identifizierung des Enum-Eintrags
	 */
	FilterLogicalOperator(final @NotNull String key) {
		this.key = key;
	}

	/**
	 * Liefert den Schlüssel zurück.
	 *
	 * @return Schlüssel
	 */
	public @NotNull String getKey() {
		return this.key;
	}

	/**
	 * Liefert die Verknüpfung zu dem übergebenen Schlüssel zurück. Der Vergleich erfolgt ohne Beachtung der Groß- und Kleinschreibung.
	 *
	 * @param key der Schlüssel der Verknüpfung
	 *
	 * @return die Verknüpfung oder {@code null}, wenn es zu dem Schlüssel keine Verknüpfung gibt
	 */
	public static FilterLogicalOperator getByKey(final String key) {
		for (final FilterLogicalOperator operator : values()) {
			if (operator.key.equalsIgnoreCase(key)) {
				return operator;
			}
		}
		return null;
	}
}
