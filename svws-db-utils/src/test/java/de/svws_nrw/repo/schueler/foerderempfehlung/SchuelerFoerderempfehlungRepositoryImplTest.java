package de.svws_nrw.repo.schueler.foerderempfehlung;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerFoerderempfehlung;

/**
 * Tests für die Klasse {@link SchuelerFoerderempfehlungRepositoryImpl}.
 */
@ExtendWith(MockitoExtension.class)
class SchuelerFoerderempfehlungRepositoryImplTest {

	private static final long ID_LERNABSCHNITT = 7L;

	@Mock
	private DBEntityManager conn;

	@InjectMocks
	private SchuelerFoerderempfehlungRepositoryImpl repository;

	@Test
	@DisplayName("Konstruktor | Erstellt ein Repository für Förderempfehlungen")
	void constructor_success() {
		final var newRepository = new SchuelerFoerderempfehlungRepositoryImpl(conn);

		assertThat(newRepository)
				.isNotNull()
				.isInstanceOf(SchuelerFoerderempfehlungRepository.class);
	}

	@Test
	@DisplayName("mapIdToParameter | Liefert die GUID als einziges Element")
	void mapIdToParameter_liefertGuid() {
		assertThat(repository.mapIdToParameter("guid-1")).containsExactly("guid-1");
	}

	@Test
	@DisplayName("findListByLernabschnitt | Bestimmt die Förderempfehlungen über QUERY_BY_IDLERNABSCHNITT")
	void findListByLernabschnitt_fragtDatenbankAb() {
		final var entities = List.of(new DTOSchuelerFoerderempfehlung("guid-1", "2026-11-26"),
				new DTOSchuelerFoerderempfehlung("guid-2", "2026-11-27"));
		when(conn.queryList(DTOSchuelerFoerderempfehlung.QUERY_BY_IDLERNABSCHNITT, DTOSchuelerFoerderempfehlung.class, ID_LERNABSCHNITT))
				.thenReturn(entities);

		assertThat(repository.findListByLernabschnitt(ID_LERNABSCHNITT)).containsExactlyElementsOf(entities);
	}

	@Test
	@DisplayName("findListByLernabschnitt | Liefert eine leere Liste, wenn keine Förderempfehlungen vorhanden sind")
	void findListByLernabschnitt_keineTreffer() {
		when(conn.queryList(DTOSchuelerFoerderempfehlung.QUERY_BY_IDLERNABSCHNITT, DTOSchuelerFoerderempfehlung.class, ID_LERNABSCHNITT))
				.thenReturn(List.of());

		assertThat(repository.findListByLernabschnitt(ID_LERNABSCHNITT)).isEmpty();
	}

	@Test
	@DisplayName("findListByIds | Bestimmt die Förderempfehlungen zu den GUIDs mit einer Abfrage")
	void findListByIds_fragtDatenbankAb() {
		final var guids = List.of("guid-1", "guid-2");
		final var entities = List.of(new DTOSchuelerFoerderempfehlung("guid-1", "2026-11-26"));
		when(conn.queryByKeyList(DTOSchuelerFoerderempfehlung.class, guids)).thenReturn(entities);

		assertThat(repository.findListByIds(guids)).containsExactlyElementsOf(entities);
	}

}
