package de.svws_nrw.repo.schueler.sprachenfolge;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerSprachenfolge;
import de.svws_nrw.repo.RepositoryImpl;

/**
 * Diese Repository-Klasse dient dem Datenbank-Zugriff auf die Sprachenfolge (Sprachbelegungen) der Schüler.
 */
public final class SchuelerSprachenfolgeRepositoryImpl extends RepositoryImpl<DTOSchuelerSprachenfolge> implements SchuelerSprachenfolgeRepository {

	private static final String QUERY_LIST_BY_SCHUELER_IDS = "SELECT e FROM DTOSchuelerSprachenfolge e WHERE e.Schueler_ID IN ?1";

	private static final String QUERY_LIST_BY_SCHUELER_ID_AND_SPRACHE = "SELECT e FROM DTOSchuelerSprachenfolge e WHERE e.Schueler_ID = ?1 AND e.Sprache = ?2";

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn   die aktuelle Datenbank-Verbindung
	 */
	public SchuelerSprachenfolgeRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOSchuelerSprachenfolge.class, o -> o.ID, (o, id) -> o.ID = id);
	}


	@Override
	public List<DTOSchuelerSprachenfolge> getListBySchuelerIds(final Collection<Long> idsSchueler) {
		if ((idsSchueler == null) || (idsSchueler.isEmpty())) {
			return Collections.emptyList();
		}
		return conn.queryList(DTOSchuelerSprachenfolge.QUERY_LIST_BY_SCHUELER_ID, DTOSchuelerSprachenfolge.class, idsSchueler);
	}

	@Override
	public Map<Long, List<DTOSchuelerSprachenfolge>> getMapBySchuelerIds(final Collection<Long> idsSchueler) {
		if ((idsSchueler == null) || (idsSchueler.isEmpty())) {
			return Collections.emptyMap();
		}

		return conn.queryList(QUERY_LIST_BY_SCHUELER_IDS, DTOSchuelerSprachenfolge.class, idsSchueler).stream()
				.collect(Collectors.groupingBy(belegung -> belegung.Schueler_ID));
	}

	@Override
	public List<DTOSchuelerSprachenfolge> getListBySchuelerId(final long idSchueler) {
		return conn.queryList(DTOSchuelerSprachenfolge.QUERY_BY_SCHUELER_ID, DTOSchuelerSprachenfolge.class, idSchueler);
	}

	@Override
	public List<DTOSchuelerSprachenfolge> getListBySchuelerIdAndSprache(final long idSchueler, final String sprache) {
		return conn.queryList(QUERY_LIST_BY_SCHUELER_ID_AND_SPRACHE, DTOSchuelerSprachenfolge.class, idSchueler, sprache);
	}

}
