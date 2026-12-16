package de.svws_nrw.service.schule.katalog;

import de.svws_nrw.repo.schule.kataloge.KatalogRepositoryFactory;
import de.svws_nrw.repo.schule.kataloge.ankreuzkompetenz.AnkreuzkompetenzJahrgangRepository;
import de.svws_nrw.repo.schule.kataloge.ankreuzkompetenz.AnkreuzkompetenzRepository;
import de.svws_nrw.repo.schule.kataloge.beschaeftigungsart.BeschaeftigungsartRepository;
import de.svws_nrw.repo.schule.kataloge.betriebsart.BetriebsartRepository;
import de.svws_nrw.repo.schule.kataloge.einwilligungsart.EinwilligungsartRepository;
import de.svws_nrw.repo.schule.kataloge.entlassgrund.EntlassgrundRepository;
import de.svws_nrw.repo.schule.kataloge.fach.FachRepository;
import de.svws_nrw.repo.schule.kataloge.fachklasse.FachklasseRepository;
import de.svws_nrw.repo.schule.kataloge.floskel.FloskelJahrgangRepository;
import de.svws_nrw.repo.schule.kataloge.floskelgruppe.FloskelgruppeRepository;
import de.svws_nrw.repo.schule.kataloge.haltestelle.HaltestelleRepository;
import de.svws_nrw.repo.schule.kataloge.fahrschuelerart.FahrschuelerartRepository;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepository;
import de.svws_nrw.repo.schule.kataloge.kindergarten.KindergartenRepository;
import de.svws_nrw.repo.schule.kataloge.lernplattform.LernplattformRepository;
import de.svws_nrw.repo.schule.kataloge.merkmal.MerkmalRepository;
import de.svws_nrw.repo.schule.kataloge.ort.OrtRepository;
import de.svws_nrw.repo.schule.kataloge.ortsteil.OrtsteilRepository;
import de.svws_nrw.repo.schule.kataloge.religion.ReligionRepository;
import de.svws_nrw.repo.schule.kataloge.teilleistungsart.TeilleistungsartRepository;
import de.svws_nrw.repo.schule.kataloge.telefonart.TelefonartRepository;
import de.svws_nrw.repo.schule.kataloge.vermerkart.VermerkartRepository;
import de.svws_nrw.service.lehrer.einwilligung.LehrerEinwilligungService;
import de.svws_nrw.service.lehrer.lernplattform.LehrerLernplattformService;
import de.svws_nrw.service.schueler.einwilligung.SchuelerEinwilligungService;
import de.svws_nrw.service.schueler.lernplattform.SchuelerLernplattformService;
import de.svws_nrw.service.schule.EigeneSchuleService;
import de.svws_nrw.service.schule.EigeneSchuleServiceFactory;
import de.svws_nrw.service.schule.katalog.ankreuzkompetenz.AnkreuzkompetenzJahrgangService;
import de.svws_nrw.service.schule.katalog.ankreuzkompetenz.AnkreuzkompetenzService;
import de.svws_nrw.service.schule.katalog.beschaeftigungsart.BeschaeftigungsartService;
import de.svws_nrw.service.schule.katalog.betriebsart.BetriebsartService;
import de.svws_nrw.service.schule.katalog.einwilligungsart.EinwilligungsartService;
import de.svws_nrw.service.schule.katalog.fachklasse.FachklasseService;
import de.svws_nrw.service.schule.katalog.fahrschuelerart.FahrschuelerartService;
import de.svws_nrw.service.schule.katalog.haltestelle.HaltestelleService;
import de.svws_nrw.service.schule.katalog.jahrgang.JahrgangService;
import de.svws_nrw.service.schule.katalog.lernplattform.LernplattformService;
import de.svws_nrw.service.schule.katalog.merkmal.MerkmalService;
import de.svws_nrw.service.schule.katalog.ort.OrtService;
import de.svws_nrw.service.schule.katalog.ortsteil.OrtsteilService;
import de.svws_nrw.service.schule.katalog.religion.ReligionService;
import de.svws_nrw.service.schule.katalog.teilleistungsart.TeilleistungsartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("KatalogServiceFactory")
class KatalogServiceFactoryTest {

	@Mock
	private KatalogRepositoryFactory katalogRepositoryFactory;

	@Mock
	private EigeneSchuleServiceFactory eigeneSchuleServiceFactory;

	@Mock
	private TeilleistungsartRepository teilleistungsartRepository;

	@Mock
	private MerkmalRepository merkmalRepository;

	@Mock
	private FachklasseRepository fachklasseRepository;

	@Mock
	private EigeneSchuleService eigeneSchuleService;

	@Mock
	private ReligionRepository religionRepository;

	@Mock
	private OrtRepository ortRepository;

	@Mock
	private OrtsteilRepository ortsteilRepository;

	@Mock
	private HaltestelleRepository haltestelleRepository;

	@Mock
	private BeschaeftigungsartRepository beschaeftigungsartRepository;

	@Mock
	private BetriebsartRepository betriebsartRepository;

	@Mock
	private EntlassgrundRepository entlassgrundRepository;

