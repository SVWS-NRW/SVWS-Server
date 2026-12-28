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
 * der Kursart (E oder G bei einem Differenzierungskurs, GKM, GKS, AB3, AB4, AB5 bzw. LK1 und LK2 in der gymnasialen Oberstufe).
 * Welche Angaben berücksichtigt werden, hängt von der Operation ab.
 */
@XmlRootElement
@Schema(description = "Eine Änderung der Schülerzuordnung eines Kurses.")
@TranspilerDTO
public class KursSchuelerZuordnungRequest {

	/**
	 * Die ID des Kurses, wenn mehrere Kurse gemeinsam geändert werden. Bei den Endpunkten für einen einzelnen Kurs wird stattdessen
	 * die ID aus dem Pfad verwendet.
	 */
	@Schema(description = "die ID des Kurses beim Ändern mehrerer Kurse", example = "4711")
	public long idKurs = -1;

	/** Die IDs der Schüler. */
	@ArraySchema(schema = @Schema(implementation = Long.class, description = "die IDs der Schüler"))
	public @NotNull List<Long> idsSchueler = new ArrayList<>();

	/**
	 * Zuordnen: Gibt an, ob ein Schüler, der das Fach in einem anderen Kurs hat, den Kurs wechselt (true). Sonst werden zusätzliche
	 * Leistungsdaten im Fach angelegt.
	 */
	@Schema(description = "Zuordnen: Kurswechsel statt zusätzliche Leistungsdaten anlegen", example = "true")
	public boolean kurswechsel = true;

	/**
	 * Zuordnen: Die IDs der Kurse, die mit dem Kurs mindestens eine Schiene gemeinsam haben und aus denen die Schüler beim Zuordnen
	 * entfernt werden, damit kein Schienenkonflikt entsteht. Im selben Fach wechselt der Schüler den Kurs, in einem anderen Fach werden
	 * die Leistungsdaten gelöscht, sofern keine Daten erfasst sind, sonst wird nur der Kurs gelöst bzw. bei Sperre nichts geändert.
	 * Ist die Liste leer, so werden keine Schienenkonflikte aufgelöst.
	 */
	@ArraySchema(schema = @Schema(implementation = Long.class, description = "Zuordnen: die IDs der Kurse mit gemeinsamer Schiene, die verlassen werden"))
	public @NotNull List<Long> idsKurseSchienenkonflikt = new ArrayList<>();

	/** Zuordnen: Gibt an, ob in der gymnasialen Oberstufe nur Schüler mit passender Fachwahl zugeordnet werden dürfen. */
	@Schema(description = "Zuordnen: in der gymnasialen Oberstufe nur im Rahmen der Fachwahl", example = "true")
	public boolean nurMitFachwahl = true;

	/** Entfernen: Gibt an, ob das Entfernen bei bereits erfassten Daten (Noten, Bemerkungen, Mahnungen, Fehlstunden) gesperrt ist. */
	@Schema(description = "Entfernen: gesperrt bei bereits erfassten Daten", example = "true")
	public boolean sperreBeiErfasstenDaten = true;

	/**
	 * Entfernen: Gibt an, ob die Leistungsdaten der Schüler im Kurs gelöscht werden (true). Das ist bei bereits erfassten Daten immer
	 * gesperrt. Sonst bleiben die Leistungsdaten erhalten und es wird nur der Kurs gelöst.
	 */
	@Schema(description = "Entfernen: die Leistungsdaten löschen, statt nur den Kurs zu lösen", example = "false")
	public boolean leistungsdatenLoeschen = false;

	/**
	 * Kursart setzen: die Kursart, die gesetzt wird. Zuordnen: die Kursart, welche die Schüler im Kurs erhalten, oder null, wenn sie
	 * wie bisher bestimmt wird. Zulässig sind die Kursarten, zwischen denen beim Kurs gewechselt werden kann (siehe
	 * {@link KursSchuelerZuordnung#kursarten}).
	 */
	@Schema(description = "Kursart setzen bzw. Zuordnen: die Kursart, z.B. E, G, GKS, AB3 oder LK2", example = "E")
	public String kursart = null;

}
