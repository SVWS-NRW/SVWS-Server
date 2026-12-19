
package de.svws_nrw.module.reporting.types.schule;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import de.svws_nrw.module.reporting.types.ReportingBaseType;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Basis-Klasse im Rahmen des Reportings für Daten vom Typ ReportingNRWSchulkatalogEintrag.
 */
@XmlRootElement
public class ReportingSchuleBasisdatenNRW extends ReportingBaseType {

	/** Die unter Umständen max. dreizeilige Bezeichnung der Schule. */
	protected List<String> bezeichnung;

	/** Die Mailadresse der Schule. */
	protected String email;

	/** Die Faxnummer der Schule. */
	protected String fax;

	/** Die Hausnummer zur Straße, in der die Schule liegt. */
	protected String hausnummer;

	/** Der Ort, in dem die Schule liegt. */
	protected String ort;

	/** Die Postleitzahl des Gebietes an, in dem die Schule liegt. */
	protected String plz;

	/** Die eindeutige Schulnummer der Schule */
	protected long schulnummer;

	/** Der Straßenname der Straße an, in der die Schule liegt. */
	protected String strassenname;

	/** Die Telefonnummer der Schule. */
	protected String telefon;

	/** Ggf. der Hausnummernzusatz der Straße, in der die Schule liegt. */
	protected String hausnummerZusatz;

	/**
	 * Konstruktor zur Initialisierung eines Eintrags im Reporting NRW Schulkatalog.
	 *
	 * @param bezeichnung Die unter Umständen max. dreizeilige Bezeichnung der Schule.
	 * @param email Die Mailadresse der Schule.
	 * @param fax Die Faxnummer der Schule.
	 * @param hausnummer Die Hausnummer zur Straße, in der die Schule liegt.
	 * @param ort Der Ort, in dem die Schule liegt.
	 * @param plz Die Postleitzahl des Gebietes, in dem die Schule liegt.
	 * @param schulnummer Die eindeutige Schulnummer der Schule
	 * @param strassenname Der Straßenname der Straße, in der die Schule liegt.
	 * @param telefon Die Telefonnummer der Schule.
	 * @param hausnummerZusatz Ggf. der Hausnummernzusatz der Straße, in der die Schule liegt.
	 */
	@SuppressWarnings("java:S107") // Konstruktoren mit zu vielen Parametern (gemäß SonarQube) werden aktuell toleriert und nicht refacored (Stand 2026-04).
	public ReportingSchuleBasisdatenNRW(final List<String> bezeichnung, final String email, final String fax,
			final String hausnummer, final String ort, final String plz, final long schulnummer, final String strassenname, final String telefon,
			final String hausnummerZusatz) {
		this.bezeichnung = (bezeichnung != null) ? new ArrayList<>(bezeichnung.stream().filter(Objects::nonNull).toList()) : new ArrayList<>();
		this.email = ersetzeNullBlankTrim(email);
		this.fax = ersetzeNullBlankTrim(fax);
		this.hausnummer = ersetzeNullBlankTrim(hausnummer);
		this.ort = ersetzeNullBlankTrim(ort);
		this.plz = ersetzeNullBlankTrim(plz);
		this.schulnummer = schulnummer;
		this.strassenname = ersetzeNullBlankTrim(strassenname);
		this.telefon = ersetzeNullBlankTrim(telefon);
		this.hausnummerZusatz = ersetzeNullBlankTrim(hausnummerZusatz);
	}

	// ##### Berechnete Felder #####

	/**
	 * Stellt die Anschrift der Schule als einzeiligen Text zur Verfügung.
	 *
	 * @return Anschrift der Schule einzeilig
	 */
	public String anschriftEinzeilig() {
		return erstelleAnschrift(bezeichnungSchuleZeileEins(), ", ");
	}

	/**
	 * Stellt die Anschrift der Schule als ein mehrzeiliges Feld zur Verfügung.
	 *
	 * @return Anschrift der Schule
	 */
	public String anschrift() {
		return erstelleAnschrift(bezeichnungSchuleZeileEins(), "%n");
	}

