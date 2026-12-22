package de.svws_nrw.data.benutzer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.core.types.benutzer.BenutzerTyp;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.DBException;
import de.svws_nrw.db.dto.current.views.benutzer.DTOViewBenutzerAnmeldung;
import de.svws_nrw.db.dto.current.views.benutzer.DTOViewBenutzerKompetenz;
import de.svws_nrw.db.dto.current.views.benutzer.DTOViewBenutzerdetails;
import de.svws_nrw.db.login.UserPermissions;

/**
 * Tests für {@link DBBenutzerUtils#pruefePasswort(Benutzer, String)}. Der Anmelde-Cache benötigt dabei den
 * Passwort-Hash, gegen den das Kennwort tatsächlich geprüft wurde.
 */
@DisplayName("DBBenutzerUtils.pruefePasswort")
class DBBenutzerUtilsTest {

	private static final String HASH = Benutzer.erstellePasswortHash("geheim");

	private DBEntityManager conn;
	private Benutzer user;

	private static DTOViewBenutzerAnmeldung userDetails(final long id, final String name, final String hash) {
		final DTOViewBenutzerAnmeldung dto = mock(DTOViewBenutzerAnmeldung.class);
		dto.ID = id;
		dto.IstAdmin = (id == 43);
		dto.Kompetenzen = (id == 42) ? "11,12" : null;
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
		givenBenutzer(userDetails(42, "Lehrer", HASH), userDetails(43, "Admin", null));
	}

	/**
	 * Simuliert die Suche nach dem Benutzernamen ohne Beachtung der Groß- und Kleinschreibung in der Datenbank.
	 *
	 * @param benutzer   die Benutzer in der Datenbank
	 */
	private void givenBenutzer(final DTOViewBenutzerAnmeldung... benutzer) {
		when(conn.queryList(anyString(), eq(DTOViewBenutzerAnmeldung.class), any())).thenAnswer(invocation -> {
			final String name = ((String) invocation.getArgument(2)).toLowerCase(Locale.GERMAN);
			return Arrays.stream(benutzer).filter(b -> b.Benutzername.toLowerCase(Locale.GERMAN).equals(name)).toList();
		});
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
	@DisplayName("Es wird nur der passende Benutzer gelesen, nicht alle Benutzer")
	void pruefePasswort_doesNotReadAllUsers() throws DBException {
		when(user.getUsername()).thenReturn("LEHRER");
		assertEquals("Lehrer", DBBenutzerUtils.pruefePasswort(user, "geheim").username());
		verify(conn, never()).queryAll(DTOViewBenutzerAnmeldung.class);
	}

	@Test
	@DisplayName("Mehrere Benutzernamen, die sich nur in der Schreibweise unterscheiden: die exakte Schreibweise hat Vorrang")
	void pruefePasswort_prefersExactName_whenNamesDifferOnlyInCase() throws DBException {
		givenBenutzer(userDetails(50, "Mueller", HASH), userDetails(51, "mueller", HASH));
		when(user.getUsername()).thenReturn("mueller");
		assertEquals("mueller", DBBenutzerUtils.pruefePasswort(user, "geheim").username());
		verify(user).setId(51L);
	}

	@Test
	@DisplayName("Mehrere Benutzernamen, die sich nur in der Schreibweise unterscheiden, ohne exakte Schreibweise: Anmeldung abgelehnt")
	void pruefePasswort_returnsNull_whenNameAmbiguous() throws DBException {
		givenBenutzer(userDetails(50, "Mueller", HASH), userDetails(51, "mueller", HASH));
		when(user.getUsername()).thenReturn("MUELLER");
		assertNull(DBBenutzerUtils.pruefePasswort(user, "geheim"));
		verify(user, never()).setId(any());
	}

	@Test
	@DisplayName("Das Ergebnis enthält die Admin-Eigenschaft und die Kompetenzen des Benutzers")
	void pruefePasswort_returnsPermissions() throws DBException {
		when(user.getUsername()).thenReturn("Admin");
		assertEquals(new UserPermissions(true, Set.of()), DBBenutzerUtils.pruefePasswort(user, "").permissions());
		when(user.getUsername()).thenReturn("Lehrer");
		assertEquals(new UserPermissions(false, Set.of(11L, 12L)), DBBenutzerUtils.pruefePasswort(user, "geheim").permissions());
	}

	@Test
	@DisplayName("leseKompetenzen mit bekannten Berechtigungen: Kompetenzen und Lehrerfunktionen ohne Lesen der Benutzerdetails und Kompetenzen")
	void leseKompetenzen_withKnownPermissions_doesNotReadBenutzerdetailsAndKompetenzen() throws DBException {
		final List<BenutzerKompetenz> kompetenzen = new ArrayList<>();
		when(user.getKompetenzen()).thenReturn(kompetenzen);
		when(user.getId()).thenReturn(42L);
		when(user.getIdLehrer()).thenReturn(7L);
		final long idAnsehen = BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_ANSEHEN.daten.id;
		final long idAendern = BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_AENDERN.daten.id;
		try (MockedStatic<DataBenutzerDaten> daten = mockStatic(DataBenutzerDaten.class)) {
			daten.when(() -> DataBenutzerDaten.getKlassenVonKlassenleitungen(conn, BenutzerTyp.LEHRER.id, 7L)).thenReturn(List.of(5L));
			daten.when(() -> DataBenutzerDaten.getKlassenVonAbteilungsleitungen(conn, BenutzerTyp.LEHRER.id, 7L)).thenReturn(List.of(6L));

			DBBenutzerUtils.leseKompetenzen(user, new UserPermissions(true, Set.of(idAendern, idAnsehen)));

			assertEquals(List.of(BenutzerKompetenz.ADMIN, BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_ANSEHEN,
					BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_AENDERN), kompetenzen);
			verify(user).setKlassenIDs(List.of(5L, 6L));
			verify(user).setAbteilungenKlassenIDs(List.of(6L));
		}
		verify(conn, never()).queryList(anyString(), eq(DTOViewBenutzerKompetenz.class), any());
		verify(conn, never()).queryList(anyString(), eq(DTOViewBenutzerdetails.class), any());
		verify(conn, never()).queryAll(DTOViewBenutzerdetails.class);
	}

	@Test
	@DisplayName("leseKompetenzen für einen Nicht-Admin ohne Lehrer: nur die bekannten zugeordneten Kompetenzen")
	void leseKompetenzen_withKnownPermissionsNoAdmin_addsOnlyKnownKompetenzen() throws DBException {
		final List<BenutzerKompetenz> kompetenzen = new ArrayList<>(List.of(BenutzerKompetenz.ADMIN));
		when(user.getKompetenzen()).thenReturn(kompetenzen);
		when(user.getId()).thenReturn(43L);
		when(user.getIdLehrer()).thenReturn(null);
		final long idAnsehen = BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_ANSEHEN.daten.id;

		DBBenutzerUtils.leseKompetenzen(user, new UserPermissions(false, Set.of(idAnsehen, (long) BenutzerKompetenz.KEINE.daten.id, 999_999L)));

		assertEquals(List.of(BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_ANSEHEN), kompetenzen);
		verify(user, never()).setKlassenIDs(any());
	}

	@Test
	@DisplayName("Die Textdarstellung des Ergebnisses enthält den Hash nicht")
	void passwordCheckToString_doesNotContainHash() {
		final String text = new DBBenutzerUtils.PasswordCheck("Lehrer", HASH, UserPermissions.NONE).toString();
		assertEquals(-1, text.indexOf(HASH));
	}

}
