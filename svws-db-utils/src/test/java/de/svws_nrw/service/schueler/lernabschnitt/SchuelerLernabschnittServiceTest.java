package de.svws_nrw.service.schueler.lernabschnitt;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import de.svws_nrw.asd.data.schueler.SchuelerLernabschnittsdaten;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.berufskolleg.DTOFachklassen;
import de.svws_nrw.db.dto.current.schild.katalog.DTOSchuelerSchwerpunkt;
import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassen;
import de.svws_nrw.db.dto.current.schild.schueler.DTOFoerderschwerpunkt;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerPSFachBemerkungen;
import de.svws_nrw.db.dto.current.schild.schule.DTOJahrgang;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schueler.leistungsdaten.SchuelerLeistungsdatenMapper;
import de.svws_nrw.mapper.schueler.lernabschnittsdaten.SchuelerLernabschnittBemerkungenMapper;
import de.svws_nrw.mapper.schueler.lernabschnittsdaten.SchuelerLernabschnittsdatenMapper;
import de.svws_nrw.mapper.schueler.lernabschnittsdaten.SchuelerLernabschnittsdatenMappingContext;
import de.svws_nrw.repo.klassen.KlassenRepository;
import de.svws_nrw.repo.lehrer.LehrerRepository;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittBemerkungRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.repo.schule.kataloge.fachklasse.FachklasseRepository;
import de.svws_nrw.repo.schule.kataloge.foerderschwerpunkt.FoerderschwerpunktRepository;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepository;
import de.svws_nrw.repo.schule.kataloge.schuelerschwerpunkt.SchuelerschwerpunktRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import de.svws_nrw.service.schule.EigeneSchuleService;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.jackson.nullable.JsonNullable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SchuelerLernabschnittServiceTest {

	@Mock
	private SchuelerLernabschnittRepository repository;

	@Mock
	private SchuelerRepository schuelerRepository;

	@Mock
	private SchuelerLernabschnittBemerkungRepository bemerkungRepository;

	@Mock
	private SchuelerLernabschnittsdatenMapper mapper;

	@Mock
	private SchuljahresabschnitteRepository schuljahresabschnitteRepo;

	@Mock
	private SchuelerLeistungsdatenRepository leistungsdatenRepository;

	@Mock
	private LehrerRepository lehrerRepository;

	@Mock
	private KlassenRepository klassenRepository;

	@Mock
	private FoerderschwerpunktRepository foerderschwerpunktRepository;

	@Mock
	private FachklasseRepository fachklasseRepository;

	@Mock
	private JahrgangRepository jahrgangRepository;

	@Mock
	private SchuelerschwerpunktRepository schuelerschwerpunktRepository;

	@Mock
	private BenutzerKompetenzService benutzerKompetenzService;

	@Mock
	private EigeneSchuleService eigeneSchuleService;

	private SchuelerLernabschnittService service;

	private static final int SCHULJAHR = 2024;
	private static final Schulform SCHULFORM = Schulform.GY;

	private static final long ID_LERNABSCHNITT = 1L;
	private static final long ID_SCHUELER = 10L;
	private static final long ID_SCHULJAHRESABSCHNITT = 20L;

	private DTOSchuelerLernabschnittsdaten entity;
	private SchuelerLernabschnittsdaten apiModel;

	/** Die vorhandenen Lehrer, Klassen, Jahrgänge usw., aus denen die gesammelten Abfragen der gemockten Repositories liefern */
	private final Set<Long> existingLehrer = new HashSet<>();
	private final Map<Long, DTOKlassen> existingKlassen = new HashMap<>();
	private final Map<Long, DTOJahrgang> existingJahrgaenge = new HashMap<>();
	private final Set<Long> existingFoerderschwerpunkte = new HashSet<>();
	private final Set<Long> existingSchuelerschwerpunkte = new HashSet<>();
	private final Set<Long> existingFachklassen = new HashSet<>();

	@BeforeAll
	static void init() {
		ASDCoreTypeUtils.initAll();
	}

	@BeforeEach
	void setUp() {
		entity = createEntity(ID_LERNABSCHNITT, ID_SCHULJAHRESABSCHNITT);
		apiModel = createApiModel(ID_LERNABSCHNITT);

		final var repos = new SchuelerLernabschnittsdatenRepos(repository, schuelerRepository, bemerkungRepository,
				schuljahresabschnitteRepo, lehrerRepository, klassenRepository, foerderschwerpunktRepository, fachklasseRepository,
				jahrgangRepository, schuelerschwerpunktRepository);
		// Die Hilfsklassen werden echt instanziiert, gemockt sind nur ihre Repositories
		final var kontextLoader = new SchuelerLernabschnittMappingContextLoader(bemerkungRepository, leistungsdatenRepository,
				SchuelerLeistungsdatenMapper.INSTANCE, SchuelerLernabschnittBemerkungenMapper.INSTANCE, fachklasseRepository);
		service = new SchuelerLernabschnittService(repos, mapper, SchuelerLernabschnittBemerkungenMapper.INSTANCE, kontextLoader,
				new SchuelerLernabschnittEpJahre(repository), eigeneSchuleService, benutzerKompetenzService);

		// Default-Stubs für den MappingContextLoader — keine Bemerkungen, keine Leistungen
		lenient().when(eigeneSchuleService.getSchulform()).thenReturn(SCHULFORM);
		lenient().when(bemerkungRepository.findMapByLernabschnittID(anyCollection())).thenReturn(Map.of());
		// wie das echte Repository: für jede übergebene ID ein Eintrag mit leerer Liste
		lenient().when(leistungsdatenRepository.getMapListByLernabschnittsIds(anyCollection())).thenAnswer(invocation -> {
			final Collection<Long> ids = invocation.getArgument(0);
			final Map<Long, List<DTOSchuelerLeistungsdaten>> result = new HashMap<>();
			ids.forEach(id -> result.put(id, new ArrayList<>()));
			return result;
		});
		// wie die echten Repositories: nur die vorhandenen der übergebenen IDs
		lenient().when(lehrerRepository.existsByIds(anyCollection())).thenAnswer(invocation -> filter(invocation.getArgument(0),
				existingLehrer::contains, id -> id).keySet());
		lenient().when(klassenRepository.findMapByIds(anyCollection())).thenAnswer(invocation -> filter(invocation.getArgument(0),
				existingKlassen::containsKey, existingKlassen::get));
		lenient().when(jahrgangRepository.findMapByIds(anyCollection())).thenAnswer(invocation -> filter(invocation.getArgument(0),
				existingJahrgaenge::containsKey, existingJahrgaenge::get));
		lenient().when(foerderschwerpunktRepository.findMapByIds(anyCollection())).thenAnswer(invocation -> filter(invocation.getArgument(0),
				existingFoerderschwerpunkte::contains, id -> new DTOFoerderschwerpunkt(id, "FS")));
		lenient().when(schuelerschwerpunktRepository.findMapByIds(anyCollection())).thenAnswer(invocation -> filter(invocation.getArgument(0),
				existingSchuelerschwerpunkte::contains, id -> new DTOSchuelerSchwerpunkt(id, "SP")));
		lenient().when(fachklasseRepository.findMapByIds(anyCollection())).thenAnswer(invocation -> filter(invocation.getArgument(0),
				existingFachklassen::contains, DTOFachklassen::new));
	}

	private static <T> Map<Long, T> filter(final Collection<Long> ids, final Predicate<Long> exists, final Function<Long, T> get) {
		final Map<Long, T> result = new HashMap<>();
		ids.stream().filter(exists).forEach(id -> result.put(id, get.apply(id)));
		return result;
	}

	// -------------------------------------------------------------------------
	// Hilfsmethoden
	// -------------------------------------------------------------------------

	private DTOSchuelerLernabschnittsdaten createEntity(final long id, final long schuljahresabschnittId) {
		return new DTOSchuelerLernabschnittsdaten(id, ID_SCHUELER, schuljahresabschnittId, true, null, 1L);
	}

	private DTOSchuljahresabschnitte createSchuljahresabschnitt(final long id) {
		return new DTOSchuljahresabschnitte(id, SCHULJAHR, 1);
	}

	private void stubFolgeabschnitt(final Long idFolgeabschnitt) {
		final var abschnitt = createSchuljahresabschnitt(ID_SCHULJAHRESABSCHNITT);
		abschnitt.FolgeAbschnitt_ID = idFolgeabschnitt;
		when(schuljahresabschnitteRepo.findListByIds(anyCollection())).thenReturn(List.of(abschnitt));
	}

	private DTOJahrgang createJahrgang(final long id, final String asdJahrgang) {
		final var jahrgang = new DTOJahrgang(id);
		jahrgang.ASDJahrgang = asdJahrgang;
		return jahrgang;
	}

	private DTOKlassen createKlasse(final long id, final long schuljahresabschnittId, final Long jahrgangId) {
		final var klasse = new DTOKlassen(id, schuljahresabschnittId, "5a", false, false);
		klasse.Jahrgang_ID = jahrgangId;
		return klasse;
	}

	private SchuelerLernabschnittsdaten createApiModel(final long id) {
		final var daten = new SchuelerLernabschnittsdaten();
		daten.id = id;
		return daten;
	}

	private void stubToApi(final SchuelerLernabschnittsdaten result) {
		when(schuljahresabschnitteRepo.findListByIds(anyCollection()))
				.thenReturn(List.of(createSchuljahresabschnitt(ID_SCHULJAHRESABSCHNITT)));
		when(mapper.toApi(any(DTOSchuelerLernabschnittsdaten.class), anyInt(), any(Schulform.class),
				any(SchuelerLernabschnittsdatenMappingContext.class)))
				.thenReturn(result);
	}

	private SchuelerLernabschnittsdatenMappingContext captureContext() {
		final var captor = ArgumentCaptor.forClass(SchuelerLernabschnittsdatenMappingContext.class);
		verify(mapper).toApi(any(DTOSchuelerLernabschnittsdaten.class), anyInt(), any(Schulform.class), captor.capture());
		return captor.getValue();
	}

	/**
	 * Erzeugt einen Lernabschnitt (Wechsel-Nr. 0) des Schülers {@link #ID_SCHUELER} im Schuljahresabschnitt {@link #ID_SCHULJAHRESABSCHNITT}.
	 *
	 * @param id            die ID des Lernabschnitts
	 * @param asdJahrgang   der ASD-Jahrgang, z. B. "01", oder {@code null}
	 * @param epJahre       die EP-Jahre, oder {@code null}
	 *
	 * @return der Lernabschnitt
	 */
	private DTOSchuelerLernabschnittsdaten createLernabschnitt(final long id, final String asdJahrgang, final Integer epJahre) {
		final var result = createEntity(id, ID_SCHULJAHRESABSCHNITT);
		result.WechselNr = 0;
		result.ASDJahrgang = asdJahrgang;
		result.EPJahre = epJahre;
		return result;
	}

	private void stubJahrgang(final long id, final String asdJahrgang) {
		existingJahrgaenge.put(id, createJahrgang(id, asdJahrgang));
	}

	// -------------------------------------------------------------------------
	// get
	// -------------------------------------------------------------------------

	@ParameterizedTest
	@ValueSource(booleans = { true, false })
	void sammellisteLaedtBemerkungenUndOptionalLeistungsdaten(final boolean mitLeistungsdaten) {
		when(repository.findListBySchuljahresabschnitt(ID_SCHULJAHRESABSCHNITT)).thenReturn(List.of(entity));
		when(schuljahresabschnitteRepo.findListByIds(anyCollection())).thenReturn(List.of(createSchuljahresabschnitt(ID_SCHULJAHRESABSCHNITT)));
		when(mapper.toApi(any(), anyInt(), any(Schulform.class), any(SchuelerLernabschnittsdatenMappingContext.class))).thenReturn(apiModel);

		final var result = service.getListBySchuljahresabschnitt(ID_SCHULJAHRESABSCHNITT, mitLeistungsdaten);

		assertThat(result).containsExactly(apiModel);
		verify(bemerkungRepository).findMapByLernabschnittID(List.of(ID_LERNABSCHNITT));
		verify(leistungsdatenRepository, times(mitLeistungsdaten ? 1 : 0)).getMapListByLernabschnittsIds(List.of(ID_LERNABSCHNITT));
	}

	@Test
	void minimaldatenEnthaltenAuchFruehereWechselstaendeOhneZusatzabfragen() {
		entity.WechselNr = null;
		entity.Klassen_ID = 31L;
		entity.Jahrgang_ID = 5L;
		entity.Folgeklasse_ID = 41L;
		entity.VersetzungKrz = "V";
		final var vorher = createEntity(2L, ID_SCHULJAHRESABSCHNITT);
		vorher.WechselNr = 1;
		vorher.Klassen_ID = 30L;
		when(repository.findListBySchuljahresabschnitt(ID_SCHULJAHRESABSCHNITT)).thenReturn(List.of(entity, vorher));
		when(schuljahresabschnitteRepo.findListByIds(List.of(ID_SCHULJAHRESABSCHNITT)))
				.thenReturn(List.of(createSchuljahresabschnitt(ID_SCHULJAHRESABSCHNITT)));
		when(mapper.toApiMinimal(any(), anyInt())).thenAnswer(invocation ->
				SchuelerLernabschnittsdatenMapper.INSTANCE.toApiMinimal(invocation.getArgument(0), invocation.getArgument(1)));

		final var daten = service.getListMinimalBySchuljahresabschnitt(ID_SCHULJAHRESABSCHNITT);

		assertThat(daten).hasSize(2);
		final var aktuell = daten.getFirst();
		assertThat(aktuell.id).isEqualTo(ID_LERNABSCHNITT);
		assertThat(aktuell.schuelerID).isEqualTo(ID_SCHUELER);
		assertThat(aktuell.schuljahresabschnitt).isEqualTo(ID_SCHULJAHRESABSCHNITT);
		assertThat(aktuell.wechselNr).isZero();
		assertThat(aktuell.klassenID).isEqualTo(31L);
		assertThat(aktuell.jahrgangID).isEqualTo(5L);
		assertThat(aktuell.folgeklassenID).isEqualTo(41L);
		assertThat(aktuell.idVersetzungsvermerk).isEqualTo(10L);
		assertThat(daten.getLast().wechselNr).isEqualTo(1);
		assertThat(daten.getLast().klassenID).isEqualTo(30L);
		assertThat(daten.getLast().idVersetzungsvermerk).isEqualTo(-1L);
		verifyNoInteractions(bemerkungRepository, leistungsdatenRepository, fachklasseRepository, eigeneSchuleService);
	}

	@Test
	void minimaldatenOhneLernabschnitteBenoetigenKeineWeiterenAbfragen() {
		when(repository.findListBySchuljahresabschnitt(ID_SCHULJAHRESABSCHNITT)).thenReturn(List.of());

		assertThat(service.getListMinimalBySchuljahresabschnitt(ID_SCHULJAHRESABSCHNITT)).isEmpty();
		verifyNoInteractions(mapper, schuljahresabschnitteRepo, bemerkungRepository, leistungsdatenRepository, fachklasseRepository, eigeneSchuleService);
	}

	@Nested
	@DisplayName("get")
	class Get {

		@Test
		@DisplayName("Schülerlernabschnitt mit der ID nicht gefunden")
		void get_notFound() {
			when(repository.findById(99L)).thenReturn(Optional.empty());

			assertThatThrownBy(() -> service.get(99L)).isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.NOT_FOUND)
					.hasMessage("Keine Lernabschnittsdaten zur Abschnitt-ID 99 gefunden.");
		}

		@Test
		@DisplayName("Schülerlernabschnitt mit der ID gefunden")
		void get_Found() {
			when(repository.findById(ID_LERNABSCHNITT)).thenReturn(Optional.of(entity));
			stubToApi(apiModel);

			final var result = service.get(ID_LERNABSCHNITT);

			assertThat(result).isSameAs(apiModel);

		}

		@Test
		@DisplayName("Die Kennung der zugeordneten Fachklasse wird an den Mapper übergeben")
		void get_uebergibtKennungFachklasse() {
			entity.Fachklasse_ID = 5L;
			final var fachklasse = new DTOFachklassen(5L);
			fachklasse.Kennung = "10-179-02";
			when(repository.findById(ID_LERNABSCHNITT)).thenReturn(Optional.of(entity));
			when(fachklasseRepository.findMapByIds(List.of(5L))).thenReturn(Map.of(5L, fachklasse));
			stubToApi(apiModel);

			service.get(ID_LERNABSCHNITT);

			assertThat(captureContext().kennungFachklasse()).isEqualTo("10-179-02");
		}

		@Test
		@DisplayName("Schuljahresabschnitt zum Schülerlernabschnitt mit der ID nicht gefunden")
		void get_schuljahresabschnittNotFound() {
			when(repository.findById(ID_LERNABSCHNITT)).thenReturn(Optional.of(entity));
			when(schuljahresabschnitteRepo.findListByIds(List.of(ID_SCHULJAHRESABSCHNITT))).thenReturn(List.of());

			assertThatThrownBy(() -> service.get(ID_LERNABSCHNITT))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Keine Schuljahresabschnitte gefunden für IDs: " + "[" + ID_SCHULJAHRESABSCHNITT + "]");
		}

		@Test
		@DisplayName("Bemerkungen zum Schülerlernabschnitt werden in den Kontext übernommen")
		void get_bemerkungen() {
			when(repository.findById(ID_LERNABSCHNITT)).thenReturn(Optional.of(entity));

			final var bemerkung = new DTOSchuelerPSFachBemerkungen(5L, ID_LERNABSCHNITT);
			bemerkung.ASV = "asv";
			bemerkung.LELS = "lels";
			bemerkung.BemerkungVersetzung = "versetzt";
			when(bemerkungRepository.findMapByLernabschnittID(List.of(ID_LERNABSCHNITT)))
					.thenReturn(Map.of(ID_LERNABSCHNITT, bemerkung));

			stubToApi(apiModel);

			service.get(ID_LERNABSCHNITT);

			final var ctx = captureContext();
			assertThat(ctx.bemerkung().zeugnisASV).isEqualTo("asv");
			assertThat(ctx.bemerkung().zeugnisLELS).isEqualTo("lels");
			assertThat(ctx.bemerkung().versetzungsentscheidung).isEqualTo("versetzt");
		}

		@Test
		@DisplayName("Leistungsdaten zum Schülerlernabschnitt werden gemappt in den Kontext übernommen")
		void get_leistungen() {
			when(repository.findById(ID_LERNABSCHNITT)).thenReturn(Optional.of(entity));

			final var leistung = new DTOSchuelerLeistungsdaten(100L, ID_LERNABSCHNITT, 7L);
			when(leistungsdatenRepository.getMapListByLernabschnittsIds(List.of(ID_LERNABSCHNITT)))
					.thenReturn(Map.of(ID_LERNABSCHNITT, List.of(leistung)));

			stubToApi(apiModel);

			service.get(ID_LERNABSCHNITT);

			final var ctx = captureContext();
			assertThat(ctx.leistungsdaten()).singleElement()
					.hasFieldOrPropertyWithValue("id", 100L)
					.hasFieldOrPropertyWithValue("lernabschnittID", ID_LERNABSCHNITT)
					.hasFieldOrPropertyWithValue("fachID", 7L);
		}
	}

	// -------------------------------------------------------------------------
	// getListBySchuelerAndSchuljahresabschnitt
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getListBySchuelerAndSchuljahresabschnitt")
	class GetListBySchuelerAndSchuljahresabschnitt {

		@Test
		@DisplayName("Keine Lernabschnitte zum Schüler im Schuljahresabschnitt - leere Liste")
		void getList_leer() {
			when(repository.findListBySchuelerAndSchuljahresabschnitt(ID_SCHUELER, ID_SCHULJAHRESABSCHNITT))
					.thenReturn(List.of());

			final var result = service.getListBySchuelerAndSchuljahresabschnitt(ID_SCHUELER, ID_SCHULJAHRESABSCHNITT);

			assertThat(result).isEmpty();
			verifyNoInteractions(mapper, schuljahresabschnitteRepo, eigeneSchuleService,
					bemerkungRepository, leistungsdatenRepository);
		}

		@Test
		@DisplayName("Liefert mehrere Lernabschnitte in der richtigen Reihenfolge zurück")
		void getList_reihenfolge() {
			final var abschnitt5 = createEntity(5L, ID_SCHULJAHRESABSCHNITT);
			final var abschnitt7 = createEntity(7L, ID_SCHULJAHRESABSCHNITT);
			when(repository.findListBySchuelerAndSchuljahresabschnitt(ID_SCHUELER, ID_SCHULJAHRESABSCHNITT))
					.thenReturn(List.of(abschnitt5, abschnitt7));
			when(schuljahresabschnitteRepo.findListByIds(anyCollection()))
					.thenReturn(List.of(createSchuljahresabschnitt(ID_SCHULJAHRESABSCHNITT)));
			when(mapper.toApi(any(DTOSchuelerLernabschnittsdaten.class), anyInt(), any(Schulform.class),
					any(SchuelerLernabschnittsdatenMappingContext.class)))
					.thenAnswer(invocation -> {
						final DTOSchuelerLernabschnittsdaten e = invocation.getArgument(0);
						return createApiModel(e.ID);
					});

			final var result = service.getListBySchuelerAndSchuljahresabschnitt(ID_SCHUELER, ID_SCHULJAHRESABSCHNITT);

			assertThat(result).extracting(daten -> daten.id).containsExactly(5L, 7L);
		}
	}

	// -------------------------------------------------------------------------
	// getListBySchuelerIDsOhneLeistungsdaten
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getListBySchuelerIDsOhneLeistungsdaten")
	class GetListBySchuelerIDsOhneLeistungsdaten {

		@Test
		@DisplayName("Keine Lernabschnitte zu den Schülern - leere Liste")
		void getListOhneLeistungsdaten_leer() {
			when(repository.findListBySchuelerIDs(List.of(ID_SCHUELER))).thenReturn(List.of());

			final var result = service.getListBySchuelerIDsOhneLeistungsdaten(List.of(ID_SCHUELER));

			assertThat(result).isEmpty();
			verifyNoInteractions(mapper, schuljahresabschnitteRepo, bemerkungRepository, leistungsdatenRepository);
		}

		@Test
		@DisplayName("Lädt die Bemerkungen, aber keine Leistungsdaten - Reihenfolge bleibt erhalten")
		void getListOhneLeistungsdaten_mitBemerkungenOhneLeistungsdaten() {
			final var abschnitt5 = createEntity(5L, ID_SCHULJAHRESABSCHNITT);
			final var abschnitt7 = createEntity(7L, ID_SCHULJAHRESABSCHNITT);
			final var fachBem = new DTOSchuelerPSFachBemerkungen(50L, 5L);
			fachBem.ASV = "Arbeitet sorgfältig.";
			when(repository.findListBySchuelerIDs(List.of(ID_SCHUELER))).thenReturn(List.of(abschnitt5, abschnitt7));
			when(schuljahresabschnitteRepo.findListByIds(anyCollection()))
					.thenReturn(List.of(createSchuljahresabschnitt(ID_SCHULJAHRESABSCHNITT)));
			when(bemerkungRepository.findMapByLernabschnittID(List.of(5L, 7L))).thenReturn(Map.of(5L, fachBem));
			final Map<Long, SchuelerLernabschnittsdatenMappingContext> ctxById = new HashMap<>();
			when(mapper.toApi(any(DTOSchuelerLernabschnittsdaten.class), anyInt(), any(Schulform.class),
					any(SchuelerLernabschnittsdatenMappingContext.class)))
					.thenAnswer(invocation -> {
						final DTOSchuelerLernabschnittsdaten e = invocation.getArgument(0);
						ctxById.put(e.ID, invocation.getArgument(3));
						return createApiModel(e.ID);
					});

			final var result = service.getListBySchuelerIDsOhneLeistungsdaten(List.of(ID_SCHUELER));

			assertThat(result).extracting(daten -> daten.id).containsExactly(5L, 7L);
			assertThat(ctxById.get(5L).bemerkung().zeugnisASV).isEqualTo("Arbeitet sorgfältig.");
			assertThat(ctxById.get(7L).bemerkung().zeugnisASV).isEmpty();
			assertThat(ctxById.get(5L).leistungsdaten()).isEmpty();
			assertThat(ctxById.get(7L).leistungsdaten()).isEmpty();
			verifyNoInteractions(leistungsdatenRepository);
		}
	}

	// -------------------------------------------------------------------------
	// patch
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("patch")
	class Patch {

		private MockedStatic<TransactionSupport> transactionSupport;

		@BeforeEach
		void setUp() {
			// führt den Task direkt aus, ohne echte Datenbank-Transaktion
			transactionSupport = mockStatic(TransactionSupport.class);
			transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
					.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());
			lenient().when(repository.findById(ID_LERNABSCHNITT)).thenReturn(Optional.of(entity));
			lenient().when(schuljahresabschnitteRepo.findListByIds(anyCollection()))
					.thenReturn(List.of(createSchuljahresabschnitt(ID_SCHULJAHRESABSCHNITT)));
		}

		@AfterEach
		void tearDown() {
			transactionSupport.close();
		}

		/**
		 * Stellt das Verhalten des echten Mappers für die Jahrgang-ID nach, da der Mapper in diesem Test ein Mock ist.
		 */
		private void stubMapperPatchJahrgang() {
			doAnswer(invocation -> {
				final SchuelerLernabschnittsdatenPatchRequest dto = invocation.getArgument(0);
				final DTOSchuelerLernabschnittsdaten toPatch = invocation.getArgument(1);
				toPatch.Jahrgang_ID = dto.jahrgangID.get();
				return null;
			}).when(mapper).patch(any(), any(), anyInt(), any());
		}

		/**
		 * Stellt das Verhalten des echten Mappers für die Klassen-ID nach, da der Mapper in diesem Test ein Mock ist.
		 */
		private void stubMapperPatchKlasse() {
			doAnswer(invocation -> {
				final SchuelerLernabschnittsdatenPatchRequest dto = invocation.getArgument(0);
				final DTOSchuelerLernabschnittsdaten toPatch = invocation.getArgument(1);
				toPatch.Klassen_ID = dto.klassenID.get();
				return null;
			}).when(mapper).patch(any(), any(), anyInt(), any());
		}

		@Test
		@DisplayName("Schuljahr und Schulform werden nur einmal geladen und auch für die Rückgabe verwendet")
		void patch_schuljahrUndSchulformEinmal() {
			service.patch(ID_LERNABSCHNITT, new SchuelerLernabschnittsdatenPatchRequest());

			verify(schuljahresabschnitteRepo).findListByIds(anyCollection());
			verify(eigeneSchuleService).getSchulform();
		}

		@Test
		@DisplayName("Jahrgang mit der ID existiert nicht - BAD_REQUEST")
		void patch_jahrgangNichtVorhanden() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.jahrgangID = JsonNullable.of(99L);

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Es existiert kein Jahrgang mit der ID 99.");
		}

		@Test
		@DisplayName("Jahrgang wird gesetzt - ASDJahrgang wird aus dem Jahrgang übernommen")
		void patch_jahrgangSetztAsdJahrgang() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.jahrgangID = JsonNullable.of(18L);
			entity.Jahrgang_ID = 17L;
			entity.ASDJahrgang = "05";
			existingJahrgaenge.put(18L, createJahrgang(18L, "06"));
			stubMapperPatchJahrgang();

			service.patch(ID_LERNABSCHNITT, dto);

			assertThat(entity.Jahrgang_ID).isEqualTo(18L);
			assertThat(entity.ASDJahrgang).isEqualTo("06");
		}

		@Test
		@DisplayName("Jahrgang wird entfernt - ASDJahrgang wird ebenfalls entfernt")
		void patch_jahrgangNullEntferntAsdJahrgang() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.jahrgangID = JsonNullable.of(null);
			entity.Jahrgang_ID = 17L;
			entity.ASDJahrgang = "05";
			stubMapperPatchJahrgang();

			service.patch(ID_LERNABSCHNITT, dto);

			assertThat(entity.Jahrgang_ID).isNull();
			assertThat(entity.ASDJahrgang).isNull();
		}

		@Test
		@DisplayName("Klasse gehört zu einem anderen Schuljahresabschnitt - BAD_REQUEST")
		void patch_klasseAndererSchuljahresabschnitt() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.klassenID = JsonNullable.of(46L);
			existingKlassen.put(46L, createKlasse(46L, 21L, null));

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Die Klasse mit der ID 46 gehört nicht zum Schuljahresabschnitt des Lernabschnitts.");
		}

		@Test
		@DisplayName("Jahrgang passt nicht zum Jahrgang der Klasse - BAD_REQUEST")
		void patch_jahrgangNichtKompatibelZurKlasse() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.jahrgangID = JsonNullable.of(18L);
			entity.Klassen_ID = 46L;
			existingJahrgaenge.put(18L, createJahrgang(18L, "06"));
			existingKlassen.put(46L, createKlasse(46L, ID_SCHULJAHRESABSCHNITT, 17L));
			existingJahrgaenge.put(17L, createJahrgang(17L, "05"));
			stubMapperPatchJahrgang();

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Der Jahrgang mit der ID 18 ist für die Klasse mit der ID 46 nicht zulässig.");
		}

		@Test
		@DisplayName("Klasse ohne Jahrgang ist jahrgangsübergreifend - jeder Jahrgang ist zulässig")
		void patch_klasseOhneJahrgangIstJahrgangsuebergreifend() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.jahrgangID = JsonNullable.of(18L);
			entity.Klassen_ID = 46L;
			existingJahrgaenge.put(18L, createJahrgang(18L, "06"));
			existingKlassen.put(46L, createKlasse(46L, ID_SCHULJAHRESABSCHNITT, null));
			stubMapperPatchJahrgang();

			service.patch(ID_LERNABSCHNITT, dto);

			assertThat(entity.Jahrgang_ID).isEqualTo(18L);
			assertThat(entity.ASDJahrgang).isEqualTo("06");
		}

		@Test
		@DisplayName("Klassenwechsel bei veraltetem ASDJahrgang am Lernabschnitt - Kompatibilität wird über den Jahrgangskatalog geprüft")
		void patch_klassenwechselMitVeraltetemAsdJahrgang() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.klassenID = JsonNullable.of(47L);
			entity.Klassen_ID = 46L;
			entity.Jahrgang_ID = 17L;
			entity.ASDJahrgang = "07";
			// anderer Jahrgang der Klasse, aber im Katalog mit demselben ASD-Jahrgang wie der Jahrgang des Lernabschnitts
			existingKlassen.put(47L, createKlasse(47L, ID_SCHULJAHRESABSCHNITT, 16L));
			existingJahrgaenge.put(16L, createJahrgang(16L, "08"));
			existingJahrgaenge.put(17L, createJahrgang(17L, "08"));
			stubMapperPatchKlasse();

			service.patch(ID_LERNABSCHNITT, dto);

			assertThat(entity.Klassen_ID).isEqualTo(47L);
			assertThat(entity.ASDJahrgang).isEqualTo("07");
		}

		@Test
		@DisplayName("Klassenwechsel bei gleichem Jahrgang - kompatibel auch ohne ASD-Jahrgang im Katalog")
		void patch_klassenwechselGleicherJahrgangOhneKatalog() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.klassenID = JsonNullable.of(47L);
			entity.Klassen_ID = 46L;
			entity.Jahrgang_ID = 17L;
			existingKlassen.put(47L, createKlasse(47L, ID_SCHULJAHRESABSCHNITT, 17L));
			stubMapperPatchKlasse();

			service.patch(ID_LERNABSCHNITT, dto);

			assertThat(entity.Klassen_ID).isEqualTo(47L);
		}

		@Test
		@DisplayName("Schwerpunkt mit der ID existiert nicht - BAD_REQUEST")
		void patch_schwerpunktNichtVorhanden() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.schwerpunktID = JsonNullable.of(99L);

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Es existiert kein Schülerschwerpunkt mit der ID 99.");
			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("Schwerpunkt mit der ID existiert - Patch wird an den Mapper weitergegeben")
		void patch_schwerpunktVorhanden() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.schwerpunktID = JsonNullable.of(2L);
			existingSchuelerschwerpunkte.add(2L);

			service.patch(ID_LERNABSCHNITT, dto);

			verify(mapper).patch(any(), any(), anyInt(), any());
		}

		@Test
		@DisplayName("Schwerpunkt wird entfernt - keine Prüfung gegen den Katalog")
		void patch_schwerpunktNull() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.schwerpunktID = JsonNullable.of(null);

			service.patch(ID_LERNABSCHNITT, dto);

			// Der entfernte Wert wird nicht abgefragt, das Repository erhält keine ID
			verify(schuelerschwerpunktRepository).findMapByIds(Set.of());
			verify(mapper).patch(any(), any(), anyInt(), any());
		}

		@Test
		@DisplayName("Tutor mit der ID existiert nicht - BAD_REQUEST")
		void patch_tutorNichtVorhanden() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.tutorID = JsonNullable.of(99L);

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Es existiert kein Lehrer mit der ID 99.");
			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("Sonderpädagoge mit der ID existiert nicht - BAD_REQUEST")
		void patch_sonderpaedagogeNichtVorhanden() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.sonderpaedagogeID = JsonNullable.of(99L);

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Es existiert kein Lehrer mit der ID 99.");
			verifyNoInteractions(mapper);
		}

		@ParameterizedTest(name = "Folgeabschnitt {0}, Abschnitt der Klasse {1}")
		@CsvSource({ "21, 20", "21, 22", ", 21" })
		@DisplayName("Folgeklasse gehört nicht zum folgenden Schuljahresabschnitt - BAD_REQUEST")
		void patch_folgeklasseFalscherSchuljahresabschnitt(final Long idFolgeabschnitt, final long idAbschnittKlasse) {
			stubFolgeabschnitt(idFolgeabschnitt);
			existingKlassen.put(46L, createKlasse(46L, idAbschnittKlasse, null));
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.folgeklassenID = JsonNullable.of(46L);

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Die Folgeklasse mit der ID 46 gehört nicht zum folgenden Schuljahresabschnitt des Lernabschnitts.");
			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("Folgeklasse aus dem folgenden Schuljahresabschnitt oder null - wird übernommen, ohne weitere Abfrage der Schuljahresabschnitte")
		void patch_folgeklasse() {
			stubFolgeabschnitt(21L);
			existingKlassen.put(46L, createKlasse(46L, 21L, null));
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.folgeklassenID = JsonNullable.of(46L);
			service.patch(ID_LERNABSCHNITT, dto);
			verify(schuljahresabschnitteRepo).findListByIds(anyCollection());

			dto.folgeklassenID = JsonNullable.of(null);
			service.patch(ID_LERNABSCHNITT, dto);
			verify(mapper, times(2)).patch(any(), any(), anyInt(), any());
		}

		@Test
		@DisplayName("Folgeklasse mit der ID existiert nicht - BAD_REQUEST")
		void patch_folgeklasseNichtVorhanden() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.folgeklassenID = JsonNullable.of(99L);

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Es existiert keine Klasse mit der ID 99.");
			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("Förderschwerpunkt 1 mit der ID existiert nicht - BAD_REQUEST")
		void patch_foerderschwerpunkt1NichtVorhanden() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.foerderschwerpunkt1ID = JsonNullable.of(99L);

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Es existiert kein Förderschwerpunkt mit der ID 99.");
			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("Förderschwerpunkt 2 mit der ID existiert nicht - BAD_REQUEST")
		void patch_foerderschwerpunkt2NichtVorhanden() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.foerderschwerpunkt2ID = JsonNullable.of(99L);

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Es existiert kein Förderschwerpunkt mit der ID 99.");
			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("Fachklasse mit der ID existiert nicht - BAD_REQUEST")
		void patch_fachklasseNichtVorhanden() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.fachklasseID = JsonNullable.of(99L);

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Es existiert keine Fachklasse mit der ID 99.");
			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("Klassenart mit der ID existiert nicht - BAD_REQUEST")
		void patch_klassenartUngueltig() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.idKlassenart = JsonNullable.of(999999L);

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Es existiert keine gültige Klassenart mit der ID 999999.");
			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("Betreuungsart mit der ID existiert nicht - BAD_REQUEST")
		void patch_betreuungsartUngueltig() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.idBetreuung = JsonNullable.of(999999L);

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Es existiert keine gültige Betreuungsart mit der ID 999999.");
			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("Betreuungsart mit der ID existiert - Patch wird an den Mapper weitergegeben")
		void patch_betreuungsartGueltig() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.idBetreuung = JsonNullable.of(2L);

			service.patch(ID_LERNABSCHNITT, dto);

			verify(mapper).patch(any(), any(), anyInt(), any());
		}

		@ParameterizedTest(name = "Betreuungsart mit der ID {0} existiert - Patch wird an den Mapper weitergegeben")
		@ValueSource(longs = { 1L, 2L, 3L, 4L, 5L, 6L })
		@DisplayName("Alle Betreuungsarten des Katalogs werden akzeptiert")
		void patch_betreuungsartAlleGueltigenIds(final long id) {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.idBetreuung = JsonNullable.of(id);

			service.patch(ID_LERNABSCHNITT, dto);

			verify(mapper).patch(any(), any(), anyInt(), any());
		}

		@ParameterizedTest(name = "Betreuungsart mit der ID {0} existiert nicht - BAD_REQUEST")
		@ValueSource(longs = { -1L, 0L, 7L })
		@DisplayName("IDs außerhalb des Katalogs der Betreuungsarten werden abgelehnt")
		void patch_betreuungsartIdsAusserhalbDesKatalogs(final long id) {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.idBetreuung = JsonNullable.of(id);

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Es existiert keine gültige Betreuungsart mit der ID %d.".formatted(id));
			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("Fehlt idBetreuung im Request, wird die Betreuungsart nicht geprüft")
		void patch_betreuungsartFehltKeinePruefung() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.istGewertet = JsonNullable.of(false);

			service.patch(ID_LERNABSCHNITT, dto);

			verify(mapper).patch(any(), any(), anyInt(), any());
		}

		@Test
		@DisplayName("Schulgliederung mit der ID existiert nicht - BAD_REQUEST")
		void patch_schulgliederungUngueltig() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.idSchulgliederung = JsonNullable.of(999999L);

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Es existiert keine gültige Schulgliederung mit der ID 999999.");
			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("Organisationsform mit der ID existiert für die Schulform nicht - BAD_REQUEST")
		void patch_organisationsformUngueltig() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.idOrganisationsform = JsonNullable.of(999999L);

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Es existiert keine gültige Organisationsform mit der ID 999999 für die Schulform GY.");
			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("Besuchsjahre in der Schuleingangsphase mit der ID existieren nicht - BAD_REQUEST")
		void patch_epJahreUngueltig() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.idEpJahre = JsonNullable.of(999999L);

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Es existiert keine gültige Anzahl an Besuchsjahren in der Schuleingangsphase mit der ID 999999.");
			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("Besuchsjahre 4 in der Schuleingangsphase gibt es im Katalog nicht (alt erlaubt) - BAD_REQUEST")
		void patch_epJahreVierUngueltig() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.idEpJahre = JsonNullable.of(4L);

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Es existiert keine gültige Anzahl an Besuchsjahren in der Schuleingangsphase mit der ID 4.");
			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("Versetzungsvermerk mit der ID existiert für die Schulform nicht - BAD_REQUEST")
		void patch_versetzungsvermerkUngueltig() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.idVersetzungsvermerk = JsonNullable.of(999999L);

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Es existiert kein gültiger Versetzungsvermerk mit der ID 999999 im Schuljahr 2024 für die Schulform GY.");
			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("Bilingualer Zweig mit dem Kürzel existiert für die Schulform nicht - BAD_REQUEST")
		void patch_bilingualerZweigUngueltig() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.bilingualerZweig = JsonNullable.of("XX");

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Es existiert kein gültiger bilingualer Zweig mit dem Kürzel XX im Schuljahr 2024 für die Schulform GY.");
			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("Enddatum vor Anfangsdatum - BAD_REQUEST")
		void patch_datumEndeVorAnfang() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.datumEnde = JsonNullable.of("2024-07-31");
			// Zustand der Entity nach dem (gemockten) Mapper
			entity.DatumVon = "2024-08-01";
			entity.DatumBis = "2024-07-31";

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Das Enddatum 2024-07-31 darf nicht vor dem Anfangsdatum 2024-08-01 liegen.");
		}

		@Test
		@DisplayName("Enddatum gleich Anfangsdatum ist zulässig")
		void patch_datumEndeGleichAnfangErlaubt() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.datumEnde = JsonNullable.of("2024-08-01");
			// Zustand der Entity nach dem (gemockten) Mapper
			entity.DatumVon = "2024-08-01";
			entity.DatumBis = "2024-08-01";

			service.patch(ID_LERNABSCHNITT, dto);

			verify(mapper).patch(any(), any(), anyInt(), any());
		}

		@Test
		@DisplayName("Leeres Enddatum wird wie null behandelt - kein BAD_REQUEST")
		void patch_datumEndeLeerErlaubt() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.datumEnde = JsonNullable.of("");
			entity.DatumVon = "2024-08-01";
			entity.DatumBis = "2025-01-31";

			service.patch(ID_LERNABSCHNITT, dto);

			verify(mapper).patch(any(), any(), anyInt(), any());
		}

		@Test
		@DisplayName("Unentschuldigte Fehlstunden übersteigen die gesamten Fehlstunden - BAD_REQUEST")
		void patch_fehlstundenUnentschuldigtUeberGesamt() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.fehlstundenUnentschuldigt = JsonNullable.of(8);
			// Zustand der Entity nach dem (gemockten) Mapper
			entity.SumFehlStd = 3;
			entity.SumFehlStdU = 8;

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Die unentschuldigten Fehlstunden (8) dürfen die gesamten Fehlstunden (3) nicht übersteigen.");
		}

		@Test
		@DisplayName("Unentschuldigte Fehlstunden gleich den gesamten Fehlstunden ist zulässig")
		void patch_fehlstundenUnentschuldigtGleichGesamtErlaubt() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.fehlstundenGesamt = JsonNullable.of(5);
			// Zustand der Entity nach dem (gemockten) Mapper
			entity.SumFehlStd = 5;
			entity.SumFehlStdU = 5;

			service.patch(ID_LERNABSCHNITT, dto);

			verify(mapper).patch(any(), any(), anyInt(), any());
		}

		@Test
		@DisplayName("Lernabschnitt mit der ID existiert nicht - NOT_FOUND")
		void patch_lernabschnittNichtVorhanden() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.fehlstundenGesamt = JsonNullable.of(5);
			when(repository.findById(99L)).thenReturn(Optional.empty());

			assertThatThrownBy(() -> service.patch(99L, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.NOT_FOUND)
					.hasMessage("Keine Lernabschnittsdaten zur Abschnitt-ID 99 gefunden.");
			verifyNoInteractions(benutzerKompetenzService, mapper);
		}

		@Test
		@DisplayName("Klassenwechsel - Kompetenz wird für alte und neue Klasse geprüft")
		void patch_kompetenzAlteUndNeueKlasse() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.klassenID = JsonNullable.of(47L);
			entity.Klassen_ID = 46L;
			existingKlassen.put(47L, createKlasse(47L, ID_SCHULJAHRESABSCHNITT, null));

			service.patch(ID_LERNABSCHNITT, dto);

			verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(46L, 47L);
		}

		@Test
		@DisplayName("Kein Klassenwechsel - Kompetenz wird nur für die aktuelle Klasse geprüft")
		void patch_kompetenzNurAktuelleKlasse() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			entity.Klassen_ID = 46L;

			service.patch(ID_LERNABSCHNITT, dto);

			verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(46L);
		}

		@Test
		@DisplayName("Keine Kompetenz für die Klasse - FORBIDDEN, es wird nichts gepatcht")
		void patch_keineKompetenz() {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			entity.Klassen_ID = 46L;
			doThrow(new ApiOperationException(Response.Status.FORBIDDEN, "keine Kompetenz"))
					.when(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(46L);

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.FORBIDDEN);
			verifyNoInteractions(mapper);
		}
	}

	// -------------------------------------------------------------------------
	// patchBemerkungen
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("patchBemerkungen")
	class PatchBemerkungen {

		private MockedStatic<TransactionSupport> transactionSupport;

		@BeforeEach
		void setUp() {
			// führt den Task direkt aus, ohne echte Datenbank-Transaktion (Runnable-Variante, da ohne Rückgabe)
			transactionSupport = mockStatic(TransactionSupport.class);
			transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Runnable>any()))
					.thenAnswer(invocation -> {
						invocation.getArgument(0, Runnable.class).run();
						return null;
					});
			lenient().when(repository.findById(ID_LERNABSCHNITT)).thenReturn(Optional.of(entity));
		}

		@AfterEach
		void tearDown() {
			transactionSupport.close();
		}

		@Test
		@DisplayName("Lernabschnitt mit der ID existiert nicht - NOT_FOUND")
		void patchBemerkungen_lernabschnittNichtVorhanden() {
			final var dto = new SchuelerLernabschnittBemerkungenPatchRequest();
			when(repository.findById(99L)).thenReturn(Optional.empty());

			assertThatThrownBy(() -> service.patchBemerkungen(99L, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.NOT_FOUND);
		}

		@Test
		@DisplayName("Nur allgemeine Zeugnisbemerkung - wird am Lernabschnitt gesetzt, Fach-Bemerkungen bleiben unberührt")
		void patchBemerkungen_nurZeugnisAllgemein() {
			final var dto = new SchuelerLernabschnittBemerkungenPatchRequest();
			dto.zeugnisAllgemein = JsonNullable.of("Versetzt.");

			service.patchBemerkungen(ID_LERNABSCHNITT, dto);

			assertThat(entity.ZeugnisBem).isEqualTo("Versetzt.");
			verify(bemerkungRepository, never()).findMapByLernabschnittID(anyCollection());
			verify(bemerkungRepository, never()).create(any(DTOSchuelerPSFachBemerkungen.class));
		}

		@Test
		@DisplayName("Fach-Bemerkungen existieren - Feld wird gesetzt, es wird kein neuer Datensatz angelegt")
		void patchBemerkungen_fachBemerkungVorhanden() {
			final var dto = new SchuelerLernabschnittBemerkungenPatchRequest();
			dto.zeugnisASV = JsonNullable.of("Arbeitet sorgfältig.");
			final var fachBem = new DTOSchuelerPSFachBemerkungen(5L, ID_LERNABSCHNITT);
			fachBem.AUE = "bleibt";
			when(bemerkungRepository.findMapByLernabschnittID(List.of(ID_LERNABSCHNITT))).thenReturn(Map.of(ID_LERNABSCHNITT, fachBem));

			service.patchBemerkungen(ID_LERNABSCHNITT, dto);

			assertThat(fachBem.ASV).isEqualTo("Arbeitet sorgfältig.");
			assertThat(fachBem.AUE).isEqualTo("bleibt");
			assertThat(entity.ZeugnisBem).isNull();
			verify(bemerkungRepository, never()).create(any(DTOSchuelerPSFachBemerkungen.class));
		}

		@Test
		@DisplayName("Fach-Bemerkungen fehlen - neuer Datensatz zum Lernabschnitt wird angelegt")
		void patchBemerkungen_fachBemerkungWirdAngelegt() {
			final var dto = new SchuelerLernabschnittBemerkungenPatchRequest();
			dto.versetzungsentscheidung = JsonNullable.of("Versetzt nach Konferenzbeschluss.");

			service.patchBemerkungen(ID_LERNABSCHNITT, dto);

			final ArgumentCaptor<DTOSchuelerPSFachBemerkungen> captor = ArgumentCaptor.forClass(DTOSchuelerPSFachBemerkungen.class);
			verify(bemerkungRepository).create(captor.capture());
			assertThat(captor.getValue().Abschnitt_ID).isEqualTo(ID_LERNABSCHNITT);
			assertThat(captor.getValue().BemerkungVersetzung).isEqualTo("Versetzt nach Konferenzbeschluss.");
		}

		@Test
		@DisplayName("Leerer Patch - es wird nichts geändert und nichts angelegt")
		void patchBemerkungen_leererPatch() {
			final var dto = new SchuelerLernabschnittBemerkungenPatchRequest();
			entity.ZeugnisBem = "bleibt";

			service.patchBemerkungen(ID_LERNABSCHNITT, dto);

			assertThat(entity.ZeugnisBem).isEqualTo("bleibt");
			verify(bemerkungRepository, never()).create(any(DTOSchuelerPSFachBemerkungen.class));
		}

		@Test
		@DisplayName("Keine Kompetenz für die Klasse - FORBIDDEN, es wird nichts geändert")
		void patchBemerkungen_keineKompetenz() {
			final var dto = new SchuelerLernabschnittBemerkungenPatchRequest();
			dto.zeugnisAllgemein = JsonNullable.of("neu");
			entity.Klassen_ID = 46L;
			entity.ZeugnisBem = "alt";
			doThrow(new ApiOperationException(Response.Status.FORBIDDEN, "keine Kompetenz"))
					.when(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(46L);

			assertThatThrownBy(() -> service.patchBemerkungen(ID_LERNABSCHNITT, dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.FORBIDDEN);
			assertThat(entity.ZeugnisBem).isEqualTo("alt");
			verify(bemerkungRepository, never()).create(any(DTOSchuelerPSFachBemerkungen.class));
		}
	}

	// -------------------------------------------------------------------------
	// create
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("create")
	class Create {

		private MockedStatic<TransactionSupport> transactionSupport;

		@BeforeEach
		void setUp() {
			// führt den Task direkt aus, ohne echte Datenbank-Transaktion
			transactionSupport = mockStatic(TransactionSupport.class);
			transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
					.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());
			lenient().when(schuljahresabschnitteRepo.findListByIds(anyCollection()))
					.thenReturn(List.of(createSchuljahresabschnitt(ID_SCHULJAHRESABSCHNITT)));
			lenient().when(schuelerRepository.existsById(ID_SCHUELER)).thenReturn(true);
		}

		@AfterEach
		void tearDown() {
			transactionSupport.close();
		}

		private static SchuelerLernabschnittCreateRequest createRequest(final long idSchueler, final long idSchuljahresabschnitt) {
			final var dto = new SchuelerLernabschnittCreateRequest();
			dto.schuelerID = idSchueler;
			dto.schuljahresabschnitt = idSchuljahresabschnitt;
			return dto;
		}

		/**
		 * Stellt das Verhalten des echten Mappers nach, da der Mapper in diesem Test ein Mock ist.
		 */
		private void stubMapper() {
			when(mapper.toDomain(any(SchuelerLernabschnittCreateRequest.class), anyInt(), any(Schulform.class)))
					.thenAnswer(invocation -> SchuelerLernabschnittsdatenMapper.INSTANCE.toDomain(invocation.getArgument(0),
							invocation.getArgument(1, Integer.class), invocation.getArgument(2, Schulform.class)));
			lenient().when(repository.create(any(DTOSchuelerLernabschnittsdaten.class)))
					.thenAnswer(invocation -> invocation.getArgument(0));
			lenient().when(mapper.toApi(any(DTOSchuelerLernabschnittsdaten.class), anyInt(), any(Schulform.class),
					any(SchuelerLernabschnittsdatenMappingContext.class)))
					.thenReturn(new SchuelerLernabschnittsdaten());
		}

		@Test
		@DisplayName("Mit Klasse und Jahrgang - Lernabschnitt wird mit Defaults und ASDJahrgang angelegt")
		void create_mitKlasseUndJahrgang() {
			existingKlassen.put(46L, createKlasse(46L, ID_SCHULJAHRESABSCHNITT, 17L));
			existingJahrgaenge.put(18L, createJahrgang(18L, "05"));
			existingJahrgaenge.put(17L, createJahrgang(17L, "05"));
			stubMapper();
			final var dto = createRequest(ID_SCHUELER, ID_SCHULJAHRESABSCHNITT);
			dto.klassenID = 46L;
			dto.jahrgangID = 18L;

			service.create(dto);

			final ArgumentCaptor<DTOSchuelerLernabschnittsdaten> captor = ArgumentCaptor.forClass(DTOSchuelerLernabschnittsdaten.class);
			verify(repository).create(captor.capture());
			final var neu = captor.getValue();
			assertThat(neu.Schueler_ID).isEqualTo(ID_SCHUELER);
			assertThat(neu.Schuljahresabschnitts_ID).isEqualTo(ID_SCHULJAHRESABSCHNITT);
			assertThat(neu.WechselNr).isZero();
			assertThat(neu.Klassen_ID).isEqualTo(46L);
			assertThat(neu.Jahrgang_ID).isEqualTo(18L);
			assertThat(neu.ASDJahrgang).isEqualTo("05");
			assertThat(neu.SemesterWertung).isTrue();
			assertThat(neu.FachPraktAnteilAusr).isTrue();
			assertThat(neu.meldungBAN).isFalse();
			assertThat(neu.Schwerbehinderung).isFalse();
			assertThat(neu.AOSF).isFalse();
			assertThat(neu.Autist).isFalse();
			assertThat(neu.ZieldifferentesLernen).isFalse();
			assertThat(neu.Wiederholung).isFalse();
			verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(46L);
		}

		@Test
		@DisplayName("Schuljahr und Schulform werden nur einmal geladen und auch für die Rückgabe verwendet")
		void create_schuljahrUndSchulformEinmal() {
			stubMapper();

			service.create(createRequest(ID_SCHUELER, ID_SCHULJAHRESABSCHNITT));

			verify(schuljahresabschnitteRepo).findListByIds(anyCollection());
			verify(eigeneSchuleService).getSchulform();
		}

		@Test
		@DisplayName("Mit weiteren Feldern des Create-Requests - die Felder werden übernommen, die übrigen behalten ihre Defaults")
		void create_mitWeiterenFeldern() {
			existingLehrer.add(12L);
			stubMapper();
			final var dto = createRequest(ID_SCHUELER, ID_SCHULJAHRESABSCHNITT);
			dto.datumAnfang = "2024-08-01";
			dto.datumEnde = "2025-01-31";
			dto.istWiederholung = true;
			dto.fehlstundenGesamt = 10;
			dto.fehlstundenUnentschuldigt = 2;
			dto.tutorID = 12L;

			service.create(dto);

			final ArgumentCaptor<DTOSchuelerLernabschnittsdaten> captor = ArgumentCaptor.forClass(DTOSchuelerLernabschnittsdaten.class);
			verify(repository).create(captor.capture());
			final var neu = captor.getValue();
			assertThat(neu.DatumVon).isEqualTo("2024-08-01");
			assertThat(neu.DatumBis).isEqualTo("2025-01-31");
			assertThat(neu.Wiederholung).isTrue();
			assertThat(neu.SumFehlStd).isEqualTo(10);
			assertThat(neu.SumFehlStdU).isEqualTo(2);
			assertThat(neu.Tutor_ID).isEqualTo(12L);
			assertThat(neu.Klassen_ID).isNull();
			assertThat(neu.SemesterWertung).isTrue();
			assertThat(neu.Schwerbehinderung).isFalse();
			verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen((Long) null);
		}

		@Test
		@DisplayName("Ohne weitere Felder - Lernabschnitt wird mit den Defaults angelegt und als API-Modell zurückgegeben")
		void create_nurPflichtfelder() {
			stubMapper();

			final var result = service.create(createRequest(ID_SCHUELER, ID_SCHULJAHRESABSCHNITT));

			final ArgumentCaptor<DTOSchuelerLernabschnittsdaten> captor = ArgumentCaptor.forClass(DTOSchuelerLernabschnittsdaten.class);
			verify(repository).create(captor.capture());
			assertThat(captor.getValue()).satisfies(neu -> {
				assertThat(neu.Klassen_ID).isNull();
				assertThat(neu.Jahrgang_ID).isNull();
				assertThat(neu.ASDJahrgang).isNull();
				assertThat(neu.SemesterWertung).isTrue();
				assertThat(neu.idBetreuung).isEqualTo(1L);
			});
			assertThat(result).isNotNull();
		}

		@Test
		@DisplayName("Schuljahresabschnitt existiert nicht - BAD_REQUEST, es wird nichts angelegt")
		void create_schuljahresabschnittNichtVorhanden() {
			when(schuljahresabschnitteRepo.findListByIds(anyCollection())).thenReturn(List.of());
			final var dto = createRequest(ID_SCHUELER, 99L);

			assertThatThrownBy(() -> service.create(dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
			verify(repository, never()).create(any(DTOSchuelerLernabschnittsdaten.class));
		}

		@Test
		@DisplayName("Schüler existiert nicht - BAD_REQUEST, es wird nichts angelegt")
		void create_schuelerNichtVorhanden() {
			when(schuelerRepository.existsById(ID_SCHUELER)).thenReturn(false);
			final var dto = createRequest(ID_SCHUELER, ID_SCHULJAHRESABSCHNITT);

			assertThatThrownBy(() -> service.create(dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Es existiert kein Schüler mit der ID %d.".formatted(ID_SCHUELER));
			verify(repository, never()).create(any(DTOSchuelerLernabschnittsdaten.class));
		}

		@Test
		@DisplayName("Schüler hat im Schuljahresabschnitt bereits einen Lernabschnitt mit Wechsel-Nr. 0 - CONFLICT, es wird nichts angelegt")
		void create_lernabschnittBereitsVorhanden() {
			final var vorhanden = createEntity(5L, ID_SCHULJAHRESABSCHNITT);
			vorhanden.WechselNr = 0;
			when(repository.findListBySchuelerAndSchuljahresabschnitt(ID_SCHUELER, ID_SCHULJAHRESABSCHNITT)).thenReturn(List.of(vorhanden));
			final var dto = createRequest(ID_SCHUELER, ID_SCHULJAHRESABSCHNITT);

			assertThatThrownBy(() -> service.create(dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.CONFLICT)
					.hasMessage("Der Schüler mit der ID %d hat im Schuljahresabschnitt mit der ID %d bereits einen Lernabschnitt."
							.formatted(ID_SCHUELER, ID_SCHULJAHRESABSCHNITT));
			verify(repository, never()).create(any(DTOSchuelerLernabschnittsdaten.class));
		}

		@Test
		@DisplayName("Schüler hat im Schuljahresabschnitt nur einen Lernabschnitt mit Wechsel-Nr. größer 0 - Lernabschnitt wird angelegt")
		void create_nurLernabschnittMitWechselNrGroesserNullVorhanden() {
			final var vorhanden = createEntity(5L, ID_SCHULJAHRESABSCHNITT);
			vorhanden.WechselNr = 1;
			when(repository.findListBySchuelerAndSchuljahresabschnitt(ID_SCHUELER, ID_SCHULJAHRESABSCHNITT)).thenReturn(List.of(vorhanden));
			stubMapper();

			service.create(createRequest(ID_SCHUELER, ID_SCHULJAHRESABSCHNITT));

			verify(repository).create(any(DTOSchuelerLernabschnittsdaten.class));
		}

		@Test
		@DisplayName("Folgeklasse gehört nicht zum folgenden Schuljahresabschnitt - BAD_REQUEST")
		void create_folgeklasseFalscherSchuljahresabschnitt() {
			stubFolgeabschnitt(21L);
			existingKlassen.put(46L, createKlasse(46L, ID_SCHULJAHRESABSCHNITT, null));
			final var dto = createRequest(ID_SCHUELER, ID_SCHULJAHRESABSCHNITT);
			dto.folgeklassenID = 46L;

			assertThatThrownBy(() -> service.create(dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Die Folgeklasse mit der ID 46 gehört nicht zum folgenden Schuljahresabschnitt des Lernabschnitts.");
			verify(repository, never()).create(any(DTOSchuelerLernabschnittsdaten.class));
		}

		@Test
		@DisplayName("Klasse gehört zu einem anderen Schuljahresabschnitt - BAD_REQUEST")
		void create_klasseAndererSchuljahresabschnitt() {
			existingKlassen.put(46L, createKlasse(46L, 21L, null));
			final var dto = createRequest(ID_SCHUELER, ID_SCHULJAHRESABSCHNITT);
			dto.klassenID = 46L;

			assertThatThrownBy(() -> service.create(dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Die Klasse mit der ID 46 gehört nicht zum Schuljahresabschnitt des Lernabschnitts.");
			verify(repository, never()).create(any(DTOSchuelerLernabschnittsdaten.class));
		}

		@Test
		@DisplayName("Jahrgang passt nicht zum Jahrgang der Klasse - BAD_REQUEST")
		void create_jahrgangNichtKompatibelZurKlasse() {
			existingKlassen.put(46L, createKlasse(46L, ID_SCHULJAHRESABSCHNITT, 17L));
			existingJahrgaenge.put(18L, createJahrgang(18L, "06"));
			existingJahrgaenge.put(17L, createJahrgang(17L, "05"));
			stubMapper();
			final var dto = createRequest(ID_SCHUELER, ID_SCHULJAHRESABSCHNITT);
			dto.klassenID = 46L;
			dto.jahrgangID = 18L;

			assertThatThrownBy(() -> service.create(dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Der Jahrgang mit der ID 18 ist für die Klasse mit der ID 46 nicht zulässig.");
			verify(repository, never()).create(any(DTOSchuelerLernabschnittsdaten.class));
		}

		@Test
		@DisplayName("Tutor existiert nicht - BAD_REQUEST, es wird nichts angelegt")
		void create_tutorNichtVorhanden() {
			final var dto = createRequest(ID_SCHUELER, ID_SCHULJAHRESABSCHNITT);
			dto.tutorID = 99L;

			assertThatThrownBy(() -> service.create(dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage("Es existiert kein Lehrer mit der ID 99.");
			verify(repository, never()).create(any(DTOSchuelerLernabschnittsdaten.class));
		}

		@Test
		@DisplayName("Enddatum liegt vor dem Anfangsdatum - BAD_REQUEST")
		void create_enddatumVorAnfangsdatum() {
			final var dto = createRequest(ID_SCHUELER, ID_SCHULJAHRESABSCHNITT);
			dto.datumAnfang = "2025-01-31";
			dto.datumEnde = "2024-08-01";

			assertThatThrownBy(() -> service.create(dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
			verify(repository, never()).create(any(DTOSchuelerLernabschnittsdaten.class));
		}

		@Test
		@DisplayName("Keine Kompetenz für die Klasse - FORBIDDEN, es wird nichts angelegt")
		void create_keineKompetenz() {
			doThrow(new ApiOperationException(Response.Status.FORBIDDEN, "keine Kompetenz"))
					.when(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(46L);
			final var dto = createRequest(ID_SCHUELER, ID_SCHULJAHRESABSCHNITT);
			dto.klassenID = 46L;

			assertThatThrownBy(() -> service.create(dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.FORBIDDEN);
			verify(repository, never()).create(any(DTOSchuelerLernabschnittsdaten.class));
			verifyNoInteractions(klassenRepository);
		}
	}

	@Nested
	@DisplayName("patch - EP-Jahre")
	class PatchEpJahre {

		private MockedStatic<TransactionSupport> transactionSupport;

		@BeforeEach
		void setUp() {
			// führt den Task direkt aus, ohne echte Datenbank-Transaktion
			transactionSupport = mockStatic(TransactionSupport.class);
			transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
					.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());
			entity.ASDJahrgang = "01";
			entity.WechselNr = 0;
			lenient().when(eigeneSchuleService.getSchulform()).thenReturn(Schulform.G);
			lenient().when(repository.findById(ID_LERNABSCHNITT)).thenReturn(Optional.of(entity));
			lenient().when(schuljahresabschnitteRepo.findListByIds(anyCollection()))
					.thenReturn(List.of(createSchuljahresabschnitt(ID_SCHULJAHRESABSCHNITT)));
			lenient().when(mapper.toApi(any(DTOSchuelerLernabschnittsdaten.class), anyInt(), any(Schulform.class),
					any(SchuelerLernabschnittsdatenMappingContext.class)))
					.thenReturn(new SchuelerLernabschnittsdaten());
			stubMapperPatch();
			stubLernabschnitteDesSchuelers();
		}

		@AfterEach
		void tearDown() {
			transactionSupport.close();
		}

		private static SchuelerLernabschnittsdatenPatchRequest createPatchRequest(final long idEpJahre) {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.idEpJahre = JsonNullable.of(idEpJahre);
			return dto;
		}

		/**
		 * Alle Lernabschnitte des Schülers, die das Repository zurückgibt. Der geänderte Lernabschnitt ({@code entity})
		 * ist als dieselbe Instanz enthalten wie in {@code findById}.
		 *
		 * @param weitere   die weiteren Lernabschnitte des Schülers
		 */
		private void stubLernabschnitteDesSchuelers(final DTOSchuelerLernabschnittsdaten... weitere) {
			final List<DTOSchuelerLernabschnittsdaten> alle = new ArrayList<>();
			alle.add(entity);
			alle.addAll(List.of(weitere));
			lenient().when(repository.findListBySchuelerIDs(anyCollection())).thenReturn(alle);
		}

		/**
		 * Stellt das Verhalten des echten Mappers für Jahrgang und EP-Jahre nach, da der Mapper in diesen Tests ein Mock ist.
		 */
		private void stubMapperPatch() {
			lenient().doAnswer(invocation -> {
				final SchuelerLernabschnittsdatenPatchRequest dto = invocation.getArgument(0);
				final DTOSchuelerLernabschnittsdaten toPatch = invocation.getArgument(1);
				if (dto.jahrgangID.isPresent()) {
					toPatch.Jahrgang_ID = dto.jahrgangID.get();
				}
				if (dto.idEpJahre.isPresent()) {
					toPatch.EPJahre = (dto.idEpJahre.get() == null) ? null : dto.idEpJahre.get().intValue();
				}
				return null;
			}).when(mapper).patch(any(), any(), anyInt(), any());
		}

		private void verifyNichtGepatcht() {
			verify(mapper, never()).patch(any(), any(), anyInt(), any());
		}

		// --- Nur an Schulen mit Primarbereich ---

		@ParameterizedTest
		@EnumSource(value = Schulform.class, names = { "G", "PS" })
		@DisplayName("Schule mit Primarbereich - EP-Jahre im Jahrgang 1 dürfen geändert werden")
		void patch_epJahre_schuleMitPrimarbereich(final Schulform schulform) {
			lenient().when(eigeneSchuleService.getSchulform()).thenReturn(schulform);
			entity.ASDJahrgang = "01";

			final var patchRequest = createPatchRequest(2L);

			assertThatCode(() -> service.patch(ID_LERNABSCHNITT, patchRequest)).doesNotThrowAnyException();

			assertThat(entity.EPJahre).isEqualTo(2);
		}

		@ParameterizedTest
		@EnumSource(value = Schulform.class, names = { "GY", "GE", "R", "H", "BK" })
		@DisplayName("Schule ohne Primarbereich - Änderung der EP-Jahre ist nicht erlaubt - BAD_REQUEST")
		void patch_epJahre_schuleOhnePrimarbereich(final Schulform schulform) {
			lenient().when(eigeneSchuleService.getSchulform()).thenReturn(schulform);
			entity.ASDJahrgang = "01";

			final var patchRequest = createPatchRequest(2L);

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, patchRequest))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

			verifyNichtGepatcht();
			assertThat(entity.EPJahre).isNull();
		}

		@Test
		@DisplayName("Schule ohne Primarbereich - ein Patch ohne EP-Jahre ist weiterhin möglich und ändert keine EP-Jahre")
		void patch_ohneEpJahre_schuleOhnePrimarbereich() {
			lenient().when(eigeneSchuleService.getSchulform()).thenReturn(Schulform.GY);
			entity.ASDJahrgang = "05";
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.fehlstundenGesamt = JsonNullable.of(3);

			assertThatCode(() -> service.patch(ID_LERNABSCHNITT, dto)).doesNotThrowAnyException();

			verify(repository, never()).findListBySchuelerIDs(anyCollection());
		}

		// --- Ab Jahrgang 3 schreibgeschützt ---

		@ParameterizedTest
		@ValueSource(strings = { "01", "02" })
		@DisplayName("Jahrgang 1 und 2 - EP-Jahre dürfen geändert werden")
		void patch_epJahre_jahrgang1und2(final String asdJahrgang) {
			entity.ASDJahrgang = asdJahrgang;

			final var patchRequest = createPatchRequest(3L);

			assertThatCode(() -> service.patch(ID_LERNABSCHNITT, patchRequest)).doesNotThrowAnyException();

			assertThat(entity.EPJahre).isEqualTo(3);
		}

		@ParameterizedTest
		@ValueSource(strings = { "03", "04", "05" })
		@DisplayName("Ab Jahrgang 3 - EP-Jahre sind schreibgeschützt - BAD_REQUEST")
		void patch_epJahre_abJahrgang3Schreibgeschuetzt(final String asdJahrgang) {
			entity.ASDJahrgang = asdJahrgang;
			entity.EPJahre = 2;

			final var patchRequest = createPatchRequest(3L);

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, patchRequest))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

			verifyNichtGepatcht();
			assertThat(entity.EPJahre).isEqualTo(2);
		}

		@Test
		@DisplayName("Jahrgang wird im selben Request von 2 auf 3 geändert - EP-Jahre sind bereits schreibgeschützt - BAD_REQUEST")
		void patch_epJahre_jahrgangWechselAuf3() {
			entity.ASDJahrgang = "02";
			stubJahrgang(18L, "03");
			final var patchRequest = createPatchRequest(3L);
			patchRequest.jahrgangID = JsonNullable.of(18L);

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, patchRequest))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

			verifyNichtGepatcht();
		}

		@Test
		@DisplayName("Jahrgang wird im selben Request von 3 auf 2 geändert - EP-Jahre sind jetzt änderbar")
		void patch_epJahre_jahrgangWechselAuf2() {
			entity.ASDJahrgang = "03";
			entity.EPJahre = 2;
			stubJahrgang(17L, "02");
			final var patchRequest = createPatchRequest(3L);
			patchRequest.jahrgangID = JsonNullable.of(17L);

			assertThatCode(() -> service.patch(ID_LERNABSCHNITT, patchRequest)).doesNotThrowAnyException();

			assertThat(entity.EPJahre).isEqualTo(3);
		}

		// --- Fortschreibung auf die Jahrgänge 3 und 4 ---

		@Test
		@DisplayName("Szenario 2 - 2. Klasse wird wiederholt: EP-Jahre 3 im 2. Durchgang werden in Jahrgang 3 und 4 übernommen")
		void patch_epJahre_wiederholung2Klasse_schreibtAufJg3UndJg4Fort() {
			entity.ASDJahrgang = "02";
			entity.EPJahre = 2;
			final var jg1 = createLernabschnitt(2L, "01", 1);
			final var jg2ErsterDurchgang = createLernabschnitt(3L, "02", 2);
			final var jg3 = createLernabschnitt(4L, "03", 2);
			final var jg4 = createLernabschnitt(5L, "04", 2);
			stubLernabschnitteDesSchuelers(jg1, jg2ErsterDurchgang, jg3, jg4);

			final var patchRequest = createPatchRequest(3L);

			service.patch(ID_LERNABSCHNITT, patchRequest);

			assertThat(List.of(entity, jg3, jg4)).extracting(lernabschnitt -> lernabschnitt.EPJahre).containsOnly(3);
		}

		@Test
		@DisplayName("Fortschreibung ändert die Lernabschnitte der Jahrgänge 1 und 2 nicht")
		void patch_epJahre_fortschreibungLaesstJg1Und2Unveraendert() {
			entity.ASDJahrgang = "02";
			entity.EPJahre = 2;
			final var jg1 = createLernabschnitt(2L, "01", 1);
			final var jg2ErsterDurchgang = createLernabschnitt(3L, "02", 2);
			final var jg3 = createLernabschnitt(4L, "03", 2);
			stubLernabschnitteDesSchuelers(jg1, jg2ErsterDurchgang, jg3);

			final var patchRequest = createPatchRequest(3L);

			service.patch(ID_LERNABSCHNITT, patchRequest);

			assertThat(List.of(jg1, jg2ErsterDurchgang, jg3)).extracting(lernabschnitt -> lernabschnitt.EPJahre).containsExactly(1, 2, 3);
		}

		@Test
		@DisplayName("Fortschreibung verwendet das Maximum aller EP-Jahre der Jahrgänge 1 und 2, nicht den zuletzt gesetzten Wert")
		void patch_epJahre_fortschreibungVerwendetMaximum() {
			entity.ASDJahrgang = "01";
			entity.EPJahre = 1;
			final var jg2 = createLernabschnitt(2L, "02", 3);
			final var jg3 = createLernabschnitt(3L, "03", 2);
			stubLernabschnitteDesSchuelers(jg2, jg3);

			final var patchRequest = createPatchRequest(2L);

			service.patch(ID_LERNABSCHNITT, patchRequest);

			assertThat(entity.EPJahre).isEqualTo(2);
			assertThat(jg3.EPJahre).isEqualTo(3);
		}

		@Test
		@DisplayName("Fortschreibung funktioniert auch nach unten - Korrektur von 3 auf 2 EP-Jahre")
		void patch_epJahre_fortschreibungNachUntenBeiKorrektur() {
			entity.ASDJahrgang = "02";
			entity.EPJahre = 3;
			final var jg1 = createLernabschnitt(2L, "01", 1);
			final var jg3 = createLernabschnitt(3L, "03", 3);
			final var jg4 = createLernabschnitt(4L, "04", 3);
			stubLernabschnitteDesSchuelers(jg1, jg3, jg4);

			final var patchRequest = createPatchRequest(2L);

			service.patch(ID_LERNABSCHNITT, patchRequest);

			assertThat(List.of(jg3, jg4)).extracting(lernabschnitt -> lernabschnitt.EPJahre).containsOnly(2);
		}

		@Test
		@DisplayName("Fortschreibung ändert nur die Jahrgänge 3 und 4 - Lernabschnitte ohne oder mit anderem Jahrgang bleiben unverändert")
		void patch_epJahre_fortschreibungBetrifftNurJg3Und4() {
			entity.ASDJahrgang = "02";
			entity.EPJahre = 2;
			final var jg3 = createLernabschnitt(2L, "03", 2);
			final var ohneJahrgang = createLernabschnitt(3L, null, null);
			final var jg5 = createLernabschnitt(4L, "05", null);
			stubLernabschnitteDesSchuelers(jg3, ohneJahrgang, jg5);

			final var patchRequest = createPatchRequest(3L);

			service.patch(ID_LERNABSCHNITT, patchRequest);

			assertThat(List.of(jg3, ohneJahrgang, jg5)).extracting(lernabschnitt -> lernabschnitt.EPJahre).containsExactly(3, null, null);
		}

		@Test
		@DisplayName("Fortschreibung betrifft nur die Lernabschnitte des geänderten Schülers")
		void patch_epJahre_fortschreibungNurFuerDenSchueler() {
			entity.ASDJahrgang = "02";
			stubLernabschnitteDesSchuelers();

			final var patchRequest = createPatchRequest(3L);

			service.patch(ID_LERNABSCHNITT, patchRequest);

			verify(repository).findListBySchuelerIDs(ArgumentMatchers.<Collection<Long>>argThat(
					ids -> (ids.size() == 1) && ids.contains(ID_SCHUELER)));
		}

		@Test
		@DisplayName("Szenario 3 - 1. Klasse wird wiederholt, Lernabschnitt im Jahrgang 2 wird auf EP-Jahre 3 gesetzt: Jahrgang 3 folgt")
		void patch_epJahre_wiederholung1Klasse_schreibtAufJg3Fort() {
			entity.ASDJahrgang = "02";
			entity.EPJahre = 2;
			final var jg1ErsterDurchgang = createLernabschnitt(2L, "01", 1);
			final var jg1ZweiterDurchgang = createLernabschnitt(3L, "01", 2);
			final var jg3 = createLernabschnitt(4L, "03", 2);
			stubLernabschnitteDesSchuelers(jg1ErsterDurchgang, jg1ZweiterDurchgang, jg3);

			final var patchRequest = createPatchRequest(3L);

			service.patch(ID_LERNABSCHNITT, patchRequest);

			assertThat(jg3.EPJahre).isEqualTo(3);
		}

		@Test
		@DisplayName("Jahrgangswechsel von 3 auf 2 mit neuen EP-Jahren - nachfolgende Lernabschnitte der Jahrgänge 3 und 4 werden fortgeschrieben")
		void patch_epJahre_jahrgangWechselAuf2_schreibtFolgendeAbschnitteFort() {
			entity.ASDJahrgang = "03";
			entity.EPJahre = 2;
			stubJahrgang(17L, "02");
			final var jg1 = createLernabschnitt(2L, "01", 1);
			final var jg3Folgeabschnitt = createLernabschnitt(3L, "03", 2);
			final var jg4 = createLernabschnitt(4L, "04", 2);
			stubLernabschnitteDesSchuelers(jg1, jg3Folgeabschnitt, jg4);
			final var patchRequest = createPatchRequest(3L);
			patchRequest.jahrgangID = JsonNullable.of(17L);

			service.patch(ID_LERNABSCHNITT, patchRequest);

			assertThat(List.of(jg3Folgeabschnitt, jg4)).extracting(lernabschnitt -> lernabschnitt.EPJahre).containsOnly(3);
		}

		@Test
		@DisplayName("Patch ohne EP-Jahre - es wird nichts fortgeschrieben")
		void patch_ohneEpJahre_keineFortschreibung() {
			entity.ASDJahrgang = "02";
			final var jg3 = createLernabschnitt(2L, "03", 2);
			stubLernabschnitteDesSchuelers(jg3);
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.fehlstundenGesamt = JsonNullable.of(3);

			service.patch(ID_LERNABSCHNITT, dto);

			assertThat(jg3.EPJahre).isEqualTo(2);
			verify(repository, never()).findListBySchuelerIDs(anyCollection());
		}

		@Test
		@DisplayName("Ungültige EP-Jahre - BAD_REQUEST, es wird nichts fortgeschrieben")
		void patch_epJahreUngueltig_keineFortschreibung() {
			entity.ASDJahrgang = "02";
			final var jg3 = createLernabschnitt(2L, "03", 2);
			stubLernabschnitteDesSchuelers(jg3);

			final var patchRequest = createPatchRequest(999999L);

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, patchRequest))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

			assertThat(jg3.EPJahre).isEqualTo(2);
			verify(repository, never()).findListBySchuelerIDs(anyCollection());
		}
	}

	// -------------------------------------------------------------------------
	// create

	@Nested
	@DisplayName("create - EP-Jahre")
	class CreateEpJahre {

		/** Alle Lernabschnitte des Schülers, inklusive des neu angelegten */
		private List<DTOSchuelerLernabschnittsdaten> lernabschnitteDesSchuelers;

		private MockedStatic<TransactionSupport> transactionSupport;

		@BeforeEach
		void setUp() {
			// führt den Task direkt aus, ohne echte Datenbank-Transaktion
			transactionSupport = mockStatic(TransactionSupport.class);
			transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
					.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());
			lenient().when(eigeneSchuleService.getSchulform()).thenReturn(Schulform.G);
			lenient().when(schuljahresabschnitteRepo.findListByIds(anyCollection()))
					.thenReturn(List.of(createSchuljahresabschnitt(ID_SCHULJAHRESABSCHNITT)));
			lenient().when(mapper.toApi(any(DTOSchuelerLernabschnittsdaten.class), anyInt(), any(Schulform.class),
					any(SchuelerLernabschnittsdatenMappingContext.class)))
					.thenReturn(new SchuelerLernabschnittsdaten());
			lernabschnitteDesSchuelers = new ArrayList<>();
			lenient().when(schuelerRepository.existsById(ID_SCHUELER)).thenReturn(true);
			lenient().when(mapper.toDomain(any(SchuelerLernabschnittCreateRequest.class), anyInt(), any(Schulform.class)))
					.thenAnswer(invocation -> SchuelerLernabschnittsdatenMapper.INSTANCE.toDomain(invocation.getArgument(0),
							invocation.getArgument(1, Integer.class), invocation.getArgument(2, Schulform.class)));
			lenient().when(repository.create(any(DTOSchuelerLernabschnittsdaten.class))).thenAnswer(invocation -> {
				final DTOSchuelerLernabschnittsdaten neu = invocation.getArgument(0);
				lernabschnitteDesSchuelers.add(neu);
				return neu;
			});
			lenient().when(repository.findListBySchuelerIDs(anyCollection()))
					.thenAnswer(invocation -> new ArrayList<>(lernabschnitteDesSchuelers));
		}

		@AfterEach
		void tearDown() {
			transactionSupport.close();
		}

		private SchuelerLernabschnittCreateRequest createRequest(final String asdJahrgang, final Long idEpJahre) {
			final var dto = new SchuelerLernabschnittCreateRequest();
			dto.schuelerID = ID_SCHUELER;
			dto.schuljahresabschnitt = ID_SCHULJAHRESABSCHNITT;
			if (asdJahrgang != null) {
				stubJahrgang(18L, asdJahrgang);
				dto.jahrgangID = 18L;
			}
			if (idEpJahre != null) {
				dto.idEpJahre = idEpJahre;
			}
			return dto;
		}

		@Test
		@DisplayName("Schule mit Primarbereich, Jahrgang 1 - EP-Jahre werden übernommen")
		void create_epJahre_jahrgang1() {
			final var dto = createRequest("01", 1L);

			service.create(dto);

			assertThat(lernabschnitteDesSchuelers).singleElement().satisfies(neu -> assertThat(neu.EPJahre).isEqualTo(1));
		}

		@Test
		@DisplayName("Schule ohne Primarbereich - EP-Jahre im Create-Request sind nicht erlaubt - BAD_REQUEST, es wird nichts angelegt")
		void create_epJahre_schuleOhnePrimarbereich() {
			lenient().when(eigeneSchuleService.getSchulform()).thenReturn(Schulform.GY);
			final var dto = createRequest("05", 1L);

			assertThatThrownBy(() -> service.create(dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

			verify(repository, never()).create(any(DTOSchuelerLernabschnittsdaten.class));
		}

		@ParameterizedTest
		@ValueSource(strings = { "03", "04" })
		@DisplayName("Ab Jahrgang 3 - EP-Jahre im Create-Request sind schreibgeschützt - BAD_REQUEST, es wird nichts angelegt")
		void create_epJahre_abJahrgang3Schreibgeschuetzt(final String asdJahrgang) {
			final var dto = createRequest(asdJahrgang, 3L);

			assertThatThrownBy(() -> service.create(dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

			verify(repository, never()).create(any(DTOSchuelerLernabschnittsdaten.class));
		}

		@Test
		@DisplayName("Neuer Lernabschnitt im Jahrgang 3 ohne EP-Jahre - EP-Jahre werden aus dem Maximum der Jahrgänge 1 und 2 übernommen")
		void create_jahrgang3_uebernimmtMaximumDerJahrgaenge1Und2() {
			lernabschnitteDesSchuelers.add(createLernabschnitt(2L, "01", 1));
			lernabschnitteDesSchuelers.add(createLernabschnitt(3L, "02", 2));
			lernabschnitteDesSchuelers.add(createLernabschnitt(4L, "02", 3));
			final var dto = createRequest("03", null);

			service.create(dto);

			assertThat(lernabschnitteDesSchuelers).last().satisfies(neu -> assertThat(neu.EPJahre).isEqualTo(3));
		}

		@Test
		@DisplayName("Neuer Lernabschnitt im Jahrgang 2 mit EP-Jahre 3 - vorhandene Lernabschnitte der Jahrgänge 3 und 4 werden fortgeschrieben")
		void create_jahrgang2_schreibtVorhandeneJg3UndJg4Fort() {
			lernabschnitteDesSchuelers.add(createLernabschnitt(2L, "01", 1));
			lernabschnitteDesSchuelers.add(createLernabschnitt(3L, "02", 2));
			final var jg3 = createLernabschnitt(4L, "03", 2);
			final var jg4 = createLernabschnitt(5L, "04", 2);
			lernabschnitteDesSchuelers.add(jg3);
			lernabschnitteDesSchuelers.add(jg4);
			final var dto = createRequest("02", 3L);

			service.create(dto);

			assertThat(List.of(jg3, jg4)).extracting(lernabschnitt -> lernabschnitt.EPJahre).containsOnly(3);
		}
	}
	// -------------------------------------------------------------------------
	// Prüfungsordnung (patch, create) und patchMultiple
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("Prüfungsordnung und patchMultiple")
	class PruefungsordnungUndPatchMultiple {

		private static final String MELDUNG_UNZULAESSIG = "Die Prüfungsordnung %s ist im Schuljahr 2024/25 für die Schulform, die Schulgliederung "
				+ "und den Jahrgang des Lernabschnitts nicht zulässig.";

		private MockedStatic<TransactionSupport> transactionSupport;

		@BeforeEach
		void setUp() {
			// führt den Task direkt aus, ohne echte Datenbank-Transaktion
			transactionSupport = mockStatic(TransactionSupport.class);
			transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
					.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());
			lenient().when(repository.findById(ID_LERNABSCHNITT)).thenReturn(Optional.of(entity));
			lenient().when(schuljahresabschnitteRepo.findListByIds(anyCollection()))
					.thenReturn(List.of(createSchuljahresabschnitt(ID_SCHULJAHRESABSCHNITT)));
			lenient().when(mapper.toApi(any(DTOSchuelerLernabschnittsdaten.class), anyInt(), any(Schulform.class),
					any(SchuelerLernabschnittsdatenMappingContext.class)))
					.thenAnswer(invocation -> createApiModel(invocation.getArgument(0, DTOSchuelerLernabschnittsdaten.class).ID));
			entity.ASDJahrgang = "07";
			entity.Schulgliederung = "***";
		}

		@AfterEach
		void tearDown() {
			transactionSupport.close();
		}

		private static SchuelerLernabschnittsdatenPatchRequest patchPruefungsordnung(final String kuerzel) {
			final var dto = new SchuelerLernabschnittsdatenPatchRequest();
			dto.pruefungsOrdnung = JsonNullable.of(kuerzel);
			return dto;
		}

		private static SchuelerLernabschnittsdatenBatchPatchRequest batchPatchPruefungsordnung(final long id, final String kuerzel) {
			final var dto = new SchuelerLernabschnittsdatenBatchPatchRequest();
			dto.id = id;
			dto.pruefungsOrdnung = JsonNullable.of(kuerzel);
			return dto;
		}

		@Test
		@DisplayName("patch: zulässige Prüfungsordnung zum Jahrgang des Lernabschnitts wird akzeptiert")
		void patch_pruefungsordnungZulaessig() {
			assertThatCode(() -> service.patch(ID_LERNABSCHNITT, patchPruefungsordnung("GY/APO-SI05/5-10"))).doesNotThrowAnyException();
			verify(mapper).patch(any(), any(), anyInt(), any());
		}

		@Test
		@DisplayName("patch: Prüfungsordnung der gymnasialen Oberstufe im Jahrgang EF wird akzeptiert")
		void patch_pruefungsordnungOberstufe() {
			entity.ASDJahrgang = "EF";

			assertThatCode(() -> service.patch(ID_LERNABSCHNITT, patchPruefungsordnung("APO-GOSt(B)10/G8"))).doesNotThrowAnyException();
		}

		@Test
		@DisplayName("patch: Prüfungsordnung einer anderen Schulform - BAD_REQUEST")
		void patch_pruefungsordnungUnzulaessig() {
			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, patchPruefungsordnung("GE/APO-SI20/5-10")))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage(MELDUNG_UNZULAESSIG.formatted("GE/APO-SI20/5-10"));
		}

		@Test
		@DisplayName("patch: Prüfungsordnung der Oberstufe im Jahrgang 7 - BAD_REQUEST")
		void patch_pruefungsordnungFalscherJahrgang() {
			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, patchPruefungsordnung("APO-GOSt(B)10/G8")))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
		}

		@Test
		@DisplayName("patch: Förderschule, ein Lernabschnitt der Berufspraxisstufe (ASD-Jahrgang 85) wird über den Schlüssel erkannt, "
				+ "eine Prüfungsordnung der Sekundarstufe I - BAD_REQUEST, die AO-SF ist zulässig")
		void patch_pruefungsordnungBerufspraxisstufe() {
			lenient().when(eigeneSchuleService.getSchulform()).thenReturn(Schulform.S);
			entity.ASDJahrgang = "85";
			entity.Schulgliederung = null;

			assertThatThrownBy(() -> service.patch(ID_LERNABSCHNITT, patchPruefungsordnung("H/APO-SI05/5-9")))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage(MELDUNG_UNZULAESSIG.formatted("H/APO-SI05/5-9"));
			assertThatCode(() -> service.patch(ID_LERNABSCHNITT, patchPruefungsordnung("S/AOSF-SI05/5-10"))).doesNotThrowAnyException();
		}

		@Test
		@DisplayName("patch: ein unveränderter, unzulässiger Bestandswert wird nicht geprüft")
		void patch_pruefungsordnungUnveraendert() {
			entity.PruefOrdnung = "XYZ";

			assertThatCode(() -> service.patch(ID_LERNABSCHNITT, patchPruefungsordnung("XYZ"))).doesNotThrowAnyException();
		}

		@Test
		@DisplayName("patch: die Prüfungsordnung kann entfernt werden")
		void patch_pruefungsordnungEntfernen() {
			entity.PruefOrdnung = "XYZ";

			assertThatCode(() -> service.patch(ID_LERNABSCHNITT, patchPruefungsordnung(null))).doesNotThrowAnyException();
		}

		@Test
		@DisplayName("create: unzulässige Prüfungsordnung - BAD_REQUEST, zulässige wird übernommen")
		void create_pruefungsordnung() {
			when(schuelerRepository.existsById(ID_SCHUELER)).thenReturn(true);
			when(mapper.toDomain(any(SchuelerLernabschnittCreateRequest.class), anyInt(), any(Schulform.class)))
					.thenAnswer(invocation -> SchuelerLernabschnittsdatenMapper.INSTANCE.toDomain(invocation.getArgument(0),
							invocation.getArgument(1, Integer.class), invocation.getArgument(2, Schulform.class)));
			lenient().when(repository.create(any(DTOSchuelerLernabschnittsdaten.class))).thenAnswer(invocation -> invocation.getArgument(0));
			stubJahrgang(18L, "07");
			final var dto = new SchuelerLernabschnittCreateRequest();
			dto.schuelerID = ID_SCHUELER;
			dto.schuljahresabschnitt = ID_SCHULJAHRESABSCHNITT;
			dto.jahrgangID = 18L;
			dto.pruefungsOrdnung = "GE/APO-SI20/5-10";

			assertThatThrownBy(() -> service.create(dto))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage(MELDUNG_UNZULAESSIG.formatted("GE/APO-SI20/5-10"));
			verify(repository, never()).create(any(DTOSchuelerLernabschnittsdaten.class));

			dto.pruefungsOrdnung = "GY/APO-SI05/5-10";
			service.create(dto);

			final ArgumentCaptor<DTOSchuelerLernabschnittsdaten> captor = ArgumentCaptor.forClass(DTOSchuelerLernabschnittsdaten.class);
			verify(repository).create(captor.capture());
			assertThat(captor.getValue().PruefOrdnung).isEqualTo("GY/APO-SI05/5-10");
		}

		/**
		 * Liefert die Lernabschnitte wie das echte Repository: nur die zu den angefragten IDs vorhandenen.
		 *
		 * @param lernabschnitte   die vorhandenen Lernabschnitte
		 */
		private void stubLernabschnitte(final DTOSchuelerLernabschnittsdaten... lernabschnitte) {
			when(repository.findListByIds(anyCollection())).thenAnswer(invocation -> {
				final Collection<Long> ids = invocation.getArgument(0);
				return Arrays.stream(lernabschnitte).filter(l -> ids.contains(l.ID)).toList();
			});
		}

		private SchuelerLernabschnittsdatenBatchPatchRequest batchPatchKlasseUndJahrgang(final long id) {
			final var dto = batchPatchPruefungsordnung(id, "GY/APO-SI05/5-10");
			dto.tutorID = JsonNullable.of(5L);
			dto.klassenID = JsonNullable.of(7L);
			dto.jahrgangID = JsonNullable.of(18L);
			return dto;
		}

		@Test
		@DisplayName("patchMultiple: Lernabschnitte, Schuljahre und Referenzen werden unabhängig von der Anzahl der Requests je Typ mit einer Abfrage geladen")
		void patchMultiple_zugriffeJeWert() {
			final var lernabschnitte = List.of(entity, createLernabschnitt(2L, "07", null), createLernabschnitt(3L, "07", null));
			for (final var lernabschnitt : lernabschnitte) {
				lernabschnitt.Klassen_ID = 7L;
				lernabschnitt.Jahrgang_ID = 18L;
				lernabschnitt.Schulgliederung = "***";
			}
			stubLernabschnitte(lernabschnitte.toArray(DTOSchuelerLernabschnittsdaten[]::new));
			existingLehrer.add(5L);
			// Die Klasse hat einen anderen Jahrgang mit demselben ASD-Jahrgang, der mit den übrigen Jahrgängen geladen wird
			existingKlassen.put(7L, createKlasse(7L, ID_SCHULJAHRESABSCHNITT, 19L));
			stubJahrgang(18L, "07");
			stubJahrgang(19L, "07");

			final var result = service.patchMultiple(List.of(batchPatchKlasseUndJahrgang(ID_LERNABSCHNITT), batchPatchKlasseUndJahrgang(2L),
					batchPatchKlasseUndJahrgang(3L)));

			assertThat(result).extracting(daten -> daten.id).containsExactly(ID_LERNABSCHNITT, 2L, 3L);
			verify(repository, never()).findById(anyLong());
			verify(repository).findListByIds(anyCollection());
			verify(schuljahresabschnitteRepo).findListByIds(anyCollection());
			verify(eigeneSchuleService).getSchulform();
			verify(lehrerRepository).existsByIds(Set.of(5L));
			verify(klassenRepository).findMapByIds(Set.of(7L));
			verify(jahrgangRepository).findMapByIds(Set.of(18L, 19L));
			verify(lehrerRepository, never()).existsById(anyLong());
			verify(klassenRepository, never()).existsById(anyLong());
			verify(klassenRepository, never()).findById(anyLong());
			verify(jahrgangRepository, never()).existsById(anyLong());
			verify(jahrgangRepository, never()).findById(anyLong());
		}

		@Test
		@DisplayName("patchMultiple: die Lernabschnitte für die Fortschreibung der EP-Jahre werden einmal geladen, Änderungen wirken auf Folgerequests")
		void patchMultiple_epJahreEinmalGeladen() {
			when(eigeneSchuleService.getSchulform()).thenReturn(Schulform.G);
			final var jahrgang1 = createLernabschnitt(ID_LERNABSCHNITT, "01", 1);
			final var jahrgang3 = createLernabschnitt(2L, "03", null);
			stubLernabschnitte(jahrgang1, jahrgang3);
			when(repository.findListBySchuelerIDs(anyCollection())).thenReturn(List.of(createLernabschnitt(ID_LERNABSCHNITT, "01", 1),
					createLernabschnitt(2L, "03", null)));
			stubJahrgang(18L, "01");
			stubJahrgang(19L, "03");
			final var request1 = new SchuelerLernabschnittsdatenBatchPatchRequest();
			request1.id = ID_LERNABSCHNITT;
			request1.jahrgangID = JsonNullable.of(18L);
			request1.idEpJahre = JsonNullable.of(2L);
			final var request2 = new SchuelerLernabschnittsdatenBatchPatchRequest();
			request2.id = 2L;
			request2.jahrgangID = JsonNullable.of(19L);
			doAnswer(invocation -> {
				final SchuelerLernabschnittsdatenPatchRequest dto = invocation.getArgument(0);
				final DTOSchuelerLernabschnittsdaten ziel = invocation.getArgument(1);
				dto.jahrgangID.ifPresent(id -> ziel.Jahrgang_ID = id);
				dto.idEpJahre.ifPresent(id -> ziel.EPJahre = id.intValue());
				return null;
			}).when(mapper).patch(any(), any(), anyInt(), any());

			service.patchMultiple(List.of(request1, request2));

			verify(repository).findListBySchuelerIDs(anyCollection());
			assertThat(jahrgang3.EPJahre).isEqualTo(2);
		}

		@Test
		@DisplayName("patchMultiple: alle Lernabschnitte werden geändert und in der Reihenfolge der Requests zurückgegeben")
		void patchMultiple_aendertAlle() {
			final var zweiter = createLernabschnitt(2L, "08", null);
			stubLernabschnitte(entity, zweiter);

			final var result = service.patchMultiple(List.of(batchPatchPruefungsordnung(2L, "GY/APO-SI05/5-10"),
					batchPatchPruefungsordnung(ID_LERNABSCHNITT, "GY/APO-SI05/5-10")));

			assertThat(result).extracting(daten -> daten.id).containsExactly(2L, ID_LERNABSCHNITT);
			verify(mapper).patch(any(), same(zweiter), anyInt(), any());
			verify(mapper).patch(any(), same(entity), anyInt(), any());
			verify(benutzerKompetenzService, times(2)).pruefeKompetenzLeistungsdatenAendernKlassen((Long) null);
		}

		@Test
		@DisplayName("patchMultiple: ist ein Request unzulässig, so wird eine Exception geworfen")
		void patchMultiple_einRequestUnzulaessig() {
			final var zweiter = createLernabschnitt(2L, "08", null);
			stubLernabschnitte(entity, zweiter);

			assertThatThrownBy(() -> service.patchMultiple(List.of(batchPatchPruefungsordnung(ID_LERNABSCHNITT, "GY/APO-SI05/5-10"),
					batchPatchPruefungsordnung(2L, "GE/APO-SI20/5-10"))))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST)
					.hasMessage(MELDUNG_UNZULAESSIG.formatted("GE/APO-SI20/5-10"));
		}

		@Test
		@DisplayName("patchMultiple: Lernabschnitt mit der ID nicht gefunden - NOT_FOUND")
		void patchMultiple_nichtGefunden() {
			stubLernabschnitte(entity);

			assertThatThrownBy(() -> service.patchMultiple(List.of(batchPatchPruefungsordnung(ID_LERNABSCHNITT, "GY/APO-SI05/5-10"), batchPatchPruefungsordnung(99L, "GY/APO-SI05/5-10"))))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.NOT_FOUND)
					.hasMessage("Keine Lernabschnittsdaten zur Abschnitt-ID 99 gefunden.");
		}

		@Test
		@DisplayName("patchMultiple: leere Liste - keine Änderung")
		void patchMultiple_leer() {
			assertThat(service.patchMultiple(List.of())).isEmpty();
			verifyNoInteractions(repository);
		}
	}
}
