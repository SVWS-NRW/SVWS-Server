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
 * Sie beschreibt, auf welche Klassen die Fächer einer Stundentafel übertragen werden sollen.
 */
@XmlRootElement
@Schema(description = "Die Klassen, auf welche die Fächer einer Stundentafel übertragen werden sollen.")
@TranspilerDTO
public class StundentafelTransferRequest {

	/** Die ID der Stundentafel. */
	@Schema(description = "die ID der Stundentafel", example = "12")
	public long idStundentafel = -1;

	/** Die IDs der Klassen im Schuljahresabschnitt. */
	@ArraySchema(schema = @Schema(implementation = Long.class))
	public @NotNull List<Long> idsKlassen = new ArrayList<>();

}
