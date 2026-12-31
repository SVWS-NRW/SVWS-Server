package de.svws_nrw.core.abschluss.rs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import de.svws_nrw.core.data.abschluss.AbschlussErgebnis;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Diese Klasse beschreibt einen Testfall für die Abschlussberechnung an der Realschule mit einem Notenbild und den
 * erwarteten Ergebnissen. Ergebnisse, die nicht angegeben sind, werden nicht geprüft.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@XmlRootElement(name = "RSAbschlussTestfall")
public class RSAbschlussTestfall {

	/** Das Notenbild */
	@JsonProperty("input")
	public AbschlussFaecher input;

	/** Gibt an, ob bei der Versetzung nicht gemahnte Leistungen unberücksichtigt bleiben können */
	@JsonProperty("mahnungenBeruecksichtigen")
	public boolean mahnungenBeruecksichtigen = true;

	/** Das erwartete Ergebnis für die Versetzung */
	@JsonProperty("Versetzung")
	public AbschlussErgebnis versetzung;

	/** Das erwartete Ergebnis für den Ersten Schulabschluss */
	@JsonProperty("ESA")
	public AbschlussErgebnis esa;

	/** Das erwartete Ergebnis für den Erweiterten Ersten Schulabschluss */
	@JsonProperty("EESA")
	public AbschlussErgebnis eesa;

	/** Das erwartete Ergebnis für den Mittleren Schulabschluss */
	@JsonProperty("MSA")
	public AbschlussErgebnis msa;

	/** Das erwartete Ergebnis für die Berechtigung zum Besuch der gymnasialen Oberstufe */
	@JsonProperty("MSA_Q")
	public AbschlussErgebnis msaQ;

}
