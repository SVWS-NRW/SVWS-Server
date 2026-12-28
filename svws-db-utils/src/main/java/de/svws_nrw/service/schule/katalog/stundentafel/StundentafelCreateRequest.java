package de.svws_nrw.service.schule.katalog.stundentafel;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import de.svws_nrw.validation.constraints.NoLeadingOrTrailingWhitespaces;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * Die Daten einer neu anzulegenden Stundentafel.
 */
public class StundentafelCreateRequest {

	/** Die ID des Jahrgangs oder null bei einer allgemeinen Stundentafel */
	@Schema(description = "Die ID des Jahrgangs oder null bei einer allgemeinen Stundentafel", example = "12")
	public Long idJahrgang;

	/** Die ID der Schulgliederung einer allgemeinen Stundentafel oder null, wenn sie zu allen Schulgliederungen passt */
	@Schema(description = "Die ID der Schulgliederung einer allgemeinen Stundentafel oder null, wenn sie zu allen Schulgliederungen passt",
			example = "1")
	public Long idSchulgliederung;

	/** Die Bezeichnung der Stundentafel */
	@Schema(description = "Die Bezeichnung der Stundentafel", example = "Stundentafel 5")
	@NotBlank
	@Size(max = 50)
	@NoLeadingOrTrailingWhitespaces
	public String bezeichnung;

	/** Die ID der Fachklasse oder null */
	@Schema(description = "Die ID der Fachklasse oder null", example = "23")
	public Long idFachklasse;

	/** Gibt an, ob die Stundentafel sichtbar ist */
	@Schema(description = "Gibt an, ob die Stundentafel sichtbar ist", example = "true")
	public Boolean istSichtbar;

	/** Die Sortierung der Stundentafel */
	@Schema(description = "Die Sortierung der Stundentafel", example = "1")
	@PositiveOrZero
	public Integer sortierung;

	/** Die Fächer, welche mit der Stundentafel angelegt werden, oder null. IDs der Fächer und der Stundentafel werden dabei ignoriert. */
	@Schema(description = "Die Fächer, welche mit der Stundentafel angelegt werden, oder null")
	@JsonIgnoreProperties({ "id", "idStundentafel" })
	public List<@NotNull @Valid StundentafelFachCreateRequest> faecher;

}
