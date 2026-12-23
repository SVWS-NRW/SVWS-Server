package de.svws_nrw.core.data.jahrgang;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.asd.data.schueler.SchuelerLeistungsdaten;
import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Diese Klasse wird bei der Kommunikation über die Open-API-Schnittstelle verwendet.
 * Sie enthält das Ergebnis der Übernahme der Fächer einer Stundentafel in die Leistungsdaten der Schüler.
 */
@XmlRootElement
@Schema(description = "Das Ergebnis der Übernahme der Fächer einer Stundentafel in die Leistungsdaten der Schüler.")
@TranspilerDTO
public class StundentafelTransferResponse {

	/** Die IDs der Schüler der Klassen mit einem Lernabschnitt (Wechselnummer 0) im Schuljahresabschnitt. */
	@ArraySchema(schema = @Schema(implementation = Long.class))
	public @NotNull List<Long> idsSchueler = new ArrayList<>();

	/** Die IDs der Schüler, bei denen mindestens ein Fach übersprungen wurde, weil sie es bereits in den Leistungsdaten haben. */
	@ArraySchema(schema = @Schema(implementation = Long.class))
	public @NotNull List<Long> idsSchuelerFachVorhanden = new ArrayList<>();

	/** Die angelegten Leistungsdaten. */
	@ArraySchema(schema = @Schema(implementation = SchuelerLeistungsdaten.class))
	public @NotNull List<SchuelerLeistungsdaten> leistungsdaten = new ArrayList<>();

}
