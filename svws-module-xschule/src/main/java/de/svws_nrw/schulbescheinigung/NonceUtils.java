package de.svws_nrw.schulbescheinigung;

import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * Hilfsklasse zur Erzeugung kryptografisch zufälliger Nonces. Ein Nonce wird bei jedem Aufruf neu erzeugt und nicht persistiert.
 */
public final class NonceUtils {

	/** Länge des Nonce in Byte (128 Bit). */
	private static final int NONCE_LAENGE_BYTES = 16;

	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	private NonceUtils() {
		throw new IllegalStateException("Statische Hilfsklasse. Initialisierung nicht möglich.");
	}

	/**
	 * Erzeugt einen kryptografisch zufälligen 128-Bit-Nonce.
	 *
	 * @return der Nonce als 32 Hex-Zeichen in Kleinschreibung
	 */
	public static String generateNonce() {
		final var bytes = new byte[NONCE_LAENGE_BYTES];
		SECURE_RANDOM.nextBytes(bytes);
		return HexFormat.of().formatHex(bytes);
	}

}
