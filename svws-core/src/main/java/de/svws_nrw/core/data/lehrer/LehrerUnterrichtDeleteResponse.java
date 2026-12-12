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
 * Sie beschreibt das Ergebnis der Prüfung bzw. des Entfernens eines Unterrichts einer Lehrkraft. Sind bei Schülern in den
 * Leistungsdaten des Unterrichts bereits Noten, Bemerkungen, Mahnungen oder Fehlstunden erfasst, so wird nichts entfernt.
 */
@XmlRootElement
@Schema(description = "Das Ergebnis der Prüfung bzw. des Entfernens eines Unterrichts einer Lehrkraft.")
@TranspilerDTO
public class LehrerUnterrichtDeleteResponse {

	/** Die IDs der Leistungsdaten des Unterrichts, welche entfernt werden bzw. wurden. */
	@ArraySchema(schema = @Schema(implementation = Long.class, description = "die IDs der Leistungsdaten des Unterrichts"))
	public @NotNull List<Long> idsLeistungsdaten = new ArrayList<>();

	/**
	 * Die IDs der Schüler, bei denen in den Leistungsdaten des Unterrichts bereits Daten erfasst sind (Note, Quartalsnote, Note des
	 * Berufsabschlusses, benotete Teilleistungen, fachbezogene Bemerkungen, Mahnung oder Fehlstunden). Ist die Liste nicht leer, so
	 * kann der Unterricht nicht entfernt werden.
	 */
	@ArraySchema(schema = @Schema(implementation = Long.class,
			description = "die IDs der Schüler mit erfassten Noten, Bemerkungen, Mahnungen oder Fehlstunden in dem Unterricht"))
	public @NotNull List<Long> idsSchuelerMitNoten = new ArrayList<>();

	/** Gibt an, ob mit dem Unterricht auch der Kurs entfernt wird bzw. wurde. */
	@Schema(description = "gibt an, ob auch der Kurs entfernt wird", example = "false")
	public boolean istKursEntfernt = false;

}
