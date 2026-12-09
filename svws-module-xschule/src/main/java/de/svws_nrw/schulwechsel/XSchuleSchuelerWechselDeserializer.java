package de.svws_nrw.schulwechsel;

import java.io.StringReader;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

import digital.xschule.def.xschule._1_2.xsd.XSchuleSchuelerWechsel0001;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;

/**
 * Deserialisiert XSchule-Dokumente vom Typ schueler.wechsel.0001 aus XML.
 */
public final class XSchuleSchuelerWechselDeserializer {

	private static final String EMPTY_DOCUMENT_MESSAGE = "Das XSchule-Dokument ist leer.";
	private static final String WRONG_DOCUMENT_TYPE_MESSAGE = "Das XSchule-Dokument hat nicht den erwarteten Typ schueler.wechsel.0001.";
	private static final String UNREADABLE_DOCUMENT_MESSAGE = "Das XSchule-Dokument konnte nicht gelesen werden.";

	/**
	 * Hält den thread-sicheren JAXBContext, der einmal je JVM erzeugt wird (Lazy-Holder), da der Aufbau teuer ist
	 * und der Deserializer bei jedem Request neu erzeugt wird.
	 */
	private static final class ContextHolder {

		private static final JAXBContext CONTEXT;

		private static final JAXBException ERROR;

		static {
			JAXBContext context = null;
			JAXBException error = null;
			try {
				context = JAXBContext.newInstance(XSchuleSchuelerWechsel0001.class);
			} catch (final JAXBException e) {
				error = e;
			}
			CONTEXT = context;
			ERROR = error;
		}

		private ContextHolder() {
			// Nicht instanziierbar
		}

		/**
		 * Liefert den gemeinsamen JAXBContext.
		 *
		 * @return der JAXBContext
		 *
		 * @throws IllegalStateException wenn der JAXBContext nicht initialisiert werden konnte
		 */
		private static JAXBContext get() {
			if (CONTEXT == null) {
				throw new IllegalStateException("JAXBContext konnte nicht initialisiert werden", ERROR);
			}
			return CONTEXT;
		}

	}

	/**
	 * Erstellt einen neuen {@code XSchuleSchuelerWechselDeserializer}. Der JAXBContext wird erst beim Aufruf von
	 * {@link #deserialize(String)} angefordert, damit eine fehlgeschlagene Initialisierung nur das Lesen von
	 * Dokumenten betrifft.
	 */
	public XSchuleSchuelerWechselDeserializer() {
		// Der JAXBContext wird lazy in deserialize bezogen.
	}

	/**
	 * Parst das übergebene XML-Dokument.
	 * Externe DTDs und Entities werden nicht aufgelöst.
	 *
	 * @param xmlDocument das XML-Dokument als String
	 * @return das deserialisierte {@link XSchuleSchuelerWechsel0001}
	 * @throws XSchuleDeserializerException wenn das Dokument leer, nicht lesbar oder von einem anderen Typ ist
	 * @throws IllegalStateException        wenn der JAXBContext nicht initialisiert werden konnte
	 */
	public XSchuleSchuelerWechsel0001 deserialize(final String xmlDocument) throws XSchuleDeserializerException {
		if ((xmlDocument == null) || xmlDocument.isBlank()) {
			throw new XSchuleDeserializerException(EMPTY_DOCUMENT_MESSAGE, null);
		}
		try {
			return unmarshal(createSecureReader(xmlDocument));
		} catch (final JAXBException | XMLStreamException e) {
			throw new XSchuleDeserializerException(UNREADABLE_DOCUMENT_MESSAGE, e);
		}
	}

	/**
	 * Liest das Dokument vom Reader und schließt den Reader danach.
	 *
	 * @param reader der Reader mit dem Dokument
	 *
	 * @return das deserialisierte {@link XSchuleSchuelerWechsel0001}
	 *
	 * @throws JAXBException                wenn das Dokument nicht gelesen werden kann
	 * @throws XSchuleDeserializerException wenn das Dokument von einem anderen Typ ist
	 */
	private static XSchuleSchuelerWechsel0001 unmarshal(final XMLStreamReader reader) throws JAXBException, XSchuleDeserializerException {
		try {
			if (ContextHolder.get().createUnmarshaller().unmarshal(reader) instanceof final XSchuleSchuelerWechsel0001 wechsel) {
				return wechsel;
			}
			throw new XSchuleDeserializerException(WRONG_DOCUMENT_TYPE_MESSAGE, null);
		} finally {
			closeQuietly(reader);
		}
	}

	/**
	 * Schließt den Reader. Ein Fehler dabei verdrängt keine Exception aus dem Lesen.
	 *
	 * @param reader der zu schließende Reader
	 */
	private static void closeQuietly(final XMLStreamReader reader) {
		try {
			reader.close();
		} catch (@SuppressWarnings("unused") final XMLStreamException e) {
			// Der Reader liest nur aus einem String, ein Fehler beim Schließen ist für das Ergebnis unerheblich.
		}
	}

	private static XMLStreamReader createSecureReader(final String xmlDocument) throws XMLStreamException {
		// Pro Aufruf erzeugt, da die Thread-Sicherheit der XMLInputFactory nicht garantiert ist.
		final XMLInputFactory factory = XMLInputFactory.newFactory();
		factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
		factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
		return factory.createXMLStreamReader(new StringReader(xmlDocument));
	}

}