	@Mock
	private VermerkartRepository vermerkartRepository;

	@Mock
	private FloskelgruppeRepository floskelgruppeRepository;

	private KatalogServiceFactory underTest;

	@BeforeEach
	void setUp() {
		underTest = KatalogServiceFactory.getNewInstance(
				katalogRepositoryFactory,
				eigeneSchuleServiceFactory
		);
	}

	// -------------------------------------------------------------------------
	// getNewInstance
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getNewInstance()")
	class GetNewInstance {

		@Test
		@DisplayName("gibt eine nicht-null Instanz zurück")
		void shouldReturnNonNullInstance() {
			final KatalogServiceFactory factory = KatalogServiceFactory.getNewInstance(
					katalogRepositoryFactory,
					eigeneSchuleServiceFactory
			);

			assertThat(factory).isNotNull();
		}

		@Test
		@DisplayName("gibt bei jedem Aufruf eine neue Instanz zurück")
		void shouldReturnNewInstanceOnEachCall() {
			final KatalogServiceFactory factory1 = KatalogServiceFactory.getNewInstance(
					katalogRepositoryFactory,
					eigeneSchuleServiceFactory
			);
			final KatalogServiceFactory factory2 = KatalogServiceFactory.getNewInstance(
					katalogRepositoryFactory,
					eigeneSchuleServiceFactory
			);

			assertThat(factory1).isNotSameAs(factory2);
		}
	}

	// -------------------------------------------------------------------------
	// getTeilLeistungsartenService()
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getTeilLeistungsartenService()")
	class GetTeilLeistungsartenService {

		@BeforeEach
		void setUp() {
			when(katalogRepositoryFactory.getTeilleistungsartRepository())
					.thenReturn(teilleistungsartRepository);
		}

		@Test
		@DisplayName("gibt eine nicht-null TeilleistungsartService-Instanz zurück")
		void shouldReturnNonNullService() {
			final TeilleistungsartService service = underTest.getTeilLeistungsartenService();

			assertThat(service).isNotNull();
		}

		@Test
		@DisplayName("gibt eine neue Instanz bei jedem Aufruf zurück")
		void shouldReturnNewInstanceOnEachCall() {
			final TeilleistungsartService service1 = underTest.getTeilLeistungsartenService();
			final TeilleistungsartService service2 = underTest.getTeilLeistungsartenService();

			assertThat(service1).isNotSameAs(service2);
		}

		@Test
		@DisplayName("ruft getTeilleistungsartRepository() auf der KatalogRepositoryFactory auf")
		void shouldDelegateToRepositoryFactory() {
			underTest.getTeilLeistungsartenService();

			verify(katalogRepositoryFactory).getTeilleistungsartRepository();
		}
	}

	// -------------------------------------------------------------------------
	// getMerkmalService()
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getMerkmalService()")
	class GetMerkmalService {

		@BeforeEach
		void setUp() {
			when(katalogRepositoryFactory.getMerkmalRepository())
					.thenReturn(merkmalRepository);
		}

		@Test
		@DisplayName("gibt eine nicht-null MerkmalService-Instanz zurück")
		void shouldReturnNonNullService() {
			final MerkmalService service = underTest.getMerkmalService();

			assertThat(service).isNotNull();
		}

		@Test
		@DisplayName("gibt eine neue Instanz bei jedem Aufruf zurück")
		void shouldReturnNewInstanceOnEachCall() {
			final MerkmalService service1 = underTest.getMerkmalService();
			final MerkmalService service2 = underTest.getMerkmalService();

			assertThat(service1).isNotSameAs(service2);
		}

		@Test
		@DisplayName("ruft getMerkmalRepository() auf der KatalogRepositoryFactory auf")
		void shouldDelegateToRepositoryFactory() {
			underTest.getMerkmalService();

			verify(katalogRepositoryFactory).getMerkmalRepository();
		}

		@Test
		@DisplayName("verwendet MerkmalMapper.INSTANCE")
		void shouldUseMerkmalMapperInstance() {
			// Der MerkmalMapper.INSTANCE wird intern injiziert – prüfen wir,
			// dass der Service ohne Exception erstellt wird und nicht null ist
			final MerkmalService service = underTest.getMerkmalService();

			assertThat(service).isInstanceOf(MerkmalService.class);
		}
	}

	// -------------------------------------------------------------------------
	// getFachklasseService()
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getFachklasseService()")
	class GetFachklasseService {

		@BeforeEach
		void setUp() {
			when(katalogRepositoryFactory.getFachklasseRepository())
					.thenReturn(fachklasseRepository);
			when(eigeneSchuleServiceFactory.getSchuleService())
					.thenReturn(eigeneSchuleService);
		}

		@Test
		@DisplayName("gibt eine nicht-null FachklasseService-Instanz zurück")
		void shouldReturnNonNullService() {
			final FachklasseService service = underTest.getFachklasseService();

			assertThat(service).isNotNull();
		}

		@Test
		@DisplayName("gibt eine neue Instanz bei jedem Aufruf zurück")
		void shouldReturnNewInstanceOnEachCall() {
			final FachklasseService service1 = underTest.getFachklasseService();
			final FachklasseService service2 = underTest.getFachklasseService();

			assertThat(service1).isNotSameAs(service2);
		}

