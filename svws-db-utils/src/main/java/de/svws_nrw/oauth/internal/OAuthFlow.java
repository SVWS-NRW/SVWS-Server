package de.svws_nrw.oauth.internal;

import java.net.URI;

/**
 * Strategie zum Beschaffen von OAuth-Tokens.
 *
 * <p>Dieses Interface kapselt die konkrete Flow-Implementierung (z.B. Client-Credentials).
 */
public interface OAuthFlow {

	/**
	 * Beschafft einen neuen Access-Token.
	 *
	 * @param credentials schema-spezifische OAuth-Credentials
	 * @param tokenUrl    die URL des Token-Endpunktes
	 * @param scope       der anzufordernde Scope
	 * @return neuer {@link AccessToken}
	 * @throws TokenRequestException wenn der Token nicht beschafft werden kann
	 */
	AccessToken acquire(Credentials credentials, URI tokenUrl, String scope);

	/**
	 * Wirft diese Exception wenn ein Token-Request fehlschlaegt (HTTP/IO/Parsing).
	 */
	final class TokenRequestException extends RuntimeException {
		/**
		 * Konstruktor
		 * @param message message
		 */
		public TokenRequestException(final String message) {
			super(message);
		}

		/**
		 * Konstruktor
		 * @param message message
		 * @param cause {@link Throwable}
		 */
		public TokenRequestException(final String message, final Throwable cause) {
			super(message, cause);
		}
	}
}
