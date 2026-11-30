package de.svws_nrw.data.gost;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import de.svws_nrw.core.data.gost.Abiturdaten;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.gost.GostAbiturdatenService;
import de.svws_nrw.service.gost.GostServiceFactory;
import de.svws_nrw.service.gost.GostServiceFactoryBuilder;
import jakarta.ws.rs.core.Response.Status;

/**
 * Prüft, dass der Abiturbereich seine Vergleichsdaten aus der bisherigen Laufbahn liest. Für das Abitur zählen nur die gewerteten
 * Abschnitte. Die Planung einer Wiederholung würde die Leistungen ab dem Einstiegshalbjahr ausblenden.
 */
@DisplayName("Tests für die Vergleichsdaten im Abiturbereich")
class DataGostAbiturdatenVergleichsdatenTest {

	private static final long ID_SCHUELER = 1L;

	private DBEntityManager conn;

	private GostAbiturdatenService serviceStandard;

	private GostAbiturdatenService serviceAktuellePlanung;

	private MockedStatic<GostServiceFactoryBuilder> factoryBuilder;

	@BeforeEach
	void setUp() {
		conn = mock(DBEntityManager.class);
		serviceStandard = mock(GostAbiturdatenService.class);
		serviceAktuellePlanung = mock(GostAbiturdatenService.class);
		final GostServiceFactory factoryStandard = mock(GostServiceFactory.class);
		final GostServiceFactory factoryAktuellePlanung = mock(GostServiceFactory.class);
		when(factoryStandard.getGostAbiturdatenService()).thenReturn(serviceStandard);
		when(factoryStandard.fuerAktuellePlanung()).thenReturn(factoryAktuellePlanung);
		when(factoryAktuellePlanung.getGostAbiturdatenService()).thenReturn(serviceAktuellePlanung);
		factoryBuilder = mockStatic(GostServiceFactoryBuilder.class);
		factoryBuilder.when(GostServiceFactoryBuilder::getGostServiceFactory).thenReturn(factoryStandard);
	}

	@AfterEach
	void tearDown() {
		factoryBuilder.close();
	}

	@Test
	@DisplayName("getById: Die Vergleichsdaten stammen aus der aktuellen Planung")
	void testGetById() {
		when(conn.queryByKey(DTOSchueler.class, ID_SCHUELER)).thenReturn(new DTOSchueler(ID_SCHUELER, "GU", 2, false));
		when(serviceAktuellePlanung.get(ID_SCHUELER)).thenReturn(new Abiturdaten());
		when(conn.queryList(anyString(), any(), any())).thenReturn(List.of());

		assertThatThrownBy(() -> new DataGostAbiturdaten(conn, null).getById(ID_SCHUELER)).isInstanceOf(ApiOperationException.class);

		verify(serviceAktuellePlanung).get(ID_SCHUELER);
		verifyNoInteractions(serviceStandard);
	}

	@Test
	@DisplayName("getAbiturdatenFromIDs: Die Vergleichsdaten stammen aus der aktuellen Planung")
	void testGetAbiturdatenFromIDs() throws ApiOperationException {
		when(conn.queryByKeyList(eq(DTOSchueler.class), anyCollection())).thenReturn(List.of(new DTOSchueler(ID_SCHUELER, "GU", 2, false)));
		when(conn.queryList(anyString(), any(), any())).thenReturn(List.of());
		when(serviceAktuellePlanung.getMap(List.of(ID_SCHUELER))).thenReturn(Map.of());

		assertThat(new DataGostAbiturdaten(conn, null).getAbiturdatenFromIDs(List.of(ID_SCHUELER))).isEmpty();

		verify(serviceAktuellePlanung).getMap(List.of(ID_SCHUELER));
		verifyNoInteractions(serviceStandard);
	}

	@Test
	@DisplayName("copyAbiturdatenAusLeistungsdaten: Die Prüfung auf vollständige Leistungen nutzt die aktuelle Planung")
	void testCopyAbiturdatenAusLeistungsdaten() {
		when(serviceAktuellePlanung.get(ID_SCHUELER)).thenReturn(new Abiturdaten());

		assertThatThrownBy(() -> new DataGostAbiturdaten(conn, null).copyAbiturdatenAusLeistungsdaten(ID_SCHUELER))
				.isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e.getStatus()).isEqualTo(Status.BAD_REQUEST));

		verify(serviceAktuellePlanung).get(ID_SCHUELER);
		verifyNoInteractions(serviceStandard);
	}

}
