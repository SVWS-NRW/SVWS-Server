package de.svws_nrw.service.schueler.abitur;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.asd.data.schule.Schuljahresabschnitt;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.data.gost.AbiturKursMarkierung;
import de.svws_nrw.core.data.schueler.SchuelerAbitur;
import de.svws_nrw.core.types.gost.AbiturBelegungsart;
import de.svws_nrw.core.types.gost.GostBesondereLernleistung;
import de.svws_nrw.core.types.gost.GostKursart;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.dto.current.schild.faecher.DTOFach;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.abitur.DTOSchuelerAbitur;
import de.svws_nrw.db.dto.current.schild.schueler.abitur.DTOSchuelerAbiturFach;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schueler.abitur.SchuelerAbiturMapper;
import de.svws_nrw.repo.benutzer.BenutzerAllgemeinRepository;
import de.svws_nrw.repo.kurse.KurseRepository;
import de.svws_nrw.repo.lehrer.LehrerRepository;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.abitur.SchuelerAbiturFachRepository;
import de.svws_nrw.repo.schueler.abitur.SchuelerAbiturRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.kataloge.fach.FachRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import de.svws_nrw.service.gost.GostSchuelerService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für den {@link SchuelerAbiturService}. Die Repositories für die Abiturdaten arbeiten dabei auf Listen.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("SchuelerAbiturService")
class SchuelerAbiturServiceTest {

	private static final long ID_SCHUELER = 1L;
	private static final long ID_KLASSE = 46L;
	private static final long ID_ABSCHNITT = 20L;
	private static final long ID_FACH_NUR_BK = 95L;
	private static final long ID_FACH_BIS_2022 = 96L;
	private static final long ID_FACH_FALSCHES_KUERZEL = 97L;
	private static final long ID_FACH_OHNE_STATISTIK = 98L;
	private static final long ID_FACH_UNBEKANNT = 99L;

	/** Die Statistik-Kürzel der Fächer, alle übrigen Fächer haben keines */
	private static final Map<Long, String> STATISTIK_KUERZEL = Map.ofEntries(Map.entry(1L, "D"), Map.entry(2L, "E"), Map.entry(3L, "M"),
			Map.entry(4L, "BI"), Map.entry(5L, "GE"), Map.entry(6L, "PH"), Map.entry(7L, "CH"), Map.entry(8L, "EK"),
			Map.entry(ID_FACH_NUR_BK, "BW"), Map.entry(ID_FACH_BIS_2022, "BH"), Map.entry(ID_FACH_FALSCHES_KUERZEL, "??"));

	@Mock
	private BenutzerAllgemeinRepository benutzerRepository;

	@Mock
	private Benutzer benutzer;

	@Mock
	private SchuelerRepository schuelerRepository;

	@Mock
	private SchuelerLernabschnittRepository lernabschnittRepository;

	@Mock
	private SchuelerAbiturRepository abiturRepository;

	@Mock
	private SchuelerAbiturFachRepository abiturFachRepository;

	@Mock
	private FachRepository fachRepository;

	@Mock
	private KurseRepository kurseRepository;

	@Mock
	private LehrerRepository lehrerRepository;

	@Mock
	private GostSchuelerService gostSchuelerService;

	@Mock
	private BenutzerKompetenzService benutzerKompetenzService;

	private final List<DTOSchuelerAbitur> abitur = new ArrayList<>();
	private final List<DTOSchuelerAbiturFach> abiturFaecher = new ArrayList<>();
	private long letzteId = 100L;

	private SchuelerAbiturService service;

	private MockedStatic<TransactionSupport> transactionSupportMock;

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	@BeforeEach
	void setUp() {
		transactionSupportMock = mockStatic(TransactionSupport.class);
		transactionSupportMock.when(() -> TransactionSupport.transactional(any(Runnable.class))).thenAnswer(invocation -> {
			invocation.getArgument(0, Runnable.class).run();
			return null;
		});
		transactionSupportMock.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());

		final var lernabschnitt = new DTOSchuelerLernabschnittsdaten(10L, ID_SCHUELER, ID_ABSCHNITT, true, false, 1L);
		lernabschnitt.Klassen_ID = ID_KLASSE;
		when(schuelerRepository.existsById(ID_SCHUELER)).thenReturn(true);
		when(benutzerKompetenzService.hatKompetenzAbitur(eq(ID_KLASSE), any())).thenReturn(true);
		when(abiturRepository.getListBySchuelerIds(anyCollection())).thenAnswer(i -> List.copyOf(abitur));
		when(abiturFachRepository.getListBySchuelerIds(anyCollection())).thenAnswer(i -> List.copyOf(abiturFaecher));

