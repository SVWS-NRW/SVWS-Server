package de.svws_nrw.repo.schueler.telefon;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.erzieher.DTOSchuelerTelefon;

/**
 * Tests für die Klasse {@link SchuelerTelefonRepositoryImpl}.
 */
@ExtendWith(MockitoExtension.class)
class SchuelerTelefonRepositoryImplTest {

	private static final long ID_SCHUELER = 42L;

	@Mock
	private DBEntityManager conn;

	@InjectMocks
	private SchuelerTelefonRepositoryImpl repository;

	@Test
	@DisplayName("Konstruktor | Erstellt ein Repository für Telefoneinträge")
	void constructor_success() {
		final var newRepository = new SchuelerTelefonRepositoryImpl(conn);

		assertThat(newRepository)
				.isNotNull()
				.isInstanceOf(SchuelerTelefonRepository.class);
	}

	@Test
	@DisplayName("create | Vergibt die nächste freie ID und persistiert den Telefoneintrag")
	void create_vergibtId() {
		final var entity = new DTOSchuelerTelefon(0L, ID_SCHUELER);
		when(conn.transactionGetNextID(DTOSchuelerTelefon.class)).thenReturn(5L);
		when(conn.transactionPersist(entity)).thenReturn(true);

		assertThat(repository.create(entity))
				.isSameAs(entity)
				.returns(5L, e -> e.id);
	}

	@Test
	@DisplayName("getMap | Liefert alle Telefoneinträge als Map mit der ID als Schlüssel")
	void getMap_nachId() {
		final var entity = new DTOSchuelerTelefon(5L, ID_SCHUELER);
		when(conn.queryAll(DTOSchuelerTelefon.class)).thenReturn(List.of(entity));

		assertThat(repository.getMap()).containsExactlyEntriesOf(Map.of(5L, entity));
	}

	@Test
	@DisplayName("getListBySchuelerId | Bestimmt die Telefoneinträge über QUERY_BY_IDSCHUELER")
	void getListBySchuelerId_fragtDatenbankAb() {
		final var entities = List.of(new DTOSchuelerTelefon(1L, ID_SCHUELER), new DTOSchuelerTelefon(2L, ID_SCHUELER));
		when(conn.queryList(DTOSchuelerTelefon.QUERY_BY_IDSCHUELER, DTOSchuelerTelefon.class, ID_SCHUELER)).thenReturn(entities);

		assertThat(repository.getListBySchuelerId(ID_SCHUELER)).containsExactlyElementsOf(entities);
	}

	@Test
	@DisplayName("getListWithTelefonnummerBySchuelerIds | Filtert in der Abfrage auf eingetragene Telefonnummern")
	void getListWithTelefonnummerBySchuelerIds_fragtDatenbankAb() {
		final var ids = List.of(ID_SCHUELER, 43L);
		final var entities = List.of(new DTOSchuelerTelefon(1L, ID_SCHUELER));
		final var query = ArgumentCaptor.forClass(String.class);
		when(conn.queryList(query.capture(), eq(DTOSchuelerTelefon.class), eq(ids))).thenReturn(entities);

		assertThat(repository.getListWithTelefonnummerBySchuelerIds(ids)).containsExactlyElementsOf(entities);
		assertThat(query.getValue())
				.contains("e.idSchueler IN ?1")
				.contains("e.telefonnummer IS NOT NULL")
				.contains("e.telefonnummer <> ''");
	}

	@Test
	@DisplayName("getListWithTelefonnummerBySchuelerIds | Liefert ohne Abfrage eine leere Liste bei null")
	void getListWithTelefonnummerBySchuelerIds_null() {
		assertThat(repository.getListWithTelefonnummerBySchuelerIds(null)).isEmpty();
		verifyNoInteractions(conn);
	}

	@Test
	@DisplayName("getListWithTelefonnummerBySchuelerIds | Liefert ohne Abfrage eine leere Liste bei leerer Liste")
	void getListWithTelefonnummerBySchuelerIds_leer() {
		assertThat(repository.getListWithTelefonnummerBySchuelerIds(List.of())).isEmpty();
		verifyNoInteractions(conn);
	}

}
