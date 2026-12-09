package de.svws_nrw.mapping;

import java.text.Normalizer;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;
import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeConstants;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

import de.svws_nrw.asd.types.Geschlecht;
import de.xbildung.def.xbildung._1_2.xsd.XBildungCodeGeschlecht;
import de.xbildung.def.xbildung._1_2.xsd.XBildungCodeLanguage;
import de.xbildung.def.xbildung._1_2.xsd.XBildungDokument;
import de.xbildung.def.xbildung._1_2.xsd.XBildungOrtsangabe;
import de.xbildung.def.xbildung._1_2.xsd.XBildungStringLocalized;
import de.xbildung.def.xbildung._1_2.xsd.XBildungTeilbekanntesDatum;
import digital.xschule.def.xschule._1_2.xsd.XSchuleAllgemeinerName;
import digital.xschule.def.xschule._1_2.xsd.XSchuleAnschrift;
import digital.xschule.def.xschule._1_2.xsd.XSchuleGeburt;
import digital.xschule.def.xschule._1_2.xsd.XSchuleNameNatuerlichePerson;
import digital.xschule.def.xschule._1_2.xsd.XSchuleNameOrganisation;
import digital.xschule.def.xschule._1_2.xsd.XSchuleSchueler;
import digital.xschule.def.xschule._1_2.xsd.XSchuleSchuelerSchulbescheinigung0004;
import digital.xschule.def.xschule._1_2.xsd.XSchuleSchuelerWechsel0001;
import digital.xschule.def.xschule._1_2.xsd.XSchuleSchule;
import digital.xschule.def.xschule._1_2.xsd.XSchuleZeitraum;

/**
 * Bildet Daten zwischen dem SVWS-Datenmodell und den XSchule-Objekten ab: in Richtung XSchule die Daten für ein
 * XSchule-Dokument und in Gegenrichtung die Schülerdaten aus einem eingelesenen XSchule-Dokument.
 * <p>
 * Abgrenzung zwischen diesem Modul und {@code svws-db-utils}:
 * <ul>
 * <li>Das Modul kennt nur die Formatregeln von XSchule, zum Beispiel Namen, Datumsformate und Schlüssel.
 * SVWS-Fachregeln gehören nicht hierher, etwa Schuljahresabschnitt, Jahrgang oder die Prüfung auf Duplikate.</li>
 * <li>Das Modul greift nicht auf die Datenbank zu. Die Services in {@code svws-db-utils} laden die Daten und
 * übergeben sie an den Mapper.</li>
 * <li>Die Abhängigkeit läuft von {@code svws-db-utils} zu diesem Modul, nie umgekehrt.</li>
 * </ul>
 */
public final class XSchuleMapper {

	/** Eine oder mehrere aufeinanderfolgende Leerraumzeichen, z. B. zwischen mehreren Vornamen. */
	private static final Pattern WHITESPACE = Pattern.compile("\\s+");

	private static final String GEBURTSDATUM_MISSING_MESSAGE = "Das Geburtsdatum fehlt oder ist nur teilweise bekannt.";
	private static final String GEBURTSDATUM_INVALID_MESSAGE = "Das Geburtsdatum ist kein gültiges Datum.";
	private static final String SCHUELER_MISSING_MESSAGE = "Das Dokument enthält keine Angaben zum Schüler.";
	private static final String PFLICHTANGABE_MISSING_MESSAGE = "Pflichtangabe fehlt: %s";

	/** Der fachliche Name des Familiennamens in Fehlermeldungen. */
	private static final String NAME_NACHNAME = "Nachname";

	/** Der fachliche Name des Vornamens in Fehlermeldungen. */
	private static final String NAME_VORNAME = "Vorname";

	private static final DatatypeFactory DATATYPE_FACTORY;

	static {
		try {
			DATATYPE_FACTORY = DatatypeFactory.newInstance();
		} catch (final DatatypeConfigurationException e) {
			throw new IllegalStateException("DatatypeFactory nicht verfügbar", e);
		}
	}