		when(schuelerRepository.findMapByIds(anyCollection())).thenAnswer(i -> i.<Collection<Long>>getArgument(0).stream()
				.filter(schuelerRepository::existsById).collect(Collectors.toMap(id -> id, id -> mock(DTOSchueler.class))));
		when(lernabschnittRepository.getMapAktuelleBySchuelerIDs(anyCollection())).thenAnswer(i -> i.<Collection<Long>>getArgument(0).stream()
				.collect(Collectors.toMap(id -> id, id -> lernabschnitt)));
		when(abiturRepository.create(anyCollection())).thenAnswer(i -> {
			i.<List<DTOSchuelerAbitur>>getArgument(0).forEach(a -> a.ID = ++letzteId);
			abitur.addAll(i.<List<DTOSchuelerAbitur>>getArgument(0));
			return i.getArgument(0);
		});
		when(abiturRepository.delete(anyCollection())).thenAnswer(i -> {
			abitur.removeAll(i.<List<DTOSchuelerAbitur>>getArgument(0));
			return i.getArgument(0);
		});
		when(abiturFachRepository.delete(anyCollection())).thenAnswer(i -> {
			abiturFaecher.removeAll(i.<List<DTOSchuelerAbiturFach>>getArgument(0));
			return i.getArgument(0);
		});
		when(abiturFachRepository.create(anyCollection())).thenAnswer(i -> {
			i.<List<DTOSchuelerAbiturFach>>getArgument(0).forEach(f -> f.ID = ++letzteId);
			abiturFaecher.addAll(i.<List<DTOSchuelerAbiturFach>>getArgument(0));
			return i.getArgument(0);
		});
		when(fachRepository.findMapByIds(anyCollection())).thenAnswer(i -> i.<Collection<Long>>getArgument(0).stream()
				.distinct().filter(id -> id < ID_FACH_UNBEKANNT).collect(Collectors.toMap(id -> id, SchuelerAbiturServiceTest::createFach)));
		when(fachRepository.getById(anyLong())).thenAnswer(i -> createFach(i.getArgument(0)));
		when(abiturRepository.update(any(DTOSchuelerAbitur.class))).thenAnswer(i -> i.getArgument(0));
		when(abiturFachRepository.update(any(DTOSchuelerAbiturFach.class))).thenAnswer(i -> i.getArgument(0));
		when(benutzerRepository.getAktuellerBenutzer()).thenReturn(benutzer);
		setSchule(Schulform.GY, 2);

