import { JavaObject } from '../../../java/lang/JavaObject';
import { Sek1AbschlussManager } from '../../../core/abschluss/sek1/Sek1AbschlussManager';
import { StringBuilder } from '../../../java/lang/StringBuilder';
import { ArrayList } from '../../../java/util/ArrayList';
import { Service } from '../../../core/Service';
import { SchulabschlussAllgemeinbildendKatalogEintrag } from '../../../asd/data/schule/SchulabschlussAllgemeinbildendKatalogEintrag';
import { VersetzungsvermerkKatalogEintrag } from '../../../asd/data/schueler/VersetzungsvermerkKatalogEintrag';
import { LogLevel } from '../../../core/logger/LogLevel';
import { AbschlussErgebnis } from '../../../core/data/abschluss/AbschlussErgebnis';
import { SchulabschlussAllgemeinbildend } from '../../../asd/types/schule/SchulabschlussAllgemeinbildend';
import { Abschlussberechnung } from '../../../core/data/abschluss/Abschlussberechnung';
import { AbschlussFaecher } from '../../../core/data/abschluss/AbschlussFaecher';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { Versetzungsvermerk } from '../../../asd/types/schueler/Versetzungsvermerk';

export abstract class ServiceSek1Abschlussberechnung extends Service {

	/**
	 * Die Prüfungsordnung, welche der Berechnung zugrunde liegt
	 */
	private static readonly PRUEFUNGSORDNUNG: string = "APO-SI05";

	/**
	 * Abschlussart: In dem Jahrgang wird kein Abschluss vergeben
	 */
	private static readonly ABSCHLUSSART_JAHRGANG_OHNE: number = 0;

	/**
	 * Abschlussart: Es wurde ein Abschluss erreicht
	 */
	private static readonly ABSCHLUSSART_ERREICHT: number = 1;

	/**
	 * Abschlussart: Es wurde kein Abschluss erreicht
	 */
	private static readonly ABSCHLUSSART_OHNE: number = 2;

	/**
	 * Abschlussart: Es wurde kein Abschluss erreicht, eine Nachprüfung ist aber möglich
	 */
	private static readonly ABSCHLUSSART_NACHPRUEFUNG: number = 3;

	/**
	 * Der ESA, wie er an der Schulform erworben wird, wenn nicht gesondert die Berechtigung zum Besuch der Klasse 10 Typ B festgestellt wird
	 */
	private readonly esaOhneBerechtigung: SchulabschlussAllgemeinbildend;


	/**
	 * Erstellt einen neuen Service.
	 *
	 * @param esaOhneBerechtigung   der ESA, wie er an der Schulform erworben wird, wenn nicht gesondert die Berechtigung zum Besuch der
	 *                              Klasse 10 Typ B der Hauptschule festgestellt wird
	 */
	protected constructor(esaOhneBerechtigung: SchulabschlussAllgemeinbildend) {
		super();
		this.esaOhneBerechtigung = esaOhneBerechtigung;
	}

	/**
	 * Prüft, ob die Regeln der Schulform für den Bildungsgang des Schülers gelten.
	 *
	 * @param input   die Abschlussinformationen
	 *
	 * @return der Hinweis, warum die Regeln nicht anzuwenden sind, oder null, wenn diese gelten
	 */
	protected abstract getHinweisBildungsgang(input: AbschlussFaecher): string | null;

	/**
	 * Prüft, ob in dem Jahrgang eine Versetzung stattfindet und die übergebenen Daten für die Berechnung geeignet sind. Ist dies nicht der
	 * Fall, so wird der Grund im Log angegeben.
	 *
	 * @param input   die Abschlussinformationen
	 *
	 * @return true, falls eine Berechnung möglich ist, ansonsten false
	 */
	protected abstract istVersetzungBerechenbar(input: AbschlussFaecher): boolean;

	/**
	 * Führt die Prüfung der Versetzung am Ende der Klassen 6 bis 9 durch.
	 *
	 * @param input       die Abschlussinformationen
	 * @param mahnungen   gibt an, ob nicht gemahnte Leistungen unberücksichtigt bleiben können (§ 7 Abs. 4 APO-S I, § 50 Abs. 4 SchulG)
	 *
	 * @return das Ergebnis
	 */
	protected abstract berechneVersetzung(input: AbschlussFaecher, mahnungen: boolean): AbschlussErgebnis;

	/**
	 * Führt die Prüfung des Ersten Schulabschlusses am Ende der Klasse 9 durch, wenn keine Versetzung erfolgt.
	 *
	 * @param input   die Abschlussinformationen
	 *
	 * @return das Ergebnis
	 */
	protected abstract berechneESA(input: AbschlussFaecher): AbschlussErgebnis;

