import { JavaObject } from '../../../java/lang/JavaObject';
import { HashMap2D } from '../../../core/adt/map/HashMap2D';
import type { JavaSet } from '../../../java/util/JavaSet';
import { StringBuilder } from '../../../java/lang/StringBuilder';
import { HashMap } from '../../../java/util/HashMap';
import { GostFachUtils } from '../../../core/utils/gost/GostFachUtils';
import { ArrayList } from '../../../java/util/ArrayList';
import { AbiturFachbelegungHalbjahr } from '../../../core/data/gost/AbiturFachbelegungHalbjahr';
import { GostBesondereLernleistung } from '../../../core/types/gost/GostBesondereLernleistung';
import { JavaString } from '../../../java/lang/JavaString';
import { AbiturdatenManager, cast_de_svws_nrw_core_abschluss_gost_AbiturdatenManager } from '../../../core/abschluss/gost/AbiturdatenManager';
import { DeveloperNotificationException } from '../../../core/exceptions/DeveloperNotificationException';
import { JavaMath } from '../../../java/lang/JavaMath';
import { GostKursart } from '../../../core/types/gost/GostKursart';
import { Abi30BelegpruefungAbiFaecher } from '../../../core/abschluss/gost/belegpruefung/abi2030/Abi30BelegpruefungAbiFaecher';
import type { Comparator } from '../../../java/util/Comparator';
import { GostFachbereich } from '../../../core/types/gost/GostFachbereich';
import { GostHalbjahr } from '../../../core/types/gost/GostHalbjahr';
import { GostSchriftlichkeit } from '../../../core/types/gost/GostSchriftlichkeit';
import type { List } from '../../../java/util/List';
import { cast_java_util_List } from '../../../java/util/List';
import { HashSet } from '../../../java/util/HashSet';
import { GostAbiturMarkierungsalgorithmusMarkierung } from '../../../core/abschluss/gost/GostAbiturMarkierungsalgorithmusMarkierung';
import { GostFach } from '../../../core/data/gost/GostFach';
import { Fach } from '../../../asd/types/fach/Fach';
import { Abi30BelegpruefungProjektkurse } from '../../../core/abschluss/gost/belegpruefung/abi2030/Abi30BelegpruefungProjektkurse';
import { GostAbiturFach } from '../../../core/types/gost/GostAbiturFach';
import { AbiturFachbelegung } from '../../../core/data/gost/AbiturFachbelegung';
import { GostBelegpruefung } from '../../../core/abschluss/gost/GostBelegpruefung';
import { SprachendatenUtils } from '../../../core/utils/schueler/SprachendatenUtils';
import { GostAbiturMarkierungsalgorithmusBelegung } from '../../../core/abschluss/gost/GostAbiturMarkierungsalgorithmusBelegung';
import { NoteKatalogEintrag } from '../../../asd/data/NoteKatalogEintrag';
import { GostAbiturMarkierungsalgorithmusErgebnis } from '../../../core/abschluss/gost/GostAbiturMarkierungsalgorithmusErgebnis';
import { Note } from '../../../asd/types/Note';
import { Class } from '../../../java/lang/Class';
import type { JavaMap } from '../../../java/util/JavaMap';

export class Abi30GostAbiturMarkierungsalgorithmus extends JavaObject {

	/**
	 * Das Ergebnis des Algorithmus
	 */
	private readonly ergebnis: GostAbiturMarkierungsalgorithmusErgebnis = new GostAbiturMarkierungsalgorithmusErgebnis();

	/**
	 * Das Protokoll der Schritte dieses Zustands, es wird bei einer Fallunterscheidung kopiert
	 */
	private readonly protokoll: List<string> = new ArrayList<string>();

	/**
	 * Die bei Fallunterscheidungen getroffene Wahl dieses Zustands, z. B. "Kunst, Musik oder Literatur: MU"
	 */
	private readonly wahlen: List<string> = new ArrayList<string>();

	/**
	 * Die nicht erfüllbaren Einbringungspflichten dieses Zustands
	 */
	private readonly verletzungen: List<string> = new ArrayList<string>();

	/**
	 * Die Nummer des aktuellen Schritts im Protokoll
	 */
	private schrittNummer: number = 0;

	/**
	 * Die Fächer (Anzeigekürzel) der Markierungen im aktuellen Schritt
	 */
	private readonly zeileFach: List<string> = new ArrayList<string>();

	/**
	 * Die markierten Kurse im aktuellen Schritt, je Fach vier Einträge für Q1.1 bis Q2.2 (leer, falls nicht markiert), z. B. "Q1.2 4*"
	 */
	private readonly zeileKurse: List<string> = new ArrayList<string>();

	/**
	 * Die Begründung je Fach im aktuellen Schritt
	 */
	private readonly zeileGrund: List<string> = new ArrayList<string>();

	/**
	 * Die Hinweise im aktuellen Schritt, sie werden nach den Zeilen der Fächer ausgegeben
	 */
	private readonly zeileHinweise: List<string> = new ArrayList<string>();

	/**
	 * Der Name des aktuellen Schritts ohne Fundstelle, z. B. "Religionslehre oder Ersatzfach"
	 */
	private schrittName: string = "";

	/**
	 * Die Begründung für die nachfolgenden Markierungen im aktuellen Schritt
	 */
	private grund: string = "";

	/**
	 * Die Anzahl der markierten Leistungskurse
	 */
	private anzahlLK: number = 0;

	/**
	 * Gibt an, ob für diesen Zustand alle Schritte durchlaufen wurden
	 */
	private abgeschlossen: boolean = false;

	/**
	 * Die Kurse, die nach § 26 (1) S. 6 als nicht belegt gelten (0 Punkte, Vertiefungskurs mit NT), für alle Zustände gemeinsam
	 */
	private nichtBelegt: List<string> = new ArrayList<string>();

	/**
	 * Die Zustände, bei denen keine weitere Markierung möglich war, für alle Zustände gemeinsam (für das Protokoll bei einem Abbruch)
	 */
	private abgebrochen: List<Abi30GostAbiturMarkierungsalgorithmus> = new ArrayList<Abi30GostAbiturMarkierungsalgorithmus>();

	/**
	 * Der Abiturdaten-Manager
	 */
	private readonly manager: AbiturdatenManager;

	/**
	 * Die zuvor durchgeführten Belegprüfung zu dem Projektkurs
	 */
	private readonly belegpruefungProjektkurse: Abi30BelegpruefungProjektkurse;

	/**
	 * Die zuvor durchgeführten Belegprüfung zu den Abiturfächern
	 */
	private readonly belegpruefungAbiturfaecher: Abi30BelegpruefungAbiFaecher;

	/**
	 * Die Belegungen der fünf Abiturfächer
	 */
	readonly abi: Array<AbiturFachbelegung | null> = Array(5).fill(null);

	/**
	 * Gibt an, ob die Zulassung mit diesem Ergebniss erreicht wurde oder nicht.
	 */
	private hatZulassung: boolean = false;

	/**
	 * Die Summe der Notenpunkte, normiert nach der Formel aus der APO-Gost
	 */
	private summeNormiert: number = -1;

	/**
	 * Die Summe der Notenpunkte aller Markierungen, LKs sind doppelt gezählt
	 */
	private summeNotenpunkte: number = 0;

	/**
	 * Die Summe der markierten Kurse, LKs sind doppelt gezählt
	 */
	private summeKurse: number = 0;

	/**
	 * Die Summe der markierten Defizite im LK-Bereich
	 */
	private defiziteLK: number = 0;

	/**
	 * Die Summe der markierten Defizite im GK-Bereich
	 */
	private defiziteGK: number = 0;

	/**
	 * Gibt an, wieviele Fremdsprachen im Abiturbereich markiert wurden.
	 */
	private anzahlAbiFremdsprachen: number = 0;

	/**
	 * Gibt an, ob im Abitur eine neu einsetzende Fremdsprache markiert wurde
	 */
	private hatAbiFremspracheNeueinsetzend: boolean = false;

	/**
	 * Gibt an, ob im Abitur eine Gesellschaftswissenschaft - außer Religion - markiert wurde
	 */
	private anzahlAbiGesellschaftswissenschaft: number = 0;

	/**
	 * Gibt an, ob im Abitur Kunst oder Musik gewählt wurde
	 */
	private hatAbiKunstOderMusik: boolean = false;

	/**
	 * Die Anzahl der noch erlaubten Literatur Kurse
	 */
	private restErlaubtKUMUErsatz: number = 2;

	/**
	 * Eine Map für die Anzahl von Belegungen in einem Fachbereich
	 */
	private readonly anzahlBelegungen: JavaMap<GostFachbereich, number> = new HashMap<GostFachbereich, number>();

	/**
	 * Die Menge der markierten Halbjahresbelegungen
	 */
	private readonly markiert: HashMap2D<number, number, GostAbiturMarkierungsalgorithmusMarkierung> = new HashMap2D<number, number, GostAbiturMarkierungsalgorithmusMarkierung>();

	/**
	 * Vergleicht zwei bewertete Belegungen anhand der Note und als zweiten Kriterium anhand des Faches und als drittes Kriterium anhand des Halbjahres
	 */
	private readonly comparatorBelegungen: Comparator<GostAbiturMarkierungsalgorithmusBelegung> = { compare: (a: GostAbiturMarkierungsalgorithmusBelegung, b: GostAbiturMarkierungsalgorithmusBelegung) => {
		let tmp: number = b.notenpunkte - a.notenpunkte;
		if (tmp !== 0) {
			return tmp;
		}
		const aFach: GostFach | null = this.getFach(a.belegung);
		const bFach: GostFach | null = this.getFach(b.belegung);
		if ((aFach === null) || (bFach === null)) {
			return -1;
		}
		tmp = GostFachbereich.compareGostFach(aFach, bFach);
		if (tmp !== 0) {
			return tmp;
		}
		const hjA: GostHalbjahr | null = GostHalbjahr.fromKuerzel(a.belegungHalbjahr.halbjahrKuerzel);
		const hjB: GostHalbjahr | null = GostHalbjahr.fromKuerzel(b.belegungHalbjahr.halbjahrKuerzel);
		if ((hjA === null) || (hjB === null)) {
			return -1;
		}
		return hjB.id - hjA.id;
	} };

	/**
	 * Vergleicht zwei Ergebnisse miteinander und sortiert diese
	 */
	private static readonly comparatorStates: Comparator<Abi30GostAbiturMarkierungsalgorithmus> = { compare: (a: Abi30GostAbiturMarkierungsalgorithmus, b: Abi30GostAbiturMarkierungsalgorithmus) => {
		if (a.abgeschlossen === !b.abgeschlossen) {
			return a.abgeschlossen ? -1 : 1;
		}
		if (a.hatZulassung === !b.hatZulassung) {
			return a.hatZulassung ? -1 : 2;
		}
		let tmp: number = a.verletzungen.size() - b.verletzungen.size();
		if (tmp !== 0) {
			return tmp;
		}
		tmp = b.summeNormiert - a.summeNormiert;
		if (tmp !== 0) {
			return tmp;
		}
		const aDefizite: number = a.defiziteLK + a.defiziteGK;
		const bDefizite: number = b.defiziteLK + b.defiziteGK;
		tmp = aDefizite - bDefizite;
		if (tmp !== 0) {
			return tmp;
		}
		tmp = a.defiziteLK - b.defiziteLK;
		if (tmp !== 0) {
			return tmp;
		}
		tmp = a.summeKurse - b.summeKurse;
		if (tmp !== 0) {
			return tmp;
		}
		const aPjk: number | null = a.anzahlBelegungen.get(GostFachbereich.PROJEKTKURSE);
		const bPjk: number | null = b.anzahlBelegungen.get(GostFachbereich.PROJEKTKURSE);
		return ((aPjk === null) ? 0 : aPjk) - ((bPjk === null) ? 0 : bPjk);
	} };


