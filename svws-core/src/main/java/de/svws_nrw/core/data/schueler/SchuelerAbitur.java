package de.svws_nrw.core.data.schueler;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Die gespeicherten Abiturdaten eines Schülers, unabhängig von der Prüfungsordnung.
 */
@XmlRootElement
@Schema(description = "Die gespeicherten Abiturdaten eines Schülers, unabhängig von der Prüfungsordnung.")
@TranspilerDTO
public class SchuelerAbitur {

	/** Die ID des Schülers. */
	@Schema(description = "die ID des Schülers", example = "4711")
	public long idSchueler = -1L;

	/** Die ID des Schuljahresabschnitts, in dem die Abiturprüfung stattfindet. */
	@Schema(description = "die ID des Schuljahresabschnitts, in dem die Abiturprüfung stattfindet", example = "42")
	public Long idSchuljahresabschnitt;

	/** Die Summe der Fehlstunden. */
	@Schema(description = "die Summe der Fehlstunden", example = "12")
	public Integer fehlstundenSumme;

	/** Die Summe der unentschuldigten Fehlstunden. */
	@Schema(description = "die Summe der unentschuldigten Fehlstunden", example = "2")
	public Integer fehlstundenSummeUnentschuldigt;

	/** Das Fach der Facharbeit (nur Berufliches Gymnasium). */
	@Schema(description = "das Fach der Facharbeit (nur Berufliches Gymnasium)", example = "Deutsch")
	public String facharbeitFach;

	/** Die Notenpunkte der Facharbeit (nur Berufliches Gymnasium). */
	@Schema(description = "die Notenpunkte der Facharbeit (nur Berufliches Gymnasium)", example = "11")
	public Integer facharbeitNotenpunkte;

	/** Das Thema des Projektkurses, am Beruflichen Gymnasium das Thema der Facharbeit. */
	@Schema(description = "das Thema des Projektkurses, am Beruflichen Gymnasium das Thema der Facharbeit", example = "Erneuerbare Energien")
	public String projektkursThema;

	/** Gibt an, ob die zweite Fremdsprache aus der Sekundarstufe I manuell geprüft wurde. */
	@Schema(description = "gibt an, ob die zweite Fremdsprache aus der Sekundarstufe I manuell geprüft wurde", example = "false")
	public Boolean fremdspracheSekIManuellGeprueft;

	/** Block I: die Anzahl der eingebrachten Kurse. */
	@Schema(description = "Block I: die Anzahl der eingebrachten Kurse", example = "38")
	public Integer block1AnzahlKurse;

	/** Block I: die Anzahl der eingebrachten Defizite. */
	@Schema(description = "Block I: die Anzahl der eingebrachten Defizite", example = "3")
	public Integer block1DefiziteGesamt;

	/** Block I: die Anzahl der Defizite in den Leistungskursen. */
	@Schema(description = "Block I: die Anzahl der Defizite in den Leistungskursen", example = "1")
	public Integer block1DefiziteLK;

	/** Block I: die Anzahl der Kurse mit 0 Punkten. */
	@Schema(description = "Block I: die Anzahl der Kurse mit 0 Punkten", example = "0")
	public Integer block1Defizite0Punkte;

	/** Block I: die normierte Punktsumme. */
	@Schema(description = "Block I: die normierte Punktsumme", example = "420")
	public Integer block1PunktSummeNormiert;

	/** Block I: der Notenpunktdurchschnitt der eingebrachten Kurse. */
	@Schema(description = "Block I: der Notenpunktdurchschnitt der eingebrachten Kurse", example = "10.5")
	public Double block1NotenpunkteDurchschnitt;

	/** Block I: die Summe der Notenpunkte aus den Grundkursen. */
	@Schema(description = "Block I: die Summe der Notenpunkte aus den Grundkursen", example = "300")
	public Integer block1PunktSummeGK;

	/** Block I: die Summe der Notenpunkte aus den Leistungskursen. */
	@Schema(description = "Block I: die Summe der Notenpunkte aus den Leistungskursen", example = "180")
	public Integer block1PunktSummeLK;

	/** Block I: die Zulassung zur Abiturprüfung (+: zugelassen, -: nicht zugelassen, R: freiwilliger Rücktritt). */
	@Schema(description = "Block I: die Zulassung zur Abiturprüfung (+: zugelassen, -: nicht zugelassen, R: freiwilliger Rücktritt)", example = "+")
	public String block1Zulassung;

	/** Die Art der besonderen Lernleistung (K: keine, P: Projektkurs, E: extern). */
	@Schema(description = "die Art der besonderen Lernleistung (K: keine, P: Projektkurs, E: extern)", example = "K")
	public String besondereLernleistungArt;

	/** Die Notenpunkte der besonderen Lernleistung in einfacher Wertung. */
	@Schema(description = "die Notenpunkte der besonderen Lernleistung in einfacher Wertung", example = "13")
	public Integer besondereLernleistungNotenpunkte;

	/** Das Thema der besonderen Lernleistung. */
	@Schema(description = "das Thema der besonderen Lernleistung", example = "Jugend forscht")
	public String besondereLernleistungThema;

	/** Block II: die Punktsumme aus den Abiturprüfungen. */
	@Schema(description = "Block II: die Punktsumme aus den Abiturprüfungen", example = "210")
	public Integer block2PunktSumme;

	/** Block II: die Anzahl der Defizite. */
	@Schema(description = "Block II: die Anzahl der Defizite", example = "1")
	public Integer block2DefiziteGesamt;

	/** Block II: die Anzahl der Defizite in den Leistungskursfächern. */
	@Schema(description = "Block II: die Anzahl der Defizite in den Leistungskursfächern", example = "0")
	public Integer block2DefiziteLK;

	/** Gibt an, ob die Abiturprüfung bestanden wurde. */
	@Schema(description = "gibt an, ob die Abiturprüfung bestanden wurde", example = "true")
	public Boolean hatBestanden;

	/** Die Abiturnote. */
	@Schema(description = "die Abiturnote", example = "2,1")
	public String note;

	/** Die Gesamtpunktzahl aus beiden Blöcken. */
	@Schema(description = "die Gesamtpunktzahl aus beiden Blöcken", example = "630")
	public Integer gesamtPunkte;

	/** Die Gesamtpunktzahl, ab der eine bessere Note erreicht würde. */
	@Schema(description = "die Gesamtpunktzahl, ab der eine bessere Note erreicht würde", example = "643")
	public Integer verbesserungAbPunktzahl;

	/** Die Anzahl der Punkte, die zur nächstbesseren Note fehlen. */
	@Schema(description = "die Anzahl der Punkte, die zur nächstbesseren Note fehlen", example = "13")
	public Integer verbesserungBenoetigtePunkte;

	/** Die Fächer der Oberstufe mit den Abiturdaten. */
	@Schema(description = "die Fächer der Oberstufe mit den Abiturdaten")
	public @NotNull List<SchuelerAbiturFach> faecher = new ArrayList<>();

	/**
	 * Leerer Standardkonstruktor.
	 */
	public SchuelerAbitur() {
		// leer
	}

}