	private XSchuleMapper() {
		// Utility-Klasse – keine Instanziierung erlaubt
	}

	/**
	 * Erstellt ein {@link XSchuleSchueler}-Objekt
	 *
	 * @param schuelerName zusammengesetztes Namensobjekt
	 * @param schuelerGeburt zusammengesetztes Geburtsobjekt
	 * @return zusammengesetztes Schüler-Objekt
	 */
	public static XSchuleSchueler toXSchuleSchueler(final XSchuleNameNatuerlichePerson schuelerName, final XSchuleGeburt schuelerGeburt) {
		final var schueler = new XSchuleSchueler();
		schueler.setNameNatuerlichePerson(schuelerName);
		schueler.setGeburt(schuelerGeburt);
		return schueler;
	}

	/**
	 * Erstellt ein {@link XSchuleGeburt}-Objekt
	 *
	 * @param geburtsdatum Geburtsdatum
	 * @return zusammengesetztes Geburts-Objekt
	 */
	public static XSchuleGeburt toXSchuleGeburt(final String geburtsdatum) {
		final var geburt = new XSchuleGeburt();
		geburt.setDatum(toXBildungTeilbekanntesDatum(geburtsdatum));
		return geburt;
	}

	/**
	 * Erstellt ein {@link XSchuleNameNatuerlichePerson}-Objekt
	 *
	 * @param nachname Nachname
	 * @param vorname Vorname
	 * @return zusammengesetztes Namens-Objekt
	 */
	public static XSchuleNameNatuerlichePerson toXSchuleNameNatuerlichePerson(final String nachname, final String vorname) {
		final var nameNatuerlichePerson = new XSchuleNameNatuerlichePerson();
		nameNatuerlichePerson.setFamilienname(toXSchuleAllgemeinerName(nachname));
		nameNatuerlichePerson.setVorname(toXSchuleAllgemeinerName(vorname));
		nameNatuerlichePerson.setRufname(toXSchuleAllgemeinerName(vorname));
		return nameNatuerlichePerson;
	}

	/**
	 * Erstellt ein {@link XSchuleAllgemeinerName}-Objekt
	 *
	 * @param name Name
	 * @return zusammengesetztes Namens-Objekt
	 */
	private static XSchuleAllgemeinerName toXSchuleAllgemeinerName(final String name) {
		final var allgemeinerName = new XSchuleAllgemeinerName();
		allgemeinerName.setName(name);
		return allgemeinerName;
	}

	/**
	 * Erstellt ein {@link XBildungTeilbekanntesDatum}-Objekt
	 *
	 * @param datum Datum
	 * @return zusammengesetztes Datums-Objekt
	 */
	private static XBildungTeilbekanntesDatum toXBildungTeilbekanntesDatum(final String datum) {
		final var teilbekanntesDatum = new XBildungTeilbekanntesDatum();
		teilbekanntesDatum.setJahrMonatTag(toXMLGregorianCalendar(datum));
		return teilbekanntesDatum;
	}

	/**
	 * Erstellt ein {@link XMLGregorianCalendar}-Objekt
	 *
	 * @param datum Datum
	 * @return umgewandeltes Datums-Objekt
	 */
	private static XMLGregorianCalendar toXMLGregorianCalendar(final String datum) {
		return (datum != null) ? DATATYPE_FACTORY.newXMLGregorianCalendar(datum) : null;
	}

	/**
	 * Erstellt ein {@link XBildungStringLocalized}-Objekt
	 *
	 * @param string Basis-String
	 * @return umgewandeltes String-Objekt
	 */
	public static XBildungStringLocalized toXBildungStringLocalized(final String string) {
		final var stringLocalized = new XBildungStringLocalized();
		stringLocalized.setValue(string);
		return stringLocalized;
	}

