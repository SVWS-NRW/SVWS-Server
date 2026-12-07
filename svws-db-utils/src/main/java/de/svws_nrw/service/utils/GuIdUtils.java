package de.svws_nrw.service.utils;

import java.util.UUID;

/**
 * Diese Utility-Klasse erzeugt GU_IDs, also datenbankübergreifend eindeutige IDs im Format {@code {UUID}}.
 * Die geschweiften Klammern entsprechen der Schreibweise der aus Schild übernommenen GU_IDs.
 */
public final class GuIdUtils {

	private static final String GU_ID_FORMAT = "{%s}";

	private GuIdUtils() {
	}

	/**
	 * Erzeugt eine neue, datenbankübergreifend eindeutige GU_ID im Format {@code {UUID}}.
	 *
	 * @return die neue GU_ID
	 */
	public static String generate() {
		return String.format(GU_ID_FORMAT, UUID.randomUUID());
	}

}
