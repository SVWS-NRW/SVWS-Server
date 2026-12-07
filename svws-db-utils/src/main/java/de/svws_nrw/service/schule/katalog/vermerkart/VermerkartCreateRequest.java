package de.svws_nrw.service.schule.katalog.vermerkart;

import de.svws_nrw.validation.constraints.NoLeadingOrTrailingWhitespaces;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Der Request zum Erstellen einer neuen Vermerkart im Katalog.
 */
public class VermerkartCreateRequest {

	/** Maximale Länge der Bezeichnung, entspricht der Spaltenlänge in K_Vermerkart. */
	public static final int BEZEICHNUNG_MAX_LENGTH = 30;

	/** Die Bezeichnung der Vermerkart. */
	@Schema(description = "die Bezeichnung der Vermerkart", example = "Ganztagsbetreuung")
	@NotBlank
	@Size(max = BEZEICHNUNG_MAX_LENGTH)
	@NoLeadingOrTrailingWhitespaces
	public String bezeichnung;

	/** Gibt die Position in der Sortierreihenfolge für die Katalog-Einträge an. Standard, wenn nicht angegeben: 32000. */
	@Schema(description = "gibt die Position in der Sortierreihenfolge für die Katalog-Einträge an. Standard, wenn nicht angegeben: 32000.",
			example = "1")
	@NotNull
	public Integer sortierung = 32000;

	/** Gibt an, ob der Eintrag in der Anwendung sichtbar sein soll oder nicht. Standard, wenn nicht angegeben: true. */
	@Schema(description = "gibt an, ob der Eintrag in der Anwendung sichtbar sein soll oder nicht. Standard, wenn nicht angegeben: true.",
			example = "true")
	@NotNull
	public Boolean istSichtbar = true;

}
