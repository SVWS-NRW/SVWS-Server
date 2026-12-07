package de.svws_nrw.db.converter.current.gost;

import jakarta.persistence.Converter;
import de.svws_nrw.db.converter.DBAttributeConverter;

/**
 * Diese Klasse dient dem Konvertieren der Nummer des Abiturfaches im Abitur. Zulässig sind die Nummern 1 bis 8, da die
 * Abiturprüfung an Waldorfschulen acht Fächer umfasst. Andere Datenbankwerte werden als null gelesen.
 */
@Converter
public final class AbiturFachConverter extends DBAttributeConverter<Integer, String> {

	/** Die Instanz des Konverters */
	public static final AbiturFachConverter instance = new AbiturFachConverter();

	/**
	 * Leerer Standardkonstruktor.
	 */
	public AbiturFachConverter() {
		// leer
	}

	@Override
	public String convertToDatabaseColumn(final Integer value) {
		if (value == null) {
			return null;
		}
		return value.toString();
	}

	@Override
	public Integer convertToEntityAttribute(final String dbData) {
		return ((dbData != null) && dbData.matches("[1-8]")) ? Integer.valueOf(dbData) : null;
	}

	@Override
	public Class<Integer> getResultType() {
		return Integer.class;
	}

	@Override
	public Class<String> getDBType() {
		return String.class;
	}

}