	/**
	 * Erstellt ein {@link XBildungOrtsangabe}-Objekt
	 *
	 * @param ortName Name des Orts
	 * @return zusammengesetztes Orts-Objekt
	 */
	private static XBildungOrtsangabe toXBildungOrtsangabe(final String ortName) {
		final var ortsangabe = new XBildungOrtsangabe();
		ortsangabe.setOrt(ortName);
		return ortsangabe;
	}

	/**
	 * Erstellt ein {@link XBildungDokument.Ausstellung}-Objekt
	 *
	 * @param datum Ausstellungsdatum
	 * @param ort Ausstellungsort
	 * @return zusammengesetztes Ausstellungs-Objekt
	 */
	public static XBildungDokument.Ausstellung toXBildungAusstellung(final String datum, final String ort) {
		final var ausstellung = new XBildungDokument.Ausstellung();
		ausstellung.setDatum(toXMLGregorianCalendar(datum));
		ausstellung.setOrt(toXBildungOrtsangabe(ort));
		return ausstellung;
	}

	/**
	 * Erstellt ein {@link XSchuleNameOrganisation}-Objekt
	 *
	 * @param organisationName Name der Organisation
	 * @return zusammengesetztes Namens-Objekt
	 */
	public static XSchuleNameOrganisation toXSchuleNameOrganisation(final String organisationName) {
		final var nameOrganisation = new XSchuleNameOrganisation();
		nameOrganisation.setName(organisationName);
		return nameOrganisation;
	}

	/**
	 * Erstellt ein {@link XSchuleSchule}-Objekt
	 *
	 * @param nameOrganisation Name der Schule
	 * @return zusammengesetztes Schul-Objekt
	 */
	public static XSchuleSchule toXSchuleSchule(final XSchuleNameOrganisation nameOrganisation) {
		final var schule = new XSchuleSchule();
		schule.setName(nameOrganisation);
		return schule;
	}

	/**
	 * Erstellt ein {@link XSchuleZeitraum}-Objekt
	 *
	 * @param ende Ende des Zeitraums
	 * @return zusammengesetztes Zeitraum-Objekt
	 */
	public static XSchuleZeitraum toXSchuleZeitraum(final String ende) {
		final var zeitraum = new XSchuleZeitraum();
		zeitraum.setEnde(toXMLGregorianCalendar(ende));
		return zeitraum;
	}

	/**
	 * Erstellt ein {@link XSchuleSchuelerSchulbescheinigung0004.Schulbesuch}-Objekt
	 *
	 * @param zeitraum Zeitraum des Schulbesuchs
	 * @return zusammengesetztes Schulbesuch-Objekt
	 */
	public static XSchuleSchuelerSchulbescheinigung0004.Schulbesuch toXSchuleSchulbesuch(final XSchuleZeitraum zeitraum) {
		final var schulbesuch = new XSchuleSchuelerSchulbescheinigung0004.Schulbesuch();
		schulbesuch.setZeitraum(zeitraum);
		return schulbesuch;
	}

	/**
	 * Erstellt ein {@link XBildungCodeLanguage}-Objekt mit dem gegebenen Sprachcode.
	 *
	 * @param sprachcode Sprachcode gemäß Codeliste
	 * @return befülltes Sprachcode-Objekt
	 */
	public static XBildungCodeLanguage toXBildungCodeLanguage(final String sprachcode) {
		final var codeLanguage = new XBildungCodeLanguage();
		codeLanguage.setCode(sprachcode);
		return codeLanguage;
	}

