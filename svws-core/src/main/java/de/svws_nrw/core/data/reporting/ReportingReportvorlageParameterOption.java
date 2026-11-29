package de.svws_nrw.core.data.reporting;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Eine Option eines Optionsparameters. Feste Optionen verhindern Kombinationen, die zwei unabhängige Checkboxen zulassen würden, etwa „Noten als
 * Block“ ohne „mit Noten“.
 */
@XmlRootElement
@Schema(description = "Eine Option eines Optionsparameters.")
@TranspilerDTO
public class ReportingReportvorlageParameterOption {

	/** Der Wert der Option, wie ihn das HTML-Template erhält. */
	@Schema(description = "Der Wert der Option, wie ihn das HTML-Template erhält.", example = "alsBlock")
	public @NotNull String wert = "";

	/** Die Bezeichnung der Option, wie sie in der GUI angezeigt wird. */
	@Schema(description = "Die Bezeichnung der Option, wie sie in der GUI angezeigt wird.", example = "Noten als Block")
	public @NotNull String bezeichnung = "";


	/**
	 * Konstruktor für die Klasse.
	 */
	public ReportingReportvorlageParameterOption() {
		super();
	}

}
