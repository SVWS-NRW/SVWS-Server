package de.svws_nrw.db.session;

import java.time.Duration;

/**
 * Die Ablaufregeln für Sessions.
 *
 * @param idleTimeout       die Zeitspanne ohne Zugriff, nach der eine Session abläuft
 * @param absoluteTimeout   die maximale Lebensdauer einer Session ab ihrer Anlage
 */
public record SessionPolicy(Duration idleTimeout, Duration absoluteTimeout) {

	/**
	 * Erzeugt eine neue Policy und prüft, dass beide Zeitspannen positiv sind.
	 *
	 * @param idleTimeout       die Zeitspanne ohne Zugriff, nach der eine Session abläuft
	 * @param absoluteTimeout   die maximale Lebensdauer einer Session ab ihrer Anlage
	 *
	 * @throws IllegalArgumentException   falls eine Zeitspanne null, null-lang oder negativ ist
	 */
	public SessionPolicy {
		if ((idleTimeout == null) || idleTimeout.isZero() || idleTimeout.isNegative()) {
			throw new IllegalArgumentException("Das Idle-Timeout muss positiv sein.");
		}
		if ((absoluteTimeout == null) || absoluteTimeout.isZero() || absoluteTimeout.isNegative()) {
			throw new IllegalArgumentException("Das absolute Timeout muss positiv sein.");
		}
	}

}
