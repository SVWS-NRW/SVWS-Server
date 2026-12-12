package de.svws_nrw.core.types.kursblockung;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import de.svws_nrw.core.data.gost.GostBlockungRegel;
import de.svws_nrw.core.kursblockung.KursblockungDynDaten;
import de.svws_nrw.core.kursblockung.KursblockungDynStatistik;
import de.svws_nrw.core.types.gost.GostAbiturFach;
import de.svws_nrw.core.utils.gost.GostBlockungsdatenManager;
import de.svws_nrw.core.utils.gost.GostBlockungsergebnisManager;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse definiert die unterschiedlichen Regel-Typen, die im Rahmen der Kursblockung eingesetzt werden.
 * Um eine neue Regel zu definieren, geht man wie folgt vor:
 * <br>
 * <br>01) {@link GostKursblockungRegelTyp} (Core-Definition): Neues Enum definieren und die
 * <br>       {@link GostKursblockungRegelTyp#ANZEIGE_REIHENFOLGE} anpassen.
 * <br>       {@link GostKursblockungRegelTyp#getNeueParameterBeiSchienenLoeschung}: ggf. anpassen (nur bei Schienen-Nr-Parametern).
 * <br>02) {@link GostBlockungsdatenManager} (Manager-Validierung): In {@code regelGetWarnung} einen Case für den neuen Typ
 * <br>       ergänzen, der eine neue {@code regelCheckTypNN(...)}-Methode aufruft.
 * <br>03) DataGostBlockungRegel (Trigger bei Kurslöschung): {@code updateKursRegelnOnDelete} anpassen.
 * <br>04) {@link KursblockungDynDaten} (Algorithmus-Eingang): In {@link KursblockungDynDaten#fehlerBeiReferenzen} einen Case
 * <br>       für den neuen Typ ergänzen (nur Referenzprüfung, noch keine Anwendung).
 * <br>05) {@link GostBlockungsergebnisManager} (Create, Patch): {@code regelupdateCreate...} und
 * <br>       {@code regelupdatePatchById...} erzeugen.
 * <br>06) Transpilieren, damit der neue Typ und die neuen Methoden im Client verfügbar sind.
 * <br>07) SGostKursplanungRegelansicht.vue (GUI-Integration): {@code BlockungsregelBase}-Karte hinzufügen,
 * <br>       {@code regelHinzufuegen_NN()} implementieren und in {@code regelSpeichern()} einen Case ergänzen.
 * <br>08) Tests: GostBlockungsdatenManagerTest, GostBlockungsergebnisManagerTest (Create, Patch) und
 * <br>       KursblockungDynDatenTest (Ankommen der Regel).
 * <br>09) {@link GostBlockungsergebnisManager} (Regelvalidierung): {@code stateRegelvalidierungNN} ergänzen, falls die Regel
 * <br>       verletzbar ist. Ggf. {@link KursblockungDynStatistik} für die Bewertung anpassen.
 * <br>10) DataGostBlockungsdaten.hochschreiben: Prüfen, ob die Regel ins Folgehalbjahr mitgenommen werden soll.
 * <br>11) {@link GostBlockungsdatenManager#kursMerge}: Verhalten der Regel beim Zusammenlegen von Kursen festlegen.
 * <br>12) {@link KursblockungDynDaten} (Algorithmus-Datenmodell): Regel persistieren - {@code fehlerBeiRegelNN()} +
 * <br>       Aufruf im Konstruktor - und den Test erweitern.
 * <br>13) {@link KursblockungDynDaten} (Algorithmus): Regel anwenden (Phase 2).
*/
// SonarQube S8954 wird für diese Klasse unterdrückt: Die statischen Felder tragen bewusst @NotNull, da der
// Transpiler damit im TypeScript nicht-nullbare Typen erzeugt (z. B. ANZEIGE_REIHENFOLGE).
@SuppressWarnings("java:S8954")
public enum GostKursblockungRegelTyp {

	/**
	 * Eine Regel(0) ist nicht definiert.
	 */
	UNDEFINIERT(0, "Undefiniert", Collections.emptyList()),

