package de.svws_nrw.db.login;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.base.crypto.AESCBC;
import de.svws_nrw.db.DBConfig;
import de.svws_nrw.db.DBDriver;
import de.svws_nrw.db.DBException;
import de.svws_nrw.db.PersistenceUnits;
import de.svws_nrw.db.session.InMemorySessionStore;

/**
 * Tests für {@link LoginCache}. Der Stand der Benutzer in der Datenbank wird über eine
 * gestubbte {@link UserStateSource} vorgegeben.
 */
@DisplayName("LoginCache")
class LoginCacheTest {

	/** Eine manuell vorstellbare Uhr für die Tests */
	private static final class MutableClock extends Clock {

		private volatile Instant now = Instant.parse("2026-01-01T06:30:00Z");

		void advance(final Duration d) {
			now = now.plus(d);
		}

		@Override
		public ZoneId getZone() {
			return ZoneOffset.UTC;
		}

		@Override
		public Clock withZone(final ZoneId zone) {
			return this;
		}

		@Override
		public Instant instant() {
			return now;
		}

	}

	private static final DBConfig SCHEMA_A = config("SchemaA");
	private static final DBConfig SCHEMA_B = config("SchemaB");
	private static final byte[] CREDENTIALS = "lehrer:geheim".getBytes(StandardCharsets.UTF_8);
	private static final long ID = 42;
	private static final String HASH = "$2a$10$abcdefghijklmnopqrstuv";
	private static final AESCBC AES_KEY = new AESCBC(new SecretKeySpec(new byte[32], "AES"));

	private MutableClock clock;
	private InMemorySessionStore<LoginCacheEntry> store;
	private Map<Long, UserState> database;
	private int queryCount;
	private boolean dbError;
	private LoginCache cache;

	private static DBConfig config(final String schema) {
		return new DBConfig(PersistenceUnits.SVWS_DB, DBDriver.MARIA_DB, "localhost", schema, false, "user", "pw", false, false);
	}

	@BeforeEach
	void setup() {
		clock = new MutableClock();
		store = new InMemorySessionStore<>(LoginCache.POLICY, clock);
		database = new HashMap<>();
		database.put(ID, new UserState("Lehrer", HASH, 7L, UserPermissions.NONE));
		queryCount = 0;
		dbError = false;
		final UserStateSource source = (config, idUser) -> {
			queryCount++;
			if (dbError) {
				throw new DBException("Datenbank nicht erreichbar");
			}
			return Optional.ofNullable(database.get(idUser));
		};
		cache = new LoginCache(store, new CredentialKeyGenerator(), source);
	}

	private void put() {
		cache.put(SCHEMA_A, CREDENTIALS, new LoginCacheEntry(ID, "Lehrer", AES_KEY, HASH));
	}

	@Test
	@DisplayName("(1) Gleiche Zugangsdaten bei unverändertem Benutzer, Namen und Hash ergeben einen Treffer")
	void check_returnsHit_whenCredentialsAndUserUnchanged() throws DBException {
		put();
		final LoginCacheHit hit = cache.check(SCHEMA_A, CREDENTIALS.clone()).orElseThrow();
		assertEquals(ID, hit.idUser());
		assertEquals("Lehrer", hit.username());
		assertSame(AES_KEY, hit.aes());
		assertEquals(1, queryCount);
	}

	@Test
	@DisplayName("Admin-Eigenschaft und Kompetenzen werden bei jedem Treffer frisch aus der Datenbank übernommen")
	void check_returnsCurrentPermissions_whenHit() throws DBException {
		put();
		assertEquals(UserPermissions.NONE, cache.check(SCHEMA_A, CREDENTIALS).orElseThrow().permissions());
		final UserPermissions permissions = new UserPermissions(true, Set.of(11L, 12L));
		database.put(ID, new UserState("Lehrer", HASH, 7L, permissions));
		assertEquals(permissions, cache.check(SCHEMA_A, CREDENTIALS).orElseThrow().permissions());
	}

