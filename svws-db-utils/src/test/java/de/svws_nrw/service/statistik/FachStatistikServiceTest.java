package de.svws_nrw.service.statistik;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.asd.data.schule.Schuljahresabschnitt;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.db.dto.current.schild.faecher.DTOFach;
import de.svws_nrw.repo.schule.EigeneSchuleRepository;
import de.svws_nrw.repo.schule.kataloge.fach.FachRepository;
import de.svws_nrw.service.schule.SchuljahresabschnittService;

/**
 * Testet den Service für den Zugriff auf die Fächerdaten für die Statistik.
 */
@ExtendWith(MockitoExtension.class)
class FachStatistikServiceTest {

	private static final long ID_ABSCHNITT = 14L;

	private static final int SCHULJAHR = 2025;

	@Mock
	private EigeneSchuleRepository eigeneSchuleRepository;

	@Mock
	private SchuljahresabschnittService schuljahresabschnittService;

	@Mock
	private FachRepository fachRepository;

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	private FachStatistikService createService(final int schuljahr, final List<DTOFach> faecher) {
		final var abschnitt = new Schuljahresabschnitt();
		abschnitt.id = ID_ABSCHNITT;
		abschnitt.schuljahr = schuljahr;
		when(eigeneSchuleRepository.getIdSchuljahresabschnitt()).thenReturn(ID_ABSCHNITT);
		when(schuljahresabschnittService.getById(ID_ABSCHNITT)).thenReturn(abschnitt);
		when(fachRepository.getAll()).thenReturn(faecher);
		return new FachStatistikService(eigeneSchuleRepository, schuljahresabschnittService, fachRepository);
	}

	private static DTOFach createFach(final String schluesselBilingualeSprache) {
		final var fach = new DTOFach(1L, true);
		fach.Kuerzel = "BI-E";
		fach.StatistikKuerzel = "BI";
		fach.schluesselBilingualeSprache = schluesselBilingualeSprache;
		return fach;
	}

	@Test
	@DisplayName("getList: ID, Kürzel und Statistik-Kürzel werden aus dem Fach übernommen")
	void testGetListUebernimmtFachdaten() {
		final var service = createService(SCHULJAHR, List.of(createFach(null)));

		final var result = service.getList();

		assertThat(result).singleElement()
				.extracting(f -> f.id, f -> f.kuerzel, f -> f.kuerzelStatistik)
				.containsExactly(1L, "BI-E", "BI");
	}

	@ParameterizedTest
	@CsvSource({ "2018, E, 1000", "2025, E, 1001", "2025, F, 2001" })
	@DisplayName("getList: Der Schlüssel der bilingualen Sprache wird abhängig vom Schuljahr in die ID umgerechnet")
	void testGetListRechnetSchluesselInIdUm(final int schuljahr, final String schluessel, final long expectedId) {
		final var service = createService(schuljahr, List.of(createFach(schluessel)));

		final var result = service.getList();

		assertThat(result).singleElement()
				.satisfies(f -> assertThat(f.idBilingualeSprache).isEqualTo(expectedId));
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = { "", " ", "D", "X" })
	@DisplayName("getList: Ohne passenden Katalogeintrag ist die ID der bilingualen Sprache null")
	void testGetListOhneKatalogeintrag(final String schluessel) {
		final var service = createService(SCHULJAHR, List.of(createFach(schluessel)));

		final var result = service.getList();

		assertThat(result).singleElement()
				.satisfies(f -> assertThat(f.idBilingualeSprache).isNull());
	}

}