	/**
	 * Der Regel-Typ(1) zum Sperren von Schienen für alle Kurse der Kursart (A). Dabei werden alle Schienen von B bis C
	 * gesperrt. Die Schienen sind 1-indiziert, es gilt {@code 1 <= B, C <= Schienenanzahl.} <br>
	 *
	 * - Parameter A: Datenbank-ID der Kursart (long) <br>
	 * - Parameter B: von - Nummer der Schiene (int) <br>
	 * - Parameter C: bis - Nummer der Schiene (int)
	 */
	KURSART_SPERRE_SCHIENEN_VON_BIS(1, "Kursart: Sperre Schienen von/bis", Arrays.asList(
			GostKursblockungRegelParameterTyp.KURSART,
			GostKursblockungRegelParameterTyp.SCHIENEN_NR,
			GostKursblockungRegelParameterTyp.SCHIENEN_NR
	)),

	/**
	 * Der Regel-Typ(6) zum Reservieren der Schienen von B bis C für Kurse einer bestimmten Kursart (A).
	 * Die Schienen sind 1-indiziert, es gilt {@code 1 <= B, C <= Schienenanzahl.} <br>
	 *
	 * - Parameter A: Datenbank-ID der Kursart (long) <br>
	 * - Parameter B: von - Nummer der Schiene (int) <br>
	 * - Parameter C: bis - Nummer der Schiene (int)
	 */
	KURSART_ALLEIN_IN_SCHIENEN_VON_BIS(6, "Kursart: Allein in Schienen von/bis", Arrays.asList(
			GostKursblockungRegelParameterTyp.KURSART,
			GostKursblockungRegelParameterTyp.SCHIENEN_NR,
			GostKursblockungRegelParameterTyp.SCHIENEN_NR
	)),

	/**
	 * Der Regel-Typ(2) zum Fixieren eines Kurses (A) in Schiene (B). Die Schiene B ist 1-indiziert, es gilt
	 * {@code 1 <= B <= Schienenanzahl.} <br>
	 *
	 * - Parameter A: Datenbank-ID des Kurses (long) <br>
	 * - Parameter B: Nummer der Schiene (int) <br>
	 */
	KURS_FIXIERE_IN_SCHIENE(2, "Kurs: Fixiere in Schiene", Arrays.asList(
			GostKursblockungRegelParameterTyp.KURS_ID,
			GostKursblockungRegelParameterTyp.SCHIENEN_NR
	)),

	/**
	 * Der Regel-Typ(3) zum Sperren einer Schiene (B) für einen Kurs (A). Die Schiene B ist 1-indiziert, es gilt
	 * {@code 1 <= B <= Schienenanzahl.} <br>
	 *
	 * - Parameter A: Datenbank-ID des Kurses (long) <br>
	 * - Parameter B: Nummer der Schiene (int) <br>
	 */
	KURS_SPERRE_IN_SCHIENE(3, "Kurs: Sperre in Schiene", Arrays.asList(
			GostKursblockungRegelParameterTyp.KURS_ID,
			GostKursblockungRegelParameterTyp.SCHIENEN_NR
	)),

	/**
	 * Der Regel-Typ(4) zum Fixieren eines Schülers (A) in einem Kurs (B). <br>
	 *
	 * - Parameter A: Datenbank-ID des Schülers (long) <br>
	 * - Parameter B: Datenbank-ID des Kurses (long)
	 */
	SCHUELER_FIXIEREN_IN_KURS(4, "Schüler: Fixiere in Kurs", Arrays.asList(
			GostKursblockungRegelParameterTyp.SCHUELER_ID,
			GostKursblockungRegelParameterTyp.KURS_ID
	)),

	/**
	 * Der Regel-Typ(5) zum Verbieten eines Schülers (A) in einem Kurs (B). <br>
	 *
	 * - Parameter A: Datenbank-ID des Schülers (long) <br>
	 * - Parameter A: Datenbank-ID des Kurses (long)
	 */
	SCHUELER_VERBIETEN_IN_KURS(5, "Schüler: Verbiete in Kurs", Arrays.asList(
			GostKursblockungRegelParameterTyp.SCHUELER_ID,
			GostKursblockungRegelParameterTyp.KURS_ID
	)),

	/**
	 * Der Regel-Typ(7) zum Verbieten eines Kurses (A) mit einem Kurs (B) in der selben Schiene. <br>
	 *
	 * - Parameter A: Datenbank-ID des 1. Kurses (long) <br>
	 * - Parameter B: Datenbank-ID des 2. Kurses (long)
	 */
	KURS_VERBIETEN_MIT_KURS(7, "Kurs: Verbiete mit Kurs in gleicher Schiene", Arrays.asList(
			GostKursblockungRegelParameterTyp.KURS_ID,
			GostKursblockungRegelParameterTyp.KURS_ID
	)),

