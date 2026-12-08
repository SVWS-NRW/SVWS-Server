package de.svws_nrw.service.klassen;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * Die Daten zum Ändern einer Klasse, wenn mehrere Klassen gemeinsam geändert werden. Anders als beim
 * {@link KlassenPatchRequest} wird die ID der Klasse daher aus den Daten gelesen.
 */
@Schema(description = "Die Patch-Daten für eine von mehreren Klassen.")
public final class KlassenBatchPatchRequest extends KlassenPatchRequest {

	/** Die ID der Klasse */
	@Schema(description = "die ID der Klasse", example = "4711")
	@NotNull
	public Long id;

}
