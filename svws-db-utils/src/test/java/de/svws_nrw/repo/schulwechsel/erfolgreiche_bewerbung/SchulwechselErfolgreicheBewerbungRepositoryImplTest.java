package de.svws_nrw.repo.schulwechsel.erfolgreiche_bewerbung;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.repo.RepositoryException;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.Query;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SchulwechselErfolgreicheBewerbungRepositoryImplTest {

	@Mock
	private DBEntityManager conn;

	@InjectMocks
	private SchulwechselErfolgreicheBewerbungRepositoryImpl repository;

	// -------------------------------------------------------------------------
	// Konstruktor
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("Konstruktor | Erfolg")
	void constructor_success() {
		final var newRepository = new SchulwechselErfolgreicheBewerbungRepositoryImpl(conn);

		assertThat(newRepository)
				.isNotNull()
				.isInstanceOf(SchulwechselErfolgreicheBewerbungRepository.class);
	}

	// -------------------------------------------------------------------------
	// markAufgenommenIfNeu
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("markAufgenommenIfNeu")
	class MarkAufgenommenIfNeu {

		private static final String EXPECTED_QUERY = "UPDATE SchulwechselErfolgreicheBewerbung "
				+ "SET id_schueler = ?1, status = ?2, last_modified = ?3 "
				+ "WHERE id = ?4 AND id_schueler IS NULL AND status = ?5";
		private static final String LAST_MODIFIED = "2026-12-01 10:00:00";

		private Query query;

		@BeforeEach
		void setUp() {
			query = mock(Query.class, RETURNS_SELF);
			when(conn.getNativeQuery(EXPECTED_QUERY)).thenReturn(query);
		}

		@Test
		@DisplayName("Eine aktualisierte Zeile ergibt true")
		void markAufgenommenIfNeu_oneRow_returnsTrue() {
			when(query.executeUpdate()).thenReturn(1);

			final var result = repository.markAufgenommenIfNeu(5L, 99L, LAST_MODIFIED);

			assertThat(result).isTrue();
		}

		@Test
		@DisplayName("Keine aktualisierte Zeile ergibt false")
		void markAufgenommenIfNeu_zeroRows_returnsFalse() {
			when(query.executeUpdate()).thenReturn(0);

			final var result = repository.markAufgenommenIfNeu(5L, 99L, LAST_MODIFIED);

			assertThat(result).isFalse();
		}

		@Test
		@DisplayName("Schüler, neuer und erwarteter Status, Zeitstempel und Bewerbung werden als Parameter übergeben")
		void markAufgenommenIfNeu_setsAllParameters() {
			when(query.executeUpdate()).thenReturn(1);

			repository.markAufgenommenIfNeu(5L, 99L, LAST_MODIFIED);

			verify(query).setParameter(1, 99L);
			verify(query).setParameter(2, "aufgenommen");
			verify(query).setParameter(3, LAST_MODIFIED);
			verify(query).setParameter(4, 5L);
			verify(query).setParameter(5, "neu");
		}

		@Test
		@DisplayName("Ausstehende Einfügungen werden vor dem Update geschrieben (Flush)")
		void markAufgenommenIfNeu_flushesBeforeUpdate() {
			when(query.executeUpdate()).thenReturn(1);

			repository.markAufgenommenIfNeu(5L, 99L, LAST_MODIFIED);

			final InOrder inOrder = inOrder(conn, query);
			inOrder.verify(conn).transactionFlush();
			inOrder.verify(query).executeUpdate();
		}

		@Test
		@DisplayName("Fehler beim Update ergibt RepositoryException mit der Ursache")
		void markAufgenommenIfNeu_error_throwsRepositoryException() {
			final var cause = new PersistenceException("interne Details");
			when(query.executeUpdate()).thenThrow(cause);

			assertThatThrownBy(() -> repository.markAufgenommenIfNeu(5L, 99L, LAST_MODIFIED))
					.isInstanceOf(RepositoryException.class)
					.hasMessage("Die Bewerbung mit der ID 5 konnte nicht aktualisiert werden.")
					.hasCause(cause);
		}
	}
}
