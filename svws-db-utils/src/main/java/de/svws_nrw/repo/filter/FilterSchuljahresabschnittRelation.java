package de.svws_nrw.repo.filter;

import java.util.Objects;

/**
 * Beschreibt, über welche Entity die Zugehörigkeit eines Datensatzes zu einem Schuljahresabschnitt ermittelt wird.
 *
 * <p>Ein Datensatz gehört zu einem Schuljahresabschnitt, wenn in der Entity mindestens ein Eintrag existiert, der über die
 * Referenz-Property auf die ID des Datensatzes verweist und in der Schuljahresabschnitt-Property die ID des Abschnitts enthält.
 * Bei Schülern sind das z. B. die Lernabschnittsdaten.</p>
 *
 * @param entityClass die Entity-Klasse, in der die Zuordnung zu den Schuljahresabschnitten gespeichert ist
 * @param referenceProperty Name des Properties, das auf die ID des gefilterten Datensatzes verweist
 * @param schuljahresabschnittProperty Name des Properties mit der ID des Schuljahresabschnitts
 */
public record FilterSchuljahresabschnittRelation(Class<?> entityClass, String referenceProperty, String schuljahresabschnittProperty) {

	/**
	 * Erzeugt eine neue Zuordnung.
	 *
	 * @param entityClass die Entity-Klasse, in der die Zuordnung zu den Schuljahresabschnitten gespeichert ist
	 * @param referenceProperty Name des Properties, das auf die ID des gefilterten Datensatzes verweist
	 * @param schuljahresabschnittProperty Name des Properties mit der ID des Schuljahresabschnitts
	 *
	 * @throws NullPointerException wenn einer der Parameter {@code null} ist
	 * @throws IllegalArgumentException wenn eine der Property-Angaben leer ist
	 */
	public FilterSchuljahresabschnittRelation {
		Objects.requireNonNull(entityClass, "Die Entity-Klasse der Abschnittszuordnung darf nicht null sein.");
		Objects.requireNonNull(referenceProperty, "Die Referenz-Property darf nicht null sein.");
		Objects.requireNonNull(schuljahresabschnittProperty, "Die Schuljahresabschnitt-Property darf nicht null sein.");
		if (referenceProperty.isBlank()) {
			throw new IllegalArgumentException("Die Referenz-Property darf nicht leer sein.");
		}
		if (schuljahresabschnittProperty.isBlank()) {
			throw new IllegalArgumentException("Die Schuljahresabschnitt-Property darf nicht leer sein.");
		}
	}
}
