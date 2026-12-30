package de.svws_nrw.data.benutzer;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import de.svws_nrw.config.SVWSKonfiguration;
import de.svws_nrw.core.logger.LogLevel;
import de.svws_nrw.core.logger.Logger;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.core.types.benutzer.BenutzerTyp;
import de.svws_nrw.data.ThrowingFunction;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.DBConfig;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.DBException;
import de.svws_nrw.db.dto.current.views.benutzer.DTOViewBenutzerAnmeldung;
import de.svws_nrw.db.dto.current.views.benutzer.DTOViewBenutzerKompetenz;
import de.svws_nrw.db.dto.current.views.benutzer.DTOViewBenutzerdetails;
import de.svws_nrw.db.login.UserPermissions;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.db.utils.ApiUtils;
import de.svws_nrw.ext.jbcrypt.BCrypt;
import jakarta.persistence.PersistenceException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;


/**
 * Diese Klasse stellt allgemeine Methoden bezüglich eines Datenbank-Benutzers zur Verfügung.
 */
public final class DBBenutzerUtils {

	/** Die Meldung bei einem internen Fehler, dessen Ursache nur im Server-Log steht */
	static final String MESSAGE_INTERNAL_ERROR =
			"Es ist ein interner Serverfehler aufgetreten. Weitere Informationen finden sie im Log des SVWS-Servers.";

	private DBBenutzerUtils() {
		throw new IllegalStateException("Instantiation of " + DBBenutzerUtils.class.getName() + " not allowed");
	}

	/**
	 * Diese Methode liest die Kompetenzen des Benutzers ein und speichert diese Information
	 * bei dem übergebenen Benutzer-Objekt.
	 * Anmerkung: Diese Methode benutzt dabei die DTO-Klasse DTOUsers, weshalb sie nicht in
	 * die Klasse Benutzer integriert werden kann.
	 *
	 * @param user   der Benutzer dessen Kompetenzen eingelesen werden sollen
	 *
	 * @throws DBException   wenn ein Verbindungsfehler auftritt
	 */
	public static void leseKompetenzen(final Benutzer user) throws DBException {
		user.getKompetenzen().clear();
		try (DBEntityManager conn = user.getEntityManager()) {
			// Bestimme den Benutzer in der Datenbank
			final DTOViewBenutzerdetails dbBenutzer = conn.queryList(DTOViewBenutzerdetails.QUERY_BY_BENUTZERNAME, DTOViewBenutzerdetails.class,
					user.getUsername()).stream().findFirst().orElse(null);
			if (dbBenutzer == null) {
				return;
			}
			final Long idLehrer = (dbBenutzer.Typ == BenutzerTyp.LEHRER) ? dbBenutzer.TypID : null;
			leseKompetenzen(conn, user, dbBenutzer.ID, Boolean.TRUE.equals(dbBenutzer.IstAdmin), idLehrer);
		}
	}


	/**
	 * Diese Methode übernimmt die Kompetenzen des Benutzers, dessen ID, Lehrer-ID und Berechtigungen bereits bei der
	 * Anmeldung aus der Datenbank bestimmt wurden. Die Benutzerdetails und Kompetenzen werden dabei nicht erneut gelesen,
	 * nur bei Lehrern die funktionsbezogenen Rechte.
	 *
	 * @param user          der Benutzer, bei dem die ID und ggf. die Lehrer-ID gesetzt sind
	 * @param permissions   die bei der Anmeldung gelesenen Berechtigungen des Benutzers
	 *
	 * @throws DBException   wenn ein Verbindungsfehler auftritt
	 */
	public static void leseKompetenzen(final Benutzer user, final UserPermissions permissions) throws DBException {
		user.getKompetenzen().clear();
		addKompetenzen(user, permissions.istAdmin(), permissions.idsKompetenzen().stream().sorted());
		if (user.getIdLehrer() != null) {
			try (DBEntityManager conn = user.getEntityManager()) {
				leseLehrerfunktionen(conn, user, user.getIdLehrer());
			}
		}
	}


	private static void leseKompetenzen(final DBEntityManager conn, final Benutzer user, final long idBenutzer, final boolean istAdmin,
			final Long idLehrer) {
		addKompetenzen(user, istAdmin, conn.queryList(DTOViewBenutzerKompetenz.QUERY_BY_BENUTZER_ID, DTOViewBenutzerKompetenz.class, idBenutzer)
				.stream().map(komp -> komp.Kompetenz_ID));
		if (idLehrer != null) {
			leseLehrerfunktionen(conn, user, idLehrer);
		}
	}


