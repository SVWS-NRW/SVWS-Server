package de.svws_nrw.service.schule.schulinternefunktion;

import de.svws_nrw.validation.constraints.NoLeadingOrTrailingWhitespaces;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.openapitools.jackson.nullable.JsonNullable;

/**
 * Der Request für die partielle Aktualisierung einer schulinternen Funktion. Nicht gesendete Attribute bleiben unverändert.
 */
public class SchulinterneFunktionPatchRequest {

	/** Die Bezeichnung der schulinternen Funktion. */
	@Schema(description = "Die Bezeichnung der schulinternen Funktion", example = "Schulverwaltung")
	public JsonNullable<@NotBlank @Size(max = SchulinterneFunktionCreateRequest.BEZEICHNUNG_MAX_LENGTH) @NoLeadingOrTrailingWhitespaces String> bezeichnung =
			JsonNullable.undefined();

	/** Gibt die Position in der Sortierreihenfolge für die Katalog-Einträge an. */
	@Schema(description = "Gibt die Position in der Sortierreihenfolge für die Katalog-Einträge an", example = "1")
	public JsonNullable<@NotNull Integer> sortierung = JsonNullable.undefined();

	/** Gibt an, ob der Eintrag in der Anwendung sichtbar sein soll oder nicht. */
	@Schema(description = "Gibt an, ob der Eintrag in der Anwendung sichtbar sein soll oder nicht", example = "true")
	public JsonNullable<@NotNull Boolean> istSichtbar = JsonNullable.undefined();

}