	/**
	 * Bildet ein {@link XSchuleSchuelerWechsel0001}-Dokument auf die Schülerdaten {@link XSchuleSchuelerData} ab.
	 * Als Wohnadresse zählt die erste Anschrift mit nicht leerer Straße. Gibt es keine, ist die Anschrift {@code null}.
	 * Optionale Textangaben ohne Inhalt werden als {@code null} geliefert. Alle übernommenen Textangaben werden von führenden und
	 * abschließenden Leerzeichen befreit und in die Unicode-Normalform NFC überführt, damit zerlegte Zeichen mit den vorkomponierten Zeichen in der Datenbank vergleichbar sind.
	 *
	 * @param wechsel das deserialisierte XSchule-Dokument
	 * @return die aus dem Dokument übernommenen Schülerdaten
	 * @throws XSchuleMappingException wenn Pflichtangaben im Dokument fehlen oder unvollständig sind
	 */
	public static XSchuleSchuelerData toSchuelerData(final XSchuleSchuelerWechsel0001 wechsel) throws XSchuleMappingException {
		final var schueler = wechsel.getSchueler();
		if ((schueler == null) || (schueler.getNameNatuerlichePerson() == null)) {
			throw new XSchuleMappingException(SCHUELER_MISSING_MESSAGE);
		}
		final var name = schueler.getNameNatuerlichePerson();
		final var nachname = requireName(name.getFamilienname(), NAME_NACHNAME);
		final var alleVornamen = WHITESPACE.matcher(requireName(name.getVorname(), NAME_VORNAME)).replaceAll(" ");
		final String rufname = (name.getRufname() == null) ? null : toTextOrNull(name.getRufname().getName());
		final var geburtsdatum = toGeburtsdatum(schueler.getGeburt());
		final var geburtsort = schueler.getGeburt().getGeburtsort();
		final var anschrift = findWohnanschrift(schueler.getAnschrift());
		return new XSchuleSchuelerData(nachname, firstVorname(alleVornamen), alleVornamen, rufname,
				toGeschlechtId(schueler.getGeschlecht()), geburtsdatum,
				(geburtsort == null) ? null : toTextOrNull(geburtsort.getOrt()),
				toAnschriftData(anschrift));
	}

	/**
	 * Bildet eine {@link XSchuleAnschrift} auf die Anschriftsdaten {@link XSchuleAnschriftData} ab. Textangaben ohne Inhalt werden als
	 * {@code null} geliefert.
	 *
	 * @param anschrift die Anschrift aus dem XSchule-Dokument, kann {@code null} sein
	 * @return die Anschriftsdaten oder {@code null}, wenn keine Anschrift übergeben wurde
	 */
	private static XSchuleAnschriftData toAnschriftData(final XSchuleAnschrift anschrift) {
		if (anschrift == null) {
			return null;
		}
		return new XSchuleAnschriftData(toTextOrNull(anschrift.getStrasse()), toTextOrNull(anschrift.getHausnummer()),
				toTextOrNull(anschrift.getPostleitzahl()), toTextOrNull(anschrift.getOrt()));
	}

	/**
	 * Bestimmt die Wohnanschrift: die erste Anschrift mit nicht leerer Straße. Anschriften ohne Straße (z. B. Postfach) werden übersprungen.
	 *
	 * @param anschriften die Anschriften des Schülers
	 * @return die Wohnanschrift oder {@code null}, wenn keine Anschrift eine Straße enthält
	 */
	private static XSchuleAnschrift findWohnanschrift(final List<XSchuleAnschrift> anschriften) {
		return anschriften.stream()
				.filter(anschrift -> toTextOrNull(anschrift.getStrasse()) != null)
				.findFirst()
				.orElse(null);
	}

	/**
	 * Normalisiert einen Text: führende und abschließende Leerzeichen werden entfernt und der Text wird in die Unicode-Normalform NFC
	 * überführt. Die Normalisierung ist nötig, weil die Datenbank Texte byteweise vergleicht (Collation utf8mb4_bin).
	 *
	 * @param text der Text, kann {@code null} sein
	 * @return der normalisierte Text oder {@code null}, wenn der Text {@code null} ist
	 */
	private static String normalizeText(final String text) {
		return (text == null) ? null : Normalizer.normalize(text.strip(), Normalizer.Form.NFC);
	}

	/**
	 * Normalisiert einen optionalen Text, ein leerer Text wird zu {@code null}.
	 *
	 * @param text der Text, kann {@code null} sein
	 * @return der normalisierte Text oder {@code null}, wenn er fehlt oder leer ist
	 */
	private static String toTextOrNull(final String text) {
		final var normalized = normalizeText(text);
		return ((normalized == null) || normalized.isEmpty()) ? null : normalized;
	}

