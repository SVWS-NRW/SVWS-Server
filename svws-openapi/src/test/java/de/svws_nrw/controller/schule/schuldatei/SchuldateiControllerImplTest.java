package de.svws_nrw.controller.schule.schuldatei;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.api.utils.FramedPayload;
import de.svws_nrw.api.utils.FramedStreamParser;
import de.svws_nrw.core.data.schule.SchuldateiInfo;
import de.svws_nrw.core.data.schule.SchuldateiTeilstandort;
import de.svws_nrw.core.data.schule.SchulenKatalogEintrag;
import de.svws_nrw.core.data.schule.SchuldateiUploadMetadata;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.schule.schuldatei.SchuldateiService;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für den {@link SchuldateiControllerImpl}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SchuldateiControllerImpl")
class SchuldateiControllerImplTest {

	private static final String TIMESTAMP = "2026-11-26 19:36:29.000";

	@Mock
	private SchuldateiService service;

	private SchuldateiControllerImpl controller() {
		return new SchuldateiControllerImpl(service);
	}

	private static SchuldateiInfo anInfo() {
		final SchuldateiInfo info = new SchuldateiInfo();
		info.timestamp = TIMESTAMP;
		return info;
	}

	private static void assertOkWith(final Response response, final SchuldateiInfo info) {
		assertThat(response.getStatus()).isEqualTo(200);
		assertThat(response.getEntity()).isSameAs(info);
	}

	/**
	 * Führt den Upload mit einem gemockten Parser aus, welcher die übergebenen Binärdaten und Metadaten liefert.
	 *
	 * @param binary         die Binärdaten
	 * @param lengthKonten   die Länge der Konten in den Metadaten
	 * @param timestamp      der Abrufzeitpunkt in den Metadaten
	 *
	 * @return die Antwort des Controllers
	 *
	 * @throws IOException   falls die temporäre Datei nicht erstellt werden kann
	 */
	private Response upload(final byte[] binary, final long lengthKonten, final String timestamp) throws IOException {
		final SchuldateiUploadMetadata metadata = new SchuldateiUploadMetadata();
		metadata.timestamp = timestamp;
		metadata.lengthKonten = lengthKonten;
		final Path temp = Files.createTempFile("schuldatei-test", ".json");
		Files.write(temp, binary);
		try (MockedStatic<FramedStreamParser> parser = mockStatic(FramedStreamParser.class);
				InputStream is = new ByteArrayInputStream(new byte[0])) {
			parser.when(() -> FramedStreamParser.parse(any(), any(), eq(is), eq(SchuldateiUploadMetadata.class), anyLong(), any(), any()))
					.thenReturn(new FramedPayload<>(metadata, temp));
			final Response response = controller().upload(is);
			assertThat(temp).doesNotExist();   // die temporäre Datei wird nach dem Upload gelöscht
			return response;
		} finally {
			Files.deleteIfExists(temp);
		}
	}

	@Test
	@DisplayName("getInfo | gibt den Stand mit 200 zurück")
	void getInfo_returnsInfo() {
		final SchuldateiInfo info = anInfo();
		when(service.getInfo()).thenReturn(info);

		assertOkWith(controller().getInfo(), info);
	}

	@Test
	@DisplayName("getKonten | gibt den JSON-Text der Konten mit 200 als JSON zurück")
	void getKonten_returnsJson() {
		when(service.getJsonKonten()).thenReturn("{\"konten\":1}");

		final Response response = controller().getKonten();

		assertThat(response.getStatus()).isEqualTo(200);
		assertThat(response.getEntity()).isEqualTo("{\"konten\":1}");
		assertThat(response.getMediaType().toString()).isEqualTo("application/json");
	}

