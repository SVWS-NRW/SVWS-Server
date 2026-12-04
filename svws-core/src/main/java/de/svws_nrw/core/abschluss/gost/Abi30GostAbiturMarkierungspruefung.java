package de.svws_nrw.core.abschluss.gost;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.core.abschluss.gost.belegpruefung.abi2030.Abi30BelegpruefungAbiFaecher;
import de.svws_nrw.core.abschluss.gost.belegpruefung.abi2030.Abi30BelegpruefungProjektkurse;
import de.svws_nrw.core.data.gost.AbiturFachbelegung;
import de.svws_nrw.core.data.gost.AbiturFachbelegungHalbjahr;
import de.svws_nrw.core.data.gost.GostFach;
import de.svws_nrw.core.exceptions.DeveloperNotificationException;
import de.svws_nrw.core.types.gost.GostAbiturFach;
import de.svws_nrw.core.types.gost.GostBesondereLernleistung;
import de.svws_nrw.core.types.gost.GostFachbereich;
import de.svws_nrw.core.types.gost.GostHalbjahr;
import de.svws_nrw.core.types.gost.GostKursart;
import de.svws_nrw.core.types.gost.GostSchriftlichkeit;
import de.svws_nrw.core.utils.gost.GostFachUtils;
import de.svws_nrw.core.utils.schueler.SprachendatenUtils;
import jakarta.validation.constraints.NotNull;

/**
 * Bei dieser Implementierung handelt es sich um eine Umsetzung in Bezug auf möglichen zukünftigen
 * Änderungen in der APO-GOSt. Diese basiert auf der aktuellen Implementierung und integriert Aspekte
 * aus dem Eckpunktepapier und auf in den Schulleiterdienstbesprechungen erläuterten Vorhaben.
 * Sie dient der Evaluierung von möglichen Umsetzungsvarianten und als Vorbereitung einer späteren
 * Implementierung der Belegprüfung. Insbesondere sollen erste Versuche mit Laufbahnen mit einem
 * 5. Abiturfach und Projektkursen erprobt werden. Detailaspekte können erst nach Erscheinen der APO-GOSt
 * umgesetzt werden.
 * Es handelt sich also um experimentellen Code, der keine Rückschlüsse auf Details einer zukünftigen APO-GOSt
 * erlaubt.
 *
 * Diese Klasse prüft eine Markierung von Halbjahresbelegungen von anrechenbaren Kursen
 * für die Abiturberechnung.
 */
public final class Abi30GostAbiturMarkierungspruefung {

	/** Das Ergebnis der Prüfung */
	private final @NotNull GostAbiturMarkierungspruefungErgebnis ergebnis = new GostAbiturMarkierungspruefungErgebnis();

	/** Der Abiturdaten-Manager */
	private final @NotNull AbiturdatenManager manager;

	/** Die zuvor durchgeführten Belegprüfung zu dem Projektkurs */
	private final @NotNull Abi30BelegpruefungProjektkurse belegpruefungProjektkurse;

	/** Die zuvor durchgeführten Belegprüfung zu den Abiturfächern */
	private final @NotNull Abi30BelegpruefungAbiFaecher belegpruefungAbiturfaecher;

	/** Die Belegungen der vier Abiturfächer */
	final @NotNull AbiturFachbelegung[] abi = new AbiturFachbelegung[5];

	/** Die Belegung einer (ersten) vollständig markierten Fremdsprache (keine Bili-Sachfach!) */
	AbiturFachbelegung fremdsprache = null;

	/** Gibt an, ob eine weitere Fremdsprache neben der ersten gefunden wurde (Bili-Sachfach ist möglich) */
	boolean hatWeitereFremdsprache = false;

	/** Die Belegung einer vollständig markierten klassischen Naturwissenschaft */
	AbiturFachbelegung naturwissenschaft = null;

	/** Gibt an, ob eine weitere Naturwissenschaft neben der ersten gefunden wurde */
	boolean hatWeitereNaturwissenschaft = false;


	/**
	 * Erstellt eine neue Instanz des Markierungsalgorithmus unter Verwendung des übergebenen Abiturdaten-Manager und den zuvor
	 * durchgeführten Belegprüfungen.
	 *
	 * @param manager            der Abiturdaten-Manager
	 * @param belegpruefungen    die durchgeführten Belegprüfungen
	 */
	private Abi30GostAbiturMarkierungspruefung(final @NotNull AbiturdatenManager manager, final @NotNull List<GostBelegpruefung> belegpruefungen) {
		this.manager = manager;
		// Bestimme die zuvor durchgeführten Belegprüfungen zu den Projektkursen, dem Schwerpunkt und den Abiturfächern
		Abi30BelegpruefungProjektkurse tmpBelegpruefungProjektkurse = null;
		Abi30BelegpruefungAbiFaecher tmpBelegpruefungAbiturfaecher = null;
		for (final @NotNull GostBelegpruefung pruefung : belegpruefungen) {
			if (pruefung instanceof final Abi30BelegpruefungProjektkurse projektkurse) {
				tmpBelegpruefungProjektkurse = projektkurse;
			}
			if (pruefung instanceof final Abi30BelegpruefungAbiFaecher abiturfaecher) {
				tmpBelegpruefungAbiturfaecher = abiturfaecher;
			}
		}
		if (tmpBelegpruefungProjektkurse == null) {
			throw new DeveloperNotificationException("Die Projektkursprüfung muss als Belegprüfung vorhanden sein.");
		}
		this.belegpruefungProjektkurse = tmpBelegpruefungProjektkurse;
		if (tmpBelegpruefungAbiturfaecher == null) {
			throw new DeveloperNotificationException("Die Abiturfächerprüfung muss als Belegprüfung vorhanden sein.");
		}
		this.belegpruefungAbiturfaecher = tmpBelegpruefungAbiturfaecher;
		abi[0] = this.belegpruefungAbiturfaecher.getAbiturfach(GostAbiturFach.LK1);
		abi[1] = this.belegpruefungAbiturfaecher.getAbiturfach(GostAbiturFach.LK2);
		abi[2] = this.belegpruefungAbiturfaecher.getAbiturfach(GostAbiturFach.AB3);
		abi[3] = this.belegpruefungAbiturfaecher.getAbiturfach(GostAbiturFach.AB4);
		abi[4] = this.belegpruefungAbiturfaecher.getAbiturfach(GostAbiturFach.AB5);
	}


