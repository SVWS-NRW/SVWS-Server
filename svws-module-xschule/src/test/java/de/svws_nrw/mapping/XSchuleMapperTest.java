package de.svws_nrw.mapping;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.asd.types.Geschlecht;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.schulwechsel.XSchuleDeserializerException;
import de.svws_nrw.schulwechsel.XSchuleSchuelerWechselDeserializer;
import de.xbildung.def.xbildung._1_2.xsd.XBildungTeilbekanntesDatum;
import digital.xschule.def.xschule._1_2.xsd.XSchuleAllgemeinerName;
import digital.xschule.def.xschule._1_2.xsd.XSchuleAnschrift;
import digital.xschule.def.xschule._1_2.xsd.XSchuleSchuelerWechsel0001;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests für {@link XSchuleMapper}.
 */
@DisplayName("Diese Klasse testet die Klasse XSchuleMapper")
class XSchuleMapperTest {

	private static final String NACHNAME = "Musterfrau";
	private static final String VORNAME = "Marianne";
	private static final String GEBURTSDATUM = "2010-05-15";
	private static final String SCHULNAME = "Test-Gymnasium";
	private static final String ENDDATUM = "2031-07-31";
	private static final String ORT = "Testort";
	private static final String DATUM = "2026-01-01";
	private static final String EXAMPLE_DOCUMENT = "/xschule/schueler_wechsel_0001_example.xml";
	private static final String VORNAME_END_TAG = "</xsc:vorname>";

	@BeforeAll
	static void initCoreTypes() {
		ASDCoreTypeUtils.initAll();
	}

	private static String loadExampleDocument() throws IOException {
		try (InputStream stream = XSchuleMapperTest.class.getResourceAsStream(EXAMPLE_DOCUMENT)) {
			assertThat(stream).as("Das Beispieldokument fehlt im Klassenpfad: " + EXAMPLE_DOCUMENT).isNotNull();
			return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
		}
	}

	private static XSchuleSchuelerWechsel0001 parse(final String xml) throws XSchuleDeserializerException {
		return new XSchuleSchuelerWechselDeserializer().deserialize(xml);
	}

	private static XSchuleSchuelerWechsel0001 loadExample() throws IOException, XSchuleDeserializerException {
		return parse(loadExampleDocument());
	}

	private static XSchuleAllgemeinerName allgemeinerName(final String name) {
		final var allgemeinerName = new XSchuleAllgemeinerName();
		allgemeinerName.setName(name);
		return allgemeinerName;
	}

	private static XSchuleAnschrift anschrift(final String strasse, final String hausnummer, final String postleitzahl, final String ort) {
		final var anschrift = new XSchuleAnschrift();
		anschrift.setStrasse(strasse);
		anschrift.setHausnummer(hausnummer);
		anschrift.setPostleitzahl(postleitzahl);
		anschrift.setOrt(ort);
		return anschrift;
	}

	private static XSchuleAnschrift postfach(final String postfach, final String postleitzahl, final String ort) {
		final var anschrift = anschrift(null, null, postleitzahl, ort);
		anschrift.setPostfach(postfach);
		return anschrift;
	}

	private static void setAnschriften(final XSchuleSchuelerWechsel0001 wechsel, final List<XSchuleAnschrift> anschriften) {
		wechsel.getSchueler().getAnschrift().clear();
		wechsel.getSchueler().getAnschrift().addAll(anschriften);
	}

	@Test
	@DisplayName("toXSchuleSchueler | Erfolg - Nachname korrekt gesetzt")
	void toXSchuleSchuelerSetztNachnameKorrekt() {
		final var name = XSchuleMapper.toXSchuleNameNatuerlichePerson(NACHNAME, VORNAME);
		final var geburt = XSchuleMapper.toXSchuleGeburt(GEBURTSDATUM);
		final var schueler = XSchuleMapper.toXSchuleSchueler(name, geburt);

		assertThat(schueler.getNameNatuerlichePerson().getFamilienname().getName()).isEqualTo(NACHNAME);
	}

	@Test
	@DisplayName("toXSchuleSchueler | Erfolg - Vorname korrekt gesetzt")
	void toXSchuleSchuelerSetztVornameKorrekt() {
		final var name = XSchuleMapper.toXSchuleNameNatuerlichePerson(NACHNAME, VORNAME);
		final var geburt = XSchuleMapper.toXSchuleGeburt(GEBURTSDATUM);
		final var schueler = XSchuleMapper.toXSchuleSchueler(name, geburt);

		assertThat(schueler.getNameNatuerlichePerson().getVorname().getName()).isEqualTo(VORNAME);
	}

