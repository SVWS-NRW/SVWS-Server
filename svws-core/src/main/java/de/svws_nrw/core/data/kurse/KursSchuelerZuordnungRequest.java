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
 * Sie beschreibt eine Änderung der Schülerzuordnung eines Kurses für mehrere Schüler: das Zuordnen, das Entfernen oder das Setzen
 * der Kursart (E oder G) bei einem Differenzierungskurs. Welche Angaben berücksichtigt werden, hängt von der Operation ab.
 */
@XmlRootElement
@Schema(description = "Eine Änderung der Schülerzuordnung eines Kurses.")
@TranspilerDTO
public class KursSchuelerZuordnungRequest {

	/** Die IDs der Schüler. */
	@ArraySchema(schema = @Schema(implementation = Long.class, description = "die IDs der Schüler"))
	public @NotNull List<Long> idsSchueler = new ArrayList<>();

	/**
	 * Zuordnen: Gibt an, ob ein Schüler, der das Fach in einem anderen Kurs hat, den Kurs wechselt (true). Sonst werden zusätzliche
	 * Leistungsdaten im Fach angelegt.
	 */
	@Schema(description = "Zuordnen: Kurswechsel statt zusätzliche Leistungsdaten anlegen", example = "true")
	public boolean kurswechsel = true;

	/** Zuordnen: Gibt an, ob in der gymnasialen Oberstufe nur Schüler mit passender Fachwahl zugeordnet werden dürfen. */
	@Schema(description = "Zuordnen: in der gymnasialen Oberstufe nur im Rahmen der Fachwahl", example = "true")
	public boolean nurMitFachwahl = true;

	/** Entfernen: Gibt an, ob das Entfernen bei bereits erfassten Daten (Noten, Bemerkungen, Mahnungen, Fehlstunden) gesperrt ist. */
	@Schema(description = "Entfernen: gesperrt bei bereits erfassten Daten", example = "true")
	public boolean sperreBeiErfasstenDaten = true;

	/** Kursart setzen: die Kursart E oder G bei einem Differenzierungskurs. */
	@Schema(description = "Kursart setzen: E oder G", example = "E")
	public String kursart = null;

}
