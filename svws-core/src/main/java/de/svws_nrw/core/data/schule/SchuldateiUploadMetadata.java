package de.svws_nrw.core.data.schule;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Die Klasse beschreibt die Metadaten beim Hochladen einer Schuldatei, welche zuvor außerhalb des Servers vom Webservice
 * abgerufen wurde. Die Metadaten stehen in einem Framed Octet-Stream vor den Binärdaten. Diese bestehen aus dem
 * JSON-Text der Konten, direkt gefolgt von dem JSON-Text der Kataloge (jeweils in UTF-8).
 */
@XmlRootElement
@Schema(description = "die Metadaten beim Hochladen einer Schuldatei.")
@TranspilerDTO
public class SchuldateiUploadMetadata {

	/** Der Abrufzeitpunkt (UTC) der Dateien beim Webservice. */
	@Schema(description = "der Abrufzeitpunkt (UTC, Format yyyy-MM-dd HH:mm:ss.SSS) der Dateien beim Webservice", example = "2026-11-26 19:36:29.000")
	public @NotNull String timestamp = "";

	/** Die Länge des JSON-Textes der Konten in Bytes. Der Rest der Binärdaten ist der JSON-Text der Kataloge. */
	@Schema(description = "die Länge des JSON-Textes der Konten in Bytes. Der Rest der Binärdaten ist der JSON-Text der Kataloge.", example = "30598590")
	public long lengthKonten = 0;

	/**
	 * Leerer Standardkonstruktor.
	 */
	public SchuldateiUploadMetadata() {
		// leer
	}

}
