package de.svws_nrw.data.benutzer;

import java.io.Serializable;
import java.security.Principal;
import java.util.Optional;

import de.svws_nrw.config.SVWSKonfiguration;
import de.svws_nrw.core.logger.LogLevel;
import de.svws_nrw.core.logger.Logger;
import de.svws_nrw.data.schule.DataSchuleStammdaten;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.DBConfig;
import de.svws_nrw.db.DBConnectionException;
import de.svws_nrw.db.DBDriver;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.DBException;
import de.svws_nrw.db.PersistenceUnits;
import de.svws_nrw.db.login.LoginCache;
import de.svws_nrw.db.login.LoginCacheEntry;
import de.svws_nrw.db.login.LoginCacheHit;
import de.svws_nrw.db.login.UserPermissions;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.persistence.PersistenceException;
import jakarta.ws.rs.core.Response.Status;


/**
 * Diese Klasse beinhaltet die {@link Principal}-Objekte für den Authentifizierungsprozess
 * über die OpenAPI-Schnittstelle. Sie ist zunächst unabhängig gehalten von der konkret
 * gewählten HTTP-Server-Implementierung. Eine solche HTTP-Server-Implementierung wird ggf.
 * für den internen Gebrauch weitere {@link Principal}-Objekte anlegen.
 */
public final class BenutzerApiPrincipal implements Principal, Serializable {

	private static final long serialVersionUID = -6227920753748399662L;

	/** Die Meldung, wenn bei einer Anmeldung am Schema nicht auf die Datenbank zugegriffen werden kann */
	static final String MELDUNG_DB_ZUGRIFF = "Die Anmeldung ist derzeit nicht möglich, da der SVWS-Server nicht auf die Datenbank zugreifen kann. "
			+ "Bitte wenden Sie sich an Ihren System-Administrator.";

	/** Die Meldung, wenn bei einer Anmeldung mit Datenbank-Zugangsdaten (z.B. im Admin-Client) keine Verbindung zur Datenbank besteht */
	static final String MELDUNG_DB_ZUGRIFF_ADMIN = "Die Anmeldung ist derzeit nicht möglich, da der SVWS-Server keine Verbindung zur Datenbank herstellen kann. "
			+ "Bitte prüfen Sie die Erreichbarkeit der Datenbank und die Datenbank-Konfiguration des SVWS-Servers.";

	/** Das zu dem Principal gehörende {@link Benutzer}-Objekt für den Datenbankzugriff */
	private final transient Benutzer user;


	/**
	 * Erzeugt einen neuen Principal ohne zugeordnetem {@link Benutzer} für den Datenbankzugriff.
	 */
	private BenutzerApiPrincipal() {
		user = null;
	}


	/**
	 * Erzeugt einen neuen Principal mit dem übergebenen {@link Benutzer} für den Datenbankzugriff.
	 *
	 * @param user   der {@link Benutzer} für den Datenbankzugriff
	 */
	private BenutzerApiPrincipal(final Benutzer user) {
		this.user = user;
	}


	/**
	 * Gibt das {@link Benutzer}-Objekt für den Datenbankzugriff zurück, welches diesem
	 * Principal zugeordnet ist.
	 *
	 * @return das {@link Benutzer}-Objekt für den Datenbankzugriff
	 */
	public Benutzer getUser() {
		return user;
	}


	/**
	 * Gibt zurück, ob dieser Principal bei der SVWS-Datenbank authentifiziert ist.
	 *
	 * @return true, falls dieser Principal bei der SVWS-Datenbank authentifiziert ist.
	 */
	public boolean isAuthenticated() {
		return user != null;
	}


	@Override
	public String toString() {
		return (user == null) ? "Benutzer nicht angemeldet" : user.getUsername();
	}

	@Override
	public String getName() {
		return (user == null) ? null : user.getUsername();
	}