	/**
	 * Führt eine Prüfung der Markierung von Halbjahresbelegungen zur Verwendung in Block II
	 * von anrechenbaren Kursen für die Abiturberechnung durch. Vorraussetzung hierfür ist, dass
	 * alle anrechenbare Kurse ein gültige Note zugeordnet haben.
	 *
	 * @param manager           der Manager zur Verwaltung der Abiturdaten.
	 * @param belegpruefungen   die zuvor durchgeführten Belegprüfung der Laufbahnplanung
	 *
	 * @return das Ergebnis der Prüfung
	 */
	public static @NotNull GostAbiturMarkierungspruefungErgebnis pruefe(final @NotNull AbiturdatenManager manager,
			final @NotNull List<GostBelegpruefung> belegpruefungen) {
		final @NotNull Abi30GostAbiturMarkierungspruefung pruefung = new Abi30GostAbiturMarkierungspruefung(manager, belegpruefungen);
		pruefung.ergebnis.erfolgreich = pruefung.pruefung();
		return pruefung.ergebnis;
	}


	/**
	 * Führt die Prüfung der aktuellen Markierung der Abiturdaten des Abiturdaten-Manager durch. Alle Bedingungen werden
	 * geprüft und als Checkliste in das Log geschrieben. Die Prüfung ist nur erfolgreich, wenn die Markierung regelkonform
	 * ist und auch die Zulassungsbedingungen erfüllt sind.
	 *
	 * @return true, falls die Prüfung erfolgreich war, und ansonsten false
	 */
	private boolean pruefung() {
		this.fremdsprache = null;
		this.naturwissenschaft = null;
		ergebnis.log.add("Markierprüfung Abitur 2030");

		// Teil 1: Ist die Markierung regelkonform?
		int start = ergebnis.log.size();
		boolean ok = pruefeAbiturfachNullPunkte() && pruefeAbiturfachMarkierung();
		boolean regelkonform = punkt(start, ok, "Abiturfächer durchgehend markiert");

		start = ergebnis.log.size();
		ok = pruefeDeutschMarkierung();
		ok = pruefeAnzahlMarkierungen(GostFachbereich.MATHEMATIK, 4, "Mathematik muss durchgehend markiert sein.") && ok;
		ok = pruefeFremdsprachenMarkierung() && ok;
		ok = pruefeNaturwissenschaftMarkierung() && ok;
		regelkonform = punkt(start, ok, "Deutsch, Mathematik, Fremdsprache, Naturwissenschaft") && regelkonform;

		start = ergebnis.log.size();
		pruefeAufWeitereFremdsprache();
		pruefeAufWeitereNaturwissenschaft();
		ok = pruefeNeuEinsetzendeFremdsprache();
		ok = pruefeSchwerpunkt() && ok;
		regelkonform = punkt(start, ok, "Schwerpunkt / neuntes Pflichtfach") && regelkonform;

		start = ergebnis.log.size();
		ok = pruefeKunstMusikOderLiteraturMarkierung();
		ok = pruefeLiteraturAnzahlMarkierung() && ok;
		ok = pruefeMusikMarkierung() && ok;
		regelkonform = punkt(start, ok, "Kunst, Musik oder Literatur") && regelkonform;

		start = ergebnis.log.size();
		ok = pruefeAnzahlMarkierungen(GostFachbereich.GESCHICHTE, 2, "Es müssen mindestens zwei Kurse in Geschichte markiert werden.");
		ok = pruefeAnzahlMarkierungen(GostFachbereich.SOZIALWISSENSCHAFTEN, 2, "Es müssen mindestens zwei Kurse in Sozialwissenschaften markiert werden.") && ok;
		ok = pruefeGesellschaftswissenschaftMarkierung() && ok;
		regelkonform = punkt(start, ok, "Gesellschaftswissenschaften und Zusatzkurse") && regelkonform;

		start = ergebnis.log.size();
		regelkonform = punkt(start, pruefeReligionsOderErsatzMarkierungen(), "Religionslehre oder Ersatzfach") && regelkonform;

		start = ergebnis.log.size();
		regelkonform = punkt(start, pruefeProjektkurs(), "Projektkurs") && regelkonform;

		start = ergebnis.log.size();
		regelkonform = punkt(start, pruefeAnzahl(), "36 Kurse") && regelkonform;

		// Teil 2: Sind die Zulassungsbedingungen erfüllt (§ 27 (2), § 24 (2))?
		start = ergebnis.log.size();
		boolean zulassung = punkt(start, pruefeNichtBelegt(), "40 Kurse belegt");

		start = ergebnis.log.size();
		zulassung = punkt(start, pruefeDefizite(), "höchstens 7 Defizite") && zulassung;

		start = ergebnis.log.size();
		zulassung = punkt(start, pruefeLeistungskursDefizite(), "höchstens 3 Defizite im LK") && zulassung;

		start = ergebnis.log.size();
		zulassung = punkt(start, pruefePunktsumme(), "mindestens 200 Punkte") && zulassung;

		// Teil 3: Gibt es eine bessere Markierung? Eine schlechtere Wahl ist regelkonform (VV 26.3.2), es erfolgt nur ein Hinweis.
		final boolean optimal = pruefeOptimierung();
		final @NotNull String textOptimal = optimal ? "" : ", aber nicht optimal";

		if (!regelkonform) {
			ergebnis.log.add("=> Die Markierung ist nicht regelkonform.");
		} else if (!zulassung) {
			ergebnis.log.add("=> Die Markierung ist regelkonform" + textOptimal + ", die Zulassungsbedingungen sind nicht erfüllt.");
		} else {
			ergebnis.log.add("=> Die Markierung ist regelkonform" + textOptimal + ", die Zulassungsbedingungen sind erfüllt.");
		}
		return regelkonform && zulassung;
	}


	/**
	 * Fasst die seit dem angegebenen Index in das Log geschriebenen Meldungen einer Prüfung zu einem Punkt der Checkliste zusammen.
	 *
	 * @param start      der Index im Log, ab dem die Meldungen der Prüfung stehen
	 * @param erfuellt   gibt an, ob die Bedingung erfüllt ist
	 * @param name       die Bezeichnung der Bedingung
	 *
	 * @return der Wert von erfuellt
	 */
	private boolean punkt(final int start, final boolean erfuellt, final @NotNull String name) {
		final @NotNull StringBuilder sb = new StringBuilder();
		for (int i = start; i < ergebnis.log.size(); i++) {
			sb.append((i == start) ? ": " : " ").append(ergebnis.log.get(i));
		}
		while (ergebnis.log.size() > start) {
			ergebnis.log.removeLast();
		}
		ergebnis.log.add((erfuellt ? "  ✓ " : "  ✗ ") + name + (erfuellt ? "" : sb.toString()));
		return erfuellt;
	}


