package de.svws_nrw.service.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.repo.filter.FilterQueryRepository;
import de.svws_nrw.repo.filter.FilterQueryRepositoryFactory;

@ExtendWith(MockitoExtension.class)
@DisplayName("FilterQueryServiceFactory")
class FilterQueryServiceFactoryTest {

	@Mock
	private FilterQueryRepositoryFactory repositoryFactory;

	@Mock
	private FilterQueryRepository repository;

	@Test
	@DisplayName("getNewInstance | wirft NullPointerException, wenn die RepositoryFactory null ist")
	void repositoryFactoryNull() {
		assertThatThrownBy(() -> FilterQueryServiceFactory.getNewInstance(null))
				.isInstanceOf(NullPointerException.class)
				.hasMessageContaining("FilterQueryRepositoryFactory");
	}

	@Test
	@DisplayName("getService | erzeugt den Service mit dem Repository der RepositoryFactory")
	void getService() {
		when(repositoryFactory.getFilterQueryRepository()).thenReturn(repository);

		final var service = FilterQueryServiceFactory.getNewInstance(repositoryFactory).getService();

		assertThat(service).isNotNull();
		verify(repositoryFactory).getFilterQueryRepository();
	}
}
