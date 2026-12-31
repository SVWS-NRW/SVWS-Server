package de.svws_nrw.service.abschluesse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.faecher.DTOFach;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOEigeneSchule;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.EigeneSchuleRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.repo.schule.kataloge.fach.FachRepository;
import jakarta.ws.rs.core.Response.Status;

/**
 * Testklasse für den {@link GesamtschuleAbschlussFaecherService}
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests für den GesamtschuleAbschlussFaecherService")
class GesamtschuleAbschlussFaecherServiceTest {

	private static final long ID_SCHUELER = 1L;
	private static final long ID_ABSCHNITT = 2L;
	private static final long ID_LERNABSCHNITT = 3L;

	@Mock
	private SchuljahresabschnitteRepository schuljahresabschnitteRepository;
	@Mock
	private EigeneSchuleRepository schuleRepository;
	@Mock
	private SchuelerLernabschnittRepository lernabschnittRepository;
	@Mock
	private SchuelerLeistungsdatenRepository leistungsdatenRepository;
	@Mock
	private FachRepository fachRepository;

	private final Map<Long, DTOFach> faecher = new HashMap<>();
	private final List<DTOSchuelerLeistungsdaten> leistungen = new ArrayList<>();
	private DTOSchuelerLernabschnittsdaten lernabschnitt;
	private MockedStatic<TransactionSupport> transactionSupport;
	private GesamtschuleAbschlussFaecherService service;

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	@BeforeEach
	void setUp() {
		// führt den Task direkt aus, ohne echte Datenbank-Transaktion
		transactionSupport = mockStatic(TransactionSupport.class);
		transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());

		lernabschnitt = new DTOSchuelerLernabschnittsdaten(ID_LERNABSCHNITT, ID_SCHUELER, ID_ABSCHNITT, false, false, 1L);
		lernabschnitt.ASDJahrgang = "09";
		lenient().when(schuljahresabschnitteRepository.findById(ID_ABSCHNITT)).thenReturn(Optional.of(new DTOSchuljahresabschnitte(ID_ABSCHNITT, 2025, 1)));
		lenient().when(lernabschnittRepository.getMapBySchuelerIDsAndSchuljahreabschnitt(List.of(ID_SCHUELER), ID_ABSCHNITT))
				.thenReturn(Map.of(ID_SCHUELER, lernabschnitt));
		lenient().when(leistungsdatenRepository.findListByLernabschnitt(List.of(ID_LERNABSCHNITT))).thenReturn(leistungen);
		lenient().when(fachRepository.getMap()).thenReturn(faecher);
		service = new GesamtschuleAbschlussFaecherService(schuljahresabschnitteRepository, schuleRepository, lernabschnittRepository, leistungsdatenRepository,
				fachRepository);
	}

	@AfterEach
	void tearDown() {
		transactionSupport.close();
	}

	private DTOSchuelerLeistungsdaten addLeistung(final String kuerzelStatistik, final String kursart, final String note) {
		final long id = leistungen.size() + 1L;
		final var fach = new DTOFach(id, false);
		fach.Kuerzel = "Fach" + id;
		fach.StatistikKuerzel = kuerzelStatistik;
		faecher.put(id, fach);
		final var leistung = new DTOSchuelerLeistungsdaten(id, ID_LERNABSCHNITT, id);
		leistung.AufZeugnis = true;
		leistung.Kursart = kursart;
		leistung.KursartAllg = kursart;
		leistung.NotenKrz = note;
		leistungen.add(leistung);
		return leistung;
	}

	private static List<String> getTexte(final AbschlussFaecher daten) {
		return daten.faecher.stream().map(f -> "%s|%s|%d|%s|%b".formatted(f.kuerzel, f.bezeichnung, f.note, f.kursart, f.istFremdsprache)).toList();
	}

	private static void assertStatus(final Runnable task, final Status status) {
		assertThatThrownBy(task::run).isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e.getStatus()).isEqualTo(status));
	}

	@Test
	@DisplayName("Fächer werden mit Kursart, Note und Fremdsprache übernommen, E5 als E und WPI als WP")
	void faecher() {
		addLeistung("M", "E", "2+");
		addLeistung("E5", "G", "3");
		faecher.get(2L).IstFremdsprache = true;
		addLeistung("F7", "PUK", "4").KursartAllg = "WPI";
		addLeistung("GE", "PUK", "5");

		final var daten = service.getBySchuljahresabschnitt(ID_SCHUELER, ID_ABSCHNITT, false);

		assertThat(daten.idSchueler).isEqualTo(ID_SCHUELER);
		assertThat(daten.schuljahr).isEqualTo(2025);
		assertThat(daten.abschnitt).isEqualTo(1);
		assertThat(daten.jahrgang).isEqualTo("09");
		assertThat(getTexte(daten)).containsExactly("M|Fach1|2|E|false", "E|Fach2|3|G|true", "WP|Fach3|4||false", "GE|Fach4|5||false");
		assertThat(daten.faecher).extracting(f -> f.kuerzelSchule).containsExactly("Fach1", "Fach2", "Fach3", "Fach4");
		assertThat(daten.faecher).extracting(f -> f.kuerzelStatistik).containsExactly("M", "E5", "F7", "GE");
	}

	@Test
	@DisplayName("Nicht berücksichtigt werden Fächer ohne Note oder mit einer Pseudonote, ohne Kursart oder Zeugnisrelevanz sowie M, D und E ohne Leistungsdifferenzierung")
	void nichtBeruecksichtigt() {
		addLeistung("BI", "PUK", "3").AufZeugnis = false;
		addLeistung("BI", "PUK", "3").AufZeugnis = null;
		addLeistung("BI", null, "3");
		addLeistung("BI", "PUK", "3").KursartAllg = null;
		addLeistung("BI", "PUK", null);
		addLeistung("BI", "PUK", "");
		addLeistung("BI", "PUK", "AT");
		addLeistung("M", "PUK", "3");
		addLeistung("D", "PUK", "3");
		addLeistung("E5", "PUK", "3");
		addLeistung("BI", "PUK", "3");
		faecher.remove(11L);

		assertThat(service.getBySchuljahresabschnitt(ID_SCHUELER, ID_ABSCHNITT, false).faecher).isEmpty();
	}

	@Test
	@DisplayName("Im Quartal werden die Quartalsnoten verwendet")
	void quartal() {
		addLeistung("BI", "PUK", "3").NotenKrzQuartal = "1";
		addLeistung("CH", "PUK", "3");

		assertThat(getTexte(service.getBySchuljahresabschnitt(ID_SCHUELER, ID_ABSCHNITT, true))).containsExactly("BI|Fach1|1||false");
	}

	@Test
	@DisplayName("Gültige Lernbereichsnoten werden ergänzt")
	void lernbereiche() {
		addLeistung("BI", "PUK", null);
		lernabschnitt.Gesamtnote_NW = 2;
		lernabschnitt.Gesamtnote_GS = 4;
		assertThat(getTexte(service.getBySchuljahresabschnitt(ID_SCHUELER, ID_ABSCHNITT, false)))
				.containsExactly("LBNW|LBNW|2||false", "LBAL|LBAL|4||false");

		lernabschnitt.Gesamtnote_NW = 0;
		lernabschnitt.Gesamtnote_GS = null;
		assertThat(service.getBySchuljahresabschnitt(ID_SCHUELER, ID_ABSCHNITT, false).faecher).isEmpty();
	}

	@Test
	@DisplayName("getAktuell verwendet den aktuellen Schuljahresabschnitt der Schule")
	void aktuell() {
		final var schule = new DTOEigeneSchule(1L, 0L, 0L, false, 0L, false, false, 0L, 0L);
		when(schuleRepository.getFirst()).thenReturn(schule);
		schule.Schuljahresabschnitts_ID = ID_ABSCHNITT;
		addLeistung("BI", "PUK", "3").NotenKrzQuartal = "1";

		assertThat(getTexte(service.getAktuell(ID_SCHUELER, false))).containsExactly("BI|Fach1|3||false");
		assertThat(getTexte(service.getAktuell(ID_SCHUELER, true))).containsExactly("BI|Fach1|1||false");

		schule.Schuljahresabschnitts_ID = null;
		assertStatus(() -> service.getAktuell(ID_SCHUELER, false), Status.NOT_FOUND);
	}

	@Test
	@DisplayName("Nach einem Wechsel in dem Schuljahresabschnitt wird der aktuelle Lernabschnitt verwendet und nicht der mit der kleinsten ID")
	void wechsel() {
		final var vorWechsel = new DTOSchuelerLernabschnittsdaten(1L, ID_SCHUELER, ID_ABSCHNITT, false, false, 1L);
		vorWechsel.ASDJahrgang = "08";
		vorWechsel.WechselNr = 1;
		lenient().when(lernabschnittRepository.findListBySchuelerAndSchuljahresabschnitt(ID_SCHUELER, ID_ABSCHNITT))
				.thenReturn(List.of(vorWechsel, lernabschnitt));
		addLeistung("BI", "PUK", "3");

		assertThat(service.getBySchuljahresabschnitt(ID_SCHUELER, ID_ABSCHNITT, false).jahrgang).isEqualTo("09");
	}

	@Test
	@DisplayName("Unbekannter Schuljahresabschnitt - BAD_REQUEST, fehlende Daten zum Schüler - NOT_FOUND")
	void fehler() {
		assertStatus(() -> service.getBySchuljahresabschnitt(ID_SCHUELER, 99, false), Status.BAD_REQUEST);
		assertStatus(() -> service.getBySchuljahresabschnitt(99, ID_ABSCHNITT, false), Status.NOT_FOUND);
		// keine Leistungsdaten
		assertStatus(() -> service.getBySchuljahresabschnitt(ID_SCHUELER, ID_ABSCHNITT, false), Status.NOT_FOUND);
		// kein Lernabschnitt
		when(lernabschnittRepository.getMapBySchuelerIDsAndSchuljahreabschnitt(List.of(ID_SCHUELER), ID_ABSCHNITT)).thenReturn(Map.of());
		assertStatus(() -> service.getBySchuljahresabschnitt(ID_SCHUELER, ID_ABSCHNITT, false), Status.NOT_FOUND);
	}

}
