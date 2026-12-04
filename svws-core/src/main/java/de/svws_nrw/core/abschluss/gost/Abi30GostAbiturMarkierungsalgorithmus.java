package de.svws_nrw.core.abschluss.gost;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import de.svws_nrw.asd.data.NoteKatalogEintrag;
import de.svws_nrw.asd.types.Note;
import de.svws_nrw.asd.types.fach.Fach;
import de.svws_nrw.core.abschluss.gost.belegpruefung.abi2030.Abi30BelegpruefungAbiFaecher;
import de.svws_nrw.core.abschluss.gost.belegpruefung.abi2030.Abi30BelegpruefungProjektkurse;
import de.svws_nrw.core.adt.map.HashMap2D;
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
 * Diese Klasse führt eine automatische Markierung von Halbjahresbelegungen von
 * anrechenbaren Kursen für die Abiturberechnung durch.
 */
public final class Abi30GostAbiturMarkierungsalgorithmus {

	/** Das Ergebnis des Algorithmus */
	private final @NotNull GostAbiturMarkierungsalgorithmusErgebnis ergebnis = new GostAbiturMarkierungsalgorithmusErgebnis();

	/** Das Protokoll der Schritte dieses Zustands, es wird bei einer Fallunterscheidung kopiert */
	private final @NotNull List<String> protokoll = new ArrayList<>();

	/** Die bei Fallunterscheidungen getroffene Wahl dieses Zustands, z. B. "Kunst, Musik oder Literatur: MU" */
	private final @NotNull List<String> wahlen = new ArrayList<>();

	/** Die nicht erfüllbaren Einbringungspflichten dieses Zustands */
	private final @NotNull List<String> verletzungen = new ArrayList<>();

	/** Die Nummer des aktuellen Schritts im Protokoll */
	private int schrittNummer = 0;

	/** Die Fächer (Anzeigekürzel) der Markierungen im aktuellen Schritt */
	private final @NotNull List<String> zeileFach = new ArrayList<>();

	/** Die markierten Kurse im aktuellen Schritt, je Fach vier Einträge für Q1.1 bis Q2.2 (leer, falls nicht markiert), z. B. "Q1.2 4*" */
	private final @NotNull List<String> zeileKurse = new ArrayList<>();

	/** Die Begründung je Fach im aktuellen Schritt */
	private final @NotNull List<String> zeileGrund = new ArrayList<>();

	/** Die Hinweise im aktuellen Schritt, sie werden nach den Zeilen der Fächer ausgegeben */
	private final @NotNull List<String> zeileHinweise = new ArrayList<>();

	/** Der Name des aktuellen Schritts ohne Fundstelle, z. B. "Religionslehre oder Ersatzfach" */
	private @NotNull String schrittName = "";

	/** Die Begründung für die nachfolgenden Markierungen im aktuellen Schritt */
	private @NotNull String grund = "";

	/** Die Anzahl der markierten Leistungskurse */
	private int anzahlLK = 0;

	/** Gibt an, ob für diesen Zustand alle Schritte durchlaufen wurden */
	private boolean abgeschlossen = false;

	/** Die Kurse, die nach § 26 (1) S. 6 als nicht belegt gelten (0 Punkte, Vertiefungskurs mit NT), für alle Zustände gemeinsam */
	private @NotNull List<String> nichtBelegt = new ArrayList<>();

	/** Die Zustände, bei denen keine weitere Markierung möglich war, für alle Zustände gemeinsam (für das Protokoll bei einem Abbruch) */
	private @NotNull List<Abi30GostAbiturMarkierungsalgorithmus> abgebrochen = new ArrayList<>();

	/** Der Abiturdaten-Manager */
	private final @NotNull AbiturdatenManager manager;

	/** Die zuvor durchgeführten Belegprüfung zu dem Projektkurs */
	private final @NotNull Abi30BelegpruefungProjektkurse belegpruefungProjektkurse;

	/** Die zuvor durchgeführten Belegprüfung zu den Abiturfächern */
	private final @NotNull Abi30BelegpruefungAbiFaecher belegpruefungAbiturfaecher;

	/** Die Belegungen der fünf Abiturfächer */
	final @NotNull AbiturFachbelegung[] abi = new AbiturFachbelegung[5];

	/** Gibt an, ob die Zulassung mit diesem Ergebniss erreicht wurde oder nicht. */
	private boolean hatZulassung = false;

	/** Die Summe der Notenpunkte, normiert nach der Formel aus der APO-Gost */
	private int summeNormiert = -1;

	/** Die Summe der Notenpunkte aller Markierungen, LKs sind doppelt gezählt */
	private int summeNotenpunkte = 0;

	/** Die Summe der markierten Kurse, LKs sind doppelt gezählt */
	private int summeKurse = 0;

	/** Die Summe der markierten Defizite im LK-Bereich */
	private int defiziteLK = 0;

	/** Die Summe der markierten Defizite im GK-Bereich */
	private int defiziteGK = 0;

	/** Gibt an, wieviele Fremdsprachen im Abiturbereich markiert wurden. */
	private int anzahlAbiFremdsprachen = 0;

	/** Gibt an, ob im Abitur eine neu einsetzende Fremdsprache markiert wurde */
	private boolean hatAbiFremspracheNeueinsetzend = false;

	/** Gibt an, ob im Abitur eine Gesellschaftswissenschaft - außer Religion - markiert wurde */
	private int anzahlAbiGesellschaftswissenschaft = 0;

	/** Gibt an, ob im Abitur Kunst oder Musik gewählt wurde */
	private boolean hatAbiKunstOderMusik = false;

	/** Die Anzahl der noch erlaubten Literatur Kurse */
	private int restErlaubtKUMUErsatz = 2;

	/** Eine Map für die Anzahl von Belegungen in einem Fachbereich */
	private final @NotNull Map<GostFachbereich, Integer> anzahlBelegungen = new HashMap<>();

	/** Die Menge der markierten Halbjahresbelegungen */
	private final @NotNull HashMap2D<Long, Integer, GostAbiturMarkierungsalgorithmusMarkierung> markiert = new HashMap2D<>();

	/** Vergleicht zwei bewertete Belegungen anhand der Note und als zweiten Kriterium anhand des Faches und als drittes Kriterium anhand des Halbjahres */
	private final @NotNull Comparator<GostAbiturMarkierungsalgorithmusBelegung> comparatorBelegungen =
			(final @NotNull GostAbiturMarkierungsalgorithmusBelegung a, final @NotNull GostAbiturMarkierungsalgorithmusBelegung b) -> {
				int tmp = b.notenpunkte - a.notenpunkte;
				if (tmp != 0) {
					return tmp;
				}
				// Ansonsten gilt die Sortierung des Faches ...
				final GostFach aFach = getFach(a.belegung);
				final GostFach bFach = getFach(b.belegung);
				if ((aFach == null) || (bFach == null)) { // Kann hier nicht auftreten - nur für den Compiler...
					return -1;
				}
				tmp = GostFachbereich.compareGostFach(aFach, bFach);
				if (tmp != 0) {
					return tmp;
				}
				// Ansonsten die des Halbjahres
				final GostHalbjahr hjA = GostHalbjahr.fromKuerzel(a.belegungHalbjahr.halbjahrKuerzel);
				final GostHalbjahr hjB = GostHalbjahr.fromKuerzel(b.belegungHalbjahr.halbjahrKuerzel);
				if ((hjA == null) || (hjB == null)) { // Kann hier nicht auftreten - nur für den Compiler...
					return -1;
				}
				return hjB.id - hjA.id;
			};

	/** Vergleicht zwei Ergebnisse miteinander und sortiert diese */
	private static final @NotNull Comparator<Abi30GostAbiturMarkierungsalgorithmus> comparatorStates =
			(final @NotNull Abi30GostAbiturMarkierungsalgorithmus a, final @NotNull Abi30GostAbiturMarkierungsalgorithmus b) -> {
				if (a.abgeschlossen == !b.abgeschlossen) {
					return a.abgeschlossen ? -1 : 1;
				}
				if (a.hatZulassung == !b.hatZulassung) {
					return a.hatZulassung ? -1 : 2;
				}
				int tmp = a.verletzungen.size() - b.verletzungen.size();
				if (tmp != 0) {
					return tmp;
				}
				tmp = b.summeNormiert - a.summeNormiert;
				if (tmp != 0) {
					return tmp;
				}
				final int aDefizite = a.defiziteLK + a.defiziteGK;
				final int bDefizite = b.defiziteLK + b.defiziteGK;
				tmp = aDefizite - bDefizite;
				if (tmp != 0) {
					return tmp;
				}
				tmp = a.defiziteLK - b.defiziteLK;
				if (tmp != 0) {
					return tmp;
				}
				tmp = a.summeKurse - b.summeKurse;
				if (tmp != 0) {
					return tmp;
				}
				final Integer aPjk = a.anzahlBelegungen.get(GostFachbereich.PROJEKTKURSE);
				final Integer bPjk = b.anzahlBelegungen.get(GostFachbereich.PROJEKTKURSE);
				return ((aPjk == null) ? 0 : aPjk) - ((bPjk == null) ? 0 : bPjk);
			};

	/**
	 * Erstellt eine neue Instanz des Markierungsalgorithmus unter Verwendung des übergebenen Abiturdaten-Manager und den zuvor
	 * durchgeführten Belegprüfungen.
	 *
	 * @param manager            der Abiturdaten-Manager
	 * @param belegpruefungen    die durchgeführten Belegprüfungen
	 */
	private Abi30GostAbiturMarkierungsalgorithmus(final @NotNull AbiturdatenManager manager, final @NotNull List<GostBelegpruefung> belegpruefungen) {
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
	}


	/**
	 * Erstellt einen neue Instanz des Algorithmus basierend auf der übergebenen Instanz.
	 *
	 * @param original   die ursprüngliche Instanz, welche kopiert wird
	 */
	private Abi30GostAbiturMarkierungsalgorithmus(final @NotNull Abi30GostAbiturMarkierungsalgorithmus original) {
		// Kopiere die Liste der Markierungen, hier wird eine andere Liste verwendet, da in dem Baum unterschiedliche Zustände vorhanden sein können
		this.ergebnis.markierungen.addAll(original.ergebnis.markierungen);
		// Kopiere das Protokoll und den Zustand der Protokollierung, da jeder Zustand seinen eigenen Weg protokolliert
		original.schreibeZeilen();
		this.protokoll.addAll(original.protokoll);
		this.wahlen.addAll(original.wahlen);
		this.verletzungen.addAll(original.verletzungen);
		this.schrittNummer = original.schrittNummer;
		this.schrittName = original.schrittName;
		this.grund = original.grund;
		this.anzahlLK = original.anzahlLK;
		this.nichtBelegt = original.nichtBelegt;
		this.abgebrochen = original.abgebrochen;
		// Kopiere die initial ermittelten Daten zur weiteren Verwendung
		this.ergebnis.erfolgreich = original.ergebnis.erfolgreich;
		this.manager = original.manager;
		this.belegpruefungProjektkurse = original.belegpruefungProjektkurse;
		this.belegpruefungAbiturfaecher = original.belegpruefungAbiturfaecher;
		for (int i = 0; i < this.abi.length; i++) {
			this.abi[i] = original.abi[i];
		}
		// Übernehme den aktuellen Zustand des Originals, da an diesem Baum-Knoten eine Aufspaltung von diesem Zustand aus erfolgt
		this.summeNormiert = original.summeNormiert;
		this.hatZulassung = original.hatZulassung;
		this.summeNotenpunkte = original.summeNotenpunkte;
		this.summeKurse = original.summeKurse;
		this.defiziteLK = original.defiziteLK;
		this.defiziteGK = original.defiziteGK;
		this.anzahlAbiFremdsprachen = original.anzahlAbiFremdsprachen;
		this.anzahlAbiGesellschaftswissenschaft = original.anzahlAbiGesellschaftswissenschaft;
		this.hatAbiFremspracheNeueinsetzend = original.hatAbiFremspracheNeueinsetzend;
		this.hatAbiKunstOderMusik = original.hatAbiKunstOderMusik;
		this.restErlaubtKUMUErsatz = original.restErlaubtKUMUErsatz;
		for (final Map.@NotNull Entry<GostFachbereich, Integer> e : original.anzahlBelegungen.entrySet()) {
			this.anzahlBelegungen.put(e.getKey(), e.getValue());
		}
		for (final Map.@NotNull Entry<Long, Map<Integer, GostAbiturMarkierungsalgorithmusMarkierung>> e1 : original.markiert.getEntrySet()) {
			for (final Map.@NotNull Entry<Integer, GostAbiturMarkierungsalgorithmusMarkierung> e2 : e1.getValue().entrySet()) {
				this.markiert.put(e1.getKey(), e2.getKey(), e2.getValue());
			}
		}
	}


