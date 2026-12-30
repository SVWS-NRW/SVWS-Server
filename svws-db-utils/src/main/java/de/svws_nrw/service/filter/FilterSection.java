package de.svws_nrw.service.filter;

/**
 * Die Abschnitte, unter denen Filterattribute innerhalb ihrer Kategorie stehen.
 */
public enum FilterSection {

	/** Schüler: Allgemein */
	SCHUELER_ALLGEMEIN("Allgemein"),

	/** Schüler: Statusdaten */
	SCHUELER_STATUSDATEN("Statusdaten"),

	/** Schüler: Wohnort und Kontaktdaten */
	SCHUELER_WOHNORT_UND_KONTAKTDATEN("Wohnort und Kontaktdaten");

	private final String label;

	FilterSection(final String label) {
		this.label = label;
	}

	/**
	 * Liefert den Anzeigenamen des Abschnitts zurück. Er muss nur innerhalb einer Domäne eindeutig sein.
	 *
	 * @return Anzeigename des Abschnitts
	 */
	public String getLabel() {
		return label;
	}

}
