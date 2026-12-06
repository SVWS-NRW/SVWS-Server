package de.svws_nrw.service.schule.schulgliederung;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;

/**
 * Request-Klasse zum Hinzufügen einer Schulgliederung zur Schule.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class SchuleSchulgliederungCreateRequest {

	/** Die ID des Historieneintrags im Core-Type Schulgliederung, der für das Schuljahr der Schule gilt. */
	@Schema(description = "die ID des Historieneintrags im Core-Type Schulgliederung", example = "1001000")
	@NotNull
	public Long idSchulgliederung;

	/** Gibt an, ob die Schulgliederung mit einer Doppelqualifikation abgeschlossen werden kann (nur BK und SB). */
	@Schema(description = "gibt an, ob die Schulgliederung mit einer Doppelqualifikation abgeschlossen werden kann (nur BK und SB)", example = "false")
	public boolean istDoppelqualifikation = false;

	/** Die Position in der Sortierreihenfolge. */
	@Schema(description = "die Position in der Sortierreihenfolge", example = "1")
	@Max(Integer.MAX_VALUE)
	public int sortierung = 32000;

	/** Gibt an, ob der Eintrag sichtbar ist. */
	@Schema(description = "gibt an, ob der Eintrag sichtbar ist", example = "true")
	public boolean istSichtbar = true;

}
