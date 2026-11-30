package de.svws_nrw.schulen.v1;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.schulen.v1.generator.SchuldateiResourceGenerator;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse ermöglicht den schnellen Zugriff auf die Organisationseinheiten der mit dem Server ausgelieferten Schuldatei über die Schulnummer.
 * Dazu liegt für jede Organisationseinheit eine eigene Ressource vor, sowie ein Verweis-Index mit Art, Schulaufsicht und Träger. Beides wird beim
 * manuellen Aktualisieren aus den Daten des Webservices erzeugt (siehe {@link SchuldateiResourceGenerator}) und ist eingecheckt. Die gesamte
 * JSON-Datei der Schuldatei wird nicht abgelegt, sie lässt sich mit {@link #readKonten()} zusammensetzen. Die Klasse wird nicht transpiliert
 * und ist nur für den Server vorgesehen.
 */
public final class SchuldateiResources {

	/** Das Verzeichnis in den Ressourcen mit den erzeugten Dateien der Schuldatei */
	private static final String DIR_RESOURCES = "de/svws_nrw/schulen/v1/data/";

	/**
	 * Ein Eintrag des Verweis-Index.
	 *
	 * @param schulnummer          die Schulnummer der Organisationseinheit
	 * @param art                  die Art der Organisationseinheit (z.B. 1 für Schule), 0 falls unbekannt
	 * @param untereSchulaufsicht  die Schulnummer der zuständigen Schulaufsichtsbehörde oder null
	 * @param obereSchulaufsicht   die Schulnummer der oberen Schulaufsichtsbehörde oder null
	 * @param schultraeger         die Schulnummer des Trägers oder null
	 */
	public record Verweis(@NotNull String schulnummer, long art, String untereSchulaufsicht, String obereSchulaufsicht, String schultraeger) {
	}


	/**
	 * Liest den JSON-Text der Organisationseinheit mit der angegebenen Schulnummer.
	 *
	 * @param schulnummer   die Schulnummer
	 *
	 * @return der JSON-Text oder null, wenn es die Organisationseinheit nicht gibt oder die Schulnummer ungültig ist
	 */
	public static String readOrganisationseinheit(final String schulnummer) {
		if ((schulnummer == null) || !SchuldateiResourceGenerator.PATTERN_SCHULNUMMER.matcher(schulnummer).matches()) {
			return null;
		}
		try (InputStream is = SchuldateiResources.class.getClassLoader()
				.getResourceAsStream(DIR_RESOURCES + SchuldateiResourceGenerator.DIR_ORGANISATIONSEINHEITEN + "/" + schulnummer + ".json")) {
			return (is == null) ? null : new String(is.readAllBytes(), StandardCharsets.UTF_8);
		} catch (@SuppressWarnings("unused") final IOException e) {
			return null;
		}
	}


	/**
	 * Liest den Verweis-Index mit Art, Schulaufsicht und Träger aller Organisationseinheiten.
	 *
	 * @return die Einträge des Verweis-Index in der Reihenfolge der Datei
	 *
	 * @throws IOException   falls der Verweis-Index nicht gelesen werden kann
	 */
	public static @NotNull List<Verweis> readVerweise() throws IOException {
		try (InputStream is = SchuldateiResources.class.getClassLoader().getResourceAsStream(DIR_RESOURCES + SchuldateiResourceGenerator.FILE_VERWEISE)) {
			if (is == null) {
				throw new IOException("Der Verweis-Index der Schuldatei ist nicht vorhanden.");
			}
			final List<Verweis> result = new ArrayList<>();
			final BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
			String line = reader.readLine();
			if (!SchuldateiResourceGenerator.HEADER_VERWEISE.equals(line)) {
				throw new IOException("Der Verweis-Index der Schuldatei hat ein unerwartetes Format.");
			}
			while ((line = reader.readLine()) != null) {
				final String[] parts = line.split(";", -1);
				if (parts.length != 5) {
					throw new IOException("Der Verweis-Index der Schuldatei enthält eine fehlerhafte Zeile: " + line);
				}
				result.add(new Verweis(parts[0], Long.parseLong(parts[1]), empty(parts[2]), empty(parts[3]), empty(parts[4])));
			}
			return result;
		} catch (final NumberFormatException e) {
			throw new IOException("Der Verweis-Index der Schuldatei enthält eine fehlerhafte Art.", e);
		}
	}


	private static String empty(final String value) {
		return value.isEmpty() ? null : value;
	}


	/**
	 * Liest die JSON-Texte aller Organisationseinheiten einer Art. Über den Verweis-Index werden nur diese Einträge gelesen.
	 *
	 * @param art   die Art der Organisationseinheiten (z.B. 1 für Schule)
	 *
	 * @return die JSON-Texte in der Reihenfolge des Verweis-Index
	 *
	 * @throws IOException   falls der Verweis-Index oder ein Eintrag nicht gelesen werden kann
	 */
	public static @NotNull List<String> readOrganisationseinheiten(final long art) throws IOException {
		final List<String> result = new ArrayList<>();
		for (final Verweis verweis : readVerweise()) {
			if (verweis.art() == art) {
				final String json = readOrganisationseinheit(verweis.schulnummer());
				if (json == null) {
					throw new IOException("Die Organisationseinheit " + verweis.schulnummer() + " der Schuldatei ist nicht vorhanden.");
				}
				result.add(json);
			}
		}
		return result;
	}


	/**
	 * Setzt den JSON-Text der Konten (Organisationseinheiten) der mit dem Server ausgelieferten Schuldatei aus den einzelnen Ressourcen in der
	 * Reihenfolge des Verweis-Index zusammen. Der Text ist kompakt und hat dieselbe Struktur wie der Export des Webservices, entspricht aber nicht
	 * Zeichen für Zeichen dessen Originaltext.
	 *
	 * @return der JSON-Text mit der Liste der Organisationseinheiten
	 *
	 * @throws IOException   falls der Verweis-Index oder eine Organisationseinheit nicht gelesen werden kann
	 */
	public static @NotNull String readKonten() throws IOException {
		final List<Verweis> verweise = readVerweise();
		final StringBuilder sb = new StringBuilder(verweise.size() * 4096).append("{\"organisationseinheit\":[");
		boolean first = true;
		for (final Verweis verweis : verweise) {
			final String json = readOrganisationseinheit(verweis.schulnummer());
			if (json == null) {
				throw new IOException("Die Organisationseinheit " + verweis.schulnummer() + " der Schuldatei ist nicht vorhanden.");
			}
			if (!first) {
				sb.append(',');
			}
			first = false;
			sb.append(json);
		}
		return sb.append("]}").toString();
	}


	/**
	 * Der Standard-Konstruktor
	 */
	private SchuldateiResources() {
		throw new IllegalStateException("Instantiation not allowed");
	}

}
