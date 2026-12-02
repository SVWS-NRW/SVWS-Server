package de.svws_nrw.service.schueler.foerderempfehlung;

import de.svws_nrw.validation.constraints.NoLeadingOrTrailingWhitespaces;
import de.svws_nrw.validation.constraints.ValidDateFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Create-Request-DTO für eine Förderempfehlung eines Schülers. Die GUID wird beim Anlegen erzeugt und ist nicht Teil des Requests.
 * Unbekannte Attribute werden abgelehnt.
 */
public final class SchuelerFoerderempfehlungCreateRequest {

	private static final int MAX_LAENGE_FAECHER = 255;

	/** Die ID des Schülerlernabschnitts, dem die Förderempfehlung zugeordnet wird. */
	@Schema(description = "die ID des Schülerlernabschnitts, dem die Förderempfehlung zugeordnet wird", example = "1")
	@NotNull
	public Long idLernabschnitt;

	/** Die ID des Lehrers, welcher die Förderempfehlung erstellt hat. */
	@Schema(description = "die ID des Lehrers, welcher die Förderempfehlung erstellt hat", example = "1")
	public Long idLehrer;

	/** Das Datum, an dem die Förderempfehlung angelegt wurde. */
	@Schema(description = "das Datum, an dem die Förderempfehlung angelegt wurde", example = "2026-11-26")
	@NotBlank
	@ValidDateFormat
	public String datumAngelegt;

	/** Die diagnostizierten Förderbedarfe im Bereich der inhaltlichen und prozessbezogenen Kompetenzen. */
	@Schema(description = "die diagnostizierten Förderbedarfe im Bereich der inhaltlichen und prozessbezogenen Kompetenzen", example = "")
	@NoLeadingOrTrailingWhitespaces
	public String diagnoseKompetenzenInhaltlichProzessbezogen;

	/** Die diagnostizierten Förderbedarfe im Bereich der methodischen Kompetenzen. */
	@Schema(description = "die diagnostizierten Förderbedarfe im Bereich der methodischen Kompetenzen", example = "")
	@NoLeadingOrTrailingWhitespaces
	public String diagnoseKompetenzenMethodisch;

	/** Die diagnostizierten Förderbedarfe in Bezug auf das Lern- und Arbeitsverhalten. */
	@Schema(description = "die diagnostizierten Förderbedarfe in Bezug auf das Lern- und Arbeitsverhalten", example = "")
	@NoLeadingOrTrailingWhitespaces
	public String diagnoseLernUndArbeitsverhalten;

	/** Die geplanten Maßnahmen im Bereich der inhaltlichen und prozessbezogenen Kompetenzen. */
	@Schema(description = "die geplanten Maßnahmen im Bereich der inhaltlichen und prozessbezogenen Kompetenzen", example = "")
	@NoLeadingOrTrailingWhitespaces
	public String massnahmeKompetenzenInhaltlichProzessbezogen;

	/** Die geplanten Maßnahmen im Bereich der methodischen Kompetenzen. */
	@Schema(description = "die geplanten Maßnahmen im Bereich der methodischen Kompetenzen", example = "")
	@NoLeadingOrTrailingWhitespaces
	public String massnahmeKompetenzenMethodische;

	/** Die geplanten Maßnahmen in Bezug auf das Lern- und Arbeitsverhalten. */
	@Schema(description = "die geplanten Maßnahmen in Bezug auf das Lern- und Arbeitsverhalten", example = "")
	@NoLeadingOrTrailingWhitespaces
	public String massnahmeLernArbeitsverhalten;

	/** Die Verantwortlichkeiten der Eltern in Bezug auf die Förderempfehlung. */
	@Schema(description = "die Verantwortlichkeiten der Eltern in Bezug auf die Förderempfehlung", example = "")
	@NoLeadingOrTrailingWhitespaces
	public String verantwortlichkeitEltern;

	/** Die Verantwortlichkeiten des Schülers in Bezug auf die Förderempfehlung. */
	@Schema(description = "die Verantwortlichkeiten des Schülers in Bezug auf die Förderempfehlung", example = "")
	@NoLeadingOrTrailingWhitespaces
	public String verantwortlichkeitSchueler;

	/** Das Startdatum des Zeitrahmens für die Umsetzung der Förderempfehlung. */
	@Schema(description = "das Startdatum des Zeitrahmens für die Umsetzung der Förderempfehlung", example = "2026-12-01")
	@ValidDateFormat
	public String datumUmsetzungVon;

	/** Das Enddatum des Zeitrahmens für die Umsetzung der Förderempfehlung. */
	@Schema(description = "das Enddatum des Zeitrahmens für die Umsetzung der Förderempfehlung", example = "2027-01-31")
	@ValidDateFormat
	public String datumUmsetzungBis;

	/** Das Datum, an dem die Erfolge bei der Umsetzung der Förderempfehlung überprüft werden sollen. */
	@Schema(description = "das Datum, an dem die Erfolge bei der Umsetzung der Förderempfehlung überprüft werden sollen", example = "2027-02-15")
	@ValidDateFormat
	public String datumUeberpruefung;

	/** Das Datum für das nächste geplante Beratungsgespräch in Bezug auf die Förderung. */
	@Schema(description = "das Datum für das nächste geplante Beratungsgespräch in Bezug auf die Förderung", example = "2027-03-01")
	@ValidDateFormat
	public String datumNaechstesBeratungsgespraech;

	/** Gibt an, ob die Eingabe der Förderempfehlung abgeschlossen wurde oder nicht. */
	@Schema(description = "gibt an, ob die Eingabe der Förderempfehlung abgeschlossen wurde oder nicht", example = "false")
	public boolean eingabeFertig;

	/** Die Kürzel der Fächer, auf welche sich die Förderempfehlung bezieht, als komma-separierter String. */
	@Schema(description = "die Kürzel der Fächer, auf welche sich die Förderempfehlung bezieht, als komma-separierter String", example = "D,M")
	@NotBlank
	@Size(max = MAX_LAENGE_FAECHER)
	@NoLeadingOrTrailingWhitespaces
	public String faecher;

	/** Gibt an, ob die Umsetzung der Förderempfehlung beendet wurde oder nicht. */
	@Schema(description = "gibt an, ob die Umsetzung der Förderempfehlung beendet wurde oder nicht", example = "false")
	public boolean abgeschlossen;

}
