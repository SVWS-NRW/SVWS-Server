package de.svws_nrw.service.klassen.unterrichtsdaten;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import de.svws_nrw.asd.data.kurse.KursDaten;
import de.svws_nrw.asd.types.Geschlecht;
import de.svws_nrw.core.data.klassen.KlassenUnterrichtsdaten;
import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassen;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.klassen.KlassenRepository;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.service.kurse.KursService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Testet den {@link KlassenUnterrichtsdatenService}.
 *
 * Szenario: Klasse 12 im Abschnitt 3 mit den Schülern 1 und 2 (Lernabschnitte 1001 und 1002). Schüler 1 hat Fach 100 im Klassenverband
 * bei Lehrkraft 5 mit Zusatzkraft 7, Schüler 2 dasselbe Fach im Kurs 30 und Fach 101 ohne Lehrkraft.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Teste den KlassenUnterrichtsdatenService")
class KlassenUnterrichtsdatenServiceTest {

	private static final long ID_KLASSE = 12L;
	private static final long ID_ABSCHNITT = 3L;
	private static final long ID_KURS = 30L;

	@Mock
	private KlassenRepository klassenRepository;

	@Mock
	private SchuelerRepository schuelerRepository;

	@Mock
	private SchuelerLernabschnittRepository lernabschnittRepository;

	@Mock
	private SchuelerLeistungsdatenRepository leistungsdatenRepository;

	@Mock
	private KursService kursService;

	private KlassenUnterrichtsdatenService service;

	@BeforeEach
	void setUp() {
		service = new KlassenUnterrichtsdatenService(klassenRepository, schuelerRepository, lernabschnittRepository, leistungsdatenRepository, kursService);
		when(klassenRepository.findById(ID_KLASSE)).thenReturn(Optional.of(new DTOKlassen(ID_KLASSE, ID_ABSCHNITT, "05A", false, false)));
		when(lernabschnittRepository.findListAktuellNichtGeloeschtByKlassen(List.of(ID_KLASSE), ID_ABSCHNITT)).thenReturn(List.of(
				new DTOSchuelerLernabschnittsdaten(1002L, 2L, ID_ABSCHNITT, false, false, 1L),
				new DTOSchuelerLernabschnittsdaten(1001L, 1L, ID_ABSCHNITT, false, false, 1L)));
		final var schueler = List.of(createSchueler(2L), createSchueler(1L));
		when(schuelerRepository.findListByIds(anyCollection())).thenReturn(schueler);
		final var klassenunterricht = new DTOSchuelerLeistungsdaten(1L, 1001L, 100L);
		klassenunterricht.Kursart = "GKM";
		klassenunterricht.KursartAllg = "GK";
		klassenunterricht.Fachlehrer_ID = 5L;
		klassenunterricht.Wochenstunden = 4;
		klassenunterricht.Zusatzkraft_ID = 7L;
		klassenunterricht.WochenstdZusatzkraft = 1;
		klassenunterricht.VorherAbgeschl = true;
		klassenunterricht.Gewichtung = 2;
		klassenunterricht.NotenKrz = "2";
		final var kursunterricht = new DTOSchuelerLeistungsdaten(2L, 1002L, 100L);
		kursunterricht.Kurs_ID = ID_KURS;
		final var ohneLehrkraft = new DTOSchuelerLeistungsdaten(3L, 1002L, 101L);
		when(leistungsdatenRepository.findListByLernabschnitt(Set.of(1001L, 1002L))).thenReturn(List.of(ohneLehrkraft, kursunterricht, klassenunterricht));
		final var kurs = new KursDaten();
		kurs.id = ID_KURS;
		when(kursService.getListByIds(Set.of(ID_KURS), true)).thenReturn(List.of(kurs));
	}

	private static DTOSchueler createSchueler(final long id) {
		final var schueler = new DTOSchueler(id, "guid-%d".formatted(id), 2, false);
		schueler.Geschlecht = Geschlecht.W;
		return schueler;
	}

