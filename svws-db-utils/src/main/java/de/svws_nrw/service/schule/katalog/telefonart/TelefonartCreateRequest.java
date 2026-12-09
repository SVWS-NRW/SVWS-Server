package de.svws_nrw.service.schule.katalog.telefonart;

import de.svws_nrw.validation.constraints.NoLeadingOrTrailingWhitespaces;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Der Request zum Erstellen einer neuen Telefonart im Katalog. Ist die Sichtbarkeit nicht angegeben, ist die Telefonart sichtbar.
 */
public class TelefonartCreateRequest {

	/** Die maximale Länge der Bezeichnung. */
	public static final int BEZEICHNUNG_MAX_LENGTH = 30;

	/** Die Bezeichnung der Telefonart. */
	@Schema(description = "Die Bezeichnung der Telefonart", example = "Festnetznummer")
	@NotBlank
	@Size(max = BEZEICHNUNG_MAX_LENGTH)
	@NoLeadingOrTrailingWhitespaces
	public String bezeichnung;

	/** Gibt die Position in der Sortierreihenfolge für die Katalog-Einträge an. */
	@Schema(description = "Gibt die Position in der Sortierreihenfolge für die Katalog-Einträge an", example = "1")
	public Integer sortierung;

	/** Gibt an, ob der Eintrag in der Anwendung sichtbar sein soll oder nicht. Standard, wenn nicht angegeben: true. */
	@Schema(description = "Gibt an, ob der Eintrag in der Anwendung sichtbar sein soll oder nicht. Standard, wenn nicht angegeben: true.",
			example = "true")
	@NotNull
	public Boolean istSichtbar = true;

}
