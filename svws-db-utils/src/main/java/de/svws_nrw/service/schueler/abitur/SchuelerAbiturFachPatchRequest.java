package de.svws_nrw.service.schueler.abitur;

import java.util.List;

import org.openapitools.jackson.nullable.JsonNullable;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Patch-Request-DTO für die Abiturdaten zu einem Fach. Nur gesetzte Attribute werden geändert, unbekannte abgelehnt. Die Halbjahre
 * werden gemeinsam ersetzt.
 */
public final class SchuelerAbiturFachPatchRequest {

	/** Die Nummer des Abiturfaches oder null, wenn das Fach kein Prüfungsfach ist. */
	@Schema(description = "die Nummer des Abiturfaches oder null, wenn das Fach kein Prüfungsfach ist", example = "1")
	public JsonNullable<@Min(1) @Max(8) Integer> abiturFach = JsonNullable.undefined();

	/** Das Kürzel der allgemeinen Kursart. */
	@Schema(description = "das Kürzel der allgemeinen Kursart", example = "LK")
	public JsonNullable<@NotNull @Pattern(regexp = "LK|GK|ZK|PJK|VTF") String> kursart = JsonNullable.undefined();

	/** Die ID des zuletzt belegten Kurses. */
	@Schema(description = "die ID des zuletzt belegten Kurses", example = "4711")
	public JsonNullable<Long> idKurs = JsonNullable.undefined();

	/** Die ID des letzten Fachlehrers bzw. des Prüfers. */
	@Schema(description = "die ID des letzten Fachlehrers bzw. des Prüfers", example = "42")
	public JsonNullable<Long> idFachlehrer = JsonNullable.undefined();

	/** Die Notenpunkte der in diesem Fach eingebrachten Facharbeit (nur Berufliches Gymnasium). */
	@Schema(description = "die Notenpunkte der in diesem Fach eingebrachten Facharbeit (nur Berufliches Gymnasium)", example = "11")
	public JsonNullable<@Min(0) @Max(15) Integer> facharbeitNotenpunkte = JsonNullable.undefined();

	/** Gibt an, ob die Facharbeit in die Berechnung eingeht (nur Berufliches Gymnasium). */
	@Schema(description = "gibt an, ob die Facharbeit in die Berechnung eingeht (nur Berufliches Gymnasium)", example = "false")
	public JsonNullable<Boolean> facharbeitFuerBerechnung = JsonNullable.undefined();

	/** Block I: die Punktsumme des Faches. */
	@Schema(description = "Block I: die Punktsumme des Faches", example = "52")
	public JsonNullable<@Min(0) @Max(120) Integer> block1PunktSumme = JsonNullable.undefined();

	/** Block I: der Notenpunktdurchschnitt des Faches. */
	@Schema(description = "Block I: der Notenpunktdurchschnitt des Faches", example = "10.5")
	public JsonNullable<@DecimalMin("0") @DecimalMax("15") Double> block1NotenpunkteDurchschnitt = JsonNullable.undefined();

	/** Block II: die Notenpunkte der Abiturprüfung. */
	@Schema(description = "Block II: die Notenpunkte der Abiturprüfung", example = "11")
	public JsonNullable<@Min(0) @Max(15) Integer> block2Notenpunkte = JsonNullable.undefined();

	/** Block II: die gewichteten Punkte ohne eine zusätzliche mündliche Prüfung. */
	@Schema(description = "Block II: die gewichteten Punkte ohne eine zusätzliche mündliche Prüfung", example = "55")
	public JsonNullable<@Min(0) @Max(195) Integer> block2PunkteZwischenstand = JsonNullable.undefined();

	/** Block II: gibt an, ob eine mündliche Abweichungsprüfung nötig ist. */
	@Schema(description = "Block II: gibt an, ob eine mündliche Abweichungsprüfung nötig ist", example = "false")
	public JsonNullable<Boolean> block2MuendlichePruefungAbweichung = JsonNullable.undefined();

	/** Block II: gibt an, ob eine mündliche Bestehensprüfung nötig ist. */
	@Schema(description = "Block II: gibt an, ob eine mündliche Bestehensprüfung nötig ist", example = "false")
	public JsonNullable<Boolean> block2MuendlichePruefungBestehen = JsonNullable.undefined();

	/** Block II: gibt an, ob eine freiwillige mündliche Prüfung stattfindet. */
	@Schema(description = "Block II: gibt an, ob eine freiwillige mündliche Prüfung stattfindet", example = "true")
	public JsonNullable<Boolean> block2MuendlichePruefungFreiwillig = JsonNullable.undefined();

	/** Block II: die Reihenfolge der zusätzlichen mündlichen Prüfungen. */
	@Schema(description = "Block II: die Reihenfolge der zusätzlichen mündlichen Prüfungen", example = "1")
	public JsonNullable<@Min(1) @Max(8) Integer> block2MuendlichePruefungReihenfolge = JsonNullable.undefined();

	/** Block II: die Notenpunkte der zusätzlichen mündlichen Prüfung. */
	@Schema(description = "Block II: die Notenpunkte der zusätzlichen mündlichen Prüfung", example = "12")
	public JsonNullable<@Min(0) @Max(15) Integer> block2MuendlichePruefungNotenpunkte = JsonNullable.undefined();

	/** Block II: die gewichteten Punkte einschließlich einer zusätzlichen mündlichen Prüfung. */
	@Schema(description = "Block II: die gewichteten Punkte einschließlich einer zusätzlichen mündlichen Prüfung", example = "57")
	public JsonNullable<@Min(0) @Max(195) Integer> block2Punkte = JsonNullable.undefined();

	/** Die belegten Halbjahre des Faches. */
	@Schema(description = "die belegten Halbjahre des Faches")
	public JsonNullable<@NotNull List<@NotNull @Valid SchuelerAbiturFachHalbjahrRequest>> halbjahre = JsonNullable.undefined();

}
