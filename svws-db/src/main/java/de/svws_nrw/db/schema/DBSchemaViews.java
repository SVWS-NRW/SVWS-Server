package de.svws_nrw.db.schema;

import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

import de.svws_nrw.db.converter.current.BenutzerTypConverter;
import de.svws_nrw.db.converter.current.Boolean01Converter;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse enthält alle Definition von Views für alle Revisionen der SVWS-DB
 */
public final class DBSchemaViews {

	/** Die Singleton-Instanz der View-Definitionen. Sie wird beim Laden der Klasse erzeugt und ist damit threadsicher. */
	private static final DBSchemaViews instance = new DBSchemaViews();

	/** Eine Liste aller Views */
	private final ArrayList<View> allViews = new ArrayList<>();

	/**
	 * Eine HashMap mit allen Views, welche den Revisionen der Datenbank zugeordnet sind. Sie wird nur im Konstruktor
	 * befüllt und danach nur noch gelesen, da beim Serverstart mehrere Schemata gleichzeitig aktualisiert werden.
	 */
	private final @NotNull HashMap<@NotNull Long, List<View>> views = new HashMap<>();

	/**
	 * Eine HashMap mit allen Views, welche der Revision der Datenbank als veraltet zugeordnet sind. Sie wird nur im
	 * Konstruktor befüllt und danach nur noch gelesen, da beim Serverstart mehrere Schemata gleichzeitig aktualisiert werden.
	 */
	private final @NotNull HashMap<@NotNull Long, List<View>> viewsDeprecated = new HashMap<>();


	/**
	 * Erstellt die Übersicht über alle View-Definitionen in der Datenbank
	 */
	private DBSchemaViews() {
		// Revision 6
		add_V_Benutzer();
		add_V_Benutzerkompetenzen();
		add_V_BenutzerDetails();
		// Revision 93
		add_V_BenutzerAnmeldung();
	}


	/**
	 * Fügt die übergebene View in die Liste aller Views ein.
	 *
	 * @param view   die hinzuzufügende View
	 */
	private void addView(final View view) {
		if (view == null) {
			throw new NullPointerException("Kann null nicht zu der Liste der Views hinzufügen.");
		}
		allViews.add(view);
		final int rev = view.revision;
		if (rev < 0) {
			throw new IllegalArgumentException("Negative Revisionen dürfen bei Views nicht angegeben werden");
		}
		views.computeIfAbsent((long) rev, r -> new ArrayList<>()).add(view);
		if ((view.veraltet != null) && (view.veraltet >= 0)) {
			viewsDeprecated.computeIfAbsent((long) view.veraltet, r -> new ArrayList<>()).add(view);
		}
	}


	/**
	 * Gibt alle Views zurück, welche in der angegebenen Revision erstellt werden.
	 *
	 * @param revision   die Revision
	 *
	 * @return die Liste der Views, welche in der angegebenen Revision erstellt werden (nicht veränderbar).
	 */
	public List<View> getViewsCreated(final long revision) {
		return Collections.unmodifiableList(views.getOrDefault(revision, Collections.emptyList()));
	}


	/**
	 * Gibt alle Views zurück, welche in der angegebenen Revision als veraltet gesetzt sind.
	 *
	 * @param revision   die Revision
	 *
	 * @return die Liste der Views, welche in der angegebenen Revision als veraltet gesetzt sind (nicht veränderbar).
	 */
	public List<View> getViewsDeprecated(final long revision) {
		return Collections.unmodifiableList(viewsDeprecated.getOrDefault(revision, Collections.emptyList()));
	}


	/**
	 * Gibt alle Views zurück, welche in der angegebenen Revision aktiv sind.
	 *
	 * @param revision   die Revision
	 *
	 * @return die Liste der Views, welche in der angegebenen Revision aktiv sind.
	 */
	public List<View> getViewsActive(final long revision) {
		final ArrayList<View> result = new ArrayList<>();
		for (final View v : allViews) {
			if ((revision >= v.revision) && ((v.veraltet == null) || (revision < v.veraltet))) {
				result.add(v);
			}
		}
		return result;
	}


	/**
	 * Gibt die Instanz der Klasse {@link DBSchemaViews} zurück.
	 *
	 * @return die Instanz der Klasse {@link DBSchemaViews} mit den Informationen des SVWS-Datenbank-Schemas
	 */
	public static DBSchemaViews getInstance() {
		return instance;
	}

