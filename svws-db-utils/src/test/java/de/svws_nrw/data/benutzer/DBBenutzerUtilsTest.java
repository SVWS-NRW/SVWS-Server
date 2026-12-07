package de.svws_nrw.data.benutzer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.core.types.benutzer.BenutzerTyp;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.DBException;
import de.svws_nrw.db.dto.current.views.benutzer.DTOViewBenutzerdetails;

/**
 * Tests für {@link DBBenutzerUtils#pruefePasswort(Benutzer, String)}. Der Anmelde-Cache benötigt dabei den
 * Passwort-Hash, gegen den das Kennwort tatsächlich geprüft wurde.
 */
@DisplayName("DBBenutzerUtils.pruefePasswort")
class DBBenutzerUtilsTest {

	private static final String HASH = Benutzer.erstellePasswortHash("geheim");

	private DBEntityManager conn;
	private Benutzer user;

	private static DTOViewBenutzerdetails userDetails(final long id, final String name, final String hash) {
		final DTOViewBenutzerdetails dto = mock(DTOViewBenutzerdetails.class);
		dto.ID = id;
		dto.Benutzername = name;
		dto.PasswordHash = hash;
		dto.Typ = BenutzerTyp.LEHRER;
		dto.TypID = 7L;
		return dto;
	}

	@BeforeEach
	void setup() throws DBException {
		conn = mock(DBEntityManager.class);
		user = mock(Benutzer.class);
		when(user.getEntityManager()).thenReturn(conn);
		when(conn.useDBLogin()).thenReturn(false);
		when(conn.queryAll(DTOViewBenutzerdetails.class)).thenReturn(List.of(userDetails(42, "Lehrer", HASH), userDetails(43, "Admin", null)));
	}

	@Test
	@DisplayName("Korrektes Kennwort liefert den kanonischen Namen und den geprüften Hash")
	void pruefePasswort_returnsCanonicalNameAndHash_whenPasswordCorrect() throws DBException {
		when(user.getUsername()).thenReturn("lehrer");
		final DBBenutzerUtils.PasswordCheck check = DBBenutzerUtils.pruefePasswort(user, "geheim");
		assertEquals("Lehrer", check.username());
		assertEquals(HASH, check.passwordHash());
	}

	@Test
	@DisplayName("Falsches Kennwort liefert null")
	void pruefePasswort_returnsNull_whenPasswordWrong() throws DBException {
		when(user.getUsername()).thenReturn("Lehrer");
		assertNull(DBBenutzerUtils.pruefePasswort(user, "falsch"));
		assertNull(DBBenutzerUtils.pruefePasswort(user, ""));
	}

	@Test
	@DisplayName("Benutzer ohne Hash und leeres Kennwort liefert den Namen ohne Hash")
	void pruefePasswort_returnsNameWithoutHash_whenUserHasNoHashAndPasswordEmpty() throws DBException {
		when(user.getUsername()).thenReturn("admin");
		final DBBenutzerUtils.PasswordCheck check = DBBenutzerUtils.pruefePasswort(user, "");
		assertEquals("Admin", check.username());
		assertNull(check.passwordHash());
		assertNull(DBBenutzerUtils.pruefePasswort(user, "irgendwas"));
	}

	@Test
	@DisplayName("Unbekannter Benutzer liefert null")
	void pruefePasswort_returnsNull_whenUserUnknown() throws DBException {
		when(user.getUsername()).thenReturn("Niemand");
		assertNull(DBBenutzerUtils.pruefePasswort(user, "geheim"));
	}

	@Test
	@DisplayName("Die Textdarstellung des Ergebnisses enthält den Hash nicht")
	void passwordCheckToString_doesNotContainHash() {
		final String text = new DBBenutzerUtils.PasswordCheck("Lehrer", HASH).toString();
		assertEquals(-1, text.indexOf(HASH));
	}

}
