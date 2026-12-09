package de.svws_nrw.service.schueler.schulbesuch;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public class SchuelerSchulbesuchBatchPatchRequest extends SchuelerSchulbesuchPatchRequest {

	/** Die ID des Schülers. */
	@Schema(description = "Die ID des Schülers.", example = "4711")
	@NotNull
	public Long id;

}
