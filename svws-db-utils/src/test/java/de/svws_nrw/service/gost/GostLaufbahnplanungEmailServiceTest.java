package de.svws_nrw.service.gost;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import org.jboss.resteasy.core.ResteasyContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.base.email.EmailJobAttachment;
import de.svws_nrw.base.email.EmailJobRecipient;
import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.gost.GostLaufbahnplanungEmailAuftrag;
import de.svws_nrw.core.data.gost.laufbahnplanung.v2.GostLaufbahnplanungExportV2;
import de.svws_nrw.core.data.gost.laufbahnplanung.v2.GostLaufbahnplanungExportV2Schueler;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.JSONMapper;
import de.svws_nrw.data.email.DataEmailSend;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.benutzer.BenutzerAllgemeinRepository;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Prüft den Versand der Laufbahnplanungs-Dateien: Jeder Schüler erhält nur seine eigene Datei an seine schulische Adresse, gemeinsame und
 * ungültige Adressen werden übersprungen, und der Job startet erst, wenn alle Daten in der Datenbank gespeichert sind. Mit nur
 * funktionsbezogener Kompetenz für die Laufbahnplanung sind nur Schüler der eigenen Abiturjahrgänge erlaubt.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests für den Versand der Laufbahnplanungs-Dateien per E-Mail")
class GostLaufbahnplanungEmailServiceTest {

	@Mock
	private SchuelerRepository schuelerRepository;

	@Mock
	private BenutzerAllgemeinRepository benutzerRepository;

	@Mock
	private Benutzer benutzer;

	@Mock
	private GostSchuelerService gostSchuelerService;

	@Mock
	private GostLaufbahnplanungExportV2Service gostLaufbahnplanungExportV2Service;

	@Mock
	private DataEmailSend dataEmailSend;

	@Mock
	private DBEntityManager conn;

	@Mock
	private HttpServletRequest request;

	@Captor
	private ArgumentCaptor<Collection<EmailJobRecipient>> empfaengerCaptor;

	@Captor
	private ArgumentCaptor<List<String>> uebersprungenCaptor;

	private GostLaufbahnplanungEmailService service;

	@BeforeEach
	void setUp() {
		service = new GostLaufbahnplanungEmailService(schuelerRepository, new BenutzerKompetenzService(benutzerRepository), gostSchuelerService,
				gostLaufbahnplanungExportV2Service, dataEmailSend);
		lenient().when(benutzerRepository.getAktuellerBenutzer()).thenReturn(benutzer);
		lenient().when(benutzer.hatVerwendeteKompetenz(BenutzerKompetenz.OBERSTUFE_LAUFBAHNPLANUNG_ALLGEMEIN)).thenReturn(true);
		lenient().when(gostSchuelerService.getMapAbiturjahrgaenge(anyCollection())).thenReturn(Map.of(1L, List.of(2028)));
		ResteasyContext.pushContext(HttpServletRequest.class, request);
		lenient().when(request.getAttribute("connection")).thenReturn(conn);
		// Die Verbindung merkt sich die offene Transaktion, damit eine innere Transaktion wie im Server in der äußeren aufgeht.
		final AtomicBoolean offen = new AtomicBoolean(false);
		lenient().when(conn.hasActiveTransaction()).thenAnswer(i -> offen.get());
		lenient().doAnswer(i -> {
			offen.set(true);
			return null;
		}).when(conn).transactionBegin();
		lenient().doAnswer(i -> {
			offen.set(false);
			return null;
		}).when(conn).transactionRollbackOrThrow();
	}

	@AfterEach
	void tearDown() {
		ResteasyContext.clearContextData();
	}

	private static GostLaufbahnplanungEmailAuftrag auftrag(final Long... ids) {
		final GostLaufbahnplanungEmailAuftrag auftrag = new GostLaufbahnplanungEmailAuftrag();
		auftrag.idsSchueler.addAll(List.of(ids));
		auftrag.betreff = "Laufbahnplanung";
		auftrag.text = "Im Anhang ist deine Laufbahnplanung.";
		return auftrag;
	}

	private static GostLaufbahnplanungExportV2 export(final long id, final String nachname) {
		final GostLaufbahnplanungExportV2 daten = new GostLaufbahnplanungExportV2();
		daten.abiturjahr = 2028;
		daten.jahrgang = "EF";
		final GostLaufbahnplanungExportV2Schueler schueler = new GostLaufbahnplanungExportV2Schueler();
		schueler.id = id;
		schueler.nachname = nachname;
		schueler.vorname = "Kim";
		daten.schueler.add(schueler);
		return daten;
	}

