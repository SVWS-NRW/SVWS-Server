package de.svws_nrw.schulen.v1.utils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import de.svws_nrw.schulen.v1.data.SchuldateiIssue;
import de.svws_nrw.schulen.v1.data.SchuldateiKatalogeintrag;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheit;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitAdresse;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitEigenschaft;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitErreichbarkeit;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitGliederung;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitGrunddaten;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitMerkmal;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitSchulform;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse validiert die Daten einer Organisationseinheit der Schuldatei gegen die Kataloge
 * und gegen die anderen Organisationseinheiten. Festgestellte Probleme werden nicht als Exception
 * geworfen, sondern vollständig als {@link SchuldateiIssue} gesammelt, sodass die Daten der
 * Organisationseinheit trotz einzelner Befunde genutzt werden können.
 */
public final class SchuldateiOrganisationseinheitValidator {

	/** Der Bereich für Befunde zu der Organisationseinheit selbst */
	private static final @NotNull String BEREICH_ORGANISATIONSEINHEIT = "Organisationseinheit";

	/** Der Bereich für Befunde zu den Grunddaten */
	private static final @NotNull String BEREICH_GRUNDDATEN = "Grunddaten";

	/** Der Bereich für Befunde zu den Schulformen */
	private static final @NotNull String BEREICH_SCHULFORM = "Schulform";

	/** Der Bereich für Befunde zu den Adressen */
	private static final @NotNull String BEREICH_ADRESSEN = "Adressen";

	/** Der Bereich für Befunde zu den Merkmalen */
	private static final @NotNull String BEREICH_MERKMALE = "Merkmale";

	/** Der Bereich für Befunde zu den Erreichbarkeiten */
	private static final @NotNull String BEREICH_ERREICHBARKEITEN = "Erreichbarkeiten";

	/** Der Bereich für Befunde zu den Eigenschaften */
	private static final @NotNull String BEREICH_EIGENSCHAFTEN = "Eigenschaften";

	/** Der Bereich für Befunde zu den Gliederungen */
	private static final @NotNull String BEREICH_GLIEDERUNGEN = "Gliederungen";

	/** Der Bereich für Befunde zu den Referenzen auf andere Organisationseinheiten */
	private static final @NotNull String BEREICH_REFERENZEN = "Referenzen";

	/** Der Manager für die Schuldatei und damit für die Kataloge und die anderen Organisationseinheiten */
	private final @NotNull SchuldateiManager _managerSchuldatei;

	/** Der Manager für die Organisationseinheit */
	private final @NotNull SchuldateiOrganisationseinheitManager _manager;

	/** Die Organisationseinheit, welche validiert wird */
	private final @NotNull SchuldateiOrganisationseinheit _oe;

	/** Die bei der Validierung gesammelten Befunde */
	private final @NotNull List<SchuldateiIssue> _issues = new ArrayList<>();


	/**
	 * Erstellt einen neuen Validator für die übergebene Organisationseinheit.
	 *
	 * @param managerSchuldatei   der Manager für die Schuldatei
	 * @param manager             der Manager für die Organisationseinheit
	 * @param oe                  die Organisationseinheit
	 */
	public SchuldateiOrganisationseinheitValidator(final @NotNull SchuldateiManager managerSchuldatei,
			final @NotNull SchuldateiOrganisationseinheitManager manager, final @NotNull SchuldateiOrganisationseinheit oe) {
		this._managerSchuldatei = managerSchuldatei;
		this._manager = manager;
		this._oe = oe;
	}


