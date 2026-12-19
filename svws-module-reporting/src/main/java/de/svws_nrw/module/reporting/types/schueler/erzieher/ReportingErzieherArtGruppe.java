package de.svws_nrw.module.reporting.types.schueler.erzieher;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import de.svws_nrw.module.reporting.types.ReportingBaseType;
import de.svws_nrw.module.reporting.types.schueler.ReportingSchueler;

/**
 * Basis-Klasse im Rahmen des Reportings für Daten vom Typ Erzieher-Art-Gruppe.
 * Sie gruppiert verschiedene Erzieher gleicher Art zusammen, um sie als gemeinsamen Erzieher in Reports ansprechen zu können.
 */
public class ReportingErzieherArtGruppe extends ReportingBaseType {
	private static final String UND_SPACES = " und ";

	/** Bezeichnung der gruppierten Erzieher-Art. */
	protected String bezeichnung;

	/** Die Erzieher in dieser Gruppe. */
	protected List<ReportingErzieher> erzieher;

	/** Die Anzahl der Erzieher in dieser Gruppe. */
	private final int erzieherAnzahl;

	/** id der gruppierten Erzieher-Art. */
	protected long id;

	/** Der Schüler, dem diese Erziehergruppe zugeordnet ist. */
	protected ReportingSchueler schueler;

	/** Der Wert der Sortierung der gruppierten Erzieher-Art. */
	protected Integer sortierung;

	/**
	 * Erstellt ein neues Reporting-Objekt auf Basis dieser Klasse.
	 *
	 * @param bezeichnung	Bezeichnung der gruppierten Erzieher-Art.
	 * @param erzieher 		Die Erzieher in dieser Gruppe.
	 * @param id			Die id der gruppierten Erzieher-Art.
	 * @param schueler		Der Schüler, dem diese Erziehergruppe zugeordnet ist.
	 * @param sortierung 	Der Wert der Sortierung der gruppierten Erzieher-Art.
	 */
	public ReportingErzieherArtGruppe(final String bezeichnung, final List<ReportingErzieher> erzieher, final long id, final ReportingSchueler schueler,
			final Integer sortierung) {
		this.bezeichnung = ersetzeNullBlankTrim(bezeichnung);
		this.erzieher = (erzieher != null) ? new ArrayList<>(erzieher.stream().filter(Objects::nonNull).toList()) : new ArrayList<>();
		this.id = id;
		this.schueler = schueler;
		this.sortierung = sortierung;
		this.erzieherAnzahl = this.erzieher.size();
	}

	// ##### Berechnete Felder #####

	/**
	 * Erzeugt die Briefanschrift mit den Nachnamen als Liste von Zeilen.
	 *
	 * @return Die Zeilen der Briefanschrift
	 */
	public List<String> anschriftNachnameZeilen() {
		return erstelleAnschriftZeilen(0);
	}

	/**
	 * Erzeugt die Briefanschrift mit je einem Vornamen und den Nachnamen als Liste von Zeilen.
	 *
	 * @return Die Zeilen der Briefanschrift
	 */
	public List<String> anschriftVornameNachnameZeilen() {
		return erstelleAnschriftZeilen(1);
	}

	/**
	 * Erzeugt die Briefanschrift mit allen Vornamen und den Nachnamen als Liste von Zeilen.
	 *
	 * @return Die Zeilen der Briefanschrift
	 */
	public List<String> anschriftVornamenNachnameZeilen() {
		return erstelleAnschriftZeilen(2);
	}


	/**
	 * Erzeugt die Briefanschrift als Liste von Zeilen: je Erzieher eine Anrede, danach die Adresse des ersten Erziehers. Die Vorlage setzt die Umbrüche
	 * selbst und gibt jede Zeile maskiert aus.
	 *
	 * @param anredeNamen Format der Anrede (0 = Nachname, 1 = Vorname + Nachname, 2 = Vornamen + Nachname)
	 *
	 * @return Die Zeilen der Briefanschrift; eine leere Liste ohne Erzieher
	 */
	private List<String> erstelleAnschriftZeilen(final int anredeNamen) {
		final List<String> zeilen = new ArrayList<>();
		if ((erzieherAnzahl == 0) || (anredeNamen < 0) || (anredeNamen > 2)) {
			return zeilen;
		}

		for (final ReportingErzieher e : erzieher()) {
			switch (anredeNamen) {
				case 0 -> zeilen.add(e.anredeAnschriftNachname());
				case 1 -> zeilen.add(e.anredeAnschriftVornameNachname());
				default -> zeilen.add(e.anredeAnschriftVornamenNachname());
			}
		}
		zeilen.addAll(erzieher().getFirst().adresseZeilen());

		return zeilen;
	}

