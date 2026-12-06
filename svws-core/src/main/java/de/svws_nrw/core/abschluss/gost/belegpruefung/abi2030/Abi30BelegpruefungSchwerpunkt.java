package de.svws_nrw.core.abschluss.gost.belegpruefung.abi2030;

import de.svws_nrw.core.abschluss.gost.AbiturdatenManager;
import de.svws_nrw.core.abschluss.gost.GostBelegpruefung;
import de.svws_nrw.core.abschluss.gost.GostBelegpruefungsArt;
import de.svws_nrw.core.abschluss.gost.GostBelegungsfehler;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse enthält die Belegprüfungen bezüglich eines möglichen Schwerpunktes eines Schüler
 * im naturwissenschaftlichen oder sprachlichen Bereich für die Prüfung der EF1 bzw.
 * für die Gesamtprüfungen.
 *
 * Die Prüfung gilt für das Abitur ab 2030 nach der APO-GOSt (2027).
 */
public final class Abi30BelegpruefungSchwerpunkt extends GostBelegpruefung {

	/** Gibt an, ob bei der Prüfung herausgekommen ist, dass nur ein fremdsprachlicher Schwerpunkt vorliegt */
	private boolean _hatNurSchwerpunktFS = false;

	/** Gibt an, ob bei der Prüfung herausgekommen ist, dass nur ein naturwissenschaftlicher Schwerpunkt vorliegt */
	private boolean _hatNurSchwerpunktNW = false;



	/**
	 * Erstellt eine neue Belegprüfung für den Schwerpunkt.
	 *
	 * @param manager            der Daten-Manager für die Abiturdaten
	 * @param pruefungsArt       die Art der durchzuführenden Prüfung (z.B. EF.1 oder GESAMT)
	 * @param pruefungSprachen   das Ergebnis für die Belegprüfung der Sprachen
	 * @param pruefungNawi       das Ergebnis für die Belegprüfung der Naturwissenschaften
	 */
	public Abi30BelegpruefungSchwerpunkt(final @NotNull AbiturdatenManager manager, final @NotNull GostBelegpruefungsArt pruefungsArt,
			final @NotNull Abi30BelegpruefungFremdsprachen pruefungSprachen, final @NotNull Abi30BelegpruefungNaturwissenschaften pruefungNawi) {
		super(manager, pruefungsArt, pruefungSprachen, pruefungNawi);
	}


	@Override
	protected void init() {
		// Keine Initialisierung notwendig
	}




	@Override
	protected void pruefeEF1() {
		final @NotNull Abi30BelegpruefungFremdsprachen pruefungSprachen = ((@NotNull Abi30BelegpruefungFremdsprachen) pruefungen_vorher[0]);
		final @NotNull Abi30BelegpruefungNaturwissenschaften pruefungNawi = ((@NotNull Abi30BelegpruefungNaturwissenschaften) pruefungen_vorher[1]);

		// Prüfe, ob insgesamt so viele Fremdsprachen und Naturwissenschaften gewählt wurden, dass zunächst kein Schwerpunkt vorliegt.
		// Dann liegt kein Belegungsfehler vor.
		if ((pruefungSprachen.getAnzahlDurchgehendSchritflichBelegt() >= 2)
				&& (pruefungNawi.getAnzahlDurchgehendBelegt() >= 2) && (pruefungNawi.getAnzahlDurchgehendSchritflichBelegt() >= 1)) {
			return;
		}

		// Prüfe, ob ein sprachlicher Schwerpunkt vorliegt
		if (pruefungSprachen.getAnzahlDurchgehendSchritflichBelegt() >= 2) {
			addFehler(GostBelegungsfehler.GOST30_NW_FS_12_INFO);
			_hatNurSchwerpunktFS = true;
			return;
		}

		// Prüfe, ob ein naturwissenschaftlicher Schwerpunkt vorliegt
		if ((pruefungNawi.getAnzahlDurchgehendBelegt() >= 2) && (pruefungNawi.getAnzahlDurchgehendSchritflichBelegt() >= 1)) {
			addFehler(GostBelegungsfehler.GOST30_NW_FS_13_INFO);
			_hatNurSchwerpunktNW = true;
			return;
		}

		// Es wurden zu wenig Fremdsprachen und Naturwissenschaften belegt -> Belegungsfehler
		addFehler(GostBelegungsfehler.GOST30_NW_FS_10);
	}




	@Override
	protected void pruefeGesamt() {
		final @NotNull Abi30BelegpruefungFremdsprachen pruefungSprachen = ((@NotNull Abi30BelegpruefungFremdsprachen) pruefungen_vorher[0]);
		final @NotNull Abi30BelegpruefungNaturwissenschaften pruefungNawi = ((@NotNull Abi30BelegpruefungNaturwissenschaften) pruefungen_vorher[1]);

		// Prüfe, ob insgesamt so viele Fremdsprachen und Naturwissenschaften gewählt wurden, dass zunächst kein Schwerpunkt vorliegt.
		// Dann liegt kein Belegungsfehler vor.
		if ((pruefungSprachen.getAnzahlDurchgehendSchritflichBelegt() >= 2)
				&& (pruefungNawi.getAnzahlDurchgehendBelegt() >= 2) && (pruefungNawi.getAnzahlDurchgehendSchritflichBelegt() >= 1)) {
			return;
		}

		// Prüfe, ob ein sprachlicher Schwerpunkt vorliegt
		if (pruefungSprachen.getAnzahlDurchgehendSchritflichBelegt() >= 2) {
			addFehler(GostBelegungsfehler.GOST30_NW_FS_12_INFO);
			_hatNurSchwerpunktFS = true;
			return;
		}

		// Prüfe, ob ein naturwissenschaftlicher Schwerpunkt vorliegt
		if ((pruefungNawi.getAnzahlDurchgehendBelegt() >= 2) && (pruefungNawi.getAnzahlDurchgehendSchritflichBelegt() >= 1)) {
			addFehler(GostBelegungsfehler.GOST30_NW_FS_13_INFO);
			_hatNurSchwerpunktNW = true;
			return;
		}

		// Es wurden zu wenig Fremdsprachen und Naturwissenschaften belegt -> Belegungsfehler
		addFehler(GostBelegungsfehler.GOST30_NW_FS_10);
	}


	/**
	 * Gibt zurück, ob die Prüfung ergeben hat, dass nur ein fremdsprachlicher Schwerpunkt vorliegt
	 *
	 * @return true, wenn nur ein fremdsprachlicher Schwerpunkt vorliegt, ansonsten false
	 */
	public boolean hatNurSchwerpunktFS() {
		return _hatNurSchwerpunktFS;
	}


	/**
	 * Gibt zurück, ob die Prüfung ergeben hat, dass nur ein naturwissenschaftlicher Schwerpunkt vorliegt
	 *
	 * @return true, wenn nur ein naturwissenschaftlicher Schwerpunkt vorliegt, ansonsten false
	 */
	public boolean hatNurSchwerpunktNW() {
		return _hatNurSchwerpunktNW;
	}

}
