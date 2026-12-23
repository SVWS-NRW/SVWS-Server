package de.svws_nrw.service.schule.katalog;

import java.util.function.Supplier;

import de.svws_nrw.mapper.schule.katalog.ankreuzkompetenz.AnkreuzkompetenzJahrgangMapper;
import de.svws_nrw.mapper.schule.katalog.ankreuzkompetenz.AnkreuzkompetenzKonfigurationMapper;
import de.svws_nrw.mapper.schule.katalog.ankreuzkompetenz.AnkreuzkompetenzMapper;
import de.svws_nrw.mapper.schule.katalog.betriebsart.BetriebsartMapper;
import de.svws_nrw.mapper.schule.katalog.beschaeftigungsart.BeschaeftigungsartMapper;
import de.svws_nrw.mapper.schule.katalog.einwilligungsart.EinwilligungsartMapper;
import de.svws_nrw.mapper.schule.katalog.entlassgrund.EntlassgrundMapper;
import de.svws_nrw.mapper.schule.katalog.fachklasse.FachklasseMapper;
import de.svws_nrw.mapper.schule.katalog.fahrschuelerart.FahrschuelerartMapper;
import de.svws_nrw.mapper.schule.katalog.floskel.FloskelJahrgangZuordnungMapper;
import de.svws_nrw.mapper.schule.katalog.floskel.FloskelMapper;
import de.svws_nrw.mapper.schule.katalog.floskelgruppe.FloskelgruppeMapper;
import de.svws_nrw.mapper.schule.katalog.haltestelle.HaltestelleMapper;
import de.svws_nrw.mapper.schule.katalog.jahrgang.JahrgangMapper;
import de.svws_nrw.mapper.schule.katalog.kindergarten.KindergartenMapper;
import de.svws_nrw.mapper.schule.katalog.lernplattform.LernplattformMapper;
import de.svws_nrw.mapper.schule.katalog.merkmal.MerkmalMapper;
import de.svws_nrw.mapper.schule.katalog.ort.OrtMapper;
import de.svws_nrw.mapper.schule.katalog.ortsteil.OrtsteilMapper;
import de.svws_nrw.mapper.schule.katalog.religion.ReligionMapper;
import de.svws_nrw.mapper.schule.katalog.stundentafel.StundentafelMapper;
import de.svws_nrw.mapper.schule.katalog.telefonart.TelefonartMapper;
import de.svws_nrw.mapper.schule.katalog.vermerkart.VermerkartMapper;
import de.svws_nrw.repo.benutzer.BenutzerRepositoryFactory;
import de.svws_nrw.repo.gost.GostRepositoryFactory;
import de.svws_nrw.repo.klassen.KlassenRepositoryFactory;
import de.svws_nrw.repo.kurse.KurseRepositoryFactory;
import de.svws_nrw.repo.lehrer.LehrerRepositoryFactory;
import de.svws_nrw.repo.schueler.SchuelerRepositoryFactory;
import de.svws_nrw.repo.schule.EigeneSchuleRepositoryFactory;
import de.svws_nrw.repo.schule.kataloge.KatalogRepositoryFactory;
import de.svws_nrw.service.benutzer.BenutzerServiceFactory;
import de.svws_nrw.service.lehrer.LehrerServiceFactory;
import de.svws_nrw.service.lehrer.einwilligung.LehrerEinwilligungService;
import de.svws_nrw.service.lehrer.lernplattform.LehrerLernplattformService;
import de.svws_nrw.service.schueler.SchuelerFactories;
import de.svws_nrw.service.schueler.SchuelerServiceFactory;
import de.svws_nrw.service.schueler.einwilligung.SchuelerEinwilligungService;
import de.svws_nrw.service.schueler.lernplattform.SchuelerLernplattformService;
import de.svws_nrw.service.schule.EigeneSchuleServiceFactory;
import de.svws_nrw.service.schule.katalog.ankreuzkompetenz.AnkreuzkompetenzJahrgangService;
import de.svws_nrw.service.schule.katalog.ankreuzkompetenz.AnkreuzkompetenzKonfigurationService;
import de.svws_nrw.service.schule.katalog.ankreuzkompetenz.AnkreuzkompetenzService;
import de.svws_nrw.service.schule.katalog.beschaeftigungsart.BeschaeftigungsartService;
import de.svws_nrw.service.schule.katalog.betriebsart.BetriebsartService;
import de.svws_nrw.service.schule.katalog.einwilligungsart.EinwilligungsartService;
import de.svws_nrw.service.schule.katalog.entlassgrund.EntlassgrundService;
import de.svws_nrw.service.schule.katalog.fachklasse.FachklasseService;
import de.svws_nrw.service.schule.katalog.fahrschuelerart.FahrschuelerartService;
import de.svws_nrw.service.schule.katalog.floskel.FloskelJahrgangZuordnungService;
import de.svws_nrw.service.schule.katalog.floskel.FloskelService;
import de.svws_nrw.service.schule.katalog.floskelgruppe.FloskelgruppeService;
import de.svws_nrw.service.schule.katalog.haltestelle.HaltestelleService;
import de.svws_nrw.service.schule.katalog.jahrgang.JahrgangService;
import de.svws_nrw.service.schule.katalog.kindergarten.KindergartenService;
import de.svws_nrw.service.schule.katalog.lernplattform.LernplattformService;
import de.svws_nrw.service.schule.katalog.merkmal.MerkmalService;
import de.svws_nrw.service.schule.katalog.ort.OrtService;
import de.svws_nrw.service.schule.katalog.ortsteil.OrtsteilService;
import de.svws_nrw.service.schule.katalog.religion.ReligionService;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelService;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelTransferService;
import de.svws_nrw.service.schule.katalog.teilleistungsart.TeilleistungsartService;
import de.svws_nrw.service.schule.katalog.telefonart.TelefonartService;
import de.svws_nrw.service.schule.katalog.vermerkart.VermerkartService;