	/**
	 * Validiert die Organisationseinheit vollständig. Es werden alle Befunde gesammelt und nicht nur der erste.
	 *
	 * @return die Liste der Befunde (leer, wenn keine Befunde vorliegen)
	 */
	public @NotNull List<SchuldateiIssue> validate() {
		_issues.clear();
		if ((_oe.oeart != null) && (!_managerSchuldatei.katalogOrganisationseinheitarten.hasEintrag(_oe.oeart))) {
			addIssue(BEREICH_ORGANISATIONSEINHEIT,
					"Die Art " + _oe.oeart + " der Organisationseinheit mit der Schulnummer " + _oe.schulnummer + " hat keinen zugehörigen Katalog-Eintrag.");
		}
		// Eine fehlerhafte Datumsangabe bricht nur den jeweiligen Bereich ab und ist ein Befund, die anderen Bereiche werden weiter geprüft
		try {
			validateGrunddaten();
		} catch (final IllegalArgumentException e) {
			addIssueFehlerhafteAngabe(BEREICH_GRUNDDATEN, e);
		}
		try {
			validateSchulform();
		} catch (final IllegalArgumentException e) {
			addIssueFehlerhafteAngabe(BEREICH_SCHULFORM, e);
		}
		try {
			validateAdressen();
		} catch (final IllegalArgumentException e) {
			addIssueFehlerhafteAngabe(BEREICH_ADRESSEN, e);
		}
		try {
			validateMerkmale();
		} catch (final IllegalArgumentException e) {
			addIssueFehlerhafteAngabe(BEREICH_MERKMALE, e);
		}
		try {
			validateErreichbarkeiten();
		} catch (final IllegalArgumentException e) {
			addIssueFehlerhafteAngabe(BEREICH_ERREICHBARKEITEN, e);
		}
		try {
			validateEigenschaften();
		} catch (final IllegalArgumentException e) {
			addIssueFehlerhafteAngabe(BEREICH_EIGENSCHAFTEN, e);
		}
		try {
			validateGliederungen();
		} catch (final IllegalArgumentException e) {
			addIssueFehlerhafteAngabe(BEREICH_GLIEDERUNGEN, e);
		}
		try {
			validateReferenzen();
		} catch (final IllegalArgumentException e) {
			addIssueFehlerhafteAngabe(BEREICH_REFERENZEN, e);
		}
		return new ArrayList<>(_issues);
	}


	/**
	 * Fügt einen Befund hinzu, dass ein Bereich nicht vollständig geprüft werden konnte, weil eine Angabe (z.B. ein Datum) fehlerhaft ist.
	 *
	 * @param bereich   der Bereich
	 * @param e         die Exception mit der Beschreibung der fehlerhaften Angabe
	 */
	private void addIssueFehlerhafteAngabe(final @NotNull String bereich, final @NotNull IllegalArgumentException e) {
		addIssue(bereich, "Der Bereich kann nicht vollständig geprüft werden, da eine Angabe fehlerhaft ist: " + e.getMessage());
	}


	/**
	 * Fügt einen Befund zu den Befunden dieser Organisationseinheit hinzu.
	 *
	 * @param bereich   der Bereich
	 * @param message   die Beschreibung
	 */
	private void addIssue(final @NotNull String bereich, final @NotNull String message) {
		_issues.add(new SchuldateiIssue(_oe.schulnummer, bereich, message));
	}


	/**
	 * Prüft, ob die Schulnummer eines Eintrags zu der Schulnummer der Organisationseinheit passt.
	 *
	 * @param bereich        der Bereich
	 * @param schulnummer    die Schulnummer des Eintrags
	 * @param beschreibung   die Beschreibung des Eintrags für die Meldung, z.B. "bei dem Merkmal mit der ID 4"
	 */
	private void checkSchulnummer(final @NotNull String bereich, final @NotNull String schulnummer, final @NotNull String beschreibung) {
		if (!_oe.schulnummer.equals(schulnummer)) {
			addIssue(bereich, "Die Schulnummer " + schulnummer + " " + beschreibung + " passt nicht zu der Schulnummer der Organisationseinheit "
					+ _oe.schulnummer + ".");
		}
	}


	/**
	 * Prüft, ob die Liegenschaftsnummer 0 ist oder bei einer der Adressen existiert.
	 *
	 * @param bereich        der Bereich
	 * @param liegenschaft   die Liegenschaftsnummer
	 * @param beschreibung   die Beschreibung des Eintrags für die Meldung, z.B. "bei dem Merkmal mit der ID 4"
	 */
	private void checkLiegenschaft(final @NotNull String bereich, final int liegenschaft, final @NotNull String beschreibung) {
		if ((liegenschaft != 0) && (!_manager.existsLiegenschaftInAdressen(liegenschaft))) {
			addIssue(bereich, "Für die Liegenschaftsnummer " + liegenschaft + " " + beschreibung
					+ " existiert keine Adresse mit der gleichen Liegenschaftsnummer bei der Organisationseinheit mit der Schulnummer " + _oe.schulnummer + ".");
		}
	}


