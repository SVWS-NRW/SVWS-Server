package de.svws_nrw.data.benutzer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.base.crypto.AESCBC;
import de.svws_nrw.base.crypto.AESException;
import de.svws_nrw.core.types.benutzer.BenutzerTyp;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.benutzer.DTOBenutzerMail;
import de.svws_nrw.db.dto.current.svws.auth.DTOCredentials;
import de.svws_nrw.db.dto.current.views.benutzer.DTOViewBenutzerdetails;
import jakarta.ws.rs.core.Response.Status;

/**
 * Das SMTP-Kennwort eines Benutzers ist mit einem Schlüssel aus seinem Anmeldenamen und seinem Kennwort verschlüsselt. Ändert sich
 * eins davon und kann das SMTP-Kennwort nicht umgeschlüsselt werden, wird es geleert, damit es neu eingegeben werden kann.
 */
@DisplayName("Tests für das SMTP-Kennwort beim Ändern von Anmeldename und Kennwort")
@ExtendWith(MockitoExtension.class)
class DataBenutzerDatenSmtpPasswordTest {

	private static final long ID_ADMIN = 1L;
	private static final long ID_BENUTZER = 42L;
	private static final long ID_CREDENTIALS = 77L;
	private static final String USERNAME = "MUE";
	private static final String PASSWORD_OLD = "alt";
	private static final String PASSWORD_NEW = "neu";
	private static final String SMTP_PASSWORD = "smtp-geheim";

	@Mock
	private DBEntityManager conn;

	@Mock
	private Benutzer loggedIn;

	private DTOCredentials credentials;

	@BeforeEach
	void setUp() {
		credentials = new DTOCredentials(ID_CREDENTIALS, USERNAME);
		lenient().when(conn.getUser()).thenReturn(loggedIn);
		lenient().when(conn.queryByKey(DTOViewBenutzerdetails.class, ID_BENUTZER)).thenReturn(userDetails());
		lenient().when(conn.queryByKey(DTOCredentials.class, ID_CREDENTIALS)).thenReturn(credentials);
		lenient().when(conn.queryAll(DTOCredentials.class)).thenReturn(List.of(credentials));
	}

	@Test
	@DisplayName("Ein Admin ändert den Anmeldenamen eines anderen Benutzers: das SMTP-Kennwort wird geleert")
	void testUsernameOfOtherUser() throws Exception {
		loggedInAs(ID_ADMIN);
		final DTOBenutzerMail mail = mailWithSmtpPassword(USERNAME, PASSWORD_OLD);

		assertThat(new DataBenutzerDaten(conn).setBenutzername(ID_BENUTZER, "MUELLER").getStatus()).isEqualTo(Status.NO_CONTENT.getStatusCode());

		assertThat(credentials.Benutzername).isEqualTo("MUELLER");
		assertThat(mail.SMTPPassword).isEmpty();
		assertThat(mail.Email).isEqualTo("mue@example.org");
		assertThat(mail.SMTPUsername).isEqualTo("mue");
		verify(conn).transactionPersist(mail);
	}

	@Test
	@DisplayName("Der Anmeldename wird auf denselben Wert gesetzt: das SMTP-Kennwort bleibt")
	void testUsernameUnchanged() throws Exception {
		loggedInAs(ID_ADMIN);

		assertThat(new DataBenutzerDaten(conn).setBenutzername(ID_BENUTZER, USERNAME).getStatus()).isEqualTo(Status.OK.getStatusCode());

		verify(conn, never()).queryByKey(DTOBenutzerMail.class, ID_BENUTZER);
		verify(conn, never()).transactionPersist(any(DTOBenutzerMail.class));
	}

	@Test
	@DisplayName("Ein Admin setzt das Kennwort eines anderen Benutzers: das SMTP-Kennwort wird geleert")
	void testPasswordOfOtherUser() throws Exception {
		loggedInAs(ID_ADMIN);
		final DTOBenutzerMail mail = mailWithSmtpPassword(USERNAME, PASSWORD_OLD);

		assertThat(new DataBenutzerDaten(conn).setPassword(ID_BENUTZER, PASSWORD_NEW).getStatus()).isEqualTo(Status.NO_CONTENT.getStatusCode());

		assertThat(mail.SMTPPassword).isEmpty();
		assertThat(mail.Email).isEqualTo("mue@example.org");
		verify(conn).transactionPersist(mail);
	}

