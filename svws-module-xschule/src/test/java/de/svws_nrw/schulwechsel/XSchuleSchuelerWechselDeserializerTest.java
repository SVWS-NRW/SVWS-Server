package de.svws_nrw.schulwechsel;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import digital.xschule.def.xschule._1_2.xsd.XSchuleAnschrift;
import digital.xschule.def.xschule._1_2.xsd.XSchuleSchuelerWechsel0001;
import digital.xschule.def.xschule._1_2.xsd.XSchuleSchuelerWechselnd;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests für {@link XSchuleSchuelerWechselDeserializer}. Als Eingabe dient ein echtes
 * XSchule-Dokument vom Typ schueler.wechsel.0001.
 */
@DisplayName("Diese Klasse testet die Klasse XSchuleSchuelerWechselDeserializer")
class XSchuleSchuelerWechselDeserializerTest {

	private static final String EXAMPLE_DOCUMENT = "/xschule/schueler_wechsel_0001_example.xml";
	private static final String MESSAGE_EMPTY = "Das XSchule-Dokument ist leer.";
	private static final String MESSAGE_NOT_READABLE = "Das XSchule-Dokument konnte nicht gelesen werden.";
	private static final String XSCHULE_NAMESPACE = "http://xschule.digital/def/xschule/1.2/xsd";
	private static final String EXAMPLE_VORNAME = "Erika";
	private static final String EXAMPLE_VORNAME_ELEMENT = "<xsc:name>" + EXAMPLE_VORNAME + "</xsc:name>";
	private static final String XML_DECLARATION_END = "?>";
	private static final String GEHEIMER_INHALT = "Geheimer Dateiinhalt";

	private static String loadExampleDocument() throws IOException {
		try (InputStream stream = XSchuleSchuelerWechselDeserializerTest.class.getResourceAsStream(EXAMPLE_DOCUMENT)) {
			assertThat(stream).as("Das Beispieldokument fehlt im Klassenpfad: " + EXAMPLE_DOCUMENT).isNotNull();
			return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
		}
	}

	/**
	 * Erzeugt aus dem Beispieldokument ein Dokument mit einer externen Entity {@code xxe}, die auf die angegebene Datei zeigt.
	 *
	 * @param document     das Beispieldokument
	 * @param externalFile die Datei, auf die die Entity zeigt
	 * @param useEntity    {@code true}, wenn die Entity statt des Vornamens verwendet wird, {@code false}, wenn sie nur deklariert wird
	 *
	 * @return das Dokument mit der Entity-Deklaration
	 */
	private static String exampleWithExternalEntity(final String document, final Path externalFile, final boolean useEntity) {
		final var doctype = "<!DOCTYPE xsc:schueler.wechsel.0001 [<!ENTITY xxe SYSTEM \"" + externalFile.toUri() + "\">]>";
		final int declarationEnd = document.indexOf(XML_DECLARATION_END) + XML_DECLARATION_END.length();
		final var withDoctype = document.substring(0, declarationEnd) + doctype + document.substring(declarationEnd);
		if (!useEntity) {
			return withDoctype;
		}
		assertThat(withDoctype).as("Der Vorname im Beispieldokument fehlt, die Entity kann nicht eingesetzt werden").contains(EXAMPLE_VORNAME_ELEMENT);
		return withDoctype.replace(EXAMPLE_VORNAME_ELEMENT, "<xsc:name>&xxe;</xsc:name>");
	}

	@Test
	@DisplayName("deserialize | Erfolg - Beispieldokument liefert alle Felder")
	void deserialize_exampleDocument_returnsAllFields() throws IOException, XSchuleDeserializerException {
		final XSchuleSchuelerWechsel0001 wechsel = new XSchuleSchuelerWechselDeserializer().deserialize(loadExampleDocument());

		final XSchuleSchuelerWechselnd schueler = wechsel.getSchueler();
		assertThat(schueler.getNameNatuerlichePerson())
				.extracting(name -> name.getFamilienname().getName(), name -> name.getVorname().getName())
				.containsExactly("Ackermann", "Erika");
		assertThat(schueler.getGeburt())
				.extracting(geburt -> geburt.getDatum().getJahrMonatTag().toXMLFormat(), geburt -> geburt.getGeburtsort().getOrt())
				.containsExactly("2019-11-17", "Geburtsort");
		assertThat(schueler.getAnschrift()).hasSize(1);
		final XSchuleAnschrift anschrift = schueler.getAnschrift().getFirst();
		assertThat(anschrift)
				.extracting(XSchuleAnschrift::getStrasse, XSchuleAnschrift::getHausnummer, XSchuleAnschrift::getPostleitzahl, XSchuleAnschrift::getOrt)
				.containsExactly("Friedhofstraße", "0b", "48653", "Coesfeld");
		assertThat(schueler.getGeschlecht().getCode()).isEqualTo("w");
	}

