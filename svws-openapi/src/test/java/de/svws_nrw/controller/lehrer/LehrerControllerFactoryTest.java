package de.svws_nrw.controller.lehrer;

import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.controller.lehrer.anrechnung.LehrerAnrechnungsstundenController;
import de.svws_nrw.controller.lehrer.einwilligung.LehrerEinwilligungController;
import de.svws_nrw.controller.lehrer.fachrichtung.LehrerFachrichtungController;
import de.svws_nrw.controller.lehrer.funktion.LehrerFunktionController;
import de.svws_nrw.controller.lehrer.lehramt.LehrerLehramtController;
import de.svws_nrw.controller.lehrer.lehrbefaehigung.LehrerLehrbefaehigungController;
import de.svws_nrw.controller.lehrer.lernplattform.LehrerLernplattformController;
import de.svws_nrw.controller.lehrer.liste.LehrerListeController;
import de.svws_nrw.controller.lehrer.mehrleistung.LehrerMehrleistungController;
import de.svws_nrw.controller.lehrer.minderleistung.LehrerMinderleistungController;
import de.svws_nrw.controller.lehrer.personalabschnittsdaten.LehrerPersonalabschnittsdatenController;
import de.svws_nrw.controller.lehrer.personaldaten.LehrerPersonaldatenController;
import de.svws_nrw.controller.lehrer.stammdaten.LehrerStammdatenController;
import de.svws_nrw.controller.lehrer.unterrichtsdaten.LehrerUnterrichtCreateController;
import de.svws_nrw.controller.lehrer.unterrichtsdaten.LehrerUnterrichtDeleteController;
import de.svws_nrw.controller.lehrer.unterrichtsdaten.LehrerUnterrichtKursartController;
import de.svws_nrw.controller.lehrer.unterrichtsdaten.LehrerUnterrichtLehrerController;
import de.svws_nrw.controller.lehrer.unterrichtsdaten.LehrerUnterrichtsdatenController;
import de.svws_nrw.controller.lehrer.unterrichtsfach.LehrerUnterrichtsfachController;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.DbConnectionProvider;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Response.Status;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class LehrerControllerFactoryTest {

	@Mock
	private HttpServletRequest request;

	private MockedStatic<DBBenutzerUtils> dbBenutzerUtilsMock;
	private MockedStatic<DbConnectionProvider> dbConnectionProviderMock;

	@BeforeEach
	void setUp() {
		dbBenutzerUtilsMock = mockStatic(DBBenutzerUtils.class);
		dbConnectionProviderMock = mockStatic(DbConnectionProvider.class);
		final var connMock = mock(DBEntityManager.class);

		dbConnectionProviderMock.when(DbConnectionProvider::getConnection).thenReturn(connMock);
	}

	@AfterEach
	void tearDown() {
		dbConnectionProviderMock.close();
		dbBenutzerUtilsMock.close();
	}

	@BeforeAll
	static void setupAll() {
		ASDCoreTypeUtils.initAll();
	}

	// -------------------------------------------------------------------------
	// Factory-Methoden: ServerMode + BenutzerKompetenz
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("withPersonaldatenReadAccessStable | DBBenutzerUtils wird mit STABLE und LEHRER_PERSONALDATEN_ANSEHEN aufgerufen")
	void withPersonaldatenReadAccessStable() {
		final var factory = LehrerControllerFactory.withPersonaldatenReadAccessStable(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), eq(ServerMode.STABLE), eq(BenutzerKompetenz.LEHRER_PERSONALDATEN_ANSEHEN)), times(1));
		assertNotNull(factory);
	}

	@Test
	@DisplayName("withPersonaldatenWriteAccessStable | DBBenutzerUtils wird mit STABLE und LEHRER_PERSONALDATEN_AENDERN aufgerufen")
	void withPersonaldatenWriteAccessStable() {
		final var factory = LehrerControllerFactory.withPersonaldatenWriteAccessStable(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), eq(ServerMode.STABLE), eq(BenutzerKompetenz.LEHRER_PERSONALDATEN_AENDERN)), times(1));
		assertNotNull(factory);
	}

	@Test
	@DisplayName("withReadAccessStable | DBBenutzerUtils wird mit STABLE und LEHRERDATEN_ANSEHEN aufgerufen")
	void withReadAccessStable() {
		final var factory = LehrerControllerFactory.withReadAccessStable(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), eq(ServerMode.STABLE), eq(BenutzerKompetenz.LEHRERDATEN_ANSEHEN)), times(1));
		assertNotNull(factory);
	}

	@Test
	@DisplayName("withWriteAccessStable | DBBenutzerUtils wird mit STABLE und LEHRERDATEN_AENDERN aufgerufen")
	void withWriteAccessStable() {
		final var factory = LehrerControllerFactory.withWriteAccessStable(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), eq(ServerMode.STABLE), eq(BenutzerKompetenz.LEHRERDATEN_AENDERN)), times(1));
		assertNotNull(factory);
	}

	@Test
	@DisplayName("withUnterrichtsdatenReadAccessStable | DBBenutzerUtils prüft im STABLE-Modus UNTERRICHTSVERTEILUNG_ANSEHEN und LEHRER_PERSONALDATEN_ANSEHEN")
	void withUnterrichtsdatenReadAccessStable() {
		final var factory = LehrerControllerFactory.withUnterrichtsdatenReadAccessStable(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getSVWSUser(
				eq(request), eq(ServerMode.STABLE), eq(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN)), times(1));
		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), eq(ServerMode.STABLE), eq(BenutzerKompetenz.LEHRER_PERSONALDATEN_ANSEHEN)), times(1));
		assertNotNull(factory);
	}

	@Test
	@DisplayName("withUnterrichtsdatenReadAccessStable | ohne UNTERRICHTSVERTEILUNG_ANSEHEN 403, ohne Aufbau der Verbindung")
	void withUnterrichtsdatenReadAccessStableOhneUnterrichtsverteilung() {
		dbBenutzerUtilsMock.when(() -> DBBenutzerUtils.getSVWSUser(any(), any(), eq(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN)))
				.thenThrow(new ApiOperationException(Status.FORBIDDEN));

		assertThatThrownBy(() -> LehrerControllerFactory.withUnterrichtsdatenReadAccessStable(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.FORBIDDEN);
		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(any(), any(), any(BenutzerKompetenz[].class)), never());
	}

	@Test
	@DisplayName("withUnterrichtCreateAccessStable | DBBenutzerUtils prüft im STABLE-Modus die Kompetenzen zum Ändern von Leistungsdaten")
	void withUnterrichtCreateAccessStable() {
		final var factory = LehrerControllerFactory.withUnterrichtCreateAccessStable(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(eq(request), eq(ServerMode.STABLE),
				eq(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN), eq(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN)), times(1));
		assertNotNull(factory);
	}

	// -------------------------------------------------------------------------
	// Controller-Getter
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("getLehrerUnterrichtsfachController | gibt einen Controller zurück")
	void getLehrerUnterrichtsfachController() {
		final LehrerUnterrichtsfachController controller = LehrerControllerFactory
				.withPersonaldatenReadAccessStable(request)
				.getLehrerUnterrichtsfachController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("getLehrerAnrechnungsstundenController | gibt einen Controller zurück")
	void getLehrerAnrechnungsstundenController() {
		final LehrerAnrechnungsstundenController controller = LehrerControllerFactory
				.withPersonaldatenReadAccessStable(request)
				.getLehrerAnrechnungsstundenController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("getLehrerMehrleistungController | gibt einen Controller zurück")
	void getLehrerMehrleistungController() {
		final LehrerMehrleistungController controller = LehrerControllerFactory
				.withPersonaldatenReadAccessStable(request)
				.getLehrerMehrleistungController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("getLehrerMinderleistungController | gibt einen Controller zurück")
	void getLehrerMinderleistungController() {
		final LehrerMinderleistungController controller = LehrerControllerFactory
				.withPersonaldatenReadAccessStable(request)
				.getLehrerMinderleistungController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("getLehrerPersonalabschnittsdatenController | gibt einen Controller zurück")
	void getLehrerPersonalabschnittsdatenController() {
		final LehrerPersonalabschnittsdatenController controller = LehrerControllerFactory
				.withPersonaldatenReadAccessStable(request)
				.getLehrerPersonalabschnittsdatenController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("getLehrerFunktionController | gibt einen Controller zurück")
	void getLehrerFunktionController() {
		final LehrerFunktionController controller = LehrerControllerFactory
				.withPersonaldatenReadAccessStable(request)
				.getLehrerFunktionController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("getLehrerFachrichtungController | gibt einen Controller zurück")
	void getLehrerFachrichtungController() {
		final LehrerFachrichtungController controller = LehrerControllerFactory
				.withPersonaldatenReadAccessStable(request)
				.getLehrerFachrichtungController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("getLehrerLehrbefaehigungController | gibt einen Controller zurück")
	void getLehrerLehrbefaehigungController() {
		final LehrerLehrbefaehigungController controller = LehrerControllerFactory
				.withPersonaldatenReadAccessStable(request)
				.getLehrerLehrbefaehigungController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("getLehrerLehramtController | gibt einen Controller zurück")
	void getLehrerLehramtController() {
		final LehrerLehramtController controller = LehrerControllerFactory
				.withPersonaldatenReadAccessStable(request)
				.getLehrerLehramtController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("getLehrerPersonaldatenController | gibt einen Controller zurück")
	void getLehrerPersonaldatenController() {
		final LehrerPersonaldatenController controller = LehrerControllerFactory
				.withPersonaldatenReadAccessStable(request)
				.getLehrerPersonaldatenController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("getLehrerLernplattformController | gibt einen Controller zurück")
	void getLehrerLernplattformController() {
		final LehrerLernplattformController controller = LehrerControllerFactory
				.withReadAccessStable(request)
				.getLehrerLernplattformController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("getLehrerEinwilligungController | gibt einen Controller zurück")
	void getLehrerEinwilligungController() {
		final LehrerEinwilligungController controller = LehrerControllerFactory
				.withReadAccessStable(request)
				.getLehrerEinwilligungController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("getLehrerStammdatenController | gibt einen Controller zurück")
	void getLehrerStammdatenController() {
		final LehrerStammdatenController controller = LehrerControllerFactory
				.withReadAccessStable(request)
				.getLehrerStammdatenController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("withNoAccess | DBBenutzerUtils wird mit STABLE und KEINE aufgerufen")
	void withNoAccess() {
		final var factory = LehrerControllerFactory.withNoAccessStable(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), eq(ServerMode.STABLE), eq(BenutzerKompetenz.KEINE)), times(1));
		assertNotNull(factory);
	}

	@Test
	@DisplayName("withDeleteAccessStable | DBBenutzerUtils wird mit STABLE und LEHRERDATEN_LOESCHEN aufgerufen")
	void withDeleteAccessStable() {
		final var factory = LehrerControllerFactory.withDeleteAccessStable(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), eq(ServerMode.STABLE), eq(BenutzerKompetenz.LEHRERDATEN_LOESCHEN)), times(1));
		assertNotNull(factory);
	}

	@Test
	@DisplayName("getLehrerListeController | gibt einen Controller zurück")
	void getLehrerListeController() {
		final LehrerListeController controller = LehrerControllerFactory
				.withNoAccessStable(request)
				.getLehrerListeController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("getLehrerUnterrichtsdatenController | gibt einen Controller zurück")
	void getLehrerUnterrichtsdatenController() {
		final LehrerUnterrichtsdatenController controller = LehrerControllerFactory
				.withUnterrichtsdatenReadAccessStable(request)
				.getLehrerUnterrichtsdatenController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("getLehrerUnterrichtCreateController | gibt einen Controller zurück")
	void getLehrerUnterrichtCreateController() {
		final LehrerUnterrichtCreateController controller = LehrerControllerFactory
				.withUnterrichtCreateAccessStable(request)
				.getLehrerUnterrichtCreateController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("getLehrerUnterrichtDeleteController | gibt einen Controller zurück")
	void getLehrerUnterrichtDeleteController() {
		final LehrerUnterrichtDeleteController controller = LehrerControllerFactory
				.withUnterrichtCreateAccessStable(request)
				.getLehrerUnterrichtDeleteController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("getLehrerUnterrichtKursartController | gibt einen Controller zurück")
	void getLehrerUnterrichtKursartController() {
		final LehrerUnterrichtKursartController controller = LehrerControllerFactory
				.withUnterrichtCreateAccessStable(request)
				.getLehrerUnterrichtKursartController();

		assertNotNull(controller);
	}

	@Test
	@DisplayName("getLehrerUnterrichtLehrerController | gibt einen Controller zurück")
	void getLehrerUnterrichtLehrerController() {
		final LehrerUnterrichtLehrerController controller = LehrerControllerFactory
				.withUnterrichtCreateAccessStable(request)
				.getLehrerUnterrichtLehrerController();

		assertNotNull(controller);
	}
}
