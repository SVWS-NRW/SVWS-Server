package de.svws_nrw.repo.schule.kataloge.telefonart;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.erzieher.DTOTelefonArt;
import jakarta.persistence.TypedQuery;

/**
 * Tests für die Klasse {@link TelefonartRepositoryImpl}.
 */
@ExtendWith(MockitoExtension.class)
class TelefonartRepositoryImplTest {

	@Mock
	private DBEntityManager conn;

	@Mock
	private TypedQuery<Long> query;

	@InjectMocks
	private TelefonartRepositoryImpl repository;

	@Test
	@DisplayName("Konstruktor | Erstellt ein Repository für Telefonarten")
	void constructor_success() {
		final var newRepository = new TelefonartRepositoryImpl(conn);

		assertThat(newRepository)
				.isNotNull()
				.isInstanceOf(TelefonartRepository.class);
	}

	@Test
	@DisplayName("create | Vergibt die nächste freie ID und persistiert die Telefonart")
	void create_vergibtId() {
		final var entity = new DTOTelefonArt(0L, "Mobil");
		when(conn.transactionGetNextID(DTOTelefonArt.class)).thenReturn(3L);
		when(conn.transactionPersist(entity)).thenReturn(true);

		assertThat(repository.create(entity))
				.isSameAs(entity)
				.returns(3L, e -> e.id);
	}

	@Test
	@DisplayName("getMap | Liefert alle Telefonarten als Map mit der ID als Schlüssel")
	void getMap_nachId() {
		final var entity = new DTOTelefonArt(3L, "Mobil");
		when(conn.queryAll(DTOTelefonArt.class)).thenReturn(List.of(entity));

		assertThat(repository.getMap()).containsExactlyEntriesOf(Map.of(3L, entity));
	}

	@Test
	@DisplayName("existsById | Liefert true, wenn die Telefonart existiert")
	void existsById_gefunden() {
		when(conn.existsBy(DTOTelefonArt.QUERY_BY_ID, DTOTelefonArt.class, 3L)).thenReturn(true);

		assertThat(repository.existsById(3L)).isTrue();
	}

	@Test
	@DisplayName("existsById | Liefert false, wenn die Telefonart nicht existiert")
	void existsById_nichtGefunden() {
		when(conn.existsBy(DTOTelefonArt.QUERY_BY_ID, DTOTelefonArt.class, 4L)).thenReturn(false);

		assertThat(repository.existsById(4L)).isFalse();
	}

	@Test
	@DisplayName("getReferencedIds | Liefert die IDs der bei Schülern verwendeten Telefonarten")
	void getReferencedIds() {
		final var ids = List.of(1L, 2L);
		when(conn.query("SELECT DISTINCT s.idTelefonArt FROM DTOSchuelerTelefon s WHERE s.idTelefonArt IN :ids", Long.class)).thenReturn(query);
		when(query.setParameter("ids", ids)).thenReturn(query);
		when(query.getResultList()).thenReturn(List.of(2L));

		assertThat(repository.getReferencedIds(ids)).containsExactly(2L);
	}

	@Test
	@DisplayName("getReferencedIds | Fragt bei leerer Liste nicht in der Datenbank nach")
	void getReferencedIds_emptyList() {
		assertThat(repository.getReferencedIds(List.of())).isEmpty();

		verifyNoInteractions(conn);
	}

	@Test
	@DisplayName("bezeichnungIsAlreadyUsedCreate | Prüft ohne Beachtung der Groß-/Kleinschreibung")
	void bezeichnungIsAlreadyUsedCreate() {
		when(conn.existsBy("SELECT e FROM DTOTelefonArt e WHERE LOWER(e.bezeichnung) = LOWER(?1)", DTOTelefonArt.class, "Mobil"))
				.thenReturn(true);

		assertThat(repository.bezeichnungIsAlreadyUsedCreate("Mobil")).isTrue();
	}

	@Test
	@DisplayName("bezeichnungIsAlreadyUsedPatch | Prüft ohne die eigene ID")
	void bezeichnungIsAlreadyUsedPatch() {
		when(conn.existsBy("SELECT e FROM DTOTelefonArt e WHERE LOWER(e.bezeichnung) = LOWER(?1) AND e.id <> ?2", DTOTelefonArt.class, "Mobil", 3L))
				.thenReturn(true);

		assertThat(repository.bezeichnungIsAlreadyUsedPatch("Mobil", 3L)).isTrue();
	}

}
