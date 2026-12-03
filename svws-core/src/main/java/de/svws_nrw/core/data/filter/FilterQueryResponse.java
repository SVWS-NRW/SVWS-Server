package de.svws_nrw.core.data.filter;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Response-DTO für das Ergebnis einer Filterabfrage. Es enthält ausschließlich die IDs der Datensätze, welche die Filterbedingungen erfüllen.
 */
@XmlRootElement
@Schema(description = "Das Ergebnis einer Filterabfrage.")
@TranspilerDTO
public class FilterQueryResponse {

	/** Die IDs der Datensätze, welche die Filterbedingungen erfüllen */
	@Schema(description = "Die IDs der Datensätze, welche die Filterbedingungen erfüllen. Die Reihenfolge ist nicht festgelegt.",
			accessMode = Schema.AccessMode.READ_ONLY)
	public @NotNull List<Long> ids = new ArrayList<>();

}
