package de.svws_nrw.controller.schueler.telefon;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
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

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schueler.SchuelerTelefon;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.schueler.telefon.SchuelerTelefonCreateRequest;
import de.svws_nrw.service.schueler.telefon.SchuelerTelefonPatchRequest;
import de.svws_nrw.service.schueler.telefon.SchuelerTelefonService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response;

/**
 * Tests für den {@link SchuelerTelefonControllerImpl}.
 */
@ExtendWith(MockitoExtension.class)
class SchuelerTelefonControllerImplTest {

	private static final long ID = 5L;
	private static final long ID_SCHUELER = 42L;

	@Mock
	private SchuelerTelefonService service;

	private SchuelerTelefonControllerImpl controller;

	private MockedStatic<BeanValidator> beanValidatorMock;

	@BeforeEach
	void setUp() {
		controller = new SchuelerTelefonControllerImpl(service);
		beanValidatorMock = mockStatic(BeanValidator.class);
	}

	@AfterEach
	void tearDown() {
		beanValidatorMock.close();
	}

	@Test
	@DisplayName("getListBySchuelerId | Liefert die Telefoneinträge mit Status 200")
	void getListBySchuelerId_success() {
		final var daten = List.of(new SchuelerTelefon());
		when(service.getListBySchuelerId(ID_SCHUELER)).thenReturn(daten);

		final var response = controller.getListBySchuelerId(ID_SCHUELER);

		assertThat(response)
				.returns(Response.Status.OK.getStatusCode(), Response::getStatus)
				.returns(daten, Response::getEntity);
	}

	@Test
	@DisplayName("getById | Liefert den Telefoneintrag mit Status 200")
	void getById_success() {
		final var daten = new SchuelerTelefon();
		when(service.getById(ID)).thenReturn(daten);

		final var response = controller.getById(ID);

		assertThat(response)
				.returns(Response.Status.OK.getStatusCode(), Response::getStatus)
				.returns(daten, Response::getEntity);
	}

	@Test
	@DisplayName("create | Validiert den Request und liefert den angelegten Telefoneintrag mit Status 201")
	void create_success() {
		final var request = new SchuelerTelefonCreateRequest();
		final var created = new SchuelerTelefon();
		when(service.create(ID_SCHUELER, request)).thenReturn(created);

		final var response = controller.create(ID_SCHUELER, request);

		assertThat(response)
				.returns(Response.Status.CREATED.getStatusCode(), Response::getStatus)
				.returns(created, Response::getEntity);
		beanValidatorMock.verify(() -> BeanValidator.validate(request), times(1));
	}

	@Test
	@DisplayName("create | Validierungsfehler verhindert den Aufruf des Services")
	void create_validationError() {
		final var request = new SchuelerTelefonCreateRequest();
		beanValidatorMock.when(() -> BeanValidator.validate(request))
				.thenThrow(new ApiOperationException(Response.Status.BAD_REQUEST, "Validation failed"));

		assertThatThrownBy(() -> controller.create(ID_SCHUELER, request))
				.isInstanceOf(ApiOperationException.class)
				.hasMessage("Validation failed");
		verify(service, never()).create(anyLong(), any());
	}

	@Test
	@DisplayName("patch | Validiert den Patch und liefert den geänderten Telefoneintrag mit Status 200")
	void patch_success() {
		final var patch = new SchuelerTelefonPatchRequest();
		final var patched = new SchuelerTelefon();
		when(service.patch(ID, patch)).thenReturn(patched);

		final var response = controller.patch(ID, patch);

		assertThat(response)
				.returns(Response.Status.OK.getStatusCode(), Response::getStatus)
				.returns(patched, Response::getEntity);
		beanValidatorMock.verify(() -> BeanValidator.validate(patch), times(1));
	}

	@Test
	@DisplayName("patch | Validierungsfehler verhindert den Aufruf des Services")
	void patch_validationError() {
		final var patch = new SchuelerTelefonPatchRequest();
		beanValidatorMock.when(() -> BeanValidator.validate(patch))
				.thenThrow(new ApiOperationException(Response.Status.BAD_REQUEST, "Validation failed"));

		assertThatThrownBy(() -> controller.patch(ID, patch))
				.isInstanceOf(ApiOperationException.class)
				.hasMessage("Validation failed");
		verify(service, never()).patch(anyLong(), any());
	}

	@Test
	@DisplayName("deleteMultiple | Liefert die Ergebnisse der Lösch-Operationen mit Status 200")
	void deleteMultiple_success() {
		final var ids = List.of(ID);
		final var ergebnisse = List.of(LongIdOperationResponse.ofSuccess(ID));
		when(service.deleteMultiple(ids)).thenReturn(ergebnisse);

		final var response = controller.deleteMultiple(ids);

		assertThat(response)
				.returns(Response.Status.OK.getStatusCode(), Response::getStatus)
				.returns(ergebnisse, Response::getEntity);
	}

}
