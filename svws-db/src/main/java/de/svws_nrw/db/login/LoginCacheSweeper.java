package de.svws_nrw.db.login;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import de.svws_nrw.core.logger.LogLevel;
import de.svws_nrw.core.logger.Logger;

/**
 * Entfernt in regelmäßigen Abständen die abgelaufenen Einträge eines {@link LoginCache}, damit Einträge (samt
 * AES-Schlüssel) von Benutzern, die keine Requests mehr senden, nicht bis zum Neustart im Speicher verbleiben.
 * Die Einträge werden in einem Daemon-Thread entfernt, der das Beenden der Anwendung nicht verzögert.
 */
public final class LoginCacheSweeper {

	/** Der Standardabstand zwischen zwei Durchgängen */
	public static final Duration DEFAULT_INTERVAL = Duration.ofMinutes(1);

	/** Die maximale Wartezeit beim Stoppen auf das Ende eines laufenden Durchgangs */
	private static final Duration STOP_TIMEOUT = Duration.ofSeconds(5);

	/** Der Name des Threads, in dem die Einträge entfernt werden */
	private static final String THREAD_NAME = "SVWS-Login-Cache-Sweeper";

	/** Der Anmelde-Cache, dessen abgelaufene Einträge entfernt werden */
	private final LoginCache loginCache;

	/** Der Abstand zwischen zwei Durchgängen */
	private final Duration interval;

	/** Die Meldung, wenn ein Durchgang an einer Exception scheitert und der Sweeper weiterläuft */
	private static final String MESSAGE_SWEEP_FAILED = "Fehler beim Entfernen abgelaufener Einträge des Anmelde-Caches, der Sweeper läuft weiter: ";

	/** Die Meldung, wenn ein Durchgang an einem Error scheitert und der Sweeper damit endet */
	private static final String MESSAGE_SWEEPER_ABORTED = "Schwerer Fehler beim Entfernen abgelaufener Einträge des Anmelde-Caches, der Sweeper wird beendet: ";

	/** Die Meldung, wenn ein laufender Durchgang beim Stoppen nicht rechtzeitig endet */
	private static final String MESSAGE_STOP_TIMEOUT = "Der Sweeper des Anmelde-Caches wurde nicht innerhalb von %d Sekunden beendet.";

	/** Der Executor des Sweepers oder null, wenn der Sweeper nicht gestartet ist */
	private ScheduledExecutorService executor;

	/** Die eingeplante Aufgabe des Sweepers oder null, wenn der Sweeper nicht gestartet ist */
	private ScheduledFuture<?> task;


	/**
	 * Erzeugt einen Sweeper mit dem Standardabstand {@link #DEFAULT_INTERVAL}.
	 *
	 * @param loginCache   der Anmelde-Cache
	 */
	public LoginCacheSweeper(final LoginCache loginCache) {
		this(loginCache, DEFAULT_INTERVAL);
	}


	/**
	 * Erzeugt einen Sweeper mit dem angegebenen Abstand.
	 *
	 * @param loginCache   der Anmelde-Cache
	 * @param interval     der Abstand zwischen zwei Durchgängen
	 *
	 * @throws IllegalArgumentException   falls der Abstand nicht positiv ist
	 */
	public LoginCacheSweeper(final LoginCache loginCache, final Duration interval) {
		this.loginCache = Objects.requireNonNull(loginCache);
		this.interval = Objects.requireNonNull(interval);
		if (interval.isZero() || interval.isNegative()) {
			throw new IllegalArgumentException("Der Abstand des Sweepers muss positiv sein.");
		}
	}


	/**
	 * Startet den Sweeper. Läuft er bereits, so hat der Aufruf keine Wirkung. Wurde er durch einen {@link Error}
	 * beendet, so wird er neu gestartet.
	 */
	public synchronized void start() {
		if (isRunning()) {
			return;
		}
		stop();
		executor = Executors.newSingleThreadScheduledExecutor(r -> {
			final Thread thread = new Thread(r, THREAD_NAME);
			thread.setDaemon(true);
			return thread;
		});
		final long intervalMs = interval.toMillis();
		task = executor.scheduleWithFixedDelay(this::sweep, intervalMs, intervalMs, TimeUnit.MILLISECONDS);
	}


	/**
	 * Beendet den Sweeper und wartet höchstens {@link #STOP_TIMEOUT} auf das Ende eines laufenden Durchgangs.
	 * Danach läuft kein Durchgang mehr, es sei denn, die Wartezeit wurde überschritten; das wird als Warnung
	 * protokolliert. Läuft der Sweeper nicht, so hat der Aufruf keine Wirkung. Wird der aufrufende Thread
	 * beim Warten unterbrochen, so bleibt sein Interrupt-Flag gesetzt.
	 */
	public synchronized void stop() {
		if (executor == null) {
			return;
		}
		executor.shutdownNow();
		awaitShutdown(executor);
		executor = null;
		task = null;
	}


	/**
	 * Wartet höchstens {@link #STOP_TIMEOUT} auf das Ende des Executors. Das Warten unter dem Monitor des Sweepers
	 * ist unkritisch, da ein Durchgang den Monitor nicht benötigt.
	 *
	 * @param stoppedExecutor   der bereits zum Beenden aufgeforderte Executor
	 */
	private static void awaitShutdown(final ScheduledExecutorService stoppedExecutor) {
		try {
			if (!stoppedExecutor.awaitTermination(STOP_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS)) {
				Logger.global().logLn(LogLevel.WARNING, MESSAGE_STOP_TIMEOUT.formatted(STOP_TIMEOUT.toSeconds()));
			}
		} catch (@SuppressWarnings("unused") final InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}


	/**
	 * Gibt zurück, ob der Sweeper läuft. Ein durch einen {@link Error} beendeter Sweeper läuft nicht mehr.
	 *
	 * @return true, wenn der Sweeper läuft
	 */
	public synchronized boolean isRunning() {
		return (task != null) && !task.isDone();
	}


	/**
	 * Entfernt die abgelaufenen Einträge. Eine {@link RuntimeException} wird protokolliert und der Sweeper läuft
	 * weiter. Ein {@link Error} wird protokolliert und erneut geworfen: Der Executor plant den Sweeper danach nicht
	 * mehr ein, und {@link #isRunning()} liefert false. So endet der Sweeper sichtbar statt lautlos.
	 */
	@SuppressWarnings("java:S1181") // Ein Error wird nur protokolliert und danach erneut geworfen
	private void sweep() {
		try {
			loginCache.evictExpired();
		} catch (final RuntimeException e) {
			logFailure(LogLevel.WARNING, MESSAGE_SWEEP_FAILED, e);
		} catch (final Error e) {
			logFailure(LogLevel.ERROR, MESSAGE_SWEEPER_ABORTED, e);
			throw e;
		}
	}


	/**
	 * Protokolliert einen Fehler eines Durchgangs mit Meldung und Stacktrace.
	 *
	 * @param level     die Stufe des Eintrags
	 * @param message   die Meldung, an die der Fehler angehängt wird
	 * @param failure   der Fehler
	 */
	private static void logFailure(final LogLevel level, final String message, final Throwable failure) {
		final var stackTrace = new StringWriter();
		failure.printStackTrace(new PrintWriter(stackTrace));
		Logger.global().logLn(level, message + failure);
		Logger.global().logLn(level, stackTrace.toString());
	}

}
