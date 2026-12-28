package de.svws_nrw.controller.lehrer;

import de.svws_nrw.controller.lehrer.anrechnung.LehrerAnrechnungsstundenController;
import de.svws_nrw.controller.lehrer.anrechnung.LehrerAnrechnungsstundenControllerImpl;
import de.svws_nrw.controller.lehrer.einwilligung.LehrerEinwilligungController;
import de.svws_nrw.controller.lehrer.einwilligung.LehrerEinwilligungControllerImpl;
import de.svws_nrw.controller.lehrer.fachrichtung.LehrerFachrichtungController;
import de.svws_nrw.controller.lehrer.fachrichtung.LehrerFachrichtungControllerImpl;
import de.svws_nrw.controller.lehrer.funktion.LehrerFunktionController;
import de.svws_nrw.controller.lehrer.funktion.LehrerFunktionControllerImpl;
import de.svws_nrw.controller.lehrer.lehramt.LehrerLehramtController;
import de.svws_nrw.controller.lehrer.lehramt.LehrerLehramtControllerImpl;
import de.svws_nrw.controller.lehrer.lehrbefaehigung.LehrerLehrbefaehigungController;
import de.svws_nrw.controller.lehrer.lehrbefaehigung.LehrerLehrbefaehigungControllerImpl;
import de.svws_nrw.controller.lehrer.lernplattform.LehrerLernplattformController;
import de.svws_nrw.controller.lehrer.lernplattform.LehrerLernplattformControllerImpl;
import de.svws_nrw.controller.lehrer.liste.LehrerListeController;
import de.svws_nrw.controller.lehrer.liste.LehrerListeControllerImpl;
import de.svws_nrw.controller.lehrer.mehrleistung.LehrerMehrleistungController;
import de.svws_nrw.controller.lehrer.mehrleistung.LehrerMehrleistungControllerImpl;
import de.svws_nrw.controller.lehrer.minderleistung.LehrerMinderleistungController;
import de.svws_nrw.controller.lehrer.minderleistung.LehrerMinderleistungControllerImpl;
import de.svws_nrw.controller.lehrer.personalabschnittsdaten.LehrerPersonalabschnittsdatenController;
import de.svws_nrw.controller.lehrer.personalabschnittsdaten.LehrerPersonalabschnittsdatenControllerImpl;
import de.svws_nrw.controller.lehrer.personaldaten.LehrerPersonaldatenController;
import de.svws_nrw.controller.lehrer.personaldaten.LehrerPersonaldatenControllerImpl;
import de.svws_nrw.controller.lehrer.stammdaten.LehrerStammdatenController;
import de.svws_nrw.controller.lehrer.stammdaten.LehrerStammdatenControllerImpl;
import de.svws_nrw.controller.lehrer.unterrichtsdaten.LehrerUnterrichtCreateController;
import de.svws_nrw.controller.lehrer.unterrichtsdaten.LehrerUnterrichtCreateControllerImpl;
import de.svws_nrw.controller.lehrer.unterrichtsdaten.LehrerUnterrichtDeleteController;
import de.svws_nrw.controller.lehrer.unterrichtsdaten.LehrerUnterrichtDeleteControllerImpl;
import de.svws_nrw.controller.lehrer.unterrichtsdaten.LehrerUnterrichtKursartController;
import de.svws_nrw.controller.lehrer.unterrichtsdaten.LehrerUnterrichtKursartControllerImpl;
import de.svws_nrw.controller.lehrer.unterrichtsdaten.LehrerUnterrichtLehrerController;
import de.svws_nrw.controller.lehrer.unterrichtsdaten.LehrerUnterrichtLehrerControllerImpl;
import de.svws_nrw.controller.lehrer.unterrichtsdaten.LehrerUnterrichtsdatenController;
import de.svws_nrw.controller.lehrer.unterrichtsdaten.LehrerUnterrichtsdatenControllerImpl;
import de.svws_nrw.controller.lehrer.unterrichtsfach.LehrerUnterrichtsfachController;
import de.svws_nrw.controller.lehrer.unterrichtsfach.LehrerUnterrichtsfachControllerImpl;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.lehrer.LehrerRepositoryFactory;
import de.svws_nrw.repo.schule.EigeneSchuleRepositoryFactory;
import de.svws_nrw.repo.schule.kataloge.KatalogRepositoryFactory;
import de.svws_nrw.service.lehrer.LehrerServiceFactory;
import de.svws_nrw.service.lehrer.anrechnung.LehrerAnrechnungsstundeService;
import de.svws_nrw.service.lehrer.mehrleistung.LehrerMehrleistungService;
import de.svws_nrw.service.lehrer.unterrichtsfach.LehrerUnterrichtsfachService;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Die Default-Implementierung einer Controller-Factory für den Bereich der Lehrer
 */