	/**
	 * Erzeugt die formale Anrede ("Sehr geehrte") des Erziehers.
	 *
	 * @return Formale Anrede
	 */
	public String briefanredeFormal() {
		if (erzieherAnzahl == 0) {
			return "";
		}

		String result = erzieher().getFirst().briefanredeFormal();

		// Maximal ein zweiter Erzieher kann noch in der Gruppe sein.
		if (erzieherAnzahl > 1) {
			result += ", " + erzieher().getLast().briefanredeFormal().substring(0, 1).toLowerCase() + erzieher().getLast().briefanredeFormal().substring(1);
		}

		return result;
	}

	/**
	 * Erzeugt die persönliche Anrede ("Liebe") des Erziehers.
	 *
	 * @return Persönliche Anrede
	 */
	public String briefanredePersoenlich() {
		if (erzieherAnzahl == 0) {
			return "";
		}

		String result = erzieher().getFirst().briefanredePersoenlich();

		// Maximal ein zweiter Erzieher kann noch in der Gruppe sein.
		if (erzieherAnzahl > 1) {
			result += ", " + erzieher().getLast().briefanredePersoenlich().substring(0, 1).toLowerCase()
					+ erzieher().getLast().briefanredePersoenlich().substring(1);
		}

		return result;
	}

	/**
	 * Erzeugt die privaten E-Mail-Adressen der Erzieher als Liste von Zeilen. Leere Adressen entfallen.
	 *
	 * @return Die E-Mail-Adressen, je Zeile eine
	 */
	public List<String> emailAdressenZeilen() {
		final List<String> zeilen = new ArrayList<>();
		if (erzieherAnzahl == 0) {
			return zeilen;
		}

		if (!erzieher().getFirst().emailPrivat().isEmpty()) {
			zeilen.add(erzieher().getFirst().emailPrivat());
		}

		// Maximal ein zweiter Erzieher kann noch in der Gruppe sein.
		if ((erzieherAnzahl > 1) && !erzieher().getLast().emailPrivat().isEmpty()) {
			zeilen.add(erzieher().getLast().emailPrivat());
		}

		return zeilen;
	}

	/**
	 * Erzeugt eine Liste aller E-Mail-Adressen in der Form einer durch Semikolon getrennten Liste.
	 *
	 * @return E-Mail-Liste durch Semikolon getrennt.
	 */
	public String emailAdressenListe() {
		if (erzieherAnzahl == 0) {
			return "";
		}

		String result = erzieher().getFirst().emailPrivat();

		// Maximal ein zweiter Erzieher kann noch in der Gruppe sein.
		if (erzieherAnzahl > 1) {
			result += (!result.isEmpty() ? ";" : "") + erzieher().getLast().emailPrivat();
		}

		return result;
	}

	/**
	 * Gibt an, ob ein Erzieher in der Gruppe gemäß Beschreibung der volljährige Schüler selbst ist.
	 *
	 * @return true, wenn einer der Erzieher ein Schüler ist, sonst false
	 */
	public boolean istVolljaehrigerSchueler() {
		if ((this.erzieher.size() != 1)) {
			return false;
		}
		final ReportingErzieherArt erzieherArt = this.erzieher.getFirst().art;
		if (erzieherArt == null) {
			return false;
		}
		return (erzieherArt.bezeichnung().toLowerCase().contains("schüler") && erzieherArt.bezeichnung().toLowerCase().contains("ist volljährig"));
	}

