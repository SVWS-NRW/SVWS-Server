package de.svws_nrw.service.statistik;

import java.util.Base64;

import com.fasterxml.jackson.annotation.JsonProperty;
import de.svws_nrw.base.compression.CompressionException;
import de.svws_nrw.data.JSONMapper;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.ws.rs.core.Response.Status;

/**
 * Die komprimierten Statistikdaten innerhalb der Payload eines {@link StatistikabgabeDokument}.
 *
 * @param base64GzipInhalt   das mit GZip komprimierte und Base64-kodierte JSON (UTF-8) der Statistikdaten
 */
public record StatistikabgabePayload(@JsonProperty("base64_gzip_inhalt") String base64GzipInhalt) {

	private static final String ERROR_MESSAGE_COMPRESSION = "Die Statistikdaten konnten nicht komprimiert werden.";

	/**
	 * Wandelt die Statistikdaten in JSON um, komprimiert dieses mit GZip und kodiert das Ergebnis mit Base64 ohne Zeilenumbrüche.
	 *
	 * @param payload   die unkomprimierten Statistikdaten
	 *
	 * @return die komprimierten Statistikdaten
	 */
	public static StatistikabgabePayload compress(final Object payload) {
		try {
			final var compressed = JSONMapper.gzipByteArrayFromObject(payload);
			return new StatistikabgabePayload(Base64.getEncoder().encodeToString(compressed));
		} catch (final CompressionException e) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e, ERROR_MESSAGE_COMPRESSION);
		}
	}

}
