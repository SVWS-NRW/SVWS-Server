package de.svws_nrw.service.schueler.sprachpruefung;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;

import de.svws_nrw.validation.constraints.NotBlankIfPresent;
import de.svws_nrw.validation.constraints.ValidDateFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Create-Request-DTO für das Anlegen einer Sprachprüfung eines Schülers. Der Schüler ergibt sich aus dem Pfad des Endpunktes,
 * die ID wird beim Anlegen vergeben. Die Prüfung gegen die Kataloge des Schuljahres übernimmt der Service. Nicht übergebene
 * Wahrheitswerte werden als false angelegt, ein explizites null wird bei der Deserialisierung abgelehnt.
 */
public final class SchuelerSprachpruefungCreateRequest {

	/** Das Sprachkürzel der geprüften Sprache. */
	@Schema(description = "Das Sprachkürzel der geprüften Sprache", example = "IM")
	@NotBlank
	@Size(max = SchuelerSprachpruefungValidator.MAX_LAENGE_SPRACHE)
	public String sprache;

	/** Der ASD-Jahrgang, in dem die Sprachprüfung abgelegt wurde. */
	@Schema(description = "Der ASD-Jahrgang, in dem die Sprachprüfung abgelegt wurde", example = "09")
	public String jahrgang;

	/** Die ID des Anspruchsniveaus der Sprachprüfung. */
	@Schema(description = "Die ID des Anspruchsniveaus der Sprachprüfung", example = "2")
	public Integer anspruchsniveauId;

	/** Das Datum der Sprachprüfung. */
	@Schema(description = "Das Datum der Sprachprüfung", example = "2025-06-15")
	@NotBlankIfPresent
	@ValidDateFormat
	public String pruefungsdatum;

	/** Gibt an, ob es sich um eine Prüfung in der Herkunftssprache handelt. */
	@Schema(description = "Gibt an, ob es sich um eine Prüfung in der Herkunftssprache handelt", example = "true")
	@JsonSetter(nulls = Nulls.FAIL)
	public Boolean istHSUPruefung;

	/** Gibt an, ob es sich um eine Sprachfeststellungsprüfung handelt. */
	@Schema(description = "Gibt an, ob es sich um eine Sprachfeststellungsprüfung handelt", example = "false")
	@JsonSetter(nulls = Nulls.FAIL)
	public Boolean istFeststellungspruefung;

	/** Gibt an, ob die Sprachprüfung an die Stelle der ersten Pflichtfremdsprache treten kann. */
	@Schema(description = "Gibt an, ob die Sprachprüfung an die Stelle der ersten Pflichtfremdsprache treten kann", example = "false")
	@JsonSetter(nulls = Nulls.FAIL)
	public Boolean kannErstePflichtfremdspracheErsetzen;

	/** Gibt an, ob die Sprachprüfung an die Stelle der zweiten Pflichtfremdsprache treten kann. */
	@Schema(description = "Gibt an, ob die Sprachprüfung an die Stelle der zweiten Pflichtfremdsprache treten kann", example = "false")
	@JsonSetter(nulls = Nulls.FAIL)
	public Boolean kannZweitePflichtfremdspracheErsetzen;

	/** Gibt an, ob die Sprachprüfung an die Stelle einer Wahlpflichtfremdsprache treten kann. */
	@Schema(description = "Gibt an, ob die Sprachprüfung an die Stelle einer Wahlpflichtfremdsprache treten kann", example = "false")
	@JsonSetter(nulls = Nulls.FAIL)
	public Boolean kannWahlpflichtfremdspracheErsetzen;

	/** Gibt an, ob die Sprachprüfung die Belegung als fortgeführte Fremdsprache in der Oberstufe erlaubt. */
	@Schema(description = "Gibt an, ob die Sprachprüfung die Belegung als fortgeführte Fremdsprache in der Oberstufe erlaubt", example = "false")
	@JsonSetter(nulls = Nulls.FAIL)
	public Boolean kannBelegungAlsFortgefuehrteSpracheErlauben;

	/** Der Schlüssel des Sprachreferenzniveaus der Sprachprüfung. */
	@Schema(description = "Der Schlüssel des Sprachreferenzniveaus der Sprachprüfung", example = "B1")
	public String referenzniveau;

	/** Die Note der Sprachprüfung. */
	@Schema(description = "Die Note der Sprachprüfung", example = "2")
	@Min(SchuelerSprachpruefungValidator.MIN_NOTE)
	@Max(SchuelerSprachpruefungValidator.MAX_NOTE)
	public Integer note;

	/** Die Bezeichnung der Sprache auf dem Zeugnis. */
	@Schema(description = "Die Bezeichnung der Sprache auf dem Zeugnis", example = "Italienisch")
	@Size(max = SchuelerSprachpruefungValidator.MAX_LAENGE_ZEUGNISBEZEICHNUNG)
	public String zeugnisbezeichnung;

}
