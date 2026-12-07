package de.svws_nrw.db.session;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests für {@link InMemorySessionStore} und {@link SessionPolicy}.
 */
@DisplayName("InMemorySessionStore")
class InMemorySessionStoreTest {

	/** Eine manuell vorstellbare Uhr für die Tests */
	private static final class MutableClock extends Clock {

		private volatile Instant now = Instant.parse("2026-01-01T08:00:00Z");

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

	private static final Duration IDLE = Duration.ofMinutes(15);
	private static final Duration ABSOLUTE = Duration.ofHours(8);

	private MutableClock clock;
	private InMemorySessionStore<String> store;

	@BeforeEach
	void setup() {
		clock = new MutableClock();
		store = new InMemorySessionStore<>(new SessionPolicy(IDLE, ABSOLUTE), clock);
	}

	@Test
	@DisplayName("SessionPolicy verlangt positive Zeitspannen")
	void sessionPolicy_rejectsNonPositiveDurations() {
		assertThrows(IllegalArgumentException.class, () -> new SessionPolicy(Duration.ZERO, ABSOLUTE));
		assertThrows(IllegalArgumentException.class, () -> new SessionPolicy(IDLE, Duration.ofSeconds(-1)));
	}

	@Test
	@DisplayName("Eine mit create angelegte Session ist per byId auffindbar")
	void create_returnsSessionFoundById() {
		final Session<String> s = store.create("A", "42", "p");
		final Optional<Session<String>> found = store.byId("A", s.id());
		assertTrue(found.isPresent());
		assertEquals("p", found.get().payload());
		assertEquals("42", found.get().subject());
		assertEquals("A", found.get().scope());
		assertEquals(s.createdAt().plus(ABSOLUTE), found.get().absoluteExpiresAt());
	}

	@Test
	@DisplayName("Jeder Aufruf von create legt eine eigene Session an, auch für dasselbe Subject")
	void create_returnsDifferentSessions_whenCalledTwice() {
		final Session<String> s1 = store.create("A", "42", "p1");
		final Session<String> s2 = store.create("A", "42", "p2");
		assertNotEquals(s1.id(), s2.id());
		assertEquals(2, store.size());
		assertEquals("p1", store.byId("A", s1.id()).orElseThrow().payload());
		assertEquals("p2", store.byId("A", s2.id()).orElseThrow().payload());
	}

	@Test
	@DisplayName("create verlangt Scope und Subject")
	void create_requiresScopeAndSubject() {
		assertThrows(NullPointerException.class, () -> store.create(null, "42", "p"));
		assertThrows(NullPointerException.class, () -> store.create("A", null, "p"));
	}

	@Test
	@DisplayName("byId in anderem Scope liefert nichts")
	void byId_returnsEmpty_whenScopeDiffersOrIdNull() {
		final Session<String> s = store.create("A", "42", "p");
		assertTrue(store.byId("B", s.id()).isEmpty());
		assertTrue(store.byId("A", null).isEmpty());
		assertTrue(store.byId("A", s.id()).isPresent());
	}

	@Test
	@DisplayName("Idle-Ablauf genau an der Grenze")
	void byId_expiresExactlyAtIdleTimeout() {
		final Session<String> s = store.create("A", "42", "p");
		clock.advance(IDLE.minusMillis(1));
		assertTrue(store.byId("A", s.id()).isPresent());
		clock.advance(IDLE);
		assertTrue(store.byId("A", s.id()).isEmpty());
		assertEquals(0, store.size());
	}

	@Test
	@DisplayName("Sliding Idle verlängert nur bis zum absoluten Limit")
	void byId_extendsIdleTimeoutOnlyUntilAbsoluteTimeout() {
		final Session<String> s = store.create("A", "42", "p");
		for (int i = 0; i < 47; i++) { // bis 7 h 50 min
			clock.advance(Duration.ofMinutes(10));
			assertTrue(store.byId("A", s.id()).isPresent());
		}
		clock.advance(Duration.ofMinutes(10)); // 8 h ab Anlage
		assertTrue(store.byId("A", s.id()).isEmpty());
		assertEquals(0, store.size());
	}

	@Test
	@DisplayName("evict entfernt die Session nur im eigenen Scope")
	void evict_removesSessionOnlyInOwnScope() {
		final Session<String> s = store.create("A", "42", "p");
		store.evict("B", s.id());
		assertEquals(1, store.size());
		store.evict("A", s.id());
		assertEquals(0, store.size());
		assertTrue(store.byId("A", s.id()).isEmpty());
	}

