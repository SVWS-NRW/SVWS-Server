package de.svws_nrw.core.data.jahrgang;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Diese Klasse wird bei der Kommunikation über die Open-API-Schnittstelle verwendet.
 * Sie beschreibt eine Stundentafel mit ihren Fächern. Bei einer Stundentafel eines Jahrgangs
 * ergeben sich ASD-Jahrgang und Schulgliederung aus dem Jahrgang. Eine allgemeine Stundentafel
 * hat keinen Jahrgang und ggf. eine Schulgliederung.
 */
@XmlRootElement
@Schema(description = "Eine Stundentafel eines Jahrgangs oder eine allgemeine Stundentafel ohne Jahrgang mit ihren Fächern.")
@TranspilerDTO
public class Stundentafel {

	/** Die ID der Stundentafel. */
	@Schema(description = "die ID der Stundentafel", example = "4711", accessMode = Schema.AccessMode.READ_ONLY)
	public long id = -1;

	/** Die ID des Jahrgangs, zu dem die Stundentafel gehört, oder null bei einer allgemeinen Stundentafel. */
	@Schema(description = "die ID des Jahrgangs oder null bei einer allgemeinen Stundentafel", example = "12")
	public Long idJahrgang = null;

	/** Die ID der Schulgliederung, bei einer Stundentafel eines Jahrgangs die des Jahrgangs, oder null, wenn eine allgemeine Stundentafel zu allen passt. */
	@Schema(description = "die ID der Schulgliederung oder null, wenn eine allgemeine Stundentafel zu allen Schulgliederungen passt", example = "1")
	public Long idSchulgliederung = null;

	/** Die Bezeichnung der Stundentafel. */
	@Schema(description = "die Bezeichnung der Stundentafel", example = "Stundentafel 5")
	public @NotNull String bezeichnung = "";

	/** Die ID der Fachklasse (nur bei den Schulformen BK, SB und HI) oder null. */
	@Schema(description = "die ID der Fachklasse oder null", example = "23")
	public Long idFachklasse = null;

	/** Gibt an, ob die Stundentafel sichtbar ist. */
	@Schema(description = "gibt an, ob die Stundentafel sichtbar ist", example = "true")
	public boolean istSichtbar = true;

	/** Die Sortierung der Stundentafel. */
	@Schema(description = "die Sortierung der Stundentafel", example = "1")
	public int sortierung = 32000;

	/** Die Fächer der Stundentafel. */
	@ArraySchema(schema = @Schema(implementation = StundentafelFach.class))
	public @NotNull List<StundentafelFach> faecher = new ArrayList<>();

}