	private static void addKompetenzen(final Benutzer user, final boolean istAdmin, final Stream<Long> idsKompetenzen) {
		if (istAdmin) {
			user.getKompetenzen().add(BenutzerKompetenz.ADMIN);
		}
		idsKompetenzen.map(id -> BenutzerKompetenz.getByID((int) (long) id))
				.filter(komp -> (komp != null) && (komp != BenutzerKompetenz.KEINE))
				.forEach(komp -> user.getKompetenzen().add(komp));
	}


	private static void leseLehrerfunktionen(final DBEntityManager conn, final Benutzer user, final long idLehrer) {
		// Funktionsbezogene Rechte bei Lehrern
		final int typ = BenutzerTyp.LEHRER.id;
		final List<Long> idsKlassenleitung = DataBenutzerDaten.getKlassenVonKlassenleitungen(conn, typ, idLehrer);
		final List<Long> idsAbteilungsleitung = DataBenutzerDaten.getKlassenVonAbteilungsleitungen(conn, typ, idLehrer);
		user.setKlassenIDs(Stream.concat(idsKlassenleitung.stream(), idsAbteilungsleitung.stream()).distinct().toList());
		user.setLeitungsfunktionen(DataBenutzerDaten.getLeitungsfunktionen(conn, typ, idLehrer));
		user.setAbteilungenKlassenIDs(idsAbteilungsleitung);
		user.setAbiturjahrgaenge(DataBenutzerDaten.getBeratungslehrerAbiturjahrgaenge(conn, typ, idLehrer));
	}


	/**
	 * Das Ergebnis einer erfolgreichen Prüfung des Kennworts.
	 *
	 * @param username       der ggf. in Bezug auf Groß- und Kleinschreibung korrigierte Benutzername
	 * @param passwordHash   der Passwort-Hash aus der Datenbank, gegen den geprüft wurde, oder null, falls kein Kennwort gesetzt ist
	 *                       bzw. die Anmeldung mit Datenbank-Zugangsdaten erfolgt
	 * @param permissions    die Berechtigungen des Benutzers (bei Datenbank-Zugangsdaten keine, da nicht bestimmt)
	 */
	public record PasswordCheck(String username, String passwordHash, UserPermissions permissions) {

		/**
		 * Liefert eine Textdarstellung ohne Passwort-Hash, damit dieser nicht in Logs gelangt.
		 *
		 * @return die Textdarstellung
		 */
		@Override
		public String toString() {
			return "PasswordCheck[username=" + username + "]";
		}

	}


	/**
	 * Prüft, ob das übergebene Passwort bei dem übergebenen Benutzer gültig ist.
	 *
	 * Anmerkung: Diese Methode benutzt dabei die DTO-Klasse DTOUsers, weshalb sie nicht in
	 * die Klasse Benutzer integriert werden kann.
	 *
	 * @param user        der Benutzer, bei dem das Kennwort geprüft werden soll
	 * @param password    das zu prüfende Kennwort
	 *
	 * @return der ggf. in Bezug auf Groß- und Kleinschreibung korrigierte Benutzername und der geprüfte Passwort-Hash,
	 *         falls das Kennwort gültig ist, und ansonsten null
	 *
	 * @throws DBException   wenn ein Verbindungsfehler auftritt
	 */
	public static PasswordCheck pruefePasswort(final Benutzer user, final String password) throws DBException {
		if (user.getUsername() == null) {
			return null;
		}
		try (DBEntityManager conn = user.getEntityManager()) {
			if (conn.useDBLogin()) {
				return new PasswordCheck(user.getUsername(), null, UserPermissions.NONE);
			}
			// Bestimme den Benutzer, wobei die Groß- und Kleinschreibung des Benutzernamens nicht beachtet wird
			final List<DTOViewBenutzerAnmeldung> treffer = conn.queryList("SELECT e FROM DTOViewBenutzerAnmeldung e WHERE LOWER(e.Benutzername) = LOWER(?1)",
					DTOViewBenutzerAnmeldung.class, user.getUsername());
			final DTOViewBenutzerAnmeldung dbBenutzer = getBenutzerByName(treffer, user.getUsername());
			if (dbBenutzer == null) {
				return null;
			}
			// Überprüfe das Benutzerkennwort
			final String pwHash = dbBenutzer.PasswordHash;
			user.setId(dbBenutzer.ID);
			user.setIdLehrer((dbBenutzer.Typ == BenutzerTyp.LEHRER) ? dbBenutzer.TypID : null);
			if ((password == null) || ("".equals(password))) {
				if ((pwHash == null) || ("".equals(pwHash))) {
					return new PasswordCheck(dbBenutzer.Benutzername, pwHash, getPermissions(dbBenutzer));
				}
				return null;
			}
			if ((pwHash == null) || ("".equals(pwHash))) {
				return null;
			}
			if (BCrypt.checkpw(password, pwHash)) {
				return new PasswordCheck(dbBenutzer.Benutzername, pwHash, getPermissions(dbBenutzer));
			}
			return null;
		} catch (final PersistenceException e) {
			throw new DBException("Fehler beim Lesen der Benutzertabelle: " + e.getMessage(), e);
		}
	}