	/**
	 * Prüft, ob ein Kurs der Qualifikationsphase als nicht belegt gilt (§ 26 (1) S. 6): ein Kurs mit 0 Punkten oder ein
	 * Vertiefungskurs mit „nicht teilgenommen“. Dann werden die 40 zu belegenden Kurse nicht erreicht.
	 *
	 * @return true, wenn kein Kurs als nicht belegt gilt
	 */
	private boolean pruefeNichtBelegt() {
		final @NotNull List<String> nichtBelegt = manager.getNichtBelegteKurseQualifikationsphase();
		if (nichtBelegt.isEmpty()) {
			return true;
		}
		final @NotNull StringBuilder sb = new StringBuilder();
		for (final @NotNull String kurs : nichtBelegt) {
			sb.append((sb.length() == 0) ? "" : ", ").append(kurs);
		}
		ergebnis.log.add("Als nicht belegt %s %s (§ 26 (1) S. 6).".formatted((nichtBelegt.size() == 1) ? "gilt" : "gelten", sb.toString()));
		return false;
	}


	private boolean pruefeAnzahl() {
		// Prüfe, ob Kurse ohne Wertung oder mit 0 Punkten markiert wurden
		if (manager.zaehleMarkierungenOhneWertungOderMitNullPunkten(manager.daten().fachbelegungen) > 0) {
			ergebnis.log.add(
					"Es wurden Kurse markiert, welche mit 0 Punkten bewertet wurden. Diese gelten aber als nicht belegt und dürfen nicht markiert werden.");
			return false;
		}
		// Prüfe die Anzahl der Kurse
		final int count = manager.zaehleAlleMarkierungenQualifikationsphase(manager.daten().fachbelegungen);
		if (count != 36) {
			ergebnis.log.add("%d Kurse markiert, es müssen genau 36 sein (§ 26 (1)).".formatted(count));
			return false;
		}
		return true;
	}


	private boolean pruefeDefizite() {
		final int countDefizite = manager.zaehleMarkierungenMitDefiziten(manager.daten().fachbelegungen);
		if (countDefizite > 7) {
			ergebnis.log.add("%d Defizite (§ 27 (2) Nr. 1).".formatted(countDefizite));
			return false;
		}
		return true;
	}


	private boolean pruefePunktsumme() {
		final int punkte = manager.berechneBlock1PunktSummeNormiertAbi30();
		if (punkte < 200) {
			ergebnis.log.add("%d Punkte (§ 27 (2) Nr. 2).".formatted(punkte));
			return false;
		}
		return true;
	}


	private boolean pruefeLeistungskursDefizite() {
		if ((abi[0] == null) || (abi[1] == null)) {
			ergebnis.log.add("Es müssen zwei Leistungskurse als Abiturfächer gewählt sein, damit eine Abiturzulassung möglich ist.");
			return false;
		}
		int defiziteLK = 0;
		for (final GostHalbjahr halbjahr : GostHalbjahr.getQualifikationsphase()) {
			if ((abi[0].belegungen[halbjahr.id] == null) || (abi[1].belegungen[halbjahr.id] == null)) {
				ergebnis.log.add(
						"Beide Leistungskurse müssen im Halbjahr %s belegt sein, damit eine Abiturzulassung möglich ist.".formatted(halbjahr.kuerzel));
				return false;
			}
			final Integer np1 = manager.getNotenpunkteOfFachbelegungHalbjahr(abi[0].belegungen[halbjahr.id]);
			final Integer np2 = manager.getNotenpunkteOfFachbelegungHalbjahr(abi[1].belegungen[halbjahr.id]);
			if ((np1 == null) || (np2 == null)) {
				ergebnis.log.add("Beide Leistungskurse müssen im Halbjahr %s bewertet sein, damit eine Abiturzulassung möglich ist."
						.formatted(halbjahr.kuerzel));
				return false;
			}
			if (np1 < 5) {
				defiziteLK++;
			}
			if (np2 < 5) {
				defiziteLK++;
			}
		}
		if (defiziteLK > 3) {
			ergebnis.log.add("%d Defizite im LK (§ 27 (2) Nr. 1).".formatted(defiziteLK));
			return false;
		}
		return true;
	}


	private boolean pruefeAbiturfachNullPunkte() {
		if ((abi[0] == null) || (abi[1] == null) || (abi[2] == null) || (abi[3] == null) || (abi[4] == null)) {
			ergebnis.log.add("Es müssen fünf Abiturfächer gewählt sein, damit eine Abiturzulassung möglich ist.");
			return false;
		}
		// Projektkurse als Abiturfächer werden gesondert behandelt (Referentfächer). Prüfe daher, ob das 5. Fach ein PJK-Fach ist
		final boolean istAbiPJK = GostKursart.PJK.kuerzel.equals(abi[4].letzteKursart);
		// Bei einer externen besonderen Lernleistung muss das 5. Abiturfach nicht belegt sein (§ 12 (4) S. 2)
		final boolean istAbi5BLL = GostBesondereLernleistung.EXTERNE.is(manager.daten().besondereLernleistung);
		for (final GostHalbjahr halbjahr : GostHalbjahr.getQualifikationsphase()) {
			if ((abi[0].belegungen[halbjahr.id] == null) || (abi[1].belegungen[halbjahr.id] == null)
					|| (abi[2].belegungen[halbjahr.id] == null) || (abi[3].belegungen[halbjahr.id] == null)
					|| (!istAbiPJK && !istAbi5BLL && (abi[4].belegungen[halbjahr.id] == null))
					|| (istAbiPJK && ((halbjahr == GostHalbjahr.Q21) || (halbjahr == GostHalbjahr.Q22)) && (abi[4].belegungen[halbjahr.id] == null))) {
				ergebnis.log.add("Alle Abiturfächer müssen im Halbjahr %s belegt sein, damit eine Abiturzulassung möglich ist."
						.formatted(halbjahr.kuerzel));
				return false;
			}
			final Integer np1 = manager.getNotenpunkteOfFachbelegungHalbjahr(abi[0].belegungen[halbjahr.id]);
			final Integer np2 = manager.getNotenpunkteOfFachbelegungHalbjahr(abi[1].belegungen[halbjahr.id]);
			final Integer np3 = manager.getNotenpunkteOfFachbelegungHalbjahr(abi[2].belegungen[halbjahr.id]);
			final Integer np4 = manager.getNotenpunkteOfFachbelegungHalbjahr(abi[3].belegungen[halbjahr.id]);
			final Integer np5 = manager.getNotenpunkteOfFachbelegungHalbjahr(abi[4].belegungen[halbjahr.id]);
			// Ist das 5. Abiturfach ein Projektkursfach, so erfolgt hier nur eine Prüfung der Q2. Das Referenzfach wird im Rahmen der Projektkursprüfung dann geprüft.
			if (istAbiPJK && halbjahr.istIn(GostHalbjahr.EF1, GostHalbjahr.EF2, GostHalbjahr.Q11, GostHalbjahr.Q12)) {
				continue;
			}
			if ((np1 == null) || (np2 == null) || (np3 == null) || (np4 == null) || (!istAbi5BLL && (np5 == null))) {
				ergebnis.log.add("Alle Abiturfächer müssen im Halbjahr %s bewertet sein, damit eine Abiturzulassung möglich ist."
						.formatted(halbjahr.kuerzel));
				return false;
			}
			if ((np1 == 0) || (np2 == 0) || (np3 == 0) || (np4 == 0) || (!istAbi5BLL && (np5 == 0))) {
				ergebnis.log.add("Abiturfächer mit 0 Notenpunkten gelten als nicht belegt. Keine Zulassung zum Abitur.");
				return false;
			}
		}
		return true;
	}


