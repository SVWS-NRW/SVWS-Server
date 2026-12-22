package de.svws_nrw.data.benutzer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.core.types.benutzer.BenutzerTyp;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.views.benutzer.DTOViewBenutzerAnmeldung;
import de.svws_nrw.db.login.UserPermissions;
import de.svws_nrw.db.login.UserState;

/**
 * Tests für {@link DbUserStateSource}.
 */
@DisplayName("DbUserStateSource")
class DbUserStateSourceTest {

	private static DTOViewBenutzerAnmeldung userDetails(final BenutzerTyp typ, final Long typId) {
		final DTOViewBenutzerAnmeldung dto = mock(DTOViewBenutzerAnmeldung.class);
		dto.ID = 42L;
		dto.Benutzername = "Lehrer";
		dto.PasswordHash = "$2a$10$hash";
		dto.Typ = typ;
		dto.TypID = typId;
		return dto;
	}

	@Test
	@DisplayName("Lehrer-Benutzer: Name, Hash und Lehrer-ID")
	void load_returnsNameHashAndIdLehrer_whenUserIsLehrer() {
		final DBEntityManager conn = mock(DBEntityManager.class);
		when(conn.queryByKey(DTOViewBenutzerAnmeldung.class, 42L)).thenReturn(userDetails(BenutzerTyp.LEHRER, 7L));
		final UserState state = DbUserStateSource.load(conn, 42).orElseThrow();
		assertEquals("Lehrer", state.username());
		assertEquals("$2a$10$hash", state.passwordHash());
		assertEquals(7L, state.idLehrer());
	}

	@Test
	@DisplayName("Allgemeiner Benutzer: keine Lehrer-ID")
	void load_returnsNoIdLehrer_whenUserIsGeneral() {
		final DBEntityManager conn = mock(DBEntityManager.class);
		when(conn.queryByKey(DTOViewBenutzerAnmeldung.class, 42L)).thenReturn(userDetails(BenutzerTyp.ALLGEMEIN, 3L));
		assertNull(DbUserStateSource.load(conn, 42).orElseThrow().idLehrer());
	}

	@Test
	@DisplayName("Admin-Eigenschaft und Kompetenzen werden aus der Datenbank übernommen")
	void load_returnsPermissions() {
		final DBEntityManager conn = mock(DBEntityManager.class);
		final DTOViewBenutzerAnmeldung admin = userDetails(BenutzerTyp.ALLGEMEIN, null);
		admin.IstAdmin = true;
		admin.Kompetenzen = "11,12,11";
		when(conn.queryByKey(DTOViewBenutzerAnmeldung.class, 42L)).thenReturn(admin);
		assertEquals(new UserPermissions(true, Set.of(11L, 12L)), DbUserStateSource.load(conn, 42).orElseThrow().permissions());
		admin.IstAdmin = null;
		admin.Kompetenzen = null;
		assertEquals(UserPermissions.NONE, DbUserStateSource.load(conn, 42).orElseThrow().permissions());
	}

	@Test
	@DisplayName("Fehlender Benutzer: leer")
	void load_returnsEmpty_whenUserMissing() {
		final DBEntityManager conn = mock(DBEntityManager.class);
		assertTrue(DbUserStateSource.load(conn, 42).isEmpty());
	}

}
