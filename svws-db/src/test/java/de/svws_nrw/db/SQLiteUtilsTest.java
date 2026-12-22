package de.svws_nrw.db;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests für die Klasse {@link SQLiteUtils}.
 */
@DisplayName("SQLiteUtils")
class SQLiteUtilsTest {

	@Test
	@DisplayName("Concat wird durch den Operator || ersetzt")
	void replaceConcat_replacesConcat() {
		assertEquals("SELECT a ||  ' ' ||  b FROM t", SQLiteUtils.replaceConcat("SELECT Concat(a, ' ', b) FROM t"));
	}

	@Test
	@DisplayName("GROUP_CONCAT und CONCAT_WS bleiben unverändert, da SQLite sie selbst kennt")
	void replaceConcat_keepsGroupConcatAndConcatWs() {
		final String sql = "SELECT CONCAT_WS(',', (SELECT GROUP_CONCAT(k.ID) FROM k), (SELECT group_concat(g.ID) FROM g)) FROM t";
		assertEquals(sql, SQLiteUtils.replaceConcat(sql));
	}

}