	/**
	 * Erzeugt den vollständigen Namen, Nachname zuerst.
	 *
	 * @return Vollständiger Name.
	 */
	public String nachnameVorname() {
		if (erzieherAnzahl == 0) {
			return "";
		}

		String result = "";
		// Maximal zwei Erzieher können in einer Gruppe sein.
		if (erzieherAnzahl == 1) {
			result = erzieher().getFirst().nachnameVorname();
		} else {
			final ReportingErzieher e1 = erzieher().getFirst();
			final ReportingErzieher e2 = erzieher().getLast();
			if (e1.nachname().equals(e2.nachname())) {
				result = e1.nachnameVorname() + UND_SPACES + e2.vorname();
			} else {
				result = e1.nachnameVorname() + UND_SPACES + e2.nachnameVorname();
			}
		}

		return result;
	}

	/**
	 * Erzeugt den vollständigen Namen mit Titel, Nachname zuerst
	 *
	 * @return Vollständiger Name.
	 */
	public String nachnameVornameMitTitel() {
		if (erzieherAnzahl == 0) {
			return "";
		}

		String result = "";
		// Maximal zwei Erzieher können in einer Gruppe sein.
		if (erzieherAnzahl == 1) {
			result = erzieher().getFirst().nachnameVornameMitTitel();
		} else {
			final ReportingErzieher e1 = erzieher().getFirst();
			final ReportingErzieher e2 = erzieher().getLast();
			if (e1.nachname().equals(e2.nachname())) {
				result = e1.nachnameVornameMitTitel() + UND_SPACES + e2.vorname() + (!e2.titel().isEmpty() ? ", " + e2.titel() : "");
			} else {
				result = e1.nachnameVornameMitTitel() + UND_SPACES + e2.nachnameVornameMitTitel();
			}
		}

		return result;
	}

	/**
	 * Erzeugt die Angabe der Postleitzahl.
	 *
	 * @return Postleitzahl
	 */
	public String plz() {
		if (erzieherAnzahl == 0) {
			return "";
		}

		// Eine Erziehergruppe hat immer nur eine Adresse.
		return erzieher().getFirst().plz();
	}

	/**
	 * Erzeugt die Angabe von Postleitzahl und Wohnort.
	 *
	 * @return Postleitzahl und Wohnort
	 */
	public String plzOrt() {
		if (erzieherAnzahl == 0) {
			return "";
		}

		// Eine Erziehergruppe hat immer nur eine Adresse.
		return erzieher().getFirst().plzOrt();
	}

	/**
	 * Erzeugt den geschlechtsspezifischen Ausdruck "Ihr Sohn/Ihre Tochter" im Nominativ.
	 *
	 * @return Geschlechtsspezifischer Ausdruck für "Ihr Sohn/Ihre Tochter" im Nominativ
	 */
	public String sohnTochterNominativ() {
		if (erzieherAnzahl == 0) {
			return "";
		}

		// Eine Erziehergruppe hat immer nur eine Adresse.
		return erzieher().getFirst().sohnTochterNominativ();
	}

	/**
	 * Erzeugt den geschlechtsspezifischen Ausdruck "Ihr Sohn/Ihre Tochter" im Genitiv.
	 *
	 * @return Geschlechtsspezifischer Ausdruck für "Ihr Sohn/Ihre Tochter" im Genitiv
	 */
	public String sohnTochterGenitiv() {
		if (erzieherAnzahl == 0) {
			return "";
		}

		// Eine Erziehergruppe hat immer nur eine Adresse.
		return erzieher().getFirst().sohnTochterGenitiv();
	}

	/**
	 * Erzeugt den geschlechtsspezifischen Ausdruck "Ihr Sohn/Ihre Tochter" im Dativ.
	 *
	 * @return Geschlechtsspezifischer Ausdruck für "Ihr Sohn/Ihre Tochter" im Dativ
	 */
	public String sohnTochterDativ() {
		if (erzieherAnzahl == 0) {
			return "";
		}

		// Eine Erziehergruppe hat immer nur eine Adresse.
		return erzieher().getFirst().sohnTochterDativ();
	}

	/**
	 * Erzeugt den geschlechtsspezifischen Ausdruck "Ihr Sohn/Ihre Tochter" im Akkusativ.
	 *
	 * @return Geschlechtsspezifischer Ausdruck für "Ihr Sohn/Ihre Tochter" im Akkusativ
	 */
	public String sohnTochterAkkusativ() {
		if (erzieherAnzahl == 0) {
			return "";
		}

		// Eine Erziehergruppe hat immer nur eine Adresse.
		return erzieher().getFirst().sohnTochterAkkusativ();
	}

