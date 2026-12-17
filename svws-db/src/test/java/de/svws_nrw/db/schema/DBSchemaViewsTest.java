package de.svws_nrw.db.schema;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.LongConsumer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testet die Definitionen der Views der SVWS-Datenbank.
 */
@DisplayName("Teste die View-Definitionen der SVWS-Datenbank")
class DBSchemaViewsTest {

	private static final int THREADS = 8;

	private static final int CALLS_PER_THREAD = 100_000;

	/** Die Zeit, die höchstens auf jeden Thread gewartet wird, damit z.B. ein Deadlock den Testlauf nicht blockiert */
	private static final Duration TIMEOUT = Duration.ofSeconds(30);

	/**
	 * Ruft die übergebene Methode aus mehreren Threads gleichzeitig mit jeweils neuen Revisionen auf, wie es beim
	 * gleichzeitigen Aktualisieren mehrerer Schemata beim Serverstart geschieht.
	 *
	 * @param getter   die aufzurufende Methode
	 *
	 * @return der erste aufgetretene Fehler oder null
	 *
	 * @throws InterruptedException   falls das Warten auf die Threads unterbrochen wird
	 * @throws AssertionError         falls ein Thread nicht innerhalb von {@link #TIMEOUT} beendet ist
	 */
	private static Throwable callConcurrently(final LongConsumer getter) throws InterruptedException {
		final AtomicLong revision = new AtomicLong(1_000_000L);
		final AtomicReference<Throwable> error = new AtomicReference<>();
		final CountDownLatch start = new CountDownLatch(1);
		final List<Thread> threads = new ArrayList<>();
		for (int t = 0; t < THREADS; t++) {
			threads.add(Thread.ofPlatform().daemon().start(() -> {
				try {
					start.await();
					for (int i = 0; (i < CALLS_PER_THREAD) && (error.get() == null); i++) {
						getter.accept(revision.incrementAndGet());
					}
				} catch (final Throwable e) {
					error.compareAndSet(null, e);
				}
			}));
		}
		start.countDown();
		for (final Thread thread : threads) {
			assertThat(thread.join(TIMEOUT)).as("Thread nach %s nicht beendet", TIMEOUT).isTrue();
		}
		return error.get();
	}

	@Test
	@DisplayName("getViewsCreated: Gleichzeitige Abfragen aus mehreren Threads führen zu keinem Fehler")
	void testGetViewsCreatedConcurrently() throws InterruptedException {
		final DBSchemaViews views = DBSchemaViews.getInstance();

		assertThat(callConcurrently(views::getViewsCreated)).isNull();
	}

	@Test
	@DisplayName("getViewsDeprecated: Gleichzeitige Abfragen aus mehreren Threads führen zu keinem Fehler")
	void testGetViewsDeprecatedConcurrently() throws InterruptedException {
		final DBSchemaViews views = DBSchemaViews.getInstance();

		assertThat(callConcurrently(views::getViewsDeprecated)).isNull();
	}

	@Test
	@DisplayName("getViewsCreated: Für eine Revision ohne Views wird eine leere Liste geliefert")
	void testGetViewsCreatedWithoutViews() {
		assertThat(DBSchemaViews.getInstance().getViewsCreated(5)).isEmpty();
		assertThat(DBSchemaViews.getInstance().getViewsDeprecated(5)).isEmpty();
	}

	@Test
	@DisplayName("getViewsCreated: In Revision 6 werden die Views der Benutzer erstellt")
	void testGetViewsCreatedRevision6() {
		assertThat(DBSchemaViews.getInstance().getViewsCreated(6)).extracting(v -> v.name)
				.containsExactly("V_Benutzer", "V_Benutzerkompetenzen", "V_BenutzerDetails");
	}

}
