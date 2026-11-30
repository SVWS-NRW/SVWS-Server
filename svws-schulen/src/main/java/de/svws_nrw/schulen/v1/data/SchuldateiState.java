package de.svws_nrw.schulen.v1.data;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Die Klasse beschreibt den Datenstand der Schuldatei, d.h. wann die beiden JSON-Dateien
 * (Schuldatei und Kataloge) vom Webservice abgerufen wurden und welche Hashwerte sie haben.
 * Sie wird für die in den Ressourcen mitgelieferten Dateien und für abgerufene Dateien
 * verwendet, um zu entscheiden, welcher Datenstand der aktuellere ist.
 */
@XmlRootElement
@Schema(description = "der Datenstand der Schuldatei (Abrufzeitpunkt und Hashwerte der beiden JSON-Dateien).")
@TranspilerDTO
public class SchuldateiState {

	/** Der Zeitpunkt des Abrufs der Dateien beim Webservice als Zeitstempel in UTC (Format yyyy-MM-dd HH:mm:ss.SSS) */
	@Schema(description = "der Zeitpunkt des Abrufs der Dateien beim Webservice als Zeitstempel in UTC (Format yyyy-MM-dd HH:mm:ss.SSS)", example = "2026-11-26 19:36:29.000")
	public @NotNull String timestamp = "";

	/** Der SHA-256-Hashwert (Hex-Schreibweise) des JSON-Textes der Schuldatei */
	@Schema(description = "der SHA-256-Hashwert (Hex-Schreibweise) des JSON-Textes der Schuldatei")
	public @NotNull String hashSchuldatei = "";

	/** Der SHA-256-Hashwert (Hex-Schreibweise) des JSON-Textes der Kataloge der Schuldatei */
	@Schema(description = "der SHA-256-Hashwert (Hex-Schreibweise) des JSON-Textes der Kataloge der Schuldatei")
	public @NotNull String hashSchuldateiKataloge = "";


	/**
	 * Erstellt einen neuen leeren Datenstand
	 */
	public SchuldateiState() {
		// Die Initialisierung mit Defaults erfolgt direkt über die Attribute
	}


	/**
	 * Erstellt einen neuen Datenstand mit den übergebenen Werten
	 *
	 * @param timestamp                der Zeitpunkt des Abrufs als Zeitstempel in UTC (Format yyyy-MM-dd HH:mm:ss.SSS)
	 * @param hashSchuldatei           der SHA-256-Hashwert des JSON-Textes der Schuldatei
	 * @param hashSchuldateiKataloge   der SHA-256-Hashwert des JSON-Textes der Kataloge
	 */
	public SchuldateiState(final @NotNull String timestamp, final @NotNull String hashSchuldatei, final @NotNull String hashSchuldateiKataloge) {
		this.timestamp = timestamp;
		this.hashSchuldatei = hashSchuldatei;
		this.hashSchuldateiKataloge = hashSchuldateiKataloge;
	}

}
