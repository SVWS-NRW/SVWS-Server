package de.svws_nrw.service.lehrer.stammdaten;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * Der Request zum partiellen Aktualisieren der Stammdaten einer Lehrkraft, wenn mehrere Lehrkräfte gemeinsam aktualisiert
 * werden. Anders als beim {@link LehrerStammdatenPatchRequest} wird die ID daher aus dem Request gelesen und nicht ignoriert.
 * Das Kürzel Statistik identifiziert eine einzelne Lehrkraft und wird daher beim gemeinsamen Aktualisieren ignoriert.
 */
@JsonIgnoreProperties({ "leitungsfunktionen", "kuerzelStatistik" })
public class LehrerStammdatenBatchPatchRequest extends LehrerStammdatenPatchRequest {

	/** Die ID des Lehrers. */
	@Schema(description = "Die ID des Lehrers.", example = "4711")
	@NotNull
	public Long id;

}