	private static DTOSchueler schueler(final long id, final String schulEmail) {
		final DTOSchueler result = new DTOSchueler(id, "GU" + id, 2, false);
		result.SchulEmail = schulEmail;
		result.Email = "privat" + id + "@schule.de";
		return result;
	}

	private void stubAdressen(final DTOSchueler... schueler) {
		final Map<Long, DTOSchueler> map = new HashMap<>();
		for (final DTOSchueler s : schueler) {
			map.put(s.ID, s);
		}
		when(schuelerRepository.findMapByIds(anyCollection())).thenReturn(map);
	}

	/** Der Benutzer plant die Laufbahnen nur als Beratungslehrer des Jahrgangs 2028, darf aber die Kursplanung aller Jahrgänge bearbeiten. */
	private void stubLaufbahnplanungNurFuer2028MitKursplanungAllgemein() {
		when(benutzer.hatVerwendeteKompetenz(BenutzerKompetenz.OBERSTUFE_LAUFBAHNPLANUNG_ALLGEMEIN)).thenReturn(false);
		when(benutzer.hatVerwendeteKompetenz(BenutzerKompetenz.OBERSTUFE_LAUFBAHNPLANUNG_FUNKTIONSBEZOGEN)).thenReturn(true);
		lenient().when(benutzer.hatVerwendeteKompetenz(BenutzerKompetenz.OBERSTUFE_KURSPLANUNG_ALLGEMEIN)).thenReturn(true);
		when(benutzer.getAbiturjahrgaenge()).thenReturn(Set.of(2028));
	}

	private void stubSend() {
		when(dataEmailSend.send(anyString(), anyString(), anyCollection(), anyList(), eq(true))).thenReturn(Response.status(Status.ACCEPTED).build());
	}

	private Map<String, EmailJobRecipient> getSentRecipients() {
		verify(dataEmailSend).send(anyString(), anyString(), empfaengerCaptor.capture(), uebersprungenCaptor.capture(), eq(true));
		final Map<String, EmailJobRecipient> result = new HashMap<>();
		for (final EmailJobRecipient empfaenger : empfaengerCaptor.getValue()) {
			result.put(empfaenger.email, empfaenger);
		}
		return result;
	}

	private static long getSchuelerIdFromAttachment(final EmailJobRecipient empfaenger) throws Exception {
		assertThat(empfaenger.attachments).hasSize(1);
		final EmailJobAttachment anhang = empfaenger.attachments.getFirst();
		return JSONMapper.toObjectGZip(anhang.data, GostLaufbahnplanungExportV2.class).schueler.getFirst().id;
	}


