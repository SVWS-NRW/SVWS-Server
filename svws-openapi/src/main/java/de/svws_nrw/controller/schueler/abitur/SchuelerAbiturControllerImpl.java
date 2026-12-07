package de.svws_nrw.controller.schueler.abitur;

import java.util.List;

import de.svws_nrw.data.Responses;
import de.svws_nrw.service.schueler.abitur.SchuelerAbiturFachPatchRequest;
import de.svws_nrw.service.schueler.abitur.SchuelerAbiturPatchRequest;
import de.svws_nrw.service.schueler.abitur.SchuelerAbiturPutRequest;
import de.svws_nrw.service.schueler.abitur.SchuelerAbiturService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response;

/**
 * Implementierung des {@link SchuelerAbiturController}.
 */
public final class SchuelerAbiturControllerImpl implements SchuelerAbiturController {

	private final SchuelerAbiturService service;

	/**
	 * Erstellt einen neuen Controller mit dem angegebenen Service.
	 *
	 * @param service   der Service für die Abiturdaten eines Schülers
	 */
	public SchuelerAbiturControllerImpl(final SchuelerAbiturService service) {
		this.service = service;
	}

	@Override
	public Response get(final long idSchueler) {
		return Responses.ok(service.getByIdSchueler(idSchueler));
	}

	@Override
	public Response put(final long idSchueler, final SchuelerAbiturPutRequest request) {
		BeanValidator.validate(request);
		service.put(idSchueler, request);
		return Responses.noContent();
	}

	@Override
	public Response patch(final long idSchueler, final SchuelerAbiturPatchRequest request) {
		BeanValidator.validate(request);
		return Responses.ok(service.patch(idSchueler, request));
	}

	@Override
	public Response patchFach(final long idSchueler, final long idFach, final SchuelerAbiturFachPatchRequest request) {
		BeanValidator.validate(request);
		return Responses.ok(service.patchFach(idSchueler, idFach, request));
	}

	@Override
	public Response delete(final long idSchueler) {
		return Responses.ok(service.delete(idSchueler));
	}

	@Override
	public Response getList(final long idSchuljahresabschnitt) {
		return Responses.ok(service.getListBySchuljahresabschnitt(idSchuljahresabschnitt));
	}

	@Override
	public Response putMultiple(final List<SchuelerAbiturPutRequest> requests) {
		service.putMultiple(requests);
		return Responses.noContent();
	}

	@Override
	public Response deleteMultiple(final List<Long> idsSchueler) {
		return Responses.ok(service.deleteMultiple(idsSchueler));
	}

}
