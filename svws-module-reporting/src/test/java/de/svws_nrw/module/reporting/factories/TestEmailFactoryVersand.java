package de.svws_nrw.module.reporting.factories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import de.svws_nrw.base.email.EmailJobRecipient;
import de.svws_nrw.core.data.reporting.ReportingEMailDaten;
import de.svws_nrw.core.logger.Logger;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.core.types.reporting.ReportingEMailEmpfaengerTyp;
import de.svws_nrw.data.email.DataEmailSend;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.module.reporting.builders.ReportBuilderPdf;
import de.svws_nrw.module.reporting.parameter.ReportingParameterTypisiert;
import de.svws_nrw.module.reporting.repositories.ReportingContext;
import de.svws_nrw.module.reporting.repositories.ReportingRepositorySchueler;
import de.svws_nrw.module.reporting.repositories.ReportingRepositorySchule;
import de.svws_nrw.module.reporting.types.schueler.ReportingSchueler;
import de.svws_nrw.module.reporting.types.schule.ProxyReportingBenutzer;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Prüft den E-Mail-Versand des Reportings über den Core: Der Versand verlangt das Recht zum Versand im Rahmen des Druckens, prüft E-Mail-Daten und
 * SMTP-Zugang vor der Erzeugung der PDFs und übergibt die Empfänger mit ihren PDFs an den Core.
 */
@DisplayName("Der E-Mail-Versand des Reportings über den Core")
class TestEmailFactoryVersand {

	/** Der Context, den die Factory in den Tests erhält. */
	private ReportingContext reportingContext;

	/** Der gemockte Benutzer, dessen Recht geprüft wird. */
	private ProxyReportingBenutzer benutzer;

	/** Der gemockte E-Mail-Versand des Cores. */
	private DataEmailSend emailVersand;

	/** Die E-Mail-Daten der Reportparameter. */
	private ReportingEMailDaten eMailDaten;

	/** Die Factory, deren Versand geprüft wird. */
	private EmailFactory emailFactory;


	@BeforeEach
	void setUp() {
		reportingContext = mock(ReportingContext.class);
		when(reportingContext.logger()).thenReturn(new Logger());

		eMailDaten = new ReportingEMailDaten();
		eMailDaten.betreff = "Schulbescheinigung";
		eMailDaten.text = "Im Anhang finden Sie Ihre Schulbescheinigung.";
		eMailDaten.empfaengerTyp = ReportingEMailEmpfaengerTyp.SCHUELER.getId();
		final ReportingParameterTypisiert reportingParameter = mock(ReportingParameterTypisiert.class);
		when(reportingParameter.eMailDaten()).thenReturn(eMailDaten);
		when(reportingContext.reportingParameter()).thenReturn(reportingParameter);

		benutzer = mock(ProxyReportingBenutzer.class);
		when(reportingContext.benutzer()).thenReturn(benutzer);

		emailVersand = mock(DataEmailSend.class);
		final ReportingRepositorySchule repositorySchule = mock(ReportingRepositorySchule.class);
		when(repositorySchule.emailVersand()).thenReturn(emailVersand);
		when(reportingContext.repositorySchule()).thenReturn(repositorySchule);

		emailFactory = new EmailFactory(reportingContext);
	}


	/**
	 * Erzeugt einen Schüler mit den übergebenen Adressen.
	 *
	 * @param emailSchule   die schulische Adresse
	 * @param emailPrivat   die private Adresse
	 *
	 * @return Der Schüler.
	 */
	private static ReportingSchueler schueler(final String emailSchule, final String emailPrivat) {
		final ReportingSchueler schueler = mock(ReportingSchueler.class);
		when(schueler.emailSchule()).thenReturn(emailSchule);
		when(schueler.emailPrivat()).thenReturn(emailPrivat);
		return schueler;
	}

	/**
	 * Erzeugt einen PDF-Builder, der ein PDF mit dem übergebenen Dateinamen liefert.
	 *
	 * @param dateiname   der Dateiname mit Endung
	 *
	 * @return Der PDF-Builder.
	 *
	 * @throws ApiOperationException Wird vom Mock nicht ausgelöst.
	 */
	private static ReportBuilderPdf pdf(final String dateiname) throws ApiOperationException {
		final ReportBuilderPdf builder = mock(ReportBuilderPdf.class);
		when(builder.getDateinameMitEndung()).thenReturn(dateiname);
		when(builder.generate()).thenReturn(new byte[] { 1 });
		return builder;
	}


