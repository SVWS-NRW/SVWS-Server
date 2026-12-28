package de.svws_nrw.service.lehrer;

import de.svws_nrw.asd.types.lehrer.LehrerMinderleistungsarten;
import de.svws_nrw.asd.utils.CoreTypeDataManager;
import de.svws_nrw.mapper.lehrer.einwilligung.LehrerEinwilligungMapper;
import de.svws_nrw.mapper.lehrer.fachrichtung.LehrerFachrichtungMapper;
import de.svws_nrw.mapper.lehrer.foto.LehrerFotoMapper;
import de.svws_nrw.mapper.lehrer.funktion.LehrerFunktionMapper;
import de.svws_nrw.mapper.lehrer.lehramt.LehrerLehramtMapper;
import de.svws_nrw.mapper.lehrer.lehrbefaehigung.LehrerLehrbefaehigungMapper;
import de.svws_nrw.mapper.lehrer.liste.LehrerListeEintragMapper;
import de.svws_nrw.mapper.lehrer.lernplattform.LehrerLernplattformMapper;
import de.svws_nrw.mapper.lehrer.mehrleistung.LehrerMehrleistungMapper;
import de.svws_nrw.mapper.lehrer.minderleistung.LehrerMinderleistungMapper;
import de.svws_nrw.mapper.lehrer.personalabschnittsdaten.LehrerPersonalabschnittsdatenMapper;
import de.svws_nrw.mapper.lehrer.personaldaten.LehrerPersonaldatenMapper;
import de.svws_nrw.mapper.lehrer.stammdaten.LehrerStammdatenMapper;
import de.svws_nrw.mapper.schueler.leistungsdaten.SchuelerLeistungsdatenMapper;
import de.svws_nrw.mapper.schueler.lernabschnittsdaten.SchuelerLernabschnittListeEintragMapper;
import de.svws_nrw.mapper.schule.schulleitung.SchulleitungMapper;
import de.svws_nrw.repo.benutzer.BenutzerRepositoryFactory;
import de.svws_nrw.repo.klassen.KlassenRepositoryFactory;
import de.svws_nrw.repo.kurse.KurseRepositoryFactory;
import de.svws_nrw.repo.lehrer.LehrerRepositoryFactory;
import de.svws_nrw.repo.schueler.SchuelerRepositoryFactory;
import de.svws_nrw.repo.schule.EigeneSchuleRepositoryFactory;
import de.svws_nrw.repo.schule.kataloge.KatalogRepositoryFactory;
import de.svws_nrw.service.benutzer.BenutzerServiceFactory;
import de.svws_nrw.service.lehrer.anrechnung.LehrerAnrechnungsstundeService;
import de.svws_nrw.service.lehrer.anrechnung.LehrerAnrechnungsstundeServiceKontext;
import de.svws_nrw.service.lehrer.anrechnung.LehrerPersonalabschnittsdatenAnrechnungsstundeService;
import de.svws_nrw.service.lehrer.einwilligung.LehrerEinwilligungService;
import de.svws_nrw.service.lehrer.fachrichtung.LehrerFachrichtungService;
import de.svws_nrw.service.lehrer.foto.LehrerFotoService;
import de.svws_nrw.service.lehrer.funktion.LehrerFunktionService;
import de.svws_nrw.service.lehrer.lehramt.LehrerLehramtService;
import de.svws_nrw.service.lehrer.lehrbefaehigung.LehrerLehrbefaehigungService;
import de.svws_nrw.service.lehrer.lernplattform.LehrerLernplattformService;
import de.svws_nrw.service.lehrer.liste.LehrerListeService;
import de.svws_nrw.service.lehrer.mehrleistung.LehrerMehrleistungService;
import de.svws_nrw.service.lehrer.mehrleistung.LehrerMehrleistungServiceKontext;
import de.svws_nrw.service.lehrer.minderleistung.LehrerMinderleistungService;
import de.svws_nrw.service.lehrer.personalabschnittsdaten.LehrerPersonalabschnittsdatenRepos;
import de.svws_nrw.service.lehrer.personalabschnittsdaten.LehrerPersonalabschnittsdatenService;
import de.svws_nrw.service.lehrer.personalabschnittsdaten.LehrerPersonalabschnittsdatenSubServices;
import de.svws_nrw.service.lehrer.personaldaten.LehrerPersonaldatenService;
import de.svws_nrw.service.lehrer.stammdaten.LehrerStammdatenRepositories;
import de.svws_nrw.service.lehrer.stammdaten.LehrerStammdatenService;
import de.svws_nrw.service.klassen.KlassenServiceFactory;
import de.svws_nrw.service.kurse.KursServiceFactory;
import de.svws_nrw.service.lehrer.unterrichtsdaten.LehrerUnterrichtCreateService;
import de.svws_nrw.service.lehrer.unterrichtsdaten.LehrerUnterrichtDeleteService;
import de.svws_nrw.service.lehrer.unterrichtsdaten.LehrerUnterrichtKursartService;
import de.svws_nrw.service.lehrer.unterrichtsdaten.LehrerUnterrichtLehrerService;
import de.svws_nrw.service.lehrer.unterrichtsdaten.LehrerUnterrichtsdatenService;
import de.svws_nrw.service.lehrer.unterrichtsfach.LehrerUnterrichtsfachService;
import de.svws_nrw.service.schueler.SchuelerServiceFactory;
import de.svws_nrw.service.schule.EigeneSchuleServiceFactory;
import de.svws_nrw.service.schule.schulleitung.SchulleitungServiceFactory;

