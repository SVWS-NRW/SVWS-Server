package de.svws_nrw.data.benutzer;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import de.svws_nrw.asd.types.lehrer.LehrerLeitungsfunktion;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.base.crypto.AESCBC;
import de.svws_nrw.base.crypto.AESException;
import de.svws_nrw.core.data.benutzer.BenutzerAllgemeinCredentials;
import de.svws_nrw.core.data.benutzer.BenutzerDaten;
import de.svws_nrw.core.data.benutzer.BenutzerLehrerCredentials;
import de.svws_nrw.core.data.benutzer.BenutzergruppeDaten;
import de.svws_nrw.core.data.benutzer.LehrerCredentialsOhneBenutzerEintrag;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.core.types.benutzer.BenutzerTyp;
import de.svws_nrw.data.DataManager;
import de.svws_nrw.data.Responses;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.gost.DTOGostJahrgangBeratungslehrer;
import de.svws_nrw.db.dto.current.schild.benutzer.DTOBenutzer;
import de.svws_nrw.db.dto.current.schild.benutzer.DTOBenutzerAllgemein;
import de.svws_nrw.db.dto.current.schild.benutzer.DTOBenutzerKompetenz;
import de.svws_nrw.db.dto.current.schild.benutzer.DTOBenutzerMail;
import de.svws_nrw.db.dto.current.schild.benutzer.DTOBenutzergruppe;
import de.svws_nrw.db.dto.current.schild.benutzer.DTOBenutzergruppenKompetenz;
import de.svws_nrw.db.dto.current.schild.benutzer.DTOBenutzergruppenMitglied;
import de.svws_nrw.db.dto.current.schild.erzieher.DTOSchuelerErzieherAdresse;
import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassenLeitung;
import de.svws_nrw.db.dto.current.schild.lehrer.DTOLehrer;
import de.svws_nrw.db.dto.current.schild.lehrer.DTOSchulleitung;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.dto.current.schild.schule.DTOAbteilungen;
import de.svws_nrw.db.dto.current.schild.schule.DTOAbteilungsKlassen;
import de.svws_nrw.db.dto.current.schild.schule.DTOEigeneSchule;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.dto.current.svws.auth.DTOCredentials;
import de.svws_nrw.db.dto.current.views.benutzer.DTOViewBenutzerdetails;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.benutzer.BenutzerKompetenzImplikationen;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Diese Klasse erweitert den abstrakten {@link DataManager} für den
 * Core-DTO {@link BenutzerDaten}.
 */
public final class DataBenutzerDaten extends DataManager<Long> {

	private static final String strBenutzerMitIDExistiertNicht = "Der Benutzer mit der ID existiert nicht.";

	private final BenutzerKompetenzZuordnung<DTOBenutzerKompetenz> kompetenzZuordnung;

	/**
	 * Erstellt einen neuen {@link DataManager} für den Core-DTO
	 * {@link BenutzerDaten}.
	 *
	 * @param conn   die Datenbank-Verbindung für den Datenbankzugriff
	 */
	public DataBenutzerDaten(final DBEntityManager conn) {
		super(conn);
		this.kompetenzZuordnung = new BenutzerKompetenzZuordnung<>(
				conn,
				DTOBenutzerKompetenz.class,
				DTOBenutzerKompetenz::new,
				this::getDTO,
				this::istKompetenzZulaessig,
				this::getBezeichnungenGruppenByIdKompetenz,
				"Die ID des zu ändernden Benutzers bzw IDs der Kompetenzen darf bzw. dürfen nicht null sein.");
	}

	/**
	 * Lambda-Ausdruck zum Umwandeln eines Datenbank-DTOs
	 * {@link DTOViewBenutzerdetails} in einen Core-DTO {@link BenutzerDaten}.
	 */
	private final Function<DTOViewBenutzerdetails, BenutzerDaten> dtoMapper = (final DTOViewBenutzerdetails b) -> {
		final BenutzerDaten daten = new BenutzerDaten();
		daten.id = b.ID;
		daten.typ = b.Typ.id;
		daten.typID = b.TypID;
		daten.anzeigename = b.AnzeigeName;
		daten.name = b.Benutzername;
		daten.istAdmin = (b.IstAdmin != null) && b.IstAdmin;
		daten.idCredentials = b.credentialID;
		return daten;
	};

	/**
	 * Lambda-Ausdruck zum Umwandeln eines Datenbank-DTOs {@link DTOBenutzergruppe}
	 * in einen Core-DTO {@link BenutzergruppeDaten}.
	 */
	private final Function<DTOBenutzergruppe, BenutzergruppeDaten> dtoMapperGruppe = (final DTOBenutzergruppe b) -> {
		final BenutzergruppeDaten daten = new BenutzergruppeDaten();
		daten.id = b.ID;
		daten.bezeichnung = b.Bezeichnung;
		daten.istAdmin = (b.IstAdmin != null) && b.IstAdmin;
		return daten;
	};

	/**
	 * Bestimmt das DTO für den Benutzer aus der Datenbank.
	 *
	 * @param id   die ID des Benutzers
	 *
	 * @return das DTO
	 */
	private DTOViewBenutzerdetails getDTO(final Long id) throws ApiOperationException {
		if (id == null) {
			throw new ApiOperationException(Status.NOT_FOUND, "Die ID des zu ändernden Benutzers darf nicht null sein.");
		}
		final DTOViewBenutzerdetails benutzer = conn.queryByKey(DTOViewBenutzerdetails.class, id);
		if (benutzer == null) {
			throw new ApiOperationException(Status.NOT_FOUND, strBenutzerMitIDExistiertNicht);
		}
		return benutzer;
	}

	/**
	 * Bestimmt die Anzahl der administrativen Gruppen, welche dem aktuellen
	 * Benutzer administrative Rechte verleihen.
	 *
	 * @return die Anzahl der Gruppen über die der Benutzer administrative
	 *         Berechtigungen hat
	 */
	private int getAnzahlAdminGruppen() {
		// Ermittle die administrativen Gruppen des aktuellen Benutzers
		final List<DTOBenutzergruppe> bgs = conn.queryList(
				"SELECT bg FROM DTOBenutzergruppenMitglied bgm JOIN DTOBenutzergruppe bg "
						+ "ON bgm.Gruppe_ID = bg.ID and bgm.Benutzer_ID= ?1 and bg.IstAdmin= ?2 ",
				DTOBenutzergruppe.class,
				conn.getUser().getId(), true);
		return bgs.size();
	}

