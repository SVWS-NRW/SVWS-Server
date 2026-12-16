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
		@DisplayName("Kursart und Abiturfach kommen aus der Fachwahl: schriftlich ergibt GKS, Abiturfach 3 ergibt AB3")
		void kursartFromFachwahl() {
			addSchueler(101L, null, "Q1", 2);
			addSchueler(102L, null, "Q1", 2);
			addFachwahl(101L, "S", null);
			addFachwahl(102L, "S", 3);

			assign(ID_KURS, request(101L, 102L));

			final var created = captureCreated();
			assertThat(created).extracting(ld -> ld.Kursart).containsExactly("GKS", "AB3");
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

}
