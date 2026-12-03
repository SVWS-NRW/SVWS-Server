package de.svws_nrw.core.data.filter;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Core-DTO für eine Filterabfrage einer Domäne. Die Abfrage bezieht sich auf einen Schuljahresabschnitt.
 */
@XmlRootElement
@Schema(description = "Eine Filterabfrage einer Domäne für einen Schuljahresabschnitt.")
@TranspilerDTO
public class FilterQueryRequest {

	/** Die ID des Schuljahresabschnitts, auf den sich die Abfrage bezieht */
	@Schema(description = "Die ID des Schuljahresabschnitts, auf den sich die Abfrage bezieht", example = "42")
	public long idSchuljahresabschnitt = -1;

	/** Die Wurzelgruppe der Filterbedingungen */
	@Schema(description = "Die Wurzelgruppe der Filterbedingungen. Ist sie leer, werden alle Datensätze des Schuljahresabschnitts geliefert.")
	public @NotNull FilterGroup filter = new FilterGroup();

}