	/**
	 * Wählt aus den Benutzern, deren Name ohne Beachtung der Groß- und Kleinschreibung übereinstimmt, den anzumeldenden
	 * Benutzer aus. Ein Benutzer mit exakt gleicher Schreibweise hat Vorrang. Ansonsten wird ein Benutzer nur gewählt,
	 * wenn er eindeutig ist.
	 *
	 * @param treffer    die Benutzer mit übereinstimmendem Namen
	 * @param username   der angegebene Benutzername
	 *
	 * @return der Benutzer oder null, falls keiner oder keiner eindeutig gefunden wurde
	 */
	private static DTOViewBenutzerAnmeldung getBenutzerByName(final List<DTOViewBenutzerAnmeldung> treffer, final String username) {
		for (final DTOViewBenutzerAnmeldung benutzer : treffer) {
			if (username.equals(benutzer.Benutzername)) {
				return benutzer;
			}
		}
		return (treffer.size() == 1) ? treffer.getFirst() : null;
	}


	/**
	 * Bestimmt die Berechtigungen aus dem bei der Anmeldung gelesenen Datensatz des Benutzers.
	 *
	 * @param dbBenutzer   der Datensatz aus der View für die Anmeldung
	 *
	 * @return die Admin-Eigenschaft und die IDs der Kompetenzen des Benutzers
	 */
	static UserPermissions getPermissions(final DTOViewBenutzerAnmeldung dbBenutzer) {
		final Set<Long> idsKompetenzen = ((dbBenutzer.Kompetenzen == null) || dbBenutzer.Kompetenzen.isBlank()) ? Set.of()
				: Arrays.stream(dbBenutzer.Kompetenzen.split(",")).map(id -> Long.valueOf(id.trim())).collect(Collectors.toUnmodifiableSet());
		return new UserPermissions(Boolean.TRUE.equals(dbBenutzer.IstAdmin), idsKompetenzen);
	}



	/**
	 * Ermittelt den aktuellen SVWS-Benutzer anhand des HTTP-Requests.
	 *
	 * @param request   das HTTP-Request-Objekt
	 * @param mode      der benötigte Server-Mode für den API-Zugriff
	 *
	 * @return der aktuelle SVWS-Benutzer
	 *
	 * @throws ApiOperationException   im Fehlerfall
	 */
	private static Benutzer getSVWSUser(final HttpServletRequest request, final ServerMode mode) throws ApiOperationException {
		if (!mode.checkServerMode(SVWSKonfiguration.get().getServerMode())) {
			throw new ApiOperationException(Status.SERVICE_UNAVAILABLE,
					"Der Dienst ist noch nicht verfügbar, da er sich zur Zeit noch in der Entwicklung befindet (Stand: %s).".formatted(mode.name()));
		}
		if (request.getUserPrincipal() instanceof final BenutzerApiPrincipal openAPIPrincipal) {
			final Benutzer user = openAPIPrincipal.getUser();
			if (user == null) {
				return null;
			}
			final DBConfig config = user.getConfig();
			if ((config == null) || (config.getDBSchema() == null)) {
				return user;
			}
			final String path = request.getRequestURI();
			if (path == null) {
				throw new ApiOperationException(Status.SERVICE_UNAVAILABLE, "Der Dienst ist noch nicht verfügbar, da kein gültiger Pfad angegeben wurde.");
			}
			final boolean allowDeactivatedSchema = path.matches("/api/schema/import/.*") || path.matches("/api/schema/migrate/.*")
					|| path.matches("/api/schema/create/.*");
			if (SVWSKonfiguration.get().isDeactivatedSchema(config.getDBSchema()) && !allowDeactivatedSchema) {
				throw new ApiOperationException(Status.SERVICE_UNAVAILABLE,
						"Datenbank-Schema ist zur Zeit deaktviert, da es fehlerhaft ist. Bitte wenden Sie sich an Ihren System-Administrator.");
			}
			if (SVWSKonfiguration.get().isLockedSchema(config.getDBSchema())) {
				throw new ApiOperationException(Status.SERVICE_UNAVAILABLE,
						"Datenbank-Schema ist zur Zeit aufgrund von internen Operationen gesperrt. Der Zugriff kann später nochmals versucht werden.");
			}
			return user;
		}
		return null;
	}