	/**
	 * Protokolliert, dass bei der Anmeldung nicht auf die Datenbank zugegriffen werden konnte, und wirft die
	 * Exception für die Rückmeldung mit HTTP 503. Die Details des Fehlers werden nur protokolliert.
	 *
	 * @param e         der aufgetretene Fehler
	 * @param meldung   die Meldung für die Rückmeldung an den Client
	 *
	 * @throws ApiOperationException   immer, mit dem HTTP-Status 503 und der übergebenen Meldung
	 */
	private static void throwApiOperationExceptionDBAccess(final Exception e, final String meldung) throws ApiOperationException {
		Logger.global().logLn(LogLevel.ERROR, "Anmeldung nicht möglich, da nicht auf die Datenbank zugegriffen werden kann: %s%s"
				.formatted(e.getMessage(), (e.getCause() == null) ? "" : " (" + e.getCause().getMessage() + ")"));
		throw new ApiOperationException(Status.SERVICE_UNAVAILABLE, e, meldung);
	}


	private static BenutzerApiPrincipal loginUsingDBAuthentication(final String username, final String password, final String path, final String schemaname)
			throws ApiOperationException {
		// Prüfe, ob der root-Zugriff per Konfiguration deaktiviert wurde. Dann darf aus Sicherheitgründen auch keine Kennwort-Prüfung stattfinden!
		if (SVWSKonfiguration.get().isDBRootAccessDisabled()) {
			return null;
		}
		// Prüfe, ob eine Anmeldung über das root-Schema erfolgt oder über ein spezielle Schema
		final boolean useRootSchema = path.matches("/api/schema/root/.*");
		String schema = schemaname;
		if (path.equals("/api/schema/root/user/checkpwd") || path.equals("/api/schema/root/user/checkrootprivs") || path.equals("/api/privileged/user/isprivileged")) {
			schema = "information_schema";
		} else if (!useRootSchema) {
			final var pathelements = path.split("/");
			if ((pathelements.length > 4) && ("".equals(pathelements[0])) && ("api".equals(pathelements[1])) && ("schema".equals(pathelements[2]))) {
				if ("liste".equals(pathelements[3])) {
					schema = "information_schema";
				} else {
					schema = pathelements[4].replace("%20", " ");
				}
			}
		}
		// Erstelle eine DB-Konfiguration für den Datenbank-Root-Zugriff mit den angegebenen Benutzerdaten
		// An dieser Stelle kann nicht vorausgesetzt werden, dass ein anderes SVWS-Schema bereits generiert wurde.
		DBConfig rootConfig = SVWSKonfiguration.get().getRootDBConfig(username, password);
		if ((username == null) || (username.isBlank())) {
			return null;
		}
		// Bei einem ungültigen Schema-Namen kann keine Verbindung aufgebaut werden, dies wird wie ein unbekanntes Schema behandelt
		if (!DBDriver.isValidSchemaName(schema)) {
			return null;
		}
		if (!schema.isBlank()) {
			rootConfig = rootConfig.switchSchema(PersistenceUnits.SVWS_ROOT, schema);
		}
		try {
			final Benutzer benutzer = Benutzer.create(rootConfig);
			benutzer.setUsername(username);
			benutzer.setPassword(password);
			try (DBEntityManager conn = benutzer.getEntityManager()) {
				if (conn == null) { // Prüfe, ob eine Verbindung zu der DB aufgebaut werden konnte
					return null; // wenn nicht, dann liegt ein Verbindungs- oder Authentifizierungsfehler vor und die Authentifizierung ist fehlgeschlagen
				}
			}
			return new BenutzerApiPrincipal(benutzer);
		} catch (final DBConnectionException e) {
			throwApiOperationExceptionDBAccess(e, MELDUNG_DB_ZUGRIFF_ADMIN);
		} catch (@SuppressWarnings("unused") final DBException de) {
			return null;
		}
		// nicht erreichbar, da throwApiOperationExceptionDBAccess immer eine Exception wirft
		return null;
	}