	@Test
	@DisplayName("pruefeVersandMoeglich: ohne das Recht zum Versand im Rahmen des Druckens endet der Versand mit FORBIDDEN, bevor der SMTP-Zugang geprüft wird")
	void testOhneRechtFORBIDDEN() throws ApiOperationException {
		when(benutzer.pruefeKompetenz(List.of(BenutzerKompetenz.EMAIL_VERSAND_REPORTING))).thenReturn(false);

		final ApiOperationException aoe = assertThrows(ApiOperationException.class, () -> emailFactory.pruefeVersandMoeglich());

		assertEquals(Status.FORBIDDEN, aoe.getStatus());
		assertTrue(aoe.getMessage().contains(BenutzerKompetenz.EMAIL_VERSAND_REPORTING.daten.bezeichnung), aoe.getMessage());
		verify(emailVersand, never()).checkSenderAndSmtpConfig();
		verify(emailVersand, never()).checkFreeJobSlot();
	}

	@Test
	@DisplayName("pruefeVersandMoeglich: ein zu langer Text endet mit BAD_REQUEST, bevor der SMTP-Zugang geprüft wird")
	void testZuLangerTextBAD_REQUEST() throws ApiOperationException {
		when(benutzer.pruefeKompetenz(List.of(BenutzerKompetenz.EMAIL_VERSAND_REPORTING))).thenReturn(true);
		eMailDaten.text = "x".repeat(100001);

		final ApiOperationException aoe = assertThrows(ApiOperationException.class, () -> emailFactory.pruefeVersandMoeglich());

		assertEquals(Status.BAD_REQUEST, aoe.getStatus());
		assertTrue(aoe.getMessage().contains("Text"), aoe.getMessage());
		verify(emailVersand, never()).checkSenderAndSmtpConfig();
	}

	@Test
	@DisplayName("pruefeVersandMoeglich: mit dem Recht wird der SMTP-Zugang geprüft und dessen Fehler unverändert weitergegeben")
	void testMitRechtSMTPPruefung() throws ApiOperationException {
		when(benutzer.pruefeKompetenz(List.of(BenutzerKompetenz.EMAIL_VERSAND_REPORTING))).thenReturn(true);
		final ApiOperationException fehler = new ApiOperationException(Status.BAD_REQUEST, "Kein Absender");
		doThrow(fehler).when(emailVersand).checkSenderAndSmtpConfig();

		final ApiOperationException aoe = assertThrows(ApiOperationException.class, () -> emailFactory.pruefeVersandMoeglich());

		assertSame(fehler, aoe);
		verify(emailVersand, never()).checkFreeJobSlot();
	}

	@Test
	@DisplayName("pruefeVersandMoeglich: sind alle Job-Plätze belegt, endet der Versand vor der Erzeugung der PDFs mit TOO_MANY_REQUESTS")
	void testJobPlaetzeBelegt() throws ApiOperationException {
		when(benutzer.pruefeKompetenz(List.of(BenutzerKompetenz.EMAIL_VERSAND_REPORTING))).thenReturn(true);
		final ApiOperationException fehler = new ApiOperationException(Status.TOO_MANY_REQUESTS, "Belegt");
		doThrow(fehler).when(emailVersand).checkFreeJobSlot();

		final ApiOperationException aoe = assertThrows(ApiOperationException.class, () -> emailFactory.pruefeVersandMoeglich());

		assertSame(fehler, aoe);
		verify(emailVersand).checkSenderAndSmtpConfig();
	}

