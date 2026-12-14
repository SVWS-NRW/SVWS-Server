package de.svws_nrw.schulen.v1.utils;

import java.util.Comparator;

import de.svws_nrw.schulen.v1.data.SchuldateiEintrag;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheit;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitEigenschaft;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse enthält allgemeine Hilfsmethoden für die Manager der Schuldatei
 */
public final class SchuldateiUtils {

	private SchuldateiUtils() {
		throw new IllegalStateException("Instantiation not allowed");
	}


	/** Das Anfangs-Schuljahr in einem Zeitraum, der abgibt, dass der Wert schon immer gültig war */
	public static final int _immerGueltigAb = 1980;

	/** Das End-Schuljahr in einem Zeitraum, der abgibt, dass der Wert in seiner Gültigkeit noch nicht eingeschränkt ist */
	public static final int _immerGueltigBis = 9999;


	/** Die Art der Organisationseinheit für Testschulen */
	private static final @NotNull String _oeartTestschule = "15";

	/** Die Eigenschaft einer Organisationseinheit, die eine SVWS-Testschule kennzeichnet */
	private static final @NotNull String _eigenschaftTestschuleSVWS = "14";

	/** Die kleinste Schulnummer der SVWS-Testschulen */
	private static final int _schulnummerTestschulenSVWSMin = 593001;

	/** Die größte Schulnummer der SVWS-Testschulen */
	private static final int _schulnummerTestschulenSVWSMax = 593018;


	/** Der Comparator zur Sortierung der Zeiträume gueltigab - gueltigbis in absteigender Reihenfolge*/
	public static final @NotNull Comparator<SchuldateiEintrag> _comparatorSchuldateieintragZeitraumDescending =
			(final @NotNull SchuldateiEintrag a, final @NotNull SchuldateiEintrag b) -> {
				final int cmp = SchuldateiUtils.compareBeginn(b.gueltigab, a.gueltigab);
				if (cmp == 0) {
					return SchuldateiUtils.compare(b.gueltigbis, a.gueltigbis);
				}
				return cmp;
			};