	private void add_V_Benutzer() {
		final View view = new View(
				"V_Benutzer", "views.benutzer", "DTOViewBenutzer",
				"Eine Benutzerliste mit Benutzernamen und Password-Hash von allen Benutzern, die eine Berechtigung zum Zugang zum SVWS-Server haben",
				6, null,
				"""
				(
				  SELECT Benutzer.ID, BenutzerAllgemein.AnzeigeName AS AnzeigeName, Credentials.Benutzername, Credentials.PasswordHash FROM Benutzer JOIN BenutzerAllgemein ON Benutzer.Allgemein_ID = BenutzerAllgemein.ID JOIN Credentials ON BenutzerAllgemein.CredentialID = Credentials.ID
				  UNION
				  SELECT Benutzer.ID, Concat(K_Lehrer.Vorname, ' ', K_Lehrer.Nachname) AS AnzeigeName, Credentials.Benutzername, Credentials.PasswordHash FROM Benutzer JOIN K_Lehrer ON Benutzer.Lehrer_ID = K_Lehrer.ID JOIN Credentials ON K_Lehrer.CredentialID = Credentials.ID
				  UNION
				  SELECT Benutzer.ID, Concat(Schueler.Vorname, ' ', Schueler.Name) AS AnzeigeName, Credentials.Benutzername, Credentials.PasswordHash FROM Benutzer JOIN Schueler ON Benutzer.Schueler_ID = Schueler.ID JOIN Credentials ON Schueler.CredentialID = Credentials.ID
				  UNION
				  SELECT Benutzer.ID, Concat(SchuelerErzAdr.Vorname1, ' ', SchuelerErzAdr.Name1) AS AnzeigeName, Credentials.Benutzername, Credentials.PasswordHash FROM Benutzer JOIN SchuelerErzAdr ON Benutzer.Erzieher_ID = SchuelerErzAdr.ID JOIN Credentials ON SchuelerErzAdr.CredentialID = Credentials.ID
				) creds JOIN (
				  SELECT Benutzer.ID, CASE WHEN max(Benutzer.IstAdmin) = 1 OR max(Benutzergruppen.IstAdmin) = 1 THEN 1 ELSE 0 END AS IstAdmin FROM Benutzer LEFT JOIN BenutzergruppenMitglieder ON Benutzer.ID = BenutzergruppenMitglieder.Benutzer_ID LEFT JOIN Benutzergruppen ON Benutzergruppen.ID = BenutzergruppenMitglieder.Gruppe_ID
				  GROUP BY Benutzer.ID
				) admins ON creds.ID = admins.ID
				""").add("ID", "Die eindeutige ID des Benutzers", "Long", "creds.ID", null, true)
				.add("AnzeigeName", "Der Anzeige-Name des Benutzers (z.B. Max Mustermann)", "String", "creds.AnzeigeName", null, false)
				.add("Benutzername", "Der Anmeldename des Benutzers (z.B. max.mustermann)", "String", "creds.Benutzername", null, false)
				.add("PasswordHash", "Der bcrypt-Password-Hash zur Überprüfung des Benutzer-Kennwortes", "String", "creds.PasswordHash", null, false)
				.add("IstAdmin", "Gibt an, ob es sich um einen administrativen Benutzer handelt oder nicht", "Boolean", "admins.IstAdmin",
						Boolean01Converter.class, false);
		addView(view);
	}

	private void add_V_Benutzerkompetenzen() {
		final View view = new View(
				"V_Benutzerkompetenzen", "views.benutzer", "DTOViewBenutzerKompetenz",
				"Eine Liste von den effektiven Kompetenzen, die den Benutzern entweder direkt oder über Benutzergruppen zugewiesen wurden",
				6, null,
				"""
				(
				  SELECT Benutzer.ID AS Benutzer_ID, Kompetenz_ID FROM Benutzer JOIN BenutzerKompetenzen ON Benutzer.ID = BenutzerKompetenzen.Benutzer_ID
				  UNION
				  SELECT Benutzer.ID AS Benutzer_ID, Kompetenz_ID FROM Benutzer
				  JOIN BenutzergruppenMitglieder ON Benutzer.ID = BenutzergruppenMitglieder.Benutzer_ID
				  JOIN BenutzergruppenKompetenzen ON BenutzergruppenMitglieder.Gruppe_ID = BenutzergruppenKompetenzen.Gruppe_ID
				) effkomp
				""").add("Benutzer_ID", "Die ID des Benutzers", "Long", "Benutzer_ID", null, true)
				.add("Kompetenz_ID", "Die ID der Benutzer-Kompetenz", "Long", "Kompetenz_ID", null, true);
		addView(view);
	}