	@Test
	@DisplayName("Ein Auftrag ohne Schüler ergibt 400")
	void ohneSchuelerBadRequest() {
		assertThatThrownBy(() -> service.send(auftrag()))
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.BAD_REQUEST);
		verify(gostLaufbahnplanungExportV2Service, never()).getList(any());
	}

	@Test
	@DisplayName("Fehlt der SMTP-Zugang, entsteht keine Datei und damit auch kein Credential")
	void ohneSmtpKeinExport() {
		doThrow(new ApiOperationException(Status.BAD_REQUEST, "kein Zugang")).when(dataEmailSend).checkSenderAndSmtpConfig();

		assertThatThrownBy(() -> service.send(auftrag(1L)))
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.BAD_REQUEST);
		verify(gostLaufbahnplanungExportV2Service, never()).getList(any());
		verify(conn).transactionRollbackOrThrow();
	}

	@Test
	@DisplayName("Absenderprüfung, Export und Adressen laufen in einer Transaktion, der Job startet erst nach dem Commit")
	void eineTransaktionJobNachCommit() {
		stubSend();
		when(gostLaufbahnplanungExportV2Service.getList(any())).thenReturn(List.of(export(1L, "Adler")));
		stubAdressen(schueler(1L, "adler@schule.de"));

		service.send(auftrag(1L));

		final InOrder reihenfolge = inOrder(conn, dataEmailSend, gostSchuelerService, gostLaufbahnplanungExportV2Service, schuelerRepository);
		reihenfolge.verify(conn).transactionBegin();
		reihenfolge.verify(dataEmailSend).checkSenderAndSmtpConfig();
		reihenfolge.verify(gostSchuelerService).getMapAbiturjahrgaenge(anyCollection());
		reihenfolge.verify(gostLaufbahnplanungExportV2Service).getList(any());
		reihenfolge.verify(schuelerRepository).findMapByIds(anyCollection());
		reihenfolge.verify(conn).transactionCommitOrThrow();
		reihenfolge.verify(dataEmailSend).send(anyString(), anyString(), anyCollection(), anyList(), eq(true));
	}

	@Test
	@DisplayName("Scheitert der Commit, startet kein Job, weil die Datei sonst einen Schlüssel enthält, der in der Datenbank fehlt")
	void commitFehlerOhneJob() {
		when(gostLaufbahnplanungExportV2Service.getList(any())).thenReturn(List.of(export(1L, "Adler")));
		stubAdressen(schueler(1L, "adler@schule.de"));
		doThrow(new IllegalStateException("Commit fehlgeschlagen")).when(conn).transactionCommitOrThrow();

		assertThatThrownBy(() -> service.send(auftrag(1L))).isInstanceOf(IllegalStateException.class);
		verify(dataEmailSend, never()).send(any(), any(), anyCollection(), anyList(), eq(true));
	}

	@Test
	@DisplayName("Die Jahrgangsprüfung des Exports läuft für die ganze Auswahl, bevor Adressen gelesen werden")
	void jahrgangspruefungVorAdressen() {
		when(gostLaufbahnplanungExportV2Service.getList(any())).thenThrow(new ApiOperationException(Status.FORBIDDEN, "fremder Jahrgang"));

		assertThatThrownBy(() -> service.send(auftrag(1L, 2L)))
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.FORBIDDEN);
		verify(schuelerRepository, never()).findMapByIds(anyCollection());
		verify(dataEmailSend, never()).send(any(), any(), anyCollection(), anyList(), eq(true));
	}

	@Test
	@DisplayName("Mit funktionsbezogener Laufbahnplanung ist ein fremder Jahrgang verboten, auch mit allgemeiner Kompetenz für die Kursplanung")
	void funktionsbezogenFremderJahrgangVerboten() {
		stubLaufbahnplanungNurFuer2028MitKursplanungAllgemein();
		when(gostSchuelerService.getMapAbiturjahrgaenge(anyCollection())).thenReturn(Map.of(1L, List.of(2028), 2L, List.of(2029)));

		assertThatThrownBy(() -> service.send(auftrag(1L, 2L)))
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.FORBIDDEN);
		verify(gostLaufbahnplanungExportV2Service, never()).getList(any());
		verify(dataEmailSend, never()).send(any(), any(), anyCollection(), anyList(), eq(true));
	}

	@Test
	@DisplayName("Mit funktionsbezogener Laufbahnplanung genügt bei einer Wiederholung einer der beiden Jahrgänge")
	void funktionsbezogenWiederholungEinJahrgangGenuegt() {
		stubLaufbahnplanungNurFuer2028MitKursplanungAllgemein();
		stubSend();
		when(gostSchuelerService.getMapAbiturjahrgaenge(anyCollection())).thenReturn(Map.of(1L, List.of(2027, 2028)));
		when(gostLaufbahnplanungExportV2Service.getList(any())).thenReturn(List.of(export(1L, "Adler")));
		stubAdressen(schueler(1L, "adler@schule.de"));

		service.send(auftrag(1L));

		assertThat(getSentRecipients()).containsOnlyKeys("adler@schule.de");
	}

	@Test
	@DisplayName("Doppelte IDs gehen nur einmal an den Export")
	void doppelteIdsEinmal() {
		stubSend();
		when(gostLaufbahnplanungExportV2Service.getList(any())).thenReturn(List.of(export(1L, "Adler")));
		stubAdressen(schueler(1L, "adler@schule.de"));

		service.send(auftrag(1L, 1L));

		verify(gostLaufbahnplanungExportV2Service).getList(Set.of(1L));
	}

	@Test
	@DisplayName("Jede Adresse erhält die Datei mit der eigenen Schüler-ID, auch wenn der Export die Reihenfolge ändert")
	void zuordnungUeberSchuelerId() throws Exception {
		stubSend();
		when(gostLaufbahnplanungExportV2Service.getList(any())).thenReturn(List.of(export(2L, "Biber"), export(1L, "Adler")));
		stubAdressen(schueler(1L, "adler@schule.de"), schueler(2L, "biber@schule.de"));

		final Response response = service.send(auftrag(1L, 2L));

		assertThat(response.getStatus()).isEqualTo(Status.ACCEPTED.getStatusCode());
		final Map<String, EmailJobRecipient> empfaenger = getSentRecipients();
		assertThat(empfaenger).containsOnlyKeys("adler@schule.de", "biber@schule.de");
		assertThat(getSchuelerIdFromAttachment(empfaenger.get("adler@schule.de"))).isEqualTo(1L);
		assertThat(getSchuelerIdFromAttachment(empfaenger.get("biber@schule.de"))).isEqualTo(2L);
		assertThat(empfaenger.get("adler@schule.de").attachments.getFirst().filename).isEqualTo("Laufbahnplanung_2028_EF_Adler_Kim_1.lp");
		assertThat(empfaenger.get("adler@schule.de").attachments.getFirst().mimetype).isEqualTo("application/gzip");
	}

	@Test
	@DisplayName("Schüler mit derselben Adresse in anderer Schreibweise erhalten keine E-Mail und werden genannt")
	void gemeinsameAdresseUeberspringen() {
		stubSend();
		when(gostLaufbahnplanungExportV2Service.getList(any())).thenReturn(List.of(export(1L, "Adler"), export(2L, "Biber"), export(3L, "Dachs")));
		stubAdressen(schueler(1L, " Familie@Schule.de"), schueler(2L, "familie@schule.de"), schueler(3L, "dachs@schule.de"));

		service.send(auftrag(1L, 2L, 3L));

		assertThat(getSentRecipients()).containsOnlyKeys("dachs@schule.de");
		assertThat(uebersprungenCaptor.getValue()).hasSize(2)
				.anySatisfy(h -> assertThat(h).contains("Adler, Kim (ID 1)"))
				.anySatisfy(h -> assertThat(h).contains("Biber, Kim (ID 2)"));
	}

	@Test
	@DisplayName("Nur die schulische Adresse zählt: Schüler ohne, mit leerer, ungültiger oder gesperrter Adresse werden übersprungen")
	void ungueltigeAdressenUeberspringen() {
		stubSend();
		when(gostLaufbahnplanungExportV2Service.getList(any())).thenReturn(
				List.of(export(1L, "Adler"), export(2L, "Biber"), export(3L, "Dachs"), export(4L, "Elch"), export(5L, "Fuchs")));
		stubAdressen(schueler(1L, null), schueler(2L, "  "), schueler(3L, "keine-adresse"), schueler(4L, "elch@smail.de"),
				schueler(5L, "fuchs@schule.de"));

		service.send(auftrag(1L, 2L, 3L, 4L, 5L));

		assertThat(getSentRecipients()).containsOnlyKeys("fuchs@schule.de");
		assertThat(uebersprungenCaptor.getValue()).hasSize(4)
				.anySatisfy(h -> assertThat(h).contains("(ID 1)"))
				.anySatisfy(h -> assertThat(h).contains("(ID 2)"))
				.anySatisfy(h -> assertThat(h).contains("(ID 3)"))
				.anySatisfy(h -> assertThat(h).contains("(ID 4)"));
	}

	@Test
	@DisplayName("Bleibt niemand übrig, startet kein Job und das Log nennt die Gründe")
	void niemandUebrigKeinJob() {
		when(gostLaufbahnplanungExportV2Service.getList(any())).thenReturn(List.of(export(1L, "Adler")));
		stubAdressen(schueler(1L, null));

		final Response response = service.send(auftrag(1L));

		assertThat(response.getStatus()).isEqualTo(Status.OK.getStatusCode());
		final LongIdOperationResponse antwort = (LongIdOperationResponse) response.getEntity();
		assertThat(antwort.success).isFalse();
		assertThat(antwort.id).isNull();
		assertThat(antwort.log).anySatisfy(h -> assertThat(h).contains("Adler, Kim (ID 1)"));
		verify(dataEmailSend, never()).send(any(), any(), anyCollection(), anyList(), eq(true));
	}

	@Test
	@DisplayName("Fehlt eine ID oder ein Lernabschnitt, bricht der ganze Auftrag ohne Job ab")
	void fehlendeDatenBrechenAb() {
		when(gostLaufbahnplanungExportV2Service.getList(any())).thenThrow(new ApiOperationException(Status.NOT_FOUND));

		assertThatThrownBy(() -> service.send(auftrag(1L, 99L)))
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.NOT_FOUND);
		verify(dataEmailSend, never()).send(any(), any(), anyCollection(), anyList(), eq(true));
	}

}
