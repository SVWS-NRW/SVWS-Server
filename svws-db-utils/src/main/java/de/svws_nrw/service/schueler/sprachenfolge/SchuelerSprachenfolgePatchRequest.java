package de.svws_nrw.service.schueler.sprachenfolge;

import org.openapitools.jackson.nullable.JsonNullable;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Patch-Request-DTO für eine Sprachbelegung in der Sprachenfolge eines Schülers. Alle Felder sind als {@link JsonNullable} deklariert,
 * um zwischen "nicht gesetzt" (undefined) und "explizit gesetzt" unterscheiden zu können. Nur gesetzte Felder werden angewendet.
 * Die Sprache ergibt sich aus dem Pfad des Endpunktes und ist nicht patchbar, die ID ebenfalls nicht.
 */
public final class SchuelerSprachenfolgePatchRequest {

	/** Für WbK: Gibt an, ob die Sprachbelegung einer zweiten Fremdsprache durch Nachweis erfolgt. */
	@Schema(description = "Für WbK: Gibt an, ob die Sprachbelegung einer zweiten Fremdsprache durch Nachweis erfolgt", example = "false")
	public JsonNullable<@NotNull Boolean> istNachweis = JsonNullable.undefined();

	/** Gibt an, an welcher Stelle in der Sprachenfolge die Sprache begonnen wurde. */
	@Schema(description = "Gibt an, an welcher Stelle in der Sprachenfolge die Sprache begonnen wurde", example = "1")
	public JsonNullable<@Min(SchuelerSprachenfolgeValidator.MIN_REIHENFOLGE) @Max(SchuelerSprachenfolgeValidator.MAX_REIHENFOLGE) Integer> reihenfolge =
			JsonNullable.undefined();

	/** Der ASD-Jahrgang, in dem die Sprache zum ersten Mal belegt wurde. */
	@Schema(description = "Der ASD-Jahrgang, in dem die Sprache zum ersten Mal belegt wurde", example = "05")
	public JsonNullable<String> belegungVonJahrgang = JsonNullable.undefined();

	/** Der Abschnitt des Jahrgangs, in dem die Sprache zum ersten Mal belegt wurde. */
	@Schema(description = "Der Abschnitt des Jahrgangs, in dem die Sprache zum ersten Mal belegt wurde", example = "1")
	public JsonNullable<Integer> belegungVonAbschnitt = JsonNullable.undefined();

	/** Der ASD-Jahrgang, in dem die Belegung der Sprache beendet wurde. */
	@Schema(description = "Der ASD-Jahrgang, in dem die Belegung der Sprache beendet wurde", example = "10")
	public JsonNullable<String> belegungBisJahrgang = JsonNullable.undefined();

	/** Der Abschnitt des Jahrgangs, in dem die Belegung der Sprache beendet wurde. */
	@Schema(description = "Der Abschnitt des Jahrgangs, in dem die Belegung der Sprache beendet wurde", example = "2")
	public JsonNullable<Integer> belegungBisAbschnitt = JsonNullable.undefined();

	/** Der Schlüssel des Referenzniveaus, welches bisher erreicht wurde. */
	@Schema(description = "Der Schlüssel des Referenzniveaus, welches bisher erreicht wurde", example = "B1")
	public JsonNullable<String> referenzniveau = JsonNullable.undefined();

	/** Gibt an, ob das kleine Latinum erreicht wurde. */
	@Schema(description = "Gibt an, ob das kleine Latinum erreicht wurde", example = "false")
	public JsonNullable<@NotNull Boolean> hatKleinesLatinum = JsonNullable.undefined();

	/** Gibt an, ob das Latinum erreicht wurde. */
	@Schema(description = "Gibt an, ob das Latinum erreicht wurde", example = "false")
	public JsonNullable<@NotNull Boolean> hatLatinum = JsonNullable.undefined();

	/** Gibt an, ob das Graecum erreicht wurde. */
	@Schema(description = "Gibt an, ob das Graecum erreicht wurde", example = "false")
	public JsonNullable<@NotNull Boolean> hatGraecum = JsonNullable.undefined();

	/** Gibt an, ob das Hebraicum erreicht wurde. */
	@Schema(description = "Gibt an, ob das Hebraicum erreicht wurde", example = "false")
	public JsonNullable<@NotNull Boolean> hatHebraicum = JsonNullable.undefined();

}
