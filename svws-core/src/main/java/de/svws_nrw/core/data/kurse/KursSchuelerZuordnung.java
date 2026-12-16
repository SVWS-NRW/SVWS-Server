package de.svws_nrw.core.data.kurse;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Diese Klasse wird bei der Kommunikation über die Open-API-Schnittstelle verwendet.
 * Sie beschreibt die Schülerzuordnung eines Kurses: die Schüler des Kurses und die Schüler, die dem Kurs zugeordnet werden können,
 * weil sie im Schuljahresabschnitt des Kurses einen aktuellen Lernabschnitt in einem der Jahrgänge des Kurses haben. Ein Kurs ohne
 * Jahrgänge ist jahrgangsübergreifend, dann kommen alle Schüler in Frage.
 */
@XmlRootElement
@Schema(description = "Die Schülerzuordnung eines Kurses.")
@TranspilerDTO
public class KursSchuelerZuordnung {

	/** Die ID des Kurses. */
	@Schema(description = "die ID des Kurses", example = "4711")
	public long idKurs = -1;

	/** Gibt an, ob es sich um einen Kurs der gymnasialen Oberstufe handelt, bei dem die Fachwahlen berücksichtigt werden. */
	@Schema(description = "gibt an, ob es ein Kurs der gymnasialen Oberstufe ist", example = "false")
	public boolean istGost = false;

	/** Gibt an, ob der Kurs ein Differenzierungskurs ist (allgemeine Kursart DK), dessen Schüler die Kursart E oder G haben. */
	@Schema(description = "gibt an, ob der Kurs ein Differenzierungskurs ist", example = "false")
	public boolean istDifferenzierungskurs = false;

	/** Die Schüler des Kurses. */
	@ArraySchema(schema = @Schema(implementation = KursSchuelerZuordnungEintrag.class, description = "die Schüler des Kurses"))
	public @NotNull List<KursSchuelerZuordnungEintrag> schueler = new ArrayList<>();

	/** Die Schüler, die nicht im Kurs sind und ihm zugeordnet werden können. */
	@ArraySchema(schema = @Schema(implementation = KursSchuelerZuordnungEintrag.class, description = "die Schüler, die zugeordnet werden können"))
	public @NotNull List<KursSchuelerZuordnungEintrag> kandidaten = new ArrayList<>();

}