	/**
	 * Prüft, ob der Login mit dem angegebenen Benutzername und dem angegebenen Kennwort bei dem HTTP-Request gültig ist.
	 * Werden ein {@link LoginCache} und die Zugangsdaten als Bytes übergeben, so wird der Cache bei Anmeldungen an einem
	 * Schema ohne Datenbank-Login genutzt: Ein gültiger Eintrag ersetzt die Prüfung des Kennworts und die Ableitung des
	 * AES-Schlüssels, eine erfolgreiche Prüfung wird eingetragen.
	 *
	 * @param username      der Benutzername
	 * @param password      das Kennwort
	 * @param path          der Pfad aus dem HTTP-Request
	 * @param credentials   die Bytes der Zugangsdaten, aus denen Benutzername und Kennwort stammen, oder ein leeres Array
	 * @param loginCache    der Anmelde-Cache oder null, wenn kein Cache genutzt werden soll
	 *
	 * @return der Benutzerprincipal, falls der Login gültig ist, sonst null
	 *
	 * @throws ApiOperationException   im Fehlerfall
	 */
	public static BenutzerApiPrincipal login(final String username, final String password, final String path, final byte[] credentials,
			final LoginCache loginCache)
			throws ApiOperationException {
		if (path == null) {
			return null;
		}

		// Prüfe auf illegale Zugriffe die mit "/index.php" beginnen und lehne den Zugriff ab
		if (path.startsWith("/index.php")) {
			return null;
		}

		// Prüfe, ob die Pfade "admin", "/debug/" oder "/openapi/" angefragt werden. Hier erfolgt immer ein anonymer Zugriff und keine Überprüfung über die DB
		boolean isAnonymous = path.matches("/app(/.*)?") || path.matches("/admin(/.*)?") || path.matches("/debug(/.*)?") || path.matches("/openapi/.*");
		// Prüfe, ob aufgrund der Konfiguration ein anonymer Zugriff auf den SVWS-Client ermöglicht werden soll
		if ((!SVWSKonfiguration.get().isEnableClientProtection())
				&& (path.matches("/") || path.matches("/.*\\.html")
						|| path.matches("/.*\\.js") || path.matches("/.*\\.js.map") || path.matches("/js/.*")
						|| path.matches("/.*\\.css") || path.matches("/.*\\.css.map") || path.matches("/css/.*")
						|| path.matches("/fonts/.*")
						|| path.matches("/.*\\.ico") || path.matches("/.*\\.png")
						|| path.matches("/assets/.*"))) {
			isAnonymous = true;
		}

		// Spezieller DB-Zugriff für "/api/schema/root/" - Hier muss eine Anmeldung mit einem DB-Passwort erfolgen, da Operationen direkt das Schema manipulieren
		final boolean isDBAuthentication = path.matches("/api/schema/root/.*")
				|| path.matches("/api/privileged/.*")
				|| path.matches("/api/schema/liste/.*")
				|| path.matches("/api/schema/create/.*")
				|| path.matches("/api/schema/import/.*")
				|| path.matches("/api/schema/export/.*")
				|| path.matches("/api/schema/update/.*")
				|| path.matches("/api/schema/migrate/.*");

		// Bestimme das Schema, auf welches zugegriffen wird anhand des aktuellen Pfades - gehe zunächst davon aus, dass kein Schema gewählt ist
		String schema = "";
		if ((!isAnonymous) && (!isDBAuthentication)) {
			final var pathelements = path.split("/");
			if ((pathelements.length > 2) && ("".equals(pathelements[0])) && (("db".equals(pathelements[1])) || ("dav".equals(pathelements[1])))) {
				schema = pathelements[2].replace("%20", " ");
			} else if ((pathelements.length > 3) && ("".equals(pathelements[0])) && ("api".equals(pathelements[1])) && ("external".equals(pathelements[2]))) {
				schema = pathelements[3].replace("%20", " ");
			}
		}

		// Erzeuge ggf. einen anonymen Principal
		if (isAnonymous && (!isDBAuthentication)) {
			return new BenutzerApiPrincipal();
		}

		// Prüfe, ob ein Zugriff als Root auf das DBMS nötig ist
		if (isDBAuthentication) {
			return loginUsingDBAuthentication(username, password, path, schema);
		}

		// Konfiguration zum Datenbankschema laden
		DBConfig config = SVWSKonfiguration.get().getDBConfig(schema);

		// Auf die "/status/", "/config/", "/api/common/" und "/types/" URLs muss auch ohne Schema zugegriffen werden können
		final boolean isPathWithoutSchema = path.matches("/status/.*") || path.matches("/config/.*") || path.matches("/api/common/.*")
			|| path.matches("/types/.*");
		if ((config == null) && isPathWithoutSchema) {
			return new BenutzerApiPrincipal();
		}

		// Datenbankschema existiert nicht
		if (config == null) {
			throw new ApiOperationException(Status.FORBIDDEN, "Das Datenbank-Schema existiert nicht.");
		}

		// Prüfe, ob das Datenbankschema ggf. gesperrt ist.
		if (config.getDBSchema() != null) {
			if (SVWSKonfiguration.get().isDeactivatedSchema(config.getDBSchema())) {
				throw new ApiOperationException(Status.SERVICE_UNAVAILABLE,
						"Datenbank-Schema ist zur Zeit deaktiviert, da es fehlerhaft ist. Bitte wenden Sie sich an Ihren System-Administrator.");
			}
			if (SVWSKonfiguration.get().isLockedSchema(config.getDBSchema())) {
				throw new ApiOperationException(Status.SERVICE_UNAVAILABLE,
						"Datenbank-Schema ist zur Zeit aufgrund von internen Operationen gesperrt. Der Zugriff kann später nochmals versucht werden.");
			}
		}

		if (config.useDBLogin()) {
			// Setze den übergebene Benutzername und das Kennwort auch für die Datenbankverbindung, falls die DB-Konfiguration eine Anmeldung per SVWS-Benutzer vorsieht
			config = config.switchUser(PersistenceUnits.SVWS_DB, username, password);
		}
		try {
			final Benutzer user = Benutzer.create(config);
			user.setUsername(username);
			user.setPassword(password);

			// Melde den Benutzer aus dem Anmelde-Cache oder über die Prüfung des Kennworts an
			final Optional<UserPermissions> permissions = authenticate(user, password, config, credentials, loginCache);
			if (permissions.isEmpty()) {
				return null;
			}

			// Lese die Stammdaten der Schule ein und setze diese beim Benutzer-Objekt
			try (DBEntityManager conn = user.getEntityManager()) {
				user.schuleSetStammdaten(DataSchuleStammdaten.getStammdatenForLogin(conn));
			} catch (@SuppressWarnings("unused") final ApiOperationException aoe) {
				Logger.global().logLn(
						"Es können bei der Anmeldung noch keine Daten zur Schule eingelesen werden. Bitte prüfen Sie, ob das Schema \"%s\" bereits initialisiert wurde."
								.formatted(user.getConfig().getDBSchema()));
			}

			// Bestimme die Benutzerkompetenzen. Bei einer Anmeldung mit Datenbank-Zugangsdaten werden sie aus der Datenbank gelesen,
			// ansonsten werden Admin-Eigenschaft und Kompetenzen aus der Anmeldung übernommen.
			if (config.useDBLogin()) {
				DBBenutzerUtils.leseKompetenzen(user);
			} else {
				DBBenutzerUtils.leseKompetenzen(user, permissions.get());
			}

			return new BenutzerApiPrincipal(user);
		} catch (final DBException de) {
			// Bei einer Anmeldung mit Datenbank-Zugangsdaten kann eine abgelehnte Anmeldung an der Datenbank vorliegen. Ansonsten
			// erfolgt der Datenbankzugriff mit den Zugangsdaten des Servers und ein Fehler ist keine fehlgeschlagene Anmeldung.
			if (config.useDBLogin() && !(de instanceof DBConnectionException)) {
				return null;
			}
			throwApiOperationExceptionDBAccess(de, MELDUNG_DB_ZUGRIFF);
		} catch (final PersistenceException pe) {
			if (config.useDBLogin() && !DBConnectionException.istVerbindungsfehler(pe)) {
				throw pe;
			}
			throwApiOperationExceptionDBAccess(pe, MELDUNG_DB_ZUGRIFF);
		}
		// nicht erreichbar, da throwApiOperationExceptionDBAccess immer eine Exception wirft
		return null;
	}


