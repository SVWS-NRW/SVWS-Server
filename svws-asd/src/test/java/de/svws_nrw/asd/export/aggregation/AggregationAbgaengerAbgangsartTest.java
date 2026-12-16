package de.svws_nrw.asd.export.aggregation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import de.svws_nrw.asd.data.statistik.SchuelerStatistikGesamt;
import de.svws_nrw.asd.data.statistik.StatistikGesamt;
import de.svws_nrw.asd.export.data.AbgaengerDetailStatistikExport;
import de.svws_nrw.asd.types.schueler.SchuelerStatus;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.asd.utils.json.JsonReader;

/**
 * Testet die Abgangsart der Abgänger/innen nach Abgangsarten (V54) im Statistik-Export.
 */
@DisplayName("Teste die Abgangsart im Abgänger-Export (V54)")
class AggregationAbgaengerAbgangsartTest {

	@BeforeAll
	static void setup() {
		ASDCoreTypeUtils.initAll();
	}

	private static List<String> exportAbgangsarten(final String berufsbildend, final String allgemeinbildend) throws Exception {
		final StatistikGesamt data = JsonReader.mapper.readValue(
				JsonReader.fromResource("de/svws_nrw/asd/export/aggregation/StatistikGesamt_GY.json"), StatistikGesamt.class);
		// Die Testdaten enthalten keine Abgänger: Schüler mit Abschluss werden daher zu Abgängern mit erfüllter Schulpflicht
		for (final SchuelerStatistikGesamt schueler : data.schueler) {
			if (schueler.schluesselAbschlussartAllgemeinbildendDieseSchule != null) {
				schueler.status = (int) SchuelerStatus.ABSCHLUSS.daten(2018).id;
				schueler.istSchulpflichtErfuellt = true;
				schueler.schluesselAbschlussartBerufsbildendDieseSchule = berufsbildend;
				schueler.schluesselAbschlussartAllgemeinbildendDieseSchule = allgemeinbildend;
			}
		}
		final AggregationStatistikExport aggregation = new AggregationStatistikExport(data);
		aggregation.run();
		return aggregation.getStatistikExport().abgaengerStatistikExport.stream()
				.flatMap(a -> a.abgaengerDetailStatistikExport.stream())
				.map((final AbgaengerDetailStatistikExport d) -> d.abgangsart)
				.toList();
	}

	@ParameterizedTest(name = "berufsbildend {0}, allgemeinbildend {1} -> {2}")
	@CsvSource(nullValues = "null", value = {
		"null, K, K",
		"0, A, 0A",
		"5, A, 5A"
	})
	@DisplayName("Die Abgangsart setzt sich aus dem berufsbildenden und dem allgemeinbildenden Abschluss zusammen")
	void testAbgangsartFromAbschlussarten(final String berufsbildend, final String allgemeinbildend, final String expected) throws Exception {
		final List<String> abgangsarten = exportAbgangsarten(berufsbildend, allgemeinbildend);

		assertThat(abgangsarten).isNotEmpty().containsOnly(expected);
	}

}
