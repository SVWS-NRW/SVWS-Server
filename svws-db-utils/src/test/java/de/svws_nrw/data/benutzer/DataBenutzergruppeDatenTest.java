package de.svws_nrw.data.benutzer;

import java.util.List;

import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.benutzer.DTOBenutzergruppe;
import de.svws_nrw.db.dto.current.schild.benutzer.DTOBenutzergruppenKompetenz;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.ws.rs.core.Response.Status;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static de.svws_nrw.data.benutzer.BenutzerKompetenzTestFixtures.ABITURJAHRGAENGE_VERWALTEN;
import static de.svws_nrw.data.benutzer.BenutzerKompetenzTestFixtures.AENDERN;
import static de.svws_nrw.data.benutzer.BenutzerKompetenzTestFixtures.ANSEHEN;
import static de.svws_nrw.data.benutzer.BenutzerKompetenzTestFixtures.ANSEHEN_MIT_ABHAENGIGEN;
import static de.svws_nrw.data.benutzer.BenutzerKompetenzTestFixtures.LOESCHEN;
import static de.svws_nrw.data.benutzer.BenutzerKompetenzTestFixtures.UNBEKANNTE_KOMPETENZ;
import static de.svws_nrw.data.benutzer.BenutzerKompetenzTestFixtures.givenSchulform;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@DisplayName("DataBenutzergruppeDaten")
@ExtendWith(MockitoExtension.class)
class DataBenutzergruppeDatenTest {

	private static final long ID_GRUPPE = 3L;

	@Mock
	private DBEntityManager conn;

	private DataBenutzergruppeDaten dataBenutzergruppeDaten;

	@BeforeAll
	static void initCoreTypes() {
		ASDCoreTypeUtils.initAll();
	}

	@BeforeEach
	void setUp() {
		dataBenutzergruppeDaten = new DataBenutzergruppeDaten(conn);
		final var gruppe = new DTOBenutzergruppe(ID_GRUPPE, "Sekretariat", false);
		lenient().when(conn.queryByKey(DTOBenutzergruppe.class, ID_GRUPPE)).thenReturn(gruppe);
	}

	@Nested
	@DisplayName("addKompetenzen")
	class AddKompetenzen {

		@Test
		@DisplayName("Ändern wird zusammen mit der Voraussetzung Ansehen gespeichert")
		void addKompetenzen_aendern_persistsAnsehenAsVoraussetzung() {
			givenSchulform(conn, Schulform.GY);
			final var idsKompetenzen = List.of(AENDERN);

			final var response = dataBenutzergruppeDaten.addKompetenzen(ID_GRUPPE, idsKompetenzen);

			assertThat(response.getEntity()).isEqualTo(List.of(ANSEHEN, AENDERN));
			verify(conn).transactionPersist(new DTOBenutzergruppenKompetenz(ID_GRUPPE, ANSEHEN));
			verify(conn).transactionPersist(new DTOBenutzergruppenKompetenz(ID_GRUPPE, AENDERN));
		}

		@Test
		@DisplayName("Bereits gesetzte Kompetenzen werden ohne Fehler übersprungen")
		void addKompetenzen_alreadyPresent_skipsPersist() {
			givenSchulform(conn, Schulform.GY);
			givenStoredKompetenzen(ANSEHEN, AENDERN);
			final var idsKompetenzen = List.of(ANSEHEN, AENDERN);

			final var response = dataBenutzergruppeDaten.addKompetenzen(ID_GRUPPE, idsKompetenzen);

			assertThat(response.getEntity()).isEqualTo(List.of(ANSEHEN, AENDERN));
			verify(conn, never()).transactionPersist(any());
		}

		@Test
		@DisplayName("Altdaten: Bei gesetztem Ändern ohne Ansehen wird nur Ansehen ergänzt")
		void addKompetenzen_legacyAendernWithoutAnsehen_persistsOnlyAnsehen() {
			givenSchulform(conn, Schulform.GY);
			givenStoredKompetenzen(AENDERN);
			final var idsKompetenzen = List.of(AENDERN);

			dataBenutzergruppeDaten.addKompetenzen(ID_GRUPPE, idsKompetenzen);

			verify(conn).transactionPersist(new DTOBenutzergruppenKompetenz(ID_GRUPPE, ANSEHEN));
			verify(conn, never()).transactionPersist(new DTOBenutzergruppenKompetenz(ID_GRUPPE, AENDERN));
		}

		@Test
		@DisplayName("Für die Schulform unzulässige Kompetenz: 403")
		void addKompetenzen_kompetenzNotAllowedForSchulform_throwsForbidden() {
			givenSchulform(conn, Schulform.G);
			final var idsKompetenzen = List.of(ABITURJAHRGAENGE_VERWALTEN);

			final var e = catchThrowableOfType(ApiOperationException.class, () -> dataBenutzergruppeDaten.addKompetenzen(ID_GRUPPE, idsKompetenzen));

			assertThat(e.getStatus()).isEqualTo(Status.FORBIDDEN);
			verify(conn, never()).transactionPersist(any());
		}

