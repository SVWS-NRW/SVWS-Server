package de.svws_nrw.service.schulwechsel.erfolgreiche_bewerbung;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schule.SchulwechselDokument;
import de.svws_nrw.core.data.schule.SchulwechselErfolgreicheBewerbung;
import de.svws_nrw.core.logger.LogLevel;
import de.svws_nrw.core.logger.Logger;
import de.svws_nrw.core.types.schule.StatusSchulwechselErfolgreicheBewerbung;
import de.svws_nrw.data.JSONMapper;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchulwechselErfolgreicheBewerbung;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schulwechsel.erfolgreiche_bewerbung.SchulwechselErfolgreicheBewerbungMapper;
import de.svws_nrw.mapping.XSchuleMapper;
import de.svws_nrw.mapping.XSchuleMappingException;
import de.svws_nrw.mapping.XSchuleSchuelerData;
import de.svws_nrw.repo.RepositoryException;
import de.svws_nrw.repo.schulwechsel.erfolgreiche_bewerbung.SchulwechselErfolgreicheBewerbungRepository;
import de.svws_nrw.schulwechsel.XSchuleDeserializerException;
import de.svws_nrw.schulwechsel.XSchuleSchuelerWechselDeserializer;
import de.svws_nrw.service.schulwechsel.client.ErfolgreicheBewerbungResponse;
import de.svws_nrw.service.schulwechsel.client.ErfolgreicheBewerbungenClient;
import de.svws_nrw.service.schulwechsel.dokument.SchulwechselDokumentCreateRequest;
import de.svws_nrw.service.schulwechsel.dokument.SchulwechselDokumentService;
import jakarta.ws.rs.core.Response;

/**
 * Service für die Verwaltung von {@link SchulwechselErfolgreicheBewerbung}-Einträgen.
 */
public class SchulwechselErfolgreicheBewerbungService {

	/** Die ID-Angabe einer Bewerbung, die kein Dokument besitzt. */
	private static final long KEIN_DOKUMENT = 0;

	/** Das Format des Dateinamens, unter dem das XSchule-Dokument einer Bewerbung abgelegt wird (schulkindId). */
	private static final String DOKUMENT_FILE_NAME_FORMAT = "bewerbung_%s.xml";

	private static final String INVALID_STATUS_MESSAGE = "Ungültiger Status mit der ID %s.";
	private static final String DUPLICATE_SCHULKIND_ID_MESSAGE = "Doppelte schulkindId in der Remote-Antwort: %s";
	private static final String BEWERBUNG_NOT_FOUND_MESSAGE = "Die erfolgreiche Bewerbung mit der ID %d wurde nicht gefunden.";
	private static final String BEWERBUNG_NOT_NEU_MESSAGE = "Die erfolgreiche Bewerbung mit der ID %d hat nicht den Status NEU.";
	private static final String BEWERBUNG_ALREADY_LINKED_MESSAGE =
			"Die erfolgreiche Bewerbung mit der ID %d ist bereits mit einem Schüler verknüpft.";
	private static final String BEWERBUNG_CHANGED_MESSAGE =
			"Die erfolgreiche Bewerbung mit der ID %d wurde zwischenzeitlich geändert und kann nicht mehr aufgenommen werden.";
	private static final String UNREADABLE_DOCUMENT_LOG_MESSAGE =
			"Das XSchule-Dokument der erfolgreichen Bewerbung mit der ID %d konnte nicht gelesen werden. Ursache (Fehlerklasse): %s";
	private static final String KEINE_URSACHE = "keine Ursache";
	private static final String BEWERBUNG_WITHOUT_DOKUMENT_MESSAGE =
			"Für die erfolgreiche Bewerbung mit der ID %d ist kein Dokument vorhanden.";
	private static final String DOKUMENT_NOT_FOUND_MESSAGE =
			"Das Dokument zur erfolgreichen Bewerbung mit der ID %d wurde nicht gefunden.";

	private final SchulwechselErfolgreicheBewerbungRepository repository;
	private final SchulwechselErfolgreicheBewerbungMapper mapper;
	private final SchulwechselDokumentService dokumentService;
	private final ErfolgreicheBewerbungenClient erfolgreicheBewerbungenClient;
	private final XSchuleSchuelerWechselDeserializer deserializer;
	private final SchulwechselNeuaufnahmeService neuaufnahmeService;
	private final NeuaufnahmeTargetService neuaufnahmeTargetService;

