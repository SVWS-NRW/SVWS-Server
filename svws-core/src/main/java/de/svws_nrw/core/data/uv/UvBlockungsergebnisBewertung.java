package de.svws_nrw.core.data.uv;

import de.svws_nrw.core.data.uv.regel.UvBlockungRegelPrioritaet;
import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Diese Klasse wird bei der Kommunikation über die Open-API-Schnittstelle verwendet.
 * Sie liefert die Bewertung eines Ergebnisses einer Blockung der Unterrichtsverteilung.
 */
@XmlRootElement
@Schema(description = "die Bewertung eines Ergebnisses einer Blockung der Unterrichtsverteilung.")
@TranspilerDTO
public class UvBlockungsergebnisBewertung {

	/**
	 * Der Malus je Prioritätsstufe. Das Array hat für jeden Wert von
	 * {@link UvBlockungRegelPrioritaet} einen Eintrag. Der Index entspricht dem Wert von
	 * {@link UvBlockungRegelPrioritaet#nr}. Am Index von {@link UvBlockungRegelPrioritaet#DEAKTIVIERT}
	 * steht immer der Wert 0.
	 */
	@Schema(description = "Malus je Prioritätsstufe; Array der Länge UvBlockungRegelPrioritaet.values().length, Index = nr; DEAKTIVIERT ist immer 0")
	public @NotNull int[] malusByPrioritaet = new int[UvBlockungRegelPrioritaet.values().length];

	/**
	 * Leerer Standardkonstruktor.
	 */
	public UvBlockungsergebnisBewertung() {
		// leer
	}

}
