package de.svws_nrw.base.crypto;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Ver- und Entschlüsselung mit AES im Galois/Counter Mode (GCM) ohne Padding (authentifizierte Verschlüsselung).
 * Der Initialisierungsvektor (IV) hat eine Länge von 12 Byte und wird dem Chiffrat vorangestellt, der
 * Authentifizierungs-Tag (128 Bit) folgt dem Chiffrat, so dass manipulierte Daten beim Entschlüsseln erkannt werden.
 * Beim Ver- und Entschlüsseln müssen ein Verwendungszweck und ggf. weitere Bestandteile (z. B. die Merkmale des
 * Datensatzes, zu dem die Daten gehören) angegeben werden. Daraus werden die Associated Data (AAD) gebildet. Sie werden
 * nicht verschlüsselt, aber über den Tag mit dem Chiffrat verknüpft, so dass das Chiffrat nur mit demselben
 * Verwendungszweck und denselben Bestandteilen entschlüsselt werden kann. Jeder Bestandteil wird mit seiner Länge
 * (4 Byte, big-endian) und seinen UTF-8-Bytes kodiert, so dass unterschiedliche Aufteilungen derselben Zeichenkette
 * (z. B. "a:b", "c" und "a", "b:c") unterschiedliche AAD ergeben. Es werden ausschließlich AES-256-Schlüssel akzeptiert.
 */
public final class AESGCM {

	private static final String TRANSFORMATION = "AES/GCM/NoPadding";
	private static final int IV_LENGTH_BYTES = 12;
	private static final int TAG_LENGTH_BYTES = 16;
	private static final int TAG_LENGTH_BITS = TAG_LENGTH_BYTES * Byte.SIZE;
	private static final String FEHLER_VERSCHLUESSELN = "Fehler beim Verschlüsseln der Daten.";
	private static final String FEHLER_ENTSCHLUESSELN = "Fehler beim Entschlüsseln der Daten.";
	private static final String FEHLER_PURPOSE = "Für AES-GCM muss ein Verwendungszweck angegeben werden.";
	private static final String FEHLER_AAD = "Die Associated Data (AAD) für AES-GCM dürfen keine fehlenden oder leeren Bestandteile enthalten.";

	/** Der zu verwendende AES-Schlüssel */
	private final SecretKey key;


	/**
	 * Erstellt ein neues Objekt zum Ver- und Entschlüsseln von Daten mit dem übergebenen Schlüssel.
	 *
	 * @param key   der zu verwendende AES-256-Schlüssel
	 *
	 * @throws IllegalArgumentException   falls der Schlüssel nicht die Länge von 256 Bit hat
	 */
	public AESGCM(final SecretKey key) {
		AES.checkKeyLength256(key);
		this.key = key;
	}


	/**
	 * Erzeugt die Associated Data (AAD) aus dem Verwendungszweck und den weiteren Bestandteilen. Jeder Bestandteil
	 * wird mit seiner Länge (4 Byte, big-endian) und seinen UTF-8-Bytes kodiert, beginnend mit dem Verwendungszweck.
	 *
	 * @param purpose   der Verwendungszweck
	 * @param aad       die weiteren Bestandteile der AAD
	 *
	 * @return die kodierten AAD
	 *
	 * @throws IllegalArgumentException   falls der Verwendungszweck oder ein Bestandteil null oder leer ist
	 */
	private static byte[] createAAD(final String purpose, final String... aad) {
		if ((purpose == null) || purpose.isEmpty()) {
			throw new IllegalArgumentException(FEHLER_PURPOSE);
		}
		if (aad == null) {
			throw new IllegalArgumentException(FEHLER_AAD);
		}
		final ByteArrayOutputStream result = new ByteArrayOutputStream();
		appendPart(result, purpose);
		for (final String part : aad) {
			if ((part == null) || part.isEmpty()) {
				throw new IllegalArgumentException(FEHLER_AAD);
			}
			appendPart(result, part);
		}
		return result.toByteArray();
	}


	/**
	 * Hängt einen Bestandteil mit vorangestellter Länge (4 Byte, big-endian) und seinen UTF-8-Bytes an.
	 *
	 * @param result   der Stream, an den der Bestandteil angehängt wird
	 * @param part     der Bestandteil
	 */
	private static void appendPart(final ByteArrayOutputStream result, final String part) {
		final byte[] bytes = part.getBytes(StandardCharsets.UTF_8);
		result.writeBytes(ByteBuffer.allocate(Integer.BYTES).putInt(bytes.length).array());
		result.writeBytes(bytes);
	}