/**
 * Eine Factory zum Erstellen der Lehrer-spezifischen Services
 */
public final class LehrerServiceFactory {

	private final LehrerRepositoryFactory lehrerRepositoryFactory;
	private final EigeneSchuleRepositoryFactory eigeneSchuleRepositoryFactory;
	private final KatalogRepositoryFactory katalogRepositoryFactory;


	/**
	 * Erstellt eine neue Service-Factory
	 *
	 * @param lehrerRepositoryFactory   die Factory für Lehrer-Repositories
	 * @param eigeneSchuleRepositoryFactory   die Factory für Schule-Repositories
	 * @param katalogRepositoryFactory   die Factory für Katalog-Repositories
	 */
	private LehrerServiceFactory(
			final LehrerRepositoryFactory lehrerRepositoryFactory,
			final EigeneSchuleRepositoryFactory eigeneSchuleRepositoryFactory,
			final KatalogRepositoryFactory katalogRepositoryFactory
	) {
		this.lehrerRepositoryFactory = lehrerRepositoryFactory;
		this.eigeneSchuleRepositoryFactory = eigeneSchuleRepositoryFactory;
		this.katalogRepositoryFactory = katalogRepositoryFactory;
	}


	/**
	 * Erzeugt eine neue Instanz der Service-Factory
	 *
	 * @param lehrerRepositoryFactory   die Factory für Lehrer-Repositories
	 * @param eigeneSchuleRepositoryFactory   die Factory für Schule-Repositories
	 * @param katalogRepositoryFactory   die Factory für Katalog-Repositories
	 *
	 * @return die neue Factory-Instanz
	 */
	public static LehrerServiceFactory getNewInstance(
			final LehrerRepositoryFactory lehrerRepositoryFactory,
			final EigeneSchuleRepositoryFactory eigeneSchuleRepositoryFactory,
			final KatalogRepositoryFactory katalogRepositoryFactory) {
		return new LehrerServiceFactory(lehrerRepositoryFactory, eigeneSchuleRepositoryFactory, katalogRepositoryFactory);
	}

	/**
	 * Erzeugt eine neue Instanz der Service-Factory für die vorübergehende Verwendung in Data-Klasse
	 *
	 * @return die neue Factory-Instanz
	 */
	public static LehrerServiceFactory getNewInstance() {
		return new LehrerServiceFactory(
				LehrerRepositoryFactory.getNewInstance(),
				EigeneSchuleRepositoryFactory.getNewInstance(),
				KatalogRepositoryFactory.getNewInstance());
	}


