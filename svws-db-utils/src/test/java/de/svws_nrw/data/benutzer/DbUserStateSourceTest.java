package de.svws_nrw.data.benutzer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.core.types.benutzer.BenutzerTyp;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.views.benutzer.DTOViewBenutzerdetails;
import de.svws_nrw.db.login.UserState;

/**
 * Tests für {@link DbUserStateSource}.
 */
@DisplayName("DbUserStateSource")
class DbUserStateSourceTest {

	private static DTOViewBenutzerdetails userDetails(final BenutzerTyp typ, final Long typId) {
		final DTOViewBenutzerdetails dto = mock(DTOViewBenutzerdetails.class);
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
		when(conn.queryByKey(DTOViewBenutzerdetails.class, 42L)).thenReturn(userDetails(BenutzerTyp.LEHRER, 7L));
		final UserState state = DbUserStateSource.load(conn, 42).orElseThrow();
		assertEquals("Lehrer", state.username());
		assertEquals("$2a$10$hash", state.passwordHash());
		assertEquals(7L, state.idLehrer());
	}

	@Test
	@DisplayName("Allgemeiner Benutzer: keine Lehrer-ID")
	void load_returnsNoIdLehrer_whenUserIsGeneral() {
		final DBEntityManager conn = mock(DBEntityManager.class);
		when(conn.queryByKey(DTOViewBenutzerdetails.class, 42L)).thenReturn(userDetails(BenutzerTyp.ALLGEMEIN, 3L));
		assertNull(DbUserStateSource.load(conn, 42).orElseThrow().idLehrer());
	}

	@Test
	@DisplayName("Die Admin-Eigenschaft wird aus der Datenbank übernommen")
	void load_returnsIstAdmin() {
		final DBEntityManager conn = mock(DBEntityManager.class);
		final DTOViewBenutzerdetails admin = userDetails(BenutzerTyp.ALLGEMEIN, null);
		admin.IstAdmin = true;
		when(conn.queryByKey(DTOViewBenutzerdetails.class, 42L)).thenReturn(admin);
		assertTrue(DbUserStateSource.load(conn, 42).orElseThrow().istAdmin());
		admin.IstAdmin = null;
		assertFalse(DbUserStateSource.load(conn, 42).orElseThrow().istAdmin());
	}

	@Test
	@DisplayName("Fehlender Benutzer: leer")
	void load_returnsEmpty_whenUserMissing() {
		final DBEntityManager conn = mock(DBEntityManager.class);
		assertTrue(DbUserStateSource.load(conn, 42).isEmpty());
	}

}
