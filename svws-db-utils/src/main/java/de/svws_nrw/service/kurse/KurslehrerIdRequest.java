package de.svws_nrw.service.kurse;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * Die zusammengesetzte ID einer Zusatzkraft, wenn Zusatzkräfte mehrerer Kurse gemeinsam gelöscht werden.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(description = "Die ID einer Zusatzkraft bei einem Kurs.")
public final class KurslehrerIdRequest {

	/** Die ID des Kurses */
	@Schema(description = "die ID des Kurses", example = "1")
	@NotNull
	public Long idKurs;

	/** Die ID des Lehrers */
	@Schema(description = "die ID des Lehrers", example = "17")
	@NotNull
	public Long idLehrer;

}
