package de.svws_nrw.service.oauth.credential;

import de.svws_nrw.validation.constraints.ValidOAuthDomain;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Die Daten zum Anlegen neuer OAuth-Zugangsdaten.
 */
public final class OAuthCreateCredential {
	/** Die ID des Clients */
	@NotBlank
	public String clientId;

	/** Das Client Secret */
	@NotBlank
	public String clientSecret;

	/**
	 * Die Domäne der Credentials
	 */
	@NotNull
	@ValidOAuthDomain
	public String domain;

}
