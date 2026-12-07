package de.svws_nrw.service.schueler.abitur;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Put-Request-DTO für das Erstellen oder vollständige Ersetzen der Abiturdaten eines Schülers. Nicht gesetzte Attribute werden
 * geleert, unbekannte Attribute werden abgelehnt.
 */
public final class SchuelerAbiturPutRequest {

	/** Die ID des Schülers. */
	@Schema(description = "die ID des Schülers", example = "4711")
	@NotNull
	public Long idSchueler;

	/** Die ID des Schuljahresabschnitts, in dem die Abiturprüfung stattfindet. */
	@Schema(description = "die ID des Schuljahresabschnitts, in dem die Abiturprüfung stattfindet", example = "42")
	@NotNull
	public Long idSchuljahresabschnitt;

	/** Die Summe der Fehlstunden. */
	@Schema(description = "die Summe der Fehlstunden", example = "12")
	@Min(0)
	public Integer fehlstundenSumme;

	/** Die Summe der unentschuldigten Fehlstunden. */
	@Schema(description = "die Summe der unentschuldigten Fehlstunden", example = "2")
	@Min(0)
	public Integer fehlstundenSummeUnentschuldigt;

	/** Das Fach der Facharbeit (nur Berufliches Gymnasium). */
	@Schema(description = "das Fach der Facharbeit (nur Berufliches Gymnasium)", example = "Deutsch")
	@Size(max = 130)
	public String facharbeitFach;

	/** Die Notenpunkte der Facharbeit (nur Berufliches Gymnasium). */
	@Schema(description = "die Notenpunkte der Facharbeit (nur Berufliches Gymnasium)", example = "11")
	@Min(0)
	@Max(15)
	public Integer facharbeitNotenpunkte;

	/** Das Thema des Projektkurses, am Beruflichen Gymnasium das Thema der Facharbeit. */
	@Schema(description = "das Thema des Projektkurses, am Beruflichen Gymnasium das Thema der Facharbeit", example = "Erneuerbare Energien")
	@Size(max = 255)
	public String projektkursThema;

	/** Gibt an, ob die zweite Fremdsprache aus der Sekundarstufe I manuell geprüft wurde. */
	@Schema(description = "gibt an, ob die zweite Fremdsprache aus der Sekundarstufe I manuell geprüft wurde", example = "false")
	public Boolean fremdspracheSekIManuellGeprueft;

	/** Block I: die Anzahl der eingebrachten Kurse. */
	@Schema(description = "Block I: die Anzahl der eingebrachten Kurse", example = "38")
	@Min(0)
	@Max(40)
	public Integer block1AnzahlKurse;

	/** Block I: die Anzahl der eingebrachten Defizite. */
	@Schema(description = "Block I: die Anzahl der eingebrachten Defizite", example = "3")
	@Min(0)
	@Max(40)
	public Integer block1DefiziteGesamt;

	/** Block I: die Anzahl der Defizite in den Leistungskursen. */
	@Schema(description = "Block I: die Anzahl der Defizite in den Leistungskursen", example = "1")
	@Min(0)
	@Max(8)
	public Integer block1DefiziteLK;

	/** Block I: die Anzahl der Kurse mit 0 Punkten. */
	@Schema(description = "Block I: die Anzahl der Kurse mit 0 Punkten", example = "0")
	@Min(0)
	@Max(40)
	public Integer block1Defizite0Punkte;

	/** Block I: die normierte Punktsumme. */
	@Schema(description = "Block I: die normierte Punktsumme", example = "420")
	@Min(0)
	@Max(600)
	public Integer block1PunktSummeNormiert;

	/** Block I: der Notenpunktdurchschnitt der eingebrachten Kurse. */
	@Schema(description = "Block I: der Notenpunktdurchschnitt der eingebrachten Kurse", example = "10.5")
	@DecimalMin("0")
	@DecimalMax("15")
	public Double block1NotenpunkteDurchschnitt;