	/**
	 * Führt eine automatische Markierung von Halbjahresbelegungen zur Verwendung in Block II
	 * von anrechenbaren Kursen für die Abiturberechnung durch. Vorraussetzung hierfür ist, dass
	 * alle anrechenbare Kurse ein gültige Note zugeordnet haben.
	 *
	 * @param manager           der Manager zur Verwaltung der Abiturdaten.
	 * @param belegpruefungen   die zuvor durchgeführten Belegprüfung der Laufbahnplanung
	 *
	 * @return das Ergebnis der Berechnung
	 */
	public static @NotNull GostAbiturMarkierungsalgorithmusErgebnis berechne(final @NotNull AbiturdatenManager manager,
			final @NotNull List<GostBelegpruefung> belegpruefungen) {
		// Initialisiere den Algorithmus
		final @NotNull Abi30GostAbiturMarkierungsalgorithmus initialState = new Abi30GostAbiturMarkierungsalgorithmus(manager, belegpruefungen);
		if (!initialState.init()) {
			return initialState.schreibeAbbruch(initialState);
		}

		// Prüfe ausgehend vom initialen Zustand als Wurzel eines Baums mit den möglichen States die unterschiedlichen Varianten
		// von Markierungen und bestimme deren Gesamtpunktzahl für den Vergleich. Beginne dabei mit der Markierung der ersten Fremdsprache.
		// Auch Varianten ohne mögliche Zulassung werden bis zum Ende berechnet (Teilmarkierung).
		final @NotNull List<Abi30GostAbiturMarkierungsalgorithmus> states = initialState.markiereErsteFremsprache();
		if (states.isEmpty()) {
			return initialState.schreibeAbbruch(initialState.abgebrochen.isEmpty() ? initialState : initialState.abgebrochen.getLast());
		}

		// Sortiere die Zustände, um das Ergebnis des Markierungsalgorithmus zu ermitteln, welches am besten geeignet ist
		states.sort(comparatorStates);

		// Schreibe das Ergebnis für den gewählten Zustand der Markierungsberechnung in das Ergebnis und gebe dieses zurück.
		// Der Algorithmus gilt nur als erfolgreich, wenn mit der Markierung die Zulassung erreicht wird.
		final @NotNull Abi30GostAbiturMarkierungsalgorithmus state = states.getFirst();
		state.schreibeErgebnis();
		state.ergebnis.log = state.erzeugeLog(states);
		state.ergebnis.erfolgreich = state.hatZulassung;
		return state.ergebnis;
	}


	/**
	 * Erzeugt das Ergebnis, wenn keine Markierung möglich war. Das Log enthält das Protokoll des übergebenen Zustands.
	 *
	 * @param state   der Zustand, dessen Protokoll ausgegeben wird
	 *
	 * @return das Ergebnis
	 */
	private @NotNull GostAbiturMarkierungsalgorithmusErgebnis schreibeAbbruch(final @NotNull Abi30GostAbiturMarkierungsalgorithmus state) {
		state.schreibeZeilen();
		ergebnis.log = new ArrayList<>(state.protokoll);
		ergebnis.log.add("=> Es ist keine Markierung möglich.");
		ergebnis.erfolgreich = false;
		ergebnis.markierungen.clear();
		return ergebnis;
	}


	/**
	 * Schreibt den übergeben Text in das Ergebnis-Log für den Algorithmus
	 *
	 * @param text   der zu loggende Text
	 */
	private void log(final @NotNull String text) {
		zeileHinweise.add("  " + text.trim());
	}


	/**
	 * Schreibt den übergeben Text in das Ergebnis-Log für den Algorithmus, falls die übergebene Bedingung erfüllt ist
	 *
	 * @param bedingung   die Bedingung
	 * @param text        der zu loggende Text
	 */
	private void log(final boolean bedingung, final @NotNull String text) {
		if (bedingung) {
			log(text);
		}
	}


	/**
	 * Schreibt den übergeben Text in das Ergebnis-Log für den Algorithmus, falls die übergebene Bedingung erfüllt ist.
	 * Ist die Bedingung erfüllt, so wird zusätzlich eingetragen, dass die Ausführung des Algorithmus fehlgeschlagen ist.
	 *
	 * @param bedingung   die Bedingung
	 * @param text        der zu loggende Text
	 */
	private void logAndFail(final boolean bedingung, final @NotNull String text) {
		if (bedingung) {
			log(text);
			ergebnis.erfolgreich = false;
		}
	}


	/**
	 * Beginnt einen neuen Schritt im Protokoll.
	 *
	 * @param titel   der Titel des Schritts mit der Fundstelle in der APO-GOSt
	 */
	private void schritt(final @NotNull String titel) {
		schreibeZeilen();
		schrittNummer++;
		grund = "";
		final int pos = titel.indexOf(" (§");
		schrittName = (pos < 0) ? titel : titel.substring(0, pos);
		protokoll.add("Schritt " + schrittNummer + " – " + titel);
	}


	/**
	 * Vermerkt eine nicht erfüllbare Einbringungspflicht. Der Zustand wird trotzdem weiter berechnet (Teilmarkierung),
	 * eine Zulassung ist mit ihm aber nicht mehr möglich.
	 *
	 * @param text   die Beschreibung der nicht erfüllbaren Einbringungspflicht
	 */
	private void verletzung(final @NotNull String text) {
		verletzungen.add(text);
		log("✗ " + text);
	}


	/**
	 * Vermerkt, dass von diesem Zustand aus keine weitere Markierung möglich ist.
	 *
	 * @param text   der Grund
	 */
	private void abbruch(final @NotNull String text) {
		log("✗ " + text);
		abgebrochen.add(this);
	}


	/**
	 * Ergänzt einen Text rechtsbündig mit Leerzeichen auf die angegebene Länge.
	 *
	 * @param text    der Text
	 * @param laenge  die Länge
	 *
	 * @return der ergänzte Text
	 */
	private static @NotNull String pad(final @NotNull String text, final int laenge) {
		final @NotNull StringBuilder sb = new StringBuilder();
		sb.append(text);
		while (sb.length() < laenge) {
			sb.append(" ");
		}
		return sb.toString();
	}


	/**
	 * Schreibt die gesammelten Markierungen des aktuellen Schritts als eine Zeile je Fach in das Protokoll.
	 */
	private void schreibeZeilen() {
		for (int i = 0; i < zeileFach.size(); i++) {
			final @NotNull List<String> kurse = new ArrayList<>();
			for (int j = 0; j < 4; j++) {
				final @NotNull String kurs = zeileKurse.get((4 * i) + j);
				if (!kurs.isEmpty()) {
					kurse.add(kurs);
				}
			}
			final @NotNull String textKurse = verbinde(kurse, ", ");
			final @NotNull String grundZeile = zeileGrund.get(i);
			final @NotNull String kuerzel = zeileFach.get(i);
			protokoll.add("  " + pad(kuerzel, Math.max(8, kuerzel.length() + 1)) + (grundZeile.isEmpty() ? textKurse : (pad(textKurse, 38) + grundZeile)));
		}
		protokoll.addAll(zeileHinweise);
		zeileFach.clear();
		zeileKurse.clear();
		zeileGrund.clear();
		zeileHinweise.clear();
	}


	/**
	 * Vermerkt die Markierung eines Kurses für das Protokoll des aktuellen Schritts.
	 *
	 * @param kuerzel      das Anzeigekürzel des Faches
	 * @param hj           das Halbjahr
	 * @param notenpunkte  die Notenpunkte
	 * @param istDefizit   gibt an, ob es sich um ein Defizit handelt
	 */
	private void vermerkeMarkierung(final @NotNull String kuerzel, final @NotNull GostHalbjahr hj, final int notenpunkte, final boolean istDefizit) {
		final @NotNull String kurs = hj.kuerzel + " " + notenpunkte + (istDefizit ? "*" : "");
		final int index = hj.id - GostHalbjahr.Q11.id;
		for (int i = 0; i < zeileFach.size(); i++) {
			if (zeileFach.get(i).equals(kuerzel)) {
				zeileKurse.set((4 * i) + index, kurs);
				return;
			}
		}
		for (int j = 0; j < 4; j++) {
			zeileKurse.add((j == index) ? kurs : "");
		}
		zeileFach.add(kuerzel);
		zeileGrund.add(grund);
	}


	/**
	 * Fügt die Texte mit dem angegebenen Trennzeichen zusammen.
	 *
	 * @param texte       die Texte
	 * @param trenner     das Trennzeichen
	 *
	 * @return der zusammengefügte Text
	 */
	private static @NotNull String verbinde(final @NotNull List<String> texte, final @NotNull String trenner) {
		final @NotNull StringBuilder sb = new StringBuilder();
		for (final @NotNull String text : texte) {
			if (sb.length() > 0) {
				sb.append(trenner);
			}
			sb.append(text);
		}
		return sb.toString();
	}


	/**
	 * Erzeugt das Log für das Ergebnis aus dem Protokoll dieses Zustands, einer Übersicht der verglichenen Varianten,
	 * dem Ergebnis und den Zulassungsbedingungen.
	 *
	 * @param states   alle berechneten Zustände, sortiert, dieser Zustand ist der erste
	 *
	 * @return das Log
	 */
	private @NotNull List<String> erzeugeLog(final @NotNull List<Abi30GostAbiturMarkierungsalgorithmus> states) {
		schreibeZeilen();
		final @NotNull List<String> zeilen = new ArrayList<>(protokoll);
		zeilen.add("");
		if (states.size() == 1) {
			zeilen.add("Verglichene Varianten: 1 (keine Wahlmöglichkeit bei den Pflichtkursen).");
		} else {
			zeilen.add("Verglichene Varianten: " + states.size());
			zeilen.add("  Gewählt: " + beschreibeVariante());
			for (int i = 1; (i < states.size()) && (i <= 10); i++) {
				final @NotNull Abi30GostAbiturMarkierungsalgorithmus s = states.get(i);
				final @NotNull String grundVerworfen = (this.hatZulassung && !s.hatZulassung) ? "keine Zulassung"
						: ((s.verletzungen.size() > this.verletzungen.size()) ? "mehr nicht erfüllte Einbringungspflichten"
								: ((s.summeNormiert < this.summeNormiert) ? "weniger Punkte" : "gleichwertig, nachrangig"));
				zeilen.add("  Verworfen: " + s.beschreibeVariante() + ": " + s.summeNormiert + " Punkte, " + (s.defiziteLK + s.defiziteGK)
						+ " Defizite → " + grundVerworfen);
			}
			if (states.size() > 11) {
				zeilen.add("  ... und " + (states.size() - 11) + " weitere Varianten.");
			}
		}

		final int defizite = defiziteLK + defiziteGK;
		final int zehntel = (int) Math.round((400.0 * summeNotenpunkte) / 44.0);
		zeilen.add("");
		zeilen.add("Ergebnis");
		zeilen.add("  Eingebracht: " + summeKurse + " Kurse (" + anzahlLK + " LK doppelt gewichtet + " + (summeKurse - anzahlLK) + " weitere)");
		zeilen.add("  Defizite: " + defizite + ", davon " + defiziteLK + " im LK" + ((defizite > 0) ? "   (* = Defizit)" : ""));
		zeilen.add("  Punkte Block I: P = " + summeNotenpunkte + ", E I = " + summeNotenpunkte + " / 44 × 40 = " + (zehntel / 10) + "," + (zehntel % 10)
				+ " → " + summeNormiert);
		zeilen.add("Zulassung (§ 27 (2), § 24 (2))");
		zeilen.add(nichtBelegt.isEmpty() ? "  ✓ 40 Kurse belegt"
				: ("  ✗ 40 Kurse belegt: als nicht belegt " + ((nichtBelegt.size() == 1) ? "gilt " : "gelten ") + verbinde(nichtBelegt, ", ")
						+ " (§ 26 (1) S. 6)"));
		zeilen.add(verletzungen.isEmpty() ? "  ✓ Einbringungspflichten erfüllt" : ("  ✗ Einbringungspflichten: " + verbinde(verletzungen, "; ")));
		zeilen.add(((summeKurse == 36) ? "  ✓" : "  ✗") + " 36 Kurse: " + summeKurse);
		zeilen.add(((defizite <= 7) ? "  ✓" : "  ✗") + " höchstens 7 Defizite: " + defizite);
		zeilen.add(((defiziteLK <= 3) ? "  ✓" : "  ✗") + " höchstens 3 Defizite im LK: " + defiziteLK);
		zeilen.add(((summeNormiert >= 200) ? "  ✓" : "  ✗") + " mindestens 200 Punkte: " + summeNormiert);
		zeilen.add(hatZulassung ? "=> Zulassung." : "=> Keine Zulassung. Die Markierung wird als Teilmarkierung übernommen.");
		return zeilen;
	}


	/**
	 * Beschreibt die bei den Fallunterscheidungen getroffene Wahl dieses Zustands.
	 *
	 * @return die Beschreibung
	 */
	private @NotNull String beschreibeVariante() {
		return wahlen.isEmpty() ? "ohne Wahl" : verbinde(wahlen, "; ");
	}


	/**
	 * Initialisiert den Zustand des Markierungsalgorithmus mit Markierungen von Kursen, welche auf jeden Fall
	 * markiert werden müssen. Diese bilden die Grundlage für späteren Markierungsschritte.
	 *
	 * @return true, falls nach der Initialisierung noch eine Markierung möglich ist, und ansonsten false
	 */
	private boolean init() {
		protokoll.add("Markierungsalgorithmus Abitur 2030");
		// Schwerpunkt bestimmen (SprachenSP, NWSP)
		final boolean hatSchwerpunktFremdsprachen =
				2 <= manager.zaehleBelegungInHalbjahren(manager.getFachbelegungen(GostFachbereich.FREMDSPRACHE), GostHalbjahr.Q22);
		final boolean hatSchwerpunktNaturwissenschaften =
				2 <= manager.zaehleBelegungInHalbjahren(manager.getFachbelegungen(GostFachbereich.NATURWISSENSCHAFTLICH), GostHalbjahr.Q22);
		final @NotNull String schwerpunkt = (hatSchwerpunktFremdsprachen && hatSchwerpunktNaturwissenschaften) ? "Fremdsprachen und Naturwissenschaften"
				: (hatSchwerpunktFremdsprachen ? "Fremdsprachen" : (hatSchwerpunktNaturwissenschaften ? "Naturwissenschaften" : "keiner"));
		protokoll.add("Ausgangslage: Schwerpunkt " + schwerpunkt + "; Abiturfächer " + beschreibeAbiturfaecher() + "; " + beschreibeProjektkurs() + ".");
		// Kurse, die als nicht belegt gelten, verhindern die Zulassung. Es wird trotzdem eine Teilmarkierung berechnet.
		nichtBelegt = manager.getNichtBelegteKurseQualifikationsphase();
		if (!nichtBelegt.isEmpty()) {
			protokoll.add("Als nicht belegt " + ((nichtBelegt.size() == 1) ? "gilt " : "gelten ") + verbinde(nichtBelegt, ", ")
					+ " (§ 26 (1) S. 6): Die 40 Kurse werden nicht erreicht, eine Zulassung ist nicht möglich. Es wird eine Teilmarkierung berechnet.");
		}
		protokoll.add("");
		// Markierung der Abiturfächer
		if (!markiereAbiturfaecher()) {
			return false;
		}
		// Markierung des Faches Deutsch, sofern es kein Abiturfach ist
		if (!markiereDeutsch()) {
			return false;
		}
		// Markierung des Faches Mathematik, sofern es kein Abiturfach ist
		return markiereMathematik();
	}