	@Test
	@DisplayName("deserialize | Fehler - leeres, fehlendes oder leerzeichenhaltiges Dokument")
	void deserialize_emptyNullBlank_throwsWithMessage() {
		final XSchuleSchuelerWechselDeserializer deserializer = new XSchuleSchuelerWechselDeserializer();

		assertThatThrownBy(() -> deserializer.deserialize(null))
				.isInstanceOf(XSchuleDeserializerException.class)
				.hasMessage(MESSAGE_EMPTY);
		assertThatThrownBy(() -> deserializer.deserialize(""))
				.isInstanceOf(XSchuleDeserializerException.class)
				.hasMessage(MESSAGE_EMPTY);
		assertThatThrownBy(() -> deserializer.deserialize("  \t\n "))
				.isInstanceOf(XSchuleDeserializerException.class)
				.hasMessage(MESSAGE_EMPTY);
	}

	@Test
	@DisplayName("deserialize | Fehler - kaputtes XML liefert feste Meldung ohne technische Details")
	void deserialize_malformedXml_messageWithoutTechnicalDetails() {
		final XSchuleSchuelerWechselDeserializer deserializer = new XSchuleSchuelerWechselDeserializer();

		assertThatThrownBy(() -> deserializer.deserialize("<kaputt"))
				.isInstanceOf(XSchuleDeserializerException.class)
				.hasMessage(MESSAGE_NOT_READABLE)
				.hasCauseInstanceOf(Exception.class);
	}

	@Test
	@DisplayName("deserialize | Fehler - Dokument mit anderem Wurzelelement")
	void deserialize_foreignDocument_throwsException() {
		final XSchuleSchuelerWechselDeserializer deserializer = new XSchuleSchuelerWechselDeserializer();
		// Unbekanntes Wurzelelement: JAXB wirft eine UnmarshalException.
		final String unknownRoot = "<fremd xmlns=\"urn:fremd\"><name>Test</name></fremd>";
		// Anderer XSchule-Dokumenttyp, der im JAXBContext bekannt ist: JAXB liefert ein Objekt anderen Typs.
		final String otherXSchuleDocument = "<xsc:schueler.zeugnis.0003 xmlns:xsc=\"" + XSCHULE_NAMESPACE + "\"/>";

		assertThatThrownBy(() -> deserializer.deserialize(unknownRoot))
				.isInstanceOf(XSchuleDeserializerException.class);
		assertThatThrownBy(() -> deserializer.deserialize(otherXSchuleDocument))
				.isInstanceOf(XSchuleDeserializerException.class);
	}

	@Test
	@DisplayName("deserialize | Erfolg - zwei getrennt erzeugte Deserializer lesen dasselbe Dokument")
	void deserialize_twoInstances_bothReadExample() throws IOException, XSchuleDeserializerException {
		final String document = loadExampleDocument();
		final XSchuleSchuelerWechselDeserializer firstDeserializer = new XSchuleSchuelerWechselDeserializer();
		final XSchuleSchuelerWechselDeserializer secondDeserializer = new XSchuleSchuelerWechselDeserializer();

		final XSchuleSchuelerWechsel0001 firstResult = firstDeserializer.deserialize(document);
		final XSchuleSchuelerWechsel0001 secondResult = secondDeserializer.deserialize(document);

		assertThat(firstResult.getSchueler().getNameNatuerlichePerson().getFamilienname().getName()).isEqualTo("Ackermann");
		assertThat(secondResult.getSchueler().getNameNatuerlichePerson().getFamilienname().getName()).isEqualTo("Ackermann");
	}

	@Test
	@DisplayName("deserialize | Fehler - verwendete externe Entity wird nicht aufgelöst (XXE-Schutz)")
	void deserialize_usedExternalEntity_throwsException(@TempDir final Path tempDir) throws IOException {
		// Die Datei existiert, damit der Test ohne XXE-Schutz erfolgreich wäre und nicht aus einem anderen Grund fehlschlägt.
		final var externalFile = Files.writeString(tempDir.resolve("xxe.txt"), GEHEIMER_INHALT);
		final var document = exampleWithExternalEntity(loadExampleDocument(), externalFile, true);
		final var deserializer = new XSchuleSchuelerWechselDeserializer();

		assertThatThrownBy(() -> deserializer.deserialize(document))
				.isInstanceOf(XSchuleDeserializerException.class)
				.hasMessage(MESSAGE_NOT_READABLE);
	}

	@Test
	@DisplayName("deserialize | Erfolg - nur deklarierte externe Entity wird ignoriert, das Dokument bleibt lesbar")
	void deserialize_declaredButUnusedExternalEntity_isIgnored(@TempDir final Path tempDir) throws IOException, XSchuleDeserializerException {
		final var externalFile = Files.writeString(tempDir.resolve("xxe.txt"), GEHEIMER_INHALT);
		final var document = exampleWithExternalEntity(loadExampleDocument(), externalFile, false);

		final var result = new XSchuleSchuelerWechselDeserializer().deserialize(document);

		assertThat(result.getSchueler().getNameNatuerlichePerson().getVorname().getName()).isEqualTo(EXAMPLE_VORNAME);
	}

}
