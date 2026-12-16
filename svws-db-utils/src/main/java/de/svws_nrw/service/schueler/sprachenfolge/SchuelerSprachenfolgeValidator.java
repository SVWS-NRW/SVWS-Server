package de.svws_nrw.service.schueler.sprachenfolge;

import org.apache.commons.lang3.Strings;

import de.svws_nrw.asd.data.schueler.Sprachbelegung;
import de.svws_nrw.asd.types.fach.Fach;
import de.svws_nrw.asd.types.fach.Sprachreferenzniveau;
import de.svws_nrw.asd.types.jahrgang.Jahrgaenge;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.ws.rs.core.Response.Status;

/**
 * Dieser Validator prüft die Werte einer Sprachbelegung gegen die Kataloge des Schuljahres und gegen die Abschnitte der Schule.
 * Der Validator greift nicht auf die Datenbank zu.
 */
public final class SchuelerSprachenfolgeValidator {

	/** Die maximale Länge des Sprachkürzels, sie ist durch die Datenbank begrenzt. */
	public static final int MAX_LAENGE_SPRACHE = 2;

	/** Der kleinste zulässige Wert für die Reihenfolge in der Sprachenfolge. */
	public static final int MIN_REIHENFOLGE = 0;

	/** Der größte zulässige Wert für die Reihenfolge in der Sprachenfolge. */
	public static final int MAX_REIHENFOLGE = 8;

	/** Die Anzahl der Abschnitte je Schuljahr, wenn bei der Schule keine Anzahl hinterlegt ist. */
	public static final int STANDARD_ANZAHL_ABSCHNITTE = 2;

	private static final int ERSTER_ABSCHNITT = 1;

	private static final int ZWEITER_ABSCHNITT = 2;

	private static final String SPRACHE_UNZULAESSIG = "Die Sprache mit dem Kürzel %s ist nicht zulässig.";

	private static final String JAHRGANG_UNGUELTIG = "Der ASD-Jahrgang %s ist ungültig.";

	private static final String JAHRGANG_UNGUELTIG_IM_SCHULJAHR = "Der ASD-Jahrgang %s ist im Schuljahr %d ungültig.";

	private static final String REFERENZNIVEAU_UNGUELTIG = "Das Sprachreferenzniveau-Kürzel %s ist ungültig.";

	private static final String REFERENZNIVEAU_UNGUELTIG_IM_SCHULJAHR = "Das Sprachreferenzniveau-Kürzel %s ist im Schuljahr %d ungültig.";

	private static final String ABSCHNITT_AUSSERHALB_BEREICH = "Der Wert %d für %s liegt nicht im zulässigen Bereich von %d bis %d.";

	private static final String BEGINN_NACH_ENDE = "Der AbschnittVon darf nicht nach dem AbschnittBis im selben Jahrgang liegen.";

	private SchuelerSprachenfolgeValidator() {
		// Utility-Klasse
	}

	/**
	 * Prüft, ob das Sprachkürzel im übergebenen Schuljahr eine zulässige Fremdsprache bezeichnet. Groß- und Kleinschreibung werden
	 * dabei nicht beachtet.
	 *
	 * @param sprache     das Sprachkürzel
	 * @param schuljahr   das Schuljahr, in dem die Sprache zulässig sein muss
	 */
	public static void validateSprache(final String sprache, final int schuljahr) {
		final var istZulaessig = Fach.getListFremdsprachenKuerzelAtomar(schuljahr).stream()
				.anyMatch(kuerzel -> Strings.CI.equals(sprache, kuerzel));
		if (!istZulaessig) {
			throw new ApiOperationException(Status.BAD_REQUEST, SPRACHE_UNZULAESSIG.formatted(sprache));
		}
	}

