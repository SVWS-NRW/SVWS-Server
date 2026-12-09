package de.svws_nrw.schulwechsel;

import java.io.Serial;

/**
 * Wird geworfen, wenn ein XSchule-Dokument nicht gelesen oder abgebildet werden kann.
 */
public class XSchuleDeserializerException extends Exception {

	@Serial
	private static final long serialVersionUID = 1L;

	/**
	 * Erstellt die Exception.
	 *
	 * @param message die fachliche Fehlerbeschreibung
	 * @param cause   die ursprüngliche Ursache, kann {@code null} sein
	 */
	public XSchuleDeserializerException(final String message, final Throwable cause) {
		super(message, cause);
	}

}
