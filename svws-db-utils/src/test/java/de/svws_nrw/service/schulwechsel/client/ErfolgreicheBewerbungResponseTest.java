package de.svws_nrw.service.schulwechsel.client;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests für das Einlesen von {@link ErfolgreicheBewerbungResponse}. Der {@link ObjectMapper} ist wie im
 * {@code OAuthHttpClientImpl} konfiguriert, und gelesen wird wie im {@link ErfolgreicheBewerbungenClient} als Array.
 * <p>
 * Die Beispiele haben das Format einer echten Antwort von schulbewerbung.de: {@code createdAt} ohne Zeitzone und mit sieben
 * Nachkommastellen. Die IDs sind erfunden.
 */
@DisplayName("Diese Klasse testet das Einlesen der Klasse ErfolgreicheBewerbungResponse")
class ErfolgreicheBewerbungResponseTest {

	private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

	@Test
	@DisplayName("Einlesen | Erfolg - Antwort im Format von schulbewerbung.de (ohne Zeitzone, sieben Nachkommastellen)")
	void read_serverFormat_isParsed() throws JsonProcessingException {
		final var json = """
				[
				  {"schulkindId": "00000000-0000-4000-8000-000000000001", "createdAt": "2025-09-01T12:18:38.2624407", "bewerbungsstatus": "Aufgenommen"},
				  {"schulkindId": "00000000-0000-4000-8000-000000000002", "createdAt": "2025-08-21T10:33:10.0279793", "bewerbungsstatus": "Aufgenommen"}
				]
				""";

		final var result = objectMapper.readValue(json, ErfolgreicheBewerbungResponse[].class);

		assertThat(result).hasSize(2);
		assertThat(result[0].schulkindId()).isEqualTo("00000000-0000-4000-8000-000000000001");
		assertThat(result[0].createdAt()).isEqualTo(LocalDateTime.of(2025, 9, 1, 12, 18, 38, 262_440_700));
		assertThat(result[0].bewerbungsstatus()).isEqualTo("Aufgenommen");
		assertThat(result[1].createdAt()).isEqualTo(LocalDateTime.of(2025, 8, 21, 10, 33, 10, 27_979_300));
	}

	@Test
	@DisplayName("Einlesen | Erfolg - Zeitpunkt ohne Nachkommastellen wird gelesen")
	void read_createdAtWithoutFraction_isParsed() throws JsonProcessingException {
		final var json = "[{\"schulkindId\":\"schulkind-A\",\"createdAt\":\"2026-11-19T10:00:00\",\"bewerbungsstatus\":\"neu\"}]";

		final var result = objectMapper.readValue(json, ErfolgreicheBewerbungResponse[].class);

		assertThat(result[0].createdAt()).isEqualTo(LocalDateTime.of(2026, 11, 19, 10, 0, 0));
	}

}
