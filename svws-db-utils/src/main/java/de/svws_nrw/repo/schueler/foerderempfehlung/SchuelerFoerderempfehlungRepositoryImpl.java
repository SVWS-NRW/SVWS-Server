package de.svws_nrw.repo.schueler.foerderempfehlung;

import java.util.Collection;
import java.util.List;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerFoerderempfehlung;
import de.svws_nrw.repo.RepositoryBaseImpl;

/**
 * Die Implementierung des Repositories für die Förderempfehlungen der Schüler.
 */
public final class SchuelerFoerderempfehlungRepositoryImpl extends RepositoryBaseImpl<DTOSchuelerFoerderempfehlung, String>
		implements SchuelerFoerderempfehlungRepository {

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn   die aktuelle Datenbank-Verbindung
	 */
	public SchuelerFoerderempfehlungRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOSchuelerFoerderempfehlung.class);
	}

	@Override
	protected Object[] mapIdToParameter(final String guid) {
		return new Object[] { guid };
	}

	@Override
	public List<DTOSchuelerFoerderempfehlung> findListByLernabschnitt(final long idLernabschnitt) {
		return conn.queryList(DTOSchuelerFoerderempfehlung.QUERY_BY_IDLERNABSCHNITT, DTOSchuelerFoerderempfehlung.class, idLernabschnitt);
	}

	@Override
	public List<DTOSchuelerFoerderempfehlung> findListByIds(final Collection<String> guids) {
		return conn.queryByKeyList(entityClass, guids);
	}

}