	@Test
	@DisplayName("Die Lehrer-ID wird bei jedem Treffer frisch aus der Datenbank übernommen")
	void check_returnsCurrentIdLehrer_whenHit() throws DBException {
		put();
		assertEquals(7L, cache.check(SCHEMA_A, CREDENTIALS).orElseThrow().idLehrer());
		database.put(ID, new UserState("Lehrer", HASH, 8L, UserPermissions.NONE));
		assertEquals(8L, cache.check(SCHEMA_A, CREDENTIALS).orElseThrow().idLehrer());
		database.put(ID, new UserState("Lehrer", HASH, null, UserPermissions.NONE));
		assertNull(cache.check(SCHEMA_A, CREDENTIALS).orElseThrow().idLehrer());
	}

	@Test
	@DisplayName("(2) Andere Zugangsdaten (falsches Passwort) ergeben keinen Treffer, der Eintrag bleibt")
	void check_returnsNoHitAndKeepsEntry_whenCredentialsDiffer() throws DBException {
		put();
		assertTrue(cache.check(SCHEMA_A, "lehrer:falsch".getBytes(StandardCharsets.UTF_8)).isEmpty());
		assertEquals(0, queryCount);
		assertTrue(cache.check(SCHEMA_A, CREDENTIALS).isPresent());
	}

	@Test
	@DisplayName("(3) Geänderter Passwort-Hash in der Datenbank: kein Treffer, der Eintrag wird entfernt")
	void check_removesEntry_whenPasswordHashChanged() throws DBException {
		put();
		database.put(ID, new UserState("Lehrer", "$2a$10$anderer", 7L, UserPermissions.NONE));
		assertTrue(cache.check(SCHEMA_A, CREDENTIALS).isEmpty());
		assertEquals(0, store.size());
	}

	@Test
	@DisplayName("(4) Benutzer nicht mehr in der Datenbank: kein Treffer, der Eintrag wird entfernt")
	void check_removesEntry_whenUserMissing() throws DBException {
		put();
		database.remove(ID);
		assertTrue(cache.check(SCHEMA_A, CREDENTIALS).isEmpty());
		assertEquals(0, store.size());
	}

	@Test
	@DisplayName("(5) Geänderter Name in der Datenbank, auch nur in der Schreibweise: kein Treffer, der Eintrag wird entfernt")
	void check_removesEntry_whenUsernameChanged() throws DBException {
		put();
		database.put(ID, new UserState("lehrer", HASH, 7L, UserPermissions.NONE));
		assertTrue(cache.check(SCHEMA_A, CREDENTIALS).isEmpty());
		assertEquals(0, store.size());
	}

	@Test
	@DisplayName("(6) Benutzer ohne Passwort-Hash trifft, ein später gesetztes Passwort entfernt den Eintrag")
	void check_returnsHitUntilPasswordSet_whenUserHasNoHash() throws DBException {
		database.put(ID, new UserState("Admin", null, null, UserPermissions.NONE));
		final byte[] credentials = "Admin:".getBytes(StandardCharsets.UTF_8);
		cache.put(SCHEMA_A, credentials, new LoginCacheEntry(ID, "Admin", AES_KEY, null));
		assertTrue(cache.check(SCHEMA_A, credentials).isPresent());
		database.put(ID, new UserState("Admin", HASH, null, UserPermissions.NONE));
		assertTrue(cache.check(SCHEMA_A, credentials).isEmpty());
		assertEquals(0, store.size());
	}

	@Test
	@DisplayName("(7) Gleiche Zugangsdaten in einem anderen Schema ergeben keinen Treffer")
	void check_returnsNoHit_whenSchemaDiffers() throws DBException {
		put();
		assertTrue(cache.check(SCHEMA_B, CREDENTIALS).isEmpty());
		assertTrue(cache.check(SCHEMA_A, CREDENTIALS).isPresent());
	}

	@Test
	@DisplayName("(8) Ein Datenbankfehler bei der Prüfung wird weitergegeben, der Eintrag bleibt")
	void check_throwsAndKeepsEntry_whenDatabaseFails() throws DBException {
		put();
		dbError = true;
		assertThrows(DBException.class, () -> cache.check(SCHEMA_A, CREDENTIALS));
		dbError = false;
		assertTrue(cache.check(SCHEMA_A, CREDENTIALS).isPresent());
	}

	@Test
	@DisplayName("(9) Nach 30 Minuten ohne Zugriff gibt es keinen Treffer mehr")
	void check_returnsNoHit_whenIdleTimeoutExceeded() throws DBException {
		put();
		clock.advance(Duration.ofMinutes(29));
		assertTrue(cache.check(SCHEMA_A, CREDENTIALS).isPresent());
		clock.advance(Duration.ofMinutes(30));
		assertTrue(cache.check(SCHEMA_A, CREDENTIALS).isEmpty());
	}

