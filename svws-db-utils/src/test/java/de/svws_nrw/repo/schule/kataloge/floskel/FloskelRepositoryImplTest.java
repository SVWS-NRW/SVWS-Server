package de.svws_nrw.repo.schule.kataloge.floskel;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.katalog.DTOFloskeln;

@ExtendWith(MockitoExtension.class)
class FloskelRepositoryImplTest {

	private static final String QUERY_KUERZEL_CREATE = "SELECT f FROM DTOFloskeln f WHERE LOWER(f.kuerzel) = LOWER(?1)";

	private static final String QUERY_KUERZEL_PATCH = QUERY_KUERZEL_CREATE + " AND f.id != ?2";

	@Mock
	private DBEntityManager conn;

	@InjectMocks
	private FloskelRepositoryImpl repository;

	@Test
	@DisplayName("Test: Bestimme einen Eintrag anhand der ID.")
	void testGetById() {
		final Long id = 42L;
		final DTOFloskeln entity = new DTOFloskeln(id, "Kürzel", "Ein Floskeltext");

		when(conn.queryByKey(DTOFloskeln.class, id)).thenReturn(entity);

		final DTOFloskeln result = repository.getById(id);

		assertNotNull(result);
		assertEquals("Kürzel", result.kuerzel);
		assertEquals("Ein Floskeltext", result.text);
		verify(conn).queryByKey(DTOFloskeln.class, id);
	}


	@Test
	@DisplayName("Test: Der Konstruktor setzt die ID-Zugriffe (getId/setId) korrekt auf das ID-Feld.")
	void testConstructorAndIdAccess() {
		// Teste getId indirekt via getMap()
		final DTOFloskeln k = new DTOFloskeln(999L, "Kürzel", "Ein Floskeltext");
		when(conn.queryAll(DTOFloskeln.class)).thenReturn(List.of(k));
		assertThat(repository.getMap()).containsEntry(999L, k);

		// Teste setId über die create-Methode
		when(conn.transactionGetNextID(DTOFloskeln.class)).thenReturn(1000L);
		when(conn.transactionPersist(k)).thenReturn(true);
		repository.create(k);
		assertThat(k.id).isEqualTo(1000L);
	}

	@ParameterizedTest(name = "Datenbank liefert {0} -> Ergebnis {0}")
	@ValueSource(booleans = { true, false })
	@DisplayName("kuerzelIsAlreadyUsedCreate | Ergebnis entspricht der Datenbankabfrage")
	void kuerzelIsAlreadyUsedCreate(final boolean exists) {
		when(conn.existsBy(QUERY_KUERZEL_CREATE, DTOFloskeln.class, "ZB")).thenReturn(exists);

		assertThat(repository.kuerzelIsAlreadyUsedCreate("ZB")).isEqualTo(exists);
	}

	@ParameterizedTest(name = "Datenbank liefert {0} -> Ergebnis {0}")
	@ValueSource(booleans = { true, false })
	@DisplayName("kuerzelIsAlreadyUsedPatch | Ergebnis entspricht der Datenbankabfrage")
	void kuerzelIsAlreadyUsedPatch(final boolean exists) {
		when(conn.existsBy(QUERY_KUERZEL_PATCH, DTOFloskeln.class, "ZB", 1L)).thenReturn(exists);

		assertThat(repository.kuerzelIsAlreadyUsedPatch("ZB", 1L)).isEqualTo(exists);
	}

}