		final var repos = new SchuelerAbiturRepositories(benutzerRepository, schuelerRepository, lernabschnittRepository, abiturRepository,
				abiturFachRepository, fachRepository, kurseRepository, lehrerRepository);
		service = new SchuelerAbiturService(repos, gostSchuelerService, benutzerKompetenzService, SchuelerAbiturMapper.INSTANCE);
	}

	@AfterEach
	void tearDown() {
		transactionSupportMock.close();
	}

	private void setSchule(final Schulform schulform, final int abschnittNr) {
		final var abschnitt = new Schuljahresabschnitt();
		abschnitt.id = ID_ABSCHNITT;
		abschnitt.schuljahr = 2026;
		abschnitt.abschnitt = abschnittNr;
		when(benutzer.schuleGetSchulform()).thenReturn(schulform);
		when(benutzer.schuleGetAbschnittById(ID_ABSCHNITT)).thenReturn(abschnitt);
	}

	private static DTOFach createFach(final long id) {
		final var result = new DTOFach(id, true);
		result.Kuerzel = "F" + id;
		result.StatistikKuerzel = STATISTIK_KUERZEL.get(id);
		return result;
	}

	private static SchuelerAbiturFachHalbjahrRequest createHalbjahr(final String kuerzel, final String notenpunkte) {
		final var result = new SchuelerAbiturFachHalbjahrRequest();
		result.halbjahr = kuerzel;
		result.belegungsart = "S";
		result.notenpunkte = notenpunkte;
		return result;
	}

	private static SchuelerAbiturPutRequest createPutRequest(final int anzahlPruefungsfaecher) {
		final var result = new SchuelerAbiturPutRequest();
		result.idSchueler = ID_SCHUELER;
		result.idSchuljahresabschnitt = ID_ABSCHNITT;
		result.block1Zulassung = "+";
		result.hatBestanden = true;
		result.note = "2,1";
		result.faecher = new ArrayList<>();
		for (int nummer = 1; nummer <= anzahlPruefungsfaecher; nummer++) {
			final var fach = new SchuelerAbiturFachPutRequest();
			fach.idFach = (long) nummer;
			fach.abiturFach = nummer;
			fach.kursart = (nummer <= 2) ? "LK" : "GK";
			fach.halbjahre = List.of(createHalbjahr("Q1.1", "5"), createHalbjahr("Q2.2", "AT"));
			result.faecher.add(fach);
		}
		return result;
	}

	private SchuelerAbitur putUndGet(final SchuelerAbiturPutRequest request) {
		service.put(ID_SCHUELER, request);
		return service.getByIdSchueler(ID_SCHUELER);
	}

	private void setBeratungslehrer2027() {
		when(benutzerKompetenzService.hatKompetenzAbitur(eq(ID_KLASSE), any())).thenReturn(false);
		when(benutzerKompetenzService.hatKompetenzAbitur(isNull(), any()))
				.thenAnswer(i -> i.<Supplier<List<Integer>>>getArgument(1).get().contains(2027));
	}

	private static void assertStatus(final Runnable aufruf, final Status status) {
		assertThatThrownBy(aufruf::run)
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", status);
	}

	@Nested
	@DisplayName("getByIdSchueler")
	class GetByIdSchueler {

		@Test
		@DisplayName("Liefert die gespeicherten Abiturdaten mit den belegten Halbjahren")
		void success() {
			final var dto = new DTOSchuelerAbitur(5L, ID_SCHUELER);
			dto.Schuljahresabschnitts_ID = ID_ABSCHNITT;
			dto.BlockI_HatZulassung = "R";
			dto.BesondereLernleistungArt = GostBesondereLernleistung.EXTERNE;
			dto.AbiturNote = "2,1";
			abitur.add(dto);
			final var fach = new DTOSchuelerAbiturFach(7L, ID_SCHUELER, 17L);
			fach.AbiturFach = 8;
			fach.KursartAllgemein = GostKursart.GK;
			fach.Facharbeit_Notenpunkte = " ";
			fach.EF_HJ1_BelegungArt = AbiturBelegungsart.MUENDLICH;
			fach.EF_HJ1_Notenpunkte = "AT";
			fach.EF_HJ2_BelegungArt = AbiturBelegungsart.NICHT_BELEGT;
			fach.Q1_HJ1_BelegungArt = AbiturBelegungsart.SCHRIFTLICH;
			fach.Q1_HJ1_Notenpunkte = "05";
			fach.Q1_HJ1_Wochenstunden = 3;
			fach.Q1_HJ1_MarkiertFuerAbiturBerechnung = new AbiturKursMarkierung(false, false);
			fach.Q1_HJ2_BelegungArt = AbiturBelegungsart.NICHT_BELEGT;
			fach.Q2_HJ1_BelegungArt = AbiturBelegungsart.NICHT_BELEGT;
			fach.Q2_HJ2_BelegungArt = AbiturBelegungsart.NICHT_BELEGT;
			abiturFaecher.add(fach);

			final var result = service.getByIdSchueler(ID_SCHUELER);

			assertThat(result)
					.returns(ID_SCHUELER, a -> a.idSchueler)
					.returns(ID_ABSCHNITT, a -> a.idSchuljahresabschnitt)
					.returns("R", a -> a.block1Zulassung)
					.returns("E", a -> a.besondereLernleistungArt)
					.returns("2,1", a -> a.note);
			assertThat(result.faecher).singleElement()
					.returns(17L, f -> f.idFach)
					.returns(8, f -> f.abiturFach)
					.returns("GK", f -> f.kursart)
					.returns(null, f -> f.facharbeitNotenpunkte);
			assertThat(result.faecher.getFirst().halbjahre)
					.extracting(h -> h.halbjahr, h -> h.belegungsart, h -> h.notenpunkte, h -> h.wochenstunden, h -> h.markierung)
					.containsExactly(tuple("EF.1", "M", "AT", null, null), tuple("Q1.1", "S", "05", 3, "/"));
		}

		@Test
		@DisplayName("Wirft 404, wenn der Schüler nicht existiert")
		void schuelerFehlt() {
			assertStatus(() -> service.getByIdSchueler(2L), Status.NOT_FOUND);
		}

		@Test
		@DisplayName("Wirft 404, wenn der Schüler keine Abiturdaten hat")
		void abiturdatenFehlen() {
			assertStatus(() -> service.getByIdSchueler(ID_SCHUELER), Status.NOT_FOUND);
		}

		@Test
		@DisplayName("Wirft 403, wenn der Benutzer für den Schüler nicht zuständig ist")
		void nichtZustaendig() {
			when(benutzerKompetenzService.hatKompetenzAbitur(eq(ID_KLASSE), any())).thenReturn(false);

			assertStatus(() -> service.getByIdSchueler(ID_SCHUELER), Status.FORBIDDEN);
		}

	}

	@Nested
	@DisplayName("Zugriff über den Abiturjahrgang")
	class Abiturjahrgang {

		@Test
		@DisplayName("Genügt die Klasse nicht, so entscheidet der Abiturjahrgang")
		void abiturjahrgang() {
			service.put(ID_SCHUELER, createPutRequest(4));
			setBeratungslehrer2027();

			when(gostSchuelerService.getMapAbiturjahrgaenge(List.of(ID_SCHUELER))).thenReturn(Map.of(ID_SCHUELER, List.of(2027)));
			assertThat(service.getByIdSchueler(ID_SCHUELER)).isNotNull();

			when(gostSchuelerService.getMapAbiturjahrgaenge(List.of(ID_SCHUELER))).thenReturn(Map.of(ID_SCHUELER, List.of(2028)));
			assertStatus(() -> service.getByIdSchueler(ID_SCHUELER), Status.FORBIDDEN);
		}

		@Test
		@DisplayName("Genügt die Klasse oder eine allgemeine Kompetenz, so werden keine Abiturjahrgänge geladen")
		void klasseGenuegt() {
			putUndGet(createPutRequest(4));

			verifyNoInteractions(gostSchuelerService);
		}

	}

	@Nested
	@DisplayName("put")
	class Put {

		@ParameterizedTest(name = "{0}: {2} Prüfungsfächer, Abschnitt {1}, Block II mit {3} Punkten")
		@CsvSource({ "GY, 2, 4, 300, 60", "GY, 2, 5, 300, 60", "GE, 2, 5, 300, 60", "SG, 2, 4, 300, 60", "BK, 2, 4, 300, 60", "SB, 2, 5, 300, 60",
				"WB, 1, 4, 300, 60", "WB, 2, 4, 300, 60", "FW, 2, 8, 900, 195", "WF, 2, 8, 900, 195", "HI, 2, 4, 300, 60" })
		@DisplayName("Importierte Daten werden bei jeder Schulform mit Abitur unverändert exportiert")
		void importUndExport(final Schulform schulform, final int abschnitt, final int anzahl, final int punktSumme, final int punkteFach) {
			setSchule(schulform, abschnitt);
			final var request = createPutRequest(anzahl);
			request.block2PunktSumme = punktSumme;
			request.facharbeitFach = "Deutsch";
			request.besondereLernleistungArt = "P";
			request.faecher.getFirst().block2Punkte = punkteFach;
			request.faecher.getFirst().facharbeitNotenpunkte = 7;

			final var result = putUndGet(request);

			assertThat(result)
					.returns(ID_ABSCHNITT, a -> a.idSchuljahresabschnitt)
					.returns("+", a -> a.block1Zulassung)
					.returns("P", a -> a.besondereLernleistungArt)
					.returns("Deutsch", a -> a.facharbeitFach)
					.returns(punktSumme, a -> a.block2PunktSumme)
					.returns("2,1", a -> a.note);
			assertThat(result.faecher).extracting(f -> f.abiturFach).containsExactlyElementsOf(IntStream.rangeClosed(1, anzahl).boxed().toList());
			assertThat(result.faecher.getFirst())
					.returns("LK", f -> f.kursart)
					.returns(7, f -> f.facharbeitNotenpunkte)
					.returns(punkteFach, f -> f.block2Punkte);
			assertThat(result.faecher.getFirst().halbjahre).extracting(h -> h.halbjahr, h -> h.notenpunkte)
					.containsExactly(tuple("Q1.1", "05"), tuple("Q2.2", "AT"));
		}

		@ParameterizedTest(name = "{0}: {1} Abiturfächer, besondere Lernleistung {2}: höchstens {3} Punkte")
		@CsvSource({ "GY, 4, K, 75", "GY, 4, , 75", "GY, 4, P, 60", "GY, 4, E, 60", "GY, 5, K, 60", "GY, 5, E, 60", "GE, 5, K, 60", "SG, 4, E, 60",
				"BK, 4, K, 75", "BK, 4, E, 60", "BK, 5, K, 60", "SB, 4, E, 60", "WB, 4, K, 75", "WB, 4, P, 60",
				"HI, 4, K, 75", "HI, 5, K, 60" })
		@DisplayName("Die Höchstpunktzahl je Abiturfach hängt von der Anzahl der Prüfungen ab")
		void maxPunkteJeFach(final Schulform schulform, final int anzahl, final String bll, final int maxPunkte) {
			setSchule(schulform, 2);
			final var request = createPutRequest(anzahl);
			request.besondereLernleistungArt = bll;
			request.faecher.getFirst().block2PunkteZwischenstand = maxPunkte;
			request.faecher.getFirst().block2Punkte = maxPunkte;

			assertThat(putUndGet(request).faecher.getFirst().block2Punkte).isEqualTo(maxPunkte);

			request.faecher.getFirst().block2Punkte = maxPunkte + 1;
			assertStatus(() -> service.put(ID_SCHUELER, request), Status.BAD_REQUEST);
			request.faecher.getFirst().block2Punkte = maxPunkte;
			request.faecher.getFirst().block2PunkteZwischenstand = maxPunkte + 1;
			assertStatus(() -> service.put(ID_SCHUELER, request), Status.BAD_REQUEST);
		}

		@Test
		@DisplayName("Ersetzt vorhandene Daten vollständig und legt keinen zweiten Eintrag an")
		void ersetztVorhandeneDaten() {
			final var dto = new DTOSchuelerAbitur(5L, ID_SCHUELER);
			dto.BesondereLernleistungThema = "alt";
			abitur.add(dto);
			abiturFaecher.add(new DTOSchuelerAbiturFach(7L, ID_SCHUELER, 17L));

			final var result = putUndGet(createPutRequest(4));

			assertThat(abitur).containsExactly(dto);
			assertThat(result.besondereLernleistungThema).isNull();
			assertThat(result.faecher).extracting(f -> f.idFach).containsExactly(1L, 2L, 3L, 4L);
			assertThat(abiturFaecher).extracting(f -> f.FachKuerzel).containsExactly("F1", "F2", "F3", "F4");
		}

		@Test
		@DisplayName("Aktualisiert vorhandene Fächer vollständig, statt sie neu anzulegen, und entfernt doppelte Einträge")
		void aktualisiertVorhandeneFaecher() {
			final var fach = new DTOSchuelerAbiturFach(7L, ID_SCHUELER, 1L);
			fach.FachKuerzel = "alt";
			fach.PruefungNotenpunkte = 3;
			fach.Q1_HJ2_Notenpunkte = "08";
			fach.Q1_HJ2_BelegungArt = AbiturBelegungsart.SCHRIFTLICH;
			abiturFaecher.add(fach);
			abiturFaecher.add(new DTOSchuelerAbiturFach(8L, ID_SCHUELER, 1L));

			final var result = putUndGet(createPutRequest(4));

			assertThat(abiturFaecher).hasSize(4).first().isSameAs(fach)
					.returns(7L, f -> f.ID)
					.returns("F1", f -> f.FachKuerzel)
					.returns(null, f -> f.PruefungNotenpunkte)
					.returns(null, f -> f.Q1_HJ2_Notenpunkte)
					.returns(AbiturBelegungsart.NICHT_BELEGT, f -> f.Q1_HJ2_BelegungArt);
			assertThat(result.faecher).extracting(f -> f.idFach).containsExactly(1L, 2L, 3L, 4L);
			assertThat(result.faecher.getFirst().halbjahre).extracting(h -> h.halbjahr).containsExactly("Q1.1", "Q2.2");
		}

		@Test
		@DisplayName("Ein Prüfungsfach des Berufskollegs ist dort zulässig")
		void fachBerufskolleg() {
			setSchule(Schulform.BK, 2);
			final var request = createPutRequest(4);
			request.faecher.getLast().idFach = ID_FACH_NUR_BK;

			assertThat(putUndGet(request).faecher.getLast().idFach).isEqualTo(ID_FACH_NUR_BK);
		}

		@Test
		@DisplayName("Kurs und Fachlehrer dürfen leer sein und leeren vorhandene Verweise")
		void leereReferenzen() {
			final var fach = new DTOSchuelerAbiturFach(7L, ID_SCHUELER, 1L);
			fach.Kurs_ID = 11L;
			fach.Fachlehrer_ID = 12L;
			abiturFaecher.add(fach);

			assertThat(putUndGet(createPutRequest(4)).faecher).allSatisfy(f -> {
				assertThat(f.idKurs).isNull();
				assertThat(f.idFachlehrer).isNull();
			});
		}

		static Stream<Arguments> ungueltigeRequests() {
			return Stream.of(
					ungueltig("anderer Schüler", r -> r.idSchueler = 2L),
					ungueltig("unbekannter Schuljahresabschnitt", r -> r.idSchuljahresabschnitt = 21L),
					ungueltig("zu viele Punkte in Block II", r -> r.block2PunktSumme = 301),
					ungueltig("zu viele Punkte in einem Abiturfach", r -> r.faecher.getFirst().block2Punkte = 76),
					ungueltig("nur drei Prüfungsfächer", r -> r.faecher.removeLast()),
					ungueltig("Lücke in der Nummerierung", r -> r.faecher.getLast().abiturFach = 5),
					ungueltig("doppelte Nummer", r -> r.faecher.getLast().abiturFach = 3),
					ungueltig("Nummer 6 außerhalb der Waldorfschule", r -> r.faecher.addAll(createPutRequest(6).faecher.subList(4, 6))),
					ungueltig("doppeltes Fach", r -> r.faecher.getLast().idFach = 1L),
					ungueltig("unbekanntes Fach", r -> r.faecher.getLast().idFach = ID_FACH_UNBEKANNT),
					ungueltig("Prüfungsfach ohne Statistik-Kürzel", r -> r.faecher.getLast().idFach = ID_FACH_OHNE_STATISTIK),
					ungueltig("Prüfungsfach mit unbekanntem Statistik-Kürzel", r -> r.faecher.getLast().idFach = ID_FACH_FALSCHES_KUERZEL),
					ungueltig("Prüfungsfach nur bis 2022 gültig", r -> r.faecher.getLast().idFach = ID_FACH_BIS_2022),
					ungueltig("Prüfungsfach bei der Schulform nicht zulässig", r -> r.faecher.getLast().idFach = ID_FACH_NUR_BK),
					ungueltig("unbekannter Kurs", r -> r.faecher.getLast().idKurs = 1L),
					ungueltig("unbekannter Lehrer", r -> r.faecher.getLast().idFachlehrer = 1L),
					ungueltig("doppeltes Halbjahr", r -> r.faecher.getLast().halbjahre = List.of(createHalbjahr("Q1.1", "5"), createHalbjahr("Q1.1", "6"))),
					ungueltig("Markierung in der Einführungsphase", r -> {
						final var halbjahr = createHalbjahr("EF.1", "5");
						halbjahr.markierung = "+";
						r.faecher.getLast().halbjahre = List.of(halbjahr);
					}));
		}

		private static Arguments ungueltig(final String name, final Consumer<SchuelerAbiturPutRequest> aenderung) {
			return Arguments.of(name, aenderung);
		}

		@ParameterizedTest(name = "{0}")
		@MethodSource("ungueltigeRequests")
		@DisplayName("Wirft 400 bei unzulässigen Daten und speichert nichts")
		void ungueltigeDaten(final String name, final Consumer<SchuelerAbiturPutRequest> aenderung) {
			final var request = createPutRequest(4);
			aenderung.accept(request);

			assertStatus(() -> service.put(ID_SCHUELER, request), Status.BAD_REQUEST);
			assertThat(abitur).as(name).isEmpty();
		}

		@Test
		@DisplayName("Wirft 400, wenn die Prüfung außerhalb des Weiterbildungskollegs im ersten Abschnitt liegt")
		void ersterAbschnitt() {
			setSchule(Schulform.GY, 1);

			assertStatus(() -> service.put(ID_SCHUELER, createPutRequest(4)), Status.BAD_REQUEST);
		}

		@Test
		@DisplayName("Wirft 403, wenn der Benutzer für den Schüler nicht zuständig ist")
		void nichtZustaendig() {
			when(benutzerKompetenzService.hatKompetenzAbitur(eq(ID_KLASSE), any())).thenReturn(false);

			assertStatus(() -> service.put(ID_SCHUELER, createPutRequest(4)), Status.FORBIDDEN);
			assertThat(abitur).isEmpty();
		}

	}

	@Nested
	@DisplayName("patch")
	class Patch {

		@Test
		@DisplayName("Ändert nur die gesetzten Attribute, ein explizites null leert den Wert")
		void aendertGesetzteAttribute() {
			service.put(ID_SCHUELER, createPutRequest(4));
			final var request = new SchuelerAbiturPatchRequest();
			request.block1Zulassung = JsonNullable.of("R");
			request.besondereLernleistungArt = JsonNullable.of("E");
			request.note = JsonNullable.of(null);

			final var result = service.patch(ID_SCHUELER, request);

			assertThat(result)
					.returns("R", a -> a.block1Zulassung)
					.returns("E", a -> a.besondereLernleistungArt)
					.returns(null, a -> a.note)
					.returns(true, a -> a.hatBestanden)
					.returns(ID_ABSCHNITT, a -> a.idSchuljahresabschnitt);
			assertThat(result.faecher).hasSize(4);
		}

		@Test
		@DisplayName("Wirft 400 bei unzulässigen Werten")
		void ungueltigeDaten() {
			service.put(ID_SCHUELER, createPutRequest(4));
			final var punkte = new SchuelerAbiturPatchRequest();
			punkte.block2PunktSumme = JsonNullable.of(301);
			final var abschnitt = new SchuelerAbiturPatchRequest();
			abschnitt.idSchuljahresabschnitt = JsonNullable.of(21L);

			assertStatus(() -> service.patch(ID_SCHUELER, punkte), Status.BAD_REQUEST);
			assertStatus(() -> service.patch(ID_SCHUELER, abschnitt), Status.BAD_REQUEST);
		}

		@Test
		@DisplayName("Wirft 404, wenn der Schüler keine Abiturdaten hat")
		void abiturdatenFehlen() {
			assertStatus(() -> service.patch(ID_SCHUELER, new SchuelerAbiturPatchRequest()), Status.NOT_FOUND);
		}

		@Test
		@DisplayName("Wirft 403, wenn der Benutzer für den Schüler nicht zuständig ist")
		void nichtZustaendig() {
			when(benutzerKompetenzService.hatKompetenzAbitur(eq(ID_KLASSE), any())).thenReturn(false);

			assertStatus(() -> service.patch(ID_SCHUELER, new SchuelerAbiturPatchRequest()), Status.FORBIDDEN);
			assertStatus(() -> service.patchFach(ID_SCHUELER, 1L, new SchuelerAbiturFachPatchRequest()), Status.FORBIDDEN);
		}

	}

	@Nested
	@DisplayName("patchFach")
	class PatchFach {

		private SchuelerAbiturFachPatchRequest createRequest(final Integer abiturFach) {
			final var result = new SchuelerAbiturFachPatchRequest();
			result.abiturFach = JsonNullable.of(abiturFach);
			return result;
		}

		@Test
		@DisplayName("Ändert nur die gesetzten Attribute")
		void aendertGesetzteAttribute() {
			service.put(ID_SCHUELER, createPutRequest(4));
			final var request = new SchuelerAbiturFachPatchRequest();
			request.kursart = JsonNullable.of("GK");
			request.block2Notenpunkte = JsonNullable.of(11);
			request.facharbeitNotenpunkte = JsonNullable.of(9);

			final var result = service.patchFach(ID_SCHUELER, 1L, request);

			assertThat(result)
					.returns(1L, f -> f.idFach)
					.returns(1, f -> f.abiturFach)
					.returns("GK", f -> f.kursart)
					.returns(11, f -> f.block2Notenpunkte)
					.returns(9, f -> f.facharbeitNotenpunkte);
			assertThat(result.halbjahre).hasSize(2);
		}

		@Test
		@DisplayName("Ersetzt die Halbjahre gemeinsam")
		void ersetztHalbjahre() {
			service.put(ID_SCHUELER, createPutRequest(4));
			final var request = new SchuelerAbiturFachPatchRequest();
			request.halbjahre = JsonNullable.of(List.of(createHalbjahr("Q2.1", "12")));

			final var result = service.patchFach(ID_SCHUELER, 1L, request);

			assertThat(result.halbjahre).extracting(h -> h.halbjahr, h -> h.notenpunkte).containsExactly(tuple("Q2.1", "12"));
		}

		@Test
		@DisplayName("Abiturfächer lassen sich nacheinander tauschen, eine vergebene Nummer führt zu 400")
		void tauschtAbiturfaecher() {
			service.put(ID_SCHUELER, createPutRequest(4));

			assertStatus(() -> service.patchFach(ID_SCHUELER, 3L, createRequest(4)), Status.BAD_REQUEST);
			service.patchFach(ID_SCHUELER, 4L, createRequest(null));
			service.patchFach(ID_SCHUELER, 3L, createRequest(4));
			service.patchFach(ID_SCHUELER, 4L, createRequest(3));

			assertThat(abiturFaecher).extracting(f -> f.AbiturFach).containsExactly(1, 2, 4, 3);
		}

		@Test
		@DisplayName("Wirft 400 bei unzulässigen Werten")
		void ungueltigeDaten() {
			service.put(ID_SCHUELER, createPutRequest(4));
			final var punkte = new SchuelerAbiturFachPatchRequest();
			punkte.block2Punkte = JsonNullable.of(76);

			assertStatus(() -> service.patchFach(ID_SCHUELER, 1L, punkte), Status.BAD_REQUEST);
			assertStatus(() -> service.patchFach(ID_SCHUELER, 1L, createRequest(6)), Status.BAD_REQUEST);
		}

		@ParameterizedTest(name = "{0} Abiturfächer, besondere Lernleistung {1}: höchstens {2} Punkte")
		@CsvSource({ "4, K, 75", "4, E, 60", "5, K, 60" })
		@DisplayName("Die Höchstpunktzahl richtet sich nach den gespeicherten Abiturdaten")
		void maxPunkte(final int anzahl, final String bll, final int maxPunkte) {
			final var abiturdaten = createPutRequest(anzahl);
			abiturdaten.besondereLernleistungArt = bll;
			service.put(ID_SCHUELER, abiturdaten);
			final var request = new SchuelerAbiturFachPatchRequest();
			request.block2Punkte = JsonNullable.of(maxPunkte);

			assertThat(service.patchFach(ID_SCHUELER, 1L, request).block2Punkte).isEqualTo(maxPunkte);

			request.block2Punkte = JsonNullable.of(maxPunkte + 1);
			assertStatus(() -> service.patchFach(ID_SCHUELER, 1L, request), Status.BAD_REQUEST);
		}

		@Test
		@DisplayName("Ein Fach, das zum fünften Abiturfach wird, darf höchstens 60 Punkte haben")
		void maxPunkteNeuesFuenftesFach() {
			final var abiturdaten = createPutRequest(5);
			abiturdaten.faecher.getLast().abiturFach = null;
			service.put(ID_SCHUELER, abiturdaten);
			final var request = createRequest(5);
			request.block2Punkte = JsonNullable.of(61);

			assertStatus(() -> service.patchFach(ID_SCHUELER, 5L, request), Status.BAD_REQUEST);
		}

		@Test
		@DisplayName("Kurs und Fachlehrer lassen sich mit null leeren")
		void leereReferenzen() {
			service.put(ID_SCHUELER, createPutRequest(4));
			abiturFaecher.getFirst().Kurs_ID = 11L;
			abiturFaecher.getFirst().Fachlehrer_ID = 12L;
			final var request = new SchuelerAbiturFachPatchRequest();
			request.idKurs = JsonNullable.of(null);
			request.idFachlehrer = JsonNullable.of(null);

			assertThat(service.patchFach(ID_SCHUELER, 1L, request)).returns(null, f -> f.idKurs).returns(null, f -> f.idFachlehrer);
		}

		@Test
		@DisplayName("Ohne gespeicherten Schuljahresabschnitt muss das Statistik-Kürzel eines Abiturfaches nur bekannt sein")
		void statistikKuerzel() {
			service.put(ID_SCHUELER, createPutRequest(4));
			abiturFaecher.add(new DTOSchuelerAbiturFach(8L, ID_SCHUELER, ID_FACH_BIS_2022));
			abiturFaecher.add(new DTOSchuelerAbiturFach(9L, ID_SCHUELER, ID_FACH_FALSCHES_KUERZEL));

			assertStatus(() -> service.patchFach(ID_SCHUELER, ID_FACH_BIS_2022, createRequest(5)), Status.BAD_REQUEST);
			abitur.getFirst().Schuljahresabschnitts_ID = null;
			assertStatus(() -> service.patchFach(ID_SCHUELER, ID_FACH_FALSCHES_KUERZEL, createRequest(5)), Status.BAD_REQUEST);
			assertThat(service.patchFach(ID_SCHUELER, ID_FACH_BIS_2022, createRequest(5)).abiturFach).isEqualTo(5);
		}

		@Test
		@DisplayName("Wirft 404, wenn zu dem Fach keine Abiturdaten gespeichert sind")
		void fachFehlt() {
			service.put(ID_SCHUELER, createPutRequest(4));

			assertStatus(() -> service.patchFach(ID_SCHUELER, 17L, new SchuelerAbiturFachPatchRequest()), Status.NOT_FOUND);
		}

	}

	@Nested
	@DisplayName("delete")
	class Delete {

		@Test
		@DisplayName("Entfernt die Abiturdaten mit allen Fächern und gibt sie zurück")
		void success() {
			service.put(ID_SCHUELER, createPutRequest(4));

			final var result = service.delete(ID_SCHUELER);

			assertThat(result).returns(ID_SCHUELER, a -> a.idSchueler).returns("2,1", a -> a.note);
			assertThat(result.faecher).extracting(f -> f.idFach).containsExactly(1L, 2L, 3L, 4L);
			assertThat(abitur).isEmpty();
			assertThat(abiturFaecher).isEmpty();
		}

		@Test
		@DisplayName("Wirft 404, wenn der Schüler nicht existiert oder keine Abiturdaten hat")
		void abiturdatenFehlen() {
			assertStatus(() -> service.delete(2L), Status.NOT_FOUND);
			assertStatus(() -> service.delete(ID_SCHUELER), Status.NOT_FOUND);
		}

		@Test
		@DisplayName("Wirft 403 und entfernt nichts, wenn der Benutzer für den Schüler nicht zuständig ist")
		void nichtZustaendig() {
			service.put(ID_SCHUELER, createPutRequest(4));
			when(benutzerKompetenzService.hatKompetenzAbitur(eq(ID_KLASSE), any())).thenReturn(false);

			assertStatus(() -> service.delete(ID_SCHUELER), Status.FORBIDDEN);
			assertThat(abitur).hasSize(1);
			assertThat(abiturFaecher).hasSize(4);
		}

	}

	@Nested
	@DisplayName("Sammel-Export und Sammel-Import")
	class Mehrere {

		private static final long ID_SCHUELER_2 = 2L;

		@BeforeEach
		void setUpZweiterSchueler() {
			when(schuelerRepository.existsById(ID_SCHUELER_2)).thenReturn(true);
			when(abiturRepository.getListBySchuelerIds(anyCollection())).thenAnswer(i -> abitur.stream()
					.filter(a -> i.<Collection<Long>>getArgument(0).contains(a.Schueler_ID)).toList());
			when(abiturFachRepository.getListBySchuelerIds(anyCollection())).thenAnswer(i -> abiturFaecher.stream()
					.filter(f -> i.<Collection<Long>>getArgument(0).contains(f.Schueler_ID)).toList());
			when(abiturRepository.getListBySchuljahresabschnitt(ID_ABSCHNITT)).thenAnswer(i -> List.copyOf(abitur));
		}

		private static SchuelerAbiturPutRequest createZweitenRequest() {
			final var result = createPutRequest(5);
			result.idSchueler = ID_SCHUELER_2;
			return result;
		}

		@Test
		@DisplayName("Importiert mehrere Schüler und exportiert sie mit ihren eigenen Fächern")
		void importUndExport() {
			service.putMultiple(List.of(createPutRequest(4), createZweitenRequest()));

			final var result = service.getListBySchuljahresabschnitt(ID_ABSCHNITT);

			assertThat(result).extracting(a -> a.idSchueler, a -> a.faecher.size()).containsExactly(tuple(ID_SCHUELER, 4), tuple(ID_SCHUELER_2, 5));
		}

		@Test
		@DisplayName("Der Export enthält nur Schüler, für die der Benutzer zuständig ist")
		void exportNurZustaendige() {
			service.putMultiple(List.of(createPutRequest(4), createZweitenRequest()));
			final var lernabschnitt = lernabschnittRepository.getMapAktuelleBySchuelerIDs(List.of(ID_SCHUELER)).get(ID_SCHUELER);
			when(lernabschnittRepository.getMapAktuelleBySchuelerIDs(anyCollection())).thenReturn(Map.of(ID_SCHUELER, lernabschnitt));

			assertThat(service.getListBySchuljahresabschnitt(ID_ABSCHNITT)).extracting(a -> a.idSchueler).containsExactly(ID_SCHUELER);
		}

		@Test
		@DisplayName("Der Import lädt die Daten und legt neue Einträge für alle Schüler gemeinsam an")
		void importGemeinsam() {
			service.putMultiple(List.of(createPutRequest(4), createZweitenRequest()));

			verify(schuelerRepository, times(1)).findMapByIds(List.of(ID_SCHUELER, ID_SCHUELER_2));
			verify(fachRepository, times(1)).findMapByIds(anyCollection());
			verify(abiturRepository, times(1)).create(anyCollection());
			verify(abiturFachRepository, times(1)).create(anyCollection());
			verify(lernabschnittRepository, times(1)).getMapAktuelleBySchuelerIDs(anyCollection());
		}

		@Test
		@DisplayName("Die Abiturjahrgänge werden beim Export und beim Import einmal für alle Schüler geladen")
		void abiturjahrgaengeGemeinsam() {
			service.putMultiple(List.of(createPutRequest(4), createZweitenRequest()));
			setBeratungslehrer2027();
			when(gostSchuelerService.getMapAbiturjahrgaenge(anyCollection()))
					.thenReturn(Map.of(ID_SCHUELER, List.of(2027), ID_SCHUELER_2, List.of(2028)));

			assertThat(service.getListBySchuljahresabschnitt(ID_ABSCHNITT)).extracting(a -> a.idSchueler).containsExactly(ID_SCHUELER);
			verify(gostSchuelerService, times(1)).getMapAbiturjahrgaenge(anyCollection());

			assertStatus(() -> service.putMultiple(List.of(createPutRequest(4), createZweitenRequest())), Status.FORBIDDEN);
			verify(gostSchuelerService, times(2)).getMapAbiturjahrgaenge(anyCollection());
		}

		@Test
		@DisplayName("Der Export wirft 404, wenn der Schuljahresabschnitt nicht existiert")
		void exportAbschnittFehlt() {
			assertStatus(() -> service.getListBySchuljahresabschnitt(21L), Status.NOT_FOUND);
		}

		@Test
		@DisplayName("Der Import nennt den Schüler, dessen Daten nicht zulässig sind")
		void importNenntSchueler() {
			final var ungueltigerWert = createZweitenRequest();
			ungueltigerWert.note = "7";
			final var ungueltigeFaecher = createZweitenRequest();
			ungueltigeFaecher.faecher.clear();

			for (final var request : List.of(ungueltigerWert, ungueltigeFaecher)) {
				assertThatThrownBy(() -> service.putMultiple(List.of(createPutRequest(4), request)))
						.isInstanceOf(ApiOperationException.class)
						.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
						.hasMessageStartingWith("Schüler mit der ID 2: ");
			}
		}

		@Test
		@DisplayName("Der Import wirft 400 bei doppelten Schülern, leeren Einträgen und fehlender Liste")
		void importUngueltigeListe() {
			assertStatus(() -> service.putMultiple(List.of(createPutRequest(4), createPutRequest(4))), Status.BAD_REQUEST);
			assertStatus(() -> service.putMultiple(Collections.singletonList(null)), Status.BAD_REQUEST);
			assertStatus(() -> service.putMultiple(null), Status.BAD_REQUEST);
		}

		@Test
		@DisplayName("Das Löschen entfernt nur die Daten der angegebenen Schüler und gibt sie zurück")
		void loeschen() {
			service.putMultiple(List.of(createPutRequest(4), createZweitenRequest()));

			assertThat(service.deleteMultiple(List.of(ID_SCHUELER_2))).extracting(a -> a.idSchueler, a -> a.faecher.size())
					.containsExactly(tuple(ID_SCHUELER_2, 5));
			assertThat(abitur).extracting(a -> a.Schueler_ID).containsExactly(ID_SCHUELER);
			assertThat(abiturFaecher).hasSize(4).allMatch(f -> f.Schueler_ID == ID_SCHUELER);
		}

		@Test
		@DisplayName("Das Löschen entfernt mehrere Schüler gemeinsam, doppelte IDs zählen einmal")
		void loeschenGemeinsam() {
			service.putMultiple(List.of(createPutRequest(4), createZweitenRequest()));

			assertThat(service.deleteMultiple(List.of(ID_SCHUELER, ID_SCHUELER_2, ID_SCHUELER))).extracting(a -> a.idSchueler)
					.containsExactly(ID_SCHUELER, ID_SCHUELER_2);
			assertThat(abitur).isEmpty();
			assertThat(abiturFaecher).isEmpty();
		}

		@Test
		@DisplayName("Das Löschen entfernt nichts, wenn Abiturdaten fehlen oder der Benutzer für einen Schüler nicht zuständig ist")
		void loeschenAllesOderNichts() {
			service.put(ID_SCHUELER, createPutRequest(4));
			assertStatus(() -> service.deleteMultiple(List.of(ID_SCHUELER, ID_SCHUELER_2)), Status.NOT_FOUND);
			assertThat(abitur).hasSize(1);

			service.put(ID_SCHUELER_2, createZweitenRequest());
			setBeratungslehrer2027();
			when(gostSchuelerService.getMapAbiturjahrgaenge(anyCollection()))
					.thenReturn(Map.of(ID_SCHUELER, List.of(2027), ID_SCHUELER_2, List.of(2028)));
			assertStatus(() -> service.deleteMultiple(List.of(ID_SCHUELER, ID_SCHUELER_2)), Status.FORBIDDEN);
			assertThat(abitur).hasSize(2);
			assertThat(abiturFaecher).hasSize(9);
		}

		@Test
		@DisplayName("Das Löschen wirft 400 bei leeren Einträgen und fehlender Liste")
		void loeschenUngueltigeListe() {
			assertStatus(() -> service.deleteMultiple(Collections.singletonList(null)), Status.BAD_REQUEST);
			assertStatus(() -> service.deleteMultiple(null), Status.BAD_REQUEST);
		}

	}
}
