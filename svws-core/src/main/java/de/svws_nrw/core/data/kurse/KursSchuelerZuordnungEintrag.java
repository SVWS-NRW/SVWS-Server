package de.svws_nrw.core.data.kurse;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Diese Klasse wird bei der Kommunikation über die Open-API-Schnittstelle verwendet.
 * Sie beschreibt einen Schüler in der Schülerzuordnung eines Kurses: entweder einen Schüler des Kurses oder einen Schüler, der
 * dem Kurs zugeordnet werden kann. Grundlage ist jeweils der aktuelle Lernabschnitt (Wechsel-Nr. 0) im Schuljahresabschnitt des Kurses.
 */
@XmlRootElement
@Schema(description = "Ein Schüler in der Schülerzuordnung eines Kurses.")
@TranspilerDTO
public class KursSchuelerZuordnungEintrag {

	/** Die ID des Schülers. */
	@Schema(description = "die ID des Schülers", example = "4711")
	public long idSchueler = -1;

	/** Der Nachname des Schülers. */
	@Schema(description = "der Nachname des Schülers", example = "Mustermann")
	public @NotNull String nachname = "";

	/** Der Vorname des Schülers. */
	@Schema(description = "der Vorname des Schülers", example = "Max")
	public @NotNull String vorname = "";

	/** Die ID des Status des Schülers. */
	@Schema(description = "die ID des Status des Schülers", example = "2")
	public int status = -1;

	/** Die ID des aktuellen Lernabschnitts des Schülers. */
	@Schema(description = "die ID des aktuellen Lernabschnitts", example = "1234")
	public long idLernabschnitt = -1;

	/** Die ID der Klasse des Lernabschnitts oder null. */
	@Schema(description = "die ID der Klasse", example = "12")
	public Long idKlasse = null;

	/** Das Kürzel der Klasse des Lernabschnitts oder null. */
	@Schema(description = "das Kürzel der Klasse", example = "05a")
	public String klasse = null;

	/** Die ID des Jahrgangs des Lernabschnitts oder null. */
	@Schema(description = "die ID des Jahrgangs", example = "5")
	public Long idJahrgang = null;

	/** Das Kürzel des Jahrgangs des Lernabschnitts oder null. */
	@Schema(description = "das Kürzel des Jahrgangs", example = "05")
	public String jahrgang = null;

	/**
	 * Die ID der Leistungsdaten im Fach des Kurses: bei einem Schüler des Kurses die Leistungsdaten im Kurs, sonst die Leistungsdaten
	 * im Fach ohne Kurs bzw. in einem anderen Kurs, sofern vorhanden.
	 */
	@Schema(description = "die ID der Leistungsdaten im Fach des Kurses", example = "98765")
	public Long idLeistungsdaten = null;

	/** Die Kursart der Leistungsdaten im Fach des Kurses (z.B. E oder G bei einem Differenzierungskurs) oder null. */
	@Schema(description = "die Kursart der Leistungsdaten", example = "G")
	public String kursart = null;

	/** Das Abiturfach der Leistungsdaten bzw. der Fachwahl in der gymnasialen Oberstufe oder null. */
	@Schema(description = "das Abiturfach", example = "3")
	public String abiturfach = null;

	/** Die ID eines anderen Kurses, in dem der Schüler das Fach des Kurses hat, oder null. */
	@Schema(description = "die ID des anderen Kurses im Fach", example = "4712")
	public Long idAndererKurs = null;

	/** Das Kürzel eines anderen Kurses, in dem der Schüler das Fach des Kurses hat, oder null. */
	@Schema(description = "das Kürzel des anderen Kurses im Fach", example = "D-GK2")
	public String andererKurs = null;

	/** Gibt an, ob der Schüler Leistungsdaten im Fach des Kurses ohne Kurs hat. */
	@Schema(description = "gibt an, ob Leistungsdaten im Fach ohne Kurs vorhanden sind", example = "false")
	public boolean hatFachOhneKurs = false;

	/**
	 * Gibt an, ob in den Leistungsdaten bereits Daten erfasst sind (Note, Quartalsnote, Note des Berufsabschlusses, benotete
	 * Teilleistungen, fachbezogene Bemerkungen, Mahnung oder Fehlstunden): bei Schülern im Kurs in den Leistungsdaten im Kurs, bei den
	 * übrigen Schülern in den Leistungsdaten des anderen Kurses im Fach, die beim Zuordnen mit Kurswechsel den Kurs wechseln würden.
	 */
	@Schema(description = "gibt an, ob in den Leistungsdaten im Kurs bzw. im anderen Kurs des Fachs bereits Daten erfasst sind", example = "false")
	public boolean hatErfassteDaten = false;

	/**
	 * Gibt in der gymnasialen Oberstufe an, ob die Fachwahl der Laufbahnplanung im Halbjahr des Lernabschnitts zum Kurs passt.
	 * Außerhalb der gymnasialen Oberstufe ist der Wert null.
	 */
	@Schema(description = "gibt in der gymnasialen Oberstufe an, ob die Fachwahl zum Kurs passt", example = "true")
	public Boolean hatFachwahl = null;

	/**
	 * Die Kursart, die sich in der gymnasialen Oberstufe aus der passenden Fachwahl ergibt (z.B. GKS oder AB3 bei einem Grundkurs,
	 * LK1 oder LK2 bei einem Leistungskurs). Ohne passende Fachwahl oder bei Kursen, deren Kursart sich nicht umschalten lässt, ist der
	 * Wert null.
	 */
	@Schema(description = "die Kursart gemäß der Fachwahl in der gymnasialen Oberstufe", example = "AB3")
	public String kursartFachwahl = null;

	/** Die Kursart E oder G im Fach des Kurses im Vorjahr bei einem Differenzierungskurs, sonst null. */
	@Schema(description = "die Kursart E oder G im Fach im Vorjahr", example = "E")
	public String kursartVorjahr = null;

}
