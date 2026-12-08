package de.svws_nrw.service.schueler.sprachpruefung;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.asd.data.schueler.Sprachpruefung;
import de.svws_nrw.asd.data.schule.Schuljahresabschnitt;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.types.fach.Sprachpruefungniveau;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerSprachpruefungen;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schueler.sprachpruefung.SchuelerSprachpruefungMapper;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schueler.sprachpruefung.SchuelerSprachpruefungRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import de.svws_nrw.service.schueler.SchuelerKlassenKompetenzService;
import de.svws_nrw.service.schule.SchuljahresabschnittService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für den {@link SchuelerSprachpruefungService}.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SchuelerSprachpruefungServiceTest {

	private static final long ID_SCHUELER = 123L;
	private static final long ID_SCHUELER_ANDERER = 456L;
	private static final long ID_ABSCHNITT = 7L;
	private static final long ID_KLASSE = 42L;
	private static final long ID_PRUEFUNG = 5L;
	private static final long ID_PRUEFUNG_UNBEKANNT = 99L;
	private static final int SCHULJAHR = 2024;

	@Mock
	private SchuelerSprachpruefungRepository repository;

	@Mock
	private SchuelerRepository schuelerRepository;

	@Mock
	private SchuelerLernabschnittRepository lernabschnittRepository;

	@Mock
	private SchuljahresabschnittService schuljahresabschnittService;

	@Mock
	private BenutzerKompetenzService benutzerKompetenzService;

	private SchuelerSprachpruefungService service;

	private MockedStatic<TransactionSupport> transactionSupportMock;

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	@BeforeEach
	void setUp() {
		service = new SchuelerSprachpruefungService(
				repository,
				schuelerRepository,
				schuljahresabschnittService,
				new SchuelerKlassenKompetenzService(lernabschnittRepository, benutzerKompetenzService),
				SchuelerSprachpruefungMapper.INSTANCE);
		transactionSupportMock = mockStatic(TransactionSupport.class, withSettings().lenient());
		transactionSupportMock.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<?>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());
		when(schuelerRepository.findById(ID_SCHUELER)).thenReturn(Optional.of(createSchueler()));
		when(schuljahresabschnittService.getById(ID_ABSCHNITT)).thenReturn(createAbschnitt());
		when(lernabschnittRepository.findAktuellBySchuelerID(ID_SCHUELER)).thenReturn(Optional.of(createLernabschnitt()));
		when(lernabschnittRepository.getMapAktuelleBySchuelerIDs(anyCollection())).thenReturn(Map.of(ID_SCHUELER, createLernabschnitt()));
		when(repository.create(any(DTOSchuelerSprachpruefungen.class))).thenAnswer(invocation -> {
			final DTOSchuelerSprachpruefungen entity = invocation.getArgument(0);
			entity.ID = ID_PRUEFUNG;
			return entity;
		});
	}

	@AfterEach
	void tearDown() {
		transactionSupportMock.close();
	}

	private static DTOSchueler createSchueler() {
		final var schueler = new DTOSchueler(ID_SCHUELER, "GU-123", 2, false);
		schueler.Schuljahresabschnitts_ID = ID_ABSCHNITT;
		return schueler;
	}

	private static Schuljahresabschnitt createAbschnitt() {
		final var abschnitt = new Schuljahresabschnitt();
		abschnitt.id = ID_ABSCHNITT;
		abschnitt.schuljahr = SCHULJAHR;
		return abschnitt;
	}

	private static DTOSchuelerLernabschnittsdaten createLernabschnitt() {
		final var lernabschnitt = new DTOSchuelerLernabschnittsdaten(1L, ID_SCHUELER, ID_ABSCHNITT, false, false, 1L);
		lernabschnitt.Klassen_ID = ID_KLASSE;
		return lernabschnitt;
	}

	private static DTOSchuelerSprachpruefungen createEntity(final long id, final long idSchueler, final String sprache) {
		final var entity = new DTOSchuelerSprachpruefungen(id, idSchueler, sprache);
		entity.ASDJahrgang = "09";
		entity.IstHSUPruefung = true;
		entity.Referenzniveau = "B1";
		entity.NotePruefung = 2;
		return entity;
	}

	private static DTOSchuelerSprachpruefungen createEntity() {
		return createEntity(ID_PRUEFUNG, ID_SCHUELER, "IM");
	}

	private void givenPruefung(final DTOSchuelerSprachpruefungen entity) {
		when(repository.findById(entity.ID)).thenReturn(Optional.of(entity));
	}

	private static SchuelerSprachpruefungCreateRequest createRequest(final String sprache) {
		final var request = new SchuelerSprachpruefungCreateRequest();
		request.sprache = sprache;
		return request;
	}

	private static void assertApiOperationException(final Runnable aufruf, final Status status) {
		assertThatThrownBy(aufruf::run)
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", status);
	}

	// ----- Lesen -----

	@Test
	@DisplayName("getMapSprachpruefungen | liefert die Prüfungen je Schüler mit unverändertem Referenzniveau")
	void getMapSprachpruefungen() {
		final var entity = createEntity();
		entity.Referenzniveau = "XY";
		when(repository.getMapBySchuelerIds(List.of(ID_SCHUELER))).thenReturn(Map.of(ID_SCHUELER, List.of(entity)));

		final var result = service.getMapSprachpruefungen(List.of(ID_SCHUELER));

		assertThat(result)
				.containsOnlyKeys(ID_SCHUELER)
				.extractingByKey(ID_SCHUELER, InstanceOfAssertFactories.list(Sprachpruefung.class))
				.singleElement()
				.returns("IM", p -> p.sprache)
				.returns("XY", p -> p.referenzniveau);
	}

	@Test
	@DisplayName("getListByIdSchueler | liefert die Prüfungen des Schülers")
	void getListByIdSchueler() {
		when(repository.getListBySchuelerId(ID_SCHUELER))
				.thenReturn(List.of(createEntity(), createEntity(ID_PRUEFUNG + 1, ID_SCHUELER, "FM")));

		final var result = service.getListByIdSchueler(ID_SCHUELER);

		assertThat(result).extracting(p -> p.sprache).containsExactly("IM", "FM");
	}

	@Test
	@DisplayName("getListByIdSchueler | liefert 404, wenn der Schüler nicht existiert")
	void getListByIdSchueler_schuelerFehlt() {
		when(schuelerRepository.findById(ID_SCHUELER)).thenReturn(Optional.empty());

		assertApiOperationException(() -> service.getListByIdSchueler(ID_SCHUELER), Status.NOT_FOUND);
	}

	@Test
	@DisplayName("getById | liefert die Prüfung des Schülers")
	void getById() {
		givenPruefung(createEntity());

		final var result = service.getById(ID_SCHUELER, ID_PRUEFUNG);

		assertThat(result)
				.returns(ID_PRUEFUNG, p -> p.id)
				.returns("IM", p -> p.sprache);
	}

	@Test
	@DisplayName("getById | liefert 404, wenn die Prüfung nicht existiert")
	void getById_nichtVorhanden() {
		when(repository.findById(ID_PRUEFUNG)).thenReturn(Optional.empty());

		assertApiOperationException(() -> service.getById(ID_SCHUELER, ID_PRUEFUNG), Status.NOT_FOUND);
	}

	@Test
	@DisplayName("getById | liefert 404, wenn die Prüfung zu einem anderen Schüler gehört")
	void getById_andererSchueler() {
		givenPruefung(createEntity(ID_PRUEFUNG, ID_SCHUELER_ANDERER, "IM"));

		assertApiOperationException(() -> service.getById(ID_SCHUELER, ID_PRUEFUNG), Status.NOT_FOUND);
	}

	// ----- Anlegen -----

	@Test
	@DisplayName("create | legt die Prüfung mit geprüften Werten an und prüft die Kompetenz über die Klasse des aktuellen Lernabschnitts")
	void create() {
		final var request = createRequest("IM");
		request.jahrgang = "09";
		request.anspruchsniveauId = Sprachpruefungniveau.MSA.daten.id;
		request.istHSUPruefung = true;
		request.referenzniveau = "B1";
		request.note = 2;

		final var result = service.create(ID_SCHUELER, request);

		final var captor = ArgumentCaptor.forClass(DTOSchuelerSprachpruefungen.class);
		verify(repository).create(captor.capture());
		assertThat(captor.getValue())
				.returns(ID_SCHUELER, e -> e.Schueler_ID)
				.returns("IM", e -> e.Sprache)
				.returns("09", e -> e.ASDJahrgang)
				.returns(Sprachpruefungniveau.MSA, e -> e.Anspruchsniveau)
				.returns(true, e -> e.IstHSUPruefung)
				.returns(false, e -> e.IstFeststellungspruefung)
				.returns("B1", e -> e.Referenzniveau)
				.returns(2, e -> e.NotePruefung);
		assertThat(result)
				.returns(ID_PRUEFUNG, p -> p.id)
				.returns("IM", p -> p.sprache)
				.returns("I", p -> p.ersetzteSprache);
		verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE);
	}

	@Test
	@DisplayName("create | prüft die Sprache nicht gegen einen Katalog")
	void create_spracheOhneKatalog() {
		final var request = createRequest("ZZ");

		final var result = service.create(ID_SCHUELER, request);

		assertThat(result.sprache).isEqualTo("ZZ");
	}

	@Test
	@DisplayName("create | liefert 404 vor der Kompetenzprüfung, wenn der Schüler nicht existiert")
	void create_schuelerFehlt() {
		when(schuelerRepository.findById(ID_SCHUELER)).thenReturn(Optional.empty());
		final var request = createRequest("IM");

		assertApiOperationException(() -> service.create(ID_SCHUELER, request), Status.NOT_FOUND);
		verifyNoInteractions(benutzerKompetenzService);
		verify(repository, never()).create(any(DTOSchuelerSprachpruefungen.class));
	}

	@Test
	@DisplayName("create | prüft die Kompetenz ohne Klasse, wenn kein eindeutiger aktueller Lernabschnitt existiert")
	void create_ohneLernabschnitt() {
		when(lernabschnittRepository.findAktuellBySchuelerID(ID_SCHUELER)).thenReturn(Optional.empty());
		doThrow(new ApiOperationException(Status.FORBIDDEN, "keine Klasse"))
				.when(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen((Long) null);
		final var request = createRequest("IM");

		assertApiOperationException(() -> service.create(ID_SCHUELER, request), Status.FORBIDDEN);
		verify(repository, never()).create(any(DTOSchuelerSprachpruefungen.class));
	}

	@Test
	@DisplayName("create | liefert 400 bei einem ungültigen Jahrgang")
	void create_ungueltigerJahrgang() {
		final var request = createRequest("IM");
		request.jahrgang = "XX";

		assertApiOperationException(() -> service.create(ID_SCHUELER, request), Status.BAD_REQUEST);
		verify(repository, never()).create(any(DTOSchuelerSprachpruefungen.class));
	}

	@Test
	@DisplayName("create | liefert 400 bei einem unbekannten Anspruchsniveau")
	void create_ungueltigesAnspruchsniveau() {
		final var request = createRequest("IM");
		request.anspruchsniveauId = 99;

		assertApiOperationException(() -> service.create(ID_SCHUELER, request), Status.BAD_REQUEST);
		verify(repository, never()).create(any(DTOSchuelerSprachpruefungen.class));
	}

	@Test
	@DisplayName("create | liefert 400 bei einem ungültigen Referenzniveau")
	void create_ungueltigesReferenzniveau() {
		final var request = createRequest("IM");
		request.referenzniveau = "Z9";

		assertApiOperationException(() -> service.create(ID_SCHUELER, request), Status.BAD_REQUEST);
		verify(repository, never()).create(any(DTOSchuelerSprachpruefungen.class));
	}

	@Test
	@DisplayName("create | liefert 400 bei einer ungültigen Note")
	void create_ungueltigeNote() {
		final var request = createRequest("IM");
		request.note = 7;

		assertApiOperationException(() -> service.create(ID_SCHUELER, request), Status.BAD_REQUEST);
		verify(repository, never()).create(any(DTOSchuelerSprachpruefungen.class));
	}

	// ----- Ändern -----

	@Test
	@DisplayName("patch | übernimmt nur die gesetzten Felder und liefert die aktualisierte Prüfung")
	void patch() {
		final var entity = createEntity();
		givenPruefung(entity);
		final var request = new SchuelerSprachpruefungPatchRequest();
		request.referenzniveau = JsonNullable.of("B2");
		request.anspruchsniveauId = JsonNullable.of(Sprachpruefungniveau.EF.daten.id);
		request.kannBelegungAlsFortgefuehrteSpracheErlauben = JsonNullable.of(true);

		final var result = service.patch(ID_SCHUELER, ID_PRUEFUNG, request);

		assertThat(entity)
				.returns("B2", e -> e.Referenzniveau)
				.returns(Sprachpruefungniveau.EF, e -> e.Anspruchsniveau)
				.returns(true, e -> e.KannBelegungAlsFortgefuehrteSpracheErlauben)
				.returns("09", e -> e.ASDJahrgang)
				.returns(2, e -> e.NotePruefung);
		assertThat(result)
				.returns("B2", p -> p.referenzniveau)
				.returns(true, p -> p.kannBelegungAlsFortgefuehrteSpracheErlauben);
		verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE);
	}

	@Test
	@DisplayName("patch | prüft ungeänderte Werte nicht erneut gegen die Kataloge")
	void patch_ungeaenderteWerteNichtGeprueft() {
		final var entity = createEntity();
		entity.Referenzniveau = "XY";
		givenPruefung(entity);
		final var request = new SchuelerSprachpruefungPatchRequest();
		request.note = JsonNullable.of(3);

		final var result = service.patch(ID_SCHUELER, ID_PRUEFUNG, request);

		assertThat(result)
				.returns("XY", p -> p.referenzniveau)
				.returns(3, p -> p.note);
	}

	@Test
	@DisplayName("patch | leert die Felder bei einem gesetzten null ohne Katalogprüfung")
	void patch_nullLeert() {
		final var entity = createEntity();
		givenPruefung(entity);
		final var request = new SchuelerSprachpruefungPatchRequest();
		request.jahrgang = JsonNullable.of(null);
		request.note = JsonNullable.of(null);

		service.patch(ID_SCHUELER, ID_PRUEFUNG, request);

		assertThat(entity)
				.returns(null, e -> e.ASDJahrgang)
				.returns(null, e -> e.NotePruefung);
	}

	@Test
	@DisplayName("patch | liefert 400 bei einem ungültigen Jahrgang und ändert die Prüfung nicht")
	void patch_ungueltigerJahrgang() {
		final var entity = createEntity();
		givenPruefung(entity);
		final var request = new SchuelerSprachpruefungPatchRequest();
		request.jahrgang = JsonNullable.of("XX");
		request.note = JsonNullable.of(5);

		assertApiOperationException(() -> service.patch(ID_SCHUELER, ID_PRUEFUNG, request), Status.BAD_REQUEST);
		assertThat(entity)
				.returns("09", e -> e.ASDJahrgang)
				.returns(2, e -> e.NotePruefung);
	}

	@Test
	@DisplayName("patch | liefert 400 bei einem unbekannten Anspruchsniveau")
	void patch_ungueltigesAnspruchsniveau() {
		givenPruefung(createEntity());
		final var request = new SchuelerSprachpruefungPatchRequest();
		request.anspruchsniveauId = JsonNullable.of(99);

		assertApiOperationException(() -> service.patch(ID_SCHUELER, ID_PRUEFUNG, request), Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | liefert 400 bei einem ungültigen Referenzniveau")
	void patch_ungueltigesReferenzniveau() {
		givenPruefung(createEntity());
		final var request = new SchuelerSprachpruefungPatchRequest();
		request.referenzniveau = JsonNullable.of("Z9");

		assertApiOperationException(() -> service.patch(ID_SCHUELER, ID_PRUEFUNG, request), Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | liefert 400 bei einer ungültigen Note")
	void patch_ungueltigeNote() {
		givenPruefung(createEntity());
		final var request = new SchuelerSprachpruefungPatchRequest();
		request.note = JsonNullable.of(0);

		assertApiOperationException(() -> service.patch(ID_SCHUELER, ID_PRUEFUNG, request), Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | liefert 404 vor der Kompetenzprüfung, wenn die Prüfung nicht existiert")
	void patch_nichtVorhanden() {
		when(repository.findById(ID_PRUEFUNG)).thenReturn(Optional.empty());
		final var request = new SchuelerSprachpruefungPatchRequest();

		assertApiOperationException(() -> service.patch(ID_SCHUELER, ID_PRUEFUNG, request), Status.NOT_FOUND);
		verifyNoInteractions(benutzerKompetenzService);
	}

	@Test
	@DisplayName("patch | liefert 404 vor der Kompetenzprüfung, wenn die Prüfung zu einem anderen Schüler gehört")
	void patch_andererSchueler() {
		final var entity = createEntity(ID_PRUEFUNG, ID_SCHUELER_ANDERER, "IM");
		givenPruefung(entity);
		final var request = new SchuelerSprachpruefungPatchRequest();
		request.note = JsonNullable.of(5);

		assertApiOperationException(() -> service.patch(ID_SCHUELER, ID_PRUEFUNG, request), Status.NOT_FOUND);
		verifyNoInteractions(benutzerKompetenzService);
		assertThat(entity.NotePruefung).isEqualTo(2);
	}

	@Test
	@DisplayName("patch | ändert nichts, wenn die Kompetenzprüfung fehlschlägt")
	void patch_ohneKompetenz() {
		final var entity = createEntity();
		givenPruefung(entity);
		doThrow(new ApiOperationException(Status.FORBIDDEN, "keine Kompetenz"))
				.when(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE);
		final var request = new SchuelerSprachpruefungPatchRequest();
		request.referenzniveau = JsonNullable.of("B2");

		assertApiOperationException(() -> service.patch(ID_SCHUELER, ID_PRUEFUNG, request), Status.FORBIDDEN);
		assertThat(entity.Referenzniveau).isEqualTo("B1");
	}

	// ----- Löschen -----

	private void givenPruefungenZumLoeschen(final List<Long> ids, final List<DTOSchuelerSprachpruefungen> gefunden) {
		when(repository.findListByIds(ids)).thenReturn(gefunden);
		when(repository.delete(anyList())).thenAnswer(invocation -> invocation.getArgument(0));
	}

	@Test
	@DisplayName("deleteMultiple | löscht die Prüfungen und prüft die Kompetenz einmal je Schüler")
	void deleteMultiple() {
		final var italienisch = createEntity();
		final var franzoesisch = createEntity(ID_PRUEFUNG + 1, ID_SCHUELER, "FM");
		final var ids = List.of(ID_PRUEFUNG, ID_PRUEFUNG + 1);
		givenPruefungenZumLoeschen(ids, List.of(italienisch, franzoesisch));

		final var result = service.deleteMultiple(ids);

		assertThat(result)
				.extracting(r -> r.id, r -> r.success)
				.containsExactly(tuple(ID_PRUEFUNG, true), tuple(ID_PRUEFUNG + 1, true));
		verify(repository).delete(List.of(italienisch, franzoesisch));
		verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE);
	}

	@Test
	@DisplayName("deleteMultiple | markiert nicht gefundene Prüfungen als Fehler")
	void deleteMultiple_nichtGefunden() {
		final var ids = List.of(ID_PRUEFUNG, ID_PRUEFUNG_UNBEKANNT);
		givenPruefungenZumLoeschen(ids, List.of(createEntity()));

		final var result = service.deleteMultiple(ids);

		assertThat(result)
				.extracting(r -> r.id, r -> r.success)
				.containsExactly(tuple(ID_PRUEFUNG, true), tuple(ID_PRUEFUNG_UNBEKANNT, false));
	}

	@Test
	@DisplayName("deleteMultiple | prüft die Kompetenz für die Klassen aller betroffenen Schüler, ohne Lernabschnitt ohne Klasse")
	void deleteMultiple_mehrereSchueler() {
		final var andererSchueler = createEntity(ID_PRUEFUNG + 1, ID_SCHUELER_ANDERER, "FM");
		final var ids = List.of(ID_PRUEFUNG, ID_PRUEFUNG + 1);
		givenPruefungenZumLoeschen(ids, List.of(createEntity(), andererSchueler));

		service.deleteMultiple(ids);

		verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE, null);
	}

	@Test
	@DisplayName("deleteMultiple | löscht nichts, wenn die Kompetenzprüfung fehlschlägt")
	void deleteMultiple_ohneKompetenz() {
		final var ids = List.of(ID_PRUEFUNG);
		givenPruefungenZumLoeschen(ids, List.of(createEntity()));
		doThrow(new ApiOperationException(Status.FORBIDDEN, "keine Kompetenz"))
				.when(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE);

		assertApiOperationException(() -> service.deleteMultiple(ids), Status.FORBIDDEN);
		verify(repository, never()).delete(anyList());
	}

	@Test
	@DisplayName("deleteMultiple | liefert 400 ohne Datenbankzugriff, wenn die Liste null ist oder null-Werte enthält")
	void deleteMultiple_ungueltigeIds() {
		final var idsMitNull = new ArrayList<Long>();
		idsMitNull.add(null);

		assertApiOperationException(() -> service.deleteMultiple(null), Status.BAD_REQUEST);
		assertApiOperationException(() -> service.deleteMultiple(idsMitNull), Status.BAD_REQUEST);
		verifyNoInteractions(repository, benutzerKompetenzService);
	}

}
