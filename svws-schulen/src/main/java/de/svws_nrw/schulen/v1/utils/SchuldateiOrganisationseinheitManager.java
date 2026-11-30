package de.svws_nrw.schulen.v1.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.svws_nrw.schulen.v1.data.SchuldateiIssue;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheit;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitAdresse;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitEigenschaft;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitGliederung;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitGrunddaten;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitMerkmal;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitSchulform;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse dient dem Verwalten einer Organisationseinheit
 * aus der Schuldatei.
 * Die Zugriffe, welche intern Caches befüllen, sind synchronisiert, sodass der Manager
 * auf dem Server von mehreren Threads parallel gelesen werden kann.
 */
public class SchuldateiOrganisationseinheitManager {

	/** Die Referenz auf den Manager für die Schuldatei */
	private final @NotNull SchuldateiManager _managerSchuldatei;

	/** Das Datenobjekt für die Schuldatei */
	private final @NotNull SchuldateiOrganisationseinheit _organisationseinheit;

	/** Die Manager für die Adressen anhand ihrer ID */
	private final @NotNull Map<Integer, SchuldateiOrganisationseinheitAdressManager> _mapAdressManagerByID = new HashMap<>();

	/** Die Befunde der Validierung dieser Organisationseinheit (null, solange noch nicht validiert wurde) */
	private List<SchuldateiIssue> _issues = null;

	/** Cache: Eine Map der Gliederung anhand des Schuljahres */
	private final @NotNull Map<Integer, List<SchuldateiOrganisationseinheitGliederung>> _mapGliederungenBySchuljahr = new HashMap<>();

	/** Cache: Eine Map der Eigenschaften anhand des Schuljahres */
	private final @NotNull Map<Integer, List<SchuldateiOrganisationseinheitEigenschaft>> _mapEigenschaftenBySchuljahr = new HashMap<>();

	/** Cache: Eine Map der Merkmale anhand des Schuljahres */
	private final @NotNull Map<Integer, List<SchuldateiOrganisationseinheitMerkmal>> _mapMerkmaleBySchuljahr = new HashMap<>();

	/** Cache: Eine Map der Schulform anhand des Schuljahres */
	private final @NotNull Map<Integer, String> _mapSchulformBySchuljahr = new HashMap<>();

	/** Cache: Eine Map der SchulformASD anhand des Schuljahres */
	private final @NotNull Map<Integer, String> _mapSchulformASDBySchuljahr = new HashMap<>();

	/** Cache: Eine Map der Schulart anhand des Schuljahres */
	private final @NotNull Map<Integer, String> _mapSchulartBySchuljahr = new HashMap<>();

	/** Cache: Eine Map der Adress-Manager anhand des Schuljahres */
	private final @NotNull Map<Integer, List<SchuldateiOrganisationseinheitAdressManager>> _mapAdressenBySchuljahr = new HashMap<>();

	/** Cache: Eine Map des Hauptstandortes anhand des Schuljahres */
	private final @NotNull Map<Integer, SchuldateiOrganisationseinheitAdressManager> _mapHauptstandortBySchuljahr = new HashMap<>();


	/**
	 * Erstellt einen neuen Manager und initialisiert diesen mit der übergebenen Organisationseinheit und
	 * dem zugehörigen Manager für die Schuldatei. Die Organisationseinheit wird dabei nicht validiert, die
	 * Validierung erfolgt erst beim ersten Aufruf von {@link #getIssues()}.
	 *
	 * @param managerSchuldatei      der Manager für die Schuldatei
	 * @param organisationseinheit   die Organisationseinheit aus der Schuldatei
	 */
	public SchuldateiOrganisationseinheitManager(final @NotNull SchuldateiManager managerSchuldatei,
			final @NotNull SchuldateiOrganisationseinheit organisationseinheit) {
		this._managerSchuldatei = managerSchuldatei;
		this._organisationseinheit = organisationseinheit;
		// Erzeuge die Adress-Manager. Bei doppelten IDs wird die erste Adresse verwendet, das Duplikat wird bei der Validierung gemeldet.
		for (final @NotNull SchuldateiOrganisationseinheitAdresse adresse : organisationseinheit.adressen) {
			if (!this._mapAdressManagerByID.containsKey(adresse.id)) {
				this._mapAdressManagerByID.put(adresse.id,
						new SchuldateiOrganisationseinheitAdressManager(this, adresse, organisationseinheit.erreichbarkeiten));
			}
		}
	}


