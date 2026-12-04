package de.svws_nrw.repo.schule.kataloge.entlassgrund;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schueler.DTOEntlassarten;
import de.svws_nrw.repo.RepositoryImpl;

/**
 * Diese Repository-Klasse dient dem Datenbank-Zugriff auf die Daten zu dem Katalog der Entlassgründe.
 */
public final class EntlassgrundRepositoryImpl extends RepositoryImpl<DTOEntlassarten> implements EntlassgrundRepository {

	/** Die Datenbankabfrage für die IDs der Entlassgründe, deren Bezeichnung bei Schülern eingetragen ist. */
	private static final String QUERY_REFERENCED_IDS = "SELECT DISTINCT e.id FROM DTOEntlassarten e, DTOSchueler s "
			+ "WHERE e.id IN :ids AND (s.Entlassgrund = e.bezeichnung OR s.LSEntlassgrund = e.bezeichnung)";

	/** Die Datenbankabfrage, ob ein Entlassgrund mit der Bezeichnung existiert (ohne Beachtung der Groß-/Kleinschreibung). */
	private static final String QUERY_BEZEICHNUNG_EXISTS = "SELECT e FROM DTOEntlassarten e WHERE LOWER(e.bezeichnung) = LOWER(?1)";

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn die aktuelle Datenbank-Verbindung
	 */
	public EntlassgrundRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOEntlassarten.class, o -> o.id, (o, id) -> o.id = id);
	}

	@Override
	public boolean bezeichnungIsAlreadyUsedCreate(final String bezeichnung) {
		return conn.existsBy(QUERY_BEZEICHNUNG_EXISTS, DTOEntlassarten.class, bezeichnung);
	}

	@Override
	public List<DTOEntlassarten> getListByBezeichnung(final String bezeichnung) {
		return conn.queryList(DTOEntlassarten.QUERY_BY_BEZEICHNUNG, DTOEntlassarten.class, bezeichnung);
	}

	@Override
	public Set<Long> getReferencedIds(final List<Long> idsToCheck) {
		if ((idsToCheck == null) || idsToCheck.isEmpty()) {
			return Collections.emptySet();
		}

		return new HashSet<>(this.conn.query(QUERY_REFERENCED_IDS, Long.class)
				.setParameter("ids", idsToCheck)
				.getResultList());
	}

}