	/**
	 * Konstruktor.
	 *
	 * @param repository                    {@link SchulwechselErfolgreicheBewerbungRepository}
	 * @param mapper                        {@link SchulwechselErfolgreicheBewerbungMapper}
	 * @param dokumentService               {@link SchulwechselDokumentService}
	 * @param erfolgreicheBewerbungenClient {@link ErfolgreicheBewerbungenClient}
	 * @param deserializer                  {@link XSchuleSchuelerWechselDeserializer}
	 * @param neuaufnahmeService            {@link SchulwechselNeuaufnahmeService}
	 * @param neuaufnahmeTargetService      {@link NeuaufnahmeTargetService}
	 */
	public SchulwechselErfolgreicheBewerbungService(
			final SchulwechselErfolgreicheBewerbungRepository repository,
			final SchulwechselErfolgreicheBewerbungMapper mapper,
			final SchulwechselDokumentService dokumentService,
			final ErfolgreicheBewerbungenClient erfolgreicheBewerbungenClient,
			final XSchuleSchuelerWechselDeserializer deserializer,
			final SchulwechselNeuaufnahmeService neuaufnahmeService,
			final NeuaufnahmeTargetService neuaufnahmeTargetService) {
		this.repository = repository;
		this.mapper = mapper;
		this.dokumentService = dokumentService;
		this.erfolgreicheBewerbungenClient = erfolgreicheBewerbungenClient;
		this.deserializer = deserializer;
		this.neuaufnahmeService = neuaufnahmeService;
		this.neuaufnahmeTargetService = neuaufnahmeTargetService;
	}

	/**
	 * Gibt alle SchulwechselErfolgreicheBewerbung-Einträge zurück.
	 *
	 * @return eine Liste aller SchulwechselErfolgreicheBewerbung-Einträge
	 */
	public List<SchulwechselErfolgreicheBewerbung> getAll() {
		return this.repository
				.getAll()
				.stream()
				.map(this.mapper::toApi)
				.toList();
	}

	/**
	 * Gibt einen SchulwechselErfolgreicheBewerbung-Eintrag anhand seiner ID zurück. Existiert kein Eintrag mit der ID,
	 * wird eine {@link ApiOperationException} geworfen.
	 *
	 * @param id die ID des Eintrags
	 * @return der Eintrag als API-Modell
	 */
	public SchulwechselErfolgreicheBewerbung getById(final long id) {
		return this.mapper.toApi(this.repository.getById(id));
	}

	/**
	 * Erstellt einen neuen SchulwechselErfolgreicheBewerbung-Eintrag.
	 *
	 * @param dto die Daten für den neuen Eintrag
	 * @return der erstellte Eintrag als API-Modell
	 */
	public SchulwechselErfolgreicheBewerbung create(final SchulwechselErfolgreicheBewerbungCreateRequest dto) {
		return TransactionSupport.transactional(() -> {
			validateStatus(dto.idStatus);
			final var entity = this.mapper.toDomain(dto);
			final var created = this.repository.create(entity);
			return this.mapper.toApi(created);
		});
	}

	/**
	 * Erstellt mehrere neue SchulwechselErfolgreicheBewerbung-Einträge.
	 *
	 * @param dtos die Daten für die neuen Einträge
	 * @return die erstellten Einträge als API-Modelle, in derselben Reihenfolge wie die Eingabe
	 */
	public List<SchulwechselErfolgreicheBewerbung> createAll(final List<SchulwechselErfolgreicheBewerbungCreateRequest> dtos) {
		dtos.forEach(dto -> validateStatus(dto.idStatus));
		final var entities = dtos.stream()
				.map(this.mapper::toDomain)
				.toList();
		final var created = this.repository.create(entities);
		return created.stream()
				.map(this.mapper::toApi)
				.toList();
	}

	/**
	 * Aktualisiert einen bestehenden SchulwechselErfolgreicheBewerbung-Eintrag teilweise (PATCH).
	 *
	 * @param id  die ID des zu aktualisierenden Eintrags
	 * @param dto die zu aktualisierenden Felder
	 * @return der aktualisierte Eintrag als API-Modell
	 */
	public SchulwechselErfolgreicheBewerbung patch(final long id, final SchulwechselErfolgreicheBewerbungPatchRequest dto) {
		return TransactionSupport.transactional(() -> {
			dto.idStatus.ifPresent(this::validateStatus);
			final var entity = repository.getById(id);
			mapper.patch(dto, entity);
			return this.mapper.toApi(entity);
		});
	}

