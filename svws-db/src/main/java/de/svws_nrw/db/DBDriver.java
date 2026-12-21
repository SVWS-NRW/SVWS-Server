package de.svws_nrw.db;

import java.util.regex.Pattern;

/**
 * Diese Aufzählung repräsentiert die unterstützten bzw. zum Teil unterstützten
 * DBMS und deren Treiber.
 */
public enum DBDriver {

	/** Microsoft Access MDB */
	MDB,

	/** Microsoft SQL Server */
	MSSQL,

	/** MySQL */
	MYSQL,

	/** Maria DB */
	MARIA_DB,

	/** SQLite */
	SQLITE;



	/**
	 * Gibt an, ob der Treiber für die Verwendung mit der SVWS-Datenbank
	 * unterstützt wird.
	 *
	 * @return true, falls der Treiber zumindest zum Teil unterstützt
	 *         wird und ansonsten false
	 */
	public boolean hasSupportSVWSDB() {
		return switch (this) {
			case MSSQL, MYSQL, MARIA_DB, SQLITE -> true;
			case MDB -> false;
			default -> false;
		};
	}


	/**
	 * Gibt zurück, ob das DBMS ein einfaches Datei-basiertes DBMS ist.
	 *
	 * @return true, falls das DBMS ein einfaches Datei-basiertes DBMS ist und ansonsten false
	 */
	public boolean isFileBased() {
		return switch (this) {
			case MDB, SQLITE -> true;
			default -> false;
		};
	}


	/**
	 * Gibt die Datei-Endung für das DBMS zurück, sofern es sich um ein
	 * Datei-basiertes DBMS handelt.
	 *
	 * @return die Datei-Endung
	 */
	public String getFileSuffix() {
		return switch (this) {
			case MDB -> "mdb";
			case SQLITE -> "sqlite";
			default -> null;
		};
	}


	/**
	 * Gibt zurück, ob das DBMS eine Unterstützung für mehrere Schemata hat.
	 *
	 * @return true, falls das DBMS eine Unterstützung für mehrere Schemata hat und ansonsten false
	 */
	public boolean hasMultiSchemaSupport() {
		return switch (this) {
			case MSSQL, MYSQL, MARIA_DB -> true;
			default -> false;
		};
	}


	/**
	 * Gibt zurück, ob das DBMS keine Unterstützung für eine Benutzerauthentifizierung hat.
	 *
	 * @return true, falls es keine Unterstützung hat und ansonsten false
	 */
	public boolean noUserAuthenticationSupport() {
		return switch (this) {
			case MDB, SQLITE -> true;
			default -> false;
		};
	}


	/**
	 * Gibt zurück, ob das SQL des DBMS das Schlüsselwort "IF EXISTS" in der
	 * Data Definition Language (DDL) unterstützt oder nicht
	 *
	 * @return true, falls "IF EXISTS" unterstützt wird und ansonsten false
	 */
	public boolean supportsIfExists() {
		return switch (this) {
			case MYSQL, MARIA_DB, SQLITE -> true;
			default -> false;
		};
	}


	/**
	 * Gibt die Default-Collation für das SVWS-Datenbankschema in
	 * Abhängigkeit des DBMS zurück.
	 *
	 * @return die Collation
	 */
	public String getCollation() {
		return switch (this) {
			case MARIA_DB -> "utf8mb4_bin";
			case MYSQL -> "utf8mb4_bin";
			case MSSQL -> "Latin1_General_100_BIN2_UTF8";
			default -> null;
		};
	}


	/**
	 * Gibt die Klasse des JDBC-Treibers als String zurück.
	 *
	 * @return die Klasse des JDBC-Treibers als String
	 */
	public String getJDBCDriver() {
		switch (this) {
			case MDB:
				return "net.ucanaccess.jdbc.UcanaccessDriver";
			case MSSQL:
				return "com.microsoft.sqlserver.jdbc.SQLServerDriver";
			case MYSQL:
				return "com.mysql.cj.jdbc.Driver";
			case MARIA_DB:
				return "org.mariadb.jdbc.Driver";
			case SQLITE:
				return "org.sqlite.JDBC";
			default:
				return "org.mariadb.jdbc.Driver";
		}
	}


