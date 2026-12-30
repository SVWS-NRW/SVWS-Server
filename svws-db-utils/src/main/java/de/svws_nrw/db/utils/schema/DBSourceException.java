package de.svws_nrw.db.utils.schema;

import de.svws_nrw.db.DBException;

/**
 * Diese Exception wird geworfen, wenn die Quell-Datenbank eines Imports oder einer Migration nicht verwendet werden kann. Dies wird geprüft,
 * bevor die Ziel-Datenbank verändert wird, so dass deren Daten in diesem Fall erhalten bleiben.
 */
public class DBSourceException extends DBException {

	private static final long serialVersionUID = 3318420951647702853L;

	/**
	 * Erzeugt eine neue {@link DBSourceException}
	 *
	 * @param message   die textuelle Beschreibung zu der Exception
	 */
	public DBSourceException(final String message) {
		super(message);
	}

	/**
	 * Erzeugt eine neue {@link DBSourceException}
	 *
	 * @param message   die textuelle Beschreibung zu der Exception
	 * @param cause     der Grund für diese Exception
	 */
	public DBSourceException(final String message, final Throwable cause) {
		super(message, cause);
	}

}
