package de.svws_nrw.service.abschluesse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.asd.types.schueler.Versetzungsvermerk;
import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.data.abschluss.AbschlussberechnungRequest;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.faecher.DTOFach;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOEigeneSchule;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.EigeneSchuleRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.repo.schule.kataloge.fach.FachRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Testklasse für den {@link AbschlussberechnungService}
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests für den AbschlussberechnungService")
class AbschlussberechnungServiceTest {

	private static final long ID_ABSCHNITT_ALT = 9;
	private static final long ID_ABSCHNITT_VORJAHR = 10;
	private static final long ID_ABSCHNITT_1 = 11;
	private static final long ID_ABSCHNITT_2 = 12;
	private static final long ID_SCHUELER = 1;
	private static final long ID_SCHUELER_2 = 2;

	@Mock
	private SchuljahresabschnitteRepository schuljahresabschnitteRepository;

	@Mock
	private EigeneSchuleRepository schuleRepository;

	@Mock
	private SchuelerLernabschnittRepository schuelerLernabschnittRepository;

	@Mock
	private SchuelerLeistungsdatenRepository schuelerLeistungsdatenRepository;

	@Mock
	private SchuelerRepository schuelerRepository;

	@Mock
	private FachRepository fachRepository;

	@Mock
	private BenutzerKompetenzService benutzerKompetenzService;

	private MockedStatic<TransactionSupport> transactionSupportMock;

	private AbschlussberechnungService service;

	private DTOEigeneSchule schule;

	private final Map<Long, DTOFach> faecher = new HashMap<>();
	private final List<DTOSchuelerLernabschnittsdaten> lernabschnitte = new ArrayList<>();
	private final Map<Long, List<DTOSchuelerLeistungsdaten>> leistungen = new HashMap<>();

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	@BeforeEach
	void setUp() {
		transactionSupportMock = mockStatic(TransactionSupport.class);
		transactionSupportMock.when(() -> TransactionSupport.transactional(any(Supplier.class)))
				.thenAnswer(invocation -> invocation.<Supplier<?>>getArgument(0).get());
		service = new AbschlussberechnungService(schuljahresabschnitteRepository, schuleRepository, schuelerLernabschnittRepository,
				schuelerLeistungsdatenRepository, schuelerRepository, fachRepository, benutzerKompetenzService);

		schule = new DTOEigeneSchule(1L, 0L, 0L, false, 0L, false, false, 0L, 0L);
		schule.AnzahlAbschnitte = 2;
		schule.SchulformKuerzel = "R";
		lenient().when(schuleRepository.getFirst()).thenReturn(schule);
		final var abschnitt1 = new DTOSchuljahresabschnitte(ID_ABSCHNITT_1, 2026, 1);
		final var abschnitt2 = new DTOSchuljahresabschnitte(ID_ABSCHNITT_2, 2026, 2);
		final var abschnitt9 = new DTOSchuljahresabschnitte(ID_ABSCHNITT_VORJAHR, 2025, 2);
		final var abschnittAlt = new DTOSchuljahresabschnitte(ID_ABSCHNITT_ALT, 2009, 2);
		lenient().when(schuljahresabschnitteRepository.getMap()).thenReturn(Map.of(ID_ABSCHNITT_VORJAHR, abschnitt9, ID_ABSCHNITT_1, abschnitt1,
				ID_ABSCHNITT_2, abschnitt2, ID_ABSCHNITT_ALT, abschnittAlt));
		lenient().when(schuelerLernabschnittRepository.findListBySchuelerIDs(anyCollection()))
				.thenAnswer(invocation -> lernabschnitte.stream()
						.filter(l -> invocation.<Collection<Long>>getArgument(0).contains(l.Schueler_ID)).toList());
		lenient().when(fachRepository.getMap()).thenReturn(faecher);
		lenient().when(schuelerLernabschnittRepository.getMapBySchuelerIDsAndSchuljahreabschnitt(anyCollection(), anyLong()))
				.thenAnswer(invocation -> lernabschnitte.stream()
						.filter(l -> invocation.<Collection<Long>>getArgument(0).contains(l.Schueler_ID))
						.filter(l -> l.Schuljahresabschnitts_ID == invocation.<Long>getArgument(1))
						.collect(Collectors.toMap(l -> l.Schueler_ID, l -> l)));
		lenient().when(schuelerLeistungsdatenRepository.getMapListByLernabschnittsIds(anyCollection())).thenReturn(leistungen);
		givenFach(1, "D", "D", false);
		givenFach(2, "M", "M", false);
		givenFach(3, "E", "E", true);
		givenFach(4, "INFO", "IF", false);
		givenFach(5, "BIO", "BI", false);
	}