	@Test
	@DisplayName("evictWhere entfernt nur passende Sessions und liefert die Anzahl")
	void evictWhere_removesMatchingSessionsAndReturnsCount() {
		final Session<String> a = store.create("A", "1", "keep");
		store.create("A", "2", "drop");
		store.create("A", "3", "drop");
		store.create("B", "4", "drop");
		assertEquals(2, store.evictWhere("A", s -> "drop".equals(s.payload())));
		assertEquals(2, store.size());
		assertTrue(store.byId("A", a.id()).isPresent());
	}

	@Test
	@DisplayName("evictScope entfernt nur den angegebenen Scope")
	void evictScope_removesOnlyGivenScope() {
		store.create("A", "1", "p");
		store.create("A", "2", "p");
		final Session<String> b = store.create("B", "1", "p");
		assertEquals(2, store.evictScope("A"));
		assertEquals(1, store.size());
		assertTrue(store.byId("B", b.id()).isPresent());
	}

	@Test
	@DisplayName("evictExpired entfernt nur abgelaufene Sessions")
	void evictExpired_removesOnlyExpiredSessions() {
		final Session<String> oldSession = store.create("A", "1", "p");
		clock.advance(Duration.ofMinutes(10));
		final Session<String> newSession = store.create("A", "2", "p");
		clock.advance(Duration.ofMinutes(5)); // alt: 15 min -> abgelaufen, neu: 5 min
		assertEquals(1, store.evictExpired());
		assertEquals(1, store.size());
		assertEquals(0, store.evictExpired());
		assertTrue(store.byId("A", oldSession.id()).isEmpty());
		assertTrue(store.byId("A", newSession.id()).isPresent());
	}

	@Test
	@DisplayName("Mit create angelegte Sessions haben keinen Zugangsschlüssel")
	void create_returnsSessionWithoutCredentialKey() {
		final Session<String> s = store.create("A", "42", "p");
		assertNull(s.credentialKey());
		assertTrue(store.byCredentialKey("A", null).isEmpty());
		assertEquals(0, store.credentialKeyCount());
	}

	@Test
	@DisplayName("Eine Session mit Zugangsschlüssel ist per byCredentialKey auffindbar und wird dabei verlängert")
	void byCredentialKey_findsAndExtends() {
		final Session<String> s = store.putForCredentialKey("A", "42", "K1", "p");
		assertEquals("K1", s.credentialKey());
		clock.advance(Duration.ofMinutes(10));
		final Session<String> found = store.byCredentialKey("A", "K1").orElseThrow();
		assertEquals(s.id(), found.id());
		assertEquals(clock.instant(), found.lastAccessAt());
		clock.advance(Duration.ofMinutes(10)); // 20 min seit Anlage, aber nur 10 min seit dem letzten Zugriff
		assertTrue(store.byCredentialKey("A", "K1").isPresent());
		assertTrue(store.byId("A", s.id()).isPresent());
	}

	@Test
	@DisplayName("byCredentialKey liefert nichts für unbekannte Schlüssel, null und andere Scopes")
	void byCredentialKey_returnsEmpty_whenKeyUnknownNullOrScopeDiffers() {
		store.putForCredentialKey("A", "42", "K1", "p");
		assertTrue(store.byCredentialKey("A", "K2").isEmpty());
		assertTrue(store.byCredentialKey("A", null).isEmpty());
		assertTrue(store.byCredentialKey(null, "K1").isEmpty());
		assertTrue(store.byCredentialKey("B", "K1").isEmpty());
	}

	@Test
	@DisplayName("putForCredentialKey mit demselben Schlüssel ersetzt die bisherige Session durch eine neue")
	void putForCredentialKey_replacesSession_whenSameKey() {
		final Session<String> s1 = store.putForCredentialKey("A", "42", "K", "p1");
		final Session<String> s2 = store.putForCredentialKey("A", "42", "K", "p2");
		assertNotEquals(s1.id(), s2.id());
		assertTrue(store.byId("A", s1.id()).isEmpty());
		assertEquals("p2", store.byCredentialKey("A", "K").orElseThrow().payload());
		assertEquals(1, store.size());
		assertEquals(1, store.credentialKeyCount());
	}

