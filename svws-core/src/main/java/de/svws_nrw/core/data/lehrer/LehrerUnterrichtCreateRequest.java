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
 * Sie beschreibt einen Unterricht einer Lehrkraft, der für mehrere Schüler in einem Schuljahresabschnitt angelegt
 * werden soll, d.h. für jeden Schüler werden Leistungsdaten in seinem Lernabschnitt mit der Wechselnummer 0 angelegt.
 * Ist ein Kurs angegeben, so handelt es sich um Kursunterricht, sonst um Klassenunterricht.
 */
@XmlRootElement
@Schema(description = "Ein Unterricht einer Lehrkraft, der für mehrere Schüler angelegt werden soll.")
@TranspilerDTO
public class LehrerUnterrichtCreateRequest {

	/** Die ID der Lehrkraft, welche als Fachlehrer eingetragen wird (bei Kursunterricht bestimmt der Kurs den Fachlehrer). */
	@Schema(description = "die ID der Lehrkraft", example = "42")
	public long idLehrer = -1;

	/** Die ID des Faches (bei Kursunterricht bestimmt der Kurs das Fach). */
	@Schema(description = "die ID des Faches", example = "17")
	public long idFach = -1;

	/** Die ID des Kurses bei Kursunterricht oder null bei Klassenunterricht. */
	@Schema(description = "die ID des Kurses oder null bei Klassenunterricht", example = "23")
	public Long idKurs = null;

	/** Die Kursart oder null, falls sie aus dem Kurs bestimmt wird. */
	@Schema(description = "die Kursart oder null", example = "PUK")
	public String kursart = null;

	/** Die Wochenstunden des Unterrichts. */
	@Schema(description = "die Wochenstunden", example = "3")
	public int wochenstunden = 0;

	/** Die IDs der Schüler, für die der Unterricht angelegt werden soll. */
	@ArraySchema(schema = @Schema(implementation = Long.class))
	public @NotNull List<Long> idsSchueler = new ArrayList<>();

}
