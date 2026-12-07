package de.svws_nrw.db.session;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Die Id einer Session. Der Wert besteht aus 32 zufälligen Bytes, die Base64url-kodiert
 * (ohne Padding) als 43 Zeichen dargestellt werden. Der Wert ist ein Geheimnis und wird
 * daher nie in {@link #toString()} ausgegeben; für Logs dient {@link #fingerprint()}.
 *
 * @param value   der geheime Wert der Id
 */
public record SessionId(String value) {

	/** Der Zufallsgenerator zur Erzeugung neuer Ids */
	private static final SecureRandom RANDOM = new SecureRandom();

	/** Das Muster, dem ein gültiger Wert entsprechen muss */
	private static final Pattern FORMAT = Pattern.compile("[A-Za-z0-9_-]{43}");

	/** Die Anzahl der Zufallsbytes einer neuen Id */
	private static final int BYTES = 32;

	/**
	 * Erzeugt eine neue, kryptografisch zufällige Session-Id.
	 *
	 * @return die neue Session-Id
	 */
	public static SessionId generate() {
		final byte[] bytes = new byte[BYTES];
		RANDOM.nextBytes(bytes);
		return new SessionId(Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
	}

	/**
	 * Versucht, aus einem Text (z.B. dem Wert eines Cookies) eine Session-Id zu erzeugen.
	 *
	 * @param text   der Text, kann null sein
	 *
	 * @return die Session-Id, falls der Text das erwartete Format hat, sonst ein leeres Optional
	 */
	public static Optional<SessionId> parse(final String text) {
		if ((text == null) || !FORMAT.matcher(text).matches()) {
			return Optional.empty();
		}
		return Optional.of(new SessionId(text));
	}

	/**
	 * Liefert einen kurzen Fingerprint (die ersten 8 Hex-Zeichen von SHA-256 über den Wert),
	 * der zum Korrelieren in Logs genutzt werden kann, ohne den Wert preiszugeben.
	 *
	 * @return der Fingerprint
	 */
	public String fingerprint() {
		try {
			final byte[] hash = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(hash, 0, 4);
		} catch (final NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-256 ist nicht verfügbar", e);
		}
	}

	@Override
	public String toString() {
		return "SessionId[" + fingerprint() + "]";
	}

}