	/**
	 * Authentifiziert den Benutzer. Ist der Anmelde-Cache nutzbar und liegt ein gültiger Eintrag vor, so werden
	 * dessen Daten übernommen. Ansonsten wird das Kennwort gegen die Datenbank geprüft und eine erfolgreiche
	 * Anmeldung bei nutzbarem Cache eingetragen.
	 *
	 * @param user          der Benutzer mit dem Benutzernamen und dem Kennwort aus dem Request
	 * @param password      das Kennwort
	 * @param config        die Datenbank-Konfiguration des Schemas
	 * @param credentials   die Bytes der Zugangsdaten oder ein leeres Array
	 * @param loginCache    der Anmelde-Cache oder null
	 *
	 * @return die bei der Anmeldung aus der Datenbank bestimmten Berechtigungen des Benutzers, wenn er authentifiziert ist,
	 *         sonst ein leeres Optional
	 *
	 * @throws DBException   falls nicht auf die Datenbank zugegriffen werden kann
	 */
	static Optional<UserPermissions> authenticate(
			final Benutzer user,
			final String password,
			final DBConfig config,
			final byte[] credentials,
			final LoginCache loginCache) throws DBException {
		final LoginCache cache = isLoginCacheUsable(config, credentials, loginCache) ? loginCache : null;
		final Optional<LoginCacheHit> treffer = (cache == null) ? Optional.empty() : cache.check(config, credentials);
		if (treffer.isPresent()) {
			applyCachedLogin(user, treffer.get());
			return Optional.of(treffer.get().permissions());
		}
		return verifyPasswordAndCache(user, password, config, credentials, cache);
	}


