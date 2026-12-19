package de.svws_nrw.core.data.uv.schueler;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;

/** Vollständige Zielzuordnung eines Schülers für die UV-Synchronisierung. */
@TranspilerDTO
@Schema(description = "Die im Importassistenten bestätigte Zielzuordnung eines Schülers.")
public class UvSchuelerSyncZielzuordnung {

	/** Die ID des UV-Planungsabschnitts. */
	@Positive
	public long idPlanungsabschnitt = -1;

	/** Die ID des Schülers. */
	@Positive
	public long idSchueler = -1;

	/** Die ID des Zieljahrgangs. */
	@Positive
	public long idJahrgang = -1;

	/** ID einer vorhandenen Klasse oder negative Referenz auf eine neue Klasse. Null entfernt die Klassenzuordnung. */
	public Long idKlasse = null;

}
