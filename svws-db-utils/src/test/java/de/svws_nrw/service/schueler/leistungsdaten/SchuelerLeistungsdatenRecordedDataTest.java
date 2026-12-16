package de.svws_nrw.service.schueler.leistungsdaten;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;

/**
 * Testet die Prüfung, ob in Leistungsdaten bereits Daten erfasst sind.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Teste SchuelerLeistungsdatenRecordedData")
class SchuelerLeistungsdatenRecordedDataTest {

	@Mock
	private SchuelerLeistungsdatenRepository repository;

	private SchuelerLeistungsdatenRecordedData recordedData;

	@BeforeEach
	void setUp() {
		recordedData = new SchuelerLeistungsdatenRecordedData(repository);
	}

	private static DTOSchuelerLeistungsdaten leistung(final long id, final Consumer<DTOSchuelerLeistungsdaten> init) {
		final var ld = new DTOSchuelerLeistungsdaten(id, 100L + id, 1L);
		init.accept(ld);
		return ld;
	}

	@ParameterizedTest
	@ValueSource(strings = { "note", "quartal", "abschlussBA", "bemerkung", "warnung", "warndatum", "fehlstunden", "unentschuldigt" })
	@DisplayName("Erfasste Daten: Note, Quartalsnote, Note des Berufsabschlusses, Bemerkung, Mahnung, Mahndatum und Fehlstunden zählen")
	void erfasst(final String art) {
		final var ld = leistung(1L, l -> {
			switch (art) {
				case "note" -> l.NotenKrz = "2";
				case "quartal" -> l.NotenKrzQuartal = "3";
				case "abschlussBA" -> l.NoteAbschlussBA = "1";
				case "bemerkung" -> l.Lernentw = "Arbeitet mit.";
				case "warnung" -> l.Warnung = true;
				case "warndatum" -> l.Warndatum = "2025-11-20";
				case "fehlstunden" -> l.FehlStd = 4;
				default -> l.uFehlStd = 1;
			}
		});

		assertThat(recordedData.getIdsWithRecordedData(List.of(ld, leistung(2L, l -> { })))).containsExactly(1L);
	}

	@Test
	@DisplayName("Erfasste Daten: Benotete Teilleistungen zählen, die Abfrage erfolgt einmal für alle Leistungsdaten")
	void teilleistungen() {
		when(repository.findIdsWithTeilleistungsnoten(anyCollection())).thenReturn(List.of(2L));

		assertThat(recordedData.getIdsWithRecordedData(List.of(leistung(1L, l -> { }), leistung(2L, l -> { })))).containsExactly(2L);
		verify(repository, times(1)).findIdsWithTeilleistungsnoten(List.of(1L, 2L));
	}

	@Test
	@DisplayName("Keine Daten: Leere Texte, fehlende Mahnung und Fehlstunden mit 0 zählen nicht")
	void leer() {
		final var ld = leistung(1L, l -> {
			l.NotenKrz = "";
			l.NotenKrzQuartal = " ";
			l.Lernentw = " ";
			l.Warnung = false;
			l.Warndatum = "";
			l.FehlStd = 0;
			l.uFehlStd = null;
		});

		assertThat(recordedData.getIdsWithRecordedData(List.of(ld))).isEmpty();
	}

	@Test
	@DisplayName("Ohne Leistungsdaten erfolgt keine Abfrage")
	void ohneLeistungsdaten() {
		assertThat(recordedData.getIdsWithRecordedData(List.of())).isEmpty();
		verify(repository, never()).findIdsWithTeilleistungsnoten(anyCollection());
	}

}
