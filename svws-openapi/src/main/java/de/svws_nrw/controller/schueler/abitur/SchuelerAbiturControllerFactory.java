package de.svws_nrw.controller.schueler.abitur;

import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.service.gost.GostServiceFactoryBuilder;
import de.svws_nrw.service.schueler.SchuelerServiceFactory;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Factory für den {@link SchuelerAbiturController}. Der Import und Export der Abiturdaten steht im Modus STABLE zur Verfügung.
 * Bei den funktionsbezogenen Kompetenzen prüft der Service zusätzlich, ob der Benutzer für den Schüler zuständig ist.
 */
public final class SchuelerAbiturControllerFactory {

	private SchuelerAbiturControllerFactory() {
		// Instanzen werden nur über die statischen Methoden erzeugt
	}

	/**
	 * Lesezugriff. Erfordert {@link BenutzerKompetenz#ABITUR_ANSEHEN_ALLGEMEIN} oder
	 * {@link BenutzerKompetenz#ABITUR_ANSEHEN_FUNKTIONSBEZOGEN}.
	 *
	 * @param request   die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return die Factory
	 */
	public static SchuelerAbiturControllerFactory withReadAccess(final HttpServletRequest request) {
		DBBenutzerUtils.getDBConnection(request, ServerMode.STABLE,
				BenutzerKompetenz.ABITUR_ANSEHEN_ALLGEMEIN, BenutzerKompetenz.ABITUR_ANSEHEN_FUNKTIONSBEZOGEN);
		return new SchuelerAbiturControllerFactory();
	}

	/**
	 * Schreibzugriff. Erfordert {@link BenutzerKompetenz#ABITUR_AENDERN_ALLGEMEIN} oder
	 * {@link BenutzerKompetenz#ABITUR_AENDERN_FUNKTIONSBEZOGEN}.
	 *
	 * @param request   die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return die Factory
	 */
	public static SchuelerAbiturControllerFactory withWriteAccess(final HttpServletRequest request) {
		DBBenutzerUtils.getDBConnection(request, ServerMode.STABLE,
				BenutzerKompetenz.ABITUR_AENDERN_ALLGEMEIN, BenutzerKompetenz.ABITUR_AENDERN_FUNKTIONSBEZOGEN);
		return new SchuelerAbiturControllerFactory();
	}

	/**
	 * Erstellt einen neuen {@link SchuelerAbiturController}.
	 *
	 * @return der Controller
	 */
	public SchuelerAbiturController getSchuelerAbiturController() {
		final var gostSchuelerService = GostServiceFactoryBuilder.getGostServiceFactory().getGostSchuelerService();
		return new SchuelerAbiturControllerImpl(SchuelerServiceFactory.getNewInstance().getSchuelerAbiturService(gostSchuelerService));
	}

}
