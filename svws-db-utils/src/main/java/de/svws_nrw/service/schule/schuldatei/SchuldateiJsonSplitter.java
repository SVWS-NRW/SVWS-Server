package de.svws_nrw.service.schule.schuldatei;

import java.io.IOException;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import de.svws_nrw.schulen.v1.generator.SchuldateiResourceGenerator;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse zerlegt die JSON-Datei der Schuldatei (Export konten des Webservices) in die JSON-Texte der einzelnen
 * Organisationseinheiten und setzt diese wieder zusammen. Die Datei hat ca. 30 MB, wird aber nur eintragsweise gelesen,
 * sodass nie die gesamte Datei als Baum im Speicher liegt.
 */
public final class SchuldateiJsonSplitter {

	/** Der Name der Liste mit den Organisationseinheiten in der JSON-Datei */
	private static final String NAME_LIST = "organisationseinheit";

	/** Der Name des Feldes mit der Schulnummer einer Organisationseinheit */
	private static final String NAME_SCHULNUMMER = "schulnummer";

	/** Die maximale Länge einer Schulnummer (Länge der Spalten in der Datenbank) */
	private static final int MAX_LENGTH_SCHULNUMMER = 6;

	/** Der ObjectMapper zum Lesen der einzelnen Einträge */
	private static final ObjectMapper MAPPER = new ObjectMapper();

	/**
	 * Eine Organisationseinheit der Schuldatei mit den Angaben, die in eigenen Spalten abgelegt werden.
	 *
	 * @param schulnummer                    die Schulnummer
	 * @param art                            die Art der Organisationseinheit (0, falls sie fehlt oder nicht numerisch ist)
	 * @param schulnummerSchulaufsicht       die Schulnummer der zuständigen Schulaufsichtsbehörde (untere Schulaufsicht) oder null
	 * @param schulnummerObereSchulaufsicht  die Schulnummer der oberen Schulaufsichtsbehörde oder null
	 * @param schulnummerTraeger             die Schulnummer des Trägers oder null
	 * @param json                           der kompakte JSON-Text der Organisationseinheit
	 */
	public record Part(@NotNull String schulnummer, long art, String schulnummerSchulaufsicht, String schulnummerObereSchulaufsicht, String schulnummerTraeger,
			@NotNull String json) {
	}


	/**
	 * Zerlegt die JSON-Datei in die Organisationseinheiten. Ein Eintrag ohne gültige Schulnummer und eine doppelte
	 * Schulnummer werden abgewiesen, da sonst Einträge der Datei verloren gingen.
	 *
	 * @param json   die JSON-Datei der Schuldatei
	 *
	 * @return die Organisationseinheiten je Schulnummer in der Reihenfolge der Datei
	 *
	 * @throws IOException   falls die Datei kein gültiges JSON ist, keine Liste organisationseinheit enthält oder eine Organisationseinheit keine gültige
	 *                        Schulnummer hat oder eine Schulnummer mehrfach vorkommt
	 */
	public static @NotNull Map<String, Part> split(final @NotNull String json) throws IOException {
		final Map<String, Part> result = new LinkedHashMap<>();
		forEach(json, (schulnummer, node) -> {
			// Die Schulnummer ist der Schlüssel (höchstens sechs Ziffern), eine Organisationseinheit darf nicht stillschweigend fehlen
			if ((schulnummer == null) || (!SchuldateiResourceGenerator.PATTERN_SCHULNUMMER.matcher(schulnummer).matches())) {
				throw new IOException("Eine Organisationseinheit hat keine gültige Schulnummer ('" + ((schulnummer == null) ? "" : schulnummer)
						+ "', erwartet werden bis zu sechs Ziffern).");
			}
			final JsonNode grunddaten = node.path("grunddaten");
			final Part part = new Part(schulnummer, toArt(node.path("oeart").asText("")), toSchulnummer(grunddaten.path("untereschulaufsicht")),
					toSchulnummer(grunddaten.path("obereschulaufsicht")), toSchulnummer(grunddaten.path("schultraegernummer")), node.toString());
			if (result.putIfAbsent(schulnummer, part) != null) {
				throw new IOException("Die Schulnummer " + schulnummer + " kommt in mehreren Organisationseinheiten vor.");
			}
			return true;
		});
		return result;
	}


	private static long toArt(final String art) {
		try {
			return Long.parseLong(art.trim());
		} catch (@SuppressWarnings("unused") final NumberFormatException e) {
			return 0L;
		}
	}


	private static String toSchulnummer(final JsonNode node) {
		final String value = node.asText("").trim();
		return (value.isEmpty() || (value.length() > MAX_LENGTH_SCHULNUMMER)) ? null : value;
	}


	/**
	 * Setzt die JSON-Texte der Organisationseinheiten zu einer JSON-Datei der Schuldatei zusammen.
	 *
	 * @param parts   die JSON-Texte der Organisationseinheiten
	 *
	 * @return die JSON-Datei
	 */
	public static @NotNull String assemble(final @NotNull Collection<String> parts) {
		return "{\"" + NAME_LIST + "\":[" + String.join(",", parts) + "]}";
	}


	/** Die Verarbeitung eines Eintrages, gibt zurück, ob weitergelesen werden soll */
	@FunctionalInterface
	private interface Visitor {

		boolean visit(String schulnummer, JsonNode node) throws IOException;

	}


	private static void forEach(final @NotNull String json, final @NotNull Visitor visitor) throws IOException {
		try (JsonParser parser = MAPPER.getFactory().createParser(json)) {
			if (parser.nextToken() != JsonToken.START_OBJECT) {
				throw new IOException("Die JSON-Datei der Schuldatei muss ein Objekt sein.");
			}
			while (parser.nextToken() == JsonToken.FIELD_NAME) {
				final String name = parser.currentName();
				parser.nextToken();
				if (!NAME_LIST.equals(name)) {
					parser.skipChildren();
					continue;
				}
				if (parser.currentToken() != JsonToken.START_ARRAY) {
					throw new IOException("Das Feld " + NAME_LIST + " der JSON-Datei der Schuldatei muss eine Liste sein.");
				}
				while (parser.nextToken() == JsonToken.START_OBJECT) {
					final JsonNode node = MAPPER.readTree(parser);
					final JsonNode schulnummer = node.get(NAME_SCHULNUMMER);
					if (!visitor.visit((schulnummer == null) ? null : schulnummer.asText(), node)) {
						return;
					}
				}
				return;
			}
			throw new IOException("Die JSON-Datei der Schuldatei enthält keine Liste " + NAME_LIST + ".");
		}
	}


	/**
	 * Der Standard-Konstruktor
	 */
	private SchuldateiJsonSplitter() {
		throw new IllegalStateException("Instantiation not allowed");
	}

}
