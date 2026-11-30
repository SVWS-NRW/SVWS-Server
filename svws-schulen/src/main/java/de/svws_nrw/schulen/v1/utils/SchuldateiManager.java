package de.svws_nrw.schulen.v1.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import de.svws_nrw.schulen.v1.data.Schuldatei;
import de.svws_nrw.schulen.v1.data.SchuldateiIssue;
import de.svws_nrw.schulen.v1.data.SchuldateiKataloge;
import de.svws_nrw.schulen.v1.data.SchuldateiKatalogeintrag;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheit;
import jakarta.validation.constraints.NotNull;


/**
 * Diese Klasse dient dem Verwalten der Daten zu den Organisationseinheiten
 * aus der Schuldatei.
 */
public final class SchuldateiManager {

	/** Die Daten der Schuldatei */
	private final @NotNull Schuldatei _schuldatei;

	/** Die Kataloge zu der Schuldatei */
	private final @NotNull SchuldateiKataloge _kataloge;

	/** Die Kataloge zu der Schuldatei anhand ihrer Namen */
	private final @NotNull Map<String, SchuldateiKatalogManager> _mapKataloge = new HashMap<>();

	/** Der Katalog der Arten von Adressen */
	public final @NotNull SchuldateiKatalogManager katalogAddressarten;

	/** Der Katalog der Arten von Attributen */
	public final @NotNull SchuldateiKatalogManager katalogAttribute;

	/** Der Katalog der Schulbetriebsschlüssel (Betriebsschlüssel)*/
	public final @NotNull SchuldateiKatalogManager katalogSchulbetriebsschluessel;

	/** Der Katalog der Erreichbarkeiten */
	public final @NotNull SchuldateiKatalogManager katalogErreichbarkeiten;

	/** Der Katalog der Foerderschwerpunkte */
	public final @NotNull SchuldateiKatalogManager katalogFoerderschwerpunkte;

	/** Der Katalog der Gliederung */
	public final @NotNull SchuldateiKatalogManager katalogGliederungen;

	/** Der Katalog der Hauptstandortart (Hauptstandortadresse) */
	public final @NotNull SchuldateiKatalogManager katalogHauptstandort;

	/** Der Katalog der Art von Heimen/Internaten */
	public final @NotNull SchuldateiKatalogManager katalogHeimInternat;

	/** Der Katalog der Kommunikationsgruppen */
	public final @NotNull SchuldateiKatalogManager katalogKommunikationsgruppen;

	/** Der Katalog der Liegenschaften */
	public final @NotNull SchuldateiKatalogManager katalogLiegenschaftsarten;

	/** Der Katalog der Merkmal */
	public final @NotNull SchuldateiKatalogManager katalogMerkmale;

	/** Der Katalog der Eigenschaften von Organisationseinheiten */
	public final @NotNull SchuldateiKatalogManager katalogOrganisationseinheitEigenschaften;

	/** Der Katalog der Arten von Organisationseinheiten*/
	public final @NotNull SchuldateiKatalogManager katalogOrganisationseinheitarten;

	/** Der Katalog der Qualitäten zu den Ortskoordinaten */
	public final @NotNull SchuldateiKatalogManager katalogQualitaetenVerortung;

	/** Der Katalog des Rechtstatus von Schulen */
	public final @NotNull SchuldateiKatalogManager katalogRechtsstatus;

	/** Der Katalog der Schularten */
	public final @NotNull SchuldateiKatalogManager katalogSchularten;

	/** Der Katalog der Schulformen */
	public final @NotNull SchuldateiKatalogManager katalogSchulformen;

	/** Der Katalog der Schulträger */
	public final @NotNull SchuldateiKatalogManager katalogArtDerTraegerschaft;

	/** Die Befunde, die beim Aufbau der Schuldatei und der Validierung der Kataloge festgestellt wurden (ohne die Befunde der einzelnen Organisationseinheiten) */
	private final @NotNull List<@NotNull SchuldateiIssue> _issues = new ArrayList<>();

	/** Eine Map mit den Managern für alle Organisationseinheiten, welche den Schulnummern ihrer Organisationseinheiten zugeordnet sind */
	private final @NotNull Map<String, SchuldateiOrganisationseinheitManager> _mapOrganisationseinheitManagerBySchulnummer = new HashMap<>();


	/**
	 * Ermittelt den Manager für den Katalog mit angegebenen Namen aus der übergebenen Map der Katalog-Manager.
	 *
	 * @param nameKatalog   der Name des Katalogs
	 *
	 * @return der Katalog-Manager
	 *
	 * @throws IllegalArgumentException falls kein Katalog mit dem Namen existiert
	 */
	private @NotNull SchuldateiKatalogManager getKatalogFromMap(final @NotNull String nameKatalog) throws IllegalArgumentException {
		final SchuldateiKatalogManager katalog = _mapKataloge.get(nameKatalog);
		if (katalog == null) {
			throw new IllegalArgumentException("Die Kataloge enthält keine Einträge für den Katalog mit dem Namen '" + nameKatalog + "'");
		}
		return katalog;
	}


