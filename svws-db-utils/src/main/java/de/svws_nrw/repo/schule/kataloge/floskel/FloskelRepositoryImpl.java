package de.svws_nrw.repo.schule.kataloge.floskel;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.katalog.DTOFloskeln;
import de.svws_nrw.repo.RepositoryImpl;

/**
 * Diese Repository-Klasse dient dem Datenbank-Zugriff auf den Katalog der Floskeln.
 */
public final class FloskelRepositoryImpl extends RepositoryImpl<DTOFloskeln> implements FloskelRepository {

	/** Die Datenbankabfrage, ob eine Floskel mit dem Kürzel existiert (ohne Beachtung der Groß-/Kleinschreibung). */
	private static final String QUERY_KUERZEL_EXISTS = "SELECT f FROM DTOFloskeln f WHERE LOWER(f.kuerzel) = LOWER(?1)";

	/** Die Datenbankabfrage, ob eine andere Floskel mit dem Kürzel existiert (ohne Beachtung der Groß-/Kleinschreibung). */
	private static final String QUERY_KUERZEL_EXISTS_EXCEPT_ID = QUERY_KUERZEL_EXISTS + " AND f.id != ?2";

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn   die aktuelle Datenbank-Verbindung
	 */
	public FloskelRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOFloskeln.class, o -> o.id, (o, id) -> o.id = id);
	}

	@Override
	public boolean kuerzelIsAlreadyUsedCreate(final String kuerzel) {
		return conn.existsBy(QUERY_KUERZEL_EXISTS, DTOFloskeln.class, kuerzel);
	}

	@Override
	public boolean kuerzelIsAlreadyUsedPatch(final String kuerzel, final long id) {
		return conn.existsBy(QUERY_KUERZEL_EXISTS_EXCEPT_ID, DTOFloskeln.class, kuerzel, id);
	}

}
