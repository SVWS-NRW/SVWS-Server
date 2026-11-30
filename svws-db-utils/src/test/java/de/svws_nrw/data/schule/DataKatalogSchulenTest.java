package de.svws_nrw.data.schule;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mockStatic;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.data.schule.SchulenKatalogEintrag;
import de.svws_nrw.service.schule.schuldatei.SchuldateiService;

/**
 * Testet die Bestimmung des Kataloges der Schulen für die Auswahl beim Initialisieren eines Schemas.
 */
@DisplayName("Diese Klasse testet die Klasse DataKatalogSchulen")
class DataKatalogSchulenTest {

	@BeforeAll
	static void initCoreTypes() {
		ASDCoreTypeUtils.initAll();
	}

	@Test
	@DisplayName("Der Katalog wird aus der Schuldatei bestimmt und enthält nicht die in der Schuldatei aufgelösten Schulen der CSV-Datei")
	void testKatalogAusSchuldatei() {
		final List<String> csv = DataKatalogSchulen.getKatalog().stream().map(e -> e.SchulNr).toList();

		final List<String> katalog = DataKatalogSchulen.getKatalogAusSchuldatei().stream().map(e -> e.SchulNr).toList();

		assertThat(katalog).isNotEmpty().contains("100000").doesNotContain("143273");
		assertThat(csv).contains("143273");
	}

	@Test
	@DisplayName("Kann die Schuldatei nicht gelesen werden, wird der Katalog aus der CSV-Datei verwendet")
	void testRueckfallCsv() {
		try (MockedStatic<SchuldateiService> mock = mockStatic(SchuldateiService.class)) {
			mock.when(SchuldateiService::getSchulenKatalogAusRessourcen).thenThrow(new IllegalStateException("kaputt"));

			final List<SchulenKatalogEintrag> katalog = DataKatalogSchulen.getKatalogAusSchuldatei();

			assertThat(katalog).hasSameSizeAs(DataKatalogSchulen.getKatalog());
		}
	}

}