	/**
	 * Stellt die Anschrift mit vollständiger Bezeichnung der Schule als ein mehrzeiliges Feld zur Verfügung.
	 *
	 * @return Anschrift der Schule
	 */
	public String anschriftVollstaendig() {
		return erstelleAnschrift(this.bezeichnungSchuleMehrzeilig(), "%n");
	}

	/**
	 * Stellt die Anschrift mit vollständiger Bezeichnung der Schule als Liste von Zeilen zur Verfügung. Die Vorlage setzt die Umbrüche selbst und gibt
	 * jede Zeile maskiert aus.
	 *
	 * @return Die Zeilen der Anschrift; eine leere Liste, wenn die erste Bezeichnung fehlt
	 */
	public List<String> anschriftVollstaendigZeilen() {
		final List<String> zeilen = new ArrayList<>(bezeichnungSchuleZeilen());
		if (zeilen.isEmpty()) {
			return zeilen;
		}
		if (!this.strassennameHausnummer().isBlank()) {
			zeilen.add(this.strassennameHausnummer());
		}
		zeilen.add(this.plzOrt());
		return zeilen;
	}

	/**
	 * Stellt die drei einzelnen Bezeichnungsfelder der Schule als ein mehrzeiliges Feld zur Verfügung.
	 *
	 * @return Mehrzeiliges Bezeichnungsfeld
	 */
	public String bezeichnungSchuleMehrzeilig() {
		return erstelleBezeichnungSchuleMehrzeilig("%n");
	}

	/**
	 * Stellt die Bezeichnungsfelder der Schule als Liste von Zeilen zur Verfügung. Leere Felder entfallen. Die Vorlage setzt die Umbrüche selbst und gibt
	 * jede Zeile maskiert aus.
	 *
	 * @return Die Zeilen der Bezeichnung; eine leere Liste, wenn die erste Bezeichnung fehlt
	 */
	public List<String> bezeichnungSchuleZeilen() {
		final List<String> zeilen = new ArrayList<>();
		final String ersteZeile = bezeichnungSchuleZeileEins();
		if (ersteZeile.isEmpty()) {
			return zeilen;
		}
		zeilen.add(ersteZeile);
		for (int i = 1; i < bezeichnung.size(); i++) {
			final String aktuellerTeil = bezeichnung.get(i);
			if ((aktuellerTeil != null) && (!aktuellerTeil.trim().isEmpty())) {
				zeilen.add(aktuellerTeil.trim());
			}
		}
		return zeilen;
	}

	/**
	 * Stellt das erste der drei Bezeichnungsfelder der Schule zur Verfügung.
	 *
	 * @return Die erste Bezeichnung der Schule oder ein Leerstring, falls keine Bezeichnung vorhanden ist
	 */
	public String bezeichnungSchuleZeileEins() {
		return bezeichnung.isEmpty() ? "" : ersetzeNullBlankTrim(bezeichnung.getFirst());
	}

	/**
	 * Stellt das zweite der drei Bezeichnungsfelder der Schule zur Verfügung.
	 *
	 * @return Die zweite Bezeichnung der Schule oder ein Leerstring, falls keine zweite Bezeichnung vorhanden ist
	 */
	public String bezeichnungSchuleZeileZwei() {
		return (bezeichnung.size() < 2) ? "" : ersetzeNullBlankTrim(bezeichnung.get(1));
	}

	/**
	 * Erzeugt die Angabe von Postleitzahl und Wohnort.
	 *
	 * @return Postleitzahl und Wohnort
	 */
	public String plzOrt() {
		if (this.plz.isEmpty()) {
			return "";
		}
		return (this.plz + " " + this.ort).trim();
	}

	/**
	 * Stellt die Rücksendeinformation im Fensterumschlag der Schule zur Verfügung.
	 *
	 * @return Rücksendeinformation
	 */
	public String ruecksendeinformation() {
		return erstelleAnschrift(bezeichnungSchuleZeileEins(), " - ");
	}

