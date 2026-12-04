import { JavaObject } from '../../../java/lang/JavaObject';
import { StringBuilder } from '../../../java/lang/StringBuilder';
import { GostFachUtils } from '../../../core/utils/gost/GostFachUtils';
import { GostBesondereLernleistung } from '../../../core/types/gost/GostBesondereLernleistung';
import { ArrayList } from '../../../java/util/ArrayList';
import { AbiturFachbelegungHalbjahr } from '../../../core/data/gost/AbiturFachbelegungHalbjahr';
import { AbiturdatenManager } from '../../../core/abschluss/gost/AbiturdatenManager';
import { DeveloperNotificationException } from '../../../core/exceptions/DeveloperNotificationException';
import { JavaString } from '../../../java/lang/JavaString';
import { GostKursart } from '../../../core/types/gost/GostKursart';
import { Abi30BelegpruefungAbiFaecher } from '../../../core/abschluss/gost/belegpruefung/abi2030/Abi30BelegpruefungAbiFaecher';
import { GostFachbereich } from '../../../core/types/gost/GostFachbereich';
import { GostAbiturMarkierungspruefungErgebnis } from '../../../core/abschluss/gost/GostAbiturMarkierungspruefungErgebnis';
import { GostHalbjahr } from '../../../core/types/gost/GostHalbjahr';
import { GostSchriftlichkeit } from '../../../core/types/gost/GostSchriftlichkeit';
import type { List } from '../../../java/util/List';
import { GostFach } from '../../../core/data/gost/GostFach';
import { Abi30BelegpruefungProjektkurse } from '../../../core/abschluss/gost/belegpruefung/abi2030/Abi30BelegpruefungProjektkurse';
import { GostAbiturFach } from '../../../core/types/gost/GostAbiturFach';
import { AbiturFachbelegung } from '../../../core/data/gost/AbiturFachbelegung';
import { GostBelegpruefung } from '../../../core/abschluss/gost/GostBelegpruefung';
import { SprachendatenUtils } from '../../../core/utils/schueler/SprachendatenUtils';
import { GostAbiturMarkierungsalgorithmusErgebnis } from '../../../core/abschluss/gost/GostAbiturMarkierungsalgorithmusErgebnis';
import { Class } from '../../../java/lang/Class';

export class Abi30GostAbiturMarkierungspruefung extends JavaObject {

	/**
	 * Das Ergebnis der Prüfung
	 */
	private readonly ergebnis: GostAbiturMarkierungspruefungErgebnis = new GostAbiturMarkierungspruefungErgebnis();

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
	 * Die Belegungen der vier Abiturfächer
	 */
	readonly abi: Array<AbiturFachbelegung | null> = Array(5).fill(null);

	/**
	 * Die Belegung einer (ersten) vollständig markierten Fremdsprache (keine Bili-Sachfach!)
	 */
	fremdsprache: AbiturFachbelegung | null = null;

	/**
	 * Gibt an, ob eine weitere Fremdsprache neben der ersten gefunden wurde (Bili-Sachfach ist möglich)
	 */
	hatWeitereFremdsprache: boolean = false;

	/**
	 * Die Belegung einer vollständig markierten klassischen Naturwissenschaft
	 */
	naturwissenschaft: AbiturFachbelegung | null = null;

	/**
	 * Gibt an, ob eine weitere Naturwissenschaft neben der ersten gefunden wurde
	 */
	hatWeitereNaturwissenschaft: boolean = false;


