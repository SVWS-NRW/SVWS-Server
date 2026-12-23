package de.svws_nrw.repo.schueler.lernabschnitt;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.repo.RepositoryImpl;

/**
 * Diese Repository-Klasse dient dem Datenbank-Zugriff auf die Lernabschnittsdaten von Schülern.
 */
public final class SchuelerLernabschnittRepositoryImpl extends RepositoryImpl<DTOSchuelerLernabschnittsdaten> implements SchuelerLernabschnittRepository {

	/** Die Query für die aktuellen Lernabschnitte (WechselNr = 0) zu den Klassen-IDs */
	private static final String QUERY_LIST_AKTUELL_BY_KLASSEN_IDS =
			"SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Klassen_ID IN ?1 AND e.WechselNr = 0";

	/** Die Query für die Anzahl der nicht gelöschten Schüler je Klasse über die aktuellen Lernabschnitte (WechselNr = 0) zu den Klassen-IDs */
	private static final String QUERY_ANZAHL_NICHT_GELOESCHT_AKTUELL_BY_KLASSEN_IDS =
			"SELECT l.Klassen_ID, COUNT(DISTINCT l.Schueler_ID) FROM DTOSchuelerLernabschnittsdaten l, DTOSchueler s "
					+ "WHERE l.Klassen_ID IN ?1 AND l.WechselNr = 0 AND s.ID = l.Schueler_ID "
					+ "AND (s.hatLoeschvermerk IS NULL OR s.hatLoeschvermerk = false) GROUP BY l.Klassen_ID";

	private static final String QUERY_LIST_BY_KLASSE_AND_SCHULJAHRESABSCHNITT =
			"SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Klassen_ID = ?1 AND e.Schuljahresabschnitts_ID = ?2";

	private static final String QUERY_LIST_BY_SCHUELER_AND_SCHULJAHRESABSCHNITT =
			"SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Schueler_ID = ?1 AND e.Schuljahresabschnitts_ID = ?2 ORDER BY e.ID";

	private static final String QUERY_LIST_BY_SCHUELER_IDS =
			"SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Schueler_ID IN ?1";

	private static final String QUERY_LIST_BY_SCHUELER_IDS_SORTIERT =
			"SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Schueler_ID IN ?1 "
					+ "ORDER BY e.Schueler_ID, e.Schuljahresabschnitts_ID, e.WechselNr";

	private static final String QUERY_LIST_BY_SCHUELER_IDS_AND_WECHSELNR_AND_SCHULJAHRESABSCHNITT =
			"SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Schueler_ID IN ?1 AND e.WechselNr = ?2 AND e.Schuljahresabschnitts_ID = ?3";

	private static final String QUERY_LIST_BY_SCHUELER_IDS_AND_WECHSELNR =
			"SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Schueler_ID IN ?1 AND e.WechselNr = ?2";

	/** Die Query für den Lernabschnitt eines Schülers mit einer Wechsel-Nummer im aktuellen Schuljahresabschnitt des Schülers */
	private static final String QUERY_LIST_AKTUELLER_ABSCHNITT_BY_SCHUELER_ID =
			"SELECT e FROM DTOSchuelerLernabschnittsdaten e JOIN DTOSchueler s WHERE s.ID = e.Schueler_ID AND s.Schuljahresabschnitts_ID = e.Schuljahresabschnitts_ID "
					+ "AND e.Schueler_ID = ?1 AND e.WechselNr = ?2";

	/** Die Query für die Lernabschnitte zu den Schüler-IDs mit einer Wechsel-Nummer im aktuellen Schuljahresabschnitt der Schüler */
	private static final String QUERY_LIST_AKTUELLER_ABSCHNITT_BY_SCHUELER_IDS = """
			SELECT e FROM DTOSchuelerLernabschnittsdaten e JOIN DTOSchueler s WHERE s.ID = e.Schueler_ID
			  AND s.Schuljahresabschnitts_ID = e.Schuljahresabschnitts_ID AND e.Schueler_ID IN ?1 AND e.WechselNr = ?2
			""";

	private static final String QUERY_LIST_GOST_BY_SCHUELER_IDS =
			"SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Schueler_ID IN ?1 AND e.WechselNr = ?2 AND e.ASDJahrgang IN ?3 AND e.SemesterWertung = ?4";

