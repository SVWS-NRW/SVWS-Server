package de.svws_nrw.schulen.v1.webservice;

import java.io.IOException;
import java.io.Serial;

/**
 * Die gemeinsame Basisklasse der Exceptions, die beim Abruf der Schuldatei vom Webservice des Landes NRW auftreten können.
 * Die konkreten Fälle sind {@link SchuldateiConnectionException} (der Webservice ist nicht erreichbar oder liefert keine
 * Daten) und {@link SchuldateiFormatException} (die gelieferten Daten passen nicht zu den Datentypen des Moduls).
 */
public class SchuldateiWebserviceException extends IOException {

	/** Die Serialisierungs-ID */
	@Serial
	private static final long serialVersionUID = 2467128457331906113L;


	/**
	 * Erstellt eine neue Exception mit der übergebenen Fehlermeldung.
	 *
	 * @param message   die Fehlermeldung
	 */
	public SchuldateiWebserviceException(final String message) {
		super(message);
	}


	/**
	 * Erstellt eine neue Exception mit der übergebenen Fehlermeldung und der zugrundeliegenden Ursache.
	 *
	 * @param message   die Fehlermeldung
	 * @param cause     die zugrundeliegende Ursache
	 */
	public SchuldateiWebserviceException(final String message, final Throwable cause) {
		super(message, cause);
	}

}
