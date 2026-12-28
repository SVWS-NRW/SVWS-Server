package de.svws_nrw.core.data.lehrer;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Diese Klasse wird bei der Kommunikation über die Open-API-Schnittstelle verwendet.
 * Sie beschreibt das Ändern der Kursart eines Klassenunterrichts in einem Schuljahresabschnitt. Der Klassenunterricht ergibt sich aus
 * Klasse, Fach, Kursart und Fachlehrer der Leistungsdaten ohne Kurs.
 */
@XmlRootElement
@Schema(description = "Das Ändern der Kursart eines Klassenunterrichts.")
@TranspilerDTO
public class LehrerUnterrichtKursartRequest {

	/** Die ID der Lehrkraft, welche Fachlehrer des Unterrichts ist, oder null, wenn dort keine Lehrkraft eingetragen ist. */
	@Schema(description = "die ID der Lehrkraft oder null, wenn keine eingetragen ist", example = "42", nullable = true)
	public Long idLehrer = null;

	/** Die ID der Klasse. */
	@Schema(description = "die ID der Klasse", example = "12")
	public long idKlasse = -1;

	/** Die ID des Faches. */
	@Schema(description = "die ID des Faches", example = "17")
	public long idFach = -1;

	/** Die bisherige Kursart der Leistungsdaten oder null, wenn sie keine Kursart haben. */
	@Schema(description = "die bisherige Kursart der Leistungsdaten", example = "PUK", nullable = true)
	public String kursart = null;

	/** Die neue Kursart der Leistungsdaten. */
	@Schema(description = "die neue Kursart der Leistungsdaten", example = "E")
	public String kursartNeu = null;

}
