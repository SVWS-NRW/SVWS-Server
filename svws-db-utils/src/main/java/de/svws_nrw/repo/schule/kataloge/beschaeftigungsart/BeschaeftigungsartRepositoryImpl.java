package de.svws_nrw.repo.schule.kataloge.beschaeftigungsart;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.berufskolleg.DTOBeschaeftigungsart;
import de.svws_nrw.repo.RepositoryImpl;

/**
 * Diese Repository-Klasse dient dem Datenbank-Zugriff auf die Daten zu dem Katalog der Beschäftigungsarten.
 */
public final class BeschaeftigungsartRepositoryImpl extends RepositoryImpl<DTOBeschaeftigungsart> implements BeschaeftigungsartRepository {

	/** Die Datenbankabfrage für die IDs der Beschäftigungsarten, die von Schülerbetrieben referenziert werden. */
	private static final String QUERY_REFERENCED_IDS = "SELECT DISTINCT a.idBeschaeftigungsart FROM DTOSchuelerBetrieb a WHERE a.idBeschaeftigungsart IN :ids";

	/** Die Datenbankabfrage, ob eine Beschäftigungsart mit der Bezeichnung existiert (ohne Beachtung der Groß-/Kleinschreibung). */
	private static final String QUERY_BEZEICHNUNG_EXISTS = "SELECT b FROM DTOBeschaeftigungsart b WHERE LOWER(b.bezeichnung) = LOWER(?1)";

	/** Die Datenbankabfrage, ob eine andere Beschäftigungsart mit der Bezeichnung existiert (ohne Beachtung der Groß-/Kleinschreibung). */
	private static final String QUERY_BEZEICHNUNG_EXISTS_EXCEPT_ID = QUERY_BEZEICHNUNG_EXISTS + " AND b.id != ?2";

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn   die aktuelle Datenbank-Verbindung
	 */
	public BeschaeftigungsartRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOBeschaeftigungsart.class, o -> o.id, (o, id) -> o.id = id);
	}

	@Override
	public boolean bezeichnungIsAlreadyUsedCreate(final String bezeichnung) {
		return conn.existsBy(QUERY_BEZEICHNUNG_EXISTS, DTOBeschaeftigungsart.class, bezeichnung);
	}

	@Override
	public boolean bezeichnungIsAlreadyUsedPatch(final String bezeichnung, final long id) {
		return conn.existsBy(QUERY_BEZEICHNUNG_EXISTS_EXCEPT_ID, DTOBeschaeftigungsart.class, bezeichnung, id);
	}

	@Override
	public Set<Long> getReferencedIds(final List<Long> idsToCheck) {
		if ((idsToCheck == null) || idsToCheck.isEmpty()) {
			return Collections.emptySet();
		}

		final List<Long> results = this.conn.query(QUERY_REFERENCED_IDS, Long.class)
				.setParameter("ids", idsToCheck)
				.getResultList();
		return new HashSet<>(results);
	}

}
