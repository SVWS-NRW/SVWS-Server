package de.svws_nrw.service.schueler.sprachenfolge;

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

import de.svws_nrw.asd.data.schueler.Sprachbelegung;
import de.svws_nrw.asd.data.schule.Schuljahresabschnitt;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerSprachenfolge;
import de.svws_nrw.db.dto.current.schild.schule.DTOEigeneSchule;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schueler.sprachenfolge.SchuelerSprachenfolgeMapper;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schueler.sprachenfolge.SchuelerSprachenfolgeRepository;
import de.svws_nrw.repo.schule.EigeneSchuleRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import de.svws_nrw.service.schueler.SchuelerKlassenKompetenzService;
import de.svws_nrw.service.schule.SchuljahresabschnittService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für den {@link SchuelerSprachenfolgeService}.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SchuelerSprachenfolgeServiceTest {

	private static final long ID_SCHUELER = 123L;
	private static final long ID_ABSCHNITT = 7L;
	private static final long ID_KLASSE = 42L;
	private static final long ID_BELEGUNG = 5L;
	private static final long ID_BELEGUNG_UNBEKANNT = 99L;
	private static final long ID_SCHUELER_OHNE_LERNABSCHNITT = 456L;
	private static final int SCHULJAHR = 2024;

	@Mock
	private SchuelerSprachenfolgeRepository repository;

	@Mock
	private SchuelerRepository schuelerRepository;

	@Mock
	private SchuelerLernabschnittRepository lernabschnittRepository;

	@Mock
	private EigeneSchuleRepository schuleRepository;

	@Mock
	private SchuljahresabschnittService schuljahresabschnittService;

	@Mock
	private BenutzerKompetenzService benutzerKompetenzService;

	private SchuelerSprachenfolgeService service;

	private MockedStatic<TransactionSupport> transactionSupportMock;

	private DTOEigeneSchule schule;

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	@BeforeEach
	void setUp() {
		service = new SchuelerSprachenfolgeService(
				repository,
				schuelerRepository,
				schuleRepository,
				schuljahresabschnittService,
				new SchuelerKlassenKompetenzService(lernabschnittRepository, benutzerKompetenzService),
				SchuelerSprachenfolgeMapper.INSTANCE);
		transactionSupportMock = mockStatic(TransactionSupport.class, withSettings().lenient());
		transactionSupportMock.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<?>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());
		schule = new DTOEigeneSchule(1L, 0L, 0L, false, 0L, false, false, 0L, 0L);
		schule.AnzahlAbschnitte = 2;
		when(schuelerRepository.findById(ID_SCHUELER)).thenReturn(Optional.of(createSchueler()));
		when(schuljahresabschnittService.getById(ID_ABSCHNITT)).thenReturn(createAbschnitt());
		when(schuleRepository.findFirst()).thenReturn(Optional.of(schule));
		when(lernabschnittRepository.findAktuellBySchuelerID(ID_SCHUELER)).thenReturn(Optional.of(createLernabschnitt()));
		when(lernabschnittRepository.getMapAktuelleBySchuelerIDs(anyCollection())).thenReturn(Map.of(ID_SCHUELER, createLernabschnitt()));
		when(repository.create(any(DTOSchuelerSprachenfolge.class))).thenAnswer(invocation -> {
			final DTOSchuelerSprachenfolge entity = invocation.getArgument(0);
			entity.ID = ID_BELEGUNG;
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

	private static DTOSchuelerSprachenfolge createEntity(final String sprache) {
		final var entity = new DTOSchuelerSprachenfolge(ID_BELEGUNG, ID_SCHUELER, sprache);
		entity.ReihenfolgeNr = 1;
		entity.ASDJahrgangVon = "05";
		entity.AbschnittVon = 1;
		entity.Referenzniveau = "B1";
		return entity;
	}

	private void givenBelegung(final DTOSchuelerSprachenfolge entity) {
		when(repository.getListBySchuelerIdAndSprache(ID_SCHUELER, entity.Sprache)).thenReturn(List.of(entity));
	}

	private static SchuelerSprachenfolgeCreateRequest createRequest(final String sprache) {
		final var request = new SchuelerSprachenfolgeCreateRequest();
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
	@DisplayName("getMapSprachenfolgen | liefert die Belegungen je Schüler mit unverändertem Referenzniveau")
	void getMapSprachenfolgen() {
		final var entity = createEntity("E");
		entity.Referenzniveau = "XY";
		when(repository.getMapBySchuelerIds(List.of(ID_SCHUELER))).thenReturn(Map.of(ID_SCHUELER, List.of(entity)));

		final var result = service.getMapSprachenfolgen(List.of(ID_SCHUELER));

		assertThat(result)
				.containsOnlyKeys(ID_SCHUELER)
				.extractingByKey(ID_SCHUELER, InstanceOfAssertFactories.list(Sprachbelegung.class))
				.singleElement()
				.returns("E", b -> b.sprache)
				.returns("XY", b -> b.referenzniveau);
	}

	@Test
	@DisplayName("getListByIdSchueler | liefert die Belegungen des Schülers")
	void getListByIdSchueler() {
		when(repository.getListBySchuelerId(ID_SCHUELER)).thenReturn(List.of(createEntity("E"), createEntity("F")));

		final var result = service.getListByIdSchueler(ID_SCHUELER);

		assertThat(result).extracting(b -> b.sprache).containsExactly("E", "F");
	}

	@Test
	@DisplayName("getListByIdSchueler | liefert 404, wenn der Schüler nicht existiert")
	void getListByIdSchueler_schuelerFehlt() {
		when(schuelerRepository.findById(ID_SCHUELER)).thenReturn(Optional.empty());

		assertApiOperationException(() -> service.getListByIdSchueler(ID_SCHUELER), Status.NOT_FOUND);
	}

	@Test
	@DisplayName("getBySprache | liefert die Belegung zum Sprachkürzel")
	void getBySprache() {
		givenBelegung(createEntity("E"));

		final var result = service.getBySprache(ID_SCHUELER, "E");

		assertThat(result)
				.returns(ID_BELEGUNG, b -> b.id)
				.returns("E", b -> b.sprache);
	}

	@Test
	@DisplayName("getBySprache | liefert 404, wenn keine Belegung zum Sprachkürzel existiert")
	void getBySprache_nichtVorhanden() {
		when(repository.getListBySchuelerIdAndSprache(ID_SCHUELER, "E")).thenReturn(List.of());

		assertApiOperationException(() -> service.getBySprache(ID_SCHUELER, "E"), Status.NOT_FOUND);
	}

	@Test
	@DisplayName("getBySprache | liefert 500, wenn es mehrere Belegungen zum Sprachkürzel gibt")
	void getBySprache_mehrdeutig() {
		when(repository.getListBySchuelerIdAndSprache(ID_SCHUELER, "E")).thenReturn(List.of(createEntity("E"), createEntity("E")));

		assertApiOperationException(() -> service.getBySprache(ID_SCHUELER, "E"), Status.INTERNAL_SERVER_ERROR);
	}

	// ----- Anlegen -----

	@Test
	@DisplayName("create | legt die Belegung mit geprüften Werten an und prüft die Kompetenz über die Klasse des aktuellen Lernabschnitts")
	void create() {
		final var request = createRequest("E");
		request.reihenfolge = 1;
		request.belegungVonJahrgang = "05";
		request.belegungVonAbschnitt = 1;
		request.referenzniveau = "B1";
		request.hatLatinum = true;

		final var result = service.create(ID_SCHUELER, request);

		final var captor = ArgumentCaptor.forClass(DTOSchuelerSprachenfolge.class);
		verify(repository).create(captor.capture());
		assertThat(captor.getValue())
				.returns(ID_SCHUELER, e -> e.Schueler_ID)
				.returns("E", e -> e.Sprache)
				.returns("05", e -> e.ASDJahrgangVon)
				.returns(1, e -> e.AbschnittVon)
				.returns("B1", e -> e.Referenzniveau)
				.returns(true, e -> e.LatinumErreicht);
		assertThat(result)
				.returns(ID_BELEGUNG, b -> b.id)
				.returns("E", b -> b.sprache);
		verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE);
	}

	@Test
	@DisplayName("create | liefert 404 vor der Kompetenzprüfung, wenn der Schüler nicht existiert")
	void create_schuelerFehlt() {
		when(schuelerRepository.findById(ID_SCHUELER)).thenReturn(Optional.empty());
		final var request = createRequest("E");

		assertApiOperationException(() -> service.create(ID_SCHUELER, request), Status.NOT_FOUND);
		verifyNoInteractions(benutzerKompetenzService);
		verify(repository, never()).create(any(DTOSchuelerSprachenfolge.class));
	}

	@Test
	@DisplayName("create | prüft die Kompetenz ohne Klasse, wenn kein eindeutiger aktueller Lernabschnitt existiert")
	void create_ohneLernabschnitt() {
		when(lernabschnittRepository.findAktuellBySchuelerID(ID_SCHUELER)).thenReturn(Optional.empty());
		doThrow(new ApiOperationException(Status.FORBIDDEN, "keine Klasse"))
				.when(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen((Long) null);
		final var request = createRequest("E");

		assertApiOperationException(() -> service.create(ID_SCHUELER, request), Status.FORBIDDEN);
		verify(repository, never()).create(any(DTOSchuelerSprachenfolge.class));
	}

	@Test
	@DisplayName("create | liefert 400, wenn es zum Sprachkürzel schon eine Belegung gibt")
	void create_belegungVorhanden() {
		givenBelegung(createEntity("E"));
		final var request = createRequest("E");

		assertApiOperationException(() -> service.create(ID_SCHUELER, request), Status.BAD_REQUEST);
		verify(repository, never()).create(any(DTOSchuelerSprachenfolge.class));
	}

	@Test
	@DisplayName("create | liefert 400 bei einer unzulässigen Sprache")
	void create_ungueltigeSprache() {
		final var request = createRequest("D");

		assertApiOperationException(() -> service.create(ID_SCHUELER, request), Status.BAD_REQUEST);
		verify(repository, never()).create(any(DTOSchuelerSprachenfolge.class));
	}

	@Test
	@DisplayName("create | liefert 400 bei einem ungültigen Referenzniveau")
	void create_ungueltigesReferenzniveau() {
		final var request = createRequest("E");
		request.referenzniveau = "Z9";

		assertApiOperationException(() -> service.create(ID_SCHUELER, request), Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | nutzt zwei Abschnitte, wenn bei der Schule keine Anzahl hinterlegt ist")
	void create_standardAnzahlAbschnitte() {
		schule.AnzahlAbschnitte = null;
		final var request = createRequest("E");
		request.belegungVonAbschnitt = 3;

		assertApiOperationException(() -> service.create(ID_SCHUELER, request), Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | liefert 500, wenn die Daten der Schule fehlen")
	void create_schuleFehlt() {
		when(schuleRepository.findFirst()).thenReturn(Optional.empty());
		final var request = createRequest("E");

		assertApiOperationException(() -> service.create(ID_SCHUELER, request), Status.INTERNAL_SERVER_ERROR);
	}

	// ----- Ändern -----

	@Test
	@DisplayName("patch | übernimmt nur die gesetzten Felder und liefert die aktualisierte Belegung")
	void patch() {
		final var entity = createEntity("E");
		givenBelegung(entity);
		final var request = new SchuelerSprachenfolgePatchRequest();
		request.referenzniveau = JsonNullable.of("B2");
		request.hatGraecum = JsonNullable.of(true);

		final var result = service.patch(ID_SCHUELER, "E", request);

		assertThat(entity)
				.returns("B2", e -> e.Referenzniveau)
				.returns(true, e -> e.GraecumErreicht)
				.returns("05", e -> e.ASDJahrgangVon)
				.returns(1, e -> e.ReihenfolgeNr);
		assertThat(result)
				.returns("B2", b -> b.referenzniveau)
				.returns(true, b -> b.hatGraecum);
		verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE);
	}

	@Test
	@DisplayName("patch | prüft ungeänderte Werte nicht erneut gegen die Kataloge")
	void patch_ungeaenderteWerteNichtGeprueft() {
		final var entity = createEntity("E");
		entity.Referenzniveau = "XY";
		givenBelegung(entity);
		final var request = new SchuelerSprachenfolgePatchRequest();
		request.hatLatinum = JsonNullable.of(true);

		final var result = service.patch(ID_SCHUELER, "E", request);

		assertThat(result)
				.returns("XY", b -> b.referenzniveau)
				.returns(true, b -> b.hatLatinum);
	}

	@Test
	@DisplayName("patch | liefert 400 bei einem ungültigen Jahrgang")
	void patch_ungueltigerJahrgang() {
		givenBelegung(createEntity("E"));
		final var request = new SchuelerSprachenfolgePatchRequest();
		request.belegungBisJahrgang = JsonNullable.of("XX");

		assertApiOperationException(() -> service.patch(ID_SCHUELER, "E", request), Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | liefert 400, wenn der Beginn nach dem Ende im selben Jahrgang liegt")
	void patch_ungueltigerBelegungszeitraum() {
		final var entity = createEntity("E");
		entity.AbschnittVon = 2;
		givenBelegung(entity);
		final var request = new SchuelerSprachenfolgePatchRequest();
		request.belegungBisJahrgang = JsonNullable.of("05");
		request.belegungBisAbschnitt = JsonNullable.of(1);

		assertApiOperationException(() -> service.patch(ID_SCHUELER, "E", request), Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | liefert 400 bei einem Abschnitt außerhalb der Abschnitte der Schule")
	void patch_ungueltigerAbschnitt() {
		givenBelegung(createEntity("E"));
		final var request = new SchuelerSprachenfolgePatchRequest();
		request.belegungVonAbschnitt = JsonNullable.of(3);

		assertApiOperationException(() -> service.patch(ID_SCHUELER, "E", request), Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | liefert 404 vor der Kompetenzprüfung, wenn keine Belegung zum Sprachkürzel existiert")
	void patch_nichtVorhanden() {
		when(repository.getListBySchuelerIdAndSprache(ID_SCHUELER, "E")).thenReturn(List.of());
		final var request = new SchuelerSprachenfolgePatchRequest();

		assertApiOperationException(() -> service.patch(ID_SCHUELER, "E", request), Status.NOT_FOUND);
		verifyNoInteractions(benutzerKompetenzService);
	}

	@Test
	@DisplayName("patch | liefert 400 bei einem ungültigen Referenzniveau und ändert die Belegung nicht")
	void patch_ungueltigesReferenzniveau() {
		final var entity = createEntity("E");
		givenBelegung(entity);
		final var request = new SchuelerSprachenfolgePatchRequest();
		request.referenzniveau = JsonNullable.of("Z9");

		assertApiOperationException(() -> service.patch(ID_SCHUELER, "E", request), Status.BAD_REQUEST);
		assertThat(entity.Referenzniveau).isEqualTo("B1");
	}

	@Test
	@DisplayName("patch | ändert nichts, wenn die Kompetenzprüfung fehlschlägt")
	void patch_ohneKompetenz() {
		final var entity = createEntity("E");
		givenBelegung(entity);
		doThrow(new ApiOperationException(Status.FORBIDDEN, "keine Kompetenz"))
				.when(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE);
		final var request = new SchuelerSprachenfolgePatchRequest();
		request.referenzniveau = JsonNullable.of("B2");

		assertApiOperationException(() -> service.patch(ID_SCHUELER, "E", request), Status.FORBIDDEN);
		assertThat(entity.Referenzniveau).isEqualTo("B1");
	}

	@Test
	@DisplayName("patch | liefert 500, wenn es mehrere Belegungen zum Sprachkürzel gibt")
	void patch_mehrdeutig() {
		when(repository.getListBySchuelerIdAndSprache(ID_SCHUELER, "E")).thenReturn(List.of(createEntity("E"), createEntity("E")));
		final var request = new SchuelerSprachenfolgePatchRequest();

		assertApiOperationException(() -> service.patch(ID_SCHUELER, "E", request), Status.INTERNAL_SERVER_ERROR);
		verifyNoInteractions(benutzerKompetenzService);
	}

	// ----- Löschen -----

	private void givenBelegungenZumLoeschen(final List<Long> ids, final List<DTOSchuelerSprachenfolge> gefunden) {
		when(repository.findListByIds(ids)).thenReturn(gefunden);
		when(repository.delete(anyList())).thenAnswer(invocation -> invocation.getArgument(0));
	}

	@Test
	@DisplayName("deleteMultiple | löscht die Belegungen und prüft die Kompetenz einmal je Schüler")
	void deleteMultiple() {
		final var englisch = createEntity("E");
		final var franzoesisch = createEntity("F");
		franzoesisch.ID = ID_BELEGUNG + 1;
		final var ids = List.of(ID_BELEGUNG, ID_BELEGUNG + 1);
		givenBelegungenZumLoeschen(ids, List.of(englisch, franzoesisch));

		final var result = service.deleteMultiple(ids);

		assertThat(result)
				.extracting(r -> r.id, r -> r.success)
				.containsExactly(tuple(ID_BELEGUNG, true), tuple(ID_BELEGUNG + 1, true));
		verify(repository).delete(List.of(englisch, franzoesisch));
		verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE);
	}

	@Test
	@DisplayName("deleteMultiple | markiert nicht gefundene Belegungen als Fehler")
	void deleteMultiple_nichtGefunden() {
		final var ids = List.of(ID_BELEGUNG, ID_BELEGUNG_UNBEKANNT);
		givenBelegungenZumLoeschen(ids, List.of(createEntity("E")));

		final var result = service.deleteMultiple(ids);

		assertThat(result)
				.extracting(r -> r.id, r -> r.success)
				.containsExactly(tuple(ID_BELEGUNG, true), tuple(ID_BELEGUNG_UNBEKANNT, false));
	}

	@Test
	@DisplayName("deleteMultiple | prüft die Kompetenz für die Klassen aller betroffenen Schüler, ohne Lernabschnitt ohne Klasse")
	void deleteMultiple_mehrereSchueler() {
		final var andererSchueler = new DTOSchuelerSprachenfolge(ID_BELEGUNG + 1, ID_SCHUELER_OHNE_LERNABSCHNITT, "F");
		final var ids = List.of(ID_BELEGUNG, ID_BELEGUNG + 1);
		givenBelegungenZumLoeschen(ids, List.of(createEntity("E"), andererSchueler));

		service.deleteMultiple(ids);

		verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE, null);
	}

	@Test
	@DisplayName("deleteMultiple | löscht nichts, wenn die Kompetenzprüfung fehlschlägt")
	void deleteMultiple_ohneKompetenz() {
		final var ids = List.of(ID_BELEGUNG);
		givenBelegungenZumLoeschen(ids, List.of(createEntity("E")));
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