public final class LehrerControllerFactory {

	/** Die Service-Factory für die Lehrer */
	private final LehrerServiceFactory serviceFactory;

	private LehrerControllerFactory() {
		final var lehrerRepositoryFactory = LehrerRepositoryFactory.getNewInstance();
		final var schuleRepositoryFactory = EigeneSchuleRepositoryFactory.getNewInstance();
		final var katalogRepoFactory = KatalogRepositoryFactory.getNewInstance();
		this.serviceFactory = LehrerServiceFactory.getNewInstance(lehrerRepositoryFactory, schuleRepositoryFactory, katalogRepoFactory);
	}

	private static LehrerControllerFactory getNewInstance(final HttpServletRequest request, final ServerMode serverMode,
			final BenutzerKompetenz... kompetenzen) {
		// Die Datenbank-Verbindung muss aufgebaut werden, bevor auf Respositories zugegriffen wird
		DBBenutzerUtils.getDBConnection(request, serverMode, kompetenzen);
		return new LehrerControllerFactory();
	}

	/**
	 * Diese statische Methode dient dem lesenden Zugriff auf die Unterrichtsdaten der Lehrer in der API-Schicht
	 * im Stable-Modus. Da die Unterrichtsdaten sowohl die Personaldaten der Lehrer als auch die Unterrichtsverteilung
	 * betreffen, erfordert sie beide Kompetenzen {@link BenutzerKompetenz#LEHRER_PERSONALDATEN_ANSEHEN} und
	 * {@link BenutzerKompetenz#UNTERRICHTSVERTEILUNG_ANSEHEN}.
	 *
	 * @param request  der HTTP-Request mit welchem der spezielle Controller erzeugt wird
	 *
	 * @return der spezielle Servlet-Controller
	 *
	 * @throws ApiOperationException   falls die Berechtigung nicht gegeben ist
	 */
	public static LehrerControllerFactory withUnterrichtsdatenReadAccessStable(final HttpServletRequest request) {
		// Bei mehreren Kompetenzen reicht bei der Prüfung eine davon aus, daher wird die zweite Kompetenz einzeln geprüft
		DBBenutzerUtils.getSVWSUser(request, ServerMode.STABLE, BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN);
		return getNewInstance(request, ServerMode.STABLE, BenutzerKompetenz.LEHRER_PERSONALDATEN_ANSEHEN);
	}

	/**
	 * Diese statische Methode dient dem Anlegen und Entfernen von Unterricht einer Lehrkraft für mehrere Schüler sowie dem Austragen
	 * bzw. Ersetzen einer Lehrkraft in einem Unterricht in der API-Schicht im Stable-Modus. Da dabei Leistungsdaten angelegt, geändert bzw.
	 * entfernt werden, ist eine der Kompetenzen zum Ändern von Leistungsdaten erforderlich. Bei funktionsbezogener Kompetenz wird zusätzlich
	 * die Zuständigkeit für die Klassen geprüft, bei Änderungen an Kursen die Kompetenz zum Ändern der Unterrichtsverteilung.
	 *
	 * @param request  der HTTP-Request mit welchem der spezielle Controller erzeugt wird
	 *
	 * @return der spezielle Servlet-Controller
	 *
	 * @throws ApiOperationException   falls die Berechtigung nicht gegeben ist
	 */
	public static LehrerControllerFactory withUnterrichtCreateAccessStable(final HttpServletRequest request) {
		return getNewInstance(request, ServerMode.STABLE, BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN,
				BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN);
	}

