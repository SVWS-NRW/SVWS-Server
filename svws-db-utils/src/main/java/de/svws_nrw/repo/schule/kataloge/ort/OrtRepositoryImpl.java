package de.svws_nrw.repo.schule.kataloge.ort;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.katalog.DTOOrt;
import de.svws_nrw.repo.RepositoryImpl;

/**
 * Diese Repository-Klasse dient dem Datenbank-Zugriff auf die Ortsdaten.
 */
public final class OrtRepositoryImpl extends RepositoryImpl<DTOOrt> implements OrtRepository {

	private static final String QUERY_FIRST_SICHTBAR_BY_PLZ_AND_ORTSNAME =
			"SELECT o FROM DTOOrt o WHERE LOWER(o.plz) = LOWER(?1) AND LOWER(o.ortsname) = LOWER(?2) AND o.istSichtbar = ?3 ORDER BY o.sortierung, o.id";

	private static final String QUERY_EXISTS_BY_ORTSNAME_AND_PLZ =
			"SELECT o FROM DTOOrt o WHERE LOWER(o.ortsname) = LOWER(?1) AND LOWER(o.plz) = LOWER(?2)";

	private static final String QUERY_EXISTS_BY_ORTSNAME_AND_PLZ_EXCEPT_ID =
			"SELECT o FROM DTOOrt o WHERE LOWER(o.ortsname) = LOWER(?1) AND LOWER(o.plz) = LOWER(?2) AND o.id != ?3";

	/** Die IDs der Orte, die von Lehrern, Schülern, Erziehern, Betrieben und Ortsteilen verwendet werden. */
	private static final String QUERY_REFERENCED_IDS = String.join("\nUNION ALL\n",
			"SELECT DISTINCT a.Ort_ID FROM DTOLehrer a WHERE a.Ort_ID IN :ids",
			"SELECT DISTINCT b.Ort_ID FROM DTOSchueler b WHERE b.Ort_ID IN :ids",
			"SELECT DISTINCT c.ErzOrt_ID FROM DTOSchuelerErzieherAdresse c WHERE c.ErzOrt_ID IN :ids",
			"SELECT DISTINCT d.ort_id FROM DTOBetrieb d WHERE d.ort_id IN :ids",
			"SELECT DISTINCT e.idOrt FROM DTOOrtsteil e WHERE e.idOrt IN :ids");

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn   die aktuelle Datenbank-Verbindung
	 */
	public OrtRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOOrt.class, o -> o.id, (o, id) -> o.id = id);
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
	public boolean ortsnameIsUniqueForPlzCreate(final String ortsname, final String plz) {
		return !conn.existsBy(QUERY_EXISTS_BY_ORTSNAME_AND_PLZ, DTOOrt.class, ortsname, plz);
	}

	@Override
	public boolean ortsnameIsUniqueForPlzPatch(final String ortsname, final String plz, final long idOrt) {
		return !conn.existsBy(QUERY_EXISTS_BY_ORTSNAME_AND_PLZ_EXCEPT_ID, DTOOrt.class, ortsname, plz, idOrt);
	}

	@Override
	public boolean existsById(final Long idOrt) {
		return conn.existsBy(DTOOrt.QUERY_BY_ID, DTOOrt.class, idOrt);
	}

	@Override
	public Set<Long> existsByIds(final Collection<Long> ids) {
		if ((ids == null) || ids.isEmpty()) {
			return Collections.emptySet();
		}
		return conn.queryList(DTOOrt.QUERY_LIST_PK, DTOOrt.class, ids)
				.stream()
				.map(o -> o.id)
				.collect(Collectors.toCollection(HashSet::new));
	}

	@Override
	public Optional<DTOOrt> findFirstByPlzAndOrtsname(final String plz, final String ortsname) {
		if ((plz == null) || (ortsname == null)) {
			return Optional.empty();
		}
		return conn.queryFirst(QUERY_FIRST_SICHTBAR_BY_PLZ_AND_ORTSNAME, DTOOrt.class, plz, ortsname, Boolean.TRUE);
	}

}
