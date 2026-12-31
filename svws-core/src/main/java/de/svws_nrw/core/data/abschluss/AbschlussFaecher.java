package de.svws_nrw.core.data.abschluss;

import java.util.List;
import java.util.ArrayList;

import de.svws_nrw.transpiler.TranspilerDTO;
import jakarta.xml.bind.annotation.XmlRootElement;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse enthält die Beschreibung aller Fächer mit Zusatzinformationen,
 * welches zur Abschlussberechnung an der Gesamtschule verwendet werden.
 * Sie ist Bestandteil der JSON-API für die Abschlussberechnung.
 */
@XmlRootElement
@Schema(description = "Die Fachinformationen für eine Abschlussberechnung")
@TranspilerDTO
public class AbschlussFaecher {

	/** Die ID des Schülers oder null, wenn die Daten keinem Schüler zugeordnet sind */
	@Schema(description = "Die ID des Schülers oder null, wenn die Daten keinem Schüler zugeordnet sind", example = "4711")
	public Long idSchueler = null;

	/** Gibt das Schuljahr an, in welchem die Abschlussberechnung durchgeführt werden soll. */
	@Schema(description = "Das Schuljahr, in welchem die Abschlussberechnung durchgeführt werden soll", example = "2020")
	public int schuljahr;

	/** Gibt den Abschnitt in des Schuljahres an, in welchem die Abschlussberechnung durchgeführt werden soll. */
	@Schema(description = "Der Lernabschnitt des Schuljahres, in welchem die Abschlussberechnung durchgeführt werden soll", example = "2")
	public int abschnitt;

	/** Gibt den Jahrgang an, für den die Abschlussberechnung durchgeführt werden soll. */
	@Schema(description = "Der Jahrgang für den die Abschlussberechnung erstellt werden soll, im allgemeinen 10 - alles andere wird als voriger Jahrgang gewertet",
			example = "10")
	public String jahrgang;

	/** Das Kürzel der Schulgliederung, welche den Bildungsgang des Schülers angibt (z.B. H, R, GY, GR, ER, GY8, GY9), oder null, wenn keine angegeben ist */
	@Schema(description = "Das Kürzel der Schulgliederung, welche den Bildungsgang des Schülers angibt, oder null, wenn keine angegeben ist", example = "GY9")
	public String schulgliederung = null;

	/** Gibt an, ob der Schüler zieldifferent unterrichtet wird, oder null, wenn dies nicht bekannt ist */
	@Schema(description = "Gibt an, ob der Schüler zieldifferent unterrichtet wird, oder null, wenn dies nicht bekannt ist", example = "false")
	public Boolean istZieldifferent = null;

	/** Der Typ der Klasse 10 an der Hauptschule (A oder B, § 14 Abs. 3 APO-S I) oder null, wenn dieser nicht bekannt ist oder es keinen gibt */
	@Schema(description = "Der Typ der Klasse 10 an der Hauptschule (A oder B) oder null, wenn dieser nicht bekannt ist oder es keinen gibt", example = "B")
	public String typKlasse10 = null;

	/** Gibt an, ob der Jahrgang wiederholt wird, oder null, wenn dies nicht bekannt ist */
	@Schema(description = "Gibt an, ob der Jahrgang wiederholt wird, oder null, wenn dies nicht bekannt ist", example = "false")
	public Boolean istWiederholung = null;

	/** Gibt an, ob der Schüler volljährig ist, oder null, wenn dies nicht bekannt ist */
	@Schema(description = "Gibt an, ob der Schüler volljährig ist, oder null, wenn dies nicht bekannt ist", example = "false")
	public Boolean istVolljaehrig = null;

	/** Die ID des höchsten allgemeinbildenden Abschlusses, der bereits vor diesem Lernabschnitt erworben wurde, oder null, wenn keiner bekannt ist */
	@Schema(description = "Die ID des höchsten allgemeinbildenden Abschlusses, der bereits vor diesem Lernabschnitt erworben wurde, oder null, "
			+ "wenn keiner bekannt ist", example = "null")
	public Long idAbschlussBisher = null;

	/** Eine Liste der einzelnen Fächer, die für die Abschlussberechnung genutzt werden sollen. */
	@Schema(description = "Die Fachinformationen")
	public @NotNull List<AbschlussFach> faecher = new ArrayList<>();

	/**
	 * Leerer Standardkonstruktor.
	 */
	public AbschlussFaecher() {
		// leer
	}

}