	/**
	 * Diese statische Methode dient dem lesenden Zugriff auf die Personaldaten der Lehrer in der API-Schicht
	 * im Stable-Modus. Sie erfordert die Kompetenz {@link BenutzerKompetenz#LEHRER_PERSONALDATEN_ANSEHEN}.
	 *
	 * @param request  der HTTP-Request mit welchem der spezielle Controller erzeugt wird
	 *
	 * @return der spezielle Servlet-Controller
	 *
	 * @throws ApiOperationException   falls die Berechtigung nicht gegeben ist
	 */
	public static LehrerControllerFactory withPersonaldatenReadAccessStable(final HttpServletRequest request) {
		return getNewInstance(request, ServerMode.STABLE, BenutzerKompetenz.LEHRER_PERSONALDATEN_ANSEHEN);
	}


	/**
	 * Diese statische Methode dient dem schreibenden Zugriff auf die Personaldaten der Lehrer in der API-Schicht
	 * im Stable-Modus. Sie erfordert die Kompetenz {@link BenutzerKompetenz#LEHRER_PERSONALDATEN_AENDERN}.
	 *
	 * @param request  der HTTP-Request mit welchem der spezielle Controller erzeugt wird
	 *
	 * @return der spezielle Servlet-Controller
	 *
	 * @throws ApiOperationException   falls die Berechtigung nicht gegeben ist
	 */
	public static LehrerControllerFactory withPersonaldatenWriteAccessStable(final HttpServletRequest request) {
		return getNewInstance(request, ServerMode.STABLE, BenutzerKompetenz.LEHRER_PERSONALDATEN_AENDERN);
	}

	/**
	 * Diese statische Methode dient dem lesenden Zugriff auf die Lehrerdaten (z.B. Stammdaten) in der API-Schicht
	 * im Stable-Modus. Sie erfordert die Kompetenz {@link BenutzerKompetenz#LEHRERDATEN_ANSEHEN}.
	 *
	 * @param request  der HTTP-Request mit welchem der spezielle Controller erzeugt wird
	 *
	 * @return der spezielle Servlet-Controller
	 */
	public static LehrerControllerFactory withReadAccessStable(final HttpServletRequest request) {
		return getNewInstance(request, ServerMode.STABLE, BenutzerKompetenz.LEHRERDATEN_ANSEHEN);
	}

	/**
	 * Diese statische Methode dient dem schreibenden Zugriff auf die Lehrerdaten (z.B. Stammdaten) in der API-Schicht
	 * im Stable-Modus. Sie erfordert die Kompetenz {@link BenutzerKompetenz#LEHRERDATEN_AENDERN}.
	 *
	 * @param request  der HTTP-Request mit welchem der spezielle Controller erzeugt wird
	 *
	 * @return der spezielle Servlet-Controller
	 */
	public static LehrerControllerFactory withWriteAccessStable(final HttpServletRequest request) {
		return getNewInstance(request, ServerMode.STABLE, BenutzerKompetenz.LEHRERDATEN_AENDERN);
	}

