package de.svws_nrw.service.schule.katalog.floskel;

import jakarta.validation.constraints.NotNull;

/**
 * Der Request zum Erstellen einer Jahrgangszuordnung einer Floskel.
 */
public class FloskelJahrgangZuordnungCreateRequest {

	/** Die ID der Floskel */
	@NotNull
	public Long idFloskel;

	/** Die ID des Jahrgangs */
	@NotNull
	public Long idJahrgang;

}
