package de.svws_nrw.repo.schule.kataloge.floskegruppe;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;

import de.svws_nrw.repo.schule.kataloge.floskelgruppe.FloskelgruppeRepositoryImpl;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.katalog.DTOFloskelgruppen;

@ExtendWith(MockitoExtension.class)
class FloskelgruppeRepositoryImplTest {

	private static final String QUERY_KUERZEL_CREATE =
			"SELECT g FROM DTOFloskelgruppen g WHERE LOWER(g.kuerzel) = LOWER(?1)";
	private static final String QUERY_KUERZEL_PATCH = QUERY_KUERZEL_CREATE + " AND g.id != ?2";
	private static final String QUERY_BEZEICHNUNG_CREATE =
			"SELECT g FROM DTOFloskelgruppen g WHERE LOWER(g.bezeichnung) = LOWER(?1)";
	private static final String QUERY_BEZEICHNUNG_PATCH = QUERY_BEZEICHNUNG_CREATE + " AND g.id != ?2";

	@Mock
	private DBEntityManager conn;

	@InjectMocks
	private FloskelgruppeRepositoryImpl repository;

	@Test
	@DisplayName("Test: Bestimme einen Eintrag anhand der ID.")
	void testGetById() {
		final long id = 42L;
		final String kuerzel = "Kürzel";
		final String bezeichnungen = "Bezeichnung";
		final DTOFloskelgruppen entity = new DTOFloskelgruppen(id, kuerzel, bezeichnungen);

		when(conn.queryByKey(DTOFloskelgruppen.class, id)).thenReturn(entity);

		final DTOFloskelgruppen result = repository.getById(id);

		assertNotNull(result);
		assertEquals(kuerzel, result.kuerzel);
		assertEquals(bezeichnungen, result.bezeichnung);
		verify(conn).queryByKey(DTOFloskelgruppen.class, id);
	}


	@Test
	@DisplayName("Test: Der Konstruktor setzt die ID-Zugriffe (getId/setId) korrekt auf das ID-Feld.")
	void testConstructorAndIdAccess() {
		// Teste getId indirekt via getMap()
		final DTOFloskelgruppen k = new DTOFloskelgruppen(999L, "Kürzel", "Bezeichnung");
		when(conn.queryAll(DTOFloskelgruppen.class)).thenReturn(List.of(k));
		assertThat(repository.getMap()).containsEntry(999L, k);

		// Teste setId über die create-Methode
		when(conn.transactionGetNextID(DTOFloskelgruppen.class)).thenReturn(1000L);
		when(conn.transactionPersist(k)).thenReturn(true);
		repository.create(k);
		assertThat(k.id).isEqualTo(1000L);
	}

	@ParameterizedTest(name = "Datenbank liefert {0} -> Ergebnis {0}")
	@ValueSource(booleans = { true, false })
	@DisplayName("kuerzelIsAlreadyUsedCreate | Ergebnis entspricht der Datenbankabfrage")
	void kuerzelIsAlreadyUsedCreate(final boolean exists) {
		when(conn.existsBy(QUERY_KUERZEL_CREATE, DTOFloskelgruppen.class, "ZB")).thenReturn(exists);

		assertThat(repository.kuerzelIsAlreadyUsedCreate("ZB")).isEqualTo(exists);
	}

	@ParameterizedTest(name = "Datenbank liefert {0} -> Ergebnis {0}")
	@ValueSource(booleans = { true, false })
	@DisplayName("kuerzelIsAlreadyUsedPatch | Ergebnis entspricht der Datenbankabfrage")
	void kuerzelIsAlreadyUsedPatch(final boolean exists) {
		when(conn.existsBy(QUERY_KUERZEL_PATCH, DTOFloskelgruppen.class, "ZB", 1L)).thenReturn(exists);

		assertThat(repository.kuerzelIsAlreadyUsedPatch("ZB", 1L)).isEqualTo(exists);
	}

	@ParameterizedTest(name = "Datenbank liefert {0} -> Ergebnis {0}")
	@ValueSource(booleans = { true, false })
	@DisplayName("bezeichnungIsAlreadyUsedCreate | Ergebnis entspricht der Datenbankabfrage")
	void bezeichnungIsAlreadyUsedCreate(final boolean exists) {
		when(conn.existsBy(QUERY_BEZEICHNUNG_CREATE, DTOFloskelgruppen.class, "Zeugnisbemerkung")).thenReturn(exists);

		assertThat(repository.bezeichnungIsAlreadyUsedCreate("Zeugnisbemerkung")).isEqualTo(exists);
	}

	@ParameterizedTest(name = "Datenbank liefert {0} -> Ergebnis {0}")
	@ValueSource(booleans = { true, false })
	@DisplayName("bezeichnungIsAlreadyUsedPatch | Ergebnis entspricht der Datenbankabfrage")
	void bezeichnungIsAlreadyUsedPatch(final boolean exists) {
		when(conn.existsBy(QUERY_BEZEICHNUNG_PATCH, DTOFloskelgruppen.class, "Zeugnisbemerkung", 1L)).thenReturn(exists);

		assertThat(repository.bezeichnungIsAlreadyUsedPatch("Zeugnisbemerkung", 1L)).isEqualTo(exists);
	}

	@ParameterizedTest(name = "Eingabe: {0}")
	@NullAndEmptySource
	@DisplayName("getReferencedIds | leeres Set bei null oder leerer Liste, ohne Datenbankabfrage")
	void getReferencedIdsNullOrEmpty(final List<Long> ids) {
		assertThat(repository.getReferencedIds(ids)).isEmpty();

		verify(conn, never()).query(any(String.class), eq(Long.class));
	}

	@Test
	@DisplayName("getReferencedIds | liefert die IDs aus der Datenbank")
	void getReferencedIds() {
		@SuppressWarnings("unchecked")
		final TypedQuery<Long> query = mock(TypedQuery.class);
		final var ids = List.of(1L, 2L, 3L);
		when(conn.query(any(String.class), eq(Long.class))).thenReturn(query);
		when(query.setParameter("ids", ids)).thenReturn(query);
		when(query.getResultList()).thenReturn(List.of(1L, 2L));

		assertThat(repository.getReferencedIds(ids)).isEqualTo(Set.of(1L, 2L));
	}

}