	/**
	 * Erstellt einen neuen Statistik-Service für den Zugriff auf Lehrämter von Lehrern.
	 *
	 * @return der Service für die Lehrämter von Lehrern
	 */
	public LehrerLehramtService getLehrerLehramtService() {
		return new LehrerLehramtService(
				lehrerRepositoryFactory.getLehrerPersonaldatenLehramtRepository(),
				lehrerRepositoryFactory.getLehrerRepository(),
				this.getLehrerFachrichtungService(),
				this.getLehrerLehrbefaehigungService(),
				LehrerLehramtMapper.INSTANCE
		);
	}

	/**
	 * Erstellt einen neuen Statistik-Service für den Zugriff auf die Lehrbefähigungen von Lehrern.
	 *
	 * @return der Service für die Lehrbefähigungen von Lehrern
	 */
	public LehrerLehrbefaehigungService getLehrerLehrbefaehigungService() {
		return new LehrerLehrbefaehigungService(
				lehrerRepositoryFactory.getLehrerPersonaldatenLehramtLehrbefaehigungenRepository(),
				lehrerRepositoryFactory.getLehrerPersonaldatenLehramtRepository(),
				LehrerLehrbefaehigungMapper.INSTANCE
		);
	}

	/**
	 * Erstellt einen neuen Statistik-Service für den Zugriff auf die Fachrichtungen von Lehrern.
	 *
	 * @return der Service für die Fachrichtungen von Lehrern.
	 */
	public LehrerFachrichtungService getLehrerFachrichtungService() {
		return new LehrerFachrichtungService(
				lehrerRepositoryFactory.getLehrerPersonaldatenLehramtFachrichtungRepository(),
				lehrerRepositoryFactory.getLehrerPersonaldatenLehramtRepository(),
				LehrerFachrichtungMapper.INSTANCE
		);
	}

	/**
	 * Erstellt einen neuen Statistik-Service für den Zugriff auf die Anrechnungsstunden bei Lehrern.
	 *
	 * @return der Service für die Anrechnungsstunden bei Lehrern
	 */
	public LehrerPersonalabschnittsdatenAnrechnungsstundeService getLehrerPersonalabschnittsdatenAnrechnungsstundenService() {
		return new LehrerPersonalabschnittsdatenAnrechnungsstundeService(eigeneSchuleRepositoryFactory.getSchuljahresabschnitteRepository(),
				lehrerRepositoryFactory.getLehrerMehrleistungRepository(),
				lehrerRepositoryFactory.getLehrerMinderleistungRepository(),
				lehrerRepositoryFactory.getLehrerAnrechnungRepository());
	}

	/**
	 * Erstellt einen neuen Service für den Zugriff auf die Unterrichtsfächer von Lehrern.
	 *
	 * @return der Service für die Unterrichtsfächer von Lehrern
	 */
	public LehrerUnterrichtsfachService getLehrerUnterrichtsfachService() {
		return new LehrerUnterrichtsfachService(lehrerRepositoryFactory.getLehrerUnterrichtsfachRepository());
	}

	/**
	 * Erstellt einen neuen Service für den Zugriff auf Einträge zu den Anrechnungsstunden bei Lehrern.
	 *
	 * @return der Service für die Fachrichtungen von Lehrern.
	 */
	public LehrerAnrechnungsstundeService getLehrerAnrechnungsstundenService() {
		return new LehrerAnrechnungsstundeService(LehrerAnrechnungsstundeServiceKontext.of(
				eigeneSchuleRepositoryFactory.getSchuljahresabschnitteRepository(),
				lehrerRepositoryFactory.getLehrerPersonalabschnittsdatenRepository(),
				lehrerRepositoryFactory.getLehrerAnrechnungRepository()));
	}

	/**
	 * Erstellt einen neuen Service für den Zugriff auf Einträge zu den Mehrleistungen bei Lehrern.
	 *
	 * @return der Service für die Mehrleistungen von Lehrern.
	 */
	public LehrerMehrleistungService getLehrerMehrleistungService() {
		return new LehrerMehrleistungService(LehrerMehrleistungServiceKontext.of(
				eigeneSchuleRepositoryFactory.getSchuljahresabschnitteRepository(),
				lehrerRepositoryFactory.getLehrerPersonalabschnittsdatenRepository(),
				lehrerRepositoryFactory.getLehrerMehrleistungRepository()),
				LehrerMehrleistungMapper.INSTANCE);
	}

