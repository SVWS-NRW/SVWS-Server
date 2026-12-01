package de.svws_nrw.service.schule.katalog.beschaeftigungsart;

import de.svws_nrw.validation.constraints.NoLeadingOrTrailingWhitespaces;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.openapitools.jackson.nullable.JsonNullable;

/**
 * Request-DTO für die partielle Aktualisierung (PATCH) einer Beschäftigungsart. Nur Felder, die nicht
 * {@code undefined} sind, werden geändert.
 */
public class BeschaeftigungsartPatchRequest {

	/** Maximale Länge der Bezeichnung, entspricht der Spaltenlänge in K_BeschaeftigungsArt. */
	public static final int BEZEICHNUNG_MAX_LENGTH = 100;

	/** Die Bezeichnung der Beschäftigungsart. */
	@Schema(description = "Die Bezeichnung der Beschaeftigungsart", example = "Praktikant")
	public JsonNullable<@NotBlank @Size(max = BEZEICHNUNG_MAX_LENGTH) @NoLeadingOrTrailingWhitespaces String> bezeichnung = JsonNullable.undefined();

	/** Gibt die Position in der Sortierreihenfolge für die Katalog-Einträge an. */
	@Schema(description = "gibt die Position in der Sortierreihenfolge für die Katalog-Einträge an", example = "1")
	public JsonNullable<@NotNull Integer> sortierung = JsonNullable.undefined();

	/** Gibt an, ob der Eintrag in der Anwendung sichtbar sein soll oder nicht. */
	@Schema(description = "gibt an, ob der Eintrag in der Anwendung sichtbar sein soll oder nicht", example = "true")
	public JsonNullable<@NotNull Boolean> istSichtbar = JsonNullable.undefined();

}
