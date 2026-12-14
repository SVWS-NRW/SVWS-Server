package de.svws_nrw.asd.export.data;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Statistik Ansprechpartner (N05).
 */
@XmlRootElement
@Schema(description = " der Statistik-Ansprechpartner (N05).")
@TranspilerDTO
public class AnsprechpartnerStatistikExport {

	/** Name des Statistik-Ansprechpartners für IT.NRW */
	@Schema(description = "Name des Statistik-Ansprechpartners für IT.NRW", example = "Max Mustermann")
	public String statistikAnsprechpartnerName = "";

	/** Telefonnummer des Statistik-Ansprechpartners für IT.NRW */
	@Schema(description = "Telefonnummer des Statistik-Ansprechpartners für IT.NRW", example = "0211-980500")
	public String statistikAnsprechpartnerTelefon = "";

	/** Email des Statistik-Ansprechpartners für IT.NRW */
	@Schema(description = "Email des Statistik-Ansprechpartners für IT.NRW", example = "Max.Mustermann@musterschule.de")
	public String statistikAnsprechpartnerEmail = "";

	/**
	 * Leerer Standardkonstruktor.
	 */
	public AnsprechpartnerStatistikExport() {
		// leer
	}

}
