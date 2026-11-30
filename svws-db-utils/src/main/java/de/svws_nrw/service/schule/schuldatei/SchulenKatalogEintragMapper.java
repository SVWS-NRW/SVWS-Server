package de.svws_nrw.service.schule.schuldatei;

import java.util.List;

import de.svws_nrw.core.data.schule.SchulenKatalogEintrag;
import de.svws_nrw.schulen.v1.data.SchuldateiEintrag;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheit;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitAdresse;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitErreichbarkeit;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitMerkmal;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitSchulform;
import de.svws_nrw.schulen.v1.utils.SchuldateiUtils;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse erstellt aus einer Organisationseinheit der Schuldatei (Art Schule) einen Eintrag des Schulen-Kataloges
 * ({@link SchulenKatalogEintrag}) im Aufbau des Schulverzeichnisses (CSV-Datei). Felder, für die es in
 * der Schuldatei keine Entsprechung gibt, sind null. Leere Angaben sind wie beim Einlesen der CSV-Datei null.
 */
final class SchulenKatalogEintragMapper {

	/** Der Schlüssel der Erreichbarkeit E-Mail */
	private static final String CODEKEY_EMAIL = "01";

	/** Der Schlüssel der Erreichbarkeit Festnetz */
	private static final String CODEKEY_TELEFON = "02";

	/** Der Schlüssel der Erreichbarkeit Fax */
	private static final String CODEKEY_FAX = "04";

	/** Der Schlüssel der Erreichbarkeit Webadresse */
	private static final String CODEKEY_URL = "09";

	/** Das Länderkennzeichen von Nordrhein-Westfalen am Beginn des Regionalschlüssels der Schuldatei */
	private static final String PREFIX_REGIONALSCHLUESSEL = "05";

	/** Der Merkmal-Schlüssel des Verbundes */
	private static final int MERKMAL_VERBUND = 35;

	/** Der Merkmal-Schlüssel der Schulgliederung */
	private static final int MERKMAL_SCHULGLIEDERUNG = 37;

	/** Der Merkmal-Schlüssel des Ganztagsbetriebes */
	private static final int MERKMAL_GANZTAGSBETRIEB = 32;

	/** Der Merkmal-Schlüssel des Förderschwerpunktes */
	private static final int MERKMAL_FOERDERSCHWERPUNKT = 30;

	/**
	 * Prüft, ob die Schule in dem Schuljahr besteht, d.h. sie ist nicht vor dem Beginn des Schuljahres aufgelöst und nicht erst nach dem
	 * Ende des Schuljahres errichtet worden. Ein fehlerhaftes Datum führt dazu, dass die Schule nicht berücksichtigt wird.
	 *
	 * @param oe          die Organisationseinheit
	 * @param schuljahr   das Schuljahr
	 *
	 * @return true, wenn die Schule in dem Schuljahr besteht
	 */
	static boolean isActive(final @NotNull SchuldateiOrganisationseinheit oe, final int schuljahr) {
		try {
			return !SchuldateiUtils.istEndeVorBeginn(oe.aufloesung, "01.08." + schuljahr) && !SchuldateiUtils.istEndeVorBeginn("31.07." + (schuljahr + 1), oe.errichtung);
		} catch (@SuppressWarnings("unused") final IllegalArgumentException e) {
			return false;
		}
	}