	/**
	 * Diese statische Methode dient dem Zugriff auf Lehrerdaten in der API-Schicht im Stable-Modus, für den
	 * bewusst keine Benutzerkompetenz ({@link BenutzerKompetenz#KEINE}) erforderlich ist. Dies gilt für die
	 * Auswahlliste der Lehrer, die im Client für die Auswahl von Lehrern in allen Bereichen benötigt wird.
	 *
	 * @param request  der HTTP-Request mit welchem der spezielle Controller erzeugt wird
	 *
	 * @return der spezielle Servlet-Controller
	 */
	public static LehrerControllerFactory withNoAccessStable(final HttpServletRequest request) {
		return getNewInstance(request, ServerMode.STABLE, BenutzerKompetenz.KEINE);
	}

	/**
	 * Diese statische Methode dient dem Löschen von Lehrern in der API-Schicht im Stable-Modus.
	 * Sie erfordert die Kompetenz {@link BenutzerKompetenz#LEHRERDATEN_LOESCHEN}.
	 *
	 * @param request  der HTTP-Request mit welchem der spezielle Controller erzeugt wird
	 *
	 * @return der spezielle Servlet-Controller
	 */
	public static LehrerControllerFactory withDeleteAccessStable(final HttpServletRequest request) {
		return getNewInstance(request, ServerMode.STABLE, BenutzerKompetenz.LEHRERDATEN_LOESCHEN);
	}

	/**
	 * Erstellt einen Controller für die Unterrichtsfächer von Lehrern
	 *
	 * @return der Controller
	 *
	 * @throws ApiOperationException wenn ein Fehler bei der Überprüfung der Berechtigung auftritt
	 */
	public LehrerUnterrichtsfachController getLehrerUnterrichtsfachController() {
		final LehrerUnterrichtsfachService service = serviceFactory.getLehrerUnterrichtsfachService();
		return new LehrerUnterrichtsfachControllerImpl(service);
	}

	/**
	 * Erstellt einen Controller für die Lehrer-Anrechnungsstunden
	 *
	 * @return der Controller
	 *
	 * @throws ApiOperationException wenn ein Fehler bei der Überprüfung der Berechtigung auftritt
	 */
	public LehrerAnrechnungsstundenController getLehrerAnrechnungsstundenController() {
		final LehrerAnrechnungsstundeService getService = serviceFactory.getLehrerAnrechnungsstundenService();
		return new LehrerAnrechnungsstundenControllerImpl(getService);
	}

	/**
	 * Erstellt einen Controller für die Lehrer-Mehrleistungen
	 *
	 * @return der Controller
	 *
	 * @throws ApiOperationException wenn ein Fehler bei der Überprüfung der Berechtigung auftritt
	 */
	public LehrerMehrleistungController getLehrerMehrleistungController() {
		final LehrerMehrleistungService getService = serviceFactory.getLehrerMehrleistungService();
		return new LehrerMehrleistungControllerImpl(getService);
	}

	/**
	 * Erstellt einen Controller für die Lehrer-Minderleistungen
	 *
	 * @return der Controller
	 *
	 * @throws ApiOperationException wenn ein Fehler bei der Überprüfung der Berechtigung auftritt
	 */
	public LehrerMinderleistungController getLehrerMinderleistungController() {
		return new LehrerMinderleistungControllerImpl(serviceFactory.getLehrerMinderleistungService());
	}

	/**
	 * @return {@link LehrerPersonalabschnittsdatenController}
	 */
	public LehrerPersonalabschnittsdatenController getLehrerPersonalabschnittsdatenController() {
		return new LehrerPersonalabschnittsdatenControllerImpl(serviceFactory.getLehrerPersonalabschnittsdatenService());
	}

	/**
	 * @return {@link LehrerFunktionController}
	 */
	public LehrerFunktionController getLehrerFunktionController() {
		return new LehrerFunktionControllerImpl(serviceFactory.getLehrerFunktionService());
	}

	/**
	 * @return {@link LehrerFachrichtungController}
	 */
	public LehrerFachrichtungController getLehrerFachrichtungController() {
		return new LehrerFachrichtungControllerImpl(serviceFactory.getLehrerFachrichtungService());
	}