	/**
	 * Erstellt eine neue Instanz des Markierungsalgorithmus unter Verwendung des übergebenen Abiturdaten-Manager und den zuvor
	 * durchgeführten Belegprüfungen.
	 *
	 * @param manager            der Abiturdaten-Manager
	 * @param belegpruefungen    die durchgeführten Belegprüfungen
	 */
	private constructor(manager: AbiturdatenManager, belegpruefungen: List<GostBelegpruefung>);

	/**
	 * Erstellt einen neue Instanz des Algorithmus basierend auf der übergebenen Instanz.
	 *
	 * @param original   die ursprüngliche Instanz, welche kopiert wird
	 */
	private constructor(original: Abi30GostAbiturMarkierungsalgorithmus);

	/**
	 * Implementation for method overloads of 'constructor'
	 */
	private constructor(__param0: Abi30GostAbiturMarkierungsalgorithmus | AbiturdatenManager, __param1?: List<GostBelegpruefung>) {
		super();
		if (((__param0 !== undefined) && ((__param0 instanceof JavaObject) && (__param0.isTranspiledInstanceOf('de.svws_nrw.core.abschluss.gost.AbiturdatenManager')))) && ((__param1 !== undefined) && ((__param1 instanceof JavaObject) && (__param1.isTranspiledInstanceOf('java.util.List'))) || (__param1 === null))) {
			const manager: AbiturdatenManager = cast_de_svws_nrw_core_abschluss_gost_AbiturdatenManager(__param0);
			const belegpruefungen: List<GostBelegpruefung> = cast_java_util_List(__param1);
			this.manager = manager;
			let tmpBelegpruefungProjektkurse: Abi30BelegpruefungProjektkurse | null = null;
			let tmpBelegpruefungAbiturfaecher: Abi30BelegpruefungAbiFaecher | null = null;
			for (const pruefung of belegpruefungen) {
				if (((pruefung instanceof JavaObject) && (pruefung.isTranspiledInstanceOf('de.svws_nrw.core.abschluss.gost.belegpruefung.abi2030.Abi30BelegpruefungProjektkurse')))) {
					tmpBelegpruefungProjektkurse = (pruefung as unknown as Abi30BelegpruefungProjektkurse);
				}
				if (((pruefung instanceof JavaObject) && (pruefung.isTranspiledInstanceOf('de.svws_nrw.core.abschluss.gost.belegpruefung.abi2030.Abi30BelegpruefungAbiFaecher')))) {
					tmpBelegpruefungAbiturfaecher = (pruefung as unknown as Abi30BelegpruefungAbiFaecher);
				}
			}
			if (tmpBelegpruefungProjektkurse === null) {
				throw new DeveloperNotificationException("Die Projektkursprüfung muss als Belegprüfung vorhanden sein.");
			}
			this.belegpruefungProjektkurse = tmpBelegpruefungProjektkurse;
			if (tmpBelegpruefungAbiturfaecher === null) {
				throw new DeveloperNotificationException("Die Abiturfächerprüfung muss als Belegprüfung vorhanden sein.");
			}
			this.belegpruefungAbiturfaecher = tmpBelegpruefungAbiturfaecher;
		} else if (((__param0 !== undefined) && ((__param0 instanceof JavaObject) && (__param0.isTranspiledInstanceOf('de.svws_nrw.core.abschluss.gost.Abi30GostAbiturMarkierungsalgorithmus')))) && (__param1 === undefined)) {
			const original: Abi30GostAbiturMarkierungsalgorithmus = cast_de_svws_nrw_core_abschluss_gost_Abi30GostAbiturMarkierungsalgorithmus(__param0);
			this.ergebnis.markierungen.addAll(original.ergebnis.markierungen);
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
			this.ergebnis.erfolgreich = original.ergebnis.erfolgreich;
			this.manager = original.manager;
			this.belegpruefungProjektkurse = original.belegpruefungProjektkurse;
			this.belegpruefungAbiturfaecher = original.belegpruefungAbiturfaecher;
			for (let i: number = 0; i < this.abi.length; i++) {
				this.abi[i] = original.abi[i];
			}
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
			for (const e of original.anzahlBelegungen.entrySet()) {
				this.anzahlBelegungen.put(e.getKey(), e.getValue());
			}
			for (const e1 of original.markiert.getEntrySet()) {
				for (const e2 of e1.getValue().entrySet()) {
					this.markiert.put(e1.getKey(), e2.getKey(), e2.getValue());
				}
			}
		} else {
			throw new Error('invalid method overload');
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
	public static berechne(manager: AbiturdatenManager, belegpruefungen: List<GostBelegpruefung>): GostAbiturMarkierungsalgorithmusErgebnis {
		const initialState: Abi30GostAbiturMarkierungsalgorithmus = new Abi30GostAbiturMarkierungsalgorithmus(manager, belegpruefungen);
		if (!initialState.init()) {
			return initialState.schreibeAbbruch(initialState);
		}
		const states: List<Abi30GostAbiturMarkierungsalgorithmus> = initialState.markiereErsteFremsprache();
		if (states.isEmpty()) {
			return initialState.schreibeAbbruch(initialState.abgebrochen.isEmpty() ? initialState : initialState.abgebrochen.getLast());
		}
		states.sort(Abi30GostAbiturMarkierungsalgorithmus.comparatorStates);
		const state: Abi30GostAbiturMarkierungsalgorithmus = states.getFirst();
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
	private schreibeAbbruch(state: Abi30GostAbiturMarkierungsalgorithmus): GostAbiturMarkierungsalgorithmusErgebnis {
		state.schreibeZeilen();
		this.ergebnis.log = new ArrayList(state.protokoll);
		this.ergebnis.log.add("=> Es ist keine Markierung möglich.");
		this.ergebnis.erfolgreich = false;
		this.ergebnis.markierungen.clear();
		return this.ergebnis;
	}

	/**
	 * Schreibt den übergeben Text in das Ergebnis-Log für den Algorithmus
	 *
	 * @param text   der zu loggende Text
	 */
	private log(text: string): void;

	/**
	 * Schreibt den übergeben Text in das Ergebnis-Log für den Algorithmus, falls die übergebene Bedingung erfüllt ist
	 *
	 * @param bedingung   die Bedingung
	 * @param text        der zu loggende Text
	 */
	private log(bedingung: boolean, text: string): void;

	/**
	 * Implementation for method overloads of 'log'
	 */
	private log(__param0: boolean | string, __param1?: string): void {
		if (((__param0 !== undefined) && (typeof __param0 === "string")) && (__param1 === undefined)) {
			const text: string = __param0;
			this.zeileHinweise.add("  " + text.trim());
		} else if (((__param0 !== undefined) && typeof __param0 === "boolean") && ((__param1 !== undefined) && (typeof __param1 === "string"))) {
			const bedingung: boolean = __param0 as boolean;
			const text: string = __param1;
			if (bedingung) {
				this.log(text);
			}
		} else {
			throw new Error('invalid method overload');
		}
	}

	/**
	 * Schreibt den übergeben Text in das Ergebnis-Log für den Algorithmus, falls die übergebene Bedingung erfüllt ist.
	 * Ist die Bedingung erfüllt, so wird zusätzlich eingetragen, dass die Ausführung des Algorithmus fehlgeschlagen ist.
	 *
	 * @param bedingung   die Bedingung
	 * @param text        der zu loggende Text
	 */
	private logAndFail(bedingung: boolean, text: string): void {
		if (bedingung) {
			this.log(text);
			this.ergebnis.erfolgreich = false;
		}
	}

	/**
	 * Beginnt einen neuen Schritt im Protokoll.
	 *
	 * @param titel   der Titel des Schritts mit der Fundstelle in der APO-GOSt
	 */
	private schritt(titel: string): void {
		this.schreibeZeilen();
		this.schrittNummer++;
		this.grund = "";
		const pos: number = JavaString.indexOf(titel, " (§");
		this.schrittName = (pos < 0) ? titel : titel.substring(0, pos);
		this.protokoll.add("Schritt " + this.schrittNummer + " – " + titel);
	}

	/**
	 * Vermerkt eine nicht erfüllbare Einbringungspflicht. Der Zustand wird trotzdem weiter berechnet (Teilmarkierung),
	 * eine Zulassung ist mit ihm aber nicht mehr möglich.
	 *
	 * @param text   die Beschreibung der nicht erfüllbaren Einbringungspflicht
	 */
	private verletzung(text: string): void {
		this.verletzungen.add(text);
		this.log("✗ " + text);
	}

	/**
	 * Vermerkt, dass von diesem Zustand aus keine weitere Markierung möglich ist.
	 *
	 * @param text   der Grund
	 */
	private abbruch(text: string): void {
		this.log("✗ " + text);
		this.abgebrochen.add(this);
	}

	/**
	 * Ergänzt einen Text rechtsbündig mit Leerzeichen auf die angegebene Länge.
	 *
	 * @param text    der Text
	 * @param laenge  die Länge
	 *
	 * @return der ergänzte Text
	 */
	private static pad(text: string, laenge: number): string {
		const sb: StringBuilder = new StringBuilder();
		sb.append(text);
		while (sb.length() < laenge) {
			sb.append(" ");
		}
		return sb.toString();
	}

	/**
	 * Schreibt die gesammelten Markierungen des aktuellen Schritts als eine Zeile je Fach in das Protokoll.
	 */
	private schreibeZeilen(): void {
		for (let i: number = 0; i < this.zeileFach.size(); i++) {
			const kurse: List<string> = new ArrayList<string>();
			for (let j: number = 0; j < 4; j++) {
				const kurs: string = this.zeileKurse.get((4 * i) + j);
				if (!JavaString.isEmpty(kurs)) {
					kurse.add(kurs);
				}
			}
			const textKurse: string = Abi30GostAbiturMarkierungsalgorithmus.verbinde(kurse, ", ");
			const grundZeile: string = this.zeileGrund.get(i);
			const kuerzel: string = this.zeileFach.get(i);
			this.protokoll.add("  " + Abi30GostAbiturMarkierungsalgorithmus.pad(kuerzel, Math.max(8, kuerzel.length + 1)) + (JavaString.isEmpty(grundZeile) ? textKurse : (Abi30GostAbiturMarkierungsalgorithmus.pad(textKurse, 38) + grundZeile)));
		}
		this.protokoll.addAll(this.zeileHinweise);
		this.zeileFach.clear();
		this.zeileKurse.clear();
		this.zeileGrund.clear();
		this.zeileHinweise.clear();
	}

	/**
	 * Vermerkt die Markierung eines Kurses für das Protokoll des aktuellen Schritts.
	 *
	 * @param kuerzel      das Anzeigekürzel des Faches
	 * @param hj           das Halbjahr
	 * @param notenpunkte  die Notenpunkte
	 * @param istDefizit   gibt an, ob es sich um ein Defizit handelt
	 */
	private vermerkeMarkierung(kuerzel: string, hj: GostHalbjahr, notenpunkte: number, istDefizit: boolean): void {
		const kurs: string = hj.kuerzel + " " + notenpunkte + (istDefizit ? "*" : "");
		const index: number = hj.id - GostHalbjahr.Q11.id;
		for (let i: number = 0; i < this.zeileFach.size(); i++) {
			if (JavaObject.equalsTranspiler(this.zeileFach.get(i), (kuerzel))) {
				this.zeileKurse.set((4 * i) + index, kurs);
				return;
			}
		}
		for (let j: number = 0; j < 4; j++) {
			this.zeileKurse.add((j === index) ? kurs : "");
		}
		this.zeileFach.add(kuerzel);
		this.zeileGrund.add(this.grund);
	}

	/**
	 * Fügt die Texte mit dem angegebenen Trennzeichen zusammen.
	 *
	 * @param texte       die Texte
	 * @param trenner     das Trennzeichen
	 *
	 * @return der zusammengefügte Text
	 */
	private static verbinde(texte: List<string>, trenner: string): string {
		const sb: StringBuilder = new StringBuilder();
		for (const text of texte) {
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
	private erzeugeLog(states: List<Abi30GostAbiturMarkierungsalgorithmus>): List<string> {
		this.schreibeZeilen();
		const zeilen: List<string> = new ArrayList<string>(this.protokoll);
		zeilen.add("");
		if (states.size() === 1) {
			zeilen.add("Verglichene Varianten: 1 (keine Wahlmöglichkeit bei den Pflichtkursen).");
		} else {
			zeilen.add("Verglichene Varianten: " + states.size());
			zeilen.add("  Gewählt: " + this.beschreibeVariante());
			for (let i: number = 1; (i < states.size()) && (i <= 10); i++) {
				const s: Abi30GostAbiturMarkierungsalgorithmus = states.get(i);
				const grundVerworfen: string = (this.hatZulassung && !s.hatZulassung) ? "keine Zulassung" : ((s.verletzungen.size() > this.verletzungen.size()) ? "mehr nicht erfüllte Einbringungspflichten" : ((s.summeNormiert < this.summeNormiert) ? "weniger Punkte" : "gleichwertig, nachrangig"));
				zeilen.add("  Verworfen: " + s.beschreibeVariante() + ": " + s.summeNormiert + " Punkte, " + (s.defiziteLK + s.defiziteGK) + " Defizite → " + grundVerworfen);
			}
			if (states.size() > 11) {
				zeilen.add("  ... und " + (states.size() - 11) + " weitere Varianten.");
			}
		}
		const defizite: number = this.defiziteLK + this.defiziteGK;
		const zehntel: number = Math.round((400.0 * this.summeNotenpunkte) / 44.0) as number;
		zeilen.add("");
		zeilen.add("Ergebnis");
		zeilen.add("  Eingebracht: " + this.summeKurse + " Kurse (" + this.anzahlLK + " LK doppelt gewichtet + " + (this.summeKurse - this.anzahlLK) + " weitere)");
		zeilen.add("  Defizite: " + defizite + ", davon " + this.defiziteLK + " im LK" + ((defizite > 0) ? "   (* = Defizit)" : ""));
		zeilen.add("  Punkte Block I: P = " + this.summeNotenpunkte + ", E I = " + this.summeNotenpunkte + " / 44 × 40 = " + (Math.trunc(zehntel / 10)) + "," + (zehntel % 10) + " → " + this.summeNormiert);
		zeilen.add("Zulassung (§ 27 (2), § 24 (2))");
		zeilen.add(this.nichtBelegt.isEmpty() ? "  ✓ 40 Kurse belegt" : ("  ✗ 40 Kurse belegt: als nicht belegt " + ((this.nichtBelegt.size() === 1) ? "gilt " : "gelten ") + Abi30GostAbiturMarkierungsalgorithmus.verbinde(this.nichtBelegt, ", ") + " (§ 26 (1) S. 6)"));
		zeilen.add(this.verletzungen.isEmpty() ? "  ✓ Einbringungspflichten erfüllt" : ("  ✗ Einbringungspflichten: " + Abi30GostAbiturMarkierungsalgorithmus.verbinde(this.verletzungen, "; ")));
		zeilen.add(((this.summeKurse === 36) ? "  ✓" : "  ✗") + " 36 Kurse: " + this.summeKurse);
		zeilen.add(((defizite <= 7) ? "  ✓" : "  ✗") + " höchstens 7 Defizite: " + defizite);
		zeilen.add(((this.defiziteLK <= 3) ? "  ✓" : "  ✗") + " höchstens 3 Defizite im LK: " + this.defiziteLK);
		zeilen.add(((this.summeNormiert >= 200) ? "  ✓" : "  ✗") + " mindestens 200 Punkte: " + this.summeNormiert);
		zeilen.add(this.hatZulassung ? "=> Zulassung." : "=> Keine Zulassung. Die Markierung wird als Teilmarkierung übernommen.");
		return zeilen;
	}

	/**
	 * Beschreibt die bei den Fallunterscheidungen getroffene Wahl dieses Zustands.
	 *
	 * @return die Beschreibung
	 */
	private beschreibeVariante(): string {
		return this.wahlen.isEmpty() ? "ohne Wahl" : Abi30GostAbiturMarkierungsalgorithmus.verbinde(this.wahlen, "; ");
	}

	/**
	 * Initialisiert den Zustand des Markierungsalgorithmus mit Markierungen von Kursen, welche auf jeden Fall
	 * markiert werden müssen. Diese bilden die Grundlage für späteren Markierungsschritte.
	 *
	 * @return true, falls nach der Initialisierung noch eine Markierung möglich ist, und ansonsten false
	 */
	private init(): boolean {
		this.protokoll.add("Markierungsalgorithmus Abitur 2030");
		const hatSchwerpunktFremdsprachen: boolean = 2 <= this.manager.zaehleBelegungInHalbjahren(this.manager.getFachbelegungen(GostFachbereich.FREMDSPRACHE), GostHalbjahr.Q22);
		const hatSchwerpunktNaturwissenschaften: boolean = 2 <= this.manager.zaehleBelegungInHalbjahren(this.manager.getFachbelegungen(GostFachbereich.NATURWISSENSCHAFTLICH), GostHalbjahr.Q22);
		const schwerpunkt: string = (hatSchwerpunktFremdsprachen && hatSchwerpunktNaturwissenschaften) ? "Fremdsprachen und Naturwissenschaften" : (hatSchwerpunktFremdsprachen ? "Fremdsprachen" : (hatSchwerpunktNaturwissenschaften ? "Naturwissenschaften" : "keiner"));
		this.protokoll.add("Ausgangslage: Schwerpunkt " + schwerpunkt + "; Abiturfächer " + this.beschreibeAbiturfaecher() + "; " + this.beschreibeProjektkurs() + ".");
		this.nichtBelegt = this.manager.getNichtBelegteKurseQualifikationsphase();
		if (!this.nichtBelegt.isEmpty()) {
			this.protokoll.add("Als nicht belegt " + ((this.nichtBelegt.size() === 1) ? "gilt " : "gelten ") + Abi30GostAbiturMarkierungsalgorithmus.verbinde(this.nichtBelegt, ", ") + " (§ 26 (1) S. 6): Die 40 Kurse werden nicht erreicht, eine Zulassung ist nicht möglich. Es wird eine Teilmarkierung berechnet.");
		}
		this.protokoll.add("");
		if (!this.markiereAbiturfaecher()) {
			return false;
		}
		if (!this.markiereDeutsch()) {
			return false;
		}
		return this.markiereMathematik();
	}

	/**
	 * Schreibt die gesetzten Markierung in das Ergebnis und trägt zusätzlich für die nicht markierten Kursbelegungen ein, dass diese
	 * nicht markiert sind.
	 */
	private schreibeErgebnis(): void {
		for (const belegung of this.manager.daten().fachbelegungen) {
			const fach: GostFach | null = this.getFach(belegung);
			if (fach === null) {
				return;
			}
			if (GostFachbereich.getBereiche(fach).isEmpty()) {
				continue;
			}
			for (const hj of GostHalbjahr.getQualifikationsphase()) {
				const hjBelegung: AbiturFachbelegungHalbjahr | null = belegung.belegungen[hj.id];
				if (hjBelegung === null) {
					continue;
				}
				let markierung: GostAbiturMarkierungsalgorithmusMarkierung | null = this.markiert.getOrNull(fach.id, hj.id);
				if (markierung === null) {
					markierung = new GostAbiturMarkierungsalgorithmusMarkierung();
					markierung.idFach = fach.id;
					markierung.idHalbjahr = hj.id;
					markierung.markiert = false;
				}
				this.ergebnis.markierungen.add(markierung);
			}
		}
	}

	/**
	 * Beschreibt die Abiturfächer für das Protokoll, z. B. "M (LK), SW (LK), D, BI, E".
	 *
	 * @return die Beschreibung
	 */
	private beschreibeAbiturfaecher(): string {
		const texte: List<string> = new ArrayList<string>();
		const abifaecher: Array<GostAbiturFach | null> = [GostAbiturFach.LK1, GostAbiturFach.LK2, GostAbiturFach.AB3, GostAbiturFach.AB4, GostAbiturFach.AB5];
		for (const abifach of abifaecher) {
			const belegung: AbiturFachbelegung | null = this.belegpruefungAbiturfaecher.getAbiturfach(abifach);
			const fach: GostFach | null = (belegung === null) ? null : this.manager.faecher().get(belegung.fachID);
			if (fach !== null) {
				texte.add(fach.kuerzelAnzeige + (((abifach as unknown === GostAbiturFach.LK1 as unknown) || (abifach as unknown === GostAbiturFach.LK2 as unknown)) ? " (LK)" : ""));
			}
		}
		return Abi30GostAbiturMarkierungsalgorithmus.verbinde(texte, ", ");
	}

	/**
	 * Beschreibt den Projektkurs für das Protokoll.
	 *
	 * @return die Beschreibung
	 */
	private beschreibeProjektkurs(): string {
		const projektkurs: AbiturFachbelegung | null = this.belegpruefungProjektkurse.getProjektkurs();
		const fach: GostFach | null = (projektkurs === null) ? null : this.manager.faecher().get(projektkurs.fachID);
		if ((projektkurs === null) || (fach === null)) {
			return "kein Projektkurs";
		}
		return "Projektkurs " + fach.kuerzelAnzeige + ((projektkurs.abiturFach === null) ? " (kein Abiturfach)" : " (5. Abiturfach)");
	}

	/**
	 * Ermittel die Menge aller Sprachbelegungen, die für den Sprachenschwerpunkt in Frage kommen.
	 *
	 * @return die Menge aller Sprachbelegungen, die für den Sprachenschwerpunkt in Frage kommen
	 */
	private getSprachbelegungenFuerSchwerpunkt(): JavaSet<AbiturFachbelegung> {
		const belegungen: JavaSet<AbiturFachbelegung> = new HashSet<AbiturFachbelegung>();
		const belegteFremdsprachen: JavaSet<string> = new HashSet<string>();
		for (const belegung of this.manager.getRelevanteFachbelegungen(GostFachbereich.FREMDSPRACHE)) {
			if ((this.manager.pruefeBelegungMitSchriftlichkeit(belegung, GostSchriftlichkeit.SCHRIFTLICH, GostHalbjahr.Q11, GostHalbjahr.Q12, GostHalbjahr.Q21)) && (this.manager.pruefeBelegung(belegung, GostHalbjahr.Q22))) {
				const fach: GostFach | null = this.manager.getFach(belegung);
				if (fach === null) {
					continue;
				}
				const fs: string | null = GostFachUtils.getFremdsprache(fach);
				if (fs !== null) {
					belegteFremdsprachen.add(fs);
					belegungen.add(belegung);
				}
			}
		}
		for (const belegung of this.manager.getFachbelegungenBilingual()) {
			if ((this.manager.pruefeBelegungMitSchriftlichkeit(belegung, GostSchriftlichkeit.SCHRIFTLICH, GostHalbjahr.Q11, GostHalbjahr.Q12, GostHalbjahr.Q21)) && (this.manager.pruefeBelegung(belegung, GostHalbjahr.Q22))) {
				const fach: GostFach | null = this.manager.getFach(belegung);
				if ((fach === null) || belegteFremdsprachen.contains(fach.biliSprache)) {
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
	private getFach(belegung: AbiturFachbelegung): GostFach | null {
		const fach: GostFach | null = this.manager.faecher().get(belegung.fachID);
		this.logAndFail(fach === null, "Fehler im Algorithmus: Kann das Fach mit der ID " + belegung.fachID + " nicht bestimmen. Überprüfen Sie die Fächerdefinition für dieses Fach.");
		return fach;
	}

	/**
	 * Bestimme die zwei besten Halbjahresbelegungen und gib die Halbjahre zurück.
	 *
	 * @param belegung   die Fachbelegung
	 *
	 * @return die beiden besten Halbjahre
	 */
	private getZweiBesteBelegungen(belegung: AbiturFachbelegung): Array<GostHalbjahr | null> {
		const result: Array<GostHalbjahr | null> = Array(2).fill(null);
		let np1: number = -1;
		let np2: number = -1;
		for (const hj of GostHalbjahr.getQualifikationsphase()) {
			const np: number = this.getNotenpunkte(belegung, hj);
			if (np <= 0) {
				continue;
			}
			if ((result[0] === null) || (np > np1)) {
				result[1] = result[0];
				np2 = np1;
				result[0] = hj;
				np1 = np;
			} else
				if ((result[1] === null) || (np > np2)) {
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
	private increaseBelegungInFachbereich(fb: GostFachbereich, fach: GostFach): void {
		if (fb.hat(fach)) {
			let anzahl: number | null = this.anzahlBelegungen.computeIfAbsent(fb, { apply: (k: GostFachbereich | null) => 0 });
			if (anzahl === null) {
				anzahl = 0;
			}
			this.anzahlBelegungen.put(fb, anzahl + 1);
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
	private getNotenpunkte(belegung: AbiturFachbelegung, ...halbjahre: Array<GostHalbjahr>): number {
		let summe: number = 0;
		for (const hj of halbjahre) {
			const hjBelegung: AbiturFachbelegungHalbjahr | null = belegung.belegungen[hj.id];
			if (hjBelegung === null) {
				return -1;
			}
			if ((hjBelegung.notenkuerzel === null) || (JavaString.isBlank(hjBelegung.notenkuerzel))) {
				return -1;
			}
			const note: Note = Note.fromKuerzel(hjBelegung.notenkuerzel);
			if (!note.istNote(this.manager.getSchuljahr())) {
				return -1;
			}
			const nke: NoteKatalogEintrag | null = note.daten(this.manager.getSchuljahr());
			if (nke === null) {
				return -1;
			}
			if (nke.notenpunkte === null) {
				return -1;
			}
			summe += nke.notenpunkte;
		}
		return summe;
	}

	private markiereHalbjahresbelegung(belegung: AbiturFachbelegung, hj: GostHalbjahr): boolean {
		if (this.markiert.contains(belegung.fachID, hj.id)) {
			return true;
		}
		const istAbiturbereich: boolean = (belegung.abiturFach !== null);
		const fach: GostFach | null = this.getFach(belegung);
		if (fach === null) {
			return false;
		}
		const hjBelegung: AbiturFachbelegungHalbjahr | null = belegung.belegungen[hj.id];
		if (hjBelegung === null) {
			this.log(istAbiturbereich, JavaString.format("%s %s: Das Abiturfach ist nicht belegt.", fach.kuerzelAnzeige, hj.kuerzel));
			return false;
		}
		if ((hjBelegung.notenkuerzel === null) || (JavaString.isBlank(hjBelegung.notenkuerzel))) {
			this.log(JavaString.format("%s %s: keine Note, der Kurs ist nicht einbringbar.", fach.kuerzelAnzeige, hj.kuerzel));
			return false;
		}
		const note: Note = Note.fromKuerzel(hjBelegung.notenkuerzel);
		if (!note.istNote(this.manager.getSchuljahr())) {
			this.log(JavaString.format("%s %s: keine Note (%s), der Kurs ist nicht einbringbar.", fach.kuerzelAnzeige, hj.kuerzel, hjBelegung.notenkuerzel));
			return false;
		}
		if (note as unknown === Note.UNGENUEGEND as unknown) {
			this.log(JavaString.format("%s %s: 0 Punkte, der Kurs gilt als nicht belegt und ist nicht einbringbar.", fach.kuerzelAnzeige, hj.kuerzel));
			return false;
		}
		const nke: NoteKatalogEintrag | null = note.daten(this.manager.getSchuljahr());
		if ((nke === null) || (nke.notenpunkte === null)) {
			this.log("Interner Fehler: Der Note sind keine Notenpunkte zugeordnet.");
			return false;
		}
		const istLKBelegung: boolean = JavaObject.equalsTranspiler(GostKursart.LK.kuerzel, (hjBelegung.kursartKuerzel));
		const istDefizit: boolean = (note as unknown === Note.AUSREICHEND_MINUS as unknown) || (note as unknown === Note.MANGELHAFT_PLUS as unknown) || (note as unknown === Note.MANGELHAFT as unknown) || (note as unknown === Note.MANGELHAFT_MINUS as unknown);
		if (istDefizit && istLKBelegung) {
			this.defiziteLK++;
		} else
			if (istDefizit) {
				this.defiziteGK++;
			}
		this.summeNotenpunkte += (istLKBelegung ? 2 : 1) * nke.notenpunkte;
		this.summeKurse++;
		if (istLKBelegung) {
			this.anzahlLK++;
		}
		this.increaseBelegungInFachbereich(GostFachbereich.DEUTSCH, fach);
		this.increaseBelegungInFachbereich(GostFachbereich.FREMDSPRACHE, fach);
		this.increaseBelegungInFachbereich(GostFachbereich.KUNST_MUSIK, fach);
		this.increaseBelegungInFachbereich(GostFachbereich.GESCHICHTE, fach);
		this.increaseBelegungInFachbereich(GostFachbereich.SOZIALWISSENSCHAFTEN, fach);
		this.increaseBelegungInFachbereich(GostFachbereich.GESELLSCHAFTSWISSENSCHAFTLICH, fach);
		this.increaseBelegungInFachbereich(GostFachbereich.GESELLSCHAFTSWISSENSCHAFTLICH_MIT_RELIGION, fach);
		this.increaseBelegungInFachbereich(GostFachbereich.PHILOSOPHIE, fach);
		this.increaseBelegungInFachbereich(GostFachbereich.RELIGION, fach);
		this.increaseBelegungInFachbereich(GostFachbereich.MATHEMATIK, fach);
		this.increaseBelegungInFachbereich(GostFachbereich.NATURWISSENSCHAFTLICH_KLASSISCH, fach);
		this.increaseBelegungInFachbereich(GostFachbereich.NATURWISSENSCHAFTLICH_NEU_EINSETZEND, fach);
		this.increaseBelegungInFachbereich(GostFachbereich.NATURWISSENSCHAFTLICH, fach);
		this.increaseBelegungInFachbereich(GostFachbereich.PROJEKTKURSE, fach);
		const markierung: GostAbiturMarkierungsalgorithmusMarkierung = new GostAbiturMarkierungsalgorithmusMarkierung();
		markierung.idFach = belegung.fachID;
		markierung.idHalbjahr = hj.id;
		markierung.markiert = true;
		this.markiert.put(markierung.idFach, markierung.idHalbjahr, markierung);
		this.vermerkeMarkierung(Abi30GostAbiturMarkierungsalgorithmus.getAnzeigekuerzel(fach), hj, nke.notenpunkte, istDefizit);
		return true;
	}

	private markiereBelegungDurchgaengig(belegung: AbiturFachbelegung | null): boolean {
		if (belegung === null) {
			this.verletzung("Es liegt keine Fachbelegung vor.");
			return false;
		}
		const fach: GostFach | null = this.getFach(belegung);
		if (fach === null) {
			return false;
		}
		let vollstaendig: boolean = true;
		const fachbelegungen: List<AbiturFachbelegung> = this.manager.getFachbelegungByFachkuerzel(fach.kuerzel);
		for (const hj of GostHalbjahr.getQualifikationsphase()) {
			let current: AbiturFachbelegung | null = null;
			for (const fb of fachbelegungen) {
				if (fb.belegungen[hj.id] !== null) {
					if (current !== null) {
						this.log("  Die gleichzeitige Belegung eines Sachfaches bilingual und nicht-biligual ist nicht zulässig.");
						return false;
					}
					current = fb;
				}
			}
			if (current === null) {
				this.log(JavaString.format("%s %s: nicht belegt.", fach.kuerzelAnzeige, hj.kuerzel));
				vollstaendig = false;
				continue;
			}
			if ((this.markiert.getOrNull(fach.id, hj.id) === null) && (!this.markiereHalbjahresbelegung(current, hj))) {
				vollstaendig = false;
			}
		}
		if (!vollstaendig) {
			this.verletzung(JavaString.format("%s ist nicht in allen vier Halbjahren einbringbar.", fach.kuerzelAnzeige));
		}
		return true;
	}

	/**
	 * Gibt die Belegung des in der Laufbahn gewählten Referenzfaches zurück, sofern der Projektkurs 5. Abiturfach ist. Dann sind
	 * die beiden Kurse des Referenzfaches in der Q1 einzubringen (§ 26 (2) APO-GOSt).
	 *
	 * @return die Belegung des Referenzfaches oder null
	 */
	private getReferenzfachAbitur(): AbiturFachbelegung | null {
		const projektkurs: AbiturFachbelegung | null = this.belegpruefungProjektkurse.getProjektkurs();
		if ((projektkurs === null) || (projektkurs.abiturFach === null) || (projektkurs.idReferenzfach === null)) {
			return null;
		}
		return this.manager.getFachbelegungByID(projektkurs.idReferenzfach);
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
	private markiereReferenzfachQ1(belegung: AbiturFachbelegung): boolean {
		const referenzfach: AbiturFachbelegung | null = this.getReferenzfachAbitur();
		if ((referenzfach === null) || (referenzfach.fachID !== belegung.fachID) || (this.getNotenpunkte(belegung, GostHalbjahr.Q11) <= 0) || (this.getNotenpunkte(belegung, GostHalbjahr.Q12) <= 0)) {
			return false;
		}
		this.grund = (JavaString.isEmpty(this.grund) ? "" : (this.grund + ", ")) + "zugleich Referenzfach des Projektkurses";
		return this.markiereHalbjahresbelegung(belegung, GostHalbjahr.Q11) && this.markiereHalbjahresbelegung(belegung, GostHalbjahr.Q12);
	}

	/**
	 * Markiert die beiden besten Halbjahresbelegungen der Qualifikationsphase aus der
	 * übergebenen Menge der Fachbelegungen.
	 *
	 * @param belegungen   die Belegungen
	 *
	 * @return true, wenn die Markierungen erfolgreich waren, und ansonsten false
	 */
	private markiereZweiBeste(belegungen: List<AbiturFachbelegung>): boolean {
		for (const belegung of belegungen) {
			if (this.markiereReferenzfachQ1(belegung)) {
				return true;
			}
		}
		const resBelegung: Array<AbiturFachbelegung | null> = Array(2).fill(null);
		const resFach: Array<GostFach | null> = Array(2).fill(null);
		const resHalbjahre: Array<GostHalbjahr | null> = Array(2).fill(null);
		const resNotenpunkte: Array<number> = Array(2).fill(0);
		for (const belegung of belegungen) {
			const fach: GostFach | null = this.getFach(belegung);
			if (fach === null) {
				continue;
			}
			const halbjahre: Array<GostHalbjahr | null> = this.getZweiBesteBelegungen(belegung);
			for (const hj of halbjahre) {
				if (hj === null) {
					continue;
				}
				const np: number = this.getNotenpunkte(belegung, hj);
				if ((resBelegung[0] === null) || (np > resNotenpunkte[0])) {
					resBelegung[1] = resBelegung[0];
					resFach[1] = resFach[0];
					resHalbjahre[1] = resHalbjahre[0];
					resNotenpunkte[1] = resNotenpunkte[0];
					resBelegung[0] = belegung;
					resFach[0] = fach;
					resHalbjahre[0] = hj;
					resNotenpunkte[0] = np;
				} else
					if ((resBelegung[1] === null) || (np > resNotenpunkte[1])) {
						resBelegung[1] = belegung;
						resFach[1] = fach;
						resHalbjahre[1] = hj;
						resNotenpunkte[1] = np;
					}
			}
		}
		let anzahl: number = 0;
		for (let i: number = 0; i < 2; i++) {
			const b: AbiturFachbelegung | null = resBelegung[i];
			const hj: GostHalbjahr | null = resHalbjahre[i];
			if ((b !== null) && (hj !== null) && this.markiereHalbjahresbelegung(b, hj)) {
				anzahl++;
			}
		}
		if (anzahl < 2) {
			this.verletzung(JavaString.format("%s: nur %d statt zwei Kurse einbringbar.", this.schrittName, anzahl));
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
	private waehle(bereich: string, kuerzel: string, moeglich: List<string>): void {
		if (moeglich.size() <= 1) {
			this.grund = "einzige Möglichkeit";
			return;
		}
		this.wahlen.add(bereich + ": " + kuerzel);
		const andere: List<string> = new ArrayList<string>();
		for (const k of moeglich) {
			if (!JavaObject.equalsTranspiler(k, (kuerzel))) {
				andere.add(k);
			}
		}
		this.grund = "Variante, ebenso möglich: " + Abi30GostAbiturMarkierungsalgorithmus.verbinde(andere, ", ");
	}

	/**
	 * Gibt das Anzeigekürzel des Faches zurück. Fehlt dieses, so wird die ID des Faches verwendet.
	 *
	 * @param fach   das Fach
	 *
	 * @return das Anzeigekürzel bzw. die ID des Faches
	 */
	private static getAnzeigekuerzel(fach: GostFach): string {
		return (fach.kuerzelAnzeige === null) ? ("" + fach.id) : fach.kuerzelAnzeige;
	}

	/**
	 * Bestimmt die Anzeigekürzel der Fächer der übergebenen Belegungen.
	 *
	 * @param belegungen   die Fachbelegungen
	 *
	 * @return die Anzeigekürzel
	 */
	private getKuerzel(belegungen: List<AbiturFachbelegung>): List<string> {
		const result: List<string> = new ArrayList<string>();
		for (const belegung of belegungen) {
			const fach: GostFach | null = this.manager.faecher().get(belegung.fachID);
			if (fach !== null) {
				result.add(Abi30GostAbiturMarkierungsalgorithmus.getAnzeigekuerzel(fach));
			}
		}
		return result;
	}

	private markiereAbiturfaecher(): boolean {
		this.abi[0] = this.belegpruefungAbiturfaecher.getAbiturfach(GostAbiturFach.LK1);
		this.abi[1] = this.belegpruefungAbiturfaecher.getAbiturfach(GostAbiturFach.LK2);
		this.abi[2] = this.belegpruefungAbiturfaecher.getAbiturfach(GostAbiturFach.AB3);
		this.abi[3] = this.belegpruefungAbiturfaecher.getAbiturfach(GostAbiturFach.AB4);
		this.abi[4] = this.belegpruefungAbiturfaecher.getAbiturfach(GostAbiturFach.AB5);
		this.schritt("Abiturfächer (§ 26 (2): alle Kurse der Abiturfächer)");
		for (let i: number = 1; i <= 5; i++) {
			const belegung: AbiturFachbelegung | null = this.abi[i - 1];
			if (belegung === null) {
				this.log("Es wurde keine Belegung für das  " + i + ". Abiturfaches gefunden.");
				return false;
			}
			const fach: GostFach | null = this.getFach(belegung);
			if (fach === null) {
				return false;
			}
			if (JavaObject.equalsTranspiler("PX", (fach.kuerzel))) {
				if (i !== 5) {
					this.log("Ein Projektkurs kann nur als 5. Abiturfach gewählt werden, nicht als " + i + ". Abiturfach.");
					return false;
				}
				this.log("Ein Projektkurs wurde als 5. Abiturfach gewählt. Die Markierung erfolgt später.");
				return true;
			}
			if ((i === 5) && GostBesondereLernleistung.EXTERNE.is(this.manager.daten().besondereLernleistung)) {
				this.log("Im 5. Abiturfach " + fach.kuerzelAnzeige + " wird eine Besondere Lernleistung eingebracht. Die Pflicht zu vier Kursen entfällt (§ 26 (2) S. 3).");
				continue;
			}
			this.grund = i + ". Abiturfach" + ((i <= 2) ? " (LK)" : "");
			if (fach.istFremdsprache) {
				this.anzahlAbiFremdsprachen++;
			}
			if (fach.istFremdsprache && fach.istFremdSpracheNeuEinsetzend) {
				this.hatAbiFremspracheNeueinsetzend = true;
			}
			if (GostFachbereich.GESELLSCHAFTSWISSENSCHAFTLICH.hat(fach)) {
				this.anzahlAbiGesellschaftswissenschaft++;
			}
			const istKunst: boolean = this.manager.faecher().fachIstKunst(fach.id);
			const istMusik: boolean = this.manager.faecher().fachIstMusik(fach.id);
			if (istKunst || istMusik) {
				this.hatAbiKunstOderMusik = true;
			}
			if (!this.markiereBelegungDurchgaengig(belegung)) {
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
	private markiereDeutsch(): boolean {
		if (this.anzahlBelegungen.computeIfAbsent(GostFachbereich.DEUTSCH, { apply: (k: GostFachbereich | null) => 0 }) === 0) {
			this.schritt("Deutsch (§ 26 (3)): alle Kurse");
			this.grund = "Pflichtfach";
			const deutsch: AbiturFachbelegung | null = this.manager.getRelevanteFachbelegung(GostFachbereich.DEUTSCH);
			if (!this.markiereBelegungDurchgaengig(deutsch)) {
				return false;
			}
		} else {
			this.schritt("Deutsch (§ 26 (3)): bereits als Abiturfach erfüllt.");
		}
		return true;
	}

	/**
	 * Markiere alle Kurse des Faches Mathematik, sofern dieses noch nicht belegt wurde
	 *
	 * @return true, wenn die Mathematik-Fachbelegung sichergestellt ist
	 */
	private markiereMathematik(): boolean {
		if (this.anzahlBelegungen.computeIfAbsent(GostFachbereich.MATHEMATIK, { apply: (k: GostFachbereich | null) => 0 }) === 0) {
			this.schritt("Mathematik (§ 26 (3)): alle Kurse");
			this.grund = "Pflichtfach";
			const mathematik: AbiturFachbelegung | null = this.manager.getRelevanteFachbelegung(GostFachbereich.MATHEMATIK);
			if (!this.markiereBelegungDurchgaengig(mathematik)) {
				return false;
			}
		} else {
			this.schritt("Mathematik (§ 26 (3)): bereits als Abiturfach erfüllt.");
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
	private markiereErsteFremsprache(): List<Abi30GostAbiturMarkierungsalgorithmus> {
		const newStates: List<Abi30GostAbiturMarkierungsalgorithmus> = new ArrayList<Abi30GostAbiturMarkierungsalgorithmus>();
		if (this.anzahlAbiFremdsprachen >= 1) {
			this.schritt("Erste Fremdsprache (§ 26 (3)): bereits als Abiturfach erfüllt.");
			newStates.addAll((new Abi30GostAbiturMarkierungsalgorithmus(this)).markiereErsteKlassischeNaturwissenschaft());
			return newStates;
		}
		const fremdsprachen: List<AbiturFachbelegung> = new ArrayList<AbiturFachbelegung>();
		for (const tmpFremdsprache of this.manager.getRelevanteFachbelegungen(GostFachbereich.FREMDSPRACHE)) {
			if (this.manager.pruefeBelegung(tmpFremdsprache, ...GostHalbjahr.getQualifikationsphase())) {
				fremdsprachen.add(tmpFremdsprache);
			}
		}
		this.schritt("Erste Fremdsprache (§ 26 (3)): alle Kurse");
		if (fremdsprachen.isEmpty()) {
			this.verletzung("Keine Fremdsprache ist in allen vier Halbjahren einbringbar.");
			newStates.addAll((new Abi30GostAbiturMarkierungsalgorithmus(this)).markiereErsteKlassischeNaturwissenschaft());
			return newStates;
		}
		const moeglich: List<string> = this.getKuerzel(fremdsprachen);
		for (const fremdsprache of fremdsprachen) {
			const fach: GostFach | null = this.getFach(fremdsprache);
			if (fach === null) {
				continue;
			}
			const newState: Abi30GostAbiturMarkierungsalgorithmus = new Abi30GostAbiturMarkierungsalgorithmus(this);
			newState.waehle("Fremdsprache", Abi30GostAbiturMarkierungsalgorithmus.getAnzeigekuerzel(fach), moeglich);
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
	private markiereErsteKlassischeNaturwissenschaft(): List<Abi30GostAbiturMarkierungsalgorithmus> {
		const newStates: List<Abi30GostAbiturMarkierungsalgorithmus> = new ArrayList<Abi30GostAbiturMarkierungsalgorithmus>();
		const anzahlNW: number | null = this.anzahlBelegungen.computeIfAbsent(GostFachbereich.NATURWISSENSCHAFTLICH_KLASSISCH, { apply: (k: GostFachbereich | null) => 0 });
		if ((anzahlNW !== null) && (anzahlNW > 0)) {
			this.schritt("Klassische Naturwissenschaft (§ 26 (3)): bereits als Abiturfach erfüllt.");
			newStates.addAll((new Abi30GostAbiturMarkierungsalgorithmus(this)).markiereZweitesSchwerpunktfachQ2());
			return newStates;
		}
		const belegungen: List<AbiturFachbelegung> = new ArrayList<AbiturFachbelegung>();
		const bereitsGeprueft: JavaSet<string> = new HashSet<string>();
		for (const belegung of this.manager.getRelevanteFachbelegungen(GostFachbereich.NATURWISSENSCHAFTLICH_KLASSISCH)) {
			const fach: GostFach | null = this.getFach(belegung);
			if ((fach === null) || bereitsGeprueft.contains(fach.kuerzel)) {
				continue;
			}
			const tmpBelegung: List<AbiturFachbelegung> = new ArrayList<AbiturFachbelegung>();
			tmpBelegung.add(belegung);
			if (this.manager.pruefeBelegungExistiert(tmpBelegung, ...GostHalbjahr.getQualifikationsphase())) {
				belegungen.add(belegung);
			}
			bereitsGeprueft.add(fach.kuerzel);
		}
		this.schritt("Klassische Naturwissenschaft (§ 26 (3)): alle Kurse");
		if (belegungen.isEmpty()) {
			this.verletzung("Keine klassische Naturwissenschaft ist in allen vier Halbjahren einbringbar.");
			newStates.addAll((new Abi30GostAbiturMarkierungsalgorithmus(this)).markiereZweitesSchwerpunktfachQ2());
			return newStates;
		}
		const moeglich: List<string> = this.getKuerzel(belegungen);
		for (const belegung of belegungen) {
			const fach: GostFach | null = this.getFach(belegung);
			if (fach === null) {
				continue;
			}
			const newState: Abi30GostAbiturMarkierungsalgorithmus = new Abi30GostAbiturMarkierungsalgorithmus(this);
			newState.waehle("Naturwissenschaft", Abi30GostAbiturMarkierungsalgorithmus.getAnzeigekuerzel(fach), moeglich);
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
	private markiereZweitesSchwerpunktfachQ2(): List<Abi30GostAbiturMarkierungsalgorithmus> {
		const titel: string = "Zweites Schwerpunktfach bzw. neuntes Pflichtfach in der Q2 (§ 26 (6))";
		const newStates: List<Abi30GostAbiturMarkierungsalgorithmus> = new ArrayList<Abi30GostAbiturMarkierungsalgorithmus>();
		if (this.anzahlAbiFremdsprachen >= 2) {
			this.schritt(titel + ": bereits durch zwei Fremdsprachen im Abitur erfüllt.");
			newStates.addAll((new Abi30GostAbiturMarkierungsalgorithmus(this)).markiereKunstMusikOderErsatz());
			return newStates;
		}
		const anzahlNW: number | null = this.anzahlBelegungen.computeIfAbsent(GostFachbereich.NATURWISSENSCHAFTLICH, { apply: (k: GostFachbereich | null) => 0 });
		if ((anzahlNW !== null) && (anzahlNW >= 8)) {
			this.schritt(titel + ": bereits durch zwei markierte Naturwissenschaften erfüllt.");
			newStates.addAll((new Abi30GostAbiturMarkierungsalgorithmus(this)).markiereKunstMusikOderErsatz());
			return newStates;
		}
		const setBelegungenSprachenschwerpunkt: JavaSet<AbiturFachbelegung> = this.getSprachbelegungenFuerSchwerpunkt();
		const hatSchwerpunktFremdsprachen: boolean = 2 <= setBelegungenSprachenschwerpunkt.size();
		const hatSchwerpunktNaturwissenschaften: boolean = 2 <= this.manager.zaehleBelegungInHalbjahren(this.manager.getFachbelegungen(GostFachbereich.NATURWISSENSCHAFTLICH), GostHalbjahr.Q22);
		const belegungen: List<AbiturFachbelegung> = new ArrayList<AbiturFachbelegung>();
		if (hatSchwerpunktFremdsprachen) {
			for (const belegung of this.manager.getRelevanteFachbelegungen(GostFachbereich.FREMDSPRACHE)) {
				if (setBelegungenSprachenschwerpunkt.contains(belegung) && (!this.markiert.contains(belegung.fachID, GostHalbjahr.Q21.id) && !this.markiert.contains(belegung.fachID, GostHalbjahr.Q22.id))) {
					belegungen.add(belegung);
				}
			}
			for (const belegung of this.manager.getFachbelegungenBilingual()) {
				if (setBelegungenSprachenschwerpunkt.contains(belegung)) {
					belegungen.add(belegung);
				}
			}
		}
		if (hatSchwerpunktNaturwissenschaften) {
			for (const belegung of this.manager.getRelevanteFachbelegungen(GostFachbereich.NATURWISSENSCHAFTLICH)) {
				if (this.manager.pruefeBelegung(belegung, ...GostHalbjahr.getQualifikationsphase()) && (!this.markiert.contains(belegung.fachID, GostHalbjahr.Q21.id) && !this.markiert.contains(belegung.fachID, GostHalbjahr.Q22.id)) && !setBelegungenSprachenschwerpunkt.contains(belegung)) {
					belegungen.add(belegung);
				}
			}
		}
		this.schritt(titel);
		if (belegungen.isEmpty()) {
			this.verletzung("Kein Fach ist als zweites Schwerpunktfach bzw. neuntes Pflichtfach in der Q2 einbringbar.");
			newStates.addAll((new Abi30GostAbiturMarkierungsalgorithmus(this)).markiereKunstMusikOderErsatz());
			return newStates;
		}
		const moeglich: List<string> = this.getKuerzel(belegungen);
		for (const belegung of belegungen) {
			const fach: GostFach | null = this.getFach(belegung);
			if (fach === null) {
				continue;
			}
			const newState: Abi30GostAbiturMarkierungsalgorithmus = new Abi30GostAbiturMarkierungsalgorithmus(this);
			newState.waehle("Schwerpunktfach Q2", Abi30GostAbiturMarkierungsalgorithmus.getAnzeigekuerzel(fach), moeglich);
			const ok21: boolean = this.markiert.contains(belegung.fachID, GostHalbjahr.Q21.id) || newState.markiereHalbjahresbelegung(belegung, GostHalbjahr.Q21);
			const ok22: boolean = this.markiert.contains(belegung.fachID, GostHalbjahr.Q22.id) || newState.markiereHalbjahresbelegung(belegung, GostHalbjahr.Q22);
			if (!ok21 || !ok22) {
				newState.verletzung(JavaString.format("%s ist in der Q2 nicht vollständig einbringbar.", fach.kuerzelAnzeige));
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
	private markiereKunstMusikOderErsatz(): List<Abi30GostAbiturMarkierungsalgorithmus> {
		const newStates: List<Abi30GostAbiturMarkierungsalgorithmus> = new ArrayList<Abi30GostAbiturMarkierungsalgorithmus>();
		if (this.hatAbiKunstOderMusik) {
			this.schritt("Kunst, Musik oder Literatur (§ 26 (3)): bereits als Abiturfach erfüllt.");
			const newState: Abi30GostAbiturMarkierungsalgorithmus = new Abi30GostAbiturMarkierungsalgorithmus(this);
			if (!newState.markiereGeschichteBzwSozialwissenschaften(GostFachbereich.GESCHICHTE)) {
				return newStates;
			}
			if (!newState.markiereGeschichteBzwSozialwissenschaften(GostFachbereich.SOZIALWISSENSCHAFTEN)) {
				return newStates;
			}
			newStates.addAll(newState.markiereEinsprachlerNeuEinsetzendeFremdsprache());
			return newStates;
		}
		const belegungen: List<AbiturFachbelegung> = new ArrayList<AbiturFachbelegung>();
		for (const belegung of this.manager.getRelevanteFachbelegungen(GostFachbereich.KUNST_MUSIK_LITERATUR)) {
			if (this.manager.zaehleHalbjahresbelegungen(belegung, ...GostHalbjahr.getQualifikationsphase()) >= 2) {
				belegungen.add(belegung);
			}
		}
		this.schritt("Kunst, Musik oder Literatur (§ 26 (3)): zwei Kurse");
		if (belegungen.isEmpty()) {
			this.verletzung("Kunst, Musik oder Literatur ist nicht in zwei Halbjahren einbringbar.");
			const newState: Abi30GostAbiturMarkierungsalgorithmus = new Abi30GostAbiturMarkierungsalgorithmus(this);
			if (newState.markiereGeschichteBzwSozialwissenschaften(GostFachbereich.GESCHICHTE) && newState.markiereGeschichteBzwSozialwissenschaften(GostFachbereich.SOZIALWISSENSCHAFTEN)) {
				newStates.addAll(newState.markiereEinsprachlerNeuEinsetzendeFremdsprache());
			}
			return newStates;
		}
		const moeglich: List<string> = this.getKuerzel(belegungen);
		for (const belegung of belegungen) {
			const fach: GostFach | null = this.getFach(belegung);
			if (fach === null) {
				continue;
			}
			const hj: Array<GostHalbjahr | null> = this.getZweiBesteBelegungen(belegung);
			if ((hj[0] === null) || (hj[1] === null)) {
				this.log(JavaString.format("%s: Es sind nicht zwei Kurse einbringbar.", fach.kuerzelAnzeige));
			} else {
				const newState: Abi30GostAbiturMarkierungsalgorithmus = new Abi30GostAbiturMarkierungsalgorithmus(this);
				newState.waehle("Kunst, Musik oder Literatur", Abi30GostAbiturMarkierungsalgorithmus.getAnzeigekuerzel(fach), moeglich);
				if (newState.markiereReferenzfachQ1(belegung)) {
					hj[0] = GostHalbjahr.Q11;
					hj[1] = GostHalbjahr.Q12;
				}
				if ((newState.markiereHalbjahresbelegung(belegung, hj[0])) && (newState.markiereHalbjahresbelegung(belegung, hj[1]))) {
					if (Fach.getBySchluesselOrDefault(fach.kuerzel) as unknown === Fach.LI as unknown) {
						newState.restErlaubtKUMUErsatz = 0;
					}
					if (newState.markiereGeschichteBzwSozialwissenschaften(GostFachbereich.GESCHICHTE) && newState.markiereGeschichteBzwSozialwissenschaften(GostFachbereich.SOZIALWISSENSCHAFTEN)) {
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
	private markiereGeschichteBzwSozialwissenschaften(fb: GostFachbereich): boolean {
		const strFB: string = (fb as unknown === GostFachbereich.GESCHICHTE as unknown) ? "Geschichte" : "Sozialwissenschaften";
		const anzahlGE: number | null = this.anzahlBelegungen.get(fb);
		if ((anzahlGE !== null) && (anzahlGE > 0)) {
			this.schritt(strFB + " (§ 26 (3)): bereits als Abiturfach erfüllt.");
			return true;
		}
		this.schritt(strFB + " (§ 26 (3)): zwei Kurse, auch als Zusatzkurs");
		return this.markiereZweiBeste(this.manager.getRelevanteFachbelegungen(fb));
	}

	/**
	 * Markierungsbaum - Ebene 5:
	 * Markiere bei Einsprachlern die beiden Halbjahre in der Q2 einer neu einsetzenden Fremdsprache, falls
	 * diese Bedingungen nicht bereits zuvor erfüllt wurde.
	 * Führe für diese Knoten dabei jeweils die Berechnung aus der 6. Ebene aus.
	 *
	 * @return die resultierenden möglichen Zustände
	 */
	private markiereEinsprachlerNeuEinsetzendeFremdsprache(): List<Abi30GostAbiturMarkierungsalgorithmus> {
		const titel: string = "Neu einsetzende Fremdsprache in der Q2 bei nur einer Fremdsprache in der Sek I (§ 26 (4))";
		const newStates: List<Abi30GostAbiturMarkierungsalgorithmus> = new ArrayList<Abi30GostAbiturMarkierungsalgorithmus>();
		const istEinsprachler: boolean = (SprachendatenUtils.getZweiteSpracheInSekI(this.manager.getSprachendaten()) === null);
		const belegungen: List<AbiturFachbelegung> = new ArrayList<AbiturFachbelegung>();
		let hatEinsprachlerBereitsNeueinsetzendeFremdsprache: boolean = false;
		if (istEinsprachler) {
			for (const belegung of this.manager.getRelevanteFachbelegungen(GostFachbereich.FREMDSPRACHE)) {
				if (belegung.istFSNeu && this.manager.pruefeBelegung(belegung, ...GostHalbjahr.getQualifikationsphase())) {
					belegungen.add(belegung);
					if ((this.markiert.getOrNull(belegung.fachID, GostHalbjahr.Q21.id) !== null) && (this.markiert.getOrNull(belegung.fachID, GostHalbjahr.Q22.id) !== null)) {
						hatEinsprachlerBereitsNeueinsetzendeFremdsprache = true;
					}
				}
			}
		}
		if (!istEinsprachler) {
			this.schritt(titel + ": entfällt, in der Sek I wurden mindestens zwei Fremdsprachen belegt.");
		} else
			if (hatEinsprachlerBereitsNeueinsetzendeFremdsprache) {
				this.schritt(titel + ": bereits erfüllt.");
			} else {
				this.schritt(titel);
			}
		if (!istEinsprachler || hatEinsprachlerBereitsNeueinsetzendeFremdsprache) {
			const newState: Abi30GostAbiturMarkierungsalgorithmus = new Abi30GostAbiturMarkierungsalgorithmus(this);
			newStates.addAll(newState.markiereReligionOderPhilosophieUndEineGesellschaftswissenschaft());
			return newStates;
		}
		if (belegungen.isEmpty()) {
			this.verletzung("Keine neu einsetzende Fremdsprache ist in der Q2 einbringbar.");
			newStates.addAll((new Abi30GostAbiturMarkierungsalgorithmus(this)).markiereReligionOderPhilosophieUndEineGesellschaftswissenschaft());
			return newStates;
		}
		const moeglich: List<string> = this.getKuerzel(belegungen);
		for (const belegung of belegungen) {
			const fach: GostFach | null = this.getFach(belegung);
			if (fach === null) {
				continue;
			}
			const newState: Abi30GostAbiturMarkierungsalgorithmus = new Abi30GostAbiturMarkierungsalgorithmus(this);
			newState.waehle("Neu einsetzende Fremdsprache", Abi30GostAbiturMarkierungsalgorithmus.getAnzeigekuerzel(fach), moeglich);
			const ok21: boolean = newState.markiereHalbjahresbelegung(belegung, GostHalbjahr.Q21);
			const ok22: boolean = newState.markiereHalbjahresbelegung(belegung, GostHalbjahr.Q22);
			if (!ok21 || !ok22) {
				newState.verletzung(JavaString.format("%s ist in der Q2 nicht vollständig einbringbar.", fach.kuerzelAnzeige));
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
	private markiereReligionOderPhilosophieUndEineGesellschaftswissenschaft(): List<Abi30GostAbiturMarkierungsalgorithmus> {
		this.schritt("Religionslehre oder Ersatzfach (§ 26 (3), § 8 (4)): zwei Kurse");
		const newStates: List<Abi30GostAbiturMarkierungsalgorithmus> = new ArrayList<Abi30GostAbiturMarkierungsalgorithmus>();
		const anzahlRE: number | null = this.anzahlBelegungen.get(GostFachbereich.RELIGION);
		const hatAbiRE: boolean = (anzahlRE !== null) && (anzahlRE > 0);
		if (hatAbiRE) {
			this.log("Religionslehre ist bereits als Abiturfach markiert.");
			newStates.addAll(this.markiereGesellschaftswissenschaftUndGgfErsatzfachFuerReligion(true));
			return newStates;
		}
		const belegungenRE: List<AbiturFachbelegung> = this.manager.getRelevanteFachbelegungen(GostFachbereich.RELIGION);
		if (this.manager.zaehleBelegungInHalbjahren(belegungenRE, ...GostHalbjahr.getQualifikationsphase()) >= 2) {
			this.grund = "Religionslehre ist belegt";
			if (!this.markiereZweiBeste(belegungenRE)) {
				return newStates;
			}
			newStates.addAll(this.markiereGesellschaftswissenschaftUndGgfErsatzfachFuerReligion(true));
			return newStates;
		}
		this.log("Religionslehre ist in weniger als zwei Halbjahren belegt. Das Ersatzfach wird nach der durchgehenden Gesellschaftswissenschaft bestimmt.");
		newStates.addAll(this.markiereGesellschaftswissenschaftUndGgfErsatzfachFuerReligion(false));
		return newStates;
	}

	private markiereGesellschaftswissenschaftUndGgfErsatzfachFuerReligion(hatReBelegungErfuellt: boolean): List<Abi30GostAbiturMarkierungsalgorithmus> {
		const newStates: List<Abi30GostAbiturMarkierungsalgorithmus> = new ArrayList<Abi30GostAbiturMarkierungsalgorithmus>();
		if (this.anzahlAbiGesellschaftswissenschaft > 0) {
			const newState: Abi30GostAbiturMarkierungsalgorithmus = new Abi30GostAbiturMarkierungsalgorithmus(this);
			if (!hatReBelegungErfuellt) {
				newState.markiereReligionOderErsatzAusGesellschaftswissenschaften();
			}
			newStates.addAll(newState.markiereProjektkurs());
			return newStates;
		}
		const belegungen: List<AbiturFachbelegung> = new ArrayList<AbiturFachbelegung>();
		const bereitsGeprueft: JavaSet<string> = new HashSet<string>();
		for (const belegung of this.manager.getRelevanteFachbelegungen(GostFachbereich.GESELLSCHAFTSWISSENSCHAFTLICH)) {
			const fach: GostFach | null = this.getFach(belegung);
			if (fach === null) {
				continue;
			}
			if (bereitsGeprueft.contains(fach.kuerzel)) {
				continue;
			}
			const tmpBelegung: List<AbiturFachbelegung> = new ArrayList<AbiturFachbelegung>();
			tmpBelegung.add(belegung);
			if (this.manager.pruefeBelegungExistiert(tmpBelegung, ...GostHalbjahr.getQualifikationsphase())) {
				belegungen.add(belegung);
			}
			bereitsGeprueft.add(fach.kuerzel);
		}
		this.schritt("Durchgehende Gesellschaftswissenschaft (§ 26 (3)): alle Kurse");
		if (belegungen.isEmpty()) {
			this.verletzung("Keine Gesellschaftswissenschaft ist in allen vier Halbjahren einbringbar.");
			const newState: Abi30GostAbiturMarkierungsalgorithmus = new Abi30GostAbiturMarkierungsalgorithmus(this);
			if (!hatReBelegungErfuellt) {
				newState.markiereReligionOderErsatzAusGesellschaftswissenschaften();
			}
			newStates.addAll(newState.markiereProjektkurs());
			return newStates;
		}
		const moeglich: List<string> = this.getKuerzel(belegungen);
		for (const belegung of belegungen) {
			const fach: GostFach | null = this.getFach(belegung);
			if (fach === null) {
				continue;
			}
			const newState: Abi30GostAbiturMarkierungsalgorithmus = new Abi30GostAbiturMarkierungsalgorithmus(this);
			newState.waehle("Gesellschaftswissenschaft", Abi30GostAbiturMarkierungsalgorithmus.getAnzeigekuerzel(fach), moeglich);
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
	private istAndereGesellschaftswissenschaftDurchgaengigMarkiert(): boolean {
		for (const belegung of this.manager.getRelevanteFachbelegungen(GostFachbereich.GESELLSCHAFTSWISSENSCHAFTLICH)) {
			const fach: GostFach | null = this.getFach(belegung);
			if ((fach === null) || GostFachbereich.PHILOSOPHIE.hat(fach)) {
				continue;
			}
			let durchgaengig: boolean = true;
			for (const hj of GostHalbjahr.getQualifikationsphase()) {
				if (!this.markiert.contains(belegung.fachID, hj.id)) {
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
	private waehleErsatzfach(belegungen: List<AbiturFachbelegung>, halbjahre: List<GostHalbjahr>, erlaubeMarkierte: boolean): AbiturFachbelegung | null {
		let beste: AbiturFachbelegung | null = null;
		let besteSumme: number = -1;
		for (const belegung of belegungen) {
			let summe: number = 0;
			for (const hj of halbjahre) {
				const istMarkiert: boolean = this.markiert.contains(belegung.fachID, hj.id);
				const np: number = this.getNotenpunkte(belegung, hj);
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
	private markiereReligionOderErsatzAusGesellschaftswissenschaften(): boolean {
		const belegungenRE: List<AbiturFachbelegung> = this.manager.getRelevanteFachbelegungen(GostFachbereich.RELIGION);
		const halbjahreErsatz: List<GostHalbjahr> = new ArrayList<GostHalbjahr>();
		for (const hj of GostHalbjahr.getHalbjahreFromJahrgang("Q1")) {
			let religion: AbiturFachbelegung | null = null;
			for (const belegung of belegungenRE) {
				if (this.manager.pruefeBelegung(belegung, hj)) {
					religion = belegung;
				}
			}
			if (religion === null) {
				halbjahreErsatz.add(hj);
				continue;
			}
			this.grund = "Religionslehre ist belegt";
			if (!this.markiereHalbjahresbelegung(religion, hj)) {
				this.verletzung(JavaString.format("Religionslehre ist in der %s nicht einbringbar.", hj.kuerzel));
				return false;
			}
		}
		if (halbjahreErsatz.isEmpty()) {
			return true;
		}
		this.grund = "Ersatz für Religionslehre";
		const istPLMoeglich: boolean = this.istAndereGesellschaftswissenschaftDurchgaengigMarkiert();
		for (const belegung of this.manager.getRelevanteFachbelegungen(GostFachbereich.GESELLSCHAFTSWISSENSCHAFTLICH)) {
			const fach: GostFach | null = this.getFach(belegung);
			if ((fach === null) || (GostFachbereich.PHILOSOPHIE.hat(fach) && !istPLMoeglich)) {
				continue;
			}
			if (!this.markiert.contains(belegung.fachID, GostHalbjahr.Q11.id) && !this.markiert.contains(belegung.fachID, GostHalbjahr.Q12.id) && this.markiereReferenzfachQ1(belegung)) {
				return true;
			}
		}
		const belegungenPL: List<AbiturFachbelegung> = this.manager.getRelevanteFachbelegungen(GostFachbereich.PHILOSOPHIE);
		if (istPLMoeglich) {
			const philosophie: AbiturFachbelegung | null = this.waehleErsatzfach(belegungenPL, halbjahreErsatz, true);
			if (philosophie !== null) {
				return this.markiereErsatzfach(philosophie, halbjahreErsatz);
			}
		}
		const belegungenGW: List<AbiturFachbelegung> = this.manager.getRelevanteFachbelegungen(GostFachbereich.GESCHICHTE, GostFachbereich.SOZIALWISSENSCHAFTEN, GostFachbereich.GESELLSCHAFTSWISSENSCHAFTLICH_SONSTIGE);
		const ersatz: AbiturFachbelegung | null = this.waehleErsatzfach(belegungenGW, halbjahreErsatz, false);
		const kostenErsatz: Array<number> | null = (ersatz === null) ? null : this.getKostenUnmarkiert(ersatz, halbjahreErsatz);
		const qPhase: List<GostHalbjahr> = new ArrayList<GostHalbjahr>();
		for (const hj of GostHalbjahr.getQualifikationsphase()) {
			qPhase.add(hj);
		}
		let durchgaengig: AbiturFachbelegung | null = null;
		let kostenDurchgaengig: Array<number> | null = null;
		const philosophie: AbiturFachbelegung | null = this.waehleErsatzfach(belegungenPL, halbjahreErsatz, true);
		const kostenPL: Array<number> | null = (philosophie === null) ? null : this.getKostenUnmarkiert(philosophie, halbjahreErsatz);
		if (kostenPL !== null) {
			for (const belegung of belegungenGW) {
				const kosten: Array<number> | null = this.getKostenUnmarkiert(belegung, qPhase);
				if (kosten === null) {
					continue;
				}
				kosten[0] += kostenPL[0];
				kosten[1] += kostenPL[1];
				if ((kostenDurchgaengig === null) || (kosten[0] < kostenDurchgaengig[0]) || ((kosten[0] === kostenDurchgaengig[0]) && (kosten[1] > kostenDurchgaengig[1]))) {
					durchgaengig = belegung;
					kostenDurchgaengig = kosten;
				}
			}
		}
		if ((durchgaengig !== null) && (philosophie !== null) && (kostenDurchgaengig !== null) && ((kostenErsatz === null) || (kostenDurchgaengig[0] < kostenErsatz[0]) || ((kostenDurchgaengig[0] === kostenErsatz[0]) && (kostenDurchgaengig[1] > kostenErsatz[1])))) {
			const fach: GostFach | null = this.getFach(durchgaengig);
			this.log(JavaString.format("%s wird vollständig eingebracht, damit Philosophie Ersatzfach sein kann (§ 8 (4) S. 2).", (fach === null) ? "" : fach.kuerzelAnzeige));
			this.grund = "durchgehende Gesellschaftswissenschaft";
			if (!this.markiereErsatzfach(durchgaengig, qPhase)) {
				return false;
			}
			this.grund = "Ersatz für Religionslehre";
			return this.markiereErsatzfach(philosophie, halbjahreErsatz);
		}
		this.log(!belegungenPL.isEmpty(), "Philosophie ist die einzige durchgehend markierte Gesellschaftswissenschaft und kann daher nicht zugleich Ersatzfach sein (§ 8 (4) S. 2).");
		if (ersatz === null) {
			this.verletzung("Kein Ersatzfach für Religionslehre ist in den Halbjahren ohne Religionslehre einbringbar.");
			return false;
		}
		return this.markiereErsatzfach(ersatz, halbjahreErsatz);
	}

	/**
	 * Bestimmt die Anzahl und die Punktsumme der noch nicht markierten Kurse einer Fachbelegung in den übergebenen Halbjahren.
	 *
	 * @param belegung    die Fachbelegung
	 * @param halbjahre   die Halbjahre
	 *
	 * @return die Anzahl und die Punktsumme oder null, falls die Fachbelegung nicht in allen Halbjahren mit einer Note belegt ist
	 */
	private getKostenUnmarkiert(belegung: AbiturFachbelegung, halbjahre: List<GostHalbjahr>): Array<number> | null {
		const kosten: Array<number> | null = [0, 0];
		for (const hj of halbjahre) {
			const np: number = this.getNotenpunkte(belegung, hj);
			if (np < 0) {
				return null;
			}
			if (!this.markiert.contains(belegung.fachID, hj.id)) {
				kosten[0]++;
				kosten[1] += np;
			}
		}
		return kosten;
	}

	private markiereErsatzfach(belegung: AbiturFachbelegung, halbjahre: List<GostHalbjahr>): boolean {
		for (const hj of halbjahre) {
			if (!this.markiereHalbjahresbelegung(belegung, hj)) {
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
	private markiereProjektkurs(): List<Abi30GostAbiturMarkierungsalgorithmus> {
		this.schritt("Projektkurs (§ 26 (3)): beide Kurse");
		const newStates: List<Abi30GostAbiturMarkierungsalgorithmus> = new ArrayList<Abi30GostAbiturMarkierungsalgorithmus>();
		const projektkurs: AbiturFachbelegung | null = this.belegpruefungProjektkurse.getProjektkurs();
		if (projektkurs === null) {
			this.verletzung("Es wurde kein Projektkurs in der Q2 belegt.");
			const newState: Abi30GostAbiturMarkierungsalgorithmus = new Abi30GostAbiturMarkierungsalgorithmus(this);
			if (newState.markiereWeitereKurse()) {
				newStates.add(newState);
			}
			return newStates;
		}
		const fach: GostFach | null = this.getFach(projektkurs);
		if (fach === null) {
			this.abbruch("Es konnte kein Fach für die Projektkurs-Fachbelegung bestimmt werden.");
			return newStates;
		}
		this.log(this.manager.istProjektKursBesondereLernleistung(), JavaString.format("Der Projektkurs %s wird für eine besondere Lernleistung verwendet.", fach.kuerzelAnzeige));
		if (projektkurs.abiturFach === null) {
			const newState: Abi30GostAbiturMarkierungsalgorithmus = new Abi30GostAbiturMarkierungsalgorithmus(this);
			newState.grund = "kein Abiturfach, Referenzfach nicht einbringungspflichtig";
			newState.markiereProjektkursQ2(projektkurs, fach);
			if (newState.markiereWeitereKurse()) {
				newStates.add(newState);
			}
			return newStates;
		}
		const referenzfachBelegungen: List<AbiturFachbelegung> = new ArrayList<AbiturFachbelegung>();
		const gewaehltesReferenzfach: AbiturFachbelegung | null = this.getReferenzfachAbitur();
		if (gewaehltesReferenzfach !== null) {
			referenzfachBelegungen.add(gewaehltesReferenzfach);
		}
		if (referenzfachBelegungen.isEmpty() && (fach.projektKursLeitfach1ID !== null)) {
			const fb1: AbiturFachbelegung | null = this.manager.getFachbelegungByID(fach.projektKursLeitfach1ID);
			if (fb1 !== null) {
				referenzfachBelegungen.add(fb1);
			}
		}
		if ((gewaehltesReferenzfach === null) && (fach.projektKursLeitfach2ID !== null)) {
			const fb2: AbiturFachbelegung | null = this.manager.getFachbelegungByID(fach.projektKursLeitfach2ID);
			if (fb2 !== null) {
				referenzfachBelegungen.add(fb2);
			}
		}
		for (const referenzfachBelegung of referenzfachBelegungen) {
			const referenzfach: GostFach | null = this.getFach(referenzfachBelegung);
			if (referenzfach === null) {
				this.log("Es konnte kein Fach für die Belegung des Referenzfaches bestimmt werden.");
				continue;
			}
			if ((projektkurs.abiturFach !== null) && (referenzfachBelegung.abiturFach !== null)) {
				this.log(JavaString.format("Das Fach %s wurde als Abiturfach belegt und ist daher nicht als Referenzfach für einen Projektkurs im Abiturbereich zulässig.", referenzfach.kuerzelAnzeige));
				continue;
			}
			if (!this.manager.pruefeBelegung(referenzfachBelegung, GostHalbjahr.EF1, GostHalbjahr.EF2, GostHalbjahr.Q11, GostHalbjahr.Q12)) {
				this.log(JavaString.format("Das Fach %s wurde nicht von EF.1 bis Q1.2 belegt und ist daher nicht als Referenzfach für einen Projektkurs zulässig.", referenzfach.kuerzelAnzeige));
				continue;
			}
			if (!this.manager.pruefeBelegungMitSchriftlichkeit(referenzfachBelegung, GostSchriftlichkeit.SCHRIFTLICH, GostHalbjahr.Q11, GostHalbjahr.Q12)) {
				this.log(JavaString.format("Das Fach %s wurde in der Q1 nicht schriftlich belegt und ist daher nicht als Referenzfach für einen Projektkurs zulässig.", referenzfach.kuerzelAnzeige));
				continue;
			}
			const newState: Abi30GostAbiturMarkierungsalgorithmus = new Abi30GostAbiturMarkierungsalgorithmus(this);
			if (referenzfachBelegungen.size() > 1) {
				newState.wahlen.add("Referenzfach: " + referenzfach.kuerzelAnzeige);
			}
			newState.grund = "5. Abiturfach";
			newState.markiereProjektkursQ2(projektkurs, fach);
			newState.grund = "Referenzfach des Projektkurses (§ 26 (2))";
			const ok11: boolean = (newState.markiert.getOrNull(referenzfach.id, GostHalbjahr.Q11.id) !== null) || newState.markiereHalbjahresbelegung(referenzfachBelegung, GostHalbjahr.Q11);
			const ok12: boolean = (newState.markiert.getOrNull(referenzfach.id, GostHalbjahr.Q12.id) !== null) || newState.markiereHalbjahresbelegung(referenzfachBelegung, GostHalbjahr.Q12);
			if (!ok11 || !ok12) {
				newState.verletzung(JavaString.format("Das Referenzfach %s ist in der Q1 nicht vollständig einbringbar.", referenzfach.kuerzelAnzeige));
			}
			if (newState.markiereWeitereKurse()) {
				newStates.add(newState);
			}
		}
		if (newStates.isEmpty()) {
			const newState: Abi30GostAbiturMarkierungsalgorithmus = new Abi30GostAbiturMarkierungsalgorithmus(this);
			newState.verletzung(JavaString.format("Es gibt kein zulässiges Referenzfach für den Projektkurs %s als 5. Abiturfach.", fach.kuerzelAnzeige));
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
	private markiereProjektkursQ2(projektkurs: AbiturFachbelegung, fach: GostFach): void {
		const ok21: boolean = this.markiereHalbjahresbelegung(projektkurs, GostHalbjahr.Q21);
		const ok22: boolean = this.markiereHalbjahresbelegung(projektkurs, GostHalbjahr.Q22);
		if (!ok21 || !ok22) {
			this.verletzung(JavaString.format("Der Projektkurs %s ist nicht vollständig einbringbar.", fach.kuerzelAnzeige));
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
	private markiereWeitereKurse(): boolean {
		const frei: number = Math.max(0, 28 - (this.summeKurse - this.anzahlLK));
		this.schritt("Weitere Kurse bis 36 (beste Noten): " + frei + ((frei === 1) ? " Platz" : " Plätze") + " frei");
		const auswahlliste: List<GostAbiturMarkierungsalgorithmusBelegung> = new ArrayList<GostAbiturMarkierungsalgorithmusBelegung>();
		for (const belegung of this.manager.daten().fachbelegungen) {
			const fach: GostFach | null = this.getFach(belegung);
			if ((fach === null) || JavaObject.equalsTranspiler("PX", (fach.kuerzel)) || JavaObject.equalsTranspiler("VX", (fach.kuerzel))) {
				continue;
			}
			const f: Fach = Fach.getBySchluesselOrDefault(fach.kuerzel);
			if ((f as unknown === Fach.IN as unknown) || (f as unknown === Fach.VO as unknown)) {
				continue;
			}
			for (const hj of GostHalbjahr.getQualifikationsphase()) {
				if (this.markiert.contains(belegung.fachID, hj.id) || !this.manager.pruefeBelegung(belegung, hj)) {
					continue;
				}
				const belHj: AbiturFachbelegungHalbjahr | null = belegung.belegungen[hj.id];
				if (belHj === null) {
					continue;
				}
				const note: Note | null = (belHj.notenkuerzel === null) ? null : Note.fromKuerzel(belHj.notenkuerzel);
				if ((note === null) || !note.istNote(this.manager.getSchuljahr())) {
					continue;
				}
				const nke: NoteKatalogEintrag | null = note.daten(this.manager.getSchuljahr());
				if ((nke === null) || (nke.notenpunkte === null)) {
					continue;
				}
				auswahlliste.add(new GostAbiturMarkierungsalgorithmusBelegung(belegung, belHj, nke.notenpunkte));
			}
		}
		auswahlliste.sort(this.comparatorBelegungen);
		let letzteNotenpunkte: number = -1;
		while (((this.summeKurse - this.anzahlLK) < 28) && !auswahlliste.isEmpty()) {
			const eintrag: GostAbiturMarkierungsalgorithmusBelegung = auswahlliste.removeFirst();
			const fach: GostFach | null = this.getFach(eintrag.belegung);
			if (fach === null) {
				continue;
			}
			const f: Fach = Fach.getBySchluesselOrDefault(fach.kuerzel);
			if ((f as unknown === Fach.LI as unknown) && (this.restErlaubtKUMUErsatz === 0)) {
				continue;
			}
			if (!this.markiereHalbjahresbelegung(eintrag.belegung, eintrag.halbjahr)) {
				this.abbruch("Markierung unerwartet fehlgeschlagen, breche Algorithmus ab.");
				return false;
			}
			letzteNotenpunkte = eintrag.notenpunkte;
			if (f as unknown === Fach.LI as unknown) {
				this.restErlaubtKUMUErsatz--;
			}
		}
		if (letzteNotenpunkte >= 0) {
			const gleichwertig: List<string> = new ArrayList<string>();
			for (const eintrag of auswahlliste) {
				const fach: GostFach | null = this.manager.faecher().get(eintrag.belegung.fachID);
				if ((eintrag.notenpunkte === letzteNotenpunkte) && (fach !== null) && !gleichwertig.contains(fach.kuerzelAnzeige) && !((Fach.getBySchluesselOrDefault(fach.kuerzel) as unknown === Fach.LI as unknown) && (this.restErlaubtKUMUErsatz === 0))) {
					gleichwertig.add(fach.kuerzelAnzeige);
				}
			}
			this.log(!gleichwertig.isEmpty(), JavaString.format("Gleichstand: Weitere Kurse mit %d Punkten (%s) wären gleichwertig; gewählt nach der Reihenfolge der Fächer.", letzteNotenpunkte, Abi30GostAbiturMarkierungsalgorithmus.verbinde(gleichwertig, ", ")));
		}
		const defizite: number = this.defiziteLK + this.defiziteGK;
		this.summeNormiert = Math.round((40.0 * this.summeNotenpunkte) / 44.0) as number;
		this.hatZulassung = this.nichtBelegt.isEmpty() && this.verletzungen.isEmpty() && (this.summeKurse === 36) && (defizite <= 7) && (this.defiziteLK <= 3) && (this.summeNormiert >= 200);
		this.abgeschlossen = true;
		this.schreibeZeilen();
		return true;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.gost.Abi30GostAbiturMarkierungsalgorithmus';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.abschluss.gost.Abi30GostAbiturMarkierungsalgorithmus'].includes(name);
	}

	public static readonly class = new Class<Abi30GostAbiturMarkierungsalgorithmus>('de.svws_nrw.core.abschluss.gost.Abi30GostAbiturMarkierungsalgorithmus');

}

export function cast_de_svws_nrw_core_abschluss_gost_Abi30GostAbiturMarkierungsalgorithmus(obj: unknown): Abi30GostAbiturMarkierungsalgorithmus {
	return obj as Abi30GostAbiturMarkierungsalgorithmus;
}