	private boolean pruefeAbiturfachMarkierung() {
		if ((abi[0] == null) || (abi[1] == null) || (abi[2] == null) || (abi[3] == null) || (abi[4] == null)) {
			ergebnis.log.add("Es müssen vier Abiturfächer gewählt sein, damit eine Abiturzulassung möglich ist.");
			return false;
		}

		// Prüfe die duchgehende Markierung der Abiturfächer (beachte die Ausnahme PJK bei einem 5. Abiturfach)
		for (int i = 1; i < 6; i++) {
			if ((i == 5) && GostKursart.PJK.kuerzel.equals(abi[4].letzteKursart)) {
				if (manager.hatMarkierungHalbjahr(abi[i - 1], GostHalbjahr.Q21) && manager.hatMarkierungHalbjahr(abi[i - 1], GostHalbjahr.Q22)) {
					continue;
				}
				ergebnis.log.add("Ein Projektkursfach als 5. Abiturfach muss in der Q2 markiert sein.");
				return false;
			}
			// Bei einer Besonderen Lernleistung im 5. Abiturfach entfällt die Pflicht zu vier Kursen (§ 26 (2) S. 3)
			if ((i == 5) && GostBesondereLernleistung.EXTERNE.is(manager.daten().besondereLernleistung)) {
				continue;
			}
			if (!manager.hatMarkierungQualifikationsphase(abi[i - 1])) {
				ergebnis.log.add("Es müssen alle Abiturfächer durchgehend markiert sein. Dies ist mindestens bei dem %d. Abiturfach nicht der Fall."
						.formatted(i));
				return false;
			}
		}
		return true;
	}


	private boolean pruefeDeutschMarkierung() {
		final AbiturFachbelegung belegung = manager.getFachbelegung(GostFachbereich.DEUTSCH);
		if (belegung == null) {
			ergebnis.log.add("Deutsch muss belegt sein, damit eine Abiturzulassung möglich ist.");
			return false;
		}
		for (final GostHalbjahr halbjahr : GostHalbjahr.getQualifikationsphase()) {
			if (belegung.belegungen[halbjahr.id] == null) {
				ergebnis.log.add("Deutsch mussen im Halbjahr %s belegt sein, damit eine Abiturzulassung möglich ist.".formatted(halbjahr.kuerzel));
				return false;
			}
			final Integer np = manager.getNotenpunkteOfFachbelegungHalbjahr(belegung.belegungen[halbjahr.id]);
			if (np == null) {
				ergebnis.log.add("Deutsch muss im Halbjahr %s bewertet sein, damit eine Abiturzulassung möglich ist.".formatted(halbjahr.kuerzel));
				return false;
			}
			if (np == 0) {
				ergebnis.log.add(
						"Deutsch wurde im Halbjahr %s mit 0 Notenpunkten bewertet und gilt damit als nicht belegt. Eine Abiturzulassung ist nicht möglich."
								.formatted(halbjahr.kuerzel));
				return false;
			}
			if (!manager.hatMarkierungHalbjahr(belegung, halbjahr)) {
				ergebnis.log.add("Deutsch muss durchgehend markiert sein.");
				return false;
			}
		}
		return true;
	}


	private boolean pruefeFremdsprachenMarkierung() {
		final @NotNull List<AbiturFachbelegung> belegungen = manager.getFachbelegungen(GostFachbereich.FREMDSPRACHE);
		if (belegungen.isEmpty()) {
			ergebnis.log.add("Es muss mindestens eine Fremdsprache belegt sein, damit eine Abiturzulassung möglich ist.");
			return false;
		}
		for (final @NotNull AbiturFachbelegung belegung : belegungen) {
			boolean found = true;
			for (final GostHalbjahr halbjahr : GostHalbjahr.getQualifikationsphase()) {
				// Alle Halbjahre müssen belegt sein
				if (belegung.belegungen[halbjahr.id] == null) {
					found = false;
					break;
				}
				// Es darf keine 0-Punkte-Belegung markiert werden
				final Integer np = manager.getNotenpunkteOfFachbelegungHalbjahr(belegung.belegungen[halbjahr.id]);
				if ((np == null) || (np == 0)) {
					found = false;
					break;
				}
				// und es muss eine Markierung vorliegen
				if (!manager.hatMarkierungHalbjahr(belegung, halbjahr)) {
					found = false;
					break;
				}
			}
			if (found) {
				this.fremdsprache = belegung;
				return true;
			}
		}
		ergebnis.log.add("Es muss mindestens eine Fremdsprache durchgängig markiert sein, damit eine Abiturzulassung möglich ist.");
		return false;
	}