	/**
	 * @return {@link LehrerLehrbefaehigungController}
	 */
	public LehrerLehrbefaehigungController getLehrerLehrbefaehigungController() {
		return new LehrerLehrbefaehigungControllerImpl(serviceFactory.getLehrerLehrbefaehigungService());
	}

	/**
	 * @return {@link LehrerLehramtController}
	 */
	public LehrerLehramtController getLehrerLehramtController() {
		return new LehrerLehramtControllerImpl(serviceFactory.getLehrerLehramtService());
	}

	/**
	 * @return {@link LehrerPersonaldatenController}
	 */
	public LehrerPersonaldatenController getLehrerPersonaldatenController() {
		return new LehrerPersonaldatenControllerImpl(serviceFactory.getLehrerPersonaldatenService());
	}

	/**
	 * Erstellt einen Controller für die Lernplattform-Zuordnungen von Lehrern
	 *
	 * @return der Controller
	 */
	public LehrerLernplattformController getLehrerLernplattformController() {
		return new LehrerLernplattformControllerImpl(serviceFactory.getLehrerLernplattformService());
	}

	/**
	 * Erstellt einen Controller für die Einwilligungen von Lehrern
	 *
	 * @return der Controller
	 */
	public LehrerEinwilligungController getLehrerEinwilligungController() {
		return new LehrerEinwilligungControllerImpl(serviceFactory.getLehrerEinwilligungService());
	}

	/**
	 * Erstellt einen Controller für die Stammdaten von Lehrern
	 *
	 * @return der Controller
	 */
	public LehrerStammdatenController getLehrerStammdatenController() {
		return new LehrerStammdatenControllerImpl(serviceFactory.getLehrerStammdatenService());
	}

	/**
	 * Erstellt einen Controller für die Liste der Lehrer und das Löschen mehrerer Lehrer
	 *
	 * @return der Controller
	 */
	public LehrerListeController getLehrerListeController() {
		return new LehrerListeControllerImpl(serviceFactory.getLehrerListeService());
	}

	/**
	 * Gibt einen neuen Controller für die Unterrichtsdaten von Lehrern zurück.
	 *
	 * @return der Controller
	 */
	public LehrerUnterrichtsdatenController getLehrerUnterrichtsdatenController() {
		return new LehrerUnterrichtsdatenControllerImpl(serviceFactory.getLehrerUnterrichtsdatenService());
	}

	/**
	 * Gibt einen neuen Controller für das Anlegen von Unterricht einer Lehrkraft für mehrere Schüler zurück.
	 *
	 * @return der Controller
	 */
	public LehrerUnterrichtCreateController getLehrerUnterrichtCreateController() {
		return new LehrerUnterrichtCreateControllerImpl(serviceFactory.getLehrerUnterrichtCreateService());
	}

	/**
	 * Gibt einen neuen Controller für das Austragen einer Lehrkraft aus einem Unterricht bzw. ihr Ersetzen zurück.
	 *
	 * @return der Controller
	 */
	public LehrerUnterrichtLehrerController getLehrerUnterrichtLehrerController() {
		return new LehrerUnterrichtLehrerControllerImpl(serviceFactory.getLehrerUnterrichtLehrerService());
	}

	/**
	 * Gibt einen neuen Controller für das Ändern der Kursart eines Klassenunterrichts zurück.
	 *
	 * @return der Controller
	 */
	public LehrerUnterrichtKursartController getLehrerUnterrichtKursartController() {
		return new LehrerUnterrichtKursartControllerImpl(serviceFactory.getLehrerUnterrichtKursartService());
	}

	/**
	 * Gibt einen neuen Controller für das komplette Entfernen eines Unterrichts einer Lehrkraft zurück.
	 *
	 * @return der Controller
	 */
	public LehrerUnterrichtDeleteController getLehrerUnterrichtDeleteController() {
		return new LehrerUnterrichtDeleteControllerImpl(serviceFactory.getLehrerUnterrichtDeleteService());
	}

}
