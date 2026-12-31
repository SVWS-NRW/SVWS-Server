package de.svws_nrw.core.data.abschluss;

import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

import com.fasterxml.jackson.annotation.JsonIgnore;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Diese Klasse enthält die Beschreibung eines Faches mit Zusatzinformationen,
 * welches zur Abschlussberechnung an der Gesamtschule verwendet wird.
 * Sie ist Bestandteil der JSON-API für die Abschlussberechnung.
 */
@XmlRootElement
@Schema(description = "die Fachinformationen eines Faches für die Abschlussberechnung.")
@TranspilerDTO
public class AbschlussFach {

	/**
	 * Das Kürzel, unter dem das Fach in der Abschlussberechnung gewertet wird. Dies ist in der Regel das Statistikkürzel. Das Fach des
	 * Wahlpflichtunterrichts wird unabhängig von dem Fach als WP (Gesamtschule) bzw. WP1 (Realschule) angegeben, die Lernbereichsnoten
	 * als LBNW und LBAL.
	 */
	@Schema(description = "Das Kürzel, unter dem das Fach in der Abschlussberechnung gewertet wird, z.B. D, WP bzw. WP1 für das Fach des "
			+ "Wahlpflichtunterrichts oder LBNW für eine Lernbereichsnote", example = "D")
	public @NotNull String kuerzel = "";

	/** Das Kürzel, unter dem das Fach an der Schule geführt wird, oder null, wenn dies nicht bekannt ist */
	@Schema(description = "Das Kürzel, unter dem das Fach an der Schule geführt wird, oder null, wenn dies nicht bekannt ist", example = "F")
	public String kuerzelSchule = null;

	/** Das Statistikkürzel des Faches oder null, wenn dies nicht bekannt ist */
	@Schema(description = "Das Statistikkürzel des Faches oder null, wenn dies nicht bekannt ist", example = "F7")
	public String kuerzelStatistik = null;

	/** Die Bezeichnung des Faches */
	@Schema(defaultValue = "", description = "Die Bezeichnung des Faches", example = "Deutsch")
	public String bezeichnung = null;

	/** Die Note, die in dem Fach erteilt wurde */
	@Schema(description = "Die Note in dem Fach", example = "2")
	public int note = -1;

	/** Gibt an, ob das Fach eine Fremdsprache ist oder nicht */
	@Schema(defaultValue = "false", description = "Gibt an, ob das Fach eine Fremdsprache ist oder nicht", example = "false")
	public Boolean istFremdsprache = false;

	/** Die Position der Fremdsprache in der Sprachenfolge des Schülers (z.B. 2 für die zweite Fremdsprache) oder null, wenn keine bekannt ist */
	@Schema(description = "Die Position der Fremdsprache in der Sprachenfolge des Schülers oder null, wenn keine bekannt ist", example = "2")
	public Integer positionSprachenfolge = null;

	/**
	 * Die Kursart des Faches. An der Gesamtschule ist dies die Art der Leistungsdifferenzierung (E-Kurs, G-Kurs oder leer bei sonstigen
	 * Kursen), an der Realschule das Kürzel der zulässigen Kursart (z.B. PUK oder WP1NT).
	 */
	@Schema(description = "Die Kursart des Faches. An der Gesamtschule die Art der Leistungsdifferenzierung (E, G oder leer), "
			+ "an der Realschule das Kürzel der zulässigen Kursart", example = "G")
	public String kursart = "";

	/** Gibt an, ob eine nicht ausreichende Leistung gemahnt wurde (§ 50 Abs. 4 SchulG) oder null, wenn dies nicht bekannt ist */
	@Schema(description = "Gibt an, ob eine nicht ausreichende Leistung gemahnt wurde oder null, wenn dies nicht bekannt ist", example = "false")
	public Boolean istGemahnt = null;

	/** Die Note des Faches im Halbjahreszeugnis desselben Schuljahres oder null, wenn keine angegeben ist */
	@Schema(description = "Die Note des Faches im Halbjahreszeugnis desselben Schuljahres oder null, wenn keine angegeben ist", example = "4")
	public Integer noteHalbjahr = null;

	/** Gibt an, ob das Fach als Ausgleich genutzt wurde oder nicht. */
	@JsonIgnore
	public Boolean ausgleich = false;

	/** Gibt an, ob in diesem Fach ein Defizit ausgeglichen wurde. */
	@JsonIgnore
	public Boolean ausgeglichen = false;

	/**
	 * Leerer Standardkonstruktor.
	 */
	public AbschlussFach() {
		// leer
	}

}
