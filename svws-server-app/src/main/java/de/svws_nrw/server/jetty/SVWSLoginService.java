package de.svws_nrw.server.jetty;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.function.Function;

import javax.security.auth.Subject;
import jakarta.ws.rs.WebApplicationException;

import org.eclipse.jetty.http.HttpHeader;
import org.eclipse.jetty.http.HttpVersion;
import org.eclipse.jetty.security.IdentityService;
import org.eclipse.jetty.security.LoginService;
import org.eclipse.jetty.security.UserIdentity;
import org.eclipse.jetty.server.Request;
import org.eclipse.jetty.server.Session;
import org.eclipse.jetty.util.component.AbstractLifeCycle;
import org.eclipse.jetty.util.security.Password;

import de.svws_nrw.core.logger.LogLevel;
import de.svws_nrw.core.logger.Logger;
import de.svws_nrw.data.benutzer.BenutzerApiPrincipal;
import de.svws_nrw.db.login.LoginCache;
import de.svws_nrw.db.utils.ApiOperationException;



/**
 * Diese Klasse implementiert den {@link LoginService} des Jetty-Services und stellt
 * die wesentlichen Teile des Authentifizierungs-Prozesses im SVWS-Server zur Verfügung. <br>
 * Hierbei ist insbesondere die Implementierung der login-Methode von Bedeutung.
 */
public final class SVWSLoginService extends AbstractLifeCycle implements LoginService {

	/** der Identity-Service, welcher in diesem LoginService genutzt wird. */
	protected IdentityService userIdentityService = new SVWSIdentityService();

	/** Das Schema des Authorization-Headers bei Basic-Authentication */
	private static final String BASIC_SCHEME = "basic";

	/** Der Name dieses Authentifizierungs-Dienstes */
	protected String serviceName;



	/** Der Anmelde-Cache, über den Folge-Requests ohne erneute Prüfung des Kennworts bedient werden */
	private final LoginCache loginCache;


	/**
	 * Erzeugt einen neuen Authentifizierungs-Dienst mit dem angegebenen Dienst-Namen.
	 *
	 * @param serviceName   der Name des Authentifizierungs-Dienstes
	 * @param loginCache    der Anmelde-Cache
	 */
	public SVWSLoginService(final String serviceName, final LoginCache loginCache) {
		this.serviceName = serviceName;
		this.loginCache = loginCache;
	}


	@Override
	public String getName() {
		return serviceName;
	}


	@Override
	public UserIdentity login(final String username, final Object credentials, final Request req, final Function<Boolean, Session> getOrCreateSession) {
		// Akzeptiere nur HTTP-Anfragen der richtigen Versionen
		final HttpVersion version = req.getConnectionMetaData().getHttpVersion();
		if ((version != HttpVersion.HTTP_1_0) && (version != HttpVersion.HTTP_1_1) && (version != HttpVersion.HTTP_2) && (version != HttpVersion.HTTP_3)) {
			Logger.global().logLn(LogLevel.WARNING, "Fehler bei dem Verbindungsaufbau. Die Protokolle Version %s wird nicht unterstützt.".formatted(version.toString()));
			return null;
		}

		// Wandle die Credentials in einen Passwort-String um
		final String password;
		if (credentials instanceof final char[] chars) {
			password = new String(chars);
		} else if ((credentials instanceof String) || (credentials instanceof Password)) {
			password = credentials.toString();
		} else {
			Logger.global().logLn(LogLevel.WARNING, "Fehler beim Prüfen des Kennwortes! " + credentials.getClass());
			return null;
		}

		// Prüfe, ob ein Login bei der OpenAPI-Applikation erfolgreich ist
		final BenutzerApiPrincipal principal;
		try {
			principal = BenutzerApiPrincipal.login(username, password, Request.getPathInContext(req), credentialBytes(req.getHeaders().get(HttpHeader.AUTHORIZATION), username, password), loginCache);
			if (principal == null) {
				return null;
			}
		} catch (final ApiOperationException e) {
			throw new WebApplicationException(e.getMessage(), e, e.getStatus());
		}

		// Erzeuge UserIdentity zur weiteren Handhabung im Rahmen des Jetty-LoginService, diese erlaubt auch den Zugriff auf den
		// UserPrincpial mit den SchILD-BenutzerInformationen
		final Subject subject = new Subject();
		subject.getPrincipals().add(principal);
		subject.setReadOnly();
		return userIdentityService.newUserIdentity(subject, principal, new String[] { "user" });
	}


	/**
	 * Liefert die Bytes der Zugangsdaten aus dem Basic-Authentication-Header für den Anmelde-Cache.
	 * Die Bytes werden nur geliefert, wenn sie in UTF-8 oder ISO-8859-1 genau den übergebenen Benutzernamen und
	 * das übergebene Kennwort ergeben, damit ein Cache-Eintrag immer zu den geprüften Zugangsdaten gehört.
	 *
	 * @param authorization   der Wert des Authorization-Headers oder null
	 * @param username        der Benutzername, mit dem die Anmeldung geprüft wird
	 * @param password        das Kennwort, mit dem die Anmeldung geprüft wird
	 *
	 * @return die Bytes der Zugangsdaten oder ein leeres Array, falls keine passenden Zugangsdaten vorliegen
	 */
	static byte[] credentialBytes(final String authorization, final String username, final String password) {
		if ((authorization == null) || (username == null) || username.isEmpty()) {
			return new byte[0];
		}
		final int space = authorization.indexOf(' ');
		if ((space <= 0) || !BASIC_SCHEME.equalsIgnoreCase(authorization.substring(0, space))) {
			return new byte[0];
		}
		final byte[] bytes;
		try {
			bytes = Base64.getDecoder().decode(authorization.substring(space + 1));
		} catch (@SuppressWarnings("unused") final IllegalArgumentException e) {
			return new byte[0];
		}
		return matchesCredentials(bytes, username + ":" + password) ? bytes : new byte[0];
	}


	/**
	 * Prüft, ob die Bytes in UTF-8 oder ISO-8859-1 dekodiert genau die erwarteten Zugangsdaten ergeben.
	 *
	 * @param bytes      die Bytes aus dem Header
	 * @param expected   die erwarteten Zugangsdaten in der Form Benutzername:Kennwort
	 *
	 * @return true, wenn die Bytes in einer der beiden Kodierungen den erwarteten Zugangsdaten entsprechen
	 */
	private static boolean matchesCredentials(final byte[] bytes, final String expected) {
		return expected.equals(new String(bytes, StandardCharsets.UTF_8)) || expected.equals(new String(bytes, StandardCharsets.ISO_8859_1));
	}


	@Override
	public boolean validate(final UserIdentity user) {
		// TODO prüfe, ob der angemeldete Benutzer immer noch gültig angemeldet ist
		return true;
	}


	@Override
	public void logout(final UserIdentity user) {
		// TODO invalidate UserIdentity
	}


	@Override
	public String toString() {
		return this.getClass().getSimpleName() + "[" + serviceName + "]";
	}


	@Override
	public IdentityService getIdentityService() {
		return userIdentityService;
	}


	@Override
	public void setIdentityService(final IdentityService identityService) {
		if (isRunning()) {
			throw new IllegalStateException("Running");
		}
		userIdentityService = identityService;
	}

}
