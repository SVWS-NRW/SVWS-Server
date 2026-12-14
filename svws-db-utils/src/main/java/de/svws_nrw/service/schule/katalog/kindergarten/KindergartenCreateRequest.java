package de.svws_nrw.service.schule.katalog.kindergarten;

import de.svws_nrw.validation.constraints.NoLeadingOrTrailingWhitespaces;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Die Daten zum Anlegen eines neuen Kindergartens.
 */
public class KindergartenCreateRequest {

	/** Die maximale Länge der Bezeichnung. */
	static final int BEZEICHNUNG_MAX_LENGTH = 100;

	/** Die maximale Länge der Bemerkung. */
	static final int BEMERKUNG_MAX_LENGTH = 50;

	/** Die maximale Länge der Telefonnummer. */
	static final int TEL_MAX_LENGTH = 20;

	/** Die maximale Länge der E-Mail-Adresse. */
	static final int EMAIL_MAX_LENGTH = 40;

	/** Die maximale Länge des Straßennamens. */
	static final int STRASSENNAME_MAX_LENGTH = 55;

	/** Die maximale Länge der Hausnummer. */
	static final int HAUSNR_MAX_LENGTH = 10;

	/** Die maximale Länge des Hausnummerzusatzes. */
	static final int HAUSNR_ZUSATZ_MAX_LENGTH = 30;

	/** Die maximale Länge der PLZ. */
	static final int PLZ_MAX_LENGTH = 10;

	/** Die maximale Länge des Ortes. */
	static final int ORT_MAX_LENGTH = 30;

	/** Die Bezeichnung des Kindergartens. */
	@Schema(description = "Die Bezeichnung des Kindergartens", example = "Kita Sonnenschein")
	@NotBlank
	@Size(max = BEZEICHNUNG_MAX_LENGTH)
	@NoLeadingOrTrailingWhitespaces
	public String bezeichnung;

	/** Die Bemerkung zum Kindergarten. */
	@Schema(description = "Die Bemerkung zum Kindergarten", example = "Ist geschlossen")
	@Size(max = BEMERKUNG_MAX_LENGTH)
	public String bemerkung;

	/** Die Telefonnummer des Kindergartens. */
	@Schema(description = "Die Telefonnummer des Kindergartens", example = "00007-4711")
	@Size(max = TEL_MAX_LENGTH)
	public String tel;

	/** Die E-Mail-Adresse des Kindergartens. */
	@Schema(description = "Die E-Mail-Adresse des Kindergartens", example = "kita@sonnenschein.de")
	@Size(max = EMAIL_MAX_LENGTH)
	public String email;

	/** Der Straßenname des Kindergartens. */
	@Schema(description = "Der Straßenname des Kindergartens", example = "Musterweg")
	@Size(max = STRASSENNAME_MAX_LENGTH)
	public String strassenname;

	/** Die Hausnummer des Kindergartens. */
	@Schema(description = "Die Hausnummer des Kindergartens", example = "12")
	@Size(max = HAUSNR_MAX_LENGTH)
	public String hausNr;

	/** Der Hausnummerzusatz des Kindergartens. */
	@Schema(description = "Der Hausnummerzusatz des Kindergartens", example = "a-d")
	@Size(max = HAUSNR_ZUSATZ_MAX_LENGTH)
	public String hausNrZusatz;

	/** Die PLZ des Kindergartens. */
	@Schema(description = "Die PLZ des Kindergartens", example = "42287")
	@Size(max = PLZ_MAX_LENGTH)
	public String plz;

	/** Der Ort des Kindergartens. */
	@Schema(description = "Der Ort des Kindergartens", example = "Düsseldorf")
	@Size(max = ORT_MAX_LENGTH)
	public String ort;

	/** Gibt die Position in der Sortierreihenfolge für die Katalog-Einträge an. */
	@Schema(description = "Gibt die Position in der Sortierreihenfolge für die Katalog-Einträge an", example = "1")
	public Integer sortierung;

	/** Gibt an, ob der Eintrag in der Anwendung sichtbar sein soll oder nicht. Standard, wenn nicht angegeben: true. */
	@Schema(description = "Gibt an, ob der Eintrag in der Anwendung sichtbar sein soll oder nicht. Standard, wenn nicht angegeben: true.",
			example = "true")
	@NotNull
	public Boolean istSichtbar = true;

}
