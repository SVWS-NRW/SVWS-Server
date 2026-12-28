package de.svws_nrw.core.data.klassen;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Diese Klasse wird bei der Kommunikation über die Open-API-Schnittstelle verwendet.
 * Sie enthält die Angaben zum Unterricht aus den Leistungsdaten eines Schülers. Noten, Bemerkungen, Mahnungen und Fehlstunden sind
 * nicht enthalten.
 */
@XmlRootElement
@Schema(description = "Die Angaben zum Unterricht aus den Leistungsdaten eines Schülers ohne Bewertungen.")
@TranspilerDTO
public class KlassenUnterrichtLeistungsdaten {

	/** Die ID der Leistungsdaten. */
	@Schema(description = "die ID der Leistungsdaten", example = "126784")
	public long id = -1;

	/** Die ID des Schülers. */
	@Schema(description = "die ID des Schülers", example = "4711")
	public long idSchueler = -1;

	/** Die ID des Faches. */
	@Schema(description = "die ID des Faches", example = "17")
	public long idFach = -1;

	/** Die ID des Kurses oder null bei Klassenunterricht. */
	@Schema(description = "die ID des Kurses oder null bei Klassenunterricht", example = "815", nullable = true)
	public Long idKurs = null;

	/** Das Kürzel der Kursart oder null. */
	@Schema(description = "das Kürzel der Kursart", example = "PUK", nullable = true)
	public String kursart = null;

	/** Das Kürzel der allgemeinen Kursart oder null. */
	@Schema(description = "das Kürzel der allgemeinen Kursart", example = "PUK", nullable = true)
	public String kursartAllg = null;

	/** Die ID der Lehrkraft oder null, wenn keine eingetragen ist. */
	@Schema(description = "die ID der Lehrkraft", example = "42", nullable = true)
	public Long idLehrer = null;

	/** Die Wochenstunden. */
	@Schema(description = "die Wochenstunden", example = "3")
	public int wochenstunden = 0;

	/** Die ID der Zusatzkraft oder null, wenn keine eingetragen ist. */
	@Schema(description = "die ID der Zusatzkraft", example = "43", nullable = true)
	public Long idZusatzkraft = null;

	/** Die Wochenstunden der Zusatzkraft. */
	@Schema(description = "die Wochenstunden der Zusatzkraft", example = "1")
	public int wochenstundenZusatzkraft = 0;

	/** Gibt an, ob das Fach epochal unterrichtet wird. */
	@Schema(description = "gibt an, ob das Fach epochal unterrichtet wird", example = "false")
	public boolean istEpochal = false;

	/** Die Gewichtung für den allgemeinbildenden Teil. */
	@Schema(description = "die Gewichtung für den allgemeinbildenden Teil", example = "1")
	public int gewichtungAllgemeinbildend = 1;

}