	/**
	 * Validiere die Grunddaten der Organisationseinheit
	 */
	private void validateGrunddaten() {
		final @NotNull SchuldateiOrganisationseinheitGrunddaten grunddaten = _oe.grunddaten;
		final @NotNull String ort = "bei den Grunddaten der Organisationseinheit mit der Schulnummer " + _oe.schulnummer;

		// Prüfe, ob die Schulnummer passend zur Organisationseinheit ist
		checkSchulnummer(BEREICH_GRUNDDATEN, grunddaten.schulnummer, "bei den Grunddaten");

		// Prüfe den Rechtsstatus
		if (!_managerSchuldatei.katalogRechtsstatus.hasEintragInZeitraum(grunddaten, grunddaten.rechtsstatus)) {
			addIssue(BEREICH_GRUNDDATEN, "Der Rechtstatus " + grunddaten.rechtsstatus + " " + ort + " ist im zugehörigen Katalog nicht vorhanden.");
		}

		// Prüfe die Art der Trägerschaft
		if ((!grunddaten.artdertraegerschaft.isEmpty())
				&& (!_managerSchuldatei.katalogArtDerTraegerschaft.hasEintragInZeitraum(grunddaten, grunddaten.artdertraegerschaft))) {
			addIssue(BEREICH_GRUNDDATEN,
					"Die Art der Trägerschaft " + grunddaten.artdertraegerschaft + " " + ort + " ist im zugehörigen Katalog nicht vorhanden.");
		}

		// Prüfe den Schulbetriebsschlüssel
		if (!_managerSchuldatei.katalogSchulbetriebsschluessel.hasEintragInZeitraum(grunddaten, grunddaten.schulbetriebsschluessel)) {
			addIssue(BEREICH_GRUNDDATEN,
					"Der Schulbetriebsschlüssel " + grunddaten.schulbetriebsschluessel + " " + ort + " ist im zugehörigen Katalog nicht vorhanden.");
		}

		// Prüfe die Internatsdaten. Ein leerer Wert gilt wie "0" als "kein Internatsbetrieb".
		if ((grunddaten.internatsbetrieb != null) && (!grunddaten.internatsbetrieb.isEmpty()) && (!grunddaten.internatsbetrieb.equals("0"))) {
			if (!_managerSchuldatei.katalogHeimInternat.hasEintragInZeitraum(grunddaten, grunddaten.internatsbetrieb)) {
				addIssue(BEREICH_GRUNDDATEN,
						"Der Schlüssel für den Internatsbetrieb " + grunddaten.internatsbetrieb + " " + ort + " ist im zugehörigen Katalog nicht vorhanden.");
			} else if (grunddaten.internatsplaetze == 0) {
				addIssue(BEREICH_GRUNDDATEN,
						"Die Internatsplätze haben einen Wert von 0 bei den Grunddaten der Organisationseinheit mit der Schulnummer " + _oe.schulnummer
								+ " ,obwohl Internatsbetrieb vorliegt.");
			}
		} else if (grunddaten.internatsplaetze > 0) {
			addIssue(BEREICH_GRUNDDATEN,
					"Die Internatsplätze haben einen Wert > 0 bei den Grunddaten der Organisationseinheit mit der Schulnummer " + _oe.schulnummer
							+ " ,obwohl kein Internatsbetrieb vorliegt.");
		}
	}


