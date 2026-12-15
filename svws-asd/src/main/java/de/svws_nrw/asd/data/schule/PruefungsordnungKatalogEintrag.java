package de.svws_nrw.asd.data.schule;

import de.svws_nrw.asd.data.CoreTypeDataNurSchulformen;
import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Diese Klasse wird bei der Kommunikation über die Open-API-Schnittstelle verwendet.
 * Sie liefert die Werte für den Katalog der Ausbildungs- und Prüfungsordnungen. Der
 * Schlüssel und das Kürzel entsprechen dem in Schild NRW verwendeten Kürzel der Verordnung.
 * Die Gültigkeit bezieht sich auf das Schuljahr des Eintritts in die Eingangsstufe, die
 * Auslaufdauer gibt an, wie viele Schuljahre die Verordnung darüber hinaus noch angewendet wird.
 */
@XmlRootElement
@Schema(description = "ein Eintrag in dem Katalog der Ausbildungs- und Prüfungsordnungen.")
@TranspilerDTO
public class PruefungsordnungKatalogEintrag extends CoreTypeDataNurSchulformen {

	/** Gesetz- und Verordnungsblatt: Das Jahr, in dem die Verordnung veröffentlicht wurde */
	@Schema(description = "Gesetz- und Verordnungsblatt: das Jahr, in dem die Verordnung veröffentlicht wurde", example = "2026")
	public Integer gvJahr = null;

	/** Gesetz- und Verordnungsblatt: Die Nummer der Ausgabe im Jahr der Veröffentlichung */
	@Schema(description = "Gesetz- und Verordnungsblatt: die Nummer der Ausgabe im Jahr der Veröffentlichung", example = "21")
	public @NotNull String gvNr = "";

	/** Gesetz- und Verordnungsblatt: Die Seitenangaben, ggf. mit Berichtigungen */
	@Schema(description = "Gesetz- und Verordnungsblatt: die Seitenangaben, ggf. mit Berichtigungen", example = "457")
	public @NotNull String gvSeiten = "";

	/** Ein Link zu einer Fassung der Verordnung oder ein leerer String */
	@Schema(description = "ein Link zu einer Fassung der Verordnung oder ein leerer String", example = "https://bass.schule.nrw/20319.htm")
	public @NotNull String link = "";


	/**
	 * Leerer Standardkonstruktor.
	 */
	public PruefungsordnungKatalogEintrag() {
		// leer
	}

}
