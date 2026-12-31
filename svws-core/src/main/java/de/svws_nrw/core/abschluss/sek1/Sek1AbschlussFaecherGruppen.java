package de.svws_nrw.core.abschluss.sek1;

import java.util.List;

import de.svws_nrw.core.data.abschluss.AbschlussFach;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse enthält die beiden Fächergruppen für die Abschlussberechnung in der Sekundarstufe I.
 * Welche Fächer zur Fächergruppe 1 gehören, hängt von dem geprüften Abschluss ab.
 */
public class Sek1AbschlussFaecherGruppen {

	/** Fächergruppe 1 */
	public final @NotNull Sek1AbschlussFaecherGruppe fg1;

	/** Fächergruppe 2 - die übrigen Fächer */
	public final @NotNull Sek1AbschlussFaecherGruppe fg2;


	/**
	 * Erzeugt die beiden Fächergruppen.
	 *
	 * @param faecher       die Abschlussfächer
	 * @param kuerzelFG1    die Kürzel der Fächer der Fächergruppe 1, alle anderen Fächer gehören zur Fächergruppe 2
	 */
	public Sek1AbschlussFaecherGruppen(final @NotNull List<AbschlussFach> faecher, final @NotNull List<String> kuerzelFG1) {
		this.fg1 = new Sek1AbschlussFaecherGruppe(faecher, kuerzelFG1, null);
		this.fg2 = new Sek1AbschlussFaecherGruppe(faecher, null, kuerzelFG1);
	}

}