	private void pruefeAufWeitereFremdsprache() {
		this.hatWeitereFremdsprache = false;
		// Prüfe zunächst die normalen Fremdsprachen
		@NotNull List<AbiturFachbelegung> belegungen = manager.getFachbelegungen(GostFachbereich.FREMDSPRACHE);
		for (final @NotNull AbiturFachbelegung belegung : belegungen) {
			// Aber nicht die Fremdsprache, die als erstes gefunden wurde
			if (belegung == this.fremdsprache) {
				continue;
			}
			boolean found = true;
			for (final GostHalbjahr halbjahr : GostHalbjahr.getQualifikationsphase()) {
				// Alle Halbjahre müssen belegt sein
				if (belegung.belegungen[halbjahr.id] == null) {
					found = false;
					break;
				}
				// Es darf keine 0-Punkte-Belegung markiert werden
				final Integer np = manager.getNotenpunkteOfFachbelegungHalbjahr(belegung.belegungen[halbjahr.id]);
				if ((np == null) || (np == 0)) {
					if (((halbjahr == GostHalbjahr.Q21) || (halbjahr == GostHalbjahr.Q22)) || manager.hatMarkierungHalbjahr(belegung, halbjahr)) {
						found = false;
						break;
					}
					continue;
				}
				// und es muss eine Markierung vorliegen
				if (((halbjahr == GostHalbjahr.Q21) || (halbjahr == GostHalbjahr.Q22)) && !manager.hatMarkierungHalbjahr(belegung, halbjahr)) {
					found = false;
					break;
				}
			}
			if (found) {
				this.hatWeitereFremdsprache = true;
				return;
			}
		}
		// Prüfe dann auf Bili-Sachfächer, deren Unterrichtssprache nicht im ersten Schritt markiert wurde
		belegungen = manager.getFachbelegungenBilingual();
		if (!belegungen.isEmpty()) {
			// Bestimme das Sprachkürzel der ersten Fremdsprache
			final GostFach tmpFach = manager.getFach(this.fremdsprache);
			final String fs = (tmpFach == null) ? "" : GostFachUtils.getFremdsprache(tmpFach);
			for (final @NotNull AbiturFachbelegung belegung : belegungen) {
				// Aber kein bilinguales Sachfach, welches als Sprache die erste Fremdsprache hat
				final GostFach sachfach = manager.getFach(belegung);
				if ((sachfach == null) || (sachfach.biliSprache == null) || (sachfach.biliSprache.isBlank()) || (sachfach.biliSprache.equals(fs))) {
					continue;
				}
				boolean found = true;
				for (final GostHalbjahr halbjahr : GostHalbjahr.getQualifikationsphase()) {
					// Alle Halbjahre müssen belegt sein
					if (belegung.belegungen[halbjahr.id] == null) {
						found = false;
						break;
					}
					// Es darf keine 0-Punkte-Belegung markiert werden
					final Integer np = manager.getNotenpunkteOfFachbelegungHalbjahr(belegung.belegungen[halbjahr.id]);
					if ((np == null) || (np == 0)) {
						if (((halbjahr == GostHalbjahr.Q21) || (halbjahr == GostHalbjahr.Q22)) || manager.hatMarkierungHalbjahr(belegung, halbjahr)) {
							found = false;
							break;
						}
						continue;
					}
					// und es muss eine Markierung vorliegen
					if (((halbjahr == GostHalbjahr.Q21) || (halbjahr == GostHalbjahr.Q22)) && !manager.hatMarkierungHalbjahr(belegung, halbjahr)) {
						found = false;
						break;
					}
				}
				if (found) {
					this.hatWeitereFremdsprache = true;
					return;
				}
			}
		}
	}


	private boolean pruefeNeuEinsetzendeFremdsprache() {
		// Prüfe, ob eine zweite Fremdsprache in der Sek I vorhanden ist
		final String fs2 = SprachendatenUtils.getZweiteSpracheInSekI(manager.getSprachendaten());
		if (fs2 != null) {
			return true;
		}
		// Prüfe, ob eine neu einsetzende Fremdsprachenbelegung in Q2.1 und Q2.2 markiert wurde
		final @NotNull List<AbiturFachbelegung> belegungen =
				manager.filterFremdspracheNeuEinsetzend(manager.getFachbelegungen(GostFachbereich.FREMDSPRACHE));
		for (final @NotNull AbiturFachbelegung belegung : belegungen) {
			boolean found = true;
			for (final GostHalbjahr halbjahr : GostHalbjahr.getQualifikationsphase()) {
				// Alle Halbjahre müssen belegt sein
				if (belegung.belegungen[halbjahr.id] == null) {
					found = false;
					break;
				}
				// Es darf keine 0-Punkte-Belegung markiert werden
				final Integer np = manager.getNotenpunkteOfFachbelegungHalbjahr(belegung.belegungen[halbjahr.id]);
				if ((np == null) || (np == 0)) {
					found = false;
					break;
				}
				// und es muss eine Markierung vorliegen
				if (((halbjahr == GostHalbjahr.Q21) || (halbjahr == GostHalbjahr.Q22)) && (!manager.hatMarkierungHalbjahr(belegung, halbjahr))) {
					found = false;
					break;
				}
			}
			if (found) {
				return true;
			}
		}
		ergebnis.log.add("Es muss eine neu einsetzende Fremdsprache in der Q2.1 und Q2.2 markiert sein, damit eine Abiturzulassung möglich ist.");
		return false;
	}


	private boolean pruefeKunstMusikOderLiteraturMarkierung() {
		final @NotNull List<AbiturFachbelegung> belegungen = manager.getFachbelegungen(GostFachbereich.KUNST_MUSIK_LITERATUR);
		if (belegungen.isEmpty()) {
			ergebnis.log.add("Es muss mindestens Kunst, Musik oder Literatur belegt sein, damit eine Abiturzulassung möglich ist.");
			return false;
		}
		for (final @NotNull AbiturFachbelegung belegung : belegungen) {
			int kurseMarkiert = 0;
			for (final GostHalbjahr halbjahr : GostHalbjahr.getQualifikationsphase()) {
				// Alle Halbjahre müssen belegt sein
				if (belegung.belegungen[halbjahr.id] == null) {
					continue;
				}
				// Es darf keine 0-Punkte-Belegung markiert werden
				final Integer np = manager.getNotenpunkteOfFachbelegungHalbjahr(belegung.belegungen[halbjahr.id]);
				if ((np == null) || (np == 0)) {
					continue;
				}
				// und es muss eine Markierung vorliegen
				if (manager.hatMarkierungHalbjahr(belegung, halbjahr)) {
					kurseMarkiert++;
				}
			}
			if (kurseMarkiert >= 2) {
				return true;
			}
		}
		ergebnis.log.add("Es müssen mindestens 2 Kurse in Kunst, Musik oder Literatur markiert sein, damit eine Abiturzulassung möglich ist.");
		return false;
	}


