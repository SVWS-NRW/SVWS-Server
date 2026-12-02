package de.svws_nrw.controller.schueler.foerderempfehlung;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.asd.data.schueler.SchuelerFoerderempfehlung;
import de.svws_nrw.core.data.StringIdOperationResponse;
import de.svws_nrw.service.schueler.foerderempfehlung.SchuelerFoerderempfehlungCreateRequest;
import de.svws_nrw.service.schueler.foerderempfehlung.SchuelerFoerderempfehlungPatchRequest;
import de.svws_nrw.service.schueler.foerderempfehlung.SchuelerFoerderempfehlungService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.validation.ValidationException;
import jakarta.ws.rs.core.Response;

/**
 * Tests für den {@link SchuelerFoerderempfehlungControllerImpl}.
 */
@ExtendWith(MockitoExtension.class)
class SchuelerFoerderempfehlungControllerImplTest {

	private static final String GUID = "guid-1";

	@Mock
	private SchuelerFoerderempfehlungService service;

	private SchuelerFoerderempfehlungControllerImpl controller;

	private MockedStatic<BeanValidator> beanValidatorMock;

	@BeforeEach
	void setUp() {
		controller = new SchuelerFoerderempfehlungControllerImpl(service);
		beanValidatorMock = mockStatic(BeanValidator.class);
	}

	@AfterEach
	void tearDown() {
		beanValidatorMock.close();
	}

	@Test
	@DisplayName("getListByLernabschnitt | Liefert die Förderempfehlungen mit Status 200")
	void getListByLernabschnitt_success() {
		final var daten = List.of(new SchuelerFoerderempfehlung());
		when(service.getListByLernabschnitt(7L)).thenReturn(daten);

		final var response = controller.getListByLernabschnitt(7L);

		assertThat(response)
				.returns(Response.Status.OK.getStatusCode(), Response::getStatus)
				.returns(daten, Response::getEntity);
	}

	@Test
	@DisplayName("getByGuid | Liefert die Förderempfehlung mit Status 200")
	void getByGuid_success() {
		final var daten = new SchuelerFoerderempfehlung();
		when(service.getByGuid(GUID)).thenReturn(daten);

		final var response = controller.getByGuid(GUID);

		assertThat(response)
				.returns(Response.Status.OK.getStatusCode(), Response::getStatus)
				.returns(daten, Response::getEntity);
	}

	@Test
	@DisplayName("create | Validiert den Request und liefert die angelegte Förderempfehlung mit Status 201")
	void create_success() {
		final var request = new SchuelerFoerderempfehlungCreateRequest();
		final var created = new SchuelerFoerderempfehlung();
		when(service.create(request)).thenReturn(created);

		final var response = controller.create(request);

		assertThat(response)
				.returns(Response.Status.CREATED.getStatusCode(), Response::getStatus)
				.returns(created, Response::getEntity);
		beanValidatorMock.verify(() -> BeanValidator.validate(request), times(1));
	}

	@Test
	@DisplayName("create | Validierungsfehler verhindert den Aufruf des Services")
	void create_validationError() {
		final var request = new SchuelerFoerderempfehlungCreateRequest();
		beanValidatorMock.when(() -> BeanValidator.validate(request)).thenThrow(new ValidationException("Validation failed"));

		assertThatThrownBy(() -> controller.create(request))
				.isInstanceOf(ValidationException.class)
				.hasMessage("Validation failed");
		verify(service, never()).create(any());
	}

	@Test
	@DisplayName("patch | Validiert den Patch und liefert die geänderte Förderempfehlung mit Status 200")
	void patch_success() {
		final var patch = new SchuelerFoerderempfehlungPatchRequest();
		final var patched = new SchuelerFoerderempfehlung();
		when(service.patch(GUID, patch)).thenReturn(patched);

		final var response = controller.patch(GUID, patch);

		assertThat(response)
				.returns(Response.Status.OK.getStatusCode(), Response::getStatus)
				.returns(patched, Response::getEntity);
		beanValidatorMock.verify(() -> BeanValidator.validate(patch), times(1));
		verify(service, times(1)).patch(GUID, patch);
	}

	@Test
	@DisplayName("patch | Validierungsfehler verhindert den Aufruf des Services")
	void patch_validationError() {
		final var patch = new SchuelerFoerderempfehlungPatchRequest();
		beanValidatorMock.when(() -> BeanValidator.validate(patch)).thenThrow(new ValidationException("Validation failed"));

		assertThatThrownBy(() -> controller.patch(GUID, patch))
				.isInstanceOf(ValidationException.class)
				.hasMessage("Validation failed");
		verify(service, never()).patch(anyString(), any());
	}

	@Test
	@DisplayName("deleteMultiple | Liefert die Ergebnisse der Lösch-Operationen mit Status 200")
	void deleteMultiple_success() {
		final var guids = List.of(GUID);
		final var ergebnisse = List.of(StringIdOperationResponse.ofSuccess(GUID));
		when(service.deleteMultiple(guids)).thenReturn(ergebnisse);

		final var response = controller.deleteMultiple(guids);

		assertThat(response)
				.returns(Response.Status.OK.getStatusCode(), Response::getStatus)
				.returns(ergebnisse, Response::getEntity);
	}

}