	/**
	 * Gibt die Befunde zurück, die bei der Validierung dieser Organisationseinheit festgestellt wurden.
	 * Die Validierung erfolgt beim ersten Aufruf und umfasst alle Bereiche der Organisationseinheit
	 * sowie die Referenzen auf andere Organisationseinheiten der Schuldatei.
	 *
	 * @return die Liste der Befunde (leer, wenn keine Befunde vorliegen)
	 */
	public synchronized @NotNull List<SchuldateiIssue> getIssues() {
		List<SchuldateiIssue> result = this._issues;
		if (result == null) {
			result = new SchuldateiOrganisationseinheitValidator(this._managerSchuldatei, this, this._organisationseinheit).validate();
			this._issues = result;
		}
		return result;
	}


	/**
	 * Bestimmt die Informationen zu der Schulform aus den Grunddaten. Diese bestehen aus
	 * drei Werte:
	 * <ol>
	 *   <li>die allgemeine Schulform</li>
	 *   <li>die speziellere Schulform (auch SchulformASD)</li>
	 *   <li>die Schulart, mit weiteren Information zu der Schule</li>
	 * </ol>
	 *
	 * @param schuljahr    das schuljahr
	 * @param oe   die Organisatinseinheit
	 *
	 * @return ein Array mit den drei Werten zur Schulform
	 */
	private static @NotNull String @NotNull [] getSchulformInfo(final int schuljahr, final @NotNull SchuldateiOrganisationseinheit oe) {
		final @NotNull String @NotNull [] sf = { "", "", "" };
		for (final @NotNull SchuldateiOrganisationseinheitSchulform schulform : oe.grunddaten.schulform) {
			if (SchuldateiUtils.pruefeSchuljahr(schuljahr, schulform)) {
				if ("Schulform".equals(schulform.schulformcode)) {
					sf[0] = schulform.schulformwert;
				} else if ("SchulformASD".equals(schulform.schulformcode)) {
					sf[1] = schulform.schulformwert;
				} else if ("Schulart".equals(schulform.schulformcode)) {
					sf[2] = schulform.schulformwert;
				}
			}
		}
		return sf;
	}

	/**
	 * Gibt die Schulnummer der Organisationseinheit zurück.
	 *
	 * @return die Schulnummer
	 */
	public @NotNull String getSchulnummer() {
		return this._organisationseinheit.schulnummer;
	}

	/**
	 * Gib die Bundeslandkennung (NRW) der Organisationseinheit zurück.
	 *
	 * @return die Bundeslandkennung
	 */
	public String getBundeslandkennung() {
		return this._organisationseinheit.bundeslandkennung;
	}

	/**
	 * Gibt die eindeutige Identifier für das XSCHULE-Format zurück.
	 *
	 * @return der Identifier
	 */
	public String getXscid() {
		return this._organisationseinheit.xscid;
	}

	/**
	 * Gibt die Art der Organisationseinheit aus dem Katalog der Schuldatei zurück.
	 *
	 * @return die Art der Organisationseinheit
	 */
	public String getArt() {
		return this._organisationseinheit.oeart;
	}

	/**
	 * Gibt die Bezeichnung der Art der Organisationseinheit aus dem Katalog der Schuldatei zurück.
	 *
	 * @param	schuljahr	das Schuljahr
	 *
	 * @return die Bezeichnung der Art der Organisationseinheit
	 */
	public String getArtBezeichnung(final int schuljahr) {
		return _managerSchuldatei.katalogOrganisationseinheitarten.getBezeichnung(schuljahr, this._organisationseinheit.oeart);
	}

	/**
	 * Gibt den ersten Teil der amtlichen Bezeichnung der Organisationseinheit zurück
	 *
	 * @return die amtliche Bezeichnung
	 */
	public @NotNull String getAmtlicheBezeichnung1() {
		return this._organisationseinheit.amtsbez1;
	}

	/**
	 * Gibt den zweiten Teil der amtlichen Bezeichnung der Organisationseinheit zurück
	 *
	 * @return die amtliche Bezeichnung
	 */
	public @NotNull String getAmtlicheBezeichnung2() {
		return this._organisationseinheit.amtsbez2;
	}

