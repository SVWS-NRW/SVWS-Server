package de.svws_nrw.service.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.core.data.filter.FilterCondition;
import de.svws_nrw.core.data.filter.FilterQueryRequest;
import de.svws_nrw.core.types.filter.FilterComparator;
import de.svws_nrw.core.types.filter.FilterDomain;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.filter.FilterConditionNode;
import de.svws_nrw.repo.filter.FilterEntityDescriptor;
import de.svws_nrw.repo.filter.FilterQuery;
import de.svws_nrw.repo.filter.FilterQueryRepository;
import jakarta.ws.rs.core.Response.Status;

@ExtendWith(MockitoExtension.class)
@DisplayName("FilterQueryService")
class FilterQueryServiceTest {

	private static final long ID_ABSCHNITT = 42L;

	@Mock
	private FilterQueryRepository repository;

	private FilterQueryService cut;

	@BeforeEach
	void setUp() {
		cut = new FilterQueryService(FilterRegistry.defaults(), repository);
	}

	private static FilterQueryRequest requestWithStatus(final String... statusIds) {
		final var condition = new FilterCondition();
		condition.attribute = "schueler.status";
		condition.comparator = "in";
		condition.values = new ArrayList<>(List.of(statusIds));
		final var request = new FilterQueryRequest();
		request.idSchuljahresabschnitt = ID_ABSCHNITT;
		request.filter.conditions.add(condition);
		return request;
	}

	@Nested
	@DisplayName("Konstruktor")
	class Constructor {

		@Test
		@DisplayName("wirft NullPointerException, wenn die FilterRegistry null ist")
		void registryNull() {
			assertThatThrownBy(() -> new FilterQueryService(null, repository))
					.isInstanceOf(NullPointerException.class)
					.hasMessageContaining("FilterRegistry");
		}

		@Test
		@DisplayName("wirft NullPointerException, wenn das Repository null ist")
		void repositoryNull() {
			final var registry = FilterRegistry.defaults();

			assertThatThrownBy(() -> new FilterQueryService(registry, null))
					.isInstanceOf(NullPointerException.class)
					.hasMessageContaining("FilterQueryRepository");
		}
	}

	@Nested
	@DisplayName("query")
	class Query {

		@Test
		@DisplayName("übersetzt die Anfrage, führt sie im Repository aus und liefert die gefundenen IDs")
		void returnsIdsOfRepository() {
			final var captor = ArgumentCaptor.forClass(FilterQuery.class);
			final var descriptor = FilterRegistry.defaults().getEntityDescriptor(FilterDomain.SCHUELER).orElseThrow();
			when(repository.findIds(eq(descriptor), captor.capture())).thenReturn(List.of(5L, 9L));

			final var result = cut.query(FilterDomain.SCHUELER, requestWithStatus("2", "3"));

			assertThat(result.ids).containsExactly(5L, 9L);
			assertThat(captor.getValue())
					.returns(ID_ABSCHNITT, FilterQuery::idSchuljahresabschnitt)
					.satisfies(query -> assertThat(query.root().conditions())
							.containsExactly(new FilterConditionNode("idStatus", FilterComparator.IN, List.of(2, 3))));
		}

		@Test
		@DisplayName("liefert eine leere ID-Liste, wenn das Repository nichts findet")
		void returnsEmptyIds() {
			when(repository.findIds(any(FilterEntityDescriptor.class), any(FilterQuery.class))).thenReturn(List.of());

			assertThat(cut.query(FilterDomain.SCHUELER, requestWithStatus("2")).ids).isEmpty();
		}

		@Test
		@DisplayName("wirft NullPointerException, wenn die Domäne null ist")
		void domainNull() {
			final var request = requestWithStatus("2");

			assertThatThrownBy(() -> cut.query(null, request))
					.isInstanceOf(NullPointerException.class)
					.hasMessageContaining("Domäne");
		}

		@Test
		@DisplayName("wirft BAD_REQUEST bei einer ungültigen Anfrage und führt keine Abfrage aus")
		void invalidRequest() {
			final var request = requestWithStatus("abc");

			assertThatThrownBy(() -> cut.query(FilterDomain.SCHUELER, request))
					.isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e.getStatus()).isEqualTo(Status.BAD_REQUEST));
			verifyNoInteractions(repository);
		}

		@Test
		@DisplayName("wirft INTERNAL_SERVER_ERROR, wenn für die Domäne keine Entity konfiguriert ist")
		void domainWithoutEntity() {
			final var serviceWithoutEntities = new FilterQueryService(new FilterRegistry(Map.of(), Map.of()), repository);
			final var request = requestWithStatus("2");

			assertThatThrownBy(() -> serviceWithoutEntities.query(FilterDomain.SCHUELER, request))
					.isInstanceOfSatisfying(ApiOperationException.class, e -> {
						assertThat(e.getStatus()).isEqualTo(Status.INTERNAL_SERVER_ERROR);
						assertThat(e.getBody()).asString().contains("schueler");
					});
			verifyNoInteractions(repository);
		}
	}
}