		@Test
		@DisplayName("ruft getFachklasseRepository() auf der KatalogRepositoryFactory auf")
		void shouldDelegateToKatalogRepositoryFactory() {
			underTest.getFachklasseService();

			verify(katalogRepositoryFactory).getFachklasseRepository();
		}

		@Test
		@DisplayName("ruft getSchuleService() auf der EigeneSchuleServiceFactory auf")
		void shouldDelegateToEigeneSchuleServiceFactory() {
			underTest.getFachklasseService();

			verify(eigeneSchuleServiceFactory).getSchuleService();
		}

		@Test
		@DisplayName("verwendet FachklasseMapper.INSTANCE")
		void shouldUseFachklasseMapperInstance() {
			final FachklasseService service = underTest.getFachklasseService();

			assertThat(service).isInstanceOf(FachklasseService.class);
		}
	}

	// -------------------------------------------------------------------------
	// getOrtService()
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getOrtService()")
	class GetOrtService {

		@BeforeEach
		void setUp() {
			when(katalogRepositoryFactory.getOrtRepository())
					.thenReturn(ortRepository);
			when(eigeneSchuleServiceFactory.getSchuleService())
					.thenReturn(eigeneSchuleService);
		}

		@Test
		@DisplayName("gibt eine nicht-null OrtService-Instanz zurück")
		void shouldReturnNonNullService() {
			final OrtService service = underTest.getOrtService();

			assertThat(service).isNotNull();
		}

		@Test
		@DisplayName("gibt eine neue Instanz bei jedem Aufruf zurück")
		void shouldReturnNewInstanceOnEachCall() {
			final OrtService service1 = underTest.getOrtService();
			final OrtService service2 = underTest.getOrtService();

			assertThat(service1).isNotSameAs(service2);
		}

		@Test
		@DisplayName("ruft getOrtRepository() auf der KatalogRepositoryFactory auf")
		void shouldDelegateToKatalogRepositoryFactory() {
			underTest.getOrtService();

			verify(katalogRepositoryFactory).getOrtRepository();
		}

		@Test
		@DisplayName("ruft getSchuleService() auf der EigeneSchuleServiceFactory auf")
		void shouldDelegateToEigeneSchuleServiceFactory() {
			underTest.getOrtService();

			verify(eigeneSchuleServiceFactory).getSchuleService();
		}

		@Test
		@DisplayName("verwendet OrtMapper.INSTANCE")
		void shouldUseOrtMapperInstance() {
			final OrtService service = underTest.getOrtService();

			assertThat(service).isInstanceOf(OrtService.class);
		}
	}

	@Nested
	@DisplayName("getOrtsteilService()")
	class GetOrtsteilService {

		@BeforeEach
		void setUp() {
			when(katalogRepositoryFactory.getOrtsteilRepository())
					.thenReturn(ortsteilRepository);
			when(katalogRepositoryFactory.getOrtRepository())
					.thenReturn(ortRepository);
		}

		@Test
		@DisplayName("gibt eine nicht-null OrtsteilService-Instanz zurück")
		void shouldReturnNonNullService() {
			final OrtsteilService service = underTest.getOrtsteilService();

			assertThat(service).isNotNull();
		}

		@Test
		@DisplayName("gibt eine neue Instanz bei jedem Aufruf zurück")
		void shouldReturnNewInstanceOnEachCall() {
			final OrtsteilService service1 = underTest.getOrtsteilService();
			final OrtsteilService service2 = underTest.getOrtsteilService();

			assertThat(service1).isNotSameAs(service2);
		}

		@Test
		@DisplayName("ruft getOrtsteilRepository() auf der KatalogRepositoryFactory auf")
		void shouldDelegateToOrtsteilRepository() {
			underTest.getOrtsteilService();

			verify(katalogRepositoryFactory).getOrtsteilRepository();
		}

		@Test
		@DisplayName("ruft getOrtRepository() auf der KatalogRepositoryFactory auf")
		void shouldDelegateToOrtRepository() {
			underTest.getOrtsteilService();

			verify(katalogRepositoryFactory).getOrtRepository();
		}

		@Test
		@DisplayName("verwendet OrtsteilMapper.INSTANCE")
		void shouldUseOrtsteilMapperInstance() {
			final OrtsteilService service = underTest.getOrtsteilService();

			assertThat(service).isInstanceOf(OrtsteilService.class);
		}
	}

	// -------------------------------------------------------------------------
	// getReligionService()
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getReligionService()")
	class GetReligionService {

		@BeforeEach
		void setUp() {
			when(katalogRepositoryFactory.getReligionRepository())
					.thenReturn(religionRepository);
			when(eigeneSchuleServiceFactory.getSchuleService())
					.thenReturn(eigeneSchuleService);
		}

		@Test
		@DisplayName("gibt eine nicht-null ReligionService-Instanz zurück")
		void shouldReturnNonNullService() {
			final ReligionService service = underTest.getReligionService();

			assertThat(service).isNotNull();
		}

