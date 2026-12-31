package de.svws_nrw.core.data.abschluss;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Diese Klasse wird bei der Kommunikation über die Open-API-Schnittstelle verwendet.
 * Sie beschreibt den Auftrag für die Versetzungs- und Abschlussberechnung mehrerer Schüler.
 */
@XmlRootElement
@Schema(description = "Der Auftrag für die Versetzungs- und Abschlussberechnung mehrerer Schüler.")
@TranspilerDTO
public class AbschlussberechnungRequest {

	/** Die IDs der Schüler */
	@ArraySchema(schema = @Schema(implementation = Long.class, description = "Die IDs der Schüler"))
	public @NotNull List<Long> idsSchueler = new ArrayList<>();

	/** Gibt an, ob bei der Versetzung nicht gemahnte Leistungen unberücksichtigt bleiben können (§ 7 Abs. 4 APO-S I, § 50 Abs. 4 SchulG). */
	@Schema(description = "Gibt an, ob bei der Versetzung nicht gemahnte Leistungen unberücksichtigt bleiben können", example = "true")
	public boolean mahnungenBeruecksichtigen = true;

	/**
	 * Leerer Standardkonstruktor.
	 */
	public AbschlussberechnungRequest() {
		// leer
	}

}