	/**
	 * Löscht die SchulwechselErfolgreicheBewerbung-Einträge mit den angegebenen IDs.
	 * Nicht gefundene IDs werden stillschweigend ignoriert.
	 *
	 * @param idsToDelete Liste der zu löschenden IDs
	 * @return Liste von {@link LongIdOperationResponse}-Einträgen, aufsteigend nach ID sortiert
	 */
	public List<LongIdOperationResponse> delete(final List<Long> idsToDelete) {
		return TransactionSupport.transactional(() -> {
			final var entitiesToDelete = repository.findListByIds(idsToDelete);
			return repository.delete(entitiesToDelete)
					.stream()
					.map(e -> LongIdOperationResponse.ofSuccess(e.id))
					.sorted(Comparator.comparingLong(response -> response.id))
					.toList();
		});
	}

	/**
	 * Prüft wie viele neue erfolgreiche Bewerbungen vom Remote-Server verfügbar sind.
	 * Legt keine neuen Einträge an.
	 * <p>
	 * Eine {@link ApiOperationException} mit Status 409 wird geworfen, wenn eine schulkindId doppelt im Remote-Ergebnis
	 * vorkommt, ebenso bei Fehlern in der Kommunikation mit dem Remote-Service oder bei ungültigen Remote-Daten, siehe
	 * {@link ErfolgreicheBewerbungenClient#getAllBewerbungen()}.
	 *
	 * @return die Anzahl neuer erfolgreicher Bewerbungen
	 */
	public int syncPreview() {
		final var responsesAll = erfolgreicheBewerbungenClient.getAllBewerbungen();
		validateNoDuplicatesRemote(responsesAll);

		final var existingIds = repository.findAllIdSchulkindSchulbewerbung();
		return (int) responsesAll.stream()
				.filter(b -> !existingIds.contains(b.schulkindId()))
				.count();
	}

	/**
	 * Synchronisiert erfolgreiche Bewerbungen vom Schulbewerbungs-Service.
	 * <p>
	 * Ablauf:
	 * <ol>
	 *   <li>Alle erfolgreichen Bewerbungen werden außerhalb einer Transaktion vom Remote-Service
	 *       abgerufen. Remote-Duplikate und ungültige schulkindIds werden als Fehler gemeldet.</li>
	 *   <li>Bereits bekannte schulkindIds werden übersprungen und im Ergebnis ausgewiesen.</li>
	 *   <li>Für die verbleibenden, noch unbekannten schulkindIds werden die zugehörigen
	 *       XSchule-Dokumente ebenfalls außerhalb einer Transaktion vom Remote-Service abgerufen.</li>
	 *   <li>Dokumente und Bewerbungen werden atomar in einer einzigen Transaktion persistiert.</li>
	 * </ol>
	 * Eine {@link ApiOperationException} mit Status 409 wird geworfen, wenn eine schulkindId doppelt im Remote-Ergebnis
	 * vorkommt, ebenso bei Fehlern in der Kommunikation mit dem Remote-Service oder bei ungültigen Remote-Daten, siehe
	 * {@link ErfolgreicheBewerbungenClient#getAllBewerbungen()}.
	 *
	 * @return ein {@link SyncResult} mit den neu angelegten Einträgen und den übersprungenen schulkindIds
	 */
	public SyncResult sync() {
		final var responsesAll = erfolgreicheBewerbungenClient.getAllBewerbungen();
		validateNoDuplicatesRemote(responsesAll);

		final var existingIds = repository.findAllIdSchulkindSchulbewerbung();
		final var partitioned = responsesAll.stream()
				.collect(Collectors.partitioningBy(b -> existingIds.contains(b.schulkindId())));
		final var skipped = partitioned.get(true).stream()
				.map(ErfolgreicheBewerbungResponse::schulkindId)
				.toList();

		final var responsesNew = partitioned.get(false);
		if (responsesNew.isEmpty()) {
			return new SyncResult(List.of(), skipped);
		}
		final var bewerbungenNew = fetchDokumente(responsesNew);

		return TransactionSupport.transactional(() -> {
			final String now = nowUtc();
			final var created = persistBewerbungen(bewerbungenNew, now);
			return new SyncResult(created, skipped);
		});
	}

