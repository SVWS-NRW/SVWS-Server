package de.svws_nrw.repo.filter;

import java.util.Objects;

/**
 * Eine Filterabfrage im internen Filtermodell. Das Modell ist ausschließlich für die Ausführung von Filterabfragen im Repository vorgesehen.
 *
 * @param idSchuljahresabschnitt die ID des Schuljahresabschnitts, auf den sich die Abfrage bezieht
 * @param root die Wurzelgruppe der Filterbedingungen
 */
public record FilterQuery(long idSchuljahresabschnitt, FilterGroupNode root) {

	/**
	 * Erzeugt eine neue Filterabfrage.
	 *
	 * @param idSchuljahresabschnitt die ID des Schuljahresabschnitts, auf den sich die Abfrage bezieht
	 * @param root die Wurzelgruppe der Filterbedingungen
	 *
	 * @throws NullPointerException wenn die Wurzelgruppe {@code null} ist
	 */
	public FilterQuery {
		Objects.requireNonNull(root, "Die Wurzelgruppe darf nicht null sein.");
	}
}
