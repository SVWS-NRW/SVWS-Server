package de.svws_nrw.db.login;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Berechnet aus den Zugangsdaten eines Requests (den Bytes des Basic-Authentication-Headers) einen Schlüssel
 * für den Anmelde-Cache. Verwendet wird ein HMAC mit SHA-256 und einem zufälligen Schlüssel, der nur im
 * Hauptspeicher existiert und bei jeder Instanz (also bei jedem Serverstart) neu erzeugt wird. Der berechnete
 * Schlüssel lässt daher keine Rückschlüsse auf die Zugangsdaten zu und ist nach einem Neustart ungültig.
 */
public final class CredentialKeyGenerator {

	/** Der verwendete HMAC-Algorithmus */
	private static final String ALGORITHM = "HmacSHA256";

	/** Die Länge des zufälligen HMAC-Schlüssels in Bytes */
	private static final int KEY_LENGTH = 32;

	/** Der zufällige HMAC-Schlüssel dieser Instanz */
	private final SecretKeySpec hmacKey;


	/**
	 * Erzeugt eine neue Instanz mit einem neuen zufälligen HMAC-Schlüssel.
	 */
	public CredentialKeyGenerator() {
		final byte[] zufall = new byte[KEY_LENGTH];
		new SecureRandom().nextBytes(zufall);
		this.hmacKey = new SecretKeySpec(zufall, ALGORITHM);
	}


	/**
	 * Berechnet den Schlüssel zu den übergebenen Zugangsdaten.
	 *
	 * @param credentials   die Bytes der Zugangsdaten
	 *
	 * @return der Schlüssel als Base64url ohne Padding oder null, falls keine Zugangsdaten übergeben wurden
	 */
	public String compute(final byte[] credentials) {
		if ((credentials == null) || (credentials.length == 0)) {
			return null;
		}
		try {
			final Mac mac = Mac.getInstance(ALGORITHM);
			mac.init(hmacKey);
			return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(credentials));
		} catch (final NoSuchAlgorithmException | InvalidKeyException e) {
			throw new IllegalStateException("Der HMAC für den Anmelde-Cache kann nicht berechnet werden.", e);
		}
	}

}
