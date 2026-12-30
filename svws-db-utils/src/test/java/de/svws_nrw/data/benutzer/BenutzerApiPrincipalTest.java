package de.svws_nrw.data.benutzer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;

import de.svws_nrw.base.crypto.AESCBC;
import de.svws_nrw.config.SVWSKonfiguration;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.DBConfig;
import de.svws_nrw.db.DBDriver;
import de.svws_nrw.db.DBException;
import de.svws_nrw.db.PersistenceUnits;
import de.svws_nrw.db.login.LoginCache;
import de.svws_nrw.db.login.LoginCacheEntry;
import de.svws_nrw.db.login.LoginCacheHit;
import de.svws_nrw.db.login.UserPermissions;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für die Anbindung des Anmelde-Caches an die Anmeldung in
 * {@link BenutzerApiPrincipal#authenticate(Benutzer, String, DBConfig, byte[], LoginCache)}: wann der Cache genutzt
 * wird, was bei einem Treffer übernommen wird und wann womit eingetragen wird. Die Prüfung des Kennworts gegen die
 * Datenbank wird dabei gemockt.
 */
@DisplayName("BenutzerApiPrincipal: Anmeldung mit Anmelde-Cache")
class BenutzerApiPrincipalTest {

	private static final String PASSWORD = "geheim";
	private static final String HASH = "$2a$10$hash";
	private static final byte[] CREDENTIALS = ("lehrer:" + PASSWORD).getBytes(StandardCharsets.UTF_8);
	private static final long ID_USER = 42L;
	private static final long ID_LEHRER = 7L;
	private static final UserPermissions PERMISSIONS = new UserPermissions(true, Set.of(11L));

	private MockedStatic<DBBenutzerUtils> dbBenutzerUtils;
	private Benutzer user;
	private DBConfig config;
	private LoginCache loginCache;
	private AESCBC aes;

	@BeforeEach
	void setup() {
		dbBenutzerUtils = mockStatic(DBBenutzerUtils.class);
		user = mock(Benutzer.class);
		config = mock(DBConfig.class);
		loginCache = mock(LoginCache.class);
		aes = mock(AESCBC.class);
		when(config.useDBLogin()).thenReturn(false);
	}

	@AfterEach
	void tearDown() {
		dbBenutzerUtils.close();
	}

	private void stubValidPassword() {
		dbBenutzerUtils.when(() -> DBBenutzerUtils.pruefePasswort(user, PASSWORD)).thenReturn(new DBBenutzerUtils.PasswordCheck("Lehrer", HASH, PERMISSIONS));
		when(user.getId()).thenReturn(ID_USER);
		when(user.getUsername()).thenReturn("Lehrer");
		when(user.getAES()).thenReturn(aes);
	}

	private void stubInvalidPassword() {
		dbBenutzerUtils.when(() -> DBBenutzerUtils.pruefePasswort(user, PASSWORD)).thenReturn(null);
	}

	private void verifyPasswordNeverChecked() {
		dbBenutzerUtils.verify(() -> DBBenutzerUtils.pruefePasswort(any(), any()), never());
	}

	@Test
	@DisplayName("Ein Treffer übernimmt Benutzerstand und Schlüssel, das Kennwort wird nicht geprüft")
	void authenticate_appliesCachedLoginWithoutPasswordCheck_whenCacheHit() throws DBException {
		when(loginCache.check(config, CREDENTIALS)).thenReturn(Optional.of(new LoginCacheHit(ID_USER, "Lehrer", ID_LEHRER, UserPermissions.NONE, aes)));

		assertThat(BenutzerApiPrincipal.authenticate(user, PASSWORD, config, CREDENTIALS, loginCache)).isPresent();

		verify(user).setUsername("Lehrer");
		verify(user).setId(ID_USER);
		verify(user).setIdLehrer(ID_LEHRER);
		verify(user).setAES(aes);
		verify(user, never()).setAES();
		verify(loginCache, never()).put(any(), any(), any());
		verifyPasswordNeverChecked();
	}

	@Test
	@DisplayName("Ein Treffer liefert die aktuellen Berechtigungen aus dem Cache-Abgleich")
	void authenticate_returnsPermissionsOfHit_whenCacheHit() throws DBException {
		when(loginCache.check(config, CREDENTIALS)).thenReturn(Optional.of(new LoginCacheHit(ID_USER, "Admin", null, PERMISSIONS, aes)));

		assertThat(BenutzerApiPrincipal.authenticate(user, PASSWORD, config, CREDENTIALS, loginCache)).contains(PERMISSIONS);
	}

	@Test
	@DisplayName("Eine Prüfung des Kennworts liefert die Berechtigungen aus der Prüfung")
	void authenticate_returnsPermissionsOfPasswordCheck_whenCacheMiss() throws DBException {
		when(loginCache.check(config, CREDENTIALS)).thenReturn(Optional.empty());
		stubValidPassword();

		assertThat(BenutzerApiPrincipal.authenticate(user, PASSWORD, config, CREDENTIALS, loginCache)).contains(PERMISSIONS);
	}

	@Test
	@DisplayName("Kein Treffer und gültiges Kennwort legen einen Eintrag mit dem geprüften Hash an")
	void authenticate_putsEntryWithVerifiedHash_whenCacheMissAndPasswordValid() throws DBException {
		when(loginCache.check(config, CREDENTIALS)).thenReturn(Optional.empty());
		stubValidPassword();

		assertThat(BenutzerApiPrincipal.authenticate(user, PASSWORD, config, CREDENTIALS, loginCache)).isPresent();

		verify(user).setUsername("Lehrer");
		verify(user).setAES();
		final var expectedEntry = new LoginCacheEntry(ID_USER, "Lehrer", aes, HASH);
		verify(loginCache).put(config, CREDENTIALS, expectedEntry);
	}

	@Test
	@DisplayName("Ein ungültiges Kennwort legt keinen Eintrag an")
	void authenticate_putsNoEntry_whenPasswordInvalid() throws DBException {
		when(loginCache.check(config, CREDENTIALS)).thenReturn(Optional.empty());
		stubInvalidPassword();

		assertThat(BenutzerApiPrincipal.authenticate(user, PASSWORD, config, CREDENTIALS, loginCache)).isEmpty();

		verify(user, never()).setAES();
		verify(loginCache, never()).put(any(), any(), any());
	}

	@Test
	@DisplayName("Ein Datenbank-Login umgeht den Cache")
	void authenticate_bypassesCache_whenDbLogin() throws DBException {
		when(config.useDBLogin()).thenReturn(true);
		stubValidPassword();

		assertThat(BenutzerApiPrincipal.authenticate(user, PASSWORD, config, CREDENTIALS, loginCache)).isPresent();

		verifyNoInteractions(loginCache);
	}

	@Test
	@DisplayName("Fehlende Zugangsdaten umgehen den Cache")
	void authenticate_bypassesCache_whenCredentialsMissing() throws DBException {
		stubValidPassword();

		assertThat(BenutzerApiPrincipal.authenticate(user, PASSWORD, config, new byte[0], loginCache)).isPresent();
		assertThat(BenutzerApiPrincipal.authenticate(user, PASSWORD, config, null, loginCache)).isPresent();

		verifyNoInteractions(loginCache);
	}

	@Test
	@DisplayName("Ohne Anmelde-Cache wird nur das Kennwort geprüft")
	void authenticate_checksPasswordOnly_whenNoCacheGiven() throws DBException {
		stubValidPassword();
		assertThat(BenutzerApiPrincipal.authenticate(user, PASSWORD, config, CREDENTIALS, null)).isPresent();

		stubInvalidPassword();
		assertThat(BenutzerApiPrincipal.authenticate(user, PASSWORD, config, CREDENTIALS, null)).isEmpty();
	}

	@ParameterizedTest
	@ValueSource(strings = { "a=b", "a?b", "a;b" })
	@DisplayName("Ein ungültiger Schema-Name im Pfad der privilegierten API führt zu einer abgelehnten Anmeldung")
	void login_privilegedWithInvalidSchemaName_returnsNull(final String schema) throws ApiOperationException {
		final SVWSKonfiguration svwsConfig = mock(SVWSKonfiguration.class);
		when(svwsConfig.getRootDBConfig(any(), any()))
				.thenReturn(new DBConfig(PersistenceUnits.SVWS_ROOT, DBDriver.MARIA_DB, "localhost", "mysql", true, "root", PASSWORD, false, false));
		try (MockedStatic<SVWSKonfiguration> config = mockStatic(SVWSKonfiguration.class)) {
			config.when(SVWSKonfiguration::get).thenReturn(svwsConfig);
			assertThat(BenutzerApiPrincipal.login("root", PASSWORD, "/api/schema/export/" + schema + "/sqlite", null, null)).isNull();
		}
	}

	@Test
	@DisplayName("Der Pfad /api/external ohne Schema wird als unbekanntes Schema abgelehnt")
	void login_externalWithoutSchema_throwsForbidden() {
		try (MockedStatic<SVWSKonfiguration> config = mockStatic(SVWSKonfiguration.class)) {
			config.when(SVWSKonfiguration::get).thenReturn(mock(SVWSKonfiguration.class));
			assertThatThrownBy(() -> BenutzerApiPrincipal.login("Admin", PASSWORD, "/api/external", null, null))
					.isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e.getStatus()).isEqualTo(Status.FORBIDDEN));
		}
	}

}
