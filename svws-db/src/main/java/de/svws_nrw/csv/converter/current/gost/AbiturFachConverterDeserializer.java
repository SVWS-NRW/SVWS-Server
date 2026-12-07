package de.svws_nrw.csv.converter.current.gost;

import java.io.IOException;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;

import de.svws_nrw.db.converter.current.gost.AbiturFachConverter;

/**
 * Diese Klasse ist ein Deserialisierer und deserialisiert die Datenbankdarstellung
 * als Nummer des Abiturfaches.
 */
public final class AbiturFachConverterDeserializer extends StdDeserializer<Integer> {

	private static final long serialVersionUID = 3985680930817774032L;

	/**
	 * Erzeugt einen neuen Deserialisierer
	 */
	public AbiturFachConverterDeserializer() {
		super(Integer.class);
	}

	/**
	 * Erzeugt einen neuen Deserialisierer unter Angabe der {@link Class}
	 *
	 * @param t   das Klassen-Objekt
	 */
	protected AbiturFachConverterDeserializer(final Class<Integer> t) {
		super(t);
	}

	@Override
	public Integer deserialize(final JsonParser p, final DeserializationContext ctxt) throws IOException {
		return AbiturFachConverter.instance.convertToEntityAttribute(p.getText());
	}

}
