package de.svws_nrw.data.schule;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import de.svws_nrw.asd.types.jahrgang.Jahrgaenge;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.types.schule.Schulgliederung;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.data.schule.SchulenKatalogEintrag;
import de.svws_nrw.db.dto.current.schild.schule.DTOJahrgang;
import de.svws_nrw.service.schule.schuldatei.SchuldateiService;

/**
 * Testet die Bestimmung des Eintrags der Schule im Katalog der Schulen und ihrer Schulform bei der Initialisierung eines Schemas.
 */
@DisplayName("Diese Klasse testet die Bestimmung des Katalogeintrags bei der Initialisierung einer Schule")
class DataSchuleStammdatenKatalogTest {

	/** Das Schuljahr, für das der Eintrag bestimmt wird */
	private static final int SCHULJAHR = 2025;

	@BeforeAll
	static void initCoreTypes() {
		ASDCoreTypeUtils.initAll();
	}

	@Test
	@DisplayName("Der Eintrag einer bestehenden Schule wird aus der mitgelieferten Schuldatei bestimmt")
	void testFindKatalogEintragAusSchuldatei() {
		final SchulenKatalogEintrag eintrag = DataSchuleStammdaten.findKatalogEintrag(100000, SCHULJAHR);

		assertThat(eintrag).isNotNull();
		assertThat(eintrag.SchulNr).isEqualTo("100000");
	}

	@Test
	@DisplayName("Eine aufgelöste oder unbekannte Schule gibt es nicht im Katalog")
	void testFindKatalogEintragUnbekannt() {
		assertThat(DataSchuleStammdaten.findKatalogEintrag(143273, 2040)).isNull();
		assertThat(DataSchuleStammdaten.findKatalogEintrag(999999, SCHULJAHR)).isNull();
	}

	@Test
	@DisplayName("Kann die Schuldatei nicht gelesen werden, wird der Katalog aus der CSV-Datei verwendet")
	void testFindKatalogEintragRueckfallCsv() {
		try (MockedStatic<SchuldateiService> mock = mockStatic(SchuldateiService.class)) {
			mock.when(() -> SchuldateiService.findSchulenKatalogEintrag(anyString(), anyInt())).thenThrow(new IllegalStateException("kaputt"));

			final SchulenKatalogEintrag eintrag = DataSchuleStammdaten.findKatalogEintrag(100000, SCHULJAHR);

			assertThat(eintrag).isNotNull();
			assertThat(eintrag.SchulNr).isEqualTo("100000");
			assertThat(DataSchuleStammdaten.findKatalogEintrag(999999, SCHULJAHR)).isNull();
		}
	}

	@Test
	@DisplayName("Die Schulform wird aus dem Katalogeintrag bestimmt, ein fehlender oder unbekannter Wert ergibt keine Schulform")
	void testFindSchulform() {
		final SchulenKatalogEintrag eintrag = new SchulenKatalogEintrag();
		eintrag.SF = "81";
		assertThat(DataSchuleStammdaten.findSchulform(eintrag)).isEqualTo(Schulform.S);
		eintrag.SF = DataSchuleStammdaten.findKatalogEintrag(100000, SCHULJAHR).SF;
		assertThat(DataSchuleStammdaten.findSchulform(eintrag)).isNotNull();
		eintrag.SF = "ZZ";
		assertThat(DataSchuleStammdaten.findSchulform(eintrag)).isNull();
		eintrag.SF = null;
		assertThat(DataSchuleStammdaten.findSchulform(eintrag)).isNull();
	}

	@Test
	@DisplayName("Die Jahrgänge einer Schule werden mit dem ASD-Schlüssel als Statistik-Jahrgang angelegt, auch bei der Berufspraxisstufe")
	void testCreateJahrgaengeMitSchluessel() {
		final List<DTOJahrgang> jahrgaenge = DataSchuleStammdaten.createJahrgaenge(SCHULJAHR, Schulform.WF, Schulgliederung.DEFAULT);

		assertThat(jahrgaenge).extracting(j -> j.InternKrz, j -> j.ASDJahrgang)
				.contains(tuple("05", "05"), tuple("BV", "85"), tuple("BT", "86"));
		for (final DTOJahrgang jahrgang : jahrgaenge) {
			assertThat(Jahrgaenge.data().getWertBySchluessel(jahrgang.ASDJahrgang)).as(jahrgang.InternKrz).isNotNull();
		}
	}

	@Test
	@DisplayName("Die Jahrgänge werden fortlaufend nummeriert und sortiert und erhalten die Schulgliederung")
	void testCreateJahrgaengeNummerierung() {
		final List<DTOJahrgang> jahrgaenge = DataSchuleStammdaten.createJahrgaenge(SCHULJAHR, Schulform.WF, Schulgliederung.DEFAULT);

		for (int i = 0; i < jahrgaenge.size(); i++) {
			final DTOJahrgang jahrgang = jahrgaenge.get(i);
			assertThat(jahrgang.ID).isEqualTo(i + 1L);
			assertThat(jahrgang.Sortierung).isEqualTo(i + 1);
			assertThat(jahrgang.GliederungKuerzel).isEqualTo(Schulgliederung.DEFAULT.daten(SCHULJAHR).kuerzel);
		}
	}

}