	/**
	 * Ruft für die übergebenen Bewerbungen jeweils das zugehörige XSchule-Dokument vom Remote-Service ab.
	 *
	 * @param bewerbungen die Bewerbungen, für die Dokumente abgerufen werden sollen
	 * @return Liste von {@link BewerbungWithDocument}-Paaren, in der Reihenfolge der Eingabe
	 */
	private List<BewerbungWithDocument> fetchDokumente(final List<ErfolgreicheBewerbungResponse> bewerbungen) {
		return bewerbungen.stream()
				.map(b -> new BewerbungWithDocument(b, erfolgreicheBewerbungenClient.getXSchule(b.schulkindId())))
				.toList();
	}

	/**
	 * Legt für die übergebenen Bewerbungen zuerst die XSchule-Dokumente und anschließend die
	 * Bewerbungs-Einträge an. Muss innerhalb einer Transaktion aufgerufen werden.
	 * <p>
	 * Die Zuordnung von Dokument zu Bewerbung erfolgt über den Index und setzt voraus, dass
	 * {@link SchulwechselDokumentService#createAll(List)} die Reihenfolge der Eingabe beibehält.
	 *
	 * @param bewerbungen     die noch nicht bekannten Bewerbungen mit ihren Dokumenten
	 * @param now             der Zeitstempel für createdAt und lastModified
	 * @return die erstellten Einträge als API-Modelle, in derselben Reihenfolge wie die Eingabe
	 */
	private List<SchulwechselErfolgreicheBewerbung> persistBewerbungen(final List<BewerbungWithDocument> bewerbungen, final String now) {
		final var dokumentRequests = bewerbungen.stream()
				.map(b -> createRequestDokument(b.bewerbungResponse().schulkindId(), b.xmlDocument(), now))
				.toList();
		final var dokumente = dokumentService.createAll(dokumentRequests);

		final var bewerbungRequests = IntStream.range(0, bewerbungen.size())
				.mapToObj(i -> createRequestBewerbung(bewerbungen.get(i).bewerbungResponse().schulkindId(), dokumente.get(i).id, now))
				.toList();
		return createAll(bewerbungRequests);
	}

	private void validateStatus(final Integer idStatus) {
		if (StatusSchulwechselErfolgreicheBewerbung.getByIdOrNull(idStatus) == null) {
			throw new ApiOperationException(
					Response.Status.BAD_REQUEST,
					INVALID_STATUS_MESSAGE.formatted(idStatus)
			);
		}
	}

	private static SchulwechselDokumentCreateRequest createRequestDokument(final String schulkindId, final String xmlDocument, final String now) {
		final var request = new SchulwechselDokumentCreateRequest();
		request.fileName = DOKUMENT_FILE_NAME_FORMAT.formatted(schulkindId);
		request.xmlDocument = xmlDocument;
		request.createdAt = now;
		request.lastModified = now;
		return request;
	}

	private static SchulwechselErfolgreicheBewerbungCreateRequest createRequestBewerbung(final String schulkindId, final long idDocument, final String now) {
		final var request = new SchulwechselErfolgreicheBewerbungCreateRequest();
		request.idSchulkindSchulbewerbung = schulkindId;
		request.idStatus = StatusSchulwechselErfolgreicheBewerbung.NEU.getId();
		request.lastModified = now;
		request.idDocument = idDocument;
		return request;
	}

	private static void validateNoDuplicatesRemote(final List<ErfolgreicheBewerbungResponse> bewerbungen) {
		final Set<String> remoteIds = new HashSet<>();
		for (final var b : bewerbungen) {
			final var schulkindId = b.schulkindId();
			if (!remoteIds.add(schulkindId)) {
				throw new ApiOperationException(
						Response.Status.CONFLICT,
						DUPLICATE_SCHULKIND_ID_MESSAGE.formatted(schulkindId)
				);
			}
		}
	}

	private static boolean hasDokument(final DTOSchulwechselErfolgreicheBewerbung bewerbung) {
		return bewerbung.idDocument != KEIN_DOKUMENT;
	}

	private static void validateNeuaufnahme(final DTOSchulwechselErfolgreicheBewerbung bewerbung) {
		if (bewerbung.status != StatusSchulwechselErfolgreicheBewerbung.NEU) {
			throw new ApiOperationException(Response.Status.CONFLICT, BEWERBUNG_NOT_NEU_MESSAGE.formatted(bewerbung.id));
		}
		if (bewerbung.idSchueler != null) {
			throw new ApiOperationException(Response.Status.CONFLICT, BEWERBUNG_ALREADY_LINKED_MESSAGE.formatted(bewerbung.id));
		}
		if (!hasDokument(bewerbung)) {
			throw new ApiOperationException(Response.Status.CONFLICT, BEWERBUNG_WITHOUT_DOKUMENT_MESSAGE.formatted(bewerbung.id));
		}
	}