	/**
	 * Bestimmt zu jeder Kompetenz, die dem Benutzer über seine Benutzergruppen vererbt wird,
	 * die Bezeichnungen der vererbenden Benutzergruppen.
	 *
	 * @param idBenutzer   die ID des Benutzers
	 *
	 * @return die Bezeichnungen der vererbenden Benutzergruppen je ID der vererbten Kompetenz
	 */
	private Map<Long, List<String>> getBezeichnungenGruppenByIdKompetenz(final Long idBenutzer) {
		final var idsGruppen = conn.queryList(DTOBenutzergruppenMitglied.QUERY_BY_BENUTZER_ID, DTOBenutzergruppenMitglied.class, idBenutzer).stream()
				.map(m -> m.Gruppe_ID)
				.toList();
		if (idsGruppen.isEmpty()) {
			return Map.of();
		}

		final Map<Long, String> bezeichnungByIdGruppe = conn.queryByKeyList(DTOBenutzergruppe.class, idsGruppen).stream()
				.collect(Collectors.toMap(g -> g.ID, g -> g.Bezeichnung));
		return conn.queryList(DTOBenutzergruppenKompetenz.QUERY_LIST_BY_GRUPPE_ID, DTOBenutzergruppenKompetenz.class, idsGruppen).stream()
				.collect(Collectors.groupingBy(k -> k.Kompetenz_ID,
						Collectors.mapping(k -> bezeichnungByIdGruppe.get(k.Gruppe_ID), Collectors.toList())));
	}

	/**
	 * Überprüft für die Schulform die Zulässigkeit der Kompetenzen, die einem Objekt hinzugefügt bzw. entzogen werden.
	 *
	 * @param idsKompetenzen   die IDs der Kompetenzen
	 *
	 * @return true, wenn alle Kompetenzen zulässig sind, sonst false
	 *
	 */
	private boolean istKompetenzZulaessig(final List<Long> idsKompetenzen) throws ApiOperationException {
		// Überprüfe die Zulässigkeit der Kompetenzen für die Schulform
		final DTOEigeneSchule schule = conn.querySingle(DTOEigeneSchule.class);
		if (schule == null) {
			throw new ApiOperationException(Status.NOT_FOUND, "Keine Schule angelegt.");
		}
		final Schulform schulform = Schulform.data().getWertBySchluessel(schule.SchulformNr);
		final DTOSchuljahresabschnitte schuljahresabschnitt = conn.queryByKey(DTOSchuljahresabschnitte.class, schule.Schuljahresabschnitts_ID);
		if (schuljahresabschnitt == null) {
			throw new ApiOperationException(Status.NOT_FOUND, "Kein gültiger Schuljahresabschnitt vorhanden.");
		}

		final List<BenutzerKompetenz> bks = new ArrayList<>();
		for (final Long idKompetenz : idsKompetenzen) {
			bks.add(BenutzerKompetenz.getByID(idKompetenz));
		}

		for (final BenutzerKompetenz bk : bks) {
			if (!bk.hatSchulform(schuljahresabschnitt.Jahr, schulform)) {
				throw new ApiOperationException(Status.FORBIDDEN, "Die Kompetenz " + bk.daten.bezeichnung + " ist für die Schulform "
						+ schulform.daten(schuljahresabschnitt.Jahr).text + " nicht zulässig.");
			}
		}
		return true;
	}


