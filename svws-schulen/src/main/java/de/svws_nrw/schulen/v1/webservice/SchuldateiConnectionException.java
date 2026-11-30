package de.svws_nrw.schulen.v1.webservice;

import java.io.Serial;

/**
 * Diese Exception wird geworfen, wenn der Webservice der Schuldatei nicht erreicht werden kann oder keine
 * Daten liefert, z.B. bei einem Verbindungsfehler, einem Timeout oder einem HTTP-Fehlerstatus. Bei einem
 * Fehler der Verbindung ist die zugrundeliegende Exception als Ursache enthalten.
 */
public class SchuldateiConnectionException extends SchuldateiWebserviceException {

	/** Die Serialisierungs-ID */
	@Serial
	private static final long serialVersionUID = -5289113847562061157L;

	/** Der Wert von {@link #getStatusCode()}, wenn keine HTTP-Antwort vorliegt */
	public static final int NO_STATUS_CODE = -1;

	/** Die URL, die abgerufen werden sollte */
	private final String url;

	/** Der HTTP-Status der Antwort oder {@link #NO_STATUS_CODE}, falls keine Antwort vorliegt */
	private final int statusCode;


	/**
	 * Erstellt eine neue Exception für einen Verbindungsfehler mit der zugrundeliegenden Ursache.
	 *
	 * @param url     die URL, die abgerufen werden sollte
	 * @param cause   die zugrundeliegende Ursache
	 */
	public SchuldateiConnectionException(final String url, final Throwable cause) {
		super("Die Verbindung zum Webservice der Schuldatei ist fehlgeschlagen (" + url + "): " + cause, cause);
		this.url = url;
		this.statusCode = NO_STATUS_CODE;
	}


	/**
	 * Erstellt eine neue Exception für eine Antwort des Webservices mit einem HTTP-Fehlerstatus.
	 *
	 * @param url          die URL, die abgerufen werden sollte
	 * @param statusCode   der HTTP-Status der Antwort
	 */
	public SchuldateiConnectionException(final String url, final int statusCode) {
		super("Der Webservice der Schuldatei hat mit dem HTTP-Status " + statusCode + " geantwortet (" + url + ").");
		this.url = url;
		this.statusCode = statusCode;
	}


	/**
	 * Gibt die URL zurück, die abgerufen werden sollte.
	 *
	 * @return die URL
	 */
	public String getUrl() {
		return url;
	}


	/**
	 * Gibt den HTTP-Status der Antwort zurück.
	 *
	 * @return der HTTP-Status oder {@link #NO_STATUS_CODE}, falls keine Antwort vorliegt
	 */
	public int getStatusCode() {
		return statusCode;
	}

}