	/**
	 * Validiere die Schulformen der Organisationseinheit
	 * Die Schulformcodes "Schulform" und "SchulformASD" müssen immer zusammen auftreten und der
	 * Schlüsselwert des Katalogeintrags von SchulformASD muss dem Wert von Schulform entsprechen!
	 */
	private void validateSchulform() {
		boolean isSchulform = false;
		boolean isSchulformASD = false;
		boolean hatFehler = false;
		@NotNull String schulformWert = "";
		@NotNull String schulformAsdWert = "";
		int schuljahr = SchuldateiUtils._immerGueltigBis;
		for (final @NotNull SchuldateiOrganisationseinheitSchulform schulform : _oe.grunddaten.schulform) {
			if ("Schulform".equals(schulform.schulformcode)) {
				schulformWert = schulform.schulformwert;
				isSchulform = true;
			} else if ("SchulformASD".equals(schulform.schulformcode)) {
				if (!_managerSchuldatei.katalogSchulformen.hasEintragInZeitraum(schulform, schulform.schulformwert)) {
					addIssue(BEREICH_SCHULFORM, "Die SchulformASD '" + schulform.schulformwert + "' ist bei der Organisationseinheit mit der Schulnummer "
							+ _oe.schulnummer + " nicht im Katalog enthalten.");
					hatFehler = true;
					continue;
				}
				schulformAsdWert = schulform.schulformwert;
				schuljahr = SchuldateiUtils.schuljahrAusGueltigBis(schulform.gueltigbis);
				isSchulformASD = true;
			} else if ("Schulart".equals(schulform.schulformcode)) {
				if (!_managerSchuldatei.katalogSchularten.hasEintragInZeitraum(schulform, schulform.schulformwert)) {
					addIssue(BEREICH_SCHULFORM, "Die Schulart '" + schulform.schulformwert + "' ist bei der Organisationseinheit mit der Schulnummer "
							+ _oe.schulnummer + " nicht im Katalog enthalten.");
					hatFehler = true;
				}
			}
		}
		// Folgebefunde zu einem bereits gemeldeten Fehler werden nicht zusätzlich gemeldet
		if (hatFehler) {
			return;
		}
		// prüfen, ob Schulform und SchulformASD gesetzt sind.
		if (!isSchulform || !isSchulformASD) {
			addIssue(BEREICH_SCHULFORM, "Die Schulform ist bei der Organisationseinheit mit der Schulnummer " + _oe.schulnummer + " nicht gesetzt.");
			return;
		}
		// prüfen, ob der Schlüssel des Katalogeintrags von SchulformASD == Schulform ist
		final SchuldateiKatalogeintrag eintrag = _managerSchuldatei.katalogSchulformen.getEintragBySchuljahrAndWert(schuljahr, schulformAsdWert);
		if ((eintrag == null) || (!eintrag.schluessel.equals(schulformWert))) {
			addIssue(BEREICH_SCHULFORM, "Die Schulformen Schulform und SchulformASD passen nicht zusammen bei der Organisationseinheit mit der Schulnummer "
					+ _oe.schulnummer + ".");
		}
	}


	/**
	 * Validiere die Adressen der Organisationseinheit
	 */
	private void validateAdressen() {
		final @NotNull HashSet<Integer> ids = new HashSet<>();
		for (final @NotNull SchuldateiOrganisationseinheitAdresse adresse : _oe.adressen) {
			final @NotNull String beschreibung = "bei der Adresse mit der ID " + adresse.id;
			final @NotNull String ort = beschreibung + " der Organisationseinheit mit der Schulnummer " + _oe.schulnummer;
			// Prüfe, ob die ID für die Organisationseinheit eindeutig ist
			if (!ids.add(adresse.id)) {
				addIssue(BEREICH_ADRESSEN, "Die Adressen bei der Organisationseinheit mit der Schulnummer " + _oe.schulnummer + " haben Duplikate (ID "
						+ adresse.id + ").");
			}
			// Prüfe, ob die Schulnummer passend zur Organisationseinheit ist
			checkSchulnummer(BEREICH_ADRESSEN, adresse.schulnummer, beschreibung);
			// Prüfe das Feld qualitaetverortung
			if (!_managerSchuldatei.katalogQualitaetenVerortung.hasEintragInZeitraum(adresse, adresse.qualitaetverortung)) {
				addIssue(BEREICH_ADRESSEN, "Der Wert von QualitätVerortung '" + adresse.qualitaetverortung + "' " + ort + " ist im zugehörigen Katalog nicht vorhanden.");
			}
			// Prüfe, ob die Art der Adresse (bzw. adresstypid) im Katalog existiert
			final @NotNull String artDerAdresse = (adresse.adresstypeid == null) ? "" : ("" + adresse.adresstypeid);
			if (!_managerSchuldatei.katalogAddressarten.hasEintragInZeitraum(adresse, artDerAdresse)) {
				addIssue(BEREICH_ADRESSEN, "Die Art der Adresse '" + artDerAdresse + "' " + ort + " ist im zugehörigen Katalog nicht vorhanden.");
			}
			// Prüfe, ob der Wert von hauptstandortadresse bei dieser Adresse gültig ist (1->ja (Sitz), 0->nein (kein Sitz))
			if (!_managerSchuldatei.katalogHauptstandort.hasEintragInZeitraum(adresse, adresse.hauptstandortadresse)) {
				addIssue(BEREICH_ADRESSEN,
						"Der Wert von Hauptstandortadresse '" + adresse.hauptstandortadresse + "' " + ort + " ist im zugehörigen Katalog nicht vorhanden.");
			}
		}
	}


