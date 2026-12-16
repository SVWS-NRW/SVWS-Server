package de.svws_nrw.base.crypto;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;

/**
 * Ver- und Entschlüsselung mit AES im Cipher Block Chaining Mode (CBC) mit PKCS #5-Padding. Der Initialisierungsvektor
 * (IV) hat eine Länge von 16 Byte und wird dem Chiffrat vorangestellt. Das Verfahren authentifiziert die Daten nicht
 * und wird für bestehende Daten und Schnittstellen verwendet (z. B. SMTP-Kennwörter und Laufbahnplanungsdateien).
 */
public final class AESCBC {

	private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";
	private static final int IV_LENGTH_BYTES = 16;
	private static final String FEHLER_VERSCHLUESSELN = "Fehler beim Verschlüsseln der Daten.";
	private static final String FEHLER_ENTSCHLUESSELN = "Fehler beim Entschlüsseln der Daten.";

	/** Der zu verwendende AES-Schlüssel */
	private final SecretKey key;


	/**
	 * Erstellt ein neues Objekt zum Ver- und Entschlüsseln von Daten mit dem übergebenen Schlüssel.
	 *
	 * @param key   der zu verwendende AES-Schlüssel
	 */
	public AESCBC(final SecretKey key) {
		this.key = key;
	}


	/**
	 * Verschlüsselt das übergebene Byte-Array. Der Initialisierungsvektor (IV) wird dabei den Daten vorangestellt.
	 *
	 * @param input   das zu verschlüsselnde Byte-Array
	 *
	 * @return das verschlüsselte Byte-Array mit vorangestelltem IV
	 *
	 * @throws AESException   falls ein Fehler beim Verschlüsseln auftritt
	 */
	public byte[] encrypt(final byte[] input) throws AESException {
		try {
			final byte[] iv = AES.createRandomIV(IV_LENGTH_BYTES);
			final var cipher = Cipher.getInstance(TRANSFORMATION);
			cipher.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(iv));
			return AES.prependIV(iv, cipher.doFinal(input));
		} catch (final Exception e) {
			throw new AESException(FEHLER_VERSCHLUESSELN, e);
		}
	}


	/**
	 * Entschlüsselt das übergebene Byte-Array. Dabei wird davon ausgegangen, dass das Byte-Array mit dem
	 * Initialisierungsvektor (IV) beginnt.
	 *
	 * @param input   die verschlüsselten Daten mit vorangestelltem IV
	 *
	 * @return die entschlüsselten Daten
	 *
	 * @throws AESException   falls die Daten zu kurz sind oder ein Fehler beim Entschlüsseln auftritt
	 */
	public byte[] decrypt(final byte[] input) throws AESException {
		AES.checkMinLength(input, IV_LENGTH_BYTES);
		try {
			final var cipher = Cipher.getInstance(TRANSFORMATION);
			cipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(input, 0, IV_LENGTH_BYTES));
			return cipher.doFinal(input, IV_LENGTH_BYTES, input.length - IV_LENGTH_BYTES);
		} catch (final Exception e) {
			throw new AESException(FEHLER_ENTSCHLUESSELN, e);
		}
	}


	/**
	 * Verschlüsselt die übergebenen Daten und erstellt einen Base64-kodierten String aus dem Ergebnis.
	 *
	 * @param input   die unverschlüsselten Daten
	 *
	 * @return die verschlüsselten Daten mit vorangestelltem IV als Base64-String
	 *
	 * @throws AESException   falls ein Fehler beim Verschlüsseln auftritt
	 */
	public String encryptBase64(final byte[] input) throws AESException {
		return AES.encodeBase64(encrypt(input));
	}


	/**
	 * Entschlüsselt den übergebenen Base64-String, der mit dem Initialisierungsvektor (IV) beginnt.
	 *
	 * @param input   die verschlüsselten Base64-kodierten Daten mit dem IV
	 *
	 * @return die entschlüsselten Daten
	 *
	 * @throws AESException   falls die Daten kein gültiges Base64 sind oder ein Fehler beim Entschlüsseln auftritt
	 */
	public byte[] decryptBase64(final String input) throws AESException {
		return decrypt(AES.decodeBase64(input));
	}

}
