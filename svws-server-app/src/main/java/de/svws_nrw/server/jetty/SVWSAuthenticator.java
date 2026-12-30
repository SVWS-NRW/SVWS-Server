package de.svws_nrw.server.jetty;

import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.eclipse.jetty.http.HttpHeader;
import org.eclipse.jetty.security.AuthenticationState;
import org.eclipse.jetty.security.Authenticator;
import org.eclipse.jetty.security.ServerAuthException;
import org.eclipse.jetty.security.UserIdentity;
import org.eclipse.jetty.security.authentication.BasicAuthenticator;
import org.eclipse.jetty.security.authentication.LoginAuthenticator;
import org.eclipse.jetty.server.Request;
import org.eclipse.jetty.server.Response;
import org.eclipse.jetty.util.Callback;

import de.svws_nrw.api.RestAppAdminClient;
import de.svws_nrw.api.RestAppDebug;
import de.svws_nrw.api.RestAppSchemaRoot;
import de.svws_nrw.api.RestAppServer;
import de.svws_nrw.api.common.OpenAPICorsFilter;
import de.svws_nrw.config.SVWSKonfiguration;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response.Status;

/**
 * Implementiert eine Variante des {@link BasicAuthenticator} für den
 * SVWS-Server, der auch unauthorisierte Zugriff an den Login-Service
 * weiterleitet, wo diese geprüft werden.
 */
public final class SVWSAuthenticator extends LoginAuthenticator {

	/**
	 * Erstellt den LoginAuthenticator für den SVWS-Server.
	 */
	public SVWSAuthenticator() {
		super();
	}

	@Override
	public String getAuthenticationType() {
		return Authenticator.BASIC_AUTH;
	}

	@Override
	public AuthenticationState validateRequest(final Request req, final Response res, final Callback callback) throws ServerAuthException {
		// Prüfe, ob der Port zu dem Zugriffsbereich passt, falls in der SVWS-Konfiguration mehrere Ports verwendet werden
		if (!isPortAllowed(SVWSKonfiguration.get(), Request.getPathInContext(req), Request.getLocalPort(req))) {
			addCORSHeader(req, res);
			Response.writeError(req, res, callback, Status.FORBIDDEN.getStatusCode(), "Zugriff auf diese API wurde in der Serverkonfiguration unterbunden.");
			return AuthenticationState.SEND_FAILURE;
		}
		// Prüfe die Anmeldenamen...
		final String auth = req.getHeaders().get(HttpHeader.AUTHORIZATION);
		final Credentials credentialsUTF_8 = decodeCredentials(auth, StandardCharsets.UTF_8);
		final Credentials credentialsISO_8859_1 = decodeCredentials(auth, StandardCharsets.ISO_8859_1);
		/* FIXME: Workaround. DAV-API muss im OPTIONS-Request den DAV-Header ausgeben. Zudem unterstützt DAV weitere HTTP-Methods.
		Die Option-Requests werden in der HttpServer-Klasse als Ausnahme behandelt und nicht weiter an das API durchgeleitet.
		Options-Requests und Header werde hier in dieser Klasse gesetzt. In Hinblick auf eine lose Kopplung ist die folgende Implementierung
		keine gute Lösung. Eine Alternativlösung muss diskutiert werden.
		*/
		if ("OPTIONS".equals(req.getMethod()) && req.getHttpURI().getPath().contains("/dav")) {
			res.getHeaders().add("Access-Control-Allow-Methods", "GET, POST, PATCH, PUT, DELETE, OPTIONS, HEAD, PROPFIND, REPORT");
			res.getHeaders().add("DAV", "addressbook, calendar-access");
		}
		//Workaround Ende

		if (credentialsUTF_8.username().isBlank() && (RestAppSchemaRoot.checkIsInPathSpecification(Request.getPathInContext(req)))) {
			// Anmeldung ist nicht möglich, da hier ein anonymer Zugriff prinzipiell nicht möglich ist
		} else {
			try {
				UserIdentity user = login(credentialsUTF_8.username(), credentialsUTF_8.password(), req, res);
				if (user != null) {
					return new UserAuthenticationSucceeded(getAuthenticationType(), user);
				}
				user = login(credentialsISO_8859_1.username(), credentialsISO_8859_1.password(), req, res);
				if (user != null) {
					return new UserAuthenticationSucceeded(getAuthenticationType(), user);
				}
			} catch (final WebApplicationException wae) {
				try (var r = wae.getResponse()) {
					// Die CORS-Header werden auch hier benötigt, damit Browser-Anwendungen anderer Herkunft Status und Meldung lesen können
					addCORSHeader(req, res);
					res.setStatus(r.getStatus());
					final String msg = (r.getEntity() == null) ? wae.getMessage() : r.getEntity().toString();
					res.write(true, ByteBuffer.wrap(msg.getBytes()), callback);
					return AuthenticationState.SEND_FAILURE;
				}
			}
		}
		res.getHeaders().add(HttpHeader.WWW_AUTHENTICATE.asString(), "basic realm=\"" + _loginService.getName() + "\", charset=\"UTF-8\"");
		addCORSHeader(req, res);
		// An OPTIONS-Http-Request must be OK for CORS-Preflight-Requests
		Response.writeError(req, res, callback, "OPTIONS".equals(req.getMethod()) ? Status.OK.getStatusCode() : Status.UNAUTHORIZED.getStatusCode());
		return AuthenticationState.SEND_SUCCESS;
	}


