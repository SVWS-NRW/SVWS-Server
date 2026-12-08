package de.svws_nrw.service.schueler.sprachpruefung;

import de.svws_nrw.asd.types.Note;
import de.svws_nrw.core.types.fach.Sprachpruefungniveau;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.ws.rs.core.Response.Status;

/**
 * Dieser Validator prüft die Werte einer Sprachprüfung gegen die Kataloge des Schuljahres. Die Sprache wird nicht gegen einen
 * Katalog geprüft. Jahrgang und Referenzniveau prüft der SchuelerSprachenfolgeValidator. Der Validator greift nicht auf die
 * Datenbank zu.
 */
public final class SchuelerSprachpruefungValidator {

	/** Die maximale Länge des Sprachkürzels, sie ist durch die Datenbank begrenzt. */
	static final int MAX_LAENGE_SPRACHE = 2;

	/** Die maximale Länge der Zeugnisbezeichnung, sie ist durch die Datenbank begrenzt. */
	static final int MAX_LAENGE_ZEUGNISBEZEICHNUNG = 255;

	/** Die beste zulässige Note einer Sprachprüfung. */
	static final int MIN_NOTE = 1;

	/** Die schlechteste zulässige Note einer Sprachprüfung. */
	static final int MAX_NOTE = 6;

	private static final String ANSPRUCHSNIVEAU_UNGUELTIG = "Das Anspruchsniveau mit der ID %d ist ungültig.";

	private static final String NOTE_UNGUELTIG = "Die Note %d ist ungültig.";

	private static final String NOTE_UNGUELTIG_IM_SCHULJAHR = "Die Note %d ist im Schuljahr %d ungültig.";

	private SchuelerSprachpruefungValidator() {
		// Utility-Klasse
	}

	/**
	 * Prüft, ob die ID ein Anspruchsniveau einer Sprachprüfung bezeichnet.
	 *
	 * @param idAnspruchsniveau   die ID des Anspruchsniveaus oder null
	 */
	public static void validateAnspruchsniveau(final Integer idAnspruchsniveau) {
		if ((idAnspruchsniveau != null) && (Sprachpruefungniveau.getByID(idAnspruchsniveau) == null)) {
			throw new ApiOperationException(Status.BAD_REQUEST, ANSPRUCHSNIVEAU_UNGUELTIG.formatted(idAnspruchsniveau));
		}
	}

	/**
	 * Prüft, ob die Note eine Note der Sekundarstufe I bezeichnet, die im übergebenen Schuljahr gültig ist.
	 *
	 * @param note        die Note oder null
	 * @param schuljahr   das Schuljahr, in dem die Note gültig sein muss
	 */
	public static void validateNote(final Integer note, final int schuljahr) {
		if (note == null) {
			return;
		}
		final var noteSekI = Note.fromNoteSekI(note);
		if (noteSekI == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, NOTE_UNGUELTIG.formatted(note));
		}
		if (noteSekI.daten(schuljahr) == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, NOTE_UNGUELTIG_IM_SCHULJAHR.formatted(note, schuljahr));
		}
	}

}
