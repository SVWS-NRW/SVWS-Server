package de.svws_nrw.service.kurse;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * Die Daten zum Anlegen einer Zusatzkraft, wenn Zusatzkräfte bei mehreren Kursen gemeinsam angelegt werden. Anders als
 * beim {@link KurslehrerCreateRequest} wird die ID des Kurses daher aus den Daten gelesen.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(description = "Die Daten zum Anlegen einer Zusatzkraft bei einem von mehreren Kursen.")
public final class KurslehrerBatchCreateRequest extends KurslehrerCreateRequest {

	/** Die ID des Kurses */
	@Schema(description = "die ID des Kurses", example = "1")
	@NotNull
	public Long idKurs;

}