	/** Die Query für die gewerteten aktuellen Lernabschnitte (WechselNr = 0) eines Schülers in einem ASD-Jahrgang */
	private static final String QUERY_LIST_GEWERTET_AKTUELL_BY_SCHUELER_AND_ASDJAHRGANG =
			"SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Schueler_ID = ?1 AND e.ASDJahrgang = ?2 AND e.SemesterWertung = true AND e.WechselNr = 0";

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn   die aktuelle Datenbank-Verbindung
	 */
	public SchuelerLernabschnittRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOSchuelerLernabschnittsdaten.class, o -> o.ID, (o, id) -> o.ID = id);
	}

	@Override
	public boolean existsById(final long idLernabschnitt) {
		return conn.existsBy(DTOSchuelerLernabschnittsdaten.QUERY_BY_ID, DTOSchuelerLernabschnittsdaten.class, idLernabschnitt);
	}

	@Override
	public List<DTOSchuelerLernabschnittsdaten> findListByKlasseAndSchuljahresabschnitt(final long idKlasse,
			final long idSchuljahresabschnitt) {
		return conn.queryList(QUERY_LIST_BY_KLASSE_AND_SCHULJAHRESABSCHNITT,
				DTOSchuelerLernabschnittsdaten.class, idKlasse, idSchuljahresabschnitt);
	}

	@Override
	public List<DTOSchuelerLernabschnittsdaten> findListBySchuelerAndSchuljahresabschnitt(final long idSchueler,
			final long idSchuljahresabschnitt) {
		return conn.queryList(QUERY_LIST_BY_SCHUELER_AND_SCHULJAHRESABSCHNITT,
				DTOSchuelerLernabschnittsdaten.class, idSchueler, idSchuljahresabschnitt);
	}

	/** {@inheritDoc} */
	@Override
	public List<DTOSchuelerLernabschnittsdaten> findListBySchuljahresabschnitt(final long idSchuljahresabschnitt) {
		return conn.queryList(DTOSchuelerLernabschnittsdaten.QUERY_BY_SCHULJAHRESABSCHNITTS_ID,
				DTOSchuelerLernabschnittsdaten.class, idSchuljahresabschnitt);
	}

	@Override
	public List<DTOSchuelerLernabschnittsdaten> findListBySchuelerIDs(final Collection<Long> idsSchueler) {
		if ((idsSchueler == null) || idsSchueler.isEmpty()) {
			return Collections.emptyList();
		}
		return conn.queryList(QUERY_LIST_BY_SCHUELER_IDS_SORTIERT,
				DTOSchuelerLernabschnittsdaten.class, idsSchueler);
	}

	@Override
	public Map<Long, List<Long>> getMapKlassenSchueler(final Collection<Long> idsKlassen) {
		if ((idsKlassen == null) || (idsKlassen.isEmpty())) {
			return Collections.emptyMap();
		}
		final var listAbschnitte = conn.queryList(DTOSchuelerLernabschnittsdaten.QUERY_LIST_BY_KLASSEN_ID, DTOSchuelerLernabschnittsdaten.class, idsKlassen);
		return groupSchuelerByKlasse(listAbschnitte);
	}

	@Override
	public Map<Long, List<Long>> getMapKlassenSchuelerAktuell(final Collection<Long> idsKlassen) {
		if ((idsKlassen == null) || (idsKlassen.isEmpty())) {
			return Collections.emptyMap();
		}
		final var listAbschnitte = conn.queryList(QUERY_LIST_AKTUELL_BY_KLASSEN_IDS, DTOSchuelerLernabschnittsdaten.class, idsKlassen);
		return groupSchuelerByKlasse(listAbschnitte);
	}

	@Override
	public List<DTOSchuelerLernabschnittsdaten> findListAktuellByKlassen(final Collection<Long> idsKlassen) {
		if ((idsKlassen == null) || (idsKlassen.isEmpty())) {
			return Collections.emptyList();
		}
		return conn.queryList(QUERY_LIST_AKTUELL_BY_KLASSEN_IDS, DTOSchuelerLernabschnittsdaten.class, idsKlassen);
	}

	@Override
	public List<DTOSchuelerLernabschnittsdaten> findListAktuellNichtGeloeschtByKlassen(final Collection<Long> idsKlassen, final long idSchuljahresabschnitt) {
		if ((idsKlassen == null) || (idsKlassen.isEmpty())) {
			return Collections.emptyList();
		}
		return conn.queryList("SELECT l FROM DTOSchuelerLernabschnittsdaten l, DTOSchueler s WHERE l.Klassen_ID IN ?1 AND l.Schuljahresabschnitts_ID = ?2 "
				+ "AND l.WechselNr = 0 AND s.ID = l.Schueler_ID AND (s.hatLoeschvermerk IS NULL OR s.hatLoeschvermerk = false)",
				DTOSchuelerLernabschnittsdaten.class, idsKlassen, idSchuljahresabschnitt);
	}

	@Override
	public List<DTOSchuelerLernabschnittsdaten> findListCurrentBySchuljahresabschnitt(final long idSchuljahresabschnitt) {
		return conn.queryList("SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Schuljahresabschnitts_ID = ?1 AND e.WechselNr = 0",
				DTOSchuelerLernabschnittsdaten.class, idSchuljahresabschnitt);
	}

	@Override
	public List<DTOSchuelerLernabschnittsdaten> findListCurrentByJahrgaengeOrKurse(final long idSchuljahresabschnitt, final Collection<Long> idsJahrgaenge,
			final Collection<Long> idsKurse) {
		if ((idsJahrgaenge == null) || idsJahrgaenge.isEmpty() || (idsKurse == null) || idsKurse.isEmpty()) {
			return Collections.emptyList();
		}
		return conn.queryList("SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Schuljahresabschnitts_ID = ?1 AND e.WechselNr = 0"
				+ " AND (e.Jahrgang_ID IN ?2 OR e.ID IN (SELECT l.Abschnitt_ID FROM DTOSchuelerLeistungsdaten l WHERE l.Kurs_ID IN ?3))",
				DTOSchuelerLernabschnittsdaten.class, idSchuljahresabschnitt, idsJahrgaenge, idsKurse);
	}

	@Override
	public Map<Long, Long> getMapAnzahlSchuelerAktuell(final Collection<Long> idsKlassen) {
		if ((idsKlassen == null) || (idsKlassen.isEmpty())) {
			return Collections.emptyMap();
		}
		return conn.queryList(QUERY_ANZAHL_NICHT_GELOESCHT_AKTUELL_BY_KLASSEN_IDS, Object[].class, idsKlassen).stream()
				.collect(Collectors.toMap(zeile -> ((Number) zeile[0]).longValue(), zeile -> ((Number) zeile[1]).longValue()));
	}

	/**
	 * Gruppiert die Schüler-IDs der übergebenen Lernabschnitte nach den Klassen-IDs der Lernabschnitte.
	 * Jeder Schüler wird je Klasse nur einmal aufgeführt.
	 *
	 * @param listAbschnitte   die Lernabschnitte
	 *
	 * @return die Zuordnung der Schüler-IDs zu den Klassen-IDs
	 */
	private static Map<Long, List<Long>> groupSchuelerByKlasse(final List<DTOSchuelerLernabschnittsdaten> listAbschnitte) {
		return listAbschnitte.stream()
				.collect(Collectors.groupingBy(
						la -> la.Klassen_ID,
						Collectors.mapping(
								la -> la.Schueler_ID,
								Collectors.collectingAndThen(Collectors.toCollection(LinkedHashSet::new), ArrayList::new))));
	}

	@Override
	public Map<Long, DTOSchuelerLernabschnittsdaten> getMapBySchuelerIDsAndSchuljahreabschnitt(final Collection<Long> idsSchueler,
			final long idSchuljahresabschnitt) {
		if ((idsSchueler == null) || (idsSchueler.isEmpty())) {
			return Collections.emptyMap();
		}
		final var listAbschnitte = conn.queryList(QUERY_LIST_BY_SCHUELER_IDS_AND_WECHSELNR_AND_SCHULJAHRESABSCHNITT,
				DTOSchuelerLernabschnittsdaten.class, idsSchueler, 0, idSchuljahresabschnitt);
		return listAbschnitte.stream().collect(Collectors.toMap(a -> a.Schueler_ID, a -> a));
	}


	@Override
	public Map<Long, DTOSchuelerLernabschnittsdaten> getMapByLernabschnittIDAndSchuljahreabschnitt(final Collection<Long> idsSchueler,
			final long idSchuljahresabschnitt) {
		if ((idsSchueler == null) || (idsSchueler.isEmpty())) {
			return Collections.emptyMap();
		}
		final var listAbschnitte = conn.queryList(QUERY_LIST_BY_SCHUELER_IDS_AND_WECHSELNR_AND_SCHULJAHRESABSCHNITT,
				DTOSchuelerLernabschnittsdaten.class, idsSchueler, 0, idSchuljahresabschnitt);
		return listAbschnitte.stream().collect(Collectors.toMap(a -> a.ID, a -> a));
	}


	@Override
	public Map<Long, DTOSchuelerLernabschnittsdaten> getMapByLernabschnittID(final Collection<Long> idsSchueler) {
		if ((idsSchueler == null) || (idsSchueler.isEmpty())) {
			return Collections.emptyMap();
		}
		final var listAbschnitte = conn.queryList(QUERY_LIST_BY_SCHUELER_IDS_AND_WECHSELNR,
				DTOSchuelerLernabschnittsdaten.class, idsSchueler, 0);
		return listAbschnitte.stream().collect(Collectors.toMap(a -> a.ID, a -> a));
	}


	@Override
	public Map<Long, List<Long>> getMapAllLernabschnittIDsBySchuelerIDs(final Collection<Long> idsSchueler) {
		if ((idsSchueler == null) || (idsSchueler.isEmpty())) {
			return Collections.emptyMap();
		}
		final var listAbschnitte = conn.queryList(QUERY_LIST_BY_SCHUELER_IDS,
				DTOSchuelerLernabschnittsdaten.class, idsSchueler);
		final Map<Long, List<Long>> result = HashMap.newHashMap(idsSchueler.size());
		for (final var la : listAbschnitte) {
			result.computeIfAbsent(la.Schueler_ID, k -> new ArrayList<>()).add(la.ID);
		}
		return result;
	}


	@Override
	public Optional<DTOSchuelerLernabschnittsdaten> findAktuellBySchuelerID(final Long idSchueler) {
		if (idSchueler == null) {
			return Optional.empty();
		}
		final List<DTOSchuelerLernabschnittsdaten> lernabschnitte = conn.queryList(QUERY_LIST_AKTUELLER_ABSCHNITT_BY_SCHUELER_ID,
				DTOSchuelerLernabschnittsdaten.class, idSchueler, 0);
		return (lernabschnitte.size() == 1) ? Optional.of(lernabschnitte.getFirst()) : Optional.empty();
	}

	@Override
	public Map<Long, DTOSchuelerLernabschnittsdaten> getMapAktuelleBySchuelerIDs(final Collection<Long> idsSchueler) {
		if ((idsSchueler == null) || (idsSchueler.isEmpty())) {
			return Collections.emptyMap();
		}
		return conn.queryList(QUERY_LIST_AKTUELLER_ABSCHNITT_BY_SCHUELER_IDS,
				DTOSchuelerLernabschnittsdaten.class, idsSchueler, 0)
				.stream().collect(Collectors.toMap(la -> la.Schueler_ID, la -> la));
	}


	@Override
	public Map<Long, List<DTOSchuelerLernabschnittsdaten>> getMapGostLernabschnitteBySchuelerIDs(final Collection<Long> idsSchueler) {
		if ((idsSchueler == null) || (idsSchueler.isEmpty())) {
			return Collections.emptyMap();
		}
		final List<String> asdJahrgaenge = List.of("EF", "Q1", "Q2");
		final var listAbschnitte = conn.queryList(QUERY_LIST_GOST_BY_SCHUELER_IDS,
				DTOSchuelerLernabschnittsdaten.class, idsSchueler, 0, asdJahrgaenge, true);
		final Map<Long, List<DTOSchuelerLernabschnittsdaten>> result = listAbschnitte.stream().collect(Collectors.groupingBy(a -> a.Schueler_ID));
		for (final Long idSchueler : idsSchueler) {
			if (idSchueler == null) {
				continue;
			}
			result.computeIfAbsent(idSchueler, id -> new ArrayList<>());
		}
		return result;
	}


	@Override
	public List<DTOSchuelerLernabschnittsdaten> getGewerteteAbschnittInASDJahrgang(final long idSchueler, final String asdJahrgang) {
		if (asdJahrgang == null) {
			return Collections.emptyList();
		}
		return conn.queryList(QUERY_LIST_GEWERTET_AKTUELL_BY_SCHUELER_AND_ASDJAHRGANG,
				DTOSchuelerLernabschnittsdaten.class,
				idSchueler, asdJahrgang);
	}

	@Override
	public void updateJahrgangByKlassen(final Collection<Long> idsKlassen, final long idJahrgang, final String asdJahrgang) {
		if (!idsKlassen.isEmpty()) {
			conn.transactionExecuteUpdateOrThrow(
					"UPDATE DTOSchuelerLernabschnittsdaten e SET e.Jahrgang_ID = ?1, e.ASDJahrgang = ?2 WHERE e.Klassen_ID IN ?3 AND e.WechselNr = 0",
					idJahrgang, asdJahrgang, idsKlassen);
		}
	}

	@Override
	public void updateSchulgliederungByKlassen(final Collection<Long> idsKlassen, final String schulgliederung) {
		if (!idsKlassen.isEmpty()) {
			conn.transactionExecuteUpdateOrThrow(
					"UPDATE DTOSchuelerLernabschnittsdaten e SET e.Schulgliederung = ?1 WHERE e.Klassen_ID IN ?2 AND e.WechselNr = 0",
					schulgliederung, idsKlassen);
		}
	}

	@Override
	public void updateFachklasseByKlassen(final Collection<Long> idsKlassen, final Long idFachklasse) {
		if (!idsKlassen.isEmpty()) {
			conn.transactionExecuteUpdateOrThrow(
					"UPDATE DTOSchuelerLernabschnittsdaten e SET e.Fachklasse_ID = ?1 WHERE e.Klassen_ID IN ?2 AND e.WechselNr = 0",
					idFachklasse, idsKlassen);
		}
	}

	@Override
	public void updateKlassenartByKlassen(final Collection<Long> idsKlassen, final String klassenart) {
		if (!idsKlassen.isEmpty()) {
			conn.transactionExecuteUpdateOrThrow(
					"UPDATE DTOSchuelerLernabschnittsdaten e SET e.Klassenart = ?1 WHERE e.Klassen_ID IN ?2 AND e.WechselNr = 0",
					klassenart, idsKlassen);
		}
	}

	@Override
	public void updateOrganisationsformByKlassen(final Collection<Long> idsKlassen, final String organisationsform) {
		if (!idsKlassen.isEmpty()) {
			conn.transactionExecuteUpdateOrThrow(
					"UPDATE DTOSchuelerLernabschnittsdaten e SET e.OrgFormKrz = ?1 WHERE e.Klassen_ID IN ?2 AND e.WechselNr = 0",
					organisationsform, idsKlassen);
		}
	}

	@Override
	public void updateReformpaedagogikByKlassen(final Collection<Long> idsKlassen, final Boolean istReformpaedagogik) {
		if (!idsKlassen.isEmpty()) {
			conn.transactionExecuteUpdateOrThrow(
					"UPDATE DTOSchuelerLernabschnittsdaten e SET e.RefPaed = ?1 WHERE e.Klassen_ID IN ?2 AND e.WechselNr = 0",
					istReformpaedagogik, idsKlassen);
		}
	}

	@Override
	public void updatePruefungsordnungByKlassen(final Collection<Long> idsKlassen, final String pruefungsordnung) {
		if (!idsKlassen.isEmpty()) {
			conn.transactionExecuteUpdateOrThrow(
					"UPDATE DTOSchuelerLernabschnittsdaten e SET e.PruefOrdnung = ?1 WHERE e.Klassen_ID IN ?2 AND e.WechselNr = 0",
					pruefungsordnung, idsKlassen);
		}
	}

}
