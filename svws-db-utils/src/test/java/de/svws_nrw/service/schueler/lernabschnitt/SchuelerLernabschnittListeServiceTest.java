package de.svws_nrw.service.schueler.lernabschnitt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassen;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schueler.lernabschnittsdaten.SchuelerLernabschnittListeEintragMapper;
import de.svws_nrw.repo.klassen.KlassenRepository;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für den {@link SchuelerLernabschnittListeService}.
 */
@ExtendWith(MockitoExtension.class)
class SchuelerLernabschnittListeServiceTest {

	private static final long ID_SCHUELER = 123L;
	private static final long ID_KLASSE = 40L;
	private static final long ID_ABSCHNITT_2023_1 = 1L;
	private static final long ID_ABSCHNITT_2023_2 = 2L;
	private static final long ID_ABSCHNITT_2024_1 = 3L;

	@Mock
	private SchuelerRepository schuelerRepository;

	@Mock
	private SchuelerLernabschnittRepository lernabschnittRepository;

	@Mock
	private KlassenRepository klassenRepository;

	@Mock
	private SchuljahresabschnitteRepository schuljahresabschnitteRepository;

	private SchuelerLernabschnittListeService service;

	@BeforeEach
	void setUp() {
		service = new SchuelerLernabschnittListeService(schuelerRepository, lernabschnittRepository, klassenRepository,
				schuljahresabschnitteRepository, SchuelerLernabschnittListeEintragMapper.INSTANCE);
	}

	private static DTOSchuelerLernabschnittsdaten lernabschnitt(final long id, final long idSchuljahresabschnitt, final int wechselNr,
			final Long idKlasse) {
		final var lernabschnitt = new DTOSchuelerLernabschnittsdaten(id, ID_SCHUELER, idSchuljahresabschnitt, false, false, 0L);
		lernabschnitt.WechselNr = wechselNr;
		lernabschnitt.Klassen_ID = idKlasse;
		return lernabschnitt;
	}

	private static Map<Long, DTOSchuljahresabschnitte> schuljahresabschnitte() {
		return Map.of(
				ID_ABSCHNITT_2023_1, new DTOSchuljahresabschnitte(ID_ABSCHNITT_2023_1, 2023, 1),
				ID_ABSCHNITT_2023_2, new DTOSchuljahresabschnitte(ID_ABSCHNITT_2023_2, 2023, 2),
				ID_ABSCHNITT_2024_1, new DTOSchuljahresabschnitte(ID_ABSCHNITT_2024_1, 2024, 1));
	}

	private static DTOKlassen klasse() {
		final var klasse = new DTOKlassen(ID_KLASSE, ID_ABSCHNITT_2024_1, "7a", false, false);
		klasse.ASDKlasse = "07A";
		return klasse;
	}

	@Test
	@DisplayName("getListByIdSchueler | Sortiert nach Schuljahr, Abschnitt und Wechsel-Nr., der aktuelle Lernabschnitt steht zuletzt")
	void getListByIdSchueler_sortierung() {
		when(schuelerRepository.existsById(ID_SCHUELER)).thenReturn(true);
		when(lernabschnittRepository.findListBySchuelerIDs(List.of(ID_SCHUELER))).thenReturn(List.of(
				lernabschnitt(1L, ID_ABSCHNITT_2024_1, 0, ID_KLASSE),
				lernabschnitt(2L, ID_ABSCHNITT_2023_2, 0, null),
				lernabschnitt(3L, ID_ABSCHNITT_2023_1, 0, null),
				lernabschnitt(4L, ID_ABSCHNITT_2024_1, 2, ID_KLASSE),
				lernabschnitt(5L, ID_ABSCHNITT_2024_1, 1, ID_KLASSE)));
		when(klassenRepository.findMapByIds(List.of(ID_KLASSE))).thenReturn(Map.of(ID_KLASSE, klasse()));
		when(schuljahresabschnitteRepository.findMapByIds(List.of(ID_ABSCHNITT_2024_1, ID_ABSCHNITT_2023_2, ID_ABSCHNITT_2023_1)))
				.thenReturn(schuljahresabschnitte());

		final var result = service.getListByIdSchueler(ID_SCHUELER);

		assertThat(result)
				.extracting(e -> e.id)
				.containsExactly(3L, 2L, 5L, 4L, 1L);
	}

	@Test
	@DisplayName("getListByIdSchueler | Mehrere aktuelle Lernabschnitte im selben Abschnitt werden vertragskonform sortiert")
	void getListByIdSchueler_mehrereAktuelleLernabschnitteImAbschnitt() {
		when(schuelerRepository.existsById(ID_SCHUELER)).thenReturn(true);
		when(lernabschnittRepository.findListBySchuelerIDs(List.of(ID_SCHUELER))).thenReturn(List.of(
				lernabschnitt(1L, ID_ABSCHNITT_2024_1, 0, null),
				lernabschnitt(2L, ID_ABSCHNITT_2024_1, 0, null),
				lernabschnitt(3L, ID_ABSCHNITT_2024_1, 1, null)));
		when(klassenRepository.findMapByIds(List.of())).thenReturn(Map.of());
		when(schuljahresabschnitteRepository.findMapByIds(List.of(ID_ABSCHNITT_2024_1))).thenReturn(schuljahresabschnitte());

		final var result = service.getListByIdSchueler(ID_SCHUELER);

		assertThat(result)
				.extracting(e -> e.id)
				.containsExactly(3L, 1L, 2L);
	}

