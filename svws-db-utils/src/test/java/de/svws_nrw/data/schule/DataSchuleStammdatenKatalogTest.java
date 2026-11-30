package de.svws_nrw.data.schule;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.data.schule.SchulenKatalogEintrag;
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

}
