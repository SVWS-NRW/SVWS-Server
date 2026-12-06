package de.svws_nrw.service.schule.schulgliederung;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import org.openapitools.jackson.nullable.JsonNullable;

/**
 * Request-Klasse zum Ändern einer an der Schule vorhandenen Schulgliederung. Die Schulgliederung selbst kann nicht geändert werden.
 */
public class SchuleSchulgliederungPatchRequest {

	/** Gibt an, ob die Schulgliederung mit einer Doppelqualifikation abgeschlossen werden kann (nur BK und SB). */
	@Schema(description = "gibt an, ob die Schulgliederung mit einer Doppelqualifikation abgeschlossen werden kann (nur BK und SB)", example = "false")
	public JsonNullable<@NotNull Boolean> istDoppelqualifikation = JsonNullable.undefined();

	/** Die Position in der Sortierreihenfolge. */
	@Schema(description = "die Position in der Sortierreihenfolge", example = "1")
	public JsonNullable<@NotNull @Max(Integer.MAX_VALUE) Integer> sortierung = JsonNullable.undefined();

	/** Gibt an, ob der Eintrag sichtbar ist. */
	@Schema(description = "gibt an, ob der Eintrag sichtbar ist", example = "true")
	public JsonNullable<@NotNull Boolean> istSichtbar = JsonNullable.undefined();

}