	/**
	 * Ermittelt den Manager für den Katalog mit angegebenen Namen aus der übergebenen Map der Katalog-Manager.
	 * Ist der Katalog nicht vorhanden, so wird ein leerer Katalog-Manager zurückgegeben. Dies ist für Kataloge
	 * gedacht, die der Webservice nicht zwingend liefert (z.B. LiegenschaftArt im aktuellen Export).
	 *
	 * @param nameKatalog   der Name des Katalogs
	 *
	 * @return der Katalog-Manager
	 */
	private @NotNull SchuldateiKatalogManager getKatalogFromMapOrEmpty(final @NotNull String nameKatalog) {
		final SchuldateiKatalogManager katalog = _mapKataloge.get(nameKatalog);
		return (katalog == null) ? new SchuldateiKatalogManager(nameKatalog) : katalog;
	}


	/**
	 * Erstellt einen neuen Manager und initialisiert diesen mit den übergebenen
	 * Organisationseinheiten der Schuldatei.
	 *
	 * @param schuldatei   die Schuldatei
	 * @param kataloge     die Kataloge zu der Schuldatei
	 */
	public SchuldateiManager(final @NotNull Schuldatei schuldatei, final @NotNull SchuldateiKataloge kataloge) {
		this._schuldatei = schuldatei;
		this._kataloge = kataloge;

		// Durchwandere die Katalog-Einträge und erzeuge die zugehörigen Katalog-Manager
		for (final @NotNull SchuldateiKatalogeintrag eintrag : kataloge.katalog) {
			final SchuldateiKatalogManager katalog =
					_mapKataloge.computeIfAbsent(eintrag.katalog, (final @NotNull String k) -> new SchuldateiKatalogManager(k));
			if (katalog != null) {
				try {
					katalog.addEintrag(eintrag);
				} catch (final IllegalArgumentException e) {
					// Ein fehlerhafter Katalogeintrag (z.B. ein Datum) darf nicht den Aufbau aller anderen verhindern.
					_issues.add(new SchuldateiIssue("", "Katalog " + eintrag.katalog,
							"Der Katalogeintrag mit dem Wert '" + eintrag.wert + "' kann nicht verarbeitet werden, da eine Angabe fehlerhaft ist: " + e.getMessage()));
				}
			}
		}
		katalogAddressarten = getKatalogFromMap("ArtDerAdresse");
		katalogAttribute = getKatalogFromMap("Attribut");
		katalogSchulbetriebsschluessel = getKatalogFromMap("Betriebsschluessel");
		katalogErreichbarkeiten = getKatalogFromMap("Erreichbarkeit");
		katalogFoerderschwerpunkte = getKatalogFromMap("Foerderschwerpunkt");
		katalogGliederungen = getKatalogFromMap("Gliederung");
		katalogHauptstandort = getKatalogFromMap("Hauptstandortadresse");
		katalogHeimInternat = getKatalogFromMap("HeimInternat");
		katalogKommunikationsgruppen = getKatalogFromMap("Kommunikationsgruppe");
		katalogLiegenschaftsarten = getKatalogFromMapOrEmpty("LiegenschaftArt");
		katalogMerkmale = getKatalogFromMap("Merkmal");
		katalogOrganisationseinheitEigenschaften = getKatalogFromMap("OE_Eigenschaften");
		katalogOrganisationseinheitarten = getKatalogFromMap("OrganisationseinheitArt");
		katalogQualitaetenVerortung = getKatalogFromMap("QualitaetVerortung");
		katalogRechtsstatus = getKatalogFromMap("Rechtsstatus");
		katalogSchularten = getKatalogFromMap("Schulart");
		katalogSchulformen = getKatalogFromMap("Schulform");
		katalogArtDerTraegerschaft = getKatalogFromMap("Traeger");

		// validiere die Kataloge
		validiereKatalog(katalogAddressarten);
		validiereKatalog(katalogAttribute);
		validiereKatalog(katalogSchulbetriebsschluessel);
		validiereKatalog(katalogErreichbarkeiten);
		validiereKatalog(katalogFoerderschwerpunkte);
		validiereKatalog(katalogGliederungen);
		validiereKatalog(katalogHauptstandort);
		validiereKatalog(katalogHeimInternat);
		validiereKatalog(katalogKommunikationsgruppen);
		validiereKatalog(katalogLiegenschaftsarten);
		validiereKatalog(katalogMerkmale);
		validiereKatalog(katalogOrganisationseinheitEigenschaften);
		validiereKatalog(katalogOrganisationseinheitarten);
		validiereKatalog(katalogQualitaetenVerortung);
		validiereKatalog(katalogRechtsstatus);
		validiereKatalog(katalogSchularten);
		validiereKatalog(katalogSchulformen);
		validiereKatalog(katalogArtDerTraegerschaft);

		// Durchwandere die Organisationseinheiten und erzeuge Manager für jede Organisationseinheit
		for (final @NotNull SchuldateiOrganisationseinheit organisationseinheit : schuldatei.organisationseinheit) {
			// Prüfe, ob die Schulnummer schonmal eingelesen wurde. In diesem Fall sind die Daten der Schuldatei inkonsistent,
			// der erste Eintrag bleibt erhalten und der doppelte Eintrag wird als Befund gemeldet.
			if (_mapOrganisationseinheitManagerBySchulnummer.containsKey(organisationseinheit.schulnummer)) {
				_issues.add(new SchuldateiIssue(organisationseinheit.schulnummer, "Organisationseinheit",
						"Die Liste mit den Organisationseinheiten enthält mindestens einen doppelten Eintrag (Schulnummer " + organisationseinheit.schulnummer + ")"));
				continue;
			}
			try {
				_mapOrganisationseinheitManagerBySchulnummer.put(organisationseinheit.schulnummer,
						new SchuldateiOrganisationseinheitManager(this, organisationseinheit));
			} catch (final IllegalArgumentException e) {
				// Eine fehlerhafte Angabe (z.B. ein Datum) in einer Organisationseinheit darf nicht den Aufbau aller anderen verhindern.
				_issues.add(new SchuldateiIssue(organisationseinheit.schulnummer, "Organisationseinheit",
						"Die Organisationseinheit kann nicht verarbeitet werden, da eine Angabe fehlerhaft ist: " + e.getMessage()));
			}
		}
	}


