import { JavaObject } from '../../../java/lang/JavaObject';
import { JavaInteger } from '../../../java/lang/JavaInteger';
import { IllegalStateException } from '../../../java/lang/IllegalStateException';
import { SchuldateiEintrag } from '../../../schulen/v1/data/SchuldateiEintrag';
import { NumberFormatException } from '../../../java/lang/NumberFormatException';
import { SchuldateiOrganisationseinheit } from '../../../schulen/v1/data/SchuldateiOrganisationseinheit';
import { Class } from '../../../java/lang/Class';
import { JavaString } from '../../../java/lang/JavaString';
import { IllegalArgumentException } from '../../../java/lang/IllegalArgumentException';
import type { Comparator } from '../../../java/util/Comparator';

export class SchuldateiUtils extends JavaObject {

	/**
	 * Das Anfangs-Schuljahr in einem Zeitraum, der abgibt, dass der Wert schon immer gültig war
	 */
	public static readonly _immerGueltigAb: number = 1980;

	/**
	 * Das End-Schuljahr in einem Zeitraum, der abgibt, dass der Wert in seiner Gültigkeit noch nicht eingeschränkt ist
	 */
	public static readonly _immerGueltigBis: number = 9999;

	/**
	 * Die Art der Organisationseinheit für Testschulen
	 */
	private static readonly _oeartTestschule: string = "15";

	/**
	 * Die Eigenschaft einer Organisationseinheit, die eine SVWS-Testschule kennzeichnet
	 */
	private static readonly _eigenschaftTestschuleSVWS: string = "14";

	/**
	 * Die kleinste Schulnummer der SVWS-Testschulen
	 */
	private static readonly _schulnummerTestschulenSVWSMin: number = 593001;

	/**
	 * Die größte Schulnummer der SVWS-Testschulen
	 */
	private static readonly _schulnummerTestschulenSVWSMax: number = 593018;

	/**
	 * Der Comparator zur Sortierung der Zeiträume gueltigab - gueltigbis in absteigender Reihenfolge
	 */
	public static readonly _comparatorSchuldateieintragZeitraumDescending: Comparator<SchuldateiEintrag> = { compare: (a: SchuldateiEintrag, b: SchuldateiEintrag) => {
		const cmp: number = SchuldateiUtils.compareBeginn(b.gueltigab, a.gueltigab);
		if (cmp === 0) {
			return SchuldateiUtils.compare(b.gueltigbis, a.gueltigbis);
		}
		return cmp;
	} };


	private constructor() {
		super();
		throw new IllegalStateException("Instantiation not allowed");
	}

