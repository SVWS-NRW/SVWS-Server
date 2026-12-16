package de.svws_nrw.repo.schueler;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import de.svws_nrw.asd.types.schueler.SchuelerStatus;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.repo.RepositoryImpl;

/**
 * Diese Repository-Klasse dient dem Datenbank-Zugriff auf Schülerdaten.
 */
public final class SchuelerRepositoryImpl extends RepositoryImpl<DTOSchueler> implements SchuelerRepository {

	/**
	 * Die Abfrage der Schüler anhand von Nachname, vollständigem Vornamen und Geburtsdatum. Der vollständige Vorname
	 * ist das Feld mit allen Vornamen, sofern es gesetzt ist, andernfalls der Vorname.
	 */
	private static final String QUERY_BY_NACHNAME_ALLE_VORNAMEN_GEBURTSDATUM = "SELECT e FROM DTOSchueler e WHERE LOWER(TRIM(e.Nachname)) = ?1 "
			+ "AND (LOWER(TRIM(e.AlleVornamen)) = ?2 OR ((e.AlleVornamen IS NULL OR TRIM(e.AlleVornamen) = '') AND LOWER(TRIM(e.Vorname)) = ?2)) "
			+ "AND e.Geburtsdatum = ?3";

	private static final String QUERY_LIST_AKTIVE_BY_SCHULJAHRESABSCHNITT =
			"SELECT e FROM DTOSchueler e WHERE e.Schuljahresabschnitts_ID = ?1 AND e.idStatus = ?2 AND e.hatLoeschvermerk = ?3";
	private static final String QUERY_LIST_BY_STATUS_AND_SCHULJAHRESABSCHNITT =
			"SELECT e FROM DTOSchueler e WHERE e.Schuljahresabschnitts_ID = ?1 AND e.idStatus IN ?2 AND e.hatLoeschvermerk = ?3";
	private static final String QUERY_LIST_BY_STATUS_AND_SCHULJAHRESABSCHNITTE =
			"SELECT e FROM DTOSchueler e WHERE e.Schuljahresabschnitts_ID IN ?1 AND e.idStatus IN ?2 AND e.hatLoeschvermerk = ?3";
	private static final String QUERY_LIST_NICHT_GELOESCHT =
			"SELECT e FROM DTOSchueler e WHERE (e.hatLoeschvermerk IS NULL OR e.hatLoeschvermerk = false)";
	private static final String QUERY_LIST_NICHT_GELOESCHT_NUR_AKTIVE = QUERY_LIST_NICHT_GELOESCHT + " AND e.idStatus = ?1";
	private static final String QUERY_ALL_IDS = "SELECT e.ID FROM DTOSchueler e ORDER BY e.ID";

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn   die aktuelle Datenbank-Verbindung
	 */
	public SchuelerRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOSchueler.class, o -> o.ID, (o, id) -> o.ID = id);
	}

	@Override
	public List<DTOSchueler> getListAktiveBySchuljahresabschnitt(final long idSchuljahresabschnitt) {
		return conn.queryList(QUERY_LIST_AKTIVE_BY_SCHULJAHRESABSCHNITT,
				DTOSchueler.class, idSchuljahresabschnitt, SchuelerStatus.AKTIV.historie().getLast().id, false);
	}

	@Override
	public Map<Long, DTOSchueler> getMapAktiveBySchuljahresabschnitt(final long idSchuljahresabschnitt) {
		return getListAktiveBySchuljahresabschnitt(idSchuljahresabschnitt).stream()
				.collect(Collectors.toMap(s -> s.ID, s -> s));
	}

	@Override
	public List<DTOSchueler> getListByStatusAndSchuljahresabschnitt(final long idSchuljahresabschnitt, final Collection<Long> status) {
		if (status.isEmpty()) {
			return Collections.emptyList();
		}
		return conn.queryList(QUERY_LIST_BY_STATUS_AND_SCHULJAHRESABSCHNITT,
				DTOSchueler.class, idSchuljahresabschnitt, status, false);
	}

	@Override
	public Map<Long, DTOSchueler> getMapByStatusAndSchuljahresabschnitt(final long idSchuljahresabschnitt, final Collection<Long> status) {
		return getListByStatusAndSchuljahresabschnitt(idSchuljahresabschnitt, status).stream()
				.collect(Collectors.toMap(s -> s.ID, s -> s));
	}

	@Override
	public List<DTOSchueler> getListByStatusAndSchuljahresabschnitte(final Collection<Long> idsSchuljahresabschnitte, final Collection<Long> status) {
		if (status.isEmpty() || idsSchuljahresabschnitte.isEmpty()) {
			return Collections.emptyList();
		}
		return conn.queryList(QUERY_LIST_BY_STATUS_AND_SCHULJAHRESABSCHNITTE,
				DTOSchueler.class, idsSchuljahresabschnitte, status, false);
	}

	@Override
	public Map<Long, DTOSchueler> getMapByStatusAndSchuljahresabschnitte(final Collection<Long> idsSchuljahresabschnitte, final Collection<Long> status) {
		return getListByStatusAndSchuljahresabschnitte(idsSchuljahresabschnitte, status).stream()
				.collect(Collectors.toMap(s -> s.ID, s -> s));
	}

	@Override
	public List<DTOSchueler> getListNichtGeloescht(final boolean nurAktive) {
		if (nurAktive) {
			return conn.queryList(QUERY_LIST_NICHT_GELOESCHT_NUR_AKTIVE, DTOSchueler.class, SchuelerStatus.AKTIV.historie().getLast().id);
		}
		return conn.queryList(QUERY_LIST_NICHT_GELOESCHT, DTOSchueler.class);
	}

	@Override
	public List<Long> getAllIds() {
		return conn.queryList(QUERY_ALL_IDS, Long.class);
	}

	@Override
	public boolean existsById(final Long idSchueler) {
		return conn.existsBy(DTOSchueler.QUERY_BY_ID, DTOSchueler.class, idSchueler);
	}

	@Override
	public Set<Long> existsByIdsWithoutLoeschvermerk(final Collection<Long> ids) {
		if ((ids == null) || ids.isEmpty()) {
			return Collections.emptySet();
		}
		return new HashSet<>(conn.queryList("SELECT e.ID FROM DTOSchueler e WHERE e.ID IN ?1 AND (e.hatLoeschvermerk IS NULL OR e.hatLoeschvermerk = false)",
				Long.class, ids));
	}

	@Override
	public List<DTOSchueler> findByNachnameAndVornamenAndGeburtsdatum(final String nachname, final String alleVornamen, final String geburtsdatum) {
		if (!hasAllSearchCriteria(nachname, alleVornamen, geburtsdatum)) {
			return Collections.emptyList();
		}
		return conn.queryList(QUERY_BY_NACHNAME_ALLE_VORNAMEN_GEBURTSDATUM, DTOSchueler.class,
				nachname.strip().toLowerCase(Locale.ROOT), alleVornamen.strip().toLowerCase(Locale.ROOT), geburtsdatum);
	}

	private static boolean hasAllSearchCriteria(final String nachname, final String alleVornamen, final String geburtsdatum) {
		return isNotBlank(nachname) && isNotBlank(alleVornamen) && (geburtsdatum != null);
	}

	private static boolean isNotBlank(final String text) {
		return (text != null) && !text.isBlank();
	}

}
