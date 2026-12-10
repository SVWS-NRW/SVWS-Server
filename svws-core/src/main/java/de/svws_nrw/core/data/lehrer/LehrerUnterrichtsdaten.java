package de.svws_nrw.core.data.lehrer;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.asd.data.klassen.KlassenDaten;
import de.svws_nrw.asd.data.kurse.KursDaten;
import de.svws_nrw.asd.data.schueler.SchuelerLeistungsdaten;
import de.svws_nrw.asd.data.schule.Schulleitung;
import de.svws_nrw.core.data.schueler.SchuelerLernabschnittListeEintrag;
import de.svws_nrw.core.data.schule.Abteilung;
import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Diese Klasse wird bei der Kommunikation über die Open-API-Schnittstelle verwendet.
 * Sie enthält die Daten zum Unterricht von Lehrkräften in einem Schuljahresabschnitt. Der Unterricht ergibt sich aus
 * zwei Quellen: aus den Klassen und Kursen sowie aus den Leistungsdaten der Lernabschnitte der Schüler. Beide Quellen
 * sind enthalten, damit sie gegenübergestellt werden können. Klassen, Kurse, Lernabschnitte und Leistungsdaten, die
 * mehrere Lehrkräfte betreffen, sind nur einmal enthalten.
 */
@XmlRootElement
@Schema(description = "Die Daten zum Unterricht von Lehrkräften in einem Schuljahresabschnitt.")
@TranspilerDTO
public class LehrerUnterrichtsdaten {

	/** Die ID des Schuljahresabschnitts. */
	@Schema(description = "die ID des Schuljahresabschnitts", example = "14")
	public long idSchuljahresabschnitt = -1;

	/** Die IDs der Lehrkräfte, zu denen die Daten zusammengestellt wurden. */
	@ArraySchema(schema = @Schema(implementation = Long.class))
	public @NotNull List<Long> idsLehrer = new ArrayList<>();

	/**
	 * Die Klassen mit ihren Schülern, in denen eine der Lehrkräfte laut den Leistungsdaten Unterricht ohne Kurs erteilt
	 * oder deren Klassenleitung sie ist.
	 */
	@ArraySchema(schema = @Schema(implementation = KlassenDaten.class))
	public @NotNull List<KlassenDaten> klassen = new ArrayList<>();

	/**
	 * Die Kurse mit ihren Schülern, in denen eine der Lehrkräfte Kursleitung oder weitere Lehrkraft ist oder auf die
	 * Leistungsdaten der Lehrkräfte verweisen.
	 */
	@ArraySchema(schema = @Schema(implementation = KursDaten.class))
	public @NotNull List<KursDaten> kurse = new ArrayList<>();

	/** Die Lernabschnitte (nur Wechselnummer 0) der Schüler dieser Klassen und Kurse. */
	@ArraySchema(schema = @Schema(implementation = SchuelerLernabschnittListeEintrag.class))
	public @NotNull List<SchuelerLernabschnittListeEintrag> lernabschnitte = new ArrayList<>();

	/**
	 * Die Leistungsdaten dieser Lernabschnitte, bei denen eine der Lehrkräfte Fachlehrer oder Zusatzkraft ist, die zu
	 * einem der Kurse gehören oder die ohne Kurs in einem Fach einer Klasse liegen, das eine der Lehrkräfte dort unterrichtet.
	 */
	@ArraySchema(schema = @Schema(implementation = SchuelerLeistungsdaten.class))
	public @NotNull List<SchuelerLeistungsdaten> leistungsdaten = new ArrayList<>();

	/** Die Abteilungen des Schuljahresabschnitts, deren Abteilungsleitung eine der Lehrkräfte ist (ohne Klassenzuordnungen). */
	@ArraySchema(schema = @Schema(implementation = Abteilung.class))
	public @NotNull List<Abteilung> abteilungen = new ArrayList<>();

	/** Die Schulleitungsfunktionen der Lehrkräfte. */
	@ArraySchema(schema = @Schema(implementation = Schulleitung.class))
	public @NotNull List<Schulleitung> schulleitung = new ArrayList<>();

}
