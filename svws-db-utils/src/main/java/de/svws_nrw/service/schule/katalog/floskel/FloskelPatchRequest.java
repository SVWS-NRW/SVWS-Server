package de.svws_nrw.service.schule.katalog.floskel;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import de.svws_nrw.validation.constraints.NoLeadingOrTrailingWhitespaces;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.openapitools.jackson.nullable.JsonNullable;

/**
 * Der Request zum partiellen Aktualisieren einer Floskel im Katalog.
 * Die ID der Floskel ist nicht patchbar. Unbekannte Attribute wie {@code id} werden ignoriert,
 * da der Request-Body laut OpenAPI dem Core-DTO entspricht.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class FloskelPatchRequest {

	/** Maximale Länge des Kürzels, entspricht der Spaltenlänge in Katalog_Floskeln. */
	private static final int KUERZEL_MAX_LENGTH = 10;

	/** Das Kürzel der Floskel. */
	@Schema(description = "das Kürzel der Floskel", example = "#103")
	public JsonNullable<@NotBlank @Size(max = KUERZEL_MAX_LENGTH) @NoLeadingOrTrailingWhitespaces String> kuerzel =
			JsonNullable.undefined();

	/** Der Text der Floskel. */
	@Schema(description = "der Text der Floskel", example = "$Vorname$ arbeitet im Team sehr produktiv mit.")
	public JsonNullable<@NotBlank String> text = JsonNullable.undefined();

	/** Die ID der Floskelgruppe. */
	@Schema(description = "die ID der Floskelgruppe", example = "1")
	public JsonNullable<@NotNull Long> idFloskelgruppe = JsonNullable.undefined();

	/** Die ID des Fachs. Mit {@code null} wird die Zuordnung entfernt. */
	@Schema(description = "die ID des Fachs, null entfernt die Zuordnung", example = "8")
	public JsonNullable<Long> idFach = JsonNullable.undefined();

	/** Das Niveau. Mit {@code null} wird es entfernt. */
	@Schema(description = "das Niveau, null entfernt es", example = "1")
	public JsonNullable<Integer> niveau = JsonNullable.undefined();

	/** Die Position in der Sortierreihenfolge. */
	@Schema(description = "die Position in der Sortierreihenfolge", example = "1")
	public JsonNullable<@NotNull Integer> sortierung = JsonNullable.undefined();

	/** Die IDs der Jahrgänge. Eine leere Liste hebt die Einschränkung auf. */
	@Schema(description = "die IDs der Jahrgänge, eine leere Liste hebt die Einschränkung auf")
	public JsonNullable<@NotNull List<@NotNull Long>> idsJahrgaenge = JsonNullable.undefined();

}