	/**
	 * Erstellt einen neuen Service für den Zugriff auf Einträge zu den Minderleistungen bei Lehrern.
	 *
	 * @return der Service für die Minderleistungen von Lehrern.
	 */
	public LehrerMinderleistungService getLehrerMinderleistungService() {
		return new LehrerMinderleistungService(
				lehrerRepositoryFactory.getLehrerMinderleistungRepository(),
				eigeneSchuleRepositoryFactory.getSchuljahresabschnitteRepository(),
				lehrerRepositoryFactory.getLehrerPersonalabschnittsdatenRepository(),
				LehrerMinderleistungMapper.INSTANCE,
				CoreTypeDataManager.getManager(LehrerMinderleistungsarten.class)
		);
	}

	/**
	 * Erstellt einen neuen {@link LehrerFunktionService}.
	 *
	 * @return ein neuer {@code LehrerFunktionService}
	 */
	public LehrerFunktionService getLehrerFunktionService() {
		return new LehrerFunktionService(
				lehrerRepositoryFactory.getLehrerFunktionRepository(),
				lehrerRepositoryFactory.getLehrerPersonalabschnittsdatenRepository(),
				eigeneSchuleRepositoryFactory.getSchulinterneFunktionRepository(),
				LehrerFunktionMapper.INSTANCE
		);
	}

	/**
	 * Erstellt einen neuen {@link LehrerPersonalabschnittsdatenService}.
	 *
	 * @return ein neuer {@code LehrerPersonalabschnittsdatenService}
	 */
	public LehrerPersonalabschnittsdatenService getLehrerPersonalabschnittsdatenService() {
		final var subRepos = new LehrerPersonalabschnittsdatenRepos(
				lehrerRepositoryFactory.getLehrerPersonalabschnittsdatenRepository(),
				lehrerRepositoryFactory.getLehrerRepository(),
				katalogRepositoryFactory.getSchuleRepository(),
				eigeneSchuleRepositoryFactory.getSchuljahresabschnitteRepository()
		);

		final var subServices = new LehrerPersonalabschnittsdatenSubServices(
				this.getLehrerAnrechnungsstundenService(),
				this.getLehrerMehrleistungService(),
				this.getLehrerMinderleistungService(),
				this.getLehrerFunktionService()
		);

		return new LehrerPersonalabschnittsdatenService(subRepos, subServices, LehrerPersonalabschnittsdatenMapper.INSTANCE);
	}

	/**
	 * Erstellt einen neuen {@link LehrerFotoService}.
	 *
	 * @return ein neuer {@code LehrerFotoService}
	 */
	public LehrerFotoService getLehrerFotoService() {
		return new LehrerFotoService(
				lehrerRepositoryFactory.getLehrerFotoRepository(),
				LehrerFotoMapper.INSTANCE
		);
	}

	/**
	 * Erstellt einen neuen {@link LehrerPersonaldatenService}.
	 *
	 * @return ein neuer {@code LehrerPersonaldatenService}
	 */
	public LehrerPersonaldatenService getLehrerPersonaldatenService() {
		return new LehrerPersonaldatenService(
				lehrerRepositoryFactory.getLehrerRepository(),
				LehrerPersonaldatenMapper.INSTANCE,
				this.getLehrerPersonalabschnittsdatenService(),
				this.getLehrerLehramtService()
		);
	}

	/**
	 * Erstellt einen neuen {@link LehrerLernplattformService}.
	 *
	 * @return ein neuer {@code LehrerLernplattformService}
	 */
	public LehrerLernplattformService getLehrerLernplattformService() {
		return new LehrerLernplattformService(
				lehrerRepositoryFactory.getLehrerLernplattformRepository(),
				lehrerRepositoryFactory.getLehrerRepository(),
				katalogRepositoryFactory.getLernplattformRepository(),
				katalogRepositoryFactory.getLernplattformCredentialRepository(),
				LehrerLernplattformMapper.INSTANCE
		);
	}

