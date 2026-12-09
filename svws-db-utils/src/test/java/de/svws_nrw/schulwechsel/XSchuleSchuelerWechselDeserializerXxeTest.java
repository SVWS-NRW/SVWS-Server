package de.svws_nrw.schulwechsel;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.xml.stream.XMLInputFactory;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * XXE-Tests für {@link XSchuleSchuelerWechselDeserializer} mit dem StAX-Parser, der in diesem Modul auf dem Klassenpfad liegt.
 * <p>
 * Im Modul svws-module-xschule läuft der Deserializer auf dem Parser des JDK. Hier liegt zusätzlich Woodstox auf dem Klassenpfad,
 * sodass {@link XMLInputFactory#newFactory()} voraussichtlich diesen Parser liefert, wie auch im Server. Die Tests dort
 * und hier sichern also beide Parser ab.
 */
@DisplayName("Diese Klasse testet den XXE-Schutz der Klasse XSchuleSchuelerWechselDeserializer mit Woodstox")
class XSchuleSchuelerWechselDeserializerXxeTest {

	private static final String WOODSTOX_PACKAGE = "com.ctc.wstx";
	private static final String MESSAGE_NOT_READABLE = "Das XSchule-Dokument konnte nicht gelesen werden.";
	private static final String VORNAME = "Erika";
	private static final String GEHEIMER_INHALT = "Geheimer Dateiinhalt";

	private static final String DOCUMENT_START = """
			<?xml version="1.0" encoding="utf-8"?>
			""";

	private static final String DOCUMENT_BODY = """
			<xsc:schueler.wechsel.0001 xmlns:xsc="http://xschule.digital/def/xschule/1.2/xsd">
			  <xsc:schueler>
			    <xsc:nameNatuerlichePerson>
			      <xsc:familienname><xsc:name>Ackermann</xsc:name></xsc:familienname>
			      <xsc:vorname><xsc:name>%s</xsc:name></xsc:vorname>
			    </xsc:nameNatuerlichePerson>
			  </xsc:schueler>
			</xsc:schueler.wechsel.0001>
			""";

	/**
	 * Erzeugt ein minimales Dokument mit einer externen Entity {@code xxe}, die auf die angegebene Datei zeigt.
	 *
	 * @param externalFile die Datei, auf die die Entity zeigt
	 * @param useEntity    {@code true}, wenn die Entity statt des Vornamens verwendet wird, {@code false}, wenn sie nur deklariert wird
	 *
	 * @return das Dokument mit der Entity-Deklaration
	 */
	private static String documentWithExternalEntity(final Path externalFile, final boolean useEntity) {
		final var doctype = "<!DOCTYPE xsc:schueler.wechsel.0001 [<!ENTITY xxe SYSTEM \"" + externalFile.toUri() + "\">]>\n";
		return DOCUMENT_START + doctype + DOCUMENT_BODY.formatted(useEntity ? "&xxe;" : VORNAME);
	}

	@Test
	@DisplayName("newFactory | die StAX-Implementierung auf dem Klassenpfad ist Woodstox")
	void newFactory_classpathProvider_isWoodstox() {
		assertThat(XMLInputFactory.newFactory().getClass().getName())
				.as("Ohne Woodstox auf dem Klassenpfad sichern diese Tests nicht mehr den Parser des Servers ab")
				.startsWith(WOODSTOX_PACKAGE);
	}

	@Test
	@DisplayName("deserialize | Erfolg - Minimaldokument ohne Entity ist lesbar")
	void deserialize_minimalDocumentWithoutEntity_isReadable() throws XSchuleDeserializerException {
		final var document = DOCUMENT_START + DOCUMENT_BODY.formatted(VORNAME);

		final var result = new XSchuleSchuelerWechselDeserializer().deserialize(document);

		assertThat(result.getSchueler().getNameNatuerlichePerson().getVorname().getName()).isEqualTo(VORNAME);
	}

	@Test
	@DisplayName("deserialize | Fehler - verwendete externe Entity wird nicht aufgelöst (XXE-Schutz)")
	void deserialize_usedExternalEntity_throwsException(@TempDir final Path tempDir) throws IOException {
		// Die Datei existiert, damit der Test ohne XXE-Schutz erfolgreich wäre und nicht aus einem anderen Grund fehlschlägt.
		final var externalFile = Files.writeString(tempDir.resolve("xxe.txt"), GEHEIMER_INHALT);
		final var document = documentWithExternalEntity(externalFile, true);
		final var deserializer = new XSchuleSchuelerWechselDeserializer();

		assertThatThrownBy(() -> deserializer.deserialize(document))
				.isInstanceOf(XSchuleDeserializerException.class)
				.hasMessage(MESSAGE_NOT_READABLE);
	}

	@Test
	@DisplayName("deserialize | Erfolg - nur deklarierte externe Entity wird ignoriert, das Dokument bleibt lesbar")
	void deserialize_declaredButUnusedExternalEntity_isIgnored(@TempDir final Path tempDir) throws IOException, XSchuleDeserializerException {
		final var externalFile = Files.writeString(tempDir.resolve("xxe.txt"), GEHEIMER_INHALT);
		final var document = documentWithExternalEntity(externalFile, false);

		final var result = new XSchuleSchuelerWechselDeserializer().deserialize(document);

		assertThat(result.getSchueler().getNameNatuerlichePerson().getVorname().getName()).isEqualTo(VORNAME);
	}

}
