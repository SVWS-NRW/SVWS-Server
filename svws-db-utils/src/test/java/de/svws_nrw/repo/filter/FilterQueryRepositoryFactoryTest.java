package de.svws_nrw.repo.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import org.jboss.resteasy.core.ResteasyContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.db.DBEntityManager;
import jakarta.servlet.http.HttpServletRequest;

@ExtendWith(MockitoExtension.class)
@DisplayName("FilterQueryRepositoryFactory")
class FilterQueryRepositoryFactoryTest {

	@Mock
	private DBEntityManager mockedConn;

	@Mock
	private HttpServletRequest mockedRequest;

	@BeforeEach
	void setup() {
		ResteasyContext.pushContext(HttpServletRequest.class, mockedRequest);
		when(mockedRequest.getAttribute("connection")).thenReturn(mockedConn);
	}

	@AfterEach
	void tearDown() {
		ResteasyContext.clearContextData();
	}

	@Test
	@DisplayName("getFilterQueryRepository | erzeugt das Repository")
	void getFilterQueryRepository() {
		final var factory = FilterQueryRepositoryFactory.getNewInstance();

		assertThat(factory.getFilterQueryRepository()).isInstanceOf(FilterQueryRepositoryImpl.class);
	}

	@Test
	@DisplayName("getFilterQueryRepository | liefert innerhalb einer Factory dieselbe Instanz")
	void getFilterQueryRepositoryIsCached() {
		final var factory = FilterQueryRepositoryFactory.getNewInstance();

		assertThat(factory.getFilterQueryRepository()).isSameAs(factory.getFilterQueryRepository());
	}
}
