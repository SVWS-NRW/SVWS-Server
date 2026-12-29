package de.svws_nrw.core.data.filter;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Core-DTO für eine einzelne Bedingung einer Filterabfrage. Die Bedingung vergleicht den Wert eines Filterattributes mit den angegebenen Werten.
 */
@XmlRootElement
@Schema(description = "Eine Bedingung einer Filterabfrage, die den Wert eines Filterattributes mit den angegebenen Werten vergleicht.")
@TranspilerDTO
public class FilterCondition {

	/** Der Schlüssel des Filterattributes */
	@Schema(description = "Der Schlüssel des Filterattributes, auf das sich die Bedingung bezieht", example = "schueler.status")
	public @NotNull String attribute = "";

	/** Der Schlüssel des Vergleichsoperators */
	@Schema(description = "Der Schlüssel des Vergleichsoperators: equals, not_equals, in, not_in, less_than, greater_than, between, is_null oder is_not_null",
			example = "in")
	public @NotNull String comparator = "";

	/** Die Vergleichswerte als Zeichenketten */
	@Schema(description = "Die Vergleichswerte. Der Server interpretiert sie anhand des Typs des Filterattributes: ganze Zahlen, "
			+ "Kommazahlen mit Punkt als Dezimaltrennzeichen, ISO-Datum, Schlüssel oder ID. "
			+ "Bei is_null und is_not_null bleibt die Liste leer, bei between sind es genau zwei Werte.",
			example = "[\"2\", \"3\"]")
	public @NotNull List<String> values = new ArrayList<>();

}