/**
 * Eine Factory zum Erstellen der Services für Kataloge
 */
public final class KatalogServiceFactory {

	private final KatalogRepositoryFactory katalogRepositoryFactory;
	private final EigeneSchuleServiceFactory eigeneSchuleServiceFactory;
	private final Supplier<SchuelerLernplattformService> schuelerLernplattformServiceSupplier;
	private final Supplier<LehrerLernplattformService> lehrerLernplattformServiceSupplier;
	private final Supplier<SchuelerEinwilligungService> schuelerEinwilligungServiceSupplier;
	private final Supplier<LehrerEinwilligungService> lehrerEinwilligungServiceSupplier;

	private KatalogServiceFactory(
			final KatalogRepositoryFactory katalogRepositoryFactory,
			final EigeneSchuleServiceFactory eigeneSchuleServiceFactory,
			final Supplier<SchuelerLernplattformService> schuelerLernplattformServiceSupplier,
			final Supplier<LehrerLernplattformService> lehrerLernplattformServiceSupplier,
			final Supplier<SchuelerEinwilligungService> schuelerEinwilligungServiceSupplier,
			final Supplier<LehrerEinwilligungService> lehrerEinwilligungServiceSupplier) {
		this.katalogRepositoryFactory = katalogRepositoryFactory;
		this.eigeneSchuleServiceFactory = eigeneSchuleServiceFactory;
		this.schuelerLernplattformServiceSupplier = schuelerLernplattformServiceSupplier;
		this.lehrerLernplattformServiceSupplier = lehrerLernplattformServiceSupplier;
		this.schuelerEinwilligungServiceSupplier = schuelerEinwilligungServiceSupplier;
		this.lehrerEinwilligungServiceSupplier = lehrerEinwilligungServiceSupplier;
	}