	/**
	 * Prüft, ob der Text nur aus Ziffern besteht. Dies wird vor dem Umwandeln geprüft, da JavaScript auch Texte wie "2025x" oder " 01" umwandelt
	 * und das transpilierte Programm sich sonst anders als Java verhält.
	 *
	 * @param text   der Text
	 *
	 * @return true, wenn der Text nicht leer ist, höchstens neun Zeichen hat und nur aus Ziffern besteht
	 */
	private static isZahl(text: string): boolean {
		if (JavaString.isEmpty(text) || (text.length > 9)) {
			return false;
		}
		for (let i: number = 0; i < text.length; i++) {
			if (JavaString.indexOf("0123456789", text.substring(i, i + 1)) < 0) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Wandelt das übergebene Datum als String mit dem Format 'DD.MM.YYYY' in ein
	 * Integer mit den Angaben für Tag, Monat und Jahr um.
	 *
	 * @param date   das Datum als String
	 *
	 * @return das umgewandelte Datum
	 *
	 * @throws IllegalArgumentException falls der String sich nicht parsen lässt oder
	 *     die Datumsangabe fehlerhaft ist
	 */
	private static splitDate(date: string): Array<number> {
		const posFirst: number = JavaString.indexOf(date, ".");
		const posSecond: number = (posFirst < 0) ? -1 : JavaString.indexOf(date, ".", posFirst + 1);
		if ((posFirst < 0) || (posSecond < 0) || (JavaString.indexOf(date, ".", posSecond + 1) >= 0)) {
			throw new IllegalArgumentException("Der Datumswert '" + date + "' ist fehlerhaft.");
		}
		const dmy: Array<string> = [date.substring(0, posFirst), date.substring(posFirst + 1, posSecond), date.substring(posSecond + 1)];
		if (!SchuldateiUtils.isZahl(dmy[0]) || !SchuldateiUtils.isZahl(dmy[1]) || !SchuldateiUtils.isZahl(dmy[2])) {
			throw new IllegalArgumentException("Der Datumswert '" + date + "' ist fehlerhaft.");
		}
		try {
			const result: Array<number> = Array(3).fill(0);
			result[0] = JavaInteger.parseInt(dmy[0]);
			if ((result[0] < 1) || (result[0] > 31)) {
				throw new NumberFormatException("Die Angabe des Tages ist fehlerhaft.");
			}
			result[1] = JavaInteger.parseInt(dmy[1]);
			if ((result[1] < 1) || (result[1] > 12)) {
				throw new NumberFormatException("Die Angabe des Monats ist fehlerhaft.");
			}
			result[2] = JavaInteger.parseInt(dmy[2]);
			return result;
		} catch (nfe: any) {
			throw new IllegalArgumentException("Der Datumswert '" + date + "' ist fehlerhaft.");
		}
	}

	/**
	 * Ermittlung des Schuljahres in der Zeitpunkt des angegebenen Datumstrings liegt
	 *
	 * @param date		das Datum als String
	 *
	 * @return @NotNull INTEGER  das Schuljahr. 1980 für gilt seit immer (jahr .lte. 1980), 9999 gilt für immer (Jahr .gte. 3000), sonst das Schuljahr
	 *
	 * @throws IllegalArgumentException im Fehlerfall
	 */
	public static schuljahrAusDatum(date: string): number {
		const dmy: Array<number> = SchuldateiUtils.splitDate(date);
		let jahr: number = dmy[2];
		if (dmy[1] < 8) {
			jahr--;
		}
		return jahr;
	}

	/**
	 * Ermittelt das Schuljahr, in dem die Gültigkeit beginnt. Eine leere Angabe (null oder ein leerer Text) bedeutet,
	 * dass der Wert schon immer gültig war.
	 *
	 * @param gueltigab   der Beginn der Gültigkeit als String in der Form 'DD.MM.YYYY'
	 *
	 * @return das Schuljahr oder {@link #_immerGueltigAb}, wenn der Beginn nicht eingeschränkt ist
	 *
	 * @throws IllegalArgumentException   falls die Angabe nicht leer ist und das Datum fehlerhaft ist
	 */
	public static schuljahrAusGueltigAb(gueltigab: string | null): number {
		if ((gueltigab === null) || JavaString.isBlank(gueltigab)) {
			return SchuldateiUtils._immerGueltigAb;
		}
		return SchuldateiUtils.schuljahrAusDatum(gueltigab);
	}

	/**
	 * Ermittelt das Schuljahr, in dem die Gültigkeit endet. Eine leere Angabe (null oder ein leerer Text) bedeutet,
	 * dass die Gültigkeit noch nicht eingeschränkt ist.
	 *
	 * @param gueltigbis   das Ende der Gültigkeit als String in der Form 'DD.MM.YYYY'
	 *
	 * @return das Schuljahr oder {@link #_immerGueltigBis}, wenn das Ende nicht eingeschränkt ist
	 *
	 * @throws IllegalArgumentException   falls die Angabe nicht leer ist und das Datum fehlerhaft ist
	 */
	public static schuljahrAusGueltigBis(gueltigbis: string | null): number {
		if ((gueltigbis === null) || JavaString.isBlank(gueltigbis)) {
			return SchuldateiUtils._immerGueltigBis;
		}
		return SchuldateiUtils.schuljahrAusDatum(gueltigbis);
	}

	/**
	 * Ermittlung des Schuljahres in dem der Zeitpunkt des angegebenen Datumstrings liegt
	 * Wenn die Gültigkeit von Katalogeinträgen innerhalb eines Schuljahres wechseln, so ist der alte Eintrag
	 * bis zum Ende des Schuljahres gültig und der neue Eintrag erst ab kommenden Schuljahr.
	 * Eintrag1: "gueltigab": "01.01.1970",	"gueltigbis": "07.03.2022"
	 * Eintrag2: "gueltigab": "08.03.2022",	"gueltigbis": "31.12.9999"
	 * Eintrag1 ist dann in den Schuljahren bis 2021 gültig und Eintrag2 ab Schuljahr 2022.
	 *
	 * Ein Eintrag, der nur eine Gültigkeit innerhalb eines Schuljahres hat wird verworfen.
	 *
	 *
	 * @param ab		das gueltigab Datum als String, null oder ein leerer Text bedeuten, dass der Wert schon immer gültig war
	 *
	 * @return @NotNull INTEGER  , 9999 gilt für immer (Jahr .gte. 3000), sonst das Schuljahr
	 *
	 * @throws IllegalArgumentException im Fehlerfall
	 */
	public static schuljahrGueltigAb(ab: string | null): number {
		if ((ab === null) || JavaString.isBlank(ab)) {
			return SchuldateiUtils._immerGueltigAb;
		}
		const dmyAb: Array<number> = SchuldateiUtils.splitDate(ab);
		let jahrAb: number = dmyAb[2];
		if ((dmyAb[1] > 8) || ((dmyAb[1] === 8) && (dmyAb[0] > 1))) {
			jahrAb++;
		}
		return jahrAb;
	}

	/**
	 * Ermittlung des Schuljahres in der Zeitpunkt des angegebenen Datumstrings liegt
	 * Wenn die Gültigkeit von Katalogeinträgen innerhalb eines Schuljahres wechseln, so ist der alte Eintrag
	 * bis zum Ende des Schuljahres gültig und der neue Eintrag erst ab kommenden Schuljahr.
	 * Eintrag1: "gueltigab": "01.01.1970",	"gueltigbis": "07.03.2022"
	 * Eintrag2: "gueltigab": "08.03.2022",	"gueltigbis": "31.12.9999"
	 * Eintrag1 ist dann in den Schuljahren bis 2021 gültig und Eintrag2 ab Schuljahr 2022.
	 *
	 * Ein Eintrag, der nur eine Gültigkeit innerhalb eines Schuljahres hat wird verworfen.
	 *
	 *
	 * @param bis		das gueltigbis Datum als String, null oder ein leerer Text bedeuten, dass die Gültigkeit nicht eingeschränkt ist
	 *
	 * @return @NotNull INTEGER  , 9999 gilt für immer (Jahr .gte. 3000), sonst das Schuljahr
	 *
	 * @throws IllegalArgumentException im Fehlerfall
	 */
	public static schuljahrGueltigBis(bis: string | null): number {
		return SchuldateiUtils.schuljahrAusGueltigBis(bis);
	}

	/**
	 * Gibt den Vergleichswert der beiden Beginn-Daten (gueltigab) wie bei einem Comparator zurück. Ein fehlender oder leerer
	 * Beginn bedeutet, dass der Wert schon immer gültig war, und gilt daher als frühestmögliches Datum.
	 * Die Strings werden in der Form 'DD.MM.YYYY' erwartet.
	 *
	 * @param a   der Beginn a
	 * @param b   der Beginn b
	 *
	 * @return -1,0,1  wie beim Comparator
	 *
	 * @throws IllegalArgumentException wenn die Datumsangaben fehlerhaft sind
	 */
	public static compareBeginn(a: string | null, b: string | null): number {
		if ((a === null) || JavaString.isBlank(a)) {
			return ((b === null) || JavaString.isBlank(b)) ? 0 : -1;
		}
		if ((b === null) || JavaString.isBlank(b)) {
			return 1;
		}
		return SchuldateiUtils.compare(a, b);
	}

	/**
	 * Prüft, ob ein Ende (gueltigbis) vor einem Beginn (gueltigab) liegt. Ein fehlendes oder leeres Ende bedeutet, dass die Gültigkeit
	 * nicht eingeschränkt ist, ein fehlender oder leerer Beginn, dass der Wert schon immer gültig war. In beiden Fällen liegt das Ende
	 * nicht vor dem Beginn.
	 *
	 * @param ende     das Ende (gueltigbis) im Format 'DD.MM.YYYY'
	 * @param beginn   der Beginn (gueltigab) im Format 'DD.MM.YYYY'
	 *
	 * @return true, wenn das Ende vor dem Beginn liegt
	 *
	 * @throws IllegalArgumentException wenn die Datumsangaben fehlerhaft sind
	 */
	public static istEndeVorBeginn(ende: string | null, beginn: string | null): boolean {
		if ((ende === null) || JavaString.isBlank(ende) || (beginn === null) || JavaString.isBlank(beginn)) {
			return false;
		}
		return SchuldateiUtils.istFrueher(ende, beginn);
	}

	/**
	 * Prüft, ob das Datum a früher liegt als das Datum b. Es wird eine Datumsangabe der Form
	 * 'DD.MM.YYYY' erwartet,
	 *
	 * @param a   das Datum a
	 * @param b   das Datum b
	 *
	 * @return true, wenn es früher liegt
	 *
	 * @throws IllegalArgumentException wenn die Datumsangaben fehlerhaft sind
	 */
	public static istFrueher(a: string | null, b: string | null): boolean {
		if ((a === null) || (JavaString.isBlank(a))) {
			return false;
		}
		if ((b === null) || (JavaString.isBlank(b))) {
			return true;
		}
		const dmyA: Array<number> = SchuldateiUtils.splitDate(a);
		const dmyB: Array<number> = SchuldateiUtils.splitDate(b);
		let cmp: number = JavaInteger.compare(dmyA[2], dmyB[2]);
		if (cmp < 0) {
			return true;
		}
		if (cmp > 0) {
			return false;
		}
		cmp = JavaInteger.compare(dmyA[1], dmyB[1]);
		if (cmp < 0) {
			return true;
		}
		if (cmp > 0) {
			return false;
		}
		cmp = JavaInteger.compare(dmyA[0], dmyB[0]);
		return (cmp < 0);
	}

	/**
	 * Gibt den Vergleichswert der beiden Daten wie bei einem Comparator zurück
	 * Die Strings werden in der Form 'DD.MM.YYYY' erwartet
	 *
	 * @param a   das Datum a
	 * @param b   das Datum b
	 *
	 * @return -1,0,1  wie beim Comparator
	 *
	 * @throws IllegalArgumentException wenn die Datumsangaben fehlerhaft sind
	 */
	public static compare(a: string | null, b: string | null): number {
		if ((a === null) || (JavaString.isBlank(a))) {
			return ((b === null) || JavaString.isBlank(b)) ? 0 : 1;
		}
		if ((b === null) || (JavaString.isBlank(b))) {
			return -1;
		}
		const dmyA: Array<number> = SchuldateiUtils.splitDate(a);
		const dmyB: Array<number> = SchuldateiUtils.splitDate(b);
		let cmp: number = JavaInteger.compare(dmyA[2], dmyB[2]);
		if (cmp !== 0) {
			return cmp;
		}
		cmp = JavaInteger.compare(dmyA[1], dmyB[1]);
		if (cmp !== 0) {
			return cmp;
		}
		return JavaInteger.compare(dmyA[0], dmyB[0]);
	}

	/**
	 * Prüft, ob der Schuldatei-Eintrag in mindestens einem Teil des angebenen Schuljahres gültig ist oder nicht.
	 *
	 * @param schuljahr   das Schuljahr
	 * @param eintrag     der Eintrag
	 *
	 * @return true, wenn der Eintrag in dem Schuljahr gültig ist.
	 *
	 * @throws IllegalArgumentException falls die Formatierung der Datumswerte im Schuldatei-Eintrag fehlerhaft sind
	 */
	public static pruefeSchuljahr(schuljahr: number, eintrag: SchuldateiEintrag): boolean {
		if ((eintrag.gueltigab !== null) && (!JavaString.isBlank(eintrag.gueltigab))) {
			const dmy: Array<number> = SchuldateiUtils.splitDate(eintrag.gueltigab);
			if (!((dmy[2] <= schuljahr) || ((dmy[2] === (schuljahr + 1)) && (dmy[1] < 8)))) {
				return false;
			}
		}
		if ((eintrag.gueltigbis !== null) && (!JavaString.isBlank(eintrag.gueltigbis))) {
			const dmy: Array<number> = SchuldateiUtils.splitDate(eintrag.gueltigbis);
			if (!((dmy[2] >= (schuljahr + 1)) || ((dmy[2] === schuljahr) && (dmy[1] > 7)))) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Prüft, ob zwei SchuldateiEintrag zeitliche Überlappung haben
	 * Keine zeitliche Überlappung liegt vor
	 * |----1a----|                 |----1b----|
	 *               |----2----|
	 * keine Überlappung bei:  (1.bis kleiner 2.ab || 2.bis kleiner 1.ab)
	 *       Überlappung bei: !(1.bis kleiner 2.ab || 2.bis kleiner 1.ab)
	 *
	 * @param eintrag1		der eine Eintrag
	 * @param eintrag2		der andere Eintrag
	 *
	 * @return				ob die Einträge überlappend sind
	 */
	public static pruefeUeberlappung(eintrag1: SchuldateiEintrag, eintrag2: SchuldateiEintrag): boolean {
		return !(SchuldateiUtils.istEndeVorBeginn(eintrag1.gueltigbis, eintrag2.gueltigab) || SchuldateiUtils.istEndeVorBeginn(eintrag2.gueltigbis, eintrag1.gueltigab));
	}

	/**
	 * Prüft, ob die Schulnummer zu einer Schule in NRW gehört, die wie eine öffentliche Schule oder Ersatzschule
	 * in NRW behandelt wird. Dies sind die Schulnummern von 100000 bis 199999 und die Schulnummern der
	 * SVWS-Testschulen (siehe {@link #istTestschuleSVWS(SchuldateiOrganisationseinheit, int)}).
	 *
	 * @param schulnummer   die Schulnummer
	 *
	 * @return true, wenn es sich um die Schulnummer einer Schule in NRW handelt, und ansonsten false
	 */
	public static istSchulnummerSchuleNRW(schulnummer: string | null): boolean {
		if ((schulnummer === null) || (schulnummer.length !== 6) || !SchuldateiUtils.isZahl(schulnummer)) {
			return false;
		}
		if (schulnummer.startsWith("1")) {
			return true;
		}
		const nummer: number = JavaInteger.parseInt(schulnummer);
		return (nummer >= SchuldateiUtils._schulnummerTestschulenSVWSMin) && (nummer <= SchuldateiUtils._schulnummerTestschulenSVWSMax);
	}

	/**
	 * Prüft, ob die Schulnummer zu einer sonstigen Schule gehört, also einer Schule außerhalb von NRW oder einer
	 * sonstigen Herkunft. Dies sind die sechsstelligen Schulnummern, die mit der Ziffer 9 beginnen.
	 *
	 * @param schulnummer   die Schulnummer
	 *
	 * @return true, wenn es sich um die Schulnummer einer sonstigen Schule handelt, und ansonsten false
	 */
	public static istSchulnummerSonstigeSchule(schulnummer: string | null): boolean {
		return (schulnummer !== null) && (schulnummer.length === 6) && SchuldateiUtils.isZahl(schulnummer) && schulnummer.startsWith("9");
	}

	/**
	 * Prüft, ob die Organisationseinheit eine Testschule ist, welche in dem angegebenen Schuljahr die Eigenschaft
	 * "Testschule SVWS" hat.
	 *
	 * @param oe          die Organisationseinheit
	 * @param schuljahr   das Schuljahr
	 *
	 * @return true, wenn es sich um eine SVWS-Testschule handelt, und ansonsten false
	 *
	 * @throws IllegalArgumentException falls die Formatierung der Datumswerte bei den Eigenschaften fehlerhaft ist
	 */
	public static istTestschuleSVWS(oe: SchuldateiOrganisationseinheit, schuljahr: number): boolean {
		if (!JavaObject.equalsTranspiler(SchuldateiUtils._oeartTestschule, (oe.oeart))) {
			return false;
		}
		for (const eigenschaft of oe.oeEigenschaften) {
			if (JavaObject.equalsTranspiler(SchuldateiUtils._eigenschaftTestschuleSVWS, (eigenschaft.eigenschaft)) && SchuldateiUtils.pruefeSchuljahr(schuljahr, eigenschaft)) {
				return true;
			}
		}
		return false;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.schulen.v1.utils.SchuldateiUtils';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.schulen.v1.utils.SchuldateiUtils'].includes(name);
	}

	public static readonly class = new Class<SchuldateiUtils>('de.svws_nrw.schulen.v1.utils.SchuldateiUtils');

}

export function cast_de_svws_nrw_schulen_v1_utils_SchuldateiUtils(obj: unknown): SchuldateiUtils {
	return obj as SchuldateiUtils;
}
