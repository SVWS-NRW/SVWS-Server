package de.svws_nrw.core.data.schueler;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Die gespeicherten Abiturdaten eines Schülers zu einem Fach.
 */
@XmlRootElement
@Schema(description = "Die gespeicherten Abiturdaten eines Schülers zu einem Fach.")
@TranspilerDTO
public class SchuelerAbiturFach {

	/** Die ID des Faches. */
	@Schema(description = "die ID des Faches", example = "17")
	public long idFach = -1L;

	/** Die Nummer des Abiturfaches oder null, wenn das Fach kein Prüfungsfach ist. */
	@Schema(description = "die Nummer des Abiturfaches oder null, wenn das Fach kein Prüfungsfach ist", example = "1")
	public Integer abiturFach;

	/** Das Kürzel der allgemeinen Kursart. */
	@Schema(description = "das Kürzel der allgemeinen Kursart", example = "LK")
	public String kursart;

	/** Die ID des zuletzt belegten Kurses. */
	@Schema(description = "die ID des zuletzt belegten Kurses", example = "4711")
	public Long idKurs;

	/** Die ID des letzten Fachlehrers bzw. des Prüfers. */
	@Schema(description = "die ID des letzten Fachlehrers bzw. des Prüfers", example = "42")
	public Long idFachlehrer;

	/** Die Notenpunkte der in diesem Fach eingebrachten Facharbeit (nur Berufliches Gymnasium). */
	@Schema(description = "die Notenpunkte der in diesem Fach eingebrachten Facharbeit (nur Berufliches Gymnasium)", example = "11")
	public Integer facharbeitNotenpunkte;

	/** Gibt an, ob die Facharbeit in die Berechnung eingeht (nur Berufliches Gymnasium). */
	@Schema(description = "gibt an, ob die Facharbeit in die Berechnung eingeht (nur Berufliches Gymnasium)", example = "false")
	public Boolean facharbeitFuerBerechnung;

	/** Block I: die Punktsumme des Faches. */
	@Schema(description = "Block I: die Punktsumme des Faches", example = "52")
	public Integer block1PunktSumme;

	/** Block I: der Notenpunktdurchschnitt des Faches. */
	@Schema(description = "Block I: der Notenpunktdurchschnitt des Faches", example = "10.5")
	public Double block1NotenpunkteDurchschnitt;

	/** Block II: die Notenpunkte der Abiturprüfung. */
	@Schema(description = "Block II: die Notenpunkte der Abiturprüfung", example = "11")
	public Integer block2Notenpunkte;

	/** Block II: die gewichteten Punkte ohne eine zusätzliche mündliche Prüfung. */
	@Schema(description = "Block II: die gewichteten Punkte ohne eine zusätzliche mündliche Prüfung", example = "55")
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
	public Integer block2MuendlichePruefungReihenfolge;

	/** Block II: die Notenpunkte der zusätzlichen mündlichen Prüfung. */
	@Schema(description = "Block II: die Notenpunkte der zusätzlichen mündlichen Prüfung", example = "12")
	public Integer block2MuendlichePruefungNotenpunkte;

	/** Block II: die gewichteten Punkte einschließlich einer zusätzlichen mündlichen Prüfung. */
	@Schema(description = "Block II: die gewichteten Punkte einschließlich einer zusätzlichen mündlichen Prüfung", example = "57")
	public Integer block2Punkte;

	/** Die belegten Halbjahre des Faches. */
	@Schema(description = "die belegten Halbjahre des Faches")
	public @NotNull List<SchuelerAbiturFachHalbjahr> halbjahre = new ArrayList<>();

	/**
	 * Leerer Standardkonstruktor.
	 */
	public SchuelerAbiturFach() {
		// leer
	}

}
