package de.svws_nrw.service.schueler.sprachpruefung;

import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.validation.constraints.NotBlankIfPresent;
import de.svws_nrw.validation.constraints.ValidDateFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Patch-Request-DTO für eine Sprachprüfung eines Schülers. Alle Felder sind als {@link JsonNullable} deklariert, um zwischen
 * "nicht gesetzt" (undefined) und "explizit gesetzt" unterscheiden zu können. Nur gesetzte Felder werden angewendet.
 * Die ID und die Sprache sind nicht patchbar.
 */
public final class SchuelerSprachpruefungPatchRequest {

	/** Der ASD-Jahrgang, in dem die Sprachprüfung abgelegt wurde. */
	@Schema(description = "Der ASD-Jahrgang, in dem die Sprachprüfung abgelegt wurde", example = "09")
	public JsonNullable<String> jahrgang = JsonNullable.undefined();

	/** Die ID des Anspruchsniveaus der Sprachprüfung. */
	@Schema(description = "Die ID des Anspruchsniveaus der Sprachprüfung", example = "2")
	public JsonNullable<Integer> anspruchsniveauId = JsonNullable.undefined();

	/** Das Datum der Sprachprüfung. */
	@Schema(description = "Das Datum der Sprachprüfung", example = "2025-06-15")
	public JsonNullable<@NotBlankIfPresent @ValidDateFormat String> pruefungsdatum = JsonNullable.undefined();

	/** Gibt an, ob es sich um eine Prüfung in der Herkunftssprache handelt. */
	@Schema(description = "Gibt an, ob es sich um eine Prüfung in der Herkunftssprache handelt", example = "true")
	public JsonNullable<@NotNull Boolean> istHSUPruefung = JsonNullable.undefined();

	/** Gibt an, ob es sich um eine Sprachfeststellungsprüfung handelt. */
	@Schema(description = "Gibt an, ob es sich um eine Sprachfeststellungsprüfung handelt", example = "false")
	public JsonNullable<@NotNull Boolean> istFeststellungspruefung = JsonNullable.undefined();

	/** Gibt an, ob die Sprachprüfung an die Stelle der ersten Pflichtfremdsprache treten kann. */
	@Schema(description = "Gibt an, ob die Sprachprüfung an die Stelle der ersten Pflichtfremdsprache treten kann", example = "false")
	public JsonNullable<@NotNull Boolean> kannErstePflichtfremdspracheErsetzen = JsonNullable.undefined();

	/** Gibt an, ob die Sprachprüfung an die Stelle der zweiten Pflichtfremdsprache treten kann. */
	@Schema(description = "Gibt an, ob die Sprachprüfung an die Stelle der zweiten Pflichtfremdsprache treten kann", example = "false")
	public JsonNullable<@NotNull Boolean> kannZweitePflichtfremdspracheErsetzen = JsonNullable.undefined();

	/** Gibt an, ob die Sprachprüfung an die Stelle einer Wahlpflichtfremdsprache treten kann. */
	@Schema(description = "Gibt an, ob die Sprachprüfung an die Stelle einer Wahlpflichtfremdsprache treten kann", example = "false")
	public JsonNullable<@NotNull Boolean> kannWahlpflichtfremdspracheErsetzen = JsonNullable.undefined();

	/** Gibt an, ob die Sprachprüfung die Belegung als fortgeführte Fremdsprache in der Oberstufe erlaubt. */
	@Schema(description = "Gibt an, ob die Sprachprüfung die Belegung als fortgeführte Fremdsprache in der Oberstufe erlaubt", example = "false")
	public JsonNullable<@NotNull Boolean> kannBelegungAlsFortgefuehrteSpracheErlauben = JsonNullable.undefined();

	/** Der Schlüssel des Sprachreferenzniveaus der Sprachprüfung. */
	@Schema(description = "Der Schlüssel des Sprachreferenzniveaus der Sprachprüfung", example = "B1")
	public JsonNullable<String> referenzniveau = JsonNullable.undefined();

	/** Die Note der Sprachprüfung. */
	@Schema(description = "Die Note der Sprachprüfung", example = "2")
	public JsonNullable<@Min(SchuelerSprachpruefungValidator.MIN_NOTE) @Max(SchuelerSprachpruefungValidator.MAX_NOTE) Integer> note = JsonNullable.undefined();

	/** Die Bezeichnung der Sprache auf dem Zeugnis. */
	@Schema(description = "Die Bezeichnung der Sprache auf dem Zeugnis", example = "Italienisch")
	public JsonNullable<@Size(max = SchuelerSprachpruefungValidator.MAX_LAENGE_ZEUGNISBEZEICHNUNG) String> zeugnisbezeichnung = JsonNullable.undefined();

}
