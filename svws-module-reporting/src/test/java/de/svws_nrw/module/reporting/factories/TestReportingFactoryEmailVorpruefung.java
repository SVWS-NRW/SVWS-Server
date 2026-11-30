package de.svws_nrw.module.reporting.factories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import de.svws_nrw.config.SVWSKonfiguration;
import de.svws_nrw.core.data.SimpleOperationResponse;
import de.svws_nrw.core.data.reporting.ReportingEMailDaten;
import de.svws_nrw.core.data.reporting.ReportingParameter;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.core.types.reporting.ReportingAusgabeformat;
import de.svws_nrw.core.types.reporting.ReportingReportvorlage;
import de.svws_nrw.data.email.DataEmailSend;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.module.reporting.parameter.ReportingParameterBuilder;
import de.svws_nrw.module.reporting.parameter.ReportingParameterTypisiert;
import de.svws_nrw.module.reporting.repositories.ReportingContext;
import de.svws_nrw.module.reporting.repositories.ReportingRepositorySchule;
import de.svws_nrw.module.reporting.types.schule.ProxyReportingBenutzer;
import de.svws_nrw.module.reporting.utils.ReportingServerUtils;
import jakarta.ws.rs.core.Response.Status;

/**
 * Prüft, dass die {@link ReportingFactory} Recht, E-Mail-Daten und Versandeinstellungen prüft, bevor sie Daten für den E-Mail-Versand lädt. Ohne
 * passende Angaben lohnt der Aufwand nicht. Das gilt auch für eine leere Auswahl, denn ob sie leer ist, steht erst nach dem Laden der Daten fest.
 * <p>Context, Parameter-Builder und Konfiguration sind ersetzt, damit die Factory ohne Datenbank bis zur Ausgabe kommt. Das Laden der Daten beginnt mit
 * {@link HtmlFactory#erzeuge}; der Test prüft, dass dieser Aufruf ausbleibt.</p>
 */
@DisplayName("Die Vorprüfung des E-Mail-Versands in der ReportingFactory")
class TestReportingFactoryEmailVorpruefung {

	/** Ein gültiger Betreff der E-Mail. */
	private static final String BETREFF = "Schulbescheinigung";


	/**
	 * Erzeugt die Factory für eine E-Mail-Ausgabe, ruft die Ausgabe auf und gibt den Abbruch zurück. Dabei wird geprüft, dass keine Daten geladen wurden.
	 *
	 * @param hatRecht       ob der Benutzer das Recht zum Versand im Rahmen des Druckens hat
	 * @param betreff        der Betreff der E-Mail
	 * @param emailVersand   der E-Mail-Versand des Cores, den der Context liefert
	 *
	 * @return Der Abbruch der Ausgabe.
	 *
	 * @throws ApiOperationException Wenn schon der Aufbau der Factory scheitert.
	 */
	private static ApiOperationException abbruchDerAusgabe(final boolean hatRecht, final String betreff, final DataEmailSend emailVersand)
			throws ApiOperationException {
		final ReportingParameter parameter = new ReportingParameter();
		parameter.reportvorlage = Arrays.stream(ReportingReportvorlage.values())
				.filter(v -> v.getReportingParameter().ausgabeformatOptionen.contains(ReportingAusgabeformat.EMAIL.getId()))
				.findFirst().orElseThrow().getBezeichnung();
		parameter.ausgabeformat = ReportingAusgabeformat.EMAIL.getId();
		parameter.idsHauptdaten = List.of(1L);

		final ReportingEMailDaten eMailDaten = new ReportingEMailDaten();
		eMailDaten.betreff = betreff;
		eMailDaten.text = "Im Anhang finden Sie Ihre Schulbescheinigung.";
		final ReportingParameterTypisiert parameterTypisiert = mock(ReportingParameterTypisiert.class);
		when(parameterTypisiert.eMailDaten()).thenReturn(eMailDaten);
		final ProxyReportingBenutzer benutzer = mock(ProxyReportingBenutzer.class);
		when(benutzer.pruefeKompetenz(List.of(BenutzerKompetenz.EMAIL_VERSAND_REPORTING))).thenReturn(hatRecht);
		final ReportingRepositorySchule repositorySchule = mock(ReportingRepositorySchule.class);
		when(repositorySchule.emailVersand()).thenReturn(emailVersand);
		final SVWSKonfiguration konfiguration = mock(SVWSKonfiguration.class);
		when(konfiguration.getServerMode()).thenReturn(ServerMode.STABLE);

		try (MockedStatic<ReportingServerUtils> serverUtils = mockStatic(ReportingServerUtils.class);
				MockedStatic<SVWSKonfiguration> svwsKonfiguration = mockStatic(SVWSKonfiguration.class);
				MockedStatic<HtmlFactory> htmlFactory = mockStatic(HtmlFactory.class);
				MockedConstruction<ReportingParameterBuilder> parameterBuilder = mockConstruction(ReportingParameterBuilder.class);
				MockedConstruction<ReportingContext> context = mockConstruction(ReportingContext.class, (mock, ctx) -> {
					when(mock.benutzer()).thenReturn(benutzer);
					when(mock.reportingParameter()).thenReturn(parameterTypisiert);
					when(mock.repositorySchule()).thenReturn(repositorySchule);
				})) {
			serverUtils.when(ReportingServerUtils::serverversion).thenReturn("Test");
			serverUtils.when(ReportingServerUtils::servermodetext).thenReturn("Test");
			svwsKonfiguration.when(SVWSKonfiguration::get).thenReturn(konfiguration);

			final ReportingFactory factory = new ReportingFactory(mock(DBEntityManager.class), parameter, ReportingAusgabeformat.EMAIL);
			final ApiOperationException aoe = assertThrows(ApiOperationException.class, factory::createReportResponse);

			htmlFactory.verify(() -> HtmlFactory.erzeuge(any()), never());
			return aoe;
		}
	}

