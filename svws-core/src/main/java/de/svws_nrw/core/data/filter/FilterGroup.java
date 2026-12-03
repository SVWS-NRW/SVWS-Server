package de.svws_nrw.core.data.filter;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.core.types.filter.FilterLogicalOperator;
import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Core-DTO für eine Gruppe einer Filterabfrage. Die Gruppe verknüpft ihre Bedingungen und Untergruppen logisch miteinander.
 */
@XmlRootElement
@Schema(description = "Eine Gruppe einer Filterabfrage, die Bedingungen und Untergruppen logisch verknüpft.")
@TranspilerDTO
public class FilterGroup {

	/** Der Schlüssel der logischen Verknüpfung */
	@Schema(description = "Der Schlüssel der logischen Verknüpfung der Bedingungen und Untergruppen: and oder or", example = "and")
	public @NotNull String logicalOperator = FilterLogicalOperator.AND.getKey();

	/** Die Bedingungen der Gruppe */
	@Schema(description = "Die Bedingungen der Gruppe")
	public @NotNull List<FilterCondition> conditions = new ArrayList<>();

	/** Die Untergruppen der Gruppe */
	@Schema(description = "Die Untergruppen der Gruppe")
	public @NotNull List<FilterGroup> groups = new ArrayList<>();

}