	/**
	 * Validiert den übergebenen Katalog und fügt einen festgestellten Befund zu den Befunden hinzu.
	 *
	 * @param katalog   der Katalog-Manager
	 */
	private void validiereKatalog(final @NotNull SchuldateiKatalogManager katalog) {
		try {
			katalog.validate();
		} catch (final IllegalArgumentException e) {
			_issues.add(new SchuldateiIssue("", "Katalog " + katalog.getName(), e.getMessage()));
		}
	}


	/**
	 * Gibt die Befunde zurück, die bei der Validierung der Schuldatei und der Kataloge festgestellt wurden.
	 * Dabei werden auch alle Organisationseinheiten validiert, sofern dies noch nicht erfolgt ist. Ein Befund
	 * bedeutet nicht notwendigerweise einen Fehler in der Schuldatei, sondern kann auch auf eine zu strenge
	 * Prüfung hinweisen. Soll nur eine Organisationseinheit geprüft werden, so ist
	 * {@link SchuldateiOrganisationseinheitManager#getIssues()} zu verwenden.
	 *
	 * @return die Liste der Befunde (leer, wenn keine Befunde vorliegen)
	 */
	public @NotNull List<@NotNull SchuldateiIssue> getValidationIssues() {
		final @NotNull List<@NotNull SchuldateiIssue> result = new ArrayList<>(this._issues);
		final @NotNull HashSet<String> bereitsGeprueft = new HashSet<>();
		for (final @NotNull SchuldateiOrganisationseinheit oe : this._schuldatei.organisationseinheit) {
			// Doppelte Einträge haben keinen eigenen Manager und wurden bereits beim Aufbau als Befund gemeldet.
			if (bereitsGeprueft.add(oe.schulnummer)) {
				final SchuldateiOrganisationseinheitManager manager = this._mapOrganisationseinheitManagerBySchulnummer.get(oe.schulnummer);
				if (manager != null) {
					result.addAll(manager.getIssues());
				}
			}
		}
		return result;
	}


	/**
	 * Gibt die Liste aller Organisationseinheiten der Schuldatei zurück.
	 *
	 * @return die Liste aller Organisationseinheiten der Schuldatei
	 */
	public @NotNull List<SchuldateiOrganisationseinheit> getList() {
		return this._schuldatei.organisationseinheit;
	}


	/**
	 * Gibt den Manager für die Organisationseinheit mit der übergebenen Schulnummer zurück.
	 *
	 * @param schulnummer   die Schulnummer
	 *
	 * @return der Manager für die Organisationseinheit
	 */
	public SchuldateiOrganisationseinheitManager getOrganisationsheinheitManager(final @NotNull String schulnummer) {
		return this._mapOrganisationseinheitManagerBySchulnummer.get(schulnummer);
	}

}
