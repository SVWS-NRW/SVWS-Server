package de.svws_nrw.repo.schule.kataloge.stundentafel;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schule.DTOStundentafel;
import de.svws_nrw.repo.RepositoryImpl;

/**
 * Diese Repository-Klasse dient dem Datenbank-Zugriff auf die Stundentafeln der Jahrgänge.
 */
public final class StundentafelRepositoryImpl extends RepositoryImpl<DTOStundentafel> implements StundentafelRepository {

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn   die aktuelle Datenbank-Verbindung
	 */
	public StundentafelRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOStundentafel.class, o -> o.ID, (o, id) -> o.ID = id);
	}

	@Override
	public void updateJahrgangsdatenByJahrgang(final long idJahrgang, final String asdJahrgang, final String sgl) {
		conn.transactionExecuteUpdateOrThrow("UPDATE DTOStundentafel e SET e.ASDJahrgang = ?1, e.SGL = ?2 WHERE e.Jahrgang_ID = ?3",
				asdJahrgang, sgl, idJahrgang);
	}

}