	@AfterEach
	void tearDown() {
		transactionSupportMock.close();
	}

	private void givenFach(final long id, final String kuerzel, final String kuerzelStatistik, final boolean istFremdsprache) {
		final var fach = new DTOFach(id, true);
		fach.Kuerzel = kuerzel;
		fach.StatistikKuerzel = kuerzelStatistik;
		fach.Bezeichnung = "Fach " + kuerzel;
		fach.IstFremdsprache = istFremdsprache;
		faecher.put(id, fach);
	}

	private DTOSchuelerLernabschnittsdaten givenLernabschnitt(final long idSchueler, final long idAbschnitt, final String jahrgang) {
		final var lernabschnitt = new DTOSchuelerLernabschnittsdaten((idSchueler * 100) + idAbschnitt, idSchueler, idAbschnitt, false, false, 0L);
		lernabschnitt.ASDJahrgang = jahrgang;
		lernabschnitt.Klassen_ID = idSchueler * 10;
		lernabschnitte.add(lernabschnitt);
		leistungen.put(lernabschnitt.ID, new ArrayList<>());
		return lernabschnitt;
	}

	private DTOSchuelerLeistungsdaten givenLeistung(final DTOSchuelerLernabschnittsdaten lernabschnitt, final long idFach, final String note) {
		final var leistung = new DTOSchuelerLeistungsdaten((lernabschnitt.ID * 100) + idFach, lernabschnitt.ID, idFach);
		leistung.NotenKrz = note;
		leistung.AufZeugnis = true;
		leistungen.get(lernabschnitt.ID).add(leistung);
		return leistung;
	}

	/**
	 * Erstellt die Leistungsdaten in den Fächern D, M, E, dem Wahlpflichtfach Informatik und Biologie. Bis auf das Wahlpflichtfach
	 * ist dabei keine Kursart eingetragen.
	 *
	 * @param lernabschnitt   der Lernabschnitt
	 * @param noten           die Noten in der Reihenfolge der Fächer
	 */
	private void givenNoten(final DTOSchuelerLernabschnittsdaten lernabschnitt, final String... noten) {
		for (int i = 0; i < noten.length; i++) {
			givenLeistung(lernabschnitt, i + 1L, noten[i]).Kursart = (i == 3) ? "WP1NT" : null;
		}
	}

	private AbschlussFaecher getFaecher() {
		return service.getFaecher(List.of(ID_SCHUELER), ID_ABSCHNITT_2).getFirst();
	}

	private static AbschlussberechnungRequest createRequest(final Long... idsSchueler) {
		final var request = new AbschlussberechnungRequest();
		request.idsSchueler = List.of(idsSchueler);
		return request;
	}


	@Test
	@DisplayName("getFaecher | Kürzel, Kürzel der Schule, Statistikkürzel, Bezeichnung, Note und Fremdsprache, ohne Kursart wird das Fach als Pflichtunterricht übernommen")
	void getFaecher_mapsLeistungsdaten() {
		givenNoten(givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, "09"), "2+", "3", "4-", "1", "5");

		final var result = getFaecher();