	/**
	 * Erzeugt eine neue Instanz der Service-Factory
	 *
	 * @param repositoryFactory   die Factory für Katalog-Repositories
	 * @param eigeneSchuleRepositoryFactory   die Factory für EigeneSchule-Repositories
	 *
	 * @return die neue Factory-Instanz
	 */
	public static KatalogServiceFactory getNewInstance(
			final KatalogRepositoryFactory repositoryFactory,
			final EigeneSchuleServiceFactory eigeneSchuleRepositoryFactory) {
		return new KatalogServiceFactory(repositoryFactory, eigeneSchuleRepositoryFactory,
				() -> SchuelerServiceFactory.getNewInstance(new SchuelerFactories(
						BenutzerRepositoryFactory.getNewInstance(),
						SchuelerRepositoryFactory.getNewInstance(),
						repositoryFactory,
						getNewInstance(repositoryFactory, eigeneSchuleRepositoryFactory),
						EigeneSchuleRepositoryFactory.getNewInstance(),
						eigeneSchuleRepositoryFactory,
						KurseRepositoryFactory.getNewInstance(),
						GostRepositoryFactory.getNewInstance())).getSchuelerLernplattformService(),
				() -> LehrerServiceFactory.getNewInstance(
						LehrerRepositoryFactory.getNewInstance(),
						EigeneSchuleRepositoryFactory.getNewInstance(),
						repositoryFactory).getLehrerLernplattformService(),
				() -> SchuelerServiceFactory.getNewInstance(new SchuelerFactories(
						BenutzerRepositoryFactory.getNewInstance(),
						SchuelerRepositoryFactory.getNewInstance(),
						repositoryFactory,
						getNewInstance(repositoryFactory, eigeneSchuleRepositoryFactory),
						EigeneSchuleRepositoryFactory.getNewInstance(),
						eigeneSchuleRepositoryFactory,
						KurseRepositoryFactory.getNewInstance(),
						GostRepositoryFactory.getNewInstance())).getSchuelerEinwilligungService(),
				() -> LehrerServiceFactory.getNewInstance(
						LehrerRepositoryFactory.getNewInstance(),
						EigeneSchuleRepositoryFactory.getNewInstance(),
						repositoryFactory).getLehrerEinwilligungService());
	}

	/**
	 * Erzeugt eine neue Instanz der Service-Factory mit explizit übergebenen Quellen für die Services
	 * der Zuordnungen von Schülern und Lehrern zu Lernplattformen sowie der Einwilligungen von Schülern und Lehrern.
	 * Diese werden erst beim Erstellen des {@link LernplattformService} bzw. des {@link EinwilligungsartService} aufgelöst,
	 * da die zugehörigen Service-Factories selbst von dieser Factory abhängen.
	 *
	 * @param repositoryFactory   die Factory für Katalog-Repositories
	 * @param eigeneSchuleServiceFactory   die Factory für EigeneSchule-Services
	 * @param schuelerLernplattformServiceSupplier   die Quelle für den {@link SchuelerLernplattformService}
	 * @param lehrerLernplattformServiceSupplier   die Quelle für den {@link LehrerLernplattformService}
	 * @param schuelerEinwilligungServiceSupplier   die Quelle für den {@link SchuelerEinwilligungService}
	 * @param lehrerEinwilligungServiceSupplier   die Quelle für den {@link LehrerEinwilligungService}
	 *
	 * @return die neue Factory-Instanz
	 */
	public static KatalogServiceFactory getNewInstance(
			final KatalogRepositoryFactory repositoryFactory,
			final EigeneSchuleServiceFactory eigeneSchuleServiceFactory,
			final Supplier<SchuelerLernplattformService> schuelerLernplattformServiceSupplier,
			final Supplier<LehrerLernplattformService> lehrerLernplattformServiceSupplier,
			final Supplier<SchuelerEinwilligungService> schuelerEinwilligungServiceSupplier,
			final Supplier<LehrerEinwilligungService> lehrerEinwilligungServiceSupplier) {
		return new KatalogServiceFactory(repositoryFactory, eigeneSchuleServiceFactory,
				schuelerLernplattformServiceSupplier, lehrerLernplattformServiceSupplier,
				schuelerEinwilligungServiceSupplier, lehrerEinwilligungServiceSupplier);
	}

