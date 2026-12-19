package de.svws_nrw.core.data.uv.schueler;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Negative;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Angaben für eine neue Klasse, deren Schülergruppe der Server beim Import anlegt. */
@TranspilerDTO
@Schema(description = "Eine beim Schülerimport anzulegende UV-Klasse.")
public class UvSchuelerSyncKlassenanlage {

	/** Negative Referenz, über die Schüler im selben Auftrag dieser Klasse zugeordnet werden. */
	@Negative
	public long id = 0;

	/** Die ID des Schuljahresabschnitts der Zielklasse. */
	@Positive
	public long idSchuljahresabschnitt = -1;

	/** Das Kürzel der Zielklasse. */
	@Size(min = 1, max = 15)
	public @NotNull String kuerzel = "";

	/** Alle Jahrgänge der Klasse aus der Vorschau, auch bei Teilimporten. Eine leere Liste erlaubt alle Jahrgänge. */
	public @NotNull List<@NotNull @Positive Long> idsJahrgaengeErlaubt = new ArrayList<>();

	/** Die optionale ID der Klasse, aus der ergänzende Stammdaten übernommen werden. */
	@Positive
	public Long idVorlagenklasse;

}
