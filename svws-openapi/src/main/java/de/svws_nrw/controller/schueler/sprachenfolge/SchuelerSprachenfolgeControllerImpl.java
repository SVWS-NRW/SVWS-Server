package de.svws_nrw.controller.schueler.sprachenfolge;

import java.util.List;

import de.svws_nrw.data.Responses;
import de.svws_nrw.service.schueler.sprachenfolge.SchuelerSprachenfolgeCreateRequest;
import de.svws_nrw.service.schueler.sprachenfolge.SchuelerSprachenfolgePatchRequest;
import de.svws_nrw.service.schueler.sprachenfolge.SchuelerSprachenfolgeService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response;

/**
 * Die Implementierung des Controllers für die Sprachenfolge der Schüler.
 */
public final class SchuelerSprachenfolgeControllerImpl implements SchuelerSprachenfolgeController {

	private final SchuelerSprachenfolgeService service;

	/**
	 * Erstellt einen neuen Controller mit dem angegebenen Service.
	 *
	 * @param service   der Service für die Sprachenfolge der Schüler
	 */
	public SchuelerSprachenfolgeControllerImpl(final SchuelerSprachenfolgeService service) {
		this.service = service;
	}

	@Override
	public Response getList(final long idSchueler) {
		return Responses.ok(service.getListByIdSchueler(idSchueler));
	}

	@Override
	public Response get(final long idSchueler, final String sprache) {
		return Responses.ok(service.getBySprache(idSchueler, sprache));
	}

	@Override
	public Response create(final long idSchueler, final SchuelerSprachenfolgeCreateRequest request) {
		BeanValidator.validate(request);
		return Responses.created(service.create(idSchueler, request));
	}

	@Override
	public Response patch(final long idSchueler, final String sprache, final SchuelerSprachenfolgePatchRequest patch) {
		BeanValidator.validate(patch);
		return Responses.ok(service.patch(idSchueler, sprache, patch));
	}

	@Override
	public Response deleteMultiple(final List<Long> ids) {
		return Responses.ok(service.deleteMultiple(ids));
	}

}