	/**
	 * Der Regel-Typ(8) zum Forcieren, dass Kurs (A) mit einem Kurs (B) in der selben Schiene landet. <br>
	 *
	 * - Parameter A: Datenbank-ID des 1. Kurses (long) <br>
	 * - Parameter B: Datenbank-ID des 2. Kurses (long)
	 */
	KURS_ZUSAMMEN_MIT_KURS(8, "Kurs: Zusammen mit Kurs in gleicher Schiene", Arrays.asList(
			GostKursblockungRegelParameterTyp.KURS_ID,
			GostKursblockungRegelParameterTyp.KURS_ID
	)),

	/**
	 * Der Regel-Typ(9) zum forcieren, dass ein Kurs mit einer bestimmten Anzahl an Dummy-SuS aufgefüllt wird. <br>
	 * - Parameter A: Datenbank-ID des 1. Kurses (long) <br>
	 * - Parameter B: Die Anzahl an Dummy-SuS.
	 *   Gültige Werte sind im Intervall {#KURS_MIT_DUMMY_SUS_AUFFUELLEN_MIN} und {#KURS_MIT_DUMMY_SUS_AUFFUELLEN_MAX}.
	 */
	KURS_MIT_DUMMY_SUS_AUFFUELLEN(9, "Kurs: Fülle mit Dummy-SuS auf", Arrays.asList(
			GostKursblockungRegelParameterTyp.KURS_ID,
			GostKursblockungRegelParameterTyp.GANZZAHL
	)),

	/**
	 * Der Regel-Typ(10) zum forcieren, dass gleiche Lehrkräfte nicht in der selben Schiene landen.
	 */
	LEHRKRAEFTE_BEACHTEN(10, "Lehrkräfte beachten", Arrays.asList()),

	/**
	 * Der Regel-Typ(11) zum forcieren, dass ein Schüler mit einem anderen Schüler in einem Fach zusammen ist.
	 * <br>- Parameter A: Datenbank-ID des 1. Schülers (long)
	 * <br>- Parameter B: Datenbank-ID des 2. Schülers (long)
	 * <br>- Parameter C: Datenbank-ID des Faches
	 */
	SCHUELER_ZUSAMMEN_MIT_SCHUELER_IN_FACH(11, "Schüler: Zusammen mit Schüler in Fach", Arrays.asList(
			GostKursblockungRegelParameterTyp.SCHUELER_ID,
			GostKursblockungRegelParameterTyp.SCHUELER_ID,
			GostKursblockungRegelParameterTyp.FACH_ID
	)),

	/**
	 * Der Regel-Typ(12) zum forcieren, dass ein Schüler nicht mit einem anderen Schüler in einem Fach zusammen ist.
	 * <br>- Parameter A: Datenbank-ID des 1. Schülers (long)
	 * <br>- Parameter B: Datenbank-ID des 2. Schülers (long)
	 * <br>- Parameter C: Datenbank-ID des Faches
	 */
	SCHUELER_VERBIETEN_MIT_SCHUELER_IN_FACH(12, "Schüler: Verbieten mit Schüler in Fach", Arrays.asList(
			GostKursblockungRegelParameterTyp.SCHUELER_ID,
			GostKursblockungRegelParameterTyp.SCHUELER_ID,
			GostKursblockungRegelParameterTyp.FACH_ID
	)),

	/**
	 * Der Regel-Typ(13) zum forcieren, dass ein Schüler immer (falls möglich) mit einem anderen Schüler zusammen ist.
	 * <br>- Parameter A: Datenbank-ID des 1. Schülers (long)
	 * <br>- Parameter B: Datenbank-ID des 2. Schülers (long)
	 */
	SCHUELER_ZUSAMMEN_MIT_SCHUELER(13, "Schüler: Zusammen mit Schüler", Arrays.asList(
			GostKursblockungRegelParameterTyp.SCHUELER_ID,
			GostKursblockungRegelParameterTyp.SCHUELER_ID
	)),