	private boolean pruefeLiteraturAnzahlMarkierung() {
		final AbiturFachbelegung belegung = manager.getFachbelegungByKuerzel("LI");
		if (belegung == null) {
			return true;
		}
		int kurseMarkiert = 0;
		for (final GostHalbjahr halbjahr : GostHalbjahr.getQualifikationsphase()) {
			// Alle Halbjahre müssen belegt sein
			if (belegung.belegungen[halbjahr.id] == null) {
				continue;
			}
			// Es darf keine 0-Punkte-Belegung markiert werden
			final Integer np = manager.getNotenpunkteOfFachbelegungHalbjahr(belegung.belegungen[halbjahr.id]);
			if ((np == null) || (np == 0)) {
				continue;
			}
			// und es muss eine Markierung vorliegen
			if (manager.hatMarkierungHalbjahr(belegung, halbjahr)) {
				kurseMarkiert++;
			}
		}
		if (kurseMarkiert > 2) {
			ergebnis.log.add("Es dürfen maximal 2 Kurse in Literatur markiert sein.");
			return false;
		}
		return true;
	}


	private boolean pruefeMusikMarkierung() {
		final AbiturFachbelegung belVO = manager.getFachbelegungByKuerzel("VO");
		final AbiturFachbelegung belIN = manager.getFachbelegungByKuerzel("IN");
		if ((manager.zaehleMarkierungenQualifikationsphase(belVO) > 0) || (manager.zaehleMarkierungenQualifikationsphase(belIN) > 0)) {
			ergebnis.log.add("Vokal- und Instrumentalpraktischer Grundkurse können nicht für die Abiturzulassung markiert werden.");
			return false;
		}
		return true;
	}


	private boolean pruefeAnzahlMarkierungen(final @NotNull GostFachbereich fb, final int min, final @NotNull String fehler) {
		final @NotNull List<AbiturFachbelegung> belegungen = manager.getFachbelegungen(fb);
		int anzahl = 0;
		for (final @NotNull AbiturFachbelegung belegung : belegungen) {
			anzahl += manager.zaehleMarkierungenQualifikationsphase(belegung);
		}
		if (anzahl < min) {
			ergebnis.log.add(fehler);
			return false;
		}
		return true;
	}


	private boolean pruefeGesellschaftswissenschaftMarkierung() {
		final @NotNull List<AbiturFachbelegung> belegungen = manager.getFachbelegungen(GostFachbereich.GESELLSCHAFTSWISSENSCHAFTLICH);
		if (belegungen.isEmpty()) {
			ergebnis.log.add("Es muss mindestens eine Gesellschaftswissenschaft belegt sein, damit eine Abiturzulassung möglich ist.");
			return false;
		}
		if (manager.pruefeMarkierungExistiertDurchgaengig(belegungen) != null) {
			return true;
		}
		ergebnis.log.add("Es muss mindestens eine Gesellschaftswissenschaft durchgängig markiert sein, damit eine Abiturzulassung möglich ist.");
		return false;
	}


	private boolean pruefeReligionsOderErsatzMarkierungen() {
		if (manager.hatFachbereichInAbiturfaechern(GostFachbereich.RELIGION)) {
			return true;
		}
		final @NotNull List<AbiturFachbelegung> belRE = manager.getFachbelegungen(GostFachbereich.RELIGION);
		// Wurde Religionslehre in mindestens zwei Halbjahren der Qualifikationsphase belegt, so sind zwei Kurse einzubringen, auch wenn Philosophie Abiturfach ist
		if (manager.zaehleBelegungInHalbjahren(belRE, GostHalbjahr.getQualifikationsphase()) >= 2) {
			if (manager.zaehleAlleMarkierungenQualifikationsphase(belRE) < 2) {
				ergebnis.log.add("Es müssen mindestens zwei Kurse aus der Fächergruppe Religionslehre markiert werden.");
				return false;
			}
			return true;
		}
		// Ansonsten wird wie in der Belegprüfung der Gesellschaftswissenschaften halbjahresgenau für die Q1 geprüft: Ist Religionslehre
		// in einem Halbjahr belegt, so muss dieser Kurs markiert sein, für jedes andere Halbjahr ein Kurs des Ersatzfaches (§ 8 (4), § 11 (7))
		final @NotNull List<GostHalbjahr> halbjahreErsatz = new ArrayList<>();
		for (final @NotNull GostHalbjahr halbjahr : GostHalbjahr.getHalbjahreFromJahrgang("Q1")) {
			AbiturFachbelegung religion = null;
			for (final @NotNull AbiturFachbelegung belegung : belRE) {
				if (manager.pruefeBelegung(belegung, halbjahr)) {
					religion = belegung;
				}
			}
			if (religion == null) {
				halbjahreErsatz.add(halbjahr);
			} else if (!manager.hatMarkierungHalbjahr(religion, halbjahr)) {
				ergebnis.log.add("Religionslehre ist in der %s belegt und muss dort markiert werden.".formatted(halbjahr.kuerzel));
				return false;
			}
		}
		if (halbjahreErsatz.isEmpty()) {
			return true;
		}
		final @NotNull List<AbiturFachbelegung> belGW = manager.getFachbelegungen(GostFachbereich.GESELLSCHAFTSWISSENSCHAFTLICH);
		for (final @NotNull AbiturFachbelegung belegung : belGW) {
			if (istErsatzfachFuerReligionMarkiert(belegung, belGW, halbjahreErsatz)) {
				return true;
			}
		}
		ergebnis.log.add("In den Halbjahren der Q1 ohne Religionslehre muss jeweils ein Kurs des Ersatzfaches markiert werden. Philosophie ist nur dann"
				+ " Ersatzfach, wenn eine andere Gesellschaftswissenschaft durchgehend markiert ist, ansonsten eine weitere Gesellschaftswissenschaft (§ 8 (4)).");
		return false;
	}


