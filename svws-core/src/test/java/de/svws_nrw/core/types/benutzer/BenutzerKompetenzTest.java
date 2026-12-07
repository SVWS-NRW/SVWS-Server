package de.svws_nrw.core.types.benutzer;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import de.svws_nrw.asd.types.schule.Schulform;

@DisplayName("Tests für BenutzerKompetenz")
class BenutzerKompetenzTest {

	private static final int ANZAHL_THREADS = 32;

	private static final int ANZAHL_WIEDERHOLUNGEN = 500;

	private static final long ID_SCHUELER_INDIVIDUALDATEN_ANSEHEN = BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_ANSEHEN.daten.id;

	@BeforeEach
	void leereMapID() throws ReflectiveOperationException {
		getMapID().clear();
	}

	@AfterEach
	void initialisiereMapIDSequenziell() throws ReflectiveOperationException {
		// Eine durch den Test ggf. beschädigte Map darf keine anderen Tests in derselben JVM beeinflussen.
		getMapID().clear();
		BenutzerKompetenz.getByID(ID_SCHUELER_INDIVIDUALDATEN_ANSEHEN);
	}

	@RepeatedTest(ANZAHL_WIEDERHOLUNGEN)
	@DisplayName("getByID liefert bei parallelem Erstzugriff immer die Kompetenz")
	void getByIDLiefertBeiParallelemErstzugriffImmerKompetenz() {
		final List<BenutzerKompetenz> ergebnisse = loadKompetenzParallel(ID_SCHUELER_INDIVIDUALDATEN_ANSEHEN);

		assertThat(ergebnisse)
				.hasSize(ANZAHL_THREADS)
				.containsOnly(BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_ANSEHEN);
	}

	@RepeatedTest(ANZAHL_WIEDERHOLUNGEN)
	@DisplayName("getByID verliert bei parallelem Erstzugriff dauerhaft keine Einträge")
	void getByIDVerliertBeiParallelemErstzugriffKeineEintraege() {
		loadKompetenzParallel(ID_SCHUELER_INDIVIDUALDATEN_ANSEHEN);

		assertThat(Arrays.stream(BenutzerKompetenz.values()).toList())
				.isNotEmpty()
				.allSatisfy(k -> assertThat(BenutzerKompetenz.getByID(k.daten.id)).isNotNull());
	}

	@ParameterizedTest
	@EnumSource(value = Schulform.class, names = { "BK", "FW", "GE", "GY", "HI", "SB", "SG", "WB", "WF" })
	@DisplayName("Die Kompetenzen zum Ansehen und Ändern der Abiturdaten gelten bei allen Schulformen mit Abitur")
	void abiturKompetenzenGeltenBeiSchulformenMitAbitur(final Schulform schulform) {
		assertThat(List.of(BenutzerKompetenz.ABITUR_ANSEHEN_ALLGEMEIN, BenutzerKompetenz.ABITUR_ANSEHEN_FUNKTIONSBEZOGEN,
				BenutzerKompetenz.ABITUR_AENDERN_ALLGEMEIN, BenutzerKompetenz.ABITUR_AENDERN_FUNKTIONSBEZOGEN))
				.allMatch(k -> k.hatSchulform(2026, schulform));
	}

	private static List<BenutzerKompetenz> loadKompetenzParallel(final long id) {
		final var start = new CountDownLatch(1);
		try (var pool = Executors.newFixedThreadPool(ANZAHL_THREADS)) {
			final List<Future<BenutzerKompetenz>> futures = IntStream.range(0, ANZAHL_THREADS)
					.mapToObj(i -> pool.submit(() -> {
						start.await();
						return BenutzerKompetenz.getByID(id);
					}))
					.toList();
			start.countDown();

			return futures.stream()
					.map(BenutzerKompetenzTest::getErgebnis)
					.toList();
		}
	}

	private static BenutzerKompetenz getErgebnis(final Future<BenutzerKompetenz> future) {
		try {
			return future.get();
		} catch (final InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException(e);
		} catch (final ExecutionException e) {
			throw new IllegalStateException(e.getCause());
		}
	}

	@SuppressWarnings("unchecked")
	private static Map<Long, BenutzerKompetenz> getMapID() throws ReflectiveOperationException {
		final var field = BenutzerKompetenz.class.getDeclaredField("_mapID");
		field.setAccessible(true);

		return (Map<Long, BenutzerKompetenz>) field.get(null);
	}

}
