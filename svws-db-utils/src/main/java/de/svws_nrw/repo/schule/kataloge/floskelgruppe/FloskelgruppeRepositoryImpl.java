package de.svws_nrw.repo.schule.kataloge.floskelgruppe;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.katalog.DTOFloskelgruppen;
import de.svws_nrw.repo.RepositoryImpl;

/**
 * Diese Repository-Klasse dient dem Datenbank-Zugriff auf den Katalog der Floskelgruppen.
 */
public final class FloskelgruppeRepositoryImpl extends RepositoryImpl<DTOFloskelgruppen> implements FloskelgruppeRepository {

	/** Die Datenbankabfrage für die IDs der Floskelgruppen, die von Floskeln referenziert werden. */
	private static final String QUERY_REFERENCED_IDS = "SELECT DISTINCT f.idFloskelgruppe FROM DTOFloskeln f WHERE f.idFloskelgruppe IN :ids";

	/** Die Datenbankabfrage, ob eine Floskelgruppe mit dem Kürzel existiert (ohne Beachtung der Groß-/Kleinschreibung). */
	private static final String QUERY_KUERZEL_EXISTS = "SELECT g FROM DTOFloskelgruppen g WHERE LOWER(g.kuerzel) = LOWER(?1)";

	/** Die Datenbankabfrage, ob eine andere Floskelgruppe mit dem Kürzel existiert (ohne Beachtung der Groß-/Kleinschreibung). */
	private static final String QUERY_KUERZEL_EXISTS_EXCEPT_ID = QUERY_KUERZEL_EXISTS + " AND g.id != ?2";

	/** Die Datenbankabfrage, ob eine Floskelgruppe mit der Bezeichnung existiert (ohne Beachtung der Groß-/Kleinschreibung). */
	private static final String QUERY_BEZEICHNUNG_EXISTS = "SELECT g FROM DTOFloskelgruppen g WHERE LOWER(g.bezeichnung) = LOWER(?1)";

	/** Die Datenbankabfrage, ob eine andere Floskelgruppe mit der Bezeichnung existiert (ohne Beachtung der Groß-/Kleinschreibung). */
	private static final String QUERY_BEZEICHNUNG_EXISTS_EXCEPT_ID = QUERY_BEZEICHNUNG_EXISTS + " AND g.id != ?2";

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn   die aktuelle Datenbank-Verbindung
	 */
	public FloskelgruppeRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOFloskelgruppen.class, o -> o.id, (o, id) -> o.id = id);
	}

	@Override
	public boolean kuerzelIsAlreadyUsedCreate(final String kuerzel) {
		return conn.existsBy(QUERY_KUERZEL_EXISTS, DTOFloskelgruppen.class, kuerzel);
	}

	@Override
	public boolean kuerzelIsAlreadyUsedPatch(final String kuerzel, final long id) {
		return conn.existsBy(QUERY_KUERZEL_EXISTS_EXCEPT_ID, DTOFloskelgruppen.class, kuerzel, id);
	}

	@Override
	public boolean bezeichnungIsAlreadyUsedCreate(final String bezeichnung) {
		return conn.existsBy(QUERY_BEZEICHNUNG_EXISTS, DTOFloskelgruppen.class, bezeichnung);
	}

	@Override
	public boolean bezeichnungIsAlreadyUsedPatch(final String bezeichnung, final long id) {
		return conn.existsBy(QUERY_BEZEICHNUNG_EXISTS_EXCEPT_ID, DTOFloskelgruppen.class, bezeichnung, id);
	}

	@Override
	public Set<Long> getReferencedIds(final List<Long> idsToCheck) {
		if ((idsToCheck == null) || idsToCheck.isEmpty()) {
			return Collections.emptySet();
		}

		return new HashSet<>(conn.query(QUERY_REFERENCED_IDS, Long.class).setParameter("ids", idsToCheck).getResultList());
	}

}
