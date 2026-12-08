package de.svws_nrw.controller.schueler.sprachpruefung;

import java.util.List;

import de.svws_nrw.data.Responses;
import de.svws_nrw.service.schueler.sprachpruefung.SchuelerSprachpruefungCreateRequest;
import de.svws_nrw.service.schueler.sprachpruefung.SchuelerSprachpruefungPatchRequest;
import de.svws_nrw.service.schueler.sprachpruefung.SchuelerSprachpruefungService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response;

/**
 * Die Implementierung des Controllers für die Sprachprüfungen der Schüler.
 */
public final class SchuelerSprachpruefungControllerImpl implements SchuelerSprachpruefungController {

	private final SchuelerSprachpruefungService service;

	/**
	 * Erstellt einen neuen Controller mit dem angegebenen Service.
	 *
	 * @param service   der Service für die Sprachprüfungen der Schüler
	 */
	public SchuelerSprachpruefungControllerImpl(final SchuelerSprachpruefungService service) {
		this.service = service;
	}

	@Override
	public Response getList(final long idSchueler) {
		return Responses.ok(service.getListByIdSchueler(idSchueler));
	}

	@Override
	public Response get(final long idSchueler, final long id) {
		return Responses.ok(service.getById(idSchueler, id));
	}

	@Override
	public Response create(final long idSchueler, final SchuelerSprachpruefungCreateRequest request) {
		BeanValidator.validate(request);
		return Responses.created(service.create(idSchueler, request));
	}

	@Override
	public Response patch(final long idSchueler, final long id, final SchuelerSprachpruefungPatchRequest patch) {
		BeanValidator.validate(patch);
		return Responses.ok(service.patch(idSchueler, id, patch));
	}

	@Override
	public Response deleteMultiple(final List<Long> ids) {
		return Responses.ok(service.deleteMultiple(ids));
	}

}
