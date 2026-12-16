package de.svws_nrw.service.schule.katalog.floskel;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import de.svws_nrw.validation.constraints.NoLeadingOrTrailingWhitespaces;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Der Request zum Erstellen einer neuen Floskel im Katalog.
 * Unbekannte Attribute wie {@code id} werden ignoriert.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class FloskelCreateRequest {

	/** Maximale Länge des Kürzels, entspricht der Spaltenlänge in Katalog_Floskeln. */
	private static final int KUERZEL_MAX_LENGTH = 10;

	/** Das Kürzel der Floskel. */
	@Schema(description = "das Kürzel der Floskel", example = "#103")
	@NotBlank
	@Size(max = KUERZEL_MAX_LENGTH)
	@NoLeadingOrTrailingWhitespaces
	public String kuerzel;

	/** Der Text der Floskel. */
	@Schema(description = "der Text der Floskel", example = "$Vorname$ arbeitet im Team sehr produktiv mit.")
	@NotBlank
	public String text;

	/** Die ID der Floskelgruppe. Optional. */
	@Schema(description = "die ID der Floskelgruppe", example = "1")
	public Long idFloskelgruppe;

	/** Die ID des Fachs. Optional. */
	@Schema(description = "die ID des Fachs", example = "8")
	public Long idFach;

	/** Das Niveau. Optional. */
	@Schema(description = "das Niveau", example = "1")
	public Integer niveau;

	/** Die Position in der Sortierreihenfolge. Optional. */
	@Schema(description = "die Position in der Sortierreihenfolge", example = "1")
	public Integer sortierung;

	/** Die IDs der Jahrgänge, auf die die Floskel eingeschränkt ist. Ohne Einschränkung leer. */
	@Schema(description = "die IDs der Jahrgänge, ohne Einschränkung leer")
	@NotNull
	public List<@NotNull Long> idsJahrgaenge = new ArrayList<>();

}
