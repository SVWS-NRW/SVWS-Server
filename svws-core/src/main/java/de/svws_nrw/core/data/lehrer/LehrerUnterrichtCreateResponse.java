package de.svws_nrw.core.data.lehrer;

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
 * Sie enthält das Ergebnis des Anlegens (oder der Prüfung) eines Unterrichts für mehrere Schüler.
 */
@XmlRootElement
@Schema(description = "Das Ergebnis des Anlegens eines Unterrichts für mehrere Schüler.")
@TranspilerDTO
public class LehrerUnterrichtCreateResponse {

	/** Die IDs der Schüler, für die Leistungsdaten angelegt werden bzw. bei einer Prüfung angelegt würden. */
	@ArraySchema(schema = @Schema(implementation = Long.class))
	public @NotNull List<Long> idsSchuelerAnzulegen = new ArrayList<>();

	/**
	 * Die IDs der Schüler, die bereits Leistungsdaten zu diesem Unterricht haben und daher übersprungen werden: bei Kursunterricht
	 * zu dem Kurs, bei Klassenunterricht in dem Fach ohne Kurs mit der gleichen allgemeinen Kursart.
	 */
	@ArraySchema(schema = @Schema(implementation = Long.class))
	public @NotNull List<Long> idsSchuelerVorhanden = new ArrayList<>();

	/**
	 * Die IDs der Schüler, die das Fach bereits so belegt haben, dass der Unterricht nicht zusätzlich angelegt werden kann, und
	 * daher übersprungen werden: mit der gleichen allgemeinen Kursart (z.B. GK oder DK) oder in der gymnasialen Oberstufe mit
	 * einer Kursart der Laufbahn, wenn auch der Unterricht eine solche Kursart hat.
	 */
	@ArraySchema(schema = @Schema(implementation = Long.class))
	public @NotNull List<Long> idsSchuelerFachBelegt = new ArrayList<>();

	/**
	 * Die IDs der Schüler aus {@link #idsSchuelerAnzulegen}, die das Fach bereits belegt haben, bei denen der Unterricht aber
	 * zusätzlich angelegt werden kann, z.B. mit einer anderen Kursart oder einer Kursart ohne allgemeine Kursart wie AG (Hinweis).
	 */
	@ArraySchema(schema = @Schema(implementation = Long.class))
	public @NotNull List<Long> idsSchuelerFachBelegtHinweis = new ArrayList<>();

	/** Die IDs der Schüler ohne Lernabschnitt (Wechselnummer 0) im Schuljahresabschnitt, die daher übersprungen werden. */
	@ArraySchema(schema = @Schema(implementation = Long.class))
	public @NotNull List<Long> idsSchuelerOhneLernabschnitt = new ArrayList<>();

	/** Die angelegten Leistungsdaten (bei einer Prüfung leer). */
	@ArraySchema(schema = @Schema(implementation = SchuelerLeistungsdaten.class))
	public @NotNull List<SchuelerLeistungsdaten> leistungsdaten = new ArrayList<>();

}
