package de.svws_nrw.core.data.lehrer;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Diese Klasse wird bei der Kommunikation über die Open-API-Schnittstelle verwendet.
 * Sie beschreibt das Austragen einer Lehrkraft aus einem Unterricht in einem Schuljahresabschnitt oder ihr Ersetzen durch eine
 * andere Lehrkraft. Ist ein Kurs angegeben, so handelt es sich um Kursunterricht, sonst um Klassenunterricht, der sich aus Klasse,
 * Fach und Kursart der Leistungsdaten ohne Kurs ergibt. Die Leistungsdaten und der Kurs bleiben dabei bestehen.
 */
@XmlRootElement
@Schema(description = "Das Austragen oder Ersetzen einer Lehrkraft in einem Unterricht.")
@TranspilerDTO
public class LehrerUnterrichtLehrerRequest {

	/**
	 * Die ID der Lehrkraft, welche ausgetragen bzw. ersetzt wird, oder null, wenn die neue Lehrkraft dort als Fachlehrer bzw. Kursleitung
	 * nachgetragen wird, wo noch keine Lehrkraft eingetragen ist.
	 */
	@Schema(description = "die ID der bisherigen Lehrkraft oder null beim Nachtragen", example = "42", nullable = true)
	public Long idLehrer = null;

	/** Die ID der Lehrkraft, welche die bisherige Lehrkraft ersetzt, oder null, wenn die Lehrkraft nur ausgetragen wird. */
	@Schema(description = "die ID der neuen Lehrkraft oder null beim Austragen", example = "43")
	public Long idLehrerNeu = null;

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

	/**
	 * Gibt an, ob die Lehrkraft als Zusatzkraft ausgetragen bzw. ersetzt wird: bei Kursunterricht als weitere Lehrkraft des Kurses,
	 * sonst als Fachlehrer bzw. Kursleitung.
	 */
	@Schema(description = "gibt an, ob die Lehrkraft als Zusatzkraft bzw. weitere Lehrkraft eingetragen ist", example = "false")
	public boolean istZusatzkraft = false;

}