	/**
	 * Erstellt einen neuen TeilleistungsartenService für den Zugriff auf die Katalogdaten.
	 *
	 * @return {@link TeilleistungsartService} - neu erzeugter Service
	 */
	public TeilleistungsartService getTeilLeistungsartenService() {
		return new TeilleistungsartService(katalogRepositoryFactory.getTeilleistungsartRepository());
	}

	/**
	 * Erstellt eine neue Instanz des MerkmalService.
	 *
	 * @return eine neue Instanz des MerkmalService
	 */
	public MerkmalService getMerkmalService() {
		return new MerkmalService(katalogRepositoryFactory.getMerkmalRepository(), MerkmalMapper.INSTANCE);
	}

	/**
	 * Erstellt eine neue Instanz des HaltestelleService.
	 *
	 * @return eine neue Instanz des HaltestelleService
	 */
	public HaltestelleService getHaltestelleService() {
		return new HaltestelleService(katalogRepositoryFactory.getHaltestelleRepository(), HaltestelleMapper.INSTANCE);
	}

	/**
	 * Erstellt eine neue Instanz des BeschaeftigungsartService.
	 *
	 * @return eine neue Instanz des BeschaeftigungsartService
	 */
	public BeschaeftigungsartService getBeschaeftigungsartService() {
		return new BeschaeftigungsartService(katalogRepositoryFactory.getBeschaeftigungsartRepository(), BeschaeftigungsartMapper.INSTANCE);
	}

	/**
	 * Erstellt eine neue Instanz des EinwilligungsartService.
	 *
	 * @return eine neue Instanz des EinwilligungsartService
	 */
	public EinwilligungsartService getEinwilligungsartService() {
		return new EinwilligungsartService(
				katalogRepositoryFactory.getEinwilligungsartRepository(),
				EinwilligungsartMapper.INSTANCE,
				schuelerEinwilligungServiceSupplier.get(),
				lehrerEinwilligungServiceSupplier.get()
		);
	}

	/**
	 * @return eine neue Instanz des FachklasseService
	 */
	public FachklasseService getFachklasseService() {
		return new FachklasseService(
				katalogRepositoryFactory.getFachklasseRepository(),
				FachklasseMapper.INSTANCE,
				eigeneSchuleServiceFactory.getSchuleService());
	}

	/**
	 * Erstellt eine neue Instanz des OrtService.
	 *
	 * @return eine neue Instanz des OrtService.
	 */
	public OrtService getOrtService() {
		return new OrtService(
				katalogRepositoryFactory.getOrtRepository(),
				OrtMapper.INSTANCE,
				eigeneSchuleServiceFactory.getSchuleService());
	}

	/**
	 * Erstellt eine neue Instanz des OrtsteilServices.
	 *
	 * @return eine neue Instanz des OrtsteilServices.
	 */
	public OrtsteilService getOrtsteilService() {
		return new OrtsteilService(
				katalogRepositoryFactory.getOrtsteilRepository(),
				katalogRepositoryFactory.getOrtRepository(),
				OrtsteilMapper.INSTANCE);
	}

	/**
	 * Erstellt eine neue Instanz des ReligionService.
	 *
	 * @return eine neue Instanz des ReligionService.
	 */
	public ReligionService getReligionService() {
		return new ReligionService(
				katalogRepositoryFactory.getReligionRepository(),
				ReligionMapper.INSTANCE,
				eigeneSchuleServiceFactory.getSchuleService()
		);
	}

	/**
	 * Erstellt eine neue Instanz des LernplattformService.
	 *
	 * @return eine neue Instanz des LernplattformService.
	 */
	public LernplattformService getLernplattformService() {
		return new LernplattformService(
				katalogRepositoryFactory.getLernplattformRepository(),
				LernplattformMapper.INSTANCE,
				schuelerLernplattformServiceSupplier.get(),
				lehrerLernplattformServiceSupplier.get()
		);
	}