		assertThat(result).hasFieldOrPropertyWithValue("idSchueler", ID_SCHUELER)
				.hasFieldOrPropertyWithValue("schuljahr", 2026)
				.hasFieldOrPropertyWithValue("abschnitt", 2)
				.hasFieldOrPropertyWithValue("jahrgang", "09");
		assertThat(result.faecher).extracting(f -> f.kuerzel, f -> f.kuerzelSchule, f -> f.kuerzelStatistik, f -> f.bezeichnung, f -> f.note, f -> f.istFremdsprache,
				f -> f.kursart).containsExactly(
				tuple("D", "D", "D", "Fach D", 2, false, "PUK"),
				tuple("M", "M", "M", "Fach M", 3, false, "PUK"),
				tuple("E", "E", "E", "Fach E", 4, true, "PUK"),
				tuple("WP1", "INFO", "IF", "Fach INFO", 1, false, "WP1NT"),
				tuple("BI", "BIO", "BI", "Fach BIO", 5, false, "PUK"));
	}

	@Test
	@DisplayName("getFaecher | das alte Statistik-Kürzel E5 wird als Englisch gewertet")
	void getFaecher_mapsE5() {
		faecher.get(3L).StatistikKuerzel = "E5";
		givenNoten(givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, "09"), "3", "3", "3");

		assertThat(getFaecher().faecher).extracting(f -> f.kuerzel).containsExactly("D", "M", "E");
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = { "", "AT", "NB", "E1", "xyz" })
	@DisplayName("getFaecher | Fächer ohne Note werden weggelassen")
	void getFaecher_skipsMissingNoten(final String note) {
		givenNoten(givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, "09"), "3", note);

		assertThat(getFaecher().faecher).extracting(f -> f.kuerzel).containsExactly("D");
	}

	@Test
	@DisplayName("getFaecher | Fächer, die nicht auf dem Zeugnis stehen, werden weggelassen")
	void getFaecher_skipsNichtAufZeugnis() {
		final var lernabschnitt = givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, "09");
		givenLeistung(lernabschnitt, 1, "3");
		givenLeistung(lernabschnitt, 2, "3").AufZeugnis = false;
		givenLeistung(lernabschnitt, 3, "3").AufZeugnis = null;

		assertThat(getFaecher().faecher).extracting(f -> f.kuerzel).containsExactly("D");
	}

	@ParameterizedTest
	@CsvSource({ "AG, 2", "AG, 5", "AGGT, 2", "VSU, 2", "VSU, 5", "LRS, 2", "FOGT, 2", "FDS, 2", "SPFU, 2", "KMFOE, 2", "DFG, 2", "DFK, 2", "DF, 2" })
	@DisplayName("getFaecher | Arbeitsgemeinschaften und Förderunterricht werden unabhängig von der Note weggelassen")
	void getFaecher_skipsArbeitsgemeinschaftenAndFoerderunterricht(final String kursart, final String note) {
		final var lernabschnitt = givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, "08");
		givenLeistung(lernabschnitt, 1, "4").Kursart = "PUK";
		givenLeistung(lernabschnitt, 5, note).Kursart = kursart;

		assertThat(getFaecher().faecher).extracting(f -> f.kuerzel).containsExactly("D");
	}

	@Test
	@DisplayName("getFaecher | Die Note des Förderunterrichts zählt nicht als Note des Faches im Halbjahreszeugnis")
	void getFaecher_skipsFoerderunterrichtHalbjahr() {
		final var halbjahr = givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_1, "08");
		givenLeistung(halbjahr, 1, "2").Kursart = "VSU";
		givenLeistung(halbjahr, 1, "5").Kursart = "PUK";
		givenLeistung(givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, "08"), 1, "5");

		assertThat(getFaecher().faecher).extracting(f -> f.kuerzel, f -> f.noteHalbjahr).containsExactly(tuple("D", 5));
	}

	@Test
	@DisplayName("getFaecher | Mahnungen und die Noten des Halbjahreszeugnisses werden zugeordnet")
	void getFaecher_mapsMahnungenAndHalbjahr() {
		givenNoten(givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_1, "08"), "5", "NB");
		final var lernabschnitt = givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, "08");
		givenLeistung(lernabschnitt, 1, "5").Warnung = false;
		givenLeistung(lernabschnitt, 2, "5").Warnung = true;
		givenLeistung(lernabschnitt, 3, "5").Warnung = null;

		assertThat(getFaecher().faecher).extracting(f -> f.kuerzel, f -> f.istGemahnt, f -> f.noteHalbjahr).containsExactly(
				tuple("D", false, 5),
				tuple("M", true, null),
				tuple("E", false, null));
	}

	@Test
	@DisplayName("getFaecher | vorhandene Lernbereichsnoten werden ergänzt")
	void getFaecher_addsLernbereichsnoten() {
		final var lernabschnitt = givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, "10");
		lernabschnitt.Gesamtnote_NW = 2;
		lernabschnitt.Gesamtnote_GS = 4;

		assertThat(getFaecher().faecher).extracting(f -> f.kuerzel, f -> f.note).containsExactly(
				tuple("LBNW", 2), tuple("LBAL", 4));
	}

	@ParameterizedTest
	@CsvSource(nullValues = "-", value = {
			"09, R/APO-SI05/ESA, false, -, HA9",
			"10, R/APO-SI05/EESA, false, N, HA10",
			"10, GE/APO-SI20/MSAQ-E, false, A, MSA_Q",
			// Eine Prognose belegt keinen Abschluss
			"09, R/APO-SI05/ESA, true, -, -",
			// Mit der Versetzung am Ende der Klasse 9 ist der ESA erworben
			"09, -, false, V, HA9",
			"09, R/APO-SI05/VSZ9, false, V, HA9",
			// Dies gilt auch, wenn der eingetragene Abschluss nur eine Prognose oder kein Abschluss ist
			"09, -, true, V, HA9",
			"09, R/APO-SI05/ESA, true, V, HA9",
			"09, R/APO-SI05/OA, false, V, HA9",
			"09, R/APO-SI05/EESA, false, V, HA10",
			"09, R/APO-SI05/EESA, true, V, HA9",
			"09, -, false, VP, -",
			"09, R/APO-SI05/OA, false, N, -",
			"08, -, false, V, -"
	})
	@DisplayName("getFaecher | bisheriger Abschluss aus früheren Lernabschnitten")
	void getFaecher_abschlussBisher(final String jahrgang, final String abschluss, final boolean istPrognose, final String vermerk,
			final SchulabschlussAllgemeinbildend erwartet) {
		final var vorjahr = givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_VORJAHR, jahrgang);
		vorjahr.Abschluss = abschluss;
		vorjahr.AbschlIstPrognose = istPrognose;
		vorjahr.VersetzungKrz = vermerk;
		givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, "10");

		assertThat(getFaecher().idAbschlussBisher).isEqualTo((erwartet == null) ? null : erwartet.daten(2026).id);
	}

	@ParameterizedTest
	@CsvSource(nullValues = "-", value = { "C, HA9", "B, HA9A", "2F, MSA", "A, -", "V, -", "9, -", "-, -" })
	@DisplayName("getFaecher | bisheriger Abschluss von der vorherigen Schule")
	void getFaecher_abschlussVorherigeSchule(final String entlassart, final SchulabschlussAllgemeinbildend erwartet) {
		givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, "10");
		final var schueler = new DTOSchueler(ID_SCHUELER, "", 2, false);
		schueler.LSEntlassArt = entlassart;
		when(schuelerRepository.findListByIds(anyCollection())).thenReturn(List.of(schueler));

		assertThat(getFaecher().idAbschlussBisher).isEqualTo((erwartet == null) ? null : erwartet.daten(2026).id);
	}

	@Test
	@DisplayName("getFaecher | der aktuelle und spätere Lernabschnitte zählen nicht als bisheriger Abschluss, ansonsten zählt der höchste")
	void getFaecher_abschlussBisherZeitpunkt() {
		givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_1, "10").Abschluss = "R/APO-SI05/ESA";
		givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, "10").Abschluss = "R/APO-SI05/MSA";
		assertThat(service.getFaecher(List.of(ID_SCHUELER), ID_ABSCHNITT_1).getFirst().idAbschlussBisher).isNull();
		assertThat(getFaecher().idAbschlussBisher).isEqualTo(SchulabschlussAllgemeinbildend.HA9.daten(2026).id);

		givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_VORJAHR, "10").Abschluss = "R/APO-SI05/EESA";
		assertThat(getFaecher().idAbschlussBisher).isEqualTo(SchulabschlussAllgemeinbildend.HA10.daten(2026).id);
	}

	@Test
	@DisplayName("getFaecher | außerhalb der Klasse 10 wird der bisherige Abschluss nicht abgefragt")
	void getFaecher_abschlussBisherNurKlasse10() {
		givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, "09");

		assertThat(getFaecher().idAbschlussBisher).isNull();
		verify(schuelerLernabschnittRepository, never()).findListBySchuelerIDs(anyCollection());
		verify(schuelerRepository, never()).findListByIds(anyCollection());
	}

	@Test
	@DisplayName("getFaecher | Schulgliederung, Wiederholung und zieldifferenter Unterricht werden übernommen, nicht ermittelte Angaben bleiben null")
	void getFaecher_mapsBildungsgang() {
		final var lernabschnitt = givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, "09");
		lernabschnitt.Schulgliederung = "H";
		lernabschnitt.Wiederholung = true;
		lernabschnitt.ZieldifferentesLernen = true;
		givenNoten(lernabschnitt, "3", "3", "3");

		final var result = getFaecher();

		assertThat(result).hasFieldOrPropertyWithValue("schulgliederung", "H").hasFieldOrPropertyWithValue("istWiederholung", true)
				.hasFieldOrPropertyWithValue("istZieldifferent", true).hasFieldOrPropertyWithValue("typKlasse10", null).hasFieldOrPropertyWithValue("istVolljaehrig", null);
		assertThat(result.faecher).extracting(f -> f.positionSprachenfolge).containsOnlyNulls();
	}

	@Test
	@DisplayName("getFaecher | mehrere Schüler in der Reihenfolge der IDs mit einer Abfrage der Leistungsdaten")
	void getFaecher_multiple() {
		givenNoten(givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, "09"), "3");
		givenNoten(givenLernabschnitt(ID_SCHUELER_2, ID_ABSCHNITT_2, "10"), "2", "2");

		final var result = service.getFaecher(List.of(ID_SCHUELER_2, ID_SCHUELER), ID_ABSCHNITT_2);

		assertThat(result).extracting(f -> f.idSchueler).containsExactly(ID_SCHUELER_2, ID_SCHUELER);
		assertThat(result).extracting(f -> f.faecher.size()).containsExactly(2, 1);
		verify(schuelerLeistungsdatenRepository, times(1)).getMapListByLernabschnittsIds(anyCollection());
	}

	@Test
	@DisplayName("berechne | die Angaben zur Schule und die Schuljahresabschnitte werden nur einmal abgefragt")
	void berechne_queriesStammdatenOnce() {
		givenNoten(givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_1, "10"), "3", "3", "3", "3", "3");
		givenNoten(givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, "10"), "3", "3", "3", "3", "3");

		service.berechne(createRequest(ID_SCHUELER), ID_ABSCHNITT_2);

		verify(schuleRepository, times(1)).getFirst();
		verifyNoMoreInteractions(schuleRepository);
		verify(schuljahresabschnitteRepository, times(1)).getMap();
		verifyNoMoreInteractions(schuljahresabschnitteRepository);
	}

	@Test
	@DisplayName("getFaecher | ein bisheriger Abschluss, den es in dem Schuljahr noch nicht gab, wird nicht angegeben")
	void getFaecher_abschlussBisherUngueltig() {
		givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_ALT, "10");
		final var schueler = new DTOSchueler(ID_SCHUELER, "", 2, false);
		schueler.LSEntlassArt = SchulabschlussAllgemeinbildend.HA9_FOE.daten(2026).schluessel;
		when(schuelerRepository.findListByIds(anyCollection())).thenReturn(List.of(schueler));

		assertThat(service.getFaecher(List.of(ID_SCHUELER), ID_ABSCHNITT_ALT).getFirst().idAbschlussBisher).isNull();
	}

	@Test
	@DisplayName("getFaecher | ohne Jahrgang, Klasse, Noten und Fachkürzel tritt kein Fehler auf")
	void getFaecher_unvollstaendigeDaten() {
		final var lernabschnitt = givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, null);
		lernabschnitt.Klassen_ID = null;
		lernabschnitt.Wiederholung = null;
		lernabschnitt.ZieldifferentesLernen = null;
		givenLeistung(lernabschnitt, 1, "3");
		faecher.get(1L).StatistikKuerzel = null;
		faecher.get(1L).IstFremdsprache = null;
		givenLeistung(lernabschnitt, 99, "3");

		assertThat(getFaecher().faecher).hasSize(1);
		assertThat(service.berechne(createRequest(ID_SCHUELER), ID_ABSCHNITT_2).getFirst().istBerechnet).isFalse();
	}

	@Test
	@DisplayName("getFaecher | unbekannter Schuljahresabschnitt oder fehlender Lernabschnitt führt zu NOT_FOUND")
	void getFaecher_notFound() {
		final var idsSchueler = List.of(ID_SCHUELER);
		assertThatThrownBy(() -> service.getFaecher(idsSchueler, 99)).isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.NOT_FOUND);
		assertThatThrownBy(() -> service.getFaecher(idsSchueler, ID_ABSCHNITT_2)).isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.NOT_FOUND);
	}

	@ParameterizedTest
	@EnumSource(value = Schulform.class, names = { "GE", "GY", "H", "SK", "SR" })
	@DisplayName("andere Schulformen führen zu BAD_REQUEST")
	void otherSchulform(final Schulform schulform) {
		schule.SchulformKuerzel = schulform.daten(2026).kuerzel;
		final var idsSchueler = List.of(ID_SCHUELER);
		final var request = createRequest(ID_SCHUELER);

		assertThatThrownBy(() -> service.getFaecher(idsSchueler, ID_ABSCHNITT_2)).isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST);
		assertThatThrownBy(() -> service.berechne(request, ID_ABSCHNITT_2)).isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST);
	}


	@Test
	@DisplayName("berechne | speichert Abschluss, Prüfungsordnung, Log und Versetzungsvermerk und überschreibt vorhandene Werte")
	void berechne_savesErgebnis() {
		final var lernabschnitt = givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, "10");
		lernabschnitt.VersetzungKrz = "N";
		lernabschnitt.MoeglNPFaecher = "D";
		givenNoten(lernabschnitt, "2", "3", "3", "3", "3");

		final var result = service.berechne(createRequest(ID_SCHUELER), ID_ABSCHNITT_2);

		assertThat(result).singleElement().satisfies(e -> {
			assertThat(e.istBerechnet).isTrue();
			assertThat(e.daten.idLernabschnitt).isEqualTo(lernabschnitt.ID);
			assertThat(e.daten.idSchueler).isEqualTo(ID_SCHUELER);
			assertThat(e.daten.istAbschlussPrognose).isFalse();
			assertThat(e.daten.idAbschluss).isEqualTo(SchulabschlussAllgemeinbildend.MSA_Q.daten(2026).id);
			assertThat(e.daten.idVersetzungsvermerk).isEqualTo(Versetzungsvermerk.ABSCHLUSS.daten(2026).id);
		});
		assertThat(lernabschnitt.PruefOrdnung).isEqualTo("R/APO-SI05/5-10");
		assertThat(lernabschnitt.Abschluss).isEqualTo("R/APO-SI05/MSAQ-E");
		assertThat(lernabschnitt.AbschlussArt).isEqualTo(1);
		assertThat(lernabschnitt.AbschlIstPrognose).isFalse();
		assertThat(lernabschnitt.VersetzungKrz).isEqualTo("A");
		assertThat(lernabschnitt.MoeglNPFaecher).isNull();
		assertThat(lernabschnitt.PruefAlgoErgebnis).contains("=> MSA-Q");
		verify(schuelerLernabschnittRepository).update(List.of(lernabschnitt));
	}

	@Test
	@DisplayName("berechne | speichert die Nachprüfungsfächer mit den Kürzeln der Schule")
	void berechne_savesNachpruefungsfaecher() {
		final var lernabschnitt = givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, "09");
		givenNoten(lernabschnitt, "4", "4", "4", "5", "4");

		final var result = service.berechne(createRequest(ID_SCHUELER), ID_ABSCHNITT_2);

		assertThat(result.getFirst().daten.npFaecher).containsExactly("INFO");
		assertThat(lernabschnitt.MoeglNPFaecher).isEqualTo("INFO");
		assertThat(lernabschnitt.VersetzungKrz).isEqualTo("NP");
		assertThat(lernabschnitt.Abschluss).isEqualTo("R/APO-SI05/ESA");
	}

	@Test
	@DisplayName("berechne | die Berücksichtigung nicht gemahnter Leistungen ist abschaltbar")
	void berechne_mahnungen() {
		final var lernabschnitt = givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, "08");
		givenNoten(lernabschnitt, "5", "4", "4", "4", "4");
		final var request = createRequest(ID_SCHUELER);

		assertThat(service.berechne(request, ID_ABSCHNITT_2).getFirst().daten.idVersetzungsvermerk).isEqualTo(Versetzungsvermerk.VERSETZT.daten(2026).id);
		request.mahnungenBeruecksichtigen = false;
		assertThat(service.berechne(request, ID_ABSCHNITT_2).getFirst().daten.idVersetzungsvermerk)
				.isEqualTo(Versetzungsvermerk.NICHT_VERSETZT_NACHPRUEFUNG.daten(2026).id);
		assertThat(lernabschnitt.VersetzungKrz).isEqualTo("NP");
		assertThat(lernabschnitt.Abschluss).isNull();
		assertThat(lernabschnitt.AbschlussArt).isZero();
	}

	@Test
	@DisplayName("berechne | im ersten Halbjahr wird nur das Log ohne Abschluss, Nachprüfungsfächer und Versetzungsvermerk gespeichert")
	void berechne_halbjahr() {
		final var lernabschnitt = givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_1, "09");
		lernabschnitt.VersetzungKrz = "FR";
		lernabschnitt.Abschluss = "R/APO-SI05/ESA";
		lernabschnitt.AbschlIstPrognose = true;
		givenNoten(lernabschnitt, "4", "4", "4", "5", "4");

		final var result = service.berechne(createRequest(ID_SCHUELER), ID_ABSCHNITT_1).getFirst();

		assertThat(result.istBerechnet).isTrue();
		assertThat(result.daten.istAbschlussPrognose).isFalse();
		assertThat(result.daten.idAbschluss).isNull();
		assertThat(result.daten.idVersetzungsvermerk).isEqualTo(Versetzungsvermerk.FREIWILLIG_ZURUECK.daten(2026).id);
		assertThat(lernabschnitt.AbschlIstPrognose).isFalse();
		assertThat(lernabschnitt.Abschluss).isNull();
		assertThat(lernabschnitt.AbschlussArt).isNull();
		assertThat(lernabschnitt.MoeglNPFaecher).isNull();
		assertThat(lernabschnitt.VersetzungKrz).isEqualTo("FR");
		assertThat(lernabschnitt.PruefAlgoErgebnis).isNotBlank();
	}

	@Test
	@DisplayName("berechne | ohne bisherigen ESA wird dieser in Klasse 10 im ersten Halbjahr erworben und am Ende des Schuljahres nicht erneut eingetragen")
	void berechne_esaKlasse10() {
		final var halbjahr = givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_1, "10");
		halbjahr.VersetzungKrz = "FR";
		givenNoten(halbjahr, "3", "3", "3", "3", "4");
		final var jahresende = givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, "10");
		givenNoten(jahresende, "6", "4", "4", "4", "4");
		jahresende.Gesamtnote_NW = 4;
		jahresende.Gesamtnote_GS = 4;

		final var ergebnisHalbjahr = service.berechne(createRequest(ID_SCHUELER), ID_ABSCHNITT_1).getFirst();
		assertThat(ergebnisHalbjahr.daten.idAbschluss).isEqualTo(SchulabschlussAllgemeinbildend.HA9.daten(2026).id);
		assertThat(ergebnisHalbjahr.daten.istAbschlussPrognose).isFalse();
		assertThat(halbjahr.Abschluss).isEqualTo("R/APO-SI05/ESA");
		assertThat(halbjahr.AbschlussArt).isEqualTo(1);
		assertThat(halbjahr.VersetzungKrz).isEqualTo("FR");
		assertThat(halbjahr.PruefAlgoErgebnis).contains("§ 40 Abs. 5");

		service.berechne(createRequest(ID_SCHUELER), ID_ABSCHNITT_2);
		assertThat(jahresende.Abschluss).isNull();
		assertThat(jahresende.AbschlussArt).isEqualTo(2);
		assertThat(jahresende.VersetzungKrz).isEqualTo("N");
		assertThat(jahresende.PruefAlgoErgebnis).contains("Der bereits erworbene ESA bleibt erhalten");
	}

	@Test
	@DisplayName("berechne | ist für einen Schüler keine Berechnung möglich, so bleiben nur seine Daten unverändert")
	void berechne_keineBerechnung() {
		final var ohneNote = givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, "09");
		ohneNote.VersetzungKrz = "FR";
		givenNoten(ohneNote, "3", null, "3", "3", "3");
		final var mitNoten = givenLernabschnitt(ID_SCHUELER_2, ID_ABSCHNITT_2, "09");
		givenNoten(mitNoten, "3", "3", "3", "3", "3");

		final var result = service.berechne(createRequest(ID_SCHUELER, ID_SCHUELER_2), ID_ABSCHNITT_2);

		assertThat(result).extracting(e -> e.istBerechnet).containsExactly(false, true);
		assertThat(result.getFirst().log).anyMatch(zeile -> zeile.contains("Fach M"));
		assertThat(result.getFirst().daten.idSchueler).isEqualTo(ID_SCHUELER);
		assertThat(ohneNote.VersetzungKrz).isEqualTo("FR");
		assertThat(ohneNote.PruefAlgoErgebnis).isNull();
		verify(schuelerLernabschnittRepository).update(List.of(mitNoten));
	}

	@Test
	@DisplayName("berechne | Hauptschulbildungsgang und zieldifferenter Unterricht werden nicht berechnet")
	void berechne_andereBildungsgaenge() {
		final var hauptschule = givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, "09");
		hauptschule.Schulgliederung = "H";
		givenNoten(hauptschule, "3", "3", "3", "3", "3");
		final var zieldifferent = givenLernabschnitt(ID_SCHUELER_2, ID_ABSCHNITT_2, "09");
		zieldifferent.ZieldifferentesLernen = true;
		givenNoten(zieldifferent, "3", "3", "3", "3", "3");

		final var result = service.berechne(createRequest(ID_SCHUELER, ID_SCHUELER_2), ID_ABSCHNITT_2);

		assertThat(result).allSatisfy(e -> {
			assertThat(e.istBerechnet).isFalse();
			assertThat(e.log).hasSize(1);
		});
		verify(schuelerLernabschnittRepository).update(List.<DTOSchuelerLernabschnittsdaten>of());
	}

	@Test
	@DisplayName("berechne | ohne Kompetenz für eine der Klassen wird nichts gespeichert")
	void berechne_ohneKompetenz() {
		givenNoten(givenLernabschnitt(ID_SCHUELER, ID_ABSCHNITT_2, "09"), "3", "3", "3", "3", "3");
		doThrow(new ApiOperationException(Status.FORBIDDEN, "keine Kompetenz"))
				.when(benutzerKompetenzService).pruefeKompetenzLeistungsdatenAendernKlassen(10L);
		final var request = createRequest(ID_SCHUELER);

		assertThatThrownBy(() -> service.berechne(request, ID_ABSCHNITT_2)).isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.FORBIDDEN);
		verify(schuelerLernabschnittRepository, never()).update(anyCollection());
	}

}
