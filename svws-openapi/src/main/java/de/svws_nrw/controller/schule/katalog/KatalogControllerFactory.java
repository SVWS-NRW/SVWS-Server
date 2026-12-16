package de.svws_nrw.controller.schule.katalog;

import de.svws_nrw.controller.schule.katalog.ankreuzkompetenz.AnkreuzkompetenzController;
import de.svws_nrw.controller.schule.katalog.ankreuzkompetenz.AnkreuzkompetenzControllerImpl;
import de.svws_nrw.controller.schule.katalog.ankreuzkompetenz.AnkreuzkompetenzJahrgangController;
import de.svws_nrw.controller.schule.katalog.ankreuzkompetenz.AnkreuzkompetenzJahrgangControllerImpl;
import de.svws_nrw.controller.schule.katalog.ankreuzkompetenz.AnkreuzkompetenzKonfigurationController;
import de.svws_nrw.controller.schule.katalog.ankreuzkompetenz.AnkreuzkompetenzKonfigurationControllerImpl;
import de.svws_nrw.controller.schule.katalog.beschaeftigungsart.BeschaeftigungsartController;
import de.svws_nrw.controller.schule.katalog.beschaeftigungsart.BeschaeftigungsartControllerImpl;
import de.svws_nrw.controller.schule.katalog.betriebsart.BetriebsartController;
import de.svws_nrw.controller.schule.katalog.betriebsart.BetriebsartControllerImpl;
import de.svws_nrw.controller.schule.katalog.einwilligungsart.EinwilligungsartController;
import de.svws_nrw.controller.schule.katalog.einwilligungsart.EinwilligungsartControllerImpl;
import de.svws_nrw.controller.schule.katalog.entlassgrund.EntlassgrundController;
import de.svws_nrw.controller.schule.katalog.entlassgrund.EntlassgrundControllerImpl;
import de.svws_nrw.controller.schule.katalog.fachklasse.FachklasseController;
import de.svws_nrw.controller.schule.katalog.fachklasse.FachklasseControllerImpl;
import de.svws_nrw.controller.schule.katalog.fahrschuelerart.FahrschuelerartController;
import de.svws_nrw.controller.schule.katalog.fahrschuelerart.FahrschuelerartControllerImpl;
import de.svws_nrw.controller.schule.katalog.floskel.FloskelController;
import de.svws_nrw.controller.schule.katalog.floskel.FloskelControllerImpl;
import de.svws_nrw.controller.schule.katalog.floskelgruppe.FloskelgruppeController;
import de.svws_nrw.controller.schule.katalog.floskelgruppe.FloskelgruppeControllerImpl;
import de.svws_nrw.controller.schule.katalog.haltestelle.HaltestelleController;
import de.svws_nrw.controller.schule.katalog.haltestelle.HaltestelleControllerImpl;
import de.svws_nrw.controller.schule.katalog.jahrgang.JahrgangController;
import de.svws_nrw.controller.schule.katalog.kindergarten.KindergartenController;
import de.svws_nrw.controller.schule.katalog.kindergarten.KindergartenControllerImpl;
import de.svws_nrw.controller.schule.katalog.jahrgang.JahrgangControllerImpl;
import de.svws_nrw.controller.schule.katalog.lernplattform.LernplattformController;
import de.svws_nrw.controller.schule.katalog.lernplattform.LernplattformControllerImpl;
import de.svws_nrw.controller.schule.katalog.merkmal.MerkmalController;
import de.svws_nrw.controller.schule.katalog.merkmal.MerkmalControllerImpl;
import de.svws_nrw.controller.schule.katalog.ort.OrtController;
import de.svws_nrw.controller.schule.katalog.ort.OrtControllerImpl;
import de.svws_nrw.controller.schule.katalog.ortsteil.OrtsteilController;
import de.svws_nrw.controller.schule.katalog.ortsteil.OrtsteilControllerImpl;
import de.svws_nrw.controller.schule.katalog.religion.ReligionController;
import de.svws_nrw.controller.schule.katalog.religion.ReligionControllerImpl;
import de.svws_nrw.controller.schule.katalog.teilleistungsart.TeilleistungsartController;
import de.svws_nrw.controller.schule.katalog.teilleistungsart.TeilleistungsartControllerImpl;
import de.svws_nrw.controller.schule.katalog.telefonart.TelefonartController;
import de.svws_nrw.controller.schule.katalog.telefonart.TelefonartControllerImpl;
import de.svws_nrw.controller.schule.katalog.vermerkart.VermerkartController;
import de.svws_nrw.controller.schule.katalog.vermerkart.VermerkartControllerImpl;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.repo.schule.EigeneSchuleRepositoryFactory;
import de.svws_nrw.repo.schule.kataloge.KatalogRepositoryFactory;
import de.svws_nrw.service.schule.EigeneSchuleServiceFactory;
import de.svws_nrw.service.schule.katalog.KatalogServiceFactory;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Die Factory für Katalog-Controller
 */
public final class KatalogControllerFactory {

	private final KatalogServiceFactory serviceFactory;

	private KatalogControllerFactory(final KatalogServiceFactory serviceFactory) {
		this.serviceFactory = serviceFactory;
	}

