package de.svws_nrw.core.data.jahrgang;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Diese Klasse wird bei der Kommunikation über die Open-API-Schnittstelle verwendet.
 * Sie beschreibt ein Fach einer Stundentafel mit den Werten, die bei der Übernahme
 * der Stundentafel in die Leistungsdaten der Schüler eingetragen werden.
 */
@XmlRootElement
@Schema(description = "Ein Fach einer Stundentafel.")
@TranspilerDTO
public class StundentafelFach {

	/** Die ID des Faches in der Stundentafel. */
	@Schema(description = "die ID des Eintrags", example = "4711", accessMode = Schema.AccessMode.READ_ONLY)
	public long id = -1;

	/** Die ID der Stundentafel. */
	@Schema(description = "die ID der Stundentafel", example = "12")
	public long idStundentafel = -1;

	/** Die ID des Faches. */
	@Schema(description = "die ID des Faches", example = "17")
	public long idFach = -1;

	/** Das Kürzel der allgemeinen Kursart (z. B. GK, LK oder auch E und G) oder null. */
	@Schema(description = "das Kürzel der allgemeinen Kursart oder null", example = "GK")
	public String kursartAllg = null;

	/** Die Wochenstunden des Faches. */
	@Schema(description = "die Wochenstunden des Faches", example = "4")
	public int wochenstunden = 0;

	/** Die ID der Lehrkraft, die als Fachlehrer eingetragen wird, oder null. */
	@Schema(description = "die ID der Lehrkraft oder null", example = "42")
	public Long idLehrer = null;

	/** Gibt an, ob das Fach epochal unterrichtet wird. */
	@Schema(description = "gibt an, ob das Fach epochal unterrichtet wird", example = "false")
	public boolean istEpochal = false;

	/** Die Gewichtung für den allgemeinbildenden Teil (nur bei den Schulformen BK, SB und HI). */
	@Schema(description = "die Gewichtung für den allgemeinbildenden Teil (Berufskolleg)", example = "1")
	public int gewichtungAllgemeinbildend = 1;

	/** Gibt an, ob das Fach sichtbar ist. Nicht sichtbare Fächer werden nicht in die Leistungsdaten übernommen. */
	@Schema(description = "gibt an, ob das Fach sichtbar ist", example = "true")
	public boolean istSichtbar = true;

	/** Die Sortierung des Faches in der Stundentafel. */
	@Schema(description = "die Sortierung des Faches in der Stundentafel", example = "1")
	public int sortierung = 32000;

}