	@Test
	@DisplayName("Die Schüler, ihre Leistungsdaten und deren Kurse werden sortiert zurückgegeben")
	void getByIdKlasse() {
		final KlassenUnterrichtsdaten daten = service.getByIdKlasse(ID_KLASSE);

		assertThat(daten.idKlasse).isEqualTo(ID_KLASSE);
		assertThat(daten.idSchuljahresabschnitt).isEqualTo(ID_ABSCHNITT);
		assertThat(daten.schueler).extracting(s -> s.id).containsExactly(1L, 2L);
		assertThat(daten.kurse).extracting(k -> k.id).containsExactly(ID_KURS);
		assertThat(daten.leistungsdaten).extracting(ld -> ld.id).containsExactly(1L, 2L, 3L);
		assertThat(daten.leistungsdaten).extracting(ld -> ld.idSchueler).containsExactly(1L, 2L, 2L);
	}

	@Test
	@DisplayName("Die Angaben zum Unterricht werden mit spezieller und allgemeiner Kursart übernommen")
	void mapping() {
		final var leistungsdaten = service.getByIdKlasse(ID_KLASSE).leistungsdaten;

		final var klassenunterricht = leistungsdaten.get(0);
		assertThat(klassenunterricht.idFach).isEqualTo(100L);
		assertThat(klassenunterricht.idKurs).isNull();
		assertThat(klassenunterricht.kursart).isEqualTo("GKM");
		assertThat(klassenunterricht.kursartAllg).isEqualTo("GK");
		assertThat(klassenunterricht.idLehrer).isEqualTo(5L);
		assertThat(klassenunterricht.wochenstunden).isEqualTo(4);
		assertThat(klassenunterricht.idZusatzkraft).isEqualTo(7L);
		assertThat(klassenunterricht.wochenstundenZusatzkraft).isEqualTo(1);
		assertThat(klassenunterricht.istEpochal).isTrue();
		assertThat(klassenunterricht.gewichtungAllgemeinbildend).isEqualTo(2);
		final var ohneLehrkraft = leistungsdaten.get(2);
		assertThat(ohneLehrkraft.idLehrer).isNull();
		assertThat(ohneLehrkraft.wochenstunden).isZero();
		assertThat(ohneLehrkraft.istEpochal).isFalse();
		assertThat(ohneLehrkraft.gewichtungAllgemeinbildend).isEqualTo(1);
	}

	@Test
	@DisplayName("Alle Daten werden mit je einer Abfrage gelesen")
	void constantNumberOfQueries() {
		service.getByIdKlasse(ID_KLASSE);

		verify(schuelerRepository).findListByIds(anyCollection());
		verify(leistungsdatenRepository).findListByLernabschnitt(anyCollection());
		verify(kursService).getListByIds(Set.of(ID_KURS), true);
		verifyNoMoreInteractions(schuelerRepository, leistungsdatenRepository, kursService);
	}

	@Test
	@DisplayName("Eine Klasse ohne Schüler hat keinen Unterricht")
	void withoutSchueler() {
		when(lernabschnittRepository.findListAktuellNichtGeloeschtByKlassen(List.of(ID_KLASSE), ID_ABSCHNITT)).thenReturn(List.of());

		final KlassenUnterrichtsdaten daten = service.getByIdKlasse(ID_KLASSE);

		assertThat(daten.schueler).isEmpty();
		assertThat(daten.leistungsdaten).isEmpty();
		assertThat(daten.kurse).isEmpty();
		verifyNoInteractions(schuelerRepository, leistungsdatenRepository, kursService);
	}

	@Test
	@DisplayName("Eine unbekannte Klasse führt zu NOT_FOUND")
	void notFound() {
		assertThatThrownBy(() -> service.getByIdKlasse(99L))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.NOT_FOUND);
	}

}
