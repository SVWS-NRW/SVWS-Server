package de.svws_nrw.service.schule.katalog.floskel;

import java.util.List;
import java.util.function.Supplier;

import de.svws_nrw.core.data.schule.FloskelJahrgangZuordnung;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.katalog.DTOFloskelnJahrgaenge;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schule.katalog.floskel.FloskelJahrgangZuordnungMapper;
import de.svws_nrw.repo.schule.kataloge.floskel.FloskelJahrgangRepository;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepository;
import jakarta.ws.rs.core.Response;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatException;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FloskelJahrgangZuordnungServiceTest {

	@Mock
	private FloskelJahrgangRepository repository;

	@Mock
	private JahrgangRepository jahrgangRepository;

	@Mock
	private FloskelJahrgangZuordnungMapper mapper;

	@InjectMocks
	private FloskelJahrgangZuordnungService service;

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

	private static FloskelJahrgangZuordnungCreateRequest createRequest() {
		final var request = new FloskelJahrgangZuordnungCreateRequest();
		request.idFloskel = 2L;
		request.idJahrgang = 3L;
		return request;
	}

	@Test
	@DisplayName("getListByIdFloskel | mappt die Zuordnungen der Floskel")
	void getListByIdFloskel() {
		final var entity = new DTOFloskelnJahrgaenge(1L, 2L, 3L);
		final var apiModel = new FloskelJahrgangZuordnung();
		when(repository.getListByIdFloskel(2L)).thenReturn(List.of(entity));
		when(mapper.toApi(entity)).thenReturn(apiModel);

		assertThat(service.getListByIdFloskel(2L)).containsExactly(apiModel);
	}

	@Test
	@DisplayName("create | legt die Zuordnung an und schreibt sie in die Datenbank")
	void create() {
		final var request = createRequest();
		final var entity = new DTOFloskelnJahrgaenge(1L, 2L, 3L);
		final var apiModel = new FloskelJahrgangZuordnung();
		when(repository.getListByIdFloskel(2L)).thenReturn(List.of(new DTOFloskelnJahrgaenge(9L, 2L, 4L)));
		when(jahrgangRepository.existsById(3L)).thenReturn(true);
		when(mapper.toDomain(request)).thenReturn(entity);
		when(repository.create(entity)).thenReturn(entity);
		when(mapper.toApi(entity)).thenReturn(apiModel);

		assertThat(service.create(request)).isSameAs(apiModel);

		final var order = inOrder(repository);
		order.verify(repository).create(entity);
		order.verify(repository).flush();
	}

	@Test
	@DisplayName("create | BAD_REQUEST bei vorhandener Kombination")
	void create_combinationExists() {
		final var request = createRequest();
		when(repository.getListByIdFloskel(2L)).thenReturn(List.of(new DTOFloskelnJahrgaenge(1L, 2L, 3L)));

		assertThatException()
				.isThrownBy(() -> service.create(request))
				.isInstanceOf(ApiOperationException.class)
				.withMessage("Die Kombination aus idFloskel 2 und idJahrgang 3 ist bereits vorhanden.")
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

		verify(repository, never()).create(any(DTOFloskelnJahrgaenge.class));
	}

	@Test
	@DisplayName("create | NOT_FOUND bei unbekanntem Jahrgang")
	void create_jahrgangNotFound() {
		final var request = createRequest();
		when(jahrgangRepository.existsById(3L)).thenReturn(false);

		assertThatException()
				.isThrownBy(() -> service.create(request))
				.isInstanceOf(ApiOperationException.class)
				.withMessage("Es wurde kein Jahrgang mit der id 3 gefunden.")
				.hasFieldOrPropertyWithValue("status", Response.Status.NOT_FOUND);

		verify(repository, never()).create(any(DTOFloskelnJahrgaenge.class));
	}

	@Test
	@DisplayName("delete | löscht die Zuordnungen und schreibt in die Datenbank")
	void delete() {
		final var entity = new DTOFloskelnJahrgaenge(1L, 2L, 3L);
		final var entities = List.of(entity);
		when(repository.findListByIds(List.of(1L))).thenReturn(entities);
		when(repository.delete(entities)).thenReturn(entities);

		assertThat(service.delete(List.of(1L)))
				.extracting(r -> r.id, r -> r.success)
				.containsExactly(tuple(1L, true));

		verify(repository).flush();
	}

}
