package de.svws_nrw.repo.schulwechsel.erfolgreiche_bewerbung;

import java.util.Set;
import java.util.stream.Collectors;

import de.svws_nrw.core.types.schule.StatusSchulwechselErfolgreicheBewerbung;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchulwechselErfolgreicheBewerbung;
import de.svws_nrw.repo.RepositoryException;
import de.svws_nrw.repo.RepositoryImpl;
import jakarta.persistence.PersistenceException;

/**
 * Implementierung des {@link SchulwechselErfolgreicheBewerbungRepository}.
 */
public final class SchulwechselErfolgreicheBewerbungRepositoryImpl
		extends RepositoryImpl<DTOSchulwechselErfolgreicheBewerbung>
		implements SchulwechselErfolgreicheBewerbungRepository {

	/**
	 * Das bedingte Update als natives SQL mit den Namen aus dem Schema (Tabelle_SchulwechselErfolgreicheBewerbung). Es setzt
	 * Schüler, Status und Zeitstempel gemeinsam und nur, solange die Bewerbung noch keinen Schüler hat und den Status NEU trägt.
	 * Die Parameter sind: 1 Schüler-ID, 2 neuer Status, 3 Zeitstempel, 4 Bewerbungs-ID, 5 erwarteter Status.
	 */
	private static final String QUERY_MARK_AUFGENOMMEN_IF_NEU = "UPDATE SchulwechselErfolgreicheBewerbung "
			+ "SET id_schueler = ?1, status = ?2, last_modified = ?3 "
			+ "WHERE id = ?4 AND id_schueler IS NULL AND status = ?5";

	private static final String MARK_FAILED_MESSAGE = "Die Bewerbung mit der ID %d konnte nicht aktualisiert werden.";

	/**
	 * Erstellt ein neues Repository.
	 *
	 * @param conn die aktuelle Datenbank-Verbindung
	 */
	public SchulwechselErfolgreicheBewerbungRepositoryImpl(final DBEntityManager conn) {
		super(conn, DTOSchulwechselErfolgreicheBewerbung.class, s -> s.id, (s, id) -> s.id = id);
	}

	@Override
	public boolean existsByIdSchulkindSchulbewerbung(final String idSchulkindSchulbewerbung) {
		return !conn.queryList(
				DTOSchulwechselErfolgreicheBewerbung.QUERY_BY_IDSCHULKINDSCHULBEWERBUNG,
				DTOSchulwechselErfolgreicheBewerbung.class,
				idSchulkindSchulbewerbung
		).isEmpty();
	}

	@Override
	public Set<String> findAllIdSchulkindSchulbewerbung() {
		return conn.queryAll(DTOSchulwechselErfolgreicheBewerbung.class)
				.stream()
				.map(e -> e.idSchulkindSchulbewerbung)
				.collect(Collectors.toSet());
	}

	/**
	 * {@inheritDoc}
	 *
	 * <p>Vor dem Update werden ausstehende Einfügungen (z. B. der neue Schüler) in die Datenbank geschrieben (Flush). Die
	 * Verbindung arbeitet mit dem Flush-Modus "commit", das Update wird dagegen sofort ausgeführt; ohne den Flush würde es vor
	 * dem Schüler-Datensatz ausgeführt.</p>
	 * <p>Das Update ist nativ, weil die Anfrage mit Parametern arbeitet und der Status dabei nicht über den
	 * {@code AttributeConverter} läuft. Der Status wird deshalb mit seiner Bezeichnung in der Datenbank übergeben.</p>
	 */
	@Override
	public boolean markAufgenommenIfNeu(final long idBewerbung, final long idSchueler, final String lastModified) {
		// Ausstehende Einfügungen (z. B. der neue Schüler) zuerst schreiben, damit der Fremdschlüssel eingehalten wird.
		conn.transactionFlush();
		try {
			final int rows = conn.getNativeQuery(QUERY_MARK_AUFGENOMMEN_IF_NEU)
					.setParameter(1, idSchueler)
					.setParameter(2, StatusSchulwechselErfolgreicheBewerbung.AUFGENOMMEN.getBezeichnung())
					.setParameter(3, lastModified)
					.setParameter(4, idBewerbung)
					.setParameter(5, StatusSchulwechselErfolgreicheBewerbung.NEU.getBezeichnung())
					.executeUpdate();
			return rows > 0;
		} catch (final PersistenceException | IllegalStateException e) {
			throw new RepositoryException(MARK_FAILED_MESSAGE.formatted(idBewerbung), e);
		}
	}

}