	/**
	 * Liefert den Namen oder wirft eine Exception, falls er fehlt oder leer ist.
	 *
	 * @param allgemeinerName das Namensobjekt
	 * @param fachlicherName  der fachliche Name der Angabe für die Fehlermeldung, z. B. {@code Nachname}
	 * @return der normalisierte Name
	 * @throws XSchuleMappingException wenn kein Name vorhanden ist
	 */
	private static String requireName(final XSchuleAllgemeinerName allgemeinerName, final String fachlicherName) throws XSchuleMappingException {
		final String name = toTextOrNull((allgemeinerName == null) ? null : allgemeinerName.getName());
		if (name == null) {
			throw new XSchuleMappingException(PFLICHTANGABE_MISSING_MESSAGE.formatted(fachlicherName));
		}
		return name;
	}

	/**
	 * Liefert den ersten Teil mehrerer, durch Leerzeichen getrennter Vornamen.
	 *
	 * @param alleVornamen alle Vornamen, bereits normalisiert und nicht leer
	 * @return der erste Vorname
	 */
	private static String firstVorname(final String alleVornamen) {
		return WHITESPACE.split(alleVornamen)[0];
	}

	/**
	 * Bestimmt die Statistik-ID des Geschlechts aus dem XÖV-Code. Fehlt die Angabe, wird "ohne Angabe" verwendet.
	 *
	 * @param geschlecht der XÖV-Code, kann {@code null} sein
	 * @return die Statistik-ID des Geschlechts
	 */
	private static int toGeschlechtId(final XBildungCodeGeschlecht geschlecht) {
		return Geschlecht.fromStringValue((geschlecht == null) ? null : geschlecht.getCode()).id;
	}

	/**
	 * Bestimmt das Geburtsdatum im Format YYYY-MM-DD. Nur vollständige und gültige Datumsangaben sind zulässig.
	 *
	 * @param geburt die Geburtsangaben
	 * @return das Geburtsdatum
	 * @throws XSchuleMappingException wenn das Datum fehlt, nur teilweise bekannt oder kein gültiges Datum ist
	 */
	private static String toGeburtsdatum(final XSchuleGeburt geburt) throws XSchuleMappingException {
		final var datum = findJahrMonatTag(geburt);
		if ((datum == null) || !isComplete(datum)) {
			throw new XSchuleMappingException(GEBURTSDATUM_MISSING_MESSAGE);
		}
		try {
			return LocalDate.of(datum.getYear(), datum.getMonth(), datum.getDay()).toString();
		} catch (final DateTimeException e) {
			throw new XSchuleMappingException(GEBURTSDATUM_INVALID_MESSAGE);
		}
	}

	/**
	 * Liefert die Angabe {@code jahrMonatTag} aus den Geburtsangaben. Sie kann unvollständig sein, z. B. nur Jahr und Monat enthalten.
	 *
	 * @param geburt die Geburtsangaben, darf {@code null} sein
	 * @return die Angabe oder {@code null}, wenn die Geburtsangaben, das Datum oder die Angabe fehlen
	 */
	private static XMLGregorianCalendar findJahrMonatTag(final XSchuleGeburt geburt) {
		if ((geburt == null) || (geburt.getDatum() == null)) {
			return null;
		}
		return geburt.getDatum().getJahrMonatTag();
	}

	/**
	 * Prüft, ob Jahr, Monat und Tag des Datums angegeben sind.
	 *
	 * @param datum das zu prüfende Datum
	 * @return {@code true}, wenn alle drei Angaben vorhanden sind
	 */
	private static boolean isComplete(final XMLGregorianCalendar datum) {
		return (datum.getYear() != DatatypeConstants.FIELD_UNDEFINED)
				&& (datum.getMonth() != DatatypeConstants.FIELD_UNDEFINED)
				&& (datum.getDay() != DatatypeConstants.FIELD_UNDEFINED);
	}

}