	/**
	 * Validiere die Merkmale der Organisationseinheit
	 * Validiert werden die
	 *  - Die Schulnummer muss identisch sein mit der Nummer dieser Organisationseinheit
	 *  - Nummer der Liegenschaft :
	 *       == 0  für alle Liegenschaften immer ok
	 *        > 0  die Liegenschaftsnummer muss in den Adressen existieren
	 *  - Das Merkmal muss im Katalog der Merkmale existieren (es darf länger gelten als der Katalogeintrag)
	 *  - Das Attribut muss im Katalog der Attribute existieren
	 *  Die Properties Merkmalgruppe, Attributgruppe und Wert sollen laut Thomas Heyn nicht berücksichtigt werden,
	 *  da die Felder nur zur Differenzierung in der Schulaufsicht benötigt werden.
	 */
	private void validateMerkmale() {
		for (final @NotNull SchuldateiOrganisationseinheitMerkmal merkmal : _oe.merkmal) {
			final @NotNull String beschreibung = "bei dem Merkmal mit der ID " + merkmal.id;
			checkSchulnummer(BEREICH_MERKMALE, merkmal.schulnummer, beschreibung);
			checkLiegenschaft(BEREICH_MERKMALE, merkmal.liegenschaft, beschreibung);
			// Das Merkmal darf länger gelten als der Katalogeintrag, daher genügt eine Teilgültigkeit
			if (!_managerSchuldatei.katalogMerkmale.hasEintragInTeilzeitraum(merkmal, merkmal.merkmal)) {
				addIssue(BEREICH_MERKMALE, "Das Merkmal " + merkmal.merkmal + " der Organisationseinheit mit der Schulnummer " + _oe.schulnummer
						+ " hat keinen zugehörigen Katalog-Eintrag.");
			}
			if (!_managerSchuldatei.katalogAttribute.hasEintragInZeitraum(merkmal, merkmal.attribut)) {
				addIssue(BEREICH_MERKMALE, "Das Attribut " + merkmal.attribut + " der Organisationseinheit mit der Schulnummer " + _oe.schulnummer
						+ " hat keinen zugehörigen Katalog-Eintrag.");
			}
		}
	}


	/**
	 * Validiere die Erreichbarkeiten der Organisationseinheit
	 * Erreichbarkeiten referenzieren über die Eigenschaft liegenschaft die entsprechende Adresse über die
	 * gleiche Eigenschaft.
	 */
	private void validateErreichbarkeiten() {
		for (final @NotNull SchuldateiOrganisationseinheitErreichbarkeit erreichbarkeit : _oe.erreichbarkeiten) {
			checkSchulnummer(BEREICH_ERREICHBARKEITEN, erreichbarkeit.schulnummer, "bei der Erreichbarkeit");
			checkLiegenschaft(BEREICH_ERREICHBARKEITEN, erreichbarkeit.liegenschaft, "bei der Erreichbarkeit mit der ID " + erreichbarkeit.id);
			if (!_managerSchuldatei.katalogErreichbarkeiten.hasEintragInZeitraum(erreichbarkeit, erreichbarkeit.codekey)) {
				addIssue(BEREICH_ERREICHBARKEITEN, "Der Typ (codekey) der Erreichbarkeit mit der Id " + erreichbarkeit.id
						+ " in der Organisationseinheit mit der Schulnummer " + _oe.schulnummer + " hat keinen zugehörigen Katalog-Eintrag.");
			}
			if (!_managerSchuldatei.katalogKommunikationsgruppen.hasEintragInZeitraum(erreichbarkeit, erreichbarkeit.kommgruppe)) {
				addIssue(BEREICH_ERREICHBARKEITEN, "Die Kommunikationsgruppe >" + erreichbarkeit.kommgruppe + "< der Erreichbarkeit mit der Id "
						+ erreichbarkeit.id + " in der Organisationseinheit mit der Schulnummer " + _oe.schulnummer + " hat keinen zugehörigen Katalog-Eintrag.");
			}
		}
	}


