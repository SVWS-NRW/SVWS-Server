package de.svws_nrw.service.schueler.abitur;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Put-Request-DTO für die Abiturdaten zu einem Fach. Unbekannte Attribute werden abgelehnt.
 */
public final class SchuelerAbiturFachPutRequest {

	/** Die ID des Faches. */
	@Schema(description = "die ID des Faches", example = "17")
	@NotNull
	public Long idFach;

	/** Die Nummer des Abiturfaches oder null, wenn das Fach kein Prüfungsfach ist. */
	@Schema(description = "die Nummer des Abiturfaches oder null, wenn das Fach kein Prüfungsfach ist", example = "1")
	@Min(1)
	@Max(8)
	public Integer abiturFach;

	/** Das Kürzel der allgemeinen Kursart. */
	@Schema(description = "das Kürzel der allgemeinen Kursart", example = "LK")
	@NotNull
	@Pattern(regexp = "LK|GK|ZK|PJK|VTF")
	public String kursart;

	/** Die ID des zuletzt belegten Kurses. */
	@Schema(description = "die ID des zuletzt belegten Kurses", example = "4711")
	public Long idKurs;

	/** Die ID des letzten Fachlehrers bzw. des Prüfers. */
	@Schema(description = "die ID des letzten Fachlehrers bzw. des Prüfers", example = "42")
	public Long idFachlehrer;

	/** Die Notenpunkte der in diesem Fach eingebrachten Facharbeit (nur Berufliches Gymnasium). */
	@Schema(description = "die Notenpunkte der in diesem Fach eingebrachten Facharbeit (nur Berufliches Gymnasium)", example = "11")
	@Min(0)
	@Max(15)
	public Integer facharbeitNotenpunkte;

	/** Gibt an, ob die Facharbeit in die Berechnung eingeht (nur Berufliches Gymnasium). */
	@Schema(description = "gibt an, ob die Facharbeit in die Berechnung eingeht (nur Berufliches Gymnasium)", example = "false")
	public Boolean facharbeitFuerBerechnung;

	/** Block I: die Punktsumme des Faches. */
	@Schema(description = "Block I: die Punktsumme des Faches", example = "52")
	@Min(0)
	@Max(120)
	public Integer block1PunktSumme;

	/** Block I: der Notenpunktdurchschnitt des Faches. */
	@Schema(description = "Block I: der Notenpunktdurchschnitt des Faches", example = "10.5")
	@DecimalMin("0")
	@DecimalMax("15")
	public Double block1NotenpunkteDurchschnitt;

	/** Block II: die Notenpunkte der Abiturprüfung. */
	@Schema(description = "Block II: die Notenpunkte der Abiturprüfung", example = "11")
	@Min(0)
	@Max(15)
	public Integer block2Notenpunkte;

	/** Block II: die gewichteten Punkte ohne eine zusätzliche mündliche Prüfung. */
	@Schema(description = "Block II: die gewichteten Punkte ohne eine zusätzliche mündliche Prüfung", example = "55")
	@Min(0)
	@Max(195)
	public Integer block2PunkteZwischenstand;

	/** Block II: gibt an, ob eine mündliche Abweichungsprüfung nötig ist. */
	@Schema(description = "Block II: gibt an, ob eine mündliche Abweichungsprüfung nötig ist", example = "false")
	public Boolean block2MuendlichePruefungAbweichung;

	/** Block II: gibt an, ob eine mündliche Bestehensprüfung nötig ist. */
	@Schema(description = "Block II: gibt an, ob eine mündliche Bestehensprüfung nötig ist", example = "false")
	public Boolean block2MuendlichePruefungBestehen;

	/** Block II: gibt an, ob eine freiwillige mündliche Prüfung stattfindet. */
	@Schema(description = "Block II: gibt an, ob eine freiwillige mündliche Prüfung stattfindet", example = "true")
	public Boolean block2MuendlichePruefungFreiwillig;

	/** Block II: die Reihenfolge der zusätzlichen mündlichen Prüfungen. */
	@Schema(description = "Block II: die Reihenfolge der zusätzlichen mündlichen Prüfungen", example = "1")
	@Min(1)
	@Max(8)
	public Integer block2MuendlichePruefungReihenfolge;

	/** Block II: die Notenpunkte der zusätzlichen mündlichen Prüfung. */
	@Schema(description = "Block II: die Notenpunkte der zusätzlichen mündlichen Prüfung", example = "12")
	@Min(0)
	@Max(15)
	public Integer block2MuendlichePruefungNotenpunkte;

	/** Block II: die gewichteten Punkte einschließlich einer zusätzlichen mündlichen Prüfung. */
	@Schema(description = "Block II: die gewichteten Punkte einschließlich einer zusätzlichen mündlichen Prüfung", example = "57")
	@Min(0)
	@Max(195)
	public Integer block2Punkte;

	/** Die belegten Halbjahre des Faches. */
	@Schema(description = "die belegten Halbjahre des Faches")
	@NotNull
	public List<@NotNull @Valid SchuelerAbiturFachHalbjahrRequest> halbjahre;

}
