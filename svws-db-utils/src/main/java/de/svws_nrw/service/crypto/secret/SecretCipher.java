package de.svws_nrw.service.crypto.secret;

import java.nio.charset.StandardCharsets;

import de.svws_nrw.base.crypto.AESGCM;
import de.svws_nrw.base.crypto.AESException;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.ws.rs.core.Response.Status;

/**
 * Ver- und entschlüsselt Secrets mit {@link AESGCM}. Das Ergebnis der
 * Verschlüsselung besteht aus dem Versions-Präfix {@value #PREFIX} und dem Base64-kodierten Inhalt aus Initialisierungsvektor (IV), Chiffrat und
 * Authentifizierungs-Tag. Das Präfix kennzeichnet das Verfahren, so dass Secrets in einem anderen Format
 * (z. B. AES-CBC) eindeutig erkannt und abgelehnt werden. Manipulierte Chiffrate werden über den
 * Authentifizierungs-Tag erkannt und führen zu einem Fehler.
 * Beim Ver- und Entschlüsseln werden ein Verwendungszweck und ein Kontext (z. B. Domäne und Client-ID) angegeben, die
 * zusammen mit dem Präfix als Associated Data (AAD) in den Tag eingehen (siehe {@link AESGCM}). Ein Secret lässt sich
 * daher nur für denselben Zweck im selben Kontext entschlüsseln und kann nicht unbemerkt in einen anderen Datensatz
 * kopiert werden.
 * Den Schlüssel liefert ein {@link SecretKeyProvider}; diese Klasse greift selbst nicht auf Dateien zu.
 */
public final class SecretCipher {

	/** Das Versions-Präfix verschlüsselter Secrets */
	static final String PREFIX = "gcm1:";

	private static final String FEHLER_VERSCHLUESSELN = "Das Secret konnte nicht verschlüsselt werden.";
	private static final String FEHLER_ENTSCHLUESSELN = "Das Secret konnte nicht entschlüsselt werden. Die Zugangsdaten müssen neu hinterlegt werden.";

	private final SecretKeyProvider keyProvider;


	/**
	 * Erstellt einen neuen Cipher.
	 *
	 * @param keyProvider   der Provider für den symmetrischen Schlüssel, Singleton per Factory
	 */
	public SecretCipher(final SecretKeyProvider keyProvider) {
		this.keyProvider = keyProvider;
	}

	/**
	 * Verschlüsselt das übergebene Secret.
	 *
	 * @param plain     das Secret im Klartext
	 * @param purpose   der Verwendungszweck des Secrets (beim Entschlüsseln erneut anzugeben)
	 * @param context   die Bestandteile des Kontexts, an den das Secret gebunden wird (beim Entschlüsseln erneut anzugeben)
	 *
	 * @return das verschlüsselte Secret mit Versions-Präfix (IV, Chiffrat und Tag Base64-kodiert)
	 *
	 * @throws ApiOperationException      (500) falls das Secret nicht verschlüsselt werden kann
	 * @throws IllegalArgumentException   falls der Verwendungszweck oder ein Bestandteil des Kontexts null oder leer ist
	 */
	public String encrypt(final String plain, final String purpose, final String... context) {
		final String[] aad = createAAD(context);
		try {
			return PREFIX + createAES().encryptBase64(plain.getBytes(StandardCharsets.UTF_8), purpose, aad);
		} catch (final AESException e) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e, FEHLER_VERSCHLUESSELN);
		}
	}

	/**
	 * Entschlüsselt das übergebene Secret.
	 *
	 * @param encrypted   das verschlüsselte Secret mit Versions-Präfix (IV, Chiffrat und Tag Base64-kodiert)
	 * @param purpose     der Verwendungszweck, der beim Verschlüsseln angegeben wurde
	 * @param context     die Bestandteile des Kontexts, die beim Verschlüsseln angegeben wurden
	 *
	 * @return das Secret im Klartext
	 *
	 * @throws ApiOperationException      (500) falls das Secret ein unbekanntes Format hat, manipuliert wurde, zu
	 *                                    einem anderen Kontext gehört oder nicht entschlüsselt werden kann
	 * @throws IllegalArgumentException   falls der Verwendungszweck oder ein Bestandteil des Kontexts null oder leer ist
	 */
	public String decrypt(final String encrypted, final String purpose, final String... context) {
		final String[] aad = createAAD(context);
		if (!encrypted.startsWith(PREFIX)) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, FEHLER_ENTSCHLUESSELN);
		}
		final var aes = createAES();
		try {
			return new String(aes.decryptBase64(encrypted.substring(PREFIX.length()), purpose, aad), StandardCharsets.UTF_8);
		} catch (final AESException e) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e, FEHLER_ENTSCHLUESSELN);
		}
	}

	/**
	 * Gibt die Bestandteile der Associated Data (AAD) nach dem Verwendungszweck zurück: das Versions-Präfix und
	 * die Bestandteile des Kontexts. Geprüft und kodiert werden sie von {@link AESGCM}.
	 *
	 * @param context   die Bestandteile des Kontexts
	 *
	 * @return die Bestandteile der AAD
	 *
	 * @throws IllegalArgumentException   falls kein Kontext übergeben wurde
	 */
	private static String[] createAAD(final String... context) {
		if (context == null) {
			throw new IllegalArgumentException("Für das Secret muss ein Kontext angegeben werden.");
		}
		final String[] aad = new String[context.length + 1];
		aad[0] = PREFIX;
		System.arraycopy(context, 0, aad, 1, context.length);
		return aad;
	}

	private AESGCM createAES() {
		return new AESGCM(keyProvider.getKey());
	}

}
