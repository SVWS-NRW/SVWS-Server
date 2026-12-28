package de.svws_nrw.service.lehrer.unterrichtsdaten;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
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

import de.svws_nrw.asd.data.klassen.KlassenDaten;
import de.svws_nrw.asd.data.kurse.KursDaten;
import de.svws_nrw.asd.data.schueler.Schueler;
import de.svws_nrw.asd.data.schueler.SchuelerLeistungsdaten;
import de.svws_nrw.asd.data.schule.Schulleitung;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtsdaten;
import de.svws_nrw.core.data.schueler.SchuelerLernabschnittListeEintrag;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassen;
import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassenLeitung;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKurs;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKursLehrer;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOAbteilungen;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schueler.leistungsdaten.SchuelerLeistungsdatenMapper;
import de.svws_nrw.mapper.schueler.lernabschnittsdaten.SchuelerLernabschnittListeEintragMapper;
import de.svws_nrw.repo.klassen.KlassenRepository;
import de.svws_nrw.repo.klassen.KlassenleitungenRepository;
import de.svws_nrw.repo.kurse.KurseRepository;
import de.svws_nrw.repo.kurse.KurslehrerRepository;
import de.svws_nrw.repo.lehrer.LehrerRepository;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.repo.schule.kataloge.abteilung.AbteilungenRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import de.svws_nrw.service.klassen.KlassenService;
import de.svws_nrw.service.kurse.KursService;
import de.svws_nrw.service.schule.schulleitung.SchulleitungService;
import jakarta.ws.rs.core.Response;

