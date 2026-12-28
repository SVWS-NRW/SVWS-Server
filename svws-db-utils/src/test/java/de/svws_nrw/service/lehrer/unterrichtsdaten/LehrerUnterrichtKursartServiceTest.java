package de.svws_nrw.service.lehrer.unterrichtsdaten;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtKursartRequest;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.EigeneSchuleRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import jakarta.ws.rs.core.Response;

/**
 * Testet den {@link LehrerUnterrichtKursartService}.
 *
 * Szenario an einer Gesamtschule im Abschnitt 3: Die Schüler 1 und 2 der Klasse 12 haben Fach 100 im Klassenverband (PUK) bei Lehrkraft 5,
 * Schüler 1 mit einer Note. Schüler 3 hat Fach 100 im Klassenverband ohne Lehrkraft und Schüler 4 bei Lehrkraft 5, aber in einem Lernabschnitt
 * mit der Wechselnummer 1.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Teste den LehrerUnterrichtKursartService")
class LehrerUnterrichtKursartServiceTest {

	private static final long ID_ABSCHNITT = 3L;
	private static final long ID_LEHRER = 5L;
	private static final long ID_KLASSE = 12L;
	private static final long ID_FACH = 100L;

	@Mock
	private SchuljahresabschnitteRepository schuljahresabschnitteRepository;

	@Mock
	private EigeneSchuleRepository eigeneSchuleRepository;

	@Mock
	private SchuelerLernabschnittRepository lernabschnittRepository;

	@Mock
	private SchuelerLeistungsdatenRepository leistungsdatenRepository;

	@Mock
	private BenutzerKompetenzService benutzerKompetenzService;

	private MockedStatic<TransactionSupport> transactionSupport;

	private LehrerUnterrichtKursartService service;

	private final List<DTOSchuelerLernabschnittsdaten> lernabschnitte = new ArrayList<>();
	private final List<DTOSchuelerLeistungsdaten> leistungen = new ArrayList<>();

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	@BeforeEach
	void setUp() {
		// führt den Task direkt aus, ohne echte Datenbank-Transaktion
		transactionSupport = mockStatic(TransactionSupport.class);
		transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());

		service = new LehrerUnterrichtKursartService(schuljahresabschnitteRepository, eigeneSchuleRepository, lernabschnittRepository, leistungsdatenRepository,
				benutzerKompetenzService);
		when(schuljahresabschnitteRepository.findById(ID_ABSCHNITT)).thenReturn(Optional.of(new DTOSchuljahresabschnitte(ID_ABSCHNITT, 2025, 1)));
		when(eigeneSchuleRepository.getSchulform()).thenReturn(Schulform.GE);
		for (long idSchueler = 1; idSchueler <= 4; idSchueler++) {
			final var la = new DTOSchuelerLernabschnittsdaten(1000 + idSchueler, idSchueler, ID_ABSCHNITT, false, false, 1L);
			la.Klassen_ID = ID_KLASSE;
			la.WechselNr = (idSchueler == 4) ? 1 : 0;
			la.ASDJahrgang = "09";
			lernabschnitte.add(la);
		}
		when(lernabschnittRepository.findListAktuellNichtGeloeschtByKlassen(List.of(ID_KLASSE), ID_ABSCHNITT))
				.thenAnswer(invocation -> lernabschnitte.stream().filter(la -> la.WechselNr == 0).toList());
		addLeistung(1L, "PUK", "PUK", ID_LEHRER, null).NotenKrz = "2";
		addLeistung(2L, "PUK", "PUK", ID_LEHRER, null);
		addLeistung(3L, "PUK", "PUK", null, null);
		addLeistung(4L, "PUK", "PUK", ID_LEHRER, null);
		when(leistungsdatenRepository.findListByLernabschnitt(anyCollection())).thenAnswer(invocation -> leistungen.stream()
				.filter(ld -> invocation.<java.util.Collection<Long>>getArgument(0).contains(ld.Abschnitt_ID)).toList());
	}

	@AfterEach
	void tearDown() {
		transactionSupport.close();
	}

	private DTOSchuelerLeistungsdaten addLeistung(final long idSchueler, final String kursart, final String kursartAllg, final Long idLehrer, final Long idKurs) {
		final var ld = new DTOSchuelerLeistungsdaten(leistungen.size() + 1L, 1000 + idSchueler, ID_FACH);
		ld.Kursart = kursart;
		ld.KursartAllg = kursartAllg;
		ld.Fachlehrer_ID = idLehrer;
		ld.Kurs_ID = idKurs;
		leistungen.add(ld);
		return ld;
	}

	private static LehrerUnterrichtKursartRequest createRequest(final String kursart, final String kursartNeu) {
		final var daten = new LehrerUnterrichtKursartRequest();
		daten.idLehrer = ID_LEHRER;
		daten.idKlasse = ID_KLASSE;
		daten.idFach = ID_FACH;
		daten.kursart = kursart;
		daten.kursartNeu = kursartNeu;
		return daten;
	}

	private void assertFehler(final LehrerUnterrichtKursartRequest daten, final Response.Status status) {
		assertThatThrownBy(() -> service.patch(ID_ABSCHNITT, daten, false))
				.isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e.getStatus()).isEqualTo(status));
		verify(leistungsdatenRepository, never()).update(anyList());
	}

	@Test
	@DisplayName("Kursart und allgemeine Kursart ändern sich nur im Klassenunterricht der Lehrkraft, die Note bleibt erhalten")
	void patch() {
		final var ergebnis = service.patch(ID_ABSCHNITT, createRequest("PUK", "E"), false);

		assertThat(ergebnis.idsSchuelerGeaendert).containsExactly(1L, 2L);
		assertThat(ergebnis.idsSchuelerFachBelegt).isEmpty();
		assertThat(leistungen).extracting(ld -> ld.Kursart).containsExactly("E", "E", "PUK", "PUK");
		assertThat(leistungen).extracting(ld -> ld.KursartAllg).containsExactly("DK", "DK", "PUK", "PUK");
		assertThat(leistungen.get(0).NotenKrz).isEqualTo("2");
		verify(leistungsdatenRepository).update(List.of(leistungen.get(0), leistungen.get(1)));
		verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE);
	}

	@Test
	@DisplayName("Die Prüfung liefert dasselbe Ergebnis, ändert aber nichts")
	void check() {
		final var ergebnis = service.patch(ID_ABSCHNITT, createRequest("PUK", "E"), true);

		assertThat(ergebnis.idsSchuelerGeaendert).containsExactly(1L, 2L);
		assertThat(leistungen).extracting(ld -> ld.Kursart).containsOnly("PUK");
		verify(leistungsdatenRepository, never()).update(anyList());
	}

	@Test
	@DisplayName("Unterricht ohne Lehrkraft")
	void patchOhneLehrkraft() {
		final var daten = createRequest("PUK", "E");
		daten.idLehrer = null;

		assertThat(service.patch(ID_ABSCHNITT, daten, false).idsSchuelerGeaendert).containsExactly(3L);
	}

	@ParameterizedTest(name = "Neue Kursart {0}, weitere Belegung {1} im Kurs {3}: übersprungen {4}")
	@DisplayName("Schüler werden übersprungen, wenn sie das Fach bereits mit der neuen Kursart belegt haben, sonst nicht")
	@CsvSource({ "E, E, DK, , true", "E, G, DK, 30, true", "E, AG, AG, , false", "AG, AG, AG, , true", "AG, AG, AG, 30, false" })
	void patchFachBelegt(final String kursartNeu, final String kursart, final String kursartAllg, final Long idKurs, final boolean istUebersprungen) {
		addLeistung(2L, kursart, kursartAllg, 6L, idKurs);

		final var ergebnis = service.patch(ID_ABSCHNITT, createRequest("PUK", kursartNeu), false);

		assertThat(ergebnis.idsSchuelerFachBelegt).isEqualTo(istUebersprungen ? List.of(2L) : List.of());
		assertThat(ergebnis.idsSchuelerGeaendert).isEqualTo(istUebersprungen ? List.of(1L) : List.of(1L, 2L));
		assertThat(leistungen.get(1).Kursart).isEqualTo(istUebersprungen ? "PUK" : kursartNeu);
	}

	@Test
	@DisplayName("Ein Wechsel zwischen E und G ist trotz gleicher allgemeiner Kursart möglich")
	void patchFachleistungsdifferenzierung() {
		addLeistung(3L, "E", "DK", ID_LEHRER, null);

		assertThat(service.patch(ID_ABSCHNITT, createRequest("E", "G"), false).idsSchuelerGeaendert).containsExactly(3L);
		assertThat(leistungen.get(4).Kursart).isEqualTo("G");
	}

	@Test
	@DisplayName("Ungültige Daten: keine Daten, ohne Klasse, ohne Fach, ohne neue Kursart oder mit unveränderter Kursart")
	void patchUngueltig() {
		assertFehler(null, Response.Status.BAD_REQUEST);
		final var ohneKlasse = createRequest("PUK", "E");
		ohneKlasse.idKlasse = -1;
		assertFehler(ohneKlasse, Response.Status.BAD_REQUEST);
		final var ohneFach = createRequest("PUK", "E");
		ohneFach.idFach = -1;
		assertFehler(ohneFach, Response.Status.BAD_REQUEST);
		assertFehler(createRequest("PUK", null), Response.Status.BAD_REQUEST);
		assertFehler(createRequest("PUK", " "), Response.Status.BAD_REQUEST);
		assertFehler(createRequest("PUK", "PUK"), Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("Unbekannte oder an der Schulform nicht zulässige Kursarten werden abgelehnt")
	void patchKursartNichtZulaessig() {
		assertFehler(createRequest("PUK", "XYZ"), Response.Status.BAD_REQUEST);
		when(eigeneSchuleRepository.getSchulform()).thenReturn(Schulform.G);
		assertFehler(createRequest("PUK", "E"), Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("In der gymnasialen Oberstufe wird die Änderung abgelehnt")
	void patchOberstufe() {
		lernabschnitte.get(1).ASDJahrgang = "EF";

		assertFehler(createRequest("PUK", "GKM"), Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("Nicht vorhandener Abschnitt oder Unterricht")
	void patchNichtGefunden() {
		assertThatThrownBy(() -> service.patch(99L, createRequest("PUK", "E"), false))
				.isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e.getStatus()).isEqualTo(Response.Status.NOT_FOUND));
		assertFehler(createRequest("G", "E"), Response.Status.NOT_FOUND);
	}

	@Test
	@DisplayName("Ohne Kompetenz für die Klasse wird nichts geändert")
	void patchOhneKompetenz() {
		doThrow(new ApiOperationException(Response.Status.FORBIDDEN)).when(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE);

		assertFehler(createRequest("PUK", "E"), Response.Status.FORBIDDEN);
	}

}