	/**
	 * Erstellt eine neue Instanz des JahrgangService.
	 *
	 * @return eine neue Instanz des JahrgangService.
	 */
	public JahrgangService getJahrgangService() {
		return new JahrgangService(
				katalogRepositoryFactory.getJahrgangRepository(),
				JahrgangMapper.INSTANCE,
				eigeneSchuleServiceFactory.getSchuleService(),
				katalogRepositoryFactory.getStundentafelRepository()
		);
	}

	/**
	 * Erstellt eine neue Instanz des StundentafelService.
	 *
	 * @return eine neue Instanz des StundentafelService.
	 */
	public StundentafelService getStundentafelService() {
		return new StundentafelService(
				katalogRepositoryFactory.getStundentafelRepository(),
				katalogRepositoryFactory.getStundentafelFachRepository(),
				katalogRepositoryFactory.getJahrgangRepository(),
				katalogRepositoryFactory.getFachklasseRepository(),
				katalogRepositoryFactory.getFachRepository(),
				LehrerRepositoryFactory.getNewInstance().getLehrerRepository(),
				eigeneSchuleServiceFactory.getSchuleService(),
				StundentafelMapper.INSTANCE
		);
	}

	/**
	 * Erstellt eine neue Instanz des StundentafelTransferService.
	 *
	 * @return eine neue Instanz des StundentafelTransferService.
	 */
	public StundentafelTransferService getStundentafelTransferService() {
		final var schuelerRepositoryFactory = SchuelerRepositoryFactory.getNewInstance();
		return new StundentafelTransferService(
				EigeneSchuleRepositoryFactory.getNewInstance().getSchuljahresabschnitteRepository(),
				katalogRepositoryFactory.getStundentafelRepository(),
				katalogRepositoryFactory.getStundentafelFachRepository(),
				KlassenRepositoryFactory.getNewInstance().getKlassenRepository(),
				schuelerRepositoryFactory.getSchuelerLernabschnittRepository(),
				schuelerRepositoryFactory.getSchuelerLeistungsdatenRepository(),
				SchuelerServiceFactory.getNewInstance().getSchuelerLeistungsdatenService(),
				BenutzerServiceFactory.getNewInstance(BenutzerRepositoryFactory.getNewInstance()).getBenutzerKompetenzService()
		);
	}

	/**
	 * Erstellt eine neue Instanz des AnkreuzkompetenzService.
	 *
	 * @return eine neue Instanz des AnkreuzkompetenzService.
	 */
	public AnkreuzkompetenzService getAnkreuzkompetenzService() {
		return new AnkreuzkompetenzService(
				katalogRepositoryFactory.getAnkreuzkompetenzRepository(),
				katalogRepositoryFactory.getFachRepository(),
				getAnkreuzkompetenzJahrgangService(),
				eigeneSchuleServiceFactory.getSchuleService(),
				AnkreuzkompetenzMapper.INSTANCE
		);
	}

	/**
	 * Erstellt eine neue Instanz des AnkreuzkompetenzJahrgangService.
	 *
	 * @return eine neue Instanz des AnkreuzkompetenzJahrgangService.
	 */
	public AnkreuzkompetenzJahrgangService getAnkreuzkompetenzJahrgangService() {
		return new AnkreuzkompetenzJahrgangService(
				katalogRepositoryFactory.getAnkreuzkompetenzJahrgangRepository(),
				katalogRepositoryFactory.getAnkreuzkompetenzRepository(),
				katalogRepositoryFactory.getJahrgangRepository(),
				AnkreuzkompetenzJahrgangMapper.INSTANCE
		);
	}


