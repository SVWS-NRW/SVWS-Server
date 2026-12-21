package de.svws_nrw.service.statistik;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import de.svws_nrw.asd.data.schule.Schuljahresabschnitt;
import de.svws_nrw.asd.types.Geschlecht;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.dto.current.schild.berufskolleg.DTOFachklassen;
import de.svws_nrw.db.dto.current.schild.faecher.DTOFach;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.abitur.DTOSchuelerAbitur;
import de.svws_nrw.db.dto.current.schild.schueler.abitur.DTOSchuelerAbiturFach;
import de.svws_nrw.mapper.schueler.schulbesuch.SchulbesuchMapper;
import de.svws_nrw.repo.benutzer.BenutzerAllgemeinRepository;
import de.svws_nrw.repo.schueler.abitur.SchuelerAbiturFachRepository;
import de.svws_nrw.repo.schueler.abitur.SchuelerAbiturRepository;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.kataloge.fach.FachRepository;
import de.svws_nrw.repo.schule.kataloge.fachklasse.FachklasseRepository;
import de.svws_nrw.repo.schule.kataloge.schule.SchuleRepository;

/**
 * Testet den Service für den Zugriff auf die Schülerdaten für die Statistik.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SchuelerStatistikServiceTest {

	private static final long ID_ABSCHNITT = 14L;

	private static final long ID_ABSCHNITT_VORHER = 13L;

	private DTOSchueler schueler;
	private DTOSchuelerLernabschnittsdaten lernabschnitt;
	private DTOSchuelerLernabschnittsdaten lernabschnittVorher;

	@Mock
	private BenutzerAllgemeinRepository benutzerRepository;

	@Mock
	private Benutzer benutzer;

	@Mock
	private SchuelerRepository schuelerRepository;

	@Mock
	private SchuelerLernabschnittRepository lernabschnittRepository;

	@Mock
	private SchuelerLeistungsdatenRepository leistungsdatenRepository;

	@Mock
	private SchuelerAbiturRepository abiturRepository;

	@Mock
	private SchuelerAbiturFachRepository abiturFachRepository;

	@Mock
	private FachRepository fachRepository;

	@Mock
	private FachklasseRepository fachklasseRepository;

	@Mock
	private SchuleRepository schuleRepository;

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	private SchuelerStatistikService createService(final long idBetreuung, final Long idBetreuungVorher) {
		final var abschnitt = new Schuljahresabschnitt();
		abschnitt.id = ID_ABSCHNITT;
		abschnitt.schuljahr = 2026;
		abschnitt.abschnitt = 1;
		when(benutzerRepository.getAktuellerBenutzer()).thenReturn(benutzer);
		when(benutzer.schuleGetSchuljahresabschnitt()).thenReturn(abschnitt);
		when(benutzer.schuleGetSchuljahresabschnittByIdOrDefault(anyLong())).thenReturn(abschnitt);
		when(benutzer.schuleGetSchulform()).thenReturn(Schulform.GY);

		schueler = new DTOSchueler(1L, "GU-1", 2, false);
		schueler.Geschlecht = Geschlecht.M;
		schueler.Schuljahresabschnitts_ID = ID_ABSCHNITT;
		lernabschnitt = new DTOSchuelerLernabschnittsdaten(10L, 1L, ID_ABSCHNITT, true, false, idBetreuung);
		lernabschnitt.Klassenart = "PK";
		when(schuelerRepository.getMapByStatusAndSchuljahresabschnitt(anyLong(), anyCollection())).thenReturn(Map.of(1L, schueler));
		when(lernabschnittRepository.getMapBySchuelerIDsAndSchuljahreabschnitt(anyCollection(), eq(ID_ABSCHNITT))).thenReturn(Map.of(1L, lernabschnitt));
		if (idBetreuungVorher != null) {
			final var abschnittVorher = new Schuljahresabschnitt();
			abschnittVorher.id = ID_ABSCHNITT_VORHER;
			abschnittVorher.schuljahr = 2025;
			abschnittVorher.abschnitt = 2;
			lernabschnittVorher = new DTOSchuelerLernabschnittsdaten(9L, 1L, ID_ABSCHNITT_VORHER, true, false, idBetreuungVorher);
			lernabschnittVorher.Klassenart = "PK";
			when(benutzer.schuleGetAbschnittBySchuljahrUndHalbjahr(2025, 2)).thenReturn(abschnittVorher);
			when(benutzer.schuleGetSchuljahresabschnittByIdOrDefault(ID_ABSCHNITT_VORHER)).thenReturn(abschnittVorher);
			when(lernabschnittRepository.getMapBySchuelerIDsAndSchuljahreabschnitt(anyCollection(), eq(ID_ABSCHNITT_VORHER)))
					.thenReturn(Map.of(1L, lernabschnittVorher));
		}
		when(leistungsdatenRepository.getMapListByLernabschnittsIds(anyCollection())).thenReturn(Map.of(10L, List.of()));
		when(schuleRepository.getSchulenBySchulnummer()).thenReturn(new HashMap<>());
		when(abiturRepository.getListBySchuelerIds(anyCollection())).thenReturn(List.of());
		when(abiturFachRepository.getListBySchuelerIdsNurPruefungsfaecher(anyCollection())).thenReturn(List.of());
		when(fachRepository.findListByIds(anyCollection())).thenReturn(List.of());
		return new SchuelerStatistikService(new SchuelerStatistikRepositories(benutzerRepository, schuelerRepository, lernabschnittRepository,
				leistungsdatenRepository, abiturRepository, abiturFachRepository, fachRepository, fachklasseRepository, schuleRepository),
				SchulbesuchMapper.INSTANCE);
	}

	@Test
	@DisplayName("getList: Die Betreuungsart wird aus dem Lernabschnitt übernommen")
	void testGetListUebernimmtIdBetreuung() {
		final var service = createService(4L, null);

		final var result = service.getList();

		assertThat(result).hasSize(1);
		assertThat(result.getFirst().lernabschnitte).hasSize(1);
		assertThat(result.getFirst().lernabschnitte.getFirst().idBetreuung).isEqualTo(4L);
	}

	@Test
	@DisplayName("getList: Auch der Lernabschnitt der letzten Versetzung übernimmt seine eigene Betreuungsart")
	void testGetListUebernimmtIdBetreuungAuchFuerVorherigenLernabschnitt() {
		final var service = createService(4L, 2L);

		final var result = service.getList();

		assertThat(result).hasSize(1);
		assertThat(result.getFirst().lernabschnitte).hasSize(2);
		assertThat(result.getFirst().lernabschnitte.get(0).idBetreuung).isEqualTo(2L);
		assertThat(result.getFirst().lernabschnitte.get(1).idBetreuung).isEqualTo(4L);
	}

	@Test
	@DisplayName("getList: Die Betreuungsart 1 (keine Teilnahme) wird unverändert übernommen")
	void testGetListUebernimmtStandardBetreuungsart() {
		final var service = createService(1L, null);

		final var result = service.getList();

		assertThat(result.getFirst().lernabschnitte.getFirst().idBetreuung).isEqualTo(1L);
	}

	@ParameterizedTest(name = "{0} Prüfungsfächer")
	@ValueSource(ints = { 4, 5, 8 })
	@DisplayName("getList: Alle Prüfungsfächer des Abiturs werden in der Reihenfolge ihrer Nummer übernommen")
	void testGetListUebernimmtPruefungsfaecher(final int anzahl) {
		final var service = createService(1L, 1L);
		final var abitur = new DTOSchuelerAbitur(1L, 1L);
		abitur.Schuljahresabschnitts_ID = ID_ABSCHNITT_VORHER;
		when(abiturRepository.getListBySchuelerIds(anyCollection())).thenReturn(List.of(abitur));
		final List<DTOSchuelerAbiturFach> abiturFaecher = new ArrayList<>();
		final List<DTOFach> faecher = new ArrayList<>();
		for (int nummer = anzahl; nummer > 0; nummer--) {
			final var abiturFach = new DTOSchuelerAbiturFach(nummer, 1L, nummer);
			abiturFach.AbiturFach = nummer;
			abiturFaecher.add(abiturFach);
			final var fach = new DTOFach(nummer, true);
			fach.StatistikKuerzel = "F" + nummer;
			faecher.add(fach);
		}
		when(abiturFachRepository.getListBySchuelerIdsNurPruefungsfaecher(anyCollection())).thenReturn(abiturFaecher);
		when(fachRepository.findListByIds(anyCollection())).thenReturn(faecher);

		final var result = service.getList();

		assertThat(result.getFirst().abitur.abifach)
				.containsExactlyElementsOf(IntStream.rangeClosed(1, anzahl).mapToObj(n -> "F" + n).toList());
	}

	@ParameterizedTest(name = "Entlassart {0} -> berufsbildend {1}, allgemeinbildend {2}")
	@CsvSource(nullValues = "null", value = {
		"K, null, K",
		"0A, 0, A",
		"5A, 5, A",
		"null, null, null"
	})
	@DisplayName("getList: Die Abschlussart dieser Schule wird in den berufsbildenden und den allgemeinbildenden Abschluss aufgeteilt")
	void testGetListSplitsAbschlussartDieseSchule(final String entlassart, final String berufsbildend, final String allgemeinbildend) {
		final var service = createService(1L, null);
		schueler.Entlassart = entlassart;

		final var result = service.getList();

		assertThat(result.getFirst().schluesselAbschlussartBerufsbildendDieseSchule).isEqualTo(berufsbildend);
		assertThat(result.getFirst().schluesselAbschlussartAllgemeinbildendDieseSchule).isEqualTo(allgemeinbildend);
	}

	@ParameterizedTest(name = "LSEntlassArt {0} -> allgemeinbildend {1}")
	@CsvSource(nullValues = "null", value = {
		"G, G",
		"0A, A",
		"null, null"
	})
	@DisplayName("getList: Von der Abschlussart der vorherigen Schule wird wie in den Schulbesuchsdaten nur der allgemeinbildende Abschluss übernommen")
	void testGetListMapsAbschlussartAllgemeinbildendVorherigeSchule(final String lsEntlassArt, final String allgemeinbildend) {
		final var service = createService(1L, null);
		schueler.LSEntlassArt = lsEntlassArt;

		final var result = service.getList();

		assertThat(result.getFirst().schluesselAbschlussartAllgemeinbildendVorherigeSchule).isEqualTo(allgemeinbildend);
	}

	@ParameterizedTest(name = "Schulform {0}, Schulgliederung {1} -> ID {2}")
	@CsvSource(nullValues = "null", value = {
		"GY, null, 0",
		"GY, ***, 0",
		"GY, A01, 0",
		"BK, A01, 1001000",
		"BK, null, null"
	})
	@DisplayName("getList: Eine fehlende oder unzulässige Schulgliederung im Lernabschnitt wird wie bei den Klassen durch die Standard-Schulgliederung der Schulform ersetzt")
	void testGetListMapsSchulgliederungWithDefault(final String schulform, final String schulgliederung, final Long expected) {
		final var service = createService(1L, null);
		when(benutzer.schuleGetSchulform()).thenReturn(Schulform.valueOf(schulform));
		lernabschnitt.Schulgliederung = schulgliederung;

		final var result = service.getList();

		assertThat(result.getFirst().lernabschnitte.getFirst().idSchulgliederung).isEqualTo(expected);
	}

	@ParameterizedTest(name = "Kennung {0} -> ID {1}")
	@CsvSource(nullValues = "null", value = {
		"10-607-00, 884000",
		"99-999-99, null"
	})
	@DisplayName("getList: Die Fachklasse wird wie im Lernabschnitt über die Kennung des schulinternen Katalogs als ID des Core-Types übergeben")
	void testGetListMapsFachklasseToCoreType(final String kennung, final Long expected) {
		final var service = createService(1L, null);
		when(benutzer.schuleGetSchulform()).thenReturn(Schulform.BK);
		final var fachklasse = new DTOFachklassen(5L);
		fachklasse.Kennung = kennung;
		lernabschnitt.Fachklasse_ID = fachklasse.id;
		when(fachklasseRepository.findMapByIds(anyCollection())).thenReturn(Map.of(fachklasse.id, fachklasse));

		final var result = service.getList();

		assertThat(result.getFirst().lernabschnitte.getFirst().idFachklasse).isEqualTo(expected);
	}

	@Test
	@DisplayName("getList: Ohne Fachklasse im Lernabschnitt wird keine Fachklasse übergeben")
	void testGetListOhneFachklasse() {
		final var service = createService(1L, null);
		when(benutzer.schuleGetSchulform()).thenReturn(Schulform.BK);

		final var result = service.getList();

		assertThat(result.getFirst().lernabschnitte.getFirst().idFachklasse).isNull();
	}

	@Test
	@DisplayName("getList: Ist die Fachklasse nicht im schulinternen Katalog vorhanden, so wird keine Fachklasse übergeben")
	void testGetListFachklasseNichtImKatalog() {
		final var service = createService(1L, null);
		when(benutzer.schuleGetSchulform()).thenReturn(Schulform.BK);
		lernabschnitt.Fachklasse_ID = 5L;
		when(fachklasseRepository.findMapByIds(anyCollection())).thenReturn(Map.of());

		final var result = service.getList();

		assertThat(result.getFirst().lernabschnitte.getFirst().idFachklasse).isNull();
	}

	@Test
	@DisplayName("getList: Die Fachklasse des Lernabschnitts der letzten Versetzung wird im Schuljahr dieses Lernabschnitts bestimmt")
	void testGetListMapsFachklasseVorherigerLernabschnitt() {
		final var service = createService(1L, 1L);
		when(benutzer.schuleGetSchulform()).thenReturn(Schulform.BK);
		// Die Fachklasse Bauzeichner/-in ist nur bis zum Schuljahr 2025/26 gültig
		final var fachklasseVorher = new DTOFachklassen(6L);
		fachklasseVorher.Kennung = "10-117-00";
		final var fachklasse = new DTOFachklassen(5L);
		fachklasse.Kennung = "10-117-00";
		lernabschnittVorher.Fachklasse_ID = fachklasseVorher.id;
		lernabschnitt.Fachklasse_ID = fachklasse.id;
		final Map<Long, DTOFachklassen> katalog = Map.of(fachklasseVorher.id, fachklasseVorher, fachklasse.id, fachklasse);
		when(fachklasseRepository.findMapByIds(anyCollection())).thenAnswer(invocation -> invocation.<Collection<Long>>getArgument(0).stream()
				.filter(katalog::containsKey).collect(Collectors.toMap(id -> id, katalog::get)));

		final var result = service.getList();

		assertThat(result.getFirst().lernabschnitte).hasSize(2);
		assertThat(result.getFirst().lernabschnitte.get(0).idFachklasse).isEqualTo(42000L);
		assertThat(result.getFirst().lernabschnitte.get(1).idFachklasse).isNull();
	}

	@Test
	@DisplayName("getList: Auch bei Abgängern wird die Fachklasse als ID des Core-Types übergeben")
	void testGetListMapsFachklasseAbgaenger() {
		final var service = createService(1L, null);
		when(benutzer.schuleGetSchulform()).thenReturn(Schulform.BK);
		final var abschnitt = new Schuljahresabschnitt();
		abschnitt.id = ID_ABSCHNITT;
		abschnitt.schuljahr = 2026;
		abschnitt.abschnitt = 1;
		abschnitt.idVorigerAbschnitt = ID_ABSCHNITT_VORHER;
		final var abschnittVorher = new Schuljahresabschnitt();
		abschnittVorher.id = ID_ABSCHNITT_VORHER;
		abschnittVorher.schuljahr = 2025;
		abschnittVorher.abschnitt = 2;
		when(benutzer.schuleGetSchuljahresabschnitt()).thenReturn(abschnitt);
		when(benutzer.schuleGetAbschnittById(ID_ABSCHNITT_VORHER)).thenReturn(abschnittVorher);
		final var abgaenger = new DTOSchueler(2L, "GU-2", 9, false);
		abgaenger.Geschlecht = Geschlecht.W;
		abgaenger.Schuljahresabschnitts_ID = ID_ABSCHNITT;
		final var lernabschnittAbgaenger = new DTOSchuelerLernabschnittsdaten(20L, 2L, ID_ABSCHNITT, true, false, 1L);
		final var fachklasse = new DTOFachklassen(5L);
		fachklasse.Kennung = "10-607-00";
		lernabschnittAbgaenger.Fachklasse_ID = fachklasse.id;
		when(schuelerRepository.getMapByStatusAndSchuljahresabschnitte(anyCollection(), anyCollection())).thenReturn(Map.of(2L, abgaenger));
		when(lernabschnittRepository.getMapAktuelleBySchuelerIDs(anyCollection())).thenReturn(Map.of(2L, lernabschnittAbgaenger));
		when(fachklasseRepository.findMapByIds(anyCollection())).thenReturn(Map.of(fachklasse.id, fachklasse));

		final var result = service.getList();

		assertThat(result).hasSize(2);
		final var ergebnisAbgaenger = result.stream().filter(s -> s.id == 2L).findFirst().orElseThrow();
		assertThat(ergebnisAbgaenger.lernabschnitte.getFirst().idFachklasse).isEqualTo(884000L);
	}

}