	/**
	 * Schreibt die gesetzten Markierung in das Ergebnis und trägt zusätzlich für die nicht markierten Kursbelegungen ein, dass diese
	 * nicht markiert sind.
	 */
	private void schreibeErgebnis() {
		// Iteriere durch alle Fachbelegung und erzeuge jeweils die Einträge für die zu setzenden Markierungen
		for (final @NotNull AbiturFachbelegung belegung : manager.daten().fachbelegungen) {
			// Bestimme das Fach der Belegung
			final GostFach fach = getFach(belegung);
			if (fach == null) {
				return;
			}
			// Prüfe, ob die Belegung überhaupt Abiturrelevant ist
			if (GostFachbereich.getBereiche(fach).isEmpty()) {
				continue;
			}
			// Durchwandere die einzelnen Halbjahresbelegungen der Qualifikationsphase, und füge die Markierungsinformationen zum Ergebnis hinzu
			for (final @NotNull GostHalbjahr hj : GostHalbjahr.getQualifikationsphase()) {
				final AbiturFachbelegungHalbjahr hjBelegung = belegung.belegungen[hj.id];
				if (hjBelegung == null) {
					continue;
				}
				GostAbiturMarkierungsalgorithmusMarkierung markierung = markiert.getOrNull(fach.id, hj.id);
				if (markierung == null) {
					markierung = new GostAbiturMarkierungsalgorithmusMarkierung();
					markierung.idFach = fach.id;
					markierung.idHalbjahr = hj.id;
					markierung.markiert = false;
				}
				ergebnis.markierungen.add(markierung);
			}
		}
	}


	/**
	 * Beschreibt die Abiturfächer für das Protokoll, z. B. "M (LK), SW (LK), D, BI, E".
	 *
	 * @return die Beschreibung
	 */
	private @NotNull String beschreibeAbiturfaecher() {
		final @NotNull List<String> texte = new ArrayList<>();
		final @NotNull GostAbiturFach[] abifaecher = { GostAbiturFach.LK1, GostAbiturFach.LK2, GostAbiturFach.AB3, GostAbiturFach.AB4, GostAbiturFach.AB5 };
		for (final @NotNull GostAbiturFach abifach : abifaecher) {
			final AbiturFachbelegung belegung = belegpruefungAbiturfaecher.getAbiturfach(abifach);
			final GostFach fach = (belegung == null) ? null : manager.faecher().get(belegung.fachID);
			if (fach != null) {
				texte.add(fach.kuerzelAnzeige + (((abifach == GostAbiturFach.LK1) || (abifach == GostAbiturFach.LK2)) ? " (LK)" : ""));
			}
		}
		return verbinde(texte, ", ");
	}


	/**
	 * Beschreibt den Projektkurs für das Protokoll.
	 *
	 * @return die Beschreibung
	 */
	private @NotNull String beschreibeProjektkurs() {
		final AbiturFachbelegung projektkurs = belegpruefungProjektkurse.getProjektkurs();
		final GostFach fach = (projektkurs == null) ? null : manager.faecher().get(projektkurs.fachID);
		if ((projektkurs == null) || (fach == null)) {
			return "kein Projektkurs";
		}
		return "Projektkurs " + fach.kuerzelAnzeige + ((projektkurs.abiturFach == null) ? " (kein Abiturfach)" : " (5. Abiturfach)");
	}


	/**
	 * Ermittel die Menge aller Sprachbelegungen, die für den Sprachenschwerpunkt in Frage kommen.
	 *
	 * @return die Menge aller Sprachbelegungen, die für den Sprachenschwerpunkt in Frage kommen
	 */
	private @NotNull Set<AbiturFachbelegung> getSprachbelegungenFuerSchwerpunkt() {
		// Bestimme alle Sprach-Belegungen, die für den Sprachenschwerpunkt in Frage kommen
		final @NotNull Set<AbiturFachbelegung> belegungen = new HashSet<>();
		final @NotNull Set<String> belegteFremdsprachen = new HashSet<>();
		for (final @NotNull AbiturFachbelegung belegung : manager.getRelevanteFachbelegungen(GostFachbereich.FREMDSPRACHE)) {
			if ((manager.pruefeBelegungMitSchriftlichkeit(belegung, GostSchriftlichkeit.SCHRIFTLICH, GostHalbjahr.Q11, GostHalbjahr.Q12, GostHalbjahr.Q21))
					&& (manager.pruefeBelegung(belegung, GostHalbjahr.Q22))) {
				final GostFach fach = manager.getFach(belegung);
				if (fach == null) { // Dieser Fehlerfall sollte nicht auftreten...
					continue;
				}
				final String fs = GostFachUtils.getFremdsprache(fach);
				if (fs != null) {
					belegteFremdsprachen.add(fs);
					belegungen.add(belegung);
				}
			}
		}
		// Prüfe, ob auch ein bilinguales Sachfach als Schwerpunktfach in Frage kommt. Dafür darf die Bili-Sprache nicht schon als Schwerpunktsprache in Frage kommen
		for (final @NotNull AbiturFachbelegung belegung : manager.getFachbelegungenBilingual()) {
			if ((manager.pruefeBelegungMitSchriftlichkeit(belegung, GostSchriftlichkeit.SCHRIFTLICH, GostHalbjahr.Q11, GostHalbjahr.Q12, GostHalbjahr.Q21))
					&& (manager.pruefeBelegung(belegung, GostHalbjahr.Q22))) {
				final GostFach fach = manager.getFach(belegung);
				if ((fach == null) || belegteFremdsprachen.contains(fach.biliSprache)) {
					continue;
				}
				belegungen.add(belegung);
			}
		}
		return belegungen;
	}


	/**
	 * Bestimmt das Fach für die übergeben Abiturfachbelegung.
	 *
	 * @param belegung   die Fachbelegung
	 *
	 * @return das Fach
	 */
	private GostFach getFach(final @NotNull AbiturFachbelegung belegung) {
		final GostFach fach = manager.faecher().get(belegung.fachID);
		logAndFail(fach == null, "Fehler im Algorithmus: Kann das Fach mit der ID " + belegung.fachID
				+ " nicht bestimmen. Überprüfen Sie die Fächerdefinition für dieses Fach.");
		return fach;
	}


	/**
	 * Bestimme die zwei besten Halbjahresbelegungen und gib die Halbjahre zurück.
	 *
	 * @param belegung   die Fachbelegung
	 *
	 * @return die beiden besten Halbjahre
	 */
	private @NotNull GostHalbjahr[] getZweiBesteBelegungen(final @NotNull AbiturFachbelegung belegung) {
		// Bestimme die beiden besten Halbjahresbewertungen
		final @NotNull GostHalbjahr[] result = new GostHalbjahr[2];
		int np1 = -1;
		int np2 = -1;
		for (final @NotNull GostHalbjahr hj : GostHalbjahr.getQualifikationsphase()) {
			final int np = getNotenpunkte(belegung, hj); // 0 Punkte ist nicht belegt und -1 wird hier bei Nicht-Belegung zurückgegeben
			if (np <= 0) {
				continue;
			}
			if ((result[0] == null) || (np > np1)) {
				result[1] = result[0];
				np2 = np1;
				result[0] = hj;
				np1 = np;
			} else if ((result[1] == null) || (np > np2)) {
				result[1] = hj;
				np2 = np;
			}
		}
		return result;
	}


	/**
	 * Erhöht die Anzahl der Belegungen in dem angegebenen Fachbereich, sofern das Fach zu dem Fachbereich
	 * gehört.
	 *
	 * @param fb     der Fachbereich
	 * @param fach   das Fach, welches belegt wurde
	 */
	private void increaseBelegungInFachbereich(final @NotNull GostFachbereich fb, final @NotNull GostFach fach) {
		if (fb.hat(fach)) {
			Integer anzahl = anzahlBelegungen.computeIfAbsent(fb, k -> 0);
			if (anzahl == null) {
				anzahl = 0;
			}
			anzahlBelegungen.put(fb, anzahl + 1);
		}
	}


	/**
	 * Bestimmt die Summe der Notenpunkte einer Belegung in den angegebenen Halbjahren. Sollte die Belegung
	 * nicht vorhanden oder fehlerhaft sein, so wird -1 zurückgegeben.
	 *
	 * @param belegung    die Fachbelegung
	 * @param halbjahre   die Halbjahre
	 *
	 * @return die Summe der Notenpunkte
	 */
	private int getNotenpunkte(final @NotNull AbiturFachbelegung belegung, final @NotNull GostHalbjahr... halbjahre) {
		int summe = 0;
		for (final GostHalbjahr hj : halbjahre) {
			final AbiturFachbelegungHalbjahr hjBelegung = belegung.belegungen[hj.id];
			// Prüfe ob die Halbjahresbelegung existiert
			if (hjBelegung == null) {
				return -1;
			}
			// Prüfe, ob eine Note gesetzt wurde
			if ((hjBelegung.notenkuerzel == null) || (hjBelegung.notenkuerzel.isBlank())) {
				return -1;
			}
			final @NotNull Note note = Note.fromKuerzel(hjBelegung.notenkuerzel);
			if (!note.istNote(manager.getSchuljahr())) {
				return -1;
			}
			final NoteKatalogEintrag nke = note.daten(manager.getSchuljahr());
			if (nke == null) {
				return -1;
			}
			if (nke.notenpunkte == null) {
				return -1;
			}
			summe += nke.notenpunkte;
		}
		return summe;
	}


	private boolean markiereHalbjahresbelegung(final @NotNull AbiturFachbelegung belegung, final @NotNull GostHalbjahr hj) {
		// Ein bereits markierter Kurs wird nicht ein zweites Mal gezählt
		if (markiert.contains(belegung.fachID, hj.id)) {
			return true;
		}
		final boolean istAbiturbereich = (belegung.abiturFach != null);
		final GostFach fach = getFach(belegung);
		if (fach == null) {
			return false;
		}
		final AbiturFachbelegungHalbjahr hjBelegung = belegung.belegungen[hj.id];
		// Prüfe ob die Halbjahresbelegung existiert
		if (hjBelegung == null) {
			log(istAbiturbereich, "%s %s: Das Abiturfach ist nicht belegt.".formatted(fach.kuerzelAnzeige, hj.kuerzel));
			return false;
		}
		// Prüfe, ob eine Note gesetzt wurde
		if ((hjBelegung.notenkuerzel == null) || (hjBelegung.notenkuerzel.isBlank())) {
			log("%s %s: keine Note, der Kurs ist nicht einbringbar.".formatted(fach.kuerzelAnzeige, hj.kuerzel));
			return false;
		}
		final @NotNull Note note = Note.fromKuerzel(hjBelegung.notenkuerzel);
		if (!note.istNote(manager.getSchuljahr())) {
			log("%s %s: keine Note (%s), der Kurs ist nicht einbringbar.".formatted(fach.kuerzelAnzeige, hj.kuerzel, hjBelegung.notenkuerzel));
			return false;
		}
		// Ein Kurs mit 0 Punkten gilt als nicht belegt und ist nicht einbringbar (§ 26 (1) S. 6)
		if (note == Note.UNGENUEGEND) {
			log("%s %s: 0 Punkte, der Kurs gilt als nicht belegt und ist nicht einbringbar.".formatted(fach.kuerzelAnzeige, hj.kuerzel));
			return false;
		}
		// Prüfe LK-Bereich bzw. GK-Bereich
		// Addiere die Notenpunkte und die Anzahl der Kurse, zähle LK-Belegungen dabei doppelt
		final NoteKatalogEintrag nke = note.daten(manager.getSchuljahr());
		if ((nke == null) || (nke.notenpunkte == null)) {
			log("Interner Fehler: Der Note sind keine Notenpunkte zugeordnet.");
			return false;
		}
		// Prüfe auf Defizite im LK-Bereich bzw. GK-Bereich. Zu viele Defizite verhindern die Zulassung, die Markierung wird aber fortgesetzt.
		final boolean istLKBelegung = GostKursart.LK.kuerzel.equals(hjBelegung.kursartKuerzel);
		final boolean istDefizit = (note == Note.AUSREICHEND_MINUS) || (note == Note.MANGELHAFT_PLUS) || (note == Note.MANGELHAFT) || (note == Note.MANGELHAFT_MINUS);
		if (istDefizit && istLKBelegung) {
			defiziteLK++;
		} else if (istDefizit) {
			defiziteGK++;
		}
		summeNotenpunkte += (istLKBelegung ? 2 : 1) * nke.notenpunkte;
		summeKurse++;
		if (istLKBelegung) {
			anzahlLK++;
		}

		// Zähle die Belegungen in einzelnen Fachbereich
		increaseBelegungInFachbereich(GostFachbereich.DEUTSCH, fach);
		increaseBelegungInFachbereich(GostFachbereich.FREMDSPRACHE, fach);
		increaseBelegungInFachbereich(GostFachbereich.KUNST_MUSIK, fach);
		increaseBelegungInFachbereich(GostFachbereich.GESCHICHTE, fach);
		increaseBelegungInFachbereich(GostFachbereich.SOZIALWISSENSCHAFTEN, fach);
		increaseBelegungInFachbereich(GostFachbereich.GESELLSCHAFTSWISSENSCHAFTLICH, fach);
		increaseBelegungInFachbereich(GostFachbereich.GESELLSCHAFTSWISSENSCHAFTLICH_MIT_RELIGION, fach);
		increaseBelegungInFachbereich(GostFachbereich.PHILOSOPHIE, fach);
		increaseBelegungInFachbereich(GostFachbereich.RELIGION, fach);
		increaseBelegungInFachbereich(GostFachbereich.MATHEMATIK, fach);
		increaseBelegungInFachbereich(GostFachbereich.NATURWISSENSCHAFTLICH_KLASSISCH, fach);
		increaseBelegungInFachbereich(GostFachbereich.NATURWISSENSCHAFTLICH_NEU_EINSETZEND, fach);
		increaseBelegungInFachbereich(GostFachbereich.NATURWISSENSCHAFTLICH, fach);
		increaseBelegungInFachbereich(GostFachbereich.PROJEKTKURSE, fach);
		// Setze die Markierung
		final @NotNull GostAbiturMarkierungsalgorithmusMarkierung markierung = new GostAbiturMarkierungsalgorithmusMarkierung();
		markierung.idFach = belegung.fachID;
		markierung.idHalbjahr = hj.id;
		markierung.markiert = true;
		markiert.put(markierung.idFach, markierung.idHalbjahr, markierung);
		vermerkeMarkierung(getAnzeigekuerzel(fach), hj, nke.notenpunkte, istDefizit);
		return true;
	}


