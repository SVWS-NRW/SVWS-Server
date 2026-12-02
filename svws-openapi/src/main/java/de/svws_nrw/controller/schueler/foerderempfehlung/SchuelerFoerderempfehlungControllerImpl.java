package de.svws_nrw.controller.schueler.foerderempfehlung;

import java.util.List;

import de.svws_nrw.data.Responses;
import de.svws_nrw.service.schueler.foerderempfehlung.SchuelerFoerderempfehlungCreateRequest;
import de.svws_nrw.service.schueler.foerderempfehlung.SchuelerFoerderempfehlungPatchRequest;
import de.svws_nrw.service.schueler.foerderempfehlung.SchuelerFoerderempfehlungService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response;

/**
 * Die Implementierung des Controllers für die Förderempfehlungen der Schüler.
 */
public final class SchuelerFoerderempfehlungControllerImpl implements SchuelerFoerderempfehlungController {

	private final SchuelerFoerderempfehlungService service;

	/**
	 * Erstellt einen neuen Controller mit dem angegebenen Service.
	 *
	 * @param service   der Service für die Förderempfehlungen der Schüler
	 */
	public SchuelerFoerderempfehlungControllerImpl(final SchuelerFoerderempfehlungService service) {
		this.service = service;
	}

	@Override
	public Response getListByLernabschnitt(final long idLernabschnitt) {
		return Responses.ok(service.getListByLernabschnitt(idLernabschnitt));
	}

	@Override
	public Response getByGuid(final String guid) {
		return Responses.ok(service.getByGuid(guid));
	}

	@Override
	public Response create(final SchuelerFoerderempfehlungCreateRequest request) {
		BeanValidator.validate(request);
		return Responses.created(service.create(request));
	}

	@Override
	public Response patch(final String guid, final SchuelerFoerderempfehlungPatchRequest patch) {
		BeanValidator.validate(patch);
		return Responses.ok(service.patch(guid, patch));
	}

	@Override
	public Response deleteMultiple(final List<String> guids) {
		return Responses.ok(service.deleteMultiple(guids));
	}

}