	/**
	 * Führt die Prüfungen in der Klasse 10 durch und trägt den Versetzungsvermerk, den Abschluss und die Nachprüfungsfächer in das
	 * Gesamtergebnis ein.
	 *
	 * @param input           die Abschlussinformationen
	 * @param istJahresende   gibt an, ob die Berechnung am Ende des Schuljahres erfolgt und somit Abschlüsse vergeben werden
	 * @param result          das Gesamtergebnis
	 */
	protected abstract berechneAbschluesse10(input: AbschlussFaecher, istJahresende: boolean, result: Abschlussberechnung): void;

	/**
	 * Gibt an, ob in der Klasse 10 nach den aktuellen Noten die Versetzungsanforderungen der Schulform erfüllt sind (§ 40 Abs. 5 APO-S I).
	 *
	 * @param input    die Abschlussinformationen
	 * @param result   das Gesamtergebnis nach der Berechnung in der Klasse 10
	 *
	 * @return true, falls die Anforderungen erfüllt sind, ansonsten false
	 */
	protected abstract hatVersetzungsanforderungen10(input: AbschlussFaecher, result: Abschlussberechnung): boolean;

	/**
	 * Führt die Berechnung anhand der übergebenen Abschlussfächer durch.
	 *
	 * @param input              die Abschlussfächer
	 * @param mahnungen          gibt an, ob nicht gemahnte Leistungen unberücksichtigt bleiben können (§ 7 Abs. 4 APO-S I, § 50 Abs. 4 SchulG)
	 * @param anzahlAbschnitte   die Anzahl der Abschnitte im Schuljahr
	 *
	 * @return das Gesamtergebnis der Berechnung
	 */
	public berechne(input: AbschlussFaecher, mahnungen: boolean, anzahlAbschnitte: number): Abschlussberechnung {
		const result: Abschlussberechnung = new Abschlussberechnung();
		result.daten.idSchueler = input.idSchueler;
		result.daten.pruefungsordnung = ServiceSek1Abschlussberechnung.PRUEFUNGSORDNUNG;
		const hinweis: string | null = this.getHinweisBildungsgang(input);
		const istZieldifferent: boolean = (input.istZieldifferent !== null) && input.istZieldifferent;
		if ((hinweis !== null) || istZieldifferent) {
			this.logger.logLn(LogLevel.INFO, (hinweis !== null) ? hinweis : "Bei zieldifferentem Unterricht findet keine Abschlussberechnung nach der APO-S I statt.");
			result.log.addAll(this.log.getStrings());
			return result;
		}
		if (JavaObject.equalsTranspiler("10", (input.jahrgang))) {
			this.berechneAbschluesse10(input, input.abschnitt >= anzahlAbschnitte, result);
		} else {
			this.berechneVersetzungUndESA(input, mahnungen, result);
		}
		if (result.istBerechnet && (input.abschnitt < anzahlAbschnitte)) {
			this.setErgebnisVorJahresende(input, anzahlAbschnitte, result);
		}
		result.log.addAll(this.log.getStrings());
		if (result.istBerechnet) {
			result.daten.npFaecher = ServiceSek1Abschlussberechnung.getKuerzelSchule(input, result.daten.npFaecher);
			result.daten.textErgebnisPruefungsalgorithmus = ServiceSek1Abschlussberechnung.getText(result.log);
		}
		return result;
	}

	/**
	 * Bestimmt zu den Fächern der Berechnung die Kürzel, unter denen sie an der Schule geführt werden.
	 *
	 * @param input     die Abschlussinformationen
	 * @param kuerzel   die in der Berechnung verwendeten Kürzel
	 *
	 * @return die Kürzel der Schule
	 */
	private static getKuerzelSchule(input: AbschlussFaecher, kuerzel: List<string>): List<string> {
		const result: List<string> = new ArrayList<string>();
		for (const fach of input.faecher) {
			if (kuerzel.contains(fach.kuerzel)) {
				result.add(Sek1AbschlussManager.getKuerzelSchule(fach));
			}
		}
		return result;
	}

	private static getText(zeilen: List<string>): string {
		const sb: StringBuilder = new StringBuilder();
		for (const zeile of zeilen) {
			if (!sb.isEmpty()) {
				sb.append("\n");
			}
			sb.append(zeile);
		}
		return sb.toString();
	}

