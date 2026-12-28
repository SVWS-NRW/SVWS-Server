package de.svws_nrw.service.lehrer.unterrichtsdaten;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import de.svws_nrw.core.data.lehrer.LehrerUnterrichtLehrerRequest;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKurs;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKursLehrer;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.kurse.KurseRepository;
import de.svws_nrw.repo.kurse.KurslehrerRepository;
import de.svws_nrw.repo.lehrer.LehrerRepository;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import jakarta.ws.rs.core.Response;

/**
 * Testet den {@link LehrerUnterrichtLehrerService}.
 *
 * Szenario im Abschnitt 3 mit der bisherigen Lehrkraft 5, der neuen Lehrkraft 6 und der Zusatzkraft bzw. weiteren Lehrkraft 7.
 * Klassenunterricht in Klasse 12, Fach 100, Kursart PUK: Schüler 1 (Lernabschnitt 1001) mit Fachlehrer 5 und Zusatzkraft 7 (2 Stunden),
 * Schüler 2 (Lernabschnitt 1002) mit Fachlehrer 5. Schüler 2 hat außerdem Fach 101 und Fach 100 als AG bei Lehrkraft 5, Schüler 1 Fach 100
 * im Kurs 30 und Schüler 3 einen Lernabschnitt mit Wechselnummer 1 – diese Leistungsdaten gehören nicht zum Klassenunterricht.
 * Kurs 30 (Fach 100) mit Kursleitung 5 und weiterer Lehrkraft 7 (Anteil 1,5): Schüler 1 mit Fachlehrer 5 und Zusatzkraft 7 (2 Stunden),
 * Schüler 2 mit abweichendem Fachlehrer 8 und Schüler 4 (Klasse 13) mit Fachlehrer 5.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Teste den LehrerUnterrichtLehrerService")
class LehrerUnterrichtLehrerServiceTest {

	private static final long ID_ABSCHNITT = 3L;
	private static final long ID_OLD = 5L;
	private static final long ID_NEW = 6L;
	private static final long ID_ZUSATZKRAFT = 7L;
	private static final long ID_DIFFERENT = 8L;
	private static final long ID_KLASSE = 12L;
	private static final long ID_KLASSE_KURS = 13L;
	private static final long ID_FACH = 100L;
	private static final long ID_KURS = 30L;

	@Mock
	private SchuljahresabschnitteRepository schuljahresabschnitteRepository;

	@Mock
	private LehrerRepository lehrerRepository;

	@Mock
	private SchuelerLernabschnittRepository lernabschnittRepository;

	@Mock
	private SchuelerLeistungsdatenRepository leistungsdatenRepository;

	@Mock
	private KurseRepository kurseRepository;

	@Mock
	private KurslehrerRepository kurslehrerRepository;

	@Mock
	private BenutzerKompetenzService benutzerKompetenzService;

	private MockedStatic<TransactionSupport> transactionSupport;

	private LehrerUnterrichtLehrerService service;

	private DTOSchuelerLeistungsdaten ld1;
	private DTOSchuelerLeistungsdaten ld2;
	private DTOSchuelerLeistungsdaten ldOtherFach;
	private DTOSchuelerLeistungsdaten ldOtherKursart;
	private DTOSchuelerLeistungsdaten ldInKurs;
	private DTOSchuelerLeistungsdaten ldWechsel;
	private DTOKurs kurs;
	private DTOKursLehrer weitereLehrkraft;
	private DTOSchuelerLeistungsdaten k1;
	private DTOSchuelerLeistungsdaten k2;
	private DTOSchuelerLeistungsdaten k4;

	@BeforeEach
	void setUp() {
		// führt den Task direkt aus, ohne echte Datenbank-Transaktion
		transactionSupport = mockStatic(TransactionSupport.class);
		transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());
		transactionSupport.when(() -> TransactionSupport.transactional(any(Runnable.class)))
				.thenAnswer(invocation -> {
					invocation.getArgument(0, Runnable.class).run();
					return null;
				});

		service = new LehrerUnterrichtLehrerService(schuljahresabschnitteRepository, lehrerRepository, lernabschnittRepository, leistungsdatenRepository,
				kurseRepository, kurslehrerRepository, benutzerKompetenzService);
		when(schuljahresabschnitteRepository.findById(ID_ABSCHNITT)).thenReturn(Optional.of(new DTOSchuljahresabschnitte(ID_ABSCHNITT, 2025, 1)));
		when(lehrerRepository.existsByIds(anyCollection())).thenAnswer(invocation -> {
			final Set<Long> ids = Set.of(ID_OLD, ID_NEW, ID_ZUSATZKRAFT, ID_DIFFERENT);
			return new java.util.HashSet<>(invocation.<java.util.Collection<Long>>getArgument(0).stream().filter(ids::contains).toList());
		});
		when(benutzerKompetenzService.hatBenutzerKompetenz(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN)).thenReturn(true);

		// Klassenunterricht
		final var la1 = createLernabschnitt(1001L, 1L, ID_KLASSE, 0);
		final var la2 = createLernabschnitt(1002L, 2L, ID_KLASSE, 0);
		final var la3 = createLernabschnitt(1003L, 3L, ID_KLASSE, 1);
		final var la4 = createLernabschnitt(1004L, 4L, ID_KLASSE_KURS, 0);
		when(lernabschnittRepository.findListAktuellNichtGeloeschtByKlassen(List.of(ID_KLASSE), ID_ABSCHNITT)).thenReturn(List.of(la1, la2));
		when(lernabschnittRepository.findListByIds(anyCollection())).thenAnswer(invocation -> List.of(la1, la2, la3, la4).stream()
				.filter(la -> invocation.<java.util.Collection<Long>>getArgument(0).contains(la.ID)).toList());
		ld1 = createLeistung(1L, 1001L, ID_FACH, "PUK", ID_OLD);
		ld1.Zusatzkraft_ID = ID_ZUSATZKRAFT;
		ld1.WochenstdZusatzkraft = 2;
		ld2 = createLeistung(2L, 1002L, ID_FACH, "PUK", ID_OLD);
		ldOtherFach = createLeistung(3L, 1002L, ID_FACH + 1, "PUK", ID_OLD);
		ldOtherKursart = createLeistung(4L, 1002L, ID_FACH, "AG", ID_OLD);
		ldInKurs = createLeistung(5L, 1001L, ID_FACH, "PUK", ID_OLD);
		ldInKurs.Kurs_ID = ID_KURS + 1;
		ldWechsel = createLeistung(6L, 1003L, ID_FACH, "PUK", ID_OLD);
		when(leistungsdatenRepository.findListByLernabschnitt(anyCollection())).thenAnswer(invocation -> List.of(ld1, ld2, ldOtherFach, ldOtherKursart,
				ldInKurs, ldWechsel).stream().filter(ld -> invocation.<java.util.Collection<Long>>getArgument(0).contains(ld.Abschnitt_ID)).toList());

		// Kursunterricht
		kurs = new DTOKurs(ID_KURS, ID_ABSCHNITT, "D-GK1", ID_FACH);
		kurs.Lehrer_ID = ID_OLD;
		when(kurseRepository.findById(ID_KURS)).thenReturn(Optional.of(kurs));
		weitereLehrkraft = new DTOKursLehrer(ID_KURS, ID_ZUSATZKRAFT);
		weitereLehrkraft.Anteil = 1.5;
		when(kurslehrerRepository.getListByIdKurs(ID_KURS)).thenReturn(new ArrayList<>(List.of(weitereLehrkraft)));
		k1 = createLeistung(11L, 1001L, ID_FACH, "GK", ID_OLD);
		k1.Kurs_ID = ID_KURS;
		k1.Zusatzkraft_ID = ID_ZUSATZKRAFT;
		k1.WochenstdZusatzkraft = 2;
		k2 = createLeistung(12L, 1002L, ID_FACH, "GK", ID_DIFFERENT);
		k2.Kurs_ID = ID_KURS;
		k4 = createLeistung(14L, 1004L, ID_FACH, "GK", ID_OLD);
		k4.Kurs_ID = ID_KURS;
		when(leistungsdatenRepository.findListByKurs(ID_KURS)).thenReturn(List.of(k1, k2, k4));
	}

	@AfterEach
	void tearDown() {
		transactionSupport.close();
	}

	private static DTOSchuelerLernabschnittsdaten createLernabschnitt(final long id, final long idSchueler, final long idKlasse, final int wechselNr) {
		final var la = new DTOSchuelerLernabschnittsdaten(id, idSchueler, ID_ABSCHNITT, false, false, 1L);
		la.Klassen_ID = idKlasse;
		la.WechselNr = wechselNr;
		return la;
	}

	private static DTOSchuelerLeistungsdaten createLeistung(final long id, final long idLernabschnitt, final long idFach, final String kursart,
			final long idFachlehrer) {
		final var ld = new DTOSchuelerLeistungsdaten(id, idLernabschnitt, idFach);
		ld.Kursart = kursart;
		ld.Fachlehrer_ID = idFachlehrer;
		ld.Wochenstunden = 3;
		return ld;
	}

	private static LehrerUnterrichtLehrerRequest klasse(final long idLehrer, final Long idLehrerNeu, final boolean istZusatzkraft) {
		final var request = new LehrerUnterrichtLehrerRequest();
		request.idLehrer = idLehrer;
		request.idLehrerNeu = idLehrerNeu;
		request.idKlasse = ID_KLASSE;
		request.idFach = ID_FACH;
		request.kursart = "PUK";
		request.istZusatzkraft = istZusatzkraft;
		return request;
	}

	private static LehrerUnterrichtLehrerRequest kurs(final long idLehrer, final Long idLehrerNeu, final boolean istZusatzkraft) {
		final var request = new LehrerUnterrichtLehrerRequest();
		request.idLehrer = idLehrer;
		request.idLehrerNeu = idLehrerNeu;
		request.idKurs = ID_KURS;
		request.istZusatzkraft = istZusatzkraft;
		return request;
	}

	private void assertStatus(final LehrerUnterrichtLehrerRequest request, final Response.Status status) {
		assertThatThrownBy(() -> service.patch(ID_ABSCHNITT, request))
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus())
				.isEqualTo(status);
	}

	@Test
	@DisplayName("Klassenunterricht: Ersetzt den Fachlehrer nur in den Leistungsdaten der Klasse in Fach und Kursart ohne Kurs")
	void klasseFachlehrerReplace() {
		service.patch(ID_ABSCHNITT, klasse(ID_OLD, ID_NEW, false));

		assertThat(List.of(ld1.Fachlehrer_ID, ld2.Fachlehrer_ID)).containsOnly(ID_NEW);
		assertThat(List.of(ldOtherFach.Fachlehrer_ID, ldOtherKursart.Fachlehrer_ID, ldInKurs.Fachlehrer_ID, ldWechsel.Fachlehrer_ID)).containsOnly(ID_OLD);
		assertThat(ld1.Zusatzkraft_ID).isEqualTo(ID_ZUSATZKRAFT);
		assertThat(ld1.Wochenstunden).isEqualTo(3);
		final ArgumentCaptor<List<DTOSchuelerLeistungsdaten>> captor = ArgumentCaptor.captor();
		verify(leistungsdatenRepository).update(captor.capture());
		assertThat(captor.getValue()).containsExactlyInAnyOrder(ld1, ld2);
		verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE);
	}

	@Test
	@DisplayName("Klassenunterricht: Trägt den Fachlehrer aus, die Wochenstunden bleiben erhalten")
	void klasseFachlehrerRemove() {
		service.patch(ID_ABSCHNITT, klasse(ID_OLD, null, false));

		assertThat(ld1.Fachlehrer_ID).isNull();
		assertThat(ld2.Fachlehrer_ID).isNull();
		assertThat(ld2.Wochenstunden).isEqualTo(3);
		assertThat(ldOtherFach.Fachlehrer_ID).isEqualTo(ID_OLD);
	}

	@Test
	@DisplayName("Klassenunterricht: Trägt die Zusatzkraft aus und setzt ihre Wochenstunden zurück, der Fachlehrer bleibt")
	void klasseZusatzkraftRemove() {
		service.patch(ID_ABSCHNITT, klasse(ID_ZUSATZKRAFT, null, true));

		assertThat(ld1.Zusatzkraft_ID).isNull();
		assertThat(ld1.WochenstdZusatzkraft).isZero();
		assertThat(ld1.Fachlehrer_ID).isEqualTo(ID_OLD);
	}

	@Test
	@DisplayName("Klassenunterricht: Ersetzt die Zusatzkraft, ihre Wochenstunden bleiben erhalten")
	void klasseZusatzkraftReplace() {
		service.patch(ID_ABSCHNITT, klasse(ID_ZUSATZKRAFT, ID_NEW, true));

		assertThat(ld1.Zusatzkraft_ID).isEqualTo(ID_NEW);
		assertThat(ld1.WochenstdZusatzkraft).isEqualTo(2);
	}

	@Test
	@DisplayName("Klassenunterricht: Lehnt eine neue Zusatzkraft ab, die bereits Fachlehrer ist, und umgekehrt")
	void klasseKonflikt() {
		assertStatus(klasse(ID_ZUSATZKRAFT, ID_OLD, true), Response.Status.CONFLICT);
		assertStatus(klasse(ID_OLD, ID_ZUSATZKRAFT, false), Response.Status.CONFLICT);
		assertThat(ld1.Fachlehrer_ID).isEqualTo(ID_OLD);
		assertThat(ld1.Zusatzkraft_ID).isEqualTo(ID_ZUSATZKRAFT);
		verify(leistungsdatenRepository, never()).update(anyCollection());
	}

	@Test
	@DisplayName("Kursunterricht: Ersetzt die Kursleitung und den Fachlehrer, wo er die bisherige Lehrkraft ist")
	void kursKursleitungReplace() {
		service.patch(ID_ABSCHNITT, kurs(ID_OLD, ID_NEW, false));

		assertThat(kurs.Lehrer_ID).isEqualTo(ID_NEW);
		verify(kurseRepository).update(kurs);
		assertThat(k1.Fachlehrer_ID).isEqualTo(ID_NEW);
		assertThat(k4.Fachlehrer_ID).isEqualTo(ID_NEW);
		assertThat(k2.Fachlehrer_ID).isEqualTo(ID_DIFFERENT);
		assertThat(k1.Zusatzkraft_ID).isEqualTo(ID_ZUSATZKRAFT);
		verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE, ID_KLASSE_KURS);
		verify(benutzerKompetenzService).hatBenutzerKompetenz(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN);
	}

	@Test
	@DisplayName("Kursunterricht: Trägt die Kursleitung aus")
	void kursKursleitungRemove() {
		service.patch(ID_ABSCHNITT, kurs(ID_OLD, null, false));

		assertThat(kurs.Lehrer_ID).isNull();
		assertThat(k1.Fachlehrer_ID).isNull();
		assertThat(k4.Fachlehrer_ID).isNull();
		assertThat(k2.Fachlehrer_ID).isEqualTo(ID_DIFFERENT);
	}

	@Test
	@DisplayName("Kursunterricht: Ersetzt die weitere Lehrkraft mit gleichem Anteil und die Zusatzkraft in den Leistungsdaten")
	void kursWeitereLehrkraftReplace() {
		service.patch(ID_ABSCHNITT, kurs(ID_ZUSATZKRAFT, ID_NEW, true));

		verify(kurslehrerRepository).delete(weitereLehrkraft);
		final ArgumentCaptor<DTOKursLehrer> captor = ArgumentCaptor.forClass(DTOKursLehrer.class);
		verify(kurslehrerRepository).create(captor.capture());
		assertThat(captor.getValue().Kurs_ID).isEqualTo(ID_KURS);
		assertThat(captor.getValue().Lehrer_ID).isEqualTo(ID_NEW);
		assertThat(captor.getValue().Anteil).isEqualTo(1.5);
		assertThat(k1.Zusatzkraft_ID).isEqualTo(ID_NEW);
		assertThat(k1.WochenstdZusatzkraft).isEqualTo(2);
		assertThat(kurs.Lehrer_ID).isEqualTo(ID_OLD);
	}

	@Test
	@DisplayName("Kursunterricht: Trägt die weitere Lehrkraft aus und setzt die Wochenstunden der Zusatzkraft zurück")
	void kursWeitereLehrkraftRemove() {
		service.patch(ID_ABSCHNITT, kurs(ID_ZUSATZKRAFT, null, true));

		verify(kurslehrerRepository).delete(weitereLehrkraft);
		verify(kurslehrerRepository, never()).create(any(DTOKursLehrer.class));
		assertThat(k1.Zusatzkraft_ID).isNull();
		assertThat(k1.WochenstdZusatzkraft).isZero();
		assertThat(k1.Fachlehrer_ID).isEqualTo(ID_OLD);
	}

	@Test
	@DisplayName("Kursunterricht: Lehnt eine neue Lehrkraft ab, die bereits Kursleitung oder weitere Lehrkraft ist")
	void kursKonflikt() {
		assertStatus(kurs(ID_OLD, ID_ZUSATZKRAFT, false), Response.Status.CONFLICT);
		assertStatus(kurs(ID_ZUSATZKRAFT, ID_OLD, true), Response.Status.CONFLICT);
		assertThat(kurs.Lehrer_ID).isEqualTo(ID_OLD);
		verify(kurseRepository, never()).update(any(DTOKurs.class));
		verify(kurslehrerRepository, never()).delete(any(DTOKursLehrer.class));
	}

	@Test
	@DisplayName("Kursunterricht: Lehnt als Kursleitung eine weitere Lehrkraft ab, die in den Leistungsdaten nicht als Zusatzkraft eingetragen ist")
	void kursKonfliktWeitereLehrkraftNotInLeistungsdaten() {
		k1.Zusatzkraft_ID = null;

		assertStatus(kurs(ID_OLD, ID_ZUSATZKRAFT, false), Response.Status.CONFLICT);
		assertThat(kurs.Lehrer_ID).isEqualTo(ID_OLD);
		assertThat(k1.Fachlehrer_ID).isEqualTo(ID_OLD);
		verify(kurseRepository, never()).update(any(DTOKurs.class));
		verify(kurslehrerRepository, never()).delete(any(DTOKursLehrer.class));
	}

	@Test
	@DisplayName("Kursunterricht: Lehnt als weitere Lehrkraft die Kursleitung ab, die in den Leistungsdaten nicht als Fachlehrer eingetragen ist")
	void kursKonfliktKursleitungNotInLeistungsdaten() {
		k1.Fachlehrer_ID = ID_DIFFERENT;
		k4.Fachlehrer_ID = ID_DIFFERENT;

		assertStatus(kurs(ID_ZUSATZKRAFT, ID_OLD, true), Response.Status.CONFLICT);
		assertThat(k1.Zusatzkraft_ID).isEqualTo(ID_ZUSATZKRAFT);
		verify(kurslehrerRepository, never()).delete(any(DTOKursLehrer.class));
		verify(kurslehrerRepository, never()).create(any(DTOKursLehrer.class));
	}

	@Test
	@DisplayName("Kursunterricht: Ersetzt eine nur in den Leistungsdaten eingetragene Lehrkraft ohne Änderung des Kurses und ohne Kurs-Kompetenz")
	void kursOnlyInLeistungsdaten() {
		when(benutzerKompetenzService.hatBenutzerKompetenz(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN)).thenReturn(false);

		service.patch(ID_ABSCHNITT, kurs(ID_DIFFERENT, ID_NEW, false));

		assertThat(k2.Fachlehrer_ID).isEqualTo(ID_NEW);
		assertThat(kurs.Lehrer_ID).isEqualTo(ID_OLD);
		verify(kurseRepository, never()).update(any(DTOKurs.class));
		verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE);
	}

	@Test
	@DisplayName("Kursunterricht: Ohne Kompetenz zum Ändern der Unterrichtsverteilung wird der Kurs nicht geändert")
	void kursWithoutKompetenz() {
		when(benutzerKompetenzService.hatBenutzerKompetenz(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN)).thenReturn(false);

		assertStatus(kurs(ID_OLD, ID_NEW, false), Response.Status.FORBIDDEN);
		assertStatus(kurs(ID_ZUSATZKRAFT, ID_NEW, true), Response.Status.FORBIDDEN);
		assertThat(kurs.Lehrer_ID).isEqualTo(ID_OLD);
		assertThat(k1.Fachlehrer_ID).isEqualTo(ID_OLD);
		verify(leistungsdatenRepository, never()).update(anyCollection());
	}

	@Test
	@DisplayName("Kursunterricht: Ein Kurs eines anderen Schuljahresabschnitts wird abgelehnt")
	void kursOtherAbschnitt() {
		final var andererKurs = new DTOKurs(ID_KURS, ID_ABSCHNITT + 1, "D-GK1", ID_FACH);
		when(kurseRepository.findById(ID_KURS)).thenReturn(Optional.of(andererKurs));

		assertStatus(kurs(ID_OLD, ID_NEW, false), Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("Ungültige Anfragen: gleiche oder unbekannte neue Lehrkraft, fehlende Klasse, unbekannter Abschnitt")
	void invalid() {
		assertStatus(klasse(ID_OLD, ID_OLD, false), Response.Status.BAD_REQUEST);
		assertStatus(klasse(ID_OLD, 99L, false), Response.Status.NOT_FOUND);
		final var ohneKlasse = klasse(ID_OLD, ID_NEW, false);
		ohneKlasse.idKlasse = null;
		assertStatus(ohneKlasse, Response.Status.BAD_REQUEST);
		assertThatThrownBy(() -> service.patch(ID_ABSCHNITT + 1, klasse(ID_OLD, ID_NEW, false)))
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus())
				.isEqualTo(Response.Status.NOT_FOUND);
	}

	@Test
	@DisplayName("Ist die Lehrkraft nicht in dem Unterricht eingetragen, wird nichts geändert")
	void notAssigned() {
		assertStatus(klasse(ID_NEW, ID_DIFFERENT, false), Response.Status.NOT_FOUND);
		assertStatus(kurs(ID_NEW, ID_DIFFERENT, false), Response.Status.NOT_FOUND);
		verify(leistungsdatenRepository, never()).update(anyCollection());
	}

	@Test
	@DisplayName("Klassenunterricht: Eine Lehrkraft wird nur dort nachgetragen, wo kein Fachlehrer eingetragen ist")
	void klasseFachlehrerAdd() {
		ld2.Fachlehrer_ID = null;
		final var request = klasse(ID_OLD, ID_NEW, false);
		request.idLehrer = null;

		service.patch(ID_ABSCHNITT, request);

		assertThat(ld2.Fachlehrer_ID).isEqualTo(ID_NEW);
		assertThat(ld1.Fachlehrer_ID).isEqualTo(ID_OLD);
	}

	@Test
	@DisplayName("Kursunterricht: Eine Kursleitung wird bei einem Kurs ohne Kursleitung nachgetragen")
	void kursKursleitungAdd() {
		kurs.Lehrer_ID = null;
		k1.Fachlehrer_ID = null;
		final var request = new LehrerUnterrichtLehrerRequest();
		request.idLehrer = null;
		request.idLehrerNeu = ID_NEW;
		request.idKurs = ID_KURS;

		service.patch(ID_ABSCHNITT, request);

		assertThat(kurs.Lehrer_ID).isEqualTo(ID_NEW);
		assertThat(k1.Fachlehrer_ID).isEqualTo(ID_NEW);
		assertThat(k2.Fachlehrer_ID).isEqualTo(ID_DIFFERENT);
	}

	@ParameterizedTest(name = "Kurs mit {0} Std., Lehrkraft {1} -> {2}, Stunden der Kursleitung {3} -> {4}")
	@CsvSource(nullValues = "null", value = {
			// Beim Nachtragen werden fehlende Stunden aus dem Kurs übernommen
			"3,    null, 6,    0.0,  3.0",
			"3,    null, 6,    null, 3.0",
			"3,    null, 6,    1.5,  1.5",
			"null, null, 6,    0.0,  0.0",
			// Beim Austragen werden sie auf 0 gesetzt, beim Ersetzen bleiben sie erhalten
			"3,    5,    null, 3.0,  0.0",
			"3,    5,    6,    2.0,  2.0",
			"3,    5,    6,    0.0,  0.0",
	})
	@DisplayName("Kursunterricht: Die Wochenstunden der Kursleitung beim Nachtragen, Austragen und Ersetzen")
	void kursKursleitungWochenstunden(final Integer wochenstunden, final Long idLehrer, final Long idLehrerNeu, final Double bisher, final Double erwartet) {
		kurs.Lehrer_ID = idLehrer;
		kurs.WochenStd = wochenstunden;
		kurs.WochenstdKL = bisher;
		final var request = new LehrerUnterrichtLehrerRequest();
		request.idLehrer = idLehrer;
		request.idLehrerNeu = idLehrerNeu;
		request.idKurs = ID_KURS;

		service.patch(ID_ABSCHNITT, request);

		assertThat(kurs.WochenstdKL).isEqualTo(erwartet);
	}

	@Test
	@DisplayName("Ohne bisherige und ohne neue Lehrkraft sowie beim Nachtragen einer Zusatzkraft sind die Daten ungültig")
	void addInvalid() {
		final var withoutLehrer = klasse(ID_OLD, null, false);
		withoutLehrer.idLehrer = null;
		assertStatus(withoutLehrer, Response.Status.BAD_REQUEST);
		final var zusatzkraft = klasse(ID_OLD, ID_NEW, true);
		zusatzkraft.idLehrer = null;
		assertStatus(zusatzkraft, Response.Status.BAD_REQUEST);
	}

}
