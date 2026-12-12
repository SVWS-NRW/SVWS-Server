package de.svws_nrw.core.data.lehrer;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Diese Klasse wird bei der Kommunikation über die Open-API-Schnittstelle verwendet.
 * Sie beschreibt einen Unterricht einer Lehrkraft in einem Schuljahresabschnitt, der komplett entfernt werden soll. Ist ein Kurs
 * angegeben, so handelt es sich um Kursunterricht der Kursleitung, sonst um Klassenunterricht des Fachlehrers, der sich aus Klasse,
 * Fach und Kursart der Leistungsdaten ohne Kurs ergibt.
 */
@XmlRootElement
@Schema(description = "Ein Unterricht einer Lehrkraft, der komplett entfernt werden soll.")
@TranspilerDTO
public class LehrerUnterrichtDeleteRequest {

	/** Die ID der Lehrkraft, welche Fachlehrer bzw. Kursleitung des Unterrichts ist. */
	@Schema(description = "die ID der Lehrkraft", example = "42")
	public long idLehrer = -1;

	/** Die ID des Kurses bei Kursunterricht oder null bei Klassenunterricht. */
	@Schema(description = "die ID des Kurses bei Kursunterricht", example = "4711")
	public Long idKurs = null;

	/** Die ID der Klasse bei Klassenunterricht oder null bei Kursunterricht. */
	@Schema(description = "die ID der Klasse bei Klassenunterricht", example = "12")
	public Long idKlasse = null;

	/** Die ID des Faches bei Klassenunterricht (bei Kursunterricht bestimmt der Kurs das Fach). */
	@Schema(description = "die ID des Faches bei Klassenunterricht", example = "17")
	public long idFach = -1;

	/** Die Kursart der Leistungsdaten bei Klassenunterricht oder null, wenn sie keine Kursart haben. */
	@Schema(description = "die Kursart der Leistungsdaten bei Klassenunterricht", example = "PUK")
	public String kursart = null;

}