	private boolean markiereBelegungDurchgaengig(final AbiturFachbelegung belegung) {
		if (belegung == null) {
			verletzung("Es liegt keine Fachbelegung vor.");
			return false;
		}
		final GostFach fach = getFach(belegung);
		if (fach == null) {
			return false;
		}
		boolean vollstaendig = true;
		// Prüfe, auch ob die Fachbelegung auch zwischenzeitlich bilinguale und nicht bilinguale Kurse hat
		final @NotNull List<AbiturFachbelegung> fachbelegungen = manager.getFachbelegungByFachkuerzel(fach.kuerzel);

		// Iteriere durch alle Halbjahres-Belegungen
		for (final GostHalbjahr hj : GostHalbjahr.getQualifikationsphase()) {
			// Bestimme die Halbjahresbelegung so, dass auch ein Wechsel zwischen bilingual und nicht bilingual berücksichtigt wird
			AbiturFachbelegung current = null;
			for (final @NotNull AbiturFachbelegung fb : fachbelegungen) {
				if (fb.belegungen[hj.id] != null) {
					if (current != null) {
						log("  Die gleichzeitige Belegung eines Sachfaches bilingual und nicht-biligual ist nicht zulässig.");
						return false;
					}
					current = fb;
				}
			}

			// Ist ein Kurs nicht belegt oder nicht einbringbar, so ist die Einbringungspflicht nicht erfüllt. Die übrigen Kurse werden trotzdem markiert.
			if (current == null) {
				log("%s %s: nicht belegt.".formatted(fach.kuerzelAnzeige, hj.kuerzel));
				vollstaendig = false;
				continue;
			}
			// Prüfe, on die Belegung bereits markiert wurde - wenn nicht, dann versuche eine Belegung
			if ((this.markiert.getOrNull(fach.id, hj.id) == null) && (!markiereHalbjahresbelegung(current, hj))) {
				vollstaendig = false;
			}
		}
		if (!vollstaendig) {
			verletzung("%s ist nicht in allen vier Halbjahren einbringbar.".formatted(fach.kuerzelAnzeige));
		}
		return true;
	}


	/**
	 * Gibt die Belegung des in der Laufbahn gewählten Referenzfaches zurück, sofern der Projektkurs 5. Abiturfach ist. Dann sind
	 * die beiden Kurse des Referenzfaches in der Q1 einzubringen (§ 26 (2) APO-GOSt).
	 *
	 * @return die Belegung des Referenzfaches oder null
	 */
	private AbiturFachbelegung getReferenzfachAbitur() {
		final AbiturFachbelegung projektkurs = belegpruefungProjektkurse.getProjektkurs();
		if ((projektkurs == null) || (projektkurs.abiturFach == null) || (projektkurs.idReferenzfach == null)) {
			return null;
		}
		return manager.getFachbelegungByID(projektkurs.idReferenzfach);
	}


	/**
	 * Prüft, ob die übergebene Belegung das Referenzfach des Projektkurses als 5. Abiturfach ist und in der Q1 eingebracht
	 * werden kann. Dann werden die beiden Q1-Kurse markiert, da sie ohnehin einzubringen sind und so zugleich die Pflicht des
	 * aktuellen Schritts erfüllen (wie in der Belegprüfung).
	 *
	 * @param belegung   die Fachbelegung
	 *
	 * @return true, wenn die beiden Q1-Kurse des Referenzfaches markiert wurden
	 */
	private boolean markiereReferenzfachQ1(final @NotNull AbiturFachbelegung belegung) {
		final AbiturFachbelegung referenzfach = getReferenzfachAbitur();
		if ((referenzfach == null) || (referenzfach.fachID != belegung.fachID) || (getNotenpunkte(belegung, GostHalbjahr.Q11) <= 0)
				|| (getNotenpunkte(belegung, GostHalbjahr.Q12) <= 0)) {
			return false;
		}
		grund = (grund.isEmpty() ? "" : (grund + ", ")) + "zugleich Referenzfach des Projektkurses";
		return markiereHalbjahresbelegung(belegung, GostHalbjahr.Q11) && markiereHalbjahresbelegung(belegung, GostHalbjahr.Q12);
	}


	/**
	 * Markiert die beiden besten Halbjahresbelegungen der Qualifikationsphase aus der
	 * übergebenen Menge der Fachbelegungen.
	 *
	 * @param belegungen   die Belegungen
	 *
	 * @return true, wenn die Markierungen erfolgreich waren, und ansonsten false
	 */
	private boolean markiereZweiBeste(final @NotNull List<AbiturFachbelegung> belegungen) {
		// Ist eine der Belegungen das Referenzfach des Projektkurses als 5. Abiturfach, so erfüllen dessen Q1-Kurse die Pflicht
		for (final @NotNull AbiturFachbelegung belegung : belegungen) {
			if (markiereReferenzfachQ1(belegung)) {
				return true;
			}
		}

		final @NotNull AbiturFachbelegung[] resBelegung = new AbiturFachbelegung[2];
		final @NotNull GostFach[] resFach = new GostFach[2];
		final @NotNull GostHalbjahr[] resHalbjahre = new GostHalbjahr[2];
		final @NotNull int[] resNotenpunkte = new int[2];
		for (final @NotNull AbiturFachbelegung belegung : belegungen) {
			final GostFach fach = getFach(belegung);
			if (fach == null) {
				continue;
			}
			// Bestimme die beiden besten Halbjahresbewertungen
			final @NotNull GostHalbjahr[] halbjahre = getZweiBesteBelegungen(belegung);
			for (final @NotNull GostHalbjahr hj : halbjahre) {
				if (hj == null) {
					continue;
				}
				final int np = getNotenpunkte(belegung, hj);
				if ((resBelegung[0] == null) || (np > resNotenpunkte[0])) {
					resBelegung[1] = resBelegung[0];
					resFach[1] = resFach[0];
					resHalbjahre[1] = resHalbjahre[0];
					resNotenpunkte[1] = resNotenpunkte[0];
					resBelegung[0] = belegung;
					resFach[0] = fach;
					resHalbjahre[0] = hj;
					resNotenpunkte[0] = np;
				} else if ((resBelegung[1] == null) || (np > resNotenpunkte[1])) {
					resBelegung[1] = belegung;
					resFach[1] = fach;
					resHalbjahre[1] = hj;
					resNotenpunkte[1] = np;
				}
			}
		}

		// Markiere die beiden besten Kurse. Sind weniger als zwei Kurse einbringbar, so werden die möglichen markiert (Teilmarkierung).
		int anzahl = 0;
		for (int i = 0; i < 2; i++) {
			final AbiturFachbelegung b = resBelegung[i];
			final GostHalbjahr hj = resHalbjahre[i];
			if ((b != null) && (hj != null) && markiereHalbjahresbelegung(b, hj)) {
				anzahl++;
			}
		}
		if (anzahl < 2) {
			verletzung("%s: nur %d statt zwei Kurse einbringbar.".formatted(schrittName, anzahl));
		}
		return true;
	}


	/**
	 * Vermerkt bei einer Fallunterscheidung die Wahl dieses Zustands und setzt die Begründung für die folgenden Markierungen.
	 *
	 * @param bereich    der Bereich der Fallunterscheidung, z. B. "Kunst, Musik oder Literatur"
	 * @param kuerzel    das Kürzel des gewählten Faches
	 * @param moeglich   die Kürzel aller möglichen Fächer
	 */
	private void waehle(final @NotNull String bereich, final @NotNull String kuerzel, final @NotNull List<String> moeglich) {
		if (moeglich.size() <= 1) {
			grund = "einzige Möglichkeit";
			return;
		}
		wahlen.add(bereich + ": " + kuerzel);
		final @NotNull List<String> andere = new ArrayList<>();
		for (final @NotNull String k : moeglich) {
			if (!k.equals(kuerzel)) {
				andere.add(k);
			}
		}
		grund = "Variante, ebenso möglich: " + verbinde(andere, ", ");
	}


	/**
	 * Gibt das Anzeigekürzel des Faches zurück. Fehlt dieses, so wird die ID des Faches verwendet.
	 *
	 * @param fach   das Fach
	 *
	 * @return das Anzeigekürzel bzw. die ID des Faches
	 */
	private static @NotNull String getAnzeigekuerzel(final @NotNull GostFach fach) {
		return (fach.kuerzelAnzeige == null) ? ("" + fach.id) : fach.kuerzelAnzeige;
	}

	/**
	 * Bestimmt die Anzeigekürzel der Fächer der übergebenen Belegungen.
	 *
	 * @param belegungen   die Fachbelegungen
	 *
	 * @return die Anzeigekürzel
	 */
	private @NotNull List<String> getKuerzel(final @NotNull List<AbiturFachbelegung> belegungen) {
		final @NotNull List<String> result = new ArrayList<>();
		for (final @NotNull AbiturFachbelegung belegung : belegungen) {
			final GostFach fach = manager.faecher().get(belegung.fachID);
			if (fach != null) {
				result.add(getAnzeigekuerzel(fach));
			}
		}
		return result;
	}


	private boolean markiereAbiturfaecher() {
		abi[0] = belegpruefungAbiturfaecher.getAbiturfach(GostAbiturFach.LK1);
		abi[1] = belegpruefungAbiturfaecher.getAbiturfach(GostAbiturFach.LK2);
		abi[2] = belegpruefungAbiturfaecher.getAbiturfach(GostAbiturFach.AB3);
		abi[3] = belegpruefungAbiturfaecher.getAbiturfach(GostAbiturFach.AB4);
		abi[4] = belegpruefungAbiturfaecher.getAbiturfach(GostAbiturFach.AB5);
		schritt("Abiturfächer (§ 26 (2): alle Kurse der Abiturfächer)");
		for (int i = 1; i <= 5; i++) {
			final AbiturFachbelegung belegung = abi[i - 1];
			if (belegung == null) {
				log("Es wurde keine Belegung für das  " + i + ". Abiturfaches gefunden.");
				return false;
			}
			final GostFach fach = getFach(belegung);
			if (fach == null) {
				return false;
			}
			if ("PX".equals(fach.kuerzel)) {
				if (i != 5) {
					log("Ein Projektkurs kann nur als 5. Abiturfach gewählt werden, nicht als " + i + ". Abiturfach.");
					return false;
				}
				log("Ein Projektkurs wurde als 5. Abiturfach gewählt. Die Markierung erfolgt später.");
				return true;
			}
			if ((i == 5) && GostBesondereLernleistung.EXTERNE.is(manager.daten().besondereLernleistung)) {
				log("Im 5. Abiturfach " + fach.kuerzelAnzeige + " wird eine Besondere Lernleistung eingebracht. Die Pflicht zu vier Kursen entfällt (§ 26 (2) S. 3).");
				continue;
			}
			grund = i + ". Abiturfach" + ((i <= 2) ? " (LK)" : "");
			// Prüfe, ob es sich bei der Belegung um eine neu einsetzen Fremdsprache handelt
			if (fach.istFremdsprache) {
				anzahlAbiFremdsprachen++;
			}
			if (fach.istFremdsprache && fach.istFremdSpracheNeuEinsetzend) {
				this.hatAbiFremspracheNeueinsetzend = true;
			}
			// Prüfe auf die Belegung einer Gesellschaftswissenschaft außer Religion
			if (GostFachbereich.GESELLSCHAFTSWISSENSCHAFTLICH.hat(fach)) {
				anzahlAbiGesellschaftswissenschaft++;
			}
			// Prüfe die Belegung auf Kunst oder Musik
			final boolean istKunst = manager.faecher().fachIstKunst(fach.id);
			final boolean istMusik = manager.faecher().fachIstMusik(fach.id);
			if (istKunst || istMusik) {
				this.hatAbiKunstOderMusik = true;
			}

			// Markiere alle vier Halbjahresbelegungen
			if (!markiereBelegungDurchgaengig(belegung)) {
				return false;
			}
		}
		return true;
	}


