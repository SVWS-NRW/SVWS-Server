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
import de.svws_nrw.db.dto.current.schild.schule.DTOJahrgang;
import de.svws_nrw.repo.schule.EigeneSchuleRepository;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepository;
import de.svws_nrw.service.schule.SchuljahresabschnittService;

/**
 * Testet den Service für den Zugriff auf die Jahrgangsdaten für die Statistik.
 */
@ExtendWith(MockitoExtension.class)
class JahrgaengeStatistikServiceTest {

	private static final long ID_ABSCHNITT = 14L;

	private static final int SCHULJAHR = 2026;

	@Mock
	private EigeneSchuleRepository eigeneSchuleRepository;

	@Mock
	private SchuljahresabschnittService schuljahresabschnittService;

	@Mock
	private JahrgangRepository jahrgangRepository;

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	private JahrgaengeStatistikService createService(final int schuljahr, final List<DTOJahrgang> jahrgaenge) {
		final var abschnitt = new Schuljahresabschnitt();
		abschnitt.id = ID_ABSCHNITT;
		abschnitt.schuljahr = schuljahr;
		when(eigeneSchuleRepository.getIdSchuljahresabschnitt()).thenReturn(ID_ABSCHNITT);
		when(schuljahresabschnittService.getById(ID_ABSCHNITT)).thenReturn(abschnitt);
		when(jahrgangRepository.getAll()).thenReturn(jahrgaenge);
		return new JahrgaengeStatistikService(eigeneSchuleRepository, schuljahresabschnittService, jahrgangRepository);
	}

	private static DTOJahrgang createJahrgang(final String asdJahrgang) {
		final var jahrgang = new DTOJahrgang(14L);
		jahrgang.InternKrz = "J1";
		jahrgang.ASDJahrgang = asdJahrgang;
		jahrgang.Sortierung = 7;
		return jahrgang;
	}

	@Test
	@DisplayName("getList: ID, Kürzel und Sortierung werden aus dem Jahrgang übernommen")
	void testGetListUebernimmtJahrgangsdaten() {
		final var service = createService(SCHULJAHR, List.of(createJahrgang("01")));

		final var result = service.getList();

		assertThat(result).singleElement()
				.extracting(j -> j.id, j -> j.kuerzel, j -> j.sortierung)
				.containsExactly(14L, "J1", 7);
	}

	@ParameterizedTest
	@CsvSource({ "2026, 01, 1000000", "2022, 05, 5000000", "2026, 05, 5000001", "2026, 85, 30000001", "2026, 86, 30100001", "2011, 85, 30000000",
		"2011, 86, 30100000" })
	@DisplayName("getList: Der ASD-Jahrgang (Schlüssel) wird abhängig vom Schuljahr in die Katalog-ID umgerechnet, auch bei der Berufspraxisstufe")
	void testGetListRechnetSchluesselInIdUm(final int schuljahr, final String asdJahrgang, final long expectedId) {
		final var service = createService(schuljahr, List.of(createJahrgang(asdJahrgang)));

		final var result = service.getList();

		assertThat(result).singleElement()
				.satisfies(j -> assertThat(j.idKatalog).isEqualTo(expectedId));
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = { "", "XX", "BV", "BT" })
	@DisplayName("getList: Ohne passenden Katalogeintrag zum Schlüssel ist die Katalog-ID null, auch beim Kürzel statt des Schlüssels")
	void testGetListOhneKatalogeintrag(final String asdJahrgang) {
		final var service = createService(SCHULJAHR, List.of(createJahrgang(asdJahrgang)));

		final var result = service.getList();

		assertThat(result).singleElement()
				.satisfies(j -> assertThat(j.idKatalog).isNull());
	}

	@Test
	@DisplayName("getList: Ohne Sortierung wird 32000 verwendet")
	void testGetListOhneSortierung() {
		final var jahrgang = createJahrgang("01");
		jahrgang.Sortierung = null;
		final var service = createService(SCHULJAHR, List.of(jahrgang));

		final var result = service.getList();

		assertThat(result).singleElement()
				.satisfies(j -> assertThat(j.sortierung).isEqualTo(32000));
	}

}