	@Test
	@DisplayName("toXSchuleSchueler | Erfolg - Rufname korrekt gesetzt")
	void toXSchuleSchuelerSetztRufnameKorrekt() {
		final var name = XSchuleMapper.toXSchuleNameNatuerlichePerson(NACHNAME, VORNAME);
		final var geburt = XSchuleMapper.toXSchuleGeburt(GEBURTSDATUM);
		final var schueler = XSchuleMapper.toXSchuleSchueler(name, geburt);

		assertThat(schueler.getNameNatuerlichePerson().getRufname().getName()).isEqualTo(VORNAME);
	}

	@Test
	@DisplayName("toXSchuleSchueler | Erfolg - Geburtsdatum korrekt gesetzt")
	void toXSchuleSchuelerSetztGeburtsdatumKorrekt() {
		final var name = XSchuleMapper.toXSchuleNameNatuerlichePerson(NACHNAME, VORNAME);
		final var geburt = XSchuleMapper.toXSchuleGeburt(GEBURTSDATUM);
		final var schueler = XSchuleMapper.toXSchuleSchueler(name, geburt);

		assertThat(schueler.getGeburt().getDatum().getJahrMonatTag().toXMLFormat()).isEqualTo(GEBURTSDATUM);
	}

	@Test
	@DisplayName("toXSchuleGeburt | Erfolg - Datum korrekt gesetzt")
	void toXSchuleGeburtSetztDatumKorrekt() {
		final var geburt = XSchuleMapper.toXSchuleGeburt(GEBURTSDATUM);

		assertThat(geburt.getDatum().getJahrMonatTag().toXMLFormat()).isEqualTo(GEBURTSDATUM);
	}

	@Test
	@DisplayName("toXBildungStringLocalized | Erfolg - Wert korrekt gesetzt")
	void toXBildungStringLocalizedSetztWertKorrekt() {
		final var result = XSchuleMapper.toXBildungStringLocalized("Schulbescheinigung");

		assertThat(result.getValue()).isEqualTo("Schulbescheinigung");
	}

	@Test
	@DisplayName("toXBildungAusstellung | Erfolg - Datum korrekt gesetzt")
	void toXBildungAusstellungSetztDatumKorrekt() {
		final var ausstellung = XSchuleMapper.toXBildungAusstellung(DATUM, ORT);

		assertThat(ausstellung.getDatum().toXMLFormat()).isEqualTo(DATUM);
	}

	@Test
	@DisplayName("toXBildungAusstellung | Erfolg - Ort korrekt gesetzt")
	void toXBildungAusstellungSetztOrtKorrekt() {
		final var ausstellung = XSchuleMapper.toXBildungAusstellung(DATUM, ORT);

		assertThat(ausstellung.getOrt().getOrt()).isEqualTo(ORT);
	}

	@Test
	@DisplayName("toXSchuleSchule | Erfolg - Name korrekt gesetzt")
	void toXSchuleSchuleSetztNameKorrekt() {
		final var nameOrganisation = XSchuleMapper.toXSchuleNameOrganisation(SCHULNAME);
		final var schule = XSchuleMapper.toXSchuleSchule(nameOrganisation);

		assertThat(schule.getName().getName()).isEqualTo(SCHULNAME);
	}

	@Test
	@DisplayName("toXSchuleZeitraum | Erfolg - Ende korrekt gesetzt")
	void toXSchuleZeitraumSetztEndeKorrekt() {
		final var zeitraum = XSchuleMapper.toXSchuleZeitraum(ENDDATUM);

		assertThat(zeitraum.getEnde().toXMLFormat()).isEqualTo(ENDDATUM);
	}

