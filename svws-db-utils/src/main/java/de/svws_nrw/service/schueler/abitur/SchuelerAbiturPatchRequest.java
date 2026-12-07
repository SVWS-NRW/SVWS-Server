package de.svws_nrw.service.schueler.abitur;

import org.openapitools.jackson.nullable.JsonNullable;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Patch-Request-DTO für die Abiturdaten eines Schülers ohne die Fächer. Nur gesetzte Attribute werden geändert, unbekannte abgelehnt.
 */
public final class SchuelerAbiturPatchRequest {

	/** Die ID des Schuljahresabschnitts, in dem die Abiturprüfung stattfindet. */
	@Schema(description = "die ID des Schuljahresabschnitts, in dem die Abiturprüfung stattfindet", example = "42")
	public JsonNullable<@NotNull Long> idSchuljahresabschnitt = JsonNullable.undefined();

	/** Die Summe der Fehlstunden. */
	@Schema(description = "die Summe der Fehlstunden", example = "12")
	public JsonNullable<@Min(0) Integer> fehlstundenSumme = JsonNullable.undefined();

	/** Die Summe der unentschuldigten Fehlstunden. */
	@Schema(description = "die Summe der unentschuldigten Fehlstunden", example = "2")
	public JsonNullable<@Min(0) Integer> fehlstundenSummeUnentschuldigt = JsonNullable.undefined();

	/** Das Fach der Facharbeit (nur Berufliches Gymnasium). */
	@Schema(description = "das Fach der Facharbeit (nur Berufliches Gymnasium)", example = "Deutsch")
	public JsonNullable<@Size(max = 130) String> facharbeitFach = JsonNullable.undefined();

	/** Die Notenpunkte der Facharbeit (nur Berufliches Gymnasium). */
	@Schema(description = "die Notenpunkte der Facharbeit (nur Berufliches Gymnasium)", example = "11")
	public JsonNullable<@Min(0) @Max(15) Integer> facharbeitNotenpunkte = JsonNullable.undefined();

	/** Das Thema des Projektkurses, am Beruflichen Gymnasium das Thema der Facharbeit. */
	@Schema(description = "das Thema des Projektkurses, am Beruflichen Gymnasium das Thema der Facharbeit", example = "Erneuerbare Energien")
	public JsonNullable<@Size(max = 255) String> projektkursThema = JsonNullable.undefined();

	/** Gibt an, ob die zweite Fremdsprache aus der Sekundarstufe I manuell geprüft wurde. */
	@Schema(description = "gibt an, ob die zweite Fremdsprache aus der Sekundarstufe I manuell geprüft wurde", example = "false")
	public JsonNullable<Boolean> fremdspracheSekIManuellGeprueft = JsonNullable.undefined();

	/** Block I: die Anzahl der eingebrachten Kurse. */
	@Schema(description = "Block I: die Anzahl der eingebrachten Kurse", example = "38")
	public JsonNullable<@Min(0) @Max(40) Integer> block1AnzahlKurse = JsonNullable.undefined();

	/** Block I: die Anzahl der eingebrachten Defizite. */
	@Schema(description = "Block I: die Anzahl der eingebrachten Defizite", example = "3")
	public JsonNullable<@Min(0) @Max(40) Integer> block1DefiziteGesamt = JsonNullable.undefined();

	/** Block I: die Anzahl der Defizite in den Leistungskursen. */
	@Schema(description = "Block I: die Anzahl der Defizite in den Leistungskursen", example = "1")
	public JsonNullable<@Min(0) @Max(8) Integer> block1DefiziteLK = JsonNullable.undefined();

	/** Block I: die Anzahl der Kurse mit 0 Punkten. */
	@Schema(description = "Block I: die Anzahl der Kurse mit 0 Punkten", example = "0")
	public JsonNullable<@Min(0) @Max(40) Integer> block1Defizite0Punkte = JsonNullable.undefined();

	/** Block I: die normierte Punktsumme. */
	@Schema(description = "Block I: die normierte Punktsumme", example = "420")
	public JsonNullable<@Min(0) @Max(600) Integer> block1PunktSummeNormiert = JsonNullable.undefined();

	/** Block I: der Notenpunktdurchschnitt der eingebrachten Kurse. */
	@Schema(description = "Block I: der Notenpunktdurchschnitt der eingebrachten Kurse", example = "10.5")
	public JsonNullable<@DecimalMin("0") @DecimalMax("15") Double> block1NotenpunkteDurchschnitt = JsonNullable.undefined();