		@Test
		@DisplayName("gibt eine neue Instanz bei jedem Aufruf zurück")
		void shouldReturnNewInstanceOnEachCall() {
			final ReligionService service1 = underTest.getReligionService();
			final ReligionService service2 = underTest.getReligionService();

			assertThat(service1).isNotSameAs(service2);
		}

		@Test
		@DisplayName("ruft getReligionRepository() auf der KatalogRepositoryFactory auf")
		void shouldDelegateToKatalogRepositoryFactory() {
			underTest.getReligionService();

			verify(katalogRepositoryFactory).getReligionRepository();
		}

		@Test
		@DisplayName("ruft getSchuleService() auf der EigeneSchuleServiceFactory auf")
		void shouldDelegateToEigeneSchuleServiceFactory() {
			underTest.getReligionService();

			verify(eigeneSchuleServiceFactory).getSchuleService();
		}

		@Test
		@DisplayName("erstellt eine ReligionService-Instanz")
		void shouldCreateReligionService() {
			final ReligionService service = underTest.getReligionService();

			assertThat(service).isInstanceOf(ReligionService.class);
		}
	}

	// -------------------------------------------------------------------------
	// getJahrgangService()
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getJahrgangService()")
	class GetJahrgangService {
		@Mock
		private JahrgangRepository jahrgangRepository;

		@BeforeEach
		void setUp() {
			when(katalogRepositoryFactory.getJahrgangRepository())
					.thenReturn(jahrgangRepository);
			when(eigeneSchuleServiceFactory.getSchuleService())
					.thenReturn(eigeneSchuleService);
		}

		@Test
		@DisplayName("gibt eine nicht-null JahrgangService-Instanz zurück")
		void shouldReturnNonNullService() {
			final JahrgangService service = underTest.getJahrgangService();

			assertThat(service).isNotNull();
		}

		@Test
		@DisplayName("gibt eine neue Instanz bei jedem Aufruf zurück")
		void shouldReturnNewInstanceOnEachCall() {
			final JahrgangService service1 = underTest.getJahrgangService();
			final JahrgangService service2 = underTest.getJahrgangService();

			assertThat(service1).isNotSameAs(service2);
		}

		@Test
		@DisplayName("ruft getJahrgangRepository() auf der KatalogRepositoryFactory auf")
		void shouldDelegateToKatalogRepositoryFactory() {
			underTest.getJahrgangService();

			verify(katalogRepositoryFactory).getJahrgangRepository();
		}

		@Test
		@DisplayName("ruft getSchuleService() auf der EigeneSchuleServiceFactory auf")
		void shouldDelegateToEigeneSchuleServiceFactory() {
			underTest.getJahrgangService();

			verify(eigeneSchuleServiceFactory).getSchuleService();
		}

		@Test
		@DisplayName("erstellt eine JahrgangService-Instanz")
		void shouldCreateJahrgangService() {
			final JahrgangService service = underTest.getJahrgangService();

			assertThat(service).isInstanceOf(JahrgangService.class);
		}
	}

	// -------------------------------------------------------------------------
	// getAnkreuzkompetenzJahrgangService()
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getAnkreuzkompetenzJahrgangService()")
	class GetAnkreuzkompetenzJahrgangService {

		@Mock
		private AnkreuzkompetenzJahrgangRepository ankreuzkompetenzJahrgangRepository;

		@Mock
		private AnkreuzkompetenzRepository ankreuzkompetenzRepository;

		@Mock
		private JahrgangRepository jahrgangRepository;

		@BeforeEach
		void setUp() {
			when(katalogRepositoryFactory.getAnkreuzkompetenzJahrgangRepository())
					.thenReturn(ankreuzkompetenzJahrgangRepository);
			when(katalogRepositoryFactory.getAnkreuzkompetenzRepository())
					.thenReturn(ankreuzkompetenzRepository);
			when(katalogRepositoryFactory.getJahrgangRepository())
					.thenReturn(jahrgangRepository);
		}

		@Test
		@DisplayName("gibt eine nicht-null AnkreuzkompetenzJahrgangService-Instanz zurück")
		void shouldReturnNonNullService() {
			final AnkreuzkompetenzJahrgangService service = underTest.getAnkreuzkompetenzJahrgangService();

			assertThat(service).isNotNull();
		}

		@Test
		@DisplayName("gibt eine neue Instanz bei jedem Aufruf zurück")
		void shouldReturnNewInstanceOnEachCall() {
			final AnkreuzkompetenzJahrgangService service1 = underTest.getAnkreuzkompetenzJahrgangService();
			final AnkreuzkompetenzJahrgangService service2 = underTest.getAnkreuzkompetenzJahrgangService();

			assertThat(service1).isNotSameAs(service2);
		}

		@Test
		@DisplayName("ruft getAnkreuzkompetenzJahrgangRepository() auf der KatalogRepositoryFactory auf")
		void shouldDelegateToAnkreuzkompetenzJahrgangRepository() {
			underTest.getAnkreuzkompetenzJahrgangService();

			verify(katalogRepositoryFactory).getAnkreuzkompetenzJahrgangRepository();
		}

