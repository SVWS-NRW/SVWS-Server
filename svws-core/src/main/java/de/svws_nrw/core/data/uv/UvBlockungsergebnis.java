package de.svws_nrw.core.data.uv;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Diese Klasse wird bei der Kommunikation über die Open-API-Schnittstelle verwendet.
 * Sie liefert ein vollständiges Ergebnis einer Blockung der Unterrichtsverteilung.
 */
@XmlRootElement
@Schema(description = "ein vollständiges Ergebnis einer Blockung der Unterrichtsverteilung.")
@TranspilerDTO
public class UvBlockungsergebnis {

	/** Die ID des Ergebnisses; -1, solange es nicht persistiert ist. */
	@Schema(description = "die ID des Ergebnisses; -1, solange es nicht persistiert ist", example = "-1")
	public long id = -1;

	/** Die ID der Stundenplankonfiguration, zu der das Ergebnis gehört. */
	@Schema(description = "die ID der Stundenplankonfiguration, zu der das Ergebnis gehört", example = "9001")
	public long idStundenplanKonfiguration = -1;

	/** Der Name des Ergebnisses. */
	@Schema(description = "der Name des Ergebnisses", example = "Blockung 1")
	public @NotNull String name = "Blockung";

	/** Die Bewertung des Ergebnisses. */
	@Schema(description = "die Bewertung des Ergebnisses")
	public @NotNull UvBlockungsergebnisBewertung bewertung = new UvBlockungsergebnisBewertung();

	/** Die Lehrerzuordnungen des Ergebnisses. */
	@ArraySchema(schema = @Schema(implementation = UvLerngruppenLehrer.class, description = "die Lehrerzuordnungen des Ergebnisses"))
	public @NotNull List<UvLerngruppenLehrer> lerngruppenLehrer = new ArrayList<>();

	/** Die Klassenleitungen des Ergebnisses. */
	@ArraySchema(schema = @Schema(implementation = UvKlassenLehrer.class, description = "die Klassenleitungen des Ergebnisses"))
	public @NotNull List<UvKlassenLehrer> klassenLehrer = new ArrayList<>();

	/**
	 * Leerer Standardkonstruktor.
	 */
	public UvBlockungsergebnis() {
		// leer
	}

}
