package de.svws_nrw.schulen.v1;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse berechnet die Hashwerte der JSON-Texte der Schuldatei, welche im
 * Datenstand ({@link de.svws_nrw.schulen.v1.data.SchuldateiState}) verwendet werden.
 * Sie wird nicht transpiliert und ist nur für den Server vorgesehen.
 */
public final class SchuldateiHash {

	/**
	 * Berechnet den SHA-256-Hashwert des übergebenen Textes in UTF-8-Kodierung.
	 *
	 * @param text   der Text, z.B. der JSON-Text der Schuldatei
	 *
	 * @return der Hashwert in Hex-Schreibweise (Kleinbuchstaben)
	 */
	public static @NotNull String sha256(final @NotNull String text) {
		try {
			return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
		} catch (final NoSuchAlgorithmException e) {
			// SHA-256 muss von jeder Java-Plattform unterstützt werden
			throw new IllegalStateException("Der Hash-Algorithmus SHA-256 wird nicht unterstützt.", e);
		}
	}


	/**
	 * Der Standard-Konstruktor
	 */
	private SchuldateiHash() {
		// dieser private Konstruktur verhindert das Instantiieren dieser Klasse über den Standard-Konstruktor
	}

}