	/**
	 * Gibt den dritten Teil der amtlichen Bezeichnung der Organisationseinheit zurück
	 *
	 * @return die amtliche Bezeichnung
	 */
	public @NotNull String getAmtlicheBezeichnung3() {
		return this._organisationseinheit.amtsbez3;
	}

	/**
	 * Gibt das Datum der Errichtung der Organisationseinheit zurück.
	 *
	 * @return das Datum der Errichtung der Organisationseinheit
	 */
	public String getDatumErrichtung() {
		return this._organisationseinheit.errichtung;
	}

	/**
	 * Gibt das Datum der Auflösung der Organisationseinheit zurück.
	 *
	 * @return das Datum der Auflösung
	 */
	public String getDatumAufloesung() {
		return this._organisationseinheit.aufloesung;
	}


	/**
	 * Gibt die Grunddaten der Organisationseinheit zurück. Die Schuldatei liefert die Grunddaten
	 * nur für den aktuellen Stand, ohne zeitlichen Verlauf. Die einzelnen Werte (Kurzbezeichnung,
	 * Rechtsstatus, Schulträgernummer, ...) können direkt aus den Grunddaten gelesen werden.
	 *
	 * @return die Grunddaten
	 */
	public @NotNull SchuldateiOrganisationseinheitGrunddaten getGrunddaten() {
		return this._organisationseinheit.grunddaten;
	}


	/**
	 * Gibt die Organisationseinheit des Schulträgers dieser Organisationseinheit zurück,
	 * sofern ein Schulträger zugeordnet ist.
	 *
	 * @return die Organisationseinheit des Schulträgers
	 *
	 * @throws IllegalArgumentException wenn für den Schulträger in der Schuldatei keine Daten enthalten sind.
	 */
	public @NotNull SchuldateiOrganisationseinheitManager getSchultraeger() throws IllegalArgumentException {
		final @NotNull String nummer = this.getGrunddaten().schultraegernummer;
		final SchuldateiOrganisationseinheitManager schultraeger = _managerSchuldatei.getOrganisationsheinheitManager(nummer);
		if (schultraeger == null) {
			throw new IllegalArgumentException("Der Schulträger " + nummer + " bei den Grunddaten der Organisationseinheit mit der Schulnummer "
					+ this._organisationseinheit.schulnummer + " konnte nicht als Organisationseinheit gefunden werden.");
		}
		return schultraeger;
	}


	/**
	 * Gibt die Organisationseinheit der oberen Schulaufsichtsbehörde dieser Organisationseinheit zurück,
	 * sofern eine obere Schulaufsichtsbehörde zugeordnet ist.
	 *
	 * @return die Organisationseinheit der oberen Schulaufsichtsbehörde
	 *
	 * @throws IllegalArgumentException wenn für obere Schulaufsichtsbehörde in der Schuldatei keine Daten enthalten sind.
	 */
	public @NotNull SchuldateiOrganisationseinheitManager getObereSchulaufsicht() throws IllegalArgumentException {
		final @NotNull String nummer = this.getGrunddaten().obereschulaufsicht;
		final SchuldateiOrganisationseinheitManager schulaufsicht = _managerSchuldatei.getOrganisationsheinheitManager(nummer);
		if (schulaufsicht == null) {
			throw new IllegalArgumentException("Die obere Schulfaufsicht " + nummer + " bei den Grunddaten der Organisationseinheit mit der Schulnummer "
					+ this._organisationseinheit.schulnummer + " konnte nicht als Organisationseinheit gefunden werden.");
		}
		return schulaufsicht;
	}


	/**
	 * Gibt die Organisationseinheit der unteren Schulaufsichtsbehörde dieser Organisationseinheit zurück,
	 * sofern eine untere Schulaufsichtsbehörde zugeordnet ist.
	 *
	 * @return die Organisationseinheit der unteren Schulaufsichtsbehörde
	 *
	 * @throws IllegalArgumentException wenn für untere Schulaufsichtsbehörde in der Schuldatei keine Daten enthalten sind.
	 */
	public @NotNull SchuldateiOrganisationseinheitManager getUntereSchulaufsicht() throws IllegalArgumentException {
		final @NotNull String nummer = this.getGrunddaten().untereschulaufsicht;
		final SchuldateiOrganisationseinheitManager schulaufsicht = _managerSchuldatei.getOrganisationsheinheitManager(nummer);
		if (schulaufsicht == null) {
			throw new IllegalArgumentException("Die untere Schulfaufsicht " + nummer + " bei den Grunddaten der Organisationseinheit mit der Schulnummer "
					+ this._organisationseinheit.schulnummer + " konnte nicht als Organisationseinheit gefunden werden.");
		}
		return schulaufsicht;
	}