	/**
	 * Der Regel-Typ(14) zum forcieren, dass ein Schüler niemals (falls möglich) mit einem anderen Schüler zusammen ist.
	 * <br>- Parameter A: Datenbank-ID des 1. Schülers (long)
	 * <br>- Parameter B: Datenbank-ID des 2. Schülers (long)
	 */
	SCHUELER_VERBIETEN_MIT_SCHUELER(14, "Schüler: Verbieten mit Schüler", Arrays.asList(
			GostKursblockungRegelParameterTyp.SCHUELER_ID,
			GostKursblockungRegelParameterTyp.SCHUELER_ID
	)),

	/**
	 * Der Regel-Typ(15) zum forcieren, dass ein Kurs eine bestimmte Schüleranzahl nicht überschreitet.
	 * <br>- Parameter A: Datenbank-ID des Kurses (long)
	 * <br>- Parameter B: Die maximal erlaubte Schüleranzahl.
	 *       Gültige Werte sind im Intervall {#KURS_MAXIMALE_SCHUELERANZAHL_MIN} und {#KURS_MAXIMALE_SCHUELERANZAHL_MAX}.
	 */
	KURS_MAXIMALE_SCHUELERANZAHL(15, "Kurs: Maximale Schüleranzahl", Arrays.asList(
			GostKursblockungRegelParameterTyp.KURS_ID,
			GostKursblockungRegelParameterTyp.GANZZAHL
	)),

	/**
	 * Der Regel-Typ(16) zum forcieren, dass ein Schüler beim Blocken nicht auf Kurse verteilt wird,
	 * also ignoriert wird. Ebenfalls beachtet der Manager, dass nicht erhaltene Fachwahlen nicht
	 * negativ in die Bewertung einfließen.
	 * <br>- Parameter A: Datenbank-ID des Schülers (long)
	 */
	SCHUELER_IGNORIEREN(16, "Schüler: Ignorieren", Arrays.asList(
			GostKursblockungRegelParameterTyp.SCHUELER_ID
	)),

	/**
	 * Der Regel-Typ(17) zum forcieren, dass bei Kursdifferenz-Berechnungen der Kurs ignoriert wird.
	 * Dies bezieht sich nur auf die Visualisierung.
	 * <br>- Parameter A: Datenbank-ID des Kurses (long)
	 */
	KURS_KURSDIFFERENZ_BEI_DER_VISUALISIERUNG_IGNORIEREN(17, "Kurs: Kursdifferenz bei der Visualisierung ignorieren", Arrays.asList(
			GostKursblockungRegelParameterTyp.KURS_ID
	)),

	/**
	 * Der Regel-Typ(18) zum forcieren, dass eine Fachart (Fach + Kursart) eine Obergrenze pro Schiene hat.
	 * <br>- Parameter A: Datenbank-ID des Faches (long)
	 * <br>- Parameter B: Datenbank-ID der Kursart (int)
	 * <br>- Parameter C: Die maximal erlaubte Anzahl (in jeder Schiene).
	 *       Gültige Werte sind im Intervall {#FACH_KURSART_MAXIMALE_ANZAHL_PRO_SCHIENE_MIN} und {#FACH_KURSART_MAXIMALE_ANZAHL_PRO_SCHIENE_MAX}.
	 */
	FACH_KURSART_MAXIMALE_ANZAHL_PRO_SCHIENE(18, "Fachart: Maximale Anzahl pro Schiene", Arrays.asList(
			GostKursblockungRegelParameterTyp.FACH_ID,
			GostKursblockungRegelParameterTyp.KURSART,
			GostKursblockungRegelParameterTyp.GANZZAHL
	)),

	/**
	 * Der Regel-Typ(19) zum Definieren, dass ein Schüler (A) irgendwann einem Kurs (B) zugeordnet war.<br>
	 * Diese Regel kann nicht verletzt werden, sie dient lediglich der Definition einer Zuordnung.
	 * <br>- Parameter A: Datenbank-ID des Schülers (long)
	 * <br>- Parameter B: Datenbank-ID des Kurses (long)
	 * <br>- Parameter C: Das Abiturfach des Schülers im Fach des Kurses als ID des {@link GostAbiturFach}.
	 *       Der Wert 0 wird als NULL interpretiert und bedeutet, dass es kein Abiturfach ist.
	 *       Gültig sind 0 und alle IDs, für die {@link GostAbiturFach#fromID(Integer)} ein Enum liefert.
	 */
	SCHUELER_WAR_IM_KURS(19, "Schüler: War im Kurs", Arrays.asList(
			GostKursblockungRegelParameterTyp.SCHUELER_ID,
			GostKursblockungRegelParameterTyp.KURS_ID,
			GostKursblockungRegelParameterTyp.GANZZAHL
	));

