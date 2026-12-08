package de.svws_nrw.service.schueler.telefon;

import org.openapitools.jackson.nullable.JsonNullable;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Patch-Request-DTO für einen Telefoneintrag eines Schülers. Alle Felder sind als {@link JsonNullable} deklariert, um zwischen
 * "nicht gesetzt" (undefined) und "explizit gesetzt" unterscheiden zu können. Nur gesetzte Felder werden angewendet.
 * Die ID und die ID des Schülers sind nicht patchbar und werden wie alle unbekannten Attribute abgelehnt.
 */
public final class SchuelerTelefonPatchRequest {

	private static final int MAX_LAENGE_TELEFONNUMMER = 20;

	private static final int MAX_LAENGE_BEMERKUNG = 50;

	/** Die ID der Telefonart des Telefoneintrags. */
	@Schema(description = "die ID der Telefonart des Telefoneintrags", example = "1")
	public JsonNullable<@NotNull Long> idTelefonArt = JsonNullable.undefined();

	/** Die Telefonnummer. */
	@Schema(description = "die Telefonnummer", example = "01234-637631")
	public JsonNullable<@NotBlank @Size(max = MAX_LAENGE_TELEFONNUMMER) String> telefonnummer = JsonNullable.undefined();

	/** Die Bemerkung zum Telefoneintrag. */
	@Schema(description = "die Bemerkung zum Telefoneintrag", example = "Ist noch aktiv")
	public JsonNullable<@Size(max = MAX_LAENGE_BEMERKUNG) String> bemerkung = JsonNullable.undefined();

	/** Die Position in der Sortierreihenfolge der Telefoneinträge. */
	@Schema(description = "die Position in der Sortierreihenfolge der Telefoneinträge", example = "1")
	public JsonNullable<@NotNull Integer> sortierung = JsonNullable.undefined();

	/** Gibt an, ob der Telefoneintrag gesperrt ist. */
	@Schema(description = "gibt an, ob der Telefoneintrag gesperrt ist", example = "false")
	public JsonNullable<@NotNull Boolean> istGesperrt = JsonNullable.undefined();

}