/**
 * Tests für den {@link LehrerUnterrichtsdatenService}.
 *
 * Szenario im Schuljahresabschnitt 3 (Schuljahr 2025) für die Lehrkraft 5:
 * <ul>
 *   <li>Klasse 20 mit den Schülern 1, 2 und 3. Lehrkraft 5 unterrichtet Fach 100 ohne Kurs bei den Schülern 1 und 2,
 *       Schüler 3 hat Fach 100 bei Lehrkraft 7. Schüler 1 hat außerdem Fach 200 bei Lehrkraft 7 (nicht relevant).</li>
 *   <li>Klasse 21 mit Klassenleitung durch Lehrkraft 5, ohne Unterricht.</li>
 *   <li>Kurs 30 mit Kursleitung Lehrkraft 5 (Schüler 4), Kurs 31 mit Lehrkraft 5 als weiterer Lehrkraft (Schüler 2),
 *       Kurs 32 ohne Bezug zur Lehrkraft in den Kurstabellen, aber mit Leistungsdaten von Schüler 1 bei Lehrkraft 5,
 *       Kurs 33 ohne jeden Bezug.</li>
 *   <li>Abteilung 50 mit Abteilungsleitung durch Lehrkraft 5, Abteilung 51 durch Lehrkraft 7.</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Teste den LehrerUnterrichtsdatenService")
class LehrerUnterrichtsdatenServiceTest {

	private static final long ID_ABSCHNITT = 3L;
	private static final long ID_LEHRER = 5L;
	private static final long ID_ANDERER_LEHRER = 7L;

	@Mock
	private SchuljahresabschnitteRepository schuljahresabschnitteRepository;

	@Mock
	private LehrerRepository lehrerRepository;

	@Mock
	private SchuelerLeistungsdatenRepository leistungsdatenRepository;

	@Mock
	private SchuelerLernabschnittRepository lernabschnittRepository;

	@Mock
	private KlassenRepository klassenRepository;

	@Mock
	private KlassenleitungenRepository klassenleitungenRepository;

	@Mock
	private KurseRepository kurseRepository;

	@Mock
	private KurslehrerRepository kurslehrerRepository;

	@Mock
	private AbteilungenRepository abteilungenRepository;

	@Mock
	private KlassenService klassenService;

	@Mock
	private KursService kursService;

	@Mock
	private SchulleitungService schulleitungService;

	@Mock
	private SchuelerLeistungsdatenMapper leistungsdatenMapper;

	@Mock
	private SchuelerLernabschnittListeEintragMapper lernabschnittMapper;

	@Mock
	private BenutzerKompetenzService benutzerKompetenzService;

	private LehrerUnterrichtsdatenService service;

	/** Die Leistungsdaten aller Lernabschnitte des Szenarios */
	private final List<DTOSchuelerLeistungsdaten> alleLeistungsdaten = new ArrayList<>();

	/** Die Lernabschnitte des Szenarios zugeordnet zu ihrer ID */
	private final Map<Long, DTOSchuelerLernabschnittsdaten> alleLernabschnitte = new HashMap<>();

	@BeforeEach
	void setup() {
		service = new LehrerUnterrichtsdatenService(schuljahresabschnitteRepository, lehrerRepository, leistungsdatenRepository, lernabschnittRepository,
				klassenRepository, klassenleitungenRepository, kurseRepository, kurslehrerRepository, abteilungenRepository, klassenService, kursService,
				schulleitungService, leistungsdatenMapper, lernabschnittMapper, benutzerKompetenzService);
	}

	private static DTOSchuelerLernabschnittsdaten lernabschnitt(final long id, final long idSchueler, final Long idKlasse) {
		final var la = new DTOSchuelerLernabschnittsdaten(id, idSchueler, ID_ABSCHNITT, false, false, 0);
		la.Klassen_ID = idKlasse;
		la.WechselNr = 0;
		return la;
	}

	private static DTOSchuelerLeistungsdaten leistung(final long id, final long idLernabschnitt, final long idFach, final Long idKurs, final Long idFachlehrer,
			final Long idZusatzkraft) {
		final var ld = new DTOSchuelerLeistungsdaten(id, idLernabschnitt, idFach);
		ld.Kurs_ID = idKurs;
		ld.Fachlehrer_ID = idFachlehrer;
		ld.Zusatzkraft_ID = idZusatzkraft;
		return ld;
	}

	private static Schueler schueler(final long id) {
		final var s = new Schueler();
		s.id = id;
		return s;
	}

	private static KlassenDaten klasse(final long id, final long... idsSchueler) {
		final var k = new KlassenDaten();
		k.id = id;
		k.idSchuljahresabschnitt = ID_ABSCHNITT;
		for (final long idSchueler : idsSchueler) {
			k.schueler.add(schueler(idSchueler));
		}
		return k;
	}

	private static KursDaten kurs(final long id, final long... idsSchueler) {
		final var k = new KursDaten();
		k.id = id;
		k.idSchuljahresabschnitt = ID_ABSCHNITT;
		for (final long idSchueler : idsSchueler) {
			k.schueler.add(schueler(idSchueler));
		}
		return k;
	}

	private static DTOKurs dtoKurs(final long id, final Long idLehrer) {
		final var k = new DTOKurs(id, ID_ABSCHNITT, "K" + id, 100L);
		k.Lehrer_ID = idLehrer;
		return k;
	}

	/**
	 * Richtet das im Klassenkommentar beschriebene Szenario ein.
	 */
	private void setupScenario() {
		when(schuljahresabschnitteRepository.findById(ID_ABSCHNITT)).thenReturn(Optional.of(new DTOSchuljahresabschnitte(ID_ABSCHNITT, 2025, 1)));
		when(lehrerRepository.existsByIds(anyCollection())).thenAnswer(inv -> new HashSet<>(inv.<Collection<Long>>getArgument(0)));

		// Lernabschnitte: Schüler 1 bis 3 in Klasse 20, Schüler 4 in Klasse 22
		for (final var la : List.of(lernabschnitt(1001L, 1L, 20L), lernabschnitt(1002L, 2L, 20L), lernabschnitt(1003L, 3L, 20L),
				lernabschnitt(1004L, 4L, 22L))) {
			alleLernabschnitte.put(la.ID, la);
		}

		// Leistungsdaten
		alleLeistungsdaten.add(leistung(1L, 1001L, 100L, null, ID_LEHRER, null));            // Klassenunterricht bei Lehrkraft 5
		alleLeistungsdaten.add(leistung(2L, 1002L, 100L, null, ID_LEHRER, null));            // Klassenunterricht bei Lehrkraft 5
		alleLeistungsdaten.add(leistung(3L, 1003L, 100L, null, ID_ANDERER_LEHRER, null));    // gleiches Fach, andere Lehrkraft
		alleLeistungsdaten.add(leistung(4L, 1001L, 200L, null, ID_ANDERER_LEHRER, null));    // anderes Fach, andere Lehrkraft
		alleLeistungsdaten.add(leistung(5L, 1004L, 300L, 30L, ID_ANDERER_LEHRER, null));     // Kurs 30, abweichender Fachlehrer
		alleLeistungsdaten.add(leistung(6L, 1002L, 400L, 31L, ID_ANDERER_LEHRER, null));     // Kurs 31, Lehrkraft 5 ist weitere Lehrkraft
		alleLeistungsdaten.add(leistung(7L, 1001L, 500L, 32L, ID_LEHRER, null));             // Kurs 32 nur laut Leistungsdaten
		alleLeistungsdaten.add(leistung(8L, 1003L, 600L, null, ID_ANDERER_LEHRER, ID_LEHRER)); // Zusatzkraft im Klassenunterricht
		when(leistungsdatenRepository.findListBySchuljahresabschnittAndLehrer(eq(ID_ABSCHNITT), anyCollection())).thenAnswer(inv -> {
			final Collection<Long> ids = inv.getArgument(1);
			return alleLeistungsdaten.stream().filter(ld -> ids.contains(ld.Fachlehrer_ID) || ids.contains(ld.Zusatzkraft_ID)).toList();
		});
		when(lernabschnittRepository.findMapByIds(anyCollection())).thenAnswer(inv -> filterLernabschnitte(inv.getArgument(0)));

		// Klassen und Klassenleitungen
		final Map<Long, DTOKlassen> klassenAbschnitt = new HashMap<>();
		for (final long id : List.of(20L, 21L, 22L)) {
			klassenAbschnitt.put(id, new DTOKlassen(id, ID_ABSCHNITT, "K" + id, false, false));
		}
		when(klassenRepository.getMapBySchuljahresabschnitt(ID_ABSCHNITT)).thenReturn(klassenAbschnitt);
		when(klassenleitungenRepository.findListByIdsKlassen(anyCollection())).thenReturn(List.of(new DTOKlassenLeitung(21L, ID_LEHRER, 1),
				new DTOKlassenLeitung(22L, ID_ANDERER_LEHRER, 1)));

		// Kurse und weitere Lehrkräfte
		when(kurseRepository.getListBySchuljahresabschnitt(ID_ABSCHNITT)).thenReturn(List.of(dtoKurs(30L, ID_LEHRER), dtoKurs(31L, ID_ANDERER_LEHRER),
				dtoKurs(32L, ID_ANDERER_LEHRER), dtoKurs(33L, ID_ANDERER_LEHRER)));
		final Map<Long, List<DTOKursLehrer>> zusatzkraefte = new HashMap<>();
		zusatzkraefte.put(31L, List.of(new DTOKursLehrer(31L, ID_LEHRER)));
		when(kurslehrerRepository.getMapZusatzkraefte(anyCollection())).thenReturn(zusatzkraefte);

		// Klassen- und Kursdaten mit Schülern
		final Map<Long, KlassenDaten> klassenDaten = Map.of(20L, klasse(20L, 1L, 2L, 3L), 21L, klasse(21L), 22L, klasse(22L, 4L));
		when(klassenService.getListByIds(anyList(), eq(true))).thenAnswer(inv -> inv.<List<Long>>getArgument(0).stream().map(klassenDaten::get).toList());
		final Map<Long, KursDaten> kursDaten = Map.of(30L, kurs(30L, 4L), 31L, kurs(31L, 2L), 32L, kurs(32L, 1L), 33L, kurs(33L, 3L));
		when(kursService.getListByIds(anyCollection(), eq(true)))
				.thenAnswer(inv -> inv.<Collection<Long>>getArgument(0).stream().map(kursDaten::get).toList());

		// Lernabschnitte und Leistungsdaten der Schüler
		when(lernabschnittRepository.getMapByLernabschnittIDAndSchuljahreabschnitt(anyCollection(), eq(ID_ABSCHNITT))).thenAnswer(inv -> {
			final Collection<Long> idsSchueler = inv.getArgument(0);
			final Map<Long, DTOSchuelerLernabschnittsdaten> result = new HashMap<>();
			for (final var la : alleLernabschnitte.values()) {
				if (idsSchueler.contains(la.Schueler_ID)) {
					result.put(la.ID, la);
				}
			}
			return result;
		});
		when(leistungsdatenRepository.findListByLernabschnitt(anyCollection())).thenAnswer(inv -> {
			final Collection<Long> idsLernabschnitte = inv.getArgument(0);
			return alleLeistungsdaten.stream().filter(ld -> idsLernabschnitte.contains(ld.Abschnitt_ID)).toList();
		});

		// Sonderfunktionen
		final var abteilung50 = new DTOAbteilungen(50L, "Abteilung 50", ID_ABSCHNITT);
		abteilung50.AbteilungsLeiter_ID = ID_LEHRER;
		final var abteilung51 = new DTOAbteilungen(51L, "Abteilung 51", ID_ABSCHNITT);
		abteilung51.AbteilungsLeiter_ID = ID_ANDERER_LEHRER;
		when(abteilungenRepository.getListBySchuljahresabschnitt(ID_ABSCHNITT)).thenReturn(List.of(abteilung50, abteilung51));
		final var leitung1 = new Schulleitung();
		leitung1.id = 60L;
		leitung1.idLehrer = ID_LEHRER;
		final var leitung2 = new Schulleitung();
		leitung2.id = 61L;
		leitung2.idLehrer = ID_ANDERER_LEHRER;
		when(schulleitungService.getAll()).thenReturn(List.of(leitung1, leitung2));

		// Mapper
		when(leistungsdatenMapper.toApi(any(DTOSchuelerLeistungsdaten.class), anyInt())).thenAnswer(inv -> {
			final DTOSchuelerLeistungsdaten dto = inv.getArgument(0);
			final var ld = new SchuelerLeistungsdaten();
			ld.id = dto.ID;
			ld.lernabschnittID = dto.Abschnitt_ID;
			ld.fachID = 1;
			ld.kursart = (dto.Kursart == null) ? "PUK" : dto.Kursart;
			ld.wochenstunden = 3;
			ld.note = "2+";
			ld.noteQuartal = "2";
			ld.istGemahnt = true;
			ld.mahndatum = "2025-11-01";
			ld.noteBerufsabschluss = "3";
			ld.textFachbezogeneLernentwicklung = "Text";
			ld.umfangLernstandsbericht = "V";
			ld.fehlstundenGesamt = 4;
			ld.fehlstundenUnentschuldigt = 2;
			return ld;
		});
		when(lernabschnittMapper.toApi(any(DTOSchuelerLernabschnittsdaten.class), any(), any())).thenAnswer(inv -> {
			final DTOSchuelerLernabschnittsdaten dto = inv.getArgument(0);
			final var la = new SchuelerLernabschnittListeEintrag();
			la.id = dto.ID;
			la.schuelerID = dto.Schueler_ID;
			la.klassenID = dto.Klassen_ID;
			return la;
		});
	}

	private Map<Long, DTOSchuelerLernabschnittsdaten> filterLernabschnitte(final Collection<Long> ids) {
		final Map<Long, DTOSchuelerLernabschnittsdaten> result = new HashMap<>();
		for (final Long id : ids) {
			if (alleLernabschnitte.containsKey(id)) {
				result.put(id, alleLernabschnitte.get(id));
			}
		}
		return result;
	}

	@Test
	@DisplayName("Klassen: mit Unterricht laut Leistungsdaten und mit Klassenleitung, nicht aber Klassen ohne Bezug")
	void testKlassen() {
		setupScenario();
		final LehrerUnterrichtsdaten daten = service.getByIdLehrer(ID_LEHRER, ID_ABSCHNITT);
		assertThat(daten.idSchuljahresabschnitt).isEqualTo(ID_ABSCHNITT);
		assertThat(daten.idsLehrer).containsExactly(ID_LEHRER);
		assertThat(daten.klassen).extracting(k -> k.id).containsExactly(20L, 21L);
	}

	@Test
	@DisplayName("Kurse: Kursleitung, weitere Lehrkraft und Verweis aus den Leistungsdaten, nicht aber Kurse ohne Bezug")
	void testKurse() {
		setupScenario();
		final LehrerUnterrichtsdaten daten = service.getByIdLehrer(ID_LEHRER, ID_ABSCHNITT);
		assertThat(daten.kurse).extracting(k -> k.id).containsExactly(30L, 31L, 32L);
	}

	@Test
	@DisplayName("Lernabschnitte: die Schüler der Klassen und Kurse (Wechselnummer 0)")
	void testLernabschnitte() {
		setupScenario();
		final LehrerUnterrichtsdaten daten = service.getByIdLehrer(ID_LEHRER, ID_ABSCHNITT);
		assertThat(daten.lernabschnitte).extracting(la -> la.id).containsExactly(1001L, 1002L, 1003L, 1004L);
	}

	@Test
	@DisplayName("Leistungsdaten: eigene, die der Kurse und die übrigen Klassenschüler im selben Fach, nicht aber andere Fächer")
	void testLeistungsdaten() {
		setupScenario();
		final LehrerUnterrichtsdaten daten = service.getByIdLehrer(ID_LEHRER, ID_ABSCHNITT);
		assertThat(daten.leistungsdaten).extracting(ld -> ld.id).containsExactly(1L, 2L, 3L, 5L, 6L, 7L, 8L);
	}

	@Test
	@DisplayName("Leistungsdaten: eine fehlende Kursart bleibt leer und wird nicht durch PUK ersetzt")
	void testLeistungsdatenOhneKursart() {
		setupScenario();
		alleLeistungsdaten.stream().filter(ld -> ld.ID == 2L).forEach(ld -> ld.Kursart = "PUK");
		final LehrerUnterrichtsdaten daten = service.getByIdLehrer(ID_LEHRER, ID_ABSCHNITT);
		assertThat(daten.leistungsdaten).filteredOn(ld -> ld.id <= 2L).extracting(ld -> ld.kursart).containsExactly(null, "PUK");
	}

	@Test
	@DisplayName("Leistungsdaten: ohne Kompetenz zum Ansehen der Leistungsdaten keine Noten, Mahnungen, Lernentwicklung und Fehlstunden")
	void testLeistungsdatenOhneKompetenz() {
		setupScenario();
		when(benutzerKompetenzService.hatBenutzerKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ANSEHEN)).thenReturn(false);
		final LehrerUnterrichtsdaten daten = service.getByIdLehrer(ID_LEHRER, ID_ABSCHNITT);
		assertThat(daten.leistungsdaten).isNotEmpty().allSatisfy(ld -> {
			assertThat(ld).extracting(l -> l.note, l -> l.noteQuartal, l -> l.mahndatum, l -> l.noteBerufsabschluss).containsOnlyNulls();
			assertThat(ld.istGemahnt).isFalse();
			assertThat(ld.textFachbezogeneLernentwicklung).isEmpty();
			assertThat(ld.umfangLernstandsbericht).isEmpty();
			assertThat(ld.fehlstundenGesamt).isZero();
			assertThat(ld.fehlstundenUnentschuldigt).isZero();
			// die Angaben zum Unterricht bleiben erhalten
			assertThat(ld.fachID).isEqualTo(1);
			assertThat(ld.wochenstunden).isEqualTo(3);
		});
	}

	@Test
	@DisplayName("Leistungsdaten: mit Kompetenz zum Ansehen der Leistungsdaten vollständig")
	void testLeistungsdatenMitKompetenz() {
		setupScenario();
		when(benutzerKompetenzService.hatBenutzerKompetenz(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ANSEHEN)).thenReturn(true);
		final LehrerUnterrichtsdaten daten = service.getByIdLehrer(ID_LEHRER, ID_ABSCHNITT);
		assertThat(daten.leistungsdaten).isNotEmpty().allSatisfy(ld -> {
			assertThat(ld.note).isEqualTo("2+");
			assertThat(ld.istGemahnt).isTrue();
			assertThat(ld.textFachbezogeneLernentwicklung).isEqualTo("Text");
			assertThat(ld.fehlstundenGesamt).isEqualTo(4);
		});
	}

	@Test
	@DisplayName("Sonderfunktionen: nur Abteilungen und Schulleitungsfunktionen der Lehrkraft")
	void testSonderfunktionen() {
		setupScenario();
		final LehrerUnterrichtsdaten daten = service.getByIdLehrer(ID_LEHRER, ID_ABSCHNITT);
		assertThat(daten.abteilungen).extracting(a -> a.id).containsExactly(50L);
		assertThat(daten.abteilungen.getFirst().idAbteilungsleiter).isEqualTo(ID_LEHRER);
		assertThat(daten.schulleitung).extracting(s -> s.id).containsExactly(60L);
	}

	@Test
	@DisplayName("Mehrere Lehrkräfte: gemeinsame Daten nur einmal, Anzahl der Abfragen unabhängig von der Zahl der Lehrkräfte")
	void testMehrereLehrkraefte() {
		setupScenario();
		final LehrerUnterrichtsdaten daten = service.getByIdsLehrer(List.of(ID_LEHRER, ID_ANDERER_LEHRER, ID_LEHRER), ID_ABSCHNITT);
		assertThat(daten.idsLehrer).containsExactly(ID_LEHRER, ID_ANDERER_LEHRER);
		assertThat(daten.klassen).extracting(k -> k.id).containsExactly(20L, 21L, 22L);
		assertThat(daten.kurse).extracting(k -> k.id).containsExactly(30L, 31L, 32L, 33L);
		assertThat(daten.leistungsdaten).extracting(ld -> ld.id).containsExactly(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
		assertThat(daten.abteilungen).extracting(a -> a.id).containsExactly(50L, 51L);
		verify(leistungsdatenRepository, times(1)).findListBySchuljahresabschnittAndLehrer(eq(ID_ABSCHNITT), anyCollection());
		verify(leistungsdatenRepository, times(1)).findListByLernabschnitt(anyCollection());
		verify(lernabschnittRepository, times(1)).getMapByLernabschnittIDAndSchuljahreabschnitt(anyCollection(), anyLong());
		verify(klassenService, times(1)).getListByIds(anyList(), eq(true));
		verify(kursService, times(1)).getListByIds(anyCollection(), eq(true));
	}

	@Test
	@DisplayName("Alle Lehrkräfte: es werden die IDs aller Lehrkräfte verwendet")
	void testAlleLehrkraefte() {
		setupScenario();
		when(lehrerRepository.getAllIds()).thenReturn(List.of(ID_ANDERER_LEHRER, ID_LEHRER));
		final LehrerUnterrichtsdaten daten = service.getAll(ID_ABSCHNITT);
		assertThat(daten.idsLehrer).containsExactly(ID_ANDERER_LEHRER, ID_LEHRER);
		assertThat(daten.kurse).extracting(k -> k.id).containsExactly(30L, 31L, 32L, 33L);
	}

	@Test
	@DisplayName("Lehrkraft ohne Unterricht: leere Listen, aber gültiger Container")
	void testOhneUnterricht() {
		setupScenario();
		final LehrerUnterrichtsdaten daten = service.getByIdLehrer(99L, ID_ABSCHNITT);
		assertThat(daten.idsLehrer).containsExactly(99L);
		assertThat(daten.klassen).isEmpty();
		assertThat(daten.kurse).isEmpty();
		assertThat(daten.lernabschnitte).isEmpty();
		assertThat(daten.leistungsdaten).isEmpty();
		assertThat(daten.abteilungen).isEmpty();
		assertThat(daten.schulleitung).isEmpty();
	}

	@Test
	@DisplayName("Unbekannter Schuljahresabschnitt: 404 ohne weitere Abfragen")
	void testUnbekannterAbschnitt() {
		when(schuljahresabschnitteRepository.findById(ID_ABSCHNITT)).thenReturn(Optional.empty());
		assertThatThrownBy(() -> service.getByIdLehrer(ID_LEHRER, ID_ABSCHNITT))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.NOT_FOUND);
		verifyNoInteractions(leistungsdatenRepository, klassenService, kursService);
	}

	@Test
	@DisplayName("Unbekannte Lehrkraft: 404 ohne weitere Abfragen")
	void testUnbekannteLehrkraft() {
		when(schuljahresabschnitteRepository.findById(ID_ABSCHNITT)).thenReturn(Optional.of(new DTOSchuljahresabschnitte(ID_ABSCHNITT, 2025, 1)));
		when(lehrerRepository.existsByIds(anyCollection())).thenReturn(Set.of(ID_LEHRER));
		assertThatThrownBy(() -> service.getByIdsLehrer(List.of(ID_LEHRER, 42L), ID_ABSCHNITT))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.NOT_FOUND)
				.hasMessageContaining("42");
		verifyNoInteractions(leistungsdatenRepository, klassenService, kursService);
	}

}
