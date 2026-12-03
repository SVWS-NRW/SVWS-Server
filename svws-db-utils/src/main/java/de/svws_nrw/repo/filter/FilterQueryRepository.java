package de.svws_nrw.repo.filter;

import java.util.List;

/**
 * Interface für die Ausführung von Filterabfragen. Die Abfragen werden mit der Criteria API auf der Entity einer Domäne ausgeführt.
 */
public interface FilterQueryRepository {

	/**
	 * Liefert die IDs aller Datensätze des Schuljahresabschnitts der Filterabfrage, welche die Filterbedingungen erfüllen.
	 * Die Reihenfolge der IDs ist nicht festgelegt. Die Werte der Filterbedingungen müssen bereits typisiert und geprüft sein.
	 *
	 * @param descriptor beschreibt die Entity, auf der die Abfrage ausgeführt wird
	 * @param query die Filterabfrage
	 *
	 * @return die IDs der gefundenen Datensätze; leer, wenn keiner gefunden wird
	 */
	List<Long> findIds(FilterEntityDescriptor descriptor, FilterQuery query);
}