	private berechneVersetzungUndESA(input: AbschlussFaecher, mahnungen: boolean, result: Abschlussberechnung): void {
		if (!this.istVersetzungBerechenbar(input)) {
			return;
		}
		const versetzung: AbschlussErgebnis = this.berechneVersetzung(input, mahnungen);
		result.istBerechnet = true;
		ServiceSek1Abschlussberechnung.setNachpruefungsfaecher(result, versetzung);
		result.daten.idVersetzungsvermerk = ServiceSek1Abschlussberechnung.getIdVermerk(versetzung.erworben ? Versetzungsvermerk.VERSETZT : ServiceSek1Abschlussberechnung.getVermerkNichtErreicht(versetzung), input.schuljahr);
		if (!JavaObject.equalsTranspiler("09", (input.jahrgang))) {
			result.daten.idAbschlussart = ServiceSek1Abschlussberechnung.ABSCHLUSSART_JAHRGANG_OHNE;
			return;
		}
		let abschluss: string | null = versetzung.erworben ? versetzung.abschluss : null;
		if (!versetzung.erworben) {
			const esa: AbschlussErgebnis = this.berechneESA(input);
			abschluss = esa.erworben ? esa.abschluss : null;
			if (result.daten.npFaecher.isEmpty()) {
				ServiceSek1Abschlussberechnung.setNachpruefungsfaecher(result, esa);
			}
		}
		if (abschluss !== null) {
			result.daten.idAbschluss = ServiceSek1Abschlussberechnung.getIdAbschluss(SchulabschlussAllgemeinbildend.data().getWertByBezeichner(abschluss), input.schuljahr);
			result.daten.idAbschlussart = ServiceSek1Abschlussberechnung.ABSCHLUSSART_ERREICHT;
		} else {
			result.daten.idAbschlussart = result.daten.npFaecher.isEmpty() ? ServiceSek1Abschlussberechnung.ABSCHLUSSART_OHNE : ServiceSek1Abschlussberechnung.ABSCHLUSSART_NACHPRUEFUNG;
		}
	}

	/**
	 * Vor dem Ende des Schuljahres werden weder Versetzungsvermerke noch Abschlüsse vergeben und auch keine Prognosen erstellt. Davon
	 * ausgenommen ist nur der ESA, wenn dieser zu Beginn der Klasse 10 noch nicht vorhanden ist: Er wird mit dem Halbjahreszeugnis
	 * erworben, wenn die Versetzungsanforderungen der Schulform erfüllt sind (§ 40 Abs. 5 APO-S I).
	 *
	 * @param input              die Abschlussinformationen
	 * @param anzahlAbschnitte   die Anzahl der Abschnitte im Schuljahr
	 * @param result             das Ergebnis der Berechnung nach den aktuellen Noten, welches angepasst wird
	 */
	private setErgebnisVorJahresende(input: AbschlussFaecher, anzahlAbschnitte: number, result: Abschlussberechnung): void {
		const istErfuellt: boolean = JavaObject.equalsTranspiler("10", (input.jahrgang)) && this.hatVersetzungsanforderungen10(input, result);
		const istHalbjahreszeugnis: boolean = (2 * input.abschnitt === anzahlAbschnitte);
		result.daten.idVersetzungsvermerk = null;
		result.daten.npFaecher = new ArrayList();
		if (istHalbjahreszeugnis && istErfuellt && (this.getAbschlussBisher(input) === null)) {
			this.logger.logLn(LogLevel.INFO, "Ein bereits erworbener ESA ist nicht bekannt. Dieser wird mit dem Halbjahreszeugnis der Klasse 10 erworben, da die Versetzungsanforderungen erfüllt sind (§ 40 Abs. 5 APO-S I).");
			result.daten.idAbschluss = ServiceSek1Abschlussberechnung.getIdAbschluss(this.esaOhneBerechtigung, input.schuljahr);
			result.daten.idAbschlussart = ServiceSek1Abschlussberechnung.ABSCHLUSSART_ERREICHT;
			return;
		}
		this.logger.logLn(LogLevel.INFO, "Die Berechnung zeigt nur den Stand nach den aktuellen Noten, da vor dem Ende des Schuljahres keine Versetzung erfolgt und kein Abschluss vergeben wird.");
		result.daten.idAbschluss = null;
		result.daten.idAbschlussart = null;
	}