	/**
	 * Markiere alle Kurse des Faches Deutsch, sofern dieses noch nicht belegt wurde
	 *
	 * @return true, wenn die Deutsch-Fachbelegung sichergestellt ist
	 */
	private boolean markiereDeutsch() {
		if (anzahlBelegungen.computeIfAbsent(GostFachbereich.DEUTSCH, k -> 0) == 0) {
			schritt("Deutsch (§ 26 (3)): alle Kurse");
			grund = "Pflichtfach";
			final AbiturFachbelegung deutsch = manager.getRelevanteFachbelegung(GostFachbereich.DEUTSCH);
			if (!markiereBelegungDurchgaengig(deutsch)) {
				return false;
			}
		} else {
			schritt("Deutsch (§ 26 (3)): bereits als Abiturfach erfüllt.");
		}
		return true;
	}


	/**
	 * Markiere alle Kurse des Faches Mathematik, sofern dieses noch nicht belegt wurde
	 *
	 * @return true, wenn die Mathematik-Fachbelegung sichergestellt ist
	 */
	private boolean markiereMathematik() {
		if (anzahlBelegungen.computeIfAbsent(GostFachbereich.MATHEMATIK, k -> 0) == 0) {
			schritt("Mathematik (§ 26 (3)): alle Kurse");
			grund = "Pflichtfach";
			final AbiturFachbelegung mathematik = manager.getRelevanteFachbelegung(GostFachbereich.MATHEMATIK);
			if (!markiereBelegungDurchgaengig(mathematik)) {
				return false;
			}
		} else {
			schritt("Mathematik (§ 26 (3)): bereits als Abiturfach erfüllt.");
		}
		return true;
	}


	/**
	 * Markierungsbaum - Ebene 1:
	 * Markiere alle Kurse einer Fremdsprache, die durchgängig belegt wurde, sofern nicht schon
	 * eine als Abiturfach belegt wurde.
	 * Führe für diese Knoten dabei jeweils die Berechnung aus der 2. Ebene aus.
	 *
	 * @return die resultierenden möglichen Zustände
	 */
	private @NotNull List<Abi30GostAbiturMarkierungsalgorithmus> markiereErsteFremsprache() {
		final @NotNull List<Abi30GostAbiturMarkierungsalgorithmus> newStates = new ArrayList<>();
		// Prüfe zunächst, ob die Fremdsprachenverpflichtung für eine Fremdsprache nicht bereits durch die Abiturfächer erfüllt wurde
		if (anzahlAbiFremdsprachen >= 1) {
			schritt("Erste Fremdsprache (§ 26 (3)): bereits als Abiturfach erfüllt.");
			newStates.addAll((new Abi30GostAbiturMarkierungsalgorithmus(this)).markiereErsteKlassischeNaturwissenschaft());
			return newStates;
		}

		// Bestimme die möglichen Fremdsprachen ...
		final @NotNull List<AbiturFachbelegung> fremdsprachen = new ArrayList<>();
		for (final @NotNull AbiturFachbelegung tmpFremdsprache : manager.getRelevanteFachbelegungen(GostFachbereich.FREMDSPRACHE)) {
			if (manager.pruefeBelegung(tmpFremdsprache, GostHalbjahr.getQualifikationsphase())) {
				fremdsprachen.add(tmpFremdsprache);
			}
		}
		// ... prüfe die einzelnen Markierungsmöglichkeiten und erzeuge dafür weitere Instanzen des Algorithmus mit getrennten States
		schritt("Erste Fremdsprache (§ 26 (3)): alle Kurse");
		if (fremdsprachen.isEmpty()) {
			verletzung("Keine Fremdsprache ist in allen vier Halbjahren einbringbar.");
			newStates.addAll((new Abi30GostAbiturMarkierungsalgorithmus(this)).markiereErsteKlassischeNaturwissenschaft());
			return newStates;
		}
		final @NotNull List<String> moeglich = getKuerzel(fremdsprachen);
		for (final @NotNull AbiturFachbelegung fremdsprache : fremdsprachen) {
			final GostFach fach = getFach(fremdsprache);
			if (fach == null) {
				continue;
			}
			// Erzeuge einen neuen State, bei welchem die Belegung durchgängig markiert wird
			final @NotNull Abi30GostAbiturMarkierungsalgorithmus newState = new Abi30GostAbiturMarkierungsalgorithmus(this);
			newState.waehle("Fremdsprache", getAnzeigekuerzel(fach), moeglich);
			if (newState.markiereBelegungDurchgaengig(fremdsprache)) {
				newStates.addAll(newState.markiereErsteKlassischeNaturwissenschaft());
			}
		}
		return newStates;
	}


	/**
	 * Markierungsbaum - Ebene 2:
	 * Markiere alle Kurse klassischen Naturwissenschaft, die durchgängig belegt wurde, sofern nicht schon
	 * eine als Abiturfach belegt wurde.
	 * Führe für diese Knoten dabei jeweils die Berechnung aus der 3. Ebene aus.
	 *
	 * @return die resultierenden möglichen Zustände
	 */
	private @NotNull List<Abi30GostAbiturMarkierungsalgorithmus> markiereErsteKlassischeNaturwissenschaft() {
		final @NotNull List<Abi30GostAbiturMarkierungsalgorithmus> newStates = new ArrayList<>();

		// Prüfe zunächst, ob die Verpflichtung für eine klassische Naturwissenschaft nicht bereits durch die Abiturfächer erfüllt wurde
		final Integer anzahlNW = anzahlBelegungen.computeIfAbsent(GostFachbereich.NATURWISSENSCHAFTLICH_KLASSISCH, k -> 0);
		if ((anzahlNW != null) && (anzahlNW > 0)) {
			schritt("Klassische Naturwissenschaft (§ 26 (3)): bereits als Abiturfach erfüllt.");
			newStates.addAll((new Abi30GostAbiturMarkierungsalgorithmus(this)).markiereZweitesSchwerpunktfachQ2());
			return newStates;
		}

		// Bestimme die möglichen klassischen Naturwissenschaften ...
		final @NotNull List<AbiturFachbelegung> belegungen = new ArrayList<>();
		final @NotNull Set<String> bereitsGeprueft = new HashSet<>(); // Wird ggf. bei bilingualen Sachfächern benötigt, um doppelte Erkennung zu vermeiden
		for (final @NotNull AbiturFachbelegung belegung : manager.getRelevanteFachbelegungen(GostFachbereich.NATURWISSENSCHAFTLICH_KLASSISCH)) {
			final GostFach fach = getFach(belegung);
			if ((fach == null) || bereitsGeprueft.contains(fach.kuerzel)) {
				continue;
			}
			final @NotNull List<AbiturFachbelegung> tmpBelegung = new ArrayList<>(); // Wird ggf. benötigt, um die Abwahl eines bilingualen Faches zu erkennen
			tmpBelegung.add(belegung);
			if (manager.pruefeBelegungExistiert(tmpBelegung, GostHalbjahr.getQualifikationsphase())) {
				belegungen.add(belegung);
			}
			bereitsGeprueft.add(fach.kuerzel);
		}
		// ... prüfe die einzelnen Markierungsmöglichkeiten und erzeuge dafür weitere Instanzen des Algorithmus mit getrennten States
		schritt("Klassische Naturwissenschaft (§ 26 (3)): alle Kurse");
		if (belegungen.isEmpty()) {
			verletzung("Keine klassische Naturwissenschaft ist in allen vier Halbjahren einbringbar.");
			newStates.addAll((new Abi30GostAbiturMarkierungsalgorithmus(this)).markiereZweitesSchwerpunktfachQ2());
			return newStates;
		}
		final @NotNull List<String> moeglich = getKuerzel(belegungen);
		for (final @NotNull AbiturFachbelegung belegung : belegungen) {
			final GostFach fach = getFach(belegung);
			if (fach == null) {
				continue;
			}
			// Erzeuge einen neuen State, bei welchem die Belegung durchgängig markiert wird
			final @NotNull Abi30GostAbiturMarkierungsalgorithmus newState = new Abi30GostAbiturMarkierungsalgorithmus(this);
			newState.waehle("Naturwissenschaft", getAnzeigekuerzel(fach), moeglich);
			if (newState.markiereBelegungDurchgaengig(belegung)) {
				newStates.addAll(newState.markiereZweitesSchwerpunktfachQ2());
			}
		}
		return newStates;
	}


	/**
	 * Markierungsbaum - Ebene 3:
	 * Markiere je nach Schwerpunkt die beiden Kurse aus der Q2 des weiteren Schwerpunktfaches. Im Falle einer
	 * Fremdsprache muss die Belegung schriftlich sein.
	 * Führe für diese Knoten dabei jeweils die Berechnung aus der 4. Ebene aus.
	 *
	 * @return die resultierenden möglichen Zustände
	 */
	private @NotNull List<Abi30GostAbiturMarkierungsalgorithmus> markiereZweitesSchwerpunktfachQ2() {
		final @NotNull String titel = "Zweites Schwerpunktfach bzw. neuntes Pflichtfach in der Q2 (§ 26 (6))";
		final @NotNull List<Abi30GostAbiturMarkierungsalgorithmus> newStates = new ArrayList<>();

		// Prüfe, ob im Abiturbereich bereits zwei fremdsprachen markiert wurden.
		if (anzahlAbiFremdsprachen >= 2) {
			schritt(titel + ": bereits durch zwei Fremdsprachen im Abitur erfüllt.");
			newStates.addAll((new Abi30GostAbiturMarkierungsalgorithmus(this)).markiereKunstMusikOderErsatz());
			return newStates;
		}

		// Prüfe, ob bereits zwei Naturwissenschaften markiert wurden - z.B. wenn eine nicht-klassische Naturwissenschaft im Abiturbereich gewählt wurde
		final Integer anzahlNW = this.anzahlBelegungen.computeIfAbsent(GostFachbereich.NATURWISSENSCHAFTLICH, k -> 0);
		if ((anzahlNW != null) && (anzahlNW >= 8)) {
			schritt(titel + ": bereits durch zwei markierte Naturwissenschaften erfüllt.");
			newStates.addAll((new Abi30GostAbiturMarkierungsalgorithmus(this)).markiereKunstMusikOderErsatz());
			return newStates;
		}

		final @NotNull Set<AbiturFachbelegung> setBelegungenSprachenschwerpunkt = getSprachbelegungenFuerSchwerpunkt();
		final boolean hatSchwerpunktFremdsprachen = 2 <= setBelegungenSprachenschwerpunkt.size();
		final boolean hatSchwerpunktNaturwissenschaften =
				2 <= manager.zaehleBelegungInHalbjahren(manager.getFachbelegungen(GostFachbereich.NATURWISSENSCHAFTLICH), GostHalbjahr.Q22);
		// Bestimme alle Fachbelegungen, die noch möglich sind: Fremdsprachen, Naturwissenschaften und bilinguale Sachfächer
		// Die Liste behält die Reihenfolge bei, damit die Auswahl bei gleichwertigen Varianten reproduzierbar ist (die Teilmengen sind disjunkt)
		final @NotNull List<AbiturFachbelegung> belegungen = new ArrayList<>();
		if (hatSchwerpunktFremdsprachen) {
			for (final @NotNull AbiturFachbelegung belegung : manager.getRelevanteFachbelegungen(GostFachbereich.FREMDSPRACHE)) {
				if (setBelegungenSprachenschwerpunkt.contains(belegung)
						&& (!markiert.contains(belegung.fachID, GostHalbjahr.Q21.id) && !markiert.contains(belegung.fachID, GostHalbjahr.Q22.id))) {
					belegungen.add(belegung);
				}
			}
			for (final @NotNull AbiturFachbelegung belegung : manager.getFachbelegungenBilingual()) {
				if (setBelegungenSprachenschwerpunkt.contains(belegung)) {
					belegungen.add(belegung);
				}
			}
		}
		if (hatSchwerpunktNaturwissenschaften) {
			for (final @NotNull AbiturFachbelegung belegung : manager.getRelevanteFachbelegungen(GostFachbereich.NATURWISSENSCHAFTLICH)) {
				if (manager.pruefeBelegung(belegung, GostHalbjahr.getQualifikationsphase())
						&& (!markiert.contains(belegung.fachID, GostHalbjahr.Q21.id) && !markiert.contains(belegung.fachID, GostHalbjahr.Q22.id))
						&& !setBelegungenSprachenschwerpunkt.contains(belegung)) { // Spezialfall Bili-Sachfach berücksichtigen
					belegungen.add(belegung);
				}
			}
		}

		// ... prüfe die einzelnen Markierungsmöglichkeiten und erzeuge dafür weitere Instanzen des Algorithmus mit getrennten States
		schritt(titel);
		if (belegungen.isEmpty()) {
			verletzung("Kein Fach ist als zweites Schwerpunktfach bzw. neuntes Pflichtfach in der Q2 einbringbar.");
			newStates.addAll((new Abi30GostAbiturMarkierungsalgorithmus(this)).markiereKunstMusikOderErsatz());
			return newStates;
		}
		final @NotNull List<String> moeglich = getKuerzel(belegungen);
		for (final @NotNull AbiturFachbelegung belegung : belegungen) {
			final GostFach fach = getFach(belegung);
			if (fach == null) {
				continue;
			}
			// Erzeuge einen neuen State, bei welchem die Belegung durchgängig markiert wird
			final @NotNull Abi30GostAbiturMarkierungsalgorithmus newState = new Abi30GostAbiturMarkierungsalgorithmus(this);
			newState.waehle("Schwerpunktfach Q2", getAnzeigekuerzel(fach), moeglich);
			final boolean ok21 = markiert.contains(belegung.fachID, GostHalbjahr.Q21.id) || newState.markiereHalbjahresbelegung(belegung, GostHalbjahr.Q21);
			final boolean ok22 = markiert.contains(belegung.fachID, GostHalbjahr.Q22.id) || newState.markiereHalbjahresbelegung(belegung, GostHalbjahr.Q22);
			if (!ok21 || !ok22) {
				newState.verletzung("%s ist in der Q2 nicht vollständig einbringbar.".formatted(fach.kuerzelAnzeige));
			}
			newStates.addAll(newState.markiereKunstMusikOderErsatz());
		}
		return newStates;
	}