	/**
	 * Prüft, ob die übergebene Fachbelegung als Ersatzfach für Religionslehre in den übergebenen Halbjahren markiert ist. Das
	 * Ersatzfach darf nicht die einzige durchgehend markierte Gesellschaftswissenschaft sein (§ 8 (4) S. 2). Bei Geschichte und
	 * Sozialwissenschaften müssen zusätzlich die beiden Pflichtkurse markiert sein, sofern das Fach nicht Referenzfach des
	 * Projektkurses als 5. Abiturfach ist, dessen Q1-Kurse zugleich die Pflicht erfüllen.
	 *
	 * @param belegung    die Fachbelegung
	 * @param belGW       alle Fachbelegungen der Gesellschaftswissenschaften
	 * @param halbjahre   die Halbjahre, in denen ein Kurs des Ersatzfaches markiert sein muss
	 *
	 * @return true, wenn die Fachbelegung als Ersatzfach markiert ist
	 */
	private boolean istErsatzfachFuerReligionMarkiert(final @NotNull AbiturFachbelegung belegung, final @NotNull List<AbiturFachbelegung> belGW,
			final @NotNull List<GostHalbjahr> halbjahre) {
		for (final @NotNull GostHalbjahr halbjahr : halbjahre) {
			if (!manager.hatMarkierungHalbjahr(belegung, halbjahr)) {
				return false;
			}
		}
		boolean hatAndereDurchgaengig = false;
		for (final @NotNull AbiturFachbelegung andere : belGW) {
			if ((andere.fachID != belegung.fachID) && (manager.zaehleMarkierungenQualifikationsphase(andere) == 4)) {
				hatAndereDurchgaengig = true;
			}
		}
		if (!hatAndereDurchgaengig) {
			return false;
		}
		final GostFach fach = manager.faecher().get(belegung.fachID);
		final boolean istGEoderSW = (fach != null) && (GostFachbereich.GESCHICHTE.hat(fach) || GostFachbereich.SOZIALWISSENSCHAFTEN.hat(fach));
		final AbiturFachbelegung projektkurs = belegpruefungProjektkurse.getProjektkurs();
		final boolean istReferenzfach = (projektkurs != null) && (projektkurs.abiturFach != null) && (projektkurs.idReferenzfach != null)
				&& (projektkurs.idReferenzfach == belegung.fachID);
		return !istGEoderSW || istReferenzfach || (manager.zaehleMarkierungenQualifikationsphase(belegung) >= (2 + halbjahre.size()));
	}


	private boolean pruefeNaturwissenschaftMarkierung() {
		final @NotNull List<AbiturFachbelegung> belegungen = manager.getFachbelegungen(GostFachbereich.NATURWISSENSCHAFTLICH_KLASSISCH);
		if (belegungen.isEmpty()) {
			ergebnis.log.add("Es muss mindestens eine klassische Naturwissenschaft belegt sein, damit eine Abiturzulassung möglich ist.");
			return false;
		}
		this.naturwissenschaft = manager.pruefeMarkierungExistiertDurchgaengig(belegungen);
		if (this.naturwissenschaft != null) {
			return true;
		}
		ergebnis.log.add("Es muss mindestens eine klassische Naturwissenschaft durchgängig markiert sein, damit eine Abiturzulassung möglich ist.");
		return false;
	}


	private void pruefeAufWeitereNaturwissenschaft() {
		if (this.naturwissenschaft == null) {
			return;
		}
		this.hatWeitereNaturwissenschaft = false;
		final @NotNull List<AbiturFachbelegung> belegungen = manager.getFachbelegungen(GostFachbereich.NATURWISSENSCHAFTLICH);
		for (final @NotNull AbiturFachbelegung belegung : belegungen) {
			// Aber nicht die Naturwissenschaft, die als erstes gefunden wurde
			// (Prüfe die ID, da es sich evtl. auch um ein bilinguales Sachfach handeln kann, welches verlassen wurde)
			if (belegung.fachID == this.naturwissenschaft.fachID) {
				continue;
			}
			boolean found = true;
			for (final GostHalbjahr halbjahr : GostHalbjahr.getQualifikationsphase()) {
				// Alle Halbjahre müssen belegt sein
				if (belegung.belegungen[halbjahr.id] == null) {
					found = false;
					break;
				}
				// Es darf keine 0-Punkte-Belegung markiert werden
				final Integer np = manager.getNotenpunkteOfFachbelegungHalbjahr(belegung.belegungen[halbjahr.id]);
				if ((np == null) || (np == 0)) {
					if (((halbjahr == GostHalbjahr.Q21) || (halbjahr == GostHalbjahr.Q22)) || manager.hatMarkierungHalbjahr(belegung, halbjahr)) {
						found = false;
						break;
					}
					continue;
				}
				// und es muss eine Markierung vorliegen
				if (((halbjahr == GostHalbjahr.Q21) || (halbjahr == GostHalbjahr.Q22)) && !manager.hatMarkierungHalbjahr(belegung, halbjahr)) {
					found = false;
					break;
				}
			}
			if (found) {
				this.hatWeitereNaturwissenschaft = true;
				return;
			}
		}
	}


	private boolean pruefeSchwerpunkt() {
		if (this.hatWeitereFremdsprache || this.hatWeitereNaturwissenschaft) {
			return true;
		}
		ergebnis.log
				.add("Es müssen zwei Kurse einer Naturwissenschaft oder einer schriftlich belegten weiteren Fremdsprache in Q2.1 und Q2.2 markiert werden.");
		return false;
	}