	/** Block I: die Summe der Notenpunkte aus den Grundkursen. */
	@Schema(description = "Block I: die Summe der Notenpunkte aus den Grundkursen", example = "300")
	@Min(0)
	@Max(600)
	public Integer block1PunktSummeGK;

	/** Block I: die Summe der Notenpunkte aus den Leistungskursen. */
	@Schema(description = "Block I: die Summe der Notenpunkte aus den Leistungskursen", example = "180")
	@Min(0)
	@Max(600)
	public Integer block1PunktSummeLK;

	/** Block I: die Zulassung zur Abiturprüfung (+: zugelassen, -: nicht zugelassen, R: freiwilliger Rücktritt). */
	@Schema(description = "Block I: die Zulassung zur Abiturprüfung (+: zugelassen, -: nicht zugelassen, R: freiwilliger Rücktritt)", example = "+")
	@Pattern(regexp = "[+\\-R]")
	public String block1Zulassung;

	/** Die Art der besonderen Lernleistung (K: keine, P: Projektkurs, E: extern). */
	@Schema(description = "die Art der besonderen Lernleistung (K: keine, P: Projektkurs, E: extern)", example = "K")
	@Pattern(regexp = "[KPE]")
	public String besondereLernleistungArt;

	/** Die Notenpunkte der besonderen Lernleistung in einfacher Wertung. */
	@Schema(description = "die Notenpunkte der besonderen Lernleistung in einfacher Wertung", example = "13")
	@Min(0)
	@Max(15)
	public Integer besondereLernleistungNotenpunkte;

	/** Das Thema der besonderen Lernleistung. */
	@Schema(description = "das Thema der besonderen Lernleistung", example = "Jugend forscht")
	@Size(max = 255)
	public String besondereLernleistungThema;

	/** Block II: die Punktsumme aus den Abiturprüfungen. */
	@Schema(description = "Block II: die Punktsumme aus den Abiturprüfungen", example = "210")
	@Min(0)
	@Max(900)
	public Integer block2PunktSumme;

	/** Block II: die Anzahl der Defizite. */
	@Schema(description = "Block II: die Anzahl der Defizite", example = "1")
	@Min(0)
	@Max(8)
	public Integer block2DefiziteGesamt;

	/** Block II: die Anzahl der Defizite in den Leistungskursfächern. */
	@Schema(description = "Block II: die Anzahl der Defizite in den Leistungskursfächern", example = "0")
	@Min(0)
	@Max(2)
	public Integer block2DefiziteLK;

	/** Gibt an, ob die Abiturprüfung bestanden wurde. */
	@Schema(description = "gibt an, ob die Abiturprüfung bestanden wurde", example = "true")
	public Boolean hatBestanden;

	/** Die Abiturnote. */
	@Schema(description = "die Abiturnote", example = "2,1")
	@Pattern(regexp = "[1-3](,[0-9])?|4(,0)?")
	public String note;

	/** Die Gesamtpunktzahl aus beiden Blöcken. */
	@Schema(description = "die Gesamtpunktzahl aus beiden Blöcken", example = "630")
	@Min(0)
	@Max(900)
	public Integer gesamtPunkte;

	/** Die Gesamtpunktzahl, ab der eine bessere Note erreicht würde. */
	@Schema(description = "die Gesamtpunktzahl, ab der eine bessere Note erreicht würde", example = "643")
	@Min(0)
	@Max(900)
	public Integer verbesserungAbPunktzahl;

	/** Die Anzahl der Punkte, die zur nächstbesseren Note fehlen. */
	@Schema(description = "die Anzahl der Punkte, die zur nächstbesseren Note fehlen", example = "13")
	@Min(0)
	@Max(900)
	public Integer verbesserungBenoetigtePunkte;

	/** Die Fächer der Oberstufe mit den Abiturdaten. */
	@Schema(description = "die Fächer der Oberstufe mit den Abiturdaten")
	@NotNull
	public List<@NotNull @Valid SchuelerAbiturFachPutRequest> faecher;

}