	@Test
	@DisplayName("sendEmails: die Empfänger gehen mit ihren PDFs an den Core, die private Adresse ersetzt eine ungültige schulische, E-Mails ohne Anhang sind ausgeschlossen")
	void testUebergabeAnDenCore() throws ApiOperationException {
		eMailDaten.istPrivateEmailAlternative = true;
		final ReportingRepositorySchueler repositorySchueler = mock(ReportingRepositorySchueler.class);
		final ReportingSchueler schueler1 = schueler("  Max@Schule.de ", "");
		final ReportingSchueler schueler2 = schueler("Max Muster <m@schule.de>", "privat@web.de");
		final ReportingSchueler schueler3 = schueler("", "");
		when(repositorySchueler.schueler(1L)).thenReturn(schueler1);
		when(repositorySchueler.schueler(2L)).thenReturn(schueler2);
		when(repositorySchueler.schueler(3L)).thenReturn(schueler3);
		when(reportingContext.repositorySchueler()).thenReturn(repositorySchueler);
		final Map<Long, List<ReportBuilderPdf>> pdfs = new LinkedHashMap<>();
		pdfs.put(1L, List.of(pdf("1.pdf")));
		pdfs.put(2L, List.of(pdf("2.pdf")));
		pdfs.put(3L, List.of(pdf("3.pdf")));
		final PdfFactory pdfFactory = mock(PdfFactory.class);
		when(pdfFactory.leereAusgabeZulaessig()).thenReturn(false);
		when(pdfFactory.getPdfBuildersById()).thenReturn(pdfs);
		final Response antwort = Response.status(Status.ACCEPTED).build();
		when(emailVersand.send(any(), any(), any(), any(), anyBoolean())).thenReturn(antwort);

		final Response response = emailFactory.sendEmails(pdfFactory);

		assertSame(antwort, response);
		@SuppressWarnings("unchecked")
		final ArgumentCaptor<Collection<EmailJobRecipient>> empfaenger = ArgumentCaptor.forClass(Collection.class);
		@SuppressWarnings("unchecked")
		final ArgumentCaptor<List<String>> uebersprungen = ArgumentCaptor.forClass(List.class);
		verify(emailVersand).send(eq("Schulbescheinigung"), eq("Im Anhang finden Sie Ihre Schulbescheinigung."), empfaenger.capture(),
				uebersprungen.capture(), eq(true));
		final List<String> adressen = new ArrayList<>();
		final List<String> anhaenge = new ArrayList<>();
		for (final EmailJobRecipient r : empfaenger.getValue()) {
			adressen.add(r.email);
			anhaenge.add(r.attachments.getFirst().filename);
		}
		assertEquals(List.of("max@schule.de", "privat@web.de"), adressen);
		assertEquals(List.of("1.pdf", "2.pdf"), anhaenge);
		assertEquals(List.of("- Für die ID 3 konnte keine gültige E-Mail-Adresse des Empfängers ermittelt werden. Sie wird beim E-Mail-Versand übersprungen."),
				uebersprungen.getValue());
	}

	@Test
	@DisplayName("sendEmails: ein Dateiname aus der Dateinamensvorlage verliert Pfadangaben, wird auf 255 Bytes gekürzt und behält seine Endung")
	void testDateinameWirdBereinigt() throws ApiOperationException {
		final ReportingRepositorySchueler repositorySchueler = mock(ReportingRepositorySchueler.class);
		final ReportingSchueler schueler = schueler("max@schule.de", "");
		when(repositorySchueler.schueler(1L)).thenReturn(schueler);
		when(reportingContext.repositorySchueler()).thenReturn(repositorySchueler);
		final ReportBuilderPdf langerName = pdf("Zeugnis Q1/" + "Ä".repeat(200) + ".pdf");
		final PdfFactory pdfFactory = mock(PdfFactory.class);
		when(pdfFactory.leereAusgabeZulaessig()).thenReturn(false);
		when(pdfFactory.getPdfBuildersById()).thenReturn(Map.of(1L, List.of(langerName)));
		when(emailVersand.send(any(), any(), any(), any(), anyBoolean())).thenReturn(Response.status(Status.ACCEPTED).build());

		emailFactory.sendEmails(pdfFactory);

		@SuppressWarnings("unchecked")
		final ArgumentCaptor<Collection<EmailJobRecipient>> empfaenger = ArgumentCaptor.forClass(Collection.class);
		verify(emailVersand).send(any(), any(), empfaenger.capture(), any(), anyBoolean());
		final String dateiname = empfaenger.getValue().iterator().next().attachments.getFirst().filename;
		assertTrue(dateiname.getBytes(StandardCharsets.UTF_8).length <= 255, dateiname);
		assertTrue(dateiname.startsWith("Zeugnis Q1_ÄÄ") && dateiname.endsWith(".pdf"), dateiname);
	}

}