	/**
	 * Legt für die angegebene erfolgreiche Bewerbung einen neuen Schüler an und verknüpft ihn mit der Bewerbung.
	 * <p>
	 * Alle Prüfungen, das Lesen des Dokuments und die Bestimmung des Ziels finden vor der Transaktion statt. In der
	 * Transaktion wird der Schüler angelegt und die Bewerbung danach durch ein einziges bedingtes Update atomar verknüpft und
	 * auf AUFGENOMMEN gesetzt, sofern sie noch den Status NEU hat und keinen Schüler besitzt. Ruft ein
	 * zweiter Aufruf gleichzeitig dieselbe Bewerbung auf, endet er in der Regel mit Status 409, teilweise stattdessen mit Status 500.
	 * In beiden Fällen bleibt nichts zurück: Die Transaktion wird samt dem neu angelegten Schüler zurückgerollt.
	 * <p>
	 * Fachliche Fehler werden als {@link ApiOperationException} mit ihrer deutschen Meldung weitergegeben. Unerwartete
	 * Fehler (z. B. Datenbankfehler) werden nicht abgefangen und vom zentralen Exception-Mapper protokolliert und mit
	 * Status 500 beantwortet. Protokolliert wird hier nur ein nicht lesbares XSchule-Dokument, und zwar mit der ID der
	 * Bewerbung und der Fehlerklasse, ohne Dokumentinhalt.
	 * <p>
	 * Die {@link ApiOperationException} trägt folgende Status: 404, wenn die Bewerbung nicht existiert. 409, wenn die
	 * Bewerbung nicht den Status NEU hat, bereits mit einem Schüler verknüpft ist, kein Dokument vorhanden ist, der Schüler
	 * bereits existiert, der Schuljahresabschnitt fehlt oder der Zustandswechsel gescheitert ist (auch bei gleichzeitigem
	 * Aufruf, dort bei gleichzeitiger ID-Kollision stattdessen 500). 400, wenn das Dokument nicht gelesen oder abgebildet
	 * werden kann oder die Daten ungültig sind. Unerwartete Fehler (auch bei gleichzeitiger ID-Kollision der Schüler-ID)
	 * führen zu Status 500 durch den zentralen Exception-Mapper.
	 *
	 * @param idBewerbung die ID der erfolgreichen Bewerbung
	 *
	 * @return die aktualisierte Bewerbung als API-Modell
	 */
	public SchulwechselErfolgreicheBewerbung createSchuelerFromBewerbung(final long idBewerbung) {
		try {
			final var bewerbung = findBewerbung(idBewerbung);
			validateNeuaufnahme(bewerbung);
			final var data = readSchuelerData(bewerbung);
			final var target = this.neuaufnahmeTargetService.determineNeuaufnahmeTarget();
			return TransactionSupport.transactional(() -> createAndLinkSchueler(idBewerbung, data, target));
		} catch (final XSchuleMappingException e) {
			throw new ApiOperationException(Response.Status.BAD_REQUEST, e.getMessage());
		} catch (final XSchuleDeserializerException e) {
			logUnreadableDocument(idBewerbung, e);
			throw new ApiOperationException(Response.Status.BAD_REQUEST, e.getMessage());
		}
	}

	/**
	 * Protokolliert, dass das XSchule-Dokument einer Bewerbung nicht gelesen werden konnte, mit der ID der Bewerbung und der
	 * Fehlerklasse der Ursache, aber ohne Dokumentinhalt.
	 *
	 * @param idBewerbung die ID der Bewerbung
	 * @param e           die Exception beim Lesen des Dokuments
	 */
	private static void logUnreadableDocument(final long idBewerbung, final XSchuleDeserializerException e) {
		final var cause = (e.getCause() != null) ? e.getCause().getClass().getName() : KEINE_URSACHE;
		Logger.global().logLn(LogLevel.WARNING, UNREADABLE_DOCUMENT_LOG_MESSAGE.formatted(idBewerbung, cause));
	}

