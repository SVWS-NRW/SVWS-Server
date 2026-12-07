package de.svws_nrw.service.schueler.sprachenfolge;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Create-Request-DTO für das Anlegen einer Sprachbelegung in der Sprachenfolge eines Schülers. Der Schüler ergibt sich aus dem Pfad
 * des Endpunktes, die ID wird beim Anlegen vergeben. Die Prüfung gegen die Kataloge des Schuljahres übernimmt der Service.
 * Nicht übergebene Wahrheitswerte werden als false angelegt, ein explizites null wird bei der Deserialisierung abgelehnt.
 */
public final class SchuelerSprachenfolgeCreateRequest {

	/** Das Sprachkürzel des belegten Faches. */
	@Schema(description = "Das Sprachkürzel des belegten Faches", example = "E")
	@NotBlank
	@Size(max = SchuelerSprachenfolgeValidator.MAX_LAENGE_SPRACHE)
	public String sprache;

	/** Für WbK: Gibt an, ob die Sprachbelegung einer zweiten Fremdsprache durch Nachweis erfolgt. */
	@Schema(description = "Für WbK: Gibt an, ob die Sprachbelegung einer zweiten Fremdsprache durch Nachweis erfolgt", example = "false")
	@JsonSetter(nulls = Nulls.FAIL)
	public Boolean istNachweis;

	/** Gibt an, an welcher Stelle in der Sprachenfolge die Sprache begonnen wurde. */
	@Schema(description = "Gibt an, an welcher Stelle in der Sprachenfolge die Sprache begonnen wurde", example = "1")
	@Min(SchuelerSprachenfolgeValidator.MIN_REIHENFOLGE)
	@Max(SchuelerSprachenfolgeValidator.MAX_REIHENFOLGE)
	public Integer reihenfolge;

	/** Der ASD-Jahrgang, in dem die Sprache zum ersten Mal belegt wurde. */
	@Schema(description = "Der ASD-Jahrgang, in dem die Sprache zum ersten Mal belegt wurde", example = "05")
	public String belegungVonJahrgang;

	/** Der Abschnitt des Jahrgangs, in dem die Sprache zum ersten Mal belegt wurde. */
	@Schema(description = "Der Abschnitt des Jahrgangs, in dem die Sprache zum ersten Mal belegt wurde", example = "1")
	public Integer belegungVonAbschnitt;

	/** Der ASD-Jahrgang, in dem die Belegung der Sprache beendet wurde. */
	@Schema(description = "Der ASD-Jahrgang, in dem die Belegung der Sprache beendet wurde", example = "10")
	public String belegungBisJahrgang;

	/** Der Abschnitt des Jahrgangs, in dem die Belegung der Sprache beendet wurde. */
	@Schema(description = "Der Abschnitt des Jahrgangs, in dem die Belegung der Sprache beendet wurde", example = "2")
	public Integer belegungBisAbschnitt;

	/** Der Schlüssel des Referenzniveaus, welches bisher erreicht wurde. */
	@Schema(description = "Der Schlüssel des Referenzniveaus, welches bisher erreicht wurde", example = "B1")
	public String referenzniveau;

	/** Gibt an, ob das kleine Latinum erreicht wurde. */
	@Schema(description = "Gibt an, ob das kleine Latinum erreicht wurde", example = "false")
	@JsonSetter(nulls = Nulls.FAIL)
	public Boolean hatKleinesLatinum;

	/** Gibt an, ob das Latinum erreicht wurde. */
	@Schema(description = "Gibt an, ob das Latinum erreicht wurde", example = "false")
	@JsonSetter(nulls = Nulls.FAIL)
	public Boolean hatLatinum;

	/** Gibt an, ob das Graecum erreicht wurde. */
	@Schema(description = "Gibt an, ob das Graecum erreicht wurde", example = "false")
	@JsonSetter(nulls = Nulls.FAIL)
	public Boolean hatGraecum;

	/** Gibt an, ob das Hebraicum erreicht wurde. */
	@Schema(description = "Gibt an, ob das Hebraicum erreicht wurde", example = "false")
	@JsonSetter(nulls = Nulls.FAIL)
	public Boolean hatHebraicum;

}