	@Test
	@DisplayName("getKatalog | gibt den JSON-Text der Kataloge mit 200 als JSON zurück")
	void getKatalog_returnsJson() {
		when(service.getJsonKatalog()).thenReturn("{\"katalog\":1}");

		final Response response = controller().getKatalog();

		assertThat(response.getStatus()).isEqualTo(200);
		assertThat(response.getEntity()).isEqualTo("{\"katalog\":1}");
		assertThat(response.getMediaType().toString()).isEqualTo("application/json");
	}

	@Test
	@DisplayName("getTeilstandorte | gibt die Teilstandorte der Schule mit 200 zurück")
	void getTeilstandorte_returnsList() {
		final List<SchuldateiTeilstandort> teilstandorte = List.of(new SchuldateiTeilstandort());
		when(service.getTeilstandorte("123456", 11L)).thenReturn(teilstandorte);

		final Response response = controller().getTeilstandorte("123456", 11L);

		assertThat(response.getStatus()).isEqualTo(200);
		assertThat(response.getEntity()).isSameAs(teilstandorte);
	}

	@Test
	@DisplayName("getSchule, getSchultraeger, getSchulaufsicht, getBezirksregierung und getMinisterium | geben den JSON-Text der Organisationseinheit mit 200 als JSON zurück")
	void getOrganisationseinheitenDerSchule_returnJson() {
		when(service.getJsonSchule("100012")).thenReturn("{\"a\":1}");
		when(service.getJsonSchultraeger("100012")).thenReturn("{\"b\":2}");
		when(service.getJsonSchulaufsicht("100012")).thenReturn("{\"c\":3}");
		when(service.getJsonBezirksregierung("100012")).thenReturn("{\"d\":4}");
		when(service.getJsonMinisterium()).thenReturn("{\"e\":5}");

		final Map<String, Response> responses = Map.of("a", controller().getSchule("100012"), "b", controller().getSchultraeger("100012"),
				"c", controller().getSchulaufsicht("100012"), "d", controller().getBezirksregierung("100012"), "e", controller().getMinisterium());

		for (final Response response : responses.values()) {
			assertThat(response.getStatus()).isEqualTo(200);
			assertThat(response.getMediaType().toString()).isEqualTo("application/json");
		}
		assertThat(responses.get("a").getEntity()).isEqualTo("{\"a\":1}");
		assertThat(responses.get("b").getEntity()).isEqualTo("{\"b\":2}");
		assertThat(responses.get("c").getEntity()).isEqualTo("{\"c\":3}");
		assertThat(responses.get("d").getEntity()).isEqualTo("{\"d\":4}");
		assertThat(responses.get("e").getEntity()).isEqualTo("{\"e\":5}");
	}

	@Test
	@DisplayName("getOrganisationseinheit | gibt den JSON-Text der Organisationseinheit mit 200 als JSON zurück")
	void getOrganisationseinheit_returnsJson() {
		when(service.getJsonOrganisationseinheit("100000")).thenReturn("{\"schulnummer\":\"100000\"}");

		final Response response = controller().getOrganisationseinheit("100000");

		assertThat(response.getStatus()).isEqualTo(200);
		assertThat(response.getEntity()).isEqualTo("{\"schulnummer\":\"100000\"}");
		assertThat(response.getMediaType().toString()).isEqualTo("application/json");
	}

	@Test
	@DisplayName("getSchulenKatalog | gibt den Schulen-Katalog der Schuldatei mit 200 zurück")
	void getSchulenKatalog_returnsList() {
		final List<SchulenKatalogEintrag> katalog = List.of(new SchulenKatalogEintrag());
		when(service.getSchulenKatalog()).thenReturn(katalog);

		final Response response = controller().getSchulenKatalog();

		assertThat(response.getStatus()).isEqualTo(200);
		assertThat(response.getEntity()).isSameAs(katalog);
	}

