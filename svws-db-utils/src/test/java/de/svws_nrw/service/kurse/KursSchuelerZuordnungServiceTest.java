package de.svws_nrw.service.kurse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.adt.map.HashMap2D;
import de.svws_nrw.core.data.kurse.KursSchuelerZuordnung;
import de.svws_nrw.core.data.kurse.KursSchuelerZuordnungEintrag;
import de.svws_nrw.core.data.kurse.KursSchuelerZuordnungRequest;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.gost.DTOGostSchuelerFachbelegungen;
import de.svws_nrw.db.dto.current.schild.faecher.DTOFach;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKurs;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOJahrgang;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.gost.GostSchuelerFachbelegungenRepository;
import de.svws_nrw.repo.klassen.KlassenRepository;
import de.svws_nrw.repo.kurse.KurseRepository;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.repo.schule.kataloge.fach.FachRepository;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import jakarta.ws.rs.core.Response;

/**
 * Testet den {@link KursSchuelerZuordnungService}.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Teste den KursSchuelerZuordnungService")
class KursSchuelerZuordnungServiceTest {

	private static final long ID_KURS = 1L;
	private static final long ID_KURS_OTHER = 2L;
	private static final long ID_KURS_OTHER_FACH = 3L;
	private static final long ID_ABSCHNITT = 10L;
	private static final long ID_FACH = 5L;
	private static final long ID_FACH_OTHER = 6L;
	private static final long ID_JAHRGANG = 7L;
	private static final long ID_JAHRGANG_OTHER = 8L;
	private static final int SCHULJAHR = 2025;

	@Mock
	private KurseRepository kurseRepository;
	@Mock
	private SchuljahresabschnitteRepository abschnitteRepository;
	@Mock
	private SchuelerLernabschnittRepository lernabschnittRepository;
	@Mock
	private SchuelerLeistungsdatenRepository leistungsdatenRepository;
	@Mock
	private SchuelerRepository schuelerRepository;
	@Mock
	private KlassenRepository klassenRepository;
	@Mock
	private JahrgangRepository jahrgangRepository;
	@Mock
	private FachRepository fachRepository;
	@Mock
	private GostSchuelerFachbelegungenRepository fachbelegungenRepository;
	@Mock
	private BenutzerKompetenzService kompetenzService;

	private MockedStatic<TransactionSupport> transactionSupport;
	private KursSchuelerZuordnungService service;

	private DTOKurs kurs;
	private DTOKurs kursOtherFach;
	private DTOSchuljahresabschnitte abschnitt;
	private final Map<Long, DTOKurs> kurse = new HashMap<>();
	private final Map<Long, DTOSchueler> schueler = new HashMap<>();
	private final List<DTOSchuelerLernabschnittsdaten> lernabschnitte = new ArrayList<>();
	private final List<DTOSchuelerLeistungsdaten> leistungen = new ArrayList<>();

	@BeforeAll
	static void initAsd() {
		ASDCoreTypeUtils.initAll();
	}

	@BeforeEach
	void setUp() {
		transactionSupport = mockStatic(TransactionSupport.class);
		transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Runnable>any()))
				.thenAnswer(invocation -> {
					invocation.getArgument(0, Runnable.class).run();
					return null;
				});
		service = new KursSchuelerZuordnungService(new KursSchuelerZuordnungRepositories(kurseRepository, abschnitteRepository, lernabschnittRepository,
				leistungsdatenRepository, schuelerRepository, klassenRepository, jahrgangRepository, fachRepository, fachbelegungenRepository),
				kompetenzService);

		kurs = new DTOKurs(ID_KURS, ID_ABSCHNITT, "M-E1", ID_FACH);
		kurs.KursartAllg = "E";
		kurs.WochenStd = 4;
		kurs.Jahrgang_ID = ID_JAHRGANG;
		kurs.Lehrer_ID = 42L;
		final var otherKurs = new DTOKurs(ID_KURS_OTHER, ID_ABSCHNITT, "M-G1", ID_FACH);
		otherKurs.KursartAllg = "G";
		kursOtherFach = new DTOKurs(ID_KURS_OTHER_FACH, ID_ABSCHNITT, "PH-E1", ID_FACH_OTHER);
		kursOtherFach.KursartAllg = "E";
		kursOtherFach.Jahrgang_ID = ID_JAHRGANG_OTHER;
		kurse.putAll(Map.of(ID_KURS, kurs, ID_KURS_OTHER, otherKurs, ID_KURS_OTHER_FACH, kursOtherFach));
		abschnitt = new DTOSchuljahresabschnitte(ID_ABSCHNITT, SCHULJAHR, 1);
		final var jahrgang = new DTOJahrgang(ID_JAHRGANG);
		jahrgang.InternKrz = "09";

		when(kurseRepository.findMapByIds(anyCollection())).thenAnswer(i -> filterByIds(kurse, i.getArgument(0)));
		when(abschnitteRepository.findMapByIds(anyCollection())).thenAnswer(i -> filterByIds(Map.of(ID_ABSCHNITT, abschnitt), i.getArgument(0)));
		when(lernabschnittRepository.findListCurrentBySchuljahresabschnitt(ID_ABSCHNITT)).thenAnswer(i -> new ArrayList<>(lernabschnitte));
		when(lernabschnittRepository.findListCurrentByJahrgaengeOrKurse(eq(ID_ABSCHNITT), anyCollection(), anyCollection())).thenAnswer(i -> {
			final Collection<Long> idsJahrgaenge = i.getArgument(1);
			final Collection<Long> idsKurse = i.getArgument(2);
			return lernabschnitte.stream().filter(la -> idsJahrgaenge.contains(la.Jahrgang_ID)
					|| leistungen.stream().anyMatch(ld -> (ld.Abschnitt_ID == la.ID) && idsKurse.contains(ld.Kurs_ID))).toList();
		});
		when(lernabschnittRepository.getMapBySchuelerIDsAndSchuljahreabschnitt(anyCollection(), eq(ID_ABSCHNITT))).thenAnswer(i -> {
			final Collection<Long> ids = i.getArgument(0);
			return lernabschnitte.stream().filter(la -> ids.contains(la.Schueler_ID)).collect(Collectors.toMap(la -> la.Schueler_ID, Function.identity()));
		});
		when(leistungsdatenRepository.findListByLernabschnittAndFach(anyCollection(), anyCollection())).thenAnswer(i -> {
			final Collection<Long> ids = i.getArgument(0);
			final Collection<Long> idsFaecher = i.getArgument(1);
			return leistungen.stream().filter(ld -> ids.contains(ld.Abschnitt_ID) && idsFaecher.contains(ld.Fach_ID)).toList();
		});
		when(leistungsdatenRepository.findListBySchuljahresabschnittAndFaecher(eq(ID_ABSCHNITT), anyCollection())).thenAnswer(i -> {
			final Collection<Long> idsFaecher = i.getArgument(1);
			final Set<Long> ids = lernabschnitte.stream().map(la -> la.ID).collect(Collectors.toSet());
			return leistungen.stream().filter(ld -> ids.contains(ld.Abschnitt_ID) && idsFaecher.contains(ld.Fach_ID)).toList();
		});
		when(schuelerRepository.findMapByIds(anyCollection())).thenAnswer(i -> filterByIds(schueler, i.getArgument(0)));
		when(schuelerRepository.existsByIdsWithoutLoeschvermerk(anyCollection())).thenAnswer(i -> {
			final Collection<Long> ids = i.getArgument(0);
			return ids.stream().filter(id -> schueler.containsKey(id) && !Boolean.TRUE.equals(schueler.get(id).hatLoeschvermerk))
					.collect(Collectors.toSet());
		});
		when(jahrgangRepository.findMapByIds(anyCollection())).thenReturn(Map.of(ID_JAHRGANG, jahrgang));
		when(fachRepository.findMapByIds(anyCollection())).thenAnswer(i -> filterByIds(
				Map.of(ID_FACH, new DTOFach(ID_FACH, false), ID_FACH_OTHER, new DTOFach(ID_FACH_OTHER, false)), i.getArgument(0)));
		when(fachbelegungenRepository.getMap2DBySchuelerIDAndFachID(anyCollection())).thenReturn(new HashMap2D<>());
	}

	@AfterEach
	void tearDown() {
		transactionSupport.close();
	}

	private static <T> Map<Long, T> filterByIds(final Map<Long, T> map, final Collection<Long> ids) {
		return ids.stream().filter(map::containsKey).distinct().collect(Collectors.toMap(Function.identity(), map::get));
	}

	/**
	 * Legt einen Schüler mit aktuellem Lernabschnitt im Schuljahresabschnitt des Kurses an.
	 *
	 * @param id            die ID des Schülers
	 * @param idJahrgang    die ID des Jahrgangs des Lernabschnitts
	 * @param asdJahrgang   der ASD-Jahrgang des Lernabschnitts
	 * @param status        der Status des Schülers
	 *
	 * @return der Lernabschnitt
	 */
	private DTOSchuelerLernabschnittsdaten addSchueler(final long id, final Long idJahrgang, final String asdJahrgang, final int status) {
		final var dto = new DTOSchueler(id, "GU-" + id, status, false);
		dto.Nachname = "Name" + id;
		dto.Vorname = "Vorname";
		schueler.put(id, dto);
		final var la = new DTOSchuelerLernabschnittsdaten(1000 + id, id, ID_ABSCHNITT, false, false, 1L);
		la.WechselNr = 0;
		la.Jahrgang_ID = idJahrgang;
		la.ASDJahrgang = asdJahrgang;
		la.Klassen_ID = 50L;
		lernabschnitte.add(la);
		return la;
	}

	private DTOSchuelerLeistungsdaten addLeistung(final DTOSchuelerLernabschnittsdaten la, final Long idKurs, final String kursart) {
		final var ld = new DTOSchuelerLeistungsdaten(2000 + la.Schueler_ID + (leistungen.size() * 100L), la.ID, ID_FACH);
		ld.Kurs_ID = idKurs;
		ld.Kursart = kursart;
		ld.KursartAllg = kursart;
		leistungen.add(ld);
		return ld;
	}

	private void mockKursartPreviousYear(final long idSchueler, final String kursart) {
		final var kursarten = new HashMap2D<Long, Long, String>();
		kursarten.put(idSchueler, ID_FACH, kursart);
		when(leistungsdatenRepository.getMap2DKursartOfLastAbschnitt(eq(SCHULJAHR - 1), anyCollection(), anyCollection(), eq(List.of("E", "G"))))
				.thenReturn(kursarten);
	}

	private static KursSchuelerZuordnungRequest request(final Long... idsSchueler) {
		final var request = new KursSchuelerZuordnungRequest();
		request.idsSchueler.addAll(List.of(idsSchueler));
		return request;
	}

	private KursSchuelerZuordnung get(final long idKurs) {
		return service.getByKursIds(List.of(idKurs)).getFirst();
	}

	private void assign(final long idKurs, final KursSchuelerZuordnungRequest request) {
		service.assign(Map.of(idKurs, request));
	}

	private void remove(final long idKurs, final KursSchuelerZuordnungRequest request) {
		service.remove(Map.of(idKurs, request));
	}

	private void setKursart(final long idKurs, final KursSchuelerZuordnungRequest request) {
		service.setKursart(Map.of(idKurs, request));
	}

	private static KursSchuelerZuordnungEintrag find(final List<KursSchuelerZuordnungEintrag> list, final long idSchueler) {
		return list.stream().filter(e -> e.idSchueler == idSchueler).findFirst().orElseThrow();
	}

	@SuppressWarnings("unchecked")
	private List<DTOSchuelerLeistungsdaten> captureCreated() {
		final ArgumentCaptor<List<DTOSchuelerLeistungsdaten>> captor = ArgumentCaptor.forClass(List.class);
		verify(leistungsdatenRepository).create(captor.capture());
		return captor.getValue();
	}

	private static void assertStatus(final Runnable call, final Response.Status status) {
		assertThatThrownBy(call::run).isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e.getStatus()).isEqualTo(status));
	}

	@Nested
	@DisplayName("1 Liste")
	class Read {

		@Test
		@DisplayName("Kursschüler links, Kandidaten im Jahrgang des Kurses rechts, beide mit Status")
		void kandidatenByJahrgang() {
			addLeistung(addSchueler(100L, ID_JAHRGANG, "09", 2), ID_KURS, "E");
			addSchueler(101L, ID_JAHRGANG, "09", 8);
			addSchueler(102L, ID_JAHRGANG_OTHER, "10", 2);

			final KursSchuelerZuordnung result = get(ID_KURS);

			assertThat(result.schueler).extracting(e -> e.idSchueler).containsExactly(100L);
			assertThat(result.kandidaten).extracting(e -> e.idSchueler).containsExactly(101L);
			assertThat(find(result.kandidaten, 101L).status).isEqualTo(8);
			assertThat(find(result.schueler, 100L).jahrgang).isEqualTo("09");
		}

		@Test
		@DisplayName("Ein Kurs ohne Jahrgänge ist jahrgangsübergreifend, alle Schüler sind Kandidaten")
		void withoutJahrgaenge() {
			kurs.Jahrgang_ID = null;
			addSchueler(101L, ID_JAHRGANG, "09", 2);
			addSchueler(102L, ID_JAHRGANG_OTHER, "10", 2);
			addSchueler(103L, null, null, 2);

			assertThat(get(ID_KURS).kandidaten).extracting(e -> e.idSchueler).containsExactly(101L, 102L, 103L);
		}

		@Test
		@DisplayName("Zusatzinfos: anderer Kurs im Fach, Fach ohne Kurs, erfasste Daten und Kursart des Vorjahres")
		void additionalInfo() {
			kurs.KursartAllg = "DK";
			final var inKurs = addLeistung(addSchueler(100L, ID_JAHRGANG, "09", 2), ID_KURS, "E");
			inKurs.NotenKrz = "2";
			addLeistung(addSchueler(101L, ID_JAHRGANG, "09", 2), ID_KURS_OTHER, "G");
			addLeistung(addSchueler(102L, ID_JAHRGANG, "09", 2), null, null);
			mockKursartPreviousYear(102L, "E");

			final KursSchuelerZuordnung result = get(ID_KURS);

			assertThat(result.istDifferenzierungskurs).isTrue();
			assertThat(find(result.schueler, 100L).hatErfassteDaten).isTrue();
			assertThat(find(result.schueler, 100L).kursart).isEqualTo("E");
			assertThat(find(result.kandidaten, 101L).andererKurs).isEqualTo("M-G1");
			assertThat(find(result.kandidaten, 101L).hatErfassteDaten).isFalse();
			assertThat(find(result.kandidaten, 102L).hatFachOhneKurs).isTrue();
			assertThat(find(result.kandidaten, 102L).kursartVorjahr).isEqualTo("E");
		}

		@Test
		@DisplayName("Bei Schülern, die nicht im Kurs sind, zeigt hatErfassteDaten die erfassten Daten im anderen Kurs des Fachs, mit einer Abfrage")
		void recordedDataInOtherKurs() {
			addLeistung(addSchueler(100L, ID_JAHRGANG, "09", 2), ID_KURS, "G").NotenKrz = "2";
			addLeistung(addSchueler(101L, ID_JAHRGANG, "09", 2), ID_KURS_OTHER, "G").NotenKrz = "3";
			addLeistung(addSchueler(102L, ID_JAHRGANG, "09", 2), ID_KURS_OTHER, "G");
			addLeistung(addSchueler(103L, ID_JAHRGANG, "09", 2), null, null).NotenKrz = "4";

			final KursSchuelerZuordnung result = get(ID_KURS);

			assertThat(find(result.schueler, 100L).hatErfassteDaten).isTrue();
			assertThat(find(result.kandidaten, 101L).hatErfassteDaten).isTrue();
			assertThat(find(result.kandidaten, 102L).hatErfassteDaten).isFalse();
			assertThat(find(result.kandidaten, 103L).hatErfassteDaten).isFalse();
			verify(leistungsdatenRepository, times(1)).findIdsWithTeilleistungsnoten(anyCollection());
		}

		@Test
		@DisplayName("Schüler mit Löschvermerk erscheinen weder im Kurs noch als Kandidaten")
		void withoutLoeschvermerk() {
			addLeistung(addSchueler(100L, ID_JAHRGANG, "09", 2), ID_KURS, "E");
			addLeistung(addSchueler(101L, ID_JAHRGANG, "09", 2), ID_KURS, "E");
			addSchueler(102L, ID_JAHRGANG, "09", 2);
			addSchueler(103L, ID_JAHRGANG, "09", 2);
			schueler.get(101L).hatLoeschvermerk = true;
			schueler.get(103L).hatLoeschvermerk = true;

			final KursSchuelerZuordnung result = get(ID_KURS);

			assertThat(result.schueler).extracting(e -> e.idSchueler).containsExactly(100L);
			assertThat(result.kandidaten).extracting(e -> e.idSchueler).containsExactly(102L);
		}

		@Test
		@DisplayName("GOSt: Die Fachwahl im Halbjahr des Lernabschnitts wird gemeldet, außerhalb der Oberstufe ist sie null")
		void reportsFachwahl() {
			kurs.KursartAllg = "GK";
			kurs.Jahrgang_ID = null;
			addSchueler(101L, null, "EF", 2);
			addSchueler(102L, null, "EF", 2);
			addSchueler(103L, null, "09", 2);
			final var fachwahlen = new HashMap2D<Long, Long, DTOGostSchuelerFachbelegungen>();
			final var fb = new DTOGostSchuelerFachbelegungen(101L, ID_FACH);
			fb.EF1_Kursart = "S";
			fachwahlen.put(101L, ID_FACH, fb);
			when(fachbelegungenRepository.getMap2DBySchuelerIDAndFachID(anyCollection())).thenReturn(fachwahlen);

			final KursSchuelerZuordnung result = get(ID_KURS);

			assertThat(result.istGost).isTrue();
			assertThat(find(result.kandidaten, 101L).hatFachwahl).isTrue();
			assertThat(find(result.kandidaten, 102L).hatFachwahl).isFalse();
			assertThat(find(result.kandidaten, 103L).hatFachwahl).isNull();
		}

	}

	@Nested
	@DisplayName("2 Zuordnen")
	class Assign {

		@Test
		@DisplayName("Leistungsdaten im Fach ohne Kurs bekommen den Kurs, Lehrer und Wochenstunden vom Kurs, die Note bleibt")
		void withoutKurs() {
			final var ld = addLeistung(addSchueler(101L, ID_JAHRGANG, "09", 2), null, "E");
			ld.NotenKrz = "3";

			assign(ID_KURS, request(101L));

			assertThat(ld.Kurs_ID).isEqualTo(ID_KURS);
			assertThat(ld.Fachlehrer_ID).isEqualTo(42L);
			assertThat(ld.Wochenstunden).isEqualTo(4);
			assertThat(ld.NotenKrz).isEqualTo("3");
			verify(leistungsdatenRepository, never()).create(ArgumentMatchers.<List<DTOSchuelerLeistungsdaten>>any());
		}

		@Test
		@DisplayName("Ohne Leistungsdaten im Fach werden neue Leistungsdaten mit Kurs und Kursart des Kurses angelegt")
		void createsLeistungsdaten() {
			addSchueler(101L, ID_JAHRGANG, "09", 2);

			assign(ID_KURS, request(101L));

			final var created = captureCreated();
			assertThat(created).hasSize(1);
			assertThat(created.getFirst().Abschnitt_ID).isEqualTo(1101L);
			assertThat(created.getFirst().Kurs_ID).isEqualTo(ID_KURS);
			assertThat(created.getFirst().Kursart).isEqualTo("E");
			assertThat(created.getFirst().AufZeugnis).isTrue();
			verify(fachRepository, times(1)).findMapByIds(List.of(ID_FACH));
		}

		@Test
		@DisplayName("Kurswechsel ohne Sperre: Leistungsdaten in einem anderen Kurs wechseln den Kurs, Noten, Fehlstunden und Abiturfach bleiben")
		void changesKurs() {
			kurs.KursartAllg = "GK";
			final var otherKurs = addLeistung(addSchueler(101L, ID_JAHRGANG, "09", 2), ID_KURS_OTHER, "AB3");
			otherKurs.KursartAllg = "GK";
			otherKurs.AbiFach = "3";
			otherKurs.NotenKrz = "08";
			otherKurs.FehlStd = 5;
			final var request = request(101L);
			request.sperreBeiErfasstenDaten = false;

			assign(ID_KURS, request);

			assertThat(otherKurs.Kurs_ID).isEqualTo(ID_KURS);
			assertThat(otherKurs.NotenKrz).isEqualTo("08");
			assertThat(otherKurs.FehlStd).isEqualTo(5);
			assertThat(otherKurs.AbiFach).isEqualTo("3");
			assertThat(otherKurs.Kursart).isEqualTo("AB3");
		}

		@Test
		@DisplayName("Kurswechsel mit Sperre: Sind im bisherigen Kurs Daten erfasst, wird das Zuordnen mit 409 abgelehnt und nichts geändert")
		void changesKursLocked() {
			final var withNote = addLeistung(addSchueler(101L, ID_JAHRGANG, "09", 2), ID_KURS_OTHER, "G");
			withNote.NotenKrz = "3";
			final var withTeilleistung = addLeistung(addSchueler(102L, ID_JAHRGANG, "09", 2), ID_KURS_OTHER, "G");
			final var withoutData = addLeistung(addSchueler(103L, ID_JAHRGANG, "09", 2), ID_KURS_OTHER, "G");
			when(leistungsdatenRepository.findIdsWithTeilleistungsnoten(anyCollection())).thenReturn(List.of(withTeilleistung.ID));

			for (final long id : List.of(101L, 102L)) {
				assertStatus(() -> assign(ID_KURS, request(id, 103L)), Response.Status.CONFLICT);
			}

			assertThat(List.of(withNote, withTeilleistung, withoutData)).allSatisfy(ld -> assertThat(ld.Kurs_ID).isEqualTo(ID_KURS_OTHER));
			verify(leistungsdatenRepository, never()).update(ArgumentMatchers.<List<DTOSchuelerLeistungsdaten>>any());
			verify(leistungsdatenRepository, never()).create(ArgumentMatchers.<List<DTOSchuelerLeistungsdaten>>any());
		}

		@Test
		@DisplayName("Zusätzlich anlegen: Auch bei erfassten Daten im anderen Kurs bleibt dieser unberührt, es werden neue Leistungsdaten angelegt")
		void additionalLeistungsdatenWithRecordedData() {
			final var otherKurs = addLeistung(addSchueler(101L, ID_JAHRGANG, "09", 2), ID_KURS_OTHER, "G");
			otherKurs.NotenKrz = "3";
			final var request = request(101L);
			request.kurswechsel = false;

			assign(ID_KURS, request);

			assertThat(otherKurs.Kurs_ID).isEqualTo(ID_KURS_OTHER);
			assertThat(captureCreated()).singleElement().satisfies(ld -> assertThat(ld.Kurs_ID).isEqualTo(ID_KURS));
		}

		@Test
		@DisplayName("Leistungsdaten im Fach ohne Kurs bekommen den Kurs auch bei erfassten Daten und Sperre, es wird kein Kurs verlassen")
		void withoutKursWithRecordedData() {
			final var withoutKurs = addLeistung(addSchueler(101L, ID_JAHRGANG, "09", 2), null, null);
			withoutKurs.NotenKrz = "3";

			assign(ID_KURS, request(101L));

			assertThat(withoutKurs.Kurs_ID).isEqualTo(ID_KURS);
		}

		@Test
		@DisplayName("Zusätzlich anlegen: Bei abgeschaltetem Kurswechsel bleibt der andere Kurs, es werden neue Leistungsdaten angelegt")
		void additionalLeistungsdaten() {
			final var otherKurs = addLeistung(addSchueler(101L, ID_JAHRGANG, "09", 2), ID_KURS_OTHER, "G");
			final var request = request(101L);
			request.kurswechsel = false;

			assign(ID_KURS, request);

			assertThat(otherKurs.Kurs_ID).isEqualTo(ID_KURS_OTHER);
			assertThat(captureCreated()).singleElement().satisfies(ld -> assertThat(ld.Kurs_ID).isEqualTo(ID_KURS));
		}

		@Test
		@DisplayName("Schüler, die bereits im Kurs sind, werden nicht geändert")
		void alreadyInKurs() {
			final var ld = addLeistung(addSchueler(100L, ID_JAHRGANG, "09", 2), ID_KURS, "E");
			ld.Fachlehrer_ID = 7L;

			assign(ID_KURS, request(100L));

			assertThat(ld.Fachlehrer_ID).isEqualTo(7L);
		}

	}

	@Nested
	@DisplayName("3 GOSt")
	class Gost {

		private final HashMap2D<Long, Long, DTOGostSchuelerFachbelegungen> fachwahlen = new HashMap2D<>();

		@BeforeEach
		void setUpGost() {
			kurs.KursartAllg = "GK";
			kurs.Jahrgang_ID = null;
			when(fachbelegungenRepository.getMap2DBySchuelerIDAndFachID(anyCollection())).thenReturn(fachwahlen);
		}

		private void addFachwahl(final long idSchueler, final String kursart, final Integer abiturfach) {
			final var fb = new DTOGostSchuelerFachbelegungen(idSchueler, ID_FACH);
			fb.Q11_Kursart = kursart;
			fb.AbiturFach = abiturfach;
			fachwahlen.put(idSchueler, ID_FACH, fb);
		}

		@Test
		@DisplayName("Ohne passende Fachwahl wird das Zuordnen mit 409 abgelehnt, ohne Prüfung ist es erlaubt")
		void withoutFachwahl() {
			addSchueler(101L, null, "Q1", 2);
			addFachwahl(101L, "LK", 1);

			assertStatus(() -> assign(ID_KURS, request(101L)), Response.Status.CONFLICT);
			verify(leistungsdatenRepository, never()).create(ArgumentMatchers.<List<DTOSchuelerLeistungsdaten>>any());

			final var request = request(101L);
			request.nurMitFachwahl = false;
			assign(ID_KURS, request);
			assertThat(captureCreated()).hasSize(1);
		}

		@Test
		@DisplayName("Zu einem Leistungskurs passt nur die Wahl als Leistungskurs, zu einem Zusatzkurs nur die Wahl als Zusatzkurs")
		void fachwahlMatchesLkAndZk() {
			addSchueler(101L, null, "Q1", 2);
			addSchueler(102L, null, "Q1", 2);
			addSchueler(103L, null, "Q1", 2);
			addSchueler(104L, null, "Q1", 2);
			addFachwahl(101L, "LK", 1);
			addFachwahl(102L, "S", 3);
			addFachwahl(103L, "M", null);
			addFachwahl(104L, "ZK", null);

			kurs.KursartAllg = "LK";
			final var lk = get(ID_KURS).kandidaten;
			assertThat(lk).extracting(e -> e.hatFachwahl).containsExactly(true, false, false, false);
			assertStatus(() -> assign(ID_KURS, request(102L)), Response.Status.CONFLICT);

			kurs.KursartAllg = "ZK";
			assertThat(get(ID_KURS).kandidaten).extracting(e -> e.hatFachwahl).containsExactly(false, false, false, true);
		}

		@Test
		@DisplayName("Kursart und Abiturfach kommen aus der Fachwahl: schriftlich ergibt in der Q1 GKS, auch beim Abiturfach 3")
		void kursartFromFachwahl() {
			addSchueler(101L, null, "Q1", 2);
			addSchueler(102L, null, "Q1", 2);
			addFachwahl(101L, "S", null);
			addFachwahl(102L, "S", 3);

			assign(ID_KURS, request(101L, 102L));

			final var created = captureCreated();
			assertThat(created).extracting(ld -> ld.Kursart).containsExactly("GKS", "GKS");
			assertThat(created).extracting(ld -> ld.AbiFach).containsExactly(null, "3");
		}

	}

	@Nested
	@DisplayName("4 Differenzierungskurs")
	class Differenzierungskurs {

		@BeforeEach
		void setUpDifferenzierungskurs() {
			kurs.KursartAllg = "DK";
		}

		@Test
		@DisplayName("Neue Schüler eines Differenzierungskurses erhalten die Kursart des Vorjahres, sonst G")
		void previousYearOrG() {
			addSchueler(101L, ID_JAHRGANG, "09", 2);
			addSchueler(102L, ID_JAHRGANG, "09", 2);
			mockKursartPreviousYear(101L, "E");

			assign(ID_KURS, request(101L, 102L));

			assertThat(captureCreated()).extracting(ld -> ld.Kursart).containsExactly("E", "G");
		}

		@Test
		@DisplayName("Die Kursart der Schüler im Kurs lässt sich auf E oder G setzen")
		void switchKursart() {
			final var ld = addLeistung(addSchueler(100L, ID_JAHRGANG, "09", 2), ID_KURS, "G");
			final var request = request(100L);
			request.kursart = "E";

			setKursart(ID_KURS, request);

			assertThat(ld.Kursart).isEqualTo("E");
			request.kursart = "GKM";
			assertStatus(() -> setKursart(ID_KURS, request), Response.Status.BAD_REQUEST);
		}

		@Test
		@DisplayName("Bei einem E-Kurs folgt die Kursart dem Kurs, bei einem Kurs, der kein Differenzierungskurs ist, ist das Setzen mit 400 abgelehnt")
		void kursartFollowsKurs() {
			kurs.KursartAllg = "E";
			final var ld = addLeistung(addSchueler(101L, ID_JAHRGANG, "09", 2), ID_KURS_OTHER, "G");
			ld.KursartAllg = "DK";

			assign(ID_KURS, request(101L));

			assertThat(ld.Kursart).isEqualTo("E");
			final var request = request(101L);
			request.kursart = "G";
			assertStatus(() -> setKursart(ID_KURS, request), Response.Status.BAD_REQUEST);
		}

	}

	@Nested
	@DisplayName("5 Entfernen")
	class Remove {

		@Test
		@DisplayName("Ohne erfasste Daten wird nur der Kurs gelöst, die Leistungsdaten bleiben")
		void withoutRecordedData() {
			final var ld = addLeistung(addSchueler(100L, ID_JAHRGANG, "09", 2), ID_KURS, "E");

			remove(ID_KURS, request(100L));

			assertThat(ld.Kurs_ID).isNull();
			verify(leistungsdatenRepository, never()).delete(anyCollection());
		}

		@Test
		@DisplayName("Mit erfassten Daten ist das Entfernen gesperrt (409), ohne Sperre wird der Kurs gelöst")
		void withRecordedData() {
			final var withNote = addLeistung(addSchueler(100L, ID_JAHRGANG, "09", 2), ID_KURS, "E");
			withNote.NotenKrz = "2";
			final var withMahnung = addLeistung(addSchueler(101L, ID_JAHRGANG, "09", 2), ID_KURS, "E");
			withMahnung.Warnung = true;
			final var withTeilleistung = addLeistung(addSchueler(102L, ID_JAHRGANG, "09", 2), ID_KURS, "E");
			when(leistungsdatenRepository.findIdsWithTeilleistungsnoten(anyCollection())).thenReturn(List.of(withTeilleistung.ID));

			for (final long id : List.of(100L, 101L, 102L)) {
				assertStatus(() -> remove(ID_KURS, request(id)), Response.Status.CONFLICT);
			}
			assertThat(List.of(withNote, withMahnung, withTeilleistung)).allSatisfy(ld -> assertThat(ld.Kurs_ID).isEqualTo(ID_KURS));

			final var request = request(100L, 101L, 102L);
			request.sperreBeiErfasstenDaten = false;
			remove(ID_KURS, request);
			assertThat(List.of(withNote, withMahnung, withTeilleistung)).allSatisfy(ld -> assertThat(ld.Kurs_ID).isNull());
		}

	}

	@Nested
	@DisplayName("5a Schüler entfernen und Leistungsdaten löschen")
	class RemoveWithLeistungsdaten {

		private KursSchuelerZuordnungRequest requestDelete(final Long... idsSchueler) {
			final var request = request(idsSchueler);
			request.leistungsdatenLoeschen = true;
			return request;
		}

		@Test
		@DisplayName("Die Leistungsdaten der Schüler im Kurs werden gelöscht, die anderer Schüler nicht")
		void delete() {
			final var ld = addLeistung(addSchueler(100L, ID_JAHRGANG, "09", 2), ID_KURS, "E");
			addLeistung(addSchueler(101L, ID_JAHRGANG, "09", 2), ID_KURS, "E");

			remove(ID_KURS, requestDelete(100L));

			verify(leistungsdatenRepository).delete(List.of(ld));
			verify(leistungsdatenRepository, never()).update(anyCollection());
		}

		@Test
		@DisplayName("Mit erfassten Daten ist das Löschen immer gesperrt (409), auch wenn die Sperre nicht angegeben ist")
		void withRecordedData() {
			final var withNote = addLeistung(addSchueler(100L, ID_JAHRGANG, "09", 2), ID_KURS, "E");
			withNote.NotenKrz = "2";
			addLeistung(addSchueler(101L, ID_JAHRGANG, "09", 2), ID_KURS, "E");
			final var request = requestDelete(100L, 101L);
			request.sperreBeiErfasstenDaten = false;

			assertStatus(() -> remove(ID_KURS, request), Response.Status.CONFLICT);

			assertThat(withNote.Kurs_ID).isEqualTo(ID_KURS);
			verify(leistungsdatenRepository, never()).delete(anyCollection());
		}

	}

	@Nested
	@DisplayName("6 Fehler")
	class Errors {

		@Test
		@DisplayName("Unbekannter Kurs oder Schüler: 404")
		void notFound() {
			assertStatus(() -> get(99L), Response.Status.NOT_FOUND);
			assertStatus(() -> assign(ID_KURS, request(999L)), Response.Status.NOT_FOUND);
		}

		@Test
		@DisplayName("Schüler mit Löschvermerk werden wie in der Liste nicht gefunden: 404 beim Zuordnen, Entfernen und Setzen der Kursart, "
				+ "es wird nichts geändert")
		void withLoeschvermerk() {
			kurs.KursartAllg = "DK";
			final var inKurs = addLeistung(addSchueler(101L, ID_JAHRGANG, "09", 2), ID_KURS, "G");
			final var withoutKurs = addLeistung(addSchueler(102L, ID_JAHRGANG, "09", 2), null, "G");
			schueler.get(101L).hatLoeschvermerk = true;
			schueler.get(102L).hatLoeschvermerk = true;
			final var requestKursart = request(101L);
			requestKursart.kursart = "E";

			assertStatus(() -> assign(ID_KURS, request(102L)), Response.Status.NOT_FOUND);
			assertStatus(() -> remove(ID_KURS, request(101L)), Response.Status.NOT_FOUND);
			assertStatus(() -> setKursart(ID_KURS, requestKursart), Response.Status.NOT_FOUND);
			assertThat(withoutKurs.Kurs_ID).isNull();
			assertThat(inKurs.Kurs_ID).isEqualTo(ID_KURS);
			assertThat(inKurs.Kursart).isEqualTo("G");
		}

		@Test
		@DisplayName("Ohne aktuellen Lernabschnitt in einem Jahrgang des Kurses oder beim Entfernen eines Schülers außerhalb des Kurses: 409")
		void noLernabschnitt() {
			addSchueler(102L, ID_JAHRGANG_OTHER, "10", 2);

			assertStatus(() -> assign(ID_KURS, request(102L)), Response.Status.CONFLICT);
			assertStatus(() -> remove(ID_KURS, request(102L)), Response.Status.CONFLICT);
		}

		@Test
		@DisplayName("Ohne Kompetenz zum Ändern der Leistungsdaten: 403, es wird nichts geändert")
		void missingKompetenz() {
			final var ld = addLeistung(addSchueler(101L, ID_JAHRGANG, "09", 2), null, "E");
			doThrow(new ApiOperationException(Response.Status.FORBIDDEN)).when(kompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(any(Long[].class));

			assertStatus(() -> assign(ID_KURS, request(101L)), Response.Status.FORBIDDEN);
			assertThat(ld.Kurs_ID).isNull();
		}

	}

	@Test
	@DisplayName("7 Die Anzahl der Datenbankzugriffe hängt nicht von der Anzahl der Schüler ab")
	void countDatabaseAccess() {
		kurs.KursartAllg = "DK";
		for (long id = 100; id < 135; id++) {
			addLeistung(addSchueler(id, ID_JAHRGANG, "09", 2), (id < 110) ? ID_KURS : null, "G");
		}
		final var request = request();
		for (long id = 110; id < 130; id++) {
			request.idsSchueler.add(id);
		}

		assign(ID_KURS, request);

		// Beim Zuordnen nur die Lernabschnitte der angefragten Schüler, beim anschließenden Laden die des Jahrgangs und des Kurses
		verify(lernabschnittRepository, times(1)).getMapBySchuelerIDsAndSchuljahreabschnitt(request.idsSchueler.stream().distinct().toList(), ID_ABSCHNITT);
		verify(lernabschnittRepository, times(1)).findListCurrentByJahrgaengeOrKurse(ID_ABSCHNITT, List.of(ID_JAHRGANG), List.of(ID_KURS));
		verify(lernabschnittRepository, never()).findListCurrentBySchuljahresabschnitt(anyLong());
		verify(schuelerRepository, times(1)).existsByIdsWithoutLoeschvermerk(anyCollection());
		verify(schuelerRepository, never()).findListByIds(anyCollection());
		verify(schuelerRepository, times(1)).findMapByIds(anyCollection());
		// Fächer und Kursarten des Vorjahres werden beim Zuordnen nur für neu anzulegende Leistungsdaten benötigt, hier also nur beim Laden
		// für die verbliebenen Kandidaten
		verify(fachRepository, never()).findMapByIds(anyCollection());
		verify(leistungsdatenRepository, times(1)).getMap2DKursartOfLastAbschnitt(anyInt(), anyCollection(), anyCollection(), anyCollection());
		verify(abschnitteRepository, never()).findListBySchuljahre(anyCollection());
		verify(kompetenzService, times(1)).pruefeKompetenzLeistungsdatenAendernKlassen(any(Long[].class));
		verify(leistungsdatenRepository, times(1)).findIdsWithTeilleistungsnoten(anyCollection());
	}

	@Nested
	@DisplayName("8 Umfang der geladenen Daten")
	class DataScope {

		@Test
		@DisplayName("Bei einem Kurs mit Jahrgängen werden nur die Lernabschnitte der Jahrgänge und der Schüler im Kurs geladen")
		void kursWithJahrgaenge() {
			addLeistung(addSchueler(100L, ID_JAHRGANG_OTHER, "10", 2), ID_KURS, "E");
			addSchueler(101L, ID_JAHRGANG, "09", 2);
			addSchueler(102L, ID_JAHRGANG_OTHER, "10", 2);

			final KursSchuelerZuordnung result = get(ID_KURS);

			assertThat(result.schueler).extracting(e -> e.idSchueler).containsExactly(100L);
			assertThat(result.kandidaten).extracting(e -> e.idSchueler).containsExactly(101L);
			verify(lernabschnittRepository).findListCurrentByJahrgaengeOrKurse(ID_ABSCHNITT, List.of(ID_JAHRGANG), List.of(ID_KURS));
			verify(lernabschnittRepository, never()).findListCurrentBySchuljahresabschnitt(anyLong());
			verify(leistungsdatenRepository, never()).findListBySchuljahresabschnittAndFaecher(anyLong(), anyCollection());
			verify(schuelerRepository).findMapByIds(ArgumentMatchers.<Collection<Long>>argThat(ids -> ids.containsAll(List.of(100L, 101L)) && !ids.contains(102L)));
		}

		@Test
		@DisplayName("Bei einem jahrgangsübergreifenden Kurs werden die Leistungsdaten im Fach über den Schuljahresabschnitt geladen, nicht über eine Liste aller Lernabschnitte")
		void kursWithoutJahrgaenge() {
			kurs.Jahrgang_ID = null;
			addLeistung(addSchueler(100L, ID_JAHRGANG, "09", 2), ID_KURS, "E");
			addSchueler(101L, ID_JAHRGANG_OTHER, "10", 2);

			final KursSchuelerZuordnung result = get(ID_KURS);

			assertThat(result.schueler).extracting(e -> e.idSchueler).containsExactly(100L);
			assertThat(result.kandidaten).extracting(e -> e.idSchueler).containsExactly(101L);
			verify(leistungsdatenRepository).findListBySchuljahresabschnittAndFaecher(ID_ABSCHNITT, List.of(ID_FACH));
			verify(leistungsdatenRepository, never()).findListByLernabschnittAndFach(anyCollection(), anyCollection());
		}

		@Test
		@DisplayName("Beim Ändern werden nur die Lernabschnitte der angefragten Schüler geladen, die Existenz der Schüler wird ohne Laden der Schüler geprüft")
		void updateLoadsRequestedSchuelerOnly() {
			addLeistung(addSchueler(100L, ID_JAHRGANG, "09", 2), ID_KURS, "E");
			addSchueler(101L, ID_JAHRGANG, "09", 2);

			remove(ID_KURS, request(100L));

			verify(lernabschnittRepository).getMapBySchuelerIDsAndSchuljahreabschnitt(List.of(100L), ID_ABSCHNITT);
			verify(schuelerRepository).existsByIdsWithoutLoeschvermerk(Set.of(100L));
			verify(schuelerRepository, never()).findListByIds(anyCollection());
			verify(leistungsdatenRepository).findListByLernabschnittAndFach(List.of(1100L), List.of(ID_FACH));
		}

		@Test
		@DisplayName("Die Fachwahlen werden nur für Schüler in einem Halbjahr der gymnasialen Oberstufe geladen")
		void fachwahlenOnlyGost() {
			kurs.KursartAllg = "GK";
			kurs.Jahrgang_ID = null;
			addSchueler(101L, null, "EF", 2);
			addSchueler(102L, null, "Q1", 2);
			addSchueler(103L, null, "09", 2);

			get(ID_KURS);

			verify(fachbelegungenRepository).getMap2DBySchuelerIDAndFachID(
					ArgumentMatchers.<Collection<Long>>argThat(ids -> (ids.size() == 2) && ids.containsAll(List.of(101L, 102L))));
		}

	}

	@Nested
	@DisplayName("9 Mehrere Kurse")
	class MultipleKurse {

		@Test
		@DisplayName("Die Zuordnungen mehrerer Kurse werden in der Reihenfolge der IDs geliefert, je Datentyp mit einer Abfrage für alle Kurse")
		void readMultipleKurse() {
			addLeistung(addSchueler(100L, ID_JAHRGANG, "09", 2), ID_KURS, "E");
			addSchueler(101L, ID_JAHRGANG, "09", 2);
			addSchueler(102L, ID_JAHRGANG_OTHER, "10", 2);

			final List<KursSchuelerZuordnung> result = service.getByKursIds(List.of(ID_KURS_OTHER_FACH, ID_KURS));

			assertThat(result).extracting(z -> z.idKurs).containsExactly(ID_KURS_OTHER_FACH, ID_KURS);
			assertThat(result.getFirst().schueler).isEmpty();
			assertThat(result.getFirst().kandidaten).extracting(e -> e.idSchueler).containsExactly(102L);
			assertThat(result.getLast().schueler).extracting(e -> e.idSchueler).containsExactly(100L);
			assertThat(result.getLast().kandidaten).extracting(e -> e.idSchueler).containsExactly(101L);
			verify(lernabschnittRepository, times(1)).findListCurrentByJahrgaengeOrKurse(eq(ID_ABSCHNITT),
					ArgumentMatchers.<Collection<Long>>argThat(ids -> Set.copyOf(ids).equals(Set.of(ID_JAHRGANG, ID_JAHRGANG_OTHER))),
					ArgumentMatchers.<Collection<Long>>argThat(ids -> Set.copyOf(ids).equals(Set.of(ID_KURS, ID_KURS_OTHER_FACH))));
			verify(leistungsdatenRepository, times(1)).findListByLernabschnittAndFach(anyCollection(),
					ArgumentMatchers.<Collection<Long>>argThat(ids -> Set.copyOf(ids).equals(Set.of(ID_FACH, ID_FACH_OTHER))));
			verify(kurseRepository, times(1)).findMapByIds(List.of(ID_KURS_OTHER_FACH, ID_KURS));
			verify(schuelerRepository, times(1)).findMapByIds(anyCollection());
			verify(jahrgangRepository, times(1)).findMapByIds(anyCollection());
			verify(leistungsdatenRepository, times(1)).findIdsWithTeilleistungsnoten(anyCollection());
		}

		@Test
		@DisplayName("Ist ein jahrgangsübergreifender Kurs dabei, werden alle Lernabschnitte des Schuljahresabschnitts einmal für alle Kurse geladen")
		void readWithKursWithoutJahrgaenge() {
			kurs.Jahrgang_ID = null;
			addSchueler(101L, ID_JAHRGANG, "09", 2);
			addSchueler(102L, ID_JAHRGANG_OTHER, "10", 2);

			final List<KursSchuelerZuordnung> result = service.getByKursIds(List.of(ID_KURS, ID_KURS_OTHER_FACH));

			assertThat(result.getFirst().kandidaten).extracting(e -> e.idSchueler).containsExactly(101L, 102L);
			assertThat(result.getLast().kandidaten).extracting(e -> e.idSchueler).containsExactly(102L);
			verify(lernabschnittRepository, times(1)).findListCurrentBySchuljahresabschnitt(ID_ABSCHNITT);
			verify(lernabschnittRepository, never()).findListCurrentByJahrgaengeOrKurse(anyLong(), anyCollection(), anyCollection());
			verify(leistungsdatenRepository, times(1)).findListBySchuljahresabschnittAndFaecher(eq(ID_ABSCHNITT),
					ArgumentMatchers.<Collection<Long>>argThat(ids -> Set.copyOf(ids).equals(Set.of(ID_FACH, ID_FACH_OTHER))));
		}

		@Test
		@DisplayName("Ein Schüler kann in einer Anfrage Kursen verschiedener Fächer zugeordnet werden, mit einer Prüfung und einem Laden für alle Kurse")
		void assignMultipleKurse() {
			kursOtherFach.Jahrgang_ID = ID_JAHRGANG;
			addSchueler(101L, ID_JAHRGANG, "09", 2);

			final List<KursSchuelerZuordnung> result = service.assign(Map.of(ID_KURS, request(101L), ID_KURS_OTHER_FACH, request(101L)));

			assertThat(captureCreated()).extracting(ld -> ld.Kurs_ID).containsExactlyInAnyOrder(ID_KURS, ID_KURS_OTHER_FACH);
			assertThat(result).extracting(z -> z.idKurs).containsExactlyInAnyOrder(ID_KURS, ID_KURS_OTHER_FACH);
			verify(schuelerRepository, times(1)).existsByIdsWithoutLoeschvermerk(Set.of(101L));
			verify(lernabschnittRepository, times(1)).getMapBySchuelerIDsAndSchuljahreabschnitt(List.of(101L), ID_ABSCHNITT);
			verify(kompetenzService, times(1)).pruefeKompetenzLeistungsdatenAendernKlassen(any(Long[].class));
		}

		@Test
		@DisplayName("Soll ein Schüler in einer Anfrage mehreren Kursen desselben Fachs zugeordnet werden, wird das mit 409 abgelehnt")
		void assignSameFachTwice() {
			kurse.get(ID_KURS_OTHER).Jahrgang_ID = ID_JAHRGANG;
			final var ld = addLeistung(addSchueler(101L, ID_JAHRGANG, "09", 2), null, "E");

			assertStatus(() -> service.assign(Map.of(ID_KURS, request(101L), ID_KURS_OTHER, request(101L))), Response.Status.CONFLICT);

			assertThat(ld.Kurs_ID).isNull();
			verify(leistungsdatenRepository, never()).update(ArgumentMatchers.<List<DTOSchuelerLeistungsdaten>>any());
			verify(leistungsdatenRepository, never()).create(ArgumentMatchers.<List<DTOSchuelerLeistungsdaten>>any());
		}

	}

	@Nested
	@DisplayName("12 Bulk über mehrere Kurse")
	class Bulk {

		@Test
		@DisplayName("T3.2 Beim Zuordnen zu mehreren Kursen mit Schienenkonflikten hängt die Zahl der Datenbankzugriffe nicht von der Zahl der Kurse ab")
		void countDatabaseAccessMultipleKurse() {
			kurs.Schienen = "1";
			kursOtherFach.Jahrgang_ID = ID_JAHRGANG;
			kursOtherFach.Schienen = "2";
			final var conflict1 = new DTOKurs(11L, ID_ABSCHNITT, "KR", 21L);
			conflict1.Schienen = "1";
			final var conflict2 = new DTOKurs(12L, ID_ABSCHNITT, "ER", 22L);
			conflict2.Schienen = "2";
			kurse.putAll(Map.of(11L, conflict1, 12L, conflict2));
			for (long id = 100; id < 110; id++) {
				addSchueler(id, ID_JAHRGANG, "09", 2);
			}
			final var request1 = request(100L, 101L, 102L);
			request1.idsKurseSchienenkonflikt.add(11L);
			final var request2 = request(103L, 104L, 105L);
			request2.idsKurseSchienenkonflikt.add(12L);

			service.assign(Map.of(ID_KURS, request1, ID_KURS_OTHER_FACH, request2));

			verify(kurseRepository, times(1)).findMapByIds(ArgumentMatchers.<Collection<Long>>argThat(ids -> ids.size() == 4));
			verify(lernabschnittRepository, times(1)).getMapBySchuelerIDsAndSchuljahreabschnitt(anyCollection(), eq(ID_ABSCHNITT));
			verify(leistungsdatenRepository, times(1)).findListByLernabschnittAndFach(anyCollection(),
					ArgumentMatchers.<Collection<Long>>argThat(ids -> Set.copyOf(ids).equals(Set.of(ID_FACH, ID_FACH_OTHER, 21L, 22L))));
			verify(schuelerRepository, times(1)).existsByIdsWithoutLoeschvermerk(anyCollection());
			verify(kompetenzService, times(1)).pruefeKompetenzLeistungsdatenAendernKlassen(any(Long[].class));
			verify(leistungsdatenRepository, times(1)).create(ArgumentMatchers.<List<DTOSchuelerLeistungsdaten>>any());
		}

		@Test
		@DisplayName("T3.3 Schlägt die Prüfung bei einem Kurs fehl, wird bei keinem Kurs etwas geändert")
		void allOrNothing() {
			final var ld = addLeistung(addSchueler(101L, ID_JAHRGANG, "09", 2), null, "E");
			addSchueler(102L, ID_JAHRGANG, "09", 2);

			assertStatus(() -> service.assign(Map.of(ID_KURS, request(101L), ID_KURS_OTHER_FACH, request(102L))), Response.Status.CONFLICT);

			assertThat(ld.Kurs_ID).isNull();
			verify(leistungsdatenRepository, never()).update(ArgumentMatchers.<List<DTOSchuelerLeistungsdaten>>any());
			verify(leistungsdatenRepository, never()).create(ArgumentMatchers.<List<DTOSchuelerLeistungsdaten>>any());
		}

		@Test
		@DisplayName("T3.4 Ein unbekannter Kurs unter mehreren ergibt 404, ohne Kompetenz 403")
		void errors() {
			addSchueler(101L, ID_JAHRGANG, "09", 2);

			assertStatus(() -> service.getByKursIds(List.of(ID_KURS, 99L)), Response.Status.NOT_FOUND);
			assertStatus(() -> service.remove(Map.of(ID_KURS, request(101L), 99L, request(101L))), Response.Status.NOT_FOUND);
			doThrow(new ApiOperationException(Response.Status.FORBIDDEN)).when(kompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(any(Long[].class));
			kursOtherFach.Jahrgang_ID = ID_JAHRGANG;
			assertStatus(() -> service.assign(Map.of(ID_KURS, request(101L), ID_KURS_OTHER_FACH, request(101L))), Response.Status.FORBIDDEN);
			verify(leistungsdatenRepository, never()).create(ArgumentMatchers.<List<DTOSchuelerLeistungsdaten>>any());
		}

	}

	@Nested
	@DisplayName("11 Schienenkonflikte")
	class Schienenkonflikte {

		private static final long ID_KURS_X = ID_KURS_OTHER_FACH;
		private static final long ID_KURS_Z = 4L;
		private static final long ID_FACH_Z = 9L;

		private DTOKurs kursX;

		/** Kurs Y (Fach 5) liegt in Schiene 2, Kurs X (Fach 6) in den Schienen 1 und 2, Kurs Z (Fach 9) in Schiene 1. */
		@BeforeEach
		void setUpSchienen() {
			kurs.Schienen = "2";
			kursX = kursOtherFach;
			kursX.Jahrgang_ID = ID_JAHRGANG;
			kursX.Schienen = "1,2";
			final var kursZ = new DTOKurs(ID_KURS_Z, ID_ABSCHNITT, "KR", ID_FACH_Z);
			kursZ.KursartAllg = "PUK";
			kursZ.Jahrgang_ID = ID_JAHRGANG;
			kursZ.Schienen = "1";
			kurse.put(ID_KURS_Z, kursZ);
		}

		private DTOSchuelerLeistungsdaten addLeistungInFach(final DTOSchuelerLernabschnittsdaten la, final long idKurs, final long idFach) {
			final var ld = addLeistung(la, idKurs, "PUK");
			ld.Fach_ID = idFach;
			return ld;
		}

		private KursSchuelerZuordnungRequest requestWithSchienenkonflikte(final long idSchueler, final boolean sperreBeiErfasstenDaten, final Long... idsKurseSchienenkonflikt) {
			final var request = request(idSchueler);
			request.sperreBeiErfasstenDaten = sperreBeiErfasstenDaten;
			request.idsKurseSchienenkonflikt.addAll(List.of(idsKurseSchienenkonflikt));
			return request;
		}

		@SuppressWarnings("unchecked")
		private List<DTOSchuelerLeistungsdaten> captureDeleted() {
			final ArgumentCaptor<List<DTOSchuelerLeistungsdaten>> captor = ArgumentCaptor.forClass(List.class);
			verify(leistungsdatenRepository).delete(captor.capture());
			return captor.getValue();
		}

		@Test
		@DisplayName("T2.1 Schüler in Z, Zuordnung zu Y: Z hat keine gemeinsame Schiene mit Y, der Schüler bleibt in Z")
		void staysInZ() {
			final var la = addSchueler(101L, ID_JAHRGANG, "09", 2);
			final var inZ = addLeistungInFach(la, ID_KURS_Z, ID_FACH_Z);

			assign(ID_KURS, requestWithSchienenkonflikte(101L, true, ID_KURS_X));

			assertThat(inZ.Kurs_ID).isEqualTo(ID_KURS_Z);
			assertThat(captureCreated()).singleElement().satisfies(ld -> assertThat(ld.Kurs_ID).isEqualTo(ID_KURS));
			verify(leistungsdatenRepository, never()).delete(anyCollection());
		}

		@Test
		@DisplayName("T2.2 Schüler in X, Zuordnung zu Y: X wird aufgelöst, die Leistungsdaten im anderen Fach ohne erfasste Daten werden gelöscht")
		void leavesX() {
			final var la = addSchueler(101L, ID_JAHRGANG, "09", 2);
			final var inX = addLeistungInFach(la, ID_KURS_X, ID_FACH_OTHER);

			assign(ID_KURS, requestWithSchienenkonflikte(101L, true, ID_KURS_X));

			assertThat(captureDeleted()).containsExactly(inX);
			assertThat(captureCreated()).singleElement().satisfies(ld -> assertThat(ld.Kurs_ID).isEqualTo(ID_KURS));
			verify(kurseRepository, times(1)).findMapByIds(List.of(ID_KURS, ID_KURS_X));
		}

		@Test
		@DisplayName("T2.3 Schüler in Y und Z, Zuordnung zu X: Y und Z werden beide aufgelöst")
		void leavesYAndZ() {
			final var la = addSchueler(101L, ID_JAHRGANG, "09", 2);
			final var inY = addLeistung(la, ID_KURS, "E");
			final var inZ = addLeistungInFach(la, ID_KURS_Z, ID_FACH_Z);

			assign(ID_KURS_X, requestWithSchienenkonflikte(101L, true, ID_KURS, ID_KURS_Z));

			assertThat(captureDeleted()).containsExactlyInAnyOrder(inY, inZ);
			assertThat(captureCreated()).singleElement().satisfies(ld -> assertThat(ld.Kurs_ID).isEqualTo(ID_KURS_X));
		}

		@Test
		@DisplayName("T2.4 Erfasste Daten in X: mit Sperre 409 und keine Änderung, ohne Sperre wird nur der Kurs gelöst")
		void recordedDataInX() {
			final var la = addSchueler(101L, ID_JAHRGANG, "09", 2);
			final var inX = addLeistungInFach(la, ID_KURS_X, ID_FACH_OTHER);
			inX.NotenKrz = "3";

			assertStatus(() -> assign(ID_KURS, requestWithSchienenkonflikte(101L, true, ID_KURS_X)), Response.Status.CONFLICT);
			assertThat(inX.Kurs_ID).isEqualTo(ID_KURS_X);
			verify(leistungsdatenRepository, never()).delete(anyCollection());
			verify(leistungsdatenRepository, never()).update(ArgumentMatchers.<List<DTOSchuelerLeistungsdaten>>any());
			verify(leistungsdatenRepository, never()).create(ArgumentMatchers.<List<DTOSchuelerLeistungsdaten>>any());

			assign(ID_KURS, requestWithSchienenkonflikte(101L, false, ID_KURS_X));
			assertThat(inX.Kurs_ID).isNull();
			assertThat(inX.NotenKrz).isEqualTo("3");
			verify(leistungsdatenRepository, never()).delete(anyCollection());
			assertThat(captureCreated()).singleElement().satisfies(ld -> assertThat(ld.Kurs_ID).isEqualTo(ID_KURS));
		}

		@Test
		@DisplayName("T2.5 Konfliktkurs im selben Fach: normaler Kurswechsel, auch bei „zusätzlich anlegen“, die Daten bleiben")
		void sameFach() {
			final var kursSameFach = kurse.get(ID_KURS_OTHER);
			kursSameFach.Jahrgang_ID = ID_JAHRGANG;
			kursSameFach.Schienen = "2";
			final var inOther = addLeistung(addSchueler(101L, ID_JAHRGANG, "09", 2), ID_KURS_OTHER, "G");
			inOther.NotenKrz = "3";
			final var request = requestWithSchienenkonflikte(101L, false, ID_KURS_OTHER);
			request.kurswechsel = false;

			assign(ID_KURS, request);

			assertThat(inOther.Kurs_ID).isEqualTo(ID_KURS);
			assertThat(inOther.NotenKrz).isEqualTo("3");
			verify(leistungsdatenRepository, never()).delete(anyCollection());
			verify(leistungsdatenRepository, never()).create(ArgumentMatchers.<List<DTOSchuelerLeistungsdaten>>any());
		}

		@Test
		@DisplayName("T2.6 Ein mitgeschickter Kurs ohne gemeinsame Schiene mit dem Zielkurs oder der Zielkurs selbst: 400")
		void withoutSharedSchiene() {
			final var la = addSchueler(101L, ID_JAHRGANG, "09", 2);
			final var inZ = addLeistungInFach(la, ID_KURS_Z, ID_FACH_Z);

			assertStatus(() -> assign(ID_KURS, requestWithSchienenkonflikte(101L, false, ID_KURS_Z)), Response.Status.BAD_REQUEST);
			assertStatus(() -> assign(ID_KURS, requestWithSchienenkonflikte(101L, false, ID_KURS)), Response.Status.BAD_REQUEST);
			assertThat(inZ.Kurs_ID).isEqualTo(ID_KURS_Z);
			verify(leistungsdatenRepository, never()).delete(anyCollection());
		}

		@Test
		@DisplayName("Ein mitgeschickter Kurs mit derselben Schiene aus einem anderen Schuljahresabschnitt: 400")
		void sameSchieneInOtherAbschnitt() {
			final long idAbschnittOther = ID_ABSCHNITT + 1;
			final var abschnittOther = new DTOSchuljahresabschnitte(idAbschnittOther, SCHULJAHR, 2);
			when(abschnitteRepository.findMapByIds(anyCollection()))
					.thenAnswer(i -> filterByIds(Map.of(ID_ABSCHNITT, abschnitt, idAbschnittOther, abschnittOther), i.getArgument(0)));
			final var kursOther = new DTOKurs(ID_KURS_X, idAbschnittOther, "PH-E1", ID_FACH_OTHER);
			kursOther.KursartAllg = "PUK";
			kursOther.Jahrgang_ID = ID_JAHRGANG;
			kursOther.Schienen = kurs.Schienen;
			kurse.put(ID_KURS_X, kursOther);
			addSchueler(101L, ID_JAHRGANG, "09", 2);

			assertStatus(() -> assign(ID_KURS, requestWithSchienenkonflikte(101L, false, ID_KURS_X)), Response.Status.BAD_REQUEST);
			verify(leistungsdatenRepository, never()).create(ArgumentMatchers.<List<DTOSchuelerLeistungsdaten>>any());
		}

		@Test
		@DisplayName("T2.7 Kurs ohne Schiene: es wird nichts aufgelöst, ein mitgeschickter Konfliktkurs ergibt 400")
		void kursWithoutSchiene() {
			kurs.Schienen = null;
			final var la = addSchueler(101L, ID_JAHRGANG, "09", 2);
			final var inX = addLeistungInFach(la, ID_KURS_X, ID_FACH_OTHER);

			assertStatus(() -> assign(ID_KURS, requestWithSchienenkonflikte(101L, false, ID_KURS_X)), Response.Status.BAD_REQUEST);
			assign(ID_KURS, requestWithSchienenkonflikte(101L, false));

			assertThat(inX.Kurs_ID).isEqualTo(ID_KURS_X);
			verify(leistungsdatenRepository, never()).delete(anyCollection());
		}

	}

	@Nested
	@DisplayName("10 Kursarten der gymnasialen Oberstufe")
	class KursartenGost {

		private final HashMap2D<Long, Long, DTOGostSchuelerFachbelegungen> fachwahlen = new HashMap2D<>();

		@BeforeEach
		void setUpGost() {
			kurs.KursartAllg = "GK";
			kurs.Jahrgang_ID = null;
			when(fachbelegungenRepository.getMap2DBySchuelerIDAndFachID(anyCollection())).thenReturn(fachwahlen);
		}

		private DTOGostSchuelerFachbelegungen addFachwahl(final long idSchueler, final String kursart, final Integer abiturfach) {
			final var fb = new DTOGostSchuelerFachbelegungen(idSchueler, ID_FACH);
			fb.EF1_Kursart = kursart;
			fb.EF2_Kursart = kursart;
			fb.Q11_Kursart = kursart;
			fb.Q12_Kursart = kursart;
			fb.Q21_Kursart = kursart;
			fb.Q22_Kursart = kursart;
			fb.AbiturFach = abiturfach;
			fachwahlen.put(idSchueler, ID_FACH, fb);
			return fb;
		}

		private DTOSchuelerLeistungsdaten addSchuelerInKurs(final long idSchueler, final String kursart, final String kursartAllg) {
			return addSchuelerInKurs(idSchueler, "Q2", kursart, kursartAllg);
		}

		private DTOSchuelerLeistungsdaten addSchuelerInKurs(final long idSchueler, final String jahrgang, final String kursart, final String kursartAllg) {
			final var ld = addLeistung(addSchueler(idSchueler, null, jahrgang, 2), ID_KURS, kursart);
			ld.KursartAllg = kursartAllg;
			return ld;
		}

		private KursSchuelerZuordnungRequest requestKursart(final String kursart, final boolean nurMitFachwahl, final Long... idsSchueler) {
			final var request = request(idsSchueler);
			request.kursart = kursart;
			request.nurMitFachwahl = nurMitFachwahl;
			return request;
		}

		@Test
		@DisplayName("Die Kursarten zum Umschalten: E/G beim Differenzierungskurs, GKM/GKS/AB3/AB4 beim Grundkurs, LK1/LK2 beim Leistungskurs, sonst keine")
		void kursarten() {
			addSchueler(101L, null, "Q2", 2);
			assertThat(get(ID_KURS).kursarten).containsExactly("GKM", "GKS", "AB3", "AB4");
			kurs.KursartAllg = "LK";
			assertThat(get(ID_KURS).kursarten).containsExactly("LK1", "LK2");
			kurs.KursartAllg = "DK";
			assertThat(get(ID_KURS).kursarten).containsExactly("E", "G");
			kurs.KursartAllg = "ZK";
			assertThat(get(ID_KURS).kursarten).isEmpty();
			kurs.KursartAllg = "E";
			assertThat(get(ID_KURS).kursarten).isEmpty();
		}

		@Test
		@DisplayName("AB5 gibt es beim Grundkurs erst, wenn die Kursart im Schuljahr gültig ist")
		void kursartenWithAB5() {
			addSchueler(101L, null, "Q2", 2);
			abschnitt.Jahr = 2028;

			assertThat(get(ID_KURS).kursarten).containsExactly("GKM", "GKS", "AB3", "AB4", "AB5");
		}

		@Test
		@DisplayName("Die Kursart der Fachwahl wird gemeldet: in der Q2 schriftlich ergibt GKS, Abiturfach 3 AB3, mündlich GKM, als Leistungskurs LK1 bzw. LK2")
		void kursartFachwahl() {
			addSchueler(101L, null, "Q2", 2);
			addSchueler(102L, null, "Q2", 2);
			addSchueler(103L, null, "Q2", 2);
			addSchueler(104L, null, "Q2", 2);
			addFachwahl(101L, "S", null);
			addFachwahl(102L, "S", 3);
			addFachwahl(103L, "M", null);
			addFachwahl(104L, "LK", 2);

			final KursSchuelerZuordnung result = get(ID_KURS);

			assertThat(find(result.kandidaten, 101L).kursartFachwahl).isEqualTo("GKS");
			assertThat(find(result.kandidaten, 102L).kursartFachwahl).isEqualTo("AB3");
			assertThat(find(result.kandidaten, 103L).kursartFachwahl).isEqualTo("GKM");
			assertThat(find(result.kandidaten, 104L).kursartFachwahl).isNull();
			kurs.KursartAllg = "LK";
			assertThat(find(get(ID_KURS).kandidaten, 104L).kursartFachwahl).isEqualTo("LK2");
		}

		@Test
		@DisplayName("AB3 und AB4 werden bei einem Grundkurs nur gemeldet, wenn Schüler der Q2 im Kurs oder unter den Kandidaten sind")
		void kursartenOnlyWithQ2() {
			addSchueler(101L, null, "Q1", 2);
			assertThat(get(ID_KURS).kursarten).containsExactly("GKM", "GKS");

			addSchueler(102L, null, "Q2", 2);
			assertThat(get(ID_KURS).kursarten).containsExactly("GKM", "GKS", "AB3", "AB4");
		}

		@ParameterizedTest(name = "{0}.{1}, Fachwahl {2}, Abiturfach {3}: {4}")
		@CsvSource({
				"EF, 1, M, 3, GKM", "EF, 2, S, 3, GKS", "EF, 1, AT, , GKM", "EF, 1, S, , GKS",
				"Q1, 1, S, 3, GKS", "Q1, 2, S, 4, GKS", "Q1, 1, M, , GKM", "Q1, 2, S, 5, GKS",
				"Q2, 1, S, 3, AB3", "Q2, 1, S, 4, AB4", "Q2, 1, M, 4, GKM", "Q2, 1, S, , GKS", "Q2, 1, M, , GKM", "Q2, 1, S, 5, GKS",
				"Q2, 2, S, 3, AB3", "Q2, 2, M, 4, AB4", "Q2, 2, S, , GKS", "Q2, 2, M, , GKM", "Q2, 2, AT, 4, GKM" })
		@DisplayName("Die Kursart nach der Fachwahl entspricht der Blockung: AB3 bis AB5 erst in der Q2, das Abiturfach wird ab der Q1 übernommen")
		void kursartByHalbjahr(final String jahrgang, final int halbjahr, final String fachwahl, final Integer abiturfach, final String expected) {
			abschnitt.Abschnitt = halbjahr;
			addSchueler(101L, null, jahrgang, 2);
			addFachwahl(101L, fachwahl, abiturfach);

			final String expectedAbiturfach = ((abiturfach == null) || "EF".equals(jahrgang)) ? null : abiturfach.toString();

			final var kandidat = find(get(ID_KURS).kandidaten, 101L);
			assertThat(kandidat.kursartFachwahl).isEqualTo(expected);
			assertThat(kandidat.abiturfach).isEqualTo(expectedAbiturfach);
			assign(ID_KURS, request(101L));

			assertThat(captureCreated()).singleElement().satisfies(ld -> {
				assertThat(ld.Kursart).isEqualTo(expected);
				assertThat(ld.AbiFach).isEqualTo(expectedAbiturfach);
			});
		}

		@Test
		@DisplayName("Das 5. Abiturfach ergibt in der Q2 AB5, sobald die Kursart gültig ist, in der Q1 GKS")
		void kursartAB5ByHalbjahr() {
			abschnitt.Jahr = 2028;
			addSchueler(101L, null, "Q2", 2);
			addSchueler(102L, null, "Q1", 2);
			addFachwahl(101L, "S", 5);
			addFachwahl(102L, "S", 5);

			final var kandidaten = get(ID_KURS).kandidaten;

			assertThat(find(kandidaten, 101L).kursartFachwahl).isEqualTo("AB5");
			assertThat(find(kandidaten, 102L).kursartFachwahl).isEqualTo("GKS");
		}

		@ParameterizedTest(name = "Fachwahl {0}, Abiturfach {1}: {2}")
		@CsvSource({ ", 3, GKS", ", 4, GKS", ", 5, GKS", ", , GKM", "M, 3, GKM", "S, 3, GKS" })
		@DisplayName("In der Q1 ergibt ein eingetragenes Abiturfach 3 bis 5 ohne Fachwahl GKS, sonst gilt die Fachwahl")
		void abiturfachInQ1(final String fachwahl, final String abiturfach, final String expected) {
			final var ld = addLeistung(addSchueler(100L, null, "Q1", 2), null, "LK1");
			ld.KursartAllg = "LK";
			ld.AbiFach = abiturfach;
			if (fachwahl != null) {
				addFachwahl(100L, fachwahl, null);
			}

			assign(ID_KURS, requestKursart(null, false, 100L));

			assertThat(ld.Kursart).isEqualTo(expected);
			assertThat(ld.AbiFach).isEqualTo(abiturfach);
		}

		@ParameterizedTest
		@ValueSource(strings = { "GKM", "GKS" })
		@DisplayName("In der EF entfernt das Setzen von GKM und GKS ein eingetragenes Abiturfach")
		void removesAbiturfachInEF(final String kursart) {
			final var ld = addSchuelerInKurs(100L, "EF", "GKM", "GK");
			ld.AbiFach = "3";

			setKursart(ID_KURS, requestKursart(kursart, false, 100L));

			assertThat(ld.Kursart).isEqualTo(kursart);
			assertThat(ld.AbiFach).isNull();
		}

		@Test
		@DisplayName("In der EF wird beim Wechsel in einen Grundkurs ein eingetragenes Abiturfach entfernt")
		void assignRemovesAbiturfachInEF() {
			final var ld = addLeistung(addSchueler(100L, null, "EF", 2), null, "PUK");
			ld.AbiFach = "3";

			assign(ID_KURS, requestKursart(null, false, 100L));

			assertThat(ld.Kursart).isEqualTo("GKM");
			assertThat(ld.AbiFach).isNull();
		}

		@Test
		@DisplayName("In der EF wird beim Zuordnen einer Grundkurs-Leistung ohne Kurs kein Abiturfach aus der Fachwahl übernommen")
		void assignKeepsAbiturfachEmptyInEF() {
			final var ld = addLeistung(addSchueler(100L, null, "EF", 2), null, "GKM");
			ld.KursartAllg = "GK";
			addFachwahl(100L, "M", 3);

			assign(ID_KURS, requestKursart(null, false, 100L));

			assertThat(ld.Kurs_ID).isEqualTo(ID_KURS);
			assertThat(ld.AbiFach).isNull();
		}

		@Test
		@DisplayName("In der EF ist ein Leistungskurs weder beim Zuordnen noch beim Setzen der Kursart zulässig: 400, es wird nichts geändert")
		void rejectsLeistungskursInEF() {
			kurs.KursartAllg = "LK";
			final var ld = addSchuelerInKurs(100L, "EF", "LK1", "LK");
			addSchueler(101L, null, "EF", 2);
			addSchueler(102L, null, "Q1", 2);

			assertStatus(() -> assign(ID_KURS, requestKursart(null, false, 101L, 102L)), Response.Status.BAD_REQUEST);
			assertStatus(() -> setKursart(ID_KURS, requestKursart("LK2", false, 100L)), Response.Status.BAD_REQUEST);

			assertThat(ld.Kursart).isEqualTo("LK1");
			verify(leistungsdatenRepository, never()).create(anyCollection());
			verify(leistungsdatenRepository, never()).update(anyCollection());
		}

		@Test
		@DisplayName("In der Q1 bleibt das Abiturfach beim Setzen von GKM und GKS erhalten")
		void keepsAbiturfachInQ1() {
			final var ld = addSchuelerInKurs(100L, "Q1", "GKM", "GK");
			ld.AbiFach = "3";

			setKursart(ID_KURS, requestKursart("GKS", false, 100L));
			assertThat(ld.Kursart).isEqualTo("GKS");
			assertThat(ld.AbiFach).isEqualTo("3");

			setKursart(ID_KURS, requestKursart("GKM", false, 100L));
			assertThat(ld.Kursart).isEqualTo("GKM");
			assertThat(ld.AbiFach).isEqualTo("3");
		}

		@ParameterizedTest
		@ValueSource(strings = { "EF", "Q1" })
		@DisplayName("AB3 ist in EF und Q1 weder beim Setzen der Kursart noch beim Zuordnen zulässig, auch ohne Prüfung der Fachwahl: 400")
		void rejectsAbiturKursartBeforeQ2(final String jahrgang) {
			final var ld = addSchuelerInKurs(100L, jahrgang, "GKS", "GK");
			addSchuelerInKurs(101L, "GKS", "GK");
			addSchueler(102L, null, jahrgang, 2);

			assertStatus(() -> setKursart(ID_KURS, requestKursart("AB3", false, 100L, 101L)), Response.Status.BAD_REQUEST);
			assertStatus(() -> assign(ID_KURS, requestKursart("AB3", false, 102L)), Response.Status.BAD_REQUEST);

			assertThat(ld.Kursart).isEqualTo("GKS");
			verify(leistungsdatenRepository, never()).update(ArgumentMatchers.<List<DTOSchuelerLeistungsdaten>>any());
			verify(leistungsdatenRepository, never()).create(ArgumentMatchers.<List<DTOSchuelerLeistungsdaten>>any());
		}

		@Test
		@DisplayName("T1.1 Grundkurs in der Q2: GKM, GKS, AB3 und AB4 setzen die Kursart, das Abiturfach wird leer, 3 bzw. 4")
		void setGrundkursart() {
			final var ld = addSchuelerInKurs(100L, "GKM", "GK");

			for (final var expected : List.of(List.of("AB3", "3"), List.of("GKS", ""), List.of("AB4", "4"), List.of("GKM", ""))) {
				setKursart(ID_KURS, requestKursart(expected.getFirst(), false, 100L));
				assertThat(ld.Kursart).isEqualTo(expected.getFirst());
				assertThat(ld.AbiFach).isEqualTo(expected.getLast().isEmpty() ? null : expected.getLast());
				assertThat(ld.KursartAllg).isEqualTo("GK");
			}
		}

		@Test
		@DisplayName("T1.2 AB5 ist nur zulässig, wenn die Kursart im Schuljahr gültig ist, sonst 400")
		void setAB5() {
			final var ld = addSchuelerInKurs(100L, "GKS", "GK");

			assertStatus(() -> setKursart(ID_KURS, requestKursart("AB5", false, 100L)), Response.Status.BAD_REQUEST);
			assertThat(ld.Kursart).isEqualTo("GKS");

			abschnitt.Jahr = 2028;
			setKursart(ID_KURS, requestKursart("AB5", false, 100L));
			assertThat(ld.Kursart).isEqualTo("AB5");
			assertThat(ld.AbiFach).isEqualTo("5");
		}

		@Test
		@DisplayName("T1.3 Leistungskurs: LK1 und LK2 setzen das Abiturfach 1 bzw. 2")
		void setLeistungskursart() {
			kurs.KursartAllg = "LK";
			final var ld = addSchuelerInKurs(100L, "LK1", "LK");
			ld.AbiFach = "1";

			setKursart(ID_KURS, requestKursart("LK2", false, 100L));
			assertThat(ld.Kursart).isEqualTo("LK2");
			assertThat(ld.AbiFach).isEqualTo("2");

			setKursart(ID_KURS, requestKursart("LK1", false, 100L));
			assertThat(ld.Kursart).isEqualTo("LK1");
			assertThat(ld.AbiFach).isEqualTo("1");
		}

		@Test
		@DisplayName("T1.4 Eine Kursart, die nicht zum Kurs passt, wird mit 400 abgelehnt")
		void invalidKursart() {
			addSchuelerInKurs(100L, "GKM", "GK");

			assertStatus(() -> setKursart(ID_KURS, requestKursart("LK1", false, 100L)), Response.Status.BAD_REQUEST);
			assertStatus(() -> setKursart(ID_KURS, requestKursart("E", false, 100L)), Response.Status.BAD_REQUEST);
			kurs.KursartAllg = "DK";
			assertStatus(() -> setKursart(ID_KURS, requestKursart("AB3", false, 100L)), Response.Status.BAD_REQUEST);
			kurs.KursartAllg = "ZK";
			assertStatus(() -> setKursart(ID_KURS, requestKursart("ZK", false, 100L)), Response.Status.BAD_REQUEST);
			verify(leistungsdatenRepository, never()).update(ArgumentMatchers.<List<DTOSchuelerLeistungsdaten>>any());
		}

		@Test
		@DisplayName("T1.5 Fachwahl muss passen: Weicht die Kursart von der Fachwahl ab, gibt es 409, ohne Prüfung wird sie gesetzt")
		void kursartMustMatchFachwahl() {
			final var ld = addSchuelerInKurs(100L, "AB3", "GK");
			ld.AbiFach = "3";
			addFachwahl(100L, "S", 3);

			assertStatus(() -> setKursart(ID_KURS, requestKursart("GKM", true, 100L)), Response.Status.CONFLICT);
			assertThat(ld.Kursart).isEqualTo("AB3");

			setKursart(ID_KURS, requestKursart("GKM", false, 100L));
			assertThat(ld.Kursart).isEqualTo("GKM");
			assertThat(ld.AbiFach).isNull();

			setKursart(ID_KURS, requestKursart("AB3", true, 100L));
			assertThat(ld.Kursart).isEqualTo("AB3");
		}

		@Test
		@DisplayName("T1.6 Die Fachwahl in der Laufbahnplanung bleibt unverändert")
		void fachwahlUnchanged() {
			addSchuelerInKurs(100L, "AB3", "GK").AbiFach = "3";
			final var fb = addFachwahl(100L, "S", 3);

			setKursart(ID_KURS, requestKursart("GKS", false, 100L));

			assertThat(fb.Q21_Kursart).isEqualTo("S");
			assertThat(fb.AbiturFach).isEqualTo(3);
		}

		@Test
		@DisplayName("T1.7 Sind Daten erfasst, bleibt das Setzen der Kursart erlaubt")
		void withRecordedData() {
			final var ld = addSchuelerInKurs(100L, "GKM", "GK");
			ld.NotenKrz = "10";

			setKursart(ID_KURS, requestKursart("GKS", false, 100L));

			assertThat(ld.Kursart).isEqualTo("GKS");
			assertThat(ld.NotenKrz).isEqualTo("10");
		}

		@Test
		@DisplayName("Zuordnen mit Kursart: die Leistungsdaten bekommen die angegebene Kursart, bei abweichender Fachwahl und Prüfung 409")
		void assignWithKursart() {
			addSchueler(101L, null, "Q2", 2);
			addFachwahl(101L, "S", 3);

			assertStatus(() -> assign(ID_KURS, requestKursart("GKS", true, 101L)), Response.Status.CONFLICT);
			verify(leistungsdatenRepository, never()).create(ArgumentMatchers.<List<DTOSchuelerLeistungsdaten>>any());

			assign(ID_KURS, requestKursart("GKS", false, 101L));
			assertThat(captureCreated()).singleElement().satisfies(ld -> {
				assertThat(ld.Kursart).isEqualTo("GKS");
				assertThat(ld.AbiFach).isNull();
			});
		}

		@Test
		@DisplayName("Zuordnen mit Kursart: auch vorhandene Leistungsdaten im Fach ohne Kurs und beim Kurswechsel bekommen die angegebene Kursart")
		void assignExistingLeistungsdatenWithKursart() {
			final var withoutKurs = addLeistung(addSchueler(101L, null, "Q2", 2), null, "GKM");
			final var inOtherKurs = addLeistung(addSchueler(102L, null, "Q2", 2), ID_KURS_OTHER, "GKM");

			assign(ID_KURS, requestKursart("AB4", false, 101L, 102L));

			assertThat(List.of(withoutKurs, inOtherKurs)).allSatisfy(ld -> {
				assertThat(ld.Kurs_ID).isEqualTo(ID_KURS);
				assertThat(ld.Kursart).isEqualTo("AB4");
				assertThat(ld.AbiFach).isEqualTo("4");
			});
			verify(leistungsdatenRepository, never()).create(ArgumentMatchers.<List<DTOSchuelerLeistungsdaten>>any());
		}

		@Test
		@DisplayName("Zuordnen mit einer Kursart, die nicht zum Kurs passt: 400")
		void assignWithInvalidKursart() {
			addSchueler(101L, null, "Q1", 2);

			assertStatus(() -> assign(ID_KURS, requestKursart("LK1", false, 101L)), Response.Status.BAD_REQUEST);
		}

		@Test
		@DisplayName("Zuordnen mit Kursart beim Differenzierungskurs: die Kursart E oder G wird übernommen")
		void assignDifferenzierungskursWithKursart() {
			kurs.KursartAllg = "DK";
			kurs.Jahrgang_ID = ID_JAHRGANG;
			addSchueler(101L, ID_JAHRGANG, "09", 2);

			assign(ID_KURS, requestKursart("E", true, 101L));

			assertThat(captureCreated()).singleElement().satisfies(ld -> assertThat(ld.Kursart).isEqualTo("E"));
		}

	}

}