	private static KatalogControllerFactory getNewInstance(
			final HttpServletRequest request,
			final ServerMode serverMode,
			final BenutzerKompetenz benutzerKompetenz) {
		DBBenutzerUtils.getDBConnection(request, serverMode, benutzerKompetenz);
		final var serviceFactory = KatalogServiceFactory.getNewInstance(
				KatalogRepositoryFactory.getNewInstance(),
				EigeneSchuleServiceFactory.getNewInstance(EigeneSchuleRepositoryFactory.getNewInstance()));
		return new KatalogControllerFactory(serviceFactory);
	}

	/**
	 * Lesezugriff im Stable-Modus. Keine besonderen Benutzerkompetenzen erforderlich.
	 *
	 * @param request die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 * @return eine KatalogControllerFactory-Instanz
	 */
	public static KatalogControllerFactory withReadAccessStable(final HttpServletRequest request) {
		return getNewInstance(request, ServerMode.STABLE, BenutzerKompetenz.KEINE);
	}

	/**
	 * Schreibzugriff im Stable-Modus. Erfordert {@link BenutzerKompetenz#KATALOG_EINTRAEGE_AENDERN}.
	 *
	 * @param request die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 * @return eine KatalogControllerFactory-Instanz
	 */
	public static KatalogControllerFactory withWriteAccessStable(final HttpServletRequest request) {
		return getNewInstance(request, ServerMode.STABLE, BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}

	/**
	 * Löschzugriff im Stable-Modus. Erfordert {@link BenutzerKompetenz#KATALOG_EINTRAEGE_LOESCHEN}.
	 *
	 * @param request die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 * @return eine KatalogControllerFactory-Instanz
	 */
	public static KatalogControllerFactory withDeleteAccessStable(final HttpServletRequest request) {
		return getNewInstance(request, ServerMode.STABLE, BenutzerKompetenz.KATALOG_EINTRAEGE_LOESCHEN);
	}

	/**
	 * Lesezugriff im Dev-Modus. Keine besonderen Benutzerkompetenzen erforderlich.
	 *
	 * @param request die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 * @return eine KatalogControllerFactory-Instanz
	 */
	public static KatalogControllerFactory withReadAccessDev(final HttpServletRequest request) {
		return getNewInstance(request, ServerMode.DEV, BenutzerKompetenz.KEINE);
	}

	/**
	 * Schreibzugriff im Dev-Modus. Erfordert {@link BenutzerKompetenz#KATALOG_EINTRAEGE_AENDERN}.
	 *
	 * @param request die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 * @return eine KatalogControllerFactory-Instanz
	 */
	public static KatalogControllerFactory withWriteAccessDev(final HttpServletRequest request) {
		return getNewInstance(request, ServerMode.DEV, BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}

	/**
	 * Löschzugriff im Dev-Modus. Erfordert {@link BenutzerKompetenz#KATALOG_EINTRAEGE_LOESCHEN}.
	 *
	 * @param request die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 * @return eine KatalogControllerFactory-Instanz
	 */
	public static KatalogControllerFactory withDeleteAccessDev(final HttpServletRequest request) {
		return getNewInstance(request, ServerMode.DEV, BenutzerKompetenz.KATALOG_EINTRAEGE_LOESCHEN);
	}

	/**
	 * Erstellt eine neue FachklasseController-Instanz.
	 *
	 * @return ein neuer FachklasseController mit dem konfigurierten FachklasseSerice
	 */
	public FachklasseController getFachklasseController() {
		return new FachklasseControllerImpl(serviceFactory.getFachklasseService());
	}

	/**
	 * Erstellt eine neue MerkmalController-Instanz.
	 *
	 * @return ein neuer MerkmalController mit dem konfigurierten MerkmalService
	 */
	public MerkmalController getMerkmalController() {
		return new MerkmalControllerImpl(serviceFactory.getMerkmalService());
	}

	/**
	 * Erstellt einen neuen TeilLeistungsartenController.
	 *
	 * @return {@link TeilleistungsartController} - neu erzeugter Controller
	 */
	public TeilleistungsartController getTeilLeistungsartController() {
		return new TeilleistungsartControllerImpl(serviceFactory.getTeilLeistungsartenService());
	}

	/**
	 * Erstellt einen neuen OrtController.
	 *
	 * @return {@link OrtController} - neu erzeugter Controller
	 */
	public OrtController getOrtController() {
		return new OrtControllerImpl(serviceFactory.getOrtService());
	}

	/**
	 * Erstellt einen neuen OrtsteilController.
	 *
	 * @return {@link OrtsteilController} - neu erzeugter Controller
	 */
	public OrtsteilController getOrtsteilController() {
		return new OrtsteilControllerImpl(serviceFactory.getOrtsteilService());
	}

	/**
	 * Erstellt einen neuen ReligionController.
	 *
	 * @return {@link ReligionController} - neu erzeugter Controller
	 */
	public ReligionController getReligionController() {
		return new ReligionControllerImpl(serviceFactory.getReligionService());
	}

	/**
	 * Erstellt einen neuen JahrgangController.
	 *
	 * @return {@link JahrgangController} - neu erzeugter Controller
	 */
	public JahrgangController getJahrgangController() {
		return new JahrgangControllerImpl(serviceFactory.getJahrgangService());
	}

	/**
	 * Erstellt einen neuen AnkreuzkompetenzController.
	 *
	 * @return {@link AnkreuzkompetenzController} - neu erzeugter Controller
	 */
	public AnkreuzkompetenzController getAnkreuzkompetenzController() {
		return new AnkreuzkompetenzControllerImpl(serviceFactory.getAnkreuzkompetenzService());
	}

	/**
	 * Erstellt einen neuen LernplattformController.
	 *
	 * @return {@link LernplattformController} - neu erzeugter Controller
	 */
	public LernplattformController getLernplattformController() {
		return new LernplattformControllerImpl(serviceFactory.getLernplattformService());
	}

	/**
	 * Erstellt einen neuen FahschülerartController
	 *
	 * @return {@link FahrschuelerartController} - neu erzeugter Controller
	 */
	public FahrschuelerartController getFahrschuelerartController() {
		return new FahrschuelerartControllerImpl(serviceFactory.getFahrschuelerartService());
	}

	/**
	 * Erstellt einen neuen EinwilligungsartController.
	 *
	 * @return {@link EinwilligungsartController} - neu erzeugter Controller
	 */
	public EinwilligungsartController getEinwilligungsartController() {
		return new EinwilligungsartControllerImpl(serviceFactory.getEinwilligungsartService());
	}

	/**
	 * Erstellt einen neuen AnkreuzkompetenzJahrgangController.
	 *
	 * @return {@link AnkreuzkompetenzJahrgangController} - neu erzeugter Controller
	 */
	public AnkreuzkompetenzJahrgangController getAnkreuzkompetenzJahrgangController() {
		return new AnkreuzkompetenzJahrgangControllerImpl(serviceFactory.getAnkreuzkompetenzJahrgangService());
	}

	/**
	 * Erstellt einen neuen HaltestelleController.
	 *
	 * @return {@link HaltestelleController} - neu erzeugter Controller
	 */
	public HaltestelleController getHaltestelleController() {
		return new HaltestelleControllerImpl(serviceFactory.getHaltestelleService());
	}

	/**
	 * Erstellt einen neuen BeschäftigungsartController
	 *
	 * @return {@link BeschaeftigungsartController} - neu erzeugter Controller
	 */
	public BeschaeftigungsartController getBeschaeftigungsartController() {
		return new BeschaeftigungsartControllerImpl(serviceFactory.getBeschaeftigungsartService());
	}

	/**
	 * Erstellt einen neuen AnkreuzkompetenzKonfigurationController.
	 *
	 * @return {@link AnkreuzkompetenzKonfigurationController} - neu erzeugter Controller
	 */
	public AnkreuzkompetenzKonfigurationController getAnkreuzkompetenzKonfigurationController() {
		return new AnkreuzkompetenzKonfigurationControllerImpl(serviceFactory.getAnkreuzkompetenzKonfigurationService());
	}

	/**
	 * Erstellt einen neuen BetriebsartController.
	 *
	 * @return {@link BetriebsartController} - neu erzeugter Controller
	 */
	public BetriebsartController getBetriebsartController() {
		return new BetriebsartControllerImpl(serviceFactory.getBetriebsartService());
	}

	/**
	 * Erstellt einen neuen EntlassgrundController.
	 *
	 * @return {@link EntlassgrundController} - neu erzeugter Controller
	 */
	public EntlassgrundController getEntlassgrundController() {
		return new EntlassgrundControllerImpl(serviceFactory.getEntlassgrundService());
	}

	/**
	 * Erstellt einen neuen VermerkartController.
	 *
	 * @return {@link VermerkartController} - neu erzeugter Controller
	 */
	public VermerkartController getVermerkartController() {
		return new VermerkartControllerImpl(serviceFactory.getVermerkartService());
	}

	/**
	 * Erstellt einen neuen TelefonartController.
	 *
	 * @return {@link TelefonartController} - neu erzeugter Controller
	 */
	public TelefonartController getTelefonartController() {
		return new TelefonartControllerImpl(serviceFactory.getTelefonartService());
	}

	/**
	 * Erstellt einen neuen FloskelgruppeController.
	 *
	 * @return {@link FloskelgruppeController} - neu erzeugter Controller
	 */
	public FloskelgruppeController getFloskelgruppeController() {
		return new FloskelgruppeControllerImpl(serviceFactory.getFloskelgruppeService());
	}

	/**
	 * Erstellt einen neuen KindergartenController.
	 *
	 * @return {@link KindergartenController} - neu erzeugter Controller
	 */
	public KindergartenController getKindergartenController() {
		return new KindergartenControllerImpl(serviceFactory.getKindergartenService());
	}

	/**
	 * Erstellt einen neuen FloskelController.
	 *
	 * @return {@link FloskelController} - neu erzeugter Controller
	 */
	public FloskelController getFloskelController() {
		return new FloskelControllerImpl(serviceFactory.getFloskelService());
	}

}
