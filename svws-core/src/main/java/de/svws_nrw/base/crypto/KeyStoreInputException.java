package de.svws_nrw.base.crypto;

import java.security.KeyStoreException;

/**
 * Eine Exception, die geworfen wird, wenn die Angaben für einen neuen Eintrag im Keystore, z.B. ein privater Schlüssel oder ein Zertifikat,
 * ungültig sind. Der Keystore selbst ist in diesem Fall nicht verändert.
 */
public class KeyStoreInputException extends KeyStoreException {

	private static final long serialVersionUID = 4027125873460917345L;

	/**
	 * Erzeugt eine neue Exception mit der angegebenen Nachricht.
	 *
	 * @param message   die Fehlernachricht
	 */
	public KeyStoreInputException(final String message) {
		super(message);
	}

	/**
	 * Erzeugt eine neue Exception mit der angegebenen Nachricht und dem angegebenen Grund.
	 *
	 * @param message   die Fehlernachricht
	 * @param cause     der Grund für die Exception
	 */
	public KeyStoreInputException(final String message, final Throwable cause) {
		super(message, cause);
	}

}