	private void add_V_BenutzerDetails() {
		final View view = new View(
				"V_BenutzerDetails", "views.benutzer", "DTOViewBenutzerdetails",
				"Eine Benutzerliste von allen Benutzern, die eine Berechtigung zum Zugang zum SVWS-Server haben, auch mit der CredentialID, dem Typ des Benutzers und der zugehörigen ID",
				6, null,
				"""
				(
				  SELECT Benutzer.ID, Credentials.ID AS credentialID, Benutzer.Typ, Benutzer.Allgemein_ID AS TypID, BenutzerAllgemein.AnzeigeName AS AnzeigeName, Credentials.Benutzername, Credentials.PasswordHash FROM Benutzer JOIN BenutzerAllgemein ON Benutzer.Allgemein_ID = BenutzerAllgemein.ID JOIN Credentials ON BenutzerAllgemein.CredentialID = Credentials.ID
				  UNION
				  SELECT Benutzer.ID, Credentials.ID AS credentialID, Benutzer.Typ, Benutzer.Lehrer_ID AS TypID, Concat(K_Lehrer.Vorname, ' ', K_Lehrer.Nachname) AS AnzeigeName, Credentials.Benutzername, Credentials.PasswordHash FROM Benutzer JOIN K_Lehrer ON Benutzer.Lehrer_ID = K_Lehrer.ID JOIN Credentials ON K_Lehrer.CredentialID = Credentials.ID
				  UNION
				  SELECT Benutzer.ID, Credentials.ID AS credentialID, Benutzer.Typ, Benutzer.Schueler_ID AS TypID, Concat(Schueler.Vorname, ' ', Schueler.Name) AS AnzeigeName, Credentials.Benutzername, Credentials.PasswordHash FROM Benutzer JOIN Schueler ON Benutzer.Schueler_ID = Schueler.ID JOIN Credentials ON Schueler.CredentialID = Credentials.ID
				  UNION
				  SELECT Benutzer.ID, Credentials.ID AS credentialID, Benutzer.Typ, Benutzer.Erzieher_ID AS TypID, Concat(SchuelerErzAdr.Vorname1, ' ', SchuelerErzAdr.Name1) AS AnzeigeName, Credentials.Benutzername, Credentials.PasswordHash FROM Benutzer JOIN SchuelerErzAdr ON Benutzer.Erzieher_ID = SchuelerErzAdr.ID JOIN Credentials ON SchuelerErzAdr.CredentialID = Credentials.ID
				) creds JOIN (
				  SELECT Benutzer.ID, CASE WHEN max(Benutzer.IstAdmin) = 1 OR max(Benutzergruppen.IstAdmin) = 1 THEN 1 ELSE 0 END AS IstAdmin
				  FROM Benutzer
				    LEFT JOIN BenutzergruppenMitglieder ON Benutzer.ID = BenutzergruppenMitglieder.Benutzer_ID
				    LEFT JOIN Benutzergruppen ON Benutzergruppen.ID = BenutzergruppenMitglieder.Gruppe_ID
				  GROUP BY Benutzer.ID
				) admins ON creds.ID = admins.ID
				""").add("ID", "Die eindeutige ID des Benutzers", "Long", "creds.ID", null, true)
				.add("credentialID", "Die ID der Benutzer-Credentials", "Long", "creds.credentialID", null, false)
				.add("Typ", "Der Typ des Benutzers", "BenutzerTyp", "creds.Typ", BenutzerTypConverter.class, false)
				.add("TypID", "Die ID des Benutzers in der Benutzer-Typ-spezifischen Tabelle (z.B. eine Schüler-ID)", "Long", "creds.TypID", null, false)
				.add("AnzeigeName", "Der Anzeige-Name des Benutzers (z.B. Max Mustermann)", "String", "creds.AnzeigeName", null, false)
				.add("Benutzername", "Der Anmeldename des Benutzers (z.B. max.mustermann)", "String", "creds.Benutzername", null, false)
				.add("PasswordHash", "Der bcrypt-Password-Hash zur Überprüfung des Benutzer-Kennwortes", "String", "creds.PasswordHash", null, false)
				.add("IstAdmin", "Gibt an, ob es sich um einen administrativen Benutzer handelt oder nicht", "Boolean", "admins.IstAdmin",
						Boolean01Converter.class, false);
		addView(view);
	}

