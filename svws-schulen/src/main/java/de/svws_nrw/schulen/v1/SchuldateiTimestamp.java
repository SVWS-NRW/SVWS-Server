package de.svws_nrw.schulen.v1;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoField;

import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse formatiert und liest die Zeitstempel des Datenstands der Schuldatei
 * ({@link de.svws_nrw.schulen.v1.data.SchuldateiState}). Sie verwendet dasselbe Konzept
 * wie die Zeitstempel des Notenmoduls und von ENM: UTC und das Format
 * "yyyy-MM-dd HH:mm:ss.SSS". Beim Einlesen werden wie dort auch der Trenner T und
 * beliebige Nachkommastellen akzeptiert. Sie wird nicht transpiliert und ist nur für den Server vorgesehen.
 */
public final class SchuldateiTimestamp {

	/** Der Formatter zum Schreiben von Zeitstempeln (UTC) */
	private static final DateTimeFormatter exportFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS").withZone(ZoneOffset.UTC);

	/** Der Formatter zum Einlesen von Zeitstempeln */
	private static final DateTimeFormatter importFormatter = new DateTimeFormatterBuilder()
			.appendPattern("yyyy-MM-dd")
			.optionalStart().appendLiteral('T').optionalEnd()
			.optionalStart().appendLiteral(' ').optionalEnd()
			.appendPattern("HH:mm:ss")
			.appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true)
			.toFormatter();


	/**
	 * Formatiert den Zeitpunkt als UTC-Zeitstempel im Format "yyyy-MM-dd HH:mm:ss.SSS".
	 *
	 * @param instant   der Zeitpunkt
	 *
	 * @return der Zeitstempel als Text
	 */
	public static @NotNull String format(final @NotNull Instant instant) {
		return exportFormatter.format(instant);
	}


	/**
	 * Liest einen UTC-Zeitstempel ein.
	 *
	 * @param timestamp   der Zeitstempel als Text
	 *
	 * @return der Zeitpunkt
	 *
	 * @throws IllegalArgumentException   falls der Text kein gültiger Zeitstempel ist
	 */
	public static @NotNull Instant parse(final @NotNull String timestamp) throws IllegalArgumentException {
		try {
			return LocalDateTime.parse(timestamp, importFormatter).toInstant(ZoneOffset.UTC);
		} catch (final DateTimeParseException e) {
			throw new IllegalArgumentException("Der Zeitstempel '" + timestamp + "' ist ungültig.", e);
		}
	}


	/**
	 * Der Standard-Konstruktor
	 */
	private SchuldateiTimestamp() {
		// dieser private Konstruktur verhindert das Instantiieren dieser Klasse über den Standard-Konstruktor
	}

}