	/** Ein Host-Name, eine IPv4-Adresse oder eine IPv6-Adresse in eckigen Klammern */
	private static final String REGEX_HOST = "(?:[A-Za-z0-9_](?:[A-Za-z0-9_.-]*[A-Za-z0-9_])?|\\[[0-9A-Fa-f:.]+\\])";

	/** Ein optionaler Port */
	private static final String REGEX_PORT = "(?::[0-9]{1,5})?";

	/** Der Ort einer Datenbank bei MariaDB und MySQL: Host mit optionalem Port */
	private static final Pattern PATTERN_LOCATION = Pattern.compile(REGEX_HOST + REGEX_PORT);

	/** Der Ort einer Datenbank beim MS SQL Server: Host mit optionalem Instanz-Namen und optionalem Port */
	private static final Pattern PATTERN_LOCATION_MSSQL = Pattern.compile(REGEX_HOST + "(?:\\\\[A-Za-z0-9_$-]+)?" + REGEX_PORT);

	/** Ein Schema-Name für eine Verbindung: alle Zeichen außer denen, die in einer JDBC-URL eine Bedeutung haben (? &amp; ; / \ # =) */
	private static final Pattern PATTERN_SCHEMA = Pattern.compile("[^?&;/\\\\#=]*");

	/** Ein Name für ein neu anzulegendes Schema: Buchstaben, Ziffern, Unterstrich, Dollarzeichen und Bindestrich */
	private static final Pattern PATTERN_SCHEMA_NEU = Pattern.compile("[\\p{L}\\p{N}_$-]+");


	/**
	 * Prüft, ob der übergebene Ort einer Datenbank für dieses DBMS gültig ist. Bei den Server-basierten DBMS
	 * ist nur ein Host-Name oder eine IP-Adresse mit optionalem Port (beim MS SQL Server zusätzlich ein optionaler
	 * Instanz-Name) zulässig. Damit wird verhindert, dass über den Ort weitere Parameter in die JDBC-URL eingefügt
	 * werden. Bei den Datei-basierten DBMS (MDB, SQLite) wird keine Prüfung durchgeführt.
	 *
	 * @param location   der Ort der Datenbank
	 *
	 * @return true, wenn der Ort gültig ist
	 */
	public boolean isValidLocation(final String location) {
		return switch (this) {
			case MDB, SQLITE -> true;
			case MSSQL -> (location != null) && PATTERN_LOCATION_MSSQL.matcher(location).matches();
			default -> (location != null) && PATTERN_LOCATION.matcher(location).matches();
		};
	}


	/**
	 * Prüft, ob mit dem übergebenen Schema-Namen eine Verbindung aufgebaut werden darf, d.h. ob er keines der Zeichen
	 * enthält, mit denen weitere Parameter in die JDBC-URL eingefügt werden könnten (? &amp; ; / \ # =). Andere Zeichen,
	 * z.B. Leerzeichen und Punkt, sind zulässig, damit bestehende Schemata weiterhin erreichbar sind. Ein leerer
	 * Schema-Name ist zulässig, null jedoch nicht.
	 *
	 * @param schema   der Schema-Name
	 *
	 * @return true, wenn der Schema-Name gültig ist
	 */
	public static boolean isValidSchemaName(final String schema) {
		return (schema != null) && PATTERN_SCHEMA.matcher(schema).matches();
	}


	/**
	 * Prüft, ob der übergebene Name für ein neu anzulegendes Schema zulässig ist. Hier gilt eine strengere Regel als
	 * beim Verbinden mit einem bestehenden Schema: Nur Buchstaben, Ziffern, Unterstrich, Dollarzeichen und Bindestrich
	 * sind erlaubt, und der Name darf nicht leer sein.
	 *
	 * @param schema   der Schema-Name
	 *
	 * @return true, wenn der Name für ein neues Schema zulässig ist
	 */
	public static boolean isValidNewSchemaName(final String schema) {
		return (schema != null) && PATTERN_SCHEMA_NEU.matcher(schema).matches();
	}


