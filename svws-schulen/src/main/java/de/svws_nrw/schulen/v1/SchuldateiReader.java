package de.svws_nrw.schulen.v1;

import java.io.IOException;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.cfg.CoercionAction;
import com.fasterxml.jackson.databind.cfg.CoercionInputShape;

import de.svws_nrw.schulen.ResourceUtils;
import de.svws_nrw.schulen.v1.data.Schuldatei;
import de.svws_nrw.schulen.v1.data.SchuldateiKataloge;
import de.svws_nrw.schulen.v1.data.SchuldateiState;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse stellt Methoden für den Zugriff auf die Schuldatei
 * entweder lokal über die Ressourcen oder über den Webservice zur
 * Verfügung.
 */
public final class SchuldateiReader {

	/** Der Dateipfad in den Ressourcen, wo die lokale Version der Katalgeinträge der Schuldatei liegt */
	public static final @NotNull String filenameSchuldateiKataloge = "de/svws_nrw/schulen/v1/data/SchuldateiKataloge.json";


	/** Der Dateipfad in den Ressourcen, wo der Datenstand (Abrufzeitpunkt und Hashwerte) der lokalen Version der Schuldatei liegt */
	public static final @NotNull String filenameSchuldateiState = "de/svws_nrw/schulen/v1/data/SchuldateiState.json";


	/**
	 * Erstellt einen fehlertoleranten {@link ObjectMapper} für das Einlesen der JSON-Dateien
	 * der Schuldatei. Unbekannte Felder werden ignoriert, Zahlen und Strings dürfen
	 * gegenseitig umgewandelt werden (der Webservice liefert beides gemischt), leere
	 * Strings werden als leerer Wert bzw. null behandelt und einzelne Werte dürfen
	 * statt einer Liste auftreten.
	 *
	 * @return der ObjectMapper
	 */
	public static @NotNull ObjectMapper createObjectMapper() {
		final ObjectMapper mapper = new ObjectMapper();
		mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		mapper.configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);
		mapper.configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);
		mapper.configure(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES, false);
		mapper.coercionConfigDefaults()
			.setAcceptBlankAsEmpty(true)
			.setCoercion(CoercionInputShape.EmptyString, CoercionAction.AsEmpty);
		return mapper;
	}


	/**
	 * Liest die Schuldatei (Export "konten" des Webservices) aus dem übergebenen JSON-Text ein.
	 *
	 * @param json   der JSON-Text
	 *
	 * @return die Schuldatei
	 *
	 * @throws IOException   falls der JSON-Text nicht gelesen werden kann
	 */
	public static @NotNull Schuldatei readSchuldatei(final String json) throws IOException {
		if (json == null) {
			throw new IOException("Es wurde kein JSON-Text für die Schuldatei übergeben.");
		}
		return createObjectMapper().readValue(json, Schuldatei.class);
	}


	/**
	 * Liest die Kataloge der Schuldatei (Export "katalog" des Webservices) aus dem übergebenen JSON-Text ein.
	 *
	 * @param json   der JSON-Text
	 *
	 * @return die Kataloge
	 *
	 * @throws IOException   falls der JSON-Text nicht gelesen werden kann
	 */
	public static @NotNull SchuldateiKataloge readKataloge(final String json) throws IOException {
		if (json == null) {
			throw new IOException("Es wurde kein JSON-Text für die Kataloge der Schuldatei übergeben.");
		}
		return createObjectMapper().readValue(json, SchuldateiKataloge.class);
	}


	/**
	 * Liest den Datenstand der Schuldatei (Abrufzeitpunkt und Hashwerte) aus dem übergebenen JSON-Text ein.
	 *
	 * @param json   der JSON-Text
	 *
	 * @return der Datenstand
	 *
	 * @throws IOException   falls der JSON-Text nicht gelesen werden kann
	 */
	public static @NotNull SchuldateiState readState(final String json) throws IOException {
		if (json == null) {
			throw new IOException("Es wurde kein JSON-Text für den Datenstand der Schuldatei übergeben.");
		}
		return createObjectMapper().readValue(json, SchuldateiState.class);
	}


	/**
	 * Liefert den Datenstand der in den Ressourcen mitgelieferten Schuldatei.
	 *
	 * @return der Datenstand
	 *
	 * @throws IOException   falls der Datenstand nicht gelesen werden kann
	 */
	public static @NotNull SchuldateiState getLocalState() throws IOException {
		return readState(ResourceUtils.text(filenameSchuldateiState));
	}


	/**
	 * Der Standard-Konstruktor
	 */
	private SchuldateiReader() {
		// dieser private Konstruktur verhindert das Instantiieren dieser Klasse über den Standard-Konstruktor
	}

}
