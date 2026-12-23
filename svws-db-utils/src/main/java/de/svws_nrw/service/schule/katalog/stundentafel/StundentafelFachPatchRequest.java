package de.svws_nrw.service.schule.katalog.stundentafel;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.openapitools.jackson.nullable.JsonNullable;

/**
 * Die zu ändernden Daten eines Faches einer Stundentafel. Nur gesetzte Felder werden geändert.
 */
public class StundentafelFachPatchRequest {

	/** Die ID des Faches */
	@Schema(description = "Die ID des Faches", example = "17")
	public JsonNullable<@NotNull Long> idFach = JsonNullable.undefined();

	/** Das Kürzel der allgemeinen Kursart oder null */
	@Schema(description = "Das Kürzel der allgemeinen Kursart oder null", example = "GK")
	public JsonNullable<@Size(max = 10) String> kursartAllg = JsonNullable.undefined();

	/** Die Wochenstunden */
	@Schema(description = "Die Wochenstunden", example = "4")
	public JsonNullable<@NotNull @PositiveOrZero @Max(StundentafelFachCreateRequest.MAX_WOCHENSTUNDEN) Integer> wochenstunden = JsonNullable.undefined();

	/** Die ID der Lehrkraft oder null */
	@Schema(description = "Die ID der Lehrkraft oder null", example = "42")
	public JsonNullable<Long> idLehrer = JsonNullable.undefined();

	/** Gibt an, ob das Fach epochal unterrichtet wird */
	@Schema(description = "Gibt an, ob das Fach epochal unterrichtet wird", example = "false")
	public JsonNullable<@NotNull Boolean> istEpochal = JsonNullable.undefined();

	/** Die Gewichtung für den allgemeinbildenden Teil */
	@Schema(description = "Die Gewichtung für den allgemeinbildenden Teil", example = "1")
	public JsonNullable<@NotNull @PositiveOrZero @Max(StundentafelFachCreateRequest.MAX_GEWICHTUNG) Integer> gewichtungAllgemeinbildend = JsonNullable.undefined();

	/** Gibt an, ob das Fach sichtbar ist */
	@Schema(description = "Gibt an, ob das Fach sichtbar ist", example = "true")
	public JsonNullable<@NotNull Boolean> istSichtbar = JsonNullable.undefined();

	/** Die Sortierung des Faches */
	@Schema(description = "Die Sortierung des Faches", example = "1")
	public JsonNullable<@NotNull @PositiveOrZero Integer> sortierung = JsonNullable.undefined();

}