	/** Block I: die Summe der Notenpunkte aus den Grundkursen. */
	@Schema(description = "Block I: die Summe der Notenpunkte aus den Grundkursen", example = "300")
	public JsonNullable<@Min(0) @Max(600) Integer> block1PunktSummeGK = JsonNullable.undefined();

	/** Block I: die Summe der Notenpunkte aus den Leistungskursen. */
	@Schema(description = "Block I: die Summe der Notenpunkte aus den Leistungskursen", example = "180")
	public JsonNullable<@Min(0) @Max(600) Integer> block1PunktSummeLK = JsonNullable.undefined();

	/** Block I: die Zulassung zur Abiturprüfung (+: zugelassen, -: nicht zugelassen, R: freiwilliger Rücktritt). */
	@Schema(description = "Block I: die Zulassung zur Abiturprüfung (+: zugelassen, -: nicht zugelassen, R: freiwilliger Rücktritt)", example = "+")
	public JsonNullable<@Pattern(regexp = "[+\\-R]") String> block1Zulassung = JsonNullable.undefined();

	/** Die Art der besonderen Lernleistung (K: keine, P: Projektkurs, E: extern). */
	@Schema(description = "die Art der besonderen Lernleistung (K: keine, P: Projektkurs, E: extern)", example = "K")
	public JsonNullable<@Pattern(regexp = "[KPE]") String> besondereLernleistungArt = JsonNullable.undefined();

	/** Die Notenpunkte der besonderen Lernleistung in einfacher Wertung. */
	@Schema(description = "die Notenpunkte der besonderen Lernleistung in einfacher Wertung", example = "13")
	public JsonNullable<@Min(0) @Max(15) Integer> besondereLernleistungNotenpunkte = JsonNullable.undefined();

	/** Das Thema der besonderen Lernleistung. */
	@Schema(description = "das Thema der besonderen Lernleistung", example = "Jugend forscht")
	public JsonNullable<@Size(max = 255) String> besondereLernleistungThema = JsonNullable.undefined();

	/** Block II: die Punktsumme aus den Abiturprüfungen. */
	@Schema(description = "Block II: die Punktsumme aus den Abiturprüfungen", example = "210")
	public JsonNullable<@Min(0) @Max(900) Integer> block2PunktSumme = JsonNullable.undefined();

	/** Block II: die Anzahl der Defizite. */
	@Schema(description = "Block II: die Anzahl der Defizite", example = "1")
	public JsonNullable<@Min(0) @Max(8) Integer> block2DefiziteGesamt = JsonNullable.undefined();

	/** Block II: die Anzahl der Defizite in den Leistungskursfächern. */
	@Schema(description = "Block II: die Anzahl der Defizite in den Leistungskursfächern", example = "0")
	public JsonNullable<@Min(0) @Max(2) Integer> block2DefiziteLK = JsonNullable.undefined();

	/** Gibt an, ob die Abiturprüfung bestanden wurde. */
	@Schema(description = "gibt an, ob die Abiturprüfung bestanden wurde", example = "true")
	public JsonNullable<Boolean> hatBestanden = JsonNullable.undefined();

	/** Die Abiturnote. */
	@Schema(description = "die Abiturnote", example = "2,1")
	public JsonNullable<@Pattern(regexp = "[1-3](,[0-9])?|4(,0)?") String> note = JsonNullable.undefined();

	/** Die Gesamtpunktzahl aus beiden Blöcken. */
	@Schema(description = "die Gesamtpunktzahl aus beiden Blöcken", example = "630")
	public JsonNullable<@Min(0) @Max(900) Integer> gesamtPunkte = JsonNullable.undefined();

	/** Die Gesamtpunktzahl, ab der eine bessere Note erreicht würde. */
	@Schema(description = "die Gesamtpunktzahl, ab der eine bessere Note erreicht würde", example = "643")
	public JsonNullable<@Min(0) @Max(900) Integer> verbesserungAbPunktzahl = JsonNullable.undefined();

	/** Die Anzahl der Punkte, die zur nächstbesseren Note fehlen. */
	@Schema(description = "die Anzahl der Punkte, die zur nächstbesseren Note fehlen", example = "13")
	public JsonNullable<@Min(0) @Max(900) Integer> verbesserungBenoetigtePunkte = JsonNullable.undefined();

}
