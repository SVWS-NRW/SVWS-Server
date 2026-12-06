package de.svws_nrw.repo.schule.schulgliederung;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchulformen;
import de.svws_nrw.repo.RepositoryImpl;

/**
 * Diese Repository-Klasse dient dem Datenbank-Zugriff auf die Tabelle der an der Schule vorhandenen Schulgliederungen.
 */
public final class SchuleSchulgliederungRepositoryImpl extends RepositoryImpl<DTOSchulformen> implements SchuleSchulgliederungRepository {

	/**
	 * Die Abfrage der IDs der Schulgliederungen, deren Kürzel in Klassen, Klassen der Unterrichtsverteilung, Jahrgängen, Lernabschnitten,
	 * Stundentafeln, Ankreuzfloskeln oder Fachgliederungen verwendet wird.
	 */
	private static final String QUERY_REFERENCED_IDS = """
			SELECT s.ID FROM DTOSchulformen s WHERE s.ID IN :ids AND (
				EXISTS (SELECT k.ASDSchulformNr FROM DTOKlassen k WHERE k.ASDSchulformNr = s.SGL)
				OR EXISTS (SELECT u.ASDSchulformNr FROM DTOUvKlasse u WHERE u.ASDSchulformNr = s.SGL)
				OR EXISTS (SELECT j.GliederungKuerzel FROM DTOJahrgang j WHERE j.GliederungKuerzel = s.SGL)
				OR EXISTS (SELECT l.Schulgliederung FROM DTOSchuelerLernabschnittsdaten l WHERE l.Schulgliederung = s.SGL)
				OR EXISTS (SELECT t.SGL FROM DTOStundentafel t WHERE t.SGL = s.SGL)
				OR EXISTS (SELECT a.schulgliederung FROM DTOAnkreuzkompetenz a WHERE a.schulgliederung = s.SGL)
				OR EXISTS (SELECT f.Gliederung FROM DTOFachgliederungen f WHERE f.Gliederung = s.SGL)
			)""";

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn   die aktuelle Datenbank-Verbindung
	 */
	public SchuleSchulgliederungRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOSchulformen.class, o -> o.ID, (o, id) -> o.ID = id);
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
	public boolean existsByKuerzel(final String kuerzel) {
		return conn.existsBy(DTOSchulformen.QUERY_BY_SGL, DTOSchulformen.class, kuerzel);
	}

}