	/**
	 * Fasst die Ergebnisse der einzelnen Prüfungen in der Klasse 10 zusammen, wenn dort keine Versetzung erfolgt.
	 *
	 * @param input                 die Abschlussinformationen
	 * @param istJahresende         gibt an, ob die Berechnung am Ende des Schuljahres erfolgt und somit Abschlüsse vergeben werden
	 * @param istEESAFeststellbar   gibt an, ob die für den EESA erforderlichen Noten vorhanden sind
	 * @param eesa                  das Ergebnis für den EESA
	 * @param msa                   das Ergebnis für den MSA oder null, wenn dieser in dem Bildungsgang nicht erworben werden kann
	 * @param msaq                  das Ergebnis für die Berechtigung zum Besuch der gymnasialen Oberstufe oder null, wenn der MSA nicht erreicht ist
	 * @param result                das Gesamtergebnis
	 */
	protected setErgebnis10(input: AbschlussFaecher, istJahresende: boolean, istEESAFeststellbar: boolean, eesa: AbschlussErgebnis, msa: AbschlussErgebnis | null, msaq: AbschlussErgebnis | null, result: Abschlussberechnung): void {
		if (msaq !== null) {
			this.setAbschluss10(input, result, msaq.erworben ? SchulabschlussAllgemeinbildend.MSA_Q : SchulabschlussAllgemeinbildend.MSA);
			result.daten.idVersetzungsvermerk = ServiceSek1Abschlussberechnung.getIdVermerk(Versetzungsvermerk.ABSCHLUSS, input.schuljahr);
			ServiceSek1Abschlussberechnung.setNachpruefungsfaecher(result, msaq);
			return;
		}
		if (istJahresende && !istEESAFeststellbar) {
			this.logger.logLn(LogLevel.INFO, "Es wird kein Ergebnis eingetragen, da " + ((msa === null) ? "" : "der MSA nicht erreicht ist und ") + "der EESA nicht festgestellt werden kann.");
			result.istBerechnet = false;
			return;
		}
		if (msa !== null) {
			ServiceSek1Abschlussberechnung.setNachpruefungsfaecher(result, msa);
		}
		if (eesa.erworben) {
			this.setAbschluss10(input, result, SchulabschlussAllgemeinbildend.HA10);
			result.daten.idVersetzungsvermerk = ServiceSek1Abschlussberechnung.getIdVermerk(Versetzungsvermerk.ABSCHLUSS, input.schuljahr);
			return;
		}
		if (result.daten.npFaecher.isEmpty()) {
			ServiceSek1Abschlussberechnung.setNachpruefungsfaecher(result, eesa);
		}
		result.daten.idVersetzungsvermerk = ServiceSek1Abschlussberechnung.getIdVermerk(result.daten.npFaecher.isEmpty() ? Versetzungsvermerk.NICHT_VERSETZT : Versetzungsvermerk.NICHT_VERSETZT_NACHPRUEFUNG, input.schuljahr);
		this.setAbschluss10(input, result, null);
	}

	/**
	 * Setzt den in der Klasse 10 erreichten Abschluss. Ein höherer Abschluss, der bereits zuvor erworben wurde, bleibt zwar erhalten
	 * (§ 21 Abs. 4 APO-S I), wird aber nicht erneut eingetragen, sondern nur im Log angegeben. Dies betrifft auch den ESA, der in der Regel
	 * am Ende der Klasse 9 erworben wird.
	 *
	 * @param input       die Abschlussinformationen
	 * @param result      das Ergebnis, in welchem der Abschluss gesetzt wird
	 * @param abschluss   der aktuell erreichte Abschluss oder null, wenn weder der EESA noch der MSA erreicht wurde
	 */
	protected setAbschluss10(input: AbschlussFaecher, result: Abschlussberechnung, abschluss: SchulabschlussAllgemeinbildend | null): void {
		const bisher: SchulabschlussAllgemeinbildend | null = this.getAbschlussBisher(input);
		if ((bisher !== null) && ((abschluss === null) || (bisher.ordinal() > abschluss.ordinal()))) {
			this.logger.logLn(LogLevel.INFO, "Der bereits erworbene " + ServiceSek1Abschlussberechnung.getBezeichnung(bisher) + " bleibt erhalten (§ 21 Abs. 4 APO-S I) und wird nicht erneut eingetragen.");
		} else
			if (abschluss === null) {
				this.logger.logLn(LogLevel.INFO, "Ein bereits erworbener ESA ist nicht bekannt (§ 40 Abs. 5 APO-S I).");
			}
		if (abschluss !== null) {
			result.daten.idAbschluss = ServiceSek1Abschlussberechnung.getIdAbschluss(abschluss, input.schuljahr);
			result.daten.idAbschlussart = ServiceSek1Abschlussberechnung.ABSCHLUSSART_ERREICHT;
			return;
		}
		result.daten.idAbschlussart = result.daten.npFaecher.isEmpty() ? ServiceSek1Abschlussberechnung.ABSCHLUSSART_OHNE : ServiceSek1Abschlussberechnung.ABSCHLUSSART_NACHPRUEFUNG;
	}