	/**
	 * Prüft, ob der übergebene Ort und Schema-Name für dieses DBMS gültig sind und daraus eine JDBC-URL erzeugt werden darf.
	 * Bei den Datei-basierten DBMS (MDB, SQLite) wird keine Prüfung durchgeführt.
	 *
	 * @param location   der Ort der Datenbank
	 * @param schema     der Schema-Name
	 *
	 * @return true, wenn die Verbindungsdaten gültig sind
	 */
	public boolean isValidConnection(final String location, final String schema) {
		return switch (this) {
			case MDB, SQLITE -> true;
			default -> isValidLocation(location) && ((schema == null) || isValidSchemaName(schema));
		};
	}


	/**
	 * Gibt die JDBC-URL zurück.
	 *
	 * @param location   der Ort, an dem sich die Datenbank befindet (z.B. localhost, ein andere Hostname ggf. mit Port oder ein Dateiname)
	 * @param schema     das Schema in der Datenbank, sofern mehrere Schemata vom DBMS unterstützt werden
	 * @param useTLS     gibt an, ob die Verbindung mit TLS aufgebaut werden soll (wird nur bei MARIA_DB berücksichtigt)
	 *
	 * @return die JDBC-URL
	 *
	 * @throws IllegalArgumentException   wenn der Ort oder der Schema-Name ungültig ist (siehe {@link #isValidConnection(String, String)})
	 */
	public String getJDBCUrl(final String location, final String schema, final boolean useTLS) {
		if (!isValidConnection(location, schema)) {
			throw new IllegalArgumentException("Ungültiger Ort oder Schema-Name für die Datenbank-Verbindung.");
		}
		switch (this) {
			case MDB:
				return "jdbc:ucanaccess://" + location + ";memory=false;immediatelyReleaseResources=true";
			case MSSQL:
				return "jdbc:sqlserver://" + location + ";databaseName=" + schema + ";encrypt=true;trustServerCertificate=true";
			case MYSQL:
				return "jdbc:mysql://" + location + "/" + schema;
			case MARIA_DB:
				return "jdbc:mariadb://" + location + "/" + schema + (useTLS ? "?sslMode=verify-full" : "");
			case SQLITE:
				return "jdbc:sqlite:" + location;
			default:
				return "jdbc:mariadb://" + location + "/" + schema;
		}
	}


	/**
	 * Gibt den Namen des "root"-Schemas des DBMS zurück, sofern das DBMS eines hat.
	 *
	 * @return der Namen des "root"-Schemas
	 */
	public String getRootSchema() {
		switch (this) {
			case MDB:
				return "PUBLIC";
			case MSSQL:
				return "master";
			case MYSQL:
				return "mysql";
			case MARIA_DB:
				return "mysql";
			case SQLITE:
				return "";
			default:
				return null;
		}
	}


	/**
	 * Liefert zu dem Treibernamen als String das zugehörige Treiber-Objekt
	 * dieser Aufzählung
	 *
	 * @param driverName   der Treiername als String
	 *
	 * @return das Treiber-Objekt dieser Aufzählung
	 */
	public static DBDriver fromString(final String driverName) {
		return switch (driverName.toUpperCase()) {
			case "MDB" -> MDB;
			case "MSSQL" -> MSSQL;
			case "MYSQL" -> MYSQL;
			case "MARIA_DB" -> MARIA_DB;
			case "SQLITE" -> SQLITE;
			default -> null;
		};
	}


	/**
	 * Prüft, ob dieser Treiber der gleiche ist, wie der durch den String übergebene
	 * Treiber.
	 *
	 * @param driverName   der Name des Treiber zum Vergleichen
	 *
	 * @return true, falls die Treiber übereinstimmen und ansonsten false
	 */
	public boolean is(final String driverName) {
		return this == fromString(driverName);
	}

}