	/**
	 * Gibt die Organisationseinheit des ZfsL dieser Organisationseinheit zurück,
	 * sofern ein ZfsL zugeordnet ist.
	 *
	 * @return die Organisationseinheit des ZfsL
	 *
	 * @throws IllegalArgumentException wenn für das ZfsL in der Schuldatei keine Daten enthalten sind.
	 */
	public @NotNull SchuldateiOrganisationseinheitManager getZfsL() throws IllegalArgumentException {
		final @NotNull String nummer = this.getGrunddaten().zfsl;
		final SchuldateiOrganisationseinheitManager zfsl = _managerSchuldatei.getOrganisationsheinheitManager(nummer);
		if (zfsl == null) {
			throw new IllegalArgumentException("Das ZfsL " + nummer + " bei den Grunddaten der Organisationseinheit mit der Schulnummer "
					+ this._organisationseinheit.schulnummer + " konnte nicht als Organisationseinheit gefunden werden.");
		}
		return zfsl;
	}


	/**
	 * Gibt die Schulform der Organisationseinheit zurück, sofern diese in dem
	 * angegebenen Schuljahr existiert.
	 *
	 * @param schuljahr   das Schuljahr
	 *
	 * @return die Schulform
	 *
	 * @throws IllegalArgumentException wenn für das Schuljahr keine Daten vorhanden sind
	 */
	public synchronized @NotNull String getSchulform(final int schuljahr) throws IllegalArgumentException {
		if (!_mapSchulformBySchuljahr.containsKey(schuljahr)) {
			// Bestimme nun die Informationen zu der Schulform und speichert diese in den zugehörigen Maps
			final @NotNull String @NotNull [] sf = getSchulformInfo(schuljahr, this._organisationseinheit);
			_mapSchulformBySchuljahr.put(schuljahr, sf[0]);
			_mapSchulformASDBySchuljahr.put(schuljahr, sf[1]);
			_mapSchulartBySchuljahr.put(schuljahr, sf[2]);
		}
		final String result = _mapSchulformBySchuljahr.get(schuljahr);
		if (result == null) {
			throw new IllegalArgumentException("Es konnte keine Schulform für die Organisationseinheit mit der Schulnummer " + _organisationseinheit.schulnummer
					+ " in diesem Schuljahr gefunden werden.");
		}
		return result;
	}


	/**
	 * Gibt die SchulformASD der Organisationseinheit zurück, sofern diese in dem
	 * angegebenen Schuljahr existiert.
	 *
	 * @param schuljahr   das Schuljahr
	 *
	 * @return die SchulformASD
	 *
	 * @throws IllegalArgumentException wenn für das Schuljahr keine Daten vorhanden sind
	 */
	public synchronized @NotNull String getSchulformASD(final int schuljahr) throws IllegalArgumentException {
		if (!_mapSchulformASDBySchuljahr.containsKey(schuljahr)) {
			this.getSchulform(schuljahr);
		}
		final String result = _mapSchulformASDBySchuljahr.get(schuljahr);
		if (result == null) {
			throw new IllegalArgumentException("Es konnte keine SchulformASD für die Organisationseinheit mit der Schulnummer "
					+ _organisationseinheit.schulnummer + " in diesem Schuljahr gefunden werden.");
		}
		return result;
	}


	/**
	 * Gibt die Schulart der Organisationseinheit zurück, sofern diese in dem
	 * angegebenen Schuljahr existiert.
	 *
	 * @param schuljahr   das Schuljahr
	 *
	 * @return die Schulart
	 *
	 * @throws IllegalArgumentException wenn für das Schuljahr keine Daten vorhanden sind
	 */
	public synchronized @NotNull String getSchulart(final int schuljahr) throws IllegalArgumentException {
		if (!_mapSchulartBySchuljahr.containsKey(schuljahr)) {
			this.getSchulform(schuljahr);
		}
		final String result = _mapSchulartBySchuljahr.get(schuljahr);
		return (result == null) ? "" : result;
	}