	/**
	 * Prüft, ob die Anmeldung über den Anmelde-Cache laufen darf: Es gibt einen Cache, die Zugangsdaten liegen
	 * als Bytes vor, und es handelt sich nicht um eine Anmeldung mit Datenbank-Zugangsdaten.
	 *
	 * @param config        die Datenbank-Konfiguration des Schemas
	 * @param credentials   die Bytes der Zugangsdaten oder ein leeres Array
	 * @param loginCache    der Anmelde-Cache oder null
	 *
	 * @return true, wenn der Anmelde-Cache genutzt werden kann
	 */
	private static boolean isLoginCacheUsable(final DBConfig config, final byte[] credentials, final LoginCache loginCache) {
		return (loginCache != null) && (credentials != null) && (credentials.length > 0) && !config.useDBLogin();
	}


	/**
	 * Übernimmt die Daten einer früheren Anmeldung, die der Anmelde-Cache gegen die Datenbank als noch gültig
	 * bestätigt hat. Die Prüfung des Kennworts und die Ableitung des AES-Schlüssels entfallen.
	 *
	 * @param user      der Benutzer
	 * @param hit       der Treffer im Anmelde-Cache
	 */
	private static void applyCachedLogin(final Benutzer user, final LoginCacheHit hit) {
		user.setUsername(hit.username());
		user.setId(hit.idUser());
		user.setIdLehrer(hit.idLehrer());
		user.setAES(hit.aes());
	}


	/**
	 * Prüft das Kennwort gegen den Passwort-Hash aus der Datenbank und erzeugt nach erfolgreicher Prüfung den
	 * benutzerspezifischen AES-Schlüssel. Ist ein Anmelde-Cache übergeben, so wird die Anmeldung mit dem geprüften
	 * Passwort-Hash eingetragen.
	 *
	 * @param user          der Benutzer
	 * @param password      das Kennwort
	 * @param config        die Datenbank-Konfiguration des Schemas
	 * @param credentials   die Bytes der Zugangsdaten
	 * @param cache         der Anmelde-Cache oder null, wenn nicht eingetragen werden soll
	 *
	 * @return die Berechtigungen des Benutzers aus der Prüfung, wenn das Kennwort gültig ist, sonst ein leeres Optional
	 *
	 * @throws DBException   falls nicht auf die Datenbank zugegriffen werden kann
	 */
	private static Optional<UserPermissions> verifyPasswordAndCache(
			final Benutzer user,
			final String password,
			final DBConfig config,
			final byte[] credentials,
			final LoginCache cache) throws DBException {
		final DBBenutzerUtils.PasswordCheck pruefung = DBBenutzerUtils.pruefePasswort(user, password);
		if (pruefung == null) {
			return Optional.empty();
		}
		user.setUsername(pruefung.username());
		user.setAES();
		if (cache != null) {
			cache.put(config, credentials, new LoginCacheEntry(user.getId(), user.getUsername(), user.getAES(), pruefung.passwordHash()));
		}
		return Optional.of(pruefung.permissions());
	}

}