	/**
	 * Ermittelt den aktuellen SVWS-Benutzer anhand des HTTP-Requests und überprüft, ob der Benutzer
	 * entweder Admin-Rechte oder eine der übergebenen Kompetenzen besitzt.
	 *
	 * @param request       das HTTP-Request-Objekt
	 * @param mode          der benötigte Server-Mode für den API-Zugriff
	 * @param kompetenzen   die zu prüfenden Kompetenzen
	 *
	 * @return der aktuelle SVWS-Benutzer, falls ein Benutzer mit der Kompetenz angemeldet ist
	 *
	 * @throws ApiOperationException   Ist kein Benutzer angemeldet oder besitzt nicht die erforderliche Kompetenz,
	 *                                 so wird eine ApiOperationException mit dem HTTP Status Code FORBIDDEN (403) generiert
	 */
	public static Benutzer getSVWSUser(final HttpServletRequest request, final ServerMode mode, final BenutzerKompetenz... kompetenzen)
			throws ApiOperationException {
		final Benutzer user = getSVWSUser(request, mode);
		final Set<BenutzerKompetenz> setKompetenzen = new HashSet<>(Arrays.asList(kompetenzen));
		if ((user == null) || ((!setKompetenzen.contains(BenutzerKompetenz.KEINE)) && (!user.pruefeKompetenz(setKompetenzen)))) {
			throw new ApiOperationException(Status.FORBIDDEN);
		}
		return user;
	}

	/**
	 * Ermittelt den aktuellen SVWS-Benutzer anhand des HTTP-Requests und überprüft, ob der Benutzer
	 * entweder Admin-Rechte oder einer der übergebenen Kompetenzen besitzt. Erlaubt wird auch der Zugriff von
	 * dem Benutzer mit der übergebenen Benutzer-ID.
	 *
	 * @param request       das HTTP-Request-Objekt
	 * @param mode          der benötigte Server-Mode für den API-Zugriff
	 * @param user_id       die zu prüfende Benutzer-ID (ist dies die ID des angemeldeten Benutzers?)
	 * @param kompetenzen   die zu prüfenden Kompetenzen
	 *
	 * @return der aktuelle SVWS-Benutzer, falls ein Benutzer mit der Kompetenz angemeldet ist
	 *
	 * @throws ApiOperationException   Ist kein Benutzer angemeldet oder besitzt nicht die erforderliche Kompetenz,
	 *                                 so wird eine ApiOperationException mit dem HTTP Status Code FORBIDDEN (403) generiert
	 */
	private static Benutzer getSVWSUserAllowSelf(final HttpServletRequest request, final ServerMode mode, final long user_id,
			final BenutzerKompetenz... kompetenzen) throws ApiOperationException {
		final Benutzer user = getSVWSUser(request, mode);
		final Set<BenutzerKompetenz> setKompetenzen = new HashSet<>(Arrays.asList(kompetenzen));
		if ((user == null) || ((!setKompetenzen.contains(BenutzerKompetenz.KEINE)) && (!user.pruefeKompetenz(setKompetenzen)) && (user.getId() != user_id))) {
			throw new ApiOperationException(Status.FORBIDDEN);
		}
		return user;
	}


	/**
	 * Ermittelt den aktuellen SVWS-Benutzer anhand des HTTP-Requests und überprüft, ob der Benutzer
	 * entweder Admin-Rechte oder einer der übergebenen Kompetenzen besitzt. Erlaubt wird auch der Zugriff von
	 * dem Benutzer mit der übergebenen Benutzer-ID.
	 *
	 * @param request       das HTTP-Request-Objekt
	 * @param mode          der benötigte Server-Mode für den API-Zugriff
	 * @param idLehrer      die zu prüfende Lehrer-ID (ist der angemeldetet Benutzer Lehrer und dies seine Lehrer-ID?)
	 * @param kompetenzen   die zu prüfenden Kompetenzen
	 *
	 * @return der aktuelle SVWS-Benutzer, falls ein Benutzer mit der Kompetenz angemeldet ist
	 *
	 * @throws ApiOperationException   Ist kein Benutzer angemeldet oder besitzt nicht die erforderliche Kompetenz,
	 *                                 so wird eine ApiOperationException mit dem HTTP Status Code FORBIDDEN (403) generiert
	 */
	private static Benutzer getSVWSUserAllowSelfLehrer(final HttpServletRequest request, final ServerMode mode, final long idLehrer,
			final BenutzerKompetenz... kompetenzen) throws ApiOperationException {
		final Benutzer user = getSVWSUser(request, mode);
		final Set<BenutzerKompetenz> setKompetenzen = new HashSet<>(Arrays.asList(kompetenzen));
		if ((user == null)
				|| ((!setKompetenzen.contains(BenutzerKompetenz.KEINE)) && (!user.pruefeKompetenz(setKompetenzen)) && (user.getIdLehrer() != idLehrer))) {
			throw new ApiOperationException(Status.FORBIDDEN);
		}
		return user;
	}


