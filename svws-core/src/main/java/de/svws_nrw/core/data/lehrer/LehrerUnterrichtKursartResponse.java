package de.svws_nrw.core.data.lehrer;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Diese Klasse wird bei der Kommunikation über die Open-API-Schnittstelle verwendet.
 * Sie beschreibt das Ergebnis der Prüfung bzw. des Änderns der Kursart eines Klassenunterrichts.
 */
@XmlRootElement
@Schema(description = "Das Ergebnis der Prüfung bzw. des Änderns der Kursart eines Klassenunterrichts.")
@TranspilerDTO
public class LehrerUnterrichtKursartResponse {

	/** Die IDs der Schüler, bei denen die Kursart geändert wird bzw. wurde. */
	@ArraySchema(schema = @Schema(implementation = Long.class, description = "die IDs der Schüler, bei denen die Kursart geändert wird"))
	public @NotNull List<Long> idsSchuelerGeaendert = new ArrayList<>();

	/**
	 * Die IDs der Schüler, die übersprungen werden bzw. wurden, da sie das Fach bereits in anderen Leistungsdaten mit der neuen Kursart
	 * oder der gleichen allgemeinen Kursart belegt haben. Sie behalten die bisherige Kursart.
	 */
	@ArraySchema(schema = @Schema(implementation = Long.class,
			description = "die IDs der übersprungenen Schüler, die das Fach bereits mit der neuen Kursart belegt haben"))
	public @NotNull List<Long> idsSchuelerFachBelegt = new ArrayList<>();

}