	/**
	 * Erstellt eine neue Instanz des Markierungsalgorithmus unter Verwendung des übergebenen Abiturdaten-Manager und den zuvor
	 * durchgeführten Belegprüfungen.
	 *
	 * @param manager            der Abiturdaten-Manager
	 * @param belegpruefungen    die durchgeführten Belegprüfungen
	 */
	private constructor(manager: AbiturdatenManager, belegpruefungen: List<GostBelegpruefung>) {
		super();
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
		this.abi[0] = this.belegpruefungAbiturfaecher.getAbiturfach(GostAbiturFach.LK1);
		this.abi[1] = this.belegpruefungAbiturfaecher.getAbiturfach(GostAbiturFach.LK2);
		this.abi[2] = this.belegpruefungAbiturfaecher.getAbiturfach(GostAbiturFach.AB3);
		this.abi[3] = this.belegpruefungAbiturfaecher.getAbiturfach(GostAbiturFach.AB4);
		this.abi[4] = this.belegpruefungAbiturfaecher.getAbiturfach(GostAbiturFach.AB5);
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
	public static pruefe(manager: AbiturdatenManager, belegpruefungen: List<GostBelegpruefung>): GostAbiturMarkierungspruefungErgebnis {
		const pruefung: Abi30GostAbiturMarkierungspruefung = new Abi30GostAbiturMarkierungspruefung(manager, belegpruefungen);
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
	private pruefung(): boolean {
		this.fremdsprache = null;
		this.naturwissenschaft = null;
		this.ergebnis.log.add("Markierprüfung Abitur 2030");
		let start: number = this.ergebnis.log.size();
		let ok: boolean = this.pruefeAbiturfachNullPunkte() && this.pruefeAbiturfachMarkierung();
		let regelkonform: boolean = this.punkt(start, ok, "Abiturfächer durchgehend markiert");
		start = this.ergebnis.log.size();
		ok = this.pruefeDeutschMarkierung();
		ok = this.pruefeAnzahlMarkierungen(GostFachbereich.MATHEMATIK, 4, "Mathematik muss durchgehend markiert sein.") && ok;
		ok = this.pruefeFremdsprachenMarkierung() && ok;
		ok = this.pruefeNaturwissenschaftMarkierung() && ok;
		regelkonform = this.punkt(start, ok, "Deutsch, Mathematik, Fremdsprache, Naturwissenschaft") && regelkonform;
		start = this.ergebnis.log.size();
		this.pruefeAufWeitereFremdsprache();
		this.pruefeAufWeitereNaturwissenschaft();
		ok = this.pruefeNeuEinsetzendeFremdsprache();
		ok = this.pruefeSchwerpunkt() && ok;
		regelkonform = this.punkt(start, ok, "Schwerpunkt / neuntes Pflichtfach") && regelkonform;
		start = this.ergebnis.log.size();
		ok = this.pruefeKunstMusikOderLiteraturMarkierung();
		ok = this.pruefeLiteraturAnzahlMarkierung() && ok;
		ok = this.pruefeMusikMarkierung() && ok;
		regelkonform = this.punkt(start, ok, "Kunst, Musik oder Literatur") && regelkonform;
		start = this.ergebnis.log.size();
		ok = this.pruefeAnzahlMarkierungen(GostFachbereich.GESCHICHTE, 2, "Es müssen mindestens zwei Kurse in Geschichte markiert werden.");
		ok = this.pruefeAnzahlMarkierungen(GostFachbereich.SOZIALWISSENSCHAFTEN, 2, "Es müssen mindestens zwei Kurse in Sozialwissenschaften markiert werden.") && ok;
		ok = this.pruefeGesellschaftswissenschaftMarkierung() && ok;
		regelkonform = this.punkt(start, ok, "Gesellschaftswissenschaften und Zusatzkurse") && regelkonform;
		start = this.ergebnis.log.size();
		regelkonform = this.punkt(start, this.pruefeReligionsOderErsatzMarkierungen(), "Religionslehre oder Ersatzfach") && regelkonform;
		start = this.ergebnis.log.size();
		regelkonform = this.punkt(start, this.pruefeProjektkurs(), "Projektkurs") && regelkonform;
		start = this.ergebnis.log.size();
		regelkonform = this.punkt(start, this.pruefeAnzahl(), "36 Kurse") && regelkonform;
		start = this.ergebnis.log.size();
		let zulassung: boolean = this.punkt(start, this.pruefeNichtBelegt(), "40 Kurse belegt");
		start = this.ergebnis.log.size();
		zulassung = this.punkt(start, this.pruefeDefizite(), "höchstens 7 Defizite") && zulassung;
		start = this.ergebnis.log.size();
		zulassung = this.punkt(start, this.pruefeLeistungskursDefizite(), "höchstens 3 Defizite im LK") && zulassung;
		start = this.ergebnis.log.size();
		zulassung = this.punkt(start, this.pruefePunktsumme(), "mindestens 200 Punkte") && zulassung;
		const optimal: boolean = this.pruefeOptimierung();
		const textOptimal: string = optimal ? "" : ", aber nicht optimal";
		if (!regelkonform) {
			this.ergebnis.log.add("=> Die Markierung ist nicht regelkonform.");
		} else
			if (!zulassung) {
				this.ergebnis.log.add("=> Die Markierung ist regelkonform" + textOptimal + ", die Zulassungsbedingungen sind nicht erfüllt.");
			} else {
				this.ergebnis.log.add("=> Die Markierung ist regelkonform" + textOptimal + ", die Zulassungsbedingungen sind erfüllt.");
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
	private punkt(start: number, erfuellt: boolean, name: string): boolean {
		const sb: StringBuilder = new StringBuilder();
		for (let i: number = start; i < this.ergebnis.log.size(); i++) {
			sb.append((i === start) ? ": " : " ").append(this.ergebnis.log.get(i));
		}
		while (this.ergebnis.log.size() > start) {
			this.ergebnis.log.removeLast();
		}
		this.ergebnis.log.add((erfuellt ? "  ✓ " : "  ✗ ") + name + (erfuellt ? "" : sb.toString()));
		return erfuellt;
	}

	/**
	 * Prüft, ob ein Kurs der Qualifikationsphase als nicht belegt gilt (§ 26 (1) S. 6): ein Kurs mit 0 Punkten oder ein
	 * Vertiefungskurs mit „nicht teilgenommen“. Dann werden die 40 zu belegenden Kurse nicht erreicht.
	 *
	 * @return true, wenn kein Kurs als nicht belegt gilt
	 */
	private pruefeNichtBelegt(): boolean {
		const nichtBelegt: List<string> = this.manager.getNichtBelegteKurseQualifikationsphase();
		if (nichtBelegt.isEmpty()) {
			return true;
		}
		const sb: StringBuilder = new StringBuilder();
		for (const kurs of nichtBelegt) {
			sb.append((sb.length() === 0) ? "" : ", ").append(kurs);
		}
		this.ergebnis.log.add(JavaString.format("Als nicht belegt %s %s (§ 26 (1) S. 6).", (nichtBelegt.size() === 1) ? "gilt" : "gelten", sb.toString()));
		return false;
	}

	private pruefeAnzahl(): boolean {
		if (this.manager.zaehleMarkierungenOhneWertungOderMitNullPunkten(this.manager.daten().fachbelegungen) > 0) {
			this.ergebnis.log.add("Es wurden Kurse markiert, welche mit 0 Punkten bewertet wurden. Diese gelten aber als nicht belegt und dürfen nicht markiert werden.");
			return false;
		}
		const count: number = this.manager.zaehleAlleMarkierungenQualifikationsphase(this.manager.daten().fachbelegungen);
		if (count !== 36) {
			this.ergebnis.log.add(JavaString.format("%d Kurse markiert, es müssen genau 36 sein (§ 26 (1)).", count));
			return false;
		}
		return true;
	}

	private pruefeDefizite(): boolean {
		const countDefizite: number = this.manager.zaehleMarkierungenMitDefiziten(this.manager.daten().fachbelegungen);
		if (countDefizite > 7) {
			this.ergebnis.log.add(JavaString.format("%d Defizite (§ 27 (2) Nr. 1).", countDefizite));
			return false;
		}
		return true;
	}

	private pruefePunktsumme(): boolean {
		const punkte: number = this.manager.berechneBlock1PunktSummeNormiertAbi30();
		if (punkte < 200) {
			this.ergebnis.log.add(JavaString.format("%d Punkte (§ 27 (2) Nr. 2).", punkte));
			return false;
		}
		return true;
	}

	private pruefeLeistungskursDefizite(): boolean {
		if ((this.abi[0] === null) || (this.abi[1] === null)) {
			this.ergebnis.log.add("Es müssen zwei Leistungskurse als Abiturfächer gewählt sein, damit eine Abiturzulassung möglich ist.");
			return false;
		}
		let defiziteLK: number = 0;
		for (const halbjahr of GostHalbjahr.getQualifikationsphase()) {
			if ((this.abi[0].belegungen[halbjahr.id] === null) || (this.abi[1].belegungen[halbjahr.id] === null)) {
				this.ergebnis.log.add(JavaString.format("Beide Leistungskurse müssen im Halbjahr %s belegt sein, damit eine Abiturzulassung möglich ist.", halbjahr.kuerzel));
				return false;
			}
			const np1: number | null = this.manager.getNotenpunkteOfFachbelegungHalbjahr(this.abi[0].belegungen[halbjahr.id]);
			const np2: number | null = this.manager.getNotenpunkteOfFachbelegungHalbjahr(this.abi[1].belegungen[halbjahr.id]);
			if ((np1 === null) || (np2 === null)) {
				this.ergebnis.log.add(JavaString.format("Beide Leistungskurse müssen im Halbjahr %s bewertet sein, damit eine Abiturzulassung möglich ist.", halbjahr.kuerzel));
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
			this.ergebnis.log.add(JavaString.format("%d Defizite im LK (§ 27 (2) Nr. 1).", defiziteLK));
			return false;
		}
		return true;
	}

	private pruefeAbiturfachNullPunkte(): boolean {
		if ((this.abi[0] === null) || (this.abi[1] === null) || (this.abi[2] === null) || (this.abi[3] === null) || (this.abi[4] === null)) {
			this.ergebnis.log.add("Es müssen fünf Abiturfächer gewählt sein, damit eine Abiturzulassung möglich ist.");
			return false;
		}
		const istAbiPJK: boolean = JavaObject.equalsTranspiler(GostKursart.PJK.kuerzel, (this.abi[4].letzteKursart));
		const istAbi5BLL: boolean = GostBesondereLernleistung.EXTERNE.is(this.manager.daten().besondereLernleistung);
		for (const halbjahr of GostHalbjahr.getQualifikationsphase()) {
			if ((this.abi[0].belegungen[halbjahr.id] === null) || (this.abi[1].belegungen[halbjahr.id] === null) || (this.abi[2].belegungen[halbjahr.id] === null) || (this.abi[3].belegungen[halbjahr.id] === null) || (!istAbiPJK && !istAbi5BLL && (this.abi[4].belegungen[halbjahr.id] === null)) || (istAbiPJK && ((halbjahr as unknown === GostHalbjahr.Q21 as unknown) || (halbjahr as unknown === GostHalbjahr.Q22 as unknown)) && (this.abi[4].belegungen[halbjahr.id] === null))) {
				this.ergebnis.log.add(JavaString.format("Alle Abiturfächer müssen im Halbjahr %s belegt sein, damit eine Abiturzulassung möglich ist.", halbjahr.kuerzel));
				return false;
			}
			const np1: number | null = this.manager.getNotenpunkteOfFachbelegungHalbjahr(this.abi[0].belegungen[halbjahr.id]);
			const np2: number | null = this.manager.getNotenpunkteOfFachbelegungHalbjahr(this.abi[1].belegungen[halbjahr.id]);
			const np3: number | null = this.manager.getNotenpunkteOfFachbelegungHalbjahr(this.abi[2].belegungen[halbjahr.id]);
			const np4: number | null = this.manager.getNotenpunkteOfFachbelegungHalbjahr(this.abi[3].belegungen[halbjahr.id]);
			const np5: number | null = this.manager.getNotenpunkteOfFachbelegungHalbjahr(this.abi[4].belegungen[halbjahr.id]);
			if (istAbiPJK && halbjahr.istIn(GostHalbjahr.EF1, GostHalbjahr.EF2, GostHalbjahr.Q11, GostHalbjahr.Q12)) {
				continue;
			}
			if ((np1 === null) || (np2 === null) || (np3 === null) || (np4 === null) || (!istAbi5BLL && (np5 === null))) {
				this.ergebnis.log.add(JavaString.format("Alle Abiturfächer müssen im Halbjahr %s bewertet sein, damit eine Abiturzulassung möglich ist.", halbjahr.kuerzel));
				return false;
			}
			if ((np1 === 0) || (np2 === 0) || (np3 === 0) || (np4 === 0) || (!istAbi5BLL && (np5 === 0))) {
				this.ergebnis.log.add("Abiturfächer mit 0 Notenpunkten gelten als nicht belegt. Keine Zulassung zum Abitur.");
				return false;
			}
		}
		return true;
	}

	private pruefeAbiturfachMarkierung(): boolean {
		if ((this.abi[0] === null) || (this.abi[1] === null) || (this.abi[2] === null) || (this.abi[3] === null) || (this.abi[4] === null)) {
			this.ergebnis.log.add("Es müssen vier Abiturfächer gewählt sein, damit eine Abiturzulassung möglich ist.");
			return false;
		}
		for (let i: number = 1; i < 6; i++) {
			if ((i === 5) && JavaObject.equalsTranspiler(GostKursart.PJK.kuerzel, (this.abi[4].letzteKursart))) {
				if (this.manager.hatMarkierungHalbjahr(this.abi[i - 1], GostHalbjahr.Q21) && this.manager.hatMarkierungHalbjahr(this.abi[i - 1], GostHalbjahr.Q22)) {
					continue;
				}
				this.ergebnis.log.add("Ein Projektkursfach als 5. Abiturfach muss in der Q2 markiert sein.");
				return false;
			}
			if ((i === 5) && GostBesondereLernleistung.EXTERNE.is(this.manager.daten().besondereLernleistung)) {
				continue;
			}
			if (!this.manager.hatMarkierungQualifikationsphase(this.abi[i - 1])) {
				this.ergebnis.log.add(JavaString.format("Es müssen alle Abiturfächer durchgehend markiert sein. Dies ist mindestens bei dem %d. Abiturfach nicht der Fall.", i));
				return false;
			}
		}
		return true;
	}

	private pruefeDeutschMarkierung(): boolean {
		const belegung: AbiturFachbelegung | null = this.manager.getFachbelegung(GostFachbereich.DEUTSCH);
		if (belegung === null) {
			this.ergebnis.log.add("Deutsch muss belegt sein, damit eine Abiturzulassung möglich ist.");
			return false;
		}
		for (const halbjahr of GostHalbjahr.getQualifikationsphase()) {
			if (belegung.belegungen[halbjahr.id] === null) {
				this.ergebnis.log.add(JavaString.format("Deutsch mussen im Halbjahr %s belegt sein, damit eine Abiturzulassung möglich ist.", halbjahr.kuerzel));
				return false;
			}
			const np: number | null = this.manager.getNotenpunkteOfFachbelegungHalbjahr(belegung.belegungen[halbjahr.id]);
			if (np === null) {
				this.ergebnis.log.add(JavaString.format("Deutsch muss im Halbjahr %s bewertet sein, damit eine Abiturzulassung möglich ist.", halbjahr.kuerzel));
				return false;
			}
			if (np === 0) {
				this.ergebnis.log.add(JavaString.format("Deutsch wurde im Halbjahr %s mit 0 Notenpunkten bewertet und gilt damit als nicht belegt. Eine Abiturzulassung ist nicht möglich.", halbjahr.kuerzel));
				return false;
			}
			if (!this.manager.hatMarkierungHalbjahr(belegung, halbjahr)) {
				this.ergebnis.log.add("Deutsch muss durchgehend markiert sein.");
				return false;
			}
		}
		return true;
	}

	private pruefeFremdsprachenMarkierung(): boolean {
		const belegungen: List<AbiturFachbelegung> = this.manager.getFachbelegungen(GostFachbereich.FREMDSPRACHE);
		if (belegungen.isEmpty()) {
			this.ergebnis.log.add("Es muss mindestens eine Fremdsprache belegt sein, damit eine Abiturzulassung möglich ist.");
			return false;
		}
		for (const belegung of belegungen) {
			let found: boolean = true;
			for (const halbjahr of GostHalbjahr.getQualifikationsphase()) {
				if (belegung.belegungen[halbjahr.id] === null) {
					found = false;
					break;
				}
				const np: number | null = this.manager.getNotenpunkteOfFachbelegungHalbjahr(belegung.belegungen[halbjahr.id]);
				if ((np === null) || (np === 0)) {
					found = false;
					break;
				}
				if (!this.manager.hatMarkierungHalbjahr(belegung, halbjahr)) {
					found = false;
					break;
				}
			}
			if (found) {
				this.fremdsprache = belegung;
				return true;
			}
		}
		this.ergebnis.log.add("Es muss mindestens eine Fremdsprache durchgängig markiert sein, damit eine Abiturzulassung möglich ist.");
		return false;
	}

	private pruefeAufWeitereFremdsprache(): void {
		this.hatWeitereFremdsprache = false;
		let belegungen: List<AbiturFachbelegung> = this.manager.getFachbelegungen(GostFachbereich.FREMDSPRACHE);
		for (const belegung of belegungen) {
			if (belegung as unknown === this.fremdsprache as unknown) {
				continue;
			}
			let found: boolean = true;
			for (const halbjahr of GostHalbjahr.getQualifikationsphase()) {
				if (belegung.belegungen[halbjahr.id] === null) {
					found = false;
					break;
				}
				const np: number | null = this.manager.getNotenpunkteOfFachbelegungHalbjahr(belegung.belegungen[halbjahr.id]);
				if ((np === null) || (np === 0)) {
					if (((halbjahr as unknown === GostHalbjahr.Q21 as unknown) || (halbjahr as unknown === GostHalbjahr.Q22 as unknown)) || this.manager.hatMarkierungHalbjahr(belegung, halbjahr)) {
						found = false;
						break;
					}
					continue;
				}
				if (((halbjahr as unknown === GostHalbjahr.Q21 as unknown) || (halbjahr as unknown === GostHalbjahr.Q22 as unknown)) && !this.manager.hatMarkierungHalbjahr(belegung, halbjahr)) {
					found = false;
					break;
				}
			}
			if (found) {
				this.hatWeitereFremdsprache = true;
				return;
			}
		}
		belegungen = this.manager.getFachbelegungenBilingual();
		if (!belegungen.isEmpty()) {
			const tmpFach: GostFach | null = this.manager.getFach(this.fremdsprache);
			const fs: string | null = (tmpFach === null) ? "" : GostFachUtils.getFremdsprache(tmpFach);
			for (const belegung of belegungen) {
				const sachfach: GostFach | null = this.manager.getFach(belegung);
				if ((sachfach === null) || (sachfach.biliSprache === null) || (JavaString.isBlank(sachfach.biliSprache)) || (JavaObject.equalsTranspiler(sachfach.biliSprache, (fs)))) {
					continue;
				}
				let found: boolean = true;
				for (const halbjahr of GostHalbjahr.getQualifikationsphase()) {
					if (belegung.belegungen[halbjahr.id] === null) {
						found = false;
						break;
					}
					const np: number | null = this.manager.getNotenpunkteOfFachbelegungHalbjahr(belegung.belegungen[halbjahr.id]);
					if ((np === null) || (np === 0)) {
						if (((halbjahr as unknown === GostHalbjahr.Q21 as unknown) || (halbjahr as unknown === GostHalbjahr.Q22 as unknown)) || this.manager.hatMarkierungHalbjahr(belegung, halbjahr)) {
							found = false;
							break;
						}
						continue;
					}
					if (((halbjahr as unknown === GostHalbjahr.Q21 as unknown) || (halbjahr as unknown === GostHalbjahr.Q22 as unknown)) && !this.manager.hatMarkierungHalbjahr(belegung, halbjahr)) {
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

	private pruefeNeuEinsetzendeFremdsprache(): boolean {
		const fs2: string | null = SprachendatenUtils.getZweiteSpracheInSekI(this.manager.getSprachendaten());
		if (fs2 !== null) {
			return true;
		}
		const belegungen: List<AbiturFachbelegung> = this.manager.filterFremdspracheNeuEinsetzend(this.manager.getFachbelegungen(GostFachbereich.FREMDSPRACHE));
		for (const belegung of belegungen) {
			let found: boolean = true;
			for (const halbjahr of GostHalbjahr.getQualifikationsphase()) {
				if (belegung.belegungen[halbjahr.id] === null) {
					found = false;
					break;
				}
				const np: number | null = this.manager.getNotenpunkteOfFachbelegungHalbjahr(belegung.belegungen[halbjahr.id]);
				if ((np === null) || (np === 0)) {
					found = false;
					break;
				}
				if (((halbjahr as unknown === GostHalbjahr.Q21 as unknown) || (halbjahr as unknown === GostHalbjahr.Q22 as unknown)) && (!this.manager.hatMarkierungHalbjahr(belegung, halbjahr))) {
					found = false;
					break;
				}
			}
			if (found) {
				return true;
			}
		}
		this.ergebnis.log.add("Es muss eine neu einsetzende Fremdsprache in der Q2.1 und Q2.2 markiert sein, damit eine Abiturzulassung möglich ist.");
		return false;
	}

	private pruefeKunstMusikOderLiteraturMarkierung(): boolean {
		const belegungen: List<AbiturFachbelegung> = this.manager.getFachbelegungen(GostFachbereich.KUNST_MUSIK_LITERATUR);
		if (belegungen.isEmpty()) {
			this.ergebnis.log.add("Es muss mindestens Kunst, Musik oder Literatur belegt sein, damit eine Abiturzulassung möglich ist.");
			return false;
		}
		for (const belegung of belegungen) {
			let kurseMarkiert: number = 0;
			for (const halbjahr of GostHalbjahr.getQualifikationsphase()) {
				if (belegung.belegungen[halbjahr.id] === null) {
					continue;
				}
				const np: number | null = this.manager.getNotenpunkteOfFachbelegungHalbjahr(belegung.belegungen[halbjahr.id]);
				if ((np === null) || (np === 0)) {
					continue;
				}
				if (this.manager.hatMarkierungHalbjahr(belegung, halbjahr)) {
					kurseMarkiert++;
				}
			}
			if (kurseMarkiert >= 2) {
				return true;
			}
		}
		this.ergebnis.log.add("Es müssen mindestens 2 Kurse in Kunst, Musik oder Literatur markiert sein, damit eine Abiturzulassung möglich ist.");
		return false;
	}

	private pruefeLiteraturAnzahlMarkierung(): boolean {
		const belegung: AbiturFachbelegung | null = this.manager.getFachbelegungByKuerzel("LI");
		if (belegung === null) {
			return true;
		}
		let kurseMarkiert: number = 0;
		for (const halbjahr of GostHalbjahr.getQualifikationsphase()) {
			if (belegung.belegungen[halbjahr.id] === null) {
				continue;
			}
			const np: number | null = this.manager.getNotenpunkteOfFachbelegungHalbjahr(belegung.belegungen[halbjahr.id]);
			if ((np === null) || (np === 0)) {
				continue;
			}
			if (this.manager.hatMarkierungHalbjahr(belegung, halbjahr)) {
				kurseMarkiert++;
			}
		}
		if (kurseMarkiert > 2) {
			this.ergebnis.log.add("Es dürfen maximal 2 Kurse in Literatur markiert sein.");
			return false;
		}
		return true;
	}

	private pruefeMusikMarkierung(): boolean {
		const belVO: AbiturFachbelegung | null = this.manager.getFachbelegungByKuerzel("VO");
		const belIN: AbiturFachbelegung | null = this.manager.getFachbelegungByKuerzel("IN");
		if ((this.manager.zaehleMarkierungenQualifikationsphase(belVO) > 0) || (this.manager.zaehleMarkierungenQualifikationsphase(belIN) > 0)) {
			this.ergebnis.log.add("Vokal- und Instrumentalpraktischer Grundkurse können nicht für die Abiturzulassung markiert werden.");
			return false;
		}
		return true;
	}

	private pruefeAnzahlMarkierungen(fb: GostFachbereich, min: number, fehler: string): boolean {
		const belegungen: List<AbiturFachbelegung> = this.manager.getFachbelegungen(fb);
		let anzahl: number = 0;
		for (const belegung of belegungen) {
			anzahl += this.manager.zaehleMarkierungenQualifikationsphase(belegung);
		}
		if (anzahl < min) {
			this.ergebnis.log.add(fehler);
			return false;
		}
		return true;
	}

	private pruefeGesellschaftswissenschaftMarkierung(): boolean {
		const belegungen: List<AbiturFachbelegung> = this.manager.getFachbelegungen(GostFachbereich.GESELLSCHAFTSWISSENSCHAFTLICH);
		if (belegungen.isEmpty()) {
			this.ergebnis.log.add("Es muss mindestens eine Gesellschaftswissenschaft belegt sein, damit eine Abiturzulassung möglich ist.");
			return false;
		}
		if (this.manager.pruefeMarkierungExistiertDurchgaengig(belegungen) !== null) {
			return true;
		}
		this.ergebnis.log.add("Es muss mindestens eine Gesellschaftswissenschaft durchgängig markiert sein, damit eine Abiturzulassung möglich ist.");
		return false;
	}

	private pruefeReligionsOderErsatzMarkierungen(): boolean {
		if (this.manager.hatFachbereichInAbiturfaechern(GostFachbereich.RELIGION)) {
			return true;
		}
		const belRE: List<AbiturFachbelegung> = this.manager.getFachbelegungen(GostFachbereich.RELIGION);
		if (this.manager.zaehleBelegungInHalbjahren(belRE, ...GostHalbjahr.getQualifikationsphase()) >= 2) {
			if (this.manager.zaehleAlleMarkierungenQualifikationsphase(belRE) < 2) {
				this.ergebnis.log.add("Es müssen mindestens zwei Kurse aus der Fächergruppe Religionslehre markiert werden.");
				return false;
			}
			return true;
		}
		const halbjahreErsatz: List<GostHalbjahr> = new ArrayList<GostHalbjahr>();
		for (const halbjahr of GostHalbjahr.getHalbjahreFromJahrgang("Q1")) {
			let religion: AbiturFachbelegung | null = null;
			for (const belegung of belRE) {
				if (this.manager.pruefeBelegung(belegung, halbjahr)) {
					religion = belegung;
				}
			}
			if (religion === null) {
				halbjahreErsatz.add(halbjahr);
			} else
				if (!this.manager.hatMarkierungHalbjahr(religion, halbjahr)) {
					this.ergebnis.log.add(JavaString.format("Religionslehre ist in der %s belegt und muss dort markiert werden.", halbjahr.kuerzel));
					return false;
				}
		}
		if (halbjahreErsatz.isEmpty()) {
			return true;
		}
		const belGW: List<AbiturFachbelegung> = this.manager.getFachbelegungen(GostFachbereich.GESELLSCHAFTSWISSENSCHAFTLICH);
		for (const belegung of belGW) {
			if (this.istErsatzfachFuerReligionMarkiert(belegung, belGW, halbjahreErsatz)) {
				return true;
			}
		}
		this.ergebnis.log.add("In den Halbjahren der Q1 ohne Religionslehre muss jeweils ein Kurs des Ersatzfaches markiert werden. Philosophie ist nur dann Ersatzfach, wenn eine andere Gesellschaftswissenschaft durchgehend markiert ist, ansonsten eine weitere Gesellschaftswissenschaft (§ 8 (4)).");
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
	private istErsatzfachFuerReligionMarkiert(belegung: AbiturFachbelegung, belGW: List<AbiturFachbelegung>, halbjahre: List<GostHalbjahr>): boolean {
		for (const halbjahr of halbjahre) {
			if (!this.manager.hatMarkierungHalbjahr(belegung, halbjahr)) {
				return false;
			}
		}
		let hatAndereDurchgaengig: boolean = false;
		for (const andere of belGW) {
			if ((andere.fachID !== belegung.fachID) && (this.manager.zaehleMarkierungenQualifikationsphase(andere) === 4)) {
				hatAndereDurchgaengig = true;
			}
		}
		if (!hatAndereDurchgaengig) {
			return false;
		}
		const fach: GostFach | null = this.manager.faecher().get(belegung.fachID);
		const istGEoderSW: boolean = (fach !== null) && (GostFachbereich.GESCHICHTE.hat(fach) || GostFachbereich.SOZIALWISSENSCHAFTEN.hat(fach));
		const projektkurs: AbiturFachbelegung | null = this.belegpruefungProjektkurse.getProjektkurs();
		const istReferenzfach: boolean = (projektkurs !== null) && (projektkurs.abiturFach !== null) && (projektkurs.idReferenzfach !== null) && (projektkurs.idReferenzfach === belegung.fachID);
		return !istGEoderSW || istReferenzfach || (this.manager.zaehleMarkierungenQualifikationsphase(belegung) >= (2 + halbjahre.size()));
	}

	private pruefeNaturwissenschaftMarkierung(): boolean {
		const belegungen: List<AbiturFachbelegung> = this.manager.getFachbelegungen(GostFachbereich.NATURWISSENSCHAFTLICH_KLASSISCH);
		if (belegungen.isEmpty()) {
			this.ergebnis.log.add("Es muss mindestens eine klassische Naturwissenschaft belegt sein, damit eine Abiturzulassung möglich ist.");
			return false;
		}
		this.naturwissenschaft = this.manager.pruefeMarkierungExistiertDurchgaengig(belegungen);
		if (this.naturwissenschaft !== null) {
			return true;
		}
		this.ergebnis.log.add("Es muss mindestens eine klassische Naturwissenschaft durchgängig markiert sein, damit eine Abiturzulassung möglich ist.");
		return false;
	}

	private pruefeAufWeitereNaturwissenschaft(): void {
		if (this.naturwissenschaft === null) {
			return;
		}
		this.hatWeitereNaturwissenschaft = false;
		const belegungen: List<AbiturFachbelegung> = this.manager.getFachbelegungen(GostFachbereich.NATURWISSENSCHAFTLICH);
		for (const belegung of belegungen) {
			if (belegung.fachID === this.naturwissenschaft.fachID) {
				continue;
			}
			let found: boolean = true;
			for (const halbjahr of GostHalbjahr.getQualifikationsphase()) {
				if (belegung.belegungen[halbjahr.id] === null) {
					found = false;
					break;
				}
				const np: number | null = this.manager.getNotenpunkteOfFachbelegungHalbjahr(belegung.belegungen[halbjahr.id]);
				if ((np === null) || (np === 0)) {
					if (((halbjahr as unknown === GostHalbjahr.Q21 as unknown) || (halbjahr as unknown === GostHalbjahr.Q22 as unknown)) || this.manager.hatMarkierungHalbjahr(belegung, halbjahr)) {
						found = false;
						break;
					}
					continue;
				}
				if (((halbjahr as unknown === GostHalbjahr.Q21 as unknown) || (halbjahr as unknown === GostHalbjahr.Q22 as unknown)) && !this.manager.hatMarkierungHalbjahr(belegung, halbjahr)) {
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

	private pruefeSchwerpunkt(): boolean {
		if (this.hatWeitereFremdsprache || this.hatWeitereNaturwissenschaft) {
			return true;
		}
		this.ergebnis.log.add("Es müssen zwei Kurse einer Naturwissenschaft oder einer schriftlich belegten weiteren Fremdsprache in Q2.1 und Q2.2 markiert werden.");
		return false;
	}

	private pruefeProjektkurs(): boolean {
		const projektkurs: AbiturFachbelegung | null = this.belegpruefungProjektkurse.getProjektkurs();
		if ((projektkurs === null) || (!this.manager.pruefeBelegungMitSchriftlichkeit(projektkurs, GostSchriftlichkeit.SCHRIFTLICH, GostHalbjahr.Q21, GostHalbjahr.Q22))) {
			this.ergebnis.log.add("Es muss ein Projektkurs schriftlich in der Q2 belegt werden.");
			return false;
		}
		if (this.manager.zaehleHalbjahresbelegungen(projektkurs, ...GostHalbjahr.getQualifikationsphase()) !== 2) {
			this.ergebnis.log.add("Der Projektkurs wurde in zu vielen Halbjahren belegt.");
			return false;
		}
		if (this.manager.zaehleMarkierungenQualifikationsphase(projektkurs) !== 2) {
			this.ergebnis.log.add("Beide Halbjahre des Projektkurse müssen markiert werden.");
			return false;
		}
		const fach: GostFach | null = this.manager.faecher().get(projektkurs.fachID);
		if (fach === null) {
			this.ergebnis.log.add("Es konnte kein Fach für die Projektkurs-Fachbelegung bestimmt werden.");
			return false;
		}
		if (projektkurs.abiturFach === null) {
			return true;
		}
		const referenzfachBelegungen: List<AbiturFachbelegung> = new ArrayList<AbiturFachbelegung>();
		const gewaehltesReferenzfach: AbiturFachbelegung | null = (projektkurs.idReferenzfach === null) ? null : this.manager.getFachbelegungByID(projektkurs.idReferenzfach);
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
			const referenzfach: GostFach | null = this.manager.faecher().get(referenzfachBelegung.fachID);
			if (referenzfach === null) {
				this.ergebnis.log.add("Es konnte kein Fach für die Belegung des Referenzfaches bestimmt werden.");
				continue;
			}
			if ((projektkurs.abiturFach !== null) && (referenzfachBelegung.abiturFach !== null)) {
				continue;
			}
			if (!this.manager.pruefeBelegung(referenzfachBelegung, GostHalbjahr.EF1, GostHalbjahr.EF2, GostHalbjahr.Q11, GostHalbjahr.Q12)) {
				continue;
			}
			if (!this.manager.pruefeBelegungMitSchriftlichkeit(referenzfachBelegung, GostSchriftlichkeit.SCHRIFTLICH, GostHalbjahr.Q11, GostHalbjahr.Q12)) {
				continue;
			}
			if (this.manager.hatMarkierungHalbjahr(referenzfachBelegung, GostHalbjahr.Q11) && this.manager.hatMarkierungHalbjahr(referenzfachBelegung, GostHalbjahr.Q12)) {
				return true;
			}
		}
		this.ergebnis.log.add("Für den Projektkurs muss ein Referenzfach in der Q1 markiert werden. Ist das Projektkursfach fünftes Abiturfach, so darf das Referenzfach kein Abiturfach sein.");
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
	private pruefeOptimierung(): boolean {
		const algorithmus: GostAbiturMarkierungsalgorithmusErgebnis = this.manager.getErgebnisMarkierungsalgorithmus();
		if (!algorithmus.erfolgreich) {
			this.ergebnis.log.add("  ✓ keine bessere zulässige Markierung");
			return true;
		}
		let summeAlgorithmus: number = 0;
		for (const markierung of algorithmus.markierungen) {
			const belegung: AbiturFachbelegung | null = this.manager.getFachbelegungByID(markierung.idFach);
			if (markierung.markiert && (belegung !== null) && (markierung.idHalbjahr >= 0) && (markierung.idHalbjahr < belegung.belegungen.length)) {
				summeAlgorithmus += this.getGewichtetePunkte(belegung.belegungen[markierung.idHalbjahr]);
			}
		}
		let summeMarkierung: number = 0;
		for (const belegung of this.manager.daten().fachbelegungen) {
			for (const hj of GostHalbjahr.getQualifikationsphase()) {
				const belHj: AbiturFachbelegungHalbjahr | null = belegung.belegungen[hj.id];
				if ((belHj !== null) && (belHj.block1gewertet !== null) && belHj.block1gewertet) {
					summeMarkierung += this.getGewichtetePunkte(belHj);
				}
			}
		}
		if (summeAlgorithmus > summeMarkierung) {
			this.ergebnis.log.add(JavaString.format(("  Hinweis: Die Markierung ist regelkonform (VV 26.3.2), aber nicht optimal. Die beste zulässige Markierung (Markierungsalgorithmus) ergibt P = %d, diese Markierung P = %d."), summeAlgorithmus, summeMarkierung));
			return false;
		}
		this.ergebnis.log.add("  ✓ keine bessere zulässige Markierung");
		return true;
	}

	/**
	 * Gibt die Notenpunkte der Halbjahresbelegung zurück, bei Leistungskursen doppelt gewichtet (§ 27 (2) Nr. 1).
	 *
	 * @param belHj   die Halbjahresbelegung
	 *
	 * @return die gewichteten Notenpunkte oder 0, wenn keine Belegung oder Note vorliegt
	 */
	private getGewichtetePunkte(belHj: AbiturFachbelegungHalbjahr | null): number {
		if (belHj === null) {
			return 0;
		}
		const np: number | null = this.manager.getNotenpunkteOfFachbelegungHalbjahr(belHj);
		if (np === null) {
			return 0;
		}
		return (JavaObject.equalsTranspiler(GostKursart.LK.kuerzel, (belHj.kursartKuerzel)) ? 2 : 1) * np;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.gost.Abi30GostAbiturMarkierungspruefung';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.abschluss.gost.Abi30GostAbiturMarkierungspruefung'].includes(name);
	}

	public static readonly class = new Class<Abi30GostAbiturMarkierungspruefung>('de.svws_nrw.core.abschluss.gost.Abi30GostAbiturMarkierungspruefung');

}

export function cast_de_svws_nrw_core_abschluss_gost_Abi30GostAbiturMarkierungspruefung(obj: unknown): Abi30GostAbiturMarkierungspruefung {
	return obj as Abi30GostAbiturMarkierungspruefung;
}
