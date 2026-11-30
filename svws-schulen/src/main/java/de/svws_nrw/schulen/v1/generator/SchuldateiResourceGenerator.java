package de.svws_nrw.schulen.v1.generator;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse erzeugt beim manuellen Aktualisieren (siehe {@link SchuldateiResourceUpdater}) aus der JSON-Datei der Schuldatei (Export konten des Webservices) je Organisationseinheit eine Datei
 * mit ihrem JSON-Text und einen Verweis-Index mit Art, Schulaufsicht und Träger. Dadurch ist der Zugriff auf eine Organisationseinheit über die
 * Schulnummer schnell, ohne die gesamte Datei (ca. 30 MB) zu lesen. Die Klasse ist nur für den Build gedacht und wird nicht transpiliert.
 */
public final class SchuldateiResourceGenerator {

	/** Der Name des Unterverzeichnisses mit den Dateien der Organisationseinheiten */
	public static final String DIR_ORGANISATIONSEINHEITEN = "oe";

	/** Der Name der Datei mit dem Verweis-Index */
	public static final String FILE_VERWEISE = "verweise.csv";

	/** Die Kopfzeile des Verweis-Index */
	public static final String HEADER_VERWEISE = "schulnummer;art;untereschulaufsicht;obereschulaufsicht;schultraeger";

	/** Eine gültige Schulnummer: höchstens sechs Ziffern (Schutz davor, dass die Schulnummer als Dateiname Pfade enthält) */
	public static final Pattern PATTERN_SCHULNUMMER = Pattern.compile("[0-9]{1,6}");

	private static final ObjectMapper MAPPER = new ObjectMapper();

	/**
	 * Erzeugt die Dateien der Organisationseinheiten und den Verweis-Index. Bei doppelten Schulnummern gilt der erste Eintrag.
	 *
	 * @param json        die JSON-Datei der Schuldatei
	 * @param outputDir   das Verzeichnis, in dem die Dateien erzeugt werden
	 *
	 * @return die Anzahl der erzeugten Organisationseinheiten
	 *
	 * @throws IOException   falls der Text kein gültiges JSON ist, keine Liste organisationseinheit enthält, eine Organisationseinheit keine gültige
	 *                        Schulnummer hat oder nicht geschrieben werden kann
	 */
	public static int generate(final @NotNull String json, final @NotNull Path outputDir) throws IOException {
		final Path dirOe = outputDir.resolve(DIR_ORGANISATIONSEINHEITEN);
		Files.createDirectories(dirOe);
		final Set<String> done = new HashSet<>();
		final StringBuilder verweise = new StringBuilder(HEADER_VERWEISE).append('\n');
		try (JsonParser parser = MAPPER.getFactory().createParser(json)) {
			if (parser.nextToken() != JsonToken.START_OBJECT) {
				throw new IOException("Die JSON-Datei der Schuldatei muss ein Objekt sein.");
			}
			while (parser.nextToken() == JsonToken.FIELD_NAME) {
				final String name = parser.currentName();
				parser.nextToken();
				if (!"organisationseinheit".equals(name)) {
					parser.skipChildren();
					continue;
				}
				if (parser.currentToken() != JsonToken.START_ARRAY) {
					throw new IOException("Das Feld organisationseinheit der JSON-Datei der Schuldatei muss eine Liste sein.");
				}
				while (parser.nextToken() == JsonToken.START_OBJECT) {
					final JsonNode node = MAPPER.readTree(parser);
					final String schulnummer = node.path("schulnummer").asText("");
					if (!PATTERN_SCHULNUMMER.matcher(schulnummer).matches()) {
						// Eine Organisationseinheit darf nicht stillschweigend fehlen, da der Datenstand für die vollständige Datei gilt
						throw new IOException("Eine Organisationseinheit hat keine gültige Schulnummer ('" + schulnummer + "', erwartet werden bis zu sechs Ziffern).");
					}
					if (done.add(schulnummer)) {
						Files.writeString(dirOe.resolve(schulnummer + ".json"), node.toString(), StandardCharsets.UTF_8);
						final JsonNode grunddaten = node.path("grunddaten");
						verweise.append(schulnummer).append(';').append(toArt(node.path("oeart").asText(""))).append(';')
								.append(toVerweis(grunddaten.path("untereschulaufsicht"))).append(';').append(toVerweis(grunddaten.path("obereschulaufsicht"))).append(';')
								.append(toVerweis(grunddaten.path("schultraegernummer"))).append('\n');
					}
				}
				Files.writeString(outputDir.resolve(FILE_VERWEISE), verweise.toString(), StandardCharsets.UTF_8);
				return done.size();
			}
		}
		throw new IOException("Die JSON-Datei der Schuldatei enthält keine Liste organisationseinheit.");
	}


	private static long toArt(final String art) {
		try {
			return Long.parseLong(art.trim());
		} catch (@SuppressWarnings("unused") final NumberFormatException e) {
			return 0L;
		}
	}


	private static String toVerweis(final JsonNode node) {
		final String value = node.asText("").trim();
		return PATTERN_SCHULNUMMER.matcher(value).matches() ? value : "";
	}


	/**
	 * Der Standard-Konstruktor
	 */
	private SchuldateiResourceGenerator() {
		throw new IllegalStateException("Instantiation not allowed");
	}

}
