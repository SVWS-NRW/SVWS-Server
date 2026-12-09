package de.svws_nrw.controller.schulwechsel;

import de.svws_nrw.controller.schulwechsel.abgang.SchulwechselAbgangControllerImpl;
import de.svws_nrw.controller.schulwechsel.dokument.SchulwechselDokumentControllerImpl;
import de.svws_nrw.controller.schulwechsel.erfolgreiche_bewerbung.SchulwechselErfolgreicheBewerbungControllerImpl;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.service.schulwechsel.SchulwechselServiceFactory;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Factory für die Controller im Bereich Schulwechsel.
 */
public final class SchulwechselControllerFactory {

	private final SchulwechselServiceFactory serviceFactory;

	/**
	 * Erstellt eine neue Factory mit der angegebenen Service-Factory.
	 *
	 * @param serviceFactory die Service-Factory
	 */
	public SchulwechselControllerFactory(final SchulwechselServiceFactory serviceFactory) {
		this.serviceFactory = serviceFactory;
	}

	private static SchulwechselControllerFactory getNewInstance(final HttpServletRequest request, final BenutzerKompetenz benutzerKompetenz) {
		DBBenutzerUtils.getDBConnection(request, ServerMode.DEV, benutzerKompetenz);
		return new SchulwechselControllerFactory(SchulwechselServiceFactory.getNewInstance());
	}

	/**
	 * Erstellt eine Factory-Instanz mit Leseberechtigung.
	 *
	 * @param request die HTTP-Anfrage
	 * @return eine neue Factory-Instanz
	 */
	public static SchulwechselControllerFactory withReadAccess(final HttpServletRequest request) {
		return getNewInstance(request, BenutzerKompetenz.IMPORT_EXPORT_SCHULBEWERBUNG_DE);
	}

	/**
	 * Erstellt eine Factory-Instanz mit Schreibberechtigung.
	 *
	 * @param request die HTTP-Anfrage
	 * @return eine neue Factory-Instanz
	 */
	public static SchulwechselControllerFactory withWriteAccess(final HttpServletRequest request) {
		return getNewInstance(request, BenutzerKompetenz.IMPORT_EXPORT_SCHULBEWERBUNG_DE);
	}

	/**
	 * Erstellt eine Factory-Instanz mit Löschberechtigung.
	 *
	 * @param request die HTTP-Anfrage
	 * @return eine neue Factory-Instanz
	 */
	public static SchulwechselControllerFactory withDeleteAccess(final HttpServletRequest request) {
		return getNewInstance(request, BenutzerKompetenz.IMPORT_EXPORT_SCHULBEWERBUNG_DE);
	}

	/**
	 * Erstellt eine Factory-Instanz mit Schreibberechtigung für Schülerdaten. Verlangt wird die Kompetenz
	 * {@link BenutzerKompetenz#SCHUELER_INDIVIDUALDATEN_AENDERN}.
	 *
	 * @param request die HTTP-Anfrage
	 * @return eine neue Factory-Instanz
	 */
	public static SchulwechselControllerFactory withWriteAccessSchueler(final HttpServletRequest request) {
		return getNewInstance(request, BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_AENDERN);
	}

	/**
	 * Erstellt einen neuen {@link SchulwechselAbgangControllerImpl}.
	 *
	 * @return ein neuer Controller
	 */
	public SchulwechselAbgangControllerImpl getSchulwechselAbgangController() {
		return new SchulwechselAbgangControllerImpl(this.serviceFactory.getSchulwechselAbgangService());
	}

	/**
	 * Erstellt einen neuen {@link SchulwechselDokumentControllerImpl}.
	 *
	 * @return ein neuer Controller
	 */
	public SchulwechselDokumentControllerImpl getSchulwechselDokumentController() {
		return new SchulwechselDokumentControllerImpl(this.serviceFactory.getSchulwechselDokumentService());
	}

	/**
	 * Erstellt einen neuen {@link SchulwechselErfolgreicheBewerbungControllerImpl}.
	 *
	 * @return ein neuer Controller
	 */
	public SchulwechselErfolgreicheBewerbungControllerImpl getSchulwechselErfolgreicheBewerbungController() {
		return new SchulwechselErfolgreicheBewerbungControllerImpl(this.serviceFactory.getSchulwechselErfolgreicheBewerbungService());
	}
}
