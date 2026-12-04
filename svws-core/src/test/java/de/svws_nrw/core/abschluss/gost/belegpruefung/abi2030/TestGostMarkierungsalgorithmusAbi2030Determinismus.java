package de.svws_nrw.core.abschluss.gost.belegpruefung.abi2030;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import com.fasterxml.jackson.databind.ObjectMapper;

import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.abschluss.gost.GostAbiturMarkierungsalgorithmusErgebnis;
import de.svws_nrw.core.data.gost.AbiturFachbelegung;
import de.svws_nrw.core.data.gost.Abiturdaten;
import de.svws_nrw.core.data.gost.GostZulassungSimulation;
import de.svws_nrw.core.data.gost.GostZulassungSimulationNote;
import de.svws_nrw.core.types.gost.GostHalbjahr;
import de.svws_nrw.core.utils.gost.GostLaufbahnplanungDataHandler;
import de.svws_nrw.core.utils.gost.GostZulassungSimulationUtils;

/**
 * Prüft, dass der Markierungsalgorithmus für das Abitur ab 2030 für dieselbe Laufbahn bei wiederholter Berechnung dasselbe
 * Ergebnis liefert. Alle Kurse der Qualifikationsphase erhalten dieselbe Note, so dass viele gleichwertige Varianten entstehen.
 */
@DisplayName("Teste den Markierungsalgorithmus für das Abitur ab 2030 auf reproduzierbare Ergebnisse")
class TestGostMarkierungsalgorithmusAbi2030Determinismus {

	/** Die Anzahl der Wiederholungen je Testfall */
	private static final int WIEDERHOLUNGEN = 10;

	/** Die einheitliche Note für alle Kurse der Qualifikationsphase */
	private static final int NOTENPUNKTE = 10;

	/** Der Object-Mapper zum Kopieren der Abiturdaten */
	private static final ObjectMapper mapper = new ObjectMapper();

	/** Die Laufbahnen der Testfälle */
	private static Map<String, GostLaufbahnplanungDataHandler> laufbahnen;


	/**
	 * Lädt die Laufbahnen der Testfälle der Belegprüfung.
	 *
	 * @throws IOException bei einem Fehler beim Laden
	 */
	@BeforeAll
	static void setup() throws IOException {
		ASDCoreTypeUtils.initAll();
		laufbahnen = TestGostBelegpruefungAbi2030.ladeTestfaelleLaufbahnplanung();
	}


	private static GostAbiturMarkierungsalgorithmusErgebnis berechne(final GostLaufbahnplanungDataHandler lp) {
		final Abiturdaten daten = mapper.convertValue(mapper.valueToTree(lp.getAbiturdaten()), Abiturdaten.class);
		final GostZulassungSimulation simulation = new GostZulassungSimulation();
		for (final AbiturFachbelegung fachbelegung : daten.fachbelegungen) {
			for (final GostHalbjahr halbjahr : GostHalbjahr.getQualifikationsphase()) {
				if (fachbelegung.belegungen[halbjahr.id] != null) {
					final GostZulassungSimulationNote note = new GostZulassungSimulationNote();
					note.idFach = fachbelegung.fachID;
					note.halbjahr = halbjahr.id;
					note.notenpunkte = NOTENPUNKTE;
					simulation.noten.add(note);
				}
			}
		}
		GostZulassungSimulationUtils.combine(daten, simulation, lp.getFaecherManager(), false);
		return GostZulassungSimulationUtils.berechne(daten, lp.getGostJahrgangsdaten(), lp.getFaecherManager(), false)
				.getErgebnisMarkierungsalgorithmus();
	}


	/**
	 * Berechnet jede Laufbahn mehrfach mit neu erzeugten Objekten und vergleicht Markierungen und Log.
	 *
	 * @return die Tests
	 */
	@TestFactory
	@DisplayName("Wiederholte Berechnung liefert dasselbe Ergebnis")
	Stream<DynamicTest> testReproduzierbar() {
		final List<DynamicTest> tests = new ArrayList<>();
		laufbahnen.forEach((name, lp) -> tests.add(DynamicTest.dynamicTest("Testfall " + name, () -> {
			final GostAbiturMarkierungsalgorithmusErgebnis erstes = berechne(lp);
			final String markierungenErstes = mapper.writeValueAsString(erstes.markierungen);
			for (int i = 1; i < WIEDERHOLUNGEN; i++) {
				final GostAbiturMarkierungsalgorithmusErgebnis weiteres = berechne(lp);
				assertEquals(markierungenErstes, mapper.writeValueAsString(weiteres.markierungen), "Markierungen weichen ab (Durchlauf " + i + ")");
				assertEquals(erstes.log, weiteres.log, "Log weicht ab (Durchlauf " + i + ")");
			}
		})));
		return tests.stream();
	}

}