	/**
	 * Erstellt einen neuen {@link LehrerEinwilligungService}.
	 *
	 * @return ein neuer {@code LehrerEinwilligungService}
	 */
	public LehrerEinwilligungService getLehrerEinwilligungService() {
		return new LehrerEinwilligungService(
				lehrerRepositoryFactory.getLehrerEinwilligungRepository(),
				lehrerRepositoryFactory.getLehrerRepository(),
				katalogRepositoryFactory.getEinwilligungsartRepository(),
				LehrerEinwilligungMapper.INSTANCE
		);
	}

	/**
	 * Erstellt einen neuen {@link LehrerStammdatenService}.
	 *
	 * @return ein neuer {@code LehrerStammdatenService}
	 */
	public LehrerStammdatenService getLehrerStammdatenService() {
		final var repositories = new LehrerStammdatenRepositories(
				lehrerRepositoryFactory.getLehrerRepository(),
				eigeneSchuleRepositoryFactory.getSchulleitungRepository(),
				katalogRepositoryFactory.getOrtRepository(),
				katalogRepositoryFactory.getOrtsteilRepository(),
				eigeneSchuleRepositoryFactory.getSchuleRepository()
		);

		return new LehrerStammdatenService(
				repositories,
				this.getLehrerFotoService(),
				this.getLehrerLernplattformService(),
				this.getLehrerEinwilligungService(),
				this.getLehrerPersonalabschnittsdatenService(),
				LehrerStammdatenMapper.INSTANCE,
				SchulleitungMapper.INSTANCE
		);
	}

	/**
	 * Erstellt einen neuen {@link LehrerListeService}.
	 *
	 * @return ein neuer {@code LehrerListeService}
	 */
	public LehrerListeService getLehrerListeService() {
		return new LehrerListeService(
				lehrerRepositoryFactory.getLehrerRepository(),
				EigeneSchuleServiceFactory.getNewInstance(eigeneSchuleRepositoryFactory).getSchuljahresabschnittService(),
				LehrerListeEintragMapper.INSTANCE
		);
	}

	/**
	 * Erstellt einen neuen {@link LehrerUnterrichtsdatenService}.
	 *
	 * @return ein neuer {@code LehrerUnterrichtsdatenService}
	 */
	public LehrerUnterrichtsdatenService getLehrerUnterrichtsdatenService() {
		final var klassenRepositoryFactory = KlassenRepositoryFactory.getNewInstance();
		final var kurseRepositoryFactory = KurseRepositoryFactory.getNewInstance();
		final var schuelerRepositoryFactory = SchuelerRepositoryFactory.getNewInstance();
		final var klassenService = KlassenServiceFactory.getNewInstance(klassenRepositoryFactory, schuelerRepositoryFactory, lehrerRepositoryFactory,
				katalogRepositoryFactory, eigeneSchuleRepositoryFactory, EigeneSchuleServiceFactory.getNewInstance(eigeneSchuleRepositoryFactory))
				.getKlassenService();
		final var kursService = KursServiceFactory.getNewInstance(kurseRepositoryFactory, schuelerRepositoryFactory, lehrerRepositoryFactory,
				eigeneSchuleRepositoryFactory, katalogRepositoryFactory).getKursService();
		final var schulleitungService = SchulleitungServiceFactory.getNewInstance(eigeneSchuleRepositoryFactory, lehrerRepositoryFactory,
				SchulleitungMapper.INSTANCE).getSchulleitungService();
		return new LehrerUnterrichtsdatenService(
				eigeneSchuleRepositoryFactory.getSchuljahresabschnitteRepository(),
				lehrerRepositoryFactory.getLehrerRepository(),
				schuelerRepositoryFactory.getSchuelerLeistungsdatenRepository(),
				schuelerRepositoryFactory.getSchuelerLernabschnittRepository(),
				klassenRepositoryFactory.getKlassenRepository(),
				klassenRepositoryFactory.getKlassenleitungenRepository(),
				kurseRepositoryFactory.getKurseRepository(),
				kurseRepositoryFactory.getKurslehrerRepository(),
				eigeneSchuleRepositoryFactory.getAbteilungenRepository(),
				klassenService,
				kursService,
				schulleitungService,
				SchuelerLeistungsdatenMapper.INSTANCE,
				SchuelerLernabschnittListeEintragMapper.INSTANCE,
				BenutzerServiceFactory.getNewInstance(BenutzerRepositoryFactory.getNewInstance()).getBenutzerKompetenzService()
		);
	}