	/**
	 * Verschlüsselt das übergebene Byte-Array. Der Initialisierungsvektor (IV) wird dabei den Daten vorangestellt,
	 * der Authentifizierungs-Tag folgt dem Chiffrat.
	 *
	 * @param input     das zu verschlüsselnde Byte-Array
	 * @param purpose   der Verwendungszweck, der beim Entschlüsseln wieder angegeben werden muss
	 * @param aad       die weiteren Bestandteile der AAD, die beim Entschlüsseln wieder angegeben werden müssen
	 *
	 * @return das verschlüsselte Byte-Array aus IV, Chiffrat und Tag
	 *
	 * @throws AESException               falls ein Fehler beim Verschlüsseln auftritt
	 * @throws IllegalArgumentException   falls der Verwendungszweck oder ein Bestandteil null oder leer ist
	 */
	public byte[] encrypt(final byte[] input, final String purpose, final String... aad) throws AESException {
		final byte[] encodedAAD = createAAD(purpose, aad);
		final byte[] iv = AES.createRandomIV(IV_LENGTH_BYTES);
		try {
			final var cipher = Cipher.getInstance(TRANSFORMATION);
			cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH_BITS, iv));
			cipher.updateAAD(encodedAAD);
			return AES.prependIV(iv, cipher.doFinal(input));
		} catch (final GeneralSecurityException e) {
			throw new AESException(FEHLER_VERSCHLUESSELN, e);
		}
	}


	/**
	 * Entschlüsselt das übergebene Byte-Array aus Initialisierungsvektor (IV), Chiffrat und Authentifizierungs-Tag.
	 *
	 * @param input     die verschlüsselten Daten aus IV, Chiffrat und Tag
	 * @param purpose   der Verwendungszweck, der beim Verschlüsseln angegeben wurde
	 * @param aad       die weiteren Bestandteile der AAD, die beim Verschlüsseln angegeben wurden
	 *
	 * @return die entschlüsselten Daten
	 *
	 * @throws AESException               falls die Daten zu kurz oder manipuliert sind, Zweck oder Bestandteile nicht passen oder ein
	 *                                    Fehler beim Entschlüsseln auftritt
	 * @throws IllegalArgumentException   falls der Verwendungszweck oder ein Bestandteil null oder leer ist
	 */
	public byte[] decrypt(final byte[] input, final String purpose, final String... aad) throws AESException {
		final byte[] encodedAAD = createAAD(purpose, aad);
		AES.checkMinLength(input, IV_LENGTH_BYTES + TAG_LENGTH_BYTES);
		try {
			final var cipher = Cipher.getInstance(TRANSFORMATION);
			cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH_BITS, input, 0, IV_LENGTH_BYTES));
			cipher.updateAAD(encodedAAD);
			return cipher.doFinal(input, IV_LENGTH_BYTES, input.length - IV_LENGTH_BYTES);
		} catch (final GeneralSecurityException e) {
			throw new AESException(FEHLER_ENTSCHLUESSELN, e);
		}
	}


	/**
	 * Verschlüsselt die übergebenen Daten und erstellt einen Base64-kodierten String aus dem Ergebnis.
	 *
	 * @param input     die unverschlüsselten Daten
	 * @param purpose   der Verwendungszweck, der beim Entschlüsseln wieder angegeben werden muss
	 * @param aad       die weiteren Bestandteile der AAD, die beim Entschlüsseln wieder angegeben werden müssen
	 *
	 * @return die verschlüsselten Daten aus IV, Chiffrat und Tag als Base64-String
	 *
	 * @throws AESException               falls ein Fehler beim Verschlüsseln auftritt
	 * @throws IllegalArgumentException   falls der Verwendungszweck oder ein Bestandteil null oder leer ist
	 */
	public String encryptBase64(final byte[] input, final String purpose, final String... aad) throws AESException {
		return AES.encodeBase64(encrypt(input, purpose, aad));
	}


	/**
	 * Entschlüsselt den übergebenen Base64-String aus Initialisierungsvektor (IV), Chiffrat und Tag.
	 *
	 * @param input     die verschlüsselten Base64-kodierten Daten
	 * @param purpose   der Verwendungszweck, der beim Verschlüsseln angegeben wurde
	 * @param aad       die weiteren Bestandteile der AAD, die beim Verschlüsseln angegeben wurden
	 *
	 * @return die entschlüsselten Daten
	 *
	 * @throws AESException               falls die Daten kein gültiges Base64 sind, Zweck oder Bestandteile nicht passen oder ein
	 *                                    Fehler beim Entschlüsseln auftritt
	 * @throws IllegalArgumentException   falls der Verwendungszweck oder ein Bestandteil null oder leer ist
	 */
	public byte[] decryptBase64(final String input, final String purpose, final String... aad) throws AESException {
		createAAD(purpose, aad);
		return decrypt(AES.decodeBase64(input), purpose, aad);
	}

}
