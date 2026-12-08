package de.svws_nrw.repo.schueler.telefon;

import java.util.Collection;
import java.util.List;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.erzieher.DTOSchuelerTelefon;
import de.svws_nrw.repo.RepositoryImpl;

/**
 * Die Implementierung des Repositories für die Telefoneinträge der Schüler.
 */
public final class SchuelerTelefonRepositoryImpl extends RepositoryImpl<DTOSchuelerTelefon> implements SchuelerTelefonRepository {

	private static final String QUERY_LIST_WITH_TELEFONNUMMER_BY_SCHUELER_IDS = "SELECT e FROM DTOSchuelerTelefon e WHERE e.idSchueler IN ?1"
			+ " AND e.telefonnummer IS NOT NULL AND e.telefonnummer <> ''";

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn   die aktuelle Datenbank-Verbindung
	 */
	public SchuelerTelefonRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOSchuelerTelefon.class, e -> e.id, (e, id) -> e.id = id);
	}

	@Override
	public List<DTOSchuelerTelefon> getListBySchuelerId(final long idSchueler) {
		return conn.queryList(DTOSchuelerTelefon.QUERY_BY_IDSCHUELER, DTOSchuelerTelefon.class, idSchueler);
	}

	@Override
	public List<DTOSchuelerTelefon> getListWithTelefonnummerBySchuelerIds(final Collection<Long> idsSchueler) {
		if ((idsSchueler == null) || idsSchueler.isEmpty()) {
			return List.of();
		}
		return conn.queryList(QUERY_LIST_WITH_TELEFONNUMMER_BY_SCHUELER_IDS, DTOSchuelerTelefon.class, idsSchueler);
	}

}
