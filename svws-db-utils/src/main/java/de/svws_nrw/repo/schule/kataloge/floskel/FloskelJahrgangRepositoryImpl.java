package de.svws_nrw.repo.schule.kataloge.floskel;

import java.util.List;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.katalog.DTOFloskelnJahrgaenge;
import de.svws_nrw.repo.RepositoryImpl;

/**
 * Diese Repository-Klasse dient dem Datenbank-Zugriff auf die Jahrgangszuordnung von Floskeln.
 */
public final class FloskelJahrgangRepositoryImpl extends RepositoryImpl<DTOFloskelnJahrgaenge> implements FloskelJahrgangRepository {

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn   die aktuelle Datenbank-Verbindung
	 */
	public FloskelJahrgangRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOFloskelnJahrgaenge.class, o -> o.id, (o, id) -> o.id = id);
	}

	@Override
	public List<DTOFloskelnJahrgaenge> getListByIdFloskel(final long idFloskel) {
		return conn.queryList(DTOFloskelnJahrgaenge.QUERY_BY_IDFLOSKEL, DTOFloskelnJahrgaenge.class, idFloskel);
	}

}