	/**
	 * Markierungsbaum - Ebene 4:
	 * Markiere Kunst, Musik oder Literatur, wenn nicht bereits Kunst oder Musik im Abiturbereich
	 * markiert wurde.
	 * Führe für diese Knoten dabei jeweils die Berechnung aus der 5. Ebene aus.
	 *
	 * @return die resultierenden möglichen Zustände
	 */
	private @NotNull List<Abi30GostAbiturMarkierungsalgorithmus> markiereKunstMusikOderErsatz() {
		final @NotNull List<Abi30GostAbiturMarkierungsalgorithmus> newStates = new ArrayList<>();

		// Prüfe, ob Kunst oder Musik im Abiturbereich bereits markiert wurde.
		if (hatAbiKunstOderMusik) {
			schritt("Kunst, Musik oder Literatur (§ 26 (3)): bereits als Abiturfach erfüllt.");
			final @NotNull Abi30GostAbiturMarkierungsalgorithmus newState = new Abi30GostAbiturMarkierungsalgorithmus(this);
			if (!newState.markiereGeschichteBzwSozialwissenschaften(GostFachbereich.GESCHICHTE)) {
				return newStates;
			}
			if (!newState.markiereGeschichteBzwSozialwissenschaften(GostFachbereich.SOZIALWISSENSCHAFTEN)) {
				return newStates;
			}
			newStates.addAll(newState.markiereEinsprachlerNeuEinsetzendeFremdsprache());
			return newStates;
		}

		// Bestimme die möglichen Fachbelegungen (mindestens zwei Belegungen in der QPhase - keine Null-Punkte-Belegung zählen!)
		final @NotNull List<AbiturFachbelegung> belegungen = new ArrayList<>();
		for (final @NotNull AbiturFachbelegung belegung : manager.getRelevanteFachbelegungen(GostFachbereich.KUNST_MUSIK_LITERATUR)) {
			if (manager.zaehleHalbjahresbelegungen(belegung, GostHalbjahr.getQualifikationsphase()) >= 2) {
				belegungen.add(belegung);
			}
		}
		// ... prüfe die einzelnen Markierungsmöglichkeiten und erzeuge dafür weitere Instanzen des Algorithmus mit getrennten States
		schritt("Kunst, Musik oder Literatur (§ 26 (3)): zwei Kurse");
		if (belegungen.isEmpty()) {
			verletzung("Kunst, Musik oder Literatur ist nicht in zwei Halbjahren einbringbar.");
			final @NotNull Abi30GostAbiturMarkierungsalgorithmus newState = new Abi30GostAbiturMarkierungsalgorithmus(this);
			if (newState.markiereGeschichteBzwSozialwissenschaften(GostFachbereich.GESCHICHTE)
					&& newState.markiereGeschichteBzwSozialwissenschaften(GostFachbereich.SOZIALWISSENSCHAFTEN)) {
				newStates.addAll(newState.markiereEinsprachlerNeuEinsetzendeFremdsprache());
			}
			return newStates;
		}

		final @NotNull List<String> moeglich = getKuerzel(belegungen);
		for (final @NotNull AbiturFachbelegung belegung : belegungen) {
			final GostFach fach = getFach(belegung);
			if (fach == null) {
				continue;
			}
			// Bestimme die beiden besten Halbjahresbewertungen
			final @NotNull GostHalbjahr[] hj = getZweiBesteBelegungen(belegung);
			if ((hj[0] == null) || (hj[1] == null)) {
				log("%s: Es sind nicht zwei Kurse einbringbar.".formatted(fach.kuerzelAnzeige));
			} else {
				// Erzeuge einen neuen State, bei welchem die beiden besten Halbjahresmarkierungen markiert sind
				final @NotNull Abi30GostAbiturMarkierungsalgorithmus newState = new Abi30GostAbiturMarkierungsalgorithmus(this);
				newState.waehle("Kunst, Musik oder Literatur", getAnzeigekuerzel(fach), moeglich);
				if (newState.markiereReferenzfachQ1(belegung)) {
					hj[0] = GostHalbjahr.Q11;
					hj[1] = GostHalbjahr.Q12;
				}
				if ((newState.markiereHalbjahresbelegung(belegung, hj[0])) && (newState.markiereHalbjahresbelegung(belegung, hj[1]))) {
					if (GostFachbereich.KUNST_MUSIK_LITERATUR.hat(fach)) {
						newState.restErlaubtKUMUErsatz = 0;
					}

					if (newState.markiereGeschichteBzwSozialwissenschaften(GostFachbereich.GESCHICHTE)
							&& newState.markiereGeschichteBzwSozialwissenschaften(GostFachbereich.SOZIALWISSENSCHAFTEN)) {
						newStates.addAll(newState.markiereEinsprachlerNeuEinsetzendeFremdsprache());
					}
				}
			}
		}
		return newStates;
	}


	/**
	 * Markierungsbaum - Ebene 5:
	 * Markiere die beiden besten Geschichts- bzw. Sozialwissenschaftskurse,
	 * wenn dieses nicht als bereits im Abiturbereich markiert wurde.
	 *
	 * @param fb   der Fachbereich Geschichte oder Sozialwissenschaften
	 *
	 * @return true, wenn der Markierungsvorgang erfolgreich war
	 */
	private boolean markiereGeschichteBzwSozialwissenschaften(final @NotNull GostFachbereich fb) {
		final @NotNull String strFB = (fb == GostFachbereich.GESCHICHTE) ? "Geschichte" : "Sozialwissenschaften";
		// Prüfe, ob Gesichte/Sozialwissenschaften bereits im Abiturbereich markiert wurde.
		final Integer anzahlGE = anzahlBelegungen.get(fb);
		if ((anzahlGE != null) && (anzahlGE > 0)) {
			schritt(strFB + " (§ 26 (3)): bereits als Abiturfach erfüllt.");
			return true;
		}
		schritt(strFB + " (§ 26 (3)): zwei Kurse, auch als Zusatzkurs");

		// Bestimme die möglichen Fachbelegungen (mindestens zwei Belegungen in der QPhase - keine Null-Punkte-Belegung zählen!)
		// Im Falle von bilingualem Sachunterricht kann hier ggf. ein Wechsel vorkommen, so dass mehrere Fachbelegungen geprüft werden müssen
		return this.markiereZweiBeste(manager.getRelevanteFachbelegungen(fb));
	}



	/**
	 * Markierungsbaum - Ebene 5:
	 * Markiere bei Einsprachlern die beiden Halbjahre in der Q2 einer neu einsetzenden Fremdsprache, falls
	 * diese Bedingungen nicht bereits zuvor erfüllt wurde.
	 * Führe für diese Knoten dabei jeweils die Berechnung aus der 6. Ebene aus.
	 *
	 * @return die resultierenden möglichen Zustände
	 */
	private @NotNull List<Abi30GostAbiturMarkierungsalgorithmus> markiereEinsprachlerNeuEinsetzendeFremdsprache() {
		final @NotNull String titel = "Neu einsetzende Fremdsprache in der Q2 bei nur einer Fremdsprache in der Sek I (§ 26 (4))";
		final @NotNull List<Abi30GostAbiturMarkierungsalgorithmus> newStates = new ArrayList<>();

		// Prüfe, ob es sich um einen Einsprachler handelt oder nicht
		final boolean istEinsprachler = (SprachendatenUtils.getZweiteSpracheInSekI(manager.getSprachendaten()) == null);

		// Prüfe, on ein Einsprachler bereits die Q2-Halbjahre einer durchgehend belegten neu einsetzenen Fremdsprache belegt hat
		// Bestimme dabei auch mögliche Belegungen einer neu einsetzenden Fremdsprache
		final @NotNull List<AbiturFachbelegung> belegungen = new ArrayList<>();
		boolean hatEinsprachlerBereitsNeueinsetzendeFremdsprache = false;
		if (istEinsprachler) {
			for (final @NotNull AbiturFachbelegung belegung : manager.getRelevanteFachbelegungen(GostFachbereich.FREMDSPRACHE)) {
				if (belegung.istFSNeu && manager.pruefeBelegung(belegung, GostHalbjahr.getQualifikationsphase())) {
					belegungen.add(belegung);
					if ((markiert.getOrNull(belegung.fachID, GostHalbjahr.Q21.id) != null)
							&& (markiert.getOrNull(belegung.fachID, GostHalbjahr.Q22.id) != null)) {
						hatEinsprachlerBereitsNeueinsetzendeFremdsprache = true;
					}
				}
			}
		}

		if (!istEinsprachler) {
			schritt(titel + ": entfällt, in der Sek I wurden mindestens zwei Fremdsprachen belegt.");
		} else if (hatEinsprachlerBereitsNeueinsetzendeFremdsprache) {
			schritt(titel + ": bereits erfüllt.");
		} else {
			schritt(titel);
		}
		if (!istEinsprachler || hatEinsprachlerBereitsNeueinsetzendeFremdsprache) {
			final @NotNull Abi30GostAbiturMarkierungsalgorithmus newState = new Abi30GostAbiturMarkierungsalgorithmus(this);
			newStates.addAll(newState.markiereReligionOderPhilosophieUndEineGesellschaftswissenschaft());
			return newStates;
		}

		// Prüfe die einzelnen Markierungsmöglichkeiten und erzeuge dafür weitere Instanzen des Algorithmus mit getrennten States
		if (belegungen.isEmpty()) {
			verletzung("Keine neu einsetzende Fremdsprache ist in der Q2 einbringbar.");
			newStates.addAll((new Abi30GostAbiturMarkierungsalgorithmus(this)).markiereReligionOderPhilosophieUndEineGesellschaftswissenschaft());
			return newStates;
		}
		final @NotNull List<String> moeglich = getKuerzel(belegungen);
		for (final @NotNull AbiturFachbelegung belegung : belegungen) {
			final GostFach fach = getFach(belegung);
			if (fach == null) {
				continue;
			}
			// Erzeuge einen neuen State, bei welchem die beiden besten Halbjahresmarkierungen markiert sind
			final @NotNull Abi30GostAbiturMarkierungsalgorithmus newState = new Abi30GostAbiturMarkierungsalgorithmus(this);
			newState.waehle("Neu einsetzende Fremdsprache", getAnzeigekuerzel(fach), moeglich);
			final boolean ok21 = newState.markiereHalbjahresbelegung(belegung, GostHalbjahr.Q21);
			final boolean ok22 = newState.markiereHalbjahresbelegung(belegung, GostHalbjahr.Q22);
			if (!ok21 || !ok22) {
				newState.verletzung("%s ist in der Q2 nicht vollständig einbringbar.".formatted(fach.kuerzelAnzeige));
			}
			newStates.addAll(newState.markiereReligionOderPhilosophieUndEineGesellschaftswissenschaft());
		}
		return newStates;
	}


	/**
	 * Markierungsbaum - Ebene 6:
	 * Markiere die Kurse in Religionslehre bzw. im Ersatzfach, sofern Religionslehre nicht bereits im Abiturbereich
	 * markiert wurde, und eine durchgehende Gesellschaftswissenschaft, sofern diese nicht bereits im Abitur markiert wurde.
	 * Führe die Markierungen aus Ebene 7 aus
	 *
	 * @return die resultierenden möglichen Zustände
	 */
	private @NotNull List<Abi30GostAbiturMarkierungsalgorithmus> markiereReligionOderPhilosophieUndEineGesellschaftswissenschaft() {
		schritt("Religionslehre oder Ersatzfach (§ 26 (3), § 8 (4)): zwei Kurse");
		final @NotNull List<Abi30GostAbiturMarkierungsalgorithmus> newStates = new ArrayList<>();

		// Prüfe, ob Religion bereits im Abiturbereich markiert wurde.
		final Integer anzahlRE = anzahlBelegungen.get(GostFachbereich.RELIGION);
		final boolean hatAbiRE = (anzahlRE != null) && (anzahlRE > 0);
		if (hatAbiRE) {
			log("Religionslehre ist bereits als Abiturfach markiert.");
			newStates.addAll(this.markiereGesellschaftswissenschaftUndGgfErsatzfachFuerReligion(true));
			return newStates;
		}

		// Wurde Religionslehre in mindestens zwei Halbjahren der Qualifikationsphase belegt, so sind zwei Kurse Religionslehre einzubringen
		final @NotNull List<AbiturFachbelegung> belegungenRE = manager.getRelevanteFachbelegungen(GostFachbereich.RELIGION);
		if (manager.zaehleBelegungInHalbjahren(belegungenRE, GostHalbjahr.getQualifikationsphase()) >= 2) {
			grund = "Religionslehre ist belegt";
			if (!this.markiereZweiBeste(belegungenRE)) {
				return newStates;
			}
			newStates.addAll(this.markiereGesellschaftswissenschaftUndGgfErsatzfachFuerReligion(true));
			return newStates;
		}

		// Ansonsten hängt das Ersatzfach von der durchgehend markierten Gesellschaftswissenschaft ab (§ 8 (4) S. 2) und wird erst danach bestimmt
		log("Religionslehre ist in weniger als zwei Halbjahren belegt. Das Ersatzfach wird nach der durchgehenden Gesellschaftswissenschaft bestimmt.");
		newStates.addAll(this.markiereGesellschaftswissenschaftUndGgfErsatzfachFuerReligion(false));
		return newStates;
	}


