package de.svws_nrw.repo.schule.kataloge.jahrgang;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schule.DTOJahrgang;
import de.svws_nrw.repo.RepositoryImpl;

/**
 * Diese Repository-Klasse dient dem Datenbank-Zugriff auf die Jahrgangsdaten.
 */
public final class JahrgangRepositoryImpl extends RepositoryImpl<DTOJahrgang> implements JahrgangRepository {

	/** Der erste Jahrgang (kleinste ID) mit dem angegebenen ASD-Jahrgang. */
	private static final String QUERY_FIRST_BY_ASDJAHRGANG = DTOJahrgang.QUERY_BY_ASDJAHRGANG + " ORDER BY e.ID";

	private static final String QUERY_EXISTS_BY_KUERZEL = "SELECT j FROM DTOJahrgang j WHERE LOWER(j.InternKrz) = LOWER(?1)";

	private static final String QUERY_EXISTS_BY_BEZEICHNUNG = "SELECT j FROM DTOJahrgang j WHERE LOWER(j.ASDBezeichnung) = LOWER(?1)";

	private static final String QUERY_EXISTS_BY_KUERZEL_EXCEPT_ID =
			"SELECT j FROM DTOJahrgang j WHERE LOWER(j.InternKrz) = LOWER(?1) AND j.ID != ?2";

	private static final String QUERY_EXISTS_BY_BEZEICHNUNG_EXCEPT_ID =
			"SELECT j FROM DTOJahrgang j WHERE LOWER(j.ASDBezeichnung) = LOWER(?1) AND j.ID != ?2";

	/** Die IDs der Jahrgänge, die von Schülern, Lernabschnitten, Klassen, Stundenplan-Schienen und Kursen verwendet werden. */
	private static final String QUERY_REFERENCED_IDS = String.join("\nUNION ALL\n",
			"SELECT DISTINCT a.Entlassjahrgang_ID FROM DTOSchueler a WHERE a.Entlassjahrgang_ID IN :ids",
			"SELECT DISTINCT b.Jahrgang_ID FROM DTOSchuelerLernabschnittsdaten b WHERE b.Jahrgang_ID IN :ids",
			"SELECT DISTINCT c.Jahrgang_ID FROM DTOKlassen c WHERE c.Jahrgang_ID IN :ids",
			"SELECT DISTINCT d.Jahrgang_ID FROM DTOStundenplanSchienen d WHERE d.Jahrgang_ID IN :ids",
			"SELECT DISTINCT e.Jahrgang_ID FROM DTOKurs e WHERE e.Jahrgang_ID IN :ids");

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn   die aktuelle Datenbank-Verbindung
	 */
	public JahrgangRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOJahrgang.class, o -> o.ID, (o, id) -> o.ID = id);
	}

	@Override
	public boolean existsById(final Long idJahrgang) {
		return conn.existsBy(DTOJahrgang.QUERY_BY_ID, DTOJahrgang.class, idJahrgang);
	}

	@Override
	public boolean kuerzelIsAlreadyUsedCreate(final String kuerzel) {
		return conn.existsBy(QUERY_EXISTS_BY_KUERZEL, DTOJahrgang.class, kuerzel);
	}

	@Override
	public boolean bezeichnungIsAlreadyUsedCreate(final String bezeichnung) {
		return conn.existsBy(QUERY_EXISTS_BY_BEZEICHNUNG, DTOJahrgang.class, bezeichnung);
	}

	@Override
	public boolean kuerzelIsAlreadyUsedPatch(final String kuerzel, final long id) {
		return conn.existsBy(QUERY_EXISTS_BY_KUERZEL_EXCEPT_ID, DTOJahrgang.class, kuerzel, id);
	}

	@Override
	public boolean bezeichnungIsAlreadyUsedPatch(final String bezeichnung, final long id) {
		return conn.existsBy(QUERY_EXISTS_BY_BEZEICHNUNG_EXCEPT_ID, DTOJahrgang.class, bezeichnung, id);
	}

	@Override
	public Set<Long> getReferencedIds(final List<Long> idsToCheck) {
		if ((idsToCheck == null) || (idsToCheck.isEmpty())) {
			return Collections.emptySet();
		}

		final List<Long> results = conn.query(QUERY_REFERENCED_IDS, Long.class).setParameter("ids", idsToCheck).getResultList();
		return new HashSet<>(results);

	}

	@Override
	public Optional<DTOJahrgang> findFirstByAsdJahrgang(final String asdJahrgang) {
		if ((asdJahrgang == null) || asdJahrgang.isBlank()) {
			return Optional.empty();
		}
		return conn.queryFirst(QUERY_FIRST_BY_ASDJAHRGANG, DTOJahrgang.class, asdJahrgang);
	}

}
