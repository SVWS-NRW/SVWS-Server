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
 * Ist ein Kurs angegeben, so handelt es sich um Kursunterricht, sonst um Klassenunterricht. Für einen noch nicht
 * angelegten Kurs kann der Kursunterricht ohne Kurs geprüft werden, dann bestimmen Fach und Kursart der Anfrage den Kurs.
 */
@XmlRootElement
@Schema(description = "Ein Unterricht einer Lehrkraft, der für mehrere Schüler angelegt werden soll.")
@TranspilerDTO
public class LehrerUnterrichtCreateRequest {

	/** Die ID der Lehrkraft, welche als Fachlehrer eingetragen wird, oder null ohne Lehrkraft (bei Kursunterricht bestimmt der Kurs den Fachlehrer). */
	@Schema(description = "die ID der Lehrkraft oder null ohne Lehrkraft", example = "42", nullable = true)
	public Long idLehrer = null;

	/** Die ID des Faches (bei Kursunterricht bestimmt der Kurs das Fach). */
	@Schema(description = "die ID des Faches", example = "17")
	public long idFach = -1;

	/** Die ID des Kurses bei Kursunterricht oder null bei Klassenunterricht. */
	@Schema(description = "die ID des Kurses oder null bei Klassenunterricht", example = "23")
	public Long idKurs = null;

	/** Gibt an, ob es sich bei einer Prüfung ohne Kurs um Kursunterricht für einen noch nicht angelegten Kurs handelt. */
	@Schema(description = "gibt an, ob ohne Kurs Kursunterricht für einen noch nicht angelegten Kurs geprüft wird", example = "false")
	public boolean istKursunterricht = false;

	/** Die Kursart oder null, falls sie aus dem Kurs bestimmt wird (bei einem noch nicht angelegten Kurs die allgemeine Kursart des Kurses). */
	@Schema(description = "die Kursart oder null", example = "PUK")
	public String kursart = null;

	/** Die Wochenstunden des Unterrichts. */
	@Schema(description = "die Wochenstunden", example = "3")
	public int wochenstunden = 0;

	/** Die IDs der Schüler, für die der Unterricht angelegt werden soll. */
	@ArraySchema(schema = @Schema(implementation = Long.class))
	public @NotNull List<Long> idsSchueler = new ArrayList<>();

}
