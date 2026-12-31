package de.svws_nrw.core.utils.kataloge.jahrgaenge;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.asd.types.schule.Schulgliederung;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.data.jahrgang.Stundentafel;
import de.svws_nrw.core.data.jahrgang.StundentafelFach;

/**
 * Testet die Hilfsmethoden für Stundentafeln in {@link StundentafelUtils}.
 */
@DisplayName("StundentafelUtils")
class StundentafelUtilsTest {

	@BeforeAll
	static void setUp() {
		ASDCoreTypeUtils.initAll();
	}

	private static Stundentafel createStundentafel(final long id, final Long idJahrgang, final Long idSchulgliederung, final Long idFachklasse) {
		final Stundentafel stundentafel = new Stundentafel();
		stundentafel.id = id;
		stundentafel.idJahrgang = idJahrgang;
		stundentafel.idSchulgliederung = idSchulgliederung;
		stundentafel.idFachklasse = idFachklasse;
		stundentafel.bezeichnung = "Tafel " + id;
		stundentafel.sortierung = (int) id;
		return stundentafel;
	}

	private static Stundentafel createStundentafel(final long id, final int sortierung, final boolean istSichtbar) {
		final Stundentafel stundentafel = createStundentafel(id, 5L, null, null);
		stundentafel.sortierung = sortierung;
		stundentafel.istSichtbar = istSichtbar;
		return stundentafel;
	}

	private static StundentafelFach createFach(final long id, final int sortierung, final boolean istSichtbar) {
		final StundentafelFach fach = new StundentafelFach();
		fach.id = id;
		fach.sortierung = sortierung;
		fach.istSichtbar = istSichtbar;
		return fach;
	}

	private static List<Long> getIds(final List<Stundentafel> stundentafeln) {
		return stundentafeln.stream().map(s -> s.id).toList();
	}

	@Test
	@DisplayName("getMatchingStundentafeln | liefert zuerst die Stundentafeln des Jahrgangs und danach die passenden allgemeinen")
	void getMatchingStundentafeln() {
		final List<Stundentafel> stundentafeln = List.of(
				createStundentafel(1, null, null, null), // allgemein, passt zu allen Schulgliederungen
				createStundentafel(2, 5L, 31L, null), // Jahrgang 5
				createStundentafel(3, 6L, 31L, null), // anderer Jahrgang
				createStundentafel(4, null, 31L, null), // allgemein, gleiche Schulgliederung
				createStundentafel(5, null, 32L, null), // allgemein, andere Schulgliederung
				createStundentafel(6, 5L, 31L, 70L), // Jahrgang 5, andere Fachklasse
				createStundentafel(7, 5L, 31L, 71L), // Jahrgang 5, gleiche Fachklasse
				createStundentafel(8, null, null, 70L), // allgemein, andere Fachklasse
				createStundentafel(9, null, 31L, 71L)); // allgemein, gleiche Schulgliederung und Fachklasse

		assertThat(getIds(StundentafelUtils.getMatchingStundentafeln(stundentafeln, 5L, 31L, 71L))).containsExactly(2L, 7L, 1L, 4L, 9L);
		assertThat(getIds(StundentafelUtils.getMatchingStundentafeln(stundentafeln, 5L, 31L, null))).containsExactly(2L, 1L, 4L);
		assertThat(getIds(StundentafelUtils.getMatchingStundentafeln(stundentafeln, null, 32L, null))).containsExactly(1L, 5L);
		assertThat(getIds(StundentafelUtils.getMatchingStundentafeln(stundentafeln, null, null, null))).containsExactly(1L);
	}

	@Test
	@DisplayName("getMatchingStundentafeln | liefert nur die sichtbaren Stundentafeln, sortiert nach Sortierung und ID")
	void getMatchingStundentafelnSichtbarSortiert() {
		final List<Stundentafel> stundentafeln = List.of(createStundentafel(1, 20, true), createStundentafel(2, 10, true),
				createStundentafel(3, 5, false), createStundentafel(4, 10, true));

		assertThat(getIds(StundentafelUtils.getMatchingStundentafeln(stundentafeln, 5L, null, null))).containsExactly(2L, 4L, 1L);
		assertThat(StundentafelUtils.getMatchingStundentafeln(stundentafeln, 9L, null, null)).isEmpty();
	}

	@Test
	@DisplayName("getMatchingStundentafeln | eine allgemeine Stundentafel passt auch, wenn die Schulgliederung in einem anderen Schuljahr eine andere ID hat")
	void getMatchingStundentafelnSchulgliederungAnderesSchuljahr() {
		final long idA12In2024 = Schulgliederung.data().getWertByKuerzel("A12").daten(2024).id;
		final long idA12In2026 = Schulgliederung.data().getWertByKuerzel("A12").daten(2026).id;
		final long idA13In2024 = Schulgliederung.data().getWertByKuerzel("A13").daten(2024).id;
		final List<Stundentafel> stundentafeln = List.of(createStundentafel(1, null, idA12In2026, null), createStundentafel(2, null, -1L, null));

		assertThat(idA12In2024).isNotEqualTo(idA12In2026);
		assertThat(getIds(StundentafelUtils.getMatchingStundentafeln(stundentafeln, null, idA12In2024, null))).containsExactly(1L);
		assertThat(StundentafelUtils.getMatchingStundentafeln(stundentafeln, null, idA13In2024, null)).isEmpty();
		assertThat(StundentafelUtils.getMatchingStundentafeln(stundentafeln, null, null, null)).isEmpty();
	}

	@Test
	@DisplayName("getText | kennzeichnet allgemeine Stundentafeln")
	void getText() {
		assertThat(StundentafelUtils.getText(createStundentafel(1, 5L, null, null))).isEqualTo("Tafel 1");
		assertThat(StundentafelUtils.getText(createStundentafel(2, null, null, null))).isEqualTo("Tafel 2 (allgemein)");
	}

	@Test
	@DisplayName("getVisibleFaecher | liefert nur die sichtbaren Fächer, sortiert nach Sortierung und ID")
	void getVisibleFaecher() {
		final Stundentafel stundentafel = createStundentafel(1, 1, true);
		stundentafel.faecher.addAll(List.of(createFach(1, 2, true), createFach(2, 1, true), createFach(3, 0, false), createFach(4, 1, true)));

		assertThat(StundentafelUtils.getVisibleFaecher(stundentafel)).extracting(f -> f.id).containsExactly(2L, 4L, 1L);
	}

	@Test
	@DisplayName("comparatorFach | sortiert alle Fächer nach Sortierung und ID, auch die nicht sichtbaren")
	void comparatorFach() {
		final List<StundentafelFach> faecher = new ArrayList<>(List.of(createFach(1, 2, true), createFach(2, 1, false), createFach(3, 1, true)));
		faecher.sort(StundentafelUtils.comparatorFach);

		assertThat(faecher).extracting(f -> f.id).containsExactly(2L, 3L, 1L);
	}

}
