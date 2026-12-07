package de.svws_nrw.data.gost;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schueler.abitur.DTOSchuelerAbitur;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.ws.rs.core.Response.Status;

/**
 * Prüft die zulässigen Werte beim Anpassen der Abiturdaten.
 */
@DisplayName("Tests für das Anpassen der Abiturdaten")
class DataGostAbiturdatenPatchTest {

	private DataGostAbiturdaten data;

	private DTOSchuelerAbitur dto;

	@BeforeEach
	void setUp() {
		final DBEntityManager conn = mock(DBEntityManager.class);
		when(conn.getUser()).thenReturn(mock(Benutzer.class));
		data = new DataGostAbiturdaten(conn, null);
		dto = new DTOSchuelerAbitur(1L, 1L);
		dto.Schuljahresabschnitts_ID = 1L;
	}

	@ParameterizedTest(name = "{0} Defizite")
	@ValueSource(ints = { 0, 4, 5 })
	@DisplayName("block2DefiziteGesamt: Bei fünf Prüfungen sind bis zu fünf Defizite möglich")
	void defiziteZulaessig(final int defizite) throws ApiOperationException {
		data.mapAttribute(dto, "block2DefiziteGesamt", defizite, Map.of());

		assertThat(dto.Pruefung_AnzahlDefizite).isEqualTo(defizite);
	}

	@Test
	@DisplayName("block2DefiziteGesamt: Mehr als fünf Defizite sind nicht zulässig")
	void defiziteUnzulaessig() {
		assertThatThrownBy(() -> data.mapAttribute(dto, "block2DefiziteGesamt", 6, Map.of()))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST);
	}

}