	@Test
	@DisplayName("toXSchuleZeitraum | Ungültiges Datum")
	void toXSchuleZeitraumUngueltigesDatumWirftException() {

		assertThatThrownBy(() -> XSchuleMapper.toXSchuleZeitraum("kein-datum"))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	@DisplayName("toXSchuleSchulbesuch | Erfolg - Zeitraum korrekt gesetzt")
	void toXSchuleSchulbesuchSetztZeitraumKorrekt() {
		final var zeitraum = XSchuleMapper.toXSchuleZeitraum(ENDDATUM);
		final var schulbesuch = XSchuleMapper.toXSchuleSchulbesuch(zeitraum);

		assertThat(schulbesuch.getZeitraum()).isSameAs(zeitraum);
	}

	@Test
	@DisplayName("toSchuelerData | Erfolg - Beispieldokument liefert alle Felder")
	void toSchuelerData_exampleDocument() throws IOException, XSchuleDeserializerException, XSchuleMappingException {
		final XSchuleSchuelerData data = XSchuleMapper.toSchuelerData(loadExample());

		assertThat(data).isEqualTo(new XSchuleSchuelerData("Ackermann", "Erika", "Erika", null, Geschlecht.W.id, "2019-11-17", "Geburtsort",
				new XSchuleAnschriftData("Friedhofstraße", "0b", "48653", "Coesfeld")));
	}

	@Test
	@DisplayName("toSchuelerData | Erfolg - mehrere Vornamen, Leerzeichen werden zusammengezogen")
	void toSchuelerData_multipleVornamen() throws IOException, XSchuleDeserializerException, XSchuleMappingException {
		final XSchuleSchuelerWechsel0001 withSpaces = loadExample();
		withSpaces.getSchueler().getNameNatuerlichePerson().setVorname(allgemeinerName("  Anna  Maria "));
		final XSchuleSchuelerWechsel0001 withHyphen = loadExample();
		withHyphen.getSchueler().getNameNatuerlichePerson().setVorname(allgemeinerName("Anna-Maria"));

		final XSchuleSchuelerData dataSpaces = XSchuleMapper.toSchuelerData(withSpaces);
		final XSchuleSchuelerData dataHyphen = XSchuleMapper.toSchuelerData(withHyphen);

		assertThat(dataSpaces)
				.extracting(XSchuleSchuelerData::vorname, XSchuleSchuelerData::alleVornamen)
				.containsExactly("Anna", "Anna Maria");
		assertThat(dataHyphen)
				.extracting(XSchuleSchuelerData::vorname, XSchuleSchuelerData::alleVornamen)
				.containsExactly("Anna-Maria", "Anna-Maria");
	}

	@Test
	@DisplayName("toSchuelerData | Erfolg - ohne Anschrift und Geburtsort sind die optionalen Felder null")
	void toSchuelerData_withoutAnschriftAndGeburtsort_optionalFieldsNull()
			throws IOException, XSchuleDeserializerException, XSchuleMappingException {
		final XSchuleSchuelerWechsel0001 wechsel = loadExample();
		wechsel.getSchueler().getAnschrift().clear();
		wechsel.getSchueler().getGeburt().setGeburtsort(null);

		final XSchuleSchuelerData data = XSchuleMapper.toSchuelerData(wechsel);

		assertThat(data).isEqualTo(new XSchuleSchuelerData("Ackermann", "Erika", "Erika", null, Geschlecht.W.id, "2019-11-17", null,
				null));
	}

	@Test
	@DisplayName("toSchuelerData | Erfolg - Rufname aus dem Dokument, leerer Rufname wird null")
	void toSchuelerData_withRufname_returnsRufname() throws IOException, XSchuleDeserializerException, XSchuleMappingException {
		final String document = loadExampleDocument().replace("<xsc:name>Erika</xsc:name>", "<xsc:name>Anna Maria</xsc:name>");
		final String withRufname = document.replace(VORNAME_END_TAG, VORNAME_END_TAG + "<xsc:rufname><xsc:name>Maria</xsc:name></xsc:rufname>");
		final String withBlankRufname = document.replace(VORNAME_END_TAG, VORNAME_END_TAG + "<xsc:rufname><xsc:name>  </xsc:name></xsc:rufname>");

		final XSchuleSchuelerData data = XSchuleMapper.toSchuelerData(parse(withRufname));
		final XSchuleSchuelerData dataBlank = XSchuleMapper.toSchuelerData(parse(withBlankRufname));

		assertThat(data)
				.extracting(XSchuleSchuelerData::rufname, XSchuleSchuelerData::vorname, XSchuleSchuelerData::alleVornamen)
				.containsExactly("Maria", "Anna", "Anna Maria");
		assertThat(dataBlank)
				.extracting(XSchuleSchuelerData::rufname, XSchuleSchuelerData::vorname)
				.containsExactly(null, "Anna");
	}

	@Test
	@DisplayName("toSchuelerData | Erfolg - erste Anschrift mit Straße ist die Wohnadresse")
	void toSchuelerData_multipleAnschriften_usesFirstWithStrasse() throws IOException, XSchuleDeserializerException, XSchuleMappingException {
		final XSchuleSchuelerWechsel0001 postfachFirst = loadExample();
		setAnschriften(postfachFirst, List.of(postfach("Postfach 12", "48653", "Postfachort"),
				anschrift("Friedhofstraße", "0b", "48653", "Coesfeld")));
		final XSchuleSchuelerWechsel0001 twoWithStrasse = loadExample();
		setAnschriften(twoWithStrasse, List.of(anschrift("Straße A", "1", "11111", "Ort A"), anschrift("Straße B", "2", "22222", "Ort B")));
		final XSchuleSchuelerWechsel0001 blankStrasseFirst = loadExample();
		setAnschriften(blankStrasseFirst, List.of(anschrift("  ", "9", "99999", "Ort X"), anschrift(" Straße B ", " 2 ", "22222", "Ort B")));

		final XSchuleSchuelerData dataPostfach = XSchuleMapper.toSchuelerData(postfachFirst);
		final XSchuleSchuelerData dataTwo = XSchuleMapper.toSchuelerData(twoWithStrasse);
		final XSchuleSchuelerData dataBlankStrasse = XSchuleMapper.toSchuelerData(blankStrasseFirst);

		assertThat(dataPostfach)
				.extracting(actual -> actual.anschrift().strasse(), actual -> actual.anschrift().hausnummer(), actual -> actual.anschrift().postleitzahl(), actual -> actual.anschrift().ortsname())
				.containsExactly("Friedhofstraße", "0b", "48653", "Coesfeld");
		assertThat(dataTwo)
				.extracting(actual -> actual.anschrift().strasse(), actual -> actual.anschrift().hausnummer(), actual -> actual.anschrift().postleitzahl(), actual -> actual.anschrift().ortsname())
				.containsExactly("Straße A", "1", "11111", "Ort A");
		assertThat(dataBlankStrasse)
				.extracting(actual -> actual.anschrift().strasse(), actual -> actual.anschrift().hausnummer(), actual -> actual.anschrift().postleitzahl(), actual -> actual.anschrift().ortsname())
				.containsExactly("Straße B", "2", "22222", "Ort B");
	}

	@Test
	@DisplayName("toSchuelerData | Erfolg - Anschriften ohne Straße ergeben keine Anschrift")
	void toSchuelerData_anschriftenWithoutStrasse_anschriftNull()
			throws IOException, XSchuleDeserializerException, XSchuleMappingException {
		final XSchuleSchuelerWechsel0001 onlyPostfach = loadExample();
		setAnschriften(onlyPostfach, List.of(postfach("Postfach 12", "48653", "Coesfeld")));
		final XSchuleSchuelerWechsel0001 onlyPostleitzahlAndOrt = loadExample();
		setAnschriften(onlyPostleitzahlAndOrt, List.of(anschrift(null, null, "48653", "Coesfeld")));

		final XSchuleSchuelerData dataPostfach = XSchuleMapper.toSchuelerData(onlyPostfach);
		final XSchuleSchuelerData dataPostleitzahlAndOrt = XSchuleMapper.toSchuelerData(onlyPostleitzahlAndOrt);

		assertThat(dataPostfach.anschrift()).isNull();
		assertThat(dataPostleitzahlAndOrt.anschrift()).isNull();
	}

	@Test
	@DisplayName("toSchuelerData | Fehler - kein Schüler im Dokument")
	void toSchuelerData_withoutSchueler_throwsException() throws IOException, XSchuleDeserializerException {
		final XSchuleSchuelerWechsel0001 withoutSchueler = loadExample();
		withoutSchueler.setSchueler(null);
		final XSchuleSchuelerWechsel0001 withoutName = loadExample();
		withoutName.getSchueler().setNameNatuerlichePerson(null);

		assertThatThrownBy(() -> XSchuleMapper.toSchuelerData(withoutSchueler))
				.isInstanceOf(XSchuleMappingException.class).hasMessage("Das Dokument enthält keine Angaben zum Schüler.");
		assertThatThrownBy(() -> XSchuleMapper.toSchuelerData(withoutName))
				.isInstanceOf(XSchuleMappingException.class).hasMessage("Das Dokument enthält keine Angaben zum Schüler.");
	}

	@Test
	@DisplayName("toSchuelerData | Fehler - Familienname fehlt oder ist leer")
	void toSchuelerData_withoutFamilienname_throwsException() throws IOException, XSchuleDeserializerException {
		final XSchuleSchuelerWechsel0001 withoutFamilienname = loadExample();
		withoutFamilienname.getSchueler().getNameNatuerlichePerson().setFamilienname(null);
		final XSchuleSchuelerWechsel0001 blankFamilienname = loadExample();
		blankFamilienname.getSchueler().getNameNatuerlichePerson().setFamilienname(allgemeinerName("  "));

		assertThatThrownBy(() -> XSchuleMapper.toSchuelerData(withoutFamilienname))
				.isInstanceOf(XSchuleMappingException.class).hasMessage("Pflichtangabe fehlt: Nachname");
		assertThatThrownBy(() -> XSchuleMapper.toSchuelerData(blankFamilienname))
				.isInstanceOf(XSchuleMappingException.class).hasMessage("Pflichtangabe fehlt: Nachname");
	}

	@Test
	@DisplayName("toSchuelerData | Fehler - Vorname fehlt oder ist leer")
	void toSchuelerData_withoutVorname_throwsException() throws IOException, XSchuleDeserializerException {
		final XSchuleSchuelerWechsel0001 withoutVorname = loadExample();
		withoutVorname.getSchueler().getNameNatuerlichePerson().setVorname(null);
		final XSchuleSchuelerWechsel0001 blankVorname = loadExample();
		blankVorname.getSchueler().getNameNatuerlichePerson().setVorname(allgemeinerName(""));

		assertThatThrownBy(() -> XSchuleMapper.toSchuelerData(withoutVorname))
				.isInstanceOf(XSchuleMappingException.class).hasMessage("Pflichtangabe fehlt: Vorname");
		assertThatThrownBy(() -> XSchuleMapper.toSchuelerData(blankVorname))
				.isInstanceOf(XSchuleMappingException.class).hasMessage("Pflichtangabe fehlt: Vorname");
	}

	@Test
	@DisplayName("toSchuelerData | Fehler - Geburtsdatum fehlt")
	void toSchuelerData_withoutGeburtsdatum_throwsException() throws IOException, XSchuleDeserializerException {
		final XSchuleSchuelerWechsel0001 withoutDatum = loadExample();
		withoutDatum.getSchueler().getGeburt().setDatum(null);
		final XSchuleSchuelerWechsel0001 withoutGeburt = loadExample();
		withoutGeburt.getSchueler().setGeburt(null);

		assertThatThrownBy(() -> XSchuleMapper.toSchuelerData(withoutDatum))
				.isInstanceOf(XSchuleMappingException.class).hasMessage("Das Geburtsdatum fehlt oder ist nur teilweise bekannt.");
		assertThatThrownBy(() -> XSchuleMapper.toSchuelerData(withoutGeburt))
				.isInstanceOf(XSchuleMappingException.class).hasMessage("Das Geburtsdatum fehlt oder ist nur teilweise bekannt.");
	}

	@Test
	@DisplayName("toSchuelerData | Fehler - Geburtsdatum nur teilweise bekannt (Jahr oder Jahr und Monat)")
	void toSchuelerData_partialGeburtsdatum_throwsException() throws IOException, XSchuleDeserializerException, DatatypeConfigurationException {
		final DatatypeFactory factory = DatatypeFactory.newInstance();
		final XSchuleSchuelerWechsel0001 onlyJahr = loadExample();
		final var datumJahr = new XBildungTeilbekanntesDatum();
		datumJahr.setJahr(factory.newXMLGregorianCalendar("2019"));
		onlyJahr.getSchueler().getGeburt().setDatum(datumJahr);
		final XSchuleSchuelerWechsel0001 onlyJahrMonat = loadExample();
		final var datumJahrMonat = new XBildungTeilbekanntesDatum();
		datumJahrMonat.setJahrMonat(factory.newXMLGregorianCalendar("2019-11"));
		onlyJahrMonat.getSchueler().getGeburt().setDatum(datumJahrMonat);

		assertThatThrownBy(() -> XSchuleMapper.toSchuelerData(onlyJahr))
				.isInstanceOf(XSchuleMappingException.class).hasMessage("Das Geburtsdatum fehlt oder ist nur teilweise bekannt.");
		assertThatThrownBy(() -> XSchuleMapper.toSchuelerData(onlyJahrMonat))
				.isInstanceOf(XSchuleMappingException.class).hasMessage("Das Geburtsdatum fehlt oder ist nur teilweise bekannt.");
	}

	@Test
	@DisplayName("toSchuelerData | Fehler - jahrMonatTag unvollständig (nur Jahr und Monat)")
	void toSchuelerData_incompleteJahrMonatTag_throwsException() throws IOException, XSchuleDeserializerException, DatatypeConfigurationException {
		final XSchuleSchuelerWechsel0001 wechsel = loadExample();
		final var datum = new XBildungTeilbekanntesDatum();
		datum.setJahrMonatTag(DatatypeFactory.newInstance().newXMLGregorianCalendar("2019-11"));
		wechsel.getSchueler().getGeburt().setDatum(datum);

		assertThatThrownBy(() -> XSchuleMapper.toSchuelerData(wechsel))
				.isInstanceOf(XSchuleMappingException.class).hasMessage("Das Geburtsdatum fehlt oder ist nur teilweise bekannt.");
	}

	@Test
	@DisplayName("toSchuelerData | Fehler - jahrMonatTag vollständig, aber kein gültiges Datum")
	void toSchuelerData_impossibleJahrMonatTag_throwsException() throws IOException, XSchuleDeserializerException, DatatypeConfigurationException {
		final XSchuleSchuelerWechsel0001 wechsel = loadExample();
		final var kalender = DatatypeFactory.newInstance().newXMLGregorianCalendar();
		kalender.setYear(2019);
		kalender.setMonth(2);
		kalender.setDay(30);
		final var datum = new XBildungTeilbekanntesDatum();
		datum.setJahrMonatTag(kalender);
		wechsel.getSchueler().getGeburt().setDatum(datum);

		assertThatThrownBy(() -> XSchuleMapper.toSchuelerData(wechsel))
				.isInstanceOf(XSchuleMappingException.class).hasMessage("Das Geburtsdatum ist kein gültiges Datum.");
	}

	@Test
	@DisplayName("toSchuelerData | Erfolg - unbekannter oder fehlender Geschlechtscode ergibt ohne Angabe")
	void toSchuelerData_unknownGeschlechtCode_returnsGeschlechtX() throws IOException, XSchuleDeserializerException, XSchuleMappingException {
		final XSchuleSchuelerWechsel0001 codeX = loadExample();
		codeX.getSchueler().getGeschlecht().setCode("x");
		final XSchuleSchuelerWechsel0001 codeUnknown = loadExample();
		codeUnknown.getSchueler().getGeschlecht().setCode("unbekannt");
		final XSchuleSchuelerWechsel0001 withoutGeschlecht = loadExample();
		withoutGeschlecht.getSchueler().setGeschlecht(null);

		assertThat(Geschlecht.X.id).isEqualTo(6);
		assertThat(XSchuleMapper.toSchuelerData(codeX).geschlecht()).isEqualTo(Geschlecht.X.id);
		assertThat(XSchuleMapper.toSchuelerData(codeUnknown).geschlecht()).isEqualTo(Geschlecht.X.id);
		assertThat(XSchuleMapper.toSchuelerData(withoutGeschlecht).geschlecht()).isEqualTo(Geschlecht.X.id);
	}

	@Test
	@DisplayName("toSchuelerData | Erfolg - zerlegter Umlaut im Familienname wird zu NFC normalisiert")
	void toSchuelerData_decomposedUmlaut_isNormalizedToNfc() throws IOException, XSchuleDeserializerException, XSchuleMappingException {
		final XSchuleSchuelerWechsel0001 wechsel = loadExample();
		wechsel.getSchueler().getNameNatuerlichePerson().setFamilienname(allgemeinerName("  Mu\u0308ller "));

		final XSchuleSchuelerData data = XSchuleMapper.toSchuelerData(wechsel);

		assertThat(data.nachname()).isEqualTo("M\u00fcller").hasSize(6);
	}

	@Test
	@DisplayName("toSchuelerData | Erfolg - zerlegte Zeichen in Anschrift und Geburtsort werden zu NFC normalisiert")
	void toSchuelerData_decomposedAnschrift_isNormalizedToNfc() throws IOException, XSchuleDeserializerException, XSchuleMappingException {
		final XSchuleSchuelerWechsel0001 wechsel = loadExample();
		setAnschriften(wechsel, List.of(anschrift("Bru\u0308ckenstra\u00dfe", "1a\u0308", "48653", "Mu\u0308nster")));
		wechsel.getSchueler().getGeburt().getGeburtsort().setOrt("Ko\u0308ln");

		final XSchuleSchuelerData data = XSchuleMapper.toSchuelerData(wechsel);

		assertThat(data)
				.extracting(actual -> actual.anschrift().strasse(), actual -> actual.anschrift().hausnummer(), actual -> actual.anschrift().postleitzahl(), actual -> actual.anschrift().ortsname(), XSchuleSchuelerData::geburtsort)
				.containsExactly("Br\u00fcckenstra\u00dfe", "1\u00e4", "48653", "M\u00fcnster", "K\u00f6ln");
	}

	@Test
	@DisplayName("toSchuelerData | Erfolg - erster Vorname entsteht aus den normalisierten Vornamen")
	void toSchuelerData_decomposedVornamen_firstVornameFromNormalizedText()
			throws IOException, XSchuleDeserializerException, XSchuleMappingException {
		final XSchuleSchuelerWechsel0001 wechsel = loadExample();
		wechsel.getSchueler().getNameNatuerlichePerson().setVorname(allgemeinerName("E\u0301va Maria"));

		final XSchuleSchuelerData data = XSchuleMapper.toSchuelerData(wechsel);

		assertThat(data)
				.extracting(XSchuleSchuelerData::vorname, XSchuleSchuelerData::alleVornamen)
				.containsExactly("\u00c9va", "\u00c9va Maria");
	}

	@Test
	@DisplayName("toSchuelerData | Erfolg - zerlegte Zeichen im Rufname werden zu NFC normalisiert")
	void toSchuelerData_decomposedRufname_isNormalizedToNfc() throws IOException, XSchuleDeserializerException, XSchuleMappingException {
		final XSchuleSchuelerWechsel0001 wechsel = loadExample();
		wechsel.getSchueler().getNameNatuerlichePerson().setRufname(allgemeinerName(" E\u0301va "));

		final XSchuleSchuelerData data = XSchuleMapper.toSchuelerData(wechsel);

		assertThat(data.rufname()).isEqualTo("\u00c9va").hasSize(3);
	}

	@Test
	@DisplayName("toSchuelerData | Erfolg - bereits normalisierte Texte bleiben unverändert")
	void toSchuelerData_alreadyNfc_unchanged() throws IOException, XSchuleDeserializerException, XSchuleMappingException {
		final XSchuleSchuelerWechsel0001 wechsel = loadExample();
		wechsel.getSchueler().getNameNatuerlichePerson().setFamilienname(allgemeinerName("M\u00fcller"));
		wechsel.getSchueler().getNameNatuerlichePerson().setVorname(allgemeinerName("\u00c9va Maria"));
		setAnschriften(wechsel, List.of(anschrift("Br\u00fcckenstra\u00dfe", "1", "48653", "M\u00fcnster")));

		final XSchuleSchuelerData data = XSchuleMapper.toSchuelerData(wechsel);

		assertThat(data)
				.extracting(XSchuleSchuelerData::nachname, XSchuleSchuelerData::vorname, XSchuleSchuelerData::alleVornamen, actual -> actual.anschrift().strasse(), actual -> actual.anschrift().ortsname())
				.containsExactly("M\u00fcller", "\u00c9va", "\u00c9va Maria", "Br\u00fcckenstra\u00dfe", "M\u00fcnster");
	}

	@Test
	@DisplayName("toSchuelerData | Erfolg - Kombination ohne vorkomponiertes Zeichen bleibt unverändert")
	void toSchuelerData_combiningSequenceWithoutPrecomposedForm_staysUnchanged()
			throws IOException, XSchuleDeserializerException, XSchuleMappingException {
		final XSchuleSchuelerWechsel0001 wechsel = loadExample();
		wechsel.getSchueler().getNameNatuerlichePerson().setFamilienname(allgemeinerName("q\u0308"));

		final XSchuleSchuelerData data = XSchuleMapper.toSchuelerData(wechsel);

		assertThat(data.nachname()).isEqualTo("q\u0308").hasSize(2);
	}

}