	/** Liefert den kleinsten Wert (inklusive) für Regel 9. */
	public static final int KURS_MIT_DUMMY_SUS_AUFFUELLEN_MIN = 1;

	/** Liefert den größten Wert (inklusive) für Regel 9. */
	public static final int KURS_MIT_DUMMY_SUS_AUFFUELLEN_MAX = 50;

	/** Liefert den kleinsten Wert (inklusive) für Regel 15. */
	public static final int KURS_MAXIMALE_SCHUELERANZAHL_MIN = 0;

	/** Liefert den größten Wert (inklusive) für Regel 15. */
	public static final int KURS_MAXIMALE_SCHUELERANZAHL_MAX = 99;

	/** Liefert den kleinsten Wert (inklusive) für Regel 18. */
	public static final int FACH_KURSART_MAXIMALE_ANZAHL_PRO_SCHIENE_MIN = 1;

	/** Liefert den größten Wert (inklusive) für Regel 18. */
	public static final int FACH_KURSART_MAXIMALE_ANZAHL_PRO_SCHIENE_MAX = 9;


	/** Definiert eine Reihenfolge der Regel-Typen bei visuellen Darstellungen. */
	public static final @NotNull List<Integer> ANZEIGE_REIHENFOLGE = List.of(
			1, 6, 2, 3, 4, 5, 19, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18
	);

	/** Die ID des Regel-Typs */
	public final int typ;

	/** Die Bezeichnung des Regel-Typs */
	public final String bezeichnung;

	/** Die Typen der Regel-Parameter */
	private final @NotNull List<GostKursblockungRegelParameterTyp> paramTypes;

	/** Mapping von "Typ --> GostKursblockungRegelTyp". */
	private static final @NotNull HashMap<Integer, GostKursblockungRegelTyp> _map_id_regel = new HashMap<>();

	/** Mapping vom "Typ --> GostKursblockungRegelTyp mit einer Kurs-ID als Regel-Parameter-Type" */
	private static final @NotNull HashMap<Integer, GostKursblockungRegelTyp> _map_id_regel_kursid = new HashMap<>();



	private static synchronized @NotNull HashMap<Integer, GostKursblockungRegelTyp> getMap() {
		if (_map_id_regel.isEmpty()) {
			for (final @NotNull GostKursblockungRegelTyp gostTyp : GostKursblockungRegelTyp.values()) {
				_map_id_regel.put(gostTyp.typ, gostTyp);
			}
		}
		return _map_id_regel;
	}


	private static synchronized @NotNull HashMap<Integer, GostKursblockungRegelTyp> getMapKursRegeln() {
		if (_map_id_regel_kursid.isEmpty()) {
			for (final @NotNull GostKursblockungRegelTyp gostTyp : GostKursblockungRegelTyp.values()) {
				if (gostTyp.hasParamType(GostKursblockungRegelParameterTyp.KURS_ID)) {
					_map_id_regel_kursid.put(gostTyp.typ, gostTyp);
				}
			}
		}
		return _map_id_regel_kursid;
	}


	/**
	 * Liefert die Menge aller existierender Regeln.
	 *
	 * @return Die Menge aller existierender Regeln.
	 */
	public static @NotNull Collection<GostKursblockungRegelTyp> getCollection() {
		return getMap().values();
	}

	/**
	 * Erstellt einen neuen Regel-Typ mit der angegeben ID.
	 *
	 * @param id            die ID des Regel-Typs
	 * @param bezeichnung   die textuelle Bezeichnung für diesen Regel-Typ
	 * @param paramTypes    die Typen der Parameter für diesen Regel-Typ
	 */
	GostKursblockungRegelTyp(final int id, final @NotNull String bezeichnung, final @NotNull List<GostKursblockungRegelParameterTyp> paramTypes)
			throws IllegalArgumentException {
		this.typ = id;
		this.bezeichnung = bezeichnung;
		this.paramTypes = paramTypes;
	}

