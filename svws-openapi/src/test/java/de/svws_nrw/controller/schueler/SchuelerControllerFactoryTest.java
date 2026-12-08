package de.svws_nrw.controller.schueler;

import de.svws_nrw.controller.schueler.create.SchuelerCreateController;
import de.svws_nrw.controller.schueler.einwilligung.SchuelerEinwilligungController;
import de.svws_nrw.controller.schueler.foerderempfehlung.SchuelerFoerderempfehlungController;
import de.svws_nrw.controller.schueler.kaoa.SchuelerKAoAController;
import de.svws_nrw.controller.schueler.leistungsdaten.SchuelerLeistungsdatenController;
import de.svws_nrw.controller.schueler.lernabschnitt.SchuelerLernabschnittController;
import de.svws_nrw.controller.schueler.lernplattform.SchuelerLernplattformController;
import de.svws_nrw.controller.schueler.liste.SchuelerListeController;
import de.svws_nrw.controller.schueler.liste.SchuelerListeEintragController;
import de.svws_nrw.controller.schueler.schulbesuch.SchuelerBisherigeSchuleController;
import de.svws_nrw.controller.schueler.schulbesuch.SchuelerMerkmalController;
import de.svws_nrw.controller.schueler.schulbesuch.SchuelerSchulbesuchController;
import de.svws_nrw.controller.schueler.sprachenfolge.SchuelerSprachenfolgeController;
import de.svws_nrw.controller.schueler.sprachpruefung.SchuelerSprachpruefungController;
import de.svws_nrw.controller.schueler.stammdaten.SchuelerStammdatenController;
import de.svws_nrw.controller.schueler.telefon.SchuelerTelefonController;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.repo.DbConnectionProvider;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class SchuelerControllerFactoryTest {

	@Mock
	private HttpServletRequest request;

	private MockedStatic<DBBenutzerUtils> dbBenutzerUtilsMock;
	private MockedStatic<DbConnectionProvider> dbConnectionProviderMock;

	@BeforeEach
	void setUp() {
		dbBenutzerUtilsMock = mockStatic(DBBenutzerUtils.class);
		dbConnectionProviderMock = mockStatic(DbConnectionProvider.class);

		final var conn = mock(DBEntityManager.class);
		dbConnectionProviderMock.when(DbConnectionProvider::getConnection)
				.thenReturn(conn);
	}

	@AfterEach
	void tearDown() {
		dbConnectionProviderMock.close();
		dbBenutzerUtilsMock.close();
	}

	@Test
	@DisplayName("withReadAccess | Factory wird erstellt und DBBenutzerUtils mit SCHUELER_INDIVIDUALDATEN_ANSEHEN aufgerufen")
	void withReadAccess() {
		final var factory = SchuelerControllerFactory.withReadAccess(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), any(ServerMode.class), eq(BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_ANSEHEN)), times(1));
		assertNotNull(factory);
	}

	@Test
	@DisplayName("withWriteAccess | Factory wird erstellt und DBBenutzerUtils mit SCHUELER_INDIVIDUALDATEN_AENDERN aufgerufen")
	void withWriteAccess() {
		final var factory = SchuelerControllerFactory.withWriteAccess(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), any(ServerMode.class), eq(BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_AENDERN)), times(1));
		assertNotNull(factory);
	}

	@Test
	@DisplayName("withDeleteAccess | Factory wird erstellt und DBBenutzerUtils mit SCHUELER_INDIVIDUALDATEN_AENDERN aufgerufen")
	void withDeleteAccess() {
		final var factory = SchuelerControllerFactory.withDeleteAccess(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), any(ServerMode.class), eq(BenutzerKompetenz.SCHUELER_LOESCHEN)), times(1));
		assertNotNull(factory);
	}

	@Test
	@DisplayName("withLeistungsdatenReadAccess | Factory wird erstellt und DBBenutzerUtils mit SCHUELER_LEISTUNGSDATEN_ANSEHEN aufgerufen")
	void withLeistungsdatenReadAccess() {
		final var factory = SchuelerControllerFactory.withLeistungsdatenReadAccess(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), any(ServerMode.class), eq(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ANSEHEN)), times(1));
		assertNotNull(factory);
	}

	@Test
	@DisplayName("withLeistungsdatenWriteAccess | Factory wird erstellt und DBBenutzerUtils mit SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN und SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN aufgerufen")
	void withLeistungsdatenWriteAccess() {
		final var factory = SchuelerControllerFactory.withLeistungsdatenWriteAccess(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), any(ServerMode.class),
				eq(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN),
				eq(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN)), times(1));
		assertNotNull(factory);
	}

	@Test
	@DisplayName("withNoAccess | Factory wird erstellt und DBBenutzerUtils mit KEINE aufgerufen")
	void withNoAccess() {
		final var factory = SchuelerControllerFactory.withNoAccess(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), any(ServerMode.class), eq(BenutzerKompetenz.KEINE)), times(1));
		assertNotNull(factory);
	}

	@Test
	@DisplayName("withReadAccess | getSchuelerBisherigeSchuleController gibt einen Controller zurück")
	void getSchuelerBisherigeSchuleController() {
		final var factory = SchuelerControllerFactory.withReadAccess(request);
		assertNotNull(factory);

		final SchuelerBisherigeSchuleController controller = factory.getSchuelerBisherigeSchuleController();
		assertNotNull(controller);
	}

	@Test
	@DisplayName("withReadAccess | getSchuelerMerkmalController gibt einen Controller zurück")
	void getSchuelerMerkmalController() {
		final var factory = SchuelerControllerFactory.withReadAccess(request);
		assertNotNull(factory);

		final SchuelerMerkmalController controller = factory.getSchuelerMerkmalController();
		assertNotNull(controller);
	}

	@Test
	@DisplayName("withReadAccess | getSchuelerLernplattformController gibt einen Controller zurück")
	void getSchuelerLernplattformController() {
		final var factory = SchuelerControllerFactory.withReadAccess(request);
		assertNotNull(factory);

		final SchuelerLernplattformController controller = factory.getSchuelerLernplattformController();
		assertNotNull(controller);
	}

	@Test
	@DisplayName("withEinwilligungenWriteAccess | DBBenutzerUtils wird mit SCHUELER_INDIVIDUALDATEN_EINWILLIGUNGEN_AENDERN aufgerufen")
	void withEinwilligungenWriteAccess() {
		final var factory = SchuelerControllerFactory.withEinwilligungenWriteAccess(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), any(ServerMode.class), eq(BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_EINWILLIGUNGEN_AENDERN)), times(1));
		assertNotNull(factory);
	}

	@Test
	@DisplayName("withReadAccess | getSchuelerEinwilligungController gibt einen Controller zurück")
	void getSchuelerEinwilligungController() {
		final var factory = SchuelerControllerFactory.withReadAccess(request);
		assertNotNull(factory);

		final SchuelerEinwilligungController controller = factory.getSchuelerEinwilligungController();
		assertNotNull(controller);
	}

	@Test
	@DisplayName("withKAoAWriteAccess | DBBenutzerUtils wird mit SCHUELER_INDIVIDUALDATEN_KAOA_DATEN_AENDERN aufgerufen")
	void withKAoAWriteAccess() {
		final var factory = SchuelerControllerFactory.withKAoAWriteAccess(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), any(ServerMode.class), eq(BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_KAOA_DATEN_AENDERN)), times(1));
		assertNotNull(factory);
	}

	@Test
	@DisplayName("withWriteAccess | getSchuelerFoerderempfehlungController gibt einen Controller zurück")
	void getSchuelerFoerderempfehlungController() {
		final var factory = SchuelerControllerFactory.withWriteAccess(request);

		final SchuelerFoerderempfehlungController controller = factory.getSchuelerFoerderempfehlungController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("withWriteAccess | getSchuelerTelefonController gibt einen Controller zurück")
	void getSchuelerTelefonController() {
		final var factory = SchuelerControllerFactory.withWriteAccess(request);

		final SchuelerTelefonController controller = factory.getSchuelerTelefonController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("withKAoAWriteAccess | getSchuelerKAoAController gibt einen Controller zurück")
	void getSchuelerKAoAController() {
		final var factory = SchuelerControllerFactory.withKAoAWriteAccess(request);

		final SchuelerKAoAController controller = factory.getSchuelerKAoAController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("withLeistungsdatenWriteAccess | getSchuelerSprachenfolgeController gibt einen Controller zurück")
	void getSchuelerSprachenfolgeController() {
		final var factory = SchuelerControllerFactory.withLeistungsdatenWriteAccess(request);

		final SchuelerSprachenfolgeController controller = factory.getSchuelerSprachenfolgeController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("withLeistungsdatenWriteAccess | getSchuelerSprachpruefungController gibt einen Controller zurück")
	void getSchuelerSprachpruefungController() {
		final var factory = SchuelerControllerFactory.withLeistungsdatenWriteAccess(request);

		final SchuelerSprachpruefungController controller = factory.getSchuelerSprachpruefungController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("withWriteAccess | getSchuelerCreateController gibt einen Controller zurück")
	void getSchuelerCreateController() {
		final var factory = SchuelerControllerFactory.withWriteAccess(request);
		assertNotNull(factory);

		final SchuelerCreateController controller = factory.getSchuelerCreateController();
		assertNotNull(controller);
	}

	@Test
	@DisplayName("withReadAccess | getSchuelerSchulbesuchController gibt einen Controller zurück")
	void getSchuelerSchulbesuchController() {
		final var factory = SchuelerControllerFactory.withReadAccess(request);
		assertNotNull(factory);

		final SchuelerSchulbesuchController controller = factory.getSchuelerSchulbesuchController();
		assertNotNull(controller);
	}

	@Test
	@DisplayName("withReadAccess | getSchuelerStammdatenController gibt einen Controller zurück")
	void getSchuelerStammdatenController() {
		final var factory = SchuelerControllerFactory.withReadAccess(request);
		assertNotNull(factory);

		final SchuelerStammdatenController controller = factory.getSchuelerStammdatenController();
		assertNotNull(controller);
	}

	@Test
	@DisplayName("withLeistungsdatenReadAccess | getSchuelerLernabschnittController gibt einen Controller zurück")
	void getSchuelerLernabschnittController() {
		final var factory = SchuelerControllerFactory.withLeistungsdatenReadAccess(request);
		assertNotNull(factory);

		final SchuelerLernabschnittController controller = factory.getSchuelerLernabschnittController();
		assertNotNull(controller);
	}

	@Test
	@DisplayName("withReadAccess | getSchuelerLernabschnittListeController gibt einen Controller zurück")
	void getSchuelerLernabschnittListeController() {
		final var factory = SchuelerControllerFactory.withReadAccess(request);
		assertNotNull(factory);

		final var controller = factory.getSchuelerLernabschnittListeController();
		assertNotNull(controller);
	}

	@Test
	@DisplayName("withLeistungsdatenReadAccess | getSchuelerLeistungsdatenController gibt einen Controller zurück")
	void getSchuelerLeistungsdatenController() {
		final var factory = SchuelerControllerFactory.withLeistungsdatenReadAccess(request);
		assertNotNull(factory);

		final SchuelerLeistungsdatenController controller = factory.getSchuelerLeistungsdatenController();
		assertNotNull(controller);
	}

	@Test
	@DisplayName("withReadAccess | getSchuelerListeEintragController gibt einen Controller zurück")
	void getSchuelerListeEintragController() {
		final var factory = SchuelerControllerFactory.withReadAccess(request);
		assertNotNull(factory);

		final SchuelerListeEintragController controller = factory.getSchuelerListeEintragController();
		assertNotNull(controller);
	}

	@Test
	@DisplayName("withNoAccess | getSchuelerListeController gibt einen Controller zurück")
	void getSchuelerListeController() {
		final var factory = SchuelerControllerFactory.withNoAccess(request);
		assertNotNull(factory);

		final SchuelerListeController controller = factory.getSchuelerListeController();
		assertNotNull(controller);
	}

}