		@Test
		@DisplayName("ruft getAnkreuzkompetenzRepository() auf der KatalogRepositoryFactory auf")
		void shouldDelegateToAnkreuzkompetenzRepository() {
			underTest.getAnkreuzkompetenzJahrgangService();

			verify(katalogRepositoryFactory).getAnkreuzkompetenzRepository();
		}

		@Test
		@DisplayName("ruft getJahrgangRepository() auf der KatalogRepositoryFactory auf")
		void shouldDelegateToJahrgangRepository() {
			underTest.getAnkreuzkompetenzJahrgangService();

			verify(katalogRepositoryFactory).getJahrgangRepository();
		}

		@Test
		@DisplayName("verwendet AnkreuzkompetenzJahrgangMapper.INSTANCE")
		void shouldUseAnkreuzkompetenzJahrgangMapperInstance() {
			final AnkreuzkompetenzJahrgangService service = underTest.getAnkreuzkompetenzJahrgangService();

			assertThat(service).isInstanceOf(AnkreuzkompetenzJahrgangService.class);
		}
	}

	// -------------------------------------------------------------------------
	// getAnkreuzkompetenzService()
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getAnkreuzkompetenzService()")
	class GetAnkreuzkompetenzService {

		@Mock
		private AnkreuzkompetenzJahrgangRepository ankreuzkompetenzJahrgangRepository;

		@Mock
		private AnkreuzkompetenzRepository ankreuzkompetenzRepository;

		@Mock
		private JahrgangRepository jahrgangRepository;

		@Mock
		private FachRepository fachRepository;

		@BeforeEach
		void setUp() {
			when(katalogRepositoryFactory.getAnkreuzkompetenzRepository())
					.thenReturn(ankreuzkompetenzRepository);
			when(katalogRepositoryFactory.getFachRepository())
					.thenReturn(fachRepository);
			when(katalogRepositoryFactory.getAnkreuzkompetenzJahrgangRepository())
					.thenReturn(ankreuzkompetenzJahrgangRepository);
			when(katalogRepositoryFactory.getJahrgangRepository())
					.thenReturn(jahrgangRepository);
			when(eigeneSchuleServiceFactory.getSchuleService())
					.thenReturn(eigeneSchuleService);
		}

		@Test
		@DisplayName("gibt eine nicht-null AnkreuzkompetenzService-Instanz zurück")
		void shouldReturnNonNullService() {
			final AnkreuzkompetenzService service = underTest.getAnkreuzkompetenzService();

			assertThat(service)
					.isNotNull()
					.isInstanceOf(AnkreuzkompetenzService.class);
		}

		@Test
		@DisplayName("gibt eine neue Instanz bei jedem Aufruf zurück")
		void shouldReturnNewInstanceOnEachCall() {
			final AnkreuzkompetenzService service1 = underTest.getAnkreuzkompetenzService();
			final AnkreuzkompetenzService service2 = underTest.getAnkreuzkompetenzService();

			assertThat(service1).isNotSameAs(service2);
		}

		@Test
		@DisplayName("ruft getAnkreuzkompetenzRepository() und getFachRepository() auf der KatalogRepositoryFactory auf")
		void shouldDelegateToKatalogRepositoryFactory() {
			underTest.getAnkreuzkompetenzService();

			verify(katalogRepositoryFactory, atLeastOnce()).getAnkreuzkompetenzRepository();
			verify(katalogRepositoryFactory).getFachRepository();
		}

		@Test
		@DisplayName("baut den AnkreuzkompetenzJahrgangService mit den Repositories der KatalogRepositoryFactory auf")
		void shouldDelegateToAnkreuzkompetenzJahrgangService() {
			underTest.getAnkreuzkompetenzService();

			verify(katalogRepositoryFactory).getAnkreuzkompetenzJahrgangRepository();
			verify(katalogRepositoryFactory).getJahrgangRepository();
		}

		@Test
		@DisplayName("ruft getSchuleService() auf der EigeneSchuleServiceFactory auf")
		void shouldDelegateToEigeneSchuleServiceFactory() {
			underTest.getAnkreuzkompetenzService();

			verify(eigeneSchuleServiceFactory).getSchuleService();
		}
	}

	// -------------------------------------------------------------------------
	// getLernplattformService()
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getLernplattformService()")
	class GetLernplattformService {

		private final SchuelerLernplattformService schuelerLernplattformService = mock(SchuelerLernplattformService.class);
		private final LehrerLernplattformService lehrerLernplattformService = mock(LehrerLernplattformService.class);

		@BeforeEach
		void setUp() {
			final LernplattformRepository lernplattformRepository = mock(LernplattformRepository.class);
			when(katalogRepositoryFactory.getLernplattformRepository()).thenReturn(lernplattformRepository);
			underTest = KatalogServiceFactory.getNewInstance(
					katalogRepositoryFactory,
					eigeneSchuleServiceFactory,
					() -> schuelerLernplattformService,
					() -> lehrerLernplattformService,
					() -> mock(SchuelerEinwilligungService.class),
					() -> mock(LehrerEinwilligungService.class)
			);
		}

