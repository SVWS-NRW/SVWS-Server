package de.svws_nrw.service.schule.katalog.betriebsart;

import de.svws_nrw.validation.constraints.NoLeadingOrTrailingWhitespaces;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Der Request zum Erstellen einer neuen Betriebsart im Katalog.
 */
public class BetriebsartCreateRequest {

	/** Maximale Länge der Bezeichnung, entspricht der Spaltenlänge in K_Adressart. */
	public static final int BEZEICHNUNG_MAX_LENGTH = 30;

	/** Die Bezeichnung der Betriebsart. */
	@Schema(description = "Die Bezeichnung der Betriebsart", example = "Kammer")
	@NotBlank
	@Size(max = BEZEICHNUNG_MAX_LENGTH)
	@NoLeadingOrTrailingWhitespaces
	public String bezeichnung;

	/** Gibt die Position in der Sortierreihenfolge für die Katalog-Einträge an. */
	@Schema(description = "gibt die Position in der Sortierreihenfolge für die Katalog-Einträge an", example = "1")
	public Integer sortierung;

	/** Gibt an, ob der Eintrag in der Anwendung sichtbar sein soll oder nicht. Standard, wenn nicht angegeben: true. */
	@Schema(description = "gibt an, ob der Eintrag in der Anwendung sichtbar sein soll oder nicht. Standard, wenn nicht angegeben: true.",
			example = "true")
	public Boolean istSichtbar = true;

}

