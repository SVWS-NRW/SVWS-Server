package de.svws_nrw.schulen.v1.data;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Die Klasse beschreibt einen Befund, der bei der Validierung der Schuldatei oder ihrer Kataloge
 * festgestellt wurde. Ein Befund bedeutet nicht notwendigerweise einen Fehler in der Schuldatei,
 * sondern kann auch auf eine zu strenge Prüfung hinweisen.
 */
@XmlRootElement
@Schema(description = "ein Befund bei der Validierung der Schuldatei.")
@TranspilerDTO
public class SchuldateiIssue {

	/** Die Schulnummer der Organisationseinheit, bei der der Befund festgestellt wurde. Bei Befunden, die keiner Organisationseinheit zugeordnet sind, ist der Wert leer. */
	@Schema(description = "die Schulnummer der betroffenen Organisationseinheit (leer, wenn der Befund keiner Organisationseinheit zugeordnet ist)", example = "100001")
	public @NotNull String schulnummer = "";

	/** Der Bereich, in dem der Befund festgestellt wurde (z.B. Katalog, Grunddaten, Schulform, Adressen, Merkmale) */
	@Schema(description = "der Bereich, in dem der Befund festgestellt wurde", example = "Merkmale")
	public @NotNull String bereich = "";

	/** Die Beschreibung des Befunds */
	@Schema(description = "die Beschreibung des Befunds")
	public @NotNull String message = "";


	/**
	 * Erstellt einen neuen leeren Befund
	 */
	public SchuldateiIssue() {
		// Die Initialisierung mit Defaults erfolgt direkt über die Attribute
	}


	/**
	 * Erstellt einen neuen Befund mit den übergebenen Werten
	 *
	 * @param schulnummer   die Schulnummer der betroffenen Organisationseinheit (leer, falls keine betroffen ist)
	 * @param bereich       der Bereich, in dem der Befund festgestellt wurde
	 * @param message       die Beschreibung des Befunds
	 */
	public SchuldateiIssue(final @NotNull String schulnummer, final @NotNull String bereich, final @NotNull String message) {
		this.schulnummer = schulnummer;
		this.bereich = bereich;
		this.message = message;
	}

}
