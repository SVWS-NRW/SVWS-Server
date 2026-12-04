package de.svws_nrw.abschluesse.gost.test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import com.fasterxml.jackson.databind.ObjectMapper;

import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.base.ResourceUtils;
import de.svws_nrw.core.abschluss.gost.AbiturdatenManager;
import de.svws_nrw.core.abschluss.gost.GostAbiturMarkierungsalgorithmusErgebnis;
import de.svws_nrw.core.abschluss.gost.GostBelegpruefungsArt;
import de.svws_nrw.core.data.gost.Abiturdaten;
import de.svws_nrw.core.data.gost.GostFach;
import de.svws_nrw.core.data.gost.GostJahrgangFachkombination;
import de.svws_nrw.core.data.gost.GostJahrgangsdaten;
import de.svws_nrw.core.utils.gost.GostFaecherManager;

/**
 * Prüft, dass der Markierungsalgorithmus für dieselben Abiturdaten bei wiederholter Berechnung dasselbe Ergebnis liefert.
 * Bei gleichwertigen Markierungsvarianten darf die Auswahl nicht von der Reihenfolge abhängen, in der die JVM Objekte ablegt.
 */
@DisplayName("Teste den Markierungsalgorithmus auf reproduzierbare Ergebnisse")
class TestGostMarkierungsalgorithmusDeterminismus {

	/** Das Package mit den Testressourcen */
	private static final String PACKAGE = "de.svws_nrw.abschluesse.gost.test";

	/** Die Anzahl der Wiederholungen je Testfall */
	private static final int WIEDERHOLUNGEN = 10;

	/** Der Object-Mapper zum Kopieren der Abiturdaten */
	private static final ObjectMapper mapper = new ObjectMapper();

	/** Die Jahrgangsdaten je Testjahrgang */
	private static final Map<String, GostJahrgangsdaten> jahrgaenge = new HashMap<>();

	/** Die Fächer je Testjahrgang */
	private static final Map<String, List<GostFach>> faecher = new HashMap<>();

	/** Die Fachkombinationen je Testjahrgang */
	private static final Map<String, List<GostJahrgangFachkombination>> fachkombinationen = new HashMap<>();

	/** Die Abiturdaten, Schlüssel "Jahrgang_Schueler" */
	private static final Map<String, Abiturdaten> abiturdaten = new HashMap<>();


	/**
	 * Lädt die Testressourcen.
	 *
	 * @throws IOException bei einem Fehler beim Laden
	 */
	@BeforeAll
	static void setup() throws IOException {
		ASDCoreTypeUtils.initAll();
		jahrgaenge.putAll(ResourceUtils.json2Classes(PACKAGE, "Jahrgang_", "_GostJahrgangsdaten", GostJahrgangsdaten.class));
		ResourceUtils.json2Classes(PACKAGE, "Jahrgang_", "_GostFaecher", GostFach[].class).forEach((k, v) -> faecher.put(k, Arrays.asList(v)));
		ResourceUtils.json2Classes(PACKAGE, "Jahrgang_", "_GostJahrgangFachkombination", GostJahrgangFachkombination[].class)
				.forEach((k, v) -> fachkombinationen.put(k, Arrays.asList(v)));
		abiturdaten.putAll(ResourceUtils.json2Classes(PACKAGE, "Jahrgang_", "_Abiturdaten", Abiturdaten.class));
	}


	private static GostAbiturMarkierungsalgorithmusErgebnis berechne(final String jahrgang, final Abiturdaten original) {
		final GostJahrgangsdaten jg = jahrgaenge.get(jahrgang);
		final Abiturdaten daten = mapper.convertValue(mapper.valueToTree(original), Abiturdaten.class);
		final GostFaecherManager fm = new GostFaecherManager(jg.abiturjahr - 1, faecher.get(jahrgang),
				fachkombinationen.getOrDefault(jahrgang, List.of()));
		return new AbiturdatenManager(daten, jg, fm, GostBelegpruefungsArt.GESAMT).getErgebnisMarkierungsalgorithmus();
	}


	/**
	 * Berechnet jeden Testfall mehrfach mit neu erzeugten Objekten und vergleicht Markierungen und Log.
	 *
	 * @return die Tests
	 */
	@TestFactory
	@DisplayName("Wiederholte Berechnung liefert dasselbe Ergebnis")
	Stream<DynamicTest> testReproduzierbar() {
		final List<DynamicTest> tests = new ArrayList<>();
		abiturdaten.forEach((key, daten) -> {
			final String jahrgang = key.split("_")[0];
			if ((jahrgaenge.get(jahrgang) == null) || (faecher.get(jahrgang) == null)) {
				return;
			}
			tests.add(DynamicTest.dynamicTest("Abiturdaten " + key, () -> {
				final GostAbiturMarkierungsalgorithmusErgebnis erstes = berechne(jahrgang, daten);
				final String markierungenErstes = mapper.writeValueAsString(erstes.markierungen);
				for (int i = 1; i < WIEDERHOLUNGEN; i++) {
					final GostAbiturMarkierungsalgorithmusErgebnis weiteres = berechne(jahrgang, daten);
					assertEquals(markierungenErstes, mapper.writeValueAsString(weiteres.markierungen), "Markierungen weichen ab (Durchlauf " + i + ")");
					assertEquals(erstes.log, weiteres.log, "Log weicht ab (Durchlauf " + i + ")");
				}
			}));
		});
		return tests.stream();
	}

}
