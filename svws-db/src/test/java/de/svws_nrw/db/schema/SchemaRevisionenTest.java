package de.svws_nrw.db.schema;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.asd.utils.ASDCoreTypeUtils;

/**
 * Testet die Aufzählung der Schema-Revisionen der SVWS-Datenbank.
 */
@DisplayName("Teste die Schema-Revisionen der SVWS-Datenbank")
class SchemaRevisionenTest {

	private static final int THREADS = 8;

	/** Die Zeit, die höchstens auf jeden Thread gewartet wird, damit z.B. ein Deadlock den Testlauf nicht blockiert */
	private static final Duration TIMEOUT = Duration.ofSeconds(30);

	@BeforeAll
	static void setup() {
		ASDCoreTypeUtils.initAll();
	}

	@Test
	@DisplayName("getUpdater: Gleichzeitige Abfragen aus mehreren Threads liefern je Revision dasselbe Objekt")
	void testGetUpdaterConcurrently() throws InterruptedException {
		final List<SchemaRevisionen> createdMultipleTimes = new ArrayList<>();
		final AtomicReference<Throwable> error = new AtomicReference<>();
		for (final SchemaRevisionen revision : SchemaRevisionen.values()) {
			final var updaters = ConcurrentHashMap.<SchemaRevisionUpdateSQL>newKeySet();
			final CountDownLatch start = new CountDownLatch(1);
			final List<Thread> threads = new ArrayList<>();
			for (int t = 0; t < THREADS; t++) {
				threads.add(Thread.ofPlatform().daemon().start(() -> {
					try {
						start.await();
						updaters.add(revision.getUpdater());
					} catch (final Throwable e) {
						error.compareAndSet(null, e);
					}
				}));
			}
			start.countDown();
			for (final Thread thread : threads) {
				assertThat(thread.join(TIMEOUT)).as("Thread nach %s nicht beendet", TIMEOUT).isTrue();
			}
			if (updaters.size() > 1) {
				createdMultipleTimes.add(revision);
			}
		}

		assertThat(error.get()).isNull();
		assertThat(createdMultipleTimes).isEmpty();
	}

}