	/**
	 * Erzeugt die Angabe von Straße und Hausnummer.
	 *
	 * @return Straße und Hausnummer
	 */
	public String strassennameHausnummer() {
		if (this.strassenname.isEmpty()) {
			return "";
		}
		return (this.strassenname
				+ (!this.hausnummer.isEmpty() ? (" " + this.hausnummer) : "")
				+ ((!this.hausnummer.isEmpty() && !this.hausnummerZusatz.isEmpty()) ? (" " + this.hausnummerZusatz) : ""))
				.trim();
	}



	// ##### Getter #####

	/**
	 * Die unter Umständen max. dreizeilige Bezeichnung der Schule.
	 *
	 * @return Die dreizeilige Bezeichnung der Schule; nie {@code null}, bei fehlender Zuordnung eine leere Liste.
	 */
	public List<String> bezeichnung() {
		return bezeichnung;
	}

	/**
	 * Gibt die Mailadresse der Schule zurück.
	 *
	 * @return die Mailadresse der Schule; nie {@code null}, bei fehlendem Wert ein leerer String.
	 */
	public String email() {
		return this.email;
	}

	/**
	 * Gibt die Faxnummer der Schule zurück.
	 *
	 * @return die Faxnummer der Schule; nie {@code null}, bei fehlendem Wert ein leerer String.
	 */
	public String fax() {
		return this.fax;
	}

	/**
	 * Gibt die Hausnummer zur Straße, in der die Schule liegt, zurück.
	 *
	 * @return die Hausnummer zur Straße; nie {@code null}, bei fehlendem Wert ein leerer String.
	 */
	public String hausnummer() {
		return this.hausnummer;
	}

	/**
	 * Gibt den Ort an, in dem die Schule liegt, zurück.
	 *
	 * @return Ort der Schule; nie {@code null}, bei fehlendem Wert ein leerer String.
	 */
	public String ort() {
		return this.ort;
	}

	/**
	 * Gibt die Postleitzahl des Gebietes an, in dem die Schule liegt, zurück.
	 *
	 * @return die Postleitzahl der Schule; nie {@code null}, bei fehlendem Wert ein leerer String.
	 */
	public String plz() {
		return this.plz;
	}

	/**
	 * Die eindeutige Schulnummer der Schule
	 *
	 * @return die Schulnummer der Schule
	 */
	public long schulnummer() {
		return schulnummer;
	}

	/**
	 * Gibt den Straßennamen der Straße an, in der die Schule liegt, zurück.
	 *
	 * @return den Straßennamen der Schule; nie {@code null}, bei fehlendem Wert ein leerer String.
	 */
	public String strassenname() {
		return this.strassenname;
	}

	/**
	 * Gibt die Telefonnummer der Schule zurück.
	 *
	 * @return die Telefonnummer der Schule; nie {@code null}, bei fehlendem Wert ein leerer String.
	 */
	public String telefon() {
		return this.telefon;
	}

	/**
	 * Gibt den Hausnummernzusatz der Straße an, in der die Schule liegt, zurück.
	 *
	 * @return den Hausnummernzusatz der Straße; nie {@code null}, bei fehlendem Wert ein leerer String.
	 */
	public String hausnummerZusatz() {
		return this.hausnummerZusatz;
	}


	// ##### Hilfsmethoden #####

	private String erstelleAnschrift(final String schulbezeichnung, final String trennerOderUmbruch) {
		if (schulbezeichnung.isBlank()) {
			return "";
		}
		return schulbezeichnung + trennerOderUmbruch
				+ this.strassennameHausnummer() + (this.strassennameHausnummer().isBlank() ? "" : trennerOderUmbruch)
				+ this.plzOrt();
	}

	private String erstelleBezeichnungSchuleMehrzeilig(final String umbruch) {
		return String.join(umbruch, bezeichnungSchuleZeilen());
	}

}
