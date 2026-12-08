package de.svws_nrw.service.lehrer.unterrichtsfach;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * Die Klasse beschreibt das Patch-DTO für das Anpassen mehrerer Unterrichtsfächer von Lehrern.
 */
public class LehrerUnterrichtsfachBatchPatchRequest extends LehrerUnterrichtsfachPatchRequest {

	/** Die ID des Unterrichtsfach-Eintrags. */
	@Schema(description = "Die ID des Unterrichtsfach-Eintrags.", example = "4711")
	@NotNull(message = "Die ID des Unterrichtsfach-Eintrags muss gesetzt werden.")
	public Long id;

}
