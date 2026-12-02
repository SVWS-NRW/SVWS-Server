package de.svws_nrw.schulen.v1;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import de.svws_nrw.schulen.ResourceUtils;
import de.svws_nrw.schulen.v1.data.Schuldatei;
import de.svws_nrw.schulen.v1.data.SchuldateiKataloge;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheit;

/**
 * Stellt den Tests die Daten der mit dem Server ausgelieferten Schuldatei bereit. Das Zusammensetzen der Konten aus den über 8000 einzelnen
 * Ressourcen ist aufwendig. Daher werden die JSON-Texte der Konten und der Kataloge nur einmal je JVM gelesen. Die Objekte werden bei jedem
 * Aufruf neu erzeugt, damit Tests sie verändern können, ohne andere Tests zu beeinflussen.
 */
public final class SchuldateiTestDaten {

	private static final String PREFIX_KONTEN = "{\"organisationseinheit\":[";

	private static final String SUFFIX_KONTEN = "]}";

	private static String konten;

	private static String kataloge;

	/**
	 * Der Standard-Konstruktor
	 */
	private SchuldateiTestDaten() {
		throw new IllegalStateException("Instantiation not allowed");
	}

	/**
	 * Liefert den JSON-Text der vollständigen Konten. Er wird beim ersten Aufruf aus den Ressourcen zusammengesetzt.
	 *
	 * @return der JSON-Text der Konten
	 *
	 * @throws IOException   falls die Ressourcen nicht gelesen werden können
	 */
	public static synchronized String getKonten() throws IOException {
		if (konten == null) {
			konten = SchuldateiResources.readKonten();
		}
		return konten;
	}

	/**
	 * Liefert den JSON-Text der Kataloge. Er wird beim ersten Aufruf aus den Ressourcen gelesen.
	 *
	 * @return der JSON-Text der Kataloge
	 */
	public static synchronized String getKataloge() {
		if (kataloge == null) {
			kataloge = ResourceUtils.text(SchuldateiReader.filenameSchuldateiKataloge);
		}
		return kataloge;
	}

	/**
	 * Setzt den JSON-Text der Konten nur aus den ersten Organisationseinheiten des Verweis-Index zusammen. Das entspricht dem Anfang der
	 * vollständigen Konten, ohne diese zu lesen.
	 *
	 * @param anzahl   die Anzahl der Organisationseinheiten
	 *
	 * @return der JSON-Text mit den ersten Organisationseinheiten
	 *
	 * @throws IOException   falls der Verweis-Index nicht gelesen werden kann
	 */
	public static String getKontenAusschnitt(final int anzahl) throws IOException {
		final var organisationseinheiten = SchuldateiResources.readVerweise().stream()
				.limit(anzahl)
				.map(v -> Objects.requireNonNull(SchuldateiResources.readOrganisationseinheit(v.schulnummer()),
						() -> "Die Organisationseinheit " + v.schulnummer() + " der Schuldatei ist nicht vorhanden."))
				.collect(Collectors.joining(","));
		return PREFIX_KONTEN + organisationseinheiten + SUFFIX_KONTEN;
	}

	/**
	 * Liest die vollständige Schuldatei als neues Objekt ein.
	 *
	 * @return die Schuldatei
	 *
	 * @throws IOException   falls die Daten nicht gelesen werden können
	 */
	public static Schuldatei readSchuldatei() throws IOException {
		return SchuldateiReader.readSchuldatei(getKonten());
	}

	/**
	 * Liest die Kataloge als neues Objekt ein.
	 *
	 * @return die Kataloge
	 *
	 * @throws IOException   falls die Daten nicht gelesen werden können
	 */
	public static SchuldateiKataloge readKataloge() throws IOException {
		return SchuldateiReader.readKataloge(getKataloge());
	}

	/**
	 * Liest nur die Organisationseinheit mit der angegebenen Schulnummer ein, ohne die vollständige Schuldatei zu lesen.
	 *
	 * @param schulnummer   die Schulnummer
	 *
	 * @return die Organisationseinheit
	 *
	 * @throws IOException   falls es die Organisationseinheit nicht gibt oder sie nicht gelesen werden kann
	 */
	public static SchuldateiOrganisationseinheit readOrganisationseinheit(final String schulnummer) throws IOException {
		final var json = SchuldateiResources.readOrganisationseinheit(schulnummer);
		if (json == null) {
			throw new IOException("Die Organisationseinheit " + schulnummer + " der Schuldatei ist nicht vorhanden.");
		}
		return SchuldateiReader.createObjectMapper().readValue(json, SchuldateiOrganisationseinheit.class);
	}

	/**
	 * Liest die ersten Organisationseinheiten einer Art in der Reihenfolge des Verweis-Index ein, ohne die vollständige Schuldatei zu lesen.
	 *
	 * @param art      die Art der Organisationseinheiten (z.B. 1 für Schule)
	 * @param anzahl   die Anzahl der Organisationseinheiten
	 *
	 * @return die Organisationseinheiten
	 *
	 * @throws IOException   falls der Verweis-Index oder eine Organisationseinheit nicht gelesen werden kann
	 */
	public static List<SchuldateiOrganisationseinheit> readOrganisationseinheiten(final long art, final int anzahl) throws IOException {
		final var schulnummern = SchuldateiResources.readVerweise().stream()
				.filter(v -> v.art() == art)
				.limit(anzahl)
				.map(SchuldateiResources.Verweis::schulnummer)
				.toList();
		final List<SchuldateiOrganisationseinheit> result = new ArrayList<>();
		for (final String schulnummer : schulnummern) {
			result.add(readOrganisationseinheit(schulnummer));
		}
		return result;
	}

}
