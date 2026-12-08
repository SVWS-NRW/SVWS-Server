package de.svws_nrw.service.schueler.telefon;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Create-Request-DTO für einen Telefoneintrag eines Schülers. Die ID wird beim Anlegen vergeben, die ID des Schülers kommt
 * aus dem Pfad. Beide sind nicht Teil des Requests. Unbekannte Attribute werden abgelehnt.
 */
public final class SchuelerTelefonCreateRequest {

	private static final int MAX_LAENGE_TELEFONNUMMER = 20;

	private static final int MAX_LAENGE_BEMERKUNG = 50;

	/** Die ID der Telefonart des Telefoneintrags. */
	@Schema(description = "die ID der Telefonart des Telefoneintrags", example = "1")
	public Long idTelefonArt;

	/** Die Telefonnummer. */
	@Schema(description = "die Telefonnummer", example = "01234-637631")
	@NotBlank
	@Size(max = MAX_LAENGE_TELEFONNUMMER)
	public String telefonnummer;

	/** Die Bemerkung zum Telefoneintrag. */
	@Schema(description = "die Bemerkung zum Telefoneintrag", example = "Ist noch aktiv")
	@Size(max = MAX_LAENGE_BEMERKUNG)
	public String bemerkung;

	/** Die Position in der Sortierreihenfolge der Telefoneinträge. */
	@Schema(description = "die Position in der Sortierreihenfolge der Telefoneinträge", example = "1")
	@NotNull
	public Integer sortierung;

	/** Gibt an, ob der Telefoneintrag gesperrt ist. */
	@Schema(description = "gibt an, ob der Telefoneintrag gesperrt ist", example = "false")
	@NotNull
	public Boolean istGesperrt;

}