	private @NotNull List<Abi30GostAbiturMarkierungsalgorithmus> markiereGesellschaftswissenschaftUndGgfErsatzfachFuerReligion(final boolean hatReBelegungErfuellt) {
		final @NotNull List<Abi30GostAbiturMarkierungsalgorithmus> newStates = new ArrayList<>();
		// Es wurde bereits eine Gesellschaftswissenschaft im Abitur markiert
		if (anzahlAbiGesellschaftswissenschaft > 0) {
			final @NotNull Abi30GostAbiturMarkierungsalgorithmus newState = new Abi30GostAbiturMarkierungsalgorithmus(this);
			if (!hatReBelegungErfuellt) {
				newState.markiereReligionOderErsatzAusGesellschaftswissenschaften();
			}
			newStates.addAll(newState.markiereProjektkurs());
			return newStates;
		}

		// Es muss noch eine Gesellschaftswissenschaft markiert werden (z.B. Religion als Abiturfach)
		final @NotNull List<AbiturFachbelegung> belegungen = new ArrayList<>();
		final @NotNull Set<String> bereitsGeprueft = new HashSet<>(); // Wird ggf. bei bilingualen Sachfächern benötigt, um doppelte Erkennung zu vermeiden
		for (final @NotNull AbiturFachbelegung belegung : manager.getRelevanteFachbelegungen(GostFachbereich.GESELLSCHAFTSWISSENSCHAFTLICH)) {
			final GostFach fach = getFach(belegung);
			if (fach == null) {
				continue;
			}
			if (bereitsGeprueft.contains(fach.kuerzel)) {
				continue;
			}
			final @NotNull List<AbiturFachbelegung> tmpBelegung = new ArrayList<>(); // Wird ggf. benötigt, um die Abwahl eines bilingualen Faches zu erkennen
			tmpBelegung.add(belegung);
			if (manager.pruefeBelegungExistiert(tmpBelegung, GostHalbjahr.getQualifikationsphase())) {
				belegungen.add(belegung);
			}
			bereitsGeprueft.add(fach.kuerzel);
		}
		// ... prüfe die einzelnen Markierungsmöglichkeiten und erzeuge dafür weitere Instanzen des Algorithmus mit getrennten States
		schritt("Durchgehende Gesellschaftswissenschaft (§ 26 (3)): alle Kurse");
		if (belegungen.isEmpty()) {
			verletzung("Keine Gesellschaftswissenschaft ist in allen vier Halbjahren einbringbar.");
			final @NotNull Abi30GostAbiturMarkierungsalgorithmus newState = new Abi30GostAbiturMarkierungsalgorithmus(this);
			if (!hatReBelegungErfuellt) {
				newState.markiereReligionOderErsatzAusGesellschaftswissenschaften();
			}
			newStates.addAll(newState.markiereProjektkurs());
			return newStates;
		}
		final @NotNull List<String> moeglich = getKuerzel(belegungen);
		for (final @NotNull AbiturFachbelegung belegung : belegungen) {
			final GostFach fach = getFach(belegung);
			if (fach == null) {
				continue;
			}
			// Erzeuge einen neuen State, bei welchem die Belegung durchgängig markiert wird
			final @NotNull Abi30GostAbiturMarkierungsalgorithmus newState = new Abi30GostAbiturMarkierungsalgorithmus(this);
			newState.waehle("Gesellschaftswissenschaft", getAnzeigekuerzel(fach), moeglich);
			if (!newState.markiereBelegungDurchgaengig(belegung)) {
				continue;
			}

			if (!hatReBelegungErfuellt) {
				newState.markiereReligionOderErsatzAusGesellschaftswissenschaften();
			}
			newStates.addAll(newState.markiereProjektkurs());
		}
		return newStates;
	}


	/**
	 * Prüft, ob eine andere Gesellschaftswissenschaft als Philosophie in allen Halbjahren der Qualifikationsphase markiert ist.
	 * Nur dann kann Philosophie als Ersatzfach für Religionslehre dienen (§ 8 (4) S. 2).
	 *
	 * @return true, wenn eine andere Gesellschaftswissenschaft durchgehend markiert ist
	 */
	private boolean istAndereGesellschaftswissenschaftDurchgaengigMarkiert() {
		for (final @NotNull AbiturFachbelegung belegung : manager.getRelevanteFachbelegungen(GostFachbereich.GESELLSCHAFTSWISSENSCHAFTLICH)) {
			final GostFach fach = getFach(belegung);
			if ((fach == null) || GostFachbereich.PHILOSOPHIE.hat(fach)) {
				continue;
			}
			boolean durchgaengig = true;
			for (final @NotNull GostHalbjahr hj : GostHalbjahr.getQualifikationsphase()) {
				if (!markiert.contains(belegung.fachID, hj.id)) {
					durchgaengig = false;
				}
			}
			if (durchgaengig) {
				return true;
			}
		}
		return false;
	}


	/**
	 * Bestimmt aus den übergebenen Fachbelegungen das Ersatzfach für Religionslehre mit der höchsten Punktsumme. Es muss in allen
	 * übergebenen Halbjahren belegt sein. Bereits markierte Kurse werden nur bei Philosophie berücksichtigt, die als Ersatzfach
	 * zugleich Abiturfach sein kann. Bei anderen Gesellschaftswissenschaften erfüllen diese bereits andere Pflichten.
	 *
	 * @param belegungen   die möglichen Fachbelegungen
	 * @param halbjahre    die Halbjahre, in denen das Ersatzfach einzubringen ist
	 * @param erlaubeMarkierte   gibt an, ob bereits markierte Kurse das Ersatzfach erfüllen
	 *
	 * @return die Fachbelegung des Ersatzfaches oder null, falls keine geeignet ist
	 */
	private AbiturFachbelegung waehleErsatzfach(final @NotNull List<AbiturFachbelegung> belegungen, final @NotNull List<GostHalbjahr> halbjahre,
			final boolean erlaubeMarkierte) {
		AbiturFachbelegung beste = null;
		int besteSumme = -1;
		for (final @NotNull AbiturFachbelegung belegung : belegungen) {
			int summe = 0;
			for (final @NotNull GostHalbjahr hj : halbjahre) {
				final boolean istMarkiert = markiert.contains(belegung.fachID, hj.id);
				final int np = getNotenpunkte(belegung, hj);
				if ((np < 0) || (istMarkiert && !erlaubeMarkierte)) {
					summe = -1;
					break;
				}
				summe += istMarkiert ? 0 : np;
			}
			if (summe > besteSumme) {
				beste = belegung;
				besteSumme = summe;
			}
		}
		return beste;
	}


	/**
	 * Markiert die Kurse für Religionslehre bzw. das Ersatzfach, wenn Religionslehre nicht in mindestens zwei Halbjahren belegt
	 * ist. Wie in der Belegprüfung der Gesellschaftswissenschaften erfolgt dies halbjahresgenau für die Q1: Ist Religionslehre
	 * in einem Halbjahr belegt, so wird dieser Kurs eingebracht, für jedes andere Halbjahr ein Kurs des Ersatzfaches (§ 8 (4),
	 * § 11 (7)). Ersatzfach ist Philosophie, sofern eine andere Gesellschaftswissenschaft durchgehend markiert ist. Ansonsten
	 * ersetzt eine weitere Gesellschaftswissenschaft die Religionslehre (§ 8 (4) S. 2).
	 *
	 * @return true, wenn die Markierungen erfolgreich waren, und ansonsten false
	 */
	private boolean markiereReligionOderErsatzAusGesellschaftswissenschaften() {
		final @NotNull List<AbiturFachbelegung> belegungenRE = manager.getRelevanteFachbelegungen(GostFachbereich.RELIGION);
		final @NotNull List<GostHalbjahr> halbjahreErsatz = new ArrayList<>();
		for (final @NotNull GostHalbjahr hj : GostHalbjahr.getHalbjahreFromJahrgang("Q1")) {
			AbiturFachbelegung religion = null;
			for (final @NotNull AbiturFachbelegung belegung : belegungenRE) {
				if (manager.pruefeBelegung(belegung, hj)) {
					religion = belegung;
				}
			}
			if (religion == null) {
				halbjahreErsatz.add(hj);
				continue;
			}
			grund = "Religionslehre ist belegt";
			if (!markiereHalbjahresbelegung(religion, hj)) {
				verletzung("Religionslehre ist in der %s nicht einbringbar.".formatted(hj.kuerzel));
				return false;
			}
		}
		if (halbjahreErsatz.isEmpty()) {
			return true;
		}
		grund = "Ersatz für Religionslehre";

		// Ist eine noch nicht markierte Belegung das Referenzfach des Projektkurses als 5. Abiturfach, so erfüllen dessen Q1-Kurse die Pflicht
		final boolean istPLMoeglich = istAndereGesellschaftswissenschaftDurchgaengigMarkiert();
		for (final @NotNull AbiturFachbelegung belegung : manager.getRelevanteFachbelegungen(GostFachbereich.GESELLSCHAFTSWISSENSCHAFTLICH)) {
			final GostFach fach = getFach(belegung);
			if ((fach == null) || (GostFachbereich.PHILOSOPHIE.hat(fach) && !istPLMoeglich)) {
				continue;
			}
			if (!markiert.contains(belegung.fachID, GostHalbjahr.Q11.id) && !markiert.contains(belegung.fachID, GostHalbjahr.Q12.id)
					&& markiereReferenzfachQ1(belegung)) {
				return true;
			}
		}

		// Philosophie ist das Ersatzfach, sofern eine andere Gesellschaftswissenschaft durchgehend markiert ist ...
		final @NotNull List<AbiturFachbelegung> belegungenPL = manager.getRelevanteFachbelegungen(GostFachbereich.PHILOSOPHIE);
		if (istPLMoeglich) {
			final AbiturFachbelegung philosophie = waehleErsatzfach(belegungenPL, halbjahreErsatz, true);
			if (philosophie != null) {
				return markiereErsatzfach(philosophie, halbjahreErsatz);
			}
		}

		// ... ansonsten eine weitere Gesellschaftswissenschaft als Ersatzfach ...
		final @NotNull List<AbiturFachbelegung> belegungenGW = manager.getRelevanteFachbelegungen(GostFachbereich.GESCHICHTE,
				GostFachbereich.SOZIALWISSENSCHAFTEN, GostFachbereich.GESELLSCHAFTSWISSENSCHAFTLICH_SONSTIGE);
		final AbiturFachbelegung ersatz = waehleErsatzfach(belegungenGW, halbjahreErsatz, false);
		final int[] kostenErsatz = (ersatz == null) ? null : getKostenUnmarkiert(ersatz, halbjahreErsatz);

		// ... oder eine durchgehend belegte Gesellschaftswissenschaft wird vollständig eingebracht, sodass Philosophie das Ersatzfach sein kann
		final @NotNull List<GostHalbjahr> qPhase = new ArrayList<>();
		for (final @NotNull GostHalbjahr hj : GostHalbjahr.getQualifikationsphase()) {
			qPhase.add(hj);
		}
		AbiturFachbelegung durchgaengig = null;
		int[] kostenDurchgaengig = null;
		final AbiturFachbelegung philosophie = waehleErsatzfach(belegungenPL, halbjahreErsatz, true);
		final int[] kostenPL = (philosophie == null) ? null : getKostenUnmarkiert(philosophie, halbjahreErsatz);
		if (kostenPL != null) {
			for (final @NotNull AbiturFachbelegung belegung : belegungenGW) {
				final int[] kosten = getKostenUnmarkiert(belegung, qPhase);
				if (kosten == null) {
					continue;
				}
				kosten[0] += kostenPL[0];
				kosten[1] += kostenPL[1];
				if ((kostenDurchgaengig == null) || (kosten[0] < kostenDurchgaengig[0])
						|| ((kosten[0] == kostenDurchgaengig[0]) && (kosten[1] > kostenDurchgaengig[1]))) {
					durchgaengig = belegung;
					kostenDurchgaengig = kosten;
				}
			}
		}

		// Wähle die Möglichkeit mit weniger zusätzlichen Kursen bzw. bei gleicher Anzahl mit der höheren Punktsumme
		if ((durchgaengig != null) && (philosophie != null) && (kostenDurchgaengig != null) && ((kostenErsatz == null)
				|| (kostenDurchgaengig[0] < kostenErsatz[0]) || ((kostenDurchgaengig[0] == kostenErsatz[0]) && (kostenDurchgaengig[1] > kostenErsatz[1])))) {
			final GostFach fach = getFach(durchgaengig);
			log("%s wird vollständig eingebracht, damit Philosophie Ersatzfach sein kann (§ 8 (4) S. 2).".formatted((fach == null) ? "" : fach.kuerzelAnzeige));
			grund = "durchgehende Gesellschaftswissenschaft";
			if (!markiereErsatzfach(durchgaengig, qPhase)) {
				return false;
			}
			grund = "Ersatz für Religionslehre";
			return markiereErsatzfach(philosophie, halbjahreErsatz);
		}
		log(!belegungenPL.isEmpty(), "Philosophie ist die einzige durchgehend markierte Gesellschaftswissenschaft und kann daher nicht zugleich Ersatzfach sein (§ 8 (4) S. 2).");
		if (ersatz == null) {
			verletzung("Kein Ersatzfach für Religionslehre ist in den Halbjahren ohne Religionslehre einbringbar.");
			return false;
		}
		return markiereErsatzfach(ersatz, halbjahreErsatz);
	}


	/**
	 * Bestimmt die Anzahl und die Punktsumme der noch nicht markierten Kurse einer Fachbelegung in den übergebenen Halbjahren.
	 *
	 * @param belegung    die Fachbelegung
	 * @param halbjahre   die Halbjahre
	 *
	 * @return die Anzahl und die Punktsumme oder null, falls die Fachbelegung nicht in allen Halbjahren mit einer Note belegt ist
	 */
	private int[] getKostenUnmarkiert(final @NotNull AbiturFachbelegung belegung, final @NotNull List<GostHalbjahr> halbjahre) {
		final int[] kosten = new int[] { 0, 0 };
		for (final @NotNull GostHalbjahr hj : halbjahre) {
			final int np = getNotenpunkte(belegung, hj);
			if (np < 0) {
				return null;
			}
			if (!markiert.contains(belegung.fachID, hj.id)) {
				kosten[0]++;
				kosten[1] += np;
			}
		}
		return kosten;
	}