	/**
	 * Diese Methode setzt das Attribut "connection" bei dem übergebenen Request.
	 *
	 * TODO Perspektivisch soll diese Methode an dieser Stelle überflüssig werden. Dafür müsste aber die
	 * Funktionalität bezüglich der Benutzer aus dieser Klasse in einen Filter ausgelagert werden,
	 * was ein größerer Umbau wäre. Siehe hierfür auch {@link ContainerRequestFilter}.
	 *
	 *
	 * @param request    der HTTP-request
	 * @param conn       die zu hinterlegende Datenbank-Verbindung
	 */
	private static void setRequestAttributeConnection(final HttpServletRequest request, final DBEntityManager conn) {
		if (request.getAttribute("connection") != null) {
			throw new IllegalStateException("Dem Request ist bereits eine Datenbank-Verbindung zugewiesen. Eine doppelte Zuweisung ist nicht zulässig.");
		}
		request.setAttribute("connection", conn);
	}


	/**
	 * Ermittelt den aktuellen SVWS-Benutzer anhand des HTTP-Requests und überprüft, ob der Benutzer
	 * entweder Admin-Rechte oder eine der übergebenen Kompetenzen besitzt. Anschließend wird eine
	 * {@link DBEntityManager} Instanz für den Datenbankzugriff zurückgegeben.
	 *
	 * @param request       das HTTP-Request-Objekt
	 * @param mode          der benötigte Server-Mode für den API-Zugriff
	 * @param kompetenzen   die zu prüfenden Kompetenzen
	 *
	 * @return die Datenbankverbindung für den aktuellen SVWS-Benutzer, falls ein Benutzer mit der Kompetenz angemeldet ist
	 *
	 * @throws ApiOperationException   Ist kein Benutzer angemeldet oder besitzt nicht die erforderliche Kompetenz,
	 *                                 so wird eine ApiOperationException mit dem HTTP Status Code FORBIDDEN (403) generiert
	 */
	public static DBEntityManager getDBConnection(final HttpServletRequest request, final ServerMode mode, final BenutzerKompetenz... kompetenzen)
			throws ApiOperationException {
		try {
			final var conn = getSVWSUser(request, mode, kompetenzen).getEntityManager();
			setRequestAttributeConnection(request, conn);
			return conn;
		} catch (final DBException e) {
			throw new ApiOperationException(Status.FORBIDDEN, e, "Fehler beim Aufbau der Datenbank-Verbindung.");
		}
	}


	/**
	 * Ermittelt den aktuellen SVWS-Benutzer anhand des HTTP-Requests und überprüft, ob der Benutzer
	 * entweder Admin-Rechte oder eine der übergebenen Kompetenzen besitzt. Erlaubt wird auch der Zugriff von
	 * dem Benutzer mit der übergebenen Benutzer-ID.
	 * Anschließend wird eine {@link DBEntityManager} Instanz für den Datenbankzugriff zurückgegeben.
	 *
	 * @param request       das HTTP-Request-Objekt
	 * @param mode          der benötigte Server-Mode für den API-Zugriff
	 * @param user_id       die zu prüfende Benutzer-ID (ist dies die ID des angemeldeten Benutzers?)
	 * @param kompetenzen   die zu prüfenden Kompetenzen
	 *
	 * @return die Datenbankverbindung für den aktuellen SVWS-Benutzer, falls ein Benutzer mit der Kompetenz angemeldet ist
	 *
	 * @throws ApiOperationException   Ist kein Benutzer angemeldet oder besitzt nicht die erforderliche Kompetenz,
	 *                                 so wird eine ApiOperationException mit dem HTTP Status Code FORBIDDEN (403) generiert
	 */
	public static DBEntityManager getDBConnectionAllowSelf(final HttpServletRequest request, final ServerMode mode, final long user_id,
			final BenutzerKompetenz... kompetenzen) throws ApiOperationException {
		try {
			final var conn = getSVWSUserAllowSelf(request, mode, user_id, kompetenzen).getEntityManager();
			setRequestAttributeConnection(request, conn);
			return conn;
		} catch (final DBException e) {
			throw new ApiOperationException(Status.FORBIDDEN, e, "Fehler beim Aufbau der Datenbank-Verbindung.");
		}
	}


