package de.svws_nrw.repo.schueler.sprachpruefung;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerSprachpruefungen;
import de.svws_nrw.repo.RepositoryImpl;

/**
 * Diese Repository-Klasse dient dem Datenbank-Zugriff auf die Sprachprüfungen der Schüler.
 */
public final class SchuelerSprachpruefungRepositoryImpl extends RepositoryImpl<DTOSchuelerSprachpruefungen> implements SchuelerSprachpruefungRepository {

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn   die aktuelle Datenbank-Verbindung
	 */
	public SchuelerSprachpruefungRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOSchuelerSprachpruefungen.class, o -> o.ID, (o, id) -> o.ID = id);
	}

	@Override
	public List<DTOSchuelerSprachpruefungen> getListBySchuelerIds(final Collection<Long> idsSchueler) {
		if ((idsSchueler == null) || (idsSchueler.isEmpty())) {
			return Collections.emptyList();
		}
		return conn.queryList(DTOSchuelerSprachpruefungen.QUERY_LIST_BY_SCHUELER_ID, DTOSchuelerSprachpruefungen.class, idsSchueler);
	}

	@Override
	public Map<Long, List<DTOSchuelerSprachpruefungen>> getMapBySchuelerIds(final Collection<Long> idsSchueler) {
		return getListBySchuelerIds(idsSchueler).stream()
				.collect(Collectors.groupingBy(pruefung -> pruefung.Schueler_ID));
	}

	@Override
	public List<DTOSchuelerSprachpruefungen> getListBySchuelerId(final long idSchueler) {
		return conn.queryList(DTOSchuelerSprachpruefungen.QUERY_BY_SCHUELER_ID, DTOSchuelerSprachpruefungen.class, idSchueler);
	}

}
