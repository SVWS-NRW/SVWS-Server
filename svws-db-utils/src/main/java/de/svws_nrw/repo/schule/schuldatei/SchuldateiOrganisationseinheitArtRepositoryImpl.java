package de.svws_nrw.repo.schule.schuldatei;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schuldatei.DTOSchuldateiOrganisationseinheitArt;
import de.svws_nrw.repo.RepositoryBaseImpl;
import de.svws_nrw.repo.RepositoryException;

/**
 * Diese Repository-Klasse dient dem Datenbank-Zugriff auf die Arten der Organisationseinheiten des von der Schule abgerufenen
 * Standes der Schuldatei. Da der Schlüssel der Code der Art ist, wird beim Anlegen keine neue ID vergeben.
 */
public final class SchuldateiOrganisationseinheitArtRepositoryImpl extends RepositoryBaseImpl<DTOSchuldateiOrganisationseinheitArt, Long>
		implements SchuldateiOrganisationseinheitArtRepository {

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn   die aktuelle Datenbank-Verbindung
	 */
	public SchuldateiOrganisationseinheitArtRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOSchuldateiOrganisationseinheitArt.class);
	}

	@Override
	protected Object[] mapIdToParameter(final Long art) {
		return new Object[] { art };
	}

	@Override
	public void deleteAll() {
		if (conn.transactionExecuteDelete("DELETE FROM DTOSchuldateiOrganisationseinheitArt") == Integer.MIN_VALUE) {
			throw new RepositoryException("Fehler beim Löschen der Entitäten vom Typ " + entityClass.getCanonicalName());
		}
	}

}
