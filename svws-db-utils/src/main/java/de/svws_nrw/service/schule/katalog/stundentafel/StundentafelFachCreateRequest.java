package de.svws_nrw.service.schule.katalog.stundentafel;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * Die Daten eines neu anzulegenden Faches einer Stundentafel.
 */
public class StundentafelFachCreateRequest {

	/** Die maximale Anzahl an Wochenstunden, wie bei den Leistungsdaten */
	public static final int MAX_WOCHENSTUNDEN = 999;

	/** Die maximale Gewichtung für den allgemeinbildenden Teil, wie bei den Leistungsdaten */
	public static final int MAX_GEWICHTUNG = 9;

	/** Die ID der Stundentafel */
	@Schema(description = "Die ID der Stundentafel", example = "12")
	@NotNull
	public Long idStundentafel;

	/** Die ID des Faches */
	@Schema(description = "Die ID des Faches", example = "17")
	@NotNull
	public Long idFach;

	/** Das Kürzel der allgemeinen Kursart oder null */
	@Schema(description = "Das Kürzel der allgemeinen Kursart oder null", example = "GK")
	@Size(max = 10)
	public String kursartAllg;

	/** Die Wochenstunden */
	@Schema(description = "Die Wochenstunden", example = "4")
	@PositiveOrZero
	@Max(MAX_WOCHENSTUNDEN)
	public Integer wochenstunden;

	/** Die ID der Lehrkraft oder null */
	@Schema(description = "Die ID der Lehrkraft oder null", example = "42")
	public Long idLehrer;

	/** Gibt an, ob das Fach epochal unterrichtet wird */
	@Schema(description = "Gibt an, ob das Fach epochal unterrichtet wird", example = "false")
	public Boolean istEpochal;

	/** Die Gewichtung für den allgemeinbildenden Teil */
	@Schema(description = "Die Gewichtung für den allgemeinbildenden Teil", example = "1")
	@PositiveOrZero
	@Max(MAX_GEWICHTUNG)
	public Integer gewichtungAllgemeinbildend;

	/** Gibt an, ob das Fach sichtbar ist */
	@Schema(description = "Gibt an, ob das Fach sichtbar ist", example = "true")
	public Boolean istSichtbar;

	/** Die Sortierung des Faches */
	@Schema(description = "Die Sortierung des Faches", example = "1")
	@PositiveOrZero
	public Integer sortierung;

}