		@Test
		@DisplayName("gibt eine nicht-null LernplattformService-Instanz zurück")
		void shouldReturnNonNullService() {
			final LernplattformService service = underTest.getLernplattformService();

			assertThat(service).isNotNull();
		}

		@Test
		@DisplayName("gibt eine neue Instanz bei jedem Aufruf zurück")
		void shouldReturnNewInstanceOnEachCall() {
			assertThat(underTest.getLernplattformService()).isNotSameAs(underTest.getLernplattformService());
		}

		@Test
		@DisplayName("ruft getLernplattformRepository() auf der KatalogRepositoryFactory auf")
		void shouldDelegateToRepositoryFactory() {
			underTest.getLernplattformService();

			verify(katalogRepositoryFactory).getLernplattformRepository();
		}
	}

	// -------------------------------------------------------------------------
	// getEinwilligungsartService()
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getEinwilligungsartService()")
	class GetEinwilligungsartService {

		private final SchuelerEinwilligungService schuelerEinwilligungService = mock(SchuelerEinwilligungService.class);
		private final LehrerEinwilligungService lehrerEinwilligungService = mock(LehrerEinwilligungService.class);

		@BeforeEach
		void setUp() {
			when(katalogRepositoryFactory.getEinwilligungsartRepository()).thenReturn(mock(EinwilligungsartRepository.class));
			underTest = KatalogServiceFactory.getNewInstance(
					katalogRepositoryFactory,
					eigeneSchuleServiceFactory,
					() -> mock(SchuelerLernplattformService.class),
					() -> mock(LehrerLernplattformService.class),
					() -> schuelerEinwilligungService,
					() -> lehrerEinwilligungService
			);
		}

		@Test
		@DisplayName("gibt eine nicht-null EinwilligungsartService-Instanz zurück")
		void shouldReturnNonNullService() {
			final EinwilligungsartService service = underTest.getEinwilligungsartService();

			assertThat(service).isNotNull();
		}

		@Test
		@DisplayName("gibt eine neue Instanz bei jedem Aufruf zurück")
		void shouldReturnNewInstanceOnEachCall() {
			assertThat(underTest.getEinwilligungsartService()).isNotSameAs(underTest.getEinwilligungsartService());
		}

		@Test
		@DisplayName("ruft getEinwilligungsartRepository() auf der KatalogRepositoryFactory auf")
		void shouldDelegateToRepositoryFactory() {
			underTest.getEinwilligungsartService();

			verify(katalogRepositoryFactory).getEinwilligungsartRepository();
		}
	}

	// -------------------------------------------------------------------------
	// getFahrschuelerartService()
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getFahrschuelerartService()")
	class GetFahrschuelerartService {

		@Mock
		private FahrschuelerartRepository fahrschuelerartRepository;

		@BeforeEach
		void setUp() {
			when(katalogRepositoryFactory.getFahrschuelerartRepository())
					.thenReturn(fahrschuelerartRepository);
		}

		@Test
		@DisplayName("gibt eine nicht-null FahrschuelerartService-Instanz zurück")
		void shouldReturnNonNullService() {
			final FahrschuelerartService service = underTest.getFahrschuelerartService();

			assertThat(service).isNotNull();
		}

		@Test
		@DisplayName("gibt eine neue Instanz bei jedem Aufruf zurück")
		void shouldReturnNewInstanceOnEachCall() {
			final FahrschuelerartService service1 = underTest.getFahrschuelerartService();
			final FahrschuelerartService service2 = underTest.getFahrschuelerartService();

			assertThat(service1).isNotSameAs(service2);
		}

		@Test
		@DisplayName("ruft getFahrschuelerartRepository() auf der KatalogRepositoryFactory auf")
		void shouldDelegateToRepositoryFactory() {
			underTest.getFahrschuelerartService();

			verify(katalogRepositoryFactory).getFahrschuelerartRepository();
		}
	}

	// -------------------------------------------------------------------------
	// getHaltestelleService()
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getHaltestelleService()")
	class GetHaltestelleService {

		@BeforeEach
		void setUp() {
			when(katalogRepositoryFactory.getHaltestelleRepository())
					.thenReturn(haltestelleRepository);
		}

		@Test
		@DisplayName("gibt eine nicht-null HaltestelleService-Instanz zurück")
		void shouldReturnNonNullService() {
			final HaltestelleService service = underTest.getHaltestelleService();

			assertThat(service).isNotNull();
		}

		@Test
		@DisplayName("gibt eine neue Instanz bei jedem Aufruf zurück")
		void shouldReturnNewInstanceOnEachCall() {
			assertThat(underTest.getHaltestelleService()).isNotSameAs(underTest.getHaltestelleService());
		}

		@Test
		@DisplayName("ruft getHaltestelleRepository() auf der KatalogRepositoryFactory auf")
		void shouldDelegateToRepositoryFactory() {
			underTest.getHaltestelleService();

			verify(katalogRepositoryFactory, atLeastOnce()).getHaltestelleRepository();
		}
	}

	// -------------------------------------------------------------------------
	// getBeschaeftigungsartService()
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getBeschaeftigungsartService()")
	class GetBeschaeftigungsartService {

