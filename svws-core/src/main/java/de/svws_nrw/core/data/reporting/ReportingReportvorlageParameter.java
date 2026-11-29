package de.svws_nrw.core.data.reporting;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.core.types.reporting.ReportingReportvorlageParameterTyp;
import de.svws_nrw.core.types.reporting.ReportingUIKomponentenTyp;
import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Eine Klasse, deren Objekte an ein HTML-Template übergeben werden, damit diese das Report-Parameter-Objekt mit dem angegebenen Namen und dem
 * zugehörigen Wert erhalten.
 * Anmerkung: Die Angabe des Typs und die Verwendung des Typs String für den Wert ist darauf zurückzuführen, dass weder die Verwendung von
 * Vererbung (Basis-Klasse und abgeleitet typisierte Klassen) noch die Verwendung einer generischen Klasse eine zuverlässige Serialisierung/Deserialisierung
 * ermöglichten. (Ergebnis einer Review mit Projektleitung).
 */
@XmlRootElement
@Schema(description = "Eine Klasse, deren Objekte an ein HTML-Template übergeben werden, damit diese das Vorlage-Parameter-Objekt mit dem angegebenen Namen und dem zugehörigen Wert erhalten.")
@TranspilerDTO
public class ReportingReportvorlageParameter {

	/** Der Name des Vorlage-Parameters, wie er später im HTML-Template verwendet wird. */
	@Schema(description = "Der Name des Vorlage-Parameters, wie er später im HTML-Template verwendet wird.")
	public @NotNull String name = "";

	/** Die Bezeichnung des Vorlage-Parameters, wie er später in der Anzeige der GUI oder an ähnlichen Stellen dargestellt werden soll. */
	@Schema(description = "Die Bezeichnung des Vorlage-Parameters, wie er später in der Anzeige der GUI oder an ähnlichen Stellen dargestellt werden soll.")
	public @NotNull String bezeichnung = "";

	/** Der Typ des Wertes des Vorlage-Parameters. */
	@Schema(description = "Der Wert des Vorlage-Parameters.")
	public int typ = ReportingReportvorlageParameterTyp.UNDEFINED.getId();

	/** Der Wert des Vorlage-Parameters. */
	@Schema(description = "Der Wert des Vorlage-Parameters.")
	public @NotNull String wert = "";

	/** Die erlaubten Werte eines Optionsparameters. Leer = freie Eingabe gemäß Typ. */
	@Schema(description = "Die erlaubten Werte eines Optionsparameters. Leer = freie Eingabe gemäß Typ.")
	public @NotNull List<ReportingReportvorlageParameterOption> optionen = new ArrayList<>();

	/** Gibt an, ob der Parameter in der UI sichtbar sein soll. */
	@Schema(description = "Gibt an, ob der Parameter in der UI sichtbar sein soll.")
	public @NotNull boolean uiIstSichtbar = true;

	/** Der Typ der UI-Komponente (z.B. 'checkbox', 'input', 'select', 'textarea', 'numberpicker', 'datepicker'). */
	@Schema(description = "Der Typ der UI-Komponente (z.B. 'checkbox', 'input', 'select', 'textarea', 'numberpicker', 'datepicker').")
	public int uiKomponentenTyp = ReportingUIKomponentenTyp.UNDEFINED.getId();

	/** Die Anzahl der Grid-Spalten, die der Parameter in der UI einnehmen soll. */
	@Schema(description = "Die Anzahl der Grid-Spalten, die der Parameter in der UI einnehmen soll.")
	public int uiAnzahlSpalten = 1;

	/** Der mindestens erforderliche ServerMode (stable|beta|alpha|dev), damit der Parameter in der UI verfügbar ist. Leer = in allen Modi verfügbar. */
	@Schema(description = "Der mindestens erforderliche ServerMode (stable|beta|alpha|dev), damit der Parameter in der UI verfügbar ist. Leer = in allen Modi verfügbar.")
	public @NotNull String uiErforderlicherServerMode = "";

	/** Die IDs der Benutzerkompetenzen (OR-verknüpft), die zur Nutzung des Parameters erforderlich sind. Leer = keine Kompetenz erforderlich. */
	@Schema(description = "Die IDs der Benutzerkompetenzen (OR-verknüpft), die zur Nutzung des Parameters erforderlich sind. Leer = keine Kompetenz erforderlich.")
	public @NotNull List<Long> uiErforderlicheKompetenzen = new ArrayList<>();

	/**
	 * Konstruktor für die Klasse.
	 */
	public ReportingReportvorlageParameter() {
		super();
	}

}
