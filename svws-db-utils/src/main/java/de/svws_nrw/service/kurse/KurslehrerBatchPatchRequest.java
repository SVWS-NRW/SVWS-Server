package de.svws_nrw.service.kurse;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * Die Daten zum Ändern einer Zusatzkraft, wenn Zusatzkräfte mehrerer Kurse gemeinsam geändert werden. Anders als beim
 * {@link KurslehrerPatchRequest} werden die IDs des Kurses und des Lehrers daher aus den Daten gelesen.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(description = "Die Patch-Daten für eine Zusatzkraft bei einem von mehreren Kursen.")
public final class KurslehrerBatchPatchRequest extends KurslehrerPatchRequest {

	/** Die ID des Kurses */
	@Schema(description = "die ID des Kurses", example = "1")
	@NotNull
	public Long idKurs;

	/** Die ID des Lehrers */
	@Schema(description = "die ID des Lehrers", example = "17")
	@NotNull
	public Long idLehrer;

}
