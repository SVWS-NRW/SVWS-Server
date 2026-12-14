package de.svws_nrw.repo.schule.kataloge.kindergarten;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.grundschule.DTOKindergarten;
import de.svws_nrw.repo.RepositoryImpl;

/**
 * Die Implementierung des Repositories für den Katalog der Kindergärten.
 */
public final class KindergartenRepositoryImpl extends RepositoryImpl<DTOKindergarten> implements KindergartenRepository {

	private static final String QUERY_REFERENCED_IDS =
			"SELECT DISTINCT s.Kindergarten_ID FROM DTOSchueler s WHERE s.Kindergarten_ID IN :ids";

	private static final String QUERY_BEZEICHNUNG_EXISTS =
			"SELECT e FROM DTOKindergarten e WHERE LOWER(e.bezeichnung) = LOWER(?1)";

	private static final String QUERY_BEZEICHNUNG_EXISTS_EXCEPT_ID = QUERY_BEZEICHNUNG_EXISTS + " AND e.id <> ?2";

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn   die aktuelle Datenbank-Verbindung
	 */
	public KindergartenRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOKindergarten.class, e -> e.id, (e, id) -> e.id = id);
	}

	@Override
	public Set<Long> getReferencedIds(final List<Long> idsToCheck) {
		if ((idsToCheck == null) || idsToCheck.isEmpty()) {
			return Collections.emptySet();
		}

		return new HashSet<>(conn.query(QUERY_REFERENCED_IDS, Long.class)
				.setParameter("ids", idsToCheck)
				.getResultList());
	}

	@Override
	public boolean bezeichnungIsAlreadyUsedCreate(final String bezeichnung) {
		return conn.existsBy(QUERY_BEZEICHNUNG_EXISTS, DTOKindergarten.class, bezeichnung);
	}

	@Override
	public boolean bezeichnungIsAlreadyUsedPatch(final String bezeichnung, final long id) {
		return conn.existsBy(QUERY_BEZEICHNUNG_EXISTS_EXCEPT_ID, DTOKindergarten.class, bezeichnung, id);
	}

}