	/**
	 * Ermittelt den aktuellen SVWS-Benutzer anhand des HTTP-Requests und überprüft, ob der Benutzer
	 * entweder Admin-Rechte oder eine der übergebenen Kompetenzen besitzt. Erlaubt wird auch der Zugriff von
	 * dem Benutzer mit der übergebenen Benutzer-ID.
	 * Anschließend wird eine {@link DBEntityManager} Instanz für den Datenbankzugriff zurückgegeben.
	 *
	 * @param request       das HTTP-Request-Objekt
	 * @param mode          der benötigte Server-Mode für den API-Zugriff
	 * @param idLehrer      die zu prüfende Lehrer-ID (ist der angemeldetet Benutzer Lehrer und dies seine Lehrer-ID?)
	 * @param kompetenzen   die zu prüfenden Kompetenzen
	 *
	 * @return die Datenbankverbindung für den aktuellen SVWS-Benutzer, falls ein Benutzer mit der Kompetenz angemeldet ist
	 *
	 * @throws ApiOperationException   Ist kein Benutzer angemeldet oder besitzt nicht die erforderliche Kompetenz,
	 *                                 so wird eine ApiOperationException mit dem HTTP Status Code FORBIDDEN (403) generiert
	 */
	public static DBEntityManager getDBConnectionAllowSelfLehrer(final HttpServletRequest request, final ServerMode mode, final long idLehrer,
			final BenutzerKompetenz... kompetenzen) throws ApiOperationException {
		try {
			final var conn = getSVWSUserAllowSelfLehrer(request, mode, idLehrer, kompetenzen).getEntityManager();
			setRequestAttributeConnection(request, conn);
			return conn;
		} catch (final DBException e) {
			throw new ApiOperationException(Status.FORBIDDEN, e, "Fehler beim Aufbau der Datenbank-Verbindung.");
		}
	}


