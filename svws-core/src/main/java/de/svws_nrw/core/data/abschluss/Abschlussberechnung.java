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
 * Sie beschreibt das Gesamtergebnis der Versetzungs- und Abschlussberechnung für einen Schüler.
 */
@XmlRootElement
@Schema(description = "Das Gesamtergebnis der Versetzungs- und Abschlussberechnung für einen Schüler.")
@TranspilerDTO
public class Abschlussberechnung {

	/** Gibt an, ob eine Berechnung möglich war. Ist dies nicht der Fall, so steht der Grund im Log. */
	@Schema(description = "Gibt an, ob eine Berechnung möglich war. Ist dies nicht der Fall, so steht der Grund im Log.", example = "true")
	public boolean istBerechnet = false;

	/** Die Abschlussdaten, welche sich aus der Berechnung ergeben. War keine Berechnung möglich, so sind dies ggf. die bereits gespeicherten Daten. */
	@Schema(description = "Die Abschlussdaten, welche sich aus der Berechnung ergeben. War keine Berechnung möglich, so sind dies ggf. die bereits "
			+ "gespeicherten Daten.")
	public @NotNull Abschlussdaten daten = new Abschlussdaten();

	/** Der Log der Berechnung */
	@ArraySchema(schema = @Schema(implementation = String.class, description = "Der Log der Berechnung"))
	public @NotNull List<String> log = new ArrayList<>();

	/**
	 * Leerer Standardkonstruktor.
	 */
	public Abschlussberechnung() {
		// leer
	}

}
