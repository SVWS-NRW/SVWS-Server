package de.svws_nrw.service.schueler.lernabschnitt;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * Die Daten zum Ändern eines Schülerlernabschnitts, wenn mehrere Lernabschnitte gemeinsam geändert werden. Anders als beim
 * {@link SchuelerLernabschnittsdatenPatchRequest} wird die ID des Lernabschnitts daher aus den Daten gelesen.
 */
@Schema(description = "Die Patch-Daten für einen von mehreren Schülerlernabschnitten.")
public final class SchuelerLernabschnittsdatenBatchPatchRequest extends SchuelerLernabschnittsdatenPatchRequest {

	/** Die ID des Lernabschnitts */
	@Schema(description = "die ID des Lernabschnitts", example = "4711")
	@NotNull
	public Long id;

}