	/**
	 * Prüft, dass das Log der Fehlerantwort die übergebene Meldung enthält.
	 *
	 * @param aoe       der Abbruch mit der Fehlerantwort
	 * @param meldung   der erwartete Teil der Meldung
	 */
	private static void pruefeMeldungImLog(final ApiOperationException aoe, final String meldung) {
		final SimpleOperationResponse antwort = (SimpleOperationResponse) aoe.getBody();
		assertTrue(antwort.log.stream().anyMatch(zeile -> zeile.contains(meldung)), "Das Log muss den Abbruchgrund nennen: " + antwort.log);
	}


	@Test
	@DisplayName("Ohne das Recht endet der Versand mit FORBIDDEN, bevor Einstellungen geprüft oder Daten geladen werden")
	void testOhneRechtKeineDaten() throws ApiOperationException {
		final DataEmailSend emailVersand = mock(DataEmailSend.class);

		final ApiOperationException aoe = abbruchDerAusgabe(false, BETREFF, emailVersand);

		assertEquals(Status.FORBIDDEN, aoe.getStatus());
		pruefeMeldungImLog(aoe, BenutzerKompetenz.EMAIL_VERSAND_REPORTING.daten.bezeichnung);
		verify(emailVersand, never()).checkSenderAndSmtpConfig();
	}

	@Test
	@DisplayName("Mit dem Recht, aber ohne passende Versandeinstellungen endet der Versand mit deren Fehler, bevor Daten geladen werden")
	void testOhneEinstellungenKeineDaten() throws ApiOperationException {
		final DataEmailSend emailVersand = mock(DataEmailSend.class);
		doThrow(new ApiOperationException(Status.BAD_REQUEST, "Kein Absender")).when(emailVersand).checkSenderAndSmtpConfig();

		final ApiOperationException aoe = abbruchDerAusgabe(true, BETREFF, emailVersand);

		assertEquals(Status.BAD_REQUEST, aoe.getStatus());
		pruefeMeldungImLog(aoe, "Kein Absender");
	}

	@Test
	@DisplayName("Ein zu langer Betreff endet mit BAD_REQUEST, bevor Einstellungen geprüft oder Daten geladen werden")
	void testZuLangerBetreffKeineDaten() throws ApiOperationException {
		final DataEmailSend emailVersand = mock(DataEmailSend.class);

		final ApiOperationException aoe = abbruchDerAusgabe(true, "x".repeat(256), emailVersand);

		assertEquals(Status.BAD_REQUEST, aoe.getStatus());
		pruefeMeldungImLog(aoe, "Betreff");
		verify(emailVersand, never()).checkSenderAndSmtpConfig();
	}

}