	/**
	 * Prüft den Schlüssel eines ASD-Jahrgangs gegen den Jahrgangs-Katalog des übergebenen Schuljahres.
	 *
	 * @param schluessel  der Schlüssel des ASD-Jahrgangs oder null
	 * @param schuljahr   das Schuljahr, in dem der Jahrgang gültig sein muss
	 */
	public static void validateJahrgang(final String schluessel, final int schuljahr) {
		if (schluessel == null) {
			return;
		}
		final var jahrgang = Jahrgaenge.data().getWertBySchluessel(schluessel);
		if (jahrgang == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, JAHRGANG_UNGUELTIG.formatted(schluessel));
		}
		if (jahrgang.daten(schuljahr) == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, JAHRGANG_UNGUELTIG_IM_SCHULJAHR.formatted(schluessel, schuljahr));
		}
	}

	/**
	 * Prüft den Schlüssel eines Sprachreferenzniveaus gegen den Katalog des übergebenen Schuljahres.
	 *
	 * @param schluessel   der Schlüssel des Sprachreferenzniveaus oder null
	 * @param schuljahr    das Schuljahr, in dem das Sprachreferenzniveau gültig sein muss
	 */
	public static void validateReferenzniveau(final String schluessel, final int schuljahr) {
		if (schluessel == null) {
			return;
		}
		final var niveau = Sprachreferenzniveau.data().getWertBySchluessel(schluessel);
		if (niveau == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, REFERENZNIVEAU_UNGUELTIG.formatted(schluessel));
		}
		if (niveau.daten(schuljahr) == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, REFERENZNIVEAU_UNGUELTIG_IM_SCHULJAHR.formatted(schluessel, schuljahr));
		}
	}

	/**
	 * Prüft, ob der Abschnitt innerhalb der Abschnitte eines Schuljahres der Schule liegt.
	 *
	 * @param abschnitt          der Abschnitt oder null
	 * @param anzahlAbschnitte   die Anzahl der Abschnitte je Schuljahr an der Schule
	 * @param attribut           der Name des Attributs für die Fehlermeldung
	 */
	public static void validateAbschnitt(final Integer abschnitt, final int anzahlAbschnitte, final String attribut) {
		if ((abschnitt == null) || isAbschnittInBereich(abschnitt, anzahlAbschnitte)) {
			return;
		}
		throw new ApiOperationException(Status.BAD_REQUEST,
				ABSCHNITT_AUSSERHALB_BEREICH.formatted(abschnitt, attribut, ERSTER_ABSCHNITT, anzahlAbschnitte));
	}

	/**
	 * Prüft, ob der Beginn der Belegung nicht nach dem Ende der Belegung liegt. Geprüft wird nur, wenn Jahrgang und Abschnitt
	 * von Beginn und Ende gesetzt sind.
	 *
	 * @param daten   die Sprachbelegung
	 */
	public static void validateBelegungszeitraum(final Sprachbelegung daten) {
		if (isBelegungszeitraumVollstaendig(daten) && isBeginnNachEndeImSelbenJahrgang(daten)) {
			throw new ApiOperationException(Status.BAD_REQUEST, BEGINN_NACH_ENDE);
		}
	}

	private static boolean isAbschnittInBereich(final int abschnitt, final int anzahlAbschnitte) {
		return (abschnitt >= ERSTER_ABSCHNITT) && (abschnitt <= anzahlAbschnitte);
	}

	private static boolean isBelegungszeitraumVollstaendig(final Sprachbelegung daten) {
		return (daten.belegungVonJahrgang != null) && (daten.belegungVonAbschnitt != null)
				&& (daten.belegungBisJahrgang != null) && (daten.belegungBisAbschnitt != null);
	}

	private static boolean isBeginnNachEndeImSelbenJahrgang(final Sprachbelegung daten) {
		return Strings.CS.equals(daten.belegungVonJahrgang, daten.belegungBisJahrgang)
				&& (daten.belegungVonAbschnitt == ZWEITER_ABSCHNITT) && (daten.belegungBisAbschnitt == ERSTER_ABSCHNITT);
	}

}