	/**
	 * Validiere die Eigenschaften der Organisationseinheit
	 */
	private void validateEigenschaften() {
		for (final @NotNull SchuldateiOrganisationseinheitEigenschaft eigenschaft : _oe.oeEigenschaften) {
			checkSchulnummer(BEREICH_EIGENSCHAFTEN, eigenschaft.schulnummer, "bei der Eigenschaft");
			if (!_managerSchuldatei.katalogOrganisationseinheitEigenschaften.hasEintragInZeitraum(eigenschaft, eigenschaft.eigenschaft)) {
				addIssue(BEREICH_EIGENSCHAFTEN, "Die Eigenschaft " + eigenschaft.eigenschaft + " mit der Id " + eigenschaft.id
						+ " in der Organisationseinheit mit der Schulnummer " + _oe.schulnummer + " hat keinen zugehörigen Katalog-Eintrag.");
			}
		}
	}


	/**
	 * Validiere die Gliederungen der Organisationseinheit
	 * (Der Bereich Gliederungen wird in Zukunft wegfallen, da diese Informationen dann unter Merkmale
	 *  eingestellt werden)
	 */
	private void validateGliederungen() {
		for (final @NotNull SchuldateiOrganisationseinheitGliederung gliederung : _oe.gliederung) {
			checkSchulnummer(BEREICH_GLIEDERUNGEN, gliederung.schulnummer, "bei der Gliederung");
			if ((!gliederung.gliederung.isEmpty()) && (!_managerSchuldatei.katalogGliederungen.hasEintragInZeitraum(gliederung, gliederung.gliederung))) {
				addIssue(BEREICH_GLIEDERUNGEN, "Die Gliederung " + gliederung.gliederung + " mit der Id " + gliederung.id
						+ " in der Organisationseinheit mit der Schulnummer " + _oe.schulnummer + " hat keinen zugehörigen Katalog-Eintrag.");
			}
			if ((!gliederung.foerderschwerpunkt.isEmpty())
					&& (!_managerSchuldatei.katalogFoerderschwerpunkte.hasEintragInZeitraum(gliederung, gliederung.foerderschwerpunkt))) {
				addIssue(BEREICH_GLIEDERUNGEN, "Der Förderschwerpunkt " + gliederung.foerderschwerpunkt + " mit der Id " + gliederung.id
						+ " in der Organisationseinheit mit der Schulnummer " + _oe.schulnummer + " hat keinen zugehörigen Katalog-Eintrag.");
			}
		}
	}


	/**
	 * Prüft, ob die Organisationseinheit für die Referenz existiert, sofern eine angegeben ist.
	 *
	 * @param bezeichnung   die Bezeichnung der Referenz für die Meldung, z.B. "Der Schulträger"
	 * @param nummer        die Schulnummer der referenzierten Organisationseinheit
	 */
	private void checkReference(final @NotNull String bezeichnung, final @NotNull String nummer) {
		if ((!nummer.equals("0")) && (!nummer.isEmpty()) && (_managerSchuldatei.getOrganisationsheinheitManager(nummer) == null)) {
			addIssue(BEREICH_REFERENZEN, bezeichnung + " " + nummer + " bei den Grunddaten der Organisationseinheit mit der Schulnummer " + _oe.schulnummer
					+ " konnte nicht als Organisationseinheit gefunden werden.");
		}
	}


	/**
	 * Validiere die Referenzen auf andere Organisationseinheiten. Folgender Referenzen sind vorhanden und werden geprüft:
	 *  - grunddaten.schultraegernummer
	 *  - grunddaten.obereschulaufsicht
	 *  - grunddaten.untereschulaufsicht
	 *  - grunddaten.zfsl
	 */
	private void validateReferenzen() {
		final @NotNull SchuldateiOrganisationseinheitGrunddaten grunddaten = _oe.grunddaten;
		checkReference("Der Schulträger", grunddaten.schultraegernummer);
		checkReference("Die obere Schulaufsicht", grunddaten.obereschulaufsicht);
		checkReference("Die untere Schulaufsicht", grunddaten.untereschulaufsicht);
		checkReference("Das ZfsL", grunddaten.zfsl);
	}

}
