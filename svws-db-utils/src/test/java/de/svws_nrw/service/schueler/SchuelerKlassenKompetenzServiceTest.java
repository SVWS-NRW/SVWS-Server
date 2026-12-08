package de.svws_nrw.service.schueler;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für den {@link SchuelerKlassenKompetenzService}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Der SchuelerKlassenKompetenzService")
class SchuelerKlassenKompetenzServiceTest {

	private static final long ID_SCHUELER = 123L;
	private static final long ID_SCHUELER_2 = 124L;
	private static final long ID_SCHUELER_OHNE_LERNABSCHNITT = 456L;
	private static final long ID_KLASSE = 42L;
	private static final long ID_KLASSE_2 = 43L;

	@Mock
	private SchuelerLernabschnittRepository lernabschnittRepository;

	@Mock
	private BenutzerKompetenzService benutzerKompetenzService;

	private SchuelerKlassenKompetenzService service;

	@BeforeEach
	void setUp() {
		service = new SchuelerKlassenKompetenzService(lernabschnittRepository, benutzerKompetenzService);
	}

	private void givenLernabschnitt(final long idSchueler, final Long idKlasse) {
		final var lernabschnitt = createLernabschnitt(idSchueler, idKlasse);
		when(lernabschnittRepository.findAktuellBySchuelerID(idSchueler)).thenReturn(Optional.of(lernabschnitt));
	}

	private static DTOSchuelerLernabschnittsdaten createLernabschnitt(final long idSchueler, final Long idKlasse) {
		final var lernabschnitt = new DTOSchuelerLernabschnittsdaten(1L, idSchueler, 7L, false, false, 1L);
		lernabschnitt.Klassen_ID = idKlasse;
		return lernabschnitt;
	}

	@Test
	@DisplayName("validateKompetenzLeistungsdatenAendern | prüft die Klasse des aktuellen Lernabschnitts")
	void validateKompetenz_einSchueler() {
		givenLernabschnitt(ID_SCHUELER, ID_KLASSE);

		service.validateKompetenzLeistungsdatenAendern(ID_SCHUELER);

		verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE);
	}

	@Test
	@DisplayName("validateKompetenzLeistungsdatenAendern | prüft ohne Klasse, wenn der Schüler keinen aktuellen Lernabschnitt hat")
	void validateKompetenz_ohneLernabschnitt() {
		when(lernabschnittRepository.findAktuellBySchuelerID(ID_SCHUELER_OHNE_LERNABSCHNITT)).thenReturn(Optional.empty());

		service.validateKompetenzLeistungsdatenAendern(ID_SCHUELER_OHNE_LERNABSCHNITT);

		verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen((Long) null);
	}

	@Test
	@DisplayName("validateKompetenzLeistungsdatenAendern | reicht die Ablehnung der Kompetenzprüfung weiter")
	void validateKompetenz_ohneKompetenz() {
		givenLernabschnitt(ID_SCHUELER, ID_KLASSE);
		doThrow(new ApiOperationException(Status.FORBIDDEN, "keine Kompetenz"))
				.when(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE);

		assertThatThrownBy(() -> service.validateKompetenzLeistungsdatenAendern(ID_SCHUELER))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.FORBIDDEN);
	}

	@Test
	@DisplayName("validateKompetenzLeistungsdatenAendern | prüft die Klassen mehrerer Schüler, je Schüler einmal und mit einer Abfrage")
	void validateKompetenzLeistungsdatenAendern_multipleSchueler_checksKlassenWithSingleQuery() {
		final var idsSchueler = List.of(ID_SCHUELER, ID_SCHUELER_2, ID_SCHUELER, ID_SCHUELER_OHNE_LERNABSCHNITT);
		final var lernabschnitte = Map.of(
				ID_SCHUELER, createLernabschnitt(ID_SCHUELER, ID_KLASSE),
				ID_SCHUELER_2, createLernabschnitt(ID_SCHUELER_2, ID_KLASSE_2));
		when(lernabschnittRepository.getMapAktuelleBySchuelerIDs(idsSchueler)).thenReturn(lernabschnitte);

		service.validateKompetenzLeistungsdatenAendern(idsSchueler);

		verify(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(ID_KLASSE, ID_KLASSE_2, null);
		verify(lernabschnittRepository, never()).findAktuellBySchuelerID(anyLong());
	}

}
