package de.svws_nrw.service.schueler.foerderempfehlung;

import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.validation.constraints.NoLeadingOrTrailingWhitespaces;
import de.svws_nrw.validation.constraints.ValidDateFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Patch-Request-DTO für eine Förderempfehlung eines Schülers. Alle Felder sind als {@link JsonNullable} deklariert, um zwischen
 * "nicht gesetzt" (undefined) und "explizit gesetzt" unterscheiden zu können. Nur gesetzte Felder werden angewendet.
 * GUID, Lernabschnitt und Anlegedatum sind nicht patchbar und werden wie alle unbekannten Attribute abgelehnt.
 */
public final class SchuelerFoerderempfehlungPatchRequest {

	private static final int MAX_LAENGE_FAECHER = 255;

	/** Die ID des Lehrers, welcher die Förderempfehlung erstellt hat. */
	@Schema(description = "die ID des Lehrers, welcher die Förderempfehlung erstellt hat", example = "1")
	public JsonNullable<Long> idLehrer = JsonNullable.undefined();

	/** Die diagnostizierten Förderbedarfe im Bereich der inhaltlichen und prozessbezogenen Kompetenzen. */
	@Schema(description = "die diagnostizierten Förderbedarfe im Bereich der inhaltlichen und prozessbezogenen Kompetenzen", example = "")
	public JsonNullable<@NoLeadingOrTrailingWhitespaces String> diagnoseKompetenzenInhaltlichProzessbezogen = JsonNullable.undefined();

	/** Die diagnostizierten Förderbedarfe im Bereich der methodischen Kompetenzen. */
	@Schema(description = "die diagnostizierten Förderbedarfe im Bereich der methodischen Kompetenzen", example = "")
	public JsonNullable<@NoLeadingOrTrailingWhitespaces String> diagnoseKompetenzenMethodisch = JsonNullable.undefined();

	/** Die diagnostizierten Förderbedarfe in Bezug auf das Lern- und Arbeitsverhalten. */
	@Schema(description = "die diagnostizierten Förderbedarfe in Bezug auf das Lern- und Arbeitsverhalten", example = "")
	public JsonNullable<@NoLeadingOrTrailingWhitespaces String> diagnoseLernUndArbeitsverhalten = JsonNullable.undefined();

	/** Die geplanten Maßnahmen im Bereich der inhaltlichen und prozessbezogenen Kompetenzen. */
	@Schema(description = "die geplanten Maßnahmen im Bereich der inhaltlichen und prozessbezogenen Kompetenzen", example = "")
	public JsonNullable<@NoLeadingOrTrailingWhitespaces String> massnahmeKompetenzenInhaltlichProzessbezogen = JsonNullable.undefined();

	/** Die geplanten Maßnahmen im Bereich der methodischen Kompetenzen. */
	@Schema(description = "die geplanten Maßnahmen im Bereich der methodischen Kompetenzen", example = "")
	public JsonNullable<@NoLeadingOrTrailingWhitespaces String> massnahmeKompetenzenMethodische = JsonNullable.undefined();

	/** Die geplanten Maßnahmen in Bezug auf das Lern- und Arbeitsverhalten. */
	@Schema(description = "die geplanten Maßnahmen in Bezug auf das Lern- und Arbeitsverhalten", example = "")
	public JsonNullable<@NoLeadingOrTrailingWhitespaces String> massnahmeLernArbeitsverhalten = JsonNullable.undefined();

	/** Die Verantwortlichkeiten der Eltern in Bezug auf die Förderempfehlung. */
	@Schema(description = "die Verantwortlichkeiten der Eltern in Bezug auf die Förderempfehlung", example = "")
	public JsonNullable<@NoLeadingOrTrailingWhitespaces String> verantwortlichkeitEltern = JsonNullable.undefined();

	/** Die Verantwortlichkeiten des Schülers in Bezug auf die Förderempfehlung. */
	@Schema(description = "die Verantwortlichkeiten des Schülers in Bezug auf die Förderempfehlung", example = "")
	public JsonNullable<@NoLeadingOrTrailingWhitespaces String> verantwortlichkeitSchueler = JsonNullable.undefined();

	/** Das Startdatum des Zeitrahmens für die Umsetzung der Förderempfehlung. */
	@Schema(description = "das Startdatum des Zeitrahmens für die Umsetzung der Förderempfehlung", example = "2026-12-01")
	public JsonNullable<@ValidDateFormat String> datumUmsetzungVon = JsonNullable.undefined();

	/** Das Enddatum des Zeitrahmens für die Umsetzung der Förderempfehlung. */
	@Schema(description = "das Enddatum des Zeitrahmens für die Umsetzung der Förderempfehlung", example = "2027-01-31")
	public JsonNullable<@ValidDateFormat String> datumUmsetzungBis = JsonNullable.undefined();

	/** Das Datum, an dem die Erfolge bei der Umsetzung der Förderempfehlung überprüft werden sollen. */
	@Schema(description = "das Datum, an dem die Erfolge bei der Umsetzung der Förderempfehlung überprüft werden sollen", example = "2027-02-15")
	public JsonNullable<@ValidDateFormat String> datumUeberpruefung = JsonNullable.undefined();

	/** Das Datum für das nächste geplante Beratungsgespräch in Bezug auf die Förderung. */
	@Schema(description = "das Datum für das nächste geplante Beratungsgespräch in Bezug auf die Förderung", example = "2027-03-01")
	public JsonNullable<@ValidDateFormat String> datumNaechstesBeratungsgespraech = JsonNullable.undefined();

	/** Gibt an, ob die Eingabe der Förderempfehlung abgeschlossen wurde oder nicht. */
	@Schema(description = "gibt an, ob die Eingabe der Förderempfehlung abgeschlossen wurde oder nicht", example = "true")
	public JsonNullable<@NotNull Boolean> eingabeFertig = JsonNullable.undefined();

	/** Die Kürzel der Fächer, auf welche sich die Förderempfehlung bezieht, als komma-separierter String. */
	@Schema(description = "die Kürzel der Fächer, auf welche sich die Förderempfehlung bezieht, als komma-separierter String", example = "D,M")
	public JsonNullable<@NotBlank @Size(max = MAX_LAENGE_FAECHER) @NoLeadingOrTrailingWhitespaces String> faecher = JsonNullable.undefined();

	/** Gibt an, ob die Umsetzung der Förderempfehlung beendet wurde oder nicht. */
	@Schema(description = "gibt an, ob die Umsetzung der Förderempfehlung beendet wurde oder nicht", example = "true")
	public JsonNullable<@NotNull Boolean> abgeschlossen = JsonNullable.undefined();

}
