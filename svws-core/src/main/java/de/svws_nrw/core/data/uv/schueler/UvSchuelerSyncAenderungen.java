package de.svws_nrw.core.data.uv.schueler;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Die vom Assistenten bestätigten Änderungen mit vollständigen Zielzuordnungen.
 * Der Server liest die Änderungen als Patch-Requests mit {@code JsonNullable} ein.
 */
@TranspilerDTO
@Schema(description = "Die bestätigten Änderungen für die UV-Schülersynchronisierung.")
public class UvSchuelerSyncAenderungen {

	/** Die neu anzulegenden Schülerzuordnungen. */
	@Valid
	public @NotNull List<@NotNull UvSchuelerSyncZielzuordnung> anlagen = new ArrayList<>();

	/** Die vollständigen Zielwerte der zu aktualisierenden Schülerzuordnungen im Assistenten. */
	@Valid
	public @NotNull List<@NotNull UvSchuelerSyncZielzuordnung> aenderungen = new ArrayList<>();

	/** Die IDs der aus dem UV-Plan zu entfernenden Schüler. */
	public @NotNull List<@NotNull @Positive Long> idsZuEntfernen = new ArrayList<>();

	/** Neue Klassen, auf die sich die Zielzuordnungen beziehen. */
	@Valid
	public @NotNull List<@NotNull UvSchuelerSyncKlassenanlage> neueKlassen = new ArrayList<>();

}
