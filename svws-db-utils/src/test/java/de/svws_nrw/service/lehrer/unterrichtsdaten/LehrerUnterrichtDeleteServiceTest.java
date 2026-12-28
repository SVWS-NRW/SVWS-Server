package de.svws_nrw.service.lehrer.unterrichtsdaten;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collection;
import java.util.HashSet;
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

import de.svws_nrw.core.data.lehrer.LehrerUnterrichtDeleteRequest;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtDeleteResponse;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKurs;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.kurse.KurseRepository;
import de.svws_nrw.repo.lehrer.LehrerRepository;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import jakarta.ws.rs.core.Response;

/**
 * Testet den {@link LehrerUnterrichtDeleteService}.
 *
 * Szenario im Abschnitt 3 mit der Lehrkraft 5 und der Zusatzkraft bzw. weiteren Lehrkraft 7.
 * Klassenunterricht in Klasse 12, Fach 100, Kursart PUK: Schüler 1 (Lernabschnitt 1001) mit Fachlehrer 5 und Zusatzkraft 7,
 * Schüler 2 (Lernabschnitt 1002) mit Fachlehrer 5. Schüler 2 hat außerdem Fach 101 bei Lehrkraft 5 – diese Leistungsdaten gehören nicht dazu.
 * Kurs 30 (Fach 100) mit Kursleitung 5: Schüler 1 mit Fachlehrer 5, Schüler 2 mit abweichendem Fachlehrer 8 und Schüler 4 (Klasse 13).
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Teste den LehrerUnterrichtDeleteService")
class LehrerUnterrichtDeleteServiceTest {

	private static final long ID_ABSCHNITT = 3L;
	private static final long ID_LEHRER = 5L;
	private static final long ID_ZUSATZKRAFT = 7L;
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
	private BenutzerKompetenzService benutzerKompetenzService;

	private MockedStatic<TransactionSupport> transactionSupport;

	private LehrerUnterrichtDeleteService service;

	private DTOSchuelerLeistungsdaten ld1;
	private DTOSchuelerLeistungsdaten ld2;
	private DTOKurs kurs;
	private DTOSchuelerLeistungsdaten k1;
	private DTOSchuelerLeistungsdaten k2;
	private DTOSchuelerLeistungsdaten k4;

	@BeforeEach
	void setUp() {
		// führt den Task direkt aus, ohne echte Datenbank-Transaktion
		transactionSupport = mockStatic(TransactionSupport.class);
		transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());

		service = new LehrerUnterrichtDeleteService(schuljahresabschnitteRepository, lehrerRepository, lernabschnittRepository, leistungsdatenRepository,
				kurseRepository, benutzerKompetenzService);
		when(schuljahresabschnitteRepository.findById(ID_ABSCHNITT)).thenReturn(Optional.of(new DTOSchuljahresabschnitte(ID_ABSCHNITT, 2025, 1)));
		when(lehrerRepository.existsByIds(anyCollection())).thenAnswer(invocation -> {
			final Set<Long> ids = Set.of(ID_LEHRER, ID_ZUSATZKRAFT);
			return new HashSet<>(invocation.<Collection<Long>>getArgument(0).stream().filter(ids::contains).toList());
		});
		when(benutzerKompetenzService.hatBenutzerKompetenz(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN)).thenReturn(true);
		when(leistungsdatenRepository.findIdsWithTeilleistungsnoten(anyCollection())).thenReturn(List.of());

		final var la1 = createLernabschnitt(1001L, 1L, ID_KLASSE);
		final var la2 = createLernabschnitt(1002L, 2L, ID_KLASSE);
		final var la4 = createLernabschnitt(1004L, 4L, ID_KLASSE_KURS);
		when(lernabschnittRepository.findListAktuellNichtGeloeschtByKlassen(List.of(ID_KLASSE), ID_ABSCHNITT)).thenReturn(List.of(la1, la2));
		when(lernabschnittRepository.findListByIds(anyCollection())).thenAnswer(invocation -> List.of(la1, la2, la4).stream()
				.filter(la -> invocation.<Collection<Long>>getArgument(0).contains(la.ID)).toList());
		ld1 = createLeistung(1L, 1001L, ID_FACH, ID_LEHRER);
		ld1.Kursart = "PUK";
		ld1.Zusatzkraft_ID = ID_ZUSATZKRAFT;
		ld2 = createLeistung(2L, 1002L, ID_FACH, ID_LEHRER);
		ld2.Kursart = "PUK";
		final var ldOtherFach = createLeistung(3L, 1002L, ID_FACH + 1, ID_LEHRER);
		ldOtherFach.Kursart = "PUK";
		when(leistungsdatenRepository.findListByLernabschnitt(anyCollection())).thenAnswer(invocation -> List.of(ld1, ld2, ldOtherFach).stream()
				.filter(ld -> invocation.<Collection<Long>>getArgument(0).contains(ld.Abschnitt_ID)).toList());

		kurs = new DTOKurs(ID_KURS, ID_ABSCHNITT, "D-GK1", ID_FACH);
		kurs.Lehrer_ID = ID_LEHRER;
		when(kurseRepository.findById(ID_KURS)).thenReturn(Optional.of(kurs));
		k1 = createLeistung(11L, 1001L, ID_FACH, ID_LEHRER);
		k1.Kurs_ID = ID_KURS;
		k2 = createLeistung(12L, 1002L, ID_FACH, 8L);
		k2.Kurs_ID = ID_KURS;
		k4 = createLeistung(14L, 1004L, ID_FACH, ID_LEHRER);
		k4.Kurs_ID = ID_KURS;
		when(leistungsdatenRepository.findListByKurs(ID_KURS)).thenReturn(List.of(k1, k2, k4));
	}

	@AfterEach
	void tearDown() {
		transactionSupport.close();
	}

	private static DTOSchuelerLernabschnittsdaten createLernabschnitt(final long id, final long idSchueler, final long idKlasse) {
		final var la = new DTOSchuelerLernabschnittsdaten(id, idSchueler, ID_ABSCHNITT, false, false, 1L);
		la.Klassen_ID = idKlasse;
		la.WechselNr = 0;
		return la;
	}

	private static DTOSchuelerLeistungsdaten createLeistung(final long id, final long idLernabschnitt, final long idFach, final long idFachlehrer) {
		final var ld = new DTOSchuelerLeistungsdaten(id, idLernabschnitt, idFach);
		ld.Fachlehrer_ID = idFachlehrer;
		return ld;
	}

	private static LehrerUnterrichtDeleteRequest klasse(final long idLehrer) {
		final var request = new LehrerUnterrichtDeleteRequest();
		request.idLehrer = idLehrer;
		request.idKlasse = ID_KLASSE;
		request.idFach = ID_FACH;
		request.kursart = "PUK";
		return request;
	}

	private static LehrerUnterrichtDeleteRequest kurs(final long idLehrer) {
		final var request = new LehrerUnterrichtDeleteRequest();
		request.idLehrer = idLehrer;
		request.idKurs = ID_KURS;
		return request;
	}

	private void assertStatus(final long idAbschnitt, final LehrerUnterrichtDeleteRequest request, final boolean checkOnly, final Response.Status status) {
		assertThatThrownBy(() -> service.delete(idAbschnitt, request, checkOnly))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", status);
	}

	@Test
	@DisplayName("Klassenunterricht: Die Prüfung nennt die Leistungsdaten des Unterrichts und entfernt nichts")
	void klasseCheck() {
		final LehrerUnterrichtDeleteResponse ergebnis = service.delete(ID_ABSCHNITT, klasse(ID_LEHRER), true);

		assertThat(ergebnis.idsLeistungsdaten).containsExactlyInAnyOrder(1L, 2L);
		assertThat(ergebnis.idsSchuelerMitNoten).isEmpty();
		assertThat(ergebnis.istKursEntfernt).isFalse();
		verify(leistungsdatenRepository, never()).delete(anyCollection());
	}

	@Test
	@DisplayName("Klassenunterricht: Entfernt nur die Leistungsdaten des Unterrichts")
	void klasseDelete() {
		final LehrerUnterrichtDeleteResponse ergebnis = service.delete(ID_ABSCHNITT, klasse(ID_LEHRER), false);

		assertThat(ergebnis.idsLeistungsdaten).containsExactlyInAnyOrder(1L, 2L);
		final ArgumentCaptor<List<DTOSchuelerLeistungsdaten>> captor = ArgumentCaptor.captor();
		verify(leistungsdatenRepository).delete(captor.capture());
		assertThat(captor.getValue()).containsExactlyInAnyOrder(ld1, ld2);
		verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE);
		verify(kurseRepository, never()).delete(any(DTOKurs.class));
	}

	@Test
	@DisplayName("Klassenunterricht einzelner Schüler: Nur deren Leistungsdaten werden entfernt, erfasste Daten anderer Schüler sperren das nicht")
	void klasseDeleteEinzelneSchueler() {
		ld2.NotenKrz = "2";
		final LehrerUnterrichtDeleteRequest request = klasse(ID_LEHRER);
		request.idsSchueler = List.of(1L);

		final LehrerUnterrichtDeleteResponse ergebnis = service.delete(ID_ABSCHNITT, request, false);

		assertThat(ergebnis.idsLeistungsdaten).containsExactly(1L);
		assertThat(ergebnis.idsSchuelerMitNoten).isEmpty();
		final ArgumentCaptor<List<DTOSchuelerLeistungsdaten>> captor = ArgumentCaptor.captor();
		verify(leistungsdatenRepository).delete(captor.capture());
		assertThat(captor.getValue()).containsExactly(ld1);
	}

	@Test
	@DisplayName("Klassenunterricht einzelner Schüler: Erfasste Daten eines angegebenen Schülers sperren das Entfernen")
	void klasseDeleteEinzelneSchuelerMitErfasstenDaten() {
		ld2.NotenKrz = "2";
		final LehrerUnterrichtDeleteRequest request = klasse(ID_LEHRER);
		request.idsSchueler = List.of(1L, 2L);
		assertStatus(ID_ABSCHNITT, request, false, Response.Status.CONFLICT);
		verify(leistungsdatenRepository, never()).delete(anyCollection());
	}

	@Test
	@DisplayName("Klassenunterricht einzelner Schüler: Ungültig sind eine leere Liste, Schüler ohne den Unterricht und die Angabe bei Kursunterricht")
	void klasseDeleteEinzelneSchuelerUngueltig() {
		final LehrerUnterrichtDeleteRequest request = klasse(ID_LEHRER);
		request.idsSchueler = List.of();
		assertStatus(ID_ABSCHNITT, request, false, Response.Status.BAD_REQUEST);
		request.idsSchueler = List.of(1L, 4L);
		assertStatus(ID_ABSCHNITT, request, false, Response.Status.NOT_FOUND);
		final LehrerUnterrichtDeleteRequest requestKurs = kurs(ID_LEHRER);
		requestKurs.idsSchueler = List.of(1L);
		assertStatus(ID_ABSCHNITT, requestKurs, false, Response.Status.BAD_REQUEST);
		verify(leistungsdatenRepository, never()).delete(anyCollection());
	}

	@Test
	@DisplayName("Klassenunterricht: Eine Zusatzkraft kann den Unterricht nicht entfernen")
	void klasseZusatzkraft() {
		assertStatus(ID_ABSCHNITT, klasse(ID_ZUSATZKRAFT), false, Response.Status.NOT_FOUND);
		verify(leistungsdatenRepository, never()).delete(anyCollection());
	}

	@Test
	@DisplayName("Noten: Schüler mit Note, Quartalsnote, Note des Berufsabschlusses oder benoteten Teilleistungen werden gemeldet und sperren das Entfernen")
	void noten() {
		ld2.NotenKrz = "2";
		k1.NotenKrzQuartal = "3";
		k4.NoteAbschlussBA = "1";
		when(leistungsdatenRepository.findIdsWithTeilleistungsnoten(anyCollection())).thenReturn(List.of(1L, 12L));

		assertThat(service.delete(ID_ABSCHNITT, klasse(ID_LEHRER), true).idsSchuelerMitNoten).containsExactly(1L, 2L);
		assertThat(service.delete(ID_ABSCHNITT, kurs(ID_LEHRER), true).idsSchuelerMitNoten).containsExactly(1L, 2L, 4L);
		assertStatus(ID_ABSCHNITT, klasse(ID_LEHRER), false, Response.Status.CONFLICT);
		assertStatus(ID_ABSCHNITT, kurs(ID_LEHRER), false, Response.Status.CONFLICT);
		verify(leistungsdatenRepository, never()).delete(anyCollection());
		verify(kurseRepository, never()).delete(any(DTOKurs.class));
	}

	@Test
	@DisplayName("Noten: Leere Noten zählen nicht als Noten")
	void notenEmpty() {
		ld1.NotenKrz = "";
		ld2.NotenKrzQuartal = " ";

		assertThat(service.delete(ID_ABSCHNITT, klasse(ID_LEHRER), true).idsSchuelerMitNoten).isEmpty();
	}

	@Test
	@DisplayName("Erfasste Daten: Fachbezogene Bemerkungen, Mahnungen und Fehlstunden werden gemeldet und sperren das Entfernen")
	void erfassteDaten() {
		ld1.Lernentw = "Arbeitet aufmerksam mit.";
		ld2.Warnung = true;
		k1.Warndatum = "2025-11-20";
		k2.FehlStd = 4;
		k4.uFehlStd = 1;

		assertThat(service.delete(ID_ABSCHNITT, klasse(ID_LEHRER), true).idsSchuelerMitNoten).containsExactly(1L, 2L);
		assertThat(service.delete(ID_ABSCHNITT, kurs(ID_LEHRER), true).idsSchuelerMitNoten).containsExactly(1L, 2L, 4L);
		assertStatus(ID_ABSCHNITT, klasse(ID_LEHRER), false, Response.Status.CONFLICT);
		assertStatus(ID_ABSCHNITT, kurs(ID_LEHRER), false, Response.Status.CONFLICT);
		verify(leistungsdatenRepository, never()).delete(anyCollection());
		verify(kurseRepository, never()).delete(any(DTOKurs.class));
	}

	@Test
	@DisplayName("Erfasste Daten: Leere Bemerkungen, fehlende Mahnungen und Fehlstunden mit 0 oder ohne Eintrag zählen nicht")
	void erfassteDatenEmpty() {
		ld1.Lernentw = " ";
		ld1.Warnung = false;
		ld1.Warndatum = "";
		ld1.FehlStd = 0;
		ld1.uFehlStd = null;
		ld2.Lernentw = null;
		ld2.Warnung = null;
		ld2.FehlStd = null;
		ld2.uFehlStd = 0;

		assertThat(service.delete(ID_ABSCHNITT, klasse(ID_LEHRER), true).idsSchuelerMitNoten).isEmpty();
	}

	@Test
	@DisplayName("Kursunterricht: Entfernt die Leistungsdaten aller Schüler des Kurses und den Kurs")
	void kursDelete() {
		final LehrerUnterrichtDeleteResponse ergebnis = service.delete(ID_ABSCHNITT, kurs(ID_LEHRER), false);

		assertThat(ergebnis.idsLeistungsdaten).containsExactlyInAnyOrder(11L, 12L, 14L);
		assertThat(ergebnis.istKursEntfernt).isTrue();
		final ArgumentCaptor<List<DTOSchuelerLeistungsdaten>> captor = ArgumentCaptor.captor();
		verify(leistungsdatenRepository).delete(captor.capture());
		assertThat(captor.getValue()).containsExactlyInAnyOrder(k1, k2, k4);
		verify(kurseRepository).delete(kurs);
		verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE, ID_KLASSE_KURS);
		verify(benutzerKompetenzService).hatBenutzerKompetenz(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN);
	}

	@Test
	@DisplayName("Kursunterricht: Ein Kurs ohne Leistungsdaten wird ebenfalls entfernt")
	void kursWithoutLeistungsdaten() {
		when(leistungsdatenRepository.findListByKurs(ID_KURS)).thenReturn(List.of());

		final LehrerUnterrichtDeleteResponse ergebnis = service.delete(ID_ABSCHNITT, kurs(ID_LEHRER), false);

		assertThat(ergebnis.idsLeistungsdaten).isEmpty();
		assertThat(ergebnis.istKursEntfernt).isTrue();
		verify(kurseRepository).delete(kurs);
		verify(leistungsdatenRepository, never()).delete(anyCollection());
	}

	@Test
	@DisplayName("Kursunterricht: Nur die Kursleitung kann den Kursunterricht entfernen")
	void kursNotKursleitung() {
		assertStatus(ID_ABSCHNITT, kurs(ID_ZUSATZKRAFT), false, Response.Status.NOT_FOUND);
		verify(kurseRepository, never()).delete(any(DTOKurs.class));
	}

	@Test
	@DisplayName("Kursunterricht: Ohne Kompetenz zum Ändern der Unterrichtsverteilung wird nichts entfernt")
	void kursWithoutKompetenz() {
		when(benutzerKompetenzService.hatBenutzerKompetenz(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN)).thenReturn(false);

		assertStatus(ID_ABSCHNITT, kurs(ID_LEHRER), false, Response.Status.FORBIDDEN);
		verify(leistungsdatenRepository, never()).delete(anyCollection());
		verify(kurseRepository, never()).delete(any(DTOKurs.class));
	}

	@Test
	@DisplayName("Ungültige Anfragen: fehlende Klasse, unbekannte Lehrkraft, unbekannter Abschnitt, Kurs eines anderen Abschnitts")
	void invalid() {
		final var ohneKlasse = klasse(ID_LEHRER);
		ohneKlasse.idKlasse = null;
		assertStatus(ID_ABSCHNITT, ohneKlasse, false, Response.Status.BAD_REQUEST);
		assertStatus(ID_ABSCHNITT, klasse(99L), false, Response.Status.NOT_FOUND);
		assertStatus(ID_ABSCHNITT + 1, klasse(ID_LEHRER), false, Response.Status.NOT_FOUND);
		when(kurseRepository.findById(ID_KURS)).thenReturn(Optional.of(new DTOKurs(ID_KURS, ID_ABSCHNITT + 1, "D-GK1", ID_FACH)));
		assertStatus(ID_ABSCHNITT, kurs(ID_LEHRER), false, Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("Klassenunterricht ohne Lehrkraft: Es werden nur die Leistungsdaten ohne Fachlehrer entfernt")
	void klasseWithoutLehrer() {
		ld2.Fachlehrer_ID = null;
		final var request = klasse(ID_LEHRER);
		request.idLehrer = null;

		assertThat(service.delete(ID_ABSCHNITT, request, false).idsLeistungsdaten).containsExactly(2L);
	}

	@Test
	@DisplayName("Kursunterricht ohne Lehrkraft: Der Kurs wird nur entfernt, wenn er keine Kursleitung hat")
	void kursWithoutKursleitung() {
		final var request = kurs(ID_LEHRER);
		request.idLehrer = null;
		assertStatus(ID_ABSCHNITT, request, false, Response.Status.NOT_FOUND);

		kurs.Lehrer_ID = null;
		assertThat(service.delete(ID_ABSCHNITT, request, false).istKursEntfernt).isTrue();
	}

	@Test
	@DisplayName("Kursunterricht: Mit Angabe der Klasse wird der Kurs nur entfernt, wenn er keine Schüler anderer Klassen hat")
	void kursOnlyOfKlasse() {
		final var request = kurs(ID_LEHRER);
		request.idKlasse = ID_KLASSE;
		assertThatThrownBy(() -> service.delete(ID_ABSCHNITT, request, true))
				.hasFieldOrPropertyWithValue("status", Response.Status.CONFLICT)
				.hasFieldOrPropertyWithValue("body",
						"Der Kurs kann nicht entfernt werden, da ihm auch Schüler anderer Klassen oder frühere Lernabschnitte aus anderen Klassen zugeordnet sind.");
		assertStatus(ID_ABSCHNITT, request, false, Response.Status.CONFLICT);
		verify(kurseRepository, never()).delete(kurs);

		when(leistungsdatenRepository.findListByKurs(ID_KURS)).thenReturn(List.of(k1, k2));
		assertThat(service.delete(ID_ABSCHNITT, request, false).istKursEntfernt).isTrue();
	}

	@ParameterizedTest
	@DisplayName("Kursunterricht: Ein früherer Lernabschnitt eines Schülers sperrt das Entfernen nur, wenn er aus einer anderen Klasse stammt")
	@CsvSource({ "true", "false" })
	void kursFruehererLernabschnitt(final boolean istKlassenwechsel) {
		final var la = createLernabschnitt(1001L, 1L, ID_KLASSE);
		final var laFrueher = createLernabschnitt(1011L, 1L, istKlassenwechsel ? ID_KLASSE_KURS : ID_KLASSE);
		laFrueher.WechselNr = 1;
		final var ldFrueher = createLeistung(21L, 1011L, ID_FACH, ID_LEHRER);
		ldFrueher.Kurs_ID = ID_KURS;
		when(lernabschnittRepository.findListByIds(anyCollection())).thenReturn(List.of(la, laFrueher));
		when(leistungsdatenRepository.findListByKurs(ID_KURS)).thenReturn(List.of(k1, ldFrueher));
		final var request = kurs(ID_LEHRER);
		request.idKlasse = ID_KLASSE;
		if (istKlassenwechsel) {
			assertStatus(ID_ABSCHNITT, request, true, Response.Status.CONFLICT);
			assertStatus(ID_ABSCHNITT, request, false, Response.Status.CONFLICT);
			verify(leistungsdatenRepository, never()).delete(anyCollection());
			verify(kurseRepository, never()).delete(kurs);
		} else {
			assertThat(service.delete(ID_ABSCHNITT, request, false).idsLeistungsdaten).containsExactlyInAnyOrder(11L, 21L);
			verify(kurseRepository).delete(kurs);
		}
	}

}