	/**
	 * Erstellt den Eintrag des Schulen-Kataloges.
	 *
	 * @param oe          die Organisationseinheit der Schule
	 * @param schuljahr   das Schuljahr, für das Adresse, Schulform und Merkmale bestimmt werden
	 *
	 * @return der Eintrag
	 */
	static @NotNull SchulenKatalogEintrag map(final @NotNull SchuldateiOrganisationseinheit oe, final int schuljahr) {
		final SchulenKatalogEintrag e = new SchulenKatalogEintrag();
		e.SchulNr = oe.schulnummer;
		e.ABez1 = text(oe.amtsbez1);
		e.ABez2 = text(oe.amtsbez2);
		e.ABez3 = text(oe.amtsbez3);
		// Anschrift
		final SchuldateiOrganisationseinheitAdresse adresse = SchuldateiOrganisationseinheitUtils.findAnschrift(SchuldateiOrganisationseinheitUtils.getValidAdressen(oe, schuljahr));
		if (adresse != null) {
			e.RegSchl = text(toRegionalschluessel(adresse.regionalschluessel));
			e.KoRe = adresse.koordinaterechtswert;
			e.KoHo = adresse.koordinatehochwert;
			e.PLZ = text(adresse.postleitzahl);
			e.Ort = text(adresse.ort);
			e.Strasse = text(adresse.strasse);
		}
		// Erreichbarkeiten
		final int liegenschaft = (adresse == null) ? 0 : adresse.liegenschaft;
		final String telefon = getErreichbarkeit(oe, CODEKEY_TELEFON, liegenschaft, schuljahr);
		e.TelVorw = text(before(telefon));
		e.Telefon = text(after(telefon));
		final String fax = getErreichbarkeit(oe, CODEKEY_FAX, liegenschaft, schuljahr);
		e.FaxVorw = text(before(fax));
		e.Fax = text(after(fax));
		e.Email = text(getErreichbarkeit(oe, CODEKEY_EMAIL, liegenschaft, schuljahr));
		e.URL = text(getErreichbarkeit(oe, CODEKEY_URL, liegenschaft, schuljahr));
		// Grunddaten
		e.SF = text(getSchulform(oe, "SchulformASD", schuljahr));
		e.Schulart = text(getSchulform(oe, "Schulart", schuljahr));
		e.OeffPri = text(oe.grunddaten.rechtsstatus);
		e.KurzBez = text(oe.grunddaten.kurzbezeichnung);
		e.SchBetrSchl = toInteger(oe.grunddaten.schulbetriebsschluessel);
		e.ArtDerTraegerschaft = text(oe.grunddaten.artdertraegerschaft);
		e.SchultraegerNr = text(oe.grunddaten.schultraegernummer);
		e.Internat = text(oe.grunddaten.internatsbetrieb);
		e.InternatPlaetze = oe.grunddaten.internatsplaetze;
		// Merkmale
		e.Schulgliederung = text(getMerkmalWert(oe, MERKMAL_SCHULGLIEDERUNG, schuljahr));
		e.Ganztagsbetrieb = flag(getMerkmalWert(oe, MERKMAL_GANZTAGSBETRIEB, schuljahr));
		e.FSP = text(getMerkmalWert(oe, MERKMAL_FOERDERSCHWERPUNKT, schuljahr));
		e.Verbund = flag(getMerkmalWert(oe, MERKMAL_VERBUND, schuljahr));
		e.Bus = flag(hasMerkmal(oe, 8, 1, schuljahr));
		e.Stift = hasMerkmal(oe, 34, 20, schuljahr) ? 1 : 0;
		e.OGTS = flag(hasMerkmal(oe, 33, 1, schuljahr));
		e.SELB = flag(hasMerkmal(oe, 26, 1, schuljahr));
		e.SportImAbi = flag(hasMerkmal(oe, 5, 1, schuljahr));
		e.Tal = flag(hasMerkmal(oe, 1, 5, schuljahr));
		e.KonKop = flag(hasMerkmal(oe, 11, 1, schuljahr));
		return e;
	}


	/**
	 * Liefert den Text ohne umgebende Leerzeichen oder null, wenn er leer ist (wie beim Einlesen der CSV-Datei).
	 *
	 * @param value   der Text
	 *
	 * @return der Text oder null
	 */
	private static String text(final String value) {
		return ((value == null) || value.isBlank()) ? null : value.trim();
	}


	/**
	 * Liefert den Wert eines Kennzeichens: der übergebene Wert oder 0, wenn dieser fehlt.
	 *
	 * @param value   der Wert des Merkmals oder null
	 *
	 * @return der Wert des Kennzeichens
	 */
	private static String flag(final String value) {
		return ((value == null) || value.isBlank()) ? "0" : value.trim();
	}


	/**
	 * Liefert 1, wenn das Kennzeichen gesetzt ist, und ansonsten 0.
	 *
	 * @param value   gibt an, ob das Kennzeichen gesetzt ist
	 *
	 * @return der Wert des Kennzeichens
	 */
	private static String flag(final boolean value) {
		return value ? "1" : "0";
	}


	/**
	 * Wandelt den Text in eine Zahl um.
	 *
	 * @param value   der Text
	 *
	 * @return die Zahl oder null, wenn der Text keine Zahl ist
	 */
	private static Integer toInteger(final String value) {
		try {
			return Integer.valueOf(value.trim());
		} catch (@SuppressWarnings("unused") final NumberFormatException e) {
			return null;
		}
	}


	/**
	 * Entfernt das Länderkennzeichen am Beginn des Regionalschlüssels der Schuldatei, wie es in der CSV-Datei des Schulverzeichnisses nicht vorkommt.
	 *
	 * @param value   der Regionalschlüssel der Schuldatei
	 *
	 * @return der Regionalschlüssel im Format der CSV-Datei des Schulverzeichnisses
	 */
	private static String toRegionalschluessel(final String value) {
		return ((value != null) && (value.length() == 8) && value.startsWith(PREFIX_REGIONALSCHLUESSEL)) ? value.substring(PREFIX_REGIONALSCHLUESSEL.length()) : value;
	}


