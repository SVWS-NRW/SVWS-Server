package de.svws_nrw.db;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests für die Prüfung der Verbindungsdaten in {@link DBDriver}, damit über den Ort oder den Schema-Namen keine
 * weiteren Parameter in die JDBC-URL eingefügt werden können.
 */
@DisplayName("DBDriver: Prüfung der Verbindungsdaten")
class DBDriverTest {

	@ParameterizedTest(name = "\"{0}\"")
	@ValueSource(strings = { "localhost", "localhost:3306", "db.schule.local", "db.schule.local:3306", "svws_mariadb", "mariadb-test:3307",
		"192.168.1.10", "192.168.1.10:3306", "[::1]", "[::1]:3306", "[fe80::1]:3306" })
	@DisplayName("Gültige Orte für MariaDB und MySQL")
	void gueltigeOrte(final String location) {
		assertThat(DBDriver.MARIA_DB.isValidLocation(location)).isTrue();
		assertThat(DBDriver.MYSQL.isValidLocation(location)).isTrue();
		assertThat(DBDriver.MSSQL.isValidLocation(location)).isTrue();
	}

	@ParameterizedTest(name = "\"{0}\"")
	@ValueSource(strings = { "", " ", "localhost/schema", "localhost?param=1", "localhost:3306/x?param=1", "localhost;param=1", "localhost&a=b",
		"localhost:port", "localhost:123456", "host,other", "address=(host=a)", "localhost#x", "local host", "-localhost", "localhost.",
		"localhost\\SQLEXPRESS" })
	@DisplayName("Ungültige Orte für MariaDB und MySQL")
	void ungueltigeOrte(final String location) {
		assertThat(DBDriver.MARIA_DB.isValidLocation(location)).isFalse();
		assertThat(DBDriver.MYSQL.isValidLocation(location)).isFalse();
	}

	@ParameterizedTest(name = "\"{0}\"")
	@ValueSource(strings = { "localhost\\SQLEXPRESS", "server\\SCHILD:1433", "server:1433" })
	@DisplayName("Gültige Orte mit Instanz-Namen für den MS SQL Server")
	void gueltigeOrteMSSQL(final String location) {
		assertThat(DBDriver.MSSQL.isValidLocation(location)).isTrue();
	}

	@ParameterizedTest(name = "\"{0}\"")
	@ValueSource(strings = { "localhost;databaseName=x", "localhost\\SQL;x=y", "localhost\\", "localhost\\a\\b", "localhost:1433;x=y" })
	@DisplayName("Ungültige Orte für den MS SQL Server")
	void ungueltigeOrteMSSQL(final String location) {
		assertThat(DBDriver.MSSQL.isValidLocation(location)).isFalse();
	}

	@Test
	@DisplayName("Null ist bei den Server-basierten DBMS kein gültiger Ort")
	void ortNull() {
		assertThat(DBDriver.MARIA_DB.isValidLocation(null)).isFalse();
		assertThat(DBDriver.MSSQL.isValidLocation(null)).isFalse();
	}

	@ParameterizedTest(name = "\"{0}\"")
	@ValueSource(strings = { "", "svwsdb", "GymAbi01", "schild_nrw", "schule-2024", "Schüler", "a$b", "a b", "a.b", "Schild 2", "neu 1",
		"Schule.2024", "a'b", "a:b", "a%b" })
	@DisplayName("Gültige Schema-Namen für eine Verbindung")
	void gueltigeSchemaNamen(final String schema) {
		assertThat(DBDriver.isValidSchemaName(schema)).isTrue();
	}

	@ParameterizedTest(name = "\"{0}\"")
	@ValueSource(strings = { "svwsdb?param=1", "svwsdb&a=b", "a/b", "a;b", "a=b", "a#b", "a\\b" })
	@DisplayName("Ungültige Schema-Namen für eine Verbindung")
	void ungueltigeSchemaNamen(final String schema) {
		assertThat(DBDriver.isValidSchemaName(schema)).isFalse();
	}

	@Test
	@DisplayName("Null ist kein gültiger Schema-Name")
	void schemaNameNull() {
		assertThat(DBDriver.isValidSchemaName(null)).isFalse();
		assertThat(DBDriver.isValidNewSchemaName(null)).isFalse();
	}

	@ParameterizedTest(name = "\"{0}\"")
	@ValueSource(strings = { "svwsdb", "GymAbi01", "schild_nrw", "schule-2024", "Schüler", "a$b" })
	@DisplayName("Gültige Namen für ein neues Schema")
	void gueltigeNeueSchemaNamen(final String schema) {
		assertThat(DBDriver.isValidNewSchemaName(schema)).isTrue();
	}

	@ParameterizedTest(name = "\"{0}\"")
	@ValueSource(strings = { "", "neu 1", "Schule.2024", "a'b", "a`b", "a?b", "a/b" })
	@DisplayName("Ungültige Namen für ein neues Schema")
	void ungueltigeNeueSchemaNamen(final String schema) {
		assertThat(DBDriver.isValidNewSchemaName(schema)).isFalse();
	}

	@Test
	@DisplayName("Die JDBC-URL wird für gültige Verbindungsdaten unverändert erzeugt")
	void jdbcUrlGueltig() {
		assertThat(DBDriver.MARIA_DB.getJDBCUrl("localhost:3306", "svwsdb", false)).isEqualTo("jdbc:mariadb://localhost:3306/svwsdb");
		assertThat(DBDriver.MARIA_DB.getJDBCUrl("localhost", "", true)).isEqualTo("jdbc:mariadb://localhost/?sslMode=verify-full");
		assertThat(DBDriver.MYSQL.getJDBCUrl("localhost", "svwsdb", false)).isEqualTo("jdbc:mysql://localhost/svwsdb");
		assertThat(DBDriver.MARIA_DB.isValidConnection("localhost:3306", "Schild 2")).isTrue();
		assertThat(DBDriver.MARIA_DB.getJDBCUrl("localhost:3306", "Schild 2", false)).isEqualTo("jdbc:mariadb://localhost:3306/Schild 2");
		assertThat(DBDriver.MSSQL.getJDBCUrl("server\\SCHILD", "schild", false))
				.isEqualTo("jdbc:sqlserver://server\\SCHILD;databaseName=schild;encrypt=true;trustServerCertificate=true");
	}

	@Test
	@DisplayName("Bei Datei-basierten DBMS wird der Ort nicht geprüft")
	void jdbcUrlDateien() {
		assertThat(DBDriver.SQLITE.getJDBCUrl("/tmp/a b/x.sqlite", null, false)).isEqualTo("jdbc:sqlite:/tmp/a b/x.sqlite");
		assertThat(DBDriver.MDB.getJDBCUrl("C:\\Daten\\schild.mdb", "PUBLIC", false)).startsWith("jdbc:ucanaccess://C:\\Daten\\schild.mdb;");
	}

	@Test
	@DisplayName("Für ungültige Verbindungsdaten wird keine JDBC-URL erzeugt")
	void jdbcUrlUngueltig() {
		assertThatThrownBy(() -> DBDriver.MARIA_DB.getJDBCUrl("localhost/x?param=1", "svwsdb", false)).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> DBDriver.MARIA_DB.getJDBCUrl("localhost", "svwsdb?param=1", false)).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> DBDriver.MSSQL.getJDBCUrl("localhost;x=y", "schild", false)).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> DBDriver.MSSQL.getJDBCUrl("localhost", "schild;x=y", false)).isInstanceOf(IllegalArgumentException.class);
	}

}