	private boolean pruefeProjektkurs() {
		final AbiturFachbelegung projektkurs = belegpruefungProjektkurse.getProjektkurs();
		if ((projektkurs == null) || (!manager.pruefeBelegungMitSchriftlichkeit(projektkurs, GostSchriftlichkeit.SCHRIFTLICH, GostHalbjahr.Q21, GostHalbjahr.Q22))) {
			ergebnis.log.add("Es muss ein Projektkurs schriftlich in der Q2 belegt werden.");
			return false;
		}
		if (manager.zaehleHalbjahresbelegungen(projektkurs, GostHalbjahr.getQualifikationsphase()) != 2) {
			ergebnis.log.add("Der Projektkurs wurde in zu vielen Halbjahren belegt.");
			return false;
		}
		if (manager.zaehleMarkierungenQualifikationsphase(projektkurs) != 2) {
			ergebnis.log.add("Beide Halbjahre des Projektkurse müssen markiert werden.");
			return false;
		}

		final GostFach fach = manager.faecher().get(projektkurs.fachID);
		if (fach == null) {
			ergebnis.log.add("Es konnte kein Fach für die Projektkurs-Fachbelegung bestimmt werden.");
			return false;
		}

		// Das Referenzfach ist nur dann in der Q1 einzubringen, wenn das Projektkursfach fünftes Abiturfach ist
		if (projektkurs.abiturFach == null) {
			return true;
		}

		// Prüfe, ob die Markierungen bei den Referenzfach-Belegungen geeignet sind. Maßgeblich ist das in der Laufbahn gewählte Referenzfach,
		// nur ohne Wahl werden die möglichen Leitfächer geprüft.
		final @NotNull List<AbiturFachbelegung> referenzfachBelegungen = new ArrayList<>();
		final AbiturFachbelegung gewaehltesReferenzfach = (projektkurs.idReferenzfach == null) ? null : manager.getFachbelegungByID(projektkurs.idReferenzfach);
		if (gewaehltesReferenzfach != null) {
			referenzfachBelegungen.add(gewaehltesReferenzfach);
		}
		if (referenzfachBelegungen.isEmpty() && (fach.projektKursLeitfach1ID != null)) {
			final AbiturFachbelegung fb1 = manager.getFachbelegungByID(fach.projektKursLeitfach1ID);
			if (fb1 != null) {
				referenzfachBelegungen.add(fb1);
			}
		}
		if ((gewaehltesReferenzfach == null) && (fach.projektKursLeitfach2ID != null)) {
			final AbiturFachbelegung fb2 = manager.getFachbelegungByID(fach.projektKursLeitfach2ID);
			if (fb2 != null) {
				referenzfachBelegungen.add(fb2);
			}
		}
		for (final @NotNull AbiturFachbelegung referenzfachBelegung : referenzfachBelegungen) {
			final GostFach referenzfach = manager.faecher().get(referenzfachBelegung.fachID);
			if (referenzfach == null) {
				ergebnis.log.add("Es konnte kein Fach für die Belegung des Referenzfaches bestimmt werden.");
				continue;
			}

			// Prüfe, falls das Projektkursfach als Abiturfach verwendet wurde, ob die Belegung des Referenzfaches im Abiturbereich genutzt wurde
			if ((projektkurs.abiturFach != null) && (referenzfachBelegung.abiturFach != null)) {
				continue;
			}

			// Prüfe die Belegung des Referenzfaches in der EF und Q1
			if (!manager.pruefeBelegung(referenzfachBelegung, GostHalbjahr.EF1, GostHalbjahr.EF2, GostHalbjahr.Q11, GostHalbjahr.Q12)) {
				continue;
			}

			// Prüfe die schriftliche Belegung des Referenzfaches in der Q1
			if (!manager.pruefeBelegungMitSchriftlichkeit(referenzfachBelegung, GostSchriftlichkeit.SCHRIFTLICH, GostHalbjahr.Q11, GostHalbjahr.Q12)) {
				continue;
			}

			// ... und für das Referenzfach die beiden Halbjahre in der Q1, sofern sie nicht bereits vorher markiert wurden
			if (manager.hatMarkierungHalbjahr(referenzfachBelegung, GostHalbjahr.Q11) && manager.hatMarkierungHalbjahr(referenzfachBelegung, GostHalbjahr.Q12)) {
				return true;
			}
		}
		ergebnis.log.add("Für den Projektkurs muss ein Referenzfach in der Q1 markiert werden. Ist das Projektkursfach fünftes Abiturfach, so darf das Referenzfach kein Abiturfach sein.");
		return false;
	}


	/**
	 * Prüft, ob die Markierung die beste Wahl ist, und schreibt das Ergebnis in das Log. Die beste Wahl bestimmt der
	 * Markierungsalgorithmus, der unter allen zulässigen Markierungen die mit der höchsten Punktsumme in Block I wählt.
	 * Eine Markierung mit einer geringeren Punktsumme bleibt regelkonform (VV 26.3.2), ist aber nicht optimal. Dann wird
	 * ein Hinweis in das Log geschrieben.
	 *
	 * @return true, wenn es keine bessere zulässige Markierung gibt, und ansonsten false
	 */
	private boolean pruefeOptimierung() {
		final @NotNull GostAbiturMarkierungsalgorithmusErgebnis algorithmus = manager.getErgebnisMarkierungsalgorithmus();
		if (!algorithmus.erfolgreich) {
			ergebnis.log.add("  ✓ keine bessere zulässige Markierung");
			return true;
		}
		int summeAlgorithmus = 0;
		for (final @NotNull GostAbiturMarkierungsalgorithmusMarkierung markierung : algorithmus.markierungen) {
			final AbiturFachbelegung belegung = manager.getFachbelegungByID(markierung.idFach);
			if (markierung.markiert && (belegung != null) && (markierung.idHalbjahr >= 0) && (markierung.idHalbjahr < belegung.belegungen.length)) {
				summeAlgorithmus += getGewichtetePunkte(belegung.belegungen[markierung.idHalbjahr]);
			}
		}
		int summeMarkierung = 0;
		for (final @NotNull AbiturFachbelegung belegung : manager.daten().fachbelegungen) {
			for (final @NotNull GostHalbjahr hj : GostHalbjahr.getQualifikationsphase()) {
				final AbiturFachbelegungHalbjahr belHj = belegung.belegungen[hj.id];
				if ((belHj != null) && (belHj.block1gewertet != null) && belHj.block1gewertet) {
					summeMarkierung += getGewichtetePunkte(belHj);
				}
			}
		}
		if (summeAlgorithmus > summeMarkierung) {
			ergebnis.log.add(("  Hinweis: Die Markierung ist regelkonform (VV 26.3.2), aber nicht optimal. Die beste zulässige Markierung "
					+ "(Markierungsalgorithmus) ergibt P = %d, diese Markierung P = %d.").formatted(summeAlgorithmus, summeMarkierung));
			return false;
		}
		ergebnis.log.add("  ✓ keine bessere zulässige Markierung");
		return true;
	}


	/**
	 * Gibt die Notenpunkte der Halbjahresbelegung zurück, bei Leistungskursen doppelt gewichtet (§ 27 (2) Nr. 1).
	 *
	 * @param belHj   die Halbjahresbelegung
	 *
	 * @return die gewichteten Notenpunkte oder 0, wenn keine Belegung oder Note vorliegt
	 */
	private int getGewichtetePunkte(final AbiturFachbelegungHalbjahr belHj) {
		if (belHj == null) {
			return 0;
		}
		final Integer np = manager.getNotenpunkteOfFachbelegungHalbjahr(belHj);
		if (np == null) {
			return 0;
		}
		return (GostKursart.LK.kuerzel.equals(belHj.kursartKuerzel) ? 2 : 1) * np;
	}

}