	/**
	 * Prüft, ob der Zugriff auf den Pfad über den angegebenen Port erlaubt ist. Ist in der SVWS-Konfiguration ein eigener Port für den privilegierten
	 * Zugriff definiert, so sind die privilegierten Pfade nur über diesen und die übrigen Pfade nur über den normalen Port erreichbar.
	 *
	 * @param config   die SVWS-Konfiguration
	 * @param path     der Pfad der Anfrage
	 * @param port     der Port, an dem die Verbindung angenommen wurde. Der Port aus dem Host-Header ist hier nicht geeignet, da ihn der Aufrufer
	 *                 frei wählen kann.
	 *
	 * @return true, wenn der Zugriff erlaubt ist, und ansonsten false
	 */
	static boolean isPortAllowed(final SVWSKonfiguration config, final String path, final int port) {
		if (!config.hatPortHTTPPrivilegedAccess()) {
			return true;
		}
		if (RestAppDebug.checkIsInPathSpecification(path) || RestAppServer.checkIsInPathSpecificationCommon(path)) {
			return true;
		}
		final boolean needsPrivilegedAccess = RestAppSchemaRoot.checkIsInPathSpecification(path) || RestAppAdminClient.checkIsInPathSpecification(path);
		return needsPrivilegedAccess == (port == config.getPortHTTPPrivilegedAccess());
	}


	/**
	 * Liest die Zugangsdaten aus dem Authorization-Header für die Basic-Authentication.
	 *
	 * @param authorization   der Wert des Authorization-Headers oder null
	 * @param charset         die Zeichenkodierung der Zugangsdaten
	 *
	 * @return die Zugangsdaten. Diese sind leer, wenn der Header fehlt oder keine gültigen Zugangsdaten enthält.
	 */
	static Credentials decodeCredentials(final String authorization, final Charset charset) {
		final int space = (authorization == null) ? -1 : authorization.indexOf(' ');
		if ((space <= 0) || !"basic".equalsIgnoreCase(authorization.substring(0, space))) {
			return Credentials.NONE;
		}
		final String decoded;
		try {
			decoded = new String(Base64.getDecoder().decode(authorization.substring(space + 1)), charset);
		} catch (@SuppressWarnings("unused") final IllegalArgumentException e) {
			return Credentials.NONE;
		}
		final int colon = decoded.indexOf(':');
		return (colon > 0) ? new Credentials(decoded.substring(0, colon), decoded.substring(colon + 1)) : Credentials.NONE;
	}


	/**
	 * Die Zugangsdaten aus dem Authorization-Header.
	 *
	 * @param username   der Benutzername
	 * @param password   das Kennwort
	 */
	record Credentials(String username, String password) {

		/** Leere Zugangsdaten, wenn der Header keine gültigen Angaben enthält */
		static final Credentials NONE = new Credentials("", "");

		@Override
		public String toString() {
			// Das Kennwort darf nicht in Protokollen erscheinen
			return "Credentials[username=" + username + "]";
		}

	}


	/**
	 * Fügt der Antwort die CORS-Header hinzu, falls die Authentifizierung nicht erfolgreich war.
	 *
	 * @param req   der HTTP-Request
	 * @param res   die HTTP-Response
	 */
	private static void addCORSHeader(final Request req, final Response res) {
		final int _ACCESS_CONTROL_MAX_AGE_IN_SECONDS = 12 * 60 * 60;
		final String origin = req.getHeaders().get("Origin");
		res.getHeaders().add("Vary", "Origin");
		res.getHeaders().add("Access-Control-Allow-Origin", ((origin == null) || ("".equals(origin))) ? "*" : origin);
		res.getHeaders().add("Access-Control-Allow-Headers", OpenAPICorsFilter.ALLOWED_HEADERS);
		res.getHeaders().add("Access-Control-Allow-Credentials", "true");
		res.getHeaders().add("Access-Control-Allow-Methods", "GET, POST, PATCH, PUT, DELETE, OPTIONS, HEAD");
		res.getHeaders().add("Access-Control-Max-Age", _ACCESS_CONTROL_MAX_AGE_IN_SECONDS);
	}

}