	/**
	 * Legt den Schüler an und verknüpft ihn als letzten Schritt mit der Bewerbung, die dabei auf AUFGENOMMEN gesetzt wird.
	 *
	 * Hat sich die Bewerbung inzwischen geändert, ist sie also bereits mit einem Schüler verknüpft oder nicht mehr im
	 * Status NEU, wird eine {@link ApiOperationException} mit Status 409 geworfen.
	 *
	 * @param idBewerbung die ID der Bewerbung
	 * @param data        die Schülerdaten aus dem Dokument
	 * @param target      das Ziel der Neuaufnahme
	 *
	 * @return die aktualisierte Bewerbung als API-Modell
	 */
	private SchulwechselErfolgreicheBewerbung createAndLinkSchueler(final long idBewerbung, final XSchuleSchuelerData data,
			final NeuaufnahmeTarget target) {
		final var entity = findBewerbung(idBewerbung);
		final long idSchueler = this.neuaufnahmeService.create(data, target);
		final var lastModified = nowUtc();
		if (!this.repository.markAufgenommenIfNeu(idBewerbung, idSchueler, lastModified)) {
			throw new ApiOperationException(Response.Status.CONFLICT, BEWERBUNG_CHANGED_MESSAGE.formatted(idBewerbung));
		}
		return this.mapper.toApi(toAufgenommen(entity, idSchueler, lastModified));
	}

	/**
	 * Liefert den aktuellen Zeitpunkt in UTC auf die Sekunde genau im Format der Datenbank (yyyy-MM-dd HH:mm:ss).
	 * Die Spalte last_modified ist als UTC definiert, das Frontend rechnet für die Anzeige in die lokale Zeitzone um.
	 *
	 * @return der aktuelle Zeitpunkt als Zeitstempel-String in UTC
	 */
	private static String nowUtc() {
		return JSONMapper.tsFormatter.format(ZonedDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.SECONDS));
	}

	/**
	 * Erzeugt eine nicht verwaltete Kopie der Bewerbung im Zustand nach der Aufnahme. Die geladene Entität bleibt
	 * unverändert, damit die Persistenzschicht sie nicht zusätzlich zum bedingten Update schreibt.
	 *
	 * @param bewerbung    die geladene Bewerbung
	 * @param idSchueler   die ID des angelegten Schülers
	 * @param lastModified der Zeitstempel der Aufnahme
	 *
	 * @return die Kopie mit Schüler, Status AUFGENOMMEN und neuem Zeitstempel
	 */
	private static DTOSchulwechselErfolgreicheBewerbung toAufgenommen(final DTOSchulwechselErfolgreicheBewerbung bewerbung,
			final long idSchueler, final String lastModified) {
		final var result = new DTOSchulwechselErfolgreicheBewerbung(bewerbung.id, StatusSchulwechselErfolgreicheBewerbung.AUFGENOMMEN,
				lastModified, bewerbung.idDocument, bewerbung.idSchulkindSchulbewerbung);
		result.idSchueler = idSchueler;
		return result;
	}

	/**
	 * Lädt die Bewerbung mit der angegebenen ID. Existiert sie nicht, wird eine {@link ApiOperationException} mit
	 * Status 404 geworfen.
	 *
	 * @param id die ID der Bewerbung
	 *
	 * @return die Bewerbung
	 */
	private DTOSchulwechselErfolgreicheBewerbung findBewerbung(final long id) {
		return this.repository.findById(id)
				.orElseThrow(() -> new ApiOperationException(Response.Status.NOT_FOUND, BEWERBUNG_NOT_FOUND_MESSAGE.formatted(id)));
	}

	/**
	 * Liest das XSchule-Dokument der Bewerbung und bildet es auf die Schülerdaten ab.
	 *
	 * @param bewerbung die Bewerbung
	 *
	 * @return die Schülerdaten aus dem Dokument
	 *
	 * @throws XSchuleDeserializerException wenn das Dokument nicht gelesen werden kann
	 * @throws XSchuleMappingException      wenn die Daten des Dokuments nicht abgebildet werden können
	 */
	private XSchuleSchuelerData readSchuelerData(final DTOSchulwechselErfolgreicheBewerbung bewerbung)
			throws XSchuleDeserializerException, XSchuleMappingException {
		final SchulwechselDokument dokument;
		try {
			dokument = this.dokumentService.getById(bewerbung.idDocument);
		} catch (final RepositoryException e) {
			throw new ApiOperationException(Response.Status.CONFLICT, DOKUMENT_NOT_FOUND_MESSAGE.formatted(bewerbung.id));
		}
		return XSchuleMapper.toSchuelerData(this.deserializer.deserialize(dokument.xmlDocument));
	}

	private record BewerbungWithDocument(
			ErfolgreicheBewerbungResponse bewerbungResponse,
			String xmlDocument
	) {
	}
}