	/**
	 * Erstellt die Response zu einer Exception, welche bei der Ausführung einer Aufgabe aufgetreten ist. Interne Fehler werden mit ihrer Ursache
	 * im Server-Log protokolliert. Bei unerwarteten Exceptions enthält die Response nur einen allgemeinen Hinweis und keine Details, die ggf.
	 * sensible Daten beinhalten könnten.
	 *
	 * @param e   die Exception
	 *
	 * @return die Response
	 */
	private static Response getErrorResponse(final Exception e) {
		if (e instanceof final ApiOperationException aoe) {
			if ((aoe.getStatus() == Status.INTERNAL_SERVER_ERROR) && (aoe.getCause() != null)) {
				logInternalError(aoe);
			}
			return aoe.getResponse();
		}
		logInternalError(e);
		return new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e, MESSAGE_INTERNAL_ERROR, MediaType.TEXT_PLAIN).getResponse();
	}


	/**
	 * Protokolliert einen internen Fehler mit Stacktrace im Server-Log.
	 *
	 * @param e   die Exception
	 */
	private static void logInternalError(final Exception e) {
		final StringWriter sw = new StringWriter();
		e.printStackTrace(new PrintWriter(sw, true));
		Logger.global().logLn(LogLevel.ERROR, "Unerwarteter Serverfehler: " + e.getMessage() + System.lineSeparator() + sw);
	}


	/**
	 * Führt die übergebene Aufgabe auf der Datenbank aus und gibt bei Erfolg die Response der Aufgabe zurück.
	 * Hierfür wird der aktuelle SVWS-Benutzer anhand des HTTP-Requests ermittelt und überprüft, ob der
	 * Benutzer entweder Admin-Rechte oder eine der übergebenen Kompetenzen besitzt.
	 *
	 * @param task          die auszuführende Aufgabe
	 * @param request       das HTTP-Request-Objekt
	 * @param mode          der benötigte Server-Mode für den API-Zugriff
	 * @param kompetenzen   die zu prüfenden Kompetenzen
	 *
	 * @return die Response zu der Aufgabe
	 */
	public static Response run(final Callable<Response> task, final HttpServletRequest request,
			final ServerMode mode, final BenutzerKompetenz... kompetenzen) {
		try {
			getSVWSUser(request, mode, kompetenzen);
			return task.call();
		} catch (final Exception e) {
			return getErrorResponse(e);
		}
	}


	/**
	 * Führt die übergebene Aufgabe auf der Datenbank aus und gibt bei Erfolg die Response der Aufgabe zurück.
	 * Hierfür wird der aktuelle SVWS-Benutzer anhand des HTTP-Requests ermittelt und überprüft, ob der
	 * Benutzer entweder Admin-Rechte oder eine der übergebenen Kompetenzen besitzt. Die
	 * dabei erstellte {@link DBEntityManager}-Instanz wird dabei für den Datenbankzugriff genutzt.
	 *
	 * Wichtig: Es wird keine Transaktion für die Aufgabe erzeugt. Dies muss von der Aufgabe gemacht werden.
	 *
	 * @param task          die auszuführende Aufgabe
	 * @param request       das HTTP-Request-Objekt
	 * @param mode          der benötigte Server-Mode für den API-Zugriff
	 * @param kompetenzen   die zu prüfenden Kompetenzen
	 *
	 * @return die Response zu der Aufgabe
	 */
	public static Response runWithoutTransaction(final ThrowingFunction<DBEntityManager, Response> task, final HttpServletRequest request,
			final ServerMode mode, final BenutzerKompetenz... kompetenzen) {
		try (DBEntityManager conn = getDBConnection(request, mode, kompetenzen)) {
			return task.applyThrows(conn);
		} catch (final Exception e) {
			return getErrorResponse(e);
		}
	}


	/**
	 * Führt die übergebene Aufgabe auf der Datenbank aus und gibt bei Erfolg die Response der Aufgabe zurück.
	 * Hierbei wird die übergebene {@link DBEntityManager}-Instanz wird für den Datenbankzugriff genutzt.
	 *
	 * Wichtig: Eine Transaktion für die Aufgabe wird erzeugt und von dieser Methode gehandhabt!
	 *
	 * @param task          die auszuführende Aufgabe
	 * @param conn          die Datenbank-Verbindung
	 *
	 * @return die Response zu der Aufgabe
	 */
	public static Response runWithTransaction(final ThrowingFunction<DBEntityManager, Response> task, final DBEntityManager conn) {
		try {
			conn.transactionBegin();
			final Response response = task.applyThrows(conn);
			conn.transactionCommitOrThrow();
			return response;
		} catch (final Exception e) {
			return getErrorResponse(e);
		} finally {
			// Perform a rollback if necessary
			conn.transactionRollbackOrThrow();
		}
	}


	/**
	 * Führt die übergebene Aufgabe auf der Datenbank aus und gibt bei Erfolg die Response der Aufgabe zurück.
	 * Hierfür wird der aktuelle SVWS-Benutzer anhand des HTTP-Requests ermittelt und überprüft, ob der
	 * Benutzer entweder Admin-Rechte oder eine der übergebenen Kompetenzen besitzt. Die
	 * dabei erstellte {@link DBEntityManager}-Instanz wird dabei für den Datenbankzugriff genutzt.
	 *
	 * Wichtig: Eine Transaktion für die Aufgabe wird erzeugt und von dieser Methode gehandhabt!
	 *
	 * @param task          die auszuführende Aufgabe
	 * @param request       das HTTP-Request-Objekt
	 * @param mode          der benötigte Server-Mode für den API-Zugriff
	 * @param kompetenzen   die zu prüfenden Kompetenzen
	 *
	 * @return die Response zu der Aufgabe
	 */
	public static Response runWithTransaction(final ThrowingFunction<DBEntityManager, Response> task, final HttpServletRequest request,
			final ServerMode mode, final BenutzerKompetenz... kompetenzen) {
		try (DBEntityManager conn = getDBConnection(request, mode, kompetenzen)) {
			return runWithTransaction(task, conn);
		} catch (final ApiOperationException e) {
			return e.getResponse();
		}
	}


	/**
	 * Führt die übergebene Aufgabe auf der Datenbank aus und gibt bei Erfolg die Response der Aufgabe zurück.
	 * Im Fehlerfall wird eine SimpleOperationRespose zurückgegeben.
	 * Hierfür wird der aktuelle SVWS-Benutzer anhand des HTTP-Requests ermittelt und überprüft, ob der
	 * Benutzer entweder Admin-Rechte oder eine der übergebenen Kompetenzen besitzt. Die
	 * dabei erstellte {@link DBEntityManager}-Instanz wird dabei für den Datenbankzugriff genutzt.
	 *
	 * Wichtig: Eine Transaktion für die Aufgabe wird erzeugt und von dieser Methode gehandhabt!
	 *
	 * @param task          die auszuführende Aufgabe
	 * @param request       das HTTP-Request-Objekt
	 * @param mode          der benötigte Server-Mode für den API-Zugriff
	 * @param kompetenzen   die zu prüfenden Kompetenzen
	 *
	 * @return die Response zu der Aufgabe
	 */
	public static Response runWithTransactionOnErrorSimpleResponse(final ThrowingFunction<DBEntityManager, Response> task, final HttpServletRequest request,
			final ServerMode mode, final BenutzerKompetenz... kompetenzen) {
		try (DBEntityManager conn = getDBConnection(request, mode, kompetenzen)) {
			try {
				conn.transactionBegin();
				final Response response = task.applyThrows(conn);
				conn.transactionCommitOrThrow();
				return response;
			} catch (final Exception e) {
				return ApiUtils.getSimpleResponseWithStacktrace(e);
			} finally {
				// Perform a rollback if necessary
				conn.transactionRollbackOrThrow();
			}
		} catch (final ApiOperationException aoe) {
			return ApiUtils.getSimpleResponseWithStacktrace(aoe);
		}
	}


	/**
	 * Führt die übergebene Aufgabe auf der Datenbank aus und gibt bei Erfolg die Response der Aufgabe zurück.
	 * Hierfür wird der aktuelle SVWS-Benutzer anhand des HTTP-Requests ermittelt und überprüft, ob der
	 * Benutzer entweder Admin-Rechte oder eine der übergebenen Kompetenzen besitzt.
	 * Bei dieser Methode wird auch der Zugriff von dem Benutzer mit der übergebenen Benutzer-ID erlaubt.
	 * Die dabei erstellte {@link DBEntityManager}-Instanz wird dabei für den Datenbankzugriff genutzt.
	 *
	 * Wichtig: Eine Transaktion für die Aufgabe wird erzeugt und von dieser Methode gehandhabt!
	 *
	 * @param task          die auszuführende Aufgabe
	 * @param request       das HTTP-Request-Objekt
	 * @param mode          der benötigte Server-Mode für den API-Zugriff
	 * @param user_id       die zu prüfende Benutzer-ID (ist dies die ID des angemeldeten Benutzers?)
	 * @param kompetenzen   die zu prüfenden Kompetenzen
	 *
	 * @return die Response zu der Aufgabe
	 */
	public static Response runWithTransactionAllowSelf(final ThrowingFunction<DBEntityManager, Response> task, final HttpServletRequest request,
			final ServerMode mode, final long user_id, final BenutzerKompetenz... kompetenzen) {
		try (DBEntityManager conn = getDBConnectionAllowSelf(request, mode, user_id, kompetenzen)) {
			return runWithTransaction(task, conn);
		} catch (final ApiOperationException e) {
			return e.getResponse();
		}
	}


	/**
	 * Führt die übergebene Aufgabe auf der Datenbank aus und gibt bei Erfolg die Response der Aufgabe zurück.
	 * Hierfür wird der aktuelle SVWS-Benutzer anhand des HTTP-Requests ermittelt und überprüft, ob der
	 * Benutzer entweder Admin-Rechte oder eine der übergebenen Kompetenzen besitzt.
	 * Bei dieser Methode wird auch der Zugriff von dem Benutzer mit der übergebenen Benutzer-ID erlaubt.
	 * Die dabei erstellte {@link DBEntityManager}-Instanz wird dabei für den Datenbankzugriff genutzt.
	 *
	 * Wichtig: Eine Transaktion für die Aufgabe wird erzeugt und von dieser Methode gehandhabt!
	 *
	 * @param task          die auszuführende Aufgabe
	 * @param request       das HTTP-Request-Objekt
	 * @param mode          der benötigte Server-Mode für den API-Zugriff
	 * @param idLehrer      die zu prüfende Lehrer-ID (ist der angemeldetet Benutzer Lehrer und dies seine Lehrer-ID?)
	 * @param kompetenzen   die zu prüfenden Kompetenzen
	 *
	 * @return die Response zu der Aufgabe
	 */
	public static Response runWithTransactionAllowSelfLehrer(final ThrowingFunction<DBEntityManager, Response> task, final HttpServletRequest request,
			final ServerMode mode, final long idLehrer, final BenutzerKompetenz... kompetenzen) {
		try (DBEntityManager conn = getDBConnectionAllowSelfLehrer(request, mode, idLehrer, kompetenzen)) {
			return runWithTransaction(task, conn);
		} catch (final ApiOperationException e) {
			return e.getResponse();
		}
	}


}
