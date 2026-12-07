package de.svws_nrw.service.schueler.abitur;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Request-DTO für die Belegung eines Faches in einem Halbjahr der Oberstufe. Unbekannte Attribute werden abgelehnt.
 */
public final class SchuelerAbiturFachHalbjahrRequest {

	/** Das Kürzel des Halbjahres (EF.1 bis Q2.2), am Weiterbildungskolleg für das erste bis sechste Semester. */
	@Schema(description = "das Kürzel des Halbjahres (EF.1 bis Q2.2), am Weiterbildungskolleg für das erste bis sechste Semester", example = "Q1.1")
	@NotNull
	@Pattern(regexp = "(EF|Q1|Q2)\\.[12]")
	public String halbjahr;

	/** Die Art der Belegung (M: mündlich, S: schriftlich). */
	@Schema(description = "die Art der Belegung (M: mündlich, S: schriftlich)", example = "S")
	@NotNull
	@Pattern(regexp = "[MS]")
	public String belegungsart;

	/** Die Notenpunkte von 00 bis 15 oder AT (Attest). */
	@Schema(description = "die Notenpunkte von 00 bis 15 oder AT (Attest)", example = "11")
	@Pattern(regexp = "0?[0-9]|1[0-5]|AT")
	public String notenpunkte;

	/** Die Wochenstunden (nur Qualifikationsphase). */
	@Schema(description = "die Wochenstunden (nur Qualifikationsphase)", example = "5")
	@Min(0)
	@Max(40)
	public Integer wochenstunden;

	/** Die Markierung für Block I (+: gewertet, -: nicht gewertet, /: nicht auf dem Zeugnis; nur Qualifikationsphase). */
	@Schema(description = "die Markierung für Block I (+: gewertet, -: nicht gewertet, /: nicht auf dem Zeugnis; nur Qualifikationsphase)", example = "+")
	@Pattern(regexp = "[+\\-/]")
	public String markierung;

}
