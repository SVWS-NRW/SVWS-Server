package de.svws_nrw.asd.export.aggregation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import de.svws_nrw.asd.data.statistik.FachStatistikGesamt;
import de.svws_nrw.asd.data.statistik.StatistikGesamt;
import de.svws_nrw.asd.export.data.StatistikExport;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;

/**
 * Testet die Ermittlung des Schlüssels der bilingualen Sachfachsprache im Klassen- und im UVD-Export der Statistik.
 */
@DisplayName("Teste die Ermittlung der bilingualen Sachfachsprache im Statistik-Export")
class AggregationBilingualeSpracheTest {

	private static final int SCHULJAHR = 2025;

	private static final String SCHULFORM_GY = "GY";

	private static final long ID_FACH = 1L;

	private static final long ID_FACH_UNBEKANNT = 99L;

	private static final long ID_ENGLISCH_AB_2023 = 1001L;

	private static final long ID_UNBEKANNT = 4711L;

	/** Die Exporte, die den Schlüssel der bilingualen Sachfachsprache ermitteln */
	enum Export {
		/** Klassen */
		KLASSEN,
		/** UVD */
		UVD
	}

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	@ParameterizedTest
	@CsvSource({ "KLASSEN, 1000, E", "KLASSEN, 1001, E", "KLASSEN, 2001, F", "UVD, 1000, E", "UVD, 1001, E", "UVD, 2001, F" })
	@DisplayName("getBilingualeSprache: Die ID der bilingualen Sprache wird in den Schlüssel umgerechnet")
	void getBilingualeSpracheLiefertSchluessel(final Export export, final long idBilingualeSprache, final String expected) {
		final var result = getBilingualeSprache(export, SCHULFORM_GY, idBilingualeSprache, ID_FACH);

		assertThat(result).isEqualTo(expected);
	}

	@ParameterizedTest
	@EnumSource(Export.class)
	@DisplayName("getBilingualeSprache: Ohne bilinguale Sprache am Fach wird ein leerer String geliefert")
	void getBilingualeSpracheOhneSprache(final Export export) {
		final var result = getBilingualeSprache(export, SCHULFORM_GY, null, ID_FACH);

		assertThat(result).isEmpty();
	}

	@ParameterizedTest
	@EnumSource(Export.class)
	@DisplayName("getBilingualeSprache: Bei einer ID ohne Katalogeintrag wird ein leerer String geliefert")
	void getBilingualeSpracheOhneKatalogeintrag(final Export export) {
		final var result = getBilingualeSprache(export, SCHULFORM_GY, ID_UNBEKANNT, ID_FACH);

		assertThat(result).isEmpty();
	}

	@ParameterizedTest
	@EnumSource(Export.class)
	@DisplayName("getBilingualeSprache: Bei einem unbekannten Fach wird ein leerer String geliefert")
	void getBilingualeSpracheUnbekanntesFach(final Export export) {
		final var result = getBilingualeSprache(export, SCHULFORM_GY, ID_ENGLISCH_AB_2023, ID_FACH_UNBEKANNT);

		assertThat(result).isEmpty();
	}

	@ParameterizedTest
	@CsvSource({ "KLASSEN, H", "KLASSEN, V", "KLASSEN, S", "KLASSEN, FW", "UVD, H", "UVD, V", "UVD, S", "UVD, FW" })
	@DisplayName("getBilingualeSprache: Bei Schulformen ohne bilingualen Unterricht wird ein leerer String geliefert")
	void getBilingualeSpracheSchulformOhneBilingualenUnterricht(final Export export, final String schulform) {
		final var result = getBilingualeSprache(export, schulform, ID_ENGLISCH_AB_2023, ID_FACH);

		assertThat(result).isEmpty();
	}

	private static String getBilingualeSprache(final Export export, final String schulform, final Long idBilingualeSprache, final long idFach) {
		final var statistikGesamt = createStatistikGesamt(schulform);
		final var faecher = Map.of(ID_FACH, createFach(idBilingualeSprache));

		return switch (export) {
			case KLASSEN -> new AggregationKlassenStatistikExport(statistikGesamt, new StatistikExport(), new ArrayList<>(), Map.of(), Map.of(), faecher,
					Map.of(), Map.of(), Map.of(), SCHULJAHR).getBilingualeSprache(idFach);
			case UVD -> new AggregationUvdStatistikExport(statistikGesamt, new StatistikExport(), new ArrayList<>(), Map.of(), faecher,
					Map.of(), Map.of(), Map.of(), SCHULJAHR).getBilingualeSprache(idFach);
		};
	}

	private static StatistikGesamt createStatistikGesamt(final String schulform) {
		final var statistikGesamt = new StatistikGesamt();
		statistikGesamt.schule.schulform = schulform;

		return statistikGesamt;
	}

	private static FachStatistikGesamt createFach(final Long idBilingualeSprache) {
		final var fach = new FachStatistikGesamt();
		fach.id = ID_FACH;
		fach.idBilingualeSprache = idBilingualeSprache;

		return fach;
	}

}
