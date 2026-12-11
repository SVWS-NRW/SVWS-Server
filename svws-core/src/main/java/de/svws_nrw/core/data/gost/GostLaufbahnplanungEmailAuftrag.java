package de.svws_nrw.core.data.gost;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Ein Auftrag, die Laufbahnplanungs-Dateien (lp-Dateien) der angegebenen Schüler per E-Mail an deren schulische Adresse zu versenden. Jeder
 * Schüler erhält eine eigene E-Mail mit genau seiner Datei.
 */
@XmlRootElement
@Schema(description = "ein Auftrag für den Versand der Laufbahnplanungs-Dateien an die schulische E-Mail-Adresse der Schüler")
@TranspilerDTO
public class GostLaufbahnplanungEmailAuftrag {

	/** Die IDs der Schüler, die ihre Laufbahnplanungs-Datei erhalten. */
	@ArraySchema(schema = @Schema(implementation = Long.class, description = "die IDs der Schüler", example = "42"))
	public @NotNull List<Long> idsSchueler = new ArrayList<>();

	/** Der Betreff der E-Mail. */
	@Schema(description = "der Betreff der E-Mail", example = "Deine Laufbahnplanung")
	public @NotNull String betreff = "";

	/** Der Text der E-Mail als reiner Text. */
	@Schema(description = "der Text der E-Mail als reiner Text", example = "Im Anhang findest du deine Laufbahnplanung.")
	public @NotNull String text = "";

	/**
	 * Leerer Standardkonstruktor.
	 */
	public GostLaufbahnplanungEmailAuftrag() {
		// leer
	}

}
