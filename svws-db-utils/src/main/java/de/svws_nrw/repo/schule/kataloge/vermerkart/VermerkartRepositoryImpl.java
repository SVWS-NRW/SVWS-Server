package de.svws_nrw.repo.schule.kataloge.vermerkart;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.katalog.DTOVermerkArt;
import de.svws_nrw.repo.RepositoryImpl;

/**
 * Diese Repository-Klasse dient dem Datenbank-Zugriff auf die Daten zu dem Katalog der Vermerkarten.
 */
public final class VermerkartRepositoryImpl extends RepositoryImpl<DTOVermerkArt> implements VermerkartRepository {

	/** Die Datenbankabfrage für die IDs der Vermerkarten, die von Schülervermerken referenziert werden. */
	private static final String QUERY_REFERENCED_IDS = "SELECT DISTINCT a.VermerkArt_ID FROM DTOSchuelerVermerke a WHERE a.VermerkArt_ID IN :ids";

	/** Die Datenbankabfrage, ob eine Vermerkart mit der Bezeichnung existiert (ohne Beachtung der Groß-/Kleinschreibung). */
	private static final String QUERY_BEZEICHNUNG_EXISTS = "SELECT v FROM DTOVermerkArt v WHERE LOWER(v.bezeichnung) = LOWER(?1)";

	/** Die Datenbankabfrage, ob eine andere Vermerkart mit der Bezeichnung existiert (ohne Beachtung der Groß-/Kleinschreibung). */
	private static final String QUERY_BEZEICHNUNG_EXISTS_EXCEPT_ID = QUERY_BEZEICHNUNG_EXISTS + " AND v.id != ?2";

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn die aktuelle Datenbank-Verbindung
	 */
	public VermerkartRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOVermerkArt.class, o -> o.id, (o, id) -> o.id = id);
	}

	@Override
	public boolean bezeichnungIsAlreadyUsedCreate(final String bezeichnung) {
		return conn.existsBy(QUERY_BEZEICHNUNG_EXISTS, DTOVermerkArt.class, bezeichnung);
	}

	@Override
	public boolean bezeichnungIsAlreadyUsedPatch(final String bezeichnung, final long id) {
		return this.conn.existsBy(QUERY_BEZEICHNUNG_EXISTS_EXCEPT_ID, DTOVermerkArt.class, bezeichnung, id);
	}

	@Override
	public Set<Long> getReferencedIds(final List<Long> idsToCheck) {
		if ((idsToCheck == null) || idsToCheck.isEmpty()) {
			return Collections.emptySet();
		}

		return new HashSet<>(conn.query(QUERY_REFERENCED_IDS, Long.class).setParameter("ids", idsToCheck).getResultList());
	}

}