	@Test
	@DisplayName("(9) Auch bei regelmäßigen Zugriffen gibt es nach 16 Stunden keinen Treffer mehr")
	void check_returnsNoHit_whenAbsoluteTimeoutExceeded() throws DBException {
		put();
		for (int i = 0; i < 47; i++) { // bis 15 h 40 min in 20-Minuten-Schritten
			clock.advance(Duration.ofMinutes(20));
			assertTrue(cache.check(SCHEMA_A, CREDENTIALS).isPresent());
		}
		clock.advance(Duration.ofMinutes(20));
		assertTrue(cache.check(SCHEMA_A, CREDENTIALS).isEmpty());
	}

	@Test
	@DisplayName("(11) Leere oder fehlende Zugangsdaten werden nie eingetragen und ergeben nie einen Treffer")
	void put_storesNothing_whenCredentialsEmptyOrMissing() throws DBException {
		cache.put(SCHEMA_A, null, new LoginCacheEntry(ID, "Lehrer", AES_KEY, HASH));
		cache.put(SCHEMA_A, new byte[0], new LoginCacheEntry(ID, "Lehrer", AES_KEY, HASH));
		assertEquals(0, store.size());
		assertTrue(cache.check(SCHEMA_A, null).isEmpty());
		assertTrue(cache.check(SCHEMA_A, new byte[0]).isEmpty());
		assertEquals(0, queryCount);
	}

	@Test
	@DisplayName("Ein erneutes Eintragen mit denselben Zugangsdaten ersetzt den Eintrag")
	void put_replacesEntry_whenSameCredentials() throws DBException {
		put();
		cache.put(SCHEMA_A, CREDENTIALS, new LoginCacheEntry(ID, "Lehrer", AES_KEY, HASH));
		assertEquals(1, store.size());
		assertTrue(cache.check(SCHEMA_A, CREDENTIALS).isPresent());
	}

	@Test
	@DisplayName("Andere Zugangsdaten desselben Benutzers ergeben einen weiteren Eintrag, beide treffen bei unverändertem Hash")
	void put_addsSecondEntry_whenOtherCredentialsOfSameUser() throws DBException {
		put();
		final byte[] newCredentials = "LEHRER:geheim".getBytes(StandardCharsets.UTF_8);
		cache.put(SCHEMA_A, newCredentials, new LoginCacheEntry(ID, "Lehrer", AES_KEY, HASH));
		assertEquals(2, store.size());
		assertTrue(cache.check(SCHEMA_A, CREDENTIALS).isPresent());
		assertTrue(cache.check(SCHEMA_A, newCredentials).isPresent());
	}

	@Test
	@DisplayName("Nach einem Passwortwechsel trifft der Eintrag mit den alten Zugangsdaten nicht mehr und wird entfernt")
	void check_removesOldEntry_whenPasswordChanged() throws DBException {
		put();
		final byte[] newCredentials = "lehrer:neu".getBytes(StandardCharsets.UTF_8);
		database.put(ID, new UserState("Lehrer", "$2a$10$neuerHash", 7L, UserPermissions.NONE));
		cache.put(SCHEMA_A, newCredentials, new LoginCacheEntry(ID, "Lehrer", AES_KEY, "$2a$10$neuerHash"));
		assertEquals(2, store.size());
		assertTrue(cache.check(SCHEMA_A, CREDENTIALS).isEmpty());
		assertEquals(1, store.size());
		assertTrue(cache.check(SCHEMA_A, newCredentials).isPresent());
	}

	@Test
	@DisplayName("evictExpired entfernt abgelaufene Einträge")
	void evictExpired_removesExpiredEntries() {
		put();
		clock.advance(Duration.ofMinutes(30));
		assertEquals(1, cache.evictExpired());
		assertEquals(0, store.size());
	}

	@Test
	@DisplayName("Die Textdarstellung eines Eintrags enthält weder Hash noch AES-Schlüssel")
	void entryToString_doesNotContainSecrets() {
		final String text = new LoginCacheEntry(ID, "Lehrer", AES_KEY, HASH).toString();
		assertTrue(text.contains("Lehrer"));
		assertFalse(text.contains(HASH));
		assertFalse(text.contains("AESCBC@"));
	}

}
