package de.svws_nrw.service.schule.katalog.floskelgruppe;

import de.svws_nrw.validation.constraints.NoLeadingOrTrailingWhitespaces;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Der Request zum Erstellen einer neuen Floskelgruppe im Katalog.
 */
public class FloskelgruppeCreateRequest {

	/** Maximale Länge des Kürzels, entspricht der Spaltenlänge in Katalog_Floskeln_Gruppen. */
	public static final int KUERZEL_MAX_LENGTH = 10;

	/** Maximale Länge der Bezeichnung, entspricht der Spaltenlänge in Katalog_Floskeln_Gruppen. */
	public static final int BEZEICHNUNG_MAX_LENGTH = 50;

	/** Das Kürzel der Floskelgruppe. */
	@Schema(description = "das Kürzel der Floskelgruppe", example = "ALLG")
	@NotBlank
	@Size(max = KUERZEL_MAX_LENGTH)
	@NoLeadingOrTrailingWhitespaces
	public String kuerzel;

	/** Die Bezeichnung der Floskelgruppe. */
	@Schema(description = "die Bezeichnung der Floskelgruppe", example = "Allgemeine Floskeln")
	@NotBlank
	@Size(max = BEZEICHNUNG_MAX_LENGTH)
	@NoLeadingOrTrailingWhitespaces
	public String bezeichnung;

	/** Die ID der Floskelgruppenart. Optional. */
	@Schema(description = "die ID der Floskelgruppenart", example = "1")
	public Long idFloskelgruppenart;

}