		@Test
		@DisplayName("Fehlende Kompetenz-IDs: 404")
		void addKompetenzen_idsKompetenzenNull_throwsNotFound() {
			final var e = catchThrowableOfType(ApiOperationException.class, () -> dataBenutzergruppeDaten.addKompetenzen(ID_GRUPPE, null));

			assertThat(e.getStatus()).isEqualTo(Status.NOT_FOUND);
			verify(conn, never()).transactionPersist(any());
		}

		@Test
		@DisplayName("Unbekannte Kompetenz-ID: 404")
		void addKompetenzen_unknownKompetenz_throwsNotFound() {
			final var idsKompetenzen = List.of(UNBEKANNTE_KOMPETENZ);

			final var e = catchThrowableOfType(ApiOperationException.class, () -> dataBenutzergruppeDaten.addKompetenzen(ID_GRUPPE, idsKompetenzen));

			assertThat(e.getStatus()).isEqualTo(Status.NOT_FOUND);
			verify(conn, never()).transactionPersist(any());
		}

	}

	@Nested
	@DisplayName("removeKompetenzen")
	class RemoveKompetenzen {

		@Test
		@DisplayName("Entfernen von Ansehen entfernt auch die davon abhängigen Kompetenzen")
		void removeKompetenzen_ansehen_removesDependentKompetenzen() {
			givenSchulform(conn, Schulform.GY);
			givenStoredKompetenzen(ANSEHEN, AENDERN, LOESCHEN);
			final var idsKompetenzen = List.of(ANSEHEN);

			final var response = dataBenutzergruppeDaten.removeKompetenzen(ID_GRUPPE, idsKompetenzen);

			assertThat(response.getEntity()).isEqualTo(ANSEHEN_MIT_ABHAENGIGEN);
			verify(conn).transactionRemove(new DTOBenutzergruppenKompetenz(ID_GRUPPE, ANSEHEN));
			verify(conn).transactionRemove(new DTOBenutzergruppenKompetenz(ID_GRUPPE, AENDERN));
			verify(conn).transactionRemove(new DTOBenutzergruppenKompetenz(ID_GRUPPE, LOESCHEN));
		}

		@Test
		@DisplayName("Nicht gesetzte Kompetenzen werden ohne Fehler übersprungen")
		void removeKompetenzen_notStored_skipsWithoutError() {
			givenSchulform(conn, Schulform.GY);
			final var idsKompetenzen = List.of(AENDERN);

			final var response = dataBenutzergruppeDaten.removeKompetenzen(ID_GRUPPE, idsKompetenzen);

			assertThat(response.getEntity()).isEqualTo(List.of(AENDERN));
			verify(conn, never()).transactionRemove(any());
		}

		@Test
		@DisplayName("Altdaten: Entfernen von nicht gesetztem Ansehen entfernt das gesetzte Ändern")
		void removeKompetenzen_legacyAendernWithoutAnsehen_removesAendern() {
			givenSchulform(conn, Schulform.GY);
			givenStoredKompetenzen(AENDERN);
			final var idsKompetenzen = List.of(ANSEHEN);

			dataBenutzergruppeDaten.removeKompetenzen(ID_GRUPPE, idsKompetenzen);

			verify(conn).transactionRemove(new DTOBenutzergruppenKompetenz(ID_GRUPPE, AENDERN));
		}

		@Test
		@DisplayName("Entfernen von Ändern lässt Ansehen bestehen")
		void removeKompetenzen_aendern_keepsAnsehen() {
			givenSchulform(conn, Schulform.GY);
			givenStoredKompetenzen(ANSEHEN, AENDERN);
			final var idsKompetenzen = List.of(AENDERN);

			dataBenutzergruppeDaten.removeKompetenzen(ID_GRUPPE, idsKompetenzen);

			verify(conn, never()).transactionRemove(new DTOBenutzergruppenKompetenz(ID_GRUPPE, ANSEHEN));
		}

	}

	@Nested
	@DisplayName("remove")
	class Remove {

		@Test
		@DisplayName("Fehlende Liste: 400 ohne Datenbankzugriff")
		void remove_null_throwsBadRequest() {
			final var e = catchThrowableOfType(ApiOperationException.class, () -> dataBenutzergruppeDaten.remove(null));

			assertThat(e.getStatus()).isEqualTo(Status.BAD_REQUEST);
			assertThat(e.getMessage()).isEqualTo("Der Request darf nicht null sein.");
			verifyNoInteractions(conn);
		}

	}

	private void givenStoredKompetenzen(final long... idsKompetenzen) {
		BenutzerKompetenzTestFixtures.givenStoredKompetenzen(conn, DTOBenutzergruppenKompetenz.class, DTOBenutzergruppenKompetenz::new, ID_GRUPPE, idsKompetenzen);
	}

}
