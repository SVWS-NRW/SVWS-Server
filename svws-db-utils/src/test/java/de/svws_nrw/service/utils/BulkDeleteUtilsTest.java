package de.svws_nrw.service.utils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.StringIdOperationResponse;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.BulkDeletionRepository;
import de.svws_nrw.repo.ReferencedBulkDeletionRepository;
import de.svws_nrw.repo.Repository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import jakarta.ws.rs.core.Response.Status;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BulkDeleteUtilsTest {

	private record TestEntity(long id) {
	}

	private record StringTestEntity(String id) {
	}

	private static final Function<TestEntity, Long> GET_ID = TestEntity::id;
	private static final Function<StringTestEntity, String> GET_STRING_ID = StringTestEntity::id;
	private static final String LABEL = "Testobjekt";

	@Mock
	private Repository<TestEntity> repository;

	@Mock
	private ReferencedBulkDeletionRepository<TestEntity, Long> referencedRepository;

	@Mock
	private BulkDeletionRepository<StringTestEntity, String> stringIdBulkRepository;

	@Mock
	private ReferencedBulkDeletionRepository<StringTestEntity, String> stringIdRepository;

	// --- delete ohne Referenzprüfung ---

	@Test
	void delete_repository_alleGefundenUndGeloescht_alleSuccess() {
		final var ids = List.of(1L, 2L, 3L);
		final var entities = List.of(new TestEntity(1L), new TestEntity(2L), new TestEntity(3L));
		when(repository.findListByIds(ids)).thenReturn(entities);
		when(repository.delete(entities)).thenReturn(entities);

		final var result = BulkDeleteUtils.delete(ids, repository, GET_ID, LABEL, BulkDeleteUtils.LONG_ID);

		assertThat(result)
				.hasSize(3)
				.allMatch(r -> r.success)
				.extracting(r -> r.id)
				.containsExactly(1L, 2L, 3L);
	}

	@Test
	void delete_repository_idNichtGefunden_error() {
		final var ids = List.of(1L, 2L);
		final var entities = List.of(new TestEntity(1L));
		when(repository.findListByIds(ids)).thenReturn(entities);
		when(repository.delete(entities)).thenReturn(entities);

		final var result = BulkDeleteUtils.delete(ids, repository, GET_ID, LABEL, BulkDeleteUtils.LONG_ID);

		assertThat(ergebnisFuer(result, 1L).success).isTrue();
		assertThat(ergebnisFuer(result, 2L))
				.satisfies(r -> {
					assertThat(r.success).isFalse();
					assertThat(r.log).anyMatch(m -> m.contains("nicht gefunden"));
				});
	}

	@Test
	void delete_repository_gefundenAberNichtGeloescht_error() {
		final var ids = List.of(1L);
		final var entities = List.of(new TestEntity(1L));
		when(repository.findListByIds(ids)).thenReturn(entities);
		when(repository.delete(entities)).thenReturn(Collections.emptyList());

		final var result = BulkDeleteUtils.delete(ids, repository, GET_ID, LABEL, BulkDeleteUtils.LONG_ID);

		assertThat(ergebnisFuer(result, 1L))
				.satisfies(r -> {
					assertThat(r.success).isFalse();
					assertThat(r.log).anyMatch(m -> m.contains("konnte nicht gelöscht werden"));
				});
	}

	@Test
	void delete_repository_gemischt_korrekteReihenfolge() {
		final var ids = List.of(3L, 1L, 2L);
		final var entities = List.of(new TestEntity(3L), new TestEntity(1L));
		when(repository.findListByIds(ids)).thenReturn(entities);
		when(repository.delete(entities)).thenReturn(entities);

		final var result = BulkDeleteUtils.delete(ids, repository, GET_ID, LABEL, BulkDeleteUtils.LONG_ID);

		assertThat(result)
				.extracting(r -> r.id)
				.containsExactly(1L, 2L, 3L);
		assertThat(ergebnisFuer(result, 1L).success).isTrue();
		assertThat(ergebnisFuer(result, 2L))
				.satisfies(r -> assertThat(r.success).isFalse());
		assertThat(ergebnisFuer(result, 3L).success).isTrue();
	}

	// --- deleteWithReferenceCheck mit numerischer ID ---

	@Test
	void delete_referenced_alleGefundenKeineReferenzAlleGeloescht_alleSuccess() {
		final var ids = List.of(1L, 2L, 3L);
		final var entities = List.of(new TestEntity(1L), new TestEntity(2L), new TestEntity(3L));
		when(referencedRepository.getReferencedIds(ids)).thenReturn(Set.of());
		when(referencedRepository.findListByIds(ids)).thenReturn(entities);
		when(referencedRepository.delete(entities)).thenReturn(entities);

		final var result = BulkDeleteUtils.deleteWithReferenceCheck(ids, referencedRepository, GET_ID, LABEL, BulkDeleteUtils.LONG_ID);

		assertThat(result)
				.hasSize(3)
				.allMatch(r -> r.success)
				.extracting(r -> r.id)
				.containsExactly(1L, 2L, 3L);
	}

	@Test
	void delete_referenced_idReferenziert_errorUndNichtAnDeleteWeitergegeben() {
		final var ids = List.of(1L, 2L);
		final var entities = List.of(new TestEntity(1L), new TestEntity(2L));
		final var unreferenced = List.of(new TestEntity(1L));
		when(referencedRepository.getReferencedIds(ids)).thenReturn(Set.of(2L));
		when(referencedRepository.findListByIds(ids)).thenReturn(entities);
		when(referencedRepository.delete(unreferenced)).thenReturn(unreferenced);

		final var result = BulkDeleteUtils.deleteWithReferenceCheck(ids, referencedRepository, GET_ID, LABEL, BulkDeleteUtils.LONG_ID);

		assertThat(ergebnisFuer(result, 1L).success).isTrue();
		assertThat(ergebnisFuer(result, 2L))
				.satisfies(r -> {
					assertThat(r.success).isFalse();
					assertThat(r.log).anyMatch(m -> m.contains("referenziert"));
				});
		verify(referencedRepository, never()).delete(entities);
	}

	@Test
	void delete_referenced_idNichtGefunden_error() {
		final var ids = List.of(1L, 2L);
		final var entities = List.of(new TestEntity(1L));
		when(referencedRepository.getReferencedIds(ids)).thenReturn(Set.of());
		when(referencedRepository.findListByIds(ids)).thenReturn(entities);
		when(referencedRepository.delete(entities)).thenReturn(entities);

		final var result = BulkDeleteUtils.deleteWithReferenceCheck(ids, referencedRepository, GET_ID, LABEL, BulkDeleteUtils.LONG_ID);

		assertThat(ergebnisFuer(result, 1L).success).isTrue();
		assertThat(ergebnisFuer(result, 2L))
				.satisfies(r -> {
					assertThat(r.success).isFalse();
					assertThat(r.log).anyMatch(m -> m.contains("nicht gefunden"));
				});
	}

	@Test
	void delete_referenced_gefundenNichtReferenziertAberNichtGeloescht_error() {
		final var ids = List.of(1L);
		final var entities = List.of(new TestEntity(1L));
		when(referencedRepository.getReferencedIds(ids)).thenReturn(Set.of());
		when(referencedRepository.findListByIds(ids)).thenReturn(entities);
		when(referencedRepository.delete(entities)).thenReturn(Collections.emptyList());

		final var result = BulkDeleteUtils.deleteWithReferenceCheck(ids, referencedRepository, GET_ID, LABEL, BulkDeleteUtils.LONG_ID);

		assertThat(ergebnisFuer(result, 1L))
				.satisfies(r -> {
					assertThat(r.success).isFalse();
					assertThat(r.log).anyMatch(m -> m.contains("konnte nicht gelöscht werden"));
				});
	}

	@Test
	void delete_referenced_gemischt_korrekteReihenfolge() {
		final var ids = List.of(3L, 1L, 2L);
		final var entities = List.of(new TestEntity(3L), new TestEntity(1L), new TestEntity(2L));
		final var unreferenced = List.of(new TestEntity(1L), new TestEntity(2L));
		when(referencedRepository.getReferencedIds(ids)).thenReturn(Set.of(3L));
		when(referencedRepository.findListByIds(ids)).thenReturn(entities);
		when(referencedRepository.delete(unreferenced)).thenReturn(unreferenced);

		final var result = BulkDeleteUtils.deleteWithReferenceCheck(ids, referencedRepository, GET_ID, LABEL, BulkDeleteUtils.LONG_ID);

		assertThat(result)
				.extracting(r -> r.id)
				.containsExactly(1L, 2L, 3L);
		assertThat(ergebnisFuer(result, 1L).success).isTrue();
		assertThat(ergebnisFuer(result, 2L).success).isTrue();
		assertThat(ergebnisFuer(result, 3L))
				.satisfies(r -> assertThat(r.success).isFalse());
	}

	@Test
	void delete_referenced_leereIdListe_leereRueckgabe() {
		when(referencedRepository.getReferencedIds(List.of())).thenReturn(Set.of());
		when(referencedRepository.findListByIds(List.of())).thenReturn(List.of());
		when(referencedRepository.delete(List.of())).thenReturn(List.of());

		final var result = BulkDeleteUtils.deleteWithReferenceCheck(List.of(), referencedRepository, GET_ID, LABEL, BulkDeleteUtils.LONG_ID);

		assertThat(result).isEmpty();
	}

	@Test
	void delete_referenced_idNichtGefunden_vollstaendigeMeldung() {
		final var ids = List.of(2L);
		when(referencedRepository.getReferencedIds(ids)).thenReturn(Set.of());
		when(referencedRepository.findListByIds(ids)).thenReturn(List.of());
		when(referencedRepository.delete(List.of())).thenReturn(List.of());

		final var result = BulkDeleteUtils.deleteWithReferenceCheck(ids, referencedRepository, GET_ID, LABEL, BulkDeleteUtils.LONG_ID);

		assertThat(result).singleElement()
				.satisfies(r -> assertThat(r.log).containsExactly("Testobjekt mit ID 2 wurde nicht gefunden."));
	}

	// --- delete mit Zeichenkette als ID ---

	@Test
	void delete_stringId_alleGefundenUndGeloescht_alleSuccess() {
		final var ids = List.of("A", "B");
		final var entities = List.of(new StringTestEntity("A"), new StringTestEntity("B"));
		when(stringIdBulkRepository.findListByIds(ids)).thenReturn(entities);
		when(stringIdBulkRepository.delete(entities)).thenReturn(entities);

		final var result = BulkDeleteUtils.delete(ids, stringIdBulkRepository, GET_STRING_ID, LABEL, BulkDeleteUtils.STRING_ID);

		assertThat(result)
				.hasSize(2)
				.allMatch(r -> r.success && r.log.isEmpty())
				.extracting(r -> r.id)
				.containsExactly("A", "B");
	}

	@Test
	void delete_stringId_idNichtGefunden_error() {
		final var ids = List.of("A", "Z");
		final var entities = List.of(new StringTestEntity("A"));
		when(stringIdBulkRepository.findListByIds(ids)).thenReturn(entities);
		when(stringIdBulkRepository.delete(entities)).thenReturn(entities);

		final var result = BulkDeleteUtils.delete(ids, stringIdBulkRepository, GET_STRING_ID, LABEL, BulkDeleteUtils.STRING_ID);

		assertThat(stringErgebnisFuer(result, "A").success).isTrue();
		assertThat(stringErgebnisFuer(result, "Z"))
				.returns(false, r -> r.success)
				.returns(List.of("Testobjekt mit ID Z wurde nicht gefunden."), r -> r.log);
	}

	@Test
	void delete_stringId_gefundenAberNichtGeloescht_error() {
		final var ids = List.of("A");
		final var entities = List.of(new StringTestEntity("A"));
		when(stringIdBulkRepository.findListByIds(ids)).thenReturn(entities);
		when(stringIdBulkRepository.delete(entities)).thenReturn(Collections.emptyList());

		final var result = BulkDeleteUtils.delete(ids, stringIdBulkRepository, GET_STRING_ID, LABEL, BulkDeleteUtils.STRING_ID);

		assertThat(result).singleElement()
				.returns("A", r -> r.id)
				.returns(false, r -> r.success)
				.returns(List.of("Testobjekt mit ID A konnte nicht gelöscht werden."), r -> r.log);
	}

	@Test
	void delete_stringId_gemischt_aufsteigendNachIdSortiert() {
		final var ids = List.of("C", "A", "B");
		final var entities = List.of(new StringTestEntity("C"), new StringTestEntity("A"));
		when(stringIdBulkRepository.findListByIds(ids)).thenReturn(entities);
		when(stringIdBulkRepository.delete(entities)).thenReturn(entities);

		final var result = BulkDeleteUtils.delete(ids, stringIdBulkRepository, GET_STRING_ID, LABEL, BulkDeleteUtils.STRING_ID);

		assertThat(result)
				.extracting(r -> r.id, r -> r.success)
				.containsExactly(tuple("A", true), tuple("B", false), tuple("C", true));
	}

	@Test
	void delete_stringId_leereIdListe_leereRueckgabe() {
		when(stringIdBulkRepository.findListByIds(List.of())).thenReturn(List.of());
		when(stringIdBulkRepository.delete(List.of())).thenReturn(List.of());

		final var result = BulkDeleteUtils.delete(List.of(), stringIdBulkRepository, GET_STRING_ID, LABEL, BulkDeleteUtils.STRING_ID);

		assertThat(result).isEmpty();
	}

	// --- deleteWithReferenceCheck mit Zeichenkette als ID ---

	@Test
	void delete_referencedStringId_alleGefundenKeineReferenzAlleGeloescht_alleSuccess() {
		final var ids = List.of("A", "B");
		final var entities = List.of(new StringTestEntity("A"), new StringTestEntity("B"));
		when(stringIdRepository.getReferencedIds(ids)).thenReturn(Set.of());
		when(stringIdRepository.findListByIds(ids)).thenReturn(entities);
		when(stringIdRepository.delete(entities)).thenReturn(entities);

		final var result = BulkDeleteUtils.deleteWithReferenceCheck(ids, stringIdRepository, GET_STRING_ID, LABEL, BulkDeleteUtils.STRING_ID);

		assertThat(result)
				.hasSize(2)
				.allMatch(r -> r.success && r.log.isEmpty())
				.extracting(r -> r.id)
				.containsExactly("A", "B");
	}

	@Test
	void delete_referencedStringId_idReferenziert_errorUndNichtAnDeleteWeitergegeben() {
		final var ids = List.of("A", "B");
		final var entities = List.of(new StringTestEntity("A"), new StringTestEntity("B"));
		final var unreferenced = List.of(new StringTestEntity("A"));
		when(stringIdRepository.getReferencedIds(ids)).thenReturn(Set.of("B"));
		when(stringIdRepository.findListByIds(ids)).thenReturn(entities);
		when(stringIdRepository.delete(unreferenced)).thenReturn(unreferenced);

		final var result = BulkDeleteUtils.deleteWithReferenceCheck(ids, stringIdRepository, GET_STRING_ID, LABEL, BulkDeleteUtils.STRING_ID);

		assertThat(stringErgebnisFuer(result, "A").success).isTrue();
		assertThat(stringErgebnisFuer(result, "B"))
				.satisfies(r -> {
					assertThat(r.success).isFalse();
					assertThat(r.log).containsExactly("Testobjekt mit ID B ist referenziert und kann nicht gelöscht werden.");
				});
		verify(stringIdRepository, never()).delete(entities);
	}

	@Test
	void delete_referencedStringId_idNichtGefunden_error() {
		final var ids = List.of("A", "Z");
		final var entities = List.of(new StringTestEntity("A"));
		when(stringIdRepository.getReferencedIds(ids)).thenReturn(Set.of());
		when(stringIdRepository.findListByIds(ids)).thenReturn(entities);
		when(stringIdRepository.delete(entities)).thenReturn(entities);

		final var result = BulkDeleteUtils.deleteWithReferenceCheck(ids, stringIdRepository, GET_STRING_ID, LABEL, BulkDeleteUtils.STRING_ID);

		assertThat(stringErgebnisFuer(result, "A").success).isTrue();
		assertThat(stringErgebnisFuer(result, "Z"))
				.satisfies(r -> {
					assertThat(r.success).isFalse();
					assertThat(r.log).containsExactly("Testobjekt mit ID Z wurde nicht gefunden.");
				});
	}

	@Test
	void delete_referencedStringId_gefundenNichtReferenziertAberNichtGeloescht_error() {
		final var ids = List.of("A");
		final var entities = List.of(new StringTestEntity("A"));
		when(stringIdRepository.getReferencedIds(ids)).thenReturn(Set.of());
		when(stringIdRepository.findListByIds(ids)).thenReturn(entities);
		when(stringIdRepository.delete(entities)).thenReturn(Collections.emptyList());

		final var result = BulkDeleteUtils.deleteWithReferenceCheck(ids, stringIdRepository, GET_STRING_ID, LABEL, BulkDeleteUtils.STRING_ID);

		assertThat(result).singleElement()
				.satisfies(r -> {
					assertThat(r.id).isEqualTo("A");
					assertThat(r.success).isFalse();
					assertThat(r.log).containsExactly("Testobjekt mit ID A konnte nicht gelöscht werden.");
				});
	}

	@Test
	void delete_referencedStringId_gemischt_aufsteigendNachIdSortiert() {
		final var ids = List.of("C", "A", "B");
		final var entities = List.of(new StringTestEntity("C"), new StringTestEntity("A"), new StringTestEntity("B"));
		final var unreferenced = List.of(new StringTestEntity("A"), new StringTestEntity("B"));
		when(stringIdRepository.getReferencedIds(ids)).thenReturn(Set.of("C"));
		when(stringIdRepository.findListByIds(ids)).thenReturn(entities);
		when(stringIdRepository.delete(unreferenced)).thenReturn(unreferenced);

		final var result = BulkDeleteUtils.deleteWithReferenceCheck(ids, stringIdRepository, GET_STRING_ID, LABEL, BulkDeleteUtils.STRING_ID);

		assertThat(result)
				.extracting(r -> r.id, r -> r.success)
				.containsExactly(tuple("A", true), tuple("B", true), tuple("C", false));
	}

	@Test
	void delete_referencedStringId_leereIdListe_leereRueckgabe() {
		when(stringIdRepository.getReferencedIds(List.of())).thenReturn(Set.of());
		when(stringIdRepository.findListByIds(List.of())).thenReturn(List.of());
		when(stringIdRepository.delete(List.of())).thenReturn(List.of());

		final var result = BulkDeleteUtils.deleteWithReferenceCheck(List.of(), stringIdRepository, GET_STRING_ID, LABEL, BulkDeleteUtils.STRING_ID);

		assertThat(result).isEmpty();
	}

	// --- doppelte IDs ---

	@Test
	void delete_doppelteIds_eineAntwortJeId() {
		final var ids = List.of(9L, 5L, 9L);
		final var uniqueIds = List.of(9L, 5L);
		final var entities = List.of(new TestEntity(9L), new TestEntity(5L));
		when(repository.findListByIds(uniqueIds)).thenReturn(entities);
		when(repository.delete(entities)).thenReturn(entities);

		final var result = BulkDeleteUtils.delete(ids, repository, GET_ID, LABEL, BulkDeleteUtils.LONG_ID);

		assertThat(result)
				.allMatch(r -> r.success)
				.extracting(r -> r.id)
				.containsExactly(5L, 9L);
	}

	@Test
	void deleteWithReferenceCheck_doppelteIds_eineAntwortJeId() {
		final var ids = List.of(9L, 5L, 9L);
		final var uniqueIds = List.of(9L, 5L);
		final var entities = List.of(new TestEntity(9L), new TestEntity(5L));
		when(referencedRepository.getReferencedIds(uniqueIds)).thenReturn(Set.of());
		when(referencedRepository.findListByIds(uniqueIds)).thenReturn(entities);
		when(referencedRepository.delete(entities)).thenReturn(entities);

		final var result = BulkDeleteUtils.deleteWithReferenceCheck(ids, referencedRepository, GET_ID, LABEL, BulkDeleteUtils.LONG_ID);

		assertThat(result)
				.allMatch(r -> r.success)
				.extracting(r -> r.id)
				.containsExactly(5L, 9L);
	}

	// --- Hilfsmethoden ---

	private static LongIdOperationResponse ergebnisFuer(final List<LongIdOperationResponse> result, final long id) {
		return result.stream()
				.filter(r -> r.id == id)
				.findFirst()
				.orElseThrow(() -> new AssertionError("Kein Ergebnis für ID " + id));
	}

	private static StringIdOperationResponse stringErgebnisFuer(final List<StringIdOperationResponse> result, final String id) {
		return result.stream()
				.filter(r -> id.equals(r.id))
				.findFirst()
				.orElseThrow(() -> new AssertionError("Kein Ergebnis für ID " + id));
	}

	// --- validateIds ---

	@Test
	void validateIds_gueltig() {
		final var ids = List.of(1L, 2L);

		assertThatCode(() -> BulkDeleteUtils.validateIds(ids)).doesNotThrowAnyException();
	}

	@Test
	void validateIds_null() {
		assertThatThrownBy(() -> BulkDeleteUtils.validateIds(null))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST);
	}

	@Test
	void validateIds_mitNullWert() {
		final var ids = Arrays.asList(1L, null);

		assertThatThrownBy(() -> BulkDeleteUtils.validateIds(ids))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST);
	}

	@Test
	void delete_idsNull_badRequestOhneDatenbankzugriff() {
		assertThatThrownBy(() -> BulkDeleteUtils.delete(null, repository, GET_ID, LABEL, BulkDeleteUtils.LONG_ID))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST);
		verifyNoInteractions(repository);
	}

	@Test
	void delete_idsMitNullWert_badRequestOhneDatenbankzugriff() {
		final var ids = Arrays.asList(1L, null);

		assertThatThrownBy(() -> BulkDeleteUtils.delete(ids, repository, GET_ID, LABEL, BulkDeleteUtils.LONG_ID))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST);
		verifyNoInteractions(repository);
	}

	@Test
	void deleteWithReferenceCheck_idsNull_badRequestOhneDatenbankzugriff() {
		assertThatThrownBy(() -> BulkDeleteUtils.deleteWithReferenceCheck(null, referencedRepository, GET_ID, LABEL, BulkDeleteUtils.LONG_ID))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST);
		verifyNoInteractions(referencedRepository);
	}

	@Test
	void deleteWithReferenceCheck_idsMitNullWert_badRequestOhneDatenbankzugriff() {
		final var ids = Arrays.asList(1L, null);

		assertThatThrownBy(() -> BulkDeleteUtils.deleteWithReferenceCheck(ids, referencedRepository, GET_ID, LABEL, BulkDeleteUtils.LONG_ID))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST);
		verifyNoInteractions(referencedRepository);
	}

}
