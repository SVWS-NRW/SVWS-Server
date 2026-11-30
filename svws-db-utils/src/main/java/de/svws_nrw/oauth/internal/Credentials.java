package de.svws_nrw.oauth.internal;

import java.util.Objects;

/**
 * OAuth-Client-Konfiguration fuer ein einzelnes Schema.
 *
 * <p>Enthaelt die Zugangsdaten, die ein {@link OAuthFlow} benoetigt, um einen Token zu beschaffen.
 * Token-URL und Scope stammen nicht aus den Credentials, sondern aus der Konfiguration externer Systeme.
 *
 * @param id             die ID
 * @param clientId       OAuth-Client-ID
 * @param clientSecret   OAuth-Client-Secret
 * @param serviceDomain  die Domäne der Credentials
 */
public record Credentials(Long id, String clientId, String clientSecret, OAuthDomain serviceDomain) {

	/** Die Maskierung, die in {@link #toString()} anstelle des Client-Secrets ausgegeben wird. */
	private static final String MASKED_SECRET = "*******";

	/**
	 * Stellt sicher, dass {@code clientId} und {@code clientSecret} nicht {@code null} sind.
	 */
	public Credentials {
		Objects.requireNonNull(clientId, "clientId");
		Objects.requireNonNull(clientSecret, "clientSecret");
	}

	/**
	 * OAuth-Client-Konfiguration fuer ein einzelnes Schema ohne ID.
	 *
	 * @param clientId       OAuth-Client-ID
	 * @param clientSecret   OAuth-Client-Secret
	 * @param serviceDomain  die Domäne der Credentials
	 */
	public Credentials(final String clientId, final String clientSecret, final OAuthDomain serviceDomain) {
		this(null, clientId, clientSecret, serviceDomain);
	}

	/**
	 * Gibt die Credentials als Text zurück. Das Client-Secret wird dabei nie im Klartext ausgegeben,
	 * damit es nicht versehentlich in Logs oder Fehlermeldungen gelangt.
	 *
	 * @return die textuelle Darstellung mit maskiertem Client-Secret
	 */
	@Override
	public String toString() {
		return "Credentials[id=" + id + ", clientId=" + clientId + ", clientSecret=" + MASKED_SECRET + ", serviceDomain=" + serviceDomain + "]";
	}
}