	@Test
	@DisplayName("getSchulenKatalog | liefert bei einem Serverfehler der Schuldatei den Katalog aus der CSV-Datei")
	void getSchulenKatalog_fallsBackToCsv() {
		when(service.getSchulenKatalog()).thenThrow(new ApiOperationException(Status.INTERNAL_SERVER_ERROR, "Die Schulen der Schuldatei können nicht gelesen werden."));

		final Response response = controller().getSchulenKatalog();

		assertThat(response.getStatus()).isEqualTo(200);
		assertThat((List<?>) response.getEntity()).hasSizeGreaterThan(5000).first().isInstanceOf(SchulenKatalogEintrag.class);
	}

	@Test
	@DisplayName("getSchulenKatalog | liefert auch bei einem unerwarteten Fehler (z.B. NullPointerException durch fehlerhafte Daten) den Katalog aus der CSV-Datei")
	void getSchulenKatalog_fallsBackToCsvOnRuntimeException() {
		when(service.getSchulenKatalog()).thenThrow(new NullPointerException("fehlerhafte Daten"));

		final Response response = controller().getSchulenKatalog();

		assertThat(response.getStatus()).isEqualTo(200);
		assertThat((List<?>) response.getEntity()).hasSizeGreaterThan(5000).first().isInstanceOf(SchulenKatalogEintrag.class);
	}

	@Test
	@DisplayName("getSchulenKatalog | reicht andere Fehler als Serverfehler weiter")
	void getSchulenKatalog_rethrowsOtherErrors() {
		when(service.getSchulenKatalog()).thenThrow(new ApiOperationException(Status.NOT_FOUND, "nicht gefunden"));

		assertThatThrownBy(() -> controller().getSchulenKatalog())
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.NOT_FOUND);
	}

	@Test
	@DisplayName("fetch | ruft ohne force ab und gibt den neuen Stand mit 200 zurück")
	void fetch_withoutForce() {
		final SchuldateiInfo info = anInfo();
		when(service.fetch(false)).thenReturn(info);

		assertOkWith(controller().fetch(false), info);
	}

	@Test
	@DisplayName("fetch | reicht das force-Flag an den Service weiter")
	void fetch_withForce() {
		when(service.fetch(true)).thenReturn(anInfo());

		controller().fetch(true);

		verify(service).fetch(true);
	}

	@Test
	@DisplayName("upload | trennt die Binärdaten anhand der Länge in Konten und Kataloge (UTF-8) und gibt den neuen Stand mit 200 zurück")
	void upload_splitsBinaryData() throws IOException {
		final byte[] konten = "{\"konten\":\"Müller\"}".getBytes(StandardCharsets.UTF_8);
		final byte[] katalog = "{\"katalog\":1}".getBytes(StandardCharsets.UTF_8);
		final byte[] binary = new byte[konten.length + katalog.length];
		System.arraycopy(konten, 0, binary, 0, konten.length);
		System.arraycopy(katalog, 0, binary, konten.length, katalog.length);
		final SchuldateiInfo info = anInfo();
		when(service.upload("{\"konten\":\"Müller\"}", "{\"katalog\":1}", TIMESTAMP)).thenReturn(info);

		assertOkWith(upload(binary, konten.length, TIMESTAMP), info);
	}

	@Test
	@DisplayName("upload | lehnt eine Länge der Konten ab, die nicht zu den Daten passt, und ruft den Service nicht auf")
	void upload_invalidLength() {
		final byte[] binary = "{\"a\":1}{\"b\":2}".getBytes(StandardCharsets.UTF_8);
		for (final long length : new long[] { 0, -1, binary.length, binary.length + 5 }) {
			assertThatThrownBy(() -> upload(binary, length, TIMESTAMP))
					.isInstanceOf(ApiOperationException.class)
					.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.BAD_REQUEST);
		}
		verify(service, never()).upload(any(), any(), any());
	}

	@Test
	@DisplayName("reset | setzt zurück und gibt den dann geltenden Stand mit 200 zurück")
	void reset_returnsInfo() {
		final SchuldateiInfo info = anInfo();
		when(service.reset()).thenReturn(info);

		assertOkWith(controller().reset(), info);
	}

}