	/**
	 * Erstellt eine neue Instanz des AnkreuzkompetenzKonfigurationService.
	 *
	 * @return eine neue Instanz des AnkreuzkompetenzKonfigurationService.
	 */
	public AnkreuzkompetenzKonfigurationService getAnkreuzkompetenzKonfigurationService() {
		return new AnkreuzkompetenzKonfigurationService(
				katalogRepositoryFactory.getAnkreuzkompetenzKonfigurationRepository(),
				AnkreuzkompetenzKonfigurationMapper.INSTANCE
		);
	}

	/**
	 * Erstellt eine neue Instanz des FahrschuelerartService.
	 *
	 * @return eine neue Instanz des FahrschuelerartService.
	 */
	public FahrschuelerartService getFahrschuelerartService() {
		return new FahrschuelerartService(
				katalogRepositoryFactory.getFahrschuelerartRepository(),
				FahrschuelerartMapper.INSTANCE
		);
	}

	/**
	 * Erstellt eine neue Instanz des BetriebsartService.
	 *
	 * @return eine neue Instanz des BetriebsartService
	 */
	public BetriebsartService getBetriebsartService() {
		return new BetriebsartService(katalogRepositoryFactory.getBetriebsartRepository(), BetriebsartMapper.INSTANCE);
	}

	/**
	 * Erstellt eine neue Instanz des EntlassgrundService.
	 *
	 * @return eine neue Instanz des EntlassgrundService
	 */
	public EntlassgrundService getEntlassgrundService() {
		return new EntlassgrundService(katalogRepositoryFactory.getEntlassgrundRepository(), EntlassgrundMapper.INSTANCE);
	}


	/**
	 * Erstellt eine neue Instanz des VermerkartService.
	 *
	 * @return eine neue Instanz des VermerkartService
	 */
	public VermerkartService getVermerkartService() {
		return new VermerkartService(katalogRepositoryFactory.getVermerkartRepository(), VermerkartMapper.INSTANCE);
	}
	/**
	 * Erstellt eine neue Instanz des FloskelJahrgangZuordnungService.
	 *
	 * @return eine neue Instanz des FloskelJahrgangZuordnungService
	 */
	public FloskelJahrgangZuordnungService getFloskelJahrgangZuordnungService() {
		return new FloskelJahrgangZuordnungService(katalogRepositoryFactory.getFloskelJahrgangRepository(),
				katalogRepositoryFactory.getJahrgangRepository(), FloskelJahrgangZuordnungMapper.INSTANCE);
	}

	/**
	 * Erstellt eine neue Instanz des TelefonartService.
	 *
	 * @return eine neue Instanz des TelefonartService
	 */
	public TelefonartService getTelefonartService() {
		return new TelefonartService(katalogRepositoryFactory.getTelefonartRepository(), TelefonartMapper.INSTANCE);
	}

	/**
	 * Erstellt eine neue Instanz des FloskelgruppeService.
	 *
	 * @return eine neue Instanz des FloskelgruppeService
	 */
	public FloskelgruppeService getFloskelgruppeService() {
		return new FloskelgruppeService(katalogRepositoryFactory.getFloskelgruppeRepository(), FloskelgruppeMapper.INSTANCE);
	}

	/**
	 * Erstellt eine neue Instanz des KindergartenService.
	 *
	 * @return eine neue Instanz des KindergartenService
	 */
	public KindergartenService getKindergartenService() {
		return new KindergartenService(katalogRepositoryFactory.getKindergartenRepository(), KindergartenMapper.INSTANCE);
	}

	/**
	 * Erstellt eine neue Instanz des FloskelService.
	 *
	 * @return eine neue Instanz des FloskelService
	 */
	public FloskelService getFloskelService() {
		return new FloskelService(
				katalogRepositoryFactory.getFloskelRepository(),
				katalogRepositoryFactory.getFloskelJahrgangRepository(),
				getFloskelJahrgangZuordnungService(),
				katalogRepositoryFactory.getFloskelgruppeRepository(),
				katalogRepositoryFactory.getFachRepository(),
				FloskelMapper.INSTANCE);
	}

}