	@Test
	@DisplayName("Ein Benutzer ändert sein eigenes Kennwort: das SMTP-Kennwort wird mit dem neuen Kennwort verschlüsselt")
	void testOwnPasswordReencrypts() throws Exception {
		loggedInAs(ID_BENUTZER);
		when(loggedIn.getUsername()).thenReturn(USERNAME);
		when(loggedIn.getAES()).thenReturn(Benutzer.getAESInstance(USERNAME, PASSWORD_OLD));
		final DTOBenutzerMail mail = mailWithSmtpPassword(USERNAME, PASSWORD_OLD);

		new DataBenutzerDaten(conn).setPassword(ID_BENUTZER, PASSWORD_NEW);

		assertThat(decrypt(mail.SMTPPassword, USERNAME, PASSWORD_NEW)).isEqualTo(SMTP_PASSWORD);
		verify(conn).transactionPersist(mail);
	}

	@Test
	@DisplayName("Ein Benutzer ändert sein eigenes Kennwort, das SMTP-Kennwort ist nicht entschlüsselbar: es wird geleert")
	void testOwnPasswordNotDecryptable() throws Exception {
		loggedInAs(ID_BENUTZER);
		lenient().when(loggedIn.getUsername()).thenReturn(USERNAME);
		when(loggedIn.getAES()).thenReturn(Benutzer.getAESInstance(USERNAME, PASSWORD_OLD));
		final DTOBenutzerMail mail = mailWithSmtpPassword("ALTERNAME", PASSWORD_OLD);

		new DataBenutzerDaten(conn).setPassword(ID_BENUTZER, PASSWORD_NEW);

		assertThat(mail.SMTPPassword).isEmpty();
		verify(conn).transactionPersist(mail);
	}

	@Test
	@DisplayName("Ohne E-Mail-Daten wird beim Ändern von Anmeldename und Kennwort nichts angelegt")
	void testWithoutEmailData() throws Exception {
		loggedInAs(ID_ADMIN);
		lenient().when(conn.queryByKey(DTOBenutzerMail.class, ID_BENUTZER)).thenReturn(null);

		new DataBenutzerDaten(conn).setBenutzername(ID_BENUTZER, "MUELLER");
		new DataBenutzerDaten(conn).setPassword(ID_BENUTZER, PASSWORD_NEW);

		verify(conn, never()).transactionPersist(any(DTOBenutzerMail.class));
	}

	@ParameterizedTest
	@NullAndEmptySource
	@DisplayName("Ohne SMTP-Kennwort bleiben die E-Mail-Daten beim Ändern von Anmeldename und Kennwort unverändert")
	void testWithoutSmtpPassword(final String smtpPassword) throws Exception {
		loggedInAs(ID_ADMIN);
		final DTOBenutzerMail mail = mail();
		mail.SMTPPassword = smtpPassword;
		lenient().when(conn.queryByKey(DTOBenutzerMail.class, ID_BENUTZER)).thenReturn(mail);

		new DataBenutzerDaten(conn).setBenutzername(ID_BENUTZER, "MUELLER");
		new DataBenutzerDaten(conn).setPassword(ID_BENUTZER, PASSWORD_NEW);

		assertThat(mail.SMTPPassword).isEqualTo(smtpPassword);
		verify(conn, never()).transactionPersist(any(DTOBenutzerMail.class));
	}

	private void loggedInAs(final long id) {
		when(loggedIn.getId()).thenReturn(id);
	}

	private static DTOViewBenutzerdetails userDetails() {
		final DTOViewBenutzerdetails view = mock(DTOViewBenutzerdetails.class);
		view.ID = ID_BENUTZER;
		view.credentialID = ID_CREDENTIALS;
		view.Typ = BenutzerTyp.ALLGEMEIN;
		view.Benutzername = USERNAME;
		return view;
	}

	private static DTOBenutzerMail mail() {
		final DTOBenutzerMail mail = new DTOBenutzerMail(ID_BENUTZER, "mue@example.org", "Anna Müller");
		mail.SMTPUsername = "mue";
		return mail;
	}

	/**
	 * Legt E-Mail-Daten mit einem SMTP-Kennwort an, das mit dem Schlüssel aus dem übergebenen Namen und Kennwort verschlüsselt ist.
	 *
	 * @param username   der Anmeldename für den Schlüssel
	 * @param password   das Kennwort für den Schlüssel
	 *
	 * @return die E-Mail-Daten
	 *
	 * @throws AESException   im Fehlerfall
	 */
	private DTOBenutzerMail mailWithSmtpPassword(final String username, final String password) throws AESException {
		final DTOBenutzerMail mail = mail();
		mail.SMTPPassword = Benutzer.getAESInstance(username, password).encryptBase64(SMTP_PASSWORD.getBytes(StandardCharsets.UTF_8));
		when(conn.queryByKey(DTOBenutzerMail.class, ID_BENUTZER)).thenReturn(mail);
		return mail;
	}

	private static String decrypt(final String encrypted, final String username, final String password) throws AESException {
		final AESCBC aes = Benutzer.getAESInstance(username, password);
		return new String(aes.decryptBase64(encrypted), StandardCharsets.UTF_8);
	}

}