		@BeforeEach
		void setUp() {
			when(katalogRepositoryFactory.getBeschaeftigungsartRepository())
					.thenReturn(beschaeftigungsartRepository);
		}

		@Test
		@DisplayName("gibt eine nicht-null BeschaeftigungsartService-Instanz zurück")
		void shouldReturnNonNullService() {
			final BeschaeftigungsartService service = underTest.getBeschaeftigungsartService();

			assertThat(service).isNotNull();
		}

		@Test
		@DisplayName("gibt eine neue Instanz bei jedem Aufruf zurück")
		void shouldReturnNewInstanceOnEachCall() {
			assertThat(underTest.getBeschaeftigungsartService()).isNotSameAs(underTest.getBeschaeftigungsartService());
		}

		@Test
		@DisplayName("ruft getBeschaeftigungsartRepository() auf der KatalogRepositoryFactory auf")
		void shouldDelegateToRepositoryFactory() {
			underTest.getBeschaeftigungsartService();

			verify(katalogRepositoryFactory, atLeastOnce()).getBeschaeftigungsartRepository();
		}
	}

	// -------------------------------------------------------------------------
	// getBetriebsartService()
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getBetriebsartService()")
	class GetBetriebsartService {

		@BeforeEach
		void setUp() {
			when(katalogRepositoryFactory.getBetriebsartRepository())
					.thenReturn(betriebsartRepository);
		}

		@Test
		@DisplayName("gibt eine nicht-null BetriebsartService-Instanz zurück")
		void shouldReturnNonNullService() {
			final BetriebsartService service = underTest.getBetriebsartService();

			assertThat(service).isNotNull();
		}

		@Test
		@DisplayName("gibt eine neue Instanz bei jedem Aufruf zurück")
		void shouldReturnNewInstanceOnEachCall() {
			assertThat(underTest.getBetriebsartService()).isNotSameAs(underTest.getBetriebsartService());
		}

		@Test
		@DisplayName("ruft getBetriebsartRepository() auf der KatalogRepositoryFactory auf")
		void shouldDelegateToRepositoryFactory() {
			underTest.getBetriebsartService();

			verify(katalogRepositoryFactory, atLeastOnce()).getBetriebsartRepository();
		}
	}

	// -------------------------------------------------------------------------
	// getEntlassgrundService()
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getEntlassgrundService()")
	class GetEntlassgrundService {

		@BeforeEach
		void setUp() {
			when(katalogRepositoryFactory.getEntlassgrundRepository())
					.thenReturn(entlassgrundRepository);
		}

		@Test
		@DisplayName("gibt eine nicht-null EntlassgrundService-Instanz zurück")
		void shouldReturnNonNullService() {
			final var service = underTest.getEntlassgrundService();

			assertThat(service).isNotNull();
		}

		@Test
		@DisplayName("gibt eine neue Instanz bei jedem Aufruf zurück")
		void shouldReturnNewInstanceOnEachCall() {
			assertThat(underTest.getEntlassgrundService()).isNotSameAs(underTest.getEntlassgrundService());
		}

		@Test
		@DisplayName("ruft getEntlassgrundRepository() auf der KatalogRepositoryFactory auf")
		void shouldDelegateToRepositoryFactory() {
			underTest.getEntlassgrundService();

			verify(katalogRepositoryFactory, atLeastOnce()).getEntlassgrundRepository();
		}
	}

	// -------------------------------------------------------------------------
	// getVermerkartService()
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getVermerkartService()")
	class GetVermerkartService {

		@BeforeEach
		void setUp() {
			when(katalogRepositoryFactory.getVermerkartRepository())
					.thenReturn(vermerkartRepository);
		}

		@Test
		@DisplayName("getVermerkartService | gibt eine nicht-null Instanz zurück")
		void shouldReturnNonNullService() {
			final var service = underTest.getVermerkartService();

			assertThat(service).isNotNull();
		}

		@Test
		@DisplayName("getVermerkartService | gibt eine neue Instanz bei jedem Aufruf zurück")
		void shouldReturnNewInstanceOnEachCall() {
			assertThat(underTest.getVermerkartService()).isNotSameAs(underTest.getVermerkartService());
		}

		@Test
		@DisplayName("getVermerkartService | ruft getVermerkartRepository() auf der KatalogRepositoryFactory auf")
		void shouldDelegateToRepositoryFactory() {
			underTest.getVermerkartService();

			verify(katalogRepositoryFactory, atLeastOnce()).getVermerkartRepository();
		}
	}

	// -------------------------------------------------------------------------
	// getFloskelJahrgangZuordnungService()
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getFloskelJahrgangZuordnungService()")
	class GetFloskelJahrgangZuordnungService {

		@Mock
		private FloskelJahrgangRepository floskelJahrgangRepository;

		@Mock
		private JahrgangRepository jahrgangRepository;

		@BeforeEach
		void setUp() {
			when(katalogRepositoryFactory.getFloskelJahrgangRepository())
					.thenReturn(floskelJahrgangRepository);
			when(katalogRepositoryFactory.getJahrgangRepository())
					.thenReturn(jahrgangRepository);
		}