	/**
	 * Prüft, ob der Text nur aus Ziffern besteht. Dies wird vor dem Umwandeln geprüft, da JavaScript auch Texte wie "2025x" oder " 01" umwandelt
	 * und das transpilierte Programm sich sonst anders als Java verhält.
	 *
	 * @param text   der Text
	 *
	 * @return true, wenn der Text nicht leer ist, höchstens neun Zeichen hat und nur aus Ziffern besteht
	 */
	private static boolean isZahl(final @NotNull String text) {
		if (text.isEmpty() || (text.length() > 9)) {
			return false;
		}
		for (int i = 0; i < text.length(); i++) {
			if ("0123456789".indexOf(text.substring(i, i + 1)) < 0) {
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
	private static @NotNull int[] splitDate(final @NotNull String date) throws IllegalArgumentException {
		// Es wird bewusst kein split mit einem regulären Ausdruck verwendet, da der Transpiler dies in JavaScript nicht gleichwertig umsetzt
		final int posFirst = date.indexOf(".");
		final int posSecond = (posFirst < 0) ? -1 : date.indexOf(".", posFirst + 1);
		if ((posFirst < 0) || (posSecond < 0) || (date.indexOf(".", posSecond + 1) >= 0)) {
			throw new IllegalArgumentException("Der Datumswert '" + date + "' ist fehlerhaft.");
		}
		final @NotNull String @NotNull [] dmy = new String[] { date.substring(0, posFirst), date.substring(posFirst + 1, posSecond), date.substring(posSecond + 1) };
		if (!isZahl(dmy[0]) || !isZahl(dmy[1]) || !isZahl(dmy[2])) {
			throw new IllegalArgumentException("Der Datumswert '" + date + "' ist fehlerhaft.");
		}
		try {
			final @NotNull int[] result = new int[3];
			result[0] = Integer.parseInt(dmy[0]);
			if ((result[0] < 1) || (result[0] > 31)) {
				throw new NumberFormatException("Die Angabe des Tages ist fehlerhaft.");
			}
			result[1] = Integer.parseInt(dmy[1]);
			if ((result[1] < 1) || (result[1] > 12)) {
				throw new NumberFormatException("Die Angabe des Monats ist fehlerhaft.");
			}
			result[2] = Integer.parseInt(dmy[2]);
			return result;
		} catch (@SuppressWarnings("unused") final NumberFormatException nfe) {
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
	public static @NotNull Integer schuljahrAusDatum(final @NotNull String date) throws IllegalArgumentException {
		final @NotNull int[] dmy = splitDate(date);
		int jahr = dmy[2];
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
	public static int schuljahrAusGueltigAb(final String gueltigab) throws IllegalArgumentException {
		if ((gueltigab == null) || gueltigab.isBlank()) {
			return _immerGueltigAb;
		}
		return schuljahrAusDatum(gueltigab);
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
	public static int schuljahrAusGueltigBis(final String gueltigbis) throws IllegalArgumentException {
		if ((gueltigbis == null) || gueltigbis.isBlank()) {
			return _immerGueltigBis;
		}
		return schuljahrAusDatum(gueltigbis);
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
	public static @NotNull Integer schuljahrGueltigAb(final String ab) throws IllegalArgumentException {
		if ((ab == null) || ab.isBlank()) {
			return _immerGueltigAb;
		}
		final @NotNull int[] dmyAb = splitDate(ab);
		int jahrAb = dmyAb[2];
		if ((dmyAb[1] > 8) || ((dmyAb[1] == 8) && (dmyAb[0] > 1))) { //alle Tage nach dem 01.08. eines Jahres -> Wechsel im Schuljahr -> gilt erst ab nächstem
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
	public static @NotNull Integer schuljahrGueltigBis(final String bis) throws IllegalArgumentException {
		return schuljahrAusGueltigBis(bis);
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
	public static int compareBeginn(final String a, final String b) throws IllegalArgumentException {
		if ((a == null) || a.isBlank()) {
			return ((b == null) || b.isBlank()) ? 0 : -1;
		}
		if ((b == null) || b.isBlank()) {
			return 1;
		}
		return compare(a, b);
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
	public static boolean istEndeVorBeginn(final String ende, final String beginn) throws IllegalArgumentException {
		if ((ende == null) || ende.isBlank() || (beginn == null) || beginn.isBlank()) {
			return false;
		}
		return istFrueher(ende, beginn);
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
	public static boolean istFrueher(final String a, final String b) throws IllegalArgumentException {
		// Wenn a leer ist, dann wird a als unendlich spät angesehen => nicht früher
		if ((a == null) || (a.isBlank())) {
			return false;
		}
		// Wenn b leer ist, dann wird b als unendlich spät angesehen, und außerdem ist a nicht leer => früher
		if ((b == null) || (b.isBlank())) {
			return true;
		}
		final @NotNull int[] dmyA = splitDate(a);
		final @NotNull int[] dmyB = splitDate(b);
		int cmp = Integer.compare(dmyA[2], dmyB[2]);
		if (cmp < 0) {
			return true;
		}
		if (cmp > 0) {
			return false;
		}
		cmp = Integer.compare(dmyA[1], dmyB[1]);
		if (cmp < 0) {
			return true;
		}
		if (cmp > 0) {
			return false;
		}
		cmp = Integer.compare(dmyA[0], dmyB[0]);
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
	public static int compare(final String a, final String b) throws IllegalArgumentException {
		// Wenn a leer ist, dann wird a als unendlich spät angesehen => nicht früher, außer b ist ebenfalls leer => gleich
		if ((a == null) || (a.isBlank())) {
			return ((b == null) || b.isBlank()) ? 0 : 1;
		}
		// Wenn b leer ist, dann wird b als unendlich spät angesehen, und außerdem ist a nicht leer => früher
		if ((b == null) || (b.isBlank())) {
			return -1;
		}
		final @NotNull int[] dmyA = splitDate(a);
		final @NotNull int[] dmyB = splitDate(b);
		int cmp = Integer.compare(dmyA[2], dmyB[2]);
		if (cmp != 0) {
			return cmp;
		}
		cmp = Integer.compare(dmyA[1], dmyB[1]);
		if (cmp != 0) {
			return cmp;
		}
		return Integer.compare(dmyA[0], dmyB[0]);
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
	public static boolean pruefeSchuljahr(final int schuljahr, final @NotNull SchuldateiEintrag eintrag) throws IllegalArgumentException {
		if ((eintrag.gueltigab != null) && (!eintrag.gueltigab.isBlank())) {
			final @NotNull int[] dmy = splitDate(eintrag.gueltigab);
			if (!((dmy[2] <= schuljahr) || ((dmy[2] == (schuljahr + 1)) && (dmy[1] < 8)))) {
				return false;
			}
		}
		if ((eintrag.gueltigbis != null) && (!eintrag.gueltigbis.isBlank())) {
			final @NotNull int[] dmy = splitDate(eintrag.gueltigbis);
			if (!((dmy[2] >= (schuljahr + 1)) || ((dmy[2] == schuljahr) && (dmy[1] > 7)))) {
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
	public static boolean pruefeUeberlappung(final @NotNull SchuldateiEintrag eintrag1, final @NotNull SchuldateiEintrag eintrag2) {
		return !(istEndeVorBeginn(eintrag1.gueltigbis, eintrag2.gueltigab) || istEndeVorBeginn(eintrag2.gueltigbis, eintrag1.gueltigab));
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
	public static boolean istSchulnummerSchuleNRW(final String schulnummer) {
		if ((schulnummer == null) || (schulnummer.length() != 6) || !isZahl(schulnummer)) {
			return false;
		}
		if (schulnummer.startsWith("1")) {
			return true;
		}
		final int nummer = Integer.parseInt(schulnummer);
		return (nummer >= _schulnummerTestschulenSVWSMin) && (nummer <= _schulnummerTestschulenSVWSMax);
	}


	/**
	 * Prüft, ob die Schulnummer zu einer sonstigen Schule gehört, also einer Schule außerhalb von NRW oder einer
	 * sonstigen Herkunft. Dies sind die sechsstelligen Schulnummern, die mit der Ziffer 9 beginnen.
	 *
	 * @param schulnummer   die Schulnummer
	 *
	 * @return true, wenn es sich um die Schulnummer einer sonstigen Schule handelt, und ansonsten false
	 */
	public static boolean istSchulnummerSonstigeSchule(final String schulnummer) {
		return (schulnummer != null) && (schulnummer.length() == 6) && isZahl(schulnummer) && schulnummer.startsWith("9");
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
	public static boolean istTestschuleSVWS(final @NotNull SchuldateiOrganisationseinheit oe, final int schuljahr) throws IllegalArgumentException {
		if (!_oeartTestschule.equals(oe.oeart)) {
			return false;
		}
		for (final @NotNull SchuldateiOrganisationseinheitEigenschaft eigenschaft : oe.oeEigenschaften) {
			if (_eigenschaftTestschuleSVWS.equals(eigenschaft.eigenschaft) && pruefeSchuljahr(schuljahr, eigenschaft)) {
				return true;
			}
		}
		return false;
	}

}
