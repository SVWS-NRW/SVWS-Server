package de.svws_nrw.service.schule.katalog.floskelgruppe;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import de.svws_nrw.validation.constraints.NoLeadingOrTrailingWhitespaces;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.openapitools.jackson.nullable.JsonNullable;

/**
 * Der Request zum partiellen Aktualisieren einer Floskelgruppe im Katalog.
 * Die ID der Floskelgruppe ist nicht patchbar. Unbekannte Attribute wie {@code id} werden ignoriert,
 * da der Request-Body laut OpenAPI dem Core-DTO entspricht.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class FloskelgruppePatchRequest {

	/** Das Kürzel der Floskelgruppe. */
	@Schema(description = "das Kürzel der Floskelgruppe", example = "ALLG")
	public JsonNullable<@NotBlank @Size(max = FloskelgruppeCreateRequest.KUERZEL_MAX_LENGTH) @NoLeadingOrTrailingWhitespaces String> kuerzel =
			JsonNullable.undefined();

	/** Die Bezeichnung der Floskelgruppe. */
	@Schema(description = "die Bezeichnung der Floskelgruppe", example = "Allgemeine Floskeln")
	public JsonNullable<@NotBlank @Size(max = FloskelgruppeCreateRequest.BEZEICHNUNG_MAX_LENGTH) @NoLeadingOrTrailingWhitespaces String> bezeichnung =
			JsonNullable.undefined();

	/** Die ID der Floskelgruppenart. Mit {@code null} wird die Zuordnung entfernt. */
	@Schema(description = "die ID der Floskelgruppenart, null entfernt die Zuordnung", example = "1")
	public JsonNullable<Long> idFloskelgruppenart = JsonNullable.undefined();

}
