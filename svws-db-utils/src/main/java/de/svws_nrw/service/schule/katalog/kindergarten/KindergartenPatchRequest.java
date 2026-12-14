package de.svws_nrw.service.schule.katalog.kindergarten;

import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.validation.constraints.NoLeadingOrTrailingWhitespaces;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Die Daten zum teilweisen Ändern eines Kindergartens. Nur gesendete Felder werden geändert.
 */
public class KindergartenPatchRequest {

	/** Die Bezeichnung des Kindergartens. */
	@Schema(description = "Die Bezeichnung des Kindergartens", example = "Kita Sonnenschein")
	public JsonNullable<@NotBlank @Size(max = KindergartenCreateRequest.BEZEICHNUNG_MAX_LENGTH) @NoLeadingOrTrailingWhitespaces String> bezeichnung =
			JsonNullable.undefined();

	/** Die Bemerkung zum Kindergarten. */
	@Schema(description = "Die Bemerkung zum Kindergarten", example = "Ist geschlossen")
	public JsonNullable<@Size(max = KindergartenCreateRequest.BEMERKUNG_MAX_LENGTH) String> bemerkung = JsonNullable.undefined();

	/** Die Telefonnummer des Kindergartens. */
	@Schema(description = "Die Telefonnummer des Kindergartens", example = "00007-4711")
	public JsonNullable<@Size(max = KindergartenCreateRequest.TEL_MAX_LENGTH) String> tel = JsonNullable.undefined();

	/** Die E-Mail-Adresse des Kindergartens. */
	@Schema(description = "Die E-Mail-Adresse des Kindergartens", example = "kita@sonnenschein.de")
	public JsonNullable<@Size(max = KindergartenCreateRequest.EMAIL_MAX_LENGTH) String> email = JsonNullable.undefined();

	/** Der Straßenname des Kindergartens. */
	@Schema(description = "Der Straßenname des Kindergartens", example = "Musterweg")
	public JsonNullable<@Size(max = KindergartenCreateRequest.STRASSENNAME_MAX_LENGTH) String> strassenname = JsonNullable.undefined();

	/** Die Hausnummer des Kindergartens. */
	@Schema(description = "Die Hausnummer des Kindergartens", example = "12")
	public JsonNullable<@Size(max = KindergartenCreateRequest.HAUSNR_MAX_LENGTH) String> hausNr = JsonNullable.undefined();

	/** Der Hausnummerzusatz des Kindergartens. */
	@Schema(description = "Der Hausnummerzusatz des Kindergartens", example = "a-d")
	public JsonNullable<@Size(max = KindergartenCreateRequest.HAUSNR_ZUSATZ_MAX_LENGTH) String> hausNrZusatz = JsonNullable.undefined();

	/** Die PLZ des Kindergartens. */
	@Schema(description = "Die PLZ des Kindergartens", example = "42287")
	public JsonNullable<@Size(max = KindergartenCreateRequest.PLZ_MAX_LENGTH) String> plz = JsonNullable.undefined();

	/** Der Ort des Kindergartens. */
	@Schema(description = "Der Ort des Kindergartens", example = "Düsseldorf")
	public JsonNullable<@Size(max = KindergartenCreateRequest.ORT_MAX_LENGTH) String> ort = JsonNullable.undefined();

	/** Gibt die Position in der Sortierreihenfolge für die Katalog-Einträge an. */
	@Schema(description = "Gibt die Position in der Sortierreihenfolge für die Katalog-Einträge an", example = "1")
	public JsonNullable<@NotNull Integer> sortierung = JsonNullable.undefined();

	/** Gibt an, ob der Eintrag in der Anwendung sichtbar sein soll oder nicht. */
	@Schema(description = "Gibt an, ob der Eintrag in der Anwendung sichtbar sein soll oder nicht", example = "true")
	public JsonNullable<@NotNull Boolean> istSichtbar = JsonNullable.undefined();

}
