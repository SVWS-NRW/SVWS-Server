package de.svws_nrw.core.data.schule;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Die Klasse beschreibt einen Teilstandort einer Schule in der Schuldatei. Dies ist eine Adresse der Organisationseinheit.
 * Auch der Hauptstandort ist ein Teilstandort.
 */
@XmlRootElement
@Schema(description = "ein Teilstandort einer Schule in der Schuldatei.")
@TranspilerDTO
public class SchuldateiTeilstandort {

	/** Die ID der Adresse in der Schuldatei. */
	@Schema(description = "die ID der Adresse in der Schuldatei", example = "8")
	public int id = 0;

	/** Die Schulnummer der Organisationseinheit, zu der der Teilstandort gehört. */
	@Schema(description = "die Schulnummer der Organisationseinheit, zu der der Teilstandort gehört", example = "123456")
	public @NotNull String schulnummer = "";

	/** Die Liegenschaftsnummer des Teilstandortes. */
	@Schema(description = "die Liegenschaftsnummer des Teilstandortes", example = "2")
	public int liegenschaft = 0;

	/** Gibt an, ob der Teilstandort der Hauptstandort ist. Ist die Kennzeichnung des Hauptstandortes in der Schuldatei fehlerhaft, ist kein Teilstandort gekennzeichnet. */
	@Schema(description = "gibt an, ob der Teilstandort der Hauptstandort ist. Ist die Kennzeichnung des Hauptstandortes in der Schuldatei fehlerhaft, ist kein Teilstandort gekennzeichnet.",
			example = "false")
	public boolean istHauptstandort = false;

	/** Die Straße mit der Hausnummer des Teilstandortes. */
	@Schema(description = "die Straße mit der Hausnummer des Teilstandortes", example = "Goebenstr. 25")
	public @NotNull String strasse = "";

	/** Die Postleitzahl des Teilstandortes. */
	@Schema(description = "die Postleitzahl des Teilstandortes", example = "59821")
	public @NotNull String postleitzahl = "";

	/** Der Ort des Teilstandortes. */
	@Schema(description = "der Ort des Teilstandortes", example = "Arnsberg")
	public @NotNull String ort = "";

	/** Der Regionalschlüssel des Teilstandortes. */
	@Schema(description = "der Regionalschlüssel des Teilstandortes", example = "059580004004")
	public @NotNull String regionalschluessel = "";

	/** Das Datum, ab dem der Teilstandort gültig ist (ISO 8601, yyyy-MM-dd), oder null. */
	@Schema(description = "das Datum, ab dem der Teilstandort gültig ist (ISO 8601, yyyy-MM-dd), oder null", example = "2001-01-02")
	public String gueltigAb = null;

	/** Das Datum, bis zu dem der Teilstandort gültig ist (ISO 8601, yyyy-MM-dd), oder null. */
	@Schema(description = "das Datum, bis zu dem der Teilstandort gültig ist (ISO 8601, yyyy-MM-dd), oder null", example = "9999-12-31")
	public String gueltigBis = null;

	/**
	 * Leerer Standardkonstruktor.
	 */
	public SchuldateiTeilstandort() {
		// leer
	}

}