	/**
	 * Liefert den Teil einer Rufnummer vor dem ersten Schrägstrich (Vorwahl) oder null.
	 *
	 * @param number   die Rufnummer oder null
	 *
	 * @return die Vorwahl oder null
	 */
	private static String before(final String number) {
		final int pos = (number == null) ? -1 : number.indexOf('/');
		return (pos < 0) ? null : number.substring(0, pos);
	}


	/**
	 * Liefert den Teil einer Rufnummer nach dem ersten Schrägstrich oder die gesamte Rufnummer, falls diese keine Vorwahl enthält.
	 *
	 * @param number   die Rufnummer oder null
	 *
	 * @return die Rufnummer ohne Vorwahl oder null
	 */
	private static String after(final String number) {
		final int pos = (number == null) ? -1 : number.indexOf('/');
		return (pos < 0) ? number : number.substring(pos + 1);
	}


	/**
	 * Liefert den Wert der Erreichbarkeit. Bevorzugt wird die Erreichbarkeit der Liegenschaft der Anschrift, ansonsten die erste gültige.
	 *
	 * @param oe            die Organisationseinheit
	 * @param codekey       der Schlüssel der Art der Erreichbarkeit
	 * @param liegenschaft  die Liegenschaft der Anschrift
	 * @param schuljahr     das Schuljahr
	 *
	 * @return der Wert oder null
	 */
	private static String getErreichbarkeit(final @NotNull SchuldateiOrganisationseinheit oe, final String codekey, final int liegenschaft, final int schuljahr) {
		String result = null;
		for (final SchuldateiOrganisationseinheitErreichbarkeit erreichbarkeit : oe.erreichbarkeiten) {
			if (!codekey.equals(erreichbarkeit.codekey) || !SchuldateiOrganisationseinheitUtils.isValid(erreichbarkeit, schuljahr)) {
				continue;
			}
			if (erreichbarkeit.liegenschaft == liegenschaft) {
				return erreichbarkeit.codewert;
			}
			if (result == null) {
				result = erreichbarkeit.codewert;
			}
		}
		return result;
	}


	/**
	 * Liefert den in dem Schuljahr gültigen Wert der Schulform bzw. Schulart.
	 *
	 * @param oe          die Organisationseinheit
	 * @param code        der Code der Angabe (Schulform oder Schulart)
	 * @param schuljahr   das Schuljahr
	 *
	 * @return der Wert oder null
	 */
	private static String getSchulform(final @NotNull SchuldateiOrganisationseinheit oe, final String code, final int schuljahr) {
		for (final SchuldateiOrganisationseinheitSchulform schulform : oe.grunddaten.schulform) {
			if (code.equals(schulform.schulformcode) && SchuldateiOrganisationseinheitUtils.isValid((SchuldateiEintrag) schulform, schuljahr)) {
				return schulform.schulformwert;
			}
		}
		return null;
	}


	/**
	 * Liefert den Wert des ersten in dem Schuljahr gültigen Merkmals mit einem Wert oder null.
	 *
	 * @param oe          die Organisationseinheit
	 * @param merkmal     der Schlüssel des Merkmals
	 * @param schuljahr   das Schuljahr
	 *
	 * @return der Wert oder null
	 */
	private static String getMerkmalWert(final @NotNull SchuldateiOrganisationseinheit oe, final int merkmal, final int schuljahr) {
		final List<SchuldateiOrganisationseinheitMerkmal> merkmale = oe.merkmal;
		for (final SchuldateiOrganisationseinheitMerkmal eintrag : merkmale) {
			if ((eintrag.merkmal == merkmal) && !eintrag.wert.isBlank() && SchuldateiOrganisationseinheitUtils.isValid(eintrag, schuljahr)) {
				return eintrag.wert;
			}
		}
		return null;
	}


	/**
	 * Prüft, ob das Merkmal mit dem Attribut in dem Schuljahr gültig ist.
	 *
	 * @param oe          die Organisationseinheit
	 * @param merkmal     der Schlüssel des Merkmals
	 * @param attribut    der Schlüssel des Attributs
	 * @param schuljahr   das Schuljahr
	 *
	 * @return true, wenn das Merkmal gültig ist
	 */
	private static boolean hasMerkmal(final @NotNull SchuldateiOrganisationseinheit oe, final int merkmal, final int attribut, final int schuljahr) {
		for (final SchuldateiOrganisationseinheitMerkmal eintrag : oe.merkmal) {
			if ((eintrag.merkmal == merkmal) && (eintrag.attribut == attribut) && SchuldateiOrganisationseinheitUtils.isValid(eintrag, schuljahr)) {
				return true;
			}
		}
		return false;
	}


	/**
	 * Der Standard-Konstruktor
	 */
	private SchulenKatalogEintragMapper() {
		throw new IllegalStateException("Instantiation not allowed");
	}

}