	/**
	 * Erstellt einen neuen {@link LehrerUnterrichtCreateService}.
	 *
	 * @return ein neuer {@code LehrerUnterrichtCreateService}
	 */
	public LehrerUnterrichtCreateService getLehrerUnterrichtCreateService() {
		final var schuelerRepositoryFactory = SchuelerRepositoryFactory.getNewInstance();
		return new LehrerUnterrichtCreateService(
				eigeneSchuleRepositoryFactory.getSchuljahresabschnitteRepository(),
				lehrerRepositoryFactory.getLehrerRepository(),
				schuelerRepositoryFactory.getSchuelerLernabschnittRepository(),
				schuelerRepositoryFactory.getSchuelerLeistungsdatenRepository(),
				KurseRepositoryFactory.getNewInstance().getKurseRepository(),
				SchuelerServiceFactory.getNewInstance().getSchuelerLeistungsdatenService(),
				BenutzerServiceFactory.getNewInstance(BenutzerRepositoryFactory.getNewInstance()).getBenutzerKompetenzService()
		);
	}

	/**
	 * Erstellt einen neuen {@link LehrerUnterrichtDeleteService}.
	 *
	 * @return ein neuer {@code LehrerUnterrichtDeleteService}
	 */
	public LehrerUnterrichtDeleteService getLehrerUnterrichtDeleteService() {
		final var schuelerRepositoryFactory = SchuelerRepositoryFactory.getNewInstance();
		return new LehrerUnterrichtDeleteService(
				eigeneSchuleRepositoryFactory.getSchuljahresabschnitteRepository(),
				lehrerRepositoryFactory.getLehrerRepository(),
				schuelerRepositoryFactory.getSchuelerLernabschnittRepository(),
				schuelerRepositoryFactory.getSchuelerLeistungsdatenRepository(),
				KurseRepositoryFactory.getNewInstance().getKurseRepository(),
				BenutzerServiceFactory.getNewInstance(BenutzerRepositoryFactory.getNewInstance()).getBenutzerKompetenzService()
		);
	}

	/**
	 * Erstellt einen neuen {@link LehrerUnterrichtKursartService}.
	 *
	 * @return ein neuer {@code LehrerUnterrichtKursartService}
	 */
	public LehrerUnterrichtKursartService getLehrerUnterrichtKursartService() {
		final var schuelerRepositoryFactory = SchuelerRepositoryFactory.getNewInstance();
		return new LehrerUnterrichtKursartService(
				eigeneSchuleRepositoryFactory.getSchuljahresabschnitteRepository(),
				eigeneSchuleRepositoryFactory.getSchuleRepository(),
				schuelerRepositoryFactory.getSchuelerLernabschnittRepository(),
				schuelerRepositoryFactory.getSchuelerLeistungsdatenRepository(),
				BenutzerServiceFactory.getNewInstance(BenutzerRepositoryFactory.getNewInstance()).getBenutzerKompetenzService()
		);
	}

	/**
	 * Erstellt einen neuen {@link LehrerUnterrichtLehrerService}.
	 *
	 * @return ein neuer {@code LehrerUnterrichtLehrerService}
	 */
	public LehrerUnterrichtLehrerService getLehrerUnterrichtLehrerService() {
		final var schuelerRepositoryFactory = SchuelerRepositoryFactory.getNewInstance();
		final var kurseRepositoryFactory = KurseRepositoryFactory.getNewInstance();
		return new LehrerUnterrichtLehrerService(
				eigeneSchuleRepositoryFactory.getSchuljahresabschnitteRepository(),
				lehrerRepositoryFactory.getLehrerRepository(),
				schuelerRepositoryFactory.getSchuelerLernabschnittRepository(),
				schuelerRepositoryFactory.getSchuelerLeistungsdatenRepository(),
				kurseRepositoryFactory.getKurseRepository(),
				kurseRepositoryFactory.getKurslehrerRepository(),
				BenutzerServiceFactory.getNewInstance(BenutzerRepositoryFactory.getNewInstance()).getBenutzerKompetenzService()
		);
	}

}
