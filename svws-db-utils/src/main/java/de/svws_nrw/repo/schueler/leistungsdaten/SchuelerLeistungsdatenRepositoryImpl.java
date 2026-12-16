package de.svws_nrw.repo.schueler.leistungsdaten;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.svws_nrw.core.adt.map.HashMap2D;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.repo.RepositoryImpl;

/**
 * Diese Repository-Klasse dient dem Datenbank-Zugriff auf die Schüler-Leistungsdaten
 */
public final class SchuelerLeistungsdatenRepositoryImpl extends RepositoryImpl<DTOSchuelerLeistungsdaten>
		implements SchuelerLeistungsdatenRepository {

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn   die aktuelle Datenbank-Verbindung
	 */
	public SchuelerLeistungsdatenRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOSchuelerLeistungsdaten.class, o -> o.ID, (o, id) -> o.ID = id);
	}


	@Override
	public List<DTOSchuelerLeistungsdaten> findListByLernabschnitt(final Collection<Long> idsLernabschnitte) {
		if (idsLernabschnitte.isEmpty()) {
			return new ArrayList<>();
		}
		return conn.queryList(DTOSchuelerLeistungsdaten.QUERY_LIST_BY_ABSCHNITT_ID, DTOSchuelerLeistungsdaten.class, idsLernabschnitte);
	}

	@Override
	public List<DTOSchuelerLeistungsdaten> findListByKurs(final long idKurs) {
		return conn.queryList("SELECT e FROM DTOSchuelerLeistungsdaten e WHERE e.Kurs_ID = ?1", DTOSchuelerLeistungsdaten.class, idKurs);
	}

	@Override
	public void updateFachlehrerByKurse(final Collection<Long> idsKurse, final Long idLehrer) {
		if (idsKurse.isEmpty()) {
			return;
		}
		if (idLehrer == null) {
			conn.transactionExecuteUpdateOrThrow(
					"UPDATE DTOSchuelerLeistungsdaten e SET e.Fachlehrer_ID = NULL WHERE e.Kurs_ID IN ?1 AND e.Fachlehrer_ID IS NOT NULL",
					idsKurse);
		} else {
			conn.transactionExecuteUpdateOrThrow(
					"UPDATE DTOSchuelerLeistungsdaten e SET e.Fachlehrer_ID = ?1 WHERE e.Kurs_ID IN ?2 AND (e.Fachlehrer_ID IS NULL OR e.Fachlehrer_ID <> ?1)",
					idLehrer, idsKurse);
		}
	}

	@Override
	public void updateFachByKurse(final Collection<Long> idsKurse, final long idFach, final Integer sortierung) {
		if (!idsKurse.isEmpty()) {
			conn.transactionExecuteUpdateOrThrow(
					"UPDATE DTOSchuelerLeistungsdaten e SET e.Fach_ID = ?1, e.Sortierung = ?2 WHERE e.Kurs_ID IN ?3 AND e.Fach_ID <> ?1",
					idFach, sortierung, idsKurse);
		}
	}

	@Override
	public void updateSchulnummerByKurse(final Collection<Long> idsKurse, final Integer schulnummer) {
		if (idsKurse.isEmpty()) {
			return;
		}
		if (schulnummer == null) {
			conn.transactionExecuteUpdateOrThrow(
					"UPDATE DTOSchuelerLeistungsdaten e SET e.SchulNr = NULL WHERE e.Kurs_ID IN ?1 AND e.SchulNr IS NOT NULL",
					idsKurse);
		} else {
			conn.transactionExecuteUpdateOrThrow(
					"UPDATE DTOSchuelerLeistungsdaten e SET e.SchulNr = ?1 WHERE e.Kurs_ID IN ?2 AND (e.SchulNr IS NULL OR e.SchulNr <> ?1)",
					schulnummer, idsKurse);
		}
	}

	@Override
	public List<String> findAbifaecherByKurseAndAbweichenderKursart(final Collection<Long> idsKurse, final String kursartAllg) {
		if (idsKurse.isEmpty()) {
			return new ArrayList<>();
		}
		return conn.queryList("SELECT DISTINCT e.AbiFach FROM DTOSchuelerLeistungsdaten e"
				+ " WHERE e.Kurs_ID IN ?1 AND (e.KursartAllg IS NULL OR e.KursartAllg <> ?2)",
				String.class, idsKurse, kursartAllg);
	}

	@Override
	public void updateKursartByKurseAndAbifach(final Collection<Long> idsKurse, final String abifach, final String kursartAllg, final String kursart,
			final String abifachNeu) {
		if (idsKurse.isEmpty()) {
			return;
		}
		if (abifach == null) {
			conn.transactionExecuteUpdateOrThrow(
					"UPDATE DTOSchuelerLeistungsdaten e SET e.KursartAllg = ?2, e.Kursart = ?3, e.AbiFach = ?4"
							+ " WHERE e.Kurs_ID IN ?1 AND (e.KursartAllg IS NULL OR e.KursartAllg <> ?2) AND e.AbiFach IS NULL",
					idsKurse, kursartAllg, kursart, abifachNeu);
		} else {
			conn.transactionExecuteUpdateOrThrow(
					"UPDATE DTOSchuelerLeistungsdaten e SET e.KursartAllg = ?2, e.Kursart = ?3, e.AbiFach = ?4"
							+ " WHERE e.Kurs_ID IN ?1 AND (e.KursartAllg IS NULL OR e.KursartAllg <> ?2) AND e.AbiFach = ?5",
					idsKurse, kursartAllg, kursart, abifachNeu, abifach);
		}
	}

	@Override
	public List<Long> findIdsSchuelerMitDoppeltemFach(final Collection<Long> idsKurse, final long idFach) {
		if (idsKurse.isEmpty()) {
			return new ArrayList<>();
		}
		return conn.queryList("SELECT DISTINCT a.Schueler_ID"
				+ " FROM DTOSchuelerLeistungsdaten k, DTOSchuelerLeistungsdaten l, DTOSchuelerLernabschnittsdaten a"
				+ " WHERE k.Kurs_ID IN ?1 AND l.Abschnitt_ID = k.Abschnitt_ID AND l.ID <> k.ID AND (l.Fach_ID = ?2 OR l.Kurs_ID IN ?1)"
				+ " AND a.ID = k.Abschnitt_ID",
				Long.class, idsKurse, idFach);
	}

	@Override
	public List<Long> findIdsWithTeilleistungsnoten(final Collection<Long> idsLeistungsdaten) {
		if (idsLeistungsdaten.isEmpty()) {
			return new ArrayList<>();
		}
		return conn.queryList("SELECT DISTINCT e.Leistung_ID FROM DTOSchuelerTeilleistung e"
				+ " WHERE e.Leistung_ID IN ?1 AND e.NotenKrz IS NOT NULL AND TRIM(e.NotenKrz) <> ''", Long.class, idsLeistungsdaten);
	}

	@Override
	public List<DTOSchuelerLeistungsdaten> findListByLernabschnittAndFachlehrer(final Collection<Long> idsLernabschnitte,
			final Collection<Long> idsFachlehrer) {
		if (idsLernabschnitte.isEmpty() || idsFachlehrer.isEmpty()) {
			return new ArrayList<>();
		}
		return conn.queryList("SELECT e FROM DTOSchuelerLeistungsdaten e WHERE e.Abschnitt_ID IN ?1 AND e.Fachlehrer_ID IN ?2",
				DTOSchuelerLeistungsdaten.class, idsLernabschnitte, idsFachlehrer);
	}

	@Override
	public List<DTOSchuelerLeistungsdaten> findListByLernabschnittAndFachlehrerOrLernabschnitt(final Collection<Long> idsLernabschnitte,
			final Collection<Long> idsFachlehrer, final Collection<Long> idsLernabschnitte2) {
		if (idsLernabschnitte2.isEmpty()) {
			return this.findListByLernabschnittAndFachlehrer(idsLernabschnitte, idsFachlehrer);
		}
		if (idsLernabschnitte.isEmpty() || idsFachlehrer.isEmpty()) {
			return conn.queryList(DTOSchuelerLeistungsdaten.QUERY_LIST_BY_ABSCHNITT_ID, DTOSchuelerLeistungsdaten.class, idsLernabschnitte2);
		}
		return conn.queryList("SELECT e FROM DTOSchuelerLeistungsdaten e WHERE e.Abschnitt_ID IN ?1 AND e.Fachlehrer_ID IN ?2 OR e.Abschnitt_ID IN ?3",
				DTOSchuelerLeistungsdaten.class, idsLernabschnitte, idsFachlehrer, idsLernabschnitte2);
	}

	@Override
	public List<DTOSchuelerLeistungsdaten> findListByLernabschnittAndFach(final Collection<Long> idsLernabschnitte, final Collection<Long> idsFaecher) {
		if (idsLernabschnitte.isEmpty() || idsFaecher.isEmpty()) {
			return new ArrayList<>();
		}
		return conn.queryList("SELECT e FROM DTOSchuelerLeistungsdaten e WHERE e.Abschnitt_ID IN ?1 AND e.Fach_ID IN ?2",
				DTOSchuelerLeistungsdaten.class, idsLernabschnitte, idsFaecher);
	}

	@Override
	public List<DTOSchuelerLeistungsdaten> findListBySchuljahresabschnittAndLehrer(final long idSchuljahresabschnitt, final Collection<Long> idsLehrer) {
		if (idsLehrer.isEmpty()) {
			return new ArrayList<>();
		}
		return conn.queryList("SELECT e FROM DTOSchuelerLeistungsdaten e, DTOSchuelerLernabschnittsdaten a WHERE e.Abschnitt_ID = a.ID"
				+ " AND a.Schuljahresabschnitts_ID = ?1 AND a.WechselNr = 0 AND (e.Fachlehrer_ID IN ?2 OR e.Zusatzkraft_ID IN ?2)",
				DTOSchuelerLeistungsdaten.class, idSchuljahresabschnitt, idsLehrer);
	}

	@Override
	public List<DTOSchuelerLeistungsdaten> findListBySchuljahresabschnittAndFaecher(final long idSchuljahresabschnitt, final Collection<Long> idsFaecher) {
		if ((idsFaecher == null) || idsFaecher.isEmpty()) {
			return new ArrayList<>();
		}
		return conn.queryList("SELECT e FROM DTOSchuelerLeistungsdaten e, DTOSchuelerLernabschnittsdaten a WHERE e.Abschnitt_ID = a.ID"
				+ " AND a.Schuljahresabschnitts_ID = ?1 AND a.WechselNr = 0 AND e.Fach_ID IN ?2",
				DTOSchuelerLeistungsdaten.class, idSchuljahresabschnitt, idsFaecher);
	}

	@Override
	public HashMap2D<Long, Long, String> getMap2DKursartOfLastAbschnitt(final int schuljahr, final Collection<Long> idsSchueler,
			final Collection<Long> idsFaecher, final Collection<String> kursarten) {
		final HashMap2D<Long, Long, String> result = new HashMap2D<>();
		if ((idsSchueler == null) || idsSchueler.isEmpty() || (idsFaecher == null) || idsFaecher.isEmpty() || (kursarten == null) || kursarten.isEmpty()) {
			return result;
		}
		final List<Object[]> rows = conn.queryList("SELECT a.Schueler_ID, e.Fach_ID, e.Kursart FROM DTOSchuelerLeistungsdaten e, DTOSchuelerLernabschnittsdaten a,"
				+ " DTOSchuljahresabschnitte s WHERE e.Abschnitt_ID = a.ID AND a.Schuljahresabschnitts_ID = s.ID AND a.WechselNr = 0 AND s.Jahr = ?1"
				+ " AND s.Abschnitt = (SELECT MAX(t.Abschnitt) FROM DTOSchuljahresabschnitte t WHERE t.Jahr = ?1)"
				+ " AND a.Schueler_ID IN ?2 AND e.Fach_ID IN ?3 AND e.Kursart IN ?4", Object[].class, schuljahr, idsSchueler, idsFaecher, kursarten);
		for (final Object[] row : rows) {
			final long idSchueler = ((Number) row[0]).longValue();
			final long idFach = ((Number) row[1]).longValue();
			if (result.getOrNull(idSchueler, idFach) == null) {
				result.put(idSchueler, idFach, (String) row[2]);
			}
		}
		return result;
	}

	@Override
	public Map<Long, List<DTOSchuelerLeistungsdaten>> getMapListByLernabschnittsIds(final Collection<Long> idsAbschnitte) {
		final Map<Long, List<DTOSchuelerLeistungsdaten>> map = new HashMap<>();
		if (idsAbschnitte.isEmpty()) {
			return map;
		}
		for (final long id : idsAbschnitte) {
			map.put(id, new ArrayList<>());
		}
		final List<DTOSchuelerLeistungsdaten> list =
				conn.queryList(DTOSchuelerLeistungsdaten.QUERY_LIST_BY_ABSCHNITT_ID, DTOSchuelerLeistungsdaten.class, idsAbschnitte);
		for (final DTOSchuelerLeistungsdaten daten : list) {
			map.getOrDefault(daten.Abschnitt_ID, new ArrayList<>()).add(daten);
		}
		return map;
	}

	@Override
	public HashMap2D<Long, Long, DTOSchuelerLeistungsdaten> getMapByLernabschnittsIds(final Collection<Long> idsAbschnitte) {
		final HashMap2D<Long, Long, DTOSchuelerLeistungsdaten> map = new HashMap2D<>();
		if (idsAbschnitte.isEmpty()) {
			return map;
		}
		final List<DTOSchuelerLeistungsdaten> list =
				conn.queryList(DTOSchuelerLeistungsdaten.QUERY_LIST_BY_ABSCHNITT_ID, DTOSchuelerLeistungsdaten.class, idsAbschnitte);
		for (final DTOSchuelerLeistungsdaten daten : list) {
			map.put(daten.Abschnitt_ID, daten.Fach_ID, daten);
		}
		return map;
	};

}
