package de.svws_nrw.repo.schule.schuldatei;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schuldatei.DTOSchuldateiState;
import de.svws_nrw.repo.RepositoryBaseImpl;

/**
 * Diese Repository-Klasse dient dem Datenbank-Zugriff auf den von der Schule abgerufenen Stand der Schuldatei.
 * Da es nur einen Datensatz mit fester ID gibt, wird beim Anlegen keine neue ID vergeben.
 */
public final class SchuldateiStateRepositoryImpl extends RepositoryBaseImpl<DTOSchuldateiState, Long> implements SchuldateiStateRepository {

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn   die aktuelle Datenbank-Verbindung
	 */
	public SchuldateiStateRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOSchuldateiState.class);
	}

	@Override
	protected Object[] mapIdToParameter(final Long id) {
		return new Object[] { id };
	}

}
