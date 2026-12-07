package de.svws_nrw.csv.converter.current.gost;

import java.io.IOException;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import de.svws_nrw.db.converter.current.gost.AbiturFachConverter;

/**
 * Diese Klasse ist ein Serialisierer und serialisiert die Datenbankdarstellung
 * als Nummer des Abiturfaches.
 */
public final class AbiturFachConverterSerializer extends StdSerializer<Integer> {

	private static final long serialVersionUID = 3985680930817774032L;

	/**
	 * Erzeugt einen neuen Serialisierer
	 */
	public AbiturFachConverterSerializer() {
		super(Integer.class);
	}

	/**
	 * Erzeugt einen neuen Serialisierer unter Angabe der {@link Class}
	 *
	 * @param t   das Klassen-Objekt
	 */
	public AbiturFachConverterSerializer(final Class<Integer> t) {
		super(t);
	}

	@Override
	public void serialize(final Integer value, final JsonGenerator gen, final SerializerProvider provider) throws IOException {
		gen.writeString(AbiturFachConverter.instance.convertToDatabaseColumn(value));
	}

}
