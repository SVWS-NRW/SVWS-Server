package de.svws_nrw.core.data.klassen;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.asd.data.kurse.KursDaten;
import de.svws_nrw.asd.data.schueler.Schueler;
import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Diese Klasse wird bei der Kommunikation über die Open-API-Schnittstelle verwendet.
 * Sie enthält die Daten zum Klassen- und Kursunterricht der Schüler einer Klasse. Der Unterricht ergibt sich aus den Leistungsdaten
 * der Schüler in dem Schuljahresabschnitt der Klasse.
 */
@XmlRootElement
@Schema(description = "Die Daten zum Klassen- und Kursunterricht der Schüler einer Klasse.")
@TranspilerDTO
public class KlassenUnterrichtsdaten {

	/** Die ID der Klasse. */
	@Schema(description = "die ID der Klasse", example = "12")
	public long idKlasse = -1;

	/** Die ID des Schuljahresabschnitts der Klasse. */
	@Schema(description = "die ID des Schuljahresabschnitts der Klasse", example = "14")
	public long idSchuljahresabschnitt = -1;

	/** Die Schüler, welche mit ihrem aktuellen Lernabschnitt (Wechselnummer 0) zu der Klasse gehören, ohne gelöschte Schüler. */
	@ArraySchema(schema = @Schema(implementation = Schueler.class))
	public @NotNull List<Schueler> schueler = new ArrayList<>();

	/** Die Angaben zum Unterricht aus den Leistungsdaten dieser Schüler. */
	@ArraySchema(schema = @Schema(implementation = KlassenUnterrichtLeistungsdaten.class))
	public @NotNull List<KlassenUnterrichtLeistungsdaten> leistungsdaten = new ArrayList<>();

	/** Die Kurse dieser Leistungsdaten mit allen Schülern der Kurse, auch denen anderer Klassen. */
	@ArraySchema(schema = @Schema(implementation = KursDaten.class))
	public @NotNull List<KursDaten> kurse = new ArrayList<>();

}
