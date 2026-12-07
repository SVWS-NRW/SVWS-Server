package de.svws_nrw.core.data.schueler;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Die Belegung eines Faches in einem Halbjahr der Oberstufe in den Abiturdaten eines Schülers.
 */
@XmlRootElement
@Schema(description = "Die Belegung eines Faches in einem Halbjahr der Oberstufe in den Abiturdaten eines Schülers.")
@TranspilerDTO
public class SchuelerAbiturFachHalbjahr {

	/** Das Kürzel des Halbjahres (EF.1 bis Q2.2), am Weiterbildungskolleg für das erste bis sechste Semester. */
	@Schema(description = "das Kürzel des Halbjahres (EF.1 bis Q2.2), am Weiterbildungskolleg für das erste bis sechste Semester", example = "Q1.1")
	public String halbjahr;

	/** Die Art der Belegung (M: mündlich, S: schriftlich). */
	@Schema(description = "die Art der Belegung (M: mündlich, S: schriftlich)", example = "S")
	public String belegungsart;

	/** Die Notenpunkte von 00 bis 15 oder AT (Attest). */
	@Schema(description = "die Notenpunkte von 00 bis 15 oder AT (Attest)", example = "11")
	public String notenpunkte;

	/** Die Wochenstunden (nur Qualifikationsphase). */
	@Schema(description = "die Wochenstunden (nur Qualifikationsphase)", example = "5")
	public Integer wochenstunden;

	/** Die Markierung für Block I (+: gewertet, -: nicht gewertet, /: nicht auf dem Zeugnis; nur Qualifikationsphase). */
	@Schema(description = "die Markierung für Block I (+: gewertet, -: nicht gewertet, /: nicht auf dem Zeugnis; nur Qualifikationsphase)", example = "+")
	public String markierung;

	/**
	 * Leerer Standardkonstruktor.
	 */
	public SchuelerAbiturFachHalbjahr() {
		// leer
	}

}
