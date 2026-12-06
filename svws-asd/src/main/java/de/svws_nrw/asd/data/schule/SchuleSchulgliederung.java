package de.svws_nrw.asd.data.schule;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Dieses Core-DTO beinhaltet die Information zu einer Schulgliederung, die an der Schule vorhanden ist.
 * Kürzel und Bezeichnung der Schulgliederung ergeben sich aus dem Historieneintrag des Core-Types Schulgliederung.
 */
@XmlRootElement
@Schema(description = "die Informationen zu einer an der Schule vorhandenen Schulgliederung.")
@TranspilerDTO
public class SchuleSchulgliederung {

	/** Die ID des Eintrags. */
	@Schema(description = "die ID des Eintrags", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
	public long id = -1;

	/** Die ID des Historieneintrags im Core-Type Schulgliederung, der für das Schuljahr der Schule gilt. */
	@Schema(description = "die ID des Historieneintrags im Core-Type Schulgliederung", example = "1001000")
	public long idSchulgliederung = -1;

	/** Gibt an, ob die Schulgliederung am Berufskolleg mit einer Doppelqualifikation abgeschlossen werden kann. */
	@Schema(description = "gibt an, ob die Schulgliederung am Berufskolleg mit einer Doppelqualifikation abgeschlossen werden kann", example = "false")
	public boolean istDoppelqualifikation = false;

	/** Die Position in der Sortierreihenfolge. */
	@Schema(description = "die Position in der Sortierreihenfolge", example = "1")
	public int sortierung = 32000;

	/** Gibt an, ob der Eintrag sichtbar ist. */
	@Schema(description = "gibt an, ob der Eintrag sichtbar ist", example = "true")
	public boolean istSichtbar = true;

	/** Gibt an, ob der Eintrag in anderen Datenbanktabellen referenziert ist oder nicht. */
	@Schema(description = "gibt an, ob der Eintrag in anderen Datenbanktabellen referenziert ist oder nicht", example = "true",
			accessMode = Schema.AccessMode.READ_ONLY)
	public boolean referenziertInAnderenTabellen = false;

}
