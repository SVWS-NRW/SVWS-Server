package de.svws_nrw.service.statistik;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.asd.data.schule.Schuljahresabschnitt;
import de.svws_nrw.asd.data.statistik.SchulKatalogStatistikGesamt;
import de.svws_nrw.asd.types.schueler.HerkunftSchulform;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.db.dto.current.schild.katalog.DTOSchuleNRW;
import de.svws_nrw.repo.schule.EigeneSchuleRepository;
import de.svws_nrw.repo.schule.kataloge.schule.SchuleRepository;
import de.svws_nrw.service.schule.SchuljahresabschnittService;

/**
 * Testet den Service für den Zugriff auf den Schulen-Katalog für die Statistik.
 */
@ExtendWith(MockitoExtension.class)
class SchulKatalogStatistikServiceTest {

	private static final long ID_ABSCHNITT = 14L;

	private static final int SCHULJAHR = 2025;

	@Mock
	private EigeneSchuleRepository eigeneSchuleRepository;

	@Mock
	private SchuljahresabschnittService schuljahresabschnittService;

	@Mock
	private SchuleRepository schuleRepository;

	@BeforeAll
	static void setup() {
		ASDCoreTypeUtils.initAll();
	}

	private static DTOSchuleNRW schule(final long id, final String schulnummerStatistik, final String schulformNr) {
		final var dto = new DTOSchuleNRW(id, schulnummerStatistik);
		dto.SchulNr_SIM = schulnummerStatistik;
		dto.SchulformNr = schulformNr;
		return dto;
	}

	private List<SchulKatalogStatistikGesamt> getList(final DTOSchuleNRW... schulen) {
		final var abschnitt = new Schuljahresabschnitt();
		abschnitt.id = ID_ABSCHNITT;
		abschnitt.schuljahr = SCHULJAHR;
		abschnitt.abschnitt = 1;
		when(eigeneSchuleRepository.getIdSchuljahresabschnitt()).thenReturn(ID_ABSCHNITT);
		when(schuljahresabschnittService.getById(ID_ABSCHNITT)).thenReturn(abschnitt);
		when(schuleRepository.getAll()).thenReturn(List.of(schulen));
		return new SchulKatalogStatistikService(eigeneSchuleRepository, schuljahresabschnittService, schuleRepository).getList();
	}

	@Test
	@DisplayName("getList: Schulen in NRW und SVWS-Testschulen erhalten die Schulform-ID aus dem Schulform-Katalog")
	void testGetListSchulformSchuleNRW() {
		final var result = getList(schule(1L, "100000", "02"), schule(2L, "593001", "02"));

		assertThat(result).extracting(e -> e.idSchulform).containsExactly(Schulform.G.daten(SCHULJAHR).id, Schulform.G.daten(SCHULJAHR).id);
	}

	@Test
	@DisplayName("getList: Sonstige Schulen (Schulnummer mit 9) erhalten die Schulform-ID aus dem Katalog der Herkunftsschulformen")
	void testGetListSchulformSonstigeSchule() {
		final var result = getList(schule(1L, "999999", "GY"));

		assertThat(result.getFirst().idSchulform).isEqualTo(HerkunftSchulform.data().getWertBySchluessel("GY").daten(SCHULJAHR).id);
	}

	@Test
	@DisplayName("getList: Andere Schulnummern, auch nicht sechsstellige mit 1 oder 9 am Anfang, erhalten keine Schulform-ID")
	void testGetListSchulformKeineSchuleNRW() {
		final var result = getList(schule(1L, "593019", "02"), schule(2L, "590200", "02"), schule(3L, "12345", "02"), schule(4L, "99999", "GY"));

		assertThat(result).extracting(e -> e.idSchulform).containsOnlyNulls();
	}

}
