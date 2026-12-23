package de.svws_nrw.repo.schule.kataloge.stundentafel;

import java.util.Collection;
import java.util.List;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schule.DTOStundentafelFaecher;
import de.svws_nrw.repo.RepositoryImpl;

/**
 * Diese Repository-Klasse dient dem Datenbank-Zugriff auf die Fächer der Stundentafeln.
 */
public final class StundentafelFachRepositoryImpl extends RepositoryImpl<DTOStundentafelFaecher> implements StundentafelFachRepository {

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn   die aktuelle Datenbank-Verbindung
	 */
	public StundentafelFachRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOStundentafelFaecher.class, o -> o.ID, (o, id) -> o.ID = id);
	}

	@Override
	public List<DTOStundentafelFaecher> findListByStundentafeln(final Collection<Long> idsStundentafeln) {
		if ((idsStundentafeln == null) || idsStundentafeln.isEmpty()) {
			return List.of();
		}
		return conn.queryList(DTOStundentafelFaecher.QUERY_LIST_BY_STUNDENTAFEL_ID, DTOStundentafelFaecher.class, idsStundentafeln);
	}

	@Override
	public boolean existsByStundentafelAndFach(final long idStundentafel, final long idFach) {
		return conn.existsBy("SELECT e FROM DTOStundentafelFaecher e WHERE e.Stundentafel_ID = ?1 AND e.Fach_ID = ?2",
				DTOStundentafelFaecher.class, idStundentafel, idFach);
	}

}
