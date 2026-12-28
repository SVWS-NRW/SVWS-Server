package de.svws_nrw.controller.schule.katalog.stundentafel;

import java.util.List;

import de.svws_nrw.core.data.jahrgang.StundentafelTransferRequest;
import de.svws_nrw.data.Responses;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelCreateRequest;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelFachCreateRequest;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelFachPatchRequest;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelPatchRequest;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelService;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelTransferService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response;

/**
 * Implementierung des Controllers für die Stundentafeln der Jahrgänge.
 */
public final class StundentafelControllerImpl implements StundentafelController {

	private final StundentafelService stundentafelService;
	private final StundentafelTransferService transferService;

	/**
	 * Initialisiert einen neuen Controller.
	 *
	 * @param stundentafelService   der Service für die Stundentafeln
	 * @param transferService     der Service für die Übernahme in die Leistungsdaten
	 */
	public StundentafelControllerImpl(final StundentafelService stundentafelService, final StundentafelTransferService transferService) {
		this.stundentafelService = stundentafelService;
		this.transferService = transferService;
	}

	@Override
	public Response getAll() {
		return Responses.ok(stundentafelService.getAll());
	}

	@Override
	public Response create(final StundentafelCreateRequest request) {
		BeanValidator.validate(request);
		return Responses.created(stundentafelService.create(request));
	}

	@Override
	public Response patch(final long id, final StundentafelPatchRequest request) {
		BeanValidator.validate(request);
		return Responses.ok(stundentafelService.patch(id, request));
	}

	@Override
	public Response delete(final List<Long> ids) {
		return Responses.ok(stundentafelService.delete(ids));
	}

	@Override
	public Response createFach(final long idStundentafel, final StundentafelFachCreateRequest request) {
		BeanValidator.validate(request);
		return Responses.created(stundentafelService.createFach(idStundentafel, request));
	}

	@Override
	public Response patchFach(final long id, final StundentafelFachPatchRequest request) {
		BeanValidator.validate(request);
		return Responses.ok(stundentafelService.patchFach(id, request));
	}

	@Override
	public Response deleteFaecher(final List<Long> ids) {
		return Responses.ok(stundentafelService.deleteFaecher(ids));
	}

	@Override
	public Response transfer(final long idSchuljahresabschnitt, final StundentafelTransferRequest request) {
		return Responses.created(transferService.transfer(idSchuljahresabschnitt, request));
	}

	@Override
	public Response transferToLernabschnitt(final long idStundentafel, final long idLernabschnitt) {
		return Responses.created(transferService.transferToLernabschnitt(idStundentafel, idLernabschnitt));
	}

}
