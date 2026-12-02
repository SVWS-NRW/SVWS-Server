package de.svws_nrw.repo.schule.kataloge.betriebsart;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.katalog.DTOBetriebsart;
import de.svws_nrw.repo.RepositoryImpl;

/**
 * Diese Repository-Klasse dient dem Datenbank-Zugriff auf die Daten zu dem Katalog der Betriebsarten.
 */
public final class BetriebsartRepositoryImpl extends RepositoryImpl<DTOBetriebsart> implements BetriebsartRepository {

	/** Die Datenbankabfrage für die IDs der Betriebsarten, die von Betrieben referenziert werden. */
	private static final String QUERY_REFERENCED_IDS = "SELECT DISTINCT a.adressArt FROM DTOBetrieb a WHERE a.adressArt IN :ids";

	/** Die Datenbankabfrage, ob eine Betriebsart mit der Bezeichnung existiert (ohne Beachtung der Groß-/Kleinschreibung). */
	private static final String QUERY_BEZEICHNUNG_EXISTS = "SELECT h FROM DTOBetriebsart h WHERE LOWER(h.bezeichnung) = LOWER(?1)";

	/** Die Datenbankabfrage, ob eine andere Betriebsart mit der Bezeichnung existiert (ohne Beachtung der Groß-/Kleinschreibung). */
	private static final String QUERY_BEZEICHNUNG_EXISTS_EXCEPT_ID = QUERY_BEZEICHNUNG_EXISTS + " AND h.id != ?2";

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn die aktuelle Datenbank-Verbindung
	 */
	public BetriebsartRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOBetriebsart.class, o -> o.id, (o, id) -> o.id = id);
	}

	@Override
	public boolean bezeichnungIsAlreadyUsedCreate(final String bezeichnung) {
		return conn.existsBy(QUERY_BEZEICHNUNG_EXISTS, DTOBetriebsart.class, bezeichnung);
	}

	@Override
	public boolean bezeichnungIsAlreadyUsedPatch(final String bezeichnung, final long id) {
		return conn.existsBy(QUERY_BEZEICHNUNG_EXISTS_EXCEPT_ID, DTOBetriebsart.class, bezeichnung, id);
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
