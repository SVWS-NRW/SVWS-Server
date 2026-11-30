package de.svws_nrw.core.data.schule;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Die Klasse beschreibt den Datenstand der Schuldatei, welcher für eine Schule gilt. Dies ist entweder
 * die mit dem Server ausgelieferte Schuldatei oder ein von der Schule abgerufener bzw. hochgeladener Stand.
 */
@XmlRootElement
@Schema(description = "der Datenstand der Schuldatei, welcher für die Schule gilt.")
@TranspilerDTO
public class SchuldateiInfo {

	/** Der Abrufzeitpunkt (UTC) der Schuldatei, welche für die Schule gilt. */
	@Schema(description = "der Abrufzeitpunkt (UTC, Format yyyy-MM-dd HH:mm:ss.SSS) der Schuldatei, welche für die Schule gilt", example = "2026-11-26 19:36:29.000")
	public @NotNull String timestamp = "";

	/** Der SHA-256-Hashwert (Hex-Schreibweise) des JSON-Textes der Schuldatei. */
	@Schema(description = "der SHA-256-Hashwert (Hex-Schreibweise) des JSON-Textes der Schuldatei",
			example = "5fe97be1a4cb5d9d3e2e1b7a0c6a5f0d2f5c2f3a4e6b7d8c9a0b1c2d3e4f19b5")
	public @NotNull String hashSchuldatei = "";

	/** Der SHA-256-Hashwert (Hex-Schreibweise) des JSON-Textes der Kataloge der Schuldatei. */
	@Schema(description = "der SHA-256-Hashwert (Hex-Schreibweise) des JSON-Textes der Kataloge der Schuldatei",
			example = "643388521a4cb5d9d3e2e1b7a0c6a5f0d2f5c2f3a4e6b7d8c9a0b1c2d3e48017")
	public @NotNull String hashSchuldateiKataloge = "";

	/** Gibt an, ob ein von der Schule abgerufener oder hochgeladener Stand gilt. Ansonsten gilt die mit dem Server ausgelieferte Schuldatei. */
	@Schema(description = "gibt an, ob ein von der Schule abgerufener oder hochgeladener Stand gilt. Ansonsten gilt die mit dem Server ausgelieferte Schuldatei.",
			example = "true")
	public boolean istSchulspezifisch = false;

	/** Der Abrufzeitpunkt (UTC) der mit dem Server ausgelieferten Schuldatei. */
	@Schema(description = "der Abrufzeitpunkt (UTC, Format yyyy-MM-dd HH:mm:ss.SSS) der mit dem Server ausgelieferten Schuldatei", example = "2026-11-26 19:36:29.000")
	public @NotNull String timestampResources = "";

	/** Gibt an, ob die Schuldatei ohne Erzwingen abgerufen werden kann, weil die Mindestwartezeit seit dem aktuellen Stand abgelaufen ist (Uhr des Servers). */
	@Schema(description = "gibt an, ob die Schuldatei ohne Erzwingen abgerufen werden kann, weil die Mindestwartezeit seit dem aktuellen Stand abgelaufen ist. "
			+ "Der Wert wird mit der Uhr des Servers ermittelt, sodass eine abweichende Uhr des Clients keine Rolle spielt.", example = "true")
	public boolean istAbrufMoeglich = false;

	/**
	 * Leerer Standardkonstruktor.
	 */
	public SchuldateiInfo() {
		// leer
	}

}
