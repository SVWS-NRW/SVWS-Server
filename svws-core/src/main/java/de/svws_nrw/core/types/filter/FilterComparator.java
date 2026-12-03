package de.svws_nrw.core.types.filter;

import jakarta.validation.constraints.NotNull;

/**
 * Die Vergleichsoperatoren, mit denen eine Filterbedingung den Wert eines Filterattributes prüft.
 * Welche Operatoren für ein Filterattribut erlaubt sind, hängt von dessen {@link FilterAttributeType} ab.
 */
public enum FilterComparator {
	/** Der Wert ist gleich dem angegebenen Wert */
	EQUALS("equals"),
	/** Der Wert ist ungleich dem angegebenen Wert */
	NOT_EQUALS("not_equals"),
	/** Der Wert ist in der Liste der angegebenen Werte enthalten */
	IN("in"),
	/** Der Wert ist nicht in der Liste der angegebenen Werte enthalten */
	NOT_IN("not_in"),
	/** Der Wert ist kleiner als der angegebene Wert */
	LESS_THAN("less_than"),
	/** Der Wert ist größer als der angegebene Wert */
	GREATER_THAN("greater_than"),
	/** Der Wert liegt zwischen den beiden angegebenen Werten, wobei die Grenzen eingeschlossen sind */
	BETWEEN("between"),
	/** Es ist kein Wert vorhanden */
	IS_NULL("is_null"),
	/** Es ist ein Wert vorhanden */
	IS_NOT_NULL("is_not_null");


	private final @NotNull String key;

	/**
	 * Erzeugt einen neuen Vergleichsoperator für die Aufzählung.
	 *
	 * @param key Ein eindeutiger Schlüssel zur Identifizierung des Enum-Eintrags
	 */
	FilterComparator(final @NotNull String key) {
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
	 * Liefert den Vergleichsoperator zu dem übergebenen Schlüssel zurück. Der Vergleich erfolgt ohne Beachtung der Groß- und Kleinschreibung.
	 *
	 * @param key der Schlüssel des Vergleichsoperators
	 *
	 * @return der Vergleichsoperator oder {@code null}, wenn es zu dem Schlüssel keinen Vergleichsoperator gibt
	 */
	public static FilterComparator getByKey(final String key) {
		for (final FilterComparator comparator : values()) {
			if (comparator.key.equalsIgnoreCase(key)) {
				return comparator;
			}
		}
		return null;
	}
}
