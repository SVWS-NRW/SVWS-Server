package de.svws_nrw.db.login;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.db.session.SessionStore;

/**
 * Tests für {@link LoginCacheSweeper}. Der Speicher des {@link LoginCache} wird gemockt, damit die Aufrufe von
 * evictExpired gezählt werden können. Die Abstände sind kurz, die Wartezeiten großzügig, damit die Tests stabil laufen.
 * Geprüft wird das Verhalten des Sweepers und nicht die Threads der JVM, da Threads anderer Tests asynchron enden können.
 */
@DisplayName("LoginCacheSweeper")
class LoginCacheSweeperTest {

	private static final Duration INTERVAL = Duration.ofMillis(20);
	private static final long TIMEOUT_MS = 5000;
	private static final long QUIET_MS = INTERVAL.toMillis() * 5;
	private static final String THREAD_NAME = "SVWS-Login-Cache-Sweeper";

	private SessionStore<LoginCacheEntry> store;
	private LoginCacheSweeper sweeper;

	@SuppressWarnings("unchecked")
	@BeforeEach
	void setup() {
		store = mock(SessionStore.class);
		final LoginCache loginCache = new LoginCache(store, new CredentialKeyGenerator(), (config, idUser) -> Optional.empty());
		sweeper = new LoginCacheSweeper(loginCache, INTERVAL);
	}

	@AfterEach
	void tearDown() {
		sweeper.stop();
	}

	@Test
	@DisplayName("Der Standardabstand beträgt eine Minute, der Abstand muss positiv sein")
	void constructor_usesOneMinuteDefaultAndRejectsNonPositiveInterval() {
		assertEquals(Duration.ofMinutes(1), LoginCacheSweeper.DEFAULT_INTERVAL);
		final LoginCache loginCache = new LoginCache(store, new CredentialKeyGenerator(), (config, idUser) -> Optional.empty());
		assertThrows(IllegalArgumentException.class, () -> new LoginCacheSweeper(loginCache, Duration.ZERO));
		assertThrows(IllegalArgumentException.class, () -> new LoginCacheSweeper(loginCache, Duration.ofSeconds(-1)));
		assertThrows(NullPointerException.class, () -> new LoginCacheSweeper(null));
	}

	@Test
	@DisplayName("Vor start() wird nichts entfernt")
	void sweep_doesNotRun_whenNotStarted() {
		assertFalse(sweeper.isRunning());
		verify(store, after(QUIET_MS).never()).evictExpired();
	}

	@Test
	@DisplayName("Nach start() ruft der Sweeper evictExpired regelmäßig in einem Daemon-Thread auf")
	void start_sweepsRegularlyInDaemonThread() {
		sweeper.start();
		assertTrue(sweeper.isRunning());
		verify(store, timeout(TIMEOUT_MS).atLeast(3)).evictExpired();
		assertTrue(Thread.getAllStackTraces().keySet().stream().filter(t -> THREAD_NAME.equals(t.getName())).allMatch(Thread::isDaemon));
	}

	@Test
	@DisplayName("Ein mehrfacher Aufruf von start() erzeugt keinen weiteren Sweeper")
	void start_createsNoSecondSweeper_whenCalledTwice() {
		sweeper.start();
		sweeper.start();
		verify(store, timeout(TIMEOUT_MS).atLeast(1)).evictExpired();
		// Ein zweiter, nicht mehr erreichbarer Sweeper würde nach stop() weiterlaufen
		sweeper.stop();
		clearInvocations(store);
		verify(store, after(QUIET_MS).never()).evictExpired();
	}

	@Test
	@DisplayName("Nach stop() gibt es keine weiteren Aufrufe, ein erneuter start() ist möglich")
	void stop_endsSweepingAndAllowsRestart() {
		sweeper.start();
		verify(store, timeout(TIMEOUT_MS).atLeast(1)).evictExpired();
		sweeper.stop(); // wartet auf das Ende eines ggf. noch laufenden Durchgangs
		assertFalse(sweeper.isRunning());
		clearInvocations(store);
		verify(store, after(QUIET_MS).never()).evictExpired();
		sweeper.start();
		verify(store, timeout(TIMEOUT_MS).atLeast(1)).evictExpired();
	}

	@Test
	@DisplayName("stop() wartet, bis ein laufender Durchgang beendet ist")
	void stop_waitsUntilRunningSweepEnds() throws InterruptedException {
		final var sweepStarted = new CountDownLatch(1);
		final var sweepFinished = new AtomicBoolean(false);
		when(store.evictExpired()).thenAnswer(invocation -> {
			sweepStarted.countDown();
			try {
				new CountDownLatch(1).await(); // blockiert, bis stop() den Thread unterbricht
			} catch (@SuppressWarnings("unused") final InterruptedException e) {
				// erwartet: stop() unterbricht den Durchgang
			}
			sweepFinished.set(true);
			return 0;
		});
		sweeper.start();
		assertThat(sweepStarted.await(TIMEOUT_MS, TimeUnit.MILLISECONDS)).isTrue();
		sweeper.stop();
		assertThat(sweepFinished).isTrue();
	}

	@Test
	@DisplayName("Ein unterbrochener Aufrufer behält beim Warten in stop() sein Interrupt-Flag")
	void stop_keepsInterruptFlag_whenCallerInterrupted() {
		sweeper.start();
		Thread.currentThread().interrupt();
		sweeper.stop();
		assertThat(Thread.interrupted()).isTrue();
		assertThat(sweeper.isRunning()).isFalse();
	}

	@Test
	@DisplayName("stop() ohne vorherigen start() ist ohne Wirkung")
	void stop_hasNoEffect_whenNotStarted() {
		sweeper.stop();
		assertFalse(sweeper.isRunning());
	}

	@Test
	@DisplayName("Eine Exception in evictExpired beendet den Sweeper nicht")
	void sweep_continues_whenRuntimeExceptionThrown() {
		when(store.evictExpired()).thenThrow(new IllegalStateException("Test")).thenReturn(0);
		sweeper.start();
		verify(store, timeout(TIMEOUT_MS).atLeast(3)).evictExpired();
		assertTrue(sweeper.isRunning());
	}

	@Test
	@DisplayName("Ein Error in evictExpired beendet den Sweeper sichtbar, ein erneuter start() ist möglich")
	void sweep_endsSweeperVisibly_whenErrorThrown() {
		when(store.evictExpired()).thenThrow(new Error("Test")).thenReturn(0);
		sweeper.start();
		await().atMost(Duration.ofMillis(TIMEOUT_MS)).until(() -> !sweeper.isRunning());
		verify(store, times(1)).evictExpired();
		sweeper.start();
		assertThat(sweeper.isRunning()).isTrue();
		verify(store, timeout(TIMEOUT_MS).atLeast(2)).evictExpired();
	}

}