	private static getBezeichnung(abschluss: SchulabschlussAllgemeinbildend): string {
		if (abschluss.ordinal() < SchulabschlussAllgemeinbildend.HA10.ordinal()) {
			return "ESA";
		}
		if (abschluss.ordinal() < SchulabschlussAllgemeinbildend.MSA.ordinal()) {
			return "EESA";
		}
		return (abschluss as unknown === SchulabschlussAllgemeinbildend.MSA as unknown) ? "MSA" : "MSA mit der Berechtigung zum Besuch der gymnasialen Oberstufe";
	}

	/**
	 * Bestimmt den Abschluss der Sekundarstufe I, der bereits vor dem Lernabschnitt erworben wurde. Berechtigungen, die es an der
	 * Schulform nicht gibt, bleiben dabei unberücksichtigt.
	 *
	 * @param input   die Abschlussinformationen
	 *
	 * @return der Abschluss (ESA, EESA oder MSA mit seinen Berechtigungen) oder null, wenn keiner bekannt ist
	 */
	private getAbschlussBisher(input: AbschlussFaecher): SchulabschlussAllgemeinbildend | null {
		const bisher: SchulabschlussAllgemeinbildend | null = SchulabschlussAllgemeinbildend.data().getWertByIDOrNull(input.idAbschlussBisher);
		if ((bisher === null) || (bisher.ordinal() < SchulabschlussAllgemeinbildend.HA9A.ordinal()) || (bisher.ordinal() > SchulabschlussAllgemeinbildend.MSA_Q1.ordinal())) {
			return null;
		}
		if (bisher.ordinal() < SchulabschlussAllgemeinbildend.HA10.ordinal()) {
			return (bisher as unknown === SchulabschlussAllgemeinbildend.HA9A as unknown) ? this.esaOhneBerechtigung : SchulabschlussAllgemeinbildend.HA9;
		}
		return (bisher as unknown === SchulabschlussAllgemeinbildend.HA10_Q as unknown) ? SchulabschlussAllgemeinbildend.HA10 : bisher;
	}

	/**
	 * Übernimmt die möglichen Nachprüfungsfächer in das Gesamtergebnis, sofern es welche gibt.
	 *
	 * @param result     das Gesamtergebnis
	 * @param ergebnis   das Ergebnis der einzelnen Prüfung
	 */
	protected static setNachpruefungsfaecher(result: Abschlussberechnung, ergebnis: AbschlussErgebnis): void {
		const npFaecher: List<string> | null = ergebnis.npFaecher;
		if (npFaecher !== null) {
			result.daten.npFaecher = npFaecher;
		}
	}

	private static getVermerkNichtErreicht(versetzung: AbschlussErgebnis): Versetzungsvermerk {
		return (versetzung.npFaecher === null) ? Versetzungsvermerk.NICHT_VERSETZT : Versetzungsvermerk.NICHT_VERSETZT_NACHPRUEFUNG;
	}

	/**
	 * Bestimmt die ID des Versetzungsvermerks.
	 *
	 * @param vermerk     der Versetzungsvermerk
	 * @param schuljahr   das Schuljahr
	 *
	 * @return die ID oder null, wenn der Vermerk in dem Schuljahr nicht gültig ist
	 */
	protected static getIdVermerk(vermerk: Versetzungsvermerk, schuljahr: number): number | null {
		const eintrag: VersetzungsvermerkKatalogEintrag | null = vermerk.daten(schuljahr);
		return (eintrag === null) ? null : eintrag.id;
	}

	private static getIdAbschluss(abschluss: SchulabschlussAllgemeinbildend, schuljahr: number): number | null {
		const eintrag: SchulabschlussAllgemeinbildendKatalogEintrag | null = abschluss.daten(schuljahr);
		return (eintrag === null) ? null : eintrag.id;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.sek1.ServiceSek1Abschlussberechnung';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.abschluss.sek1.ServiceSek1Abschlussberechnung', 'de.svws_nrw.core.Service'].includes(name);
	}

	public static readonly class = new Class<ServiceSek1Abschlussberechnung>('de.svws_nrw.core.abschluss.sek1.ServiceSek1Abschlussberechnung');

}

export function cast_de_svws_nrw_core_abschluss_sek1_ServiceSek1Abschlussberechnung(obj: unknown): ServiceSek1Abschlussberechnung {
	return obj as ServiceSek1Abschlussberechnung;
}
