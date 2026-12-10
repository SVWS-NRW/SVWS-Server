package de.svws_nrw.service.lehrer.unterrichtsdaten;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import de.svws_nrw.asd.data.schueler.SchuelerLeistungsdaten;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtCreateRequest;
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
import de.svws_nrw.service.schueler.leistungsdaten.SchuelerLeistungsdatenCreateRequest;
import de.svws_nrw.service.schueler.leistungsdaten.SchuelerLeistungsdatenService;
import jakarta.ws.rs.core.Response;

/**
 * Testet den {@link LehrerUnterrichtCreateService}.
 *
 * Szenario im Abschnitt 3: Schüler 1 hat Fach 100 bereits ohne Kurs, Schüler 2 hat Fach 100 nur im Kurs 30, Schüler 3
 * hat keine Leistungsdaten und Schüler 4 hat keinen Lernabschnitt mit Wechselnummer 0.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Teste den LehrerUnterrichtCreateService")
class LehrerUnterrichtCreateServiceTest {

	private static final long ID_ABSCHNITT = 3L;
	private static final long ID_LEHRER = 5L;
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
	private SchuelerLeistungsdatenService leistungsdatenService;

	private LehrerUnterrichtCreateService service;

	@BeforeEach
	void setUp() {
		service = new LehrerUnterrichtCreateService(schuljahresabschnitteRepository, lehrerRepository, lernabschnittRepository, leistungsdatenRepository,
				kurseRepository, leistungsdatenService);
		when(schuljahresabschnitteRepository.findById(ID_ABSCHNITT)).thenReturn(Optional.of(new DTOSchuljahresabschnitte(ID_ABSCHNITT, 2025, 1)));
		when(lehrerRepository.existsByIds(anyCollection())).thenReturn(Set.of(ID_LEHRER));
		final var kurs = new DTOKurs(ID_KURS, ID_ABSCHNITT, "D-GK1", ID_FACH);
		when(kurseRepository.findById(ID_KURS)).thenReturn(Optional.of(kurs));
		final Map<Long, DTOSchuelerLernabschnittsdaten> lernabschnitte = new HashMap<>();
		for (final long idSchueler : List.of(1L, 2L, 3L, 5L)) {
			lernabschnitte.put(1000 + idSchueler, new DTOSchuelerLernabschnittsdaten(1000 + idSchueler, idSchueler, ID_ABSCHNITT, false, false, 1L));
		}
		when(lernabschnittRepository.getMapByLernabschnittIDAndSchuljahreabschnitt(anyCollection(), anyLong())).thenReturn(lernabschnitte);
		final var vorhandenOhneKurs = new DTOSchuelerLeistungsdaten(1L, 1001L, ID_FACH);
		final var vorhandenImKurs = new DTOSchuelerLeistungsdaten(2L, 1002L, ID_FACH);
		vorhandenImKurs.Kurs_ID = ID_KURS;
		final var vorhandenImAnderenKurs = new DTOSchuelerLeistungsdaten(5L, 1005L, ID_FACH);
		vorhandenImAnderenKurs.Kurs_ID = ID_KURS + 1;
		when(leistungsdatenRepository.findListByLernabschnitt(anyCollection())).thenReturn(List.of(vorhandenOhneKurs, vorhandenImKurs, vorhandenImAnderenKurs));
		when(leistungsdatenService.createMultiple(anyList())).thenAnswer(invocation -> {
			final List<SchuelerLeistungsdatenCreateRequest> requests = invocation.getArgument(0);
			return requests.stream().map(r -> {
				final var ld = new SchuelerLeistungsdaten();
				ld.lernabschnittID = r.lernabschnittID;
				return ld;
			}).toList();
		});
	}

	private static LehrerUnterrichtCreateRequest klassenunterricht() {
		final var daten = new LehrerUnterrichtCreateRequest();
		daten.idLehrer = ID_LEHRER;
		daten.idFach = ID_FACH;
		daten.kursart = "PUK";
		daten.wochenstunden = 3;
		daten.idsSchueler.addAll(List.of(4L, 3L, 2L, 1L, 3L, 5L));
		return daten;
	}

	private static LehrerUnterrichtCreateRequest kursunterricht() {
		final var daten = klassenunterricht();
		daten.idKurs = ID_KURS;
		daten.idFach = -1;
		daten.kursart = null;
		return daten;
	}

	@SuppressWarnings("unchecked")
	private List<SchuelerLeistungsdatenCreateRequest> captureRequests() {
		final ArgumentCaptor<List<SchuelerLeistungsdatenCreateRequest>> captor = ArgumentCaptor.forClass(List.class);
		verify(leistungsdatenService).createMultiple(captor.capture());
		return captor.getValue();
	}

	private static void assertApiException(final Runnable aufruf, final Response.Status status) {
		assertThatThrownBy(aufruf::run)
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", status);
	}

	@Test
	@DisplayName("Klassenunterricht: Schüler mit dem Fach ohne Kurs, mit dem Fach in einem Kurs und ohne Lernabschnitt werden übersprungen")
	void klassenunterrichtPruefen() {
		final var ergebnis = service.create(ID_ABSCHNITT, klassenunterricht(), true);

		assertThat(ergebnis.idsSchuelerAnzulegen).containsExactly(3L);
		assertThat(ergebnis.idsSchuelerVorhanden).containsExactly(1L);
		assertThat(ergebnis.idsSchuelerFachBelegt).containsExactly(2L, 5L);
		assertThat(ergebnis.idsSchuelerOhneLernabschnitt).containsExactly(4L);
		assertThat(ergebnis.leistungsdaten).isEmpty();
		verify(leistungsdatenService, never()).createMultiple(anyList());
	}

	@Test
	@DisplayName("Klassenunterricht: legt die Leistungsdaten mit Fach, Kursart, Fachlehrer und Wochenstunden in einer Anfrage an")
	void klassenunterrichtAnlegen() {
		final var ergebnis = service.create(ID_ABSCHNITT, klassenunterricht(), false);

		final var requests = captureRequests();
		assertThat(requests).extracting(r -> r.lernabschnittID).containsExactly(1003L);
		assertThat(requests.get(0))
				.hasFieldOrPropertyWithValue("fachID", ID_FACH)
				.hasFieldOrPropertyWithValue("kursID", null)
				.hasFieldOrPropertyWithValue("kursart", "PUK")
				.hasFieldOrPropertyWithValue("lehrerID", ID_LEHRER)
				.hasFieldOrPropertyWithValue("wochenstunden", 3);
		assertThat(ergebnis.leistungsdaten).extracting(ld -> ld.lernabschnittID).containsExactly(1003L);
	}

	@Test
	@DisplayName("Kursunterricht: Schüler im Kurs und Schüler mit dem Fach ohne Kurs oder in einem anderen Kurs werden übersprungen, das Fach kommt aus dem Kurs")
	void kursunterrichtAnlegen() {
		final var ergebnis = service.create(ID_ABSCHNITT, kursunterricht(), false);

		assertThat(ergebnis.idsSchuelerAnzulegen).containsExactly(3L);
		assertThat(ergebnis.idsSchuelerVorhanden).containsExactly(2L);
		assertThat(ergebnis.idsSchuelerFachBelegt).containsExactly(1L, 5L);
		final var requests = captureRequests();
		assertThat(requests).extracting(r -> r.lernabschnittID).containsExactly(1003L);
		assertThat(requests.get(0))
				.hasFieldOrPropertyWithValue("fachID", ID_FACH)
				.hasFieldOrPropertyWithValue("kursID", ID_KURS)
				.hasFieldOrPropertyWithValue("lehrerID", null);
	}

	@Test
	@DisplayName("Ohne anzulegende Schüler wird nichts angelegt")
	void nichtsAnzulegen() {
		final var daten = klassenunterricht();
		daten.idsSchueler.clear();
		daten.idsSchueler.addAll(List.of(1L, 4L));

		final var ergebnis = service.create(ID_ABSCHNITT, daten, false);

		assertThat(ergebnis.idsSchuelerAnzulegen).isEmpty();
		verify(leistungsdatenService, never()).createMultiple(anyList());
	}

	@Test
	@DisplayName("Unbekannter Schuljahresabschnitt - NOT_FOUND")
	void abschnittUnbekannt() {
		assertApiException(() -> service.create(99L, klassenunterricht(), false), Response.Status.NOT_FOUND);
		verify(leistungsdatenService, never()).createMultiple(anyList());
	}

	@Test
	@DisplayName("Unbekannte Lehrkraft - NOT_FOUND")
	void lehrerUnbekannt() {
		when(lehrerRepository.existsByIds(anyCollection())).thenReturn(Set.of());
		assertApiException(() -> service.create(ID_ABSCHNITT, klassenunterricht(), false), Response.Status.NOT_FOUND);
	}

	@Test
	@DisplayName("Unbekannter Kurs - NOT_FOUND")
	void kursUnbekannt() {
		final var daten = kursunterricht();
		daten.idKurs = 99L;
		when(kurseRepository.findById(99L)).thenReturn(Optional.empty());
		assertApiException(() -> service.create(ID_ABSCHNITT, daten, false), Response.Status.NOT_FOUND);
	}

	@Test
	@DisplayName("Kurs aus einem anderen Schuljahresabschnitt - BAD_REQUEST")
	void kursAndererAbschnitt() {
		when(kurseRepository.findById(ID_KURS)).thenReturn(Optional.of(new DTOKurs(ID_KURS, 4L, "D-GK1", ID_FACH)));
		assertApiException(() -> service.create(ID_ABSCHNITT, kursunterricht(), false), Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("Ungültige Anfragen - BAD_REQUEST: keine Daten, keine Schülerliste, kein Fach ohne Kurs, negative Wochenstunden")
	void ungueltig() {
		assertApiException(() -> service.create(ID_ABSCHNITT, null, false), Response.Status.BAD_REQUEST);
		final var ohneListe = klassenunterricht();
		ohneListe.idsSchueler = null;
		assertApiException(() -> service.create(ID_ABSCHNITT, ohneListe, false), Response.Status.BAD_REQUEST);
		final var ohneFach = klassenunterricht();
		ohneFach.idFach = -1;
		assertApiException(() -> service.create(ID_ABSCHNITT, ohneFach, false), Response.Status.BAD_REQUEST);
		final var negativ = klassenunterricht();
		negativ.wochenstunden = -1;
		assertApiException(() -> service.create(ID_ABSCHNITT, negativ, false), Response.Status.BAD_REQUEST);
		verify(leistungsdatenService, never()).createMultiple(anyList());
	}

}
