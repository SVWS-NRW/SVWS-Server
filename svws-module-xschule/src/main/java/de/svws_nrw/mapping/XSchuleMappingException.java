package de.svws_nrw.mapping;

import java.io.Serial;

/**
 * Wird geworfen, wenn ein XSchule-Dokument nicht auf das SVWS-Modell abgebildet werden kann.
 */
public class XSchuleMappingException extends Exception {

	@Serial
	private static final long serialVersionUID = 1L;

	/**
	 * Erstellt die Exception.
	 *
	 * @param message die fachliche Fehlerbeschreibung
	 */
	public XSchuleMappingException(final String message) {
		super(message);
	}

}