	/**
	 * Setzt für die angegebene Benutzer-ID den Benutzer administrativ.
	 *
	 * @param id   die ID des Benutzers
	 *
	 * @return bei Erfolg eine HTTP-Response 200
	 *
	 * @throws ApiOperationException   im Fehlerfall
	 */
	public Response addAdmin(final Long id) throws ApiOperationException {
		if (id == null) {
			throw new ApiOperationException(Status.NOT_FOUND, "Die ID des zu ändernden Benutzers darf nicht null sein.");
		}
		final DTOBenutzer benutzer = conn.queryByKey(DTOBenutzer.class, id);
		if (benutzer == null) {
			throw new ApiOperationException(Status.NOT_FOUND, strBenutzerMitIDExistiertNicht);
		}
		if (benutzer.IstAdmin) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Der Benutzer hat bereits administrative Rechte.");
		}
		benutzer.IstAdmin = true;
		conn.transactionPersist(benutzer);
		return Response.status(Status.OK).build();
	}

	/**
	 * Setzt für die angegebene Benutzer-ID die Benutzerkompetenzen. Zusätzlich werden die Kompetenzen gesetzt,
	 * welche von den übergebenen Kompetenzen vorausgesetzt werden (siehe {@link BenutzerKompetenzImplikationen}).
	 * Bereits gesetzte Kompetenzen werden übersprungen.
	 *
	 * @param id               die ID des Benutzers
	 * @param idsKompetenzen   die IDs der Kompetenzen
	 *
	 * @return bei Erfolg eine HTTP-Response 200 mit den aufsteigend sortierten IDs aller danach gesetzten Kompetenzen,
	 *         d. h. der übergebenen Kompetenzen und ihrer Voraussetzungen
	 */
	public Response addKompetenzen(final Long id, final List<Long> idsKompetenzen) {
		return Responses.ok(kompetenzZuordnung.add(id, idsKompetenzen));
	}


	/**
	 * Überprüfe, ob der Benutzername gesetzt ist und nicht bereits vergeben ist.
	 *
	 * @param benutzername   der Benutzername
	 *
	 * @throws ApiOperationException   im Fehlerfall
	 */
	private void pruefeBenutzernameGueltig(final String benutzername) throws ApiOperationException {
		pruefeBenutzernameFormat(benutzername);
		pruefeBenutzernameFrei(benutzername, null);
	}


	/**
	 * Überprüfe, ob der Benutzername gesetzt ist und keine unzulässigen Leerzeichen enthält.
	 *
	 * @param benutzername   der Benutzername
	 *
	 * @throws ApiOperationException   im Fehlerfall
	 */
	private static void pruefeBenutzernameFormat(final String benutzername) throws ApiOperationException {
		// Überprüfe, ob der Benutzername gesetzt ist
		if ((benutzername == null) || (benutzername.isBlank())) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Ein leerer Benutzername ist nicht zulässig!");
		}
		// Überprüfe auf Whitespace-Characters am Anfang und am Ende des Benutzernamens
		if (!benutzername.equals(benutzername.trim())) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Leerzeichen und ähnliches sind am Anfang und am Ende des Benutzernamens nicht erlaubt.");
		}
		// Überprüfe auf Leerzeichen und Tabs im Benutzernamen
		if (!benutzername.matches("\\S+")) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Leerzeichen und Tabs sind im Benutzernamen nicht zulässig.");
		}
	}


	/**
	 * Überprüfe, ob der Benutzername nicht bereits vergeben ist. Dabei werden die Credentials mit
	 * der übergebenen ID nicht berücksichtigt, z.B. wenn diese selbst umbenannt werden sollen.
	 *
	 * @param benutzername              der Benutzername
	 * @param idCredentialsAusgenommen  die ID der nicht zu berücksichtigenden Credentials oder null
	 *
	 * @throws ApiOperationException   im Fehlerfall
	 */
	private void pruefeBenutzernameFrei(final String benutzername, final Long idCredentialsAusgenommen) throws ApiOperationException {
		final Set<String> benutzernamenLowerCase = conn.queryAll(DTOCredentials.class).stream()
				.filter(cred -> (cred.Benutzername != null) && ((idCredentialsAusgenommen == null) || (cred.ID != idCredentialsAusgenommen)))
				.map(cred -> cred.Benutzername.toLowerCase(Locale.GERMAN)).collect(Collectors.toSet());
		if (benutzernamenLowerCase.contains(benutzername.toLowerCase(Locale.GERMAN))) {
			throw new ApiOperationException(Status.CONFLICT,
					"Der Benutzername ist bereits vergeben bzw. es existiert ein Benutzername, der sich nur in Groß- und Kleinschreibung unterscheidet.");
		}
	}


	/**
	 * Überprüfe, ob der Benutzername und das Kennwort gesetzt sind und der Benutzername nicht bereits vergeben ist.
	 *
	 * @param benutzername   der Benutzername
	 * @param password       das Kennwort
	 *
	 * @throws ApiOperationException   im Fehlerfall
	 */
	private void pruefeBenutzernameUndKennwortGueltig(final String benutzername, final String password) throws ApiOperationException {
		pruefeKennwortGueltig(password);
		pruefeBenutzernameGueltig(benutzername);
	}


	/**
	 * Überprüfe, ob das Kennwort gesetzt ist.
	 *
	 * @param password   das Kennwort
	 *
	 * @throws ApiOperationException   im Fehlerfall
	 */
	private static void pruefeKennwortGueltig(final String password) throws ApiOperationException {
		if ((password == null) || (password.isBlank())) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Ein leeres Kennwort ist nicht zulässig!");
		}
	}


	/**
	 * Erstellt einen neuen Benutzer
	 *
	 * @param cred   Das JSON-Objekt mit den Daten für Credentials-Objekt
	 *
	 * @return Eine Response mit dem neuen Benutzer
	 *
	 * @throws ApiOperationException   im Fehlerfall
	 */
	public Response createBenutzerAllgemein(final BenutzerAllgemeinCredentials cred) throws ApiOperationException {
		DTOBenutzerAllgemein benutzer_allg = null;
		DTOBenutzer benutzer = null;
		DTOCredentials credential = null;

		// Überprüfe, ob der Benutzername und das Kennwort gesetzt sind und der Benutzername nicht bereits vergeben ist.
		pruefeBenutzernameUndKennwortGueltig(cred.benutzername, cred.password);

		// Bestimme die ID des Benutzers / Credentials / BenutzerAllgemeins
		final long idBenutzerAllgemein = conn.transactionGetNextID(DTOBenutzerAllgemein.class);
		final long idCredential = conn.transactionGetNextID(DTOCredentials.class);
		final long idBenutzer = conn.transactionGetNextID(DTOBenutzer.class);

		// Zuerst die Credentials anlegen ...
		credential = new DTOCredentials(idCredential, cred.benutzername);
		credential.PasswordHash = Benutzer.erstellePasswortHash(cred.password);
		conn.transactionPersist(credential);
		conn.transactionFlush();

		// ... dann die Informationen zum allgemeinen Benutzer mit den Credentials verknüpft ...
		benutzer_allg = new DTOBenutzerAllgemein(idBenutzerAllgemein);
		benutzer_allg.AnzeigeName = cred.anzeigename.isBlank() ? cred.benutzername : cred.anzeigename;
		benutzer_allg.CredentialID = idCredential;
		conn.transactionPersist(benutzer_allg);
		conn.transactionFlush();

		// ... und dann das Benutzer-Objekt anlegen, welches auf den allgemeinen Benutzer verweist
		benutzer = new DTOBenutzer(idBenutzer, BenutzerTyp.ALLGEMEIN, false);
		benutzer.Allgemein_ID = idBenutzerAllgemein;
		conn.transactionPersist(benutzer);

		final BenutzerDaten daten = new BenutzerDaten();
		daten.id = idBenutzer;
		daten.typ = BenutzerTyp.ALLGEMEIN.id;
		daten.typID = benutzer_allg.ID;
		daten.anzeigename = benutzer_allg.AnzeigeName;
		daten.name = credential.Benutzername;
		daten.istAdmin = (benutzer.IstAdmin != null) && benutzer.IstAdmin;
		daten.idCredentials = credential.ID;
		return Response.status(Status.OK).type(MediaType.APPLICATION_JSON).entity(daten).build();
	}

	/**
	 * Erstellt einen neuen Benutzer mit dem Benutzertyp Erzieher
	 *
	 * @return Eine Response mit dem neuen Benutzer
	 */
	public Response createBenutzerErzieher() {
		throw new UnsupportedOperationException();
	}

	/**
	 * Erstellt einen neuen Benutzer mit dem Benutzertyp Lehrer
	 *
	 * @param cred   die Credentials für den neu zu erstellenden Lehrer-Benutzer
	 *
	 * @return Eine Response mit dem neuen Benutzer
	 *
	 * @throws ApiOperationException   wenn ein Fehler auftritt
	 */
	public Response createBenutzerLehrer(final BenutzerLehrerCredentials cred) throws ApiOperationException {
		// Überprüfe, ob das Kennwort und der Benutzername gesetzt sind und der Benutzername keine unzulässigen Leerzeichen enthält
		pruefeKennwortGueltig(cred.password);
		pruefeBenutzernameFormat(cred.benutzername);

		// Bestimme den Lehrer mit der angegebenen ID aus der Datenbank
		final DTOLehrer lehrer = conn.queryByKey(DTOLehrer.class, cred.idLehrer);
		if (lehrer == null) {
			throw new ApiOperationException(Status.NOT_FOUND, "Kein Lehrer mit der angegebenen ID gefunden!");
		}

		// Prüfe, ob für den Lehrer mit der angegebenen ID bereits ein Benutzer angelegt wurde, wenn nicht, dann muss ein neuer Benutzer angelegt werden
		DTOBenutzer benutzer = conn.queryList(DTOBenutzer.QUERY_BY_LEHRER_ID, DTOBenutzer.class, cred.idLehrer).stream().findFirst().orElse(null);
		if (benutzer != null) {
			throw new ApiOperationException(Status.CONFLICT, "Es ist bereits ein Lehrer-Benutzer mit der angegebenen ID vorhanden!");
		}

		// Prüfe, ob der Benutzername nicht bereits vergeben ist. Bereits vorhandene Credentials des Lehrers werden dabei nicht berücksichtigt,
		// da diese wiederverwendet werden und der Benutzername somit beibehalten oder geändert werden kann.
		pruefeBenutzernameFrei(cred.benutzername, lehrer.CredentialID);

		final long idBenutzer = conn.transactionGetNextID(DTOBenutzer.class);
		benutzer = new DTOBenutzer(idBenutzer, BenutzerTyp.LEHRER, false);
		benutzer.Lehrer_ID = cred.idLehrer;
		conn.transactionPersist(benutzer);

		// Prüfe, ob dem Benutzer bereits Credentials zugeordnet sind, wenn ja, dann werden diese mit dem übergebenen Benutzernamen
		// überschrieben. Wenn nicht, dann werden neue angelegt
		DTOCredentials credential;
		if (lehrer.CredentialID == null) {
			final long idCredential = conn.transactionGetNextID(DTOCredentials.class);
			credential = new DTOCredentials(idCredential, cred.benutzername);
		} else {
			credential = conn.queryByKey(DTOCredentials.class, lehrer.CredentialID);
			credential.Benutzername = cred.benutzername;
		}
		credential.PasswordHash = Benutzer.erstellePasswortHash(cred.password);
		conn.transactionPersist(credential);
		conn.transactionFlush();

		if (lehrer.CredentialID == null) {
			lehrer.CredentialID = credential.ID;
			conn.transactionPersist(lehrer);
			conn.transactionFlush();
		}

		return get(idBenutzer);
	}

	/**
	 * Bestimmt die bereits vorhandenen Credentials der Lehrer, denen noch kein Lehrer-Benutzer zugeordnet ist.
	 * Diese werden beim Anlegen eines Lehrer-Benutzers wiederverwendet.
	 *
	 * @return die Liste der Einträge mit Lehrer-ID, Credential-ID und Benutzername
	 */
	public List<LehrerCredentialsOhneBenutzerEintrag> getLehrerCredentialsOhneBenutzer() {
		final List<DTOLehrer> lehrerMitCredentials = conn.queryAll(DTOLehrer.class).stream().filter(l -> l.CredentialID != null).toList();
		if (lehrerMitCredentials.isEmpty()) {
			return new ArrayList<>();
		}
		final Set<Long> idsLehrerMitBenutzer = conn.queryList(DTOBenutzer.QUERY_LIST_BY_LEHRER_ID, DTOBenutzer.class,
				lehrerMitCredentials.stream().map(l -> l.ID).toList()).stream().map(b -> b.Lehrer_ID).collect(Collectors.toSet());
		final List<DTOLehrer> lehrerOhneBenutzer = lehrerMitCredentials.stream().filter(l -> !idsLehrerMitBenutzer.contains(l.ID)).toList();
		if (lehrerOhneBenutzer.isEmpty()) {
			return new ArrayList<>();
		}
		final Map<Long, DTOCredentials> mapCredentials = conn.queryByKeyList(DTOCredentials.class, lehrerOhneBenutzer.stream().map(l -> l.CredentialID).toList())
				.stream().collect(Collectors.toMap(c -> c.ID, c -> c));
		final List<LehrerCredentialsOhneBenutzerEintrag> result = new ArrayList<>();
		for (final DTOLehrer lehrer : lehrerOhneBenutzer) {
			final DTOCredentials credentials = mapCredentials.get(lehrer.CredentialID);
			if ((credentials == null) || (credentials.Benutzername == null)) {
				continue;
			}
			final LehrerCredentialsOhneBenutzerEintrag eintrag = new LehrerCredentialsOhneBenutzerEintrag();
			eintrag.idLehrer = lehrer.ID;
			eintrag.idCredentials = credentials.ID;
			eintrag.benutzername = credentials.Benutzername;
			result.add(eintrag);
		}
		return result;
	}

	/**
	 * Erstellt einen neuen Benutzer mit dem Benutzertyp Lehrer
	 *
	 * @return Eine Response mit dem neuen Benutzer
	 */
	public Response createBenutzerSchueler() {
		throw new UnsupportedOperationException();
	}

	@Override
	public Response getAll() {
		return this.getList();
	}

	@Override
	public Response getList() {
		throw new UnsupportedOperationException();
	}


	/**
	 * Bestimmt die Menge der Klassen-IDs, welche dem Benutzer als Klassenleitungen zugeordnet sind.
	 * Bei einem Benutzer-Typ der nicht Lehrer ist, wird eine leere Liste zurückgegeben.
	 *
	 * @param conn          die aktuelle Datenbankverbindung
	 * @param typBenutzer   der Typ des Benutzer
	 * @param idBenutzer    die ID des Benutzers in Abhängigkeit vom Typ
	 *
	 * @return die Liste der Klassen-IDs
	 */
	public static List<Long> getKlassenVonKlassenleitungen(final DBEntityManager conn, final int typBenutzer, final long idBenutzer) {
		// Nur Lehrer-Benutzer können funktionsbezogene Kompetenzen haben.
		if (typBenutzer != BenutzerTyp.LEHRER.id) {
			return new ArrayList<>();
		}
		// Bestimme die Klassen mit Klassenlehrern oder Abteilungsleiterrechten ...
		final List<DTOKlassenLeitung> klassenleitungen = conn.queryList(DTOKlassenLeitung.QUERY_BY_LEHRER_ID, DTOKlassenLeitung.class, idBenutzer);
		return klassenleitungen.stream().map(kl -> kl.Klassen_ID).distinct().toList();
	}


	/**
	 * Bestimmt die Menge der Klassen-IDs, welche dem Benutzer aufgrund von Abteilungsleitungen zugeordnet sind.
	 * Bei einem Benutzer-Typ der nicht Lehrer ist, wird eine leere Liste zurückgegeben.
	 *
	 * @param conn          die aktuelle Datenbankverbindung
	 * @param typBenutzer   der Typ des Benutzer
	 * @param idBenutzer    die ID des Benutzers in Abhängigkeit vom Typ
	 *
	 * @return die Liste der Klassen-IDs
	 */
	public static List<Long> getKlassenVonAbteilungsleitungen(final DBEntityManager conn, final int typBenutzer, final long idBenutzer) {
		// Nur Lehrer-Benutzer können Leitungsfunktionen haben.
		if (typBenutzer != BenutzerTyp.LEHRER.id) {
			return new ArrayList<>();
		}
		// Bestimme die Klassen-IDs aus den Abteilungsinformationen - eine Unterscheidung anhand des Schuljahresabschnittes ist hier nicht nötig
		final List<Long> listAbteilungsIDs = conn.queryList(DTOAbteilungen.QUERY_BY_ABTEILUNGSLEITER_ID, DTOAbteilungen.class, idBenutzer)
				.stream().map(a -> a.ID).toList();
		if (listAbteilungsIDs.isEmpty()) {
			return new ArrayList<>();
		}
		final List<DTOAbteilungsKlassen> listAbteilungenKlassen =
				conn.queryList(DTOAbteilungsKlassen.QUERY_LIST_BY_ABTEILUNG_ID, DTOAbteilungsKlassen.class, listAbteilungsIDs);
		return listAbteilungenKlassen.stream().map(ak -> ak.Klassen_ID).distinct().toList();
	}


	/**
	 * Bestimmt die Menge der Klassen-IDs, welche dem Benutzer aufgrund von Klassenleitungen und Abteilungsleitungen zugeordnet sind.
	 * Bei einem Benutzer-Typ der nicht Lehrer ist, wird eine leere Liste zurückgegeben.
	 *
	 * @param conn          die aktuelle Datenbankverbindung
	 * @param typBenutzer   der Typ des Benutzer
	 * @param idBenutzer    die ID des Benutzers in Abhängigkeit vom Typ
	 *
	 * @return die Liste der Klassen-IDs
	 */
	public static List<Long> getKlassenFunktionsbezogen(final DBEntityManager conn, final int typBenutzer, final long idBenutzer) {
		return Stream.concat(
				getKlassenVonKlassenleitungen(conn, typBenutzer, idBenutzer).stream(),
				getKlassenVonAbteilungsleitungen(conn, typBenutzer, idBenutzer).stream()
		).distinct().toList();
	}


	/**
	 * Gibt die Liste der aktuellen Leitungsfunktionen des Lehrers mit der angegebenen ID zurück.
	 *
	 * @param conn          die aktuelle Datenbankverbindung
	 * @param typBenutzer   der Typ des Benutzer
	 * @param idBenutzer    die ID des Benutzers in Abhängigkeit vom Typ
	 *
	 * @return die aktuellen Leitungsfunktionen
	 */
	public static List<LehrerLeitungsfunktion> getLeitungsfunktionen(final DBEntityManager conn, final int typBenutzer, final long idBenutzer) {
		// Nur Lehrer-Benutzer können Leitungsfunktionen haben.
		if (typBenutzer != BenutzerTyp.LEHRER.id) {
			return new ArrayList<>();
		}
		final List<DTOSchulleitung> schulleitungsfunktionen = conn.queryList(DTOSchulleitung.QUERY_BY_LEHRERID, DTOSchulleitung.class, idBenutzer);
		final List<LehrerLeitungsfunktion> result = new ArrayList<>();
		for (final DTOSchulleitung slf : schulleitungsfunktionen) {
			final LocalDateTime von = ((slf.Von == null) ? LocalDate.of(1900, 1, 1) : LocalDate.parse(slf.Von)).atStartOfDay();
			final LocalDateTime bis = ((slf.Bis == null) ? LocalDate.of(9999, 12, 31) : LocalDate.parse(slf.Bis)).atTime(23, 59, 59);
			final LocalDateTime jetzt = LocalDateTime.now(ZoneId.of("Europe/Berlin"));
			final LehrerLeitungsfunktion funktion = LehrerLeitungsfunktion.data().getWertByIDOrNull(slf.LeitungsfunktionID);
			if ((funktion != null) && (von.compareTo(jetzt) <= 0) && (jetzt.compareTo(bis) <= 0)) {
				result.add(funktion);
			}
		}
		return result;
	}


	/**
	 * Gibt die Liste der IDs der aktuellen Leitungsfunktionen des Lehrers mit der angegebenen ID zurück.
	 *
	 * @param schuljahr     das aktuelle Schuljahr der Schule
	 * @param conn          die aktuelle Datenbankverbindung
	 * @param typBenutzer   der Typ des Benutzer
	 * @param idBenutzer    die ID des Benutzers in Abhängigkeit vom Typ
	 *
	 * @return die IDs der aktuellen Leitungsfunktionen
	 */
	public static List<Long> getLeitungsfunktionenIDs(final int schuljahr, final DBEntityManager conn, final int typBenutzer, final long idBenutzer) {
		return getLeitungsfunktionen(conn, typBenutzer, idBenutzer).stream().map(l -> l.daten(schuljahr).id).toList();
	}


	/**
	 * Gibt die Liste der Abiturjahrgänge des Lehrers mit der angegebenen ID zurück.
	 *
	 * @param conn          die aktuelle Datenbankverbindung
	 * @param typBenutzer   der Typ des Benutzer
	 * @param idBenutzer    die ID des Benutzers in Abhängigkeit vom Typ
	 *
	 * @return die Liste der Abiturjahrgänge
	 */
	public static List<Integer> getBeratungslehrerAbiturjahrgaenge(final DBEntityManager conn, final int typBenutzer, final long idBenutzer) {
		// Nur Lehrer-Benutzer können Beratungslehrer sein.
		if (typBenutzer != BenutzerTyp.LEHRER.id) {
			return new ArrayList<>();
		}
		final List<DTOGostJahrgangBeratungslehrer> dtos =
				conn.queryList(DTOGostJahrgangBeratungslehrer.QUERY_BY_LEHRER_ID, DTOGostJahrgangBeratungslehrer.class, idBenutzer);
		final List<Integer> result = new ArrayList<>();
		for (final DTOGostJahrgangBeratungslehrer dto : dtos) {
			result.add(dto.Abi_Jahrgang);
		}
		return result;
	}


	private BenutzerDaten getInternal(final long id) throws ApiOperationException {
		// Lese die Informationen zu den Gruppen ein
		final List<Long> gruppenIDs = conn.queryList(DTOBenutzergruppenMitglied.QUERY_BY_BENUTZER_ID, DTOBenutzergruppenMitglied.class, id).stream()
				.map(g -> g.Gruppe_ID).toList();
		final List<DTOBenutzergruppe> gruppen = (gruppenIDs.isEmpty())
				? new ArrayList<>()
				: conn.queryByKeyList(DTOBenutzergruppe.class, gruppenIDs);
		// Lese die Informationen zu den Kompetenzen ein
		final List<Long> kompetenzIDs = conn.queryList(DTOBenutzerKompetenz.QUERY_BY_BENUTZER_ID, DTOBenutzerKompetenz.class, id)
				.stream().map(b -> b.Kompetenz_ID).sorted().toList();
		final List<DTOBenutzergruppenKompetenz> gruppenKompetenzen = (gruppenIDs.isEmpty())
				? new ArrayList<>()
				: conn.queryList(DTOBenutzergruppenKompetenz.QUERY_LIST_BY_GRUPPE_ID, DTOBenutzergruppenKompetenz.class, gruppenIDs);
		final Map<Long, List<DTOBenutzergruppenKompetenz>> mapGruppenKompetenzen = gruppenKompetenzen.stream()
				.collect(Collectors.groupingBy(k -> k.Gruppe_ID));
		// Erstelle den Core-DTO für die API und gebe diesen zurück
		final BenutzerDaten daten = dtoMapper.apply(getDTO(id));

		for (final Long kompetenzID : kompetenzIDs) {
			daten.kompetenzen.add(BenutzerKompetenz.getByID(kompetenzID).daten.id);
		}

		for (final DTOBenutzergruppe gruppe : gruppen) {
			final BenutzergruppeDaten gdaten = dtoMapperGruppe.apply(gruppe);
			final List<DTOBenutzergruppenKompetenz> gruppenkompetenzen = mapGruppenKompetenzen.get(gruppe.ID);
			if (gruppenkompetenzen != null) {
				for (final Long kompetenzID : gruppenkompetenzen.stream().map(k -> k.Kompetenz_ID).distinct().sorted()
						.toList()) {
					gdaten.kompetenzen.add(kompetenzID);
				}
			}
			daten.gruppen.add(gdaten);
		}
		return daten;
	}


	@Override
	public Response get(final Long id) throws ApiOperationException {
		final BenutzerDaten daten = getInternal(id);
		final DTOEigeneSchule schule = conn.querySingle(DTOEigeneSchule.class);
		if (schule != null) {
			// Ermittle die restlichen Daten nur, wenn die Schule bereits initialisiert wurde. Wenn nicht, dann sind diese Daten noch nicht verfügbar
			final DTOSchuljahresabschnitte schuljahresabschnitt = conn.queryByKey(DTOSchuljahresabschnitte.class, schule.Schuljahresabschnitts_ID);
			if (schuljahresabschnitt == null) {
				throw new ApiOperationException(Status.NOT_FOUND, "Kein gültiger Schuljahresabschnitt vorhanden.");
			}

			// Füge die Informationen hinzu, zu welchen Klassen funktionsbezogene Kompetenzen vorliegen oder welche Leitungsfunktionen vorliegen
			daten.kompetenzenKlassen.addAll(getKlassenFunktionsbezogen(conn, daten.typ, daten.typID));
			daten.leitungsfunktionen.addAll(getLeitungsfunktionenIDs(schuljahresabschnitt.Jahr, conn, daten.typ, daten.typID));
			daten.kompetenzenAbiturjahrgaenge.addAll(getBeratungslehrerAbiturjahrgaenge(conn, daten.typ, daten.typID));
		}
		return Response.status(Status.OK).type(MediaType.APPLICATION_JSON).entity(daten).build();
	}


	/**
	 * Entfernt die Admin-Berechtigung des Benutzers.
	 *
	 * @param id   die ID des Benutzers
	 *
	 * @return bei Erfolg eine HTTP-Response 200
	 *
	 * @throws ApiOperationException   im Fehlerfall
	 */
	public Response removeAdmin(final Long id) throws ApiOperationException {
		if (id == null) {
			throw new ApiOperationException(Status.NOT_FOUND, "Die ID des zu ändernden Benutzers darf nicht null sein.");
		}
		final DTOBenutzer benutzer = conn.queryByKey(DTOBenutzer.class, id);
		if (benutzer == null) {
			throw new ApiOperationException(Status.NOT_FOUND, strBenutzerMitIDExistiertNicht);
		}
		if (!benutzer.IstAdmin) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Der Benutzer mit der ID " + id
					+ " besitzt selbst direkt keine administrative Berechtigung, die entfernt werden könnte.");
		}
		if (id.equals(conn.getUser().getId()) && (getAnzahlAdminGruppen() == 0)) {
			throw new ApiOperationException(Status.BAD_REQUEST,
					"Der aktuelle Benutzer darf seine Admin-Berechtigung nicht entfernen, wenn er diese nicht zusätzlich über administrative Gruppen besitzt.");
		}
		benutzer.IstAdmin = false;
		conn.transactionPersist(benutzer);
		return Response.status(Status.OK).build();
	}


	private void _removeBenutzerAllgemein(final DTOBenutzer benutzer) throws ApiOperationException {
		if (benutzer.Allgemein_ID == null) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR,
					"Der Benutzer mit der ID %d vom Typ ALLGEMEIN hat keine entsprechende allgemeine ID zugeordnet. Dies ist nicht zulässig."
							.formatted(benutzer.ID));
		}
		final DTOBenutzerAllgemein benutzerAllgemein = conn.queryByKey(DTOBenutzerAllgemein.class, benutzer.Allgemein_ID);
		if (benutzerAllgemein == null) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR,
					"Der allgemeine Benutzer mit der ID %d ist nicht in der Datenbank vorhanden.".formatted(benutzer.Allgemein_ID));
		}
		if (benutzerAllgemein.CredentialID == null) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR,
					"Der allgemeine Benutzer mit der ID %d hat keine Credentials zugeordnet. Dies ist nicht zulässig.".formatted(benutzerAllgemein.ID));
		}
		final DTOCredentials credential = conn.queryByKey(DTOCredentials.class, benutzerAllgemein.CredentialID);
		if (credential == null) {
			throw new ApiOperationException(Status.NOT_FOUND,
					"Die Credentials mit der ID %d für den allgemeinen Benutzer mit der ID %d konnten nicht gefunden werden."
							.formatted(benutzerAllgemein.CredentialID, benutzerAllgemein.ID));
		}
		conn.transactionRemove(credential);
		conn.transactionFlush();
		conn.transactionRemove(benutzerAllgemein);
		conn.transactionFlush();
		conn.transactionRemove(benutzer);
		conn.transactionFlush();
	}

	private void _removeBenutzerErzieher(final DTOBenutzer benutzer) throws ApiOperationException {
		if (benutzer.Erzieher_ID == null) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR,
					"Der Benutzer mit der ID %d vom Typ ERZIEHER hat keine entsprechende Erzieher-ID zugeordnet. Dies ist nicht zulässig."
							.formatted(benutzer.ID));
		}
		final DTOSchuelerErzieherAdresse benutzerErzieher = conn.queryByKey(DTOSchuelerErzieherAdresse.class, benutzer.Erzieher_ID);
		if (benutzerErzieher == null) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR,
					"Der Erzieher-Benutzer mit der ID %d ist nicht in der Datenbank vorhanden.".formatted(benutzer.Erzieher_ID));
		}
		if (benutzerErzieher.CredentialID == null) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR,
					"Der Erzieher-Benutzer mit der ID %d hat keine Credentials zugeordnet. Dies ist nicht zulässig.".formatted(benutzerErzieher.ID));
		}
		final DTOCredentials credential = conn.queryByKey(DTOCredentials.class, benutzerErzieher.CredentialID);
		if (credential == null) {
			throw new ApiOperationException(Status.NOT_FOUND,
					"Die Credentials mit der ID %d für den Erzieher-Benutzer mit der ID %d konnten nicht gefunden werden."
							.formatted(benutzerErzieher.CredentialID, benutzerErzieher.ID));
		}
		conn.transactionRemove(credential);
		conn.transactionFlush();
		conn.transactionRemove(benutzer);
		conn.transactionFlush();
	}

	private void _removeBenutzerLehrer(final DTOBenutzer benutzer) throws ApiOperationException {
		if (benutzer.Lehrer_ID == null) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR,
					"Der Benutzer mit der ID %d vom Typ LEHRER hat keine entsprechende Lehrer-ID zugeordnet. Dies ist nicht zulässig.".formatted(benutzer.ID));
		}
		final DTOLehrer benutzerLehrer = conn.queryByKey(DTOLehrer.class, benutzer.Lehrer_ID);
		if (benutzerLehrer == null) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR,
					"Der Lehrer-Benutzer mit der ID %d ist nicht in der Datenbank vorhanden.".formatted(benutzer.Lehrer_ID));
		}
		if (benutzerLehrer.CredentialID == null) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR,
					"Der Lehrer-Benutzer mit der ID %d hat keine Credentials zugeordnet. Dies ist nicht zulässig.".formatted(benutzerLehrer.ID));
		}
		final DTOCredentials credential = conn.queryByKey(DTOCredentials.class, benutzerLehrer.CredentialID);
		if (credential == null) {
			throw new ApiOperationException(Status.NOT_FOUND,
					"Die Credentials mit der ID %d für den Lehrer-Benutzer mit der ID %d konnten nicht gefunden werden.".formatted(benutzerLehrer.CredentialID,
							benutzerLehrer.ID));
		}
		conn.transactionRemove(credential);
		conn.transactionFlush();
		conn.transactionRemove(benutzer);
		conn.transactionFlush();
	}

	private void _removeBenutzerSchueler(final DTOBenutzer benutzer) throws ApiOperationException {
		if (benutzer.Schueler_ID == null) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR,
					"Der Benutzer mit der ID %d vom Typ SCHUELER hat keine entsprechende Schüler-ID zugeordnet. Dies ist nicht zulässig."
							.formatted(benutzer.ID));
		}
		final DTOSchueler benutzerSchueler = conn.queryByKey(DTOSchueler.class, benutzer.Schueler_ID);
		if (benutzerSchueler == null) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR,
					"Der Schüler-Benutzer mit der ID %d ist nicht in der Datenbank vorhanden.".formatted(benutzer.Schueler_ID));
		}
		if (benutzerSchueler.CredentialID == null) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR,
					"Der Schüler-Benutzer mit der ID %d hat keine Credentials zugeordnet. Dies ist nicht zulässig.".formatted(benutzerSchueler.ID));
		}
		final DTOCredentials credential = conn.queryByKey(DTOCredentials.class, benutzerSchueler.CredentialID);
		if (credential == null) {
			throw new ApiOperationException(Status.NOT_FOUND,
					"Die Credentials mit der ID %d für den Schüler-Benutzer mit der ID %d konnten nicht gefunden werden."
							.formatted(benutzerSchueler.CredentialID, benutzerSchueler.ID));
		}
		conn.transactionRemove(credential);
		conn.transactionFlush();
		conn.transactionRemove(benutzer);
		conn.transactionFlush();
	}

	/**
	 * Entfernt die Benutzer mit den übergebenen IDs
	 *
	 * @param benutzerIDs   die IDs der zu entfernenden Benutzer
	 *
	 * @return die HTTP-Response mit dem Status OK (200)
	 *
	 * @throws ApiOperationException   im Fehlerfall
	 */
	public Response removeBenutzerMenge(final List<Long> benutzerIDs) throws ApiOperationException {
		BeanValidator.validateNotNull(benutzerIDs);
		final long idSelf = conn.getUser().getId();
		if (benutzerIDs.contains(idSelf)) {
			throw new ApiOperationException(Status.CONFLICT, "Der aktuelle Benutzer kann sich nicht selber löschen.");
		}

		for (final Long idBenutzer : benutzerIDs) {
			final DTOBenutzer benutzer = conn.queryByKey(DTOBenutzer.class, idBenutzer);
			if (benutzer == null) {
				throw new ApiOperationException(Status.NOT_FOUND, "Ein Benutzer mit der ID %d konnte nicht gefunden werden.".formatted(idBenutzer));
			}
			switch (benutzer.Typ) {
				case ALLGEMEIN -> _removeBenutzerAllgemein(benutzer);
				case ERZIEHER -> _removeBenutzerErzieher(benutzer);
				case LEHRER -> _removeBenutzerLehrer(benutzer);
				case SCHUELER -> _removeBenutzerSchueler(benutzer);
			}
		}
		return Response.status(Status.OK).build();
	}

	/**
	 * Entfernt für die angegebene Benutzer-ID die Benutzerkompetenzen. Zusätzlich werden die Kompetenzen entfernt,
	 * welche von den übergebenen Kompetenzen abhängen (siehe {@link BenutzerKompetenzImplikationen}).
	 * Nicht direkt beim Benutzer gesetzte Kompetenzen werden übersprungen. Wird eine der übergebenen Kompetenzen dem
	 * Benutzer über eine Benutzergruppe vererbt, wird nichts entfernt und mit dem Status 409 abgebrochen, damit die
	 * davon abhängigen Kompetenzen nicht verloren gehen.
	 *
	 * @param id               die ID des Benutzers
	 * @param idsKompetenzen   die IDs der Kompetenzen
	 *
	 * @return bei Erfolg eine HTTP-Response 200 mit den aufsteigend sortierten IDs aller danach nicht mehr direkt gesetzten
	 *         Kompetenzen, d. h. der übergebenen Kompetenzen und der von ihnen abhängigen Kompetenzen
	 */
	public Response removeKompetenzen(final Long id, final List<Long> idsKompetenzen) {
		return Responses.ok(kompetenzZuordnung.remove(id, idsKompetenzen));
	}

	@Override
	public Response patch(final Long id, final InputStream is) {
		throw new UnsupportedOperationException();
	}

	/**
	 * Setzt für die angegebene Benutzer-ID den Anzeigenamen.
	 *
	 * @param id     die ID des Benutzers
	 * @param name   der neue Anzeigename
	 *
	 * @return die Response 204 bei Erfolg.
	 *
	 * @throws ApiOperationException   im Fehlerfall
	 */
	public Response setAnzeigename(final Long id, final String name) throws ApiOperationException {
		if ((name == null) || "".equals(name)) {
			throw new ApiOperationException(Status.CONFLICT, "Der Anzeigename muss gültig sein und darf nicht null oder leer sein");
		}
		if (id == null) {
			throw new ApiOperationException(Status.NOT_FOUND, "Die ID des zu ändernden Benutzers darf nicht null sein.");
		}
		final DTOBenutzerAllgemein benutzerallgemein = conn.queryByKey(DTOBenutzerAllgemein.class, id);
		if (benutzerallgemein == null) {
			throw new ApiOperationException(Status.NOT_FOUND, strBenutzerMitIDExistiertNicht);
		}
		// Der Anzeigename wird nur bei den Benutzern mit dem Benutzertyp Allgemein
		// geändert.
		final DTOViewBenutzerdetails benutzerdetails = getDTO(id);
		if (benutzerdetails.Typ != BenutzerTyp.ALLGEMEIN) {
			throw new ApiOperationException(Status.BAD_REQUEST,
					"Der Anzeigename kann bei dem Benutzer mit der ID " + id + " aufgrund des Benutzertyps nicht geändert werden");
		}
		// Der alte Anzeigename wurde übergeben.
		if (name.equals(benutzerallgemein.AnzeigeName)) {
			return Response.status(Status.OK).build();
		}
		// Der Anzeigename wird angepasst...
		benutzerallgemein.AnzeigeName = name;
		conn.transactionPersist(benutzerallgemein);
		return Response.status(Status.NO_CONTENT).build();
	}



	/**
	 * Setzt für die angegebene Benutzer-ID den Name des Benutzers (Anmeldename).
	 *
	 * @param id     die ID des Benutzers
	 * @param name   der neue Benutzername für die Anmeldung
	 *
	 * @return die Response 204 bei Erfolg.
	 *
	 * @throws ApiOperationException   im Fehlerfall
	 */
	public Response setBenutzername(final Long id, final String name) throws ApiOperationException {
		if (id.equals(conn.getUser().getId())) {
			throw new ApiOperationException(Status.CONFLICT, "Der aktuelle Benutzer darf seinen eigenen Benutzernamen nicht ändern.");
		}
		final DTOViewBenutzerdetails benutzer = getDTO(id);
		// der alte Benutzername wurde übergeben...
		if (name.equals(benutzer.Benutzername)) {
			return Response.status(Status.OK).build();
		}
		final DTOCredentials cred = conn.queryByKey(DTOCredentials.class, benutzer.credentialID);
		if (cred == null) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, "Dem Benutzer sind keine gültigen Credentials zugeordnet.");
		}
		// Prüfe vorher, ob der Name gültig ist und nicht bereits verwendet wird -> Conflict
		pruefeBenutzernameGueltig(name);
		cred.Benutzername = name;
		conn.transactionPersist(cred);
		// Der Anmeldename ist Teil des Schlüssels für das SMTP-Kennwort. Ohne das Kennwort des Benutzers kann es nicht umgeschlüsselt werden.
		clearSmtpPassword(id);
		return Response.status(Status.NO_CONTENT).build();
	}


	/**
	 * Erstellt für den Benutzer mit der übergebenen ID einen neuen Kennwort-Hash
	 * basierend auf dem übergebenen Kennwort
	 *
	 * @param id         die ID des Benutzers, dessen Kennwort neu gesetzt werden soll
	 * @param password   das Kennwort
	 *
	 * @return bei Erfolg eine HTTP-Response 204
	 *
	 * @throws ApiOperationException   im Fehlerfall
	 */
	public Response setPassword(final Long id, final String password) throws ApiOperationException {
		final String hash = Benutzer.erstellePasswortHash(password);
		final DTOViewBenutzerdetails benutzer = conn.queryByKey(DTOViewBenutzerdetails.class, id);
		if ((benutzer == null) || (benutzer.credentialID == null)) {
			throw new ApiOperationException(Status.NOT_FOUND);
		}
		final DTOCredentials credential = conn.queryByKey(DTOCredentials.class, benutzer.credentialID);
		if (credential == null) {
			throw new ApiOperationException(Status.NOT_FOUND);
		}
		credential.PasswordHash = hash;
		conn.transactionPersist(credential);
		// Prüfe, ob es sich bei der ID um die ID des angemeldeten Benutzers handelt. Falls ja, dann aktualisiere ggf. auch das SMTP-Email-Kennwort.
		// Bei einem anderen Benutzer ist dessen bisheriges Kennwort nicht bekannt, das SMTP-Kennwort kann daher nicht umgeschlüsselt werden.
		if (!Objects.equals(id, conn.getUser().getId())) {
			clearSmtpPassword(id);
			return Response.status(Status.NO_CONTENT).build();
		}
		final DTOBenutzerMail dtoMail = conn.queryByKey(DTOBenutzerMail.class, id);
		if ((dtoMail != null) && (dtoMail.SMTPPassword != null) && (!dtoMail.SMTPPassword.isBlank())) {
			conn.transactionFlush();
			try {
				final byte[] smtpPassword = conn.getUser().getAES().decryptBase64(dtoMail.SMTPPassword);
				final AESCBC aesneu = Benutzer.getAESInstance(conn.getUser().getUsername(), password);
				dtoMail.SMTPPassword = aesneu.encryptBase64(smtpPassword);
			} catch (@SuppressWarnings("unused") final AESException e) {
				// Das SMTP-Kennwort war schon vorher nicht mehr entschlüsselbar und muss neu eingegeben werden
				dtoMail.SMTPPassword = "";
			}
			conn.transactionPersist(dtoMail);
		}
		return Response.status(Status.NO_CONTENT).build();
	}


	/**
	 * Leert das SMTP-Kennwort des Benutzers, sofern eines gespeichert ist. Dies ist nötig, wenn sich der Schlüssel aus
	 * Anmeldename und Kennwort ändert, ohne dass das SMTP-Kennwort umgeschlüsselt werden kann. Der Benutzer muss es
	 * dann neu eingeben.
	 *
	 * @param idBenutzer   die ID des Benutzers
	 */
	private void clearSmtpPassword(final long idBenutzer) {
		final DTOBenutzerMail dtoMail = conn.queryByKey(DTOBenutzerMail.class, idBenutzer);
		if ((dtoMail == null) || (dtoMail.SMTPPassword == null) || dtoMail.SMTPPassword.isBlank()) {
			return;
		}
		dtoMail.SMTPPassword = "";
		conn.transactionPersist(dtoMail);
	}

}
