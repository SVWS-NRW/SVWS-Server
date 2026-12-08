package de.svws_nrw.service.kurse;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * Die Daten zum Ändern eines Kurses, wenn mehrere Kurse gemeinsam geändert werden. Anders als beim
 * {@link KursPatchRequest} wird die ID des Kurses daher aus den Daten gelesen.
 */
@Schema(description = "Die Patch-Daten für einen von mehreren Kursen.")
public final class KursBatchPatchRequest extends KursPatchRequest {

	/** Die ID des Kurses */
	@Schema(description = "die ID des Kurses", example = "4711")
	@NotNull
	public Long id;

}