	/**
	 * Erzeugt die Angabe von Straße und Hausnummer.
	 *
	 * @return Straße und Hausnummer
	 */
	public String strassennameHausnummer() {
		if (erzieherAnzahl == 0) {
			return "";
		}

		// Eine Erziehergruppe hat immer nur eine Adresse.
		return erzieher().getFirst().strassennameHausnummer();
	}

	/**
	 * Erzeugt den vollständigen Namen, Vorname zuerst,
	 *
	 * @return Vollständiger Name.
	 */
	public String vornameNachname() {
		if (erzieherAnzahl == 0) {
			return "";
		}

		String result = "";
		// Maximal zwei Erzieher können in einer Gruppe sein.
		if (erzieherAnzahl == 1) {
			result = erzieher().getFirst().vornameNachname();
		} else {
			final ReportingErzieher e1 = erzieher().getFirst();
			final ReportingErzieher e2 = erzieher().getLast();
			if (e1.nachname().equals(e2.nachname())) {
				result = e1.vorname() + UND_SPACES + e2.vornameNachname();
			} else {
				result = e1.vornameNachname() + UND_SPACES + e2.vornameNachname();
			}
		}

		return result;
	}

	/**
	 * Erzeugt den vollständigen Namen mit Titel, Vorname zuerst.
	 *
	 * @return Vollständiger Name.
	 */
	public String vornameNachnameMitTitel() {
		if (erzieherAnzahl == 0) {
			return "";
		}

		String result = "";
		// Maximal zwei Erzieher können in einer Gruppe sein.
		if (erzieherAnzahl == 1) {
			result = erzieher().getFirst().vornameNachnameMitTitel();
		} else {
			final ReportingErzieher e1 = erzieher().getFirst();
			final ReportingErzieher e2 = erzieher().getLast();
			if (e1.nachname().equals(e2.nachname())) {
				result = (e1.titel().isEmpty() ? e1.titel() + " " : "") + e1.vorname() + UND_SPACES + e2.vornameNachnameMitTitel();
			} else {
				result = e1.vornameNachnameMitTitel() + UND_SPACES + e2.vornameNachnameMitTitel();
			}
		}

		return result;
	}

	/**
	 * Erzeugt den Namen des Wohnorts.
	 *
	 * @return Wohnortname
	 */
	public String wohnortname() {
		if (erzieherAnzahl == 0) {
			return "";
		}

		// Eine Erziehergruppe hat immer nur eine Adresse.
		return erzieher().getFirst().wohnortname();
	}

	/**
	 * Erzeugt den Namen des Wohnortsteils.
	 *
	 * @return Wohnortsteilname
	 */
	public String wohnortsteilname() {
		if (erzieherAnzahl == 0) {
			return "";
		}

		// Eine Erziehergruppe hat immer nur eine Adresse.
		return erzieher().getFirst().wohnortsteilname();
	}


	// ##### Getter #####
	/**
	 * Bezeichnung der gruppierten Erzieher-Art.
	 *
	 * @return Inhalt des Feldes bezeichnung; nie {@code null}, bei fehlendem Wert ein leerer String.
	 */
	public String bezeichnung() {
		return bezeichnung;
	}

	/**
	 * Die Erzieher in dieser Gruppe.
	 *
	 * @return Inhalt des Feldes erzieher; nie {@code null}, bei fehlender Zuordnung eine leere Liste.
	 */
	public List<ReportingErzieher> erzieher() {
		return erzieher;
	}

	/**
	 * ID der gruppierten Erzieher-Art.
	 *
	 * @return Inhalt des Feldes id
	 */
	public long id() {
		return id;
	}

	/**
	 * Der Schüler, dem diese Erziehergruppe zugeordnet ist.
	 *
	 * @return Inhalt des Feldes schueler
	 */
	public ReportingSchueler schueler() {
		return schueler;
	}

	/**
	 * Der Wert der Sortierung der gruppierten Erzieher-Art.
	 *
	 * @return Inhalt des Feldes sortierung
	 */
	public Integer sortierung() {
		return sortierung;
	}
}
