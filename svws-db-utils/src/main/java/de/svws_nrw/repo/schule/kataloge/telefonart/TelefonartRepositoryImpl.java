package de.svws_nrw.repo.schule.kataloge.telefonart;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.erzieher.DTOTelefonArt;
import de.svws_nrw.repo.RepositoryImpl;

/**
 * Die Implementierung des Repositories für den Katalog der Telefonarten.
 */
public final class TelefonartRepositoryImpl extends RepositoryImpl<DTOTelefonArt> implements TelefonartRepository {

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn   die aktuelle Datenbank-Verbindung
	 */
	public TelefonartRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOTelefonArt.class, e -> e.ID, (e, id) -> e.ID = id);
	}

	@Override
	public boolean existsById(final long idTelefonart) {
		return conn.existsBy(DTOTelefonArt.QUERY_BY_ID, DTOTelefonArt.class, idTelefonart);
	}

}
