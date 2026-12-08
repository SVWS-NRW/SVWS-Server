package de.svws_nrw.service.lehrer.unterrichtsfach;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.lehrer.DTOLehrerUnterrichtsfach;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.lehrer.unterrichtsfach.LehrerUnterrichtsfachRepository;
import jakarta.ws.rs.core.Response.Status;

/**
 * Diese Klasse testet das Anlegen, Ändern und Löschen mehrerer Einträge mit der Klasse {@link LehrerUnterrichtsfachService}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests für LehrerUnterrichtsfachService")
class LehrerUnterrichtsfachServiceTest {

	@Mock
	private LehrerUnterrichtsfachRepository repository;

	@InjectMocks
	private LehrerUnterrichtsfachService service;

	private MockedStatic<TransactionSupport> transactionSupport;

	@BeforeEach
	void setUp() {
		transactionSupport = mockStatic(TransactionSupport.class);
		transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());
	}

	@AfterEach
	void tearDown() {
		transactionSupport.close();
	}

	private static LehrerUnterrichtsfachCreateRequest createRequest(final long idLehrer, final long idFach) {
		final var createRequest = new LehrerUnterrichtsfachCreateRequest();
		createRequest.idLehrer = idLehrer;
		createRequest.idFach = idFach;
		createRequest.istSek1 = true;
		createRequest.istSek2 = false;
		return createRequest;
	}

	private static LehrerUnterrichtsfachBatchPatchRequest patchRequest(final long id) {
		final var patch = new LehrerUnterrichtsfachBatchPatchRequest();
		patch.id = id;
		patch.istSek2 = JsonNullable.of(true);
		return patch;
	}

	@Test
	@DisplayName("createMultiple legt die Fächer an, dasselbe Fach ist bei verschiedenen Lehrern zulässig")
	void createMultiple() {
		when(repository.getListByLehrerIds(List.of(1L, 2L))).thenReturn(List.of(new DTOLehrerUnterrichtsfach(100L, 1L, 11L, true, true)));
		when(repository.create(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

		final var result = service.createMultiple(List.of(createRequest(1L, 10L), createRequest(2L, 10L)));

		assertThat(result).extracting(f -> f.idLehrer, f -> f.idFach, f -> f.istSek1, f -> f.istSek2)
				.containsExactly(tuple(1L, 10L, true, false), tuple(2L, 10L, true, false));
	}

	@Test
	@DisplayName("createMultiple lehnt ein bereits vorhandenes Fach ab und legt nichts an")
	void createMultiple_vorhanden() {
		when(repository.getListByLehrerIds(List.of(1L, 2L))).thenReturn(List.of(new DTOLehrerUnterrichtsfach(100L, 2L, 10L, true, true)));
		final var createRequests = List.of(createRequest(1L, 10L), createRequest(2L, 10L));

		assertThatThrownBy(() -> service.createMultiple(createRequests))
				.isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e.getStatus()).isEqualTo(Status.BAD_REQUEST));
		verify(repository, never()).create(anyList());
	}

	@Test
	@DisplayName("createMultiple lehnt ein Fach ab, das für einen Lehrer doppelt übergeben wird")
	void createMultiple_doppelt() {
		when(repository.getListByLehrerIds(List.of(1L))).thenReturn(List.of());
		final var createRequests = List.of(createRequest(1L, 10L), createRequest(1L, 10L));

		assertThatThrownBy(() -> service.createMultiple(createRequests)).isInstanceOf(ApiOperationException.class);
		verify(repository, never()).create(anyList());
	}

	@Test
	@DisplayName("patchMultiple ändert nur die übergebenen Werte")
	void patchMultiple() {
		final var fach1 = new DTOLehrerUnterrichtsfach(100L, 1L, 10L, true, false);
		fach1.Bemerkung = "individuell";
		final var fach2 = new DTOLehrerUnterrichtsfach(200L, 2L, 10L, false, false);
		when(repository.findMapByIds(List.of(100L, 200L))).thenReturn(Map.of(100L, fach1, 200L, fach2));

		final var result = service.patchMultiple(List.of(patchRequest(100L), patchRequest(200L)));

		assertThat(result).extracting(f -> f.id, f -> f.istSek1, f -> f.istSek2, f -> f.bemerkung)
				.containsExactly(tuple(100L, true, true, "individuell"), tuple(200L, false, true, null));
		verify(repository).update(fach1);
		verify(repository).update(fach2);
	}

	@Test
	@DisplayName("patchMultiple meldet eine unbekannte ID mit NOT_FOUND")
	void patchMultiple_unbekannteId() {
		when(repository.findMapByIds(List.of(99L))).thenReturn(Map.of());
		final var patches = List.of(patchRequest(99L));

		assertThatThrownBy(() -> service.patchMultiple(patches))
				.isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e.getStatus()).isEqualTo(Status.NOT_FOUND));
	}

	@Test
	@DisplayName("deleteMultiple lehnt eine fehlende ID-Liste ab")
	void deleteMultiple_null() {
		assertThatThrownBy(() -> service.deleteMultiple(null))
				.isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e.getStatus()).isEqualTo(Status.BAD_REQUEST));
	}

}