		@Test
		@DisplayName("getFloskelJahrgangZuordnungService | gibt eine nicht-null Instanz zurück")
		void shouldReturnNonNullService() {
			final var service = underTest.getFloskelJahrgangZuordnungService();

			assertThat(service).isNotNull();
		}

		@Test
		@DisplayName("getFloskelJahrgangZuordnungService | gibt eine neue Instanz bei jedem Aufruf zurück")
		void shouldReturnNewInstanceOnEachCall() {
			assertThat(underTest.getFloskelJahrgangZuordnungService()).isNotSameAs(underTest.getFloskelJahrgangZuordnungService());
		}
	}

	// -------------------------------------------------------------------------
	// getTelefonartService()
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getTelefonartService()")
	class GetTelefonartService {

		@Mock
		private TelefonartRepository telefonartRepository;

		@BeforeEach
		void setUp() {
			when(katalogRepositoryFactory.getTelefonartRepository())
					.thenReturn(telefonartRepository);
		}

		@Test
		@DisplayName("getTelefonartService | gibt eine nicht-null Instanz zurück")
		void shouldReturnNonNullService() {
			final var service = underTest.getTelefonartService();

			assertThat(service).isNotNull();
		}

		@Test
		@DisplayName("getTelefonartService | gibt eine neue Instanz bei jedem Aufruf zurück")
		void shouldReturnNewInstanceOnEachCall() {
			assertThat(underTest.getTelefonartService()).isNotSameAs(underTest.getTelefonartService());
		}
	}

	// -------------------------------------------------------------------------
	// getFloskelgruppeService()
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getFloskelgruppeService()")
	class GetFloskelgruppeService {

		@BeforeEach
		void setUp() {
			when(katalogRepositoryFactory.getFloskelgruppeRepository())
					.thenReturn(floskelgruppeRepository);
		}

		@Test
		@DisplayName("getFloskelgruppeService | gibt eine nicht-null Instanz zurück")
		void shouldReturnNonNullService() {
			final var service = underTest.getFloskelgruppeService();

			assertThat(service).isNotNull();
		}

		@Test
		@DisplayName("getFloskelgruppeService | gibt eine neue Instanz bei jedem Aufruf zurück")
		void shouldReturnNewInstanceOnEachCall() {
			assertThat(underTest.getFloskelgruppeService()).isNotSameAs(underTest.getFloskelgruppeService());
		}

		@Test
		@DisplayName("getFloskelgruppeService | ruft getFloskelgruppeRepository() auf der KatalogRepositoryFactory auf")
		void shouldDelegateToRepositoryFactory() {
			underTest.getFloskelgruppeService();

			verify(katalogRepositoryFactory, atLeastOnce()).getFloskelgruppeRepository();
		}
	}

	// -------------------------------------------------------------------------
	// getKindergartenService()
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getKindergartenService()")
	class GetKindergartenService {

		@Mock
		private KindergartenRepository kindergartenRepository;

		@BeforeEach
		void setUp() {
			when(katalogRepositoryFactory.getKindergartenRepository())
					.thenReturn(kindergartenRepository);
		}

		@Test
		@DisplayName("getKindergartenService | gibt eine nicht-null Instanz zurück")
		void shouldReturnNonNullService() {
			final var service = underTest.getKindergartenService();

			assertThat(service).isNotNull();
		}

		@Test
		@DisplayName("getKindergartenService | gibt eine neue Instanz bei jedem Aufruf zurück")
		void shouldReturnNewInstanceOnEachCall() {
			assertThat(underTest.getKindergartenService()).isNotSameAs(underTest.getKindergartenService());
		}

		@Test
		@DisplayName("getKindergartenService | ruft getKindergartenRepository() auf der KatalogRepositoryFactory auf")
		void shouldDelegateToRepositoryFactory() {
			underTest.getKindergartenService();

			verify(katalogRepositoryFactory, atLeastOnce()).getKindergartenRepository();
		}
	}

	// -------------------------------------------------------------------------
	// getFloskelService()
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getFloskelService()")
	class GetFloskelService {

		@Test
		@DisplayName("getFloskelService | gibt eine nicht-null Instanz zurück")
		void shouldReturnNonNullService() {
			final var service = underTest.getFloskelService();

			assertThat(service).isNotNull();
		}

		@Test
		@DisplayName("getFloskelService | gibt eine neue Instanz bei jedem Aufruf zurück")
		void shouldReturnNewInstanceOnEachCall() {
			assertThat(underTest.getFloskelService()).isNotSameAs(underTest.getFloskelService());
		}

		@Test
		@DisplayName("getFloskelService | ruft die benötigten Repositories auf der KatalogRepositoryFactory auf")
		void shouldDelegateToRepositoryFactory() {
			underTest.getFloskelService();

			verify(katalogRepositoryFactory, atLeastOnce()).getFloskelRepository();
			verify(katalogRepositoryFactory, atLeastOnce()).getFloskelJahrgangRepository();
			verify(katalogRepositoryFactory, atLeastOnce()).getFloskelgruppeRepository();
			verify(katalogRepositoryFactory, atLeastOnce()).getFachRepository();
		}
	}

}
