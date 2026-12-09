package de.svws_nrw.service.schulwechsel.erfolgreiche_bewerbung;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

import de.svws_nrw.core.data.schule.SchulwechselDokument;
import de.svws_nrw.core.data.schule.SchulwechselErfolgreicheBewerbung;
import de.svws_nrw.core.types.schule.StatusSchulwechselErfolgreicheBewerbung;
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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.core.Response.Status;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SchulwechselErfolgreicheBewerbungServiceTest {

	@Mock
	private SchulwechselErfolgreicheBewerbungRepository repository;

	@Mock
	private SchulwechselErfolgreicheBewerbungMapper mapper;

	@Mock
	private SchulwechselDokumentService dokumentService;

	@Mock
	private ErfolgreicheBewerbungenClient erfolgreicheBewerbungenClient;

	@Mock
	private XSchuleSchuelerWechselDeserializer deserializer;

	@Mock
	private SchulwechselNeuaufnahmeService neuaufnahmeService;

	@Mock
	private NeuaufnahmeTargetService neuaufnahmeTargetService;

	private SchulwechselErfolgreicheBewerbungService service;

	private MockedStatic<TransactionSupport> transactionSupportMock;

	private MockedStatic<XSchuleMapper> xschuleMapperMock;

	private final AtomicBoolean inTransaction = new AtomicBoolean(false);

	private static final XSchuleSchuelerData DATA =
			new XSchuleSchuelerData("Ackermann", "Erika", "Erika", null, 3, "2019-11-17", null, null);

	private static final NeuaufnahmeTarget TARGET = new NeuaufnahmeTarget(7L, 2027, 3L);

	private static final String LAST_MODIFIED_OLD = "2020-01-01 00:00:00";

	@BeforeEach
	void setUp() {
		service = new SchulwechselErfolgreicheBewerbungService(repository, mapper, dokumentService, erfolgreicheBewerbungenClient, deserializer,
				neuaufnahmeService, neuaufnahmeTargetService);
		transactionSupportMock = mockStatic(TransactionSupport.class);
		transactionSupportMock.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<?>>any()))
				.thenAnswer(invocation -> {
					inTransaction.set(true);
					try {
						return invocation.getArgument(0, Supplier.class).get();
					} finally {
						inTransaction.set(false);
					}
				});
		transactionSupportMock.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Runnable>any()))
				.thenAnswer(invocation -> {
					invocation.getArgument(0, Runnable.class).run();
					return null;
				});
		xschuleMapperMock = mockStatic(XSchuleMapper.class);
	}

	@AfterEach
	void tearDown() {
		xschuleMapperMock.close();
		transactionSupportMock.close();
	}

	// -------------------------------------------------------------------------
	// Hilfsmethoden
	// -------------------------------------------------------------------------

	private static SchulwechselDokument createDokument(final long id) {
		final var dokument = new SchulwechselDokument();
		dokument.id = id;
		return dokument;
	}

	private static DTOSchulwechselErfolgreicheBewerbung createBewerbung(final long id) {
		return new DTOSchulwechselErfolgreicheBewerbung(id, StatusSchulwechselErfolgreicheBewerbung.NEU, LAST_MODIFIED_OLD, id + 100, "schulkind-" + id);
	}

	private void stubFindById(final DTOSchulwechselErfolgreicheBewerbung bewerbung) {
		when(repository.findById(bewerbung.id)).thenReturn(Optional.of(bewerbung));
	}

	/**
	 * Stubbt das Lesen des Dokuments bis zur Deserialisierung. Das deserialisierte Objekt ist {@code null}, es wird nur durchgereicht.
	 *
	 * @param bewerbung die Bewerbung, deren Dokument gelesen wird
	 *
	 * @throws XSchuleDeserializerException wird nur durch die Signatur von {@code deserialize} verlangt
	 */
	private void stubDokumentRead(final DTOSchulwechselErfolgreicheBewerbung bewerbung) throws XSchuleDeserializerException {
		final var dokument = createDokument(bewerbung.idDocument);
		dokument.xmlDocument = "<xml id=\"" + bewerbung.id + "\"/>";
		when(dokumentService.getById(bewerbung.idDocument)).thenReturn(dokument);
		when(deserializer.deserialize(dokument.xmlDocument)).thenReturn(null);
	}

	private void stubMapping() {
		xschuleMapperMock.when(() -> XSchuleMapper.toSchuelerData(any())).thenReturn(DATA);
	}

	/**
	 * Stubbt alle Schritte bis einschließlich der Zielbestimmung.
	 *
	 * @param bewerbung die Bewerbung, die verarbeitet wird
	 *
	 * @throws XSchuleDeserializerException wird nur durch die Signatur von {@code deserialize} verlangt
	 */
	private void stubBeforeTransaction(final DTOSchulwechselErfolgreicheBewerbung bewerbung) throws XSchuleDeserializerException {
		stubFindById(bewerbung);
		stubDokumentRead(bewerbung);
		stubMapping();
		when(neuaufnahmeTargetService.determineNeuaufnahmeTarget()).thenReturn(TARGET);
	}

	private ApiOperationException callExpectingError(final long idBewerbung) {
		final Throwable thrown = catchThrowable(() -> service.createSchuelerFromBewerbung(idBewerbung));
		assertThat(thrown).isInstanceOf(ApiOperationException.class);
		return (ApiOperationException) thrown;
	}

	private void setupCreateAll() {
		when(repository.create(anyList())).thenAnswer(inv -> inv.getArgument(0));
		when(mapper.toApi(any())).thenReturn(new SchulwechselErfolgreicheBewerbung());
	}

	// -------------------------------------------------------------------------
	// sync
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("sync | Dokument-Requests werden in Eingabe-Reihenfolge an createAll übergeben")
	void sync_dokumentRequestsWerdenInEingabeReihenfolgeUebergeben() {
		when(erfolgreicheBewerbungenClient.getAllBewerbungen()).thenReturn(List.of(
				new ErfolgreicheBewerbungResponse("schulkind-A", null, "neu"),
				new ErfolgreicheBewerbungResponse("schulkind-B", null, "neu"),
				new ErfolgreicheBewerbungResponse("schulkind-C", null, "neu")
		));
		when(erfolgreicheBewerbungenClient.getXSchule(anyString())).thenReturn("<xml/>");
		when(repository.findAllIdSchulkindSchulbewerbung()).thenReturn(Set.of());
		when(dokumentService.createAll(anyList())).thenReturn(List.of(
				createDokument(10L), createDokument(11L), createDokument(12L)
		));
		setupCreateAll();

		service.sync();

		final ArgumentCaptor<List<SchulwechselDokumentCreateRequest>> captor = ArgumentCaptor.forClass(List.class);
		verify(dokumentService).createAll(captor.capture());

		assertThat(captor.getValue())
				.hasSize(3)
				.satisfies(requests -> {
					assertThat(requests.get(0).fileName).contains("schulkind-A");
					assertThat(requests.get(1).fileName).contains("schulkind-B");
					assertThat(requests.get(2).fileName).contains("schulkind-C");
				});
	}

	@Test
	@DisplayName("sync | Jede Bewerbung wird mit dem Dokument an gleicher Indexposition verknüpft")
	void sync_bewerbungenWerdenMitDokumentAnGleicherIndexpositionVerknuepft() {
		when(erfolgreicheBewerbungenClient.getAllBewerbungen()).thenReturn(List.of(
				new ErfolgreicheBewerbungResponse("schulkind-A", null, "neu"),
				new ErfolgreicheBewerbungResponse("schulkind-B", null, "neu"),
				new ErfolgreicheBewerbungResponse("schulkind-C", null, "neu")
		));
		when(erfolgreicheBewerbungenClient.getXSchule(anyString())).thenReturn("<xml/>");
		when(repository.findAllIdSchulkindSchulbewerbung()).thenReturn(Set.of());
		when(dokumentService.createAll(anyList())).thenReturn(List.of(
				createDokument(10L), createDokument(11L), createDokument(12L)
		));
		setupCreateAll();

		service.sync();

		final ArgumentCaptor<SchulwechselErfolgreicheBewerbungCreateRequest> captor =
				ArgumentCaptor.forClass(SchulwechselErfolgreicheBewerbungCreateRequest.class);
		verify(mapper, times(3)).toDomain(captor.capture());

		final var requests = captor.getAllValues();
		assertThat(requests)
				.extracting(r -> r.idSchulkindSchulbewerbung, r -> r.idDocument)
				.containsExactly(tuple("schulkind-A", 10L), tuple("schulkind-B", 11L), tuple("schulkind-C", 12L));
	}

	@Test
	@DisplayName("sync | Bereits bekannte Einträge werden übersprungen")
	void sync_bereitsBekannteBewerbungenWerdenUebersprungen() {
		when(erfolgreicheBewerbungenClient.getAllBewerbungen()).thenReturn(List.of(
				new ErfolgreicheBewerbungResponse("schulkind-A", null, "neu"),
				new ErfolgreicheBewerbungResponse("schulkind-B", null, "neu"),
				new ErfolgreicheBewerbungResponse("schulkind-C", null, "neu")
		));
		when(erfolgreicheBewerbungenClient.getXSchule(anyString())).thenReturn("<xml/>");
		when(repository.findAllIdSchulkindSchulbewerbung()).thenReturn(Set.of("schulkind-B"));
		when(dokumentService.createAll(anyList())).thenReturn(List.of(
				createDokument(10L), createDokument(11L)
		));
		setupCreateAll();

		final var ergebnis = service.sync();

		assertThat(ergebnis.erstellt()).hasSize(2);
		assertThat(ergebnis.uebersprungen()).containsExactly("schulkind-B");
	}

	@Test
	@DisplayName("sync | Leere Remote-Liste ergibt leeres SyncErgebnis")
	void sync_leereRemoteListe_ergebnisLeer() {
		when(erfolgreicheBewerbungenClient.getAllBewerbungen()).thenReturn(List.of());
		when(repository.findAllIdSchulkindSchulbewerbung()).thenReturn(Set.of());

		final var ergebnis = service.sync();

		assertThat(ergebnis.erstellt()).isEmpty();
		assertThat(ergebnis.uebersprungen()).isEmpty();
	}

	// -------------------------------------------------------------------------
	// createSchuelerFromBewerbung
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("createSchuelerFromBewerbung | Erfolg: Schüler angelegt, Bewerbung verknüpft und aufgenommen")
	void createSchuelerFromBewerbung_success() throws Exception {
		final var bewerbung = createBewerbung(1L);
		final var api = new SchulwechselErfolgreicheBewerbung();
		stubBeforeTransaction(bewerbung);
		when(neuaufnahmeService.create(DATA, TARGET)).thenReturn(99L);
		when(repository.markAufgenommenIfNeu(eq(1L), eq(99L), anyString())).thenReturn(true);
		when(mapper.toApi(any(DTOSchulwechselErfolgreicheBewerbung.class))).thenReturn(api);

		final var result = service.createSchuelerFromBewerbung(1L);

		assertThat(result).isSameAs(api);
		final var captor = ArgumentCaptor.forClass(DTOSchulwechselErfolgreicheBewerbung.class);
		verify(mapper).toApi(captor.capture());
		final var aufgenommen = captor.getValue();
		assertThat(aufgenommen)
				.extracting(x -> x.id, x -> x.idSchueler, x -> x.status)
				.containsExactly(1L, 99L, StatusSchulwechselErfolgreicheBewerbung.AUFGENOMMEN);
		assertThat(aufgenommen.lastModified).isNotEqualTo(LAST_MODIFIED_OLD).matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}");
		assertThat(aufgenommen)
				.extracting(x -> x.idDocument, x -> x.idSchulkindSchulbewerbung)
				.containsExactly(bewerbung.idDocument, bewerbung.idSchulkindSchulbewerbung);
	}

	@Test
	@DisplayName("createSchuelerFromBewerbung | Der Zeitstempel im Update und in der Antwort ist derselbe, die geladene Bewerbung bleibt unverändert")
	void createSchuelerFromBewerbung_success_sameTimestampAndManagedEntityUntouched() throws Exception {
		final var bewerbung = createBewerbung(1L);
		stubBeforeTransaction(bewerbung);
		when(neuaufnahmeService.create(DATA, TARGET)).thenReturn(99L);
		final var lastModifiedCaptor = ArgumentCaptor.forClass(String.class);
		when(repository.markAufgenommenIfNeu(eq(1L), eq(99L), lastModifiedCaptor.capture())).thenReturn(true);
		when(mapper.toApi(any(DTOSchulwechselErfolgreicheBewerbung.class))).thenReturn(new SchulwechselErfolgreicheBewerbung());

		service.createSchuelerFromBewerbung(1L);

		final var captor = ArgumentCaptor.forClass(DTOSchulwechselErfolgreicheBewerbung.class);
		verify(mapper).toApi(captor.capture());
		assertThat(captor.getValue()).isNotSameAs(bewerbung);
		assertThat(captor.getValue().lastModified).isEqualTo(lastModifiedCaptor.getValue());
		assertThat(bewerbung)
				.extracting(x -> x.status, x -> x.idSchueler, x -> x.lastModified)
				.containsExactly(StatusSchulwechselErfolgreicheBewerbung.NEU, null, LAST_MODIFIED_OLD);
	}

	@Test
	@DisplayName("createSchuelerFromBewerbung | Unbekannte ID ergibt 404")
	void createSchuelerFromBewerbung_unknownId_throwsNotFound() {
		when(repository.findById(1L)).thenReturn(Optional.empty());

		final var e = callExpectingError(1L);

		assertThat(e)
				.extracting(ApiOperationException::getStatus, ApiOperationException::getMessage)
				.containsExactly(Status.NOT_FOUND, "Die erfolgreiche Bewerbung mit der ID 1 wurde nicht gefunden.");
		verifyNoInteractions(neuaufnahmeService, neuaufnahmeTargetService);
	}

	@Test
	@DisplayName("createSchuelerFromBewerbung | Status nicht NEU ergibt 409")
	void createSchuelerFromBewerbung_statusNotNeu_throwsConflict() {
		final var bewerbung = createBewerbung(1L);
		bewerbung.status = StatusSchulwechselErfolgreicheBewerbung.AUFGENOMMEN;
		stubFindById(bewerbung);

		final var e = callExpectingError(1L);

		assertThat(e)
				.extracting(ApiOperationException::getStatus, ApiOperationException::getMessage)
				.containsExactly(Status.CONFLICT, "Die erfolgreiche Bewerbung mit der ID 1 hat nicht den Status NEU.");
		verifyNoInteractions(neuaufnahmeService, neuaufnahmeTargetService);
		verify(repository, never()).markAufgenommenIfNeu(anyLong(), anyLong(), anyString());
	}

	@Test
	@DisplayName("createSchuelerFromBewerbung | Bereits verknüpfte Bewerbung ergibt 409")
	void createSchuelerFromBewerbung_alreadyLinked_throwsConflict() {
		final var bewerbung = createBewerbung(1L);
		bewerbung.idSchueler = 5L;
		stubFindById(bewerbung);

		final var e = callExpectingError(1L);

		assertThat(e)
				.extracting(ApiOperationException::getStatus, ApiOperationException::getMessage)
				.containsExactly(Status.CONFLICT, "Die erfolgreiche Bewerbung mit der ID 1 ist bereits mit einem Schüler verknüpft.");
		verifyNoInteractions(neuaufnahmeService, neuaufnahmeTargetService);
		verify(repository, never()).markAufgenommenIfNeu(anyLong(), anyLong(), anyString());
	}

	@Test
	@DisplayName("createSchuelerFromBewerbung | Fehlendes Dokument ergibt 409")
	void createSchuelerFromBewerbung_noDokument_throwsConflict() {
		final var bewerbung = new DTOSchulwechselErfolgreicheBewerbung(1L, StatusSchulwechselErfolgreicheBewerbung.NEU, LAST_MODIFIED_OLD, 0L, "schulkind-1");
		stubFindById(bewerbung);

		final var e = callExpectingError(1L);

		assertThat(e)
				.extracting(ApiOperationException::getStatus, ApiOperationException::getMessage)
				.containsExactly(Status.CONFLICT, "Für die erfolgreiche Bewerbung mit der ID 1 ist kein Dokument vorhanden.");
		verifyNoInteractions(dokumentService, neuaufnahmeService, neuaufnahmeTargetService);
		verify(repository, never()).markAufgenommenIfNeu(anyLong(), anyLong(), anyString());
	}

	@Test
	@DisplayName("createSchuelerFromBewerbung | Dokument nicht in der Datenbank ergibt 409 mit fester Meldung")
	void createSchuelerFromBewerbung_dokumentNotFound_throwsConflict() {
		final var bewerbung = createBewerbung(1L);
		stubFindById(bewerbung);
		when(dokumentService.getById(bewerbung.idDocument)).thenThrow(new RepositoryException("interne Details xyz"));

		final var e = callExpectingError(1L);

		assertThat(e)
				.extracting(ApiOperationException::getStatus, ApiOperationException::getMessage)
				.containsExactly(Status.CONFLICT, "Das Dokument zur erfolgreichen Bewerbung mit der ID 1 wurde nicht gefunden.");
		verifyNoInteractions(neuaufnahmeService, neuaufnahmeTargetService);
	}

	@Test
	@DisplayName("createSchuelerFromBewerbung | Nicht lesbares Dokument ergibt 400 mit fester Meldung")
	void createSchuelerFromBewerbung_unreadableDokument_throwsBadRequest_withFixedMessage() throws Exception {
		final var bewerbung = createBewerbung(1L);
		stubFindById(bewerbung);
		final var dokument = createDokument(bewerbung.idDocument);
		dokument.xmlDocument = "<kaputt/>";
		when(dokumentService.getById(bewerbung.idDocument)).thenReturn(dokument);
		when(deserializer.deserialize("<kaputt/>"))
				.thenThrow(new XSchuleDeserializerException("Das XSchule-Dokument konnte nicht gelesen werden.", new RuntimeException("jaxb xyz")));

		final var e = callExpectingError(1L);

		assertThat(e)
				.extracting(ApiOperationException::getStatus, ApiOperationException::getMessage, ApiOperationException::getCause)
				.containsExactly(Status.BAD_REQUEST, "Das XSchule-Dokument konnte nicht gelesen werden.", null);
		assertThat(e.getMessage()).doesNotContain("xyz");
		verifyNoInteractions(neuaufnahmeService, neuaufnahmeTargetService);
	}

	@Test
	@DisplayName("createSchuelerFromBewerbung | Nicht lesbares Dokument ohne Ursache ergibt 400")
	void createSchuelerFromBewerbung_unreadableDokumentWithoutCause_throwsBadRequest() throws Exception {
		final var bewerbung = createBewerbung(1L);
		stubFindById(bewerbung);
		final var dokument = createDokument(bewerbung.idDocument);
		dokument.xmlDocument = "<kaputt/>";
		when(dokumentService.getById(bewerbung.idDocument)).thenReturn(dokument);
		when(deserializer.deserialize("<kaputt/>"))
				.thenThrow(new XSchuleDeserializerException("Das XSchule-Dokument konnte nicht gelesen werden.", null));

		final var e = callExpectingError(1L);

		assertThat(e)
				.extracting(ApiOperationException::getStatus, ApiOperationException::getMessage)
				.containsExactly(Status.BAD_REQUEST, "Das XSchule-Dokument konnte nicht gelesen werden.");
	}

	@Test
	@DisplayName("createSchuelerFromBewerbung | Unvollständiges Dokument ergibt 400 mit der Meldung der Abbildung")
	void createSchuelerFromBewerbung_incompleteDokument_throwsBadRequest() throws Exception {
		final var bewerbung = createBewerbung(1L);
		stubFindById(bewerbung);
		stubDokumentRead(bewerbung);
		xschuleMapperMock.when(() -> XSchuleMapper.toSchuelerData(any())).thenThrow(new XSchuleMappingException("Das Geburtsdatum fehlt."));

		final var e = callExpectingError(1L);

		assertThat(e)
				.extracting(ApiOperationException::getStatus, ApiOperationException::getMessage)
				.containsExactly(Status.BAD_REQUEST, "Das Geburtsdatum fehlt.");
		verifyNoInteractions(neuaufnahmeService, neuaufnahmeTargetService);
	}

	@Test
	@DisplayName("createSchuelerFromBewerbung | Fehlender Schuljahresabschnitt ergibt 409 ohne Anlegen")
	void createSchuelerFromBewerbung_noSchuljahresabschnitt_throwsConflict_withoutCreate() throws Exception {
		final var bewerbung = createBewerbung(1L);
		stubFindById(bewerbung);
		stubDokumentRead(bewerbung);
		stubMapping();
		when(neuaufnahmeTargetService.determineNeuaufnahmeTarget())
				.thenThrow(new ApiOperationException(Status.CONFLICT, "Der erste Schuljahresabschnitt des Schuljahres 2027 existiert noch nicht."));

		final var e = callExpectingError(1L);

		assertThat(e)
				.extracting(ApiOperationException::getStatus, ApiOperationException::getMessage)
				.containsExactly(Status.CONFLICT, "Der erste Schuljahresabschnitt des Schuljahres 2027 existiert noch nicht.");
		assertThat(bewerbung.status).isEqualTo(StatusSchulwechselErfolgreicheBewerbung.NEU);
		verify(neuaufnahmeService, never()).create(any(), any());
		verify(repository, never()).markAufgenommenIfNeu(anyLong(), anyLong(), anyString());
	}

	@Test
	@DisplayName("createSchuelerFromBewerbung | Duplikat ergibt 409, Bewerbung bleibt unverändert")
	void createSchuelerFromBewerbung_duplicate_throwsConflict_entityUnchanged() throws Exception {
		final var bewerbung = createBewerbung(1L);
		stubBeforeTransaction(bewerbung);
		when(neuaufnahmeService.create(DATA, TARGET)).thenThrow(new ApiOperationException(Status.CONFLICT, "Es existiert bereits ein Schüler."));

		final var e = callExpectingError(1L);

		assertThat(e)
				.extracting(ApiOperationException::getStatus, ApiOperationException::getMessage)
				.containsExactly(Status.CONFLICT, "Es existiert bereits ein Schüler.");
		assertThat(bewerbung)
				.extracting(x -> x.status, x -> x.idSchueler, x -> x.lastModified)
				.containsExactly(StatusSchulwechselErfolgreicheBewerbung.NEU, null, LAST_MODIFIED_OLD);
		verify(repository, never()).markAufgenommenIfNeu(anyLong(), anyLong(), anyString());
	}

	@Test
	@DisplayName("createSchuelerFromBewerbung | Fehlgeschlagene Validierung beim Anlegen ergibt 400")
	void createSchuelerFromBewerbung_createFailsValidation_throwsBadRequest() throws Exception {
		final var bewerbung = createBewerbung(1L);
		stubBeforeTransaction(bewerbung);
		when(neuaufnahmeService.create(DATA, TARGET)).thenThrow(new ApiOperationException(Status.BAD_REQUEST, "Der Nachname darf nicht leer sein."));

		final var e = callExpectingError(1L);

		assertThat(e)
				.extracting(ApiOperationException::getStatus, ApiOperationException::getMessage)
				.containsExactly(Status.BAD_REQUEST, "Der Nachname darf nicht leer sein.");
		verify(repository, never()).markAufgenommenIfNeu(anyLong(), anyLong(), anyString());
	}

	@Test
	@DisplayName("createSchuelerFromBewerbung | Scheitert der bedingte Zustandswechsel, ergibt das 409, Bewerbung bleibt unverändert")
	void createSchuelerFromBewerbung_linkGuardFails_throwsConflict_entityUnchanged() throws Exception {
		final var bewerbung = createBewerbung(1L);
		stubBeforeTransaction(bewerbung);
		when(neuaufnahmeService.create(DATA, TARGET)).thenReturn(99L);
		when(repository.markAufgenommenIfNeu(eq(1L), eq(99L), anyString())).thenReturn(false);

		final var e = callExpectingError(1L);

		assertThat(e)
				.extracting(ApiOperationException::getStatus, ApiOperationException::getMessage)
				.containsExactly(Status.CONFLICT, "Die erfolgreiche Bewerbung mit der ID 1 wurde zwischenzeitlich geändert und kann nicht mehr aufgenommen werden.");
		assertThat(bewerbung)
				.extracting(x -> x.status, x -> x.idSchueler, x -> x.lastModified)
				.containsExactly(StatusSchulwechselErfolgreicheBewerbung.NEU, null, LAST_MODIFIED_OLD);
		verify(mapper, never()).toApi(any(DTOSchulwechselErfolgreicheBewerbung.class));
	}

	@Test
	@DisplayName("createSchuelerFromBewerbung | Datenbankfehler beim Zustandswechsel wird unverändert weitergegeben, Bewerbung bleibt unverändert")
	void createSchuelerFromBewerbung_linkThrowsRepositoryException_isPropagated() throws Exception {
		final var bewerbung = createBewerbung(1L);
		stubBeforeTransaction(bewerbung);
		when(neuaufnahmeService.create(DATA, TARGET)).thenReturn(99L);
		final var exception = new RepositoryException("interne Details");
		when(repository.markAufgenommenIfNeu(eq(1L), eq(99L), anyString())).thenThrow(exception);

		final Throwable thrown = catchThrowable(() -> service.createSchuelerFromBewerbung(1L));

		assertThat(thrown).isSameAs(exception);
		assertThat(bewerbung)
				.extracting(x -> x.status, x -> x.idSchueler)
				.containsExactly(StatusSchulwechselErfolgreicheBewerbung.NEU, null);
		verify(mapper, never()).toApi(any(DTOSchulwechselErfolgreicheBewerbung.class));
	}

	@Test
	@DisplayName("createSchuelerFromBewerbung | Der Zustandswechsel läuft nach dem Anlegen des Schülers")
	void createSchuelerFromBewerbung_linkRunsAfterCreate() throws Exception {
		final var bewerbung = createBewerbung(1L);
		stubBeforeTransaction(bewerbung);
		when(neuaufnahmeService.create(DATA, TARGET)).thenReturn(99L);
		when(repository.markAufgenommenIfNeu(eq(1L), eq(99L), anyString())).thenReturn(true);
		when(mapper.toApi(any(DTOSchulwechselErfolgreicheBewerbung.class))).thenReturn(new SchulwechselErfolgreicheBewerbung());

		service.createSchuelerFromBewerbung(1L);

		final var inOrder = inOrder(neuaufnahmeService, repository);
		inOrder.verify(neuaufnahmeService).create(DATA, TARGET);
		inOrder.verify(repository).markAufgenommenIfNeu(eq(1L), eq(99L), anyString());
	}

	@Test
	@DisplayName("createSchuelerFromBewerbung | Der Schüler wird innerhalb der Transaktion angelegt")
	void createSchuelerFromBewerbung_createRunsInsideTransaction() throws Exception {
		final var bewerbung = createBewerbung(1L);
		stubBeforeTransaction(bewerbung);
		final var inTransactionAtCreate = new AtomicBoolean(false);
		final var inTransactionAtLink = new AtomicBoolean(false);
		when(neuaufnahmeService.create(DATA, TARGET)).thenAnswer(invocation -> {
			inTransactionAtCreate.set(inTransaction.get());
			return 99L;
		});
		when(repository.markAufgenommenIfNeu(eq(1L), eq(99L), anyString())).thenAnswer(invocation -> {
			inTransactionAtLink.set(inTransaction.get());
			return true;
		});
		when(mapper.toApi(any(DTOSchulwechselErfolgreicheBewerbung.class))).thenReturn(new SchulwechselErfolgreicheBewerbung());

		service.createSchuelerFromBewerbung(1L);

		// Geprüft wird erst nach dem Aufruf, weil eine Assertion im Stub von der Abschlussgrenze zu einem 500 würde.
		assertThat(inTransactionAtCreate).isTrue();
		assertThat(inTransactionAtLink).isTrue();
		assertThat(inTransaction).isFalse();
	}

	@Test
	@DisplayName("createSchuelerFromBewerbung | Unerwartete RuntimeException wird unverändert weitergegeben und nicht umgeschrieben")
	void createSchuelerFromBewerbung_unexpectedRuntimeException_isPropagated() throws Exception {
		final var bewerbung = createBewerbung(1L);
		stubBeforeTransaction(bewerbung);
		final var exception = new IllegalStateException("interner Zustand");
		when(neuaufnahmeService.create(DATA, TARGET)).thenThrow(exception);

		final Throwable thrown = catchThrowable(() -> service.createSchuelerFromBewerbung(1L));

		assertThat(thrown).isSameAs(exception);
		assertThat(bewerbung)
				.extracting(x -> x.status, x -> x.idSchueler)
				.containsExactly(StatusSchulwechselErfolgreicheBewerbung.NEU, null);
	}

	@Test
	@DisplayName("createSchuelerFromBewerbung | ApiOperationException ohne Meldung behält ihren Status")
	void createSchuelerFromBewerbung_apiOperationExceptionWithoutMessage_keepsStatus() throws Exception {
		final var bewerbung = createBewerbung(1L);
		stubBeforeTransaction(bewerbung);
		when(neuaufnahmeService.create(DATA, TARGET)).thenThrow(new ApiOperationException(Status.CONFLICT));

		final var e = callExpectingError(1L);

		assertThat(e.getStatus()).isEqualTo(Status.CONFLICT);
		assertThat(bewerbung.status).isEqualTo(StatusSchulwechselErfolgreicheBewerbung.NEU);
	}
}
