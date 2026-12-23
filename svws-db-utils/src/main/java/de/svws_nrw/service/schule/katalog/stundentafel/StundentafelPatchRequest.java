package de.svws_nrw.service.schule.katalog.stundentafel;

import de.svws_nrw.validation.constraints.NoLeadingOrTrailingWhitespaces;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.openapitools.jackson.nullable.JsonNullable;

/**
 * Die zu ändernden Daten einer Stundentafel. Nur gesetzte Felder werden geändert.
 */
public class StundentafelPatchRequest {

	/** Die Bezeichnung der Stundentafel */
	@Schema(description = "Die Bezeichnung der Stundentafel", example = "Stundentafel 5")
	public JsonNullable<@NotBlank @Size(max = 50) @NoLeadingOrTrailingWhitespaces String> bezeichnung = JsonNullable.undefined();

	/** Die ID der Fachklasse oder null */
	@Schema(description = "Die ID der Fachklasse oder null", example = "23")
	public JsonNullable<Long> idFachklasse = JsonNullable.undefined();

	/** Die ID der Schulgliederung einer allgemeinen Stundentafel oder null, wenn sie zu allen Schulgliederungen passt */
	@Schema(description = "Die ID der Schulgliederung einer allgemeinen Stundentafel oder null, wenn sie zu allen Schulgliederungen passt",
			example = "1")
	public JsonNullable<Long> idSchulgliederung = JsonNullable.undefined();

	/** Gibt an, ob die Stundentafel sichtbar ist */
	@Schema(description = "Gibt an, ob die Stundentafel sichtbar ist", example = "true")
	public JsonNullable<@NotNull Boolean> istSichtbar = JsonNullable.undefined();

	/** Die Sortierung der Stundentafel */
	@Schema(description = "Die Sortierung der Stundentafel", example = "1")
	public JsonNullable<@NotNull @PositiveOrZero Integer> sortierung = JsonNullable.undefined();

}