	@Test
	@DisplayName("Ein anderer Schlüssel desselben Subjects legt eine weitere Session an")
	void putForCredentialKey_addsSecondSession_whenOtherKeyOfSameSubject() {
		final Session<String> s1 = store.putForCredentialKey("A", "42", "K1", "p1");
		final Session<String> s2 = store.putForCredentialKey("A", "42", "K2", "p2");
		assertNotEquals(s1.id(), s2.id());
		assertEquals("p1", store.byCredentialKey("A", "K1").orElseThrow().payload());
		assertEquals("p2", store.byCredentialKey("A", "K2").orElseThrow().payload());
		assertEquals(2, store.size());
	}

	@Test
	@DisplayName("Derselbe Schlüssel in verschiedenen Scopes gehört zu verschiedenen Sessions")
	void putForCredentialKey_createsIndependentSessions_whenSameKeyInOtherScope() {
		store.putForCredentialKey("A", "42", "K", "pA");
		store.putForCredentialKey("B", "42", "K", "pB");
		assertEquals("pA", store.byCredentialKey("A", "K").orElseThrow().payload());
		assertEquals("pB", store.byCredentialKey("B", "K").orElseThrow().payload());
	}

	@Test
	@DisplayName("putForCredentialKey verlangt Scope, Subject und Schlüssel")
	void putForCredentialKey_requiresArguments() {
		assertThrows(NullPointerException.class, () -> store.putForCredentialKey(null, "42", "K", "p"));
		assertThrows(NullPointerException.class, () -> store.putForCredentialKey("A", null, "K", "p"));
		assertThrows(NullPointerException.class, () -> store.putForCredentialKey("A", "42", null, "p"));
	}

	@Test
	@DisplayName("Abgelaufene Sessions sind nicht per Zugangsschlüssel auffindbar und werden samt Schlüssel entfernt")
	void byCredentialKey_returnsEmptyAndRemovesSession_whenExpired() {
		store.putForCredentialKey("A", "42", "K1", "p");
		clock.advance(IDLE);
		assertTrue(store.byCredentialKey("A", "K1").isEmpty());
		assertEquals(0, store.size());
		assertEquals(0, store.credentialKeyCount());
	}

	@Test
	@DisplayName("evict, evictWhere, evictScope und evictExpired entfernen auch den Zugangsschlüssel")
	void evictMethods_removeCredentialKey() {
		final Session<String> a = store.putForCredentialKey("A", "1", "K1", "p");
		store.putForCredentialKey("A", "2", "K2", "drop");
		store.putForCredentialKey("B", "3", "K3", "p");
		store.putForCredentialKey("C", "4", "K4", "p");
		store.evict("A", a.id());
		assertTrue(store.byCredentialKey("A", "K1").isEmpty());
		store.evictWhere("A", s -> "drop".equals(s.payload()));
		assertTrue(store.byCredentialKey("A", "K2").isEmpty());
		store.evictScope("B");
		assertTrue(store.byCredentialKey("B", "K3").isEmpty());
		clock.advance(IDLE);
		assertEquals(1, store.evictExpired());
		assertTrue(store.byCredentialKey("C", "K4").isEmpty());
		assertEquals(0, store.size());
		assertEquals(0, store.credentialKeyCount());
	}

	@Test
	@DisplayName("Parallele putForCredentialKey-Aufrufe mit demselben Schlüssel hinterlassen genau eine Session")
	void putForCredentialKey_leavesExactlyOneSession_whenCalledInParallel() throws Exception {
		final int threads = 32;
		final ExecutorService pool = Executors.newFixedThreadPool(threads);
		try {
			final CountDownLatch ready = new CountDownLatch(threads);
			final CountDownLatch start = new CountDownLatch(1);
			final List<Future<Session<String>>> futures = new ArrayList<>();
			for (int i = 0; i < threads; i++) {
				final String payload = "p" + i;
				futures.add(pool.submit(() -> {
					ready.countDown();
					start.await();
					return store.putForCredentialKey("A", "42", "K", payload);
				}));
			}
			assertTrue(ready.await(10, TimeUnit.SECONDS));
			start.countDown();
			for (final Future<Session<String>> f : futures) {
				f.get(10, TimeUnit.SECONDS);
			}
			assertEquals(1, store.size());
			assertEquals(1, store.credentialKeyCount());
			assertTrue(store.byCredentialKey("A", "K").isPresent());
		} finally {
			pool.shutdownNow();
		}
	}

}