	/**
	 * Bestimmt die Liste der Adress-Manager für das Schuljahr anhand der vorhandenen Adress-Einträge und
	 * erzeugt einen Cache für den schnellen Zugriff auf diese Adressen.
	 *
	 * @param schuljahr   das Schuljahr
	 *
	 * @return die Adress-Manager für die Adressen des Schuljahres
	 *
	 * @throws IllegalArgumentException wenn für das Schuljahr keine Daten vorhanden sind
	 */
	public synchronized @NotNull List<SchuldateiOrganisationseinheitAdressManager> getAdressManager(final int schuljahr) throws IllegalArgumentException {
		// Prüfe, ob die Anfrage aus dem Cache beantwortet werden kann
		List<SchuldateiOrganisationseinheitAdressManager> listManager = _mapAdressenBySchuljahr.get(schuljahr);
		if (listManager != null) {
			return listManager;
		}
		// Wenn nicht, dann bestimme alle Adressen, welche in dem Zeitraum gültig sind ...
		listManager = new ArrayList<>();
		for (final @NotNull SchuldateiOrganisationseinheitAdresse eintrag : this._organisationseinheit.adressen) {
			if (SchuldateiUtils.pruefeSchuljahr(schuljahr, eintrag)) {
				listManager.add(_mapAdressManagerByID.get(eintrag.id));
			}
		}
		if (listManager.isEmpty()) {
			throw new IllegalArgumentException("Es konnten keine Adressen für das Schuljahr " + schuljahr + "/" + (schuljahr + 1) + " gefunden werden.");
		}
		// ... und übernehme diese in den Cache
		_mapAdressenBySchuljahr.put(schuljahr, listManager);
		// ... und bestimme den Eintrag mit dem Hauptstandort aus der Liste, dessen Gültigkeit noch am längsten währt.
		SchuldateiOrganisationseinheitAdressManager managerHauptstandort = null;
		for (final @NotNull SchuldateiOrganisationseinheitAdressManager managerOther : listManager) {
			if ((managerOther.istHauptstandort())
					&& ((managerHauptstandort == null) || SchuldateiUtils.istFrueher(managerHauptstandort.getGueltigBis(), managerOther.getGueltigBis()))) {
				managerHauptstandort = managerOther;
			}
		}
		if (managerHauptstandort != null) {
			_mapHauptstandortBySchuljahr.put(schuljahr, managerHauptstandort);
		}
		// Gebe die Liste der Adress-Manager zurück.
		return listManager;
	}


	/**
	 * Gibt den Adress-Manager für den Hauptstandort der Organisationseinheit in
	 * dem angegebenen Schuljahr zurück.
	 *
	 * @param schuljahr   das Schuljahr
	 *
	 * @return der Adress-Manager für den Hauptstandort
	 *
	 * @throws IllegalArgumentException wenn für das Schuljahr keine Daten vorhanden sind
	 */
	public synchronized @NotNull SchuldateiOrganisationseinheitAdressManager getHauptstandort(final int schuljahr) throws IllegalArgumentException {
		if (!_mapHauptstandortBySchuljahr.containsKey(schuljahr)) {
			this.getAdressManager(schuljahr);
		}
		final SchuldateiOrganisationseinheitAdressManager result = _mapHauptstandortBySchuljahr.get(schuljahr);
		if (result == null) {
			throw new IllegalArgumentException("Es konnte kein Hauptstandort für die Organisationseinheit mit der Schulnummer "
					+ _organisationseinheit.schulnummer + " in diesem Schuljahr gefunden werden.");
		}
		return result;
	}


	/**
	 * Gibt die Gliederungen der Organisationseinheit in dem angegebenen Schuljahr zurück
	 *
	 * @param schuljahr		das Schuljahr
	 *
	 * @return die Gliederungen im betreffenden Schuljahr
	 */
	public synchronized @NotNull List<SchuldateiOrganisationseinheitGliederung> getGliederungen(final int schuljahr) {
		// Prüfe, ob die Anfrage aus dem Cache beantwortet werden kann
		List<SchuldateiOrganisationseinheitGliederung> listGliederungen = _mapGliederungenBySchuljahr.get(schuljahr);
		if (listGliederungen != null) {
			return listGliederungen;
		}
		// Wenn nicht, dann bestimme alle Gliederungen, die in dem Zeitraum gültig sind ...
		listGliederungen = new ArrayList<>();
		for (final @NotNull SchuldateiOrganisationseinheitGliederung eintrag : this._organisationseinheit.gliederung) {
			if (SchuldateiUtils.pruefeSchuljahr(schuljahr, eintrag)) {
				listGliederungen.add(eintrag);
			}
		}
		// if (listManager.isEmpty()) : leere Liste ist zulässig
		// ... und übernehme diese in den Cache
		_mapGliederungenBySchuljahr.put(schuljahr, listGliederungen);
		// Gebe die Liste der Adress-Manager zurück.
		return listGliederungen;
	}


