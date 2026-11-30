package de.svws_nrw.service.schule.schuldatei;

import java.io.IOException;
import java.util.List;

import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.schulen.ResourceUtils;
import de.svws_nrw.schulen.v1.SchuldateiReader;
import de.svws_nrw.schulen.v1.SchuldateiResources;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.core.Response.Status;

/**
 * Die mit dem Server ausgelieferte Schuldatei. Die Organisationseinheiten werden einzeln über die Schulnummer aus den Ressourcen gelesen
 * (siehe {@link SchuldateiResources}), ohne die gesamte Datei zu lesen.
 */
final class SchuldateiResourceSource implements SchuldateiSource {

	/** Die Fehlermeldung, wenn die ausgelieferte Schuldatei nicht gelesen werden kann */
	private static final String MESSAGE_NOT_READABLE = "Die mitgelieferte Schuldatei kann nicht gelesen werden.";

	private static @NotNull String readResource(final @NotNull String resourceName) {
		final String text = ResourceUtils.text(resourceName);
		if (text == null) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, MESSAGE_NOT_READABLE);
		}
		return text;
	}

	@Override
	public @NotNull String getJsonKonten() {
		try {
			return SchuldateiResources.readKonten();
		} catch (final IOException e) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e, MESSAGE_NOT_READABLE);
		}
	}

	@Override
	public @NotNull String getJsonKatalog() {
		return readResource(SchuldateiReader.filenameSchuldateiKataloge);
	}

	@Override
	public String findJsonOrganisationseinheit(final @NotNull String schulnummer) {
		return SchuldateiResources.readOrganisationseinheit(schulnummer);
	}

	@Override
	public SchuldateiVerweise findVerweise(final @NotNull String schulnummer) {
		try {
			return SchuldateiResources.readVerweise().stream().filter(v -> v.schulnummer().equals(schulnummer)).findFirst()
					.map(v -> new SchuldateiVerweise(v.untereSchulaufsicht(), v.obereSchulaufsicht(), v.schultraeger())).orElse(null);
		} catch (final IOException e) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e, MESSAGE_NOT_READABLE);
		}
	}

	@Override
	public @NotNull List<String> findJsonOrganisationseinheiten(final long art) {
		try {
			return SchuldateiResources.readOrganisationseinheiten(art);
		} catch (final IOException e) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e, MESSAGE_NOT_READABLE);
		}
	}

}