	private boolean markiereErsatzfach(final @NotNull AbiturFachbelegung belegung, final @NotNull List<GostHalbjahr> halbjahre) {
		for (final @NotNull GostHalbjahr hj : halbjahre) {
			if (!markiereHalbjahresbelegung(belegung, hj)) {
				return false;
			}
		}
		return true;
	}


	/**
	 * Markierungsbaum - Ebene 7:
	 * Berücksichtige die beiden Fälle, dass ein Projektkurs markiert werden kann oder nicht,
	 * sofern einer belegt wurde.
	 * Führe die Markierungen aus Ebene 8 aus
	 *
	 * @return die resultierenden möglichen Zustände
	 */
	private @NotNull List<Abi30GostAbiturMarkierungsalgorithmus> markiereProjektkurs() {
		schritt("Projektkurs (§ 26 (3)): beide Kurse");
		final @NotNull List<Abi30GostAbiturMarkierungsalgorithmus> newStates = new ArrayList<>();

		// Projektkurs ermitteln (Projektkurs, ProjBll)
		final AbiturFachbelegung projektkurs = belegpruefungProjektkurse.getProjektkurs();
		if (projektkurs == null) {
			verletzung("Es wurde kein Projektkurs in der Q2 belegt.");
			final @NotNull Abi30GostAbiturMarkierungsalgorithmus newState = new Abi30GostAbiturMarkierungsalgorithmus(this);
			if (newState.markiereWeitereKurse()) {
				newStates.add(newState);
			}
			return newStates;
		}

		final GostFach fach = getFach(projektkurs);
		if (fach == null) {
			abbruch("Es konnte kein Fach für die Projektkurs-Fachbelegung bestimmt werden.");
			return newStates;
		}
		log(manager.istProjektKursBesondereLernleistung(), "Der Projektkurs %s wird für eine besondere Lernleistung verwendet.".formatted(fach.kuerzelAnzeige));

		// Das Referenzfach ist nur dann in der Q1 einzubringen, wenn das Projektkursfach fünftes Abiturfach ist
		if (projektkurs.abiturFach == null) {
			final @NotNull Abi30GostAbiturMarkierungsalgorithmus newState = new Abi30GostAbiturMarkierungsalgorithmus(this);
			newState.grund = "kein Abiturfach, Referenzfach nicht einbringungspflichtig";
			newState.markiereProjektkursQ2(projektkurs, fach);
			if (newState.markiereWeitereKurse()) {
				newStates.add(newState);
			}
			return newStates;
		}

		// Prüfe bei den Referenzfach-Belegungen: maßgeblich ist das in der Laufbahn gewählte Referenzfach, nur ohne Wahl die möglichen Leitfächer
		final @NotNull List<AbiturFachbelegung> referenzfachBelegungen = new ArrayList<>();
		final AbiturFachbelegung gewaehltesReferenzfach = getReferenzfachAbitur();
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
			final GostFach referenzfach = getFach(referenzfachBelegung);
			if (referenzfach == null) {
				log("Es konnte kein Fach für die Belegung des Referenzfaches bestimmt werden.");
				continue;
			}

			// Prüfe, falls das Projektkursfach als Abiturfach verwendet wurde, ob die Belegung des Referenzfaches im Abiturbereich genutzt wurde
			if ((projektkurs.abiturFach != null) && (referenzfachBelegung.abiturFach != null)) {
				log("Das Fach %s wurde als Abiturfach belegt und ist daher nicht als Referenzfach für einen Projektkurs im Abiturbereich zulässig.".formatted(referenzfach.kuerzelAnzeige));
				continue;
			}

			// Prüfe die Belegung des Referenzfaches in der EF und Q1
			if (!manager.pruefeBelegung(referenzfachBelegung, GostHalbjahr.EF1, GostHalbjahr.EF2, GostHalbjahr.Q11, GostHalbjahr.Q12)) {
				log("Das Fach %s wurde nicht von EF.1 bis Q1.2 belegt und ist daher nicht als Referenzfach für einen Projektkurs zulässig.".formatted(referenzfach.kuerzelAnzeige));
				continue;
			}

			// Prüfe die schriftliche Belegung des Referenzfaches in der Q1
			if (!manager.pruefeBelegungMitSchriftlichkeit(referenzfachBelegung, GostSchriftlichkeit.SCHRIFTLICH, GostHalbjahr.Q11, GostHalbjahr.Q12)) {
				log("Das Fach %s wurde in der Q1 nicht schriftlich belegt und ist daher nicht als Referenzfach für einen Projektkurs zulässig.".formatted(referenzfach.kuerzelAnzeige));
				continue;
			}

			// Erzeuge einen neuen State, ...
			final @NotNull Abi30GostAbiturMarkierungsalgorithmus newState = new Abi30GostAbiturMarkierungsalgorithmus(this);
			if (referenzfachBelegungen.size() > 1) {
				newState.wahlen.add("Referenzfach: " + referenzfach.kuerzelAnzeige);
			}

			// ... markiere für den Projektkurs die beiden Halbjahre in der Q2
			newState.grund = "5. Abiturfach";
			newState.markiereProjektkursQ2(projektkurs, fach);

			// ... und für das Referenzfach die beiden Halbjahre in der Q1, sofern sie nicht bereits vorher markiert wurden
			newState.grund = "Referenzfach des Projektkurses (§ 26 (2))";
			final boolean ok11 = (newState.markiert.getOrNull(referenzfach.id, GostHalbjahr.Q11.id) != null)
					|| newState.markiereHalbjahresbelegung(referenzfachBelegung, GostHalbjahr.Q11);
			final boolean ok12 = (newState.markiert.getOrNull(referenzfach.id, GostHalbjahr.Q12.id) != null)
					|| newState.markiereHalbjahresbelegung(referenzfachBelegung, GostHalbjahr.Q12);
			if (!ok11 || !ok12) {
				newState.verletzung("Das Referenzfach %s ist in der Q1 nicht vollständig einbringbar.".formatted(referenzfach.kuerzelAnzeige));
			}

			// Prüfe für diese Belegung des Referenzfaches die Belegung weiterer Kurse
			if (newState.markiereWeitereKurse()) {
				newStates.add(newState);
			}
		}
		if (newStates.isEmpty()) {
			// Es gibt kein zulässiges Referenzfach: Markiere trotzdem den Projektkurs (Teilmarkierung)
			final @NotNull Abi30GostAbiturMarkierungsalgorithmus newState = new Abi30GostAbiturMarkierungsalgorithmus(this);
			newState.verletzung("Es gibt kein zulässiges Referenzfach für den Projektkurs %s als 5. Abiturfach.".formatted(fach.kuerzelAnzeige));
			newState.grund = "5. Abiturfach";
			newState.markiereProjektkursQ2(projektkurs, fach);
			if (newState.markiereWeitereKurse()) {
				newStates.add(newState);
			}
		}
		return newStates;
	}


	/**
	 * Markiert die beiden Kurse des Projektkurses in der Q2. Ist ein Kurs nicht einbringbar, so wird dies vermerkt (Teilmarkierung).
	 *
	 * @param projektkurs   die Fachbelegung des Projektkurses
	 * @param fach          das Fach des Projektkurses
	 */
	private void markiereProjektkursQ2(final @NotNull AbiturFachbelegung projektkurs, final @NotNull GostFach fach) {
		final boolean ok21 = markiereHalbjahresbelegung(projektkurs, GostHalbjahr.Q21);
		final boolean ok22 = markiereHalbjahresbelegung(projektkurs, GostHalbjahr.Q22);
		if (!ok21 || !ok22) {
			verletzung("Der Projektkurs %s ist nicht vollständig einbringbar.".formatted(fach.kuerzelAnzeige));
		}
	}


	/**
	 * Markierungsbaum - Ebene 7:
	 * Dieser Knoten stellt das Blatt im Baum dar.
	 * Markiert weitere Kurse, die noch nicht markiert sind und anrechenbar sind.
	 * - Dabei werden keine Projektkursbelegungen berücksichtigt, da sie auf einer höheren
	 * Ebene bereits beachtet wurden.
	 * - Bei Musik oder KU-MU-Ersatzfächern werden nur Kurse bis zur erlaubten Zahl berücksichtigt.
	 * - Bis 35 Kurse wird aufgefüllt
	 * - Danach nur, wenn es aufgrund der Defizitanzahl nötig ist oder den Durchschnitt verbessert
	 *
	 * @return true, wenn genügend Kurse markiert wurden und ansonsten false.
	 */
	private boolean markiereWeitereKurse() {
		final int frei = Math.max(0, 28 - (summeKurse - anzahlLK));
		schritt("Weitere Kurse bis 36 (beste Noten): " + frei + ((frei == 1) ? " Platz" : " Plätze") + " frei");
		// Erzeuge eine Liste der noch nicht genutzten Belegungen ohne Projektkursbelegungen
		final @NotNull List<GostAbiturMarkierungsalgorithmusBelegung> auswahlliste = new ArrayList<>();
		for (final @NotNull AbiturFachbelegung belegung : manager.daten().fachbelegungen) {
			// Prüfe das Fach - Projektkurse und Vertiegungskurse werden hier nicht beachtet
			final GostFach fach = getFach(belegung);
			if ((fach == null) || "PX".equals(fach.kuerzel) || "VX".equals(fach.kuerzel)) {
				continue;
			}
			final @NotNull Fach f = Fach.getBySchluesselOrDefault(fach.kuerzel);
			if ((f == Fach.IN) || (f == Fach.VO)) {
				continue;
			}
			for (final @NotNull GostHalbjahr hj : GostHalbjahr.getQualifikationsphase()) {
				if (markiert.contains(belegung.fachID, hj.id) || !manager.pruefeBelegung(belegung, hj)) {
					continue;
				}
				final AbiturFachbelegungHalbjahr belHj = belegung.belegungen[hj.id];
				if (belHj == null) {
					continue;
				}
				final Note note = (belHj.notenkuerzel == null) ? null : Note.fromKuerzel(belHj.notenkuerzel);
				if ((note == null) || !note.istNote(manager.getSchuljahr())) {
					continue;
				}
				final NoteKatalogEintrag nke = note.daten(manager.getSchuljahr());
				if ((nke == null) || (nke.notenpunkte == null)) {
					continue;
				}
				auswahlliste.add(new GostAbiturMarkierungsalgorithmusBelegung(belegung, belHj, nke.notenpunkte));
			}
		}

		// Sortiere die Auswahlliste
		auswahlliste.sort(comparatorBelegungen);

		// Füge die Kurse schrittweise aus der Auswahl hinzu, bis neben den Leistungskursen 28 weitere Kurse markiert sind. Fehlt ein
		// Leistungskurs (Teilmarkierung), so wird dieser nicht durch einen weiteren Kurs ersetzt.
		int letzteNotenpunkte = -1;
		while (((summeKurse - anzahlLK) < 28) && !auswahlliste.isEmpty()) {
			// Nehme den ersten Eintrag aus der Liste und ermittle das zugehörige Fach und Halbjahr
			final @NotNull GostAbiturMarkierungsalgorithmusBelegung eintrag = auswahlliste.removeFirst();
			final GostFach fach = getFach(eintrag.belegung);
			if (fach == null) {
				continue;
			}
			final @NotNull Fach f = Fach.getBySchluesselOrDefault(fach.kuerzel);

			// Je nach Fach kann keine Markierung vorgenommen werden...
			if ((f == Fach.LI) && (restErlaubtKUMUErsatz == 0)) {
				continue;
			}

			// ... eine Markierung sollte vorgenommen werden ...
			if (!markiereHalbjahresbelegung(eintrag.belegung, eintrag.halbjahr)) {
				abbruch("Markierung unerwartet fehlgeschlagen, breche Algorithmus ab.");
				return false;
			}
			letzteNotenpunkte = eintrag.notenpunkte;

			// ... je nach Fach muss der Zustand des Algorithmus angepasst werden
			if (f == Fach.LI) {
				restErlaubtKUMUErsatz--;
			}
		}

		// Weise auf gleichwertige, nicht markierte Kurse hin
		if (letzteNotenpunkte >= 0) {
			final @NotNull List<String> gleichwertig = new ArrayList<>();
			for (final @NotNull GostAbiturMarkierungsalgorithmusBelegung eintrag : auswahlliste) {
				final GostFach fach = manager.faecher().get(eintrag.belegung.fachID);
				if ((eintrag.notenpunkte == letzteNotenpunkte) && (fach != null) && !gleichwertig.contains(fach.kuerzelAnzeige)
						&& !((Fach.getBySchluesselOrDefault(fach.kuerzel) == Fach.LI) && (restErlaubtKUMUErsatz == 0))) {
					gleichwertig.add(fach.kuerzelAnzeige);
				}
			}
			log(!gleichwertig.isEmpty(), "Gleichstand: Weitere Kurse mit %d Punkten (%s) wären gleichwertig; gewählt nach der Reihenfolge der Fächer."
					.formatted(letzteNotenpunkte, verbinde(gleichwertig, ", ")));
		}

		// Berechne die Punktsumme nach § 27 (3) mit S = 44, auch bei einer Teilmarkierung, und prüfe die Zulassungsbedingungen (§ 27 (2), § 24 (2))
		final int defizite = defiziteLK + defiziteGK;
		summeNormiert = (int) Math.round((40.0 * summeNotenpunkte) / 44.0);
		hatZulassung = nichtBelegt.isEmpty() && verletzungen.isEmpty() && (summeKurse == 36) && (defizite <= 7) && (defiziteLK <= 3)
				&& (summeNormiert >= 200);
		abgeschlossen = true;
		schreibeZeilen();
		return true;
	}

}