	private void add_V_BenutzerAnmeldung() {
		final View view = new View(
				"V_BenutzerAnmeldung", "views.benutzer", "DTOViewBenutzerAnmeldung",
				"Die für die Anmeldung benötigten Daten eines Benutzers einschließlich der Admin-Eigenschaft und der effektiven Kompetenzen, die ihm direkt"
						+ " oder über Benutzergruppen zugewiesen wurden, damit die Anmeldung mit einer Abfrage auskommt",
				93, null,
				"""
				Benutzer
				  LEFT JOIN BenutzerAllgemein ON Benutzer.Allgemein_ID = BenutzerAllgemein.ID
				  LEFT JOIN K_Lehrer ON Benutzer.Lehrer_ID = K_Lehrer.ID
				  LEFT JOIN Schueler ON Benutzer.Schueler_ID = Schueler.ID
				  LEFT JOIN SchuelerErzAdr ON Benutzer.Erzieher_ID = SchuelerErzAdr.ID
				  JOIN Credentials ON Credentials.ID = CASE Benutzer.Typ WHEN 0 THEN BenutzerAllgemein.CredentialID WHEN 1 THEN K_Lehrer.CredentialID
				    WHEN 2 THEN Schueler.CredentialID ELSE SchuelerErzAdr.CredentialID END
				""").add("ID", "Die eindeutige ID des Benutzers", "Long", "Benutzer.ID", null, true)
				.add("Typ", "Der Typ des Benutzers", "BenutzerTyp", "Benutzer.Typ", BenutzerTypConverter.class, false)
				.add("TypID", "Die ID des Benutzers in der Benutzer-Typ-spezifischen Tabelle (z.B. eine Schüler-ID)", "Long",
						"CASE Benutzer.Typ WHEN 0 THEN Benutzer.Allgemein_ID WHEN 1 THEN Benutzer.Lehrer_ID WHEN 2 THEN Benutzer.Schueler_ID"
								+ " ELSE Benutzer.Erzieher_ID END", null, false)
				.add("Benutzername", "Der Anmeldename des Benutzers (z.B. max.mustermann)", "String", "Credentials.Benutzername", null, false)
				.add("PasswordHash", "Der bcrypt-Password-Hash zur Überprüfung des Benutzer-Kennwortes", "String", "Credentials.PasswordHash", null, false)
				.add("IstAdmin", "Gibt an, ob es sich um einen administrativen Benutzer handelt oder nicht", "Boolean",
						"CASE WHEN Benutzer.IstAdmin = 1 OR EXISTS (SELECT 1 FROM BenutzergruppenMitglieder JOIN Benutzergruppen"
								+ " ON Benutzergruppen.ID = BenutzergruppenMitglieder.Gruppe_ID WHERE BenutzergruppenMitglieder.Benutzer_ID = Benutzer.ID"
								+ " AND Benutzergruppen.IstAdmin = 1) THEN 1 ELSE 0 END", Boolean01Converter.class, false)
				.add("Kompetenzen", "Die IDs der effektiven Kompetenzen des Benutzers als kommaseparierte Liste oder null, falls er keine hat", "String",
						"NULLIF(CONCAT_WS(',', (SELECT GROUP_CONCAT(BenutzerKompetenzen.Kompetenz_ID) FROM BenutzerKompetenzen"
								+ " WHERE BenutzerKompetenzen.Benutzer_ID = Benutzer.ID), (SELECT GROUP_CONCAT(BenutzergruppenKompetenzen.Kompetenz_ID)"
								+ " FROM BenutzergruppenMitglieder JOIN BenutzergruppenKompetenzen ON BenutzergruppenKompetenzen.Gruppe_ID"
								+ " = BenutzergruppenMitglieder.Gruppe_ID WHERE BenutzergruppenMitglieder.Benutzer_ID = Benutzer.ID)), '')", null, false);
		addView(view);
	}

}
