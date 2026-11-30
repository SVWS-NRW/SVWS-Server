package de.svws_nrw.schulen.v1.generator;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.schulen.v1.data.SchuldateiIssue;
import de.svws_nrw.schulen.v1.utils.SchuldateiManager;
import de.svws_nrw.schulen.v1.webservice.SchuldateiFetchResult;
import de.svws_nrw.schulen.v1.webservice.SchuldateiFormatException;
import de.svws_nrw.schulen.v1.webservice.SchuldateiJsonChecker;
import de.svws_nrw.schulen.v1.webservice.SchuldateiWebservice;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse prüft die vom Webservice abgerufenen Daten der Schuldatei streng auf Konsistenz. Sie wird vom Aktualisieren der
 * mitgelieferten Dateien ({@link SchuldateiResourceUpdater}) und vom Live-Test verwendet und ist nur für den Build und Tests gedacht.
 * Die Klasse wird nicht transpiliert.
 */
public final class SchuldateiConsistencyChecker {

	/** Die Mindestanzahl an Organisationseinheiten, die der Webservice liefern muss */
	public static final int MIN_ORGANISATIONSEINHEITEN = 1000;

	/** Die Mindestanzahl an Katalogeinträgen, die der Webservice liefern muss */
	public static final int MIN_KATALOGEINTRAEGE = 100;

	/**
	 * Prüft die abgerufenen Daten streng und gibt die gefundenen Abweichungen zurück. Inhaltliche Befunde der Validierung
	 * werden nur als Warnung ausgegeben und gelten nicht als Abweichung.
	 *
	 * @param fetchResult   das Ergebnis des Abrufs, das bereits auf Kompatibilität geprüft ist
	 * @param out           die Ausgabe für Hinweise und Warnungen
	 *
	 * @return die Abweichungen (leer, wenn die Daten den Erwartungen entsprechen)
	 *
	 * @throws SchuldateiFormatException   falls die JSON-Texte nicht gelesen werden können
	 */
	public static @NotNull List<String> check(final @NotNull SchuldateiFetchResult fetchResult, final @NotNull PrintStream out) throws SchuldateiFormatException {
		final List<String> deviations = new ArrayList<>();

		// Zusätzliche Felder weisen auf ein erweitertes Datenformat hin
		final List<String> additional = new ArrayList<>();
		additional.addAll(SchuldateiJsonChecker.findAdditionalFieldsSchuldatei(fetchResult.jsonKonten(), SchuldateiWebservice.URL_KONTEN));
		additional.addAll(SchuldateiJsonChecker.findAdditionalFieldsKataloge(fetchResult.jsonKatalog(), SchuldateiWebservice.URL_KATALOG));
		if (!additional.isEmpty()) {
			deviations.add("Das Datenformat des Webservices wurde erweitert. Die folgenden Felder sind in den Datentypen des Moduls (Package "
					+ "de.svws_nrw.schulen.v1.data) nicht vorhanden und sollten dort neu aufgenommen werden:\n  - " + String.join("\n  - ", additional));
		}

		// Jede Organisationseinheit braucht eine gültige Schulnummer (höchstens sechs Ziffern), da sie für die Dateien und die Datenbank der Schlüssel ist
		final List<String> ungueltig = fetchResult.schuldatei().organisationseinheit.stream().map(oe -> oe.schulnummer)
				.filter(nr -> !SchuldateiResourceGenerator.PATTERN_SCHULNUMMER.matcher(nr).matches()).toList();
		if (!ungueltig.isEmpty()) {
			deviations.add("Es gibt " + ungueltig.size() + " Organisationseinheiten ohne gültige Schulnummer (erwartet werden bis zu sechs Ziffern), z.B. '"
					+ String.join("', '", ungueltig.stream().limit(5).toList()) + "'.");
		}

		// Plausibilität der Menge der Daten
		if (fetchResult.schuldatei().organisationseinheit.size() < MIN_ORGANISATIONSEINHEITEN) {
			deviations.add("Es wurden nur " + fetchResult.schuldatei().organisationseinheit.size() + " Organisationseinheiten geliefert (erwartet: mindestens "
					+ MIN_ORGANISATIONSEINHEITEN + ").");
		}
		if (fetchResult.kataloge().katalog.size() < MIN_KATALOGEINTRAEGE) {
			deviations.add("Es wurden nur " + fetchResult.kataloge().katalog.size() + " Katalogeinträge geliefert (erwartet: mindestens "
					+ MIN_KATALOGEINTRAEGE + ").");
		}

		// Aufbau des Managers: Schlägt fehl, wenn z.B. ein benötigter Katalog nicht geliefert wird
		SchuldateiManager manager = null;
		try {
			manager = new SchuldateiManager(fetchResult.schuldatei(), fetchResult.kataloge());
		} catch (final RuntimeException e) {
			deviations.add("Aus den Daten lässt sich kein Manager der Schuldatei aufbauen: " + e);
		}
		if (manager != null) {
			final List<SchuldateiIssue> issues = manager.getValidationIssues();
			if (issues.stream().anyMatch(b -> b.message.contains("doppelten Eintrag"))) {
				deviations.add("Die Schulnummern der Organisationseinheiten sind nicht eindeutig.");
			}
			// Inhaltliche Befunde sind Datenfehler des Webservices und führen nur zu einer Warnung
			out.println("Abruf: " + fetchResult.schuldatei().organisationseinheit.size() + " Organisationseinheiten, "
					+ fetchResult.kataloge().katalog.size() + " Katalogeinträge, " + issues.size() + " Befunde bei der Validierung");
			for (final SchuldateiIssue issue : issues) {
				out.println("WARNUNG [" + issue.schulnummer + "] " + issue.bereich + ": " + issue.message);
			}
		}
		return deviations;
	}


	/**
	 * Der Standard-Konstruktor
	 */
	private SchuldateiConsistencyChecker() {
		throw new IllegalStateException("Instantiation not allowed");
	}

}
