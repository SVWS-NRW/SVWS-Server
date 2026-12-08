package de.svws_nrw.controller.schueler.sprachpruefung;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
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

import de.svws_nrw.asd.data.schueler.Sprachpruefung;
import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.schueler.sprachpruefung.SchuelerSprachpruefungCreateRequest;
import de.svws_nrw.service.schueler.sprachpruefung.SchuelerSprachpruefungPatchRequest;
import de.svws_nrw.service.schueler.sprachpruefung.SchuelerSprachpruefungService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response;

/**
 * Tests für den {@link SchuelerSprachpruefungControllerImpl}.
 */
@ExtendWith(MockitoExtension.class)
class SchuelerSprachpruefungControllerImplTest {

	private static final long ID_SCHUELER = 1L;
	private static final long ID_PRUEFUNG = 5L;

	@Mock
	private SchuelerSprachpruefungService service;

	private SchuelerSprachpruefungControllerImpl controller;

	private MockedStatic<BeanValidator> beanValidatorMock;

	@BeforeEach
	void setUp() {
		controller = new SchuelerSprachpruefungControllerImpl(service);
		beanValidatorMock = mockStatic(BeanValidator.class);
	}

	@AfterEach
	void tearDown() {
		beanValidatorMock.close();
	}

	@Test
	@DisplayName("getList | Liefert die Sprachprüfungen mit Status 200")
	void getList() {
		final var daten = List.of(new Sprachpruefung());
		when(service.getListByIdSchueler(ID_SCHUELER)).thenReturn(daten);

		final var response = controller.getList(ID_SCHUELER);

		assertThat(response)
				.returns(Response.Status.OK.getStatusCode(), Response::getStatus)
				.returns(daten, Response::getEntity);
	}

	@Test
	@DisplayName("get | Liefert die Sprachprüfung zur ID mit Status 200")
	void get() {
		final var daten = new Sprachpruefung();
		when(service.getById(ID_SCHUELER, ID_PRUEFUNG)).thenReturn(daten);

		final var response = controller.get(ID_SCHUELER, ID_PRUEFUNG);

		assertThat(response)
				.returns(Response.Status.OK.getStatusCode(), Response::getStatus)
				.returns(daten, Response::getEntity);
	}

	@Test
	@DisplayName("create | Validiert den Request und liefert die angelegte Sprachprüfung mit Status 201")
	void create() {
		final var request = new SchuelerSprachpruefungCreateRequest();
		final var daten = new Sprachpruefung();
		when(service.create(ID_SCHUELER, request)).thenReturn(daten);

		final var response = controller.create(ID_SCHUELER, request);

		assertThat(response)
				.returns(Response.Status.CREATED.getStatusCode(), Response::getStatus)
				.returns(daten, Response::getEntity);
		beanValidatorMock.verify(() -> BeanValidator.validate(request));
	}

	@Test
	@DisplayName("create | Ruft den Service nicht auf, wenn die Validierung fehlschlägt")
	void create_validierungFehlgeschlagen() {
		final var request = new SchuelerSprachpruefungCreateRequest();
		beanValidatorMock.when(() -> BeanValidator.validate(request))
				.thenThrow(new ApiOperationException(Response.Status.BAD_REQUEST, "ungültig"));

		assertThatThrownBy(() -> controller.create(ID_SCHUELER, request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
		verify(service, never()).create(anyLong(), any());
	}

	@Test
	@DisplayName("patch | Validiert den Patch und liefert die aktualisierte Sprachprüfung mit Status 200")
	void patch() {
		final var request = new SchuelerSprachpruefungPatchRequest();
		final var daten = new Sprachpruefung();
		when(service.patch(ID_SCHUELER, ID_PRUEFUNG, request)).thenReturn(daten);

		final var response = controller.patch(ID_SCHUELER, ID_PRUEFUNG, request);

		assertThat(response)
				.returns(Response.Status.OK.getStatusCode(), Response::getStatus)
				.returns(daten, Response::getEntity);
		beanValidatorMock.verify(() -> BeanValidator.validate(request));
	}

	@Test
	@DisplayName("deleteMultiple | Liefert die Antworten der Löschoperationen mit Status 200")
	void deleteMultiple() {
		final var ids = List.of(5L, 7L);
		final var antworten = List.of(LongIdOperationResponse.ofSuccess(5L), LongIdOperationResponse.ofSuccess(7L));
		when(service.deleteMultiple(ids)).thenReturn(antworten);

		final var response = controller.deleteMultiple(ids);

		assertThat(response)
				.returns(Response.Status.OK.getStatusCode(), Response::getStatus)
				.returns(antworten, Response::getEntity);
	}

}
