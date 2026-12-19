package de.svws_nrw.asd.data.schueler;

import de.svws_nrw.transpiler.TranspilerDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.xml.bind.annotation.XmlRootElement;

/** Zuordnungen und Versetzungsvermerk eines Lernabschnitts für abschnittsweise Abfragen. */
@XmlRootElement
@Schema(description = "Die Zuordnungen und der Versetzungsvermerk eines Lernabschnitts ohne Bemerkungen und Leistungsdaten.")
@TranspilerDTO
public class SchuelerLernabschnittsdatenMinimal {

	/** ID des Lernabschnitts. */
	public long id = -1;

	/** ID des Schülers. */
	public long schuelerID = -1;

	/** ID des Schuljahresabschnitts. */
	public long schuljahresabschnitt = -1;

	/** Aktueller Stand (0) oder Nummer eines früheren Wechselstands. */
	public int wechselNr = 0;

	/** ID des Jahrgangs. */
	public Long jahrgangID;

	/** ID der Klasse. */
	public Long klassenID;

	/** ID der individuellen Folgeklasse des Schülers. */
	public Long folgeklassenID;

	/** ID des Versetzungsvermerks im Schuljahr des Abschnitts oder -1 bei fehlendem oder unbekanntem Vermerk. */
	public long idVersetzungsvermerk = -1;

}
