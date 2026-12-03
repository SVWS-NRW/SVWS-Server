package de.svws_nrw.repo.filter;

import java.util.Objects;

/**
 * Beschreibt die Entity, auf der die Filterabfragen einer Domäne ausgeführt werden.
 *
 * <p>Die Zugehörigkeit zu einem Schuljahresabschnitt wird über eine eigene Entity ermittelt (siehe
 * {@link FilterSchuljahresabschnittRelation}). Hat die Entity einen Löschvermerk, werden Datensätze mit gesetztem Löschvermerk bei
 * jeder Filterabfrage ausgeschlossen.</p>
 *
 * @param entityClass die Entity-Klasse, die als Wurzel der Abfrage dient
 * @param idProperty Name des Properties mit der ID, die als Ergebnis der Abfrage geliefert wird
 * @param schuljahresabschnittRelation die Zuordnung der Datensätze zu den Schuljahresabschnitten
 * @param loeschvermerkProperty Name des Boolean-Properties mit dem Löschvermerk oder {@code null}, wenn die Entity keinen Löschvermerk hat
 */
public record FilterEntityDescriptor(
		Class<?> entityClass,
		String idProperty,
		FilterSchuljahresabschnittRelation schuljahresabschnittRelation,
		String loeschvermerkProperty) {

	/**
	 * Erzeugt einen neuen Descriptor.
	 *
	 * @param entityClass die Entity-Klasse, die als Wurzel der Abfrage dient
	 * @param idProperty Name des Properties mit der ID, die als Ergebnis der Abfrage geliefert wird
	 * @param schuljahresabschnittRelation die Zuordnung der Datensätze zu den Schuljahresabschnitten
	 * @param loeschvermerkProperty Name des Boolean-Properties mit dem Löschvermerk oder {@code null}, wenn die Entity keinen Löschvermerk hat
	 *
	 * @throws NullPointerException wenn einer der Parameter außer dem Löschvermerk {@code null} ist
	 * @throws IllegalArgumentException wenn eine der Property-Angaben leer ist
	 */
	public FilterEntityDescriptor {
		Objects.requireNonNull(entityClass, "Die Entity-Klasse darf nicht null sein.");
		Objects.requireNonNull(idProperty, "Die ID-Property darf nicht null sein.");
		Objects.requireNonNull(schuljahresabschnittRelation, "Die Zuordnung zu den Schuljahresabschnitten darf nicht null sein.");
		if (idProperty.isBlank()) {
			throw new IllegalArgumentException("Die ID-Property darf nicht leer sein.");
		}
		if ((loeschvermerkProperty != null) && loeschvermerkProperty.isBlank()) {
			throw new IllegalArgumentException("Die Löschvermerk-Property darf nicht leer sein.");
		}
	}

	/**
	 * Erzeugt einen neuen Descriptor für eine Entity ohne Löschvermerk.
	 *
	 * @param entityClass die Entity-Klasse, die als Wurzel der Abfrage dient
	 * @param idProperty Name des Properties mit der ID, die als Ergebnis der Abfrage geliefert wird
	 * @param schuljahresabschnittRelation die Zuordnung der Datensätze zu den Schuljahresabschnitten
	 *
	 * @throws NullPointerException wenn einer der Parameter {@code null} ist
	 * @throws IllegalArgumentException wenn die ID-Property leer ist
	 */
	public FilterEntityDescriptor(final Class<?> entityClass, final String idProperty, final FilterSchuljahresabschnittRelation schuljahresabschnittRelation) {
		this(entityClass, idProperty, schuljahresabschnittRelation, null);
	}

	/**
	 * Gibt an, ob die Entity einen Löschvermerk hat, nach dem Filterabfragen Datensätze ausschließen.
	 *
	 * @return {@code true}, wenn eine Löschvermerk-Property gesetzt ist, sonst {@code false}
	 */
	public boolean hasLoeschvermerk() {
		return loeschvermerkProperty != null;
	}
}
