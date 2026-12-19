package de.svws_nrw.service.uv.schueler;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.core.data.uv.schueler.UvSchuelerSyncKlassenanlage;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Die bestätigten Änderungen am Schülerbestand eines UV-Planungsabschnitts. */
@Schema(description = "Die bestätigten Änderungen für die UV-Schülersynchronisierung.")
public class UvSchuelerSyncRequest {

	/** Die neu anzulegenden Schülerzuordnungen. */
	@Valid
	public @NotNull List<@NotNull UvPlanungsabschnittSchuelerCreateRequest> anlagen = new ArrayList<>();

	/** Die zu aktualisierenden Schülerzuordnungen. */
	@Valid
	public @NotNull List<@NotNull UvPlanungsabschnittSchuelerPatchRequest> aenderungen = new ArrayList<>();

	/** Die IDs der aus dem UV-Plan zu entfernenden Schüler. */
	public @NotNull List<@NotNull @Positive Long> idsZuEntfernen = new ArrayList<>();

	/** Neue Klassen, auf die sich die Zielzuordnungen beziehen. */
	@Valid
	public @NotNull List<@NotNull UvSchuelerSyncKlassenanlage> neueKlassen = new ArrayList<>();

}
