package de.svws_nrw.repo.schule.schuldatei;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.repo.RepositoryException;

/**
 * Tests für das {@link SchuldateiOrganisationseinheitArtRepositoryImpl}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SchuldateiOrganisationseinheitArtRepositoryImpl")
class SchuldateiOrganisationseinheitArtRepositoryImplTest {

	private static final String DELETE_ALL = "DELETE FROM DTOSchuldateiOrganisationseinheitArt";

	@Mock
	private DBEntityManager conn;

	@Test
	@DisplayName("deleteAll | entfernt alle Arten mit einer einzigen Anfrage")
	void deleteAll_executesSingleDelete() {
		when(conn.transactionExecuteDelete(DELETE_ALL)).thenReturn(15);

		assertThatCode(() -> new SchuldateiOrganisationseinheitArtRepositoryImpl(conn).deleteAll()).doesNotThrowAnyException();

		verify(conn).transactionExecuteDelete(DELETE_ALL);
	}

	@Test
	@DisplayName("deleteAll | wirft eine RepositoryException, wenn das Löschen fehlschlägt")
	void deleteAll_failure() {
		when(conn.transactionExecuteDelete(DELETE_ALL)).thenReturn(Integer.MIN_VALUE);

		assertThatThrownBy(() -> new SchuldateiOrganisationseinheitArtRepositoryImpl(conn).deleteAll()).isInstanceOf(RepositoryException.class);
	}

}