	/**
	 * Prüfe ob eine Adresse mit der Liegenschaftsnummer existiert
	 *
	 * @param liegenschaft		die Liegenschaftsnummer
	 *
	 * @return Die Existenz der Liegenschaftsnummer
	 */
	public boolean existsLiegenschaftInAdressen(final int liegenschaft) {
		for (final @NotNull SchuldateiOrganisationseinheitAdressManager adresse : this._mapAdressManagerByID.values()) {
			if (adresse.getLiegenschaftnummer() == liegenschaft) {
				return true;
			}
		}
		return false;
	}


	/**
	 * Gibt die Eigenschaften der Organisationseinheit in dem angegebenen Schuljahr zurück
	 *
	 * @param schuljahr		das Schuljahr
	 *
	 * @return die Eigenschaften im betreffenden Schuljahr
	 */
	public synchronized @NotNull List<SchuldateiOrganisationseinheitEigenschaft> getEigenschaften(final int schuljahr) {
		// Prüfe, ob die Anfrage aus dem Cache beantwortet werden kann
		List<SchuldateiOrganisationseinheitEigenschaft> listEigenschaften = _mapEigenschaftenBySchuljahr.get(schuljahr);
		if (listEigenschaften != null) {
			return listEigenschaften;
		}
		// Wenn nicht, dann bestimme alle Eigenschaften, die in dem Zeitraum gültig sind ...
		listEigenschaften = new ArrayList<>();
		for (final @NotNull SchuldateiOrganisationseinheitEigenschaft eintrag : this._organisationseinheit.oeEigenschaften) {
			if (SchuldateiUtils.pruefeSchuljahr(schuljahr, eintrag)) {
				listEigenschaften.add(eintrag);
			}
		}
		// if (listManager.isEmpty()) : leere Liste ist zulässig
		// ... und übernehme diese in den Cache
		_mapEigenschaftenBySchuljahr.put(schuljahr, listEigenschaften);
		// Gebe die Liste der Eigenschaften zurück.
		return listEigenschaften;
	}


	/**
	 * Prüft, ob die Merkmal/Attributs-Kombination der Organisationseinheit in dem angegebenen Schuljahr gesetzt ist.
	 *
	 * @param merkmal       die Merkmals-ID
	 * @param attribut      die Attributs-ID
	 * @param schuljahr		das Schuljahr
	 *
	 * @return boolean, ob die Kombi im betreffenden Schuljahr vorhanden ist
	 */
	public synchronized boolean hatMerkmalAttributInSchuljahr(final int merkmal, final int attribut, final int schuljahr) {
		// Prüfe, ob die Merkmalsliste für das Schuljahr schon vorliegt
		List<SchuldateiOrganisationseinheitMerkmal> listMerkmale = _mapMerkmaleBySchuljahr.get(schuljahr);
		if (listMerkmale == null) {
			// Merkmale einmalig für das Schuljahr zusammenstellen und cashen ...
			listMerkmale = new ArrayList<>();
			for (final @NotNull SchuldateiOrganisationseinheitMerkmal eintrag : this._organisationseinheit.merkmal) {
				if (SchuldateiUtils.pruefeSchuljahr(schuljahr, eintrag)) {
					listMerkmale.add(eintrag);
				}
			}
			// if (listManager.isEmpty()) : leere Liste ist zulässig
			// ... und übernehme diese in den Cache
			_mapMerkmaleBySchuljahr.put(schuljahr, listMerkmale);
		}
		// Prüfe, ob das geforderte Merkmal in der Liste ist
		for (final @NotNull SchuldateiOrganisationseinheitMerkmal eintrag : listMerkmale) {
			if ((eintrag.merkmal == merkmal) && (eintrag.attribut == attribut)) {
				return true;
			}
		}
		return false;
	}

	//TODO ggfs. Methoden, die bestimmte Merkmale zurückliefern.
	//hier wären zum Beispiel die Liste der Förderschwerpunkte denkbar
}