	/**
	 * Ermittelt den Regel-Typ anhand seiner ID und gibt diesen zurück.
	 *
	 * @param id   die ID des Regel-Typs
	 *
	 * @return der Regel-Typ
	 */
	public static @NotNull GostKursblockungRegelTyp fromTyp(final Integer id) {
		if (id == null) {
			return GostKursblockungRegelTyp.UNDEFINIERT;
		}
		final GostKursblockungRegelTyp gostTyp = getMap().get(id);
		if (gostTyp == null) {
			return GostKursblockungRegelTyp.UNDEFINIERT;
		}
		return gostTyp;
	}

	/**
	 * Gibt die Anzahl der Parameter für diesen Regel-Typ zurück.
	 *
	 * @return die Anzahl der Parameter für diesen Regel-Typ zurück.
	 */
	public int getParamCount() {
		return this.paramTypes.size();
	}


	/**
	 * Gibt den i-ten Parameter-Typ der Regel zurück.
	 *
	 * @param i   der Index des Parameters
	 *
	 * @return der Parameter-Typ
	 *
	 * @throws IllegalArgumentException falls der angegebene Index ungültig ist
	 */
	public @NotNull GostKursblockungRegelParameterTyp getParamType(final int i) throws IllegalArgumentException {
		if ((i < 0) || (i >= paramTypes.size())) {
			throw new IllegalArgumentException("Ein Parameter mit dem Index i existiert nicht für den Regel-Typ " + this.name());
		}
		return paramTypes.get(i);
	}


	/**
	 * Prüft, ob der Regeltyp einen Parameter von dem angegebenen
	 * Parametertyp hat.
	 *
	 * @param paramType   der Parametertyp
	 *
	 * @return true, falls die Regel einen solchen Parametertyp hat und ansonsten false
	 */
	public boolean hasParamType(final GostKursblockungRegelParameterTyp paramType) {
		for (final GostKursblockungRegelParameterTyp cur : paramTypes) {
			if (paramType == cur) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Simuliert ein Löschen der Schienen-Nummer und liefert die ggf. veränderten Parameterwerte zurück,
	 * oder NULL wenn die Regel gelöscht werden muss.
	 *
	 * @param regel      Die Regel, die von einer Schienen-Löschung ggf. betroffen ist.
	 * @param nr Die Schiene deren Nummer gelöscht werden soll.
	 *
	 * @return die ggf. veränderten Parameter, oder NULL wenn die Regel gelöscht werden muss.
	 */
	// SonarQube S1168 wird für diese Methode unterdrückt: Der Rückgabewert null ist hier bedeutungstragend
	// (die Regel muss bei der Schienen-Löschung entfernt werden) und daher nicht durch ein leeres Array ersetzbar.
	@SuppressWarnings("java:S1168")
	public static long[] getNeueParameterBeiSchienenLoeschung(final @NotNull GostBlockungRegel regel, final int nr) {
		final @NotNull List<Long> param = regel.parameter;

		final @NotNull GostKursblockungRegelTyp typ = fromTyp(regel.typ);
		switch (typ) {
			// Fälle, bei denen es zu einer Veränderung kommt.
			case KURS_FIXIERE_IN_SCHIENE, KURS_SPERRE_IN_SCHIENE: // 2, 3
				if (nr > param.get(1)) {
					return new long[] { param.get(0), param.get(1) }; // Keine Veränderung.
				}
				if (nr < param.get(1)) {
					return new long[] { param.get(0), param.get(1) - 1 }; // Indexverschiebung der Schienen-Nr.
				}
				return null;

			case KURSART_SPERRE_SCHIENEN_VON_BIS, KURSART_ALLEIN_IN_SCHIENEN_VON_BIS: // 1, 6
				long von = param.get(1);
				long bis = param.get(2);
				von = (nr < von) ? (von - 1) : von;
				bis = (nr <= bis) ? (bis - 1) : bis;
				if (von <= bis) {
					return new long[] { param.get(0), von, bis };
				}
				return null;

			// Keine Veränderung: Kopiere alle Parameter.
			default:
				final long[] temp = new long[param.size()];
				for (int i = 0; i < temp.length; i++) {
					temp[i] = param.get(i);
				}
				return temp;
		}
	}


	/**
	 * Gibt alle Regel-Typen zurück, welche eine Kurs-ID als Parameter-Typ haben.
	 *
	 * @return eine Collection mit allen Regel-Typen mit Bezug zu einem konkreten Kurs
	 */
	public static @NotNull Collection<GostKursblockungRegelTyp> getKursRegelTypen() {
		return getMapKursRegeln().values();
	}

}
