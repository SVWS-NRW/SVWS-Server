package de.svws_nrw.controller.filter;

import static jakarta.ws.rs.core.Response.Status.BAD_REQUEST;
import static jakarta.ws.rs.core.Response.Status.OK;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.core.data.filter.FilterQueryRequest;
import de.svws_nrw.core.data.filter.FilterQueryResponse;
import de.svws_nrw.core.types.filter.FilterDomain;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.filter.FilterQueryService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.MediaType;

@ExtendWith(MockitoExtension.class)
@DisplayName("FilterQueryControllerImpl")
class FilterQueryControllerImplTest {

	@Mock
	private FilterQueryService service;

	private MockedStatic<BeanValidator> beanValidatorMock;

	private FilterQueryControllerImpl cut;

	@BeforeEach
	void setUp() {
		beanValidatorMock = mockStatic(BeanValidator.class);
		cut = new FilterQueryControllerImpl(service);
	}

	@AfterEach
	void tearDown() {
		beanValidatorMock.close();
	}

	@Test
	@DisplayName("query | validiert die Anfrage, delegiert an den Service und gibt 200 mit den IDs als JSON zurück")
	void querySuccess() {
		final var request = new FilterQueryRequest();
		final var result = new FilterQueryResponse();
		result.ids.add(5L);
		when(service.query(FilterDomain.SCHUELER, request)).thenReturn(result);

		final var response = cut.query(FilterDomain.SCHUELER, request);

		assertThat(response)
				.returns(OK.getStatusCode(), r -> r.getStatus())
				.returns(MediaType.APPLICATION_JSON_TYPE, r -> r.getMediaType())
				.returns(result, r -> r.getEntity());
		beanValidatorMock.verify(() -> BeanValidator.validate(request));
		verify(service).query(FilterDomain.SCHUELER, request);
	}

	@Test
	@DisplayName("query | gibt 200 mit leerer ID-Liste zurück, wenn der Service nichts findet")
	void queryEmpty() {
		final var request = new FilterQueryRequest();
		when(service.query(FilterDomain.SCHUELER, request)).thenReturn(new FilterQueryResponse());

		final var response = cut.query(FilterDomain.SCHUELER, request);

		assertThat(response.getStatus()).isEqualTo(OK.getStatusCode());
		assertThat(((FilterQueryResponse) response.getEntity()).ids).isEmpty();
	}

	@Test
	@DisplayName("query | reicht den Fehler der Validierung weiter und ruft den Service nicht auf")
	void queryInvalidRequest() {
		final var request = new FilterQueryRequest();
		final var error = new ApiOperationException(BAD_REQUEST, "filter: ungültig");
		beanValidatorMock.when(() -> BeanValidator.validate(request)).thenThrow(error);

		assertThatThrownBy(() -> cut.query(FilterDomain.SCHUELER, request)).isSameAs(error);
		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("query | reicht Fehler des Services unverändert weiter")
	void queryServiceError() {
		final var request = new FilterQueryRequest();
		final var error = new ApiOperationException(BAD_REQUEST, "filter.conditions[0]: unbekannt");
		when(service.query(FilterDomain.SCHUELER, request)).thenThrow(error);

		assertThatThrownBy(() -> cut.query(FilterDomain.SCHUELER, request)).isSameAs(error);
		verify(service).query(FilterDomain.SCHUELER, request);
	}
}