	@Test
	@DisplayName("getListByIdSchueler | Ergänzt Klasse und Schuljahresabschnitt, ohne Klasse bleiben die Klassenbezeichnungen leer")
	void getListByIdSchueler_ergaenztKlasseUndAbschnitt() {
		when(schuelerRepository.existsById(ID_SCHUELER)).thenReturn(true);
		when(lernabschnittRepository.findListBySchuelerIDs(List.of(ID_SCHUELER))).thenReturn(List.of(
				lernabschnitt(1L, ID_ABSCHNITT_2023_1, 0, null),
				lernabschnitt(2L, ID_ABSCHNITT_2024_1, 0, ID_KLASSE)));
		when(klassenRepository.findMapByIds(List.of(ID_KLASSE))).thenReturn(Map.of(ID_KLASSE, klasse()));
		when(schuljahresabschnitteRepository.findMapByIds(anyCollection())).thenReturn(schuljahresabschnitte());

		final var result = service.getListByIdSchueler(ID_SCHUELER);

		assertThat(result)
				.satisfiesExactly(
						ohneKlasse -> assertThat(ohneKlasse)
								.hasFieldOrPropertyWithValue("schuljahr", 2023)
								.hasFieldOrPropertyWithValue("abschnitt", 1)
								.hasFieldOrPropertyWithValue("klasse", "")
								.hasFieldOrPropertyWithValue("klasseStatistik", ""),
						mitKlasse -> assertThat(mitKlasse)
								.hasFieldOrPropertyWithValue("schuljahr", 2024)
								.hasFieldOrPropertyWithValue("abschnitt", 1)
								.hasFieldOrPropertyWithValue("klasse", "7a")
								.hasFieldOrPropertyWithValue("klasseStatistik", "07A"));
	}

	@Test
	@DisplayName("getListByIdSchueler | Unbekannte Klasse führt nicht zu einem Fehler")
	void getListByIdSchueler_klasseNichtGefunden() {
		when(schuelerRepository.existsById(ID_SCHUELER)).thenReturn(true);
		when(lernabschnittRepository.findListBySchuelerIDs(List.of(ID_SCHUELER)))
				.thenReturn(List.of(lernabschnitt(1L, ID_ABSCHNITT_2024_1, 0, ID_KLASSE)));
		when(klassenRepository.findMapByIds(List.of(ID_KLASSE))).thenReturn(Map.of());
		when(schuljahresabschnitteRepository.findMapByIds(anyCollection())).thenReturn(schuljahresabschnitte());

		final var result = service.getListByIdSchueler(ID_SCHUELER);

		assertThat(result)
				.singleElement()
				.hasFieldOrPropertyWithValue("klassenID", ID_KLASSE)
				.hasFieldOrPropertyWithValue("klasse", "");
	}

	@Test
	@DisplayName("getListByIdSchueler | Ohne Lernabschnitte wird eine leere Liste geliefert")
	void getListByIdSchueler_leer() {
		when(schuelerRepository.existsById(ID_SCHUELER)).thenReturn(true);
		when(lernabschnittRepository.findListBySchuelerIDs(List.of(ID_SCHUELER))).thenReturn(List.of());
		when(klassenRepository.findMapByIds(List.of())).thenReturn(Map.of());
		when(schuljahresabschnitteRepository.findMapByIds(List.of())).thenReturn(Map.of());

		final var result = service.getListByIdSchueler(ID_SCHUELER);

		assertThat(result).isEmpty();
	}

	@Test
	@DisplayName("getListByIdSchueler | Unbekannter Schüler führt zu NOT_FOUND")
	void getListByIdSchueler_schuelerNichtGefunden() {
		when(schuelerRepository.existsById(ID_SCHUELER)).thenReturn(false);

		assertThatThrownBy(() -> service.getListByIdSchueler(ID_SCHUELER))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.NOT_FOUND)
				.hasMessage("Ein Schüler mit der ID 123 wurde nicht gefunden.");

		verifyNoInteractions(lernabschnittRepository, klassenRepository, schuljahresabschnitteRepository);
	}

	@Test
	@DisplayName("getListByIdSchueler | Fehlender Schuljahresabschnitt führt zu INTERNAL_SERVER_ERROR")
	void getListByIdSchueler_schuljahresabschnittNichtGefunden() {
		when(schuelerRepository.existsById(ID_SCHUELER)).thenReturn(true);
		when(lernabschnittRepository.findListBySchuelerIDs(List.of(ID_SCHUELER)))
				.thenReturn(List.of(lernabschnitt(7L, 99L, 0, null)));
		when(klassenRepository.findMapByIds(List.of())).thenReturn(Map.of());
		when(schuljahresabschnitteRepository.findMapByIds(List.of(99L))).thenReturn(Map.of());

		assertThatThrownBy(() -> service.getListByIdSchueler(ID_SCHUELER))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.INTERNAL_SERVER_ERROR)
				.hasMessage("Zum Lernabschnitt mit der ID 7 wurde kein Schuljahresabschnitt gefunden.");
	}

}
