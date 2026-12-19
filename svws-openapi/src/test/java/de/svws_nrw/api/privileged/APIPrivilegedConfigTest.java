package de.svws_nrw.api.privileged;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.util.function.BiFunction;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;

import de.svws_nrw.config.SVWSKonfiguration;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.db.DBEntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Response;

/**
 * Prüft, dass die Anpassung der SVWS-Konfiguration dem privilegierten Datenbank-Benutzer vorbehalten ist. Die Anmeldung allein
 * genügt nicht, weil sie mit jedem Konto des Datenbankservers möglich ist.
 */
class APIPrivilegedConfigTest {

	private static final String ALIAS = "alias";

	private final APIPrivilegedConfig api = new APIPrivilegedConfig();
	private final HttpServletRequest request = mock(HttpServletRequest.class);
	private final DBEntityManager conn = mock(DBEntityManager.class);

	private MockedStatic<DBBenutzerUtils> dbUtilsMock;
	private MockedStatic<SVWSKonfiguration> konfigurationMock;

	@BeforeEach
	void setUp() {
		dbUtilsMock = mockStatic(DBBenutzerUtils.class, CALLS_REAL_METHODS);
		dbUtilsMock.when(() -> DBBenutzerUtils.getDBConnection(any(), eq(ServerMode.STABLE), eq(BenutzerKompetenz.KEINE))).thenReturn(conn);
		konfigurationMock = mockStatic(SVWSKonfiguration.class);
	}

	@AfterEach
	void tearDown() {
		konfigurationMock.close();
		dbUtilsMock.close();
	}

	private static Stream<Named<BiFunction<APIPrivilegedConfig, HttpServletRequest, Response>>> aenderndeEndpunkte() {
		return Stream.of(
				Named.of("setDefaultSchemaInConfig", (a, r) -> a.setDefaultSchemaInConfig("schema", r)),
				Named.of("unsetDefaultSchemaInConfig", (a, r) -> a.unsetDefaultSchemaInConfig(r)),
				Named.of("removeSchemaFromConfig", (a, r) -> a.removeSchemaFromConfig("schema", r)),
				Named.of("setConfigPrivateKeyCertificateBase64",
						(a, r) -> a.setConfigPrivateKeyCertificateBase64(ALIAS, new PrivateKeyCertificateMultipartBody(), r)),
				Named.of("createConfigPrivateKeySelfSignedCertificate", (a, r) -> a.createConfigPrivateKeySelfSignedCertificate(ALIAS, null, r)));
	}

	@ParameterizedTest
	@MethodSource("aenderndeEndpunkte")
	@DisplayName("Ohne privilegierten Datenbank-Benutzer wird die Konfiguration nicht geändert")
	void testOhnePrivilegVerboten(final BiFunction<APIPrivilegedConfig, HttpServletRequest, Response> endpunkt) {
		when(conn.isPrivilegedDatabaseUser()).thenReturn(false);

		try (Response response = endpunkt.apply(api, request)) {
			assertEquals(Response.Status.FORBIDDEN.getStatusCode(), response.getStatus());
		}
		konfigurationMock.verifyNoInteractions();
	}

	@Test
	@DisplayName("Der privilegierte Datenbank-Benutzer darf Schlüssel und Zertifikat importieren")
	void testImportMitPrivileg() {
		when(conn.isPrivilegedDatabaseUser()).thenReturn(true);
		final PrivateKeyCertificateMultipartBody body = new PrivateKeyCertificateMultipartBody();

		try (Response response = api.setConfigPrivateKeyCertificateBase64(ALIAS, body, request)) {
			assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
		}
		konfigurationMock.verify(() -> SVWSKonfiguration.setPrivateKeyCertificateBase64(ALIAS, body.key, body.certificate));
	}

	@Test
	@DisplayName("Der privilegierte Datenbank-Benutzer darf Schlüssel und Zertifikat erzeugen")
	void testErzeugenMitPrivileg() {
		when(conn.isPrivilegedDatabaseUser()).thenReturn(true);

		try (Response response = api.createConfigPrivateKeySelfSignedCertificate(ALIAS, null, request)) {
			assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
		}
		konfigurationMock.verify(() -> SVWSKonfiguration.createPrivateKeyCertificate(ALIAS, null));
	}

}
