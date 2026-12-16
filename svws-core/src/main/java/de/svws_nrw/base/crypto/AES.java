package de.svws_nrw.base.crypto;

import java.nio.ByteBuffer;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Diese Klasse stellt Hilfsmethoden für die AES-Verfahren {@link AESCBC} und {@link AESGCM} zur Verfügung:
 * das Erzeugen und Prüfen von AES-Schlüsseln, das Erzeugen eines Initialisierungsvektors (IV) und dessen
 * Voranstellen vor das Chiffrat sowie das Kodieren und Dekodieren mit Base64.
 */
public final class AES {

	private static final String FEHLER_SCHLUESSELLAENGE = "Der AES-Schlüssel muss eine Länge von 256 Bit haben.";
	private static final String FEHLER_EINGABE_ZU_KURZ = "Das übergebene Array ist zu klein für die Daten des Verfahrens.";

	/** Die Länge eines AES-256-Schlüssels in Byte */
	private static final int KEY_LENGTH_256_BYTES = 32;

	/** Der Zufallszahlengenerator für die Initialisierungsvektoren */
	private static final SecureRandom RANDOM = new SecureRandom();


	private AES() {
		throw new IllegalStateException("Instantiation not allowed");
	}


	/**
	 * Erzeugt einen neuen zufälligen AES-Schlüssel mit der Schlüssellänge 256.
	 *
	 * @return der AES-Schlüssel
	 *
	 * @throws AESException   falls kein AES-Schlüssel generiert werden kann
	 */
	public static SecretKey getRandomKey256() throws AESException {
		try {
			final KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
			keyGenerator.init(256);
			return keyGenerator.generateKey();
		} catch (final Exception e) {
			throw new AESException("Fehler beim Erstellen eines zufälligen AES-Schlüssels.", e);
		}
	}


	/**
	 * Erstellt aus dem angegebenen Kennwort und dem angegebenen Salt einen AES-Schlüssel.
	 * Das bei wird die Password-Based Key Derivation Function 2 (PBDKF2) verwendet.
	 * Dabei kommt Keyed-Hashing for Message Authentication Code (HMAC) in Kombination
	 * mit dem Secure Hash Algorithm (SHA256) zur Verwendung.
	 *
	 * @param password   das Kennwort
	 * @param salt       der Salt
	 *
	 * @return der AES-Schlüssel
	 *
	 * @throws AESException   falls kein AES-Schlüssel generiert werden kann
	 */
	public static SecretKey getKey256(final String password, final String salt) throws AESException {
		try {
			final SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
			final KeySpec spec = new PBEKeySpec(password.toCharArray(), salt.getBytes(), 131072, 256);
			final byte[] key = factory.generateSecret(spec).getEncoded();
			return new SecretKeySpec(key, "AES");
		} catch (final Exception e) {
			throw new AESException("Fehler beim Erstellen eines des AES-Schlüssels aus dem Kennwort und dem Salt.", e);
		}
	}


	/**
	 * Gibt den AES-Schlüssel für den Schlüssel in dem übergebenen byte-Array zurück.
	 *
	 * @param input   das Byte-Array mit dem AES-Schlüssel
	 *
	 * @return der AES-Schlüssel
	 */
	public static SecretKey getKeyFromByteArray(final byte[] input) {
		return new SecretKeySpec(input, "AES");
	}


	/**
	 * Prüft, ob der übergebene Schlüssel ein AES-256-Schlüssel ist.
	 *
	 * @param key   der zu prüfende AES-Schlüssel
	 *
	 * @throws IllegalArgumentException   falls der Schlüssel keine Kodierung oder nicht die Länge von 256 Bit hat
	 */
	public static void checkKeyLength256(final SecretKey key) {
		final byte[] encoded = key.getEncoded();
		if (encoded == null) {
			throw new IllegalArgumentException(FEHLER_SCHLUESSELLAENGE);
		}
		final int length = encoded.length;
		Arrays.fill(encoded, (byte) 0);
		if (length != KEY_LENGTH_256_BYTES) {
			throw new IllegalArgumentException(FEHLER_SCHLUESSELLAENGE);
		}
	}


	/**
	 * Erzeugt einen zufälligen Initialisierungsvektor (IV) der angegebenen Länge.
	 *
	 * @param length   die Länge in Byte
	 *
	 * @return der Initialisierungsvektor
	 */
	public static byte[] createRandomIV(final int length) {
		final byte[] iv = new byte[length];
		RANDOM.nextBytes(iv);
		return iv;
	}


	/**
	 * Stellt den Initialisierungsvektor (IV) dem Chiffrat voran.
	 *
	 * @param iv           der Initialisierungsvektor
	 * @param ciphertext   das Chiffrat
	 *
	 * @return das Byte-Array aus IV und Chiffrat
	 */
	public static byte[] prependIV(final byte[] iv, final byte[] ciphertext) {
		return ByteBuffer.allocate(iv.length + ciphertext.length).put(iv).put(ciphertext).array();
	}


	/**
	 * Prüft, ob die verschlüsselten Daten mindestens die angegebene Länge haben, z. B. die Länge des IV.
	 *
	 * @param input       die verschlüsselten Daten
	 * @param minLength   die Mindestlänge in Byte
	 *
	 * @throws AESException   falls die Daten kürzer als die Mindestlänge sind
	 */
	public static void checkMinLength(final byte[] input, final int minLength) throws AESException {
		if (input.length < minLength) {
			throw new AESException(FEHLER_EINGABE_ZU_KURZ, null);
		}
	}


	/**
	 * Kodiert die übergebenen Daten mit Base64.
	 *
	 * @param data   die Daten
	 *
	 * @return der Base64-String
	 */
	public static String encodeBase64(final byte[] data) {
		return Base64.getEncoder().encodeToString(data);
	}


	/**
	 * Dekodiert den übergebenen Base64-String.
	 *
	 * @param input   der Base64-String
	 *
	 * @return die dekodierten Daten
	 *
	 * @throws AESException   falls der String kein gültiges Base64 ist
	 */
	public static byte[] decodeBase64(final String input) throws AESException {
		try {
			return Base64.getDecoder().decode(input);
		} catch (final IllegalArgumentException e) {
			throw new AESException("Fehler beim Dekodieren des Base64-Inputs zu einem byte[]", e);
		}
	}

}
